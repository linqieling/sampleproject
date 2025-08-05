package moredev.productionctrl.packagemanage.productworkreport.service;

import com.more.fw.api.buss.base.HttpRequestContext;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.*;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import com.more.mes.base.customer.func.CustomerInsertHandler;
import com.more.mes.util.log.BussLogger;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.datacenter.production.model.entity.WipStationItem;
import moredev.mesinfo.productionplan.productiontasks.model.vo.EsopInfoVo;
import moredev.mesinfo.productionplan.productiontasks.model.vo.PmProjectDetailVo;
import moredev.mesinfo.productionplan.productiontasks.model.vo.ProcessPassVo;
import moredev.mjlife.mjinfo.model.entity.MjInfo;
import moredev.productionctrl.packagemanage.dataacqusitionproject.model.entity.CoTechDcItemSub;
import moredev.productionctrl.packagemanage.productworkreport.dao.ProductWorkReportDaoImpl;
import moredev.productionctrl.packagemanage.productworkreport.model.entity.WipTrackingLot;
import moredev.productionctrl.packagemanage.productworkreport.model.vo.FeedInfoVo;
import moredev.productionctrl.packagemanage.productworkreport.model.vo.MoInfoVo;
import moredev.productionctrl.packagemanage.productworkreport.model.vo.UpFileVo;
import moredev.suhclass.equipment.model.entity.CoMoldOnlin;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import sync.SyncBase;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.*;

@Service
public class ProductWorkReportServiceImpl extends BaseServiceImpl implements IProductWorkReportService {

	private final Log log = LogFactory.getLog(ProductWorkReportServiceImpl.class);
	private ProductWorkReportDaoImpl productWorkReportDaoImpl = new ProductWorkReportDaoImpl();

	@Override
	public Object getGroupInfo(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String moId = data.optString("moId");
		List<Map<String, Object>> groupList = productWorkReportDaoImpl.getGroupInfo(moId, userPrincipal.getDataAuth());
		if (StrKit.isNotBlank(groupList) && groupList.size() > 0) {
			for (Map<String, Object> groupMap : groupList) {
				String groupId = groupMap.get("GROUP_ID").toString();
				List<Map<String, Object>> userWorkList = productWorkReportDaoImpl.getUserWork(userPrincipal.getUserId(),
						null, groupId, userPrincipal.getDataAuth());
				if (StrKit.isNotBlank(userWorkList) && userWorkList.size() > 0) {
					groupMap.put("haveCompetence", "Y");
				} else {
					groupMap.put("haveCompetence", "N");
				}
//				List<Map<String,Object>> userWorkListByUser = productWorkReportDaoImpl.getUserWork(userPrincipal.getUserId(), null, groupId, userPrincipal.getDataAuth());
//				if(StrKit.isNotBlank(userWorkListByUser) && userWorkListByUser.size()>0) {
//					if(userWorkListByUser.size()>1) {
//						List<Map<String,Object>> userWorkListByUserAndMoId = productWorkReportDaoImpl.getUserWork(userPrincipal.getUserId(), moId, groupId, userPrincipal.getDataAuth());
//						if(StrKit.isNotBlank(userWorkListByUserAndMoId) && userWorkListByUserAndMoId.size()>0) {
//							groupMap.put("WORK_STATION_ID", userWorkListByUserAndMoId.get(0).get("WORK_STATION_ID"));
//						}else {
//							groupMap.put("WORK_STATION_ID", userWorkListByUser.get(0).get("WORK_STATION_ID"));
//						}
//					}else {
//						groupMap.put("WORK_STATION_ID", userWorkListByUser.get(0).get("WORK_STATION_ID"));
//					}
//				}else {
//					List<Map<String,Object>> userWorkListByMoId = productWorkReportDaoImpl.getUserWork(null, moId, groupId, userPrincipal.getDataAuth());
//					if(StrKit.isNotBlank(userWorkListByMoId) && userWorkListByMoId.size()>0) {
//						groupMap.put("WORK_STATION_ID", userWorkListByMoId.get(0).get("WORK_STATION_ID"));
//					}else {
//						List<Map<String,Object>> userWorkList = productWorkReportDaoImpl.getUserWork(null, null, groupId, userPrincipal.getDataAuth());
//						groupMap.put("WORK_STATION_ID", userWorkList.get(0).get("WORK_STATION_ID"));
//					}
//				}

			}
		}
		return Result.success(groupList);
	}

	@Override
	public Object getUserWork(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String moId = data.optString("moId");
		String groupId = data.optString("groupId");
		List<Map<String, Object>> userWorkListByUserAndMoId = productWorkReportDaoImpl
				.getUserWork(userPrincipal.getUserId(), moId, groupId, userPrincipal.getDataAuth());
		userWorkListByUserAndMoId = ServiceFacade.getDaoSupport().convertMapKey(userWorkListByUserAndMoId,
				MapKeyCaseType.UPPER);
		if (StrKit.isNotBlank(userWorkListByUserAndMoId) && userWorkListByUserAndMoId.size() > 0) {
			return Result.success(userWorkListByUserAndMoId.get(0));
		} else {
			return Result.fail("无法找到对应工作中心，请联系管理员确认用户是否具备对应工作中心权限！");
		}

//		List<Map<String, Object>> userWorkListByUser = productWorkReportDaoImpl.getUserWork(userPrincipal.getUserId(),
//				null, groupId, userPrincipal.getDataAuth());
//		userWorkListByUser = ServiceFacade.getDaoSupport().convertMapKey(userWorkListByUser, MapKeyCaseType.UPPER);
//		if (StrKit.isNotBlank(userWorkListByUser) && userWorkListByUser.size() > 0) {
//			if (userWorkListByUser.size() > 1) {
//				List<Map<String, Object>> userWorkListByUserAndMoId = productWorkReportDaoImpl
//						.getUserWork(userPrincipal.getUserId(), moId, groupId, userPrincipal.getDataAuth());
//				userWorkListByUserAndMoId = ServiceFacade.getDaoSupport().convertMapKey(userWorkListByUserAndMoId, MapKeyCaseType.UPPER);
//				if (StrKit.isNotBlank(userWorkListByUserAndMoId) && userWorkListByUserAndMoId.size() > 0) {
//					return Result.success(userWorkListByUserAndMoId.get(0));
//				} else {
//					return Result.success(userWorkListByUser.get(0));
//				}
//			} else {
//				return Result.success(userWorkListByUser.get(0));
//			}
//		} else {
//			List<Map<String, Object>> userWorkListByMoId = productWorkReportDaoImpl.getUserWork(null, moId, groupId,
//					userPrincipal.getDataAuth());
//			userWorkListByMoId = ServiceFacade.getDaoSupport().convertMapKey(userWorkListByMoId, MapKeyCaseType.UPPER);
//			if (StrKit.isNotBlank(userWorkListByMoId) && userWorkListByMoId.size() > 0) {
//				return Result.success(userWorkListByMoId.get(0));
//			} else {
//				List<Map<String, Object>> userWorkList = productWorkReportDaoImpl.getUserWork(null, null, groupId,
//						userPrincipal.getDataAuth());
//				userWorkList = ServiceFacade.getDaoSupport().convertMapKey(userWorkList, MapKeyCaseType.UPPER);
//				return Result.success(userWorkList);
//			}
//		}
	}

