package moredev.ldgclass.equipment;

import moredev.productionctrl.packagemanage.productworkreport.dao.ProductWorkReportDaoImpl;
import moredev.productionctrl.packagemanage.productworkreport.model.entity.WipTrackingLot;
import moredev.suhpack.SaveElectricalMeasurementImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Result;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import moredev.ldgclass.equipment.model.entity.ScBzwStationData;
import moredev.ldgclass.equipment.model.entity.ScZdjEm;
import sync.SyncBase;

import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import com.more.fw.common.tools.JsonKit;

import java.math.BigDecimal;
import java.util.*;
/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author 李帝光
 * 2025-08-19
 */
@RestController
public class SaveAutoEquipmentDataImpl implements IHttpService<Object> {
	Logger logger = LoggerFactory.getLogger(this.getClass());

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String dataList = context.parseRequestBodyAsJson();
//		logger.info("[保存自动机信息接口] 进入接口，参数信息 ---------------》" + dataList);
		JSONObject jsonObject = JSONObject.parseObject(dataList);
		//检测类型
		String emType = String.valueOf(jsonObject.getString("EmType"));
		if ("1".equals(emType)) {
			resultMap = saveBzwAutoEquipmentInfo(jsonObject);
		}
//		logger.info("[保存自动机信息接口] 返回信息 ------------------》" + resultMap);

		return Result.success(resultMap);
	}

	/**
	 * 博之旺自动机
	 *
	 * @param jsonObject
	 * @return
	 */
	private Map<String, Object> saveBzwAutoEquipmentInfo(JSONObject jsonObject){
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String lotNo = jsonObject.getString("LotNo");
		String snCode = jsonObject.getString("SnCode");
		String deviceNo = jsonObject.getString("device_no");
		String checkResult = jsonObject.getString("CheckResult").toUpperCase();

		// 检查批次号是否为空
		if (lotNo == null || lotNo.isEmpty()) {
			resultMap.put("code","2");
			resultMap.put("msg","批次号不能为空");
			return resultMap;
		}

		// 获取制令单号
		List<Map<String, Object>> lotInfoList = getLotInfo(lotNo);
		if (lotInfoList.isEmpty()) {
			resultMap.put("code", "2");
			resultMap.put("msg", "批次号不存在或已关结！");
			return resultMap;
		}
		String moNo = String.valueOf(lotInfoList.get(0).get("mo_number"));
		String groupCode = String.valueOf(lotInfoList.get(0).get("group_code"));
		String techId = String.valueOf(lotInfoList.get(0).get("tech_id"));
		String moId = String.valueOf(lotInfoList.get(0).get("mo_id"));

		// 查询下一个工序
		String sql = "SELECT group_code, group_name, id group_id\n" +
				"FROM t_co_technics_route_group\n" +
				"WHERE tech_id = ?\n" +
				"AND group_real_seq >(\n" +
				"\tSELECT group_real_seq \n" +
				"\tFROM t_co_technics_route_group\n" +
				"\tWHERE tech_id = ?\n" +
				"\tAND group_code = ?\n" +
				")\n" +
				"ORDER BY group_real_seq LIMIT 1";

		Map<String, Object> sqlMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{techId, techId, groupCode});
		if (sqlMap == null || sqlMap.isEmpty()) {

			resultMap.put("code", "1");
			resultMap.put("msg", "保存成功！");
			return resultMap;
//			resultMap.put("code","2");
//			resultMap.put("msg","下一个工序不存在");
//			return resultMap;
		}
		String nextGroupCode = String.valueOf(sqlMap.get("group_code"));
		String nextGroupId = String.valueOf(sqlMap.get("group_id"));
		String nextGroupName = String.valueOf(sqlMap.get("group_name"));

		// 检查设备号是否为空
		if (deviceNo == null || deviceNo.isEmpty()) {
			resultMap.put("code","2");
			resultMap.put("msg","设备号不能为空");
			return resultMap;
		}
		String resMsg;
