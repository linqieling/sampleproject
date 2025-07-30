
package moredev.systemmodel.datacollection.port.websocket;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.fw.api.file.model.UploadFileDetail;
import com.more.fw.api.wbs.WbsCloseReason;
import com.more.fw.api.wbs.WbsEndpoint;
import com.more.fw.api.wbs.WbsEndpointConfig;
import com.more.fw.api.wbs.WbsSession;
import com.more.fw.common.tools.FileKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnline;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopInfo;
import moredev.systemmodel.datacollection.dao.CollectionDao;
import moredev.systemmodel.datacollection.dao.DctCommonWbsDaoOrclImpl;
import moredev.systemmodel.datacollection.dao.DctCommonWbsDaoPgImpl;
import moredev.systemmodel.datacollection.dao.IDctCommonWbsDao;
import moredev.systemmodel.datacollection.model.vo.CalendarVo;
import moredev.systemmodel.datacollection.model.vo.DctCommonVo;
import moredev.systemmodel.datacollection.model.vo.EsopFileVo;
import moredev.systemmodel.datacollection.model.vo.GroupQulityVo;
import moredev.systemmodel.datacollection.model.vo.TopFiveVo;
import moredev.systemmodel.datacollection.model.vo.WorkGroupVo;

/**
 * @Title DCTWEBSOCKET
 * @Description 数据采集操作
 * @ClassName CollectionController
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2023-1-17 wzy 创建类
 */
public class DctCommonWbs implements WbsEndpoint {

//    @Autowired
	private IDctCommonWbsDao daoImpl;

//	private DctCommonWbsdaoImpl daoImpl = new DctCommonWbsdaoImpl();

	private Logger log = LoggerFactory.getLogger(this.getClass());

	public static CopyOnWriteArraySet<DctCommonWbs> webSocketSet = new CopyOnWriteArraySet<DctCommonWbs>();

	private WbsSession session;

	public String workCenterId = "";// 工作中心Id

	public String esopId = "";// esopId

	public String esopFile = "";// esop文件

	public String dataAuthId = "";// 组织机构

	public String workSn = "";// 工作中心编码

	public String moNumber = "";// 制令单

	public String groupCode = "";// 工序

	public String parentId = "";// 父级ID

	public String parentSn = "";// 父级SN

	public String clientIp = "";

	public String clientType = "";

	public String switchType = "";
	public boolean hasStarted = false;// 校验定时器是否以打开

	public boolean initFlag = false;// 校验是否需要推送信息

	public ScheduledFuture<?> runFuture;// 用以关闭定时器

	// 自定义构造器
	public DctCommonWbs() {
		String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
		if ("pg".equals(dbtype)) {
			this.daoImpl = new DctCommonWbsDaoPgImpl();
		} else {
			this.daoImpl = new DctCommonWbsDaoOrclImpl();
		}
	}

	@Override
	public void onOpen(WbsSession session, WbsEndpointConfig config) {

		log.info("DctCommonWbs::onOpen::");
		for (DctCommonWbs item : webSocketSet) {
			if (!item.session.isOpen()) {
				webSocketSet.remove(item);
			}
		}
		this.session = session;
		Map mMap = config.getUserProperties();
		String clientIp = StrKit.toString(mMap.get("WSRemoteAddress"));
		this.clientIp = clientIp;
		webSocketSet.add(this);

	}

	@Override
	public void onClose(WbsSession session, WbsCloseReason reason) {
		log.info("DctCommonWbs::onClose::");
		webSocketSet.remove(this);
		if (this.hasStarted) {
			// 关闭定时器
			this.runFuture.cancel(true);
			// 重新打开定时器，通过另一个websocket 接口
			timingTask();
		}
	}