	/**
	 * @Description: 新增产品报工批次信息
	 * @Param: userPrincipal 用户信息
	 * @Param: map 前端请求信息
	 * @Return: Object 返回结果 
	 * @Author: csj
	 * @ChangeLog: 2023-3-27 csj 创建方法 
	 */
	public Object saveTrackingLot(UserPrincipal userPrincipal, Map<String, Object> map) {
		// 数据库事务 
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		WipTrackingLot trackingLot = null;
		String dataAuth = userPrincipal.getDataAuth();
		Map<String, Object> resMap = new HashMap<String, Object>();
		String pro_sn = "";
		try {
			pro_sn = String.valueOf(map.get("proSn"));
			String group_type = String.valueOf(map.get("groupType"));

			//中末批次包装流水号-每天重置排序更新
			if ("4".equals(group_type) ) {
				//查询今天包装数 
//				String sql = "select COUNT(*) from t_wip_tracking t1 left join t_co_group t2 on t1.group_code = t2.group_code where t2.group_type = '4' AND DATE(t1.create_time) = ?";
//				int packNum = ServiceFacade.getDaoSupport().queryForInt(sql, LocalDate.now() ) + 1;
//				String packNum_1 = String.format("%05d", packNum % 100000);
//				String today = new SimpleDateFormat("yyyyMMdd").format(new Date());
//				pro_sn = "PC-" + today + packNum_1;

				//查询今天包装数  
				String sql = "select * from t_wip_tracking t1 left join t_co_group t2 on t1.group_code = t2.group_code where " +
						"t2.group_type = '4' AND DATE(t1.create_time) = ? order by t1.create_time DESC limit 1;";
				List <Map<String, Object>>  packList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {LocalDate.now()});

				//截取后五位数
				if (packList.size() != 0) {
					String old_pro_sn = packList.get(0).get("pro_sn").toString();
					int lastFive = Integer.parseInt(old_pro_sn.substring(old_pro_sn.length() - 5));
					String packNum_1 = String.format("%05d", lastFive + 1 % 100000);
					String today = new SimpleDateFormat("yyyyMMdd").format(new Date());
					pro_sn = "PC-" + today + packNum_1;
				} else {
					String newLastFive = "00001";
					String today = new SimpleDateFormat("yyyyMMdd").format(new Date());
					pro_sn = "PC-" + today + newLastFive;
				}

			}
			
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();
			trackingLot = JsonKit.fromJsonI18n(JsonKit.toJson(map), WipTrackingLot.class);


//			PmMoOnline pmMoOnline = productWorkReportDaoImpl.getMoOnlineInfo(trackingLot.getMoId());
//			if (null == pmMoOnline) {
//				transactionManager.rollback(transactionStatus);
//				return Result.fail(ServiceFacade.getMessageSource().getProText("当前制令单不在线，无法报工！", "default_module"));
//			}
 			String groupCode = map.get("groupCode").toString();
			//是否开启模具校验
			CoGroup group = productWorkReportDaoImpl.getIsMold(groupCode,trackingLot.getDataAuth());
			String isPrint = "N";
			String groupType = "0";
			if (null != group) {
				if ("Y".equals(group.getIsmold())){
					int count = productWorkReportDaoImpl.getMoldOnlineInfo(trackingLot.getMoId(),trackingLot.getWorkStationId());
					if (count == 0) {
						transactionManager.rollback(transactionStatus);
						return Result.fail(ServiceFacade.getMessageSource().getProText("当前工序未有模具，无法报工！", "default_module"));
					}
					System.out.println("111111111111111111111111");
					System.out.println(trackingLot.getMoId());
					System.out.println(trackingLot.getWorkStationId());
					//获取上线模具扣减寿命
					List<Map<String,Object>> moldList = productWorkReportDaoImpl.getOnLineMoldInfo(trackingLot.getMoId(),trackingLot.getWorkStationId());
					for (Map<String, Object> mold : moldList) {
						System.out.println("22222222222222222222222222"); 
						System.out.println(mold.get("mold_no").toString());
						System.out.println(Float.parseFloat(mold.get("holenumber").toString()));
						System.out.println(Float.parseFloat(mold.get("diecasting_num").toString()));

						String moldNo = mold.get("mold_no").toString();
						float holeNumber = Float.parseFloat(mold.get("holenumber").toString());
						float diecastingNum = Float.parseFloat(mold.get("diecasting_num").toString());
						float num = trackingLot.getOkQty().intValue()/holeNumber*diecastingNum; //本次过站数/模具穴位*压铸次数
						System.out.println(moldNo);
						System.out.println(num);
						productWorkReportDaoImpl.updateMoldLifeNum(moldNo,num);
						System.out.println("3333333333333333333333333333");
					}
				}

				if ("Y".equals(group.getIsprint())){
					isPrint = "Y";
				}

				groupType = group.getGroupType();

 			}
//				//关键管控物料
//			List<Map<String,Object>> techItem = productWorkReportDaoImpl.getTechItemItem(trackingLot.getMoId(),group.getId());
//			//开启关键物料管控
//			if (!techItem.isEmpty() && techItem.size() > 0){
//				//获取投料信息
//				List<Map<String,Object>> feedingRecordInfoList = productWorkReportDaoImpl.getFeedRecordInfo(trackingLot.getMoId(),trackingLot.getWorkStationId());
//				if (feedingRecordInfoList.isEmpty()){
//					transactionManager.rollback(transactionStatus);
//					return Result.fail(ServiceFacade.getMessageSource().getProText("当前工序还未上料，请先上料！", "default_module"));
//				}
//				if (techItem.size()>feedingRecordInfoList.size()){
//					// 提取 techItem 中的所有 ID
//					Set<String> techItemIds = new HashSet<>();
//					for (Map<String, Object> item : techItem) {
//						Object idObj = item.get("id");
//						if (idObj != null) {
//							techItemIds.add(idObj.toString());
//						}
//					}
//
//					// 提取 feedingRecordInfoList 中的所有 ID
//					Set<String> feedingRecordIds = new HashSet<>();
//					for (Map<String, Object> record : feedingRecordInfoList) {
//						Object idObj = record.get("item_code_id");
//						if (idObj != null) {
//							feedingRecordIds.add(idObj.toString());
//						}
//					}
//
//					// 计算 techItemIds 中存在但 feedingRecordIds 中不存在的 ID
//					techItemIds.removeAll(feedingRecordIds);
//					transactionManager.rollback(transactionStatus);
//					return Result.fail(ServiceFacade.getMessageSource().getProText("当前工序未全部上料，请检查上料信息！", "default_module"));
//				}
//			}
			// 非投入站 后道工序报工需要校验总数量不能超过前道工序报工良品总数量
			Map<String, Object> groupMap = productWorkReportDaoImpl.getGroupInfo(trackingLot.getMoId(),
					trackingLot.getGroupId(), dataAuth, trackingLot.getWorkStationId());
			String isInput = "Y";
			String isEndput = "Y";
 			if (groupMap != null) {
				isInput = groupMap.get("START_FLAG") != null ? StrKit.toString(groupMap.get("START_FLAG")) : "";
				isEndput = groupMap.get("END_FLAG") != null ? StrKit.toString(groupMap.get("END_FLAG")) : "";
			} else {
				transactionManager.rollback(transactionStatus);
				return Result.fail(ServiceFacade.getMessageSource().getProText("所选工作中心不属于当前制令单线别", "default_module"));
			}
			// 获取当前工序已过站数量
			BigDecimal scQtyTotal = new BigDecimal(0);
			Map<String, Object> sMap = null;
			sMap = productWorkReportDaoImpl.getPassQtyTotal(trackingLot.getMoId(), trackingLot.getGroupId(), dataAuth);
			if (sMap != null && !sMap.isEmpty()) {
				scQtyTotal = null == sMap.get("PASS_QTY") ? new BigDecimal(0)
						: new BigDecimal(sMap.get("PASS_QTY").toString());
			}

			if (!"Y".equals(isInput)) {
				BigDecimal lastOkQtyTotal = new BigDecimal(0);
				scQtyTotal = scQtyTotal
						.add((null == trackingLot.getOkQty() ? new BigDecimal(0) : trackingLot.getOkQty())
								.add(null == trackingLot.getNgQty() ? new BigDecimal(0) : trackingLot.getNgQty()));
				sMap = productWorkReportDaoImpl.getlastOkQtyTotal(trackingLot.getMoId(), trackingLot.getGroupId(),
						dataAuth);
				if (sMap != null && !sMap.isEmpty()) {
					lastOkQtyTotal = null == sMap.get("TOTAL_QTY") ? new BigDecimal(0)
							: new BigDecimal(sMap.get("TOTAL_QTY").toString());
				}
				BigDecimal tempNum = lastOkQtyTotal.subtract(scQtyTotal);
				if (tempNum.compareTo(new BigDecimal(0)) == -1) {
					transactionManager.rollback(transactionStatus);
					return Result
							.fail(ServiceFacade.getMessageSource().getProText("当前工序过站数之和大于上一工序良品数之和", "default_module")
									+ lastOkQtyTotal + "//" + scQtyTotal);
				}
			} else {
				// 投入站校验投入数是否大于制令单计划数
				// 获取制令单计划数
				BigDecimal okQty = (null == trackingLot.getOkQty() ? new BigDecimal(0) : trackingLot.getOkQty());
				BigDecimal ngQty = null == trackingLot.getNgQty() ? new BigDecimal(0) : trackingLot.getNgQty();
				scQtyTotal = scQtyTotal.add(okQty).add(ngQty);
				BigDecimal moPlanQty = new BigDecimal(0);
				sMap = productWorkReportDaoImpl.getMoPlanQty(trackingLot.getMoId(), dataAuth);
				if (sMap != null && !sMap.isEmpty()) {
					moPlanQty = null == sMap.get("PLAN_QTY") ? new BigDecimal(0)
							: new BigDecimal(sMap.get("PLAN_QTY").toString());
				}
				BigDecimal tempNum = moPlanQty.subtract(scQtyTotal);
				if (tempNum.compareTo(new BigDecimal(0)) == -1) {
					transactionManager.rollback(transactionStatus);
					return Result.fail(ServiceFacade.getMessageSource().getProText("投入数大于制令单计划数", "default_module"));
				}
			}

			// 保存过站信息
			sMap = productWorkReportDaoImpl.getMoInfo(trackingLot.getMoId(), dataAuth);
			String moNumber = "";
			if (sMap != null && !sMap.isEmpty()) {
				moNumber = null == sMap.get("MO_NUMBER") ? "" : sMap.get("MO_NUMBER").toString();
			}
			sMap = productWorkReportDaoImpl.getAreaInfo(trackingLot.getWorkStationId(), dataAuth);
			String workStationSn = "";
			if (sMap != null && !sMap.isEmpty()) {
				workStationSn = null == sMap.get("AREA_SN") ? "" : sMap.get("AREA_SN").toString();
			}
			Map<String, Object> resArr = new HashMap<>();
			String res = "";
			String ngSn = "";
			//存在ng数量打印两张条码
			if (trackingLot.getNgQty() != null && trackingLot.getNgQty().compareTo(BigDecimal.ZERO) != 0){
				ngSn = pro_sn +"-1";
				productWorkReportDaoImpl.saveTrackingLot(IdKit.fastSimpleUUID(), dataAuth, DateKit.currentTime(),
						userPrincipal.getUserId(), ngSn, trackingLot.getGroupId(),
						new BigDecimal(0),
						null == trackingLot.getNgQty() ? new BigDecimal(0) : trackingLot.getNgQty(), DateKit.currentTime(),
						trackingLot.getReportUser(),
						null == trackingLot.getWorkTimes() ? new BigDecimal(0) : trackingLot.getWorkTimes(),
						trackingLot.getErrorCode(), trackingLot.getErrorName(), trackingLot.getGroupName(),
						trackingLot.getMoId(),trackingLot.getActualWeight());

				resArr = productWorkReportDaoImpl.scBatchSaveSnAct(dataAuth, ngSn,
						trackingLot.getWorkStationId(), workStationSn, userPrincipal.getLoginName(),
						userPrincipal.getLocale(), moNumber, trackingLot.getNgQty() + "", "Y", trackingLot.getGroupId(),
						trackingLot.getErrorCode(), "", trackingLot.getNgQty() + "", "", "", "");
				res = StrKit.toString(resArr.get("RES"));
				if (res.indexOf("NG") != -1) {
					transactionManager.rollback(transactionStatus);
					return Result.fail(res);
				}

			}
			//良品数量不等于0
			if (trackingLot.getOkQty() != null && trackingLot.getOkQty().compareTo(BigDecimal.ZERO) != 0){
				productWorkReportDaoImpl.saveTrackingLot(IdKit.fastSimpleUUID(), dataAuth, DateKit.currentTime(),
						userPrincipal.getUserId(), pro_sn, trackingLot.getGroupId(),
						null == trackingLot.getOkQty() ? new BigDecimal(0) : trackingLot.getOkQty(),
						new BigDecimal(0), DateKit.currentTime(),
						trackingLot.getReportUser(),
						null == trackingLot.getWorkTimes() ? new BigDecimal(0) : trackingLot.getWorkTimes(),
						trackingLot.getErrorCode(), trackingLot.getErrorName(), trackingLot.getGroupName(),
						trackingLot.getMoId(),trackingLot.getActualWeight());

				resArr = productWorkReportDaoImpl.scBatchSaveSnAct(dataAuth, pro_sn,
						trackingLot.getWorkStationId(), workStationSn, userPrincipal.getLoginName(),
						userPrincipal.getLocale(), moNumber, trackingLot.getOkQty() + "", "Y", trackingLot.getGroupId(),
						"", "", "0" + "", "", "", "");
				res = StrKit.toString(resArr.get("RES"));
				if (res.indexOf("NG") != -1) {
					transactionManager.rollback(transactionStatus);
					return Result.fail(res);
				}
			}
			//当前工序良品不良品总过战数
			int sumQty = 0;
			List<Map<String, Object>> infoVos = productWorkReportDaoImpl.getGroupInfo(trackingLot.getMoId(),
					userPrincipal.getDataAuth());
			if (StrKit.isNotBlank(infoVos) && infoVos.size() > 0) {
				for (Map<String, Object> groupMap2 : infoVos) {
					String groupId = groupMap2.get("GROUP_ID").toString();
					String fGroupCode = groupMap2.get("GROUP_CODE").toString();
					List<Map<String, Object>> userWorkList = productWorkReportDaoImpl
							.getUserWork(userPrincipal.getUserId(), null, groupId, userPrincipal.getDataAuth());
					if (StrKit.isNotBlank(userWorkList) && userWorkList.size() > 0) {
						groupMap2.put("haveCompetence", "Y");
					} else {
						groupMap2.put("haveCompetence", "N");
					}

					if (fGroupCode.equals(groupCode)){
						String okQty = groupMap2.get("OK_QTY").toString();
						String ngQty = groupMap2.get("NG_QTY").toString();
						sumQty = Integer.parseInt(okQty) + Integer.parseInt(ngQty);
					}
				}
			}
			// 获取投入，产出数
			String inputQty = "";
			String outputQty = "";
			sMap = productWorkReportDaoImpl.getMoInfo(trackingLot.getMoId(), dataAuth);
			if (sMap != null && !sMap.isEmpty()) {
				inputQty = null == sMap.get("INPUT_QTY") ? "" : sMap.get("INPUT_QTY").toString();
				outputQty = null == sMap.get("OUTPUT_QTY") ? "" : sMap.get("OUTPUT_QTY").toString();
				int planQty = Integer.parseInt(sMap.get("plan_qty").toString());
				//过站数已满足计划数。自动结束模具
				if (sumQty == planQty){
					//当前工序存在上线模具
					if (productWorkReportDaoImpl.getMoldIsOnLineByCode(sMap.get("MO_NUMBER").toString(),groupCode) > 0){
						//结束模具
						System.out.println("进入打印1111111111111111111111111111111");
						System.out.println(sMap.get("MO_NUMBER").toString());
						System.out.println(groupCode);
						if (productWorkReportDaoImpl.getMoldIsEndLineByCode(sMap.get("MO_NUMBER").toString(),groupCode) == 0){
							res = "自动下线模具失败";
							transactionManager.rollback(transactionStatus);
							return Result.fail(res);
						}
					}

				}
			}
			// 事务提交
			transactionManager.commit(transactionStatus);

			resMap.put("infoVos", infoVos);
			resMap.put("inputQty", inputQty);
			resMap.put("outputQty", outputQty);
			resMap.put("isInput", isInput);
			resMap.put("isEndput", isEndput);
			resMap.put("proSn", pro_sn);
			resMap.put("ngSn", ngSn);
			resMap.put("groupType", groupType);
			resMap.put("isPrint", isPrint);
		} catch (Exception e) {
			log.info("[批次报工]：————————————————————————————————————》"+ SyncBase.printError(e));
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}
		resMap.put("msg", ServiceFacade.getMessageSource().getProText("保存成功", "default_module"));
		return Result.success(resMap);
		// return Result.success(ServiceFacade.getMessageSource().getProText("保存成功",
		// "default_module"));


	}


	/**
	 * @Description: 获取物料作业信息
	 * @Param: userPrincipal 用户信息
	 * @Param: map 前端请求信息
	 * @Return: Object 返回结果
	 * @Author: csj
	 * @ChangeLog: 2023-3-27 csj 创建方法
	 */
	public List<Map<String, Object>> getWipStationItemList(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String moNumber = data.optString("moNumber");
		String workStationId = data.optString("workStationId");
		String actionType = data.optString("actionType");
		List<Map<String, Object>> resList = productWorkReportDaoImpl.getWipStationItemList(moNumber, workStationId,
				userPrincipal.getDataAuth(), actionType);
		return MapKeyToUpperCase.upperCaseMapList(resList);
	}

	/**
	 * @Description: 保存下料信息
	 * @Param: userPrincipal 用户信息
	 * @Param: map 前端请求信息
	 * @Return: Object 返回结果
	 * @Author: csj
	 * @ChangeLog: 2023-3-27 csj 创建方法
	 */
	public Object saveBlankingInfo(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String itemId = data.optString("itemId");
		String res = saveBlankingInfo(itemId);
		if (res.indexOf("NG") != -1) {
			return Result.fail(res);
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("下料成功", "default_module"));
	}

	/**
	 * @Description: 保存下料信息
	 * @Param: userPrincipal 用户信息
	 * @Param: map 前端请求信息
	 * @Return: Object 返回结果
	 * @Author: csj
	 * @ChangeLog: 2023-3-27 csj 创建方法
	 */
	public Object saveBlankingList(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String itemIdStr = data.optString("itemIds");
		String[] itemIds = null;
		String res = "";
		if (itemIdStr != null && !StrKit.isBlank(itemIdStr)) {
			itemIds = itemIdStr.split(",", -1);
		}
		List<String> errRes = new ArrayList<String>();
		if (itemIds != null) {
			Map<String, List<WipStationItem>> xlMap = productWorkReportDaoImpl.getWipStationItemMap(itemIds);
			if (null != xlMap) {
				Set<String> keySet = xlMap.keySet();
				for (String key : keySet) {
					boolean flag = false;
					List<WipStationItem> list = xlMap.get(key);
					for (int i = 0; i < list.size(); i++) {
						WipStationItem wipStationItem = list.get(i);
						if (flag) {
							// 之前的料下料失败，本分组中的后续下料则直接失败
							errRes.add(wipStationItem.getItemSn() + ":前料失败,自动跳过！");
							continue;
						}
						res = saveBlankingInfo(wipStationItem.getId());
						if (res.indexOf("NG") != -1) {
							errRes.add(wipStationItem.getItemSn() + ":" + res);
							flag = true;
						}
					}
				}
			}
		} else {
			return Result.fail(ServiceFacade.getMessageSource().getProText("下料失败：选中数据不能为空！", "default_module"));
		}
		if (errRes.isEmpty()) {
			return Result.success(ServiceFacade.getMessageSource().getProText("下料成功", "default_module"));
		} else {
			if (errRes.size() == itemIds.length) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("下料失败:", "default_module")
						+ StrKit.join(";", errRes));
			} else {
				return Result.fail(ServiceFacade.getMessageSource().getProText("部分料下料失败:", "default_module")
						+ StrKit.join(";", errRes));
			}
		}

	}

	public String saveBlankingInfo(String itemId) {
		String res = "";
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		try {
			// 获取物料作业信息
			String workStationId = "";
			String workStationSn = "";
			String itemSn = "";
			Map<String, Object> map = productWorkReportDaoImpl.getWipStationItem(itemId);
			if (map != null) {
				workStationId = map.get("WORKSTATION_ID") != null ? StrKit.toString(map.get("WORKSTATION_ID")) : "";
				workStationSn = map.get("WORKSTATION_SN") != null ? StrKit.toString(map.get("WORKSTATION_SN")) : "";
				itemSn = map.get("ITEM_SN") != null ? StrKit.toString(map.get("ITEM_SN")) : "";

			}
			String itemCode = "";
			String itemCodeId = "";
			String areaSn = "";
			String moNumber = "";
			String proFace = "";
			String mark = "";
			String trackType = "";
			BussLogger.productInfo(this.getClass(), "workStationId ----------:" + workStationId);
			status = transactionManager.getTransaction();
			Object[] result = productWorkReportDaoImpl.xlCheckMaterial(dataAuth, itemSn, workStationId,
					userPrincipal.getLocale());
			if (result != null) {
				res = StrKit.toString(result[8]);
				if (res.indexOf("NG") != -1) {
					transactionManager.rollback(status);
				} else {
					itemCode = result[0] != null ? StrKit.toString(result[0]) : "";
					itemCodeId = result[1] != null ? StrKit.toString(result[1]) : "";
					areaSn = result[2] != null ? StrKit.toString(result[2]) : "";
					moNumber = result[3] != null ? StrKit.toString(result[3]) : "";
					proFace = result[4] != null ? StrKit.toString(result[4]) : "";
					mark = result[5] != null ? StrKit.toString(result[5]) : "";
					trackType = result[6] != null ? StrKit.toString(result[6]) : "";
					Map<String, Object> resArr = productWorkReportDaoImpl.xlSaveInfo(dataAuth, mark, areaSn, "", "",
							itemSn, itemCode, itemCodeId, moNumber, proFace, "", userPrincipal.getLoginName(),
							trackType, userPrincipal.getLocale(), workStationSn, workStationId, "", "", null);
					res = StrKit.toString(resArr.get("RES"));
					if (!"OK".equalsIgnoreCase(res)) {
						// if (resString.startsWith("NG:"))
						transactionManager.rollback(status);
					} else {
						transactionManager.commit(status);
					}
				}
			}
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(status);
			res = "NG";
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}
		return res;
	}

	/**
	 * @Description: 保存投料信息
	 * @Param: userPrincipal 用户信息
	 * @Param: map 前端请求信息
	 * @Return: Object 返回结果
	 * @Author: csj
	 * @ChangeLog: 2023-3-27 csj 创建方法
	 */
	public Object saveReleaseInfo(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String itemSn = data.optString("itemSn");
		BigDecimal itemQty = null == data.optString("itemQty") ? new BigDecimal(0)
				: new BigDecimal(data.optString("itemQty"));
		String moId = data.optString("moId");
		String moNo = data.optString("moNo");
		String workStationId = data.optString("workStationId");
		String mLot = data.optString("mLot");
		String res = saveReleaseInfo(itemSn, itemQty, moId, moNo, workStationId, mLot);
		if (res.indexOf("NG") != -1) {
			return Result.fail(res);
		}
		return Result.success(res);
	}

	public String saveReleaseInfo(String itemSn, BigDecimal itemQty, String moId, String moNo, String workStationId,
			String mLot) {
		String res = "";
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		try {
			// 获取物料作业信息
			String workStationSn = "";
			String groupId = "";
			Map<String, Object> map = productWorkReportDaoImpl.getWipStationSn(workStationId);
			if (map != null) {
				workStationSn = map.get("AREA_SN") != null ? StrKit.toString(map.get("AREA_SN")) : "";
				groupId = map.get("GROUP_ID") != null ? StrKit.toString(map.get("GROUP_ID")) : "";
			}
			String itemCode = "";
			String itemCodeId = "";
			status = transactionManager.getTransaction();
			Object[] result = productWorkReportDaoImpl.dipTlCheckItem(dataAuth, itemSn, moNo, workStationId,
					userPrincipal.getLocale());
			if (result != null) {
				res = StrKit.toString(result[5]);
				if (res.indexOf("NG") != -1) {
					transactionManager.rollback(status);
				} else {
					itemCode = result[0] != null ? StrKit.toString(result[0]) : "";
					itemCodeId = result[1] != null ? StrKit.toString(result[1]) : "";
					String resMsg = productWorkReportDaoImpl.checkMsdMaterial(itemCodeId, itemSn, dataAuth);
					if (StrKit.isNotBlank(resMsg)) {
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), resMsg);
					}
					resMsg = productWorkReportDaoImpl.checkMaterialIsExpair(itemSn, dataAuth);
					if (StrKit.isNotBlank(resMsg)) {
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), resMsg);
					}
					result = productWorkReportDaoImpl.dipTlSaveItem(dataAuth, itemSn, itemCodeId, itemCodeId, mLot,
							itemQty + "", workStationId, workStationSn, moNo, userPrincipal.getLocale(),
							userPrincipal.getLoginName(), "DIPTL001", "");
					if (result != null) {
						res = StrKit.toString(result[0]);
						if (res.indexOf("NG") != -1) {
							transactionManager.rollback(status);
						} else {
							transactionManager.commit(status);
						}
					}
				}
			}
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(status);
			res = "NG";
			BussLogger.productInfo(this.getClass(), BussLogger.getStackMsg(e));
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.toString());
		}
		return res;
	}

	/**
	 * 保存模具上线信息
	 * @param data
	 * @return
	 */
	public Object saveMoldInfo(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String moldNo = data.optString("moldNo");
		String moNumber = data.optString("moNumber");
		String workStationId = data.optString("workStationId");
		String groupName = data.optString("groupName");
		String groupCode = data.optString("groupCode");
		//是否已存在上线模具
		if(productWorkReportDaoImpl.getMoldIsOnLine(moNumber,workStationId) > 0){
			return Result.fail("该工序已使用模具，如需更换模具请先下线！");
		}
		List<MjInfo> mjList = productWorkReportDaoImpl.getMoldListByNo(moldNo);
		if (mjList.isEmpty()){
			return Result.fail("模具信息不存在，请确认模具是否存在！");
		}
		if (!"2".equals(mjList.get(0).getStatus())){
			return Result.fail("模具状态不是：'在库'，不能上线！");
		}
		if(null == mjList.get(0).getLastLifeNum()) {
			mjList.get(0).setLastLifeNum(new BigDecimal("0"));
		}
		if (mjList.get(0).getLastLifeNum().intValue() < 0){
			return Result.fail("模具寿命已消耗完毕不能再上线！");
		}
		//上线模具是否为绑定模具
		int count = productWorkReportDaoImpl.getIsProductModel(moldNo,moNumber);
		if (count == 0){
			return Result.fail("该模具不是产品模具里配置的模具，请检查！");
		}
		List<CoMoldOnlin> list = productWorkReportDaoImpl.getMoldOnlineByNo(moldNo);
//		if (!list.isEmpty() && list.size() > 0 ){
//			return Result.fail("模具已在制令单："+list.get(0).getMoNumber()+"下的工序："+list.get(0).getGroupName()+"上线，请先下线再上线！");
//		}
		String res = productWorkReportDaoImpl.saveMoldInfo(userPrincipal,moldNo,moNumber,workStationId,groupName,groupCode);
		if (res.indexOf("NG") != -1) {
			return Result.fail(res);
		}
		return Result.success(res);
	}

	/**
	 * 根据叫料信息生成调拨单
	 * @param data
	 * @return
	 */
	public Object saveItemCreateAllot(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		return null;
	}

	/**
	 * 模具下线
	 * @param data
	 * @return
	 */
	public Object moldOffline(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String id = data.optString("id");
		String res = productWorkReportDaoImpl.offline(userPrincipal,id);
		if (res.indexOf("NG") != -1) {
			return Result.fail(res);
		}
		return Result.success(res);
	}

	/**
	 * @Description: 根据制令单ID获取工单bom信息
	 * @Param: userPrincipal 用户信息
	 * @Param: map 前端请求信息
	 * @Return: Object 返回结果
	 * @Author: csj
	 * @ChangeLog: 2023-3-27 csj 创建方法
	 */
	public List<PmProjectDetailVo> getBomList(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String moNumberId = data.optString("moNumberId");
		List<PmProjectDetailVo> resList = productWorkReportDaoImpl.getBomListByMoId(moNumberId);
		return resList;
	}

	public List<MjInfo> getMjList(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String moldNo = data.optString("moldNo");
		List<MjInfo> resList = productWorkReportDaoImpl.getMoldListByNo(moldNo);
		return resList;
	}


	public List<CoItem> getItemList(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String itemCode = data.optString("itemCode");
		String itemSn = data.optString("itemSn");
		List<CoItem> resList = productWorkReportDaoImpl.getItemListByNo(itemCode,itemSn);
		return resList;
	}

	public List<CoTechDcItemSub> getCraftParamList(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String moNumberId = data.optString("moNumberId");
		String workStationId = data.optString("workStationId");
		List<CoTechDcItemSub> resList = productWorkReportDaoImpl.getCraftParamListByMoId(moNumberId,workStationId);
		return resList;
	}

	public List<CoMoldOnlin> getMoldOnLineList(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String moNumber = data.optString("moNumber");
		String workStationId = data.optString("workStationId");
		List<CoMoldOnlin> resList = productWorkReportDaoImpl.getMoldOnLineList(moNumber,workStationId);
		return resList;
	}

	public List<MjInfo> getProductMold(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String modelCode = data.optString("modelCode");
		List<MjInfo> resList = productWorkReportDaoImpl.getProductMold(modelCode);
		return resList;
	}

	/**
	 * @Description: 根据制令单ID获取ESOP信息
	 * @Param: userPrincipal 用户信息
	 * @Param: map 前端请求信息
	 * @Return: Object 返回结果
	 * @Author: csj
	 * @ChangeLog: 2023-3-27 csj 创建方法
	 */
	public Object getEsopInfoList(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		HttpRequestContext context = HttpRequestContextHolder.getHttpRequestContext();
		String fullPath = context.getRequest().getScheme() + "://" + context.getRequest().getServerName() + ":"
				+ context.getRequest().getServerPort();
		String moNumberId = data.optString("moNumberId");
		String groupId = data.optString("groupId");
		List<EsopInfoVo> resList = productWorkReportDaoImpl.getEsopInfoByMoId(moNumberId, groupId);
		Map<String, Object> resMap = new HashMap<String, Object>();
		if (CollKit.isNotEmpty(resList)) {
			List<UpFileVo> pdfList = new ArrayList<UpFileVo>();
			List<UpFileVo> imageList = new ArrayList<UpFileVo>();
			List<UpFileVo> videoList = new ArrayList<UpFileVo>();
			for (EsopInfoVo infoVo : resList) {
				List<String> groupIdList = infoVo.getAnnex();
				for (int i = 0; i < groupIdList.size(); i++) {
					List<UpFileVo> fileList = productWorkReportDaoImpl.getFileInfoList(groupIdList.get(i));
					for (UpFileVo upFileVo : fileList) {
						// .doc,.docx,.xls,.xlsx,.ppt,.pptx,.mp4,.jpg,.pdf
						String fileFormat = FileKit.getSuffix(upFileVo.getUrl());
						String filePath = ServiceFacade.getStorageService().getOpenFileUrl(upFileVo.getUrl());
						upFileVo.setUrl(FilePathKit.join(fullPath, filePath));
						if (fileFormat.equals("mp4")) {
							videoList.add(upFileVo);
						} else if (fileFormat.equals("jpg")) {
							imageList.add(upFileVo);
						} else if (fileFormat.equals("pdf")) {
							pdfList.add(upFileVo);
						}

					}
				}

			}
			resMap.put("pdf", pdfList);
			resMap.put("image", imageList);
			resMap.put("video", videoList);
		}
		return Result.success(resMap);
	}

	/**
	 * @Description: 根据制令单ID获取工艺信息
	 * @Param: userPrincipal 用户信息
	 * @Param: map 前端请求信息
	 * @Return: Object 返回结果
	 * @Author: csj
	 * @ChangeLog: 2023-3-27 csj 创建方法
	 */
	public Map<String, Object> getTechPhotoInit(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		HttpRequestContext context = HttpRequestContextHolder.getHttpRequestContext();
		String moNumberId = data.optString("moNumberId");
		Map<String, Object> resMap = null;
		String fullPath = context.getRequest().getScheme() + "://" + context.getRequest().getServerName() + ":"
				+ context.getRequest().getServerPort();
		if (StrKit.isNotBlank(moNumberId)) {
			resMap = productWorkReportDaoImpl.getTechPhotoByMoId(moNumberId);
			if (resMap != null && !resMap.isEmpty()) {
				fullPath = fullPath + "/";
				String photoUrl = resMap.get("TECHNICS_IMG") != null ? StrKit.toString(resMap.get("TECHNICS_IMG")) : "";
				photoUrl = ServiceFacade.getStorageService().getOpenFileUrl(photoUrl);
				resMap.put("TECHNICS_IMG", fullPath + photoUrl);
			}
		}
		return resMap;
	}

	/**
	 * @Description: 投料获取物料数量
	 * @Param: userPrincipal 用户信息
	 * @Param: map 前端请求信息
	 * @Return: Object 返回结果
	 * @Author: csj
	 * @ChangeLog: 2023-3-27 csj 创建方法
	 */
	public Map<String, Object> getItemQty(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		HttpRequestContext context = HttpRequestContextHolder.getHttpRequestContext();
		String itemSn = data.optString("itemSn");
		String moNo = data.optString("moNo");
		String workStationId = data.optString("workStationId");
		String moId = data.optString("moId");
		String dataAuth = userPrincipal.getDataAuth();
		Map<String, Object> resMap = new HashMap<String, Object>();
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction();
			String res = "";
			Object[] result = productWorkReportDaoImpl.dipTlCheckItem(dataAuth, itemSn, moNo, workStationId,
					userPrincipal.getLocale());
			if (result != null) {
				res = StrKit.toString(result[5]);
				if (res.indexOf("NG") != -1) {
					resMap.put("RES", res);
					transactionManager.rollback(status);
				} else {
					transactionManager.commit(status);
					BigDecimal itemQty = new BigDecimal(0);
					itemQty = null == result[3] ? new BigDecimal(0) : new BigDecimal(result[3].toString());
					resMap.put("RES", "OK");
					resMap.put("ITEM_QTY", itemQty);
					resMap.put("M_IS_MIDITEM", StrKit.toString(result[4]));
				}
			}
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(status);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}
		return resMap;
	}

	/**
	 * @Description: 修改是否使用标志
	 * @Param: userPrincipal 用户信息
	 * @Param: map 前端请求信息
	 * @Return: Object 返回结果
	 * @Author: csj
	 * @ChangeLog: 2023-3-27 csj 创建方法
	 */
	public Object editIsScUseFlag(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String isScUse = data.optString("isScUse");
		String dataId = data.optString("dataId");
		try {
			productWorkReportDaoImpl.editIsScUseFlag(isScUse, userPrincipal.getUserId(), dataId);
		} catch (Exception e) {
			// 事务回滚
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("修改成功", "default_module"));
	}

	public List<Map<String, Object>> getWipStationItemListNoLog(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String moNumber = data.optString("moNumber");
		String workStationId = data.optString("workStationId");
		String actionType = data.optString("actionType");
		List<Map<String, Object>> resList = productWorkReportDaoImpl.getWipStationItemListNoLog(moNumber, workStationId,
				userPrincipal.getDataAuth(), actionType);
		return MapKeyToUpperCase.upperCaseMapList(resList);
	}

	public List<Map<String, Object>> getKeypSnInfoList(JSONObject data) {
		String proSn = data.optString("proSn");
		String groupId = data.optString("groupId");
		String moNumberId = data.optString("moNumberId");
		String modelCodeId = data.optString("modelCodeId");
		Map<String, Map<String, Object>> keypSnTemplate = productWorkReportDaoImpl.getKeypSnTemplateList(modelCodeId,
				groupId, moNumberId);
		Map<String, Map<String, Object>> lastKeypSnTemplate = new LinkedHashMap<String, Map<String, Object>>();
		lastKeypSnTemplate.putAll(keypSnTemplate);
		List<Map<String, Object>> keypSnList = productWorkReportDaoImpl.getKeypSnList(groupId, moNumberId, proSn);
		List<Map<String, Object>> resMapList = new ArrayList<Map<String, Object>>();
		for (Map<String, Object> map : keypSnList) {
			String itemCodeId = StrKit.toString(map.get("ITEM_CODE_ID"));
			if(!keypSnTemplate.containsKey(itemCodeId)) {
				continue;
			}
			Map<String, Object> tmpMap = keypSnTemplate.get(itemCodeId);
			Map<String, Object> resMap = new LinkedHashMap<String, Object>(); 
			resMap.put("keypSn", map.get("KEYP_SN"));
			resMap.put("itemCode", tmpMap.get("ITEM_CODE"));
			resMap.put("itemName", tmpMap.get("ITEM_NAME"));
			resMap.put("itemSpec", tmpMap.get("ITEM_SPEC"));
			BigDecimal keypQty = NumberKit.toBigDecimal(map.get("KEYP_QTY").toString());
			BigDecimal controlQty = NumberKit.toBigDecimal(tmpMap.get("CONTROL_QTY").toString());
			resMap.put("keypQty", keypQty + "/" + controlQty);
			if (keypQty.compareTo(controlQty) < 0) {
				resMap.put("assySeq", tmpMap.get("ASSY_SEQ"));
				resMap.put("tipsMsg", tmpMap.get("TIPS_MSG"));
			}
			resMap.put("keypTime", map.get("KEYP_TIME"));
			resMap.put("operationUser", map.get("OPERATION_USER"));
			resMapList.add(resMap);
			lastKeypSnTemplate.remove(itemCodeId);
		}
		Set<String> keySet = lastKeypSnTemplate.keySet();
		for (String key : keySet) {
			Map<String, Object> tmpMap = lastKeypSnTemplate.get(key);
			Map<String, Object> resMap = new LinkedHashMap<String, Object>();
			resMap.put("itemCode", tmpMap.get("ITEM_CODE"));
			resMap.put("itemName", tmpMap.get("ITEM_NAME"));
			resMap.put("itemSpec", tmpMap.get("ITEM_SPEC"));
			resMap.put("keypQty", BigDecimal.ZERO + "/" + tmpMap.get("CONTROL_QTY"));
			// 蔡仁雄，bug：36434，添加管控提示信息
			resMap.put("tipsMsg", tmpMap.get("TIPS_MSG"));
			resMap.put("assySeq", tmpMap.get("ASSY_SEQ"));
			resMapList.add(resMap);
		}
		BussLogger.productInfo(this.getClass(), resMapList);
		return resMapList;
	}

	public MoInfoVo getMoInfoByAreaId(JSONObject data) {
		String areaId = data.optString("areaId");
		return productWorkReportDaoImpl.getMoInfoByAreaId(areaId);
	}

	public List<FeedInfoVo> getFeedInfo(String workStationId, String moId) {
		List<FeedInfoVo> feedInfoVos = productWorkReportDaoImpl.getFeedInfo(workStationId, moId);
		return feedInfoVos;
	}

	private static final Logger LOGGER = LoggerFactory.getLogger(CustomerInsertHandler.class);

	/**
	 * 中末过站获取当前工序列表
	 * @param data
	 * @return
	 */
	public List<ProcessPassVo> getProcessPass(JSONObject data) {
		LOGGER.info("[lql工序过站信息] 进入接口，参数信息 -1111111111111111111111111111111》");
		String moNumber = data.optString("moNumber");
		String groupCode = data.optString("groupCode");
		LOGGER.info("22222222222222222222222222222222222222222222"+moNumber);
		LOGGER.info("33333333333333333333333333333333333333333333"+groupCode);
		List<ProcessPassVo> ProcessPassVos = productWorkReportDaoImpl.getProcessPass(moNumber, groupCode);

		return ProcessPassVos;
	}

}
