package moredev.suhclass.gatherinfo.web.controller;

import com.more.fw.api.buss.base.HttpRequestContext;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;
import com.more.mes.common.utils.exception.N2MachineException;
import com.more.mes.common.utils.tools.DataUtils;
import com.more.mes.util.log.BussLogger;
import moredev.mesinfo.productionplan.productiontasks.model.entity.MidGroupStatistic;
import moredev.productionctrl.packagemanage.productworkreport.dao.ProductWorkReportDaoImpl;
import moredev.productionctrl.packagemanage.productworkreport.model.entity.WipTrackingLot;
import moredev.productionctrl.packmanage.packoperation.model.entity.PackContainerInfo;
import moredev.suhclass.productclass.model.entity.ScElectricalMeasurementPrint;
import moredev.suhclass.productclass.model.entity.ScEmBadLog;
import moredev.suhpack.SaveElectricalTestDataImpl;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.apache.kafka.common.protocol.types.Field;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import com.more.fw.api.result.Result;
import sync.SyncBase;
import java.math.BigDecimal;
import java.sql.Types;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.WeekFields;
import java.util.*;

/**
 *
 * @author 林茄玲
 * 2025-08-19
 */
@RestController
@RequestMapping("/webmvc/api/test")
public class TestController {

	private static final Logger LOGGER = LoggerFactory.getLogger(TestController.class);
	private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	* 测试请求 
	* @return 
	*/
	@PostMapping("/testSave")
	@ResponseBody
	public Object testSave() {
		LOGGER.info("进入林茄玲测试控制器"); 

		ZoneId zone = ZoneId.of("Asia/Shanghai");
		LocalDate now = LocalDate.now(zone);
		String year = new SimpleDateFormat("yy").format(new Date());
		int week = now.get(WeekFields.of(Locale.CHINA).weekOfWeekBasedYear());
		String weekStr = String.format("%02d", week);
		String sn = "FK1A-0055-006H" + ' ' + year+weekStr+ "0" + 1212;

		Map<String,Object> map = new HashMap<String,Object>();
		map.put("code","2");
		map.put("msg","失败，该条码的工序不属于拆分工序！");
		map.put("batchNo",sn);
		return map;


//
//		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
//		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
//		JSONObject data = new JSONObject(requestPostData);
//
//		Map<String,Object> map = new HashMap<String,Object>();
//		String deviceNo = data.getString("deviceNo"); //设备编号
//		deviceNo = "192.168.10.29";
//		String batchNo = data.getString("batchNo");   //批次号
//		String version = data.getString("version");   //FK和ETH电测打印版本
//		String templateId = data.getString("templateId");   //打印模板ID
//		int printNum = data.getInt("printNum");  //打印张数
//		String sql = "SELECT ok_qty FROM t_wip_tracking_lot WHERE  pro_sn = ? ";
//		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ batchNo });
//		if (list==null || list.isEmpty()){
//			map.put("code","2");
//			map.put("msg","失败，不存在该批次信息，请检查批次条码是否存在！");
//			map.put("batchNo",null);
//			return map;
//		}
//
////		int okQty = Integer.parseInt(String.valueOf(list.get(0).get("ok_qty")));
//		int okQty = printNum;
////		sql = "SELECT COUNT(1) count FROM t_sc_em_print WHERE batch_no = ? ";
////		int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{ batchNo });
////		if (okQty == count){
////			map.put("code","2");
////			map.put("msg","失败，批次号已获取上限！");
////			map.put("batchNo",null);
////			return map;
////		}
//
//		sql = "SELECT plan_qty FROM T_PM_MO_BASE WHERE ID = ?";
//		List<Map<String, Object>> list11 = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{"f23d3ac911ba42cf9640202727e888ff"});
//		BigDecimal planQty = (BigDecimal) list11.get(0).get("plan_qty");
//
//		LOGGER.info("制令单数量------------------------：{}", planQty);
//
//		//查询条码是否系统出来,查询当前工序的下道工序 ljl
//		sql= "SELECT t2.id as mo_id,t2.area_id as parent_id,t3.group_real_seq,t3.tech_id,t1.group_code FROM t_wip_tracking t1 " +
//				"LEFT JOIN t_pm_mo_base t2 ON t2.mo_number = t1.mo_number " +
//				"LEFT JOIN t_co_technics_route_group t3 on t1.group_code = t3.group_code AND t2.tech_id = t3.tech_id " +
//				"WHERE t1.pro_sn = ? ";
//		List<Map<String, Object>> list1 = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ batchNo });
//
//		if (list1==null || list1.isEmpty()){
//			map.put("code","2");
//			map.put("msg","失败，该条码的工序不存在！");
//			map.put("batchNo",null);
//			return map;
//		}
//
//		BigDecimal groupRealSeqBigDecimal = (BigDecimal) list1.get(0).get("group_real_seq");
//		int group_real_seq = groupRealSeqBigDecimal.intValue() + 1;
//		String techId = (String) list1.get(0).get("tech_id");
//		String parentId = (String) list1.get(0).get("parent_id");
//
//		sql = "SELECT t1.id as group_id,t3.id as area_id1, t2.* FROM t_co_technics_route_group t1 " +
//				"LEFT JOIN t_co_group t2 on t1.group_code = t2.group_code " +
//				"LEFT JOIN t_co_area t3 on t3.group_code = t2.group_code " +
//				"WHERE t1.tech_id = ? AND t1.group_real_seq = ? AND t3.PARENT_ID = ?";
//		List<Map<String, Object>> list2 = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ techId, group_real_seq, parentId});
//
//		String groupId_2 = "";
//		String coAreaId = "";
//		String groupName_2 = "";
//		if (list2==null || list2.isEmpty() || ("N".equals((String)list2.get(0).get("is_dismantle")))){
//			map.put("code","2");
//			map.put("msg","失败，该条码的工序不属于拆分工序！");
//			map.put("batchNo",null);
//			return map;
//		}
//
//		//获取批次条码基础信息
//		sql = "SELECT \n" +
//				"  t.dept_id,\n" +
//				"\tt.data_auth,\n" +
//				"\tt4.NAME,\n" +
//				"\tt.report_time,\n" +
//				"\tt.pro_sn,\n" +
//				"\tt.ok_qty,\n" +
//				"\tt.report_user,\n" +
//				"\tt5.repair_status,\n" +
//				"\tt5.pro_lot,\n" +
//				"\tt1.mo_number,\n" +
//				"\tt3.id item_id,\n" +
//				"\tt3.item_code,\n" +
//				"\tt3.item_name \n" +
//				"FROM\n" +
//				"\tt_wip_tracking_lot t \n" +
//				"\tLEFT JOIN T_PM_MO_BASE t1 ON T.mo_id = t1.ID \n" +
//				"\tLEFT JOIN T_co_bom t2 ON t1.model_code_id = t2.ID \n" +
//				"\tLEFT JOIN t_co_item t3 ON t2.item_code_id = t3.ID \n" +
//				"\tLEFT JOIN n2admin.sy_user t4 ON t.report_user = t4.ID \n" +
//				"\tLEFT JOIN t_wip_tracking t5 on t.pro_sn = t5.pro_sn\n" +
//				"WHERE\n" +
//				"\tt.pro_sn = ? ";
//		list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ batchNo });
//		if (list==null || list.isEmpty()){
//			.put("code","2");
//			map.put("msg","失败，获取批次信息为空！");
//			map.put("batchNo",null);
//			return map;
//		}
//		for (int i = 0; i < okQty; i++) {
//			String sn;
//			String itemId = list.get(0).get("item_id").toString();
//			String itemCode = list.get(0).get("item_code").toString();
//			String ruleParam = "M_PARAM:'" + itemId;
////            String ruleId = "a257401cc3334c05ada1febae4529baa";
////            //根据规则ID生成SN
////            Map<String, Object> rulelist = new GetSnService().getSnByConfigureId(ruleId, ruleParam, "1", userPrincipal.getUserId(),
////                    userPrincipal.getDataAuth());
////            String errMsg = String.valueOf(rulelist.get("errmsg"));
////            if (StrKit.isNotBlank(errMsg)) {
////                log.error("[电测获取条码接口-----条码生成异常：]---------------》errMsg:"+errMsg);
////                map.put("code","2");
////                map.put("msg","失败，生成条码异常。异常原因："+errMsg);
////                map.put("batchNo",null);
////                return map;
////            } else {
////                List<String> rules = (List<String>) rulelist.get("list");
////                sn = rules.get(0);
////            }
//
//			//修改流水号，每天重新计算
//			//查询今天产品电测数量
//			String sql3 = "select * from t_sc_em_print where " +
//					"DATE(create_time) = ? and item_code = ? order by create_time DESC limit 1;";
//			List <Map<String, Object>>  printList = ServiceFacade.getDaoSupport().queryForMapList(sql3, new Object[] {LocalDate.now(), itemCode});
//			String today = new SimpleDateFormat("yyyyMMdd").format(new Date());
//			//截取后四位数
//			if (printList.size() != 0) {
//				String old_pro_sn = printList.get(0).get("em_sn").toString();
//				int lastFour = Integer.parseInt(old_pro_sn.substring(old_pro_sn.length() - 4));
//				String packNum_1 = String.format("%04d", lastFour + 1 % 10000);
//				sn = itemCode + ' ' + today + "-HR" + packNum_1;
//			} else {
//				String newLastFive = "0001";
//				sn = itemCode + ' ' + today + "-HR" + newLastFive;
//			}
//
//
//			int itemCodeLen = itemCode.length()+1;
//			String serialNumber = sn.substring(itemCodeLen); // 截取item_code后的部分
//
//			//组装基础信息
//			ScElectricalMeasurementPrint emPrint = new ScElectricalMeasurementPrint();
//			emPrint.setId(SyncBase.GetUUid());
//			emPrint.setDeptId(userPrincipal.getDeptId());
//			emPrint.setCreateUser(userPrincipal.getUserId());
//			emPrint.setCreateTime(new Date());
//			emPrint.setDataAuth(userPrincipal.getDataAuth());
//			emPrint.setDataVersion(0L);
//			emPrint.setBatchNo(batchNo);
//			emPrint.setItemCode(itemCode);
//			emPrint.setEmSn(sn);
//			emPrint.setVersion(version);
//			emPrint.setSerialNumber(serialNumber);
//			emPrint.setTemplateId(templateId);
//			emPrint.setSerialNumber(serialNumber);
//			emPrint.setDeviceNo(deviceNo);
//			//保存
//			ServiceFacade.getDaoSupport().insert(emPrint);
//
//			//拆标签产品自动过站
//			groupId_2 = (String) list2.get(0).get("group_id");
//			coAreaId = (String) list2.get(0).get("area_id1");
//			groupName_2 = (String) list2.get(0).get("group_name");
//			LOGGER.info("[电测获取条码接口-----group_id:"+groupId_2);
//			LOGGER.info("[电测获取条码接口-----area_id1:"+coAreaId);
//			LOGGER.info("[电测获取条码接口-----groupName_2:"+groupName_2);
//
//			WipTrackingLot lot = new WipTrackingLot();
//			lot.setMoId(String.valueOf(list1.get(0).get("mo_id")));
//			lot.setGroupId(groupId_2);
//			lot.setGroupName(String.valueOf(groupName_2));
//			lot.setWorkStationId(coAreaId);
//			lot.setProSn(sn);
//			lot.setReportUser(userPrincipal.getUserId());
//			lot.setWorkTimes(new BigDecimal("0"));
//			lot.setOkQty(new BigDecimal("1"));
//			lot.setRemark("对标标签");
//			LOGGER.info("[电测获取条码接口-----lot:"+lot);
//
//			SaveElectricalTestDataImpl saveImpl = new SaveElectricalTestDataImpl();
//			saveImpl.saveTracking(lot);
//
//		}
//		//结束批次码流程
////        sql = "UPDATE t_wip_tracking SET route_end = 'Y' WHERE pro_sn = ? ";
////        ServiceFacade.getDaoSupport().executeSQL(sql, new Object[]{ batchNo });
//
//		map.put("code","1");
//		map.put("msg","生成成功");
//		map.put("batchNo",batchNo);
//		map.put("data",list);
//		return map;
//		String moNumber = "FK20250903059-03001";
//		String tacticsId = "5a46fe2df70a492ca1dce416013502ea";
//
//		String sql = " SELECT B.ITEM_CODE_ID,C.IS_AIRTIGHT,C.IS_VOLTAGE,C.IS_NETWORK  \n" +
//				"        FROM T_PM_MO_BASE A  \n" +
//				"        LEFT JOIN T_PACK_TACTICS_CONNECT_INFO B ON B.MODEL_CODE_ID = A.MODEL_CODE_ID\n" +
//				"        LEFT JOIN T_PACK_TACTICS_INFO C ON B.TACTICS_ID = C.ID\n" +
//				"        WHERE A.MO_NUMBER = ? AND C.ID = ?";
//
//		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {moNumber, tacticsId});
//
//		if (list == null || list.size() == 0) {
//			return "NG:未关联包装策略";
//		}

//return 1111;




//      条码生成配置变量测试
//		String mPtiSn= "5a46fe2df70a492ca1dce416013502ea";
//		String mPtdLevel= "1";
//		String dataAuth = "FA174AFF136D496A87B65443D22357E3";
//		String mFatherBoxSn = "BAG-20250917-0020";
//		String moNumber= "FK20250903059-03001";
//		String mWorkstationSn = "FK-HD-32";
////		String = "";
////		String = "";
////		String = "";
//
//		String packTacticSql = "select a.*,b.SN_GEN_RULE,b.PACK_LEVEL,b.LEVEL_NAME,b.PACK_QTY from T_PACK_TACTICS_INFO a " +
//				"left join T_PACK_TACTICS_DETAIL b on b.TACTICS_ID = a.id and b.PACK_LEVEL = ? " +
//				" where a.ID = ?";
//		List<Map<String, Object>> packTacticList =  ServiceFacade.getDaoSupport().queryForMapList(packTacticSql, new Object[] {mPtdLevel, mPtiSn});
//		if (packTacticList == null || packTacticList.size() == 0) {
//			return 111;
//		}
//		String baseSql = "SELECT A.*,B.ITEM_CODE_ID from T_PM_MO_BASE A LEFT JOIN T_CO_BOM B ON B.ID = A.MODEL_CODE_ID where A.MO_NUMBER = ? ";
//		List<Map<String, Object>> baseList =  ServiceFacade.getDaoSupport().queryForMapList(baseSql, new Object[] {moNumber});
//		if (baseList == null || baseList.size() == 0) {
//			return 111;
//		}
//
//		String areaSql = "SELECT A.AREA_SN, A.ID  \n" +
//				"        FROM T_CO_AREA A  \n" +
//				"        WHERE A.AREA_SN = (SELECT B.PARENT_SN  \n" +
//				"        FROM T_CO_AREA B  \n" +
//				"        WHERE 1 = 1  \n" +
//				"        AND B.AREA_SN = ?  \n" +
//				"        AND B.AREA_TYPE = '2') ";
//		List<Map<String, Object>> areaList =  ServiceFacade.getDaoSupport().queryForMapList(areaSql, new Object[] {mWorkstationSn});
//		if (areaList == null || areaList.size() == 0) {
//			return 111;
//		}
//
//		LOGGER.info("packTacticList:"+packTacticList);
//		String snGenRule = packTacticList.get(0).get("SN_GEN_RULE").toString();
//		String packLevel = packTacticList.get(0).get("PACK_LEVEL").toString();
//		String levelName = packTacticList.get(0).get("LEVEL_NAME").toString();
//		BigDecimal packQty = (BigDecimal)packTacticList.get(0).get("PACK_QTY");
//		String projectId = baseList.get(0).get("PROJECT_ID").toString();
//		String modelCodeId = baseList.get(0).get("MODEL_CODE_ID").toString();
//		String deptId = baseList.get(0).get("DEPT_ID").toString();
//		String aresSn = areaList.get(0).get("AREA_SN").toString();
//		String aresId = areaList.get(0).get("ID").toString();
//		LOGGER.info("snGenRule:"+snGenRule);
//
//		//输出参数 输出参数类型，有多少个输出参数对应多少个类型
//		int[] outMap = new int[] { Types.VARCHAR, Types.VARCHAR };
//		//输入参数
//		String params = "M_PARAM:"+mPtdLevel+";ITEM_ID:'d367a6040d614c4c8f6169c8c7edd53d'";
//		List<Object> list = new ArrayList<Object>();
//		list.add(dataAuth);//dataAuth
//		list.add(snGenRule);// 条码生成配置ID
//		list.add(params); // sql的参数
//		list.add("1"); // 条码的数量
//		list.add("lql");//用户ID
//		list.add(HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale());
//		//存储过程名称
//		String dataSource = "P_C_GET_SN";
//		long startTime = System.currentTimeMillis();
//		Object[] executeProcedure = null;
//		List<Object> relist = new ArrayList<Object>();
//		//调用存储过程
//		executeProcedure = daoSupport.executeProcedure(dataSource, list.toArray(),outMap);
//		relist.add(executeProcedure[0]);
//		relist.add(executeProcedure[1]);
//
//
//		if ("OK".equals(executeProcedure[1])) {
//			String boxSn = executeProcedure[0].toString();
//			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
//
//			//生成容器
//			PackContainerInfo packContainerInfo = new PackContainerInfo();
//			packContainerInfo.setId(SyncBase.GetUUid());
//			packContainerInfo.setDeptId(userPrincipal.getDeptId());
//			packContainerInfo.setCreateUser(userPrincipal.getUserId());
//			packContainerInfo.setCreateTime(new Date());
//			packContainerInfo.setDataAuth(userPrincipal.getDataAuth());
//			packContainerInfo.setDataVersion(new Long("0"));
//
//			packContainerInfo.setContainerSn(boxSn);
//			packContainerInfo.setPackLevel(packLevel);
//			packContainerInfo.setLevelName(levelName);
//			packContainerInfo.setParentSn(mFatherBoxSn);
//			packContainerInfo.setCapacity(packQty);
//			packContainerInfo.setPackQty(new BigDecimal(0));
//			packContainerInfo.setMoNumber(moNumber);
//			packContainerInfo.setProjectId(projectId);
//			packContainerInfo.setModelCodeId(modelCodeId);
//			packContainerInfo.setAreaId(aresId);
//			packContainerInfo.setContainerFlag("0");
//			packContainerInfo.setWorkStationsn(mWorkstationSn);
//			daoSupport.insert(packContainerInfo);
//
//			if ("".equals(mFatherBoxSn)) {
//				//父级容器包装数量+1
//				String updateSql = "UPDATE T_PACK_CONTAINER_INFO  " +
//						"         SET PACK_QTY = PACK_QTY + 1  " +
//						"       WHERE CONTAINER_SN = ? ";
//				ServiceFacade.getDaoSupport().executeSQL(updateSql, new Object[] { mFatherBoxSn });
//			}
//
//		}
//
//		return relist;


//		//调用存储过程
//		Object[] executeProcedure = null;
//		String procedureName = "p_c_get_sn";
//		int[] outMap = new int[] { Types.VARCHAR, Types.VARCHAR };
////		String params = "M_PARAM:'" + 1 + "';M_EMP:'" + emp + "';M_DATA_AUTH:'" + dataAuth + "'";
//		String params = "M_PARAM:'d367a6040d614c4c8f6169c8c7edd53d'";
//		//输入参数
//		List<Object> list = new ArrayList<Object>();
//		list.add("FA174AFF136D496A87B65443D22357E3");//dataAuth
//		list.add("410b99d1ed0444c585948761b46dcbda");// 条码生成配置ID
//		list.add(params); // sql的参数
//		list.add("1"); // 条码的数量
//		list.add("lql");//用户ID
//		list.add(HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale());
//		executeProcedure =  daoSupport.executeProcedure(procedureName, list.toArray(), outMap);
//
//		return executeProcedure;





		//箱包sn
//		String packSn = "";
//		//袋包sn
//		String bagSn = "";
//		String params;
//		Map<String, Object> rulelist;
//		String errMsg;
//		String packRuleId = "595ba6988c4b45d08ead6b833e29e518";
//		params = "M_PARAM:1;ITEM_ID:af641bd2f70240ac991d459542c0ac59";
//		//根据规则ID生成包装SN
//		rulelist = new GetSnService().getSnByConfigureId(packRuleId, params, "1", "92cb9e0ea164219de0530c05a0bec331",
//				"FA174AFF136D496A87B65443D22357E3");
//		errMsg = String.valueOf(rulelist.get("errmsg"));
//		List<String> rules = (List<String>) rulelist.get("list");
//		packSn = rules.get(0);
//		return packSn;



//		LOGGER.info("进入林茄玲测试控制器");
//
//		String parentSn = "PACK-20250916-0019";
//
//		String selectSql = "SELECT total_pack FROM t_pack_container_info WHERE container_sn = ?";
//		List<Map<String, Object>> parentList = ServiceFacade.getDaoSupport().queryForMapList(selectSql, new Object[]{parentSn});
//
//		int newTotalPack = 0;
//		if (parentList != null && !parentList.isEmpty()) {
//			Object totalPackObj = parentList.get(0).get("total_pack");
//			if (totalPackObj == null) {
//				newTotalPack = 1;
//			} else {
//				LOGGER.info("林茄玲-级箱包的包装数更新::oldTotalPack:" + (totalPackObj.toString()));
//				newTotalPack = Integer.parseInt(totalPackObj.toString()) + 1;
//			}
//		}
//
//		LOGGER.info("林茄玲-级箱包的包装数更新::newTotalPack:" + newTotalPack);
//		LOGGER.info("林茄玲-级箱包的包装数更新::parentSn:" + parentSn);
//		String sql2 = "UPDATE t_pack_container_info SET total_pack = ? WHERE container_sn = ?";
//		ServiceFacade.getDaoSupport().executeSQL(sql2, new Object[]{newTotalPack, parentSn});
//
//
//
//		return 333;



//		LOGGER.info("[自动过站1111111111111111111111请求]-qmFaiDocInfoList1111:：");
//		String moNumber = "FK2025082753-03001";
//		String groupId = "a9b02531d0804ef78ca856a942444544";
//		//如果第一条为不良，需要创建工序统计记录
//		String sql8 = "SELECT * FROM T_MID_GROUP_STATISTIC T WHERE T.MO_NUMBER = ? ORDER BY create_time DESC LIMIT 1";
//		List<Map<String, Object>> groupStatisticList = ServiceFacade.getDaoSupport().queryForMapList(sql8, new Object[] {moNumber});
//		LOGGER.info("[自动过站groupStatisticList:："+groupStatisticList);
//		String sql9 = "SELECT * FROM T_CO_TECHNICS_ROUTE_GROUP T WHERE T.ID = ?";
//		List<Map<String, Object>> groupList = ServiceFacade.getDaoSupport().queryForMapList(sql9, new Object[] {groupId});
//		LOGGER.info("[自动过站groupList:："+groupList);
//		String groupCode = "";
//		String groupName = "";
//		if (groupList != null && groupList.size() > 0) {
//			groupCode = groupList.get(0).get("group_code").toString();
//			groupName = groupList.get(0).get("group_name").toString();
//		}
//
//
//		if (groupStatisticList != null && groupStatisticList.size() > 0) {
//			// 当天00:00:00
//			Calendar startCal = Calendar.getInstance();
//			startCal.setTime(new Date());
//			startCal.set(Calendar.HOUR_OF_DAY, 0);
//			startCal.set(Calendar.MINUTE, 0);
//			startCal.set(Calendar.SECOND, 0);
//			startCal.set(Calendar.MILLISECOND, 0);
//			Date dayStart = startCal.getTime();
//
//			// 当天23:59:59
//			Calendar endCal = Calendar.getInstance();
//			endCal.setTime(new Date());
//			endCal.set(Calendar.HOUR_OF_DAY, 23);
//			endCal.set(Calendar.MINUTE, 59);
//			endCal.set(Calendar.SECOND, 59);
//			endCal.set(Calendar.MILLISECOND, 0);
//			Date dayEnd = endCal.getTime();
//
//			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
//			String projectNo = groupStatisticList.get(0).get("project_no").toString();
//			String areaSn = groupStatisticList.get(0).get("area_sn").toString();
//
//			MidGroupStatistic midGroupStatistic = new MidGroupStatistic();
//			midGroupStatistic.setId(SyncBase.GetUUid());
//			midGroupStatistic.setDeptId(userPrincipal.getDeptId());
//			midGroupStatistic.setCreateUser(userPrincipal.getUserId());
//			midGroupStatistic.setCreateTime(new Date());
//			midGroupStatistic.setDataAuth(userPrincipal.getDataAuth());
//			midGroupStatistic.setDataVersion(new Long("0"));
//			midGroupStatistic.setMoNumber(moNumber);
//			midGroupStatistic.setProjectNo(projectNo);
//			midGroupStatistic.setAreaSn(areaSn);
//			midGroupStatistic.setGroupCode(groupCode);
//			midGroupStatistic.setGroupName(groupName);
//			midGroupStatistic.setGroupId(groupId);
//			midGroupStatistic.setWorkDate(dayStart);
//			midGroupStatistic.setNgQty(new BigDecimal(1));
//			midGroupStatistic.setOkQty(new BigDecimal(0));
//			midGroupStatistic.setWorkClass("时段1");
//			midGroupStatistic.setWorkTime("1");
//			midGroupStatistic.setBeginTime(dayStart);
//			midGroupStatistic.setEndTime(dayEnd);
//			daoSupport.insert(midGroupStatistic);
//		}
//
//		return 1111;



		//222223
//		LOGGER.info("[博之旺质保请求]-qmFaiDocInfoList1111:：");
//		Map<String, Object> resMap = new HashMap<String, Object>();
//		String dataId = map.get("content").toString();//doc_id 11
//		String flag = "1";
//
//		//如果是自动机请求，返回结果回自动机
//		//首检信息表
//		String sql = "SELECT t.*,t2.pro_sn FROM T_QM_FAI_DOC_INFO t LEFT JOIN T_QM_FAI_SN_INFO t2 ON t2.doc_id = t.id WHERE t.id = ?";
//		List<Map<String, Object>> qmFaiDocInfoList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {dataId});
//		LOGGER.info("[博之旺质保请求]-qmFaiDocInfoList:："+qmFaiDocInfoList);
//		if (qmFaiDocInfoList != null && qmFaiDocInfoList.size() > 0) {
//			String moNumber = qmFaiDocInfoList.get(0).get("mo_number").toString();
//			String proSn = qmFaiDocInfoList.get(0).get("pro_sn").toString();
//			String sql1 = "SELECT t3.device_sn FROM t_pm_mo_base t " +
//					"LEFT JOIN t_pm_project_base t1 on t1.id = t.project_id " +
//					"LEFT JOIN t_co_device t3 on t3.id = t1.prod_device WHERE t.mo_number = ? ";
//			List<Map<String, Object>> moBaseList = ServiceFacade.getDaoSupport().queryForMapList(sql1, new Object[] {moNumber});
//			if (moBaseList != null && moBaseList.size() > 0 ) {
//				Object deviceCodeObj = moBaseList.get(0).get("device_sn");
//				if (deviceCodeObj != null) {
//					String device_sn = moBaseList.get(0).get("device_sn").toString();
//					CloseableHttpClient httpClient = HttpClientBuilder.create().build();
//					Map<String, Object> params = new HashMap<String, Object>();
////                    String flag = "1";
//					int flagNum = (!"1".equals(flag) || !"2".equals(flag)) ? 2 : Integer.parseInt(flag);
//					params.put("Status", flagNum);
//					params.put("Msg", "检验完成");
//					params.put("MoNumber", moNumber);
//					params.put("LotNo", proSn);
//					params.put("Type", 1);
//
//					String url = "http://"+device_sn+":3333/Common/ReceiverCheck";
//					LOGGER.info("[博之旺质保请求]-url:："+url);
//					//		HttpPost httpPost = new HttpPost("http://192.168.20.250:3333/Common/ReceiverCheck");
//					HttpPost httpPost = new HttpPost(url);
//					CloseableHttpResponse response = null;
//
//					try{
//						LOGGER.info("[博之旺质保请求]-899："+httpPost);
//						httpPost.addHeader("Content-Type", "application/json; charset=utf-8");
//						httpPost.addHeader("Accept", "application/json");
//						// 参数转 JSON 格式
//						String json = JsonKit.toJson(params);
//						LOGGER.info("[博之旺质保请求]-json：："+json);
//						// 设置超时配置
//						RequestConfig requestConfig = RequestConfig.custom()
//								.setConnectTimeout(5000)    // 连接超时5秒
//								.setSocketTimeout(5000)    // 响应超时5秒
//								.build();
//						httpPost.setConfig(requestConfig);
//
//						StringEntity stringEntity = new StringEntity(json, "UTF-8");
//						stringEntity.setContentEncoding("UTF-8");
//						httpPost.setEntity(stringEntity);
//						response = httpClient.execute(httpPost);
//						LOGGER.info("[博之旺质保请求]-response："+response);
//
//						//响应结果
//						HttpEntity entity = response.getEntity();
//						LOGGER.info("[博之旺质保请求]-1055555"+entity);
//						String resp = EntityUtils.toString(entity, "UTF-8");
//						LOGGER.info("[博之旺质保请求]-json："+json);
//						LOGGER.info("[博之旺质保请求]-resp："+resp);
////					return resp;
//					} catch (Exception e) {
//						// 关键：捕获HTTP请求所有异常，仅记录日志，不抛出
//						LOGGER.info("[博之旺质保请求]第三方URL请求失败" + e.getMessage(), e);
//					} finally {
//						// 安全关闭资源，避免泄漏
//						if (response != null) {
//							try { response.close(); } catch (Exception e) { LOGGER.info("关闭响应失败", e); }
//						}
//						if (httpClient != null) {
//							try { httpClient.close(); } catch (Exception e) { LOGGER.info("关闭HttpClient失败", e); }
//						}
//						LOGGER.info("[博之旺质保请求]第三方请求流程结束");
//
//					}
//				}
//			}
//		}
//
//		return 11111111;
		
		
		
		
		
		
		
//		Map<String, Object> resMap = new HashMap<String, Object>();
//		String bomId = map.get("content").toString();//bomId 
//		String projectId = "f360ea48fb6147b98cef111b24732e0f";//工单ID 
//
//		String bomSql = "SELECT * FROM T_CO_BOM WHERE ID = ?";
//		List<Map<String, Object>> bomList = ServiceFacade.getDaoSupport().queryForMapList(bomSql, new Object[] {bomId});
//		if (bomList !=null && bomList.size() > 0) {
//			String itemCodeId = bomList.get(0).get("item_code_id").toString();
//
//			String bomDetailSql = "SELECT t.*,t2.cb_item_code FROM T_CO_BOM_DETAIL t JOIN T_CO_BOM t2 ON t2.id = t.bom_id WHERE t.item_code_id = ? ";
//			List<Map<String, Object>> bomDetailList = ServiceFacade.getDaoSupport().queryForMapList(bomDetailSql, new Object[] {itemCodeId});
//
//			String cbItemCode = "";
//			if (bomDetailList != null && bomDetailList.size() > 0 && bomDetailList.get(0) != null) {
//				cbItemCode = bomDetailList.get(0).get("cb_item_code").toString();
//
//				String baseSql = "UPDATE T_PM_MO_BASE SET cp_item_code = ? WHERE project_id = ?";
//				ServiceFacade.getDaoSupport().executeSQL(baseSql, new Object[] {cbItemCode, projectId});
//			}
//		}
//
//
//		LOGGER.info("111111111111111111111---测试控制器："+bomList); 
//
//
//		return 11; 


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
