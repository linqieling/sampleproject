package moredev.suhclass.gatherinfo.web.controller;

import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.log.BussLogger;
import moredev.productionctrl.packagemanage.productworkreport.dao.ProductWorkReportDaoImpl;
import moredev.productionctrl.packagemanage.productworkreport.model.entity.WipTrackingLot;
import moredev.suhclass.productclass.model.entity.ScEmBadLog;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.apache.kafka.common.protocol.types.Field;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import com.more.fw.api.result.Result;
import sync.SyncBase;
import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author 林茄玲
 * 2025-08-19
 */
@RestController
@RequestMapping("/webmvc/api/test")
public class TestController {

	private static final Logger LOGGER = LoggerFactory.getLogger(TestController.class);

	/**
	* 测试请求 
	* @return
	*/
	@PostMapping("/testSave")
	@ResponseBody
	public Object testSave(@RequestBody Map<String, Object> map) {
		try {
			String dataId = "f3e446147da34f8685d03d380620e756";
			LOGGER.info("[测试请求]-11111111111111111："+dataId);
			String sql = "SELECT * FROM T_QM_FAI_DOC_INFO WHERE id = ?";
			List<Map<String, Object>> qmFaiDocInfoList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {dataId});
			LOGGER.info("[测试请求]-222222222222："+qmFaiDocInfoList);
			if (qmFaiDocInfoList != null && qmFaiDocInfoList.size() > 0) {
				String moNumber = qmFaiDocInfoList.get(0).get("mo_number").toString();
				String workStationid = qmFaiDocInfoList.get(0).get("workstation_id").toString();
				String sql1 = "SELECT * FROM T_WIP_TRACKING WHERE mo_number = ? AND work_stationid= ? ";
				List<Map<String, Object>> wipTrackingList = ServiceFacade.getDaoSupport().queryForMapList(sql1, new Object[] {moNumber, workStationid});
				LOGGER.info("[测试请求]-333333333333："+wipTrackingList);
				if (wipTrackingList != null && wipTrackingList.size() > 0 && wipTrackingList.get(0).get("device_code") != null) {

					CloseableHttpClient httpClient = HttpClientBuilder.create().build();
					Map<String, Object> params = new HashMap<String, Object>();
					String flag = "1";
					int flagNum = (!"1".equals(flag) || !equals(flag)) ? 2 : Integer.parseInt(flag);
					params.put("Status", flagNum);
					params.put("Msg", "检验完成");

					String device_code = wipTrackingList.get(0).get("device_code").toString();

					LOGGER.info("[测试请求]-4444444444："+device_code);

					String url = "http://"+device_code+":3333/Common/ReceiverCheck";
					LOGGER.info("[测试请求]-555555555："+url);
					//		HttpPost httpPost = new HttpPost("http://192.168.20.250:3333/Common/ReceiverCheck");
					HttpPost httpPost = new HttpPost(url);
					httpPost.addHeader("Content-Type", "application/json; charset=utf-8");
					httpPost.addHeader("Accept", "application/json");
					// 参数转 JSON 格式
					String json = JsonKit.toJson(params);

					StringEntity stringEntity = new StringEntity(json, "UTF-8");
					stringEntity.setContentEncoding("UTF-8");
					httpPost.setEntity(stringEntity);
					CloseableHttpResponse response = httpClient.execute(httpPost);
					//响应结果
					HttpEntity entity = response.getEntity();
					String resp = EntityUtils.toString(entity, "UTF-8");
					BussLogger.productInfo(this.getClass(), json);
					BussLogger.productInfo(this.getClass(), resp);
//					return resp;
				}
			}
		}catch(Exception e) {
			return "数据错误";
		}