//		// 校验设备绑定的工序是否与批次号工序一致
//		deviceNo = "博之旺-"+deviceNo;
//		resMsg = checkDeviceGroup(deviceNo, groupCode);
//		if (!resMsg.isEmpty()) {
//			resultMap.put("code", "2");
//			resultMap.put("msg", resMsg);
//			return resultMap;
//		}

		// 校验snCode是否重复
		resMsg = checkSnCode(snCode, lotNo);
		if (!resMsg.isEmpty()) {
			resultMap.put("code", "2");
			resultMap.put("msg", resMsg);
			return resultMap;
		}

		// 数量判断
		resMsg = checkQty(lotNo);
		Boolean is_last = false;
		if (!resMsg.isEmpty()) {
			if (resMsg.equals("1")) {
				is_last = true;
			}else {
				resultMap.put("code", "2");
				resultMap.put("msg", resMsg);
				return resultMap;
			}
		}

		// 数据库事务
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();
			ScZdjEm scZdjEm = new ScZdjEm();
			ScBzwStationData scBzwStationData;
			String zdjTestId = SyncBase.GetUUid();
			// 自动机信息
			scZdjEm.setId(zdjTestId);
			scZdjEm.setDeptId("5f374e50f4b14de2b43227335901bbf2");
			scZdjEm.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
			scZdjEm.setCreateTime(new Date());
			scZdjEm.setDataAuth("FA174AFF136D496A87B65443D22357E3");
			scZdjEm.setDataVersion(new Long("0"));

			scZdjEm.setLotNo(lotNo);
			scZdjEm.setMoNo(moNo);
			scZdjEm.setSnCode(snCode);
			scZdjEm.setPlcSnCode(jsonObject.getString("PlcSnCode"));
			scZdjEm.setCheckResult(checkResult);
			scZdjEm.setDevice("博之旺-"+jsonObject.getString("device_no"));
			// 创建时间不为空
			if (!jsonObject.getString("CreateTime").isEmpty() && jsonObject.getString("CreateTime") != null) {
				// 时间格式2025-09-05T14:58:40 转换为2025-09-05 14:58:40
				scZdjEm.setCheckTime(SyncBase.strParseDate(jsonObject.getString("CreateTime").substring(0,19).replace("T"," ")));
			}
			ServiceFacade.getDaoSupport().insert(scZdjEm);

			JSONArray stationDataArray = JSONArray.parseArray(jsonObject.getString("StationData"));
			List<ScBzwStationData> stationDataList = new ArrayList<ScBzwStationData>();
			for (Object stationData : stationDataArray) {
				scBzwStationData = new ScBzwStationData();
				JSONObject content = (JSONObject) JSONObject.parse(stationData.toString());

				scBzwStationData.setId(SyncBase.GetUUid());
				scBzwStationData.setDeptId("5f374e50f4b14de2b43227335901bbf2");
				scBzwStationData.setCreateUser("92cb9e0ea164219de0530c05a0bec331");
				scBzwStationData.setCreateTime(new Date());
				scBzwStationData.setDataAuth("FA174AFF136D496A87B65443D22357E3");
				scBzwStationData.setDataVersion(new Long("0"));

				scBzwStationData.setZdjInfo(zdjTestId);
				scBzwStationData.setStationNo(content.getString("StationNo"));
				scBzwStationData.setStationName(content.getString("StationName"));
				scBzwStationData.setStationCode(content.getString("StationCode"));
				scBzwStationData.setCheckResult(content.getString("CheckResult"));
				// 校验通过时间是否不为空
				if (!content.getString("CreateTime").isEmpty() && content.getString("CreateTime") != null) {
					// 时间字符串 2025-09-05T14:58:40 转换为 2025-09-05 14:58:40, 去掉T
					scBzwStationData.setCheckTime(SyncBase.strParseDate(content.getString("CreateTime").substring(0,19).replace("T"," ")));
				}

				JSONArray dataArray = JSONArray.parseArray(content.getString("Data"));
				List<Map<String, Object>> dataList;
				dataList = jsonArrayToListMap(dataArray);
				StringBuffer sbf = new StringBuffer();
				dataList.forEach(res -> sbf.append(res.get("Name") + ": " + res.get("Value") + "; "));
				scBzwStationData.setData(sbf.toString());

				stationDataList.add(scBzwStationData);
			}

			ServiceFacade.getDaoSupport().insertBatch(stationDataList);


			// nextGroupName包含“自动机结束”, 更新自动机结束过站信息
			if (nextGroupName.contains("自动机结束")) {
				saveAutoEquipmentEndStationInfo(checkResult, snCode, nextGroupId, moId);
			}

			 // 最后一个则批次过站信息
