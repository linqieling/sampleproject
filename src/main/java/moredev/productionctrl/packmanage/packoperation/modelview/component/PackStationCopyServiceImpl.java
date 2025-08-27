package moredev.productionctrl.packmanage.packoperation.modelview.component;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserDetail;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;
import com.more.mes.common.utils.tools.DataUtils;
import moredev.suhclass.gatherinfo.model.entity.SuhPackInProcess;
import moredev.suhclass.gatherinfo.model.entity.SuhPackPrint;
import moredev.suhclass.gatherinfo.model.entity.SuhPackPrintDetail;
import moredev.suhclass.gatherinfo.model.entity.SuhPackPrintInfo;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import sync.SyncBase;

import java.math.BigDecimal;
import java.util.*;

/**
 * @Title （临时）包装生产
 * @Description （临时）包装生产
 * @ClassName PackStationCopyServiceImpl
 * @Author suh
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2025-01-08 suh 创建类
 * @Description old c1b8dfde4fd14b31ba4f54135a066c12  new  196a6fd39b2943f7b4d7fae21fc476c8
 */
public class PackStationCopyServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
	//箱包条码生成规则 
	String packRuleId = "";
	//箱包ID
	String pId = "";
	//袋包ID
	String bagId = "";

	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		UserDetail userDetails = context.getUserPrincipal().getUserDetails();
		Map<String, Object> resultMsg = new HashMap<String, Object>();
//		log.info("[产品包装-临时]---------------》进入接口《----------------------");
		try {
			Map<String, Object> map = DataUtils.getAddData(context);
			if(map == null) {
				return (T)Result.fail("必传参数为空");
			}
			String station = DataUtils.getMapString(map, "station");// 工位
			String packSn = DataUtils.getMapString(map, "packSn").trim();// 产品SN
			String productCodeId = DataUtils.getMapString(map, "productCode");// 产品料号

			productCodeId = productCodeId.replace("[", "").replace("]", "");
			String testStation = DataUtils.getMapString(map, "testStation");

			packSn = packSn.replace(" ",""); 
//			log.info("[产品包装-临时]---------------》入参  productCodeId ： "+productCodeId+"《----------------------");

			String packNumber;// 产品包装数
			String minPackNumber;// 最小包装数

			//获取物料信息
			String sql = "select * from t_co_item where id = ? ";
			List<Map<String, Object>> itemList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ productCodeId  });
			String supCode = String.valueOf(itemList.get(0).get("sup_item_code"));
			String itemCode = String.valueOf(itemList.get(0).get("item_code"));
//			log.info("[产品包装-临时]---------------》入参  item_id ： "+productCodeId+"《----------------------");
			//获取检验内容
			sql = " SELECT\n" +
					"\tt2.check_char\n" +
					"FROM\n" +
					"\tt_suh_packaging_barcode t1 \n" +
					"\tLEFT JOIN T_CO_BARCODE_RULE t2 on t1.rule_id = t2.id\n" +
					"WHERE\n" +
					"\tt1.item_id = ? ";
			itemList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ productCodeId});
			String checkChar = String.valueOf(itemList.get(0).get("check_char"));
//			log.info("[产品包装-临时]---------------》检验内容  itemList ： "+itemList+"--------");
//			log.info("[产品包装-临时]---------------》检验内容  packSn ： "+packSn+"----------");
//			log.info("[产品包装-临时]---------------》检验内容  checkChar ： "+checkChar+"------");
//			log.info("[产品包装-临时]---------------》检验内容  supCode ： "+supCode+"--------");

			if (!packSn.contains(checkChar)) throw new Exception("此条码不符合检验规则！请确认产品是否无误！");

//			log.info("[产品包装-临时]---------------》检验内容  333333333333--------");
			//获取条码配置信息
			List<Map<String, Object>> list = getModelDisposition(productCodeId);
			if (list.size() <= 0 || list.isEmpty()) throw new Exception("此产品未配置条码规则以及检验信息，请先配置！");
			//查询sn是否已经包装
			if (checkPackSnIsExit(packSn) > 0) throw new Exception("此SN已包装，请勿重复扫码!");
			//SN校验长度
			int snLength = StringUtils.isBlank(String.valueOf(list.get(0).get("sn_length"))) ? 0:Integer.parseInt(String.valueOf(list.get(0).get("sn_length")));
			if (packSn.length() > snLength) throw new Exception("该SN超出校验长度请检查！");