	@Override
	public void onTextMessage(String str) {
		log.info("DctCommonWbs::onTextMessage::" + str);
		for (DctCommonWbs item : webSocketSet) {
			if (this.equals(item)) {
				this.session = item.session;
			}
		}
		String jsonStr = "";

		try {
			DctCommonVo commonVo = JsonKit.fromJson(str, DctCommonVo.class);
			String method = commonVo.getMethod();// 区分执行什么方法
			String model = commonVo.getModel();// 校验是dct还是什么
			this.clientType = model;
			this.workSn = commonVo.getWorkstationId();// 工作中心编码
			String _swichType = commonVo.getSwitchType();
			this.switchType = StrKit.isBlank(_swichType) ? this.switchType : _swichType;// 切换类型 ByServer.根据工作中心获取esop
			this.moNumber = commonVo.getMoNumber();// 制令单
			switch (method) {
			case "init":
				CoArea area = getCoAreaInfoById(workSn);
				Map<String, Object> resMap = new HashMap<String, Object>();
				resMap.put("msg", "init");
				resMap.put("info", area);
				resMap.put("model", model);
				jsonStr = JsonKit.toJson(resMap);
				sendMessage(jsonStr);
				initFlag = true;
				timingTask();
				break;
			case "eSopFile": // esop文件
				if (this.switchType.equals("ByServer")) {
					if ("web".equals(this.clientType)) {
						jsonStr = getEsopFileByWeb(this.workSn);
					} else {
						jsonStr = getEsopFile(this.workSn);
					}
				} else if (this.switchType.equals("ByScan")) {
					jsonStr = getEsopFile(this.workSn);
				} else if (this.switchType.equals("ByMonumber")) {
					if (StrKit.isNotBlank(this.moNumber)) {
						jsonStr = getEsopFile(this.workSn, this.moNumber);
					}
				}
				if (StrKit.isNotBlank(jsonStr)) {
					sendMessage(jsonStr);
				}
				break;
			default:
				break;
			}
		} catch (IOException e) {
			// TODO Auto-generated catch block
			log.error("DctCommonWbs::onTextMessage::", e);
		}
	}

	private CoArea getCoAreaInfoById(String workId) {
		// TODO Auto-generated method stub
		// 获取工作中心的生产工序和组织机构
		CoArea area = daoImpl.selGroupCode(workId);
		if (null != area) {
			this.dataAuthId = area.getDataAuth();
			this.workCenterId = area.getId();
			this.groupCode = area.getGroupCode();
			this.parentId = area.getParentId();
			this.parentSn = area.getParentSn();
		}
		return area;
	}

	@Override
	public void onBinaryMessage(ByteBuffer buff) {

	}

	/**
	 * 实现服务器主动推送
	 */
	public void sendMessage(String message) {

		log.info("DctCommonWbs::sendMessage::" + message);
		try {
			if (session.isOpen()) {
				session.getRemoteBasic().sentText(message);
			}
		} catch (IOException e) {

			log.error("sendMessage错误", e);
		}
	}

