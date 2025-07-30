
package moredev.wmsinfo.kanbanmode.port.http;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CaledarTimeUtil;
import moredev.common.cls.commonmode.DataBaseUtils;
import net.bytebuddy.asm.Advice.This;

/**
 *
 * 线体看板
 * 
 * @author 李长斌 2023-03-06
 */
public class LineCodeKanban implements IHttpService<Object> {
	private Logger logging = LoggerFactory.getLogger(LineCodeKanban.class);

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		Map<String, Object> allMap = new HashMap<String, Object>();
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		String jsonString = context.parseRequestBodyAsJson();
		Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
		String dataAuth = "";
		String whCode = "";
		String kbCode = StrKit.toString(requestMap.get("kbCode"));// 看板编码
		// 看板线体ID
		String areaId = "";
		// 线体生产情况
		int lineProductCount = 0;
		DataBaseUtils dbUtil = new DataBaseUtils();
		if (StrKit.isNotBlank(kbCode)) {
			// 看板配置
			List<Map<String, Object>> list = dbUtil.getKanBanInfo(kbCode);

			if (list.size() > 0) {
				dataAuth = list.get(0).get("KB_DATA_AUTH") + "";
				whCode = list.get(0).get("AREA_SN") + "";
				areaId = list.get(0).get("AREA_ID") + "";
				allMap.put("kanbanTitle", list.get(0).get("KANBAN_NAME") + "");// 传看板NAME
			} else {
				allMap.put("kanbanTitle", "");
			}

		}
		DecimalFormat df = new DecimalFormat("0.0");
		// 制令单信息
		List<Map<String, Object>> numberList = dbUtil.getOrderInfo(kbCode, dataAuth);
		// 基本信息
		List<Map<String, Object>> aLineBasicInfoList = new ArrayList<Map<String, Object>>();
		// 制令单达成率
		List<Map<String, Object>> orderRateList = new ArrayList<Map<String, Object>>();
		// 工单达成率
		List<Map<String, Object>> workOrderList = new ArrayList<Map<String, Object>>();
		// 生产数
		List<Map<String, Object>> achieveRateList = new ArrayList<Map<String, Object>>();
		if (null != numberList && numberList.size() > 0) {
			lineProductCount = isExistOnline(StrKit.toString(numberList.get(0).get("MO_NUMBER")), areaId, dataAuth);
			String moNumber=StrKit.toString(numberList.get(0).get("MO_NUMBER"));
			Map orderMaps = new HashMap();
			Map workMaps = new HashMap();
			Map maps = new HashMap();
			Map maps2 = new HashMap();
			maps2.put("NAME", "制令单号");
			maps2.put("VAL", moNumber );
			aLineBasicInfoList.add(maps2);
			maps2 = new HashMap();
			maps2.put("NAME", "机种");
			maps2.put("VAL", numberList.get(0).get("MODEL_CODE"));
			aLineBasicInfoList.add(maps2);
			maps2 = new HashMap();
			maps2.put("NAME", "加工面别");
			maps2.put("VAL", numberList.get(0).get("PRODUCT_SIDE_NAME"));
			aLineBasicInfoList.add(maps2);

			// 计划数
			int moPlanQty = StrKit.isBlankIfStr(numberList.get(0).get("PLAN_QTY")) ? 0
					: Integer.valueOf(numberList.get(0).get("PLAN_QTY").toString());
			// 产出数量
			int moOutputQty = StrKit.isBlankIfStr(numberList.get(0).get("OUTPUT_QTY")) ? 0
					: Integer.valueOf(numberList.get(0).get("OUTPUT_QTY").toString());
			int moInputQty = StrKit.isBlankIfStr(numberList.get(0).get("INPUT_QTY")) ? 0
					: Integer.valueOf(numberList.get(0).get("INPUT_QTY").toString());
			int proPlanQty = StrKit.isBlankIfStr(numberList.get(0).get("PRO_PLAN_QTY")) ? 0
					: Integer.valueOf(numberList.get(0).get("PRO_PLAN_QTY").toString());
			int proInputQty = StrKit.isBlankIfStr(numberList.get(0).get("PRO_INPUT_QTY")) ? 0
					: Integer.valueOf(numberList.get(0).get("PRO_INPUT_QTY").toString());
			
			int proOutputQty = StrKit.isBlankIfStr(numberList.get(0).get("PRO_OUTPUT_QTY")) ? 0
					: Integer.valueOf(numberList.get(0).get("PRO_OUTPUT_QTY").toString());

			// 在制品数
			int wipCount = moInputQty - moOutputQty;
			
			maps.clear();
			// float num = (float) moOutputQty / moPlanQty;
			// 修改 需要保证 moPlanQty不能为0 才能进行相除得到 num 达成率，如果moPlanQty为0 ，那么num直接等于 0f
			float num = 0f;
			if (moPlanQty != 0) {
				num = (float) moOutputQty * 100 / moPlanQty;
			}
			orderMaps.put("ORDER_RATE_NAME", "制令单达成率");
			orderMaps.put("ORDER_RATE_VAL", !"0.0".equals(df.format(num)) ? df.format(num) : "0.0");
			orderRateList.add(orderMaps);

			// 修改 需要保证 proPlanQty不能为0 才能进行相除得到 num 达成率，如果proPlanQty为0 ，那么num直接等于 0f
			if (proPlanQty != 0) {
				num = (float) proOutputQty *100 / proPlanQty;
			}
			workMaps.put("WORK_RATE_VAL", !"0.0".equals(df.format(num)) ? df.format(num) : "0.0");
			workMaps.put("WORK_RATE_NAME", "工单达成率");
			workOrderList.add(workMaps);

			// 修改 需要保证 moOutputQty不能为0 才能进行相除得到 num 达成率，如果moOutputQty为0 ，那么num直接等于 0f
			if (moOutputQty != 0) {
				num = (float) proOutputQty / moOutputQty;
			}
			// 产出数量
			maps.put("OUTPUT_NUM", moOutputQty);
			// 在制品
			maps.put("WORK_PROCESS", wipCount);
			// 未生产数 = 计划-产出
			maps.put("UNPRODUCT_NUM", moPlanQty - moOutputQty);
			achieveRateList.add(maps);

		}
		// 产品过站信息
		List<Map<String, Object>> productionSqlList = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> productionList = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> productionInfoLists = new ArrayList<Map<String, Object>>();
		Map sqlMapData = new HashMap();
		sqlMapData.put("DATA_AUTH", dataAuth);
		// 预警信息
		productionList = productStationInfo(dataAuth, areaId);
		Map productionListMap = new HashMap();
		Map productionInfoList = new HashMap();
		if (productionList != null) {

			for (int i = 0; i < productionList.size(); i++) {
				Map productionSqlMap = new HashMap();
				productionInfoList.put("productionWarn", productionList.get(i).get("WARNNUM"));
				productionSqlMap.put("MATERIAL_NAME", productionList.get(i).get("AREA_NAME"));
				productionSqlMap.put("MATERIAL_NUM", productionList.get(i).get("ITEM_QTY"));
				productionSqlList.add(productionSqlMap);
			}
			productionInfoList.put("materialList", productionSqlList);
		} else {
			productionInfoList.put("productionWarn", 0);
			productionInfoList.put("materialList", new Object[0]);
		}