//			if (is_last) {
//				// 获取在线模具ID
//				List<Map<String, Object>> moldList = getOnLineMoldInfo(moNo,groupCode);
//				ProductWorkReportDaoImpl productWorkReportDaoImpl = new ProductWorkReportDaoImpl();
//				String sql = "SELECT pro_qty FROM t_wip_tracking WHERE pro_sn = ?";
//				int lotQty = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{lotNo});
//				for (Map<String, Object> mold : moldList) {
//					String moldNo = mold.get("mold_no").toString();
//					float holeNumber = Float.parseFloat(mold.get("holenumber").toString());
//					float diecastingNum = Float.parseFloat(mold.get("diecasting_num").toString());
//					float num = lotQty/holeNumber*diecastingNum; //本次过站数/模具穴位*压铸次数
//					// 更新模具寿命
//					productWorkReportDaoImpl.updateMoldLifeNum(moldNo,num);
//				}
//				// 下线模具
//				productWorkReportDaoImpl.offLineMold(moNo,groupCode);
//
//				// 更新批次NG数量
//				updateLotNgQty(lotNo);
//
//			}
		} catch (Exception e) {
			resultMap.put("code", "-1");
			resultMap.put("msg", "保存出现异常，请联系MES人员！");
			logger.error("[保存自动机信息接口] 保存出现异常 ------------------》" + SyncBase.printError(e));
			transactionManager.rollback(transactionStatus);
			return resultMap;
		}
		transactionManager.commit(transactionStatus);

		if (is_last && "OK".equals(checkResult)) {
			// 工单完成
			postZdjFinishWorkOrder(lotNo, moNo);
		}

		resultMap.put("code", "1");
		resultMap.put("msg", "保存成功！");
		return resultMap;
	}

	/**
	 * 转类型
	 *
	 * @param jsonArray
	 * @return
	 */
	public static List<Map<String, Object>> jsonArrayToListMap(JSONArray jsonArray) throws Exception {
		List<Map<String, Object>> list = new ArrayList<>();
		if (jsonArray != null) {
			for (int i = 0; i < jsonArray.size(); i++) {
				JSONObject jsonObject = jsonArray.getJSONObject(i);
				Map<String, Object> map = new HashMap<>();
				for (Map.Entry<String, Object> entry : jsonObject.entrySet()) {
					map.put(entry.getKey(), entry.getValue());
				}
				list.add(map);
			}
		}
		return list;
	}

	/**
	 * 校验批次号
	 *
	 * @param lotNo
	 * @return res
	 */
	public List<Map<String, Object>> getLotInfo(String lotNo) {
		String sql = "SELECT wt.mo_number, wt.group_code, mb.tech_id, mb.id mo_id\n" +
				"FROM t_wip_tracking wt\n" +
				"LEFT JOIN t_pm_mo_base mb ON mb.mo_number = wt.mo_number\n" +
				"WHERE wt.pro_sn = ?\n" +
				"AND mb.status = '2'";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{lotNo});
		return list;
	}

	/**
	 * 校验snCode是否重复
	 *
	 * @param snCode
	 * @return
	 */
	public String checkSnCode(String snCode, String lotNo) {
		String sql = "SELECT COUNT(*) FROM t_sc_zdj_em WHERE sn_code = ? AND lot_no = ?";
		String res;
		int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{snCode, lotNo});
		if (count > 0) {
			res = "保存失败，测试SN: "+snCode+" 重复上传！";
			return res;
		}
		return "";
	}
	/**
	 * 校验设备绑定的工序是否与批次号工序一致
	 * @param deviceNo
	 * @param groupCode
	 * @return
	 */
	public String checkDeviceGroup(String deviceNo, String groupCode) {
		String sql = "SELECT COUNT(*) FROM t_co_device WHERE device_name = ? AND eqp_operation = ?";
		int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{deviceNo, groupCode});
		if (count == 0) {
			return "设备工序与批次号工序不一致！";
		}
		return "";
	}

	/**
	 * 数量判断
	 * @param lotNo
	 * @return msg
	 */
	public String checkQty(String lotNo) {
		String sql = "SELECT pro_qty FROM t_wip_tracking WHERE pro_sn = ?";
		int lotQty = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{lotNo});

		sql = "SELECT COUNT(*) FROM t_sc_zdj_em WHERE lot_no = ? AND check_result = 'OK'";
		int checkQty = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{lotNo});
		if (checkQty == lotQty) {
			return "检测数量已达到批次数量！";
		}else if (checkQty+1 == lotQty) {
			return "1";
		}
		return "";
	}

	/**
	 * 获取在线模具列表
	 * @param moNo
	 * @param groupCode
	 * @return
	 */
	public List<Map<String, Object>> getOnLineMoldInfo(String moNo,String groupCode) {
		String sql = "SELECT\n" +
				"\tt1.mold_no,t4.holenumber,t5.diecasting_num \n" +
				"FROM\n" +
				"t_co_mold_onlin t1\n" +
				"LEFT JOIN t_mj_info t2 on t1.mold_no = t2. code\n" +
				"LEFT JOIN t_co_item t3 on t2.item_ids = t3.id\n" +
				"LEFT JOIN t_co_item_extend t4 on t3.id = t4.item_id\n" +
				"LEFT JOIN t_co_product_mold_sub t5 on t3.id = t5.mold_item_code_id\n" +
				"WHERE t1.mo_number = ? AND  t1.is_online = '0' \n" +
				"AND t1.group_code = ?";
		return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ moNo,groupCode});
	}

	/**
	 * 更新批次NG数量
	 * @param lotNo
	 */
	private void updateLotNgQty(String lotNo) {
		String sql = "SELECT COUNT(*) FROM t_sc_zdj_em WHERE lot_no = ? AND check_result = 'NG'";
		int ngQty = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{lotNo});
		sql = "UPDATE t_wip_tracking SET ng_qty = ? WHERE pro_sn = ?";
		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{String.valueOf(ngQty),lotNo});
		sql = "UPDATE t_wip_tracking_lot SET ng_qty = ? WHERE pro_sn = ?";
		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{String.valueOf(ngQty),lotNo});
	}

	/**
	 * 工单完成
	 * @param lotNo
	 * @param moNo
	 */
	public void postZdjFinishWorkOrder(String lotNo, String moNo) {
		// 查询工单信息是否绑定设备
		String sql = "SELECT dv.device_sn\n" +
				"FROM t_pm_mo_base mb\n" +
				"LEFT JOIN t_pm_project_base pb ON pb.id = mb.project_id\n" +
				"LEFT JOIN t_co_device dv ON dv.id = pb.prod_device\n" +
				"WHERE mb.mo_number = ? ";
		Map<String, Object> projectDeviceInfo = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] {moNo});
		if (projectDeviceInfo == null || projectDeviceInfo.isEmpty()) {
			return;
		}
		String deviceIp = projectDeviceInfo.get("device_sn").toString();
		if (deviceIp==null || deviceIp.isEmpty()) {
			return;
		}