	/**
	 * 定时任务
	 *
	 * @param dataAuth    组织机构
	 * @param workStation 工作中心
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-02-23 wzy 创建方法
	 */
	public void timingTask() {
		boolean falag = true;
		Runnable runnable = new Runnable() {
			@Override
			public void run() {
				// TODO Auto-generated method stub
				try {
					log.info("执行esop定时器开始" + this.hashCode(), this.getClass());
					log.info("客户端数：" + webSocketSet.size(), this.getClass());
					// task to run goes here
					String jsonStr = "";
					String workCenterId = "";
					String dataAuth = "";
					String groupCode = "";
					String parentId = "";
					String parentSn = "";
					String areaSn = "";
					String workDate = "";
					// 获取所有用户的 组织机构，工作中心编码，工作中心下的工序
					for (DctCommonWbs dctCommonWbs : webSocketSet) {
						if (StrKit.isBlank(parentId)) {
							parentId = dctCommonWbs.parentId;
						} else {
							if (StrKit.isNotBlank(dctCommonWbs.parentId) && !parentId.contains(dctCommonWbs.parentId)) {
								parentId += "," + dctCommonWbs.parentId;
							}
						}

						if (StrKit.isBlank(parentSn)) {
							parentSn = dctCommonWbs.parentSn;
						} else {
							if (StrKit.isNotBlank(dctCommonWbs.parentSn) && !parentId.contains(dctCommonWbs.parentSn)) {
								parentSn += "," + dctCommonWbs.parentSn;
							}
						}

						log.info(dctCommonWbs.clientIp + " 获取工作中心完毕" + this.hashCode(), this.getClass());

						if (StrKit.isBlank(workCenterId)) {
							workCenterId = dctCommonWbs.workCenterId;
						} else {
							if (StrKit.isNotBlank(dctCommonWbs.workCenterId)
									&& !workCenterId.contains(dctCommonWbs.workCenterId)) {
								workCenterId += "," + dctCommonWbs.workCenterId;
							}
						}

						if (StrKit.isBlank(dataAuth)) {
							dataAuth = dctCommonWbs.dataAuthId;
						} else {
							if (StrKit.isNotBlank(dctCommonWbs.dataAuthId)
									&& !dataAuth.contains(dctCommonWbs.dataAuthId)) {
								dataAuth += "," + dctCommonWbs.dataAuthId;
							}
						}
					}
					log.info("获取组织机构完毕" + this.hashCode(), this.getClass());

					// 一次性时段产量
					List<WorkGroupVo> workList = daoImpl.getWorkGroupInfo(parentSn, groupCode, dataAuth);
					log.info("获取时段产量完毕" + this.hashCode(), this.getClass());

					// 一次性获取前五大不良
					jsonStr = getTop5Error(workCenterId, dataAuth);
					log.info("获取前五大不良完毕" + this.hashCode(), this.getClass());
					Map<String, Object> errorMap = JsonKit.jsonToMap(jsonStr, String.class, Object.class);
					List<TopFiveVo> errorList = StrKit.isNotBlank(errorMap.get("info"))
							? JsonKit.parseJson(errorMap.get("info").toString(), TopFiveVo.class)
							: new ArrayList<TopFiveVo>();

					// 获取工作时间
					List<CalendarVo> calendarList = daoImpl.getCalendarByAreaSN(dataAuth, parentSn);
					for (CalendarVo calendarVo : calendarList) {
						if (StrKit.isBlank(areaSn)) {
							areaSn = calendarVo.getAreaSn();
							workDate = calendarVo.getmWorkDate();
						} else {
							areaSn += "," + calendarVo.getAreaSn();
							workDate += "," + calendarVo.getmWorkDate();
						}
					}
					log.info("整合线别，工作时间完毕" + this.hashCode(), this.getClass());
					// 获取良品，不良品
					List<GroupQulityVo> numList = daoImpl.getGroupQulityNum(workDate, areaSn, groupCode, dataAuth,
							moNumber);
					log.info("获取良品不良品完毕" + this.hashCode(), this.getClass());
					log.info("发送前五大不良信息" + this.hashCode(), this.getClass());
					for (DctCommonWbs dctCommonWbs : webSocketSet) {
						if (!dctCommonWbs.initFlag) {// 没有进行init初始化的话，不进行推送数据
							continue;
						}
						List<TopFiveVo> errorFiveList = new ArrayList<TopFiveVo>();
						Map<String, Object> resMap = new HashMap<String, Object>();
						// 前五大不良
						for (TopFiveVo fiveVo : errorList) {
							if (fiveVo.getWorkStationsn().equals(dctCommonWbs.workSn)) {
								errorFiveList.add(fiveVo);
							}
						}
						resMap.put("msg", "top5Error");
						resMap.put("info", errorFiveList);
						jsonStr = JsonKit.toJson(resMap);
						dctCommonWbs.sendMessage(jsonStr);

						log.info(jsonStr, this.getClass());
						log.info("发送时段产量信息" + this.hashCode(), this.getClass());

						// 时段产量
						List<WorkGroupVo> workGroupList = new ArrayList<WorkGroupVo>();
						for (WorkGroupVo workGroupVo : workList) {
							if (StrKit.equals(workGroupVo.getAreaSn(), dctCommonWbs.parentSn)
									&& StrKit.equals(workGroupVo.getGroupCode(), dctCommonWbs.groupCode)) {
								workGroupList.add(workGroupVo);
							}
						}
						resMap.clear();
						resMap.put("msg", "timeOutput");
						resMap.put("info", workGroupList);
						jsonStr = JsonKit.toJson(resMap);
						dctCommonWbs.sendMessage(jsonStr);

						log.info(jsonStr, this.getClass());
						log.info("发送获取良品不良品信息" + this.hashCode(), this.getClass());
						List<GroupQulityVo> qulityVos = new ArrayList<GroupQulityVo>();
						for (GroupQulityVo groupQulityVo : numList) {
							if (StrKit.equals(groupQulityVo.getAreaSn(), dctCommonWbs.parentSn)
									&& StrKit.equals(groupQulityVo.getGroupCode(), dctCommonWbs.groupCode)) {
								qulityVos.add(groupQulityVo);
							}
						}
						resMap.clear();
						resMap.put("msg", "groupQualityNum");
						resMap.put("info", qulityVos);

						jsonStr = JsonKit.toJson(resMap);
						dctCommonWbs.sendMessage(jsonStr);

						log.info(jsonStr, this.getClass());
						log.info("判断制令单是否切换，是否需要从新推送esop信息" + this.hashCode(), this.getClass());
						// 校验当前线别下的制令单是否发生变化
						PmMoOnline moOnline = daoImpl.getOnlineMo(dctCommonWbs.parentId, dctCommonWbs.dataAuthId, null);
						if (null != moOnline && "ByServer".equals(dctCommonWbs.switchType)) {
							if (!moOnline.getMoNumber().equals(dctCommonWbs.moNumber)) {
								dctCommonWbs.moNumber = moOnline.getMoNumber();
								if ("web".equals(dctCommonWbs.clientType)) {
									jsonStr = getEsopFileByWeb(dctCommonWbs.workCenterId);
								} else {
									jsonStr = getEsopFile(dctCommonWbs.workCenterId, null);
								}
								log.info("发送SOP数据" + jsonStr);
								dctCommonWbs.sendMessage(jsonStr);
							}
						}
						if (!"web".equals(dctCommonWbs.clientType) && !"ByHand".equals(dctCommonWbs.switchType)) {
							// 校验esop 信息是否重新发送
							CoEsopInfo coEsopInfo = null;
							if (("ByScan".equals(dctCommonWbs.switchType)
									|| "ByMonumber".equals(dctCommonWbs.switchType))
									&& StrKit.isNotBlank(dctCommonWbs.moNumber)) {
								coEsopInfo = getFlieInfo(dctCommonWbs.workCenterId, dctCommonWbs.moNumber);
							}
							if ("ByServer".equals(dctCommonWbs.switchType)) {
								coEsopInfo = getFlieInfo(dctCommonWbs.workCenterId, null);
							}
							if (null != coEsopInfo) {
								String esopFilePath = coEsopInfo.getAnnex();
								if (!esopFilePath.equals(dctCommonWbs.esopFile)) {
									dctCommonWbs.esopFile = esopFilePath;
									resMap = new HashMap<String, Object>();
									resMap.put("msg", "eSopFile");
									resMap.put("info", coEsopInfo);
									jsonStr = JsonKit.toJson(resMap);
									dctCommonWbs.sendMessage(jsonStr);
								}

							}
						}

					}
				} catch (JsonProcessingException e) {
					// TODO Auto-generated catch block
					log.error("timingTask错误", e);
				} finally {
					log.info("执行esop定时器完毕" + this.hashCode(), this.getClass());
				}
			}

		};
		for (DctCommonWbs dctCommonWbs : webSocketSet) {
			if (dctCommonWbs.hasStarted) {
				falag = false;
				break;
			}
		}
		if (falag) {
			DctCommonWbs dctCommonWb = null;
			for (DctCommonWbs dctCommonWbs : webSocketSet) {
				dctCommonWb = dctCommonWbs;
				break;
			}
			if (null != dctCommonWb) {
				// 打开定时器的ws，才将 hasStarted 赋值 rtue ；
				dctCommonWb.hasStarted = true;
				log.info("启动esop定时器。。。。" + dctCommonWb.hashCode(), dctCommonWb.getClass());
				ScheduledExecutorService service = Executors.newSingleThreadScheduledExecutor();
				// 第二个参数为首次执行的延时时间，第三个参数为定时执行的间隔时间
				dctCommonWb.runFuture = service.scheduleAtFixedRate(runnable, 1, 10, TimeUnit.SECONDS);
			}

		}
	}

