package moredev.productionctrl.productioncontrol.reworkmanage.dao;

import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.ArrayKit;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkDetail;
import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkInfo;
import moredev.productionctrl.productioncontrol.reworkmanage.model.form.ReworkDetailForm;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteGroup;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 
 * @ClassName: ReworkDao
 * @Description: 返工管理持久层
 * @author wangxiang
 * @date 2023-02-08 17:00:55
 */
public class BussRework {
	private static final Logger logger = LoggerFactory.getLogger(BussRework.class);


	/**
	 * 
	 * @MethodName: getMaxdocNum
	 * @Description: 获取当天返工单号
	 * @author wangxiang 
	 * @param dataAuth 组织机构
	 * @param docNumber 单号
	 * @return List<Map<String,Object>>
	 * @date 2023-02-08 17:06:32
	 */
	public static List<Map<String, Object>> getMaxdocNum(String dataAuth, String docNumber) {
		
		String sql = " SELECT DOC_NO FROM T_PM_REWORK_INFO WHERE  DATA_AUTH= ? AND   DOC_NO LIKE 'RMA-' || ? || '%' ";

		return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth, docNumber });
	}
	
	/**
	 * 
	 * @MethodName: getReworkNo
	 * @Description: 生成返工单号
	 * @author wangxiang
	 * @param dataAuth
	 * @return String
	 * @date 2023-02-08 17:07:42
	 */
	public static String getReworkNo(String dataAuth) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
		String nowDate = sdf.format(new Date());
		List<Map<String, Object>> noList = BussRework.getMaxdocNum(dataAuth, nowDate);
		String number = null;
		if (noList != null && noList.size() > 0) {
			List<String> lotNo = new ArrayList<String>();
			int noNum = noList.size();
			for (int i = 0; i < noNum; i++) {
				number = (String) noList.get(i).get("DOC_NO");
				lotNo.add(number.substring(number.length() - 3));// 取出当天的流水号
			}
			int maxNo = Integer.parseInt(Collections.max(lotNo)) + 1;// 取出最大的流水号然后加1
			String maxNoStr = String.valueOf(maxNo);
			if (maxNoStr.length() == 1) {
				maxNoStr = "00" + maxNoStr;
			}
			if (maxNoStr.length() == 2) {
				maxNoStr = "0" + maxNoStr;
			}
			number = "RMA-" + nowDate + maxNoStr; // 重新计算流水号

		} else {
			number = "RMA-" + nowDate + "001";

		}
		return number;
	}

	/**
	 * 
	 * @MethodName: saveRework
	 * @Description: 保存返工单
	 * @author wangxiang
	 * @param reworkInfo void
	 * @date 2023-02-08 17:11:35
	 */
	public static void saveRework(ReworkInfo reworkInfo) {
		 ServiceFacade.getDaoSupport().insert(reworkInfo);
	}

	/**
	 * 
	 * @MethodName: saveReworkDetail
	 * @Description: 保存工单明细
	 * @author wangxiang
	 * @param reworkDetail void
	 * @date 2023-02-08 17:15:04
	 */
	public static void saveReworkDetail(ReworkDetail reworkDetail) {
		 ServiceFacade.getDaoSupport().insert(reworkDetail);
	}

	/**
	 * 
	 * @MethodName: getGroupSeq
	 * @Description: 获取GROUP_SEQ
	 * @author wangxiang
	 * @param groupId 工序ID
	 * @return String
	 * @date 2023-03-23 16:10:36
	 */
	public static String getGroupSeq(String groupId) {
		String sql = "SELECT * FROM T_CO_TECHNICS_ROUTE_GROUP WHERE ID = ?";
		CoTechnicsRouteGroup group = ServiceFacade.getDaoSupport().find(groupId, CoTechnicsRouteGroup.class);
		return StrKit.toString(group.getGroupSeq());
	}

	/**
	 * 
	 * @MethodName: checkUpdateProcess
	 * @Description: 校验工序是否有更改
	 * @author wangxiang
	 * @param moNumber
	 * @param techId
	 * @param dataAuth
	 * @return int
	 * @date 2023-03-23 16:18:02
	 */
	public static int checkUpdateProcess(String moNumber, String reworkProcess, String dataAuth) {
		String sql = "SELECT 1 FROM T_PM_MO_BASE T WHERE T.MO_NUMBER=? AND T.TECH_ID=? AND T.DATA_AUTH=?";
		return ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { moNumber, reworkProcess, dataAuth });
	}

	/**
	 * 
	 * @MethodName: getMoNumberInfo
	 * @Description: 获取制令单信息
	 * @author wangxiang
	 * @param moNumber
	 * @param dataAuth
	 * @return PmMoBase
	 * @date 2023-03-23 16:49:40
	 */
	public static PmMoBase getMoNumberInfo(String moNumber, String dataAuth) {
		// 2024/04/23 lj #38669 查询字段增加工艺ID  
		String sql =" SELECT T.ID,T.DATA_AUTH,T.MO_NUMBER,T.MODEL_CODE_ID,coalesce(T.PLAN_QTY,0) PLAN_QTY,coalesce(T.INPUT_QTY,0) INPUT_QTY,coalesce(T.OUTPUT_QTY,0) OUTPUT_QTY, T.TECH_ID    "
				+ " FROM  T_PM_MO_BASE T  WHERE T.MO_NUMBER = ?  AND T.DATA_AUTH = ? ";
		return ServiceFacade.getDaoSupport().queryForBean(sql,new Object[] {moNumber,dataAuth}, PmMoBase.class);
	}

	/**
	 * 
	 * @MethodName: checkIsExists
	 * @Description: 校验该返工制令单是否已经存在状态为开立的返工单
	 * @author wangxiang
	 * @param moNumber
	 * @param dataAuth
	 * @return int
	 * @date 2023-03-23 17:11:54
	 */
	public static int checkIsExists(String moNumber, String dataAuth) {
		String sql = " SELECT COUNT(1)  FROM T_PM_REWORK_INFO T WHERE T.MO_NUMBER = ?   AND T.DATA_AUTH = ?   AND T.STATUS IN ('1','2') ";
		return  ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { moNumber, dataAuth });
	}
	
	/**
	 * 
	 * @MethodName: checkIsExists
	 * @Description: 校验该返工制令单是否已经存在状态为开立的返工单
	 * @author wangxiang
	 * @param moNumber
	 * @param dataAuth
	 * @return int
	 * @date 2023-03-23 17:11:54
	 */
	public static int checkIsExists(String moNumber, String id, String dataAuth) {
		IWrapper<ReworkInfo> qWrapper = WrapperBuilder.create(ReworkInfo.class);
		String sql = " SELECT COUNT(1)  FROM T_PM_REWORK_INFO T WHERE T.MO_NUMBER = ?   AND T.DATA_AUTH = ?   AND T.STATUS IN ('1','2')  and T.ID <> ?";
		return  ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { moNumber, dataAuth,id });
	}

	/**
	 * 
	 * @MethodName: searchStockProduct
	 * @Description: 获取库存产品SN
	 * @author wangxiang
	 * @param dataAuth
	 * @param paramMap
	 * @return List<ReworkDetail>
	 * @date 2023-03-24 16:12:47
	 */
	public static List<ReworkDetail> searchStockProduct(String dataAuth, ReworkDetailForm paramMap) {
		String moNumber = paramMap.getMoNumber();//制令单
		String modelCodeId = paramMap.getModelCodeId();//产品料号
		String modelVer = paramMap.getModelVer();//产品版本
		String proLot = paramMap.getProLot();//检验单号
		String conSn = paramMap.getConSn();//容器SN
		String proSn = paramMap.getProSn();//产品SN  
		String reworkId = paramMap.getReworkId();//返工单ID

		String data="moNumber==="+moNumber+","+"modelCodeId==="+modelCodeId+","+"modelVer==="+modelVer+","+"proLot==="+proLot+","+"conSn==="+conSn+","+"proSn==="+proSn+","+"reworkId==="+reworkId;
		logger.error(data);
		// 2024/04/16 lj #38340 将返回的字典的编码值改为返回编码
		// 2024/07/15 lj #39641 增加DISTINCT对数据去重 
		Map<String, Object> whereMap = new HashMap<String, Object>();
		String sql = " SELECT\r\n" + 
				"DISTINCT T1.ITEM_SN AS PRO_SN ,\r\n" +
				"	T2.MO_NUMBER,\r\n" + 
				"	T1.ITEM_QTY AS PRO_QTY,\r\n" + 
				"	T2.ERROR_FLAG,\r\n" + 
				"	T2.SN_RELID,\r\n" + 
				"	T2.PRO_LOT AS LOT_NO\r\n" + 
				"FROM\r\n" + 
				"	T_WMS_STOCK_INFO T1\r\n" + 
				"LEFT JOIN T_WIP_TRACKING T2 ON\r\n" + 
				"	T2.PRO_SN = T1.ITEM_SN\r\n" + 
				"	AND T2.DATA_AUTH = T1.DATA_AUTH\r\n" + 
				"LEFT JOIN SY_DICT_VAL T3 ON\r\n" + 
				"	T3.CODE = CAST(T2.ERROR_FLAG AS CHAR)\r\n" + 
				"	AND T3.DICT_CODE = 'ERROR_FLAG'\r\n" + 
				"LEFT JOIN T_QM_INSPECT_INFO T4 ON\r\n" + 
				"	T1.ITEM_CODE_ID = T4.ITEM_CODE_ID\r\n" + 
				"	AND T1.DATA_AUTH = T4.DATA_AUTH\r\n" + 
				"LEFT JOIN T_PACK_SN_INFO T5 ON\r\n" + 
				"	T1.ITEM_SN = T5.PRO_SN\r\n" + 
				"	AND T2.DATA_AUTH = T5.DATA_AUTH\r\n" + 
				"WHERE\r\n" + 
				"	T1.DATA_AUTH = :dataAuth\r\n" + 
				"	AND\r\n" + 
				"	NOT EXISTS(\r\n" + 
				"	SELECT\r\n" + 
				"		1\r\n" + 
				"	FROM\r\n" + 
				"		T_PM_REWORK_DETAIL S\r\n" + 
				"	WHERE\r\n" + 
				"		S.PRO_SN = T1.ITEM_SN\r\n" + 
				"		AND S.REWORK_ID =:reworkId )" ;
		whereMap.put("dataAuth", dataAuth);
		whereMap.put("reworkId",reworkId);
		if(StrKit.isNotBlank(moNumber)) {
			sql +=" AND T2.MO_NUMBER = :moNumber ";
			whereMap.put("moNumber", moNumber);
		}
		if(StrKit.isNotBlank(modelCodeId)) {
			sql +=" AND T2.MODEL_CODE_ID =:modelCodeId ";
			whereMap.put("modelCodeId", modelCodeId);
		}
		if(StrKit.isNotBlank(proLot)) {
			sql +=" AND T4.DOC_NO =:proLot AND T4.TEST_STEP IN ('2', '3') ";
			whereMap.put("proLot", proLot);
		}
		if(StrKit.isNotBlank(conSn)) {
			sql +=" AND T5.CONTAINER_SN = :conSn ";
			whereMap.put("conSn", conSn);
		}
		if(StrKit.isNotBlank(proSn)) {
			sql +=" AND T1.ITEM_SN =:proSn ";
			whereMap.put("proSn", proSn);
		}
		logger.error("sql==="+sql);
		return  ServiceFacade.getDaoSupport().queryForBeanList(sql, whereMap, ReworkDetail.class);
	}

	/**
	 * 
	 * @MethodName: searchTracking
	 * @Description: 获取未选择产品SN
	 * @author wangxiang
	 * @param dataAuth
	 * @param paramMap
	 * @return List<ReworkDetail>
	 * @date 2023-03-24 16:53:11
	 */
	public static List<ReworkDetail> searchTracking(String dataAuth, ReworkDetailForm paramMap) {
		String moNumber = paramMap.getMoNumber();//制令单
		String modelCodeId = paramMap.getModelCodeId();//产品料号
		String modelVer = paramMap.getModelVer();//产品版本
		String proLot = paramMap.getProLot();//检验单号
		String conSn = paramMap.getConSn();//容器SN
		String proSn = paramMap.getProSn();//产品SN 
		String reworkId = paramMap.getReworkId();//返工单ID
		
		String data="moNumber==="+moNumber+","+"modelCodeId==="+modelCodeId+","+"modelVer==="+modelVer+","+"proLot==="+proLot+","+"conSn==="+conSn+","+"proSn==="+proSn+","+"reworkId==="+reworkId;
		logger.error(data);
		Map<String, Object> whereMap = new HashMap<String, Object>();
		String sql = "  SELECT\r\n" + 
				"	T.PRO_SN,\r\n" + 
				"	T.MO_NUMBER,\r\n" + 
				"	T.ERROR_FLAG,\r\n" + 
				"	T.PRO_QTY,\r\n" + 
				"	T.SN_RELID,\r\n" + 
				"	T.GROUP_CODE,\r\n" + 
				"	T3.GROUP_NAME,\r\n" + 
				"	T.PRO_LOT AS LOT_NO\r\n" + 
				"FROM\r\n" + 
				"	T_WIP_TRACKING T\r\n" + 
				"LEFT JOIN SY_DICT_VAL T2 ON\r\n" + 
				"	T2.CODE = CAST(T.ERROR_FLAG AS CHAR)\r\n" + 
				"	AND T2.DICT_CODE = 'ERROR_FLAG'\r\n" + 
				"LEFT JOIN T_CO_GROUP T3 ON\r\n" + 
				"	T.GROUP_CODE = T3.GROUP_CODE\r\n" + 
				"	AND T.DATA_AUTH = T3.DATA_AUTH\r\n" + 
				"LEFT JOIN T_PM_MO_BASE T4 ON\r\n" + 
				"	T.MO_NUMBER = T4.MO_NUMBER\r\n" + 
				"	AND T.DATA_AUTH = T4.DATA_AUTH\r\n" + 
				"LEFT JOIN T_QM_INSPECT_INFO T5 ON\r\n" + 
				"	T.MO_NUMBER = T5.CONNECT_DOC\r\n" + 
				"	AND T.DATA_AUTH = T5.DATA_AUTH\r\n" + 
				"LEFT JOIN T_PACK_SN_INFO T6 ON\r\n" + 
				"	T.PRO_SN = T6.PRO_SN\r\n" + 
				"	AND T.DATA_AUTH = T6.DATA_AUTH\r\n" + 
//				"LEFT JOIN T_CO_BOM T7 ON\r\n" + 
//				"	T.MODEL_CODE_ID = T7.ITEM_CODE_ID\r\n" + 
//				"	AND T.DATA_AUTH = T7.DATA_AUTH\r\n" + 
				"WHERE\r\n" + 
				"	T.IS_REWORK = 'N'\r\n" + 
				//"	AND T5.TEST_STEP IN ('2', '3')\r\n" + 
				"	AND T.DATA_AUTH =:dataAuth\r\n" +
				"	AND NOT EXISTS(\r\n" + 
				"	SELECT\r\n" + 
				"		1\r\n" + 
				"	FROM\r\n" + 
				"		T_PM_REWORK_DETAIL S\r\n" + 
				"	WHERE\r\n" + 
				"		S.PRO_SN = T.PRO_SN\r\n" + 
				"		AND S.REWORK_ID =:reworkId ) ";
		whereMap.put("dataAuth", dataAuth);
		whereMap.put("reworkId",reworkId);
		if(StrKit.isNotBlank(moNumber)) {
			sql +=" AND T.MO_NUMBER = :moNumber ";
			whereMap.put("moNumber", moNumber);
		}
		if(StrKit.isNotBlank(modelCodeId)) {
			sql +=" AND T.MODEL_CODE_ID =:modelCodeId ";
			whereMap.put("modelCodeId", modelCodeId);
		}
//		if(StrKit.isNotBlank(modelVer)) {
//			sql +=" AND T7.MODEL_VER =:modelVer ";
//			whereMap.put("modelVer", modelVer);
//		}
		if(StrKit.isNotBlank(proLot)) {
			sql +=" AND T5.DOC_NO =:proLot AND T5.TEST_STEP IN ('2', '3') ";
			whereMap.put("proLot", proLot);
		}
		if(StrKit.isNotBlank(conSn)) {
			sql +=" AND T6.CONTAINER_SN = :conSn ";
			whereMap.put("conSn", conSn);
		}
		if(StrKit.isNotBlank(proSn)) {
			sql +=" AND T.PRO_SN =:proSn ";
			whereMap.put("proSn", proSn);
		}
		logger.error("sql==="+sql);
		return  ServiceFacade.getDaoSupport().queryForBeanList(sql, whereMap, ReworkDetail.class);
	}

	public static List<ReworkDetail> searchTracking(String dataAuth, String moNumber, String modelCode,
			String modelVer, String proLot, String conSn, String proSn, String[] snRelid) {
		String sql ="";
		 sql = " SELECT T.PRO_SN,T.MO_NUMBER,T.ERROR_FLAG,  T2.VALUE AS ERROR_FLAG_VALUE,T.GROUP_CODE, "
					+ " T3.GROUP_NAME,T.PRO_LOT AS LOT_NO,T.SN_RELID,T.PRO_QTY    FROM T_WIP_TRACKING T "
					+ " LEFT JOIN  SY_DICT_VAL T2  ON T2.CODE = CAST(T.ERROR_FLAG AS CHAR)  AND T2.DICT_CODE='ERROR_FLAG' "
					+ " LEFT JOIN T_CO_GROUP T3   ON T.GROUP_CODE = T3.GROUP_CODE AND T.DATA_AUTH = T3.DATA_AUTH "
					+ " LEFT JOIN T_PM_MO_BASE T4   ON T.MO_NUMBER = T4.MO_NUMBER AND T.DATA_AUTH = T4.DATA_AUTH  ";
		//String sqlWhere = "  WHERE  1 = 1 AND T.IS_REWORK='N'  AND  COALESCE (T.ROUTE_END,'N') = 'N'  "
		String sqlWhere = "  WHERE  1 = 1 AND T.IS_REWORK='N'    "
				+ " AND NOT EXISTS(SELECT 1 FROM T_PM_REWORK_DETAIL S   WHERE S.PRO_SN=T.PRO_SN AND S.STATUS='1' AND S.DATA_AUTH =:dataAuth )";
		Map<String, Object> whereMap = new HashMap<String, Object>();
		if (StrKit.isNotBlank(moNumber)) {
			sqlWhere += " AND T.MO_NUMBER=:moNumber ";
			whereMap.put("moNumber", moNumber);
		}
		if (StrKit.isNotBlank(modelCode)) {
			sqlWhere += " AND T.MODEL_CODE=:modelCode ";
			whereMap.put("modelCode", modelCode);
		}
		if (StrKit.isNotBlank(modelVer)) {
			sqlWhere += " AND T4.MODEL_VER=:modelVer ";
			whereMap.put("modelVer", modelVer);
		}
		if (StrKit.isNotBlank(proLot)) {
			sql += " LEFT JOIN T_QM_INSPECT_PARENT_INFO T5   ON T5.ITEM_SN = T.PRO_SN "
					+ " AND T.DATA_AUTH = T5.DATA_AUTH ";
			sqlWhere += " AND T5.DOC_NO=:proLot ";
			whereMap.put("proLot", proLot);
		}
		if (StrKit.isNotBlank(proSn)) {
			sqlWhere += " AND T.PRO_SN=:proSn "; 
			whereMap.put("proSn", proSn);
		}
		if (StrKit.isNotBlank(conSn)) {
			sql += " LEFT JOIN T_PACK_SN_INFO T1  ON T1.PSI_SN = T .PRO_SN AND T.DATA_AUTH = T1.DATA_AUTH ";
			sqlWhere += " AND T1.PSI_CONTAINER_SN=:conSn ";
			whereMap.put("conSn", conSn);
		}
		if (StrKit.isNotBlank(dataAuth)) {
			sqlWhere += " AND T.DATA_AUTH=:dataAuth ";
			whereMap.put("dataAuth", dataAuth);
		}
		if (null != snRelid && snRelid.length > 0) {
			sqlWhere += " AND T.SN_RELID    IN ('" + ArrayKit.join(snRelid, "','") + "')";
		}

		return ServiceFacade.getDaoSupport().queryForBeanList(sql + sqlWhere + " ORDER BY SN_RELID ", whereMap,ReworkDetail.class);
	}

	/**
	 * 
	 * @MethodName: getReworkInfo
	 * @Description: 获取返工信息
	 * @author wangxiang
	 * @param dataAuth
	 * @param reworkId
	 * @return List<ReworkInfo>
	 * @date 2023-03-27 17:31:54
	 */
	public static ReworkInfo getReworkInfo(String dataAuth, String reworkId) {
		return ServiceFacade.getDaoSupport().find(reworkId, ReworkInfo.class);
	}
	
	public static ReworkInfo getReworkInfo(String reworkId) {
		return ServiceFacade.getDaoSupport().find(reworkId, ReworkInfo.class);
	}

	/**
	 * 
	 * @MethodName: getReworkDetailQty
	 * @Description: 获取已返工明细
	 * @author wangxiang
	 * @param dataAuth
	 * @param reworkId
	 * @return List<ReworkDetail>
	 * @date 2023-03-27 17:35:14
	 */
	public static int  getReworkDetailQty(String dataAuth, String id) {
		String sql = " SELECT COALESCE(SUM(PRO_QTY),0) PRO_QTY     FROM T_PM_REWORK_DETAIL T    WHERE DATA_AUTH = ?    AND T.REWORK_ID =?";

		return ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { dataAuth, id });
	}

	/**
	 * 
	 * @MethodName: getWipTrackingGroup
	 * @Description: 判断该产品SN是否已经过了该返工工序
	 * @author wangxiang
	 * @param moNumber
	 * @param dataAuth
	 * @param reworkProSn
	 * @param okReworkGroup
	 * @return List<Map<String,Object>>
	 * @date 2023-03-27 17:47:34
	 */
	public static List<Map<String, Object>> getWipTrackingGroup(String moNumber,String dataAuth,String proSn,String groupId) {
		List<Map<String, Object>> resultList=new ArrayList<Map<String,Object>>();
		String codeSql=" SELECT T.ID   FROM T_CO_TECHNICS_ROUTE_GROUP T " + 
				"  LEFT JOIN T_WIP_TRACKING T4 ON T4.TECH_ID = T.TECH_ID "  + 
				" WHERE T4.MO_NUMBER = ?  AND T4.DATA_AUTH = ?  AND T4.PRO_SN = ? " + 
				" AND EXISTS  (SELECT T1.GROUP_REAL_SEQ  FROM T_CO_TECHNICS_ROUTE_GROUP T1 " + 
				"          LEFT JOIN T_WIP_TRACKING T3 ON T3.TECH_ID = T1.TECH_ID AND T1.ID = T3.GROUP_ID " + 
				"          WHERE T3.MO_NUMBER = ? AND T3.DATA_AUTH = ? " + 
				"          AND T3.PRO_SN = ?  AND T1.GROUP_REAL_SEQ >= T.GROUP_REAL_SEQ ) " + 
				" AND T.ID = ?";
		resultList = ServiceFacade.getDaoSupport().queryForMapList(codeSql, new Object[] {moNumber, dataAuth,proSn,moNumber, dataAuth,proSn,groupId });
		return resultList;
	}

	
	/**
	 * @Description: 调整T_WIP_TRACKING--产品在制信息表信息
	 * @Param: reworkId 返工单id
	 * @Param: status 返工明细状态
	 * @Param: proSn 产品sn
	 * @Param: dataAuth 组织机构
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2021-3-26 wzy 创建方法 2021年8月25日 添加修改字段next工序和顺序
	 */
	public static void editTracking(String reworkId, String status, String proSn, String dataAuth) {
		// 2021年8月24日 wly 查询工序和顺序信息
		String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
		String queryInfo = "SELECT T.GROUP_CODE, T.GROUP_SEQ\r\n"
				+ "    FROM T_PM_REWORK_INFO T2 LEFT JOIN (SELECT T1.GROUP_CODE,T1.GROUP_REAL_SEQ as GROUP_SEQ,\r\n"
				+ "         T1.ID AS ID ,T1.TECH_ID\r\n"
				+ "          FROM T_CO_TECHNICS_ROUTE_GROUP T1) T\r\n"
				+ "          ON T2.REWORK_PROCESS=T.TECH_ID AND T2.REWORK_GROUP=T.ID\r\n" + "   WHERE T2.ID =? ";
		if (dbtype.equals("pg")) {
			queryInfo += " LIMIT 1";
		} else {
			queryInfo += " AND ROWNUM = 1";
		}
		Map<String, Object> infoMap = ServiceFacade.getDaoSupport().queryForMap(queryInfo, new Object[] { reworkId });
		String sql = " SELECT C.REWORK_GROUP AS REWORK_GROUP,\r\n" + "              C.REWORK_PROCESS,\r\n"
				+ "              C.MO_NUMBER,\r\n" + "              C.REWORK_GROUP_SEQ,\r\n"
				+ "              C1.GROUP_CODE,\r\n" + "              B.SN_RELID\r\n"
				+ "         FROM T_PM_REWORK_DETAIL A\r\n" + "         LEFT JOIN T_WIP_TRACKING B\r\n"
				+ "           ON A.PRO_SN = B.PRO_SN\r\n" + "          AND B.DATA_AUTH = A.DATA_AUTH\r\n"
				+ "         LEFT JOIN T_PM_MO_BASE D\r\n" + "           ON A.MO_NUMBER = D.MO_NUMBER\r\n"
				+ "          AND D.DATA_AUTH = A.DATA_AUTH\r\n" + "         LEFT JOIN T_PM_REWORK_INFO C\r\n"
				+ "           ON A.REWORK_ID = C.ID\r\n" + "         LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP C1\r\n"
				+ "           ON C.REWORK_GROUP = C1.ID\r\n" + "        WHERE A.DATA_AUTH = ?\r\n"
				+ "          AND A.REWORK_ID = ?\r\n" + "          AND A.STATUS = ?\r\n" + "          AND A.PRO_SN = ?";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth, reworkId, status, proSn });
		sql = "UPDATE T_WIP_TRACKING  SET IS_REWORK = 'Y',TECH_ID = ?,MO_NUMBER  = ?,NEXT_GROUP_CODE = ?,NEXT_GROUP_SEQ  = ? WHERE SN_RELID = ?  AND DATA_AUTH = ? ";
