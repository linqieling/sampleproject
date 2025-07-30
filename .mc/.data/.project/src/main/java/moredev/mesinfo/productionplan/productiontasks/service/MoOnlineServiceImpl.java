package moredev.mesinfo.productionplan.productiontasks.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import com.more.mes.common.barcode.GetSnService;
import com.more.mes.common.utils.file.FileUtil;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.configinfo.deviceconfiguration.deviceinfo.model.entity.CoDevice;
import moredev.mesinfo.productionplan.productiontasks.dao.MoBaseDao;
import moredev.mesinfo.productionplan.productiontasks.dao.MoOnlineDaoImpl;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmDeviceOnline;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnline;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnlineLog;
import moredev.mesinfo.productionplan.productiontasks.model.vo.RapidOnLineVo;
import moredev.mesinfo.productionplan.productiontasks.model.vo.SaveRapidOnLineVo;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnics;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsBranchProcess;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRoute;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteControl;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteCustattr;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteGroup;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteParam;

@Service
public class MoOnlineServiceImpl extends BaseServiceImpl<PmMoOnline> implements IMoOnlineService {
	private static final Logger log = LoggerFactory.getLogger(MoOnlineServiceImpl.class);
	
	@Autowired
	private MoOnlineDaoImpl onlineDaoImpl;

	@Override
	@Transactional
	public Object downLineDevice(List<String> moIdList) {
		// TODO Auto-generated method stub
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String errorMsg = null;
		CoDevice coDevice = null;
		String res = null;
		List<PmMoOnline> moOnlineList = onlineDaoImpl.findMoBase(moIdList);
		for (PmMoOnline pmMoOnline : moOnlineList) {
			if (StrKit.isBlank(pmMoOnline.getProductStep())) {
				errorMsg = ServiceFacade.getMessageSource().getProText("制令单阶别为空", "default_module");
				break;
			}
			if (!StrKit.equals(pmMoOnline.getProductStep(), "3")) {
				if (StrKit.isBlank(pmMoOnline.getModelCodeId())) {
					errorMsg = ServiceFacade.getMessageSource().getProText("产品料号为空", "default_module");
					break;
				}

				if (StrKit.isBlank(pmMoOnline.getAreaId())) {
					errorMsg = ServiceFacade.getMessageSource().getProText("线别为空", "default_module");
					break;
				}

				if (StrKit.isBlank(pmMoOnline.getProductSide())) {
					errorMsg = ServiceFacade.getMessageSource().getProText("生产面别为空", "default_module");
					break;
				}

				if (StrKit.isBlank(pmMoOnline.getMoNumber())) {
					errorMsg = ServiceFacade.getMessageSource().getProText("制令单号为空", "default_module");
					break;
				}

			}
			if (StrKit.isBlank(pmMoOnline.getTrackType()) && StrKit.equals(pmMoOnline.getProductStep(), "1")) {
				errorMsg = ServiceFacade.getMessageSource().getProText("轨道为空", "default_module");
				break;
			}
			List<PmDeviceOnline> deviceOnlines = onlineDaoImpl.findDeviceOnlines(pmMoOnline.getMoNumber(), pmMoOnline.getDataAuth());
			for (PmDeviceOnline deviceOnline : deviceOnlines) {
				CoArea coArea =  onlineDaoImpl.findCoArea(pmMoOnline.getAreaId());
				CoItem coItem =  onlineDaoImpl.findCoItem(pmMoOnline.getModelCodeId());
				if (null != deviceOnline && StrKit.isNotBlank(deviceOnline.getDeviceId())) {
					coDevice = onlineDaoImpl.findCoDevice(deviceOnline.getDeviceId());
				}
				
				res = onlineDaoImpl.downLine(pmMoOnline.getDataAuth(),
						null != deviceOnline && StrKit.isNotBlank(deviceOnline.getDeviceSeq()) ? "5" : "6",
						coArea.getAreaSn(), "", 
						"", "", coItem.getItemCode(), coItem.getId(), 
						pmMoOnline.getMoNumber(), pmMoOnline.getProductSide(), 
						null != coDevice && StrKit.isNotBlank(coDevice.getDeviceSn()) ? coDevice.getDeviceSn() : "",
						pmMoOnline.getTrackType(), userPrincipal.getLoginName(), userPrincipal.getLocale(), "", "",
						"SMTXL006",
						"",
						null != deviceOnline && StrKit.isNotBlank(deviceOnline.getDeviceSeq()) ? deviceOnline.getDeviceSeq()
								: new BigDecimal(10));
				if (!res.contains("OK")) {
					errorMsg = ServiceFacade.getMessageSource().getProText("制令单下线失败", "default_module")+res;
					break;
				}
			}
			
		}
		if (StrKit.isNotBlank(errorMsg)) {
			return Result.fail(errorMsg);
		}
		return Result.success("下线成功");
	}