	/**
	 * 获取前五大不良
	 *
	 * @param dataAuth    组织机构
	 * @param workStation 工作中心
	 * @return
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-02-23 wzy 创建方法
	 */
	public String getTop5Error(String workStation, String dataAuth) {

		String jsonStr = "";
		List<TopFiveVo> errorList = daoImpl.getTopFiveError(workStation, dataAuth);
		Map<String, Object> resMap = new HashMap<String, Object>();
		resMap.put("msg", "top5Error");
		resMap.put("info", errorList);
		try {
			jsonStr = JsonKit.toJson(resMap);
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block

			log.error("getTop5Error错误", e);
		}
		return jsonStr;
	}

	/**
	 * 获取esop文件
	 *
	 * @param workId 工作中心Id
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-02-23 wzy 创建方法
	 */

	public String getEsopFile(String workId) {

		return getEsopFile(workId, null);
	}

	/**
	 * 获取esop文件
	 *
	 * @param workId 工作中心Id
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-02-23 wzy 创建方法
	 */

	private String getEsopFile(String workCenterId, String number) {
		// TODO Auto-generated method stub

		String json = null;
		try {
			Map<String, Object> resMap = new HashMap<String, Object>();
			CoEsopInfo esopInfo = getFlieInfo(workCenterId, number);
			if (null != esopInfo) {
				esopId = esopInfo.getId();// esopId
				esopFile = esopInfo.getAnnex();
			}
			resMap.put("msg", "eSopFile");
			resMap.put("info", esopInfo);
			json = JsonKit.toJson(resMap);
		} catch (Exception e) {
			// TODO Auto-generated catch block
			log.error("getEsopFile错误", e);
		}
		return json;
	}

