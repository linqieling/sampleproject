package moredev.productionctrl.packagemanage.productworkreport.service;

import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.buss.base.HttpRequestContext;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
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
import moredev.ldgclass.equipment.GetWorkOrderInfoImpl;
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
import moredev.suhclass.productclass.model.entity.ScFeedingRecordInfo;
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

import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import com.more.fw.common.tools.JsonKit;

@Service 
public class ProductWorkReportServiceImpl extends BaseServiceImpl implements IProductWorkReportService {

	private final Log log = LogFactory.getLog(ProductWorkReportServiceImpl.class);
	private ProductWorkReportDaoImpl productWorkReportDaoImpl = new ProductWorkReportDaoImpl();
	private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();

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
		String pro_sn = "";
		String dataAuth = userPrincipal.getDataAuth();
		Map<String, Object> resMap = new HashMap<String, Object>();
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

				//查询今天批次包装数
				String sql = "select * from t_wip_tracking t1 left join t_co_group t2 on t1.group_code = t2.group_code where " +
						"t2.group_type = '4' AND DATE(t1.create_time) = ? AND pro_sn like '%PC-%' order by t1.create_time DESC limit 1;";
				List <Map<String, Object>>  packList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {LocalDate.now()});

				//截取后五位数
				if (packList.size() != 0) {
					String old_pro_sn = packList.get(0).get("pro_sn").toString();
					int lastFive = Integer.parseInt(old_pro_sn.substring(old_pro_sn.length() - 4));
					String packNum_1 = String.format("%04d", lastFive + 1 % 10000);
					String today = new SimpleDateFormat("yyyyMMdd").format(new Date());
					pro_sn = "PC-" + today + packNum_1;
				} else {
					String newLastFive = "0001";
					String today = new SimpleDateFormat("yyyyMMdd").format(new Date());
					pro_sn = "PC-" + today + newLastFive;
				}

			}

			// 连接器包装条码, group_type为8或9
			if ("8".equals(group_type) || "9".equals(group_type)){
				String okQtyLjq = map.get("okQty").toString();
				String moId = map.get("moId").toString();

				String sqlLjq = "SELECT mo.mo_number, bo.cb_item_code\n" +
						"FROM t_pm_mo_base mo\n" +
						"LEFT JOIN t_co_bom bo on bo.id = mo.model_code_id\n" +
						"WHERE mo.id = ? LIMIT 1";
				Map<String, Object> sqlMap = daoSupport.queryForMap(sqlLjq, new Object[]{moId});

				String lastNumLjq = "001";
				// String moNumberLjq = sqlMap.get("mo_number").toString();
				String itemCodeLjq = sqlMap.get("cb_item_code") != null ? sqlMap.get("cb_item_code").toString() : "";
				
				if (!itemCodeLjq.isEmpty()) {
					sqlLjq = "select pro_sn \n" +
							"from t_wip_tracking t1 \n" +
							"left join t_co_group t2 on t1.group_code = t2.group_code \n" +
							"WHERE DATE(t1.create_time) = ?\n" +
							"AND pro_sn like '%"+itemCodeLjq+"%' order by t1.create_time DESC limit 1;";
					sqlMap = daoSupport.queryForMap(sqlLjq, new Object[]{LocalDate.now()});
					if (sqlMap != null && !sqlMap.isEmpty()){
						String lastProSnLjq = sqlMap.get("pro_sn").toString();
						// 提取流水号，从“21000293 2025.11.10 252-20” 提取 “252”
						lastNumLjq = lastProSnLjq.split(" ")[2].split("-")[0];
						// 增加1
						lastNumLjq = String.format("%03d", Integer.parseInt(lastNumLjq) + 1);
					}
					// 生产时间productDateStrLjq 取现在时间 格式化“yyyy.MM.dd”
					String productDateStrLjq = new SimpleDateFormat("yyyy.MM.dd").format(new Date());
					pro_sn = itemCodeLjq + " " + productDateStrLjq + " " + lastNumLjq + "-" + okQtyLjq;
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
			//关键管控物料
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
				BigDecimal printNum = (null == map.get("printNum").toString() ? new BigDecimal(0) : new BigDecimal(map.get("printNum").toString()));
				BigDecimal okQty = (null == trackingLot.getOkQty() ? new BigDecimal(0) : trackingLot.getOkQty());
				if (okQty.compareTo(BigDecimal.ZERO) > 0){
					okQty = okQty.multiply(printNum);
				}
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
//				ngSn = trackingLot.getProSn()+"-1";
				ngSn = pro_sn+"-1";
				productWorkReportDaoImpl.saveTrackingLot(IdKit.fastSimpleUUID(), dataAuth, DateKit.currentTime(),
						userPrincipal.getUserId(), ngSn, trackingLot.getGroupId(),
						new BigDecimal(0),
						null == trackingLot.getNgQty() ? new BigDecimal(0) : trackingLot.getNgQty(), DateKit.currentTime(),
						trackingLot.getReportUser(),
						null == trackingLot.getWorkTimes() ? new BigDecimal(0) : trackingLot.getWorkTimes(),
						trackingLot.getErrorCode(), trackingLot.getErrorName(), trackingLot.getGroupName(),
						trackingLot.getMoId(),trackingLot.getActualWeight(),trackingLot.getConnectBatch());


				resArr = productWorkReportDaoImpl.scBatchSaveSnAct(dataAuth, ngSn,
						trackingLot.getWorkStationId(), workStationSn, userPrincipal.getLoginName(),
						userPrincipal.getLocale(), moNumber, trackingLot.getNgQty() + "", "Y", trackingLot.getGroupId(),
						trackingLot.getErrorCode(), "", trackingLot.getNgQty() + "", "", "", "");
				res = StrKit.toString(resArr.get("RES"));
				if (res.indexOf("NG") != -1) {
					transactionManager.rollback(transactionStatus);
					return Result.fail(res);
				}

				String ngRemark = map.get("ngRemark").toString();
				//如果存在不良备注 
				if (ngRemark != null && !ngRemark.isEmpty()) {
					String update_ngremark_sql = "";
					update_ngremark_sql = "UPDATE T_WIP_TRACKING SET ng_remark = ? WHERE PRO_SN = ?";
					ServiceFacade.getDaoSupport().executeSQL(update_ngremark_sql, new Object[] { ngRemark, ngSn });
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
						trackingLot.getMoId(),trackingLot.getActualWeight(),trackingLot.getConnectBatch());

				LOGGER.info("qqq22222222222222222222222222222222222222222222dataAuth:"+dataAuth);
				LOGGER.info("qqq33333333333333333333333333333333333333333333pro_sn:"+pro_sn);
				LOGGER.info("qqq33333333333333333333333333333333333333333333getGroupId:"+trackingLot.getGroupId());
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

			//新增工序拆分序号字段,车次码
			//获取当前订单工序个数
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			System.out.print("AAAA1111111111111111111111");
			String sqlCount = "SELECT COUNT(0) FROM t_wip_tracking_lot WHERE mo_id = ? AND group_id = ?";
			int moldCount =  daoSupport.queryForInt(sqlCount, trackingLot.getMoId(), trackingLot.getGroupId());
			System.out.print("AAAA1111111111111111111111");
			System.out.print(moldCount);
			System.out.print("AAAA22222222222222222222222");
			//修改工序拆分序号字段，不良-1
			if (pro_sn != null) {
				String moldUpdate = "UPDATE t_wip_tracking_lot SET split_num = ? WHERE pro_sn = ?";
				daoSupport.executeSQL(moldUpdate, String.valueOf(moldCount), pro_sn);
			}

			if (ngSn != null) {
				String moldUpdate = "UPDATE t_wip_tracking_lot SET split_num = ? WHERE pro_sn = ?";
				daoSupport.executeSQL(moldUpdate, String.valueOf(moldCount - 1), ngSn);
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

		// 调用自动机接口
		postAutoMachineApi(map);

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
	 * 保存物料上料（新）
	 * @param data
	 * @Author: ljl
	 * @ChangeLog: 2025-8-10 ljl 创建方法 
	 * @return
	 */
	public Object saveFeedingInfo(JSONObject data) {
		//数据库事务
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		String res = "";
		try {
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();

			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String dataAuth = userPrincipal.getDataAuth();
			String itemSn = data.optString("itemSn");
			BigDecimal itemQty = null == data.optString("itemQty") ? new BigDecimal(0)
					: new BigDecimal(data.optString("itemQty"));
			String moId = data.optString("moId");
			String workStationId = data.optString("workStationId");



			//判断sn和qty不能为空
			if ((itemSn == null) ) {
				transactionManager.rollback(transactionStatus);
				res = "物料sn不能为空";
				return Result.fail(res);
			}
			if (itemQty.compareTo(BigDecimal.ZERO) <= 0 ) { 
				transactionManager.rollback(transactionStatus);
				res = "物料数量必须大于0";
				return Result.fail(res); 
			}

			//制令单详情
			String mo_base_sql = "SELECT t.*,t2.id as model_id,t3.item_code FROM T_PM_MO_BASE t " +
					"LEFT JOIN T_CO_BOM t2 ON t2.id = t.model_code_id " +
					"LEFT JOIN T_CO_ITEM t3 ON t3.id = t2.item_code_id " +
					"WHERE t.id = ? LIMIT 1";

			List<Map<String, Object>> mo_base = ServiceFacade.getDaoSupport().queryForMapList(mo_base_sql, new Object[]{ moId });

			//制令单产品料号
			String mo_number = mo_base.get(0).get("mo_number").toString();
			String item_code = mo_base.get(0).get("item_code").toString();
			String model_id = mo_base.get(0).get("model_id").toString();
			String area_id = mo_base.get(0).get("area_id").toString();

			LOGGER.info("2025-0810----------------------------");
			LOGGER.info(item_code);
			LOGGER.info("2025-081022222222222222222222222222222222");

			//判读该sn是否在车间仓 item_code
			String stock_info_sql = "SELECT * FROM T_WMS_STOCK_INFO WHERE item_sn = ? AND  status = '2' AND wh_id = 'c78a631625fe4906993cceb9c298c6a5' AND district_id IS NOT NULL";
			List<Map<String, Object>> stock_info = ServiceFacade.getDaoSupport().queryForMapList(stock_info_sql, new Object[]{ itemSn });
			if (stock_info == null || stock_info.size() == 0) {
				transactionManager.rollback(transactionStatus);
				res = "该物料SN不在车间仓";
				return Result.fail(res);
			}

			Map<String, Object> stockMap = stock_info.get(0);
			if (stockMap == null) {
				transactionManager.rollback(transactionStatus);
				return Result.fail("库存记录为空");
			}

			// 上料料号（添加空值判断）
			String feeding_item_code = stockMap.get("item_code") != null ? stockMap.get("item_code").toString() : "";
			String feeding_item_code_id = stockMap.get("item_code_id") != null ? stockMap.get("item_code_id").toString() : "";
			String item_lot = stockMap.get("item_lot") != null ? stockMap.get("item_lot").toString() : "";
			String supplier_id = stockMap.get("supplier_id") != null ? stockMap.get("supplier_id").toString() : "";
			String wh_id = stockMap.get("wh_id") != null ? stockMap.get("wh_id").toString() : "";
			String district_id = stockMap.get("district_id") != null ? stockMap.get("district_id").toString() : "";
			String storage_id = stockMap.get("storage_id") != null ? stockMap.get("storage_id").toString() : "";
			Date product_date = stockMap.get("product_date") instanceof Date ? (Date) stockMap.get("product_date") : null;
			String stock_id = stockMap.get("id") != null ? stockMap.get("id").toString() : "";


			//获取工序信息
			String co_area_sql = "SELECT t.*,t2.id as group_id FROM t_co_area t LEFT JOIN t_co_group t2 ON t.group_code = t2.group_code WHERE t.ID = ? ";
			List<Map<String, Object>> co_area = ServiceFacade.getDaoSupport().queryForMapList(co_area_sql, new Object[]{ workStationId });
			if (co_area == null || co_area.size() == 0) {
				transactionManager.rollback(transactionStatus);
				res = "工序数据错误！";
				return Result.fail(res);
			}
			String group_id = co_area.get(0).get("group_id").toString();

			//假设当前是替代料，获取主料ID
			String item_replace_sql = "SELECT * FROM T_CO_ITEM_REPLACE  WHERE replace_item_id = ?";
			List<Map<String, Object>> item_replace = ServiceFacade.getDaoSupport().queryForMapList(item_replace_sql, new Object[]{ feeding_item_code_id });
			String replace_item_id = "";
			if (item_replace != null && item_replace.size() > 0) {
				replace_item_id = item_replace.get(0).get("main_item_id").toString();
			}

			//判断该sn是否是当前工序管控物料或者替代料
			String co_tech_item_sql = "SELECT t.* FROM T_CO_TECH_ITEM t LEFT JOIN T_CO_TECH_ITEM_SUB t2 ON t2.ti_id = t.id WHERE t.group_id = ? AND t.model_code_id = ? AND (t2.item_code_id = ? OR t2.item_code_id = ?)";
			List<Map<String, Object>> co_tech_item = ServiceFacade.getDaoSupport().queryForMapList(co_tech_item_sql, new Object[]{ group_id, model_id, feeding_item_code_id,  replace_item_id});

			if (co_tech_item == null || co_tech_item.size() == 0) {
				transactionManager.rollback(transactionStatus);
				res = "该物料非管控物料！";
				return Result.fail(res);
			}

			//判断主料还是替代料
			String tech_item_code_id = (co_tech_item != null && !co_tech_item.isEmpty()
					&& co_tech_item.get(0) != null
					&& co_tech_item.get(0).get("item_code_id") != null)
					? co_tech_item.get(0).get("item_code_id").toString()
					: "";
			String item_type = "0";
			if (tech_item_code_id.equals(replace_item_id)) {
				item_type = "1";
			}

			//判断投料数量是否大于库存数量 
			BigDecimal stockItemQty =  new BigDecimal(stock_info.get(0).get("item_qty").toString());;
			if (itemQty.compareTo(stockItemQty) > 0) {
				transactionManager.rollback(transactionStatus);
				res = "投料数量大于库存";
				return Result.fail(res);
			}

			//保存上料信息
			ScFeedingRecordInfo feedingRecordInfo = new ScFeedingRecordInfo();
			feedingRecordInfo.setId(SyncBase.GetUUid());
			feedingRecordInfo.setCreateTime(new Date());
			feedingRecordInfo.setCreateUser(userPrincipal.getUserId());
			feedingRecordInfo.setDataAuth(dataAuth);

			feedingRecordInfo.setMoNumber(mo_number);
			feedingRecordInfo.setItemSn(itemSn);
			feedingRecordInfo.setWorkstionId(workStationId);
			feedingRecordInfo.setAreaId(area_id);
			feedingRecordInfo.setFeedQty(itemQty);
			feedingRecordInfo.setItemCodeId(feeding_item_code_id);
			feedingRecordInfo.setItemLot(item_lot);
			feedingRecordInfo.setSupplierId(supplier_id);
			feedingRecordInfo.setWhId(wh_id);
			feedingRecordInfo.setStorageId(storage_id);
			feedingRecordInfo.setDistrictId(district_id);
			feedingRecordInfo.setProductDate(product_date);
			feedingRecordInfo.setItemType(item_type);
			daoSupport.insert(feedingRecordInfo);


			//更新库存，等于0就删除库存条码T_WMS_STOCK_INFO
			WmsStockInfo wmsStockInfo = new WmsStockInfo();
			if (itemQty.compareTo(stockItemQty) == 0) {
				wmsStockInfo.setId(stock_id);
				daoSupport.delete(wmsStockInfo);
			} else {
				BigDecimal difference = stockItemQty.subtract(itemQty);
				wmsStockInfo.setId(stock_id);
				wmsStockInfo.setItemQty(difference);
				daoSupport.update(wmsStockInfo);
			}

			// 事务提交
			transactionManager.commit(transactionStatus);
			return Result.success("扣料成功");
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			return Result.fail("扣料失敗");
		}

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

	public List<FeedInfoVo> getFeedInfoNew(String workStationId, String moId) {
		List<FeedInfoVo> feedInfoVos = productWorkReportDaoImpl.getFeedInfoNew(workStationId, moId);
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

	/**
	 * 调用自动机接口
	 * @param map
	 * @return
	 */
	public void postAutoMachineApi(Map<String, Object> map) {
		String groupCode = map.get("groupCode").toString();

		// 查询工序名称
		String sql = "SELECT group_name FROM T_CO_GROUP WHERE group_code = ? ";
		Map<String, Object> groupInfo = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] {groupCode});
		String groupName = groupInfo.get("group_name").toString();

		// 工序名称不包含“自动机” 或包含“结束”，则跳过
		if (!groupName.contains("自动机") || groupName.contains("结束")) {
			return;
		}

		// 查询批次信息
		String proSn = map.get("proSn").toString();
		GetWorkOrderInfoImpl getWorkOrderInfoImpl = new GetWorkOrderInfoImpl();
		List<Map<String, Object>> proInfoList = getWorkOrderInfoImpl.getLotInfo(proSn);
		if (proInfoList == null || proInfoList.isEmpty()) {
			return;
		}
		String moNumber = proInfoList.get(0).get("mo_number").toString();
		String proQty = proInfoList.get(0).get("pro_qty").toString();

		// 查询工单信息是否绑定设备
		sql = "SELECT dv.device_sn\n" +
				"FROM t_pm_mo_base mb\n" +
				"LEFT JOIN t_pm_project_base pb ON pb.id = mb.project_id\n" +
				"LEFT JOIN t_co_device dv ON dv.id = pb.prod_device\n" +
				"WHERE mb.mo_number = ? ";
		Map<String, Object> projectDeviceInfo = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] {moNumber});
		if (projectDeviceInfo == null || projectDeviceInfo.isEmpty()) {
			return;
		}
		if (projectDeviceInfo.get("device_sn")==null) {
			return;
		}
		String deviceIp = projectDeviceInfo.get("device_sn").toString();


		// 查询工单信息
		List<Map<String, Object>> projectInfoList = getWorkOrderInfoImpl.getProjectList(moNumber);
		if (projectInfoList == null || projectInfoList.isEmpty()) {
			return;
		}
		Map<String, Object> projectInfo = projectInfoList.get(0);
		String itemCode = projectInfo.get("item_code").toString();
		String project_no = projectInfo.get("project_no").toString();

		Integer methodNo = getWorkOrderInfoImpl.getItemZdjMethod(project_no);
//		if (methodNo == -1) {
//			return;
//		}
		projectInfo.put("method_no",methodNo);

		List<Map<String, Object>> techItemList = getWorkOrderInfoImpl.getTechItemInfo(moNumber,groupCode);
		List<Map<String, Object>> moldList = getWorkOrderInfoImpl.getMoldList(itemCode);
		techItemList.addAll(moldList);

		projectInfo.put("plan_qty",proQty);
		projectInfo.put("techItemList",techItemList);
		projectInfo.put("lot_no",proSn);



		List<Integer> stationList = getKeyWorkStationInfo(deviceIp);
		projectInfo.put("station_no",stationList);

		CloseableHttpClient httpClient = HttpClientBuilder.create().build();
		String url = "http://"+deviceIp+":3333/Common/ReceiveWorkInfo";
		HttpPost httpPost = new HttpPost(url);
		CloseableHttpResponse response = null;

		try {
			httpPost.addHeader("Content-Type", "application/json; charset=utf-8");
			httpPost.addHeader("Accept", "application/json");

			// 参数转 JSON 格式
			String json = JsonKit.toJson(projectInfo);

			// 设置超时配置
			RequestConfig requestConfig = RequestConfig.custom()
					.setConnectTimeout(5000)    // 连接超时5秒
					.setSocketTimeout(10000)    // 响应超时10秒
					.build();
			httpPost.setConfig(requestConfig);

			StringEntity stringEntity = new StringEntity(json, "UTF-8");
			stringEntity.setContentEncoding("UTF-8");
			httpPost.setEntity(stringEntity);
			response = httpClient.execute(httpPost);

			//响应结果
			HttpEntity entity = response.getEntity();
			String resp = EntityUtils.toString(entity, "UTF-8");
			log.info("[博之旺工单下发请求]-json："+json);
			log.info("[博之旺工单下发请求]-resp："+resp);

		} catch (Exception e) {
			// 关键：捕获HTTP请求所有异常，仅记录日志，不抛出
			log.info("[博之旺工单下发请求]第三方URL请求失败" + e.getMessage(), e);
		} finally {
			// 安全关闭资源，避免泄漏
			if (response != null) {
				try { response.close(); } catch (Exception e) { log.info("关闭响应失败", e); }
			}
			if (httpClient != null) {
				try { httpClient.close(); } catch (Exception e) { log.info("关闭HttpClient失败", e); }
			}
		}
	}

	/**
	 * 查询设备关键工站
	 * @param deviceSn
	 * @return
	 */
	public List<Integer> getKeyWorkStationInfo(String deviceSn) {
		String sql = "SELECT zw.work_code\n" +
				"FROM t_co_device dv\n" +
				"LEFT JOIN t_sc_zdjwork_em zw on zw.zdj_id = dv.id\n" +
				"WHERE dv.device_sn = ?\n" +
				"AND zw.is_keywork = '是'\n" +
				"ORDER BY zw.work_code";
		List<Map<String, Object>> workStationList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{deviceSn});

		List<Integer> stationList = new ArrayList<>();
		if (workStationList == null || workStationList.isEmpty()) {
			stationList.add(1);
			return stationList;
		}
		for (Map<String, Object> map : workStationList) {
			stationList.add(Integer.parseInt(map.get("work_code").toString()));
		}
		return stationList;
	}

}