//		for (int i = 0; i < list.size(); i++) {
//			modelService.execSql(sql, new Object[] { CommonMethod.getStrByMap(list.get(i), "REWORK_PROCESS"),
//					CommonMethod.getStrByMap(list.get(i), "MO_NUMBER"), CommonMethod.getStrByMap(infoMap, "GROUP_CODE"),
//					StringUtils.toInteger(CommonMethod.getStrByMap(infoMap, "GROUP_SEQ")), CommonMethod.getStrByMap(list.get(i), "SN_RELID"),
//					dataAuth });
//		}
		for (int i = 0; i < list.size(); i++) {
			ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {list.get(i).get("REWORK_PROCESS"),list.get(i).get("MO_NUMBER"),
					infoMap.get("GROUP_CODE"),infoMap.get("GROUP_SEQ"),list.get(i).get("SN_RELID"),dataAuth});
		}
	}
	/**
	 * @Description: 添加过站履历信息
	 * @Param: moNumber 制令单
	 * @Param: proSn 产品SN
	 * @Param: dataAuth 组织机构
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2021-3-26 wzy 创建方法
	 */
	public static void saveWipDetail(String moNumber, String proSn, String dataAuth) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String insSql = "INSERT INTO T_WIP_DETAIL(" + " ID,DATA_AUTH,CREATE_USER,CREATE_TIME,PRO_SN, "
				+ " PRO_QTY,MODEL_CODE_ID,MO_NUMBER,CUST_ID,PRO_LOT,"
				+ " SN_TYPE,TECH_ID,WORK_STATIONSN,WORK_STATIONNAME, GROUP_CODE,GROUP_NAME,SN_RELID,"
				+ " LINK_QTY,IN_TIME,OPERATOR,ERROR_FLAG,IS_SCRAP,IS_REWORK,ROUTE_END, " + " SC_END,NG_QTY,SCRAP_QTY) "
				+ " SELECT F_C_GETNEWID(),?,?,?,T.PRO_SN,"
				+ " T.PRO_QTY,T.MODEL_CODE_ID,T.MO_NUMBER,T.CUST_ID,T.PRO_LOT,"
				+ " T.SN_TYPE,T.TECH_ID, 'REWORK', 'REWORK', " + " 'REWORK', 'REWORK',T.SN_RELID,"
				+ " T.LINK_QTY,?,?,T.ERROR_FLAG,T.IS_SCRAP,T.IS_REWORK,T.ROUTE_END," + " T.SC_END,T.NG_QTY,T.SCRAP_QTY "
				+ " FROM T_WIP_TRACKING T " + " WHERE T.MO_NUMBER=? AND T.PRO_SN=? AND T.DATA_AUTH = ? ";
		ServiceFacade.getDaoSupport().executeSQL(insSql, new Object[] { dataAuth, userPrincipal.getUserId(), DateKit.currentTime(),
				DateKit.currentTime(), userPrincipal.getUserId(), moNumber, proSn, dataAuth });
	}

	/**
	 * 
	 * @MethodName: editReworkStatus
	 * @Description: 修改返工单状态
	 * @author wangxiang
	 * @param status
	 * @param id void
	 * @date 2023-03-27 18:41:37
	 */
	public static void editReworkStatus(String status, String id) {
		String editSql = "UPDATE T_PM_REWORK_INFO   SET STATUS=?   WHERE ID = ? ";
		ServiceFacade.getDaoSupport().executeSQL(editSql, new Object[] { status, id });
	}

	/**
	 * 
	 * @MethodName: getReworkDetail
	 * @Description: 获取返工明细
	 * @author wangxiang
	 * @param reworkId
	 * @return List<ReworkDetail>
	 * @date 2023-03-27 19:57:07
	 */
	public static List<ReworkDetail> getReworkDetail(String reworkId) {
		// 2024/04/17 lj #38340 将返回的字典的编码值改为返回编码 
		String sql = "SELECT T.ID,T.PRO_SN,T.MO_NUMBER, T.ERROR_FLAG,T.PRO_QTY,T.SN_RELID,T.LOT_NO  "
				+ " FROM  T_PM_REWORK_DETAIL T "
				+ " LEFT JOIN  SY_DICT_VAL T2  ON T2.CODE = CAST(T.ERROR_FLAG AS CHAR)  AND T2.DICT_CODE='ERROR_FLAG'   "
				+ " WHERE REWORK_ID = ? AND STATUS = '1' ";
		return ServiceFacade.getDaoSupport().queryForBeanList(sql,new Object[] {reworkId}, ReworkDetail.class);
	}

	/**
	 * 
	 * @MethodName: getDetailBySnRelid
	 * @Description: 
	 * @author wangxiang
	 * @param reworkId
	 * @param snRelid
	 * @param dataAuth
	 * @return List<ReworkDetail>
	 * @date 2023-03-28 10:57:29
	 */
	public static List<ReworkDetail> getDetailBySnRelid(String reworkId, String[] snRelid, String dataAuth) {
		String sql = " SELECT  T.*   FROM T_PM_REWORK_DETAIL T "
				+ " LEFT JOIN T_WIP_TRACKING T1   ON T.PRO_SN = T1.PRO_SN AND T.DATA_AUTH = T1.DATA_AUTH "
				+ " WHERE T.STATUS = '1'   ";
		Map<String, Object> map = new HashMap<String, Object>();
		String sqlWhere = "";
		if (StrKit.isNotBlank(snRelid) && snRelid.length > 0) {
			sqlWhere += " AND T1.SN_RELID   IN ('" + ArrayKit.join(snRelid, "','") + "')";
		}
		// lh 修复bug sql报错, 原先这边是 sqlWhere+= " T.REWORK_ID=:reworkId ";
		// 少了个AND 导致sql语法错误
		if (StrKit.isNotBlank(reworkId)) {
			sqlWhere += " AND T.REWORK_ID=:reworkId ";
			map.put("reworkId", reworkId);
		}
		if (StrKit.isNotBlank(dataAuth)) {
			sqlWhere += " AND T.DATA_AUTH=:dataAuth ";
			map.put("dataAuth", dataAuth);
		}
		return ServiceFacade.getDaoSupport().queryForBeanList(sql + sqlWhere, map,ReworkDetail.class);
	}

	/**
	 * 
	 * @MethodName: checkIsRework
	 * @Description: 校验是否已经返工
	 * @author wangxiang
	 * @param proSn
	 * @param dataAuth
	 * @return int
	 * @date 2023-03-28 11:04:01
	 */
	public static int checkIsRework(String proSn, String dataAuth) {
		String sql = " SELECT 1  FROM T_PM_REWORK_DETAIL T WHERE T.PRO_SN =? AND T.DATA_AUTH =?  AND T.STATUS = '2' ";
		return ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { proSn, dataAuth });
	}

	public static void updateTracking(String moNumber, String proSn, String dataAuth) {
		String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = " SELECT T.TECH_ID   FROM T_PM_MO_BASE T  WHERE T.MO_NUMBER = ?  AND T.DATA_AUTH = ? ";
		
		Map<String, Object> infoMap = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] { moNumber, dataAuth });

		if(MapKit.isNotEmpty(infoMap)) {
			sql = "  UPDATE T_WIP_TRACKING    SET IS_REWORK  = 'N',"
					+ "	NEXT_GROUP_SEQ=null, NEXT_GROUP_CODE='', TECH_ID = ?, MO_NUMBER   = ? "
					+ " WHERE PRO_SN = ?  AND DATA_AUTH=? ";
			ServiceFacade.getDaoSupport().executeSQL(sql,new Object[] { infoMap.get("TECH_ID"), moNumber, proSn, dataAuth });
		}
		// 删除wip_detail的操作记录
		String desSql = " DELETE FROM T_WIP_DETAIL T1\r\n" + " WHERE T1.ID = (SELECT *\r\n"
				+ "                  FROM (SELECT T.ID\r\n" + "                          FROM T_WIP_DETAIL T\r\n"
				+ "                         WHERE T.PRO_SN = ?\r\n"
				+ "                           AND T.DATA_AUTH = ?\r\n"
				+ "                           AND T.GROUP_CODE = 'REWORK'\r\n"
				+ "                           AND T.GROUP_NAME = 'REWORK'\r\n"
				+ "                         ORDER BY T.CREATE_TIME DESC) A \r\n";
		if (dbtype.equals("pg")) {
			desSql += "                 WHERE 1 = 1 LIMIT 1) ";
		} else {
			desSql += "                 WHERE ROWNUM = 1) ";
		}
		ServiceFacade.getDaoSupport().executeSQL(desSql, new Object[] { proSn, dataAuth });
	}

	/**
	 * 
	 * @MethodName: delDetail
	 * @Description: 删除返工明细
	 * @author wangxiang
	 * @param reworkDetail void
	 * @date 2023-03-28 11:08:35
	 */
	public static void delDetail(ReworkDetail reworkDetail) {
		
		ServiceFacade.getDaoSupport().delete(reworkDetail.getId(), ReworkDetail.class);
	}

	/**
	 * @Description: 校验返工明细是否存在数据
	 * @Param: reworkId 返工id
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2021-3-23 wzy 创建方法
	 */
	public static int checkDetailByReworkId(String reworkId) {
		String sql = " SELECT COUNT(1) FROM T_PM_REWORK_DETAIL  WHERE REWORK_ID = ? ";
		return ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { reworkId });
	}

	/**
	 * 
	 * @MethodName: getDetailByReworkId
	 * @Description: 返工明秀获取
	 * @author wangxiang
	 * @param reworkId
	 * @return List<ReworkDetail>
	 * @date 2023-03-29 15:04:27
	 */
	public static List<ReworkDetail> getDetailByReworkId(String reworkId) {
		
		return ServiceFacade.getDaoSupport().queryForBeanList(" SELECT * FROM T_PM_REWORK_DETAIL WHERE REWORK_ID = ? ", new Object[] { reworkId }, ReworkDetail.class);
	}

	/**
	 * 
	 * @MethodName: countReworkQty
	 * @Description: 统计返工数量
	 * @author wangxiang
	 * @param id
	 * @return boolean
	 * @date 2023-03-29 15:09:12
	 */
	public static int countReworkQty(String id) {
		
		String sql = "  SELECT SUM(PRO_QTY)  FROM  T_PM_REWORK_DETAIL WHERE REWORK_ID = ? ";
		
		return ServiceFacade.getDaoSupport().queryForInt(sql, id);
	}

	/**
	 * @Description: 获取返工单的交接标识
	 * @Param: dataAuth 组织机构
	 * @Return:
	 * @Author: zxm
	 * @ChangeLog: 2022-12-12 zxm 创建方法
	 */
	public static List<Map<String, Object>> getIsHandoverInfo(String dataAuth) {
		String sql = "  SELECT   IS_HANDOVER,IS_INSPECTION FROM T_WMS_DOC_TYPE T WHERE T.TYPE_SN = 'DJ10' AND T.DATA_AUTH = ?   ";
		return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth });
	}

	/**
	 * 
	 * @MethodName: getWhCodeAndReworkProQty
	 * @Description:  获取返工关联库存产品所在仓库 以及当前仓库关联产品的数量
	 * @author wangxiang
	 * @param reworkId
	 * @return List<Map<String,Object>>
	 * @date 2023-03-29 15:36:25
	 */
	public static List<Map<String, Object>> getWhCodeAndReworkProQty(String reworkId) {
		String sql ="SELECT SUM(T2.PRO_QTY) AS PRO_QTY, T3.WH_ID FROM T_PM_REWORK_INFO T1  " + 
				"  LEFT JOIN T_PM_REWORK_DETAIL T2  ON T1.ID = T2.REWORK_ID AND T1.DATA_AUTH = T2.DATA_AUTH " + 
				"  LEFT JOIN T_WMS_STOCK_INFO T3  ON T3.ITEM_SN = T2.PRO_SN AND T3.DATA_AUTH = T2.DATA_AUTH " + 
				"  WHERE T1.ID = ?  GROUP BY T3.WH_ID";
		return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {reworkId});
	}

	/**
	 * 
	 * @MethodName: getReworkProSnByWh
	 * @Description: 
	 * @author wangxiang
	 * @param reworkId
	 * @param whId
	 * @return List<WmsStockInfo>
	 * @date 2023-03-29 15:50:05
	 */
	public static List<WmsStockInfo> getReworkProSnByWh(String reworkId, String whId) {
		
		String sql ="SELECT T2.*  " + 
				"  FROM T_PM_REWORK_DETAIL T1 " + 
				"  LEFT JOIN T_WMS_STOCK_INFO T2  ON T1.PRO_SN = T2.ITEM_SN  AND T1.DATA_AUTH = T2.DATA_AUTH " + 
				" WHERE T1.REWORK_ID = ?  AND T2.WH_ID = ?";
		
		
		return ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[] {reworkId,whId}, WmsStockInfo.class);
	}
	

	/**
	 * @MethodName: updateStockStatus
	 * @Description: 修改库存状态
	 * @author wangxiang
	 * @param itemSn
	 * @param dataAuth
	 * @param status void
	 * @date 2023-03-29 16:10:44
	 */
	public static void updateStockStatus(String itemSn, String dataAuth, String status) {
		String updateString = "UPDATE T_WMS_STOCK_INFO  SET STATUS = ?  WHERE ITEM_SN = ?  AND DATA_AUTH = ? ";
		ServiceFacade.getDaoSupport().executeSQL(updateString,new Object[] {status,itemSn,dataAuth});
	}
	/**
	 * @MethodName: deleteStockInfo
	 * @Description: 删除库存状态
	 * @author zxm
	 * @param itemSn
	 * @param dataAuth
	 * @date 2023-06-26 16:10:44
	 */
	public static void deleteStockInfo(String itemSn, String dataAuth) {
		String sql = " DELETE FROM T_WMS_STOCK_INFO  WHERE ITEM_SN = ?  AND DATA_AUTH = ? ";
	ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] { itemSn, dataAuth });
	}

	
	/**
	 * 
	 * @MethodName: deleteOffLineInfo
	 * @Description: 判定完成时删除下线表数据
	 * @author wangxiang
	 * @param reworkId void
	 * @date 2023-03-29 16:13:19
	 */
	public static void deleteOffLineInfo(String reworkId) {
		String desSql = " DELETE FROM T_WIP_PRODUCT_OFFLINE T "
				+ " WHERE EXISTS (SELECT T1.PRO_SN  FROM T_PM_REWORK_DETAIL T1 "
				+ " LEFT JOIN T_PM_REWORK_INFO T2  ON T2.ID = T1.REWORK_ID   AND T1.DATA_AUTH = T2.DATA_AUTH "
				+ " WHERE T2.ID = ?     AND T1.PRO_SN = T.PRO_SN  AND T1.DATA_AUTH = T.DATA_AUTH ) ";
		ServiceFacade.getDaoSupport().executeSQL(desSql, new Object[] { reworkId });
	}

	/**
	 * @Description: 获取返工单的投入工序与顺序
	 * @Param: docId 返工单号
	 * @Return:
	 * @Author: zxm
	 * @ChangeLog: 2022-5-20 zxm 创建方法
	 */
	public static List<Map<String, Object>> getReworkInfoDetail(String reworkId) {
		String sql = " SELECT T2.GROUP_CODE, T2.GROUP_REAL_SEQ,T2.GROUP_SEQ ,T1.REWORK_PROCESS,T1.MO_NUMBER "
				+ "  FROM T_PM_REWORK_INFO T1 "
				+ "  LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T2   ON T2.TECH_ID = T1.REWORK_PROCESS AND T2.ID = T1.REWORK_GROUP   AND T2.DATA_AUTH = T1.DATA_AUTH "
				+ "  WHERE T1.ID = ? ";

		return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { reworkId });
	}

	/**
	 * @Description: 修改tracking的回流工序
	 * @param proSn 产品Sn
	 * @return
	 * @Author: zxm
	 * @ChangeLog: 2022-05-20 zxm 创建方法
	 * 
	 */
	public static void editTrackingNextGroup(String nextGroupCode, String nextGroupSeq, String reworkId, String techId,String moNumber,String userId) {
		String editSql = "UPDATE T_WIP_TRACKING TT   SET NEXT_GROUP_CODE = ? , NEXT_GROUP_SEQ  = ?, NG_QTY=0,  EDIT_USER = ? , ROUTE_END = 'N',"
				+ "  SC_END ='N',IS_REWORK='Y', EDIT_TIME = ?,TECH_ID = ?,MO_NUMBER = ?  "
				+ " WHERE EXISTS (SELECT T.PRO_SN, T.DATA_AUTH, T1.DOC_NO, T2.GROUP_CODE, T2.GROUP_REAL_SEQ "
				+ "          FROM T_PM_REWORK_DETAIL T "
				+ "			 LEFT JOIN T_PM_REWORK_INFO T1  ON T.REWORK_ID = T1.ID "
				+ "			 LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T2  ON T2.TECH_ID = T1.REWORK_PROCESS  AND T2.ID = T1.REWORK_GROUP AND T2.DATA_AUTH = T1.DATA_AUTH "
				+ "        WHERE T1.ID = ? AND TT.PRO_SN = T.PRO_SN   AND TT.DATA_AUTH = T.DATA_AUTH)";
		ServiceFacade.getDaoSupport().executeSQL(editSql, new Object[] { nextGroupCode,StrKit.toInt(nextGroupSeq,-1),userId,DateKit.currentTime(),techId,moNumber, reworkId });
	 
	}

	/**
	 * @Description: 修改产品关联物料表的物料，添加R-
	 * @param 返工id
	 * @return
	 * @Author: zxm
	 * @ChangeLog: 2022-08-29 zxm 创建方法
	 * 
	 */
	public static void editTraceInfo(String reworkId, String userId) {
		String editSql = "UPDATE T_WIP_ITEM_TRACE_INFO TT " + 
				"   SET ITEM_SN   = 'R-' || ITEM_SN, EDIT_USER = ?, EDIT_TIME = ? " + 
				" WHERE EXISTS (SELECT T.PRO_SN, T.DATA_AUTH FROM T_PM_REWORK_DETAIL T " + 
				"         		 LEFT JOIN T_PM_REWORK_INFO T1  ON T.REWORK_ID = T1.ID " + 
				"        		 LEFT JOIN T_PM_MO_BASE T2 ON T2.MO_NUMBER = T.MO_NUMBER  AND T2.DATA_AUTH = T.DATA_AUTH " + 
				"       		 WHERE   T1.ID = ? AND T2.PRODUCT_STEP = '1' AND TT.PRO_SN = T.PRO_SN   AND TT.DATA_AUTH = T.DATA_AUTH) ";
		ServiceFacade.getDaoSupport().executeSQL(editSql, new Object[] {userId, DateKit.currentTime(), reworkId });
	}

	/**
	 * 
	 * @MethodName: CloseRework
	 * @Description: 关结
	 * @author wangxiang
	 * @param reworkInfo void
	 * @date 2023-03-29 17:12:14
	 */
	public static void CloseRework(ReworkInfo reworkInfo) {
		ServiceFacade.getDaoSupport().update(reworkInfo);
	}
}