	private CoEsopInfo getFlieInfo(String workCenterId, String number) {
		// TODO Auto-generated method stub
		CoArea area = getworkMap(workCenterId);
		CoEsopInfo esopInfo = null;
		PmMoOnline moOnline = null;
		CoGroup coGroup = null;
		if (StrKit.isNotBlank(workCenterId) && StrKit.isNotBlank(number)) {
			moOnline = daoImpl.getOnlineMo(null, dataAuthId, number);
			coGroup = daoImpl.getProcessInfo(area.getDataAuth(), area.getGroupCode());
		} else if (null != area) {
			// 获取在线制令单的数据
			log.info("area.getParentId()===" + area.getParentId());
			log.info("area.getDataAuth()===" + area.getDataAuth());
			log.info("area.getGroupCode()===" + area.getGroupCode());
			moOnline = daoImpl.getOnlineMo(area.getParentId(), area.getDataAuth(), null);
			coGroup = daoImpl.getProcessInfo(area.getDataAuth(), area.getGroupCode());
			log.info("moOnline===" + moOnline);
			log.info("coGroup===" + coGroup);
		}

		// 获取esop文件，id
		if (null != moOnline && null != coGroup) {
			esopInfo = daoImpl.getEsopFile(moOnline.getModelCodeId(), moOnline.getProductSide(),
					moOnline.getProductStep(), coGroup.getId(), moOnline.getDataAuth(), "Y", "Y");

		}
		return esopInfo;
	}

