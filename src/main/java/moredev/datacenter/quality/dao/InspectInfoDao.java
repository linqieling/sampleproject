package moredev.datacenter.quality.dao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 
 * @Title: getBasicList 
 * @author cgc
 * @date 2023年2月20日下午7:33:58
 * @Description: 检验单报表公共类
 */
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.ListKit;

import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;
import org.apache.commons.collections4.CollectionUtils;
import com.more.mes.util.resolve.MapKeyToUpperCase;

public class InspectInfoDao {
	
	/**
	 * 
	 * @Title: getTestStep
	 * @author gjx
	 * @date 2024年2月18日下午14:39
	 * @Description:获取检验阶别
	 */
	public static int getTestStep(String docNo, String dataAuth) {
		String sql = " SELECT T1.TEST_STEP FROM T_QM_INSPECT_INFO T1 WHERE T1.DOC_NO =? AND T1.DATA_AUTH =?";
		int testStep = ServiceFacade.getDaoSupport().queryForInt(sql,new Object[] { docNo, dataAuth });
		return testStep;
	}
	
	/**
	 * 
	 * @Title: getBasicList
	 * @author cgc
	 * @date 2023年2月20日下午7:33:58
	 * @Description:获取基本信息
	 */
	public static Map<String, Object> getBasicList(String docNo, String dataAuth) {
		String sql = " SELECT T1.ID,T1.ITEM_CODE_ID,T2.ITEM_CODE,T2.ITEM_NAME,T2.ITEM_SPEC,T3.SUPPLIER_NAME, \r\n"
				+ "				  T4.CUSTOMER,T1.CONNECT_DOC,T5.VALUE AS STATUS,T1.SEND_QTY,  \r\n"
				+ "				  T1.ERROR_QTY,T1.REAL_QTY,T6.NAME AS AUDIT_USER, \r\n"
				+ "				  TO_CHAR(T1.AUDIT_TIME,'YYYY-MM-DD HH24:MI:SS') AS AUDIT_TIME,   \r\n"
				+ "				  T7.VALUE AS TEST_RESULT,T1.TEST_STEP   \r\n"
				+ "				  FROM T_QM_INSPECT_INFO T1    \r\n" + "				  LEFT JOIN T_CO_ITEM T2 \r\n"
				+ "				  ON T1.ITEM_CODE_ID = T2.ID \r\n" + "				  LEFT JOIN T_CO_SUPPLIER T3 \r\n"
				+ "				  ON T3.ID = T1.SUPPLIER_ID\r\n" + "				  LEFT JOIN T_CO_CUSTOMER T4 \r\n"
				+ "				  ON T4.ID = T1.CUST_ID AND T4.DATA_AUTH = T1.DATA_AUTH \r\n"
				+ "				  LEFT JOIN SY_DICT_VAL T5 \r\n"
				+ "				  ON T5.CODE = T1.STATUS AND T5.DICT_CODE='QM_DOC_STATUS' \r\n"
				+ "				  LEFT JOIN SY_USER T6 ON T6.ID = T1.AUDIT_USER \r\n"
				+ "				  LEFT JOIN SY_DICT_VAL T7 \r\n"
				+ "				  ON T7.CODE = T1.TEST_RESULT AND T7.DICT_CODE='TEST_RESULT'  \r\n"
				+ "				  WHERE T1.DOC_NO=? AND T1.DATA_AUTH=? ";
		Map<String, Object> list = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] { docNo, dataAuth });
		list = MapKeyToUpperCase.upperCaseMap(list);
		return list;
	}

	/**
	 * 
	 * @Title: getIqcBasicInspectInfoMsg
	 * @author gjx
	 * @date 2024年2月6日下午14:57
	 * @Description:获取IQC检验单基本信息
	 */
	public static List<Map<String, Object>> getIqcBasicInspectInfoMsg(String docNo, String dataAuth) {
		String sql = "SELECT\r\n" + "	T1.DOC_NO AS 检验单号,\r\n" + "	T2.ITEM_CODE AS 物料料号,\r\n"
				+ "	T2.ITEM_NAME AS 物料名称,\r\n" + "	T2.ITEM_SPEC AS 物料规格,\r\n" + "	T3.SUPPLIER_NAME AS 供应商名称,\r\n"
				+ "	T1.CONNECT_DOC AS 关联单号,\r\n" + "	T5.VALUE AS 状态,\r\n" + "	T1.SEND_QTY AS 送检数量, \r\n"
				+ "	T1.ERROR_QTY AS 不良数量,\r\n" + "	T1.REAL_QTY AS 实抽数量,\r\n" + "	T6.NAME AS 送检人,\r\n"
				+ "	TO_CHAR(T1.AUDIT_TIME, 'YYYY-MM-DD HH24:MI:SS') AS 检验时间,  \r\n" + "	T7.VALUE AS 检验结果\r\n"
				+ "FROM\r\n" + "	T_QM_INSPECT_INFO T1\r\n" + "LEFT JOIN T_CO_ITEM T2\r\n" + "				ON\r\n"
				+ "	T1.ITEM_CODE_ID = T2.ID\r\n" + "LEFT JOIN T_CO_SUPPLIER T3\r\n" + "				ON\r\n"
				+ "	T3.ID = T1.SUPPLIER_ID\r\n" + "LEFT JOIN T_CO_CUSTOMER T4 ON\r\n" + "	T4.ID = T1.CUST_ID\r\n"
				+ "	AND T4.DATA_AUTH = T1.DATA_AUTH\r\n" + "LEFT JOIN SY_DICT_VAL T5 ON\r\n"
				+ "	T5.CODE = T1.STATUS\r\n" + "	AND T5.DICT_CODE = 'QM_DOC_STATUS'\r\n"
				+ "LEFT JOIN SY_USER T6 ON\r\n" + "	T6.ID = T1.AUDIT_USER\r\n" + "LEFT JOIN SY_DICT_VAL T7 ON\r\n"
				+ "	T7.CODE = T1.TEST_RESULT\r\n" + "	AND T7.DICT_CODE = 'TEST_RESULT'\r\n" + "WHERE\r\n"
				+ "	T1.DOC_NO =:docNo\r\n" + "	AND T1.DATA_AUTH =:dataAuth";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map paramMap = new HashMap<>();
		paramMap.put("docNo", docNo);
		paramMap.put("dataAuth", dataAuth);
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql, paramMap);
		return CollectionUtils.isNotEmpty(list) ? list : ListKit.empty();
	}

	/**
	 * 
	 * @Title: getBasicInspectInfoMsg
	 * @author gjx
	 * @date 2024年2月6日下午14:57
	 * @Description:获取FQC或OQC检验单基本信息
	 */
	public static List<Map<String, Object>> getBasicInspectInfoMsg(String docNo, String dataAuth) {
		String sql = "SELECT \r\n" + "	T1.DOC_NO AS 检验单号, \r\n" + "	T2.ITEM_CODE AS 产品料号, \r\n"
				+ "	T2.ITEM_NAME AS 产品名称, \r\n" + "	T2.ITEM_SPEC AS 产品规格, \r\n" + "	T4.CUSTOMER AS 客户, \r\n"
				+ "	T1.CONNECT_DOC AS 关联单号, \r\n" + "	T5.VALUE AS 状态, \r\n" + "	T1.SEND_QTY AS 送检数量,  \r\n"
				+ "	T1.ERROR_QTY AS 不良数量, \r\n" + "	T1.REAL_QTY AS 实抽数量, \r\n" + "	T6.NAME AS 送检人, \r\n"
				+ "	TO_CHAR(T1.AUDIT_TIME, 'YYYY-MM-DD HH24:MI:SS') AS 检验时间,   \r\n" + "	T7.VALUE AS 检验结果\r\n"
				+ "FROM \r\n" + "	T_QM_INSPECT_INFO T1\r\n" + "LEFT JOIN T_CO_ITEM T2 \r\n" + "ON \r\n"
				+ "	T1.ITEM_CODE_ID = T2.ID\r\n" + "LEFT JOIN T_CO_SUPPLIER T3 \r\n" + "ON \r\n"
				+ "	T3.ID = T1.SUPPLIER_ID\r\n" + "LEFT JOIN T_CO_CUSTOMER T4 ON \r\n" + "	T4.ID = T1.CUST_ID\r\n"
				+ "	AND T4.DATA_AUTH = T1.DATA_AUTH\r\n" + "LEFT JOIN SY_DICT_VAL T5 ON \r\n"
				+ "	T5.CODE = T1.STATUS\r\n" + "	AND T5.DICT_CODE = 'QM_DOC_STATUS'\r\n"
				+ "LEFT JOIN SY_USER T6 ON \r\n" + "	T6.ID = T1.AUDIT_USER\r\n" + "LEFT JOIN SY_DICT_VAL T7 ON \r\n"
				+ "	T7.CODE = T1.TEST_RESULT\r\n" + "	AND T7.DICT_CODE = 'TEST_RESULT'\r\n" + "WHERE \r\n"
				+ "	T1.DOC_NO =:docNo\r\n" + "	AND T1.DATA_AUTH =:dataAuth";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map paramMap = new HashMap<>();
		paramMap.put("docNo", docNo);
		paramMap.put("dataAuth", dataAuth);
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql, paramMap);
		return CollectionUtils.isNotEmpty(list) ? list : ListKit.empty();
	}

	public static Map<String, Object> getInspectionItemCodeId(String docNo, String dataAuth) {
		String sql = " SELECT T.ITEM_CODE_ID FROM T_QM_INSPECT_INFO T WHERE T.DOC_NO=? AND T.DATA_AUTH=? ";
		Map<String, Object> list = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] { docNo, dataAuth });
		list = MapKeyToUpperCase.upperCaseMap(list);
		return list;
	}

	
	/**
	 * 
	 * @Title: getInspectByItem
	 * @author cgc
	 * @date 2023年2月20日下午7:33:37
	 * @Description:获取同物料检验单号
	 */
	public static List<Map<String, Object>> getInspectByItem(String itemCode, String dataAuth) {
		String sql = " SELECT T1.DOC_NO,T2.SUPPLIER_NAME,T3.CUSTOMER,T1.TEST_RESULT,T1.TEST_STEP \r\n"
				+ "				  FROM T_QM_INSPECT_INFO T1 \r\n" + "				  LEFT JOIN T_CO_SUPPLIER T2 \r\n"
				+ "				  ON T2.ID = T1.SUPPLIER_ID AND T1.DATA_AUTH = T2.DATA_AUTH \r\n"
				+ "				  LEFT JOIN T_CO_CUSTOMER T3 \r\n"
				+ "				  ON T3.ID = T1.CUST_ID AND T1.DATA_AUTH = T3.DATA_AUTH \r\n"
				+ "					LEFT JOIN T_CO_ITEM T4\r\n" + "					ON T4.ID = T1.ITEM_CODE_ID\r\n"
				+ "				  WHERE T4.ITEM_CODE = ? AND T1.DATA_AUTH= ? ORDER BY T1.TEST_START_TIME ASC";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, itemCode, dataAuth);
		list = MapKeyToUpperCase.upperCaseMapList(list);
		return list;
	}

	/**
	 * 
	 * @Title: getIqcInspectByItemInfoMsg
	 * @author gjx
	 * @date 2024年2月6日下午17:42
	 * @Description:获取IQC同物料检验单号
	 */
	public static List<Map<String, Object>> getIqcInspectByItemInfoMsg(String itemCode, String dataAuth) {
		String sql = "SELECT\n" +
				"\tT1.DOC_NO AS 检验单号,\n" +
				"\tT2.SUPPLIER_NAME AS 供应商名称,\n" +
				"\tT5.VALUE AS 检验结果 \n" +
				"FROM\n" +
				"\tT_QM_INSPECT_INFO T1\n" +
				"\tLEFT JOIN T_CO_SUPPLIER T2 ON T2.ID = T1.SUPPLIER_ID \n" +
				"\tAND T1.DATA_AUTH = T2.DATA_AUTH\n" +
				"\tLEFT JOIN T_CO_CUSTOMER T3 ON T3.ID = T1.CUST_ID \n" +
				"\tAND T1.DATA_AUTH = T3.DATA_AUTH\n" +
				"\tLEFT JOIN T_CO_ITEM T4 ON T4.ID = T1.ITEM_CODE_ID\n" +
				"\tLEFT JOIN SY_DICT_VAL T5 ON T5.CODE = T1.TEST_RESULT \n" +
				"\tAND T5.DICT_CODE = 'TEST_RESULT' \n" +
				"WHERE\n" +
				"\tT4.ITEM_CODE = :itemCode \n" +
				"\tAND T1.DATA_AUTH = :dataAuth \n" +
				"ORDER BY\n" +
				"\tT1.TEST_START_TIME ASC";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map paramMap = new HashMap<>();
		paramMap.put("itemCode", itemCode);
		paramMap.put("dataAuth", dataAuth);
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql, paramMap);
		return CollectionUtils.isNotEmpty(list) ? list : ListKit.empty();
	}

	/**
	 * 
	 * @Title: getInspectByItemInfoMsg
	 * @author gjx
	 * @date 2024年2月6日下午17:42
	 * @Description:获取FQC或OQC同物料检验单号
	 */
	public static List<Map<String, Object>> getInspectByItemInfoMsg(String itemCode, String dataAuth) {
		String sql = "SELECT\n" +
				"\tT1.DOC_NO AS 检验单号,\n" +
				"\tT3.CUSTOMER AS 客户,\n" +
				"\tT5.VALUE AS 检验结果 \n" +
				"FROM\n" +
				"\tT_QM_INSPECT_INFO T1\n" +
				"\tLEFT JOIN T_CO_SUPPLIER T2 ON T2.ID = T1.SUPPLIER_ID \n" +
				"\tAND T1.DATA_AUTH = T2.DATA_AUTH\n" +
				"\tLEFT JOIN T_CO_CUSTOMER T3 ON T3.ID = T1.CUST_ID \n" +
				"\tAND T1.DATA_AUTH = T3.DATA_AUTH\n" +
				"\tLEFT JOIN T_CO_ITEM T4 ON T4.ID = T1.ITEM_CODE_ID\n" +
				"\tLEFT JOIN SY_DICT_VAL T5 ON T5.CODE = T1.TEST_RESULT \n" +
				"\tAND T5.DICT_CODE = 'TEST_RESULT' \n" +
				"WHERE\n" +
				"\tT4.ITEM_CODE = :itemCode \n" +
				"\tAND T1.DATA_AUTH = :dataAuth \n" +
				"ORDER BY\n" +
				"\tT1.TEST_START_TIME ASC";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map paramMap = new HashMap<>();
		paramMap.put("itemCode", itemCode);
		paramMap.put("dataAuth", dataAuth);
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql, paramMap);
		return CollectionUtils.isNotEmpty(list) ? list : ListKit.empty();
	}

	/**
	 * 
	 * @Title: GetSampleByDocNo
	 * @author cgc
	 * @date 2023年2月20日下午7:36:49
	 * @Description:获取样本信息
	 */
	public static List<Map<String, Object>> getSampleByDocNo(String docNo, String dataAuth) {

		String sql = " SELECT T.ITEM_SN,T.ITEM_QTY,T.SAMPLING_QTY,T.LOSS_QTY, \r\n"
				+ "				  T.ERROR_QTY,T.TEST_RESULT,T3.NAME AS TEST_USER, \r\n"
				+ "				  TO_CHAR(T.TEST_TIME, 'YYYY-MM-DD HH24:MI:SS') AS TEST_TIME,\r\n"
				+ "				  T.SAMPLING_FLAG,T5.ITEM_CODE,T4.TEST_STEP,T5.ITEM_NAME,\r\n"
				+ "	              T5.ITEM_SPEC \r\n" + "				  FROM T_QM_INSPECT_PARENT_INFO T \r\n"
				+ "				  LEFT JOIN SY_USER T3 \r\n" + "				  ON T3.ID = T.TEST_USER \r\n"
				+ "				 	LEFT JOIN T_QM_INSPECT_INFO T4 \r\n" + "				  ON T4.ID = T.DOC_ID\r\n"
				+ "					LEFT JOIN T_CO_ITEM T5\r\n" + "					ON T5.ID = T4.ITEM_CODE_ID\r\n"
				+ "				  WHERE T4.DOC_NO = ? \r\n" + "				  AND T.DATA_AUTH= ? ";
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		list = ServiceFacade.getDaoSupport().queryForMapList(sql, docNo, dataAuth);
		list = MapKeyToUpperCase.upperCaseMapList(list);
		return list;
	}

	/**
	 * 
	 * @Title: getIqcSampleByDocNoInfoMsg
	 * @author gjx
	 * @date 2024年2月6日下午17:07
	 * @Description:获取IQC样本信息
	 */
	public static List<Map<String, Object>> getIqcSampleByDocNoInfoMsg(String docNo, String dataAuth) {
		String sql = "SELECT\n" +
				"\tT.ITEM_SN AS 样本SN,\n" +
				"\tT5.ITEM_CODE AS 物料料号,\n" +
				"\tT5.ITEM_NAME AS 物料名称,\n" +
				"\tT5.ITEM_SPEC AS 物料规格,\n" +
				"\tT6.VALUE AS 检验结果,\n" +
				"\tT.ITEM_QTY AS 样本数量,\n" +
				"\tT.SAMPLING_QTY AS 抽样数量,\n" +
				"\tT.LOSS_QTY AS 损耗数量,\n" +
				"\tT.ERROR_QTY AS 不良数量 \n" +
				"FROM\n" +
				"\tT_QM_INSPECT_PARENT_INFO T\n" +
				"\tLEFT JOIN T_QM_INSPECT_INFO T4 ON T4.ID = T.DOC_ID\n" +
				"\tLEFT JOIN T_CO_ITEM T5 ON T5.ID = T4.ITEM_CODE_ID\n" +
				"\tLEFT JOIN SY_DICT_VAL T6 ON T6.CODE = T.TEST_RESULT \n" +
				"\tAND T6.DICT_CODE = 'TEST_RESULT' \n" +
				"WHERE\n" +
				"\tT4.DOC_NO = :docNo \n" +
				"\tAND T.DATA_AUTH = :dataAuth";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map paramMap = new HashMap<>();
		paramMap.put("docNo", docNo);
		paramMap.put("dataAuth", dataAuth);
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql, paramMap);
		return CollectionUtils.isNotEmpty(list) ? list : ListKit.empty();
	}

	/**
	 * 
	 * @Title: getSampleByDocNoInfoMsg
	 * @author gjx
	 * @date 2024年2月6日下午17:07
	 * @Description:获取FQC或OQC样本信息
	 */
	public static List<Map<String, Object>> getSampleByDocNoInfoMsg(String docNo, String dataAuth) {
		String sql = "SELECT\n" +
				"\tT.ITEM_SN AS 样本SN,\n" +
				"\tT5.ITEM_CODE AS 产品料号,\n" +
				"\tT5.ITEM_NAME AS 产品名称,\n" +
				"\tT5.ITEM_SPEC AS 产品规格,\n" +
				"\tT6.VALUE AS 检验结果,\n" +
				"\tT.ITEM_QTY AS 样本数量,\n" +
				"\tT.SAMPLING_QTY AS 抽样数量,\n" +
				"\tT.LOSS_QTY AS 损耗数量,\n" +
				"\tT.ERROR_QTY AS 不良数量 \n" +
				"FROM\n" +
				"\tT_QM_INSPECT_PARENT_INFO T\n" +
				"\tLEFT JOIN T_QM_INSPECT_INFO T4 ON T4.ID = T.DOC_ID\n" +
				"\tLEFT JOIN T_CO_ITEM T5 ON T5.ID = T4.ITEM_CODE_ID\n" +
				"\tLEFT JOIN SY_DICT_VAL T6 ON T6.CODE = T.TEST_RESULT \n" +
				"\tAND T6.DICT_CODE = 'TEST_RESULT' \n" +
				"WHERE\n" +
				"\tT4.DOC_NO = :docNo \n" +
				"\tAND T.DATA_AUTH = :dataAuth";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map paramMap = new HashMap<>();
		paramMap.put("docNo", docNo);
		paramMap.put("dataAuth", dataAuth);
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql, paramMap);
		return CollectionUtils.isNotEmpty(list) ? list : ListKit.empty();
	}

	/**
	 * 
	 * @Title: getSampDetByDocNoInfoMsg
	 * @author gjx
	 * @date 2024年2月6日下午16:53
	 * @Description:获取样本检测信息
	 */
	public static List<Map<String, Object>> getSampDetByDocNoInfoMsg(String docNo, String dataAuth) {
		String sql = "SELECT\n" +
				"\tT1.ITEM_SN AS 样本SN,\n" +
				"\tT1.ITEM_SUB_SN AS 样本子集SN,\n" +
				"\tV1.VALUE AS 检验项目类型,\n" +
				"\tT1.TEST_ITEM_NAME AS 检验项目,\n" +
				"\tV2.VALUE AS 值域,\n" +
				"\tV3.VALUE AS 单位,\n" +
				"\tT1.MAX_VALUE AS 上限值,\n" +
				"\tT1.MIN_VALUE AS 下限值,\n" +
				"\tT1.TEST_VALUE AS 实际值,\n" +
				"\tV4.VALUE AS 检验结果,\n" +
				"\tT1.ERROR_CODE AS 不良代码,\n" +
				"\tT2.ERROR_NAME AS 不良名称,\n" +
				"\tT1.ERROR_QTY AS 不良数量,\n" +
				"\tT3.VALUE AS 缺陷等级,\n" +
				"\tV5.VALUE AS 检测方法,\n" +
				"\tT1.TEST_CONTENT AS 检测内容,\n" +
				"\tT1.MEMO AS 备注 \n" +
				"FROM\n" +
				"\tT_QM_INSPECT_ITEM_INFO T1\n" +
				"\tLEFT JOIN T_CO_ERROR_CODE T2 ON T2.ERROR_CODE = T1.ERROR_CODE \n" +
				"\tAND T1.DATA_AUTH = T2.DATA_AUTH\n" +
				"\tLEFT JOIN SY_DICT_VAL T3 ON T3.CODE = T2.ERROR_LEVEL \n" +
				"\tAND T3.DICT_CODE = 'ERROR_LEVEL'\n" +
				"\tLEFT JOIN T_QM_INSPECT_INFO T4 ON T4.ID = T1.DOC_ID\n" +
				"\tLEFT JOIN SY_DICT_VAL V1 ON V1.CODE = T1.TEST_ITEM_TYPE \n" +
				"\tAND V1.DICT_CODE = 'TEST_ITEM_TYPE'\n" +
				"\tLEFT JOIN SY_DICT_VAL V2 ON V2.CODE = T1.TEST_RANGE \n" +
				"\tAND V2.DICT_CODE = 'TEST_RANGE'\n" +
				"\tLEFT JOIN SY_DICT_VAL V3 ON V3.CODE = T1.TEST_UNIT \n" +
				"\tAND V3.DICT_CODE = 'TEST_UNIT'\n" +
				"\tLEFT JOIN SY_DICT_VAL V4 ON V4.CODE = T1.TEST_RESULT \n" +
				"\tAND V4.DICT_CODE = 'TEST_RESULT'\n" +
				"\tLEFT JOIN SY_DICT_VAL V5 ON V5.CODE = T1.TEST_WAY \n" +
				"\tAND V5.DICT_CODE = 'TEST_WAY' \n" +
				"WHERE\n" +
				"\tT4.DOC_NO = :docNo \n" +
				"\tAND T1.DATA_AUTH = :dataAuth";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map paramMap = new HashMap<>();
		paramMap.put("docNo", docNo);
		paramMap.put("dataAuth", dataAuth);
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql, paramMap);
		return CollectionUtils.isNotEmpty(list) ? list : ListKit.empty();
	}

	/**
	 * 
	 * @Title: GetSampDetByDocNo
	 * @author cgc
	 * @date 2023年2月20日下午8:17:24
	 * @Description:获取样本检测信息
	 */
	public static List<Map<String, Object>> getSampDetByDocNo(String docNo, String dataAuth) {
		String sql = " SELECT T1.ITEM_SN,T1.ITEM_SUB_SN,T1.TEST_ITEM_TYPE,\r\n"
				+ "				  T1.TEST_ITEM_NAME,T1.TEST_RANGE,T1.TEST_UNIT,T1.MAX_VALUE, \r\n"
				+ "				  T1.MIN_VALUE,T1.TEST_VALUE,T1.TEST_RESULT,T1.ERROR_CODE, \r\n"
				+ "				  T2.ERROR_NAME,T3.VALUE AS ERROR_LEVEL,T1.TEST_WAY, \r\n"
				+ "				  T1.TEST_CONTENT,T1.MEMO,T1.ERROR_QTY \r\n"
				+ "				  FROM T_QM_INSPECT_ITEM_INFO T1 \r\n"
				+ "				  LEFT JOIN T_CO_ERROR_CODE T2 \r\n"
				+ "				  ON T2.ERROR_CODE = T1.ERROR_CODE AND T1.DATA_AUTH = T2.DATA_AUTH \r\n"
				+ "				  LEFT JOIN SY_DICT_VAL T3 \r\n"
				+ "				  ON T3.CODE = T2.ERROR_LEVEL AND T3.DICT_CODE = 'ERROR_LEVEL' \r\n"
				+ "				  LEFT JOIN T_QM_INSPECT_INFO T4\r\n" + "				  ON T4.ID = T1.DOC_ID\r\n"
				+ "				  WHERE T4.DOC_NO = ? AND T1.DATA_AUTH=? ";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, docNo, dataAuth);
		list = MapKeyToUpperCase.upperCaseMapList(list);
		return list;
	}

	/**
	 * 
	 * @Title: getEchartsByItem
	 * @author cgc
	 * @date 2023年2月21日上午9:12:54
	 * @Description:获取供货合格率
	 */
	public static List<Map<String, Object>> getEchartsByItem(String itemCode, String docNo, String dataAuth) {
		String sql = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql = "SELECT\r\n" + "	TTT.SUPPLIER_NAME AS SUP,\r\n"
					+ "	COALESCE(round( cast(RRR.OKCOUNT as numeric )/cast(SSS.ONECOUNT as numeric ) * 100, 2 ),0) AS OKPER \r\n"
					+ "FROM\r\n" + "	(\r\n" + "	SELECT \r\n" + "	COUNT( * ) AS ONECOUNT,\r\n"
					+ "		T1.TEST_RESULT,\r\n" + "		T2.SUPPLIER_CODE,\r\n" + "		T2.SUPPLIER_NAME,\r\n"
					+ "		T3.CUSTOMER \r\n" + "	FROM\r\n" + "		T_QM_INSPECT_INFO T1\r\n"
					+ "		LEFT JOIN T_CO_SUPPLIER T2 ON T2.ID = T1.SUPPLIER_ID\r\n"
					+ "		LEFT JOIN T_CO_CUSTOMER T3 ON T3.ID = T1.CUST_ID\r\n"
					+ "		LEFT JOIN T_CO_ITEM T4 ON T4.ID = T1.ITEM_CODE_ID \r\n" + "	WHERE\r\n"
					+ "		T4.ITEM_CODE = ? \r\n" + "		AND T1.DATA_AUTH = ? \r\n"
					+ "		AND T1.TEST_RESULT IS NOT NULL \r\n" + "		AND T1.DOC_NO = ? \r\n" + "	GROUP BY\r\n"
					+ "		T1.SUPPLIER_ID,\r\n" + "		T2.SUPPLIER_CODE,\r\n" + "		T1.TEST_RESULT,\r\n"
					+ "		T2.SUPPLIER_NAME,\r\n" + "		T3.CUSTOMER \r\n" + "	ORDER BY\r\n"
					+ "		T2.SUPPLIER_CODE \r\n" + "	) TTT\r\n" + "	LEFT JOIN (\r\n" + "	SELECT COUNT\r\n"
					+ "		( * ) AS ONECOUNT,\r\n" + "		T2.SUPPLIER_CODE,\r\n" + "		T2.SUPPLIER_NAME,\r\n"
					+ "		T3.CUSTOMER \r\n" + "	FROM\r\n"
					+ "		T_QM_INSPECT_PARENT_INFO T LEFT JOIN T_QM_INSPECT_INFO T1 ON  T.DOC_ID = T1.ID \r\n"
					+ "		LEFT JOIN T_CO_SUPPLIER T2 ON T2.ID = T1.SUPPLIER_ID\r\n"
					+ "		LEFT JOIN T_CO_CUSTOMER T3 ON T3.ID = T1.CUST_ID\r\n"
					+ "		LEFT JOIN T_CO_ITEM T4 ON T4.ID = T1.ITEM_CODE_ID \r\n" + "	WHERE\r\n"
					+ "		T4.ITEM_CODE = ? \r\n" + "		AND T1.DATA_AUTH = ? \r\n"
					+ "		AND T1.TEST_RESULT IS NOT NULL \r\n" + "		AND T1.DOC_NO = ? \r\n" + "	GROUP BY\r\n"
					+ "		T2.SUPPLIER_CODE,\r\n" + "		T2.SUPPLIER_NAME,\r\n" + "		T3.CUSTOMER \r\n"
					+ "	ORDER BY\r\n" + "		T2.SUPPLIER_CODE \r\n"
					+ "	) SSS ON TTT.SUPPLIER_CODE = SSS.SUPPLIER_CODE \r\n" + "	LEFT JOIN (\r\n"
					+ "	SELECT COUNT\r\n" + "		( * ) AS  OKCOUNT,\r\n" + "		T2.SUPPLIER_CODE,\r\n"
					+ "		T2.SUPPLIER_NAME,\r\n" + "		T1.TEST_RESULT, \r\n" + "		T3.CUSTOMER \r\n"
					+ "	FROM\r\n"
					+ "		T_QM_INSPECT_PARENT_INFO T LEFT JOIN T_QM_INSPECT_INFO T1 ON  T.DOC_ID = T1.ID \r\n"
					+ "		LEFT JOIN T_CO_SUPPLIER T2 ON T2.ID = T1.SUPPLIER_ID\r\n"
					+ "		LEFT JOIN T_CO_CUSTOMER T3 ON T3.ID = T1.CUST_ID\r\n"
					+ "		LEFT JOIN T_CO_ITEM T4 ON T4.ID = T1.ITEM_CODE_ID \r\n" + "	WHERE\r\n"
					+ "		T4.ITEM_CODE = ? \r\n" + "		AND T1.DATA_AUTH = ? \r\n"
					+ "		AND T1.TEST_RESULT IS NOT NULL \r\n" + "		AND T.TEST_RESULT = '1' \r\n"
					+ "		AND T1.DOC_NO = ? \r\n" + "	GROUP BY\r\n" + "		T2.SUPPLIER_CODE,\r\n"
					+ "		T2.SUPPLIER_NAME,\r\n" + "		T1.TEST_RESULT, \r\n" + "		T3.CUSTOMER \r\n"
					+ "	ORDER BY\r\n" + "		T2.SUPPLIER_CODE \r\n"
					+ "	) RRR ON TTT.SUPPLIER_CODE = RRR.SUPPLIER_CODE \r\n" + "GROUP BY\r\n"
					+ "	TTT.SUPPLIER_NAME,\r\n"
					+ "	round( cast(RRR.OKCOUNT as numeric )/cast(SSS.ONECOUNT as numeric ) * 100, 2 ) ";
			List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
					new Object[] { itemCode, dataAuth, docNo, itemCode, dataAuth, docNo, itemCode, dataAuth, docNo });
			list = MapKeyToUpperCase.upperCaseMapList(list);
			return list;
		} else {
			sql = "SELECT\r\n" + "	TTT.SUPPLIER_NAME AS SUP,\r\n"
					+ "	COALESCE(round(RRR.OKCOUNT*100/SSS.ALLCOUNT , 2),0) AS OKPER \r\n" + "FROM\r\n" + "	(\r\n"
					+ "	SELECT\r\n" + "		COUNT( * ) AS ONECOUNT,\r\n" + "		T1.TEST_RESULT,\r\n"
					+ "		T2.SUPPLIER_CODE,\r\n" + "		T2.SUPPLIER_NAME,\r\n" + "		T3.CUSTOMER \r\n"
					+ "	FROM\r\n" + "		T_QM_INSPECT_INFO T1\r\n"
					+ "		LEFT JOIN T_CO_SUPPLIER T2 ON T2.ID = T1.SUPPLIER_ID\r\n"
					+ "		LEFT JOIN T_CO_CUSTOMER T3 ON T3.ID = T1.CUST_ID\r\n"
					+ "		LEFT JOIN T_CO_ITEM T4 ON T4.ID = T1.ITEM_CODE_ID \r\n" + "	WHERE\r\n"
					+ "		T4.ITEM_CODE = ?\r\n" + "		AND T1.DATA_AUTH = ? \r\n"
					+ "		AND T1.TEST_RESULT IS NOT NULL \r\n" + "		AND T1.DOC_NO = ? \r\n" + "	GROUP BY\r\n"
					+ "		T2.SUPPLIER_CODE,\r\n" + "		T1.TEST_RESULT,\r\n" + "		T2.SUPPLIER_NAME,\r\n"
					+ "		T3.CUSTOMER \r\n" + "	ORDER BY\r\n" + "		T2.SUPPLIER_CODE \r\n" + "	) TTT\r\n"
					+ "	LEFT JOIN (\r\n" + "	SELECT\r\n" + "		COUNT( * ) AS ALLCOUNT,\r\n"
					+ "		T2.SUPPLIER_CODE,\r\n" + "		T2.SUPPLIER_NAME,\r\n" + "		T3.CUSTOMER \r\n"
					+ "	FROM\r\n"
					+ "		T_QM_INSPECT_PARENT_INFO T LEFT JOIN T_QM_INSPECT_INFO T1 ON  T.DOC_ID = T1.ID\r\n"
					+ "		LEFT JOIN T_CO_SUPPLIER T2 ON T2.ID = T1.SUPPLIER_ID\r\n"
					+ "		LEFT JOIN T_CO_CUSTOMER T3 ON T3.ID = T1.CUST_ID\r\n"
					+ "		LEFT JOIN T_CO_ITEM T4 ON T4.ID = T1.ITEM_CODE_ID \r\n" + "	WHERE\r\n"
					+ "		T4.ITEM_CODE = ? \r\n" + "		AND T1.DATA_AUTH = ? \r\n"
					+ "		AND T1.TEST_RESULT IS NOT NULL \r\n" + "		AND T1.DOC_NO = ? \r\n" + "	GROUP BY\r\n"
					+ "		T2.SUPPLIER_CODE,\r\n" + "		T2.SUPPLIER_NAME,\r\n" + "		T3.CUSTOMER \r\n"
					+ "	ORDER BY\r\n" + "	T2.SUPPLIER_CODE \r\n"
					+ "	) SSS ON TTT.SUPPLIER_CODE = SSS.SUPPLIER_CODE\r\n" + "	LEFT JOIN (SELECT\r\n"
					+ "		COUNT( * ) AS OKCOUNT,\r\n" + "		T1.TEST_RESULT,\r\n" + "		T2.SUPPLIER_CODE,\r\n"
					+ "		T2.SUPPLIER_NAME,\r\n" + "		T3.CUSTOMER \r\n" + "	FROM\r\n"
					+ "		T_QM_INSPECT_PARENT_INFO T LEFT JOIN T_QM_INSPECT_INFO T1 ON  T.DOC_ID = T1.ID\r\n"
					+ "		LEFT JOIN T_CO_SUPPLIER T2 ON T2.ID = T1.SUPPLIER_ID\r\n"
					+ "		LEFT JOIN T_CO_CUSTOMER T3 ON T3.ID = T1.CUST_ID\r\n"
					+ "		LEFT JOIN T_CO_ITEM T4 ON T4.ID = T1.ITEM_CODE_ID \r\n" + "	WHERE\r\n"
					+ "		T4.ITEM_CODE = ? \r\n" + "		AND T1.DATA_AUTH = ? \r\n"
					+ "		AND T.TEST_RESULT = '1'\r\n" + "		AND T1.DOC_NO = ? \r\n" + "	GROUP BY\r\n"
					+ "		T2.SUPPLIER_CODE,\r\n" + "		T1.TEST_RESULT,\r\n" + "		T2.SUPPLIER_NAME,\r\n"
					+ "		T3.CUSTOMER \r\n" + "	ORDER BY\r\n" + "		T2.SUPPLIER_CODE) RRR \r\n"
					+ "		ON TTT.SUPPLIER_CODE = RRR.SUPPLIER_CODE\r\n"
					+ "GROUP BY TTT.SUPPLIER_NAME,COALESCE(round(RRR.OKCOUNT*100/SSS.ALLCOUNT , 2),0)";
			List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
					new Object[] { itemCode, dataAuth, docNo, itemCode, dataAuth, docNo, itemCode, dataAuth, docNo });
			list = MapKeyToUpperCase.upperCaseMapList(list);
			return list;
		}
	}

	/**
	 * 
	 * @Title: GetErrorEchart
	 * @author cgc
	 * @date 2023年2月21日上午11:47:34
	 * @Description:检验不良排行
	 */
	public static List<Map<String, Object>> getErrorEchart(List<Map<String, Object>> itemList, String dataAuth) {
		String sqlWhere = null;
		Object[] obj = new Object[itemList.size() + 1];
		for (int i = 0; i < itemList.size(); i++) {
			if (sqlWhere == null) {
				sqlWhere = "?";
			} else {
				sqlWhere = sqlWhere + "," + "?";
			}
			obj[i] = String.valueOf(itemList.get(i).get("DOC_NO"));
		}
		obj[itemList.size()] = dataAuth;
		String sql = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql = "SELECT \r\n" + "	ERROR_NAME,\r\n" + "	ERROR_QTY \r\n" + "FROM\r\n" + "	(\r\n" + "	SELECT\r\n"
					+ "		T2.ERROR_NAME,\r\n" + "		COUNT(T1.ERRORCODE) AS ERROR_QTY \r\n" + "	FROM\r\n"
					+ "		(\r\n" + "		SELECT \r\n" + "			ERRORCODE, \r\n" + "			DOC_ID,\r\n"
					+ "			DATA_AUTH\r\n" + "		FROM\r\n" + "			(\r\n" + "			SELECT\r\n"
					+ "				TC1.DOC_ID,\r\n" + "				TC1.DATA_AUTH,\r\n"
					+ "				REGEXP_SPLIT_TO_TABLE(TC1.ERROR_CODE, ',') AS ERRORCODE,\r\n"
					+ "				TC1.ERROR_QTY \r\n" + "			FROM\r\n"
					+ "				T_QM_INSPECT_ITEM_INFO TC1\r\n"
					+ "				LEFT JOIN T_QM_INSPECT_INFO T3 ON T3.ID = TC1.DOC_ID \r\n" + "			WHERE\r\n"
					+ "				T3.DOC_NO IN ( " + sqlWhere + " ) AND  \r\n"
					+ "				TC1.DATA_AUTH = ?  and TC1.ERROR_CODE != '' \r\n" + "			) T \r\n"
					+ "		) T1\r\n" + "		LEFT JOIN T_CO_ERROR_CODE T2 ON T1.ERRORCODE = T2.ERROR_CODE \r\n"
					+ "		AND T1.DATA_AUTH = T2.DATA_AUTH \r\n" + "	GROUP BY\r\n" + "		T2.ERROR_NAME\r\n"
					+ "	) aa \r\n" + "WHERE\r\n" + "	ERROR_QTY IS NOT NULL \r\n" + "	AND ERROR_QTY != 0 \r\n"
					+ "ORDER BY\r\n" + "	ERROR_QTY DESC";
		} else {
			sql = "SELECT \r\n" + "	ERROR_NAME,\r\n" + "	ERROR_QTY \r\n" + "FROM\r\n" + "	(\r\n" + "	SELECT\r\n"
					+ "		T2.ERROR_NAME,\r\n" + "		COUNT(T1.ERRORCODE) AS ERROR_QTY \r\n" + "	FROM\r\n"
					+ "		(\r\n" + "		SELECT \r\n" + "			ERRORCODE, \r\n" + "			DOC_ID,\r\n"
					+ "			DATA_AUTH\r\n" + "		FROM\r\n" + "			(\r\n" + "			SELECT\r\n"
					+ "				TC1.DOC_ID,\r\n" + "				TC1.DATA_AUTH,\r\n"
					+ "				REGEXP_SUBSTR( TC1.ERROR_CODE, '[^,]+', 1, l ) ERRORCODE,\r\n"
					+ "				TC1.ERROR_QTY \r\n" + "			FROM\r\n"
					+ "				T_QM_INSPECT_ITEM_INFO TC1\r\n"
					+ "				LEFT JOIN T_QM_INSPECT_INFO T3 ON T3.ID = TC1.DOC_ID, \r\n"
					+ "				( SELECT LEVEL l FROM DUAL CONNECT BY LEVEL <= 100 ) b\r\n" + "			WHERE\r\n"
					+ "				T3.DOC_NO IN ( " + sqlWhere + " ) AND  \r\n"
					+ "				TC1.DATA_AUTH = ? \r\n"
					+ "				AND l <= LENGTH( TC1.ERROR_CODE ) - LENGTH( REPLACE ( TC1.ERROR_CODE, ',', '' ) )+1 \r\n"
					+ "			) T \r\n" + "		) T1\r\n"
					+ "		LEFT JOIN T_CO_ERROR_CODE T2 ON T1.ERRORCODE = T2.ERROR_CODE \r\n"
					+ "		AND T1.DATA_AUTH = T2.DATA_AUTH \r\n" + "	GROUP BY\r\n" + "		T2.ERROR_NAME\r\n"
					+ "	) aa \r\n" + "WHERE\r\n" + "	ERROR_QTY IS NOT NULL \r\n" + "	AND ERROR_QTY != 0 \r\n"
					+ "ORDER BY\r\n" + "	ERROR_QTY DESC";
		}

		List<Map<String, Object>> dataList = ServiceFacade.getDaoSupport().queryForMapList(sql, obj);
		dataList = MapKeyToUpperCase.upperCaseMapList(dataList);
		return dataList;
	}

	/**
	 * 
	 * @Title: getErrorEchartInfoMsg
	 * @author gjx
	 * @date 2024年2月18日上午10:47:34
	 * @Description:检验不良排行
	 */
	public static List<Map<String, Object>> getErrorEchartInfoMsg(String totalCount, List<Map<String, Object>> itemList,
			String dataAuth) {
		String sqlWhere = null;
		Object[] obj = new Object[itemList.size() + 1];
		for (int i = 0; i < itemList.size(); i++) {
			if (sqlWhere == null) {
				sqlWhere = "?";
			} else {
				sqlWhere = sqlWhere + "," + "?";
			}
			obj[i] = String.valueOf(itemList.get(i).get("DOC_NO"));
		}
		obj[itemList.size()] = dataAuth;
		String sql = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql = "SELECT \r\n" + "	ERROR_NAME AS 不良名称,\r\n" + "	ERROR_QTY AS 不良数量,\r\n"
					+ "	CONCAT(TO_CHAR(ROUND((ERROR_QTY / " + totalCount + ")*100, 2), 'FM9990.00'), '%') AS 百分比\r\n"
					+ "FROM\r\n" + "	(\r\n" + "	SELECT\r\n" + "		T2.ERROR_NAME,\r\n"
					+ "		COUNT(T1.ERRORCODE) AS ERROR_QTY \r\n" + "	FROM\r\n" + "		(\r\n" + "		SELECT \r\n"
					+ "			ERRORCODE, \r\n" + "			DOC_ID,\r\n" + "			DATA_AUTH\r\n"
					+ "		FROM\r\n" + "			(\r\n" + "			SELECT\r\n" + "				TC1.DOC_ID,\r\n"
					+ "				TC1.DATA_AUTH,\r\n"
					+ "				REGEXP_SPLIT_TO_TABLE(TC1.ERROR_CODE, ',') AS ERRORCODE,\r\n"
					+ "				TC1.ERROR_QTY \r\n" + "			FROM\r\n"
					+ "				T_QM_INSPECT_ITEM_INFO TC1\r\n"
					+ "				LEFT JOIN T_QM_INSPECT_INFO T3 ON T3.ID = TC1.DOC_ID \r\n" + "			WHERE\r\n"
					+ "				T3.DOC_NO IN ( " + sqlWhere + " ) AND  \r\n"
					+ "				TC1.DATA_AUTH = ?  and TC1.ERROR_CODE != '' \r\n" + "			) T \r\n"
					+ "		) T1\r\n" + "		LEFT JOIN T_CO_ERROR_CODE T2 ON T1.ERRORCODE = T2.ERROR_CODE \r\n"
					+ "		AND T1.DATA_AUTH = T2.DATA_AUTH \r\n" + "	GROUP BY\r\n" + "		T2.ERROR_NAME\r\n"
					+ "	) aa \r\n" + "WHERE\r\n" + "	ERROR_QTY IS NOT NULL \r\n" + "	AND ERROR_QTY != 0 \r\n"
					+ "ORDER BY\r\n" + "	ERROR_QTY DESC";
		} else {
			sql = "SELECT \r\n" + "	ERROR_NAME AS 不良名称,\r\n" + "	ERROR_QTY AS 不良数量,\r\n"
					+ "	CONCAT(TO_CHAR(ROUND((ERROR_QTY / " + totalCount + ")*100, 2), 'FM9990.00'), '%') AS 百分比\r\n"
					+ "FROM\r\n" + "	(\r\n" + "	SELECT\r\n" + "		T2.ERROR_NAME,\r\n"
					+ "		COUNT(T1.ERRORCODE) AS ERROR_QTY \r\n" + "	FROM\r\n" + "		(\r\n" + "		SELECT \r\n"
					+ "			ERRORCODE, \r\n" + "			DOC_ID,\r\n" + "			DATA_AUTH\r\n"
					+ "		FROM\r\n" + "			(\r\n" + "			SELECT\r\n" + "				TC1.DOC_ID,\r\n"
					+ "				TC1.DATA_AUTH,\r\n"
					+ "				REGEXP_SUBSTR( TC1.ERROR_CODE, '[^,]+', 1, l ) ERRORCODE,\r\n"
					+ "				TC1.ERROR_QTY \r\n" + "			FROM\r\n"
					+ "				T_QM_INSPECT_ITEM_INFO TC1\r\n"
					+ "				LEFT JOIN T_QM_INSPECT_INFO T3 ON T3.ID = TC1.DOC_ID, \r\n"
					+ "				( SELECT LEVEL l FROM DUAL CONNECT BY LEVEL <= 100 ) b\r\n" + "			WHERE\r\n"
					+ "				T3.DOC_NO IN ( " + sqlWhere + " ) AND  \r\n"
					+ "				TC1.DATA_AUTH =? \r\n"
					+ "				AND l <= LENGTH( TC1.ERROR_CODE ) - LENGTH( REPLACE ( TC1.ERROR_CODE, ',', '' ) )+1 \r\n"
					+ "			) T \r\n" + "		) T1\r\n"
					+ "		LEFT JOIN T_CO_ERROR_CODE T2 ON T1.ERRORCODE = T2.ERROR_CODE \r\n"
					+ "		AND T1.DATA_AUTH = T2.DATA_AUTH \r\n" + "	GROUP BY\r\n" + "		T2.ERROR_NAME\r\n"
					+ "	) aa \r\n" + "WHERE\r\n" + "	ERROR_QTY IS NOT NULL \r\n" + "	AND ERROR_QTY != 0 \r\n"
					+ "ORDER BY\r\n" + "	ERROR_QTY DESC";
		}
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql, obj);
		return CollectionUtils.isNotEmpty(list) ? list : ListKit.empty();
	}

	/**
	 * 
	 * @Title: getDataAuths
	 * @author cgc
	 * @date 2023年2月28日下午5:21:49
	 * @Description: 根据用户ID获取该用户的所有组织机构
	 */
	public static List<Map<String, Object>> getDataAuths(String userId) {
		String sql = "SELECT t.dept_id from sy_data_auth T WHERE USER_ID = ?";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, userId);
		list = MapKeyToUpperCase.upperCaseMapList(list);
		return list;
	}
}