//			log.info("[产品包装-临时]---------------》校验长度  snLength ： "+snLength+"《---------------实际长度："+packSn.length());

			//是否电测检验
			String isElectricalMeasurement = String.valueOf(list.get(0).get("is_voltage"));
			//是否气密检验
			String isAirtight = String.valueOf(list.get(0).get("is_airtight"));
			//是否网络分析
			String isNetWork = String.valueOf(list.get(0).get("is_network"));

			packNumber = String.valueOf(list.get(0).get("package_total"));
			minPackNumber = String.valueOf(list.get(0).get("small_package"));

			//条码生成规则ID
			packRuleId = String.valueOf(list.get(0).get("configure_id"));

//			List<Map<String,Object>> detectionList = checkElectricalMeasurement(packSn,"t_suh_electrical_measurement","SN");
//			//是否电测
//			if ("Y".equals(isElectricalMeasurement) && detectionList.size() < 1) throw new Exception("未查询到电测信息！");
//			if ("Y".equals(isElectricalMeasurement) && !detectionList.get(0).get("test_result").equals("PASS")) throw new Exception("电测不合格！");

			List<Map<String,Object>> detectionList = new ArrayList<>();
			List<Map<String,Object>> detectionList1 = new ArrayList<>();

			//判断三个表的电测数据 
			if ("Y".equals(isElectricalMeasurement)) {
				//是否电测检验，电测台testStation：1其他、2汇博、3永捷
				String packSn2 = "";
				String packSn3 = "";
				if ("2".equals(testStation)) {
					int itemCodeLen = itemCode.length();
					String suffix = packSn.substring(itemCodeLen); // 截取item_code后的部分
					packSn2 = itemCode + " " + suffix; // 中间加空格拼接
					String packSn1 = packSn2;

					// 处理packSn3：在itemCode后加空格，同时在HR前加空格
					String suffixWithHrSpace = suffix.replace("HR", " HR"); // 在HR前添加空格
					packSn3 = itemCode + " " + suffixWithHrSpace;


//					log.info("[产品包装-临时]-------222222222222222222--------》信息  packSn ： "+packSn1+"《----------------------");
					detectionList = checkElectricalMeasurement(packSn1,"t_sc_hb_em","COUNTER");
					detectionList1 = checkElectricalMeasurement(packSn3,"t_sc_hb_em","COUNTER");
					if (detectionList1.size() > 0) { detectionList = detectionList1; }
					//是否电测
					if (detectionList.size() < 1) throw new Exception("未查询到电测信息！");
					if (!detectionList.get(0).get("testresult").equals("OK")) throw new Exception("电测不合格！");
				} else if ("3".equals(testStation)) {
					int itemCodeLen = itemCode.length();
					String suffix = packSn.substring(itemCodeLen); // 截取item_code后的部分
					packSn2 = itemCode + " " + suffix; // 中间加空格拼接
					String packSn1 = packSn2;
//					log.info("[产品包装-临时]-------333333333333333333333333333333--------》信息  packSn ： "+packSn1+"《----------------------");
					detectionList = checkElectricalMeasurement(packSn1,"t_sc_yj_em","TEST_SN");
					//是否电测
					if (detectionList.size() < 1) throw new Exception("未查询到电测信息！");
					if (!detectionList.get(0).get("test_result").equals("ok")) throw new Exception("电测不合格！");
				} else {
//					log.info("[产品包装-临时]-------4444444444444444444--------》信息  packSn ： "+packSn+"《----------------------");
					detectionList = checkElectricalMeasurement(packSn,"t_suh_electrical_measurement","SN");
					//是否电测
					if (detectionList.size() < 1) throw new Exception("未查询到电测信息！");
					if (!detectionList.get(0).get("test_result").equals("PASS")) throw new Exception("电测不合格！");
				}

			}

			//是否气密 
			detectionList = checkElectricalMeasurement(packSn,"t_suh_airtight_info","SN");
			if ("Y".equals(isAirtight) && detectionList.size() < 1) throw new Exception("未查询到气密信息！");
			if ("Y".equals(isAirtight) && !detectionList.get(0).get("test_result").equals("OK")) throw new Exception("气密不合格！");
			//是否网络分析
			detectionList = checkElectricalMeasurement(packSn,"t_suh_network_info","SN");
			if ("Y".equals(isNetWork) && detectionList.size() < 1) throw new Exception("未查询到网络分析信息！");
			if ("Y".equals(isNetWork) && !detectionList.get(0).get("detection_status").equals("0")) throw new Exception("网络分析不合格！");

			//保存条码信息
			savePrintInfo(packSn,productCodeId,packNumber,station,minPackNumber,userDetails);

			String pSn = "";
			//检查数量是否达到最小包装数
			int minPackNum = getInProcessNum(pId);
			int minPack = Integer.parseInt(minPackNumber);
			int packCount = Integer.parseInt(packNumber);
			boolean isMinPack = false;
			for (int i = 1; i <= packCount/minPack; i++) {
				if (minPackNum == i*minPack) isMinPack = true;
			}