	/**
	 * 获取工作中心的生产工序和组织机构
	 *
	 * @param workId 工作中心Id
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-02-23 wzy 创建方法
	 */
	private CoArea getworkMap(String workCenterId) {
		// TODO Auto-generated method stub
		log.info("workCenterId==1=" + workCenterId);
		log.info("daoImpl===" + daoImpl + '1');
		CoArea area = daoImpl.selGroupCode(workCenterId);
		log.info("area==1=" + area);
		if (null != area) {
			this.dataAuthId = area.getDataAuth();
			this.workCenterId = area.getId();
			this.groupCode = area.getGroupCode();
			this.parentSn = area.getParentSn();
			this.parentId = area.getParentId();
		}
		return area;
	}

	/**
	 * 获取esop文件
	 *
	 * @param workId 工作中心Id
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-02-23 wzy 创建方法
	 */

	public String getEsopFileByWeb(String workId) {
		CoArea area = getworkMap(workCenterId);
		PmMoOnline moOnline = null;
		CoGroup coGroup = null;
		Map<String, Object> resMap = new HashMap<String, Object>();

		Map<String, Object> esopMap = new HashMap<String, Object>();
		if (null != area) {
			// 获取在线制令单的数据
			moOnline = daoImpl.getOnlineMo(area.getParentId(), area.getDataAuth(), null);
			coGroup = daoImpl.getProcessInfo(area.getDataAuth(), area.getGroupCode());
			CollectionDao mCollectionDao = new CollectionDao();

			log.info(" moOnline.getModelCodeId()===" + moOnline.getModelCodeId());
			log.info("moOnline.getProductSide()===" + moOnline.getProductSide());
			log.info("moOnline.getProductStep()===" + moOnline.getProductStep());
			log.info("coGroup.getId()===" + coGroup.getId());
			log.info("moOnline.getDataAuth()===" + moOnline.getDataAuth());
			List<CoEsopInfo> esopList = mCollectionDao.showMoEsopFile(moOnline.getModelCodeId(),
					moOnline.getProductSide(), moOnline.getProductStep(), coGroup.getId(), moOnline.getDataAuth());

			log.info("esopList.count()===" + esopList.size());
			List<EsopFileVo> pdfList = new ArrayList<EsopFileVo>();
			List<EsopFileVo> imageList = new ArrayList<EsopFileVo>();
			List<EsopFileVo> videoList = new ArrayList<EsopFileVo>();

			for (CoEsopInfo esopInfo : esopList) {
				String fileFormat = FileKit.getSuffix(esopInfo.getFilePath());
				// String filePath =
				// ServiceFacade.getStorageService().getOpenFileUrl(esopInfo.getFilePath());
				List<UploadFileDetail> list = ServiceFacade.getFileService()
						.getUploadFileDetailByGroupId(esopInfo.getAnnex());
				log.info("list.count()===" + list.size());
				log.info("esopInfo.getAnnex()===" + esopInfo.getAnnex());
				for (UploadFileDetail file : list) {

					EsopFileVo fileVo = new EsopFileVo();
					String filePath = file.getUrl();
					String fileName = file.getName();
					fileVo.setName(fileName);
					fileVo.setUrl(filePath);
					if (fileFormat.equals("mp4")) {
						videoList.add(fileVo);
					} else if (fileFormat.equals("jpg")) {
						imageList.add(fileVo);
					} else if (fileFormat.equals("pdf")) {
						pdfList.add(fileVo);
					}
				}
			}
			esopMap.put("pdf", pdfList);
			esopMap.put("image", imageList);
			esopMap.put("video", videoList);
		}
		resMap.put("msg", "eSopFile");
		resMap.put("info", esopMap);
		String resJson = "";
		try {
			resJson = JsonKit.toJson(resMap);
		} catch (JsonProcessingException e) {
			log.error("转换esop失败", e);
		}
		return resJson;
	}

}