	@Override
	public Object rapidOnLineDevices(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		Map<String, Object> resMap = new HashMap<String, Object>();
		String errMsg = "";
		try {
			String moNumber = data.optString("moNumber");
			String projectStep = data.optString("projectStep");
			String areaId = data.optString("areaId");
            // 蔡仁雄，bug：37273，制令单上线-快速转产差异料比对结果错误，用转产后的线体id
            String replaceAreaId = data.optString("replaceAreaId");
			String deviceId = data.optString("deviceId");
			String projectSize = data.optString("projectSize");
			String track = data.optString("track");
			String modelCodeId = data.optString("modelCodeId");
			String replaceModelCodeId = data.optString("replaceModelCodeId");
			String replaceProjectSize = data.optString("replaceProjectSize");
			String replaceMoNumber = data.optString("replaceMoNumber");
			SysParameterIni parameterIni = onlineDaoImpl.getParameterInfo("SC001", dataAuth);
			resMap.put("parameter", null != parameterIni ? parameterIni.getVrValue() : "");

			List<RapidOnLineVo> rapidNumberList = onlineDaoImpl.getRapidNumberBySn(
					StrKit.isBlank(deviceId) ? null : deviceId.split(","), moNumber,
					modelCodeId, projectSize, areaId, dataAuth, "Y",
					"N");
			List<RapidOnLineVo> rapidNumberCruxItemList = onlineDaoImpl.getRapidNumberCruxItemBySn(StrKit.isBlank(deviceId) ? null : deviceId.split(","), moNumber, modelCodeId,
					areaId, dataAuth,projectStep);
			if (CollKit.isEmpty(rapidNumberList)) {
				if("2".equals(projectStep)) {
					errMsg = "未查询到当前制令单对应的在线物料信息";
				}else {
					return Result.fail(ServiceFacade.getMessageSource().getProText("未查询到当前制令单对应的在线物料信息", "default_module"));
				}
			}

			List<RapidOnLineVo> numberList = onlineDaoImpl.getMaterialDetailBySn(
					StrKit.isBlank(deviceId) ? null : deviceId.split(","), replaceModelCodeId, replaceProjectSize,
					replaceAreaId, dataAuth);
			List<RapidOnLineVo> numberCruxItemList = onlineDaoImpl.getCruxMaterialDetailBySn(replaceMoNumber,dataAuth);
			if (CollKit.isEmpty(numberList)) {
				if("2".equals(projectStep)) {
					errMsg = "未查询到转产制令单相关信息";
				}else {
					return Result.fail(ServiceFacade.getMessageSource().getProText("未查询到转产制令单相关信息", "default_module"));
				}
			}else {
				rapidNumberList = rapidNumberList.stream().filter(x -> track.contains(x.getTrackType()))
						.collect(Collectors.toList());
				int yesCount = 0;
				int flag = 0;
				boolean replaceFlag = false;
				for (RapidOnLineVo onLineVo : rapidNumberList) {
					for (RapidOnLineVo rapidOnLineVo : numberList) {
						if (StrKit.equals(onLineVo.getDeviceSeq(), rapidOnLineVo.getDeviceSeq())
								&& StrKit.equals(onLineVo.getTableNo(), rapidOnLineVo.getTableNo())
								&& StrKit.equals(onLineVo.getLoadpoint(), rapidOnLineVo.getLoadpoint())
								&& StrKit.equals(onLineVo.getChanelSn(), rapidOnLineVo.getChanelSn())
								&& StrKit.equals(onLineVo.getIsSkip(), rapidOnLineVo.getIsSkip())) {
							if (StrKit.equals(onLineVo.getItemCodeId(), rapidOnLineVo.getItemCodeId())) {
								// 如果物料相同则
								onLineVo.setResult("0");
								yesCount++;
							} else {
								// 如果物料不相同则判断是不是替代料
								long count = onlineDaoImpl.checkReplace(rapidOnLineVo.getItemCodeId(),
										onLineVo.getItemCodeId(), dataAuth);
								if (count > 0) {
									onLineVo.setResult("0");
									yesCount++;
									replaceFlag = true;
								}
								if (!replaceFlag) {
									flag++;
									replaceFlag = false;
								}
							}
						} else {
							flag++;
						}
					}
					if (flag == numberList.size()) {
						onLineVo.setResult("1");
					}
					flag = 0;
					
				}
				
				rapidNumberCruxItemList = rapidNumberCruxItemList.stream().filter(x -> track.contains((CharSequence) x.getTrackType())).collect(Collectors.toList());
				int thisLen2 = rapidNumberCruxItemList.size();
				int inLen2 = numberCruxItemList.size();
				flag = 0;
				replaceFlag = false;
				for (int i = 0; i < thisLen2; i++) {
					for (int j = 0; j < inLen2; j++) {
						if (rapidNumberCruxItemList.get(i).getItemCode().equals(numberCruxItemList.get(j).getItemCode())) {
							rapidNumberCruxItemList.get(i).setResult("0");
								yesCount++;
						} else {
							flag++;
						}
					}
					if (flag == inLen2) {
						rapidNumberCruxItemList.get(i).setResult("1");
					}
					flag = 0;
				}
				
				rapidNumberList.addAll(rapidNumberCruxItemList);
				
				resMap.put("identical", yesCount);
				resMap.put("different", rapidNumberList.size() - yesCount);
				resMap.put("rapidNumberList", rapidNumberList);
			}
			
			//DIP时特殊处理
			if(StrKit.isNotBlank(errMsg) && "2".equals(projectStep)) {
				List<RapidOnLineVo> numberItemList = onlineDaoImpl.getCruxMaterialDetailBySn(moNumber,dataAuth);
				if (CollKit.isEmpty(numberItemList) || CollKit.isEmpty(numberCruxItemList)) {
					return Result.fail(ServiceFacade.getMessageSource().getProText("未查询到当前制令单对应的关键物料信息", "default_module"));
				}
				rapidNumberCruxItemList = rapidNumberCruxItemList.stream().filter(item -> StrKit.isNotBlank(item.getItemSn())).collect(Collectors.toList());
				int thisLen2 = numberItemList.size();
				int inLen2 = numberCruxItemList.size();
				int yesCount = 0;
				int flag = 0;
				List<RapidOnLineVo> newList = new ArrayList<>();
				for (int i = 0; i < thisLen2; i++) {
					for (int j = 0; j < inLen2; j++) {
						if (numberItemList.get(i).getItemCode().equals(numberCruxItemList.get(j).getItemCode())) {
							numberItemList.get(i).setResult("0");
							yesCount++;
						} else {
							flag++;
						}
					}
					if (flag == inLen2) {
						numberItemList.get(i).setResult("1");
					}
					flag = 0;
					for(int k2 = 0; k2 < rapidNumberCruxItemList.size(); k2++) {
						if(numberItemList.get(i).getItemCode().equals(rapidNumberCruxItemList.get(k2).getItemCode())
								&& StrKit.isNotBlank(rapidNumberCruxItemList.get(k2).getItemSn())) {
							numberItemList.get(i).setItemSn(rapidNumberCruxItemList.get(k2).getItemSn());
							numberItemList.get(i).setItemQty(rapidNumberCruxItemList.get(k2).getItemQty());
							numberItemList.get(i).setPlanQty(rapidNumberCruxItemList.get(k2).getItemQty());
							newList.add(numberItemList.get(i));
							break;
						}
					}
				}
				numberItemList = newList;
				if(CollKit.isEmpty(numberItemList)) {
					return Result.fail(ServiceFacade.getMessageSource().getProText("未查询到当前制令单对应的物料作业信息", "default_module"));
				}
				//因为进行了过滤，可能会导致返回的条数与原比对数量不符
				if(numberItemList.size() < yesCount) {
					yesCount = numberItemList.size();
				}
				resMap.put("identical", yesCount);
				resMap.put("different", numberItemList.size() - yesCount);
				resMap.put("rapidNumberList", numberItemList);
			}
		} catch (Exception e) {
			e.printStackTrace();
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("转产加载失败" , "default_module")+e.toString());
		}
		return Result.success(resMap);
	}

	@Override
	@Transactional
	public Object SaveRapidDevicesInfo(SaveRapidOnLineVo saveRapidOnLineVo) {
		// TODO Auto-generated method stub
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String userId = userPrincipal.getUserId();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		try {
			List<RapidOnLineVo> onLineVos = saveRapidOnLineVo.getRapidOnLineVoList();
			List<RapidOnLineVo> rapidOnLineVos = new ArrayList<RapidOnLineVo>();
			// 转单操作
			for (RapidOnLineVo rapidOnLineVo : onLineVos) {
				if (StrKit.equals(rapidOnLineVo.getResult(), "0")) {
					continue;
				} else {
					rapidOnLineVos.add(rapidOnLineVo);
				}
			}
			if (rapidOnLineVos.size() >0 &&"2".equals(saveRapidOnLineVo.getTreatmentType())) {
				String convertMo = saveRapidOnLineVo.getConvertMo();

				String selectSql = "SELECT * FROM T_PM_MO_BASE T WHERE T.MO_NUMBER =?";
				PmMoBase moBase = daoSupport.queryForBean(selectSql,new Object[] {convertMo},PmMoBase.class);

				Set<String> itemCodeIdSet = new HashSet<String>();
				for (RapidOnLineVo rapidOnLineVo : rapidOnLineVos) {
					itemCodeIdSet.add(rapidOnLineVo.getItemCodeId());
				}
				String selectDtSql = "SELECT * FROM T_PM_PROJECT_DETAIL T WHERE T.PROJECT_ID = ? AND T.ITEM_CODE_ID IN ('"
						+ StrKit.join("','", itemCodeIdSet.toArray()) + "')";
				List<Map<String, Object>> tmpMapList = daoSupport.queryForMapList(selectDtSql,
						new Object[] { moBase.getProjectId() });
				if (null == tmpMapList || tmpMapList.size() != rapidOnLineVos.size()) {
					return Result.fail(ServiceFacade.getMessageSource().getProText("存在差异料不在转单制令单的BOM中", "default_module"));
				}
			}

			//DIP轨道不是必填的
			if (!"2".equals(saveRapidOnLineVo.getProjectStep()) && StrKit.isBlank(saveRapidOnLineVo.getTrack())) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("参数为空", "default_module"));
			}

			if (onlineDaoImpl.getNumberOnline(dataAuth, saveRapidOnLineVo.getReplaceMoNumber()) == 0) {
				PmMoBase moBase = onlineDaoImpl.getMoBase(dataAuth, saveRapidOnLineVo.getReplaceMoNumber());
				onlineDaoImpl.insertNumberOnline(dataAuth, saveRapidOnLineVo.getReplaceProjectId(),
						saveRapidOnLineVo.getReplaceMoNumber(),
						saveRapidOnLineVo.getMoNumber(), saveRapidOnLineVo.getReplaceProjectSize(), moBase.getTechId(),
						userId);
				onlineDaoImpl.insertNumberOnlineLog(dataAuth, saveRapidOnLineVo.getReplaceProjectId(),
						saveRapidOnLineVo.getReplaceMoNumber(), saveRapidOnLineVo.getMoNumber(), userId);
				CoTechnics technics = onlineDaoImpl.getTechnicsInfo(moBase.getTechId(), dataAuth);
				// 2024-05-13 SMT阶别 正反面的情况下
				String preposeTech = "";
				if ("1".equals(saveRapidOnLineVo.getProjectStep())
						&& saveRapidOnLineVo.getReplaceProjectSize().equals("2")
						&& !StrKit.isBlank(technics.getPreposeTech())) {
					// 获取当前在线制令单线别
					String sql = " SELECT AREA_ID FROM T_PM_MO_ONLINE " + " WHERE MO_NUMBER = ? AND DATA_AUTH =? ";
					PmMoBase oldBaseOnline = daoSupport.queryForBean(sql,
							new Object[] { saveRapidOnLineVo.getMoNumber(), moBase.getDataAuth() }, PmMoBase.class);
					// 获取正面在线制令单的 制令单工艺
					sql = " SELECT TECH_ID FROM T_PM_MO_ONLINE "
							+ " WHERE AREA_ID = ? AND DATA_AUTH =? AND PRODUCT_SIDE ='1' ";
					PmMoBase moBaseOnline = daoSupport.queryForBean(sql,
							new Object[] { oldBaseOnline.getAreaId(), moBase.getDataAuth() }, PmMoBase.class);
					if (null != moBaseOnline && !StrKit.isBlank(moBaseOnline.getTechId())) {
						preposeTech = moBaseOnline.getTechId();
					}
				}
				saveMoTechInfo(moBase.getMoNumber(), moBase.getTechId(), dataAuth, userPrincipal,
						preposeTech);
			}
			if (StrKit.isNotBlank(saveRapidOnLineVo.getDeviceSeq())) {
				String[] devSeq = saveRapidOnLineVo.getDeviceSeq().split(",");
				for (String deviceSeq : devSeq) {
					onlineDaoImpl.insertDeviceOnline(dataAuth, saveRapidOnLineVo.getReplaceMoNumber(),
							saveRapidOnLineVo.getMoNumber(), deviceSeq, userId);

				}
			}

			String res = "";
			if (StrKit.isNotBlank(saveRapidOnLineVo.getDeviceId())) {
				String[] deviceId = saveRapidOnLineVo.getDeviceId().split(",");
				for (String devId : deviceId) {
					res = onlineDaoImpl.zcSaveInfo(dataAuth, saveRapidOnLineVo.getAreaId(), null, null, devId,
							saveRapidOnLineVo.getMoNumber(), saveRapidOnLineVo.getModelCodeId(),
							saveRapidOnLineVo.getProjectSize(), saveRapidOnLineVo.getReplaceMoNumber(),
							saveRapidOnLineVo.getReplaceModelCodeId(), saveRapidOnLineVo.getReplaceProjectSize(),
							saveRapidOnLineVo.getTrack(), null, null, userPrincipal.getLoginName(), userPrincipal.getLocale());
					if (!res.equals("OK")) {
						break;
					}
				}
			} else {
				res = onlineDaoImpl.zcSaveInfo(dataAuth, saveRapidOnLineVo.getAreaId(), null, null, null,
						saveRapidOnLineVo.getMoNumber(), saveRapidOnLineVo.getModelCodeId(),
						saveRapidOnLineVo.getProjectSize(), saveRapidOnLineVo.getReplaceMoNumber(),
						saveRapidOnLineVo.getReplaceModelCodeId(), saveRapidOnLineVo.getReplaceProjectSize(),
						saveRapidOnLineVo.getTrack(), null, null, userPrincipal.getLoginName(),
						userPrincipal.getLocale());
			}
			if (!res.equals("OK")) {
				return Result.fail(res);
			}


			for (RapidOnLineVo rapidOnLineVo : onLineVos) {
				if (StrKit.equals(saveRapidOnLineVo.getParameter(), "1")) {
					onlineDaoImpl.editStationItem("1",
							null == rapidOnLineVo.getPlanQty() ? rapidOnLineVo.getItemQty()
									: rapidOnLineVo.getPlanQty(),
							saveRapidOnLineVo.getMoNumber(), rapidOnLineVo.getItemSn(), dataAuth);

					onlineDaoImpl.editStationItem("1",
							null == rapidOnLineVo.getPlanQty() ? rapidOnLineVo.getItemQty()
									: rapidOnLineVo.getPlanQty(),
							saveRapidOnLineVo.getReplaceMoNumber(), rapidOnLineVo.getItemSn(), dataAuth);
				}
			}

			if (StrKit.equals(saveRapidOnLineVo.getTreatmentType(), "1")) {
				// 生成生产退料
				GetSnService gss = new GetSnService();
				String docNo = gss.getSnForDocNum("DJ03", null, userId, dataAuth);
				if (docNo.indexOf("NG") != -1) {
					return Result.fail(docNo);
				}
				String docId = IdKit.simpleUUID();
				onlineDaoImpl.saveWmsReceiveDoc(docId, userPrincipal.getDeptId(), dataAuth, userId,
						DateKit.currentTime(), "DJ03", docNo, "1", "N");
				int itemSeq = 1;
				//异常料标记下料 指令处理下料逻辑
				//蔡仁雄，bug：37298，快速转产，差异类型为退库，对比结果差异的更新在线状态位下线
//				String updateStationSql = " UPDATE T_WIP_STATION_ITEM T\r\n" +
//						"   SET MEMO = 'DOWN',IS_ONLINE = 'N' \r\n" +
//						" WHERE ITEM_SN = ?\r\n" +
//						"   AND DATA_AUTH = ?\r\n" +
//						"   AND MO_NUMBER = ? ";
				String deleteStationSql = " DELETE FROM T_WIP_STATION_ITEM T\r\n" +
						" WHERE ITEM_SN = ?\r\n" +
						"   AND DATA_AUTH = ?\r\n" +
						"   AND MO_NUMBER = ? ";
				List<Object[]> stationParamList = new ArrayList<Object[]>();
				List<Object[]> whereList = new ArrayList<Object[]>();
				List<Map<String, Object>> itemList=new ArrayList<Map<String,Object>>();
				for (RapidOnLineVo rapidOnLineVo : onLineVos) {
					List<Object> stationParamObj = new ArrayList<Object>();
					if (StrKit.equals(rapidOnLineVo.getResult(), "0")) {
						continue;
					}
					itemList = onlineDaoImpl.getStationItem(rapidOnLineVo.getItemCodeId(),
							saveRapidOnLineVo.getMoNumber(), rapidOnLineVo.getLoadpoint(), rapidOnLineVo.getTableNo(),
							rapidOnLineVo.getTrackType(), rapidOnLineVo.getChanelSn(), dataAuth,
							rapidOnLineVo.getItemSn());
					List<Object> list = new ArrayList<Object>();
					list.add(IdKit.simpleUUID());
					list.add(userPrincipal.getDeptId());
					list.add(dataAuth);
					list.add(userId);
					list.add(DateKit.currentTime());
					list.add(new BigDecimal(itemSeq));
					list.add(rapidOnLineVo.getItemCodeId());
					list.add(saveRapidOnLineVo.getMoNumber());
					
					stationParamObj.add(rapidOnLineVo.getItemSn());
					stationParamObj.add(dataAuth);
					stationParamObj.add(saveRapidOnLineVo.getReplaceMoNumber());
                    daoSupport.executeSQL(deleteStationSql, rapidOnLineVo.getItemSn(), dataAuth, saveRapidOnLineVo.getReplaceMoNumber());
					
					if (null != itemList && itemList.size() > 0) {
						list.add(new BigDecimal(StrKit.toString(itemList.get(0).get("ITEM_QTY"))));
						list.add(itemList.get(0).get("WH_ID"));
					}
					list.add("1");
					whereList.add(list.toArray());
					stationParamList.add(stationParamObj.toArray());
					itemSeq++;
				}
				if (itemSeq>1) {
					onlineDaoImpl.insertReceiveDetail(whereList,itemList);
//					daoSupport.executeBatch(updateStationSql, stationParamList);
				}
			} else if ("2".equals(saveRapidOnLineVo.getTreatmentType()) && rapidOnLineVos.size() > 0) {
				String updateSql = "UPDATE T_MID_SPOT_ITEM_INFO SET MO_NUMBER = ? WHERE MO_NUMBER = ? AND ITEM_SN=? AND DATA_AUTH=?";
				//异常料标记下料 指令处理下料逻辑
				String updateStationSql = " UPDATE T_WIP_STATION_ITEM T\r\n" + 
						"   SET MEMO = 'DOWN'\r\n" + 
						" WHERE ITEM_SN = ?\r\n" + 
						"   AND DATA_AUTH = ?\r\n" + 
						"   AND MO_NUMBER = ? ";
				List<Object[]> paramList = new ArrayList<Object[]>();
				List<Object[]> stationParamList = new ArrayList<Object[]>();
				for (RapidOnLineVo rapidOnLineVo : rapidOnLineVos) {
					String itemSn = rapidOnLineVo.getItemSn();
					List<Object> paramObj = new ArrayList<Object>();
					List<Object> stationParamObj = new ArrayList<Object>();
					
					paramObj.add(saveRapidOnLineVo.getConvertMo());
					paramObj.add(saveRapidOnLineVo.getMoNumber());
					paramObj.add(itemSn);
					paramObj.add(dataAuth);
					
					stationParamObj.add(itemSn);
					stationParamObj.add(dataAuth);
					stationParamObj.add(saveRapidOnLineVo.getMoNumber());
					
					paramList.add(paramObj.toArray());
					stationParamList.add(stationParamObj.toArray());
				}
				daoSupport.executeBatch(updateSql, paramList);
				daoSupport.executeBatch(updateStationSql, stationParamList);
			}else if(rapidOnLineVos.size() > 0) {
				//异常料标记下料 指令处理下料逻辑
				String updateStationSql = " UPDATE T_WIP_STATION_ITEM T\r\n" + 
						"   SET MEMO = 'DOWN'\r\n" + 
						" WHERE ITEM_SN = ?\r\n" + 
						"   AND DATA_AUTH = ?\r\n" + 
						"   AND MO_NUMBER = ? ";
				List<Object[]> stationParamList = new ArrayList<Object[]>();
				for (RapidOnLineVo rapidOnLineVo : rapidOnLineVos) {
					String itemSn = rapidOnLineVo.getItemSn();
					List<Object> stationParamObj = new ArrayList<Object>();
				
					stationParamObj.add(itemSn);
					stationParamObj.add(dataAuth);
					stationParamObj.add(saveRapidOnLineVo.getMoNumber());
					
					stationParamList.add(stationParamObj.toArray());
				}
				daoSupport.executeBatch(updateStationSql, stationParamList);
			}
			if (StrKit.isNotBlank(saveRapidOnLineVo.getDeviceId())) {
				String[] devId = saveRapidOnLineVo.getDeviceId().split(",");
				String[] devStatus = saveRapidOnLineVo.getDeviceStatus().split(",");
				int count = 0;
				for (String deviceId : devId) {
					CoDevice coDevice = onlineDaoImpl.findCoDevice(deviceId);
					PmMoOnlineLog moOnlineLog = onlineDaoImpl.findPmMoOnlineLog(saveRapidOnLineVo.getMoNumber(),
							dataAuth);
					onlineDaoImpl.insertDeviceOnlineLog(IdKit.simpleUUID(), dataAuth, userPrincipal.getDeptId(), userId,
							DateKit.currentTime(), coDevice.getId(), coDevice.getDeviceSn(),
							JsonKit.toJson(onLineVos.get(count)), saveRapidOnLineVo.getReplaceReplaceCause(),
							saveRapidOnLineVo.getTreatmentType(), devStatus[count], coDevice.getDeviceModel(),
							coDevice.getDeviceType(), coDevice.getDeviceName(), saveRapidOnLineVo.getMoNumber(),
							saveRapidOnLineVo.getTrack(), moOnlineLog.getId(), saveRapidOnLineVo.getReplaceMoNumber());

					count++;
				}
			}
		} catch (Exception e) {
			// TODO: handle exception

			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("转产失败", "default_module"));
		}
		return Result.success("转产成功");
	}
	
	void saveMoTechInfo(String moNumber, String technicsId, String dataAuth, UserPrincipal userPrincipal,
			String preposeTechId) {
		boolean tempFlag = true;
		String tempStr = "";
		MoBaseDao moBaseDao = new MoBaseDao();
		CoTechnics technics = moBaseDao.getMoTechInfo(moNumber, dataAuth);
		String tempTechId = "";
		String oldTechId = technicsId;
		if (null != technics) {
			// 已有数据,则判断工艺是否和当前工艺是否一致
			// 存在之前的制令单+工艺流程，要取最新的工艺流程，防止工艺流程被修改，制令单重新上线没有获取到 2023.08.31 yy
			tempTechId = StrKit.toString(technics.getId());
			if (!technicsId.equals(tempTechId)) {
				// 若不一致,则删除之前已有的数据
				tempStr = "del";
			} else {
				tempFlag = false;
			}
		}
		if (tempFlag) {
			// 获取工艺信息
			CoTechnics techniceInfo = moBaseDao.getTechniceInfoById(oldTechId);
			// 新增制令单工艺信息
			String newTechId = IdKit.simpleUUID();
			// 获取工艺流程工序信息
			List<CoTechnicsRouteGroup> routeGroupList = moBaseDao.getTechniceRouteGroupById(oldTechId);
			// 获取工艺流程控制(连线)信息
			List<CoTechnicsRouteControl> routeControlList = moBaseDao.getTechniceRouteControlById(oldTechId);
			// 获取工艺流程管控参数信息
			List<CoTechnicsRouteParam> routeParamList = moBaseDao.getTechniceRouteParamById(oldTechId);
			// 获取工艺流程工序自定义参数信息
			List<CoTechnicsRouteCustattr> routeCustattrList = moBaseDao.getTechniceRouteCustAttrById(oldTechId);
			// 获取工艺流程信息
			List<CoTechnicsRoute> routeList = moBaseDao.getTechniceRouteByTechId(oldTechId);
			// 增加获取工序半成品信息
			List<CoTechnicsBranchProcess> technicsBranchProcessByTechId = moBaseDao
					.getTechnicsBranchProcessByTechId(oldTechId);

			for (CoTechnicsRouteGroup routeGroup : routeGroupList) {
				String routeId = IdKit.simpleUUID();// 工艺工序ID
				for (CoTechnicsRouteControl routeControl : routeControlList) {
					String rgId = IdKit.simpleUUID();// 工艺流程连线ID
					for (CoTechnicsRoute technicsRoute : routeList) {
						String techJson = technicsRoute.getRouteJson();
						techJson = techJson.replace(routeControl.getId(), rgId);
						technicsRoute.setRouteJson(techJson);
					}

					for (CoTechnicsRouteParam routeParam : routeParamList) {
						if (routeParam.getRgId().equals(routeControl.getId())) {
							routeParam.setRgId(rgId);
						}
					}

					for (CoTechnicsRouteControl technicsRouteControl : routeControlList) {
						if (StrKit.isNotBlank(technicsRouteControl.getRealLinkId())
								&& technicsRouteControl.getRealLinkId().equals(routeControl.getId())) {
							technicsRouteControl.setRealLinkId(rgId);
						}
					}
					routeControl.setId(rgId);

					if (routeControl.getSourceId().equals(routeGroup.getId())) {
						routeControl.setSourceId(routeId);
					}

					if (routeControl.getTargetId().equals(routeGroup.getId())) {
						routeControl.setTargetId(routeId);
					}

				}

				for (CoTechnicsRoute route : routeList) {
					String techJson = route.getRouteJson();
					techJson = techJson.replace(routeGroup.getId(), routeId);
					route.setRouteJson(techJson);

					if (StrKit.isNotBlank(route.getMoInputId()) && route.getMoInputId().equals(routeGroup.getId())) {
						route.setMoInputId(routeId);
					}

					if (StrKit.isNotBlank(route.getMoOutputId()) && route.getMoOutputId().equals(routeGroup.getId())) {
						route.setMoOutputId(routeId);
					}

					if (StrKit.isNotBlank(route.getPoInputId()) && route.getPoInputId().equals(routeGroup.getId())) {
						route.setPoInputId(routeId);
					}

					if (StrKit.isNotBlank(route.getPoOutputId()) && route.getPoOutputId().equals(routeGroup.getId())) {
						route.setPoOutputId(routeId);
					}

					if (StrKit.isNotBlank(route.getItemConnectId())
							&& route.getItemConnectId().equals(routeGroup.getId())) {
						route.setItemConnectId(routeId);
					}

					if (StrKit.isNotBlank(route.getStartGroupId())
							&& route.getStartGroupId().equals(routeGroup.getId())) {
						route.setStartGroupId(routeId);
					}

					if (StrKit.isNotBlank(route.getEndGroupId()) && route.getEndGroupId().equals(routeGroup.getId())) {
						route.setEndGroupId(routeId);
					}

					if (StrKit.isNotBlank(route.getFqcGroup()) && route.getFqcGroup().equals(routeGroup.getId())) {
						route.setFqcGroup(routeId);
					}

					if (StrKit.isNotBlank(route.getFaiGroup()) && route.getFaiGroup().equals(routeGroup.getId())) {
						route.setFaiGroup(routeId);
					}

					if (StrKit.isNotBlank(route.getAgingStart()) && route.getAgingStart().equals(routeGroup.getId())) {
						route.setAgingStart(routeId);
					}

					if (StrKit.isNotBlank(route.getAgingEnd()) && route.getAgingEnd().equals(routeGroup.getId())) {
						route.setAgingEnd(routeId);
					}

					if (StrKit.isNotBlank(route.getPrinterGroup())
							&& route.getPrinterGroup().equals(routeGroup.getId())) {
						route.setPrinterGroup(routeId);
					}

					if (StrKit.isNotBlank(route.getReflowStart())
							&& route.getReflowStart().equals(routeGroup.getId())) {
						route.setReflowStart(routeId);
					}

				}

				for (CoTechnicsRouteCustattr routeCustattr : routeCustattrList) {
					if (routeCustattr.getRouteGroupId().equals(routeGroup.getId())) {
						routeCustattr.setRouteGroupId(routeId);
					}
				}
				// 更新在制产品的工艺工序ID
				moBaseDao.updateOldTechTrackingTechGroupInfo(routeId, routeGroup.getId());
				routeGroup.setId(routeId);
			}

			// 新增工艺流程管控参数信息
			for (CoTechnicsRouteParam routeParam : routeParamList) {
				routeParam.setId(IdKit.simpleUUID());
				routeParam.setDataAuth(userPrincipal.getDataAuth());
				routeParam.setDeptId(userPrincipal.getDeptId());
				routeParam.setCreateTime(DateKit.currentTime());
				routeParam.setCreateUser(userPrincipal.getUserId());
				routeParam.setTechId(newTechId);
				moBaseDao.saveCoTechnicsRouteParam(routeParam);
			}

			// 新增工艺流程控制(连线)信息List<CoTechnicsRouteControl> routeControlList
			for (CoTechnicsRouteControl routeControl : routeControlList) {
				routeControl.setDataAuth(userPrincipal.getDataAuth());
				routeControl.setDeptId(userPrincipal.getDeptId());
				routeControl.setCreateTime(DateKit.currentTime());
				routeControl.setCreateUser(userPrincipal.getUserId());
				routeControl.setTechId(newTechId);
				moBaseDao.saveCoTechnicsRouteControl(routeControl);
			}

			// 新增工艺流程工序自定义参数信息 List<CoTechnicsRouteCustattr> routeCustattrList
			for (CoTechnicsRouteCustattr routeCustattr : routeCustattrList) {
				routeCustattr.setId(IdKit.simpleUUID());
				routeCustattr.setDataAuth(userPrincipal.getDataAuth());
				routeCustattr.setDeptId(userPrincipal.getDeptId());
				routeCustattr.setCreateTime(DateKit.currentTime());
				routeCustattr.setCreateUser(userPrincipal.getUserId());
				routeCustattr.setTechId(newTechId);
				moBaseDao.saveCoTechnicsRouteCustattr(routeCustattr);
			}

			// 新增工艺流程工序信息 List<CoTechnicsRouteGroup> routeGroupList
			for (CoTechnicsRouteGroup routeGroup : routeGroupList) {
				routeGroup.setDataAuth(userPrincipal.getDataAuth());
				routeGroup.setDeptId(userPrincipal.getDeptId());
				routeGroup.setCreateTime(DateKit.currentTime());
				routeGroup.setCreateUser(userPrincipal.getUserId());
				routeGroup.setTechId(newTechId);
				moBaseDao.saveCoTechnicsRouteGroup(routeGroup);
			}

			// 新增工艺流程信息 List<CoTechnicsRoute> routeList
			for (CoTechnicsRoute coTechnicsRoute : routeList) {
				coTechnicsRoute.setId(IdKit.simpleUUID());
				coTechnicsRoute.setDataAuth(userPrincipal.getDataAuth());
				coTechnicsRoute.setDeptId(userPrincipal.getDeptId());
				coTechnicsRoute.setCreateTime(DateKit.currentTime());
				coTechnicsRoute.setCreateUser(userPrincipal.getUserId());
				coTechnicsRoute.setTechId(newTechId);
				moBaseDao.saveCoTechnicsRoute(coTechnicsRoute);
			}

			// 新增工序半成品信息 List<CoTechnicsBranchProcess> technicsBranchProcessByTechId
			for (CoTechnicsBranchProcess branchProcess : technicsBranchProcessByTechId) {
				branchProcess.setId(IdKit.simpleUUID());
				ServiceFacade.getAppToolService().addSysDefCol(branchProcess, userPrincipal);
				branchProcess.setTechId(newTechId);
				moBaseDao.saveCoTechnicsBranchProcess(branchProcess);
			}

			// CoTechnics technics
			techniceInfo.setId(newTechId);
			techniceInfo.setDataAuth(userPrincipal.getDataAuth());
			techniceInfo.setDeptId(userPrincipal.getDeptId());
			techniceInfo.setCreateTime(DateKit.currentTime());
			techniceInfo.setCreateUser(userPrincipal.getUserId());
			techniceInfo.setEditTime(null);
			techniceInfo.setEditUser(null);
			techniceInfo.setDefaultFlag("N");
			techniceInfo.setMoNumber(moNumber);
			techniceInfo.setTechType("1");
			techniceInfo.setPreposeTech(preposeTechId);
			techniceInfo.setTechnicsCode(techniceInfo.getTechnicsCode() + "-" + moNumber);
			moBaseDao.saveCoTechnics(techniceInfo);

			moBaseDao.insertTechnicsModel(oldTechId, newTechId, moNumber, dataAuth, userPrincipal.getUserId());
			moBaseDao.insertTechnicsRouteCount(oldTechId, newTechId, moNumber, dataAuth, userPrincipal.getUserId());
			// 修改上线制令单工艺字段
			moBaseDao.updateMoTechInfo(newTechId, moNumber, dataAuth, userPrincipal.getUserId());
			moBaseDao.updateOnlineMoTechInfo(newTechId, moNumber, dataAuth, userPrincipal.getUserId());
			moBaseDao.updateOldTechTrackingInfo(newTechId, tempTechId);
		}
		if ("del".equals(tempStr)) {
			moBaseDao.delTechniceInfo(tempTechId);
			moBaseDao.delTechniceModel(tempTechId);
			moBaseDao.delTechniceRoute(tempTechId);
			moBaseDao.delTechniceRouteControl(tempTechId);
			moBaseDao.delTechniceRouteCount(tempTechId);
			moBaseDao.delTechniceRouteGroup(tempTechId);
			moBaseDao.delTechniceRouteParam(tempTechId);
			moBaseDao.delTechniceRouteCustAttr(tempTechId);
		}
	}

	@Override
	public Map<String, Object> getAreaInfoById(String areaId) { 
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		return onlineDaoImpl.getWipMoInfo(areaId, dataAuth);
		 
	}
	/**
	 * @Title 获取线体的甘特图数据
	 * @Description 获取线体的甘特图数据
	 * @ClassName GetGanttDataInfo
	 * @Author yy
	 * @ChangeLog: 2021-4-30 yy 创建类
	 */
	@Override
	public List<Map<String, Object>> getGanttDataInfo() {
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String dataAuth = userPrincipal.getDataAuth();
		String idSnSelect = data.optString("idSnSelect");
		String createTimeBegin =data.optString("createTimeBegin");
		String createTimeEnd = data.optString("createTimeEnd");
		String mtTimeBegin =data.optString("mtTimeBegin");
		String mtTimeEnd = data.optString("mtTimeEnd");  
		String auditTimeBegin =data.optString("auditTimeBegin");
		String auditTimeEnd = data.optString("auditTimeEnd");
		String moNumber = data.optString("moNumber");
		String areaSn = data.optString("areaSn");
		String stopType = data.optString("stopType");
		

		String whereSql = "";
		String orderBy = " ORDER BY STOP_BEGIN";
		Map<String, String> map = new HashMap<String, String>();
		try {
			if (!"".equals(idSnSelect)) {
				whereSql += " AND L.AREA_ID=(SELECT AREA_ID FROM T_WIP_STOP_TIME_INFO WHERE ID=:idSnSelect)";
				map.put("idSnSelect", idSnSelect);
			}
			// 修改 使用equal() 进行比较值
			// if (createTimeBegin != "") {
			if (!"".equals(createTimeBegin)) {
				whereSql += " AND L.CREATE_TIME > to_date(:createTimeBegin,'yyyy-mm-dd hh24:mi:ss')";
				map.put("createTimeBegin", createTimeBegin);
			}
			// 修改 使用equal() 进行比较值
			// if (createTimeEnd != "") {
			if (!"".equals(createTimeEnd)) {
				whereSql += " AND L.CREATE_TIME < to_date(:createTimeEnd,'yyyy-mm-dd hh24:mi:ss')";
				map.put("createTimeEnd", createTimeEnd);
			}
			// 修改 使用equal() 进行比较值
			// if (mtTimeBegin != "") {
			if (!"".equals(mtTimeBegin)) {
				whereSql += " AND L.MT_TIME > to_date(:mtTimeBegin,'yyyy-mm-dd hh24:mi:ss')";
				map.put("mtTimeBegin", mtTimeBegin);
			}
			// 修改 使用equal() 进行比较值
			// if (mtTimeEnd != "") {
			if (!"".equals(mtTimeEnd)) {
				whereSql += " AND L.MT_TIME < to_date(:mtTimeEnd,'yyyy-mm-dd hh24:mi:ss')";
				map.put("mtTimeEnd", mtTimeEnd);
			}
			// 修改 使用equal() 进行比较值
			// if (auditTimeBegin != "") {
			if (!"".equals(auditTimeBegin)) {
				whereSql += " AND L.AUDIT_TIME > to_date(:auditTimeBegin,'yyyy-mm-dd hh24:mi:ss')";
				map.put("auditTimeBegin", auditTimeBegin);
			}
			// 修改 使用equal() 进行比较值 参数修正
			// if (auditTimeBegin != "") { 
			if (!"".equals(auditTimeEnd)) {
				whereSql += " AND L.AUDIT_TIME < to_date(:auditTimeEnd,'yyyy-mm-dd hh24:mi:ss')";
				map.put("auditTimeEnd", auditTimeEnd);
			}

			if (!"".equals(dataAuth)) {
				whereSql += " AND L.DATA_AUTH=:dataAuth";
				map.put("dataAuth", dataAuth);
			}

			if (!"".equals(moNumber) && moNumber != null) {
				whereSql += " AND L.MO_NUMBER=:moNumber";
				map.put("moNumber", moNumber);
			}
			if (!"".equals(stopType) && stopType != null) {
				whereSql += " AND L.STOP_TYPE=:stopType";
				map.put("stopType", stopType);
			}
			if (!"".equals(areaSn) && areaSn != null) {
				whereSql += " AND L.AREA_SN=:areaSn";
				map.put("areaSn", areaSn);
			}

			String sql = "select L.AREA_ID,T.AREA_SN,L.STOP_BEGIN,L.STOP_END,L.STOP_TYPE,(SELECT VALUE FROM SY_DICT_VAL T3 WHERE L.STOP_TYPE = CODE AND T3.DICT_CODE = 'WIP_STOP_TYPE') AS STOP_TYPE_NAME"
					+ "  from T_WIP_STOP_TIME_INFO L LEFT JOIN T_CO_AREA T ON L.AREA_ID=T.ID WHERE 1=1 AND L.STATUS !='1'  "
					+ whereSql + orderBy;
			resultList = ServiceFacade.getDaoSupport().queryForMapList(sql,map);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return resultList;
	}
	/**
     * @Description: 根据工作日历获取时间段信息
     * @Param: areaType 区域类型
     * @Param: areaSn 区域代码
     *
     * @Author: ypc
     * @ChangeLog: 2020-7-13 ypc 创建方法
     * @ChangeLog: 2020-10-13 zqh 过滤组织机构
     * @ChangeLog: 2021-05-06 xk 添加跨天字段
     * @ChangeLog: 2021年9月13日 sr  改为线体过滤
     * @ChangeLog: 2021年10月28日 cly  改为线体下有时间段信息，选择工作中心（在该线体下）时也带出来
     */
	public  List<Map> getWorkTimeByCalendar(String areaType, String areaSn,String projectStep) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
        Map map = new HashMap();
        String dbtype = FileUtil.getDBType();
        String sql = "";
        List<Map> resultList;
        //线别
        if("1".equals(areaType)){
        	//获取线体的日历ID
        	List<Map> List = getAreaCa(areaSn, dataAuth,"","");
        	String calendarId="";
			if (List != null && List.size() > 0) {
			 calendarId= List.get(0).get("CALENDAR_ID").toString();// 日历ID 
				
			}
			sql = " SELECT T2.CALENDAR_NAME,\r\n" + 
		          		"       :areaSn AREA_SN,\r\n" + 
		          		"       T1.WORK_CLASS,\r\n" + 
		          		"       T1.WORK_TIME,\r\n" + 
		          		"       to_char(T1.WORK_BEGIN,'yyyy-mm-dd HH24:MI:SS') WORK_BEGIN, \r\n" + 
		          		"	     to_char(T1.WORK_END,'yyyy-mm-dd HH24:MI:SS') WORK_END , \r\n" + 
		          		"       T1.CROSS_DAY\r\n" + 
		          		"  FROM T_CO_CALENDAR_WORKTIME T1\r\n" + 
		          		"  LEFT JOIN T_CO_CALENDAR T2\r\n" + 
		          		"    ON T1.CALENDAR_ID = T2.ID\r\n" + 
		          		" WHERE T2.ID = :calendarId ";
		        map.put("areaSn",areaSn); 
		        map.put("calendarId",calendarId);
		       resultList = ServiceFacade.getDaoSupport().queryForMapList(sql, map);
			
          
        }else if(StringUtils.isBlank(areaType)&&StringUtils.isBlank(areaSn)&&StringUtils.isNotBlank(projectStep)) {
        	if (dbtype.equals("pg")) {
        		sql = "SELECT\r\n" + 
        				"	T2.CALENDAR_NAME,\r\n" + 
        				"	T2.AREA_TYPE,\r\n" + 
        				"	T2.AREA_SN,\r\n" + 
        				"	T1.WORK_CLASS,\r\n" + 
        				"	T1.WORK_TIME,\r\n" + 
        				"	T1.WORK_BEGIN,\r\n" + 
        				"	T1.WORK_END,\r\n" + 
        				"	T1.CROSS_DAY \r\n" + 
        				"FROM\r\n" + 
        				"	T_CO_CALENDAR_WORKTIME T1\r\n" + 
        				"	LEFT JOIN (\r\n" + 
        				"	SELECT\r\n" + 
        				"		* \r\n" + 
        				"	FROM\r\n" + 
        				"		(\r\n" + 
        				"		SELECT T\r\n" + 
        				"			.AREA_SN,\r\n" + 
        				"			CALENDAR_ID,\r\n" + 
        				"			CALENDAR_NAME,\r\n" + 
        				"			T.DATA_AUTH,\r\n" + 
        				"			PRODUCT_STEP,\r\n" + 
        				"			T.AREA_TYPE,\r\n" + 
        				"			ROW_NUMBER () OVER ( PARTITION BY T.AREA_SN ORDER BY T.AREA_TYPE DESC ) RN \r\n" + 
        				"		FROM\r\n" + 
        				"			V_APS_CALENDAR_INFO T \r\n" + 
        				"		WHERE\r\n" + 
        				"			1 = 1 \r\n" + 
        				"			AND T.START_DATE <= CURRENT_DATE \r\n" + 
        				"			AND T.END_DATE >= CURRENT_DATE \r\n" + 
        				"		GROUP BY\r\n" + 
        				"			T.AREA_SN,\r\n" + 
        				"			CALENDAR_ID,\r\n" + 
        				"			CALENDAR_NAME,\r\n" + 
        				"			PRODUCT_STEP,\r\n" + 
        				"			T.AREA_TYPE,\r\n" + 
        				"			T.DATA_AUTH \r\n" + 
        				"		) t3 \r\n" + 
        				"	WHERE\r\n" + 
        				"		RN = 1 \r\n" + 
        				"	) T2 ON T1.CALENDAR_ID = T2.CALENDAR_ID \r\n" + 
        				"WHERE\r\n" + 
        				"	1 = 1 \r\n" + 
        				"	AND T2.PRODUCT_STEP = :project_step \r\n" + 
        				"	AND T2.DATA_AUTH = :dataAuth\r\n" + 
        				"GROUP BY\r\n" + 
        				"	CALENDAR_NAME,\r\n" + 
        				"	WORK_CLASS,\r\n" + 
        				"	WORK_TIME,\r\n" + 
        				"	WORK_BEGIN,\r\n" + 
        				"	WORK_END,\r\n" + 
        				"	AREA_TYPE,\r\n" + 
        				"	AREA_SN,\r\n" + 
        				"	CROSS_DAY \r\n" + 
        				"ORDER BY\r\n" + 
        				"	CALENDAR_NAME,\r\n" + 
        				"	AREA_SN,\r\n" + 
        				"	WORK_BEGIN";
        	} else {
        		sql = " SELECT T2.CALENDAR_NAME,\r\n" + 
        				"       T2.AREA_TYPE,\r\n" + 
        				"       T2.AREA_SN,\r\n" + 
        				"       T1.WORK_CLASS,\r\n" + 
        				"       T1.WORK_TIME,\r\n" + 
        				"       T1.WORK_BEGIN,\r\n" + 
        				"       T1.WORK_END,\r\n" + 
        				"       T1.CROSS_DAY\r\n" + 
        				"  FROM T_CO_CALENDAR_WORKTIME T1\r\n" + 
        				"  LEFT JOIN (SELECT *\r\n" + 
        				"               FROM (SELECT T.AREA_SN,\r\n" + 
        				"                            CALENDAR_ID,\r\n" + 
        				"                            CALENDAR_NAME,\r\n" + 
        				"                            T.DATA_AUTH,\r\n" + 
        				"                            PRODUCT_STEP,\r\n" + 
        				"                            T.AREA_TYPE, ROW_NUMBER() OVER(PARTITION BY T.AREA_SN ORDER BY T.AREA_TYPE DESC) RN\r\n" + 
        				"                       FROM V_APS_CALENDAR_INFO T\r\n" + 
        				"                      WHERE 1 = 1\r\n" + 
        				"                        AND T.START_DATE <= TRUNC(SYSDATE)\r\n" + 
        				"                        AND T.END_DATE >= TRUNC(SYSDATE)\r\n" + 
        				"                      GROUP BY T.AREA_SN,\r\n" + 
        				"                               CALENDAR_ID,\r\n" + 
        				"                               CALENDAR_NAME,\r\n" + 
        				"                               PRODUCT_STEP,\r\n" + 
        				"                               T.AREA_TYPE,\r\n" + 
        				"                               T.DATA_AUTH)\r\n" + 
        				"              WHERE RN = 1) T2\r\n" + 
        				"    ON T1.CALENDAR_ID = T2.CALENDAR_ID\r\n" + 
        				" WHERE 1 = 1\r\n" + 
        				"   AND T2.PRODUCT_STEP = :project_step\r\n" + 
        				"   AND T2.DATA_AUTH = :dataAuth\r\n" + 
        				" GROUP BY CALENDAR_NAME,\r\n" + 
        				"          WORK_CLASS,\r\n" + 
        				"          WORK_TIME,\r\n" + 
        				"          WORK_BEGIN,\r\n" + 
        				"          WORK_END,\r\n" + 
        				"          AREA_TYPE,\r\n" + 
        				"          AREA_SN,\r\n" + 
        				"          CROSS_DAY\r\n" + 
        				" ORDER BY CALENDAR_NAME, AREA_SN, WORK_BEGIN ";
        	}
    	   map.put("project_step",projectStep);
    	   map.put("dataAuth",dataAuth);
           resultList = ServiceFacade.getDaoSupport().queryForMapList(sql, map);
        }else{
        	if (dbtype.equals("pg")) {
        		sql = "WITH TEMP AS (\r\n" + 
        				"	SELECT\r\n" + 
        				"		T2.CALENDAR_NAME,\r\n" + 
        				"		T2.AREA_SN,\r\n" + 
        				"		T1.WORK_CLASS,\r\n" + 
        				"		T1.WORK_TIME,\r\n" + 
        				"		T1.WORK_BEGIN,\r\n" + 
        				"		T1.WORK_END,\r\n" + 
        				"		T1.CROSS_DAY \r\n" + 
        				"	FROM\r\n" + 
        				"		T_CO_CALENDAR_WORKTIME T1\r\n" + 
        				"		LEFT JOIN (\r\n" + 
        				"		SELECT\r\n" + 
        				"			* \r\n" + 
        				"		FROM\r\n" + 
        				"			(\r\n" + 
        				"			SELECT T\r\n" + 
        				"				.AREA_SN,\r\n" + 
        				"				CALENDAR_ID,\r\n" + 
        				"				CALENDAR_NAME,\r\n" + 
        				"				T.DATA_AUTH,\r\n" + 
        				"				PRODUCT_STEP,\r\n" + 
        				"				T.AREA_TYPE,\r\n" + 
        				"				ROW_NUMBER () OVER ( PARTITION BY T.AREA_SN ORDER BY T.AREA_TYPE DESC ) RN \r\n" + 
        				"			FROM\r\n" + 
        				"				V_APS_CALENDAR_INFO T \r\n" + 
        				"			WHERE\r\n" + 
        				"				1 = 1 \r\n" + 
        				"				AND T.START_DATE <= CURRENT_DATE \r\n" + 
        				"				AND T.END_DATE >= CURRENT_DATE \r\n" + 
        				"			GROUP BY\r\n" + 
        				"				T.AREA_SN,\r\n" + 
        				"				CALENDAR_ID,\r\n" + 
        				"				CALENDAR_NAME,\r\n" + 
        				"				PRODUCT_STEP,\r\n" + 
        				"				T.AREA_TYPE,\r\n" + 
        				"				T.DATA_AUTH \r\n" + 
        				"			) t3 \r\n" + 
        				"		WHERE\r\n" + 
        				"			RN = 1 \r\n" + 
        				"		) T2 ON T1.CALENDAR_ID = T2.CALENDAR_ID \r\n" + 
        				"	WHERE\r\n" + 
        				"		T2.AREA_SN = :areaSn \r\n" + 
        				"		OR T2.AREA_SN = ( SELECT PARENT_SN FROM T_CO_AREA WHERE AREA_SN = :areaSn ) \r\n" + 
        				"		OR T2.AREA_SN IN ( SELECT AREA_SN FROM T_CO_AREA WHERE PARENT_SN = :areaSn ) \r\n" + 
        				"		AND T1.DATA_AUTH = :dataAuth \r\n" + 
        				"	) SELECT\r\n" + 
        				"	CALENDAR_NAME,\r\n" + 
        				"	STRING_AGG ( AREA_SN, ',' ORDER BY AREA_SN ) AS AREA_SN,\r\n" + 
        				"	WORK_CLASS,\r\n" + 
        				"	WORK_TIME,\r\n" + 
        				"	WORK_BEGIN,\r\n" + 
        				"	WORK_END \r\n" + 
        				"FROM\r\n" + 
        				"TEMP \r\n" + 
        				"GROUP BY\r\n" + 
        				"	CALENDAR_NAME,\r\n" + 
        				"	WORK_CLASS,\r\n" + 
        				"	WORK_TIME,\r\n" + 
        				"	WORK_BEGIN,\r\n" + 
        				"	WORK_END \r\n" + 
        				"ORDER BY\r\n" + 
        				"	CALENDAR_NAME,\r\n" + 
        				"	WORK_TIME,\r\n" + 
        				"	WORK_BEGIN";
        	} else {
        		sql = " WITH TEMP AS\r\n" + 
        				" (SELECT T2.CALENDAR_NAME,\r\n" + 
        				"         T2.AREA_SN,\r\n" + 
        				"         T1.WORK_CLASS,\r\n" + 
        				"         T1.WORK_TIME,\r\n" + 
        				"         T1.WORK_BEGIN,\r\n" + 
        				"         T1.WORK_END,\r\n" + 
        				"         T1.CROSS_DAY\r\n" + 
        				"    FROM T_CO_CALENDAR_WORKTIME T1\r\n" + 
        				"    LEFT JOIN (SELECT *\r\n" + 
        				"                FROM (SELECT T.AREA_SN,\r\n" + 
        				"                             CALENDAR_ID,\r\n" + 
        				"                             CALENDAR_NAME,\r\n" + 
        				"                             T.DATA_AUTH,\r\n" + 
        				"                             PRODUCT_STEP,\r\n" + 
        				"                             T.AREA_TYPE， ROW_NUMBER() OVER(PARTITION BY T.AREA_SN ORDER BY T.AREA_TYPE DESC) RN\r\n" + 
        				"                        FROM V_APS_CALENDAR_INFO T\r\n" + 
        				"                       WHERE 1 = 1\r\n" + 
        				"                         AND T.START_DATE <= TRUNC(SYSDATE)\r\n" + 
        				"                         AND T.END_DATE >= TRUNC(SYSDATE)\r\n" + 
        				"                       GROUP BY T.AREA_SN,\r\n" + 
        				"                                CALENDAR_ID,\r\n" + 
        				"                                CALENDAR_NAME,\r\n" + 
        				"                                PRODUCT_STEP,\r\n" + 
        				"                                T.AREA_TYPE,\r\n" + 
        				"                                T.DATA_AUTH)\r\n" + 
        				"               WHERE RN = 1) T2\r\n" + 
        				"      ON T1.CALENDAR_ID = T2.CALENDAR_ID\r\n" + 
        				"   WHERE T2.AREA_SN = :areaSn\r\n" + 
        				"      OR T2.AREA_SN =\r\n" + 
        				"         (SELECT PARENT_SN FROM T_CO_AREA WHERE AREA_SN = :areaSn)\r\n" + 
        				"      OR T2.AREA_SN IN\r\n" + 
        				"         (SELECT AREA_SN FROM T_CO_AREA WHERE PARENT_SN = :areaSn)\r\n" + 
        				"     AND T1.DATA_AUTH = :dataAuth)\r\n" + 
        				"SELECT CALENDAR_NAME,\r\n" + 
        				"       LISTAGG(AREA_SN, ',') WITHIN GROUP(ORDER BY AREA_SN) AREA_SN,\r\n" + 
        				"       WORK_CLASS,\r\n" + 
        				"       WORK_TIME,\r\n" + 
        				"       WORK_BEGIN,\r\n" + 
        				"       WORK_END\r\n" + 
        				"  FROM TEMP\r\n" + 
        				" GROUP BY CALENDAR_NAME, WORK_CLASS, WORK_TIME, WORK_BEGIN, WORK_END\r\n" + 
        				" ORDER BY CALENDAR_NAME, WORK_TIME, WORK_BEGIN "; 
        	}
          map.put("areaSn",areaSn);
          map.put("dataAuth",dataAuth);
          resultList = ServiceFacade.getDaoSupport().queryForMapList(sql, map);
        }
		
		return resultList;
	}
	/**
     * @Description: 判断该线体在时间段内是否有配置工厂日历
     * @Param: 线体sn
     * @Param: dataAuth 组织机构
     * @Param: 
     * @Return:  list 获取工厂日历数据
     * @Author: zxm
     * @ChangeLog: 2022-3-25 zxm 创建方法
     */
	public List<Map> getAreaCa(String areaSn,String dataAuth,String startDate,String endDate){
		Map map = new HashMap();
		String sqlWhere="";
		String sql="SELECT AREA_SN,\r\n" + 
		"       PARENT_SN,\r\n" + 
		"       DATA_AUTH,\r\n" + 
		"       CALENDAR_ID,\r\n" + 
		"       CALENDAR_NAME,\r\n" + 
		"       TO_CHAR(START_DATE, 'YYYY-MM-DD') START_DATE,\r\n" + 
		"       TO_CHAR(END_DATE, 'YYYY-MM-DD') END_DATE,\r\n" + 
		"       AREA_TYPE,\r\n" + 
		"       CAL_AREA_SN,\r\n" + 
		"       PRODUCT_STEP\r\n" + 
		"  FROM V_APS_CALENDAR_INFO V1\r\n" + 
		" WHERE DATA_AUTH = :dataAuth \r\n" + 
		"   AND AREA_SN = :areaSn\r\n" ;
		String strOrder=" ORDER BY AREA_TYPE DESC ";
		if (StringUtils.isNotBlank(startDate)) {
			sqlWhere += " AND START_DATE <= TO_DATE(:startDate, 'YYYY-MM-DD') ";
			map.put("startDate", startDate);
		}
		if (StringUtils.isNotBlank(endDate)) {
			sqlWhere += " AND END_DATE >= TO_DATE(:endDate, 'YYYY-MM-DD') ";
			map.put("endDate", endDate);
		} 
			map.put("areaSn", areaSn);
			map.put("dataAuth", dataAuth);
		  
		List<Map> list = ServiceFacade.getDaoSupport().queryForMapList(sql+sqlWhere+strOrder, map);
		return list; 
	}

	/**
	 * @Title 获取停线类型的颜色
	 * @Description 获取停线类型的颜色
	 * @ClassName getStopTypeColor
	 * @Author yy
	 * @ChangeLog: 2021-5-6 yy 创建类
	 */
	public String getStopTypeColor(String stopType) {
		String typeColor = "";
		if (stopType.equals("1")) { // 缺料
			typeColor = "#f4b181";
		} else if (stopType.equals("2")) {// 设备
			typeColor = "#036fba";
		} else if (stopType.equals("3")) {// 人员
			typeColor = "#6e2f9f";
		} else if (stopType.equals("4")) {// 其他
			typeColor = "#EEE685";
		}
		return typeColor;
	}

}