//			log.info("[产品包装-临时]---------------》信息  pId ： "+pId+"《----------------------");
//			log.info("[产品包装-临时]---------------》信息  packSn ： "+packSn+"《----------------------");
//			log.info("[产品包装-临时]---------------》信息  productCodeId ： "+productCodeId+"《----------------------");
//			log.info("[产品包装-临时]---------------》信息  minPackNum ： "+minPackNum+"《----------------------");
//			log.info("[产品包装-临时]---------------》信息  packCount ： "+packCount+"《----------------------");
//			log.info("[产品包装-临时]---------------》信息  isMinPack ： "+isMinPack+"《----------------------");
			//取余等于0则达到最小包装数
			if (isMinPack){
				resultMsg.put("code","3");
				resultMsg.put("msg","已达最小包装数！打印标签。");
				return (T) Result.success("包装成功", resultMsg);
			}
			resultMsg.put("code","1");
			resultMsg.put("msg","包装成功");
			return (T) Result.success("包装成功", resultMsg);
		} catch (Exception e) {
			log.error("[产品包装-临时]---------------》报错"+SyncBase.printError(e));
			resultMsg.put("code","-1");
			resultMsg.put("msg","包装失败!");
			return (T) Result.fail("包装失败!" + e.getMessage());
		}
	}

	/**
	 * 获取当前在制的包装数量
	 * @return
	 */
	public int getInProcessNum(String pid){
		String sql = "SELECT pack_num FROM t_suh_pack_print WHERE id = ? ";
		return ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{pid});
	}

	/**
	 * 查询sn是否已存在
	 * @param sn
	 * @return
	 */
	public int checkPackSnIsExit(String sn){
		String sql = "SELECT COUNT(1) FROM t_suh_pack_print_detail WHERE production_sn = ? ";
		return ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{sn});
	}


	/**
	 * 查询SN是否电测
	 * @param sn
	 * @return
	 */
	public List<Map<String, Object>> checkElectricalMeasurement(String sn,String tableName,String columnName){
		String sql = "SELECT * FROM "+tableName+"  WHERE "+columnName+" = ? ORDER BY create_time desc LIMIT 1";
		return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{sn});
	}


	/**
	 * 获取当前包装产品在制信息
	 * @param modelCode
	 * @return
	 */
	public List<Map<String, Object>> getInProcessPack(String modelCode,String station){
		String sql = "SELECT T1.MODEL_CODE,T1.PACK_SN,T1.PLAN_NUM,T1.PACK_NUM,T2.ID \n" +
				"FROM T_SUH_PACK_IN_PROCESS T1\n" +
				"LEFT JOIN T_SUH_PACK_PRINT T2 ON T1.PACK_SN = T2.PACK_SN\n" +
				"WHERE T1.MODEL_CODE = ? AND T1.STATION = ? AND T1.IP_STATUS = '1' ";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ modelCode,station });
		return list;
	}

	/*
	 * 获取当前在制袋信息
	 * @param packId
	 * @return
	 */
	public List<Map<String, Object>> getInProcessBag(String packId){
		String sql = "SELECT * FROM t_suh_pack_print_info WHERE pack_id = ? AND bag_status = '1' ";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ packId });
		return list;
	}

	/**
	 * 获取产品配置信息
	 * @param modelCodeId
	 * @return
	 */
	public List<Map<String, Object>> getModelDisposition(String modelCodeId){
		String sql = "SELECT configure_id,package_total,small_package,is_airtight,is_voltage,is_network,sn_length FROM T_SUH_PACKAGING_BARCODE WHERE item_id = ? ";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{ modelCodeId });
		return list;
	}

	/**
	 * 保存在制以及包装信息
	 * @param pSn
	 * @param productCode
	 * @param packNumber
	 * @param station
	 * @param userDetails
	 */
	public void savePrintInfo(String pSn, String productCode, String packNumber, String station, String minPack,UserDetail userDetails) throws Exception {
		SuhPackPrint packPrint = new SuhPackPrint();
		SuhPackPrintInfo packPrintInfo = new SuhPackPrintInfo();
		SuhPackPrintDetail packPrintDetail = new SuhPackPrintDetail();
		SuhPackInProcess packInProcess = new SuhPackInProcess();

		//获取在制箱信息
		List<Map<String,Object>> list = getInProcessPack(productCode,station);
		//查询是否存在在制信息，不存在则生成包装sn
		pId = list.size() > 0 ? String.valueOf(list.get(0).get("ID")):SyncBase.GetUUid();
		//获取在制袋信息
		List<Map<String,Object>> bagList = getInProcessBag(pId);
		bagId = bagList.size() > 0 ? String.valueOf(bagList.get(0).get("ID")):SyncBase.GetUUid();

		//箱包sn
		String packSn = "";
		//袋包sn
		String bagSn = "";
		String params;
		Map<String, Object> rulelist;
		String errMsg;
		if (list.size() <= 0){
			params = "M_PARAM:'" + productCode;
			//根据规则ID生成包装SN
			rulelist = new GetSnService().getSnByConfigureId(packRuleId, params, "1", "92cb9e0ea164219de0530c05a0bec331",
					"FA174AFF136D496A87B65443D22357E3");
			errMsg = String.valueOf(rulelist.get("errmsg"));
			if (StrKit.isNotBlank(errMsg)) {
//				log.info("[产品包装-临时-箱包条码生成异常：]---------------》errMsg:"+errMsg);
				throw new Exception(errMsg);
			} else {
				List<String> rules = (List<String>) rulelist.get("list");
				packSn = rules.get(0);
			}
//			log.info("[产品包装-临时]---------------》packRuleId:"+packRuleId);
//			log.info("[产品包装-临时]---------------》rulelist:"+rulelist);
			//添加箱包信息
			packPrint.setId(pId);
			packPrint.setDataAuth("FA174AFF136D496A87B65443D22357E3");
			packPrint.setCreateTime(new Date());
			packPrint.setCreateUser(userDetails.getId());
			packPrint.setDeptId("5f374e50f4b14de2b43227335901bbf2");
			packPrint.setDataVersion(0L);
			packPrint.setPackSn(packSn);
			packPrint.setModelCode(productCode);
			packPrint.setPackStatus("1");
			packPrint.setPackPlanNum(new BigDecimal(packNumber));
			packPrint.setStation(station);
			ServiceFacade.getDaoSupport().insert(packPrint);
			//保存在制信息
			packInProcess.setId(SyncBase.GetUUid());
			packInProcess.setDataAuth("FA174AFF136D496A87B65443D22357E3");
			packInProcess.setCreateTime(new Date());
			packInProcess.setCreateUser(userDetails.getId());
			packInProcess.setDeptId("5f374e50f4b14de2b43227335901bbf2");
			packInProcess.setDataVersion(0L);
			packInProcess.setPackSn(packSn);
			packInProcess.setStartTime(new Date());
			packInProcess.setPlanNum(new BigDecimal(packNumber));
			packInProcess.setModelCode(productCode);
			packInProcess.setIpStatus("1");
			packInProcess.setStation(station);
			ServiceFacade.getDaoSupport().insert(packInProcess);
		}
		if (bagList.size() <= 0){
			params = "M_PARAM:'" + productCode;
			//根据规则ID生成包装SN
			rulelist = new GetSnService().getSnByConfigureId("777cb8182b5945c9b1700a3ae5dedf1b", params, "1", "92cb9e0ea164219de0530c05a0bec331",
					"FA174AFF136D496A87B65443D22357E3");
			errMsg = String.valueOf(rulelist.get("errmsg"));
			if (StrKit.isNotBlank(errMsg)) {
//				log.info("[产品包装-临时-袋包条码生成异常：]---------------》errMsg:"+errMsg);
				throw new Exception(errMsg);
			} else {
				List<String> rules = (List<String>) rulelist.get("list");
				bagSn = rules.get(0);
			}
			//保存袋包信息
			packPrintInfo.setId(bagId);
			packPrintInfo.setDataAuth("FA174AFF136D496A87B65443D22357E3");
			packPrintInfo.setCreateTime(new Date());
			packPrintInfo.setCreateUser(userDetails.getId());
			packPrintInfo.setDeptId("5f374e50f4b14de2b43227335901bbf2");
			packPrintInfo.setDataVersion(0L);
			packPrintInfo.setPackId(pId);
			packPrintInfo.setBagSn(bagSn);
			packPrintInfo.setMdoelCodeId(productCode);
			packPrintInfo.setBagPlanNum(new BigDecimal(minPack));
			packPrintInfo.setBagStatus("1");
			ServiceFacade.getDaoSupport().insert(packPrintInfo);
		}
		//保存明细信息
		packPrintDetail.setId(SyncBase.GetUUid());
		packPrintDetail.setDataAuth("FA174AFF136D496A87B65443D22357E3");
		packPrintDetail.setCreateTime(new Date());
		packPrintDetail.setCreateUser(userDetails.getId());
		packPrintDetail.setDeptId("5f374e50f4b14de2b43227335901bbf2");
		packPrintDetail.setDataVersion(0L);
		packPrintDetail.setProductionSn(pSn);
		packPrintDetail.setProductionNum(new BigDecimal("1"));
		packPrintDetail.setBagId(bagId);
		packPrintDetail.setPackId(pId);
		ServiceFacade.getDaoSupport().insert(packPrintDetail);

		packSn = list.size() > 0 ? list.get(0).get("PACK_SN").toString():packSn;
		//更新箱包主表数量
		String sql = "WITH detail_summary AS (" +
				"  SELECT PACK_ID, COALESCE(SUM(PRODUCTION_NUM), 0) AS total " +
				"  FROM T_SUH_PACK_PRINT_DETAIL " +
				"  WHERE PACK_ID = ? " +
				"  GROUP BY PACK_ID" +
				") " +
				"UPDATE T_SUH_PACK_PRINT pp " +
				"SET PACK_NUM = ds.total " +
				"FROM detail_summary ds " +
				"WHERE pp.ID = ?";
		ServiceFacade.getDaoSupport().executeSQL( sql,pId,pId);
		//更新袋包表数量
		sql = "UPDATE t_suh_pack_print_info SET bag_num = (SELECT COALESCE(SUM(PRODUCTION_NUM), 0) FROM T_SUH_PACK_PRINT_DETAIL WHERE bag_id = ?) WHERE ID = ? ";
		ServiceFacade.getDaoSupport().executeSQL( sql,bagId,bagId);
		//更新在制表数量
		sql = "UPDATE T_SUH_PACK_IN_PROCESS SET PACK_NUM = (SELECT COALESCE(SUM(PRODUCTION_NUM), 0) FROM T_SUH_PACK_PRINT_DETAIL WHERE PACK_ID = ? ) WHERE PACK_SN = ? ";
		ServiceFacade.getDaoSupport().executeSQL( sql,pId,packSn);

	}

}