		// 时段产量
		List<Map<String, Object>> timeProductionList = new ArrayList<Map<String, Object>>();

		timeProductionList = timeProduction2(dataAuth, areaId);
		Map<String, Integer> time = new HashMap<String, Integer>();
		if (timeProductionList.size() > 0 && timeProductionList != null) {
			Map<String, Object> timeMap = timeProductionList.get(0);
			if (Integer.valueOf(timeMap.get("BEGIN_TIME") != null ? timeMap.get("BEGIN_TIME").toString() : "0")
					% 2 == 1) {
				timeMap.put("BEGIN_TIME",
						String.format("%02d", Integer.valueOf((String) timeMap.get("BEGIN_TIME")) - 1));
			}
			if (Integer.valueOf(timeMap.get("END_TIME") != null ? timeMap.get("END_TIME").toString() : "0") % 2 == 1) {
				timeMap.put("END_TIME", String.format("%02d", Integer.valueOf((String) timeMap.get("END_TIME")) + 1));
			}
			if (timeMap.get("BEGIN_TIME") != null && timeMap.get("END_TIME") != null) {
				String timeStr = (String) timeMap.get("BEGIN_TIME") + "-" + timeMap.get("END_TIME");
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm"); // 时间格式化器
				LocalTime startTime = LocalTime.parse(timeStr.substring(0, 2) + ":00", formatter); // 起始时间
				LocalTime endTime = LocalTime.parse(timeStr.substring(3) + ":00", formatter); // 结束时间

				int intervalHours = 2; // 每个时间段的小时数

				while (startTime.isBefore(endTime)) {
					LocalTime next = startTime.plusHours(intervalHours);
					time.put(startTime.format(formatter) + "-" + next.format(formatter), 0); // 输出时间段
					startTime = next;
				}

			}
			// 计算产量数量
			List<Map<String, Object>> timeProCountList = timeProductionForWorkShop(kbCode, dataAuth);
			for (int i = 0; i < timeProCountList.size(); i++) {
				int inTime = 0;
				int proQty = 0;
				if (StrKit.isNotBlank((String) timeProCountList.get(i).get("IN_TIME"))) {
					inTime = Integer.valueOf((String) timeProCountList.get(i).get("IN_TIME"));
				}

				if (timeProductionList.get(i).get("PM_OUTPUT") != null) {
//						 proQty = ((StrKit.toString(timeProCountList.get(i).get("PM_OUTPUT")))).intValue();
					proQty = Integer.valueOf(StrKit.toString(timeProCountList.get(i).get("PM_OUTPUT")));
//								 ((BigDecimal)timeProCountList.get(i).get("PM_OUTPUT")).intValue();
				}

				inTime = inTime / 2 * 2;
				String key = String.format("%02d", inTime) + ":00" + "-" + String.format("%02d", inTime + 2) + ":00";
				if (time.containsKey(key)) {
					time.put(key, time.get(key) + proQty);
				}
			}
		}

		// 前五大不良
		List<Map<String, Object>> topFiveBadRateList = new ArrayList<Map<String, Object>>();
		topFiveBadRateList = topFiveBadRate(dataAuth, areaId);

		// 质量直通率
		List<Map<String, Object>> massPassRateList = massPassRate(areaId, dataAuth);
		List<Map<String, Object>> massPassRateList1=new ArrayList<Map<String,Object>>();
		if (massPassRateList.size()>0) {
			List<String> timeNames = massPassRateList.stream()
				.map(n -> StrKit.toString(n.get("TIME_NAME"))).distinct()
				.collect(Collectors.toList());
				timeNames.stream().forEach(n -> {
				    List<Map<String, Object>> timeNameList = massPassRateList.stream()
				        .filter(item -> StrKit.equals(StrKit.toString(item.get("TIME_NAME")), n))
				        .collect(Collectors.toList());
				     //求出fyp最终的率
				     BigDecimal fypRate = timeNameList.stream()
				    		.map(k-> new BigDecimal(StrKit.toString(k.get("FYP_RATE"))))
				    		.reduce(BigDecimal.ONE, BigDecimal::multiply).multiply(new BigDecimal(100)).setScale(2, RoundingMode.HALF_UP);
						Map<String,Object> map2=new HashMap<String, Object>();
						map2.put("TIME_NO",n+"点");
						map2.put("PASS_RATE",fypRate);
						massPassRateList1.add(map2);
				});
		}
		
		
		// UPH
		List<Map<String, Object>> uphList = getUphList(dataAuth, areaId);

		// 车间基本信息
		List<Map<String, Object>> workShopBasicInfoList = new ArrayList<Map<String, Object>>();
		Map<String, Object> workClassMap = CaledarTimeUtil.getWorkClass(whCode, dataAuth);
		String workClass = StrKit.toString(workClassMap.get("M_GROUP"));
		// 线长
		List<Map<String, Object>> lineList =lineInfo(kbCode, dataAuth,workClass);
		Map<String, Object> nameMap;
		if (null != lineList && lineList.size() > 0) {
			nameMap = lineList.get(0);
		} else {
			nameMap = new HashMap<String, Object>();
			nameMap.put("IMG", "");
			nameMap.put("NAME", "");
		}
		List<Map<String, Object>> basicList = new ArrayList<Map<String, Object>>();
		Map<String, Object> basMap = new HashMap<String, Object>();
		if (lineProductCount > 0) {
			basMap.put("NAME", "生产情况");
			basMap.put("VALUE", "上线");
		} else {
			basMap.put("NAME", "生产情况");
			basMap.put("VALUE", "下线");
		}

		basicList.add(basMap);

		basMap = new HashMap<String, Object>();
		if (uphList == null || uphList.size() == 0) {
			basMap.put("NAME", "实际UPH");
			basMap.put("VALUE", "0");
			basicList.add(basMap);
		} else {
			String qty = StrKit.isNotBlank(uphList.get(0).get("PRO_QTY"))
					? StrKit.toString(uphList.get(0).get("PRO_QTY"))
					: "0";
			basMap.put("NAME", "实际UPH");
			basMap.put("VALUE", qty);
			basicList.add(basMap);
		}

		nameMap.put("BASIC_INFO", basicList);
		workShopBasicInfoList.add(nameMap);