//		Map<String, Object> params = new HashMap<String, Object>();
//		params.put("LotNo", lotNo);

		CloseableHttpClient httpClient = HttpClientBuilder.create().build();
		String url = "http://"+deviceIp+":3333/Common/FinishWorkLot?LotNo="+lotNo;
		HttpGet httpGet = new HttpGet(url);
		CloseableHttpResponse response = null;

		try{
			httpGet.addHeader("Content-Type", "application/json; charset=utf-8");
			httpGet.addHeader("Accept", "application/json");

			// 设置超时配置
			RequestConfig requestConfig = RequestConfig.custom()
					.setConnectTimeout(5000)    // 连接超时5秒
					.setSocketTimeout(10000)    // 响应超时10秒
					.build();
			httpGet.setConfig(requestConfig);

			response = httpClient.execute(httpGet);

			//响应结果
			HttpEntity entity = response.getEntity();
			String resp = EntityUtils.toString(entity, "UTF-8");
			logger.info("[博之旺工单完成请求]-url："+url);
			logger.info("[博之旺工单完成请求]-resp："+resp);
		} catch (Exception e) {
			// 关键：捕获HTTP请求所有异常，仅记录日志，不抛出
			logger.info("[博之旺工单完成请求]第三方URL请求失败" + e.getMessage(), e);
		} finally {
			// 安全关闭资源，避免泄漏
			if (response != null) {
				try { response.close(); } catch (Exception e) { logger.info("关闭响应失败", e); }
			}
			if (httpClient != null) {
				try { httpClient.close(); } catch (Exception e) { logger.info("关闭HttpClient失败", e); }
			}
		}

	}

	/**
	 * 保存自动机结束过站信息
	 * 2025-12-09
	 * ldg
	 */

	private Map<String, Object> saveAutoEquipmentEndStationInfo(String testResult, String testSn, String nextGroupId, String moId) {
		Map<String, Object> res = new HashMap<>();

		String sql = "SELECT area.id area_id\n" +
				"FROM t_co_area area\n" +
				"JOIN t_pm_mo_base mo ON mo.area_id = area.parent_id\n" +
				"JOIN t_co_technics_route_group gp ON gp.group_code = area.group_code\n" +
				"WHERE mo.id = ? \n" +
				"AND gp.id = ?";
		Map<String, Object> areaInfo = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[]{moId,nextGroupId});
		if (areaInfo == null || areaInfo.isEmpty()) {
			res.put("code","2");
			res.put("msg","未查询到线体信息");
			return res;
		}
		String areaId = areaInfo.get("area_id").toString();

		// 自动机结束报工
		WipTrackingLot lot = new WipTrackingLot();
		lot.setMoId(moId);
		lot.setGroupId(nextGroupId);
		lot.setWorkStationId(areaId);
		lot.setProSn(testSn);
		lot.setReportUser("92cb9e0ea164219de0530c05a0bec331");
		if (testResult.equals("ng") || testResult.equals("NG")){
			lot.setErrorCode("zdj");
			lot.setErrorName("自动机不良");
			lot.setNgQty(new BigDecimal("1"));
			lot.setOkQty(new BigDecimal("0"));
		}else {
			lot.setOkQty(new BigDecimal("1"));
		}
		SaveElectricalMeasurementImpl saveElectricalMeasurementImpl = new SaveElectricalMeasurementImpl();
		return saveElectricalMeasurementImpl.saveTrackingLot(lot);
	}

}