		return 11;











//		Map<String, Object> resMap = new HashMap<String, Object>();
//		String emSn = map.get("content").toString();
//
////		String emSn = "SN-FK0-0GAC-00AY5-001-20250808-HR21964";
//		String testResult = "NG";//OK或者NG
//		//判断sn是否制令单,并查询上一道工序的信息
//		String sql = "SELECT t1.id,t2.mo_id,t2.pro_sn,t3.mo_number,t3.model_code_id,t4.group_code,t4.pro_qty,t4.repair_status,t4.next_group_code,t5.tech_id,t5.group_real_seq,t5.tech_id " +
//				"FROM T_SC_EM_PRINT t1 " +
//				"LEFT JOIN T_WIP_TRACKING_LOT t2 on t2.pro_sn = t1.batch_no " +
//				"LEFT JOIN t_pm_mo_base t3 on t2.mo_id = t3.id " +
//				"LEFT JOIN t_wip_tracking t4 on t2.pro_sn = t4.pro_sn " +
//				"LEFT JOIN t_co_technics_route_group t5 on t5.tech_id = t3.tech_id and t5.group_code = t4.group_code " +
//				"where t1.em_sn = ?";
//
//		List<Map<String, Object>> scEmList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {emSn});
//
//		LOGGER.info("[拆分保存报工]-11111111111111111");
//		LOGGER.info("[拆分保存报工]  ---------------------------------scEmList："+scEmList);
//		if (scEmList != null && scEmList.size() > 0 && scEmList.get(0).get("mo_id") != null) {
//			//获取当前工序信息 group_id,area_id,area_sn
//			BigDecimal groupRealSeqBigDecimal = (BigDecimal) scEmList.get(0).get("group_real_seq");
//			int group_real_seq = groupRealSeqBigDecimal.intValue() + 1;
//			String tech_id = (String) scEmList.get(0).get("tech_id");
//			String sql1 = "SELECT t1.id as group_id,t1.group_code,t2.id as area_id,t2.area_sn " +
//					"FROM t_co_technics_route_group t1 " +
//					"LEFT JOIN t_co_area t2 on t1.group_code = t2.group_code " +
//					"where t1.group_real_seq = ? AND t1.tech_id = ?";
//			List<Map<String, Object>> groupList = ServiceFacade.getDaoSupport().queryForMapList(sql1, new Object[] {group_real_seq, tech_id});
//
//			String group_id = (String) groupList.get(0).get("group_id");
//			String area_id = (String) groupList.get(0).get("area_id");
//			String area_sn = (String) groupList.get(0).get("area_sn");
//			String group_code = (String) groupList.get(0).get("group_code");
//
//			//如果监测结果是ok，并且已过站，重复电测的不继续过站
//			String sql2 = "SELECT * FROM t_wip_tracking WHERE pro_sn = ? AND group_code = ? AND ng_qty = 0";
//			List<Map<String, Object>> wipLotList = ServiceFacade.getDaoSupport().queryForMapList(sql2, new Object[] {emSn, group_code});
//			if (wipLotList == null || wipLotList.size() == 0) {
//				singlePassProcess(emSn, testResult, scEmList, group_id, area_id, area_sn);
//			}
//
//		}

//		return Result.success(1111);
	}

	/**
	 * @param sn
	 * @param testResult
	 * @param list
	 * @return
	 */
	public Map<String, Object> singlePassProcess(String sn,String testResult, List<Map<String,Object>> list, String group_id, String area_id, String area_sn) {
		LOGGER.info("[拆分保存报工]-222222222222");
		//判断是否不良重新测
		String sql = "SELECT count(1) FROM t_wip_tracking WHERE pro_sn = ? AND repair_status = '1' AND ng_qty > 0 ";
		int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{ sn });
		LOGGER.info("[拆分保存报工]-"+count);
		if (count > 0 && testResult.equals("OK")) {
			//自动维修，记录维修信息修改不良状态
			ScEmBadLog emBadLog = new ScEmBadLog();
			emBadLog.setId(SyncBase.GetUUid());
			emBadLog.setDeptId("5f374e50f4b14de2b43227335901bbf2");
			emBadLog.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
			emBadLog.setCreateTime(new Date());
			emBadLog.setDataAuth("FA174AFF136D496A87B65443D22357E3");
			emBadLog.setDataVersion(0L);
			emBadLog.setMoNumber(String.valueOf(list.get(0).get("mo_number")));
			emBadLog.setProSn(sn);
			emBadLog.setProQty(String.valueOf(list.get(0).get("pro_qty")));
			emBadLog.setProStatus(String.valueOf(list.get(0).get("repair_status")));
			emBadLog.setWorkStationid(area_id);
			emBadLog.setWorkStationsn(area_sn);
			emBadLog.setErrerCode("dc");
			emBadLog.setModelCodeId(String.valueOf(list.get(0).get("model_code_id")));
			ServiceFacade.getDaoSupport().insert(emBadLog);

			//删除待维修记录并将状态改回正常
			sql = "UPDATE t_wip_tracking SET pro_qty = 1,error_flag='0',repair_status='-1',ng_qty = 0 WHERE pro_sn = ? ";
			ServiceFacade.getDaoSupport().executeSQL(sql,new Object[]{ sn });
		}

		//测试后自动过站
		WipTrackingLot lot = new WipTrackingLot();
		lot.setMoId(String.valueOf(list.get(0).get("mo_id")));
		lot.setGroupId(group_id);
		lot.setGroupName(String.valueOf(list.get(0).get("group_name")));
		lot.setWorkStationId(area_id);
		lot.setProSn(sn);
		lot.setReportUser("92cb9e0ea164219de0530c05a0bec331");
		lot.setWorkTimes(new BigDecimal("0"));
		if (testResult.equals("NG")){
			lot.setErrorCode("dc");
			lot.setErrorName("电测不良");
			lot.setNgQty(new BigDecimal("1"));
			lot.setOkQty(new BigDecimal("0"));
		}else {
			lot.setOkQty(new BigDecimal("1"));
		}
		return saveTrackingLot(lot);

	}

	/**
	 * 保存过站信息
	 * @param trackingLot
	 * @return
	 */
	public Map<String,Object> saveTrackingLot(WipTrackingLot trackingLot) {
		LOGGER.info("[保存电测-汇博-过站] ------》 进入过站方法"); 

		Map<String,Object> resultMap = new HashMap<>();
		ProductWorkReportDaoImpl productWorkReportDaoImpl = new ProductWorkReportDaoImpl();

		String dataAuth = "FA174AFF136D496A87B65443D22357E3";
		Map<String, Object> resMap = new HashMap<String, Object>();

		// 校验总数量不能超过前道工序报工良品总数量 
		Map<String, Object> groupMap = productWorkReportDaoImpl.getGroupInfo(trackingLot.getMoId(),
				trackingLot.getGroupId(), dataAuth, trackingLot.getWorkStationId());
		LOGGER.info("[拆分保存报工]  55555555555555555--------------------------------groupMap："+groupMap); 

		if (groupMap == null || groupMap.size() == 0) {
			LOGGER.info("[保存电测-汇博-过站] ------》 所选工作中心不属于当前制令单线别！"); 
			resultMap.put("code","-1");
			resultMap.put("msg","所选工作中心不属于当前制令单线别"); 
			return resultMap;
		} else {
			LOGGER.info("[保存电测-汇博-过站] ------》 所选工作中心属于当前制令单线别！");
		}
		// 获取当前工序已过站数量
		BigDecimal scQtyTotal = new BigDecimal(0);
		Map<String, Object> sMap = null;
		sMap = productWorkReportDaoImpl.getPassQtyTotal(trackingLot.getMoId(), trackingLot.getGroupId(), dataAuth);
		if (sMap != null && !sMap.isEmpty()) {
			scQtyTotal = null == sMap.get("PASS_QTY") ? new BigDecimal(0)
					: new BigDecimal(sMap.get("PASS_QTY").toString());
		}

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

			resultMap.put("code","-1");
			resultMap.put("msg","当前工序过站数之和大于上一工序良品数之和"+ lastOkQtyTotal + "//" + scQtyTotal);
			return resultMap;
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
		Map<String, Object> resArr = productWorkReportDaoImpl.scBatchSaveSnAct(dataAuth, trackingLot.getProSn(),
				trackingLot.getWorkStationId(), workStationSn, "admin",
				"zh_CN", moNumber, trackingLot.getOkQty() + "", "Y", trackingLot.getGroupId(),
				trackingLot.getErrorCode(), "", trackingLot.getNgQty() + "", "", "", "");
		String res = StrKit.toString(resArr.get("RES"));
		LOGGER.info("[保存电测-汇博-过站] ------》 {} res："+res);
		if (res.indexOf("NG") != -1) {
			resultMap.put("code","-1");
			resultMap.put("msg",res);
			return resultMap;
		}

		resultMap.put("code","1");
		resultMap.put("msg","过站成功");
		return resultMap;


	}
}