		allMap.put("workShopBasicInfoList", workShopBasicInfoList);
		allMap.put("aLineBasicInfoList", aLineBasicInfoList);
		allMap.put("productionInfoList", productionInfoList);
		allMap.put("orderRateList", orderRateList);
		allMap.put("workOrderList", workOrderList);
		allMap.put("achieveRateList", achieveRateList);
		allMap.put("timeProductionList", timeProductionList);
		allMap.put("topFiveBadRateList", topFiveBadRateList);
		allMap.put("massPassRateList", massPassRateList1);
		return Result.success(allMap);
	}

	/**
	 * 低位预警
	 * @param dataAuth
	 * @param areaId
	 * @return
	 */
	private List<Map<String, Object>> productStationInfo(String dataAuth, String areaId) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "select ITEM_CODE AREA_NAME,SUM(ITEM_QTY)ITEM_QTY,MAX(WARNNUM) WARNNUM from (SELECT T3.ITEM_CODE,  \n" + 
					"           (SELECT COALESCE(SUM(TA1.ITEM_QTY), 0)  \n" + 
					"              FROM V_WIP_STATION_ITEM TA1  \n" + 
					"             WHERE TA1.MO_NUMBER = T1.MO_NUMBER  \n" + 
					"               AND TA1.DATA_AUTH = T1.DATA_AUTH  \n" + 
					"               AND TA1.TRACK_TYPE = T1.TRACK_TYPE  \n" + 
					"               AND TA1.LOADPOINT = T1.LOADPOINT  \n" + 
					"               AND TA1.CHANEL_SN = T1.CHANEL_SN  \n" + 
					"               AND TA1.ITEM_CODE_ID = T1.ITEM_CODE_ID) AS ITEM_QTY,  \n" + 
					"           (SELECT ITEM_QTY  \n" + 
					"              FROM T_CO_LOW_WARNING_CONFIG  \n" + 
					"             WHERE PRODUCT_STEP = T4.PRODUCT_STEP  \n" + 
					"               AND DATA_AUTH =?  \n" + 
					"               AND ROWNUM ='1'  \n" + 
					"              ) AS WARNNUM  \n" + 
					"      FROM T_CO_MATERIAL_ONLINE T1  \n" + 
					"      LEFT JOIN T_PM_PROJECT_BASE T2  \n" + 
					"        ON T1.PROJECT_ID = T2.ID  \n" + 
					"      LEFT JOIN T_CO_ITEM T3  \n" + 
					"        ON T1.ITEM_CODE_ID=T3.ID  \n" + 
					"  LEFT JOIN T_PM_MO_BASE T4 ON T1.MO_NUMBER = T4.MO_NUMBER \r\n"+
					"      WHERE  T1.DATA_AUTH = ? \n" + 
					"       AND T1.AREA_ID =? \n" + 
					"      AND  ( \n" + 
					"            SELECT \n" + 
					"              coalesce( SUM( TA1.ITEM_QTY ), 0 )  \n" + 
					"            FROM \n" + 
					"              V_WIP_STATION_ITEM TA1  \n" + 
					"            WHERE \n" + 
					"              TA1.MO_NUMBER = T1.MO_NUMBER  \n" + 
					"              AND TA1.DATA_AUTH = T1.DATA_AUTH  \n" + 
					"              AND TA1.TRACK_TYPE = T1.TRACK_TYPE  \n" + 
					"              AND TA1.LOADPOINT = T1.LOADPOINT  \n" + 
					"              AND TA1.CHANEL_SN = T1.CHANEL_SN  \n" + 
					"              AND TA1.ITEM_CODE_ID = T1.ITEM_CODE_ID  \n" + 
					"        ) <= ( SELECT ITEM_QTY FROM T_CO_LOW_WARNING_CONFIG WHERE PRODUCT_STEP = T4.PRODUCT_STEP AND DATA_AUTH =?)\n" + 
					"\n" + 
					"    )  \n" + 
					"    GROUP BY ITEM_CODE \n" + 
					"    ORDER BY ITEM_CODE";
		} else {
			sql = "select ITEM_CODE AREA_NAME,SUM(ITEM_QTY)ITEM_QTY,MAX(WARNNUM) WARNNUM from (SELECT T3.ITEM_CODE,  \n" + 
					"					           (SELECT COALESCE(SUM(TA1.ITEM_QTY), 0)  \n" + 
					"					              FROM V_WIP_STATION_ITEM TA1  \n" + 
					"					             WHERE TA1.MO_NUMBER = T1.MO_NUMBER  \n" + 
					"					               AND TA1.DATA_AUTH = T1.DATA_AUTH  \n" + 
					"					               AND TA1.TRACK_TYPE = T1.TRACK_TYPE  \n" + 
					"					               AND TA1.LOADPOINT = T1.LOADPOINT  \n" + 
					"					               AND TA1.CHANEL_SN = T1.CHANEL_SN  \n" + 
					"					               AND TA1.ITEM_CODE_ID = T1.ITEM_CODE_ID) AS ITEM_QTY,  \n" + 
					"					           (SELECT ITEM_QTY  \n" + 
					"					              FROM T_CO_LOW_WARNING_CONFIG  \n" + 
					"					             WHERE PRODUCT_STEP = T4.PRODUCT_STEP  \n" + 
					"					               AND DATA_AUTH =?  \n" + 
					"					               LIMIT 1 \n" + 
					"					              ) AS WARNNUM  \n" + 
					"					      FROM T_CO_MATERIAL_ONLINE T1  \n" + 
					"					      LEFT JOIN T_PM_PROJECT_BASE T2  \n" + 
					"					        ON T1.PROJECT_ID = T2.ID  \n" + 
					"					      LEFT JOIN T_CO_ITEM T3  \n" + 
					"					        ON T1.ITEM_CODE_ID=T3.ID  \n" + 
					" 						 LEFT JOIN T_PM_MO_BASE T4 ON T1.MO_NUMBER = T4.MO_NUMBER \r\n"+
					"					      WHERE \n" + 
					"									( \n" + 
					"										SELECT \n" + 
					"											coalesce( SUM( TA1.ITEM_QTY ), 0 )  \n" + 
					"										FROM \n" + 
					"											V_WIP_STATION_ITEM TA1  \n" + 
					"										WHERE \n" + 
					"											TA1.MO_NUMBER = T1.MO_NUMBER  \n" + 
					"											AND TA1.DATA_AUTH = T1.DATA_AUTH  \n" + 
					"											AND TA1.TRACK_TYPE = T1.TRACK_TYPE  \n" + 
					"											AND TA1.LOADPOINT = T1.LOADPOINT  \n" + 
					"											AND TA1.CHANEL_SN = T1.CHANEL_SN  \n" + 
					"											AND TA1.ITEM_CODE_ID = T1.ITEM_CODE_ID  \n" + 
					"								) <= ( SELECT ITEM_QTY FROM T_CO_LOW_WARNING_CONFIG WHERE PRODUCT_STEP = T4.PRODUCT_STEP AND DATA_AUTH =?)\n" + 
					"								  AND T1.DATA_AUTH = ?\n" + 
					"					       AND T1.AREA_ID =?\n" + 
					"					    ) A \n" + 
					"					    GROUP BY ITEM_CODE \n" + 
					"					   ORDER BY SUM(ITEM_QTY)";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, dataAuth, dataAuth,dataAuth,areaId);
		return list;
	}

	/**
	 * 该制令单是否存在在线制令单信息表中
	 * 
	 * @param string
	 * @param areaId
	 * @param dataAuth
	 * @return
	 */
	private int isExistOnline(String mo_number, String areaId, String dataAuth) {
		int count = 0;
		String sql = "SELECT\n" + "	COUNT(1) \n" + "FROM\n" + "	T_PM_MO_ONLINE T \n" + "WHERE\n"
				+ "	T.AREA_ID = ? \n" + "	AND T.MO_NUMBER = ? \n" + "	AND T.DATA_AUTH =  ? ";
		count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { areaId, mo_number, dataAuth });
		return count;
	}

	/**
	 * 在制品数
	 * 
	 * @param whCode
	 * @param dataAuth
	 * @param moNumber 
	 * @return
	 */
	private int getWipPackCount(String whCode, String dataAuth, String moNumber) {
		int count = 0;
		String sql = "SELECT COUNT(1) FROM T_WIP_TRACKING WHERE WORK_STATIONSN IN (\n"
				+ "  SELECT AREA_SN FROM T_CO_AREA WHERE PARENT_SN=? \n" + ") AND DATA_AUTH = ? AND MO_NUMBER = ? ";
		count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { whCode, dataAuth,moNumber});
		return count;
	}

	/**
	 * 基础信息
	 * @param kbCode
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> timeProductionForWorkShop(String kbCode, String dataAuth) {

		String type = ServiceFacade.getDaoSupport().getDbType().getName();

		String sql = "";

		Map<String, String> params = new HashMap<String, String>();

		if ("oracle".equals(type) || "dm".equals(type)) {

			sql = "SELECT\r\n" +
					"	TO_CHAR(MAX(BEGIN_TIME), 'FMHH24') AS IN_TIME,\r\n" +
					"	SUM_CHECK,\r\n" +
					"	SUM(CASE WHEN GROUP_CODE = (SELECT\r\n" +
					"	T3.GROUP_CODE AS MO_INPUT_ID\r\n" +
					"FROM\r\n" +
					"	T_CO_TECHNICS T1\r\n" +
					"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" +
					"	T2.TECH_ID = T1.ID\r\n" +
					"LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID  = T3.ID \r\n" +
					"WHERE\r\n" +
					"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_INPUT, \r\n"+
					"	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" +
					"	T3.GROUP_CODE\r\n" +
					"FROM\r\n" +
					"	T_CO_TECHNICS T1\r\n" +
					"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" +
					"	T2.TECH_ID = T1.ID\r\n" +
					"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" +
					"WHERE\r\n" +
					"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_OUTPUT, \r\n"+
					"	SUM(CASE WHEN ERROR_FLAG = '1' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS NG_QTY, \r\n" +
					"	SUM(CASE WHEN ERROR_FLAG = '3' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS SCRAP_QTY\r\n" +
					"FROM\r\n" +
					"	(SELECT MAX(BEGIN_TIME) AS BEGIN_TIME, SUM_CHECK,AREA_SN, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG FROM \r\n"+
					"	(\r\n" +
					"	SELECT\r\n" +
					"		A.BEGIN_TIME,\r\n" +
					"		A.SUM_CHECK,\r\n" +
					"		A.AREA_SN,\r\n" +
					"		A.MO_NUMBER,\r\n" +
					"		A.PRO_SN,\r\n" +
					"		B.PRO_QTY,\r\n" +
					"		B.GROUP_CODE,\r\n" +
					"		B.ERROR_FLAG\r\n" +
					"	FROM\r\n" +
					"		(\r\n" +
					"		SELECT \r\n" +
					"			T1.IN_TIME AS BEGIN_TIME,\r\n" +
					"			MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" +
					"			T3.AREA_SN,\r\n" +
					"			T1.MO_NUMBER,\r\n" +
					"			T1.PRO_SN,\r\n" +
					"			T1.ID\r\n" +
					"		FROM T_WIP_DETAIL T1\r\n" +
					"		LEFT JOIN T_PM_MO_BASE T2 ON\r\n" +
					"					T1.MO_NUMBER = T2.MO_NUMBER\r\n" +
					"		LEFT JOIN T_CO_AREA T3 ON\r\n" +
					"			T2.AREA_ID = T3.ID\r\n" +
					"		LEFT JOIN T_CO_BOM T5 ON\r\n" +
					"			T2.MODEL_CODE_ID = T5.ID\r\n" +
					"		LEFT JOIN T_CO_ITEM T4 ON\r\n" +
					"			T5.ITEM_CODE_ID = T4.ID\r\n" +
					"		WHERE\r\n" +
					"			1 = 1\r\n" +
					"			AND T1.DATA_AUTH = :DATA_AUTH\r\n" +
					"			AND T3.ID IN (SELECT AREA.ID AS AREA_SN FROM(\r\n" +
					"							select t.AREA_SN,T.KANBAN_NAME from T_CO_KANBAN_CONFIG t   WHERE 1=1 AND T.KANBAN_CODE=:KBCODE) A\r\n"+
					"							LEFT JOIN T_CO_AREA AREA ON  AREA.PARENT_SN=A.AREA_SN)\r\n" +
					"				AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') =TO_CHAR(SYSDATE ,'yyyy-MM-dd')\r\n" +
					"--			AND T1.IN_TIME BETWEEN TO_DATE('2023-10-19 00:00:00', 'yyyy-MM-dd HH24:mi:ss') AND TO_DATE('2023-10-19 23:59:59', 'yyyy-MM-dd HH24:mi:ss')\r\n"+
					"		GROUP BY\r\n" +
					"			T3.AREA_SN,\r\n" +
					"			T1.MO_NUMBER,\r\n" +
					"			T1.PRO_SN,\r\n" +
					"			T1.ID,\r\n" +
					"			T1.IN_TIME) A\r\n" +
					"	LEFT JOIN (\r\n" +
					"		SELECT\r\n" +
					"			T.ID,\r\n" +
					"			       T.PRO_SN,\r\n" +
					"			       T.PRO_QTY,\r\n" +
					"			       T.GROUP_CODE,\r\n" +
					"			       T.MO_NUMBER,\r\n" +
					"			       T.ERROR_FLAG,\r\n" +
					"			       T10.PROJECT_NO,\r\n" +
					"			       T.IN_TIME\r\n" +
					"		FROM\r\n" +
					"			T_WIP_DETAIL T\r\n" +
					"		LEFT JOIN T_PM_PROJECT_BASE T10\r\n" +
					"				ON\r\n" +
					"			T10.ID = T.PROJECT_ID) B ON\r\n" +
					"		B.ID = A.ID ) GROUP BY AREA_SN,MO_NUMBER,GROUP_CODE,PRO_SN, SUM_CHECK) WIP\r\n" +
					"WHERE GROUP_CODE IS NOT NULL \r\n" +
					"GROUP BY\r\n" +
					"	SUM_CHECK, AREA_SN";

		} else {

			sql = "SELECT T\r\n" +
					"	.BEGIN_TIME,\r\n" +
					"	T.END_TIME,\r\n" +
					"	SUBSTR( TO_CHAR( T.BEGIN_TIME, 'YYYY-MM-DD HH24:MI:SS' ), 12, 8 ) BEGIN_TIME,\r\n" +
					"	SUBSTR( TO_CHAR( T.END_TIME, 'YYYY-MM-DD HH24:MI:SS' ), 12, 8 ) END_TIME,\r\n" +
					"	SUBSTR( TO_CHAR( T.BEGIN_TIME, 'YYYY-MM-DD HH24:MI:SS' ), 12, 2 ) || '-' || SUBSTR( TO_CHAR( T.END_TIME, 'YYYY-MM-DD HH24:MI:SS' ), 12, 2 ) TIMEPUT_NO,\r\n"+
					"	SUM ( T.MO_OUTPUT ) TIMEPUT_NUM \r\n" +
					"FROM\r\n" +
					"	T_MID_PRODUCT_STATISTIC\r\n" +
					"	T LEFT JOIN T_CO_AREA A ON T.AREA_SN = A.AREA_SN \r\n" +
					"	AND T.DATA_AUTH = A.DATA_AUTH\r\n" +
					"	LEFT JOIN T_CO_KANBAN_CONFIG KB ON A.PARENT_SN = KB.AREA_SN \r\n" +
					"	AND KB.kanban_code =:KBCODE \r\n" +
					"WHERE\r\n" +
					"	1 = 1 \r\n" +
					"	AND TO_CHAR( T.WORK_DATE, 'yyyy-MM-dd' ) = SUBSTR( TO_CHAR( NOW(), 'yyyy-mm-dd hh24:mi:ss' ), 1, 10 ) \r\n"+
//					 		"	AND T.DATA_AUTH = : DATA_AUTH \r\n" + 
					"GROUP BY\r\n" +
					"	T.BEGIN_TIME,\r\n" +
					"	T.END_TIME \r\n" +
					"ORDER BY\r\n" +
					"	T.BEGIN_TIME ASC";
		}

		params.put("KBCODE", kbCode);

		params.put("DATA_AUTH", dataAuth);

		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, params);

		list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);

		return list;

	}

	/**
	 * 时段产量
	 * @param dataAuth
	 * @param areaId
	 * @return
	 */
	private List<Map<String, Object>> timeProduction2(String dataAuth, String areaId) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		Map<String, String> params = new HashMap<String, String>();
		List<Map<String, Object>> list = new ArrayList<>();
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT B.TIME_NO,COALESCE(A2.TIME_PRONUM,B.TIME_PRONUM) AS  TIME_PRONUM FROM (\r\n" +
					" SELECT CONCAT(TO_CHAR(IN_TIME, 'FMHH24'),'点') TIME_NO, SUM(PRO_QTY) TIME_PRONUM\r\n"
					+ "   FROM (SELECT T.IN_TIME, T.PRO_QTY\r\n" + "           FROM T_WIP_DETAIL T\r\n"
					+ "           LEFT JOIN T_CO_AREA T1\r\n" + "             ON T.WORK_STATIONID = T1.ID\r\n"
					+ "          WHERE T1.PARENT_ID = ? \r\n" + "            AND T.DATA_AUTH = ? \r\n"
					+ "            AND T.IN_TIME >= TRUNC(SYSDATE)\r\n"
					+ "            AND T.IN_TIME < TRUNC(SYSDATE) + 1\r\n" + "            AND T.ROUTE_END = 'Y' AND T.SC_END = 'N' \r\n"
					+ "         UNION\r\n" + "         SELECT IN_TIME, PRO_QTY\r\n"
					+ "           FROM (SELECT T.IN_TIME,\r\n" + "                        T.PRO_QTY,\r\n"
					+ "                        ROW_NUMBER() OVER(PARTITION BY T.PRO_SN ORDER BY T.IN_TIME ASC) RN\r\n"
					+ "                   FROM T_WIP_DETAIL T\r\n" + "                   LEFT JOIN T_CO_AREA T1\r\n"
					+ "                     ON T.WORK_STATIONID = T1.ID\r\n"
					+ "                  WHERE T1.PARENT_ID = ?\r\n" + "                    AND T.DATA_AUTH = ? \r\n"
					+ "                    AND T.IN_TIME >= TRUNC(SYSDATE)\r\n"
					+ "                    AND T.IN_TIME < TRUNC(SYSDATE) + 1\r\n"
					+ "                    AND T.SC_END = 'Y')\r\n" + "          WHERE RN = '1') A\r\n"
					+ "  GROUP BY TO_CHAR(IN_TIME, 'FMHH24')" + "ORDER BY TO_CHAR(IN_TIME, 'FMHH24') ASC) A2 "
					+"  RIGHT JOIN  (SELECT \r\n" 
					+"    CONCAT(TO_CHAR(TIMESTAMP  '2024-01-01 00:00:00' + (LEVEL-1)/24,'FMHH24'),'点') AS TIME_NO,\r\n" 
					+"    CAST(TO_CHAR(TIMESTAMP  '2024-01-01 00:00:00' + (LEVEL-1)/24,'FMHH24') AS INT) AS H,\r\n"  
					+"     0 AS TIME_PRONUM \r\n"
					+"     FROM DUAL CONNECT BY LEVEL <= COALESCE((SELECT CAST(TO_CHAR(COALESCE(G.WORK_END,G2.WORK_END),'FMHH24') AS INT) FROM T_CO_KANBAN_CONFIG C  \r\n" 
					+"     LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL D ON C.ID = D.CODE \r\n"
					+"    LEFT JOIN T_CO_AREA E ON C.AREA_ID = E.ID \r\n" 
					+"    LEFT JOIN T_CO_CALENDAR_WORKTIME G ON E.AREA_SN = G.AREA_SN AND D.WORK_CLASS = G.WORK_CLASS \r\n"  
					+"     LEFT JOIN T_CO_CALENDAR_WORKTIME G2 ON E.PARENT_SN  = G2.AREA_SN \r\n"
					+"    WHERE AREA_ID =? AND ROWNUM =1 ),19) ORDER BY H) B  \r\n" 
					+"   ON A2.TIME_NO = B.TIME_NO where B.H >=  COALESCE((SELECT CAST(TO_CHAR(COALESCE(G.WORK_BEGIN,G2.WORK_BEGIN),'FMHH24') AS INT) FROM T_CO_KANBAN_CONFIG C  \r\n" 
					+"    LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL D ON C.ID = D.CODE \r\n" 
					+"   LEFT JOIN T_CO_AREA E ON C.AREA_ID = E.ID \r\n"  
					+"   LEFT JOIN T_CO_CALENDAR_WORKTIME G ON E.AREA_SN = G.AREA_SN AND D.WORK_CLASS = G.WORK_CLASS \r\n" 
					+"   LEFT JOIN T_CO_CALENDAR_WORKTIME G2 ON E.PARENT_SN  = G2.AREA_SN \r\n" 
					+"    WHERE AREA_ID =? AND ROWNUM =1 ),8) ORDER BY B.H";
				list = ServiceFacade.getDaoSupport().queryForMapList(sql, areaId,dataAuth,areaId,dataAuth,areaId,areaId);
		} else {
			sql = "SELECT B.TIME_NO,COALESCE(A2.TIME_PRONUM,B.TIME_PRONUM) AS  TIME_PRONUM FROM (\r\n" +
					"    SELECT  CONCAT(TO_CHAR(IN_TIME, 'FMHH24')::NUMERIC,'点') AS TIME_NO, SUM(PRO_QTY) AS TIME_PRONUM\n" + 
					"    FROM (\n" + 
					"        SELECT T.IN_TIME, T.PRO_QTY\n" + 
					"        FROM T_WIP_DETAIL T\n" + 
					"        LEFT JOIN T_CO_AREA T1 ON T.WORK_STATIONID = T1.ID\n" + 
					"        WHERE T1.PARENT_ID = ?\n" + 
					"            AND T.DATA_AUTH =?\n" + 
					"            AND T.IN_TIME >= now()::date\n" + 
					"            AND T.IN_TIME < now() + INTERVAL '1 day'\n" + 
					"            AND T.ROUTE_END = 'Y' AND T.SC_END = 'N'\n" + 
					"        UNION\n" + 
					"        SELECT IN_TIME, PRO_QTY\n" + 
					"        FROM (\n" + 
					"            SELECT T.IN_TIME, T.PRO_QTY,\n" + 
					"                ROW_NUMBER() OVER(PARTITION BY T.PRO_SN ORDER BY T.IN_TIME ASC) AS RN\n" + 
					"            FROM T_WIP_DETAIL T\n" + 
					"            LEFT JOIN T_CO_AREA T1 ON T.WORK_STATIONID = T1.ID\n" + 
					"            WHERE T1.PARENT_ID =?\n" + 
					"                AND T.DATA_AUTH = ?\n" + 
					"                AND T.IN_TIME >= now()::date\n" + 
					"                AND T.IN_TIME < now() + INTERVAL '1 day'\n" + 
					"                AND T.SC_END = 'Y'\n" + 
					"        ) a\n" + 
					"        WHERE RN = 1\n" + 
					"    ) A\n" + 
					"    GROUP BY TO_CHAR(IN_TIME, 'FMHH24')::NUMERIC\n" + 
					"    ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS NUMERIC)) A2 \n" + 
					"	RIGHT JOIN  (SELECT CONCAT(TO_CHAR(HOUR,'FMHH24'),'点') AS TIME_NO,CAST(TO_CHAR(HOUR,'FMHH24') AS INT) H, 0 AS TIME_PRONUM\r\n" + 
					"	FROM GENERATE_SERIES( '2024-01-01 00:00'::TIMESTAMP,'2024-01-01 23:00','1 hour') HOUR ) B\r\n" + 
					"	ON A2.TIME_NO = B.TIME_NO where B.H IN (\r\n"+
					"	SELECT GENERATE_SERIES(CAST(TO_CHAR(COALESCE(G.WORK_BEGIN,G2.WORK_BEGIN),'FMHH24') AS INT),\r\n"+
					" 	CAST(TO_CHAR(COALESCE(G.WORK_END,G2.WORK_END),'FMHH24') AS INT)) FROM T_CO_KANBAN_CONFIG C \r\n" + 
					"					LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL D ON C.ID = D.CODE\r\n" + 
					"					LEFT JOIN T_CO_AREA E ON C.AREA_ID = E.ID\r\n" + 
					"					LEFT JOIN T_CO_CALENDAR_WORKTIME G ON E.AREA_SN = G.AREA_SN AND D.WORK_CLASS = G.WORK_CLASS\r\n" + 
					"					LEFT JOIN T_CO_CALENDAR_WORKTIME G2 ON E.PARENT_SN  = G2.AREA_SN\r\n" + 
					"					WHERE AREA_ID =?)";
			list = ServiceFacade.getDaoSupport().queryForMapList(sql,areaId,dataAuth,areaId,dataAuth,areaId);
		}
		list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 获取过站记录
	 * 
	 * @param dataAuth
	 * @return
	 */
	private List<Map<String, Object>> getUphList(String dataAuth, String areaId) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql="SELECT COALESCE(SUM(a.PRO_QTY), 0) AS PRO_QTY FROM  \r\n" + 
					"  (SELECT T.PRO_QTY FROM T_WIP_DETAIL T\r\n" + 
					"  left JOIN T_CO_AREA t1\r\n" + 
					"   oN T.WORK_STATIONID=t1.id\r\n" + 
					" WHERE T.DATA_AUTH = ?\r\n" + 
					"   AND T1.PARENT_ID=?\r\n" + 
					"  AND TRUNC(T.IN_TIME,'FMHH24') = TRUNC(SYSDATE,'FMHH24')  \r\n "+ 
					" AND T.ROUTE_END = 'Y'  AND T.SC_END = 'N'"+
					" UNION ALL SELECT a.PRO_QTY FROM (\r\n" + 
					" SELECT T.PRO_QTY,ROW_NUMBER() OVER(PARTITION BY T.PRO_SN ORDER BY T.IN_TIME ASC) AS RN \r\n" + 
					"  FROM T_WIP_DETAIL T \r\n" + 
					" LEFT JOIN T_CO_AREA t1 \r\n" + 
					"  ON T.WORK_STATIONID=t1.id \r\n" + 
					"  WHERE T.DATA_AUTH = ? \r\n" + 
					"  AND T1.PARENT_ID=?  \r\n" + 
					" AND TRUNC(T.IN_TIME,'FMHH24') = TRUNC(SYSDATE,'FMHH24')   \r\n" + 
					"  AND T.SC_END = 'Y') a) A";
		} else {
			sql = "SELECT COALESCE(SUM(a.PRO_QTY), 0) AS PRO_QTY FROM\r\n" + 
					"  (SELECT T.PRO_QTY FROM T_WIP_DETAIL T\r\n" + 
					"  LEFT JOIN T_CO_AREA t1\r\n" + 
					"   ON T.WORK_STATIONID=t1.id\r\n" + 
					" WHERE T.DATA_AUTH = ?\r\n" + 
					"   AND T1.PARENT_ID=? \r\n" + 
					"   AND DATE_TRUNC('hour',T.IN_TIME) = DATE_TRUNC('hour',NOW()) \r\n "+ 
					" AND T.ROUTE_END = 'Y'  AND T.SC_END = 'N'"+
					" UNION ALL SELECT a.PRO_QTY FROM (\r\n" + 
					" SELECT T.PRO_QTY,ROW_NUMBER() OVER(PARTITION BY T.PRO_SN ORDER BY T.IN_TIME ASC) AS RN \r\n" + 
					"  FROM T_WIP_DETAIL T \r\n" + 
					" LEFT JOIN T_CO_AREA t1 \r\n" + 
					"  ON T.WORK_STATIONID=t1.id \r\n" + 
					"  WHERE T.DATA_AUTH = ? \r\n" + 
					"  AND T1.PARENT_ID=?  \r\n" + 
					" AND DATE_TRUNC('hour',T.IN_TIME) = DATE_TRUNC('hour',NOW())  \r\n" + 
					"  AND T.SC_END = 'Y') a) A";
					
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, dataAuth, areaId,dataAuth, areaId);
		list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 线体看板-质量直通率
	 * 
	 * @param kbCode
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> massPassRate(String areaId, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "select time_name,WORK_STATIONSN,count_qty,oK_qty,group_name,\n" + 
					"    decode(count_qty,0,0, round(to_number(oK_qty)/to_number(count_qty),4)) fyp_qty\n" + 
					"from \n" + 
					" (\n" + 
					"  SELECT TO_CHAR(IN_TIME, 'FMHH24') time_name,WORK_STATIONSN,count(*) count_qty,max(group_name)group_name,\n" + 
					"         SUM(case when ERROR_FLAG ='0' then 1 else 0 end) oK_qty\n" + 
					"        FROM (\n" + 
					"          SELECT T.IN_TIME,t.pro_sn,t.WORK_STATIONsn,t.group_name,T.ERROR_FLAG,T.SC_END,   \n" + 
					"                     ROW_NUMBER() OVER(PARTITION BY T.PRO_SN,t.WORK_STATIONsn ORDER BY T.IN_TIME ASC,T.ERROR_FLAG DESC ) RN \n" + 
					"                FROM T_WIP_DETAIL T \n" + 
					"                LEFT JOIN T_CO_AREA T1 \n" + 
					"                  ON T.WORK_STATIONID = T1.ID \n" + 
					"					LEFT JOIN T_WIP_ERROR T4 \r\n" + 
					"	  				   ON T.ID =T4.WD_ID\r\n" + 
					"               WHERE T1.PARENT_ID = ? \n" + 
					"                 AND T.DATA_AUTH = ? \n" + 
					"                 AND T.IN_TIME >= trunc(sysdate)\n" + 
					"                 AND T.IN_TIME < trunc(sysdate)+1\n" + 
					"				  AND COALESCE(T4.IS_MISTAKE,'N') <> 'Y' \r\n" + 					
					"              ) A \n" + 
					"       WHERE RN = '1'\n" + 
					"    GROUP BY TO_CHAR(IN_TIME, 'FMHH24'),WORK_STATIONSN ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)\n" + 
					"  )B";
		} else {
			sql = "select time_name,WORK_STATIONSN,count_qty,oK_qty,group_name,\n" + 
					"	 case when count_qty = 0 then 0 else  round(oK_qty::NUMERIC/ count_qty::NUMERIC,4) END fyp_rate\n" + 
					"from \n" + 
					" (\n" + 
					"	SELECT TO_CHAR(IN_TIME, 'FMHH24') time_name,WORK_STATIONSN,count(*) count_qty,max(group_name)group_name,\n" + 
					"	       SUM(case when ERROR_FLAG ='0' then 1 else 0 end) oK_qty\n" + 
					"				FROM (\n" + 
					"					SELECT T.IN_TIME,t.pro_sn,t.WORK_STATIONsn,t.group_name,T.ERROR_FLAG,T.SC_END,	 \n" + 
					"										 ROW_NUMBER() OVER(PARTITION BY T.PRO_SN,t.WORK_STATIONsn ORDER BY T.IN_TIME ASC,T.ERROR_FLAG DESC ) RN \n" + 
					"								FROM T_WIP_DETAIL T \n" + 
					"								LEFT JOIN T_CO_AREA T1 \n" + 
					"									ON T.WORK_STATIONID = T1.ID \n" + 
					"								LEFT JOIN T_WIP_ERROR T4 \r\n" + 
					"	  				   				ON T.ID =T4.WD_ID\r\n" + 					
					"							 WHERE T1.PARENT_ID = ? \n" + 
					"								 AND T.DATA_AUTH = ?\n" + 
					"								 AND T.IN_TIME >= now()::date \n" + 
					"								 AND T.IN_TIME < now()::date+ INTERVAL '1 day'\n" + 
					"				                 AND COALESCE(T4.IS_MISTAKE,'N') <> 'Y' \r\n" + 
					"							) A \n" + 
					"			 WHERE RN = '1'\n" + 
					"		GROUP BY TO_CHAR(IN_TIME, 'FMHH24'),WORK_STATIONSN ORDER BY CAST(TO_CHAR(IN_TIME, 'FMHH24') AS INT)\n" + 
					"	)B";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,areaId,dataAuth);
		list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;

	}

	/**
	 * 线体看板-时段产量 废弃了
	 * 
	 * @param kbCode
	 * @param dataAuth
	 * @return
	 */

	public List<Map<String, Object>> timeProduction(String dataAuth, String kbCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		Map<String, String> params = new HashMap<String, String>();
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = " SELECT SUM(T.MO_OUTPUT) TIME_PRONUM,\r\n" + "       SUM(T.OK_QTY) PCS,\r\n"
					+ "       SUBSTR(T.BEGIN_TIME, 12, 8) BEGINTIME,\r\n"
					+ "       SUBSTR(T.END_TIME, 12, 8) ENDTIME,\r\n"
					+ "       SUBSTR(T.BEGIN_TIME, 12, 2) || '-' || SUBSTR(T.END_TIME, 12, 2) TIME_NO,\r\n"
					+ "       T.WORK_TIME AS PERIOD\r\n" + "  FROM T_MID_PRODUCT_STATISTIC T\r\n"
					+ "  LEFT JOIN T_CO_KANBAN_CONFIG A\r\n" + "    ON T.AREA_SN = A.AREA_SN\r\n"
					+ " WHERE A.KANBAN_CODE = :KBCODE\r\n" + "   AND T.DATA_AUTH = :DATA_AUTH\r\n"
					+ "  AND TO_CHAR( T.WORK_DATE, 'yyyy-MM-dd' ) = TO_CHAR( SYSDATE, 'yyyy-MM-dd'  ) \r\n"
					+ " GROUP BY T.WORK_TIME, T.BEGIN_TIME, T.END_TIME\r\n" + " ORDER BY T.BEGIN_TIME ASC\r\n";
		} else {
			sql = " SELECT SUM\r\n" + "	( T.MO_OUTPUT ) TIME_PRONUM,\r\n" + "	SUM ( T.OK_QTY ) PCS,\r\n"
					+ "	SUBSTR( TO_CHAR(T.BEGIN_TIME, 'yyyy-mm-dd hh24:mi:ss'), 12, 8 ) BEGINTIME,\r\n"
					+ "	SUBSTR( TO_CHAR(T.END_TIME, 'yyyy-mm-dd hh24:mi:ss'), 12, 8 ) ENDTIME,\r\n"
					+ "	SUBSTR( TO_CHAR(T.BEGIN_TIME, 'yyyy-mm-dd hh24:mi:ss'), 12, 2 ) || '-' || SUBSTR( TO_CHAR(T.END_TIME, 'yyyy-mm-dd hh24:mi:ss'), 12, 2 ) TIME_NO,\r\n"
					+ "	T.WORK_TIME AS PERIOD \r\n" + "FROM\r\n" + "	T_MID_PRODUCT_STATISTIC\r\n"
					+ "	T LEFT JOIN T_CO_KANBAN_CONFIG A ON T.AREA_SN = A.AREA_SN \r\n" + "WHERE\r\n"
					+ "	 A.KANBAN_CODE = :KBCODE  AND T.DATA_AUTH = :DATA_AUTH\r\n"
					+ "	AND  TO_CHAR(T.WORK_DATE, 'YYYY-MM-DD') = TO_CHAR( NOW(), 'YYYY-MM-DD' ) \r\n" + "GROUP BY\r\n"
					+ "	T.WORK_TIME,\r\n" + "	T.BEGIN_TIME,\r\n" + "	T.END_TIME \r\n" + "ORDER BY\r\n"
					+ "	T.BEGIN_TIME ASC";
		}

		params.put("DATA_AUTH", dataAuth);
		params.put("KBCODE", kbCode);
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, params);
		list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 线体看板-前五大不良
	 * 
	 * @param kbCode
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> topFiveBadRate(String dataAuth, String areaId) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		Map<String, String> params = new HashMap<String, String>();
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT B.ERROR_NAME BAD_NAME, B.BAD_NUM BAD_NUM\r\n" + 
					"  FROM (\r\n" + 
					"       SELECT COALESCE(SUM(T.NG_QTY), 0) BAD_NUM,\r\n" + 
					"               A.ERROR_NAME\r\n" + 
					"          FROM T_WIP_ERROR T\r\n" + 
					"          LEFT JOIN T_CO_ERROR_CODE A\r\n" + 
					"            ON T.ERROR_CODE = A.ERROR_CODE\r\n" + 
					"           AND T.DATA_AUTH = A.DATA_AUTH\r\n" + 
					"          LEFT JOIN T_CO_AREA T1\r\n" + 
					"            ON T.WORK_STATIONID=t1.Id\r\n" + 
					"         WHERE T.TEST_TIME >= trunc(sysdate)\r\n" + 
					"           AND T.TEST_TIME <trunc(sysdate)+1\r\n" + 
					"           AND T.DATA_AUTH =? \r\n" + 
					"           AND T1.PARENT_ID=? \r\n" + 
					"           AND NOT EXISTS (SELECT 1 FROM T_WIP_SN_MISJUDGE_INFO d WHERE d.wr_id = t.id) " + 					
					"         GROUP BY A.ERROR_NAME\r\n" + 
					"         ORDER BY BAD_NUM DESC\r\n" + 
					"       ) B\r\n" + 
					"  WHERE ROWNUM <= 5" ;
		} else {
			sql = "SELECT B.ERROR_NAME BAD_NAME, B.BAD_NUM BAD_NUM\r\n" + 
					"  FROM (\r\n" + 
					"       SELECT COALESCE(SUM(T.NG_QTY), 0) BAD_NUM,\r\n" + 
					"               A.ERROR_NAME\r\n" + 
					"          FROM T_WIP_ERROR T\r\n" + 
					"          LEFT JOIN T_CO_ERROR_CODE A\r\n" + 
					"            ON T.ERROR_CODE = A.ERROR_CODE\r\n" + 
					"           AND T.DATA_AUTH = A.DATA_AUTH\r\n" + 
					"          LEFT JOIN T_CO_AREA T1\r\n" + 
					"            ON T.WORK_STATIONID=t1.Id\r\n" + 
					"         WHERE T.TEST_TIME >=now()::date\r\n" + 
					"           AND T.TEST_TIME < now()::date+ INTERVAL '1 day'\r\n" + 
					"           AND T.DATA_AUTH =? \r\n" + 
					"           AND T1.PARENT_ID=? \r\n" + 
					"           AND NOT EXISTS (SELECT 1 FROM T_WIP_SN_MISJUDGE_INFO d WHERE d.wr_id = t.id) " + 					
					"         GROUP BY A.ERROR_NAME\r\n" + 
					"         ORDER BY BAD_NUM DESC\r\n" + 
					"       ) B\r\n" + 
					"  LIMIT 5";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, dataAuth, areaId);
		list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	
	/**
	 *  获取线体的基础信息
	 * @param kbCode
	 * @param dataAuth
	 * @param workClass
	 * @return
	 */
	public List<Map<String, Object>> lineInfo(String kbCode,String dataAuth,String workClass) {
		List<Map<String, Object>> list=new ArrayList<Map<String,Object>>();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();		
		String sql =  "SELECT T.AREA_SN,\n" + 
				"	T.KB_DATA_AUTH,\n" + 
				"	T.KANBAN_NAME,\n" + 
				"	T2.PHOTO_NAME IMG,\n" + 
				"	T2.NAME,\n" + 
				"	T4.VALUE AS WORK_CLASS,\n" + 
				"	T3.CODE\n" + 
				"FROM\n" + 
				"	T_CO_KANBAN_CONFIG T \n" + 
				"	LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL T3 ON T.ID = T3.CODE\n" + 
				"	LEFT JOIN SY_USER T2 ON T3.NAME_USER = T2.ID \n" + 
				"	LEFT JOIN SY_DICT_VAL T4 \n" + 
				"	 ON T3.WORK_CLASS = T4.CODE \n" + 
				"	AND T4.DICT_CODE = 'CALW_GROUP' \n" + 
				"WHERE  T.KANBAN_CODE = ? \n" + 
				"	AND T.DATA_AUTH =?";
		list = daoSupport.queryForMapList(sql,kbCode,dataAuth);
		if (list.size()> 1) {
			String sql2 =  "SELECT T.AREA_SN,\n" + 
					"	T.KB_DATA_AUTH,\n" + 
					"	T.KANBAN_NAME,\n" + 
					"	T2.PHOTO_NAME IMG,\n" + 
					"	T2.NAME,\n" + 
					"	T4.VALUE AS WORK_CLASS,\n" + 
					"	T3.CODE\n" + 
					"FROM\n" + 
					"	T_CO_KANBAN_CONFIG T \n" + 
					"	LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL T3 ON T.ID = T3.CODE\n" + 
					"	LEFT JOIN SY_USER T2 ON T3.NAME_USER = T2.ID \n" + 
					"	LEFT JOIN SY_DICT_VAL T4 \n" + 
					"	 ON T3.WORK_CLASS = T4.CODE \n" + 
					"	AND T4.DICT_CODE = 'CALW_GROUP' \n" + 
					"WHERE  T.KANBAN_CODE = ?\n" + 
					"  AND T3.WORK_CLASS =?\n" + 
					"	AND T.DATA_AUTH = ?";
			list = daoSupport.queryForMapList(sql2,kbCode,workClass,dataAuth);
		}			
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}