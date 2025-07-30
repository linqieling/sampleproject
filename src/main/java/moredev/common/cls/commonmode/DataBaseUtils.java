package moredev.common.cls.commonmode;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.buss.db.operateloger.SysTableChangeLog;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import moredev.configinfo.ipqcinspection.model.entity.QmIpqcDoc;
import moredev.configinfo.ipqcinspection.model.entity.QmIpqcDocItem;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectItemInfo;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectParentInfo;
import net.bytebuddy.asm.Advice.This;

/**
  * 查询数据库工具类
 * @author lcb
 * @Date 2024年8月28日
 */
public class DataBaseUtils {
	static DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	static Logger logging = LoggerFactory.getLogger(This.class);  

	/**
	 * @Description:获取用户信息
	 * @Param: loginName 登录名
	 * @Return: resList：获取用户信息
	 * @author: wxw
	 * @ChangeLog: 2020-4-21 wxw 创建方法
	 */
	@SuppressWarnings("unchecked")
	public static List<Map<String, Object>> getUserInfo(String loginName) {
		String sql = " SELECT ID,NAME,LOGIN_NAME FROM SY_USER WHERE LOGIN_NAME=? ";
		List<Map<String, Object>> resList = daoSupport.queryForMapList(sql, new Object[] { loginName });
		resList=daoSupport.convertMapKey(resList, MapKeyCaseType.UPPER);
		return resList;
	}

	
	/**
	 * 获取多语言语种
	 *
	 * @return
	 */
	public List<Map<String, Object>> getMulLanguageType() {
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append("SELECT T.LANGUAGE_CODE CODE,T.LANGUAGE_NAME CN_NAME,");
		sqlStr.append(" T.LANGUAGE_EN_NAME EN_NAME,T.LANGUAGE_SHOW_NAME TW_NAME ");
		sqlStr.append(" FROM MS_LANGUAGE_TYPE T");

		List<Map<String, Object>> list = daoSupport.queryForMapList(sqlStr.toString());
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 获取多语言信息
	 * 
	 * @param type 语种信息
	 * @return
	 */
	public List<Map<String, Object>> getMulLanguageInfo(String type) {
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append("SELECT T.MSGNAME,");
		sqlStr.append(type);
		sqlStr.append("T.MODULE_CODE ");
		sqlStr.append(" FROM MS_LANGUAGE T ");
		sqlStr.append("  WHERE T.SCOPE<>'0' ");
		List<Map<String, Object>> list = daoSupport.queryForMapList(sqlStr.toString());
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 根据登录名获取对应的组织机构
	 *
	 * @param loginName 登录名
	 * @return
	 */
	public List<Map<String, Object>> getOrg(String loginName) {
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append("SELECT C.ID AS O_CODE,C.NAME AS O_NAME FROM SY_USER A");
		sqlStr.append(" LEFT JOIN SY_DATA_AUTH B ON A.ID=B.USER_ID");
		sqlStr.append(" LEFT JOIN SY_DEPT C ON B.DEPT_ID=C.ID");
		sqlStr.append(" WHERE A.LOGIN_NAME=? AND C.ID IS NOT NULL ");
		List<Map<String, Object>> list = daoSupport.queryForMapList(sqlStr.toString(), new Object[] { loginName });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	  * 获取指令操作LOG列表
	 * 
	 * @param deviceIp 设备IP
	 * @param dataAuth 组织机构
	 * @param index    分页指引
	 * @param pageSize 当前页的条数
	 */
	public List<Map<String, Object>> getCommandLogList(String deviceIp, String dataAuth, String index, String pageSize,
			PagingUtils queryPager) {
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append("SELECT T.DEVICE_IP,TO_CHAR(T.EXEC_TIME,'yyyy-MM-dd hh24:mi:ss') ");
		sqlStr.append(" EXEC_TIME,T.EMP_NO,T2.NAME,T.CMD_RES,T3.TCL_NAME,ACTION_PARAM,RESULT_STATUS ");
		sqlStr.append(" FROM T_SYS_COMMAND_LOG T ");
		sqlStr.append(" LEFT JOIN SY_USER T2 ON T.EMP_NO=T2.LOGIN_NAME  ");
		sqlStr.append(" LEFT JOIN T_COMMAND_LIST T3 ON T3.TCL_CODE=T.CMD_CODE   ");
		sqlStr.append(" WHERE T.DEVICE_IP=:DEVICE_IP AND T.DATA_AUTH=:DATA_AUTH  ");
		sqlStr.append(" ORDER BY T.EXEC_TIME DESC ");
		List<Map<String, Object>> list = null;
		Map<String, String> params = new HashMap<String, String>(16);
		params.put("DEVICE_IP", deviceIp);
		params.put("DATA_AUTH", dataAuth);
		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();

		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	

	/**
	 * 获取仓库列表
	 * 
	 * @param dataAuth 组织机构
	 * @return
	 */
	public List<Map<String, Object>> GetWhCodeList(String dataAuth) {
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append("SELECT T.AREA_SN,T.AREA_NAME,T.ID  ");
		sqlStr.append(" FROM T_WMS_AREA T  ");
		sqlStr.append(" WHERE T.DATA_AUTH=?  ");
		sqlStr.append(" AND T.AREA_TYPE='1'  ");
		sqlStr.append(" ORDER BY T.CREATE_TIME ");
		List<Map<String, Object>> list = daoSupport.queryForMapList(sqlStr.toString(), new Object[] { dataAuth });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * 获取库内作业仓库指令列表
	 * 
	 * @param whCode    仓库
	 * @param loginName
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> getRollWorkCommandList(String whCode, String loginName, String dataAuth) {
		StringBuffer sqlStr = new StringBuffer();
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		if (StrKit.isAllNotBlank(whCode)) {
			sqlStr.append("SELECT DISTINCT A.TCL_CODE,B.TCL_NAME  ");
			sqlStr.append(" FROM T_COMMAND_SET_DETAIL A   ");
			sqlStr.append(" JOIN T_COMMAND_LIST B ON A.TCL_CODE=B.TCL_CODE  ");
			sqlStr.append(" JOIN T_WMS_AREA C ON A.TCS_CODE=C.RELATE_ORDERSET ");
			sqlStr.append(" JOIN T_CO_JOB_CMDLIST T3 ON B.TCL_CODE = T3.CMJ_TCL_CODE  ");
			sqlStr.append(" JOIN T_CO_JOB T2  ON T3.JOB_ID = T2.ID   ");
			sqlStr.append(" JOIN T_CO_USER_JOB T1  ON T1.JOB_ID = T2.ID ");
			sqlStr.append(" JOIN SY_USER T0 ON T1.USER_ID = T0.ID   ");
			sqlStr.append("  WHERE  C.AREA_SN= ?  AND T0.LOGIN_NAME = ?  ");
			sqlStr.append("  AND C.DATA_AUTH = ? AND  B.TCL_CLASSIFY ='wmsOperations' ");
			list = daoSupport.queryForMapList(sqlStr.toString(), new Object[] { whCode, loginName, dataAuth });
		} else {
			list = new ArrayList<Map<String, Object>>();
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 获取仓库指令列表
	 * 
	 * @param whCode    仓库
	 * @param docType   单据类型
	 * @param loginName
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> getCommandList(String whCode, String docType, String loginName, String dataAuth) {
		StringBuffer sqlStr = new StringBuffer();
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		
			sqlStr.append("SELECT DISTINCT B.TCL_CODE,B.TCL_NAME  ");
			sqlStr.append(" FROM T_WMS_DOC_COMMAND A   ");
			sqlStr.append(" JOIN T_COMMAND_LIST B ON A.COMMAND_SN=B.TCL_CODE  ");
			sqlStr.append(
					"  JOIN T_CO_JOB_CMDLIST T3 ON B.TCL_CODE = T3.CMJ_TCL_CODE  AND A.COMMAND_SET = T3.CMJ_TCS_CODE ");
			sqlStr.append(" JOIN T_CO_JOB T2  ON T3.JOB_ID = T2.ID   JOIN T_CO_USER_JOB T1  ON T1.JOB_ID = T2.ID  ");
			sqlStr.append(" JOIN SY_USER T0 ON T1.USER_ID = T0.ID  ");
			sqlStr.append("  WHERE A.TYPE_SN = ?  AND T0.LOGIN_NAME = ? ");
			sqlStr.append("  AND A.DATA_AUTH = ? ");
			list = daoSupport.queryForMapList(sqlStr.toString(), new Object[] { docType, loginName, dataAuth });
			
			if (list==null || list.size()==0) {
				StringBuffer sqlStr2 = new StringBuffer();
				sqlStr2.append("SELECT DISTINCT A.TCL_CODE,B.TCL_NAME  ");
				sqlStr2.append(" FROM T_COMMAND_SET_DETAIL A   ");
				sqlStr2.append(" JOIN T_COMMAND_LIST B ON A.TCL_CODE=B.TCL_CODE  ");
				sqlStr2.append(" JOIN T_WMS_AREA C ON A.TCS_CODE=C.RELATE_ORDERSET ");
				sqlStr2.append(" JOIN T_CO_JOB_CMDLIST T3 ON B.TCL_CODE = T3.CMJ_TCL_CODE  ");
				sqlStr2.append(" JOIN T_CO_JOB T2  ON T3.JOB_ID = T2.ID   ");
				sqlStr2.append(" JOIN T_CO_USER_JOB T1  ON T1.JOB_ID = T2.ID ");
				sqlStr2.append(" JOIN SY_USER T0 ON T1.USER_ID = T0.ID   ");
				sqlStr2.append("  WHERE  C.AREA_SN= ?  AND T0.LOGIN_NAME = ?  ");
				sqlStr2.append("  AND C.DATA_AUTH = ? ");
				list = daoSupport.queryForMapList(sqlStr2.toString(), new Object[] { whCode, loginName, dataAuth });
			}
			
			
		if (list==null){
			list = new ArrayList<Map<String, Object>>();
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 物料履历列表查询
	 * 
	 * @param itemSn   itemSn
	 * @param dataAuth 组织机构
	 * @param index    分页指引
	 * @param pageSize 当前页的条数
	 */
	public List<Map<String, Object>> MaterialRecordSearch(String itemSn, String dataAuth, String index, String pageSize,
			PagingUtils queryPager) {

		Map<String, String> params = new HashMap<String, String>();

		StringBuffer sqlStr = new StringBuffer();

		sqlStr.append(" SELECT T.ITEM_SN,T2.ITEM_CODE,T2.ITEM_NAME,T2.ITEM_SPEC,T.OPERATE_TYPE,T.EMP_NAME, ");
		sqlStr.append("  TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd hh24:mi:ss') CREATE_TIME,T.DOC_NO, ");
		sqlStr.append("T.ITEM_QTY,coalesce(T4.AREA_NAME,T5.AREA_NAME) AREA_NAME,T3.TYPE_NAME   ");
		sqlStr.append(" FROM T_CO_ITEM_SN_LOG T  ");
		sqlStr.append(" LEFT JOIN T_CO_ITEM T2 ON T.ITEM_ID=T2.ID AND T.DATA_AUTH=T2.DATA_AUTH   ");
		sqlStr.append("LEFT JOIN T_WMS_DOC_TYPE T3 ON T.DOC_TYPE=T3.TYPE_SN AND T.DATA_AUTH=T3.DATA_AUTH ");
		sqlStr.append("LEFT JOIN T_CO_AREA T4 ON T4.ID=T.OPERATE_AREA AND T4.DATA_AUTH=T.DATA_AUTH  ");
		sqlStr.append("	LEFT JOIN T_WMS_AREA T5 ON T5.ID=T.OPERATE_AREA AND T5.DATA_AUTH=T.DATA_AUTH  ");
		sqlStr.append(" WHERE 1=1 AND T.DATA_AUTH=:DATA_AUTH ");
		if (StrKit.isNotEmpty(itemSn)) {
			sqlStr.append(" AND T.ITEM_SN LIKE  '%' || :ITEM_SN || '%' ");
		}
		sqlStr.append("  ORDER BY T.CREATE_TIME DESC ");

		List<Map<String, Object>> list = null;

		params.put("DATA_AUTH", dataAuth);
		params.put("ITEM_SN", itemSn);
		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 物料履历查询获取获取物料信息
	 *
	 * @param page
	 * @param dataAuth
	 * @param itemSn
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<Map<String, Object>> queryItemInfo(String dataAuth, String itemCode) {
		List<Map<String, Object>> list = null;
		StringBuffer sql = new StringBuffer();
		Map<String, String> params = new HashMap<String, String>();
		sql.append("SELECT T.ITEM_CODE,T.ITEM_NAME ,T.ITEM_SPEC FROM T_CO_ITEM T ");
		sql.append(" WHERE 1=1 AND T.DATA_AUTH=:DATA_AUTH");

		sql.append(" AND T.ITEM_CODE =:ITEM_CODE");
		params.put("ITEM_CODE", itemCode);
		params.put("DATA_AUTH", dataAuth);
		if (StrKit.isNotBlank(sql.toString())) {
			list = daoSupport.queryForMapList(sql.toString(), params);
		}
		if (list == null) {
			list = new ArrayList<Map<String, Object>>();
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 获取作业日志列表
	 * 
	 * @param itemSn   itemSn
	 * @param dataAuth 组织机构
	 * @param type     类型: 1 当日 2：3日 3：7日
	 * @param deviceIp 设备IP
	 * @param index    分页指引
	 * @param pageSize 当前页的条数
	 */
	public List<Map<String, Object>> getJobLogList(String itemSn, String dataAuth, String type, String deviceIp,
			String index, String pageSize, PagingUtils queryPager) {
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			Map<String, String> params = new HashMap<String, String>();

			StringBuffer sql = new StringBuffer();

			sql.append(
					"SELECT T.DEVICE_IP,TO_CHAR(T.EXEC_TIME,'yyyy-MM-dd hh24:mi:ss') EXEC_TIME,T.EMP_NO,T2.NAME,T.CMD_RES,T3.TCL_NAME,ACTION_PARAM,RESULT_STATUS"
							+ " FROM T_SYS_COMMAND_LOG T ");
			sql.append("LEFT JOIN SY_USER T2 ON T.EMP_NO=T2.LOGIN_NAME ");
			sql.append("LEFT JOIN T_COMMAND_LIST T3 ON T3.TCL_CODE=T.CMD_CODE ");
			sql.append(" WHERE 1=1 AND T.DATA_AUTH=:DATA_AUTH");
			params.put("DATA_AUTH", dataAuth);

			if (StrKit.isNotBlank(itemSn)) {
				sql.append(" AND T.ACTION_PARAM LIKE ");
				sql.append(" '%' || :itemSn || '%'");
				params.put("itemSn", itemSn);
			}

			if ("1".equals(type)) {
				sql.append(" AND EXEC_TIME>=to_date(to_char(now(),'yyyy-MM-dd')|| ' 00:00:00','yyyy-MM-dd hh24:mi:ss')");
			} else if ("2".equals(type)) {
				sql.append(
						" AND EXEC_TIME>=to_date(to_char(now(),'yyyy-MM-dd')|| ' 00:00:00','yyyy-MM-dd hh24:mi:ss')-2");
			} else {
				sql.append(
						" AND EXEC_TIME>=to_date(to_char(now(),'yyyy-MM-dd')|| ' 00:00:00','yyyy-MM-dd hh24:mi:ss')-6");
			}
			sql.append(" AND T.DEVICE_IP = :deviceIp ");
			params.put("deviceIp", deviceIp);
			sql.append(" ORDER BY T.CREATE_TIME DESC");

			List<Map<String, Object>> list = null;

			queryPager.setSql(sql.toString());
			queryPager.setParaMap(params);
			list = queryPager.queryInfoList();
			list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
			return list;
		}else {
			Map<String, String> params = new HashMap<String, String>();

			StringBuffer sql = new StringBuffer();

			sql.append(
					"SELECT T.DEVICE_IP,TO_CHAR(T.EXEC_TIME,'yyyy-MM-dd hh24:mi:ss') EXEC_TIME,T.EMP_NO,T2.NAME,T.CMD_RES,T3.TCL_NAME,ACTION_PARAM,RESULT_STATUS"
							+ " FROM T_SYS_COMMAND_LOG T ");
			sql.append("LEFT JOIN SY_USER T2 ON T.EMP_NO=T2.LOGIN_NAME ");
			sql.append("LEFT JOIN T_COMMAND_LIST T3 ON T3.TCL_CODE=T.CMD_CODE ");
			sql.append(" WHERE 1=1 AND T.DATA_AUTH=:DATA_AUTH");
			params.put("DATA_AUTH", dataAuth);

			if (StrKit.isNotBlank(itemSn)) {
				sql.append(" AND T.ACTION_PARAM LIKE ");
				sql.append(" '%' || :itemSn || '%'");
				params.put("itemSn", itemSn);
			}

			if ("1".equals(type)) {
				sql.append(" AND EXEC_TIME>=to_date(to_char(sysdate,'yyyy-MM-dd')|| ' 00:00:00','yyyy-MM-dd hh24:mi:ss')");
			} else if ("2".equals(type)) {
				sql.append(
						" AND EXEC_TIME>=to_date(to_char(sysdate,'yyyy-MM-dd')|| ' 00:00:00','yyyy-MM-dd hh24:mi:ss')-2");
			} else {
				sql.append(
						" AND EXEC_TIME>=to_date(to_char(sysdate,'yyyy-MM-dd')|| ' 00:00:00','yyyy-MM-dd hh24:mi:ss')-6");
			}
			sql.append(" AND T.DEVICE_IP = :deviceIp ");
			params.put("deviceIp", deviceIp);
			sql.append(" ORDER BY T.CREATE_TIME DESC");

			List<Map<String, Object>> list = null;

			queryPager.setSql(sql.toString());
			queryPager.setParaMap(params);
			list = queryPager.queryInfoList();
			return list;
		}
		
	}

	/**
	 * 获取盘点信息列表
	 * 
	 * @param docNo    盘点单号
	 * @param itemSn   物料Sn
	 * @param dataAuth 组织机构
	 * @param type     类型: 1 当日 2：3日 3：7日
	 * @param index    分页指引
	 * @param pageSize 当前页的条数
	 */
	public List<Map<String, Object>> getInventoryInfoList(String docNo, String itemSn, String type, String dataAuth,
			String index, String pageSize, PagingUtils queryPager) {
		Map<String, String> params = new HashMap<String, String>();

		StringBuffer sql = new StringBuffer();
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql.append("SELECT (row_number() over()) AS SER_NUMBER,T.ID,T.ITEM_SN,T.STOCK_QTY,T.INV_QTY,T.INV_STATUS   ");
		} else {
			sql.append("SELECT ROWNUM AS SER_NUMBER,T.ID,T.ITEM_SN,T.STOCK_QTY,T.INV_QTY,T.INV_STATUS   ");
		}
		
		sql.append("FROM T_WMS_INVENTORY_DETAIL T ");
		sql.append("LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ITEM_ID = T1.ID AND T.DATA_AUTH=T1.DATA_AUTH ");
		sql.append("LEFT JOIN T_WMS_INVENTORY_DOC T2 ON T1.DOC_ID = T2.ID AND T.DATA_AUTH=T2.DATA_AUTH ");
		sql.append("WHERE T.DATA_AUTH=:DATA_AUTH ");
		params.put("DATA_AUTH", dataAuth);

		if (StrKit.isNotBlank(docNo)) {
			sql.append(" AND T2.DOC_NO LIKE ");
			sql.append(" '%' || :docNo || '%'");
			params.put("docNo", docNo);
		}

		if (StrKit.isNotBlank(itemSn)) {
			sql.append(" AND T.ITEM_SN LIKE ");
			sql.append(" '%' || :itemSn || '%'");
			params.put("itemSn", itemSn);
		}
		// 1 所有 2 待盘 3已盘
		if ("2".equals(type)) {
			sql.append(" AND T.INV_STATUS='1' ");
		} else if ("3".equals(type)) {
			sql.append(" AND T.INV_STATUS IN ('2','3') ");
		}

		sql.append(" ORDER BY SER_NUMBER,T.CREATE_TIME");

		List<Map<String, Object>> list = null;

		queryPager.setSql(sql.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 获取标签模板列表
	 * 
	 * @param dataAuth 组织机构
	 * @return
	 */
	public List<Map<String, Object>> getLabelTemplateList(String dataAuth) {
		StringBuffer sql = new StringBuffer();
		sql.append("SELECT T.ID,T.LABEL_NAME,T.SAMPLE_MAP,T2.VALUE LABEL_SORT_VAL FROM T_CO_LABEL_TEMPLATE T  "
				+ "LEFT JOIN SY_DICT_VAL T2 ON T.LABEL_SORT=T2.CODE AND  T2.DICT_CODE ='LABEL_SORT'" + " WHERE 1=1  ");
		sql.append(" AND LABEL_TYPE IN ('0','2') ");// 0 clodop标签 2 wisprint标签
		sql.append(" AND T.DATA_AUTH=?  ");
		sql.append(" ORDER BY T.LABEL_SORT, T.LABEL_NAME");
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql.toString(), new Object[] { dataAuth });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 根据DICT_CODE获取数据字典的信息
	 *
	 * @param dictCode
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<Map<String, Object>> getDict(String dictCode) {
		List<Map<String, Object>> list = null;
		String sql = "SELECT T.CODE,T.VALUE FROM SY_DICT_VAL T WHERE T.DICT_CODE=? ";
		try {
			list = daoSupport.queryForMapList(sql.toString(), new Object[] { dictCode });
		} catch (Exception e) {
			list = new ArrayList<Map<String, Object>>();
//			e.printStackTrace();
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 查询参数配置中单据明细仓库与作业仓库是否一致性的管控
	 *
	 * @param dictCode
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<Map<String, Object>> checkControlWhCode(String dataAuth) {
		List<Map<String, Object>> list = null;
		String sql = "SELECT T.VR_VALUE FROM T_SYS_PARAMETER_INI T WHERE T.VR_CLASS='WMS009'  and t.DATA_AUTH=? ";
		try {
			list = daoSupport.queryForMapList(sql.toString(), new Object[] {dataAuth});
		} catch (Exception e) {
			list = new ArrayList<Map<String, Object>>();
//			e.printStackTrace();
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 盘点列表
	 * 
	 * @param docNo    单据号
	 * @param dataAuth 组织机构
	 * @param index    分页指引
	 * @param pageSize 当前页的条数
	 */
	public List<Map<String, Object>> getInventoryList(String docNo, String dataAuth, String index, String pageSize,
			PagingUtils queryPager) {

		Map<String, String> params = new HashMap<String, String>();

		StringBuffer sql = new StringBuffer();
		sql.append("SELECT T.DOC_NO,T.DOC_TYPE,T.INV_DOC_STATUS,TO_CHAR(T.INV_DATE,'YYYY-MM-DD')INV_DATE,T2.NAME ");
		sql.append(",INV_WAY,INV_MODE ");
		sql.append("FROM T_WMS_INVENTORY_DOC T ");
		sql.append("LEFT JOIN SY_USER T2 ON T.CREATE_USER=T2.ID ");
		sql.append("WHERE 1=1 ");
		if (StrKit.isNotBlank(docNo)) {
			sql.append(" AND T.DOC_NO LIKE ");
			sql.append("'%'");
			sql.append("|| :docNo");
			sql.append("|| '%'");
			params.put("docNo", docNo);
		}
		// INV_DOC_STATUS 开立1 盘点中2 盘点完成3 按盘点时间升序
		sql.append(" AND T.DATA_AUTH=:DATA_AUTH ");
		params.put("DATA_AUTH", dataAuth);
		sql.append(" AND T.INV_DOC_STATUS IN('1','2','3') ORDER BY T.INV_DATE asc");
		List<Map<String, Object>> list = null;

		queryPager.setSql(sql.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 获取盘点单详情下面的待盘点物料信息
	 * 
	 * @param docNo    单据号
	 * @param wmsArea  仓库
	 * @param dataAuth 组织机构
	 * @return
	 */
	public List<Map<String, Object>> getInventoryDetailInfoList(String docNo, String wmsArea, String dataAuth,
			PagingUtils queryPager) {
		List<Map<String, Object>> list = null;
		StringBuffer sql = new StringBuffer();
		Map<String, String> params = new HashMap<String, String>();

		sql.append(
				"SELECT T3.ITEM_NAME ,T3.ITEM_SPEC,T.ITEM_SN,T.STOCK_QTY,T.INV_STATUS,T3.ITEM_CODE ,T4.AREA_NAME AS WH_CODE  ");
		sql.append(" ,T5.AREA_NAME AS DISTRICT_CODE,T6.AREA_NAME AS STORAGE_CODE ");
		sql.append("FROM T_WMS_INVENTORY_DETAIL T ");
		sql.append("LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ITEM_ID=T1.ID AND T.DATA_AUTH=T1.DATA_AUTH ");
		sql.append("LEFT JOIN T_WMS_INVENTORY_DOC T2 ON T2.ID=T1.DOC_ID AND T.DATA_AUTH=T2.DATA_AUTH ");
		sql.append("LEFT JOIN T_CO_ITEM T3 ON T3.ID=T.ITEM_CODE_ID AND T.DATA_AUTH=T3.DATA_AUTH ");
		sql.append("LEFT JOIN T_WMS_AREA T4 ON T4.ID=T.WH_ID AND T.DATA_AUTH=T4.DATA_AUTH ");
		sql.append("LEFT JOIN T_WMS_AREA T5 ON T5.ID=T.DISTRICT_ID AND T.DATA_AUTH=T5.DATA_AUTH ");
		sql.append("LEFT JOIN T_WMS_AREA T6 ON T6.ID=T.STORAGE_ID AND T.DATA_AUTH=T6.DATA_AUTH ");
		sql.append("WHERE T2.DOC_NO=:DOC_NO AND T.INV_STATUS ='1' AND T.DATA_AUTH=:DATA_AUTH ");// 待盘点的物料
		params.put("DATA_AUTH", dataAuth);
		params.put("DOC_NO", docNo);
		if (!StrKit.isBlank(wmsArea)) {
			sql.append(" AND T4.AREA_SN = :WH_CODE");
			params.put("WH_CODE", wmsArea);
		}
		queryPager.setSql(sql.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 统计盘点单的SN的个数
	 *
	 * @param docNo
	 * @param dataAuth
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<Map<String, Object>> getDetailInfoCount(String docNo, String wmsArea, String dataAuth) {
		int result = 0;
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		StringBuffer sql = new StringBuffer();
		Map<String, String> params = new HashMap<String, String>();
		String dbType = daoSupport.getDbType().getName();
		if (dbType.equals("pg")) {
			sql.append("SELECT COUNT(1) COUNT,COALESCE(SUM(CASE WHEN INV_STATUS <> '1' THEN 1 ELSE 0 END),0) DO_COUNT  ");
		} else {
			sql.append("SELECT COUNT(1) COUNT,coalesce(SUM(CASE WHEN INV_STATUS <> 1 THEN 1 ELSE 0 END),0) DO_COUNT  ");
		}
		sql.append(" FROM T_WMS_INVENTORY_DETAIL T ");
		sql.append(" LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ITEM_ID=T1.ID AND T.DATA_AUTH=T1.DATA_AUTH ");
		sql.append(" LEFT JOIN T_WMS_INVENTORY_DOC T2 ON T2.ID=T1.DOC_ID AND T.DATA_AUTH=T2.DATA_AUTH ");
		sql.append("WHERE T2.DOC_NO=:DOC_NO AND T.DATA_AUTH=:DATA_AUTH ");// 待盘点的物料

		params.put("DOC_NO", docNo);
		params.put("DATA_AUTH", dataAuth);
		if (StrKit.isNotBlank(sql)) {
			list = daoSupport.queryForMapList(sql.toString(), params);
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 获取单据类型
	 *
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<Map<String, Object>> getDocTypeList(String dataAuth) {
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		StringBuffer sql = new StringBuffer();
		Map<String, String> params = new HashMap<String, String>();
		sql.append("SELECT T.TYPE_SN,T.TYPE_NAME FROM T_WMS_DOC_TYPE T "
				+ "WHERE T.DATA_AUTH=:DATA_AUTH AND IS_PDA_DISPLAY = 'Y' ORDER BY T.CREATE_TIME");
		params.put("DATA_AUTH", dataAuth);

		if (StrKit.isNotBlank(sql.toString())) {
			list = daoSupport.queryForMapList(sql.toString(), params);
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 获取单据查询ITEM的明细信息
	 *
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<Map<String, Object>> getDocSearchItemInfoList(String dataAuth, String docNo, String itemCode,
			String docType,String itemId, Map<String, String> headTitle) {
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		Logger logging = LoggerFactory.getLogger(This.class);


		Map<String, String> params = new HashMap<String, String>();

		String sql = this.queryItemSql(docType, params, headTitle, dataAuth, docNo, itemCode,itemId);
		logging.info("sql:", sql);
		if (StrKit.isNotBlank(sql)) {
			list = daoSupport.queryForMapList(sql.toString(), params);
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**

	 * 获取单据查询ITEM的明细信息sql语句

	 * 

	 * @param docType

	 * @param params

	 * @param headTitle

	 * @param dataAuth

	 * @param docNo

	 * @param itemCode

	 * @return

	 */

	private String queryItemSql(String docType, Map<String, String> params, Map<String, String> headTitle,

			String dataAuth, String docNo, String itemCode,String itemId) {

		StringBuffer sql = new StringBuffer();
		String dbType=daoSupport.getDbType().getName();
		
		switch (docType) {

		// 入库

		case "DJ02":// 采购入库单

		case "DJ05":// 完工入库单

		case "DJ03":// 生产退料

		case "DJ04":// 成品客退单

		case "DJ06":// 其他入库
		/**
		  *  新增完工不良入库类型数据
		 */
		case "DJ07":// 完工不良入库

			if (dbType.equals("pg")) {
				sql.append("SELECT T.ID,(row_number() over()) as NUM,  ");
			} else {
				sql.append("SELECT T.ID,ROWNUM NUM,  ");
			}
			sql.append(" COALESCE(T3.ITEM_CODE,T7.ITEM_CODE) AS ITEM_CODE,T.ITEM_SEQ,T2.AREA_NAME,T.PLAN_QTY,T.RECEIVE_QTY ,T.RECEIVE_QTY REAL_QTY  ");
			sql.append(" ,COALESCE(T3.ITEM_NAME,T7.ITEM_NAME) AS ITEM_NAME,COALESCE(T3.ITEM_SPEC,T7.ITEM_SPEC) AS ITEM_SPEC,T.STATUS ITEM_STATUS, T4.VALUE ITEM_STATUS_VALUE  ");

			sql.append(" FROM T_WMS_RECEIVE_ITEM T  ");

			sql.append(" LEFT JOIN T_WMS_AREA T2 ON T.WH_ID=T2.ID ");

			sql.append(" LEFT JOIN SY_DICT_VAL T4 ON T4.DICT_CODE='DOC_STATUS' AND T4.CODE =T.STATUS  ");

			sql.append(" LEFT JOIN T_CO_ITEM T3 ON T3.ID=T.ITEM_CODE_ID  ");

			sql.append(" LEFT JOIN T_WMS_RECEIVE_DOC T5 ON T.RECEIVE_DOC_ID=T5.ID  ");
			sql.append(" LEFT JOIN T_CO_BOM T6 ON T6.ID = T.MODEL_CODE_ID   ");
			sql.append(" LEFT JOIN T_CO_ITEM T7 ON T7.ID = T6.ITEM_CODE_ID   ");
			sql.append(" WHERE 1=1 ");

			if (StrKit.isNotBlank(itemCode)) {

				sql.append(" AND (T3.ITEM_CODE LIKE ");
				sql.append("'%'");
				sql.append("|| :itemCode");

				sql.append("|| '%'");
				
				sql.append("  OR T7.ITEM_CODE LIKE ");
				sql.append("'%'");

				sql.append("|| :itemCode");

				sql.append("|| '%')");

				params.put("itemCode", itemCode);

			}

			if (StrKit.isNotBlank(itemId)) {

				sql.append(" AND T.ID = :itemId ");

				params.put("itemId", itemId);

			}

			sql.append(" AND T.DATA_AUTH=:DATA_AUTH AND T5.DOC_NO=:DOC_NO ");

			sql.append(" ORDER BY T.STATUS");

			params.put("DATA_AUTH", dataAuth);

			params.put("DOC_NO", docNo);

			headTitle.put("ID", "ID");

			headTitle.put("NUM", "序号");

			headTitle.put("ITEM_CODE", "物料料号");

			headTitle.put("ITEM_SEQ", "项次");

			headTitle.put("AREA_NAME", "仓库");

			headTitle.put("PLAN_QTY", "计划数量");

			headTitle.put("RECEIVE_QTY", "实际数量");

			headTitle.put("ITEM_NAME", "物料名称");

			headTitle.put("ITEM_SPEC", "物料规格");



			break;

		// 出库

		case "DJ11":// 生产领料

		case "DJ12":// 销售发货

		case "DJ14":// 其他出库

		case "DJ13":// 采购退料单

		case "DJ10":// 返工出库

		case "DJ101":// 委外领料单

		case "DJ102":// 委外补料单

		case "DJ104":// 委外超耗单

		case "DJ105":// 生产补料
			if (dbType.equals("pg")) {
				sql.append("SELECT T.ID,(row_number() over()) as SEQ,  ");
			} else {

				sql.append("SELECT T.ID,ROWNUM SEQ,");
			}
			sql.append(" COALESCE(T3.ITEM_CODE,T7.ITEM_CODE) AS ITEM_CODE,T.ITEM_SEQ,T2.AREA_NAME,T.PLAN_QTY,T.OUT_QTY,T.OUT_QTY REAL_QTY,\r\n" + 
					"COALESCE(T3.ITEM_NAME,T7.ITEM_NAME) AS ITEM_NAME,COALESCE(T3.ITEM_SPEC,T7.ITEM_SPEC) AS ITEM_SPEC, ");
			sql.append(" T.STATUS ITEM_STATUS, T4.VALUE ITEM_STATUS_VALUE ");
			sql.append(" FROM T_WMS_OUTSTOCK_ITEM T  ");
			sql.append(" LEFT JOIN T_WMS_AREA T2 ON T.WH_ID=T2.ID  ");

			sql.append(" LEFT JOIN SY_DICT_VAL T4 ON T4.DICT_CODE='DOC_STATUS' AND T4.CODE =T.STATUS ");

			sql.append(" LEFT JOIN T_CO_ITEM T3 ON T3.ID=T.ITEM_CODE_ID  ");
			sql.append(" LEFT JOIN T_WMS_OUTSTOCK_DOC T5 ON T.OUTSTOCK_DOC_ID =T5.ID  ");
			sql.append(" LEFT JOIN T_CO_BOM T6 ON T6.ID = T.MODEL_CODE_ID ");
			sql.append(" LEFT JOIN T_CO_ITEM T7 ON T7.ID = T6.ITEM_CODE_ID  ");
			sql.append(" WHERE 1=1 ");

			if (StrKit.isNotBlank(itemCode)) {

				sql.append(" AND (T3.ITEM_CODE LIKE ");
				sql.append("'%'");
				sql.append("|| :itemCode");

				sql.append("|| '%'");
				
				sql.append("  OR T7.ITEM_CODE LIKE ");
				sql.append("'%'");

				sql.append("|| :itemCode");

				sql.append("|| '%')");

				params.put("itemCode", itemCode);

			}

			if (StrKit.isNotBlank(itemId)) {

				sql.append(" AND T.ID = :itemId ");

				params.put("itemId", itemId);

			}

			sql.append(" AND T.DATA_AUTH=:DATA_AUTH AND T5.DOC_NO=:DOC_NO ");

			sql.append(" ORDER BY T.STATUS");

			params.put("DATA_AUTH", dataAuth);

			params.put("DOC_NO", docNo);

			headTitle.put("ID", "ID");

			headTitle.put("SEQ", "序号");

			headTitle.put("ITEM_CODE", "物料料号");

			headTitle.put("ITEM_SEQ", "项次");

			headTitle.put("AREA_NAME", "仓库");

			headTitle.put("PLAN_QTY", "计划数量");

			headTitle.put("OUT_QTY", "实际数量");

			headTitle.put("ITEM_NAME", "物料名称");

			headTitle.put("ITEM_SPEC", "物料规格");

			break;

		case "DJ15":// 调拨单

		case "DJ106":

		case "DJ107":

			if ("oracle".equals(dbType) || "dm".equals(dbType)) {
				sql.append("SELECT T.ID,ROWNUM SEQ, ");

			} else {
				sql.append("SELECT T.ID,(row_number() over()) as SEQ, ");

			}
			sql.append(" T4.ITEM_CODE,T.ITEM_SEQ,T3.AREA_NAME OUT_AREA_NAME,\r\n" + 
					"T2.AREA_NAME IN_AREA_NAME,T.PLAN_QTY,T.RECEIVE_QTY ,T.RECEIVE_QTY REAL_QTY  ,\r\n" + 
					"T4.ITEM_NAME,T4.ITEM_SPEC,\r\n" + 
					"T.STATUS ITEM_STATUS, T5.VALUE ITEM_STATUS_VALUE \r\n" + 
					"FROM T_WMS_ALLOT_ITEM T \r\n" + 
					"LEFT JOIN T_WMS_AREA T2 ON T.IN_WH_ID=T2.ID AND T.DATA_AUTH=T2.DATA_AUTH \r\n" + 
					"LEFT JOIN T_WMS_AREA T3 ON T.OUT_WH_ID=T3.ID AND T.DATA_AUTH=T3.DATA_AUTH \r\n" + 
					"LEFT JOIN T_CO_ITEM T4 ON T4.ID=T.ITEM_CODE_ID   \r\n" + 
					"LEFT JOIN SY_DICT_VAL T5 ON T5.DICT_CODE='DOC_STATUS' AND T5.CODE =T.STATUS  \r\n" + 
					"LEFT JOIN T_WMS_ALLOT_DOC T6 ON T6.ID=T.DOC_ID  ");
			sql.append(" WHERE 1=1 ");

			if (StrKit.isNotBlank(itemCode)) {

				sql.append(" AND T4.ITEM_CODE LIKE ");

				sql.append("'%'");

				sql.append("|| :itemCode");

				sql.append("|| '%'");

				params.put("itemCode", itemCode);

			}

			if (StrKit.isNotBlank(itemId)) {

				sql.append(" AND T.ID = :itemId ");

				params.put("itemId", itemId);

			}

			sql.append(" AND T.DATA_AUTH=:DATA_AUTH AND T6.DOC_NO=:DOC_NO ");

			sql.append(" ORDER BY T.STATUS");

			params.put("DATA_AUTH", dataAuth);

			params.put("DOC_NO", docNo);

			headTitle.put("ID", "ID");

			headTitle.put("SEQ", "序号");

			headTitle.put("ITEM_CODE", "物料料号");

			headTitle.put("ITEM_SEQ", "项次");

			headTitle.put("OUT_AREA_NAME", "调出仓库");

			headTitle.put("IN_AREA_NAME", "调入仓库");

			headTitle.put("PLAN_QTY", "计划数量");

			headTitle.put("RECEIVE_QTY", "实际数量");

			headTitle.put("ITEM_NAME", "物料名称");

			headTitle.put("ITEM_SPEC", "物料规格");

			break;

		case "DJ18":// 报废单
			if (dbType.equals("pg")) {
				sql.append("SELECT T.ID,(row_number() over()) as SEQ, ");
			} else {

				sql.append("SELECT T.ID,ROWNUM SEQ, ");
			}

			sql.append("T4.ITEM_CODE,T.ITEM_SN,T3.AREA_NAME,T.SCRAP_QTY ,");

			sql.append(" T.SCRAP_QTY REAL_QTY ,T4.ITEM_NAME,T4.ITEM_SPEC    FROM T_WMS_SCRAP_DETAIL T ");

			sql.append(" LEFT JOIN T_WMS_SCRAP_DOC T2 ON T.DOC_ID=T2.ID");

			sql.append(" LEFT JOIN T_WMS_AREA T3 ON T.WH_ID=T3.ID AND T.DATA_AUTH=T3.DATA_AUTH");

			sql.append(" LEFT JOIN T_CO_ITEM T4 ON T4.ID=T.ITEM_CODE_ID ");

			sql.append(" WHERE 1=1 ");

			if (StrKit.isNotBlank(itemCode)) {

				sql.append(" AND T4.ITEM_CODE LIKE ");

				sql.append("'%'");

				sql.append("|| :itemCode");

				sql.append("|| '%'");

				params.put("itemCode", itemCode);

			}

			if (StrKit.isNotBlank(itemId)) {

				sql.append(" AND T.ID = :itemId ");

				params.put("itemId", itemId);

			}
			sql.append(" AND T.DATA_AUTH=:DATA_AUTH AND T2.DOC_NO=:DOC_NO ");
			params.put("DATA_AUTH", dataAuth);
			params.put("DOC_NO", docNo);
			headTitle.put("ID", "ID");
			headTitle.put("SEQ", "序号");
			headTitle.put("ITEM_CODE", "物料料号");
			headTitle.put("ITEM_SN", "物料SN");
			headTitle.put("AREA_NAME", "仓库");
			headTitle.put("SCRAP_QTY", "报废数量");
			headTitle.put("ITEM_NAME", "物料名称");
			headTitle.put("ITEM_SPEC", "物料规格");
			break;

		case "DJ100":// 批号调整单
			sql.append("SELECT T.ID,T.ITEM_SEQ,T2.ITEM_CODE,T.OLD_LOT_NO,T.NEW_LOT_NO\r\n"
					+ "  FROM T_WMS_LOT_CHAN GE_ITEM T\r\n" + "  LEFT JOIN T_CO_ITEM T2\r\n"
					+ "    ON T.ITEM_CODE_ID = T2.ID\r\n");
			sql.append(" WHERE 1=1 ");
			sql.append(" AND T.DATA_AUTH=:DATA_AUTH AND T.DOC_NO = :DOC_NO ");
			params.put("DATA_AUTH", dataAuth);
			params.put("DOC_NO", docNo);
			headTitle.put("ID", "ID");
			headTitle.put("ITEM_SEQ", "序号");
			headTitle.put("ITEM_CODE", "物料料号");
			headTitle.put("OLD_LOT_NO", "原批次号");
			headTitle.put("NEW_LOT_NO", "新批次号");
			break;

		default:
			break;
		}
		return sql.toString();
	}

	/**
	 * 获取单据的DETAIL信息
	 * 
	 * @param docType  单据类型
	 * @param itemSn   物料SN
	 * @param itemId   单据ITEM ID
	 * @param index    分页指引
	 * @param pageSize 当前页的条数
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<Map<String, Object>> getDocSearchMatDetailList(String itemSn, String itemId, String docType,
			String index, String pageSize, PagingUtils queryPager) {
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		StringBuffer sql = new StringBuffer();
		Map<String, String> params = new HashMap<String, String>();
		if (StrKit.isNotBlank(docType)) {
			switch (docType) {
			// 入库
			case "DJ02":// 采购入库单
			case "DJ05":// 完工入库单
			case "DJ03":// 生产退料
			case "DJ04":// 成品客退单
			case "DJ06":// 其他入库
			case "DJ07":// 完工不良入库单
				sql.append(
						"SELECT T.ITEM_SN,T5.ITEM_CODE,TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd hh24:mi:ss') CREATE_TIME,T.CREATE_USER,T2.NAME,T3.AREA_NAME,T.ITEM_QTY    ");
				sql.append(" FROM T_WMS_RECEIVE_DETAIL T ");
				sql.append(" LEFT JOIN SY_USER T2 ON T.CREATE_USER=T2.ID ");
				sql.append(" LEFT JOIN T_WMS_AREA T3 ON T3.ID=T.WH_ID AND T.DATA_AUTH=T3.DATA_AUTH  ");
				sql.append(" LEFT JOIN T_WMS_RECEIVE_ITEM T4 ON T4.ID=T.ITEM_ID  ");
				sql.append(" LEFT JOIN T_CO_ITEM T5 ON T5.ID=T.ITEM_CODE_ID  ");
				sql.append(" WHERE 1=1 ");
				if (StrKit.isNotBlank(itemSn)) {
					sql.append(" AND T.ITEM_SN LIKE ");
					sql.append("'%'");
					sql.append("|| :itemSn");
					sql.append("|| '%'");
					params.put("itemSn", itemSn);
				}
				sql.append(" AND T.ITEM_ID=:ITEM_ID  ");
				params.put("ITEM_ID", itemId);
				break;
			// 出库
			case "DJ11":// 生产领料
			case "DJ12":// 销售发货
			case "DJ14":// 其他出库
			case "DJ13":// 采购退料单
			case "DJ10":// 返工出库
				sql.append(
						"SELECT T.ITEM_SN,T5.ITEM_CODE,TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd hh24:mi:ss') CREATE_TIME,T.CREATE_USER,T2.NAME,T3.AREA_NAME,T.ITEM_QTY  ");
				sql.append(" FROM T_WMS_OUTSTOCK_DETAIL T ");
				sql.append(" LEFT JOIN SY_USER T2 ON T.CREATE_USER=T2.ID ");
				sql.append(" LEFT JOIN T_WMS_AREA T3 ON T3.ID=T.WH_ID AND T.DATA_AUTH=T3.DATA_AUTH  ");
				sql.append(" LEFT JOIN T_WMS_OUTSTOCK_ITEM T4 ON T4.ID=T.ITEM_ID  ");
				sql.append(" LEFT JOIN T_CO_ITEM T5 ON T5.ID=T.ITEM_CODE_ID  ");
				sql.append(" WHERE 1=1 ");
				if (StrKit.isNotBlank(itemSn)) {
					sql.append(" AND T.ITEM_SN LIKE ");
					sql.append("'%'");
					sql.append("|| :itemSn");
					sql.append("|| '%'");
					params.put("itemSn", itemSn);
				}
				sql.append(" AND T.ITEM_ID=:ITEM_ID  ");
				params.put("ITEM_ID", itemId);
				break;
			case "DJ15":// 调拨单
				sql.append(
						"SELECT T.ITEM_SN,T.ITEM_CODE,TO_CHAR(T.CREATE_TIME,'yyyy-MM-dd hh24:mi:ss') CREATE_TIME,T.CREATE_USER,T2.NAME,T3.AREA_NAME,T.ITEM_QTY  ");
				sql.append(" FROM T_WMS_ALLOT_DETAIL T ");
				sql.append(" LEFT JOIN SY_USER T2 ON T.CREATE_USER=T2.ID ");
				sql.append(" LEFT JOIN T_WMS_AREA T3 ON T3.ID=T.WH_ID AND T.DATA_AUTH=T3.DATA_AUTH  ");
				sql.append(" LEFT JOIN T_WMS_ALLOT_ITEM T4 ON T4.ID=T.ITEM_ID  ");
				sql.append(" LEFT JOIN T_CO_ITEM T5 ON T5.ID=T.ITEM_CODE_ID  ");
				sql.append(" WHERE 1=1 ");
				if (StrKit.isNotBlank(itemSn)) {
					sql.append(" AND T.ITEM_SN LIKE ");
					sql.append("'%'");
					sql.append("|| :itemSn");
					sql.append("|| '%'");
					params.put("itemSn", itemSn);
				}
				sql.append(" AND T.ITEM_ID=:ITEM_ID  ");
				params.put("ITEM_ID", itemId);
				break;
			case "DJ18":// 报废单
				break;
			default:
				break;
			}
		}

		queryPager.setSql(sql.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 保存盘点物料SN信息
	 *
	 * @param itemSn   物料SN
	 * @param docNo    单据号
	 * @param existsSn 是否存在
	 * @param dataAuth
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public Object[] saveInventorySN(String dataAuth, String docNo, String itemSn, String existsSn, double itemNum,
			String loginName, String areaCode, String storageSn, String custRequestIp, String languageType) {
		// 存储过程
		String proc = "P_W_INVENTORY_SAVE_ACT";
		// 入参集合
		Map<Integer, Object> inMap = new HashMap<Integer, Object>();
		inMap.put(1, dataAuth);
		inMap.put(2, docNo);
		inMap.put(3, itemSn);
		inMap.put(4, existsSn);
		if(ServiceFacade.getDaoSupport().getDbType().getName().equals("pg")) {
			inMap.put(5, String.valueOf(itemNum));
		}else {
			inMap.put(5, itemNum+"");
		}
		inMap.put(6, loginName);
		inMap.put(7, areaCode);
		inMap.put(8, storageSn);
		inMap.put(9, "WMSPD0001");
		inMap.put(10, custRequestIp);
		inMap.put(11, languageType);
		// 出参集合
		Map<Integer, Integer> outMap = new HashMap<Integer, Integer>();
		outMap.put(12, Types.VARCHAR);
		outMap.put(13, Types.VARCHAR);
		outMap.put(14, Types.VARCHAR);
		Object[] result = daoSupport.executeProcedure(proc, inMap, outMap);
		return result;
	}

	/**
	 * 获取盘点单下的容器的物料信息
	 * 
	 * @param itemSn   容器SN
	 * @param docNo    单据号
	 * @param dataAuth 组织机构
	 * @param wmsArea  仓库
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<Map<String, Object>> getContainerInvMatInfoList(String itemSn, String docNo, String dataAuth,
			String wmsArea) {
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		StringBuffer sql = new StringBuffer();
		Map<String, String> params = new HashMap<String, String>();

		sql.append("SELECT T.ITEM_SN,T3.ITEM_CODE,T.STOCK_QTY,T.INV_STATUS,T.INV_QTY,T4.AREA_NAME AS WH_CODE,  ");
		sql.append(" T5.AREA_NAME AS DISTRICT_CODE,T6.AREA_NAME AS STORAGE_CODE,T2.INV_MODE ");
		sql.append(" FROM T_WMS_INVENTORY_DETAIL T ");
		sql.append("LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ITEM_ID=T1.ID AND T.DATA_AUTH=T1.DATA_AUTH ");
		sql.append("LEFT JOIN T_WMS_INVENTORY_DOC T2 ON T2.ID=T1.DOC_ID AND T.DATA_AUTH=T2.DATA_AUTH ");
		sql.append("LEFT JOIN T_CO_ITEM T3 ON T3.ID=T.ITEM_CODE_ID AND T.DATA_AUTH=T3.DATA_AUTH ");
		sql.append("LEFT JOIN T_WMS_AREA T4 ON T4.ID=T.WH_ID AND T.DATA_AUTH=T4.DATA_AUTH ");
		sql.append("LEFT JOIN T_WMS_AREA T5 ON T5.ID=T.DISTRICT_ID AND T.DATA_AUTH=T5.DATA_AUTH ");
		sql.append("LEFT JOIN T_WMS_AREA T6 ON T6.ID=T.STORAGE_ID AND T.DATA_AUTH=T6.DATA_AUTH ");
		sql.append(" WHERE ");
		sql.append(" (PACK_FIRST=:ITEM_SN OR PACK_SECOND=:ITEM_SN OR PACK_THIRD=:ITEM_SN OR PACK_FORTH=:ITEM_SN) ");
		sql.append(" AND T2.DOC_NO=:DOC_NO AND T.INV_STATUS IN('1','2') AND T.DATA_AUTH=:DATA_AUTH ");// 待盘点的物料
		params.put("DATA_AUTH", dataAuth);
		params.put("DOC_NO", docNo);
		params.put("ITEM_SN", itemSn);
		if (!StrKit.isBlank(wmsArea)) {
			sql.append(" AND T4.AREA_SN = :WH_CODE");
			params.put("WH_CODE", wmsArea);
		}
		if (StrKit.isNotBlank(sql.toString())) {
			list = daoSupport.queryForMapList(sql.toString(), params);
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 统计盘点单容器的SN的个数
	 * 
	 * @param docNo    盘点单号
	 * @param itemSN   容器SN
	 * @param dataAuth 组织机构
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public int getContainerInvMatInfoCount(String docNo, String itemSN, String dataAuth) {
		int result = 0;
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		StringBuffer sql = new StringBuffer();
		Map<String, String> params = new HashMap<String, String>();

		sql.append("SELECT COUNT(1) COUNT FROM T_WMS_INVENTORY_DETAIL T ");
		sql.append("LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ITEM_ID=T1.ID AND T.DATA_AUTH=T1.DATA_AUTH ");
		sql.append("LEFT JOIN T_WMS_INVENTORY_DOC T2 ON T2.ID=T1.DOC_ID AND T.DATA_AUTH=T2.DATA_AUTH ");
		sql.append("WHERE T2.DOC_NO=:DOC_NO AND T.DATA_AUTH=:DATA_AUTH ");
		sql.append(" AND (PACK_FIRST=:ITEM_SN OR PACK_SECOND=:ITEM_SN OR PACK_THIRD=:ITEM_SN OR PACK_FORTH=:ITEM_SN)");
		params.put("DATA_AUTH", dataAuth);
		params.put("DOC_NO", docNo);
		params.put("ITEM_SN", itemSN);
		if (StrKit.isNotBlank(sql.toString())) {
			list = daoSupport.queryForMapList(sql.toString(), params);
			if (list.size() > 0) {
				result = Integer.parseInt(list.get(0).get("COUNT").toString());
			}
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return result;
	}

	/**
	 * 盘点作业个体盘点输入SN，校验是否存在
	 * 
	 * @param itemSn
	 * @param docNo
	 * @param dataAuth
	 * @param loginName
	 * @param wmsArea
	 * @param languageType
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public Object[] checkInventorySN(String itemSn, String docNo, String dataAuth, String loginName, String wmsArea,
			String languageType) {
		// 存储过程
		String proc = "P_W_INVENTORY_CHECK_SN_ACT";
		// 入参集合
		Map<Integer, Object> inMap = new HashMap<Integer, Object>();
		inMap.put(1, dataAuth);
		inMap.put(2, docNo);
		inMap.put(3, itemSn);
		inMap.put(4, loginName);
		inMap.put(5, "");
		inMap.put(6, wmsArea);
		inMap.put(7, languageType);
		// 出参集合
		Map<Integer, Integer> outMap = new HashMap<Integer, Integer>();
		outMap.put(8, Types.VARCHAR);
		outMap.put(9, Types.VARCHAR);
		outMap.put(10, Types.VARCHAR);
		outMap.put(11, Types.VARCHAR);
		Object[] result = daoSupport.executeProcedure(proc, inMap, outMap);
		return result;
	}

	/**
	 * 获取品质作业列表
	 * 
	 * @param docNo    单据号
	 * @param dataAuth 组织机构
	 * @param index    分页指引
	 * @param pageSize 当前页的条数
	 */
	public List<Map<String, Object>> getQualityList(String docNo, String dataAuth, PagingUtils queryPager) {

		Map<String, String> params = new HashMap<String, String>();

		StringBuffer sql = new StringBuffer();
		sql.append(
				"SELECT T.ID,T.ERROR_QTY,T.REAL_QTY,T.PLAN_QTY,T.CONNECT_DOC,T.DOC_NO,T10.ITEM_CODE,T.STATUS,T2.VALUE AS STATUS_NAME,TO_CHAR(T.CREATE_TIME,'yyyy-mm-dd') AS CREATE_TIME, ");
		sql.append(
				"T.TEST_RESULT AS CHECK_RESULT,T3.VALUE AS CHECK_RESULT_NAME,T4.NAME,T5.CUSTOMER,T6.SUPPLIER_NAME,T.TEST_STEP AS TEST_STEP_CODE,T7.VALUE AS TEST_STEP_NAME, ");
		sql.append(
				"T1.JUDGE_MODE,T8.VALUE AS JUDGE_MODE_NAME,T1.MRB_GEN_TYPE,T9.VALUE AS MRB_GEN_TYPE_NAME,T1.IS_AUTO_AUDIT ");
		sql.append("FROM T_QM_INSPECT_INFO T  ");
		sql.append("LEFT JOIN T_QM_SAMPLE_CONFIG T1 ON T.CONFIG_ID = T1.ID ");
		sql.append("LEFT JOIN SY_DICT_VAL T2 ON T2.DICT_CODE='QM_DOC_STATUS' AND T.STATUS = T2.CODE ");
		sql.append("LEFT JOIN SY_DICT_VAL T3 ON T3.DICT_CODE='TEST_RESULT' AND T.TEST_RESULT = T3.CODE ");
		sql.append("LEFT JOIN SY_USER T4 ON T4.ID=T.CREATE_USER ");
		sql.append("LEFT JOIN T_CO_CUSTOMER T5 ON T.CUST_ID = T5.ID AND T5.DATA_AUTH=T.DATA_AUTH ");
		sql.append("LEFT JOIN T_CO_SUPPLIER T6 ON T.SUPPLIER_ID = T6.ID  AND T6.DATA_AUTH=T.DATA_AUTH ");
		sql.append("LEFT JOIN  SY_DICT_VAL T7 ON T7.DICT_CODE='TEST_STEP' AND T.TEST_STEP=T7.CODE ");
		sql.append("LEFT JOIN SY_DICT_VAL T8 ON T8.DICT_CODE='JUDGE_MODE' AND T1.JUDGE_MODE = T8.CODE ");
		sql.append("LEFT JOIN SY_DICT_VAL T9 ON T9.DICT_CODE='DOC_GEN_TYPE' AND T1.MRB_GEN_TYPE = T9.CODE ");
		sql.append("LEFT JOIN T_CO_ITEM T10 ON T10.ID=T.ITEM_CODE_ID ");
		sql.append("WHERE T.DATA_AUTH=:DATA_AUTH ");
		params.put("DATA_AUTH", dataAuth);
		if (StrKit.isNotBlank(docNo)) {
			sql.append(" AND T.DOC_NO LIKE ");
			sql.append(" '%' || :docNo || '%'");
			params.put("docNo", docNo);
		}

		sql.append(" ORDER BY T.CREATE_TIME DESC ");

		queryPager.setSql(sql.toString());
		queryPager.setParaMap(params);
		List<Map<String, Object>> list = queryPager.queryInfoList();
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 品质作业根据单号查询检验项目
	 *
	 * @param dataAuth
	 * @param docType
	 * @createor lcb
	 * @return
	 */
	public List<Map<String, Object>> getQmCheckInfoList(String dataAuth, String docNo) {
		String dbType=daoSupport.getDbType().getName();
		String	sql = "";
		List<Map<String, Object>> list = null;
		if ("oracle".equals(dbType) || "dm".equals(dbType)) {
			sql = " SELECT ROWNUM, ";
			sql = sql + "T.ID," + 
					"        T.TEST_ITEM_SN," + 
					"        T.TEST_ITEM_TYPE," + 
					"        T1.VALUE AS ITEM_TYPE_NAME," + 
					"        T.TEST_ITEM_NAME," + 
					"        T.TEST_RANGE," + 
					"        T2.VALUE AS RANGE," + 
					"        T.TEST_UNIT," + 
					"        T3.VALUE AS UNIT," + 
					"        T.MAX_VALUE," + 
					"        T.MIN_VALUE," + 
					"        T.TEST_WAY," + 
					"        T4.VALUE AS WAY," + 
					"        COALESCE(T.TEST_CONTENT, '') AS TEST_CONTENT," + 
					"        T.TEST_ORDER," + 
					"        T.TEST_DEVICE," + 
					"        T7.DEVICE_NAME,  "+
					"        T5.PLAN_QTY, NVL((SELECT SUM(TC1.TEST_QTY) FROM T_QM_INSPECT_ITEM_INFO TC1 WHERE TC1.TEST_ITEM_SN = T.TEST_ITEM_SN AND TC1.DATA_AUTH=T.DATA_AUTH AND TC1.DOC_ID=T.DOC_ID),0) REAL_QTY," + 
					"        T6.UPLOADFILE_FLAG " + 
					"   FROM T_QM_INSPECT_MID_ITEM_INFO T" + 
					"   LEFT JOIN SY_DICT_VAL T1 ON T.TEST_ITEM_TYPE = T1.CODE  AND T1.DICT_CODE = 'TEST_ITEM_TYPE' " + 
					"   LEFT JOIN SY_DICT_VAL T2  ON T2.CODE = T.TEST_RANGE  AND T2.DICT_CODE = 'TEST_RANGE' " + 
					"   LEFT JOIN SY_DICT_VAL T3  ON T3.CODE = T.TEST_UNIT AND T3.DICT_CODE = 'TEST_UNIT' " + 
					"   LEFT JOIN SY_DICT_VAL T4  ON T4.CODE = T.TEST_WAY AND T4.DICT_CODE = 'TEST_WAY' " +
					"   LEFT JOIN T_CO_DEVICE T7 ON T.TEST_DEVICE= T7.DEVICE_SN AND T.DATA_AUTH = T7.DATA_AUTH  " +
					"   LEFT JOIN (SELECT *" + 
					"              FROM (SELECT TA1.ERROR_LEVEL," + 
					"                           TA1.PLAN_QTY," + 
					"                           TA1.REAL_QTY," + 
					"                           TA1.DOC_ID," + 
					"                           TA1.DATA_AUTH," + 
					"                           TA1.TEST_ITEM_TYPE," + 
					"                           ROW_NUMBER() OVER(PARTITION BY TEST_ITEM_TYPE ORDER BY PLAN_QTY DESC) RN" + 
					"                      FROM T_QM_INSPECT_SCHEME_INFO TA1" + 
					"                     WHERE TA1.DOC_ID = ? AND TA1.DATA_AUTH = ? ) TA" + 
					"             WHERE TA.RN <= 1) T5  ON T5.DOC_ID = T.DOC_ID  AND T5.TEST_ITEM_TYPE = T.TEST_ITEM_TYPE  AND T5.DATA_AUTH = T.DATA_AUTH" + 
					"   LEFT JOIN T_QM_TEST_ITEM T6  ON T6.TEST_ITEM_SN = T.TEST_ITEM_SN AND T6.DATA_AUTH = T.DATA_AUTH"+
					"   WHERE T.DOC_ID = ?  " + 
					"   AND T.DATA_AUTH = ? ";
		}else {
			sql = " SELECT  row_number() over() as rownum , ";
			sql = sql + "T.ID,\" + \r\n" + 
					"					\"        T.TEST_ITEM_SN,\" + \r\n" + 
					"					\"        T.TEST_ITEM_TYPE,\" + \r\n" + 
					"					\"        T1.VALUE AS ITEM_TYPE_NAME,\" + \r\n" + 
					"					\"        T.TEST_ITEM_NAME,\" + \r\n" + 
					"					\"        T.TEST_RANGE,\" + \r\n" + 
					"					\"        T2.VALUE AS RANGE,\" + \r\n" + 
					"					\"        T.TEST_UNIT,\" + \r\n" + 
					"					\"        T3.VALUE AS UNIT,\" + \r\n" + 
					"					\"        T.MAX_VALUE,\" + \r\n" + 
					"					\"        T.MIN_VALUE,\" + \r\n" + 
					"					\"        T.TEST_WAY,\" + \r\n" + 
					"					\"        T4.VALUE AS WAY,\" + \r\n" + 
					"					\"        COALESCE(T.TEST_CONTENT, '') AS TEST_CONTENT,\" + \r\n" + 
					"					\"        T.TEST_ORDER,\" + \r\n" + 
					"					\"        T.TEST_DEVICE,\" + \r\n" + 
					"					\"        T7.DEVICE_NAME,  \"+\r\n" + 
					"					\"        T5.PLAN_QTY, coalesce((SELECT SUM(TC1.TEST_QTY) FROM T_QM_INSPECT_ITEM_INFO TC1 WHERE TC1.TEST_ITEM_SN = T.TEST_ITEM_SN AND TC1.DATA_AUTH=T.DATA_AUTH AND TC1.DOC_ID=T.DOC_ID),0) REAL_QTY,\" + \r\n" + 
					"					\"        T6.UPLOADFILE_FLAG \" + \r\n" + 
					"					\"   FROM T_QM_INSPECT_MID_ITEM_INFO T\" + \r\n" + 
					"					\"   LEFT JOIN SY_DICT_VAL T1 ON T.TEST_ITEM_TYPE = T1.CODE  AND T1.DICT_CODE = 'TEST_ITEM_TYPE' \" + \r\n" + 
					"					\"   LEFT JOIN SY_DICT_VAL T2  ON T2.CODE = T.TEST_RANGE  AND T2.DICT_CODE = 'TEST_RANGE' \" + \r\n" + 
					"					\"   LEFT JOIN SY_DICT_VAL T3  ON T3.CODE = T.TEST_UNIT AND T3.DICT_CODE = 'TEST_UNIT' \" + \r\n" + 
					"					\"   LEFT JOIN SY_DICT_VAL T4  ON T4.CODE = T.TEST_WAY AND T4.DICT_CODE = 'TEST_WAY' \" +\r\n" + 
					"					\"   LEFT JOIN T_CO_DEVICE T7 ON T.TEST_DEVICE= T7.DEVICE_SN AND T.DATA_AUTH = T7.DATA_AUTH  \" +\r\n" + 
					"					\"   LEFT JOIN (SELECT *\" + \r\n" + 
					"					\"              FROM (SELECT TA1.ERROR_LEVEL,\" + \r\n" + 
					"					\"                           TA1.PLAN_QTY,\" + \r\n" + 
					"					\"                           TA1.REAL_QTY,\" + \r\n" + 
					"					\"                           TA1.DOC_ID,\" + \r\n" + 
					"					\"                           TA1.DATA_AUTH,\" + \r\n" + 
					"					\"                           TA1.TEST_ITEM_TYPE,\" + \r\n" + 
					"					\"                           ROW_NUMBER() OVER(PARTITION BY TEST_ITEM_TYPE ORDER BY PLAN_QTY DESC) RN\" + \r\n" + 
					"					\"                      FROM T_QM_INSPECT_SCHEME_INFO TA1\" + \r\n" + 
					"					\"                     WHERE TA1.DOC_ID = ? AND TA1.DATA_AUTH = ? ) TA\" + \r\n" + 
					"					\"             WHERE TA.RN <= 1) T5  ON T5.DOC_ID = T.DOC_ID  AND T5.TEST_ITEM_TYPE = T.TEST_ITEM_TYPE  AND T5.DATA_AUTH = T.DATA_AUTH\" + \r\n" + 
					"					\"   LEFT JOIN T_QM_TEST_ITEM T6  ON T6.TEST_ITEM_SN = T.TEST_ITEM_SN AND T6.DATA_AUTH = T.DATA_AUTH\"+\r\n" + 
					"					\"   WHERE T.DOC_ID = ?  \" + \r\n" + 
					"					\"   AND T.DATA_AUTH = ? ";
		}
		if (StrKit.isNotBlank(sql.toString())) {
			list = daoSupport.queryForMapList(sql,  new Object[] {docNo,dataAuth, docNo, dataAuth });
		}
		if (list == null) {
			list = new ArrayList<Map<String, Object>>();
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * @Description: 获取检验项目类型
	 * @Param: docNo 检验单号
	 * @Param: dataAuth 组织机构
	 * @Author: wzy
	 * @ChangeLog: 2020-8-11 wzy 创建方法
	 */
	public  List<Map<String, Object>> getMidItemType(String docNo, String dataAuth) {
		String dbtype =  ServiceFacade.getDaoSupport().getDbType().getName();
		String tagSql2 = " SELECT ROWNUM ";
		if (dbtype.equals("pg")) {
			tagSql2 = " SELECT  row_number() over() as ROWNUM  ";
		} else {
			tagSql2 = " SELECT ROWNUM  ";
		}
		tagSql2 = tagSql2 + ",B.* FROM ( SELECT distinct T1.TEST_ITEM_TYPE ITEM_TYPE, G.VALUE AS ITEM_TYPE_NAME"
				+ "			  FROM T_QM_INSPECT_MID_ITEM_INFO T1" + "			  LEFT JOIN SY_DICT_VAL G"
				+ "			    ON T1.TEST_ITEM_TYPE = G.CODE" + "			   AND G.DICT_CODE = 'TEST_ITEM_TYPE'"
				+ "			 WHERE T1.DOC_ID = ?" + "			   AND T1.DATA_AUTH = ?"
				+ "			 ORDER BY T1.TEST_ITEM_TYPE) B";
		List<Map<String, Object>> list =  ServiceFacade.getDaoSupport().queryForMapList(tagSql2, new Object[] { docNo, dataAuth });
		list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 品质作业详情根据SN查询数量信息
	 *
	 * @param dataAuth
	 * @param docType
	 * @createor lcb
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<Map<String, Object>> getNumInfoBySn(String dataAuth, String docNo, String sn) {
		List<Map<String, Object>> list = null;
		StringBuffer sql = new StringBuffer();
		Map<String, String> params = new HashMap<String, String>();
		sql.append("SELECT T.ITEM_QTY,T.TEST_QTY ");
		sql.append("FROM T_QM_INSPECT_PARENT_INFO T ");
		sql.append("LEFT JOIN T_QM_INSPECT_INFO T1 ON T.DOC_ID=T1.ID ");
		sql.append("WHERE T.ITEM_SN = :ITEM_SN ");
		sql.append("AND T1.DOC_NO = :DOC_NO ");
		sql.append("AND T.DATA_AUTH=:DATA_AUTH ");
		params.put("ITEM_SN", sn);
		params.put("DOC_NO", docNo);
		params.put("DATA_AUTH", dataAuth);
		sql.append(" ORDER BY T.CREATE_TIME DESC ");
		if (StrKit.isNotBlank(sql.toString())) {
			list = daoSupport.queryForMapList(sql.toString(), params);
		}
		if (list == null) {
			list = new ArrayList<Map<String, Object>>();
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 品质作业根据SN查检验项目结果
	 * 
	 * @param itemSn   sn
	 * @param dataAuth 组织机构
	 * @param docNo    单据号
	 * @createor lcb
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<Map<String, Object>> queryQmCheckResultInfo(String docNo, String itemSn, String dataAuth) {
		List<Map<String, Object>> list = null;
		StringBuffer sql = new StringBuffer();
		Map<String, String> params = new HashMap<String, String>();

		sql.append(
				"SELECT T.CREATE_TIME,T.CREATE_USER,T.TEST_USER,T.TEST_TIME,T.TEST_ITEM_SN AS CHECK_NAME_SN,T.ERROR_QTY,T.ERROR_CODE,T.MEMO, T1.VALUE,");
		sql.append("T.TEST_ITEM_NAME AS CHECK_NAME,T.TEST_VALUE  ");
		sql.append("FROM T_QM_INSPECT_ITEM_INFO T ");
		sql.append("LEFT JOIN SY_DICT_VAL T1 ON T1.DICT_CODE = 'TEST_RESULT' ");
		sql.append("AND T.TEST_RESULT = T1.CODE ");
		sql.append("WHERE T.ITEM_SN= :ITEM_SN ");
		sql.append("AND T.DOC_NO=:DOC_NO ");
		sql.append("AND T.DATA_AUTH=:DATA_AUTH ");
		params.put("DOC_NO", docNo);
		params.put("ITEM_SN", itemSn);
		params.put("DATA_AUTH", dataAuth);

		sql.append(" ORDER BY T.CREATE_TIME DESC ");
		if (StrKit.isNotBlank(sql.toString())) {
			list = daoSupport.queryForMapList(sql.toString(), params);
		}
		if (list == null) {
			list = new ArrayList<Map<String, Object>>();
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 查询参数配置中是否需要启用库管员盘点的管控
	 *
	 * @param auth 组织机构
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<Map<String, Object>> checkControlInvtenroty(String dataAuth) {
		List<Map<String, Object>> list = null;
		StringBuffer sql = new StringBuffer();
		sql.append("SELECT T.VR_VALUE FROM T_SYS_PARAMETER_INI T WHERE T.VR_CLASS='WMS004' ");
		sql.append(" AND T.DATA_AUTH=? ");
		try {
			list = daoSupport.queryForMapList(sql.toString(), new Object[] { dataAuth });
		} catch (Exception e) {
			list = new ArrayList<Map<String, Object>>();
//			e.printStackTrace();
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	  * 查询盘点作业库存物料是否有值(具体用处不清楚,好像是因为某些项目上需要)
	 * @param itemSn itemSn
	 * @param docNo 单据号
	 * @param auth 组织机构
	 * @param whSn 仓库SN
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<Map<String, Object>> checkDetailInvtenroty(String itemSn,String docNo,String dataAuth,String whSn) {
		List<Map<String, Object>> list = null;
		StringBuffer sql = new StringBuffer();
		sql.append(" SELECT T.*\r\n" + 
				"      \r\n" + 
				"      FROM T_WMS_INVENTORY_DETAIL T\r\n" + 
				"      LEFT JOIN T_WMS_INVENTORY_ITEM T1\r\n" + 
				"      ON T.ITEM_ID = T1.ID\r\n" + 
				"			LEFT JOIN T_WMS_INVENTORY_DOC T2\r\n" + 
				"			ON T1.DOC_ID=T2.ID\r\n" + 
				"			LEFT JOIN T_WMS_AREA T3\r\n" + 
				"			ON T3.ID=T.WH_ID\r\n" + 
				"     WHERE T.ITEM_SN = ?\r\n" + 
				"			AND T2.DOC_NO=?\r\n" + 
				"       AND T.DATA_AUTH =?\r\n" + 
				"			AND T3.AREA_SN=? ");
		try {
			list = daoSupport.queryForMapList(sql.toString(), new Object[] { itemSn,docNo,dataAuth,whSn });
		} catch (Exception e) {
			list = new ArrayList<Map<String, Object>>();
//			e.printStackTrace();
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	  * 查询用户是否开启了库管员物料管控信息
	 *
	 * @param userId 用户ID
	 * @param auth   组织机构
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public List<Map<String, Object>> checkUserControlInvtenroty(String userId, String dataAuth) {
		List<Map<String, Object>> list = null;
		StringBuffer sql = new StringBuffer();
		sql.append("SELECT T.STORE_EMP,T.IS_SUPER ");
		sql.append(" FROM  T_WMS_ITEM_CONTROL T ");
		sql.append(" WHERE STORE_EMP= ? ");
		sql.append(" AND T.DATA_AUTH=? ");
		try {
			list = daoSupport.queryForMapList(sql.toString(), new Object[] { userId, dataAuth });
		} catch (Exception e) {
			list = new ArrayList<Map<String, Object>>();
//			e.printStackTrace();
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 看板配置
	 * 
	 * @param kbCode
	 * @return
	 */
	public List<Map<String, Object>> getKanBanInfo(String kbCode) {
		String sql = "select T.AREA_ID,t.AREA_SN,t.KB_DATA_AUTH,T.KANBAN_NAME from T_CO_KANBAN_CONFIG t   WHERE 1=1 AND T.KANBAN_CODE = ?";
		List<Map<String, Object>> list = null;
		list = daoSupport.queryForMapList(sql, new Object[] { kbCode });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER); 
		return list;
	}

	/**
	 * 收料看板--采购入库单信息
	 * 
	 * @param dataAuth
	 * @param whCode
	 * @return
	 */
	public List<Map<String, Object>> receiveInfo(String dataAuth, String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		// 采购入库单信息
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT * FROM (\r\n"
					+ "SELECT T6.VALUE AS INSPECT_STATUS_NAME,\r\n" + 
					"		T1.SHELVE_QTY,T.DOC_NO，T2.AREA_NAME,T3.SUPPLIER_NAME,T4.ITEM_CODE,T4.ITEM_NAME,T4.ITEM_SPEC,\r\n"
					+ "coalesce(TO_CHAR (T.PLAN_RECEIVE_DATE, 'yyyy-MM-dd'),'暂无时间') AS TIME,'未送检' AS QC_STATUS,T1.PLAN_QTY,T1.GIFT_QTY,coalesce(T1.RECEIVE_QTY,0) AS RECEIVE_QTY,coalesce(T1.HANDOVER_QTY,0) AS HANDOVER_QTY,\r\n"
					+ "	ROUND(coalesce( ( T1.RECEIVE_QTY / T1.PLAN_QTY ) * 100, 0 ), 0) AS RECEIVE_PRO,T.IS_URGENT,\r\n"
					+ "(case when (T.CREATE_TIME + interval'8'hour) < sysdate then 'Y' else 'N' end) AS IS_OVERTIME\r\n"
					+ "FROM  T_WMS_RECEIVE_DOC T\r\n"
					+ "LEFT JOIN T_WMS_RECEIVE_ITEM T1 ON T.ID = T1.RECEIVE_DOC_ID  AND T.DATA_AUTH = T1.DATA_AUTH\r\n"
					+ "LEFT JOIN T_WMS_AREA T2 ON T1.WH_ID = T2.ID AND T.DATA_AUTH = T2.DATA_AUTH\r\n"
					+ "LEFT JOIN T_CO_SUPPLIER T3 ON T.SUPPLIER_ID = T3.ID AND T.DATA_AUTH = T3.DATA_AUTH\r\n"
					+ "LEFT JOIN T_CO_ITEM T4 ON T1.ITEM_CODE_ID = T4.ID AND T.DATA_AUTH = T4.DATA_AUTH \r\n"
					+ "LEFT JOIN T_QM_INSPECT_INFO T5 ON T5.CONNECT_DOC=T.DOC_NO \r\n"  
					+"		LEFT JOIN SY_DICT_VAL T6 ON T5.STATUS=T6.CODE AND T6.DICT_CODE='QM_DOC_STATUS' "
					+ "WHERE T.DATA_AUTH = ? AND  T.DOC_TYPE = 'DJ02' AND T.DOC_STATUS != '3' AND  T2.AREA_SN = ?\r\n"
					+ "AND  PLAN_RECEIVE_DATE >  (sysdate - interval '50' day)"
					+ ")  AA  \r\n" 
					+ "ORDER BY  AA.TIME ";
		} else {
			sql = "SELECT\r\n" + 
					"	* \r\n" + 
					"FROM\r\n" + 
					"	(\r\n" + 
					"	SELECT T6.VALUE AS INSPECT_STATUS_NAME,\r\n" + 
					"		T1.SHELVE_QTY,\r\n" + 
					"		T.DOC_NO\r\n" + 
					"		,T2.AREA_NAME,\r\n" + 
					" 		T3.SUPPLIER_NAME,\r\n" + 
					"		T4.ITEM_CODE,\r\n" + 
					"		T4.ITEM_NAME,\r\n" + 
					"		T4.ITEM_SPEC,\r\n" + 
					"		coalesce( TO_CHAR( T.PLAN_RECEIVE_DATE, 'yyyy-MM-dd' ), '暂无时间' ) AS TIME,\r\n" + 
					"		'未送检' AS QC_STATUS,\r\n" + 
					"		T1.PLAN_QTY,\r\n" + 
					"		T1.GIFT_QTY,\r\n" + 
					"		coalesce(T1.RECEIVE_QTY, 0) AS RECEIVE_QTY,\r\n" + 
					"		coalesce( T1.HANDOVER_QTY, 0 ) AS HANDOVER_QTY,\r\n" + 
					"		ROUND( coalesce( ( T1.RECEIVE_QTY / T1.PLAN_QTY ) * 100, 0 ), 0 ) AS RECEIVE_PRO,\r\n" + 
					"		T.IS_URGENT,\r\n" + 
					"		( CASE WHEN ( T.CREATE_TIME + interval '8' hour ) < now() THEN 'Y' ELSE 'N' END ) AS IS_OVERTIME \r\n" + 
					"	FROM\r\n" + 
					"		T_WMS_RECEIVE_DOC T\r\n" + 
					"		LEFT JOIN T_WMS_RECEIVE_ITEM T1 ON T.ID = T1.RECEIVE_DOC_ID \r\n" + 
					"		AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
					"		LEFT JOIN T_WMS_AREA T2 ON T1.WH_ID = T2.ID \r\n" + 
					"		AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"		LEFT JOIN T_CO_SUPPLIER T3 ON T.SUPPLIER_ID = T3.ID \r\n" + 
					"		AND T.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"		LEFT JOIN T_CO_ITEM T4 ON T1.ITEM_CODE_ID = T4.ID \r\n" + 
					"		AND T.DATA_AUTH = T4.DATA_AUTH \r\n"  
					+ "LEFT JOIN T_QM_INSPECT_INFO T5 ON T5.CONNECT_DOC=T.DOC_NO \r\n"  
					+"		LEFT JOIN SY_DICT_VAL T6 ON T5.STATUS=T6.CODE AND T6.DICT_CODE='QM_DOC_STATUS' "
					+ "	WHERE\r\n" + 
					"		T.DATA_AUTH = ? \r\n" + 
					"		AND T.DOC_TYPE = 'DJ02' \r\n" + 
					"		AND T.DOC_STATUS != '3' \r\n" + 
					"		AND T2.AREA_SN = ? \r\n" + 
					"		AND PLAN_RECEIVE_DATE > ( now() - interval '50' day ) \r\n" + 
					"	) AA \r\n" + 
					"ORDER BY\r\n" + 
					"	AA.TIME ";
		}
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql, new Object[] { dataAuth, whCode });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 收料看板--当天单据的状态占比
	 * 
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> docStatus(String dataAuth, String whCode) {
		String type = daoSupport.getDbType().getName();
		String sql1 = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql1 = "SELECT\r\n" + 
					"	T1.VALUE AS NAME,\r\n" + 
					"	COUNT( 0 ) AS VALUE \r\n" + 
					"FROM\r\n" + 
					"	T_WMS_RECEIVE_DOC T\r\n" + 
					"	INNER JOIN SY_DICT_VAL T1 ON T.DOC_STATUS = T1.CODE \r\n" + 
					"	AND DICT_CODE = 'DOC_STATUS' \r\n" + 
					"	LEFT JOIN T_WMS_RECEIVE_ITEM T2 ON T.ID=T2.RECEIVE_DOC_ID\r\n" + 
					"	LEFT JOIN T_WMS_AREA T3 ON T3.ID=T2.WH_ID\r\n" + 
					"	WHERE\r\n" + 
					"	Trunc( SYSDATE )  <= T.plan_receive_date \r\n" + 
					"	AND T.plan_receive_date < Trunc( SYSDATE ) + 1 \r\n" + 
					"	AND DOC_TYPE = 'DJ02' \r\n" + 
					"	AND T.DATA_AUTH = ? \r\n" + 
					"	AND T3.AREA_SN=?\r\n" + 
					"GROUP BY\r\n" + 
					"	T1.VALUE ";
		} else {
			sql1 = "SELECT T1.VALUE AS NAME ,COUNT(0) AS VALUE   \r\n" + "        		FROM T_WMS_RECEIVE_DOC T  \r\n"
					+ "        		INNER JOIN SY_DICT_VAL T1 ON T.DOC_STATUS = T1.CODE AND DICT_CODE = 'DOC_STATUS'  \r\n" 
					+"	LEFT JOIN T_WMS_RECEIVE_ITEM T2 ON T.ID=T2.RECEIVE_DOC_ID\r\n" 
					+"	LEFT JOIN T_WMS_AREA T3 ON T3.ID=T2.WH_ID\r\n"
					+ "        		WHERE   CURRENT_DATE <= T.plan_receive_date  AND T.plan_receive_date < CURRENT_DATE + INTERVAL '1DAY'\r\n"
					+ "        		AND DOC_TYPE = 'DJ02' AND T.DATA_AUTH = ?   \r\n"
					+ "	AND T3.AREA_SN=?\r\n"
					+ "        		GROUP BY T1.VALUE ";
		}
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql1, new Object[] { dataAuth,whCode });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 收料看板--当日所收物料数量
	 * 
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> receiveItemCodeNum(String dataAuth,String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql2 = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql2 = "SELECT ITEM_CODE,NUM\r\n" + 
					"  FROM (\r\n" + 
					"     SELECT T2.ITEM_CODE, SUM(T.RECEIVE_QTY) AS NUM, MIN(T.CREATE_TIME) CREATE_TIME\r\n" + 
					"        FROM T_WMS_RECEIVE_ITEM T\r\n" + 
					"        LEFT JOIN T_WMS_RECEIVE_DOC T1\r\n" + 
					"          ON T.RECEIVE_DOC_ID = T1.ID\r\n" + 
					"        LEFT JOIN T_CO_ITEM T2\r\n" + 
					"          ON T.ITEM_CODE_ID = T2.ID\r\n" + 
					"        LEFT JOIN T_WMS_AREA T3\r\n" + 
					"          ON T.WH_ID = T3.ID\r\n" + 
					"       WHERE TRUNC(SYSDATE) <= T.CREATE_TIME\r\n" + 
					"         AND T.CREATE_TIME < TRUNC(SYSDATE) + 1\r\n" + 
					"         AND T.DATA_AUTH = ?\r\n" + 
					"         AND T1.DOC_TYPE = 'DJ02'\r\n" + 
					"         AND T.RECEIVE_QTY IS NOT NULL\r\n" + 
					"         AND T3.AREA_SN = ?\r\n" + 
					"       GROUP BY T2.ITEM_CODE\r\n" + 
					"       ORDER BY SUM(T.RECEIVE_QTY) DESC,MIN(T.CREATE_TIME) DESC\r\n" + 
					"        )\r\n" + 
					"    WHERE ROWNUM =5  ";
		} else {
			sql2 = "SELECT A.ITEM_CODE,A.NUM FROM (\r\n" + 
					" SELECT\r\n" + 
					"	T2.ITEM_CODE,\r\n" + 
					"	SUM ( T.RECEIVE_QTY ) AS NUM \r\n" + 
					"FROM\r\n" + 
					"	T_WMS_RECEIVE_ITEM\r\n" + 
					"	T LEFT JOIN T_WMS_RECEIVE_DOC T1 ON T.RECEIVE_DOC_ID = T1.\r\n" + 
					"	ID LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.\r\n" + 
					"	ID LEFT JOIN T_WMS_AREA T3 ON T.WH_ID = T3.ID \r\n" + 
					"WHERE\r\n" + 
					"	CURRENT_DATE <= T.CREATE_TIME \r\n" + 
					"	AND T.CREATE_TIME < CURRENT_DATE + INTERVAL '1DAY' \r\n" + 
					"	AND T.DATA_AUTH =? \r\n" + 
					"	AND T1.DOC_TYPE = 'DJ02' \r\n" + 
					"	AND T.RECEIVE_QTY IS NOT NULL \r\n" + 
					"	AND T3.AREA_SN =? \r\n" + 
					"GROUP BY\r\n" + 
					"	T2.ITEM_CODE \r\n" + 
					"ORDER BY SUM ( T.RECEIVE_QTY ) DESC,MIN(T.CREATE_TIME) DESC\r\n" + 
					") AS A \r\n" + 
					"LIMIT 5";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql2, new Object[] { dataAuth,whCode });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 收料看板--当天待上架清单
	 * 
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> waitingList(String dataAuth,String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql3 = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql3 = "	SELECT T1.AREA_NAME,\r\n" + 
					"	T2.ITEM_CODE,\r\n" + 
					"	T2.ITEM_NAME,\r\n" + 
					"	SUM(T.ITEM_QTY) AS TOTAL  \r\n" + 
					"	FROM\r\n" + 
					"	T_WMS_RECEIVE_DETAIL T  \r\n" + 
					"	INNER JOIN T_WMS_AREA T1 ON T.WH_ID = T1.ID\r\n" + 
					"	INNER JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID \r\n" + 
					"	INNER JOIN T_WMS_RECEIVE_ITEM T3 ON T.ITEM_ID = T3.ID\r\n" + 
					"	INNER JOIN T_WMS_RECEIVE_DOC T4 ON T3.RECEIVE_DOC_ID = T4.ID "
					+ "	LEFT JOIN T_WMS_STOCK_INFO T5 ON T5.ITEM_SN = T.ITEM_SN AND T5.DATA_AUTH = T.DATA_AUTH \r\n" + 
					"	WHERE\r\n" + 
					"	T5.DISTRICT_ID IS NULL \r\n" + 
					"	AND T4.DOC_TYPE = 'DJ02' "
					+ "AND T.DATA_AUTH = ?\r\n" +
//					+"	AND Trunc( sysdate )  <= T.CREATE_TIME \r\n" + 
					"	AND T.CREATE_TIME <= sysdate\r\n" + 
					"	  AND T1.AREA_SN=?  GROUP BY\r\n" + 
					"	T1.AREA_NAME,\r\n" + 
					"	T2.ITEM_CODE,\r\n" + 
					"	T2.ITEM_NAME ";
		} else {
			sql3 = "						SELECT T1.AREA_NAME,T2.ITEM_CODE,T2.ITEM_NAME,SUM(T.ITEM_QTY) AS TOTAL FROM T_WMS_RECEIVE_DETAIL T\r\n"
					+ "        		        		INNER JOIN T_WMS_AREA T1 ON T.WH_ID = T1.ID\r\n"
					+ "        		        		INNER JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID\r\n"
					+ "        		        		INNER JOIN T_WMS_RECEIVE_DOC T3 ON T.DOC_NO = T3.DOC_NO"
					+ " LEFT JOIN T_WMS_STOCK_INFO T5 ON T5.ITEM_SN = T.ITEM_SN AND T5.DATA_AUTH = T.DATA_AUTH \r\n"
					+ " WHERE COALESCE(T5.DISTRICT_ID,'') = ''  AND T3.DOC_TYPE = 'DJ02'  "
					+ "AND T.DATA_AUTH = ? \r\n"
				//	+ " AND  CURRENT_DATE <= T.CREATE_TIME  AND T.CREATE_TIME < CURRENT_DATE + INTERVAL '1DAY' \r\n"
					+"AND T.CREATE_TIME <= NOW() "
					+ "   AND T1.AREA_SN=?  GROUP BY T1.AREA_NAME,T2.ITEM_CODE,T2.ITEM_NAME ";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql3, new Object[] { dataAuth,whCode });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 收料看板--当天单据收料耗时
	 * 
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> docReceiveTime(String dataAuth,String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql4 = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql4 = "SELECT T2.DOC_NO,ROUND(TO_NUMBER( SYSDATE - MIN( T2.FIRST_TIME ) ) * 24 , 2) AS TIME \r\n"
					+ "FROM T_WMS_RECEIVE_DOC T\r\n"
					+ "LEFT JOIN T_WMS_RECEIVE_ITEM T2 ON T2.RECEIVE_DOC_ID = T.ID LEFT JOIN T_WMS_AREA T3 ON T2.WH_ID=T3.ID  \r\n"
					+ "WHERE T.ID IN (SELECT RECEIVE_DOC_ID FROM T_WMS_RECEIVE_ITEM WHERE PLAN_QTY <= RECEIVE_QTY)\r\n"
					+ "AND T.DATA_AUTH = ? AND T.DOC_TYPE = 'DJ02' AND T2.FINISH_TIME IS NOT NULL\r\n"
					+ "AND   Trunc(sysdate) <= (T2.FINISH_TIME) AND  T.CREATE_TIME < Trunc(sysdate)+1\r\n"
					+ "AND T3.AREA_SN=? GROUP BY T2.DOC_NO ";
		} else {
			sql4 = "SELECT T2.DOC_NO,cast(DATE_PART('epoch',NOW() -MIN(T2.FIRST_TIME))/60/60 as decimal(10,2)) AS TIME  \r\n"
					+ "        		        		FROM T_WMS_RECEIVE_DOC T \r\n"
					+ "        		        		LEFT JOIN T_WMS_RECEIVE_ITEM T2 ON T2.RECEIVE_DOC_ID = T.ID  LEFT JOIN T_WMS_AREA T3 ON T2.WH_ID=T3.ID  \r\n"
					+ "        		        		WHERE T.ID IN (SELECT RECEIVE_DOC_ID FROM T_WMS_RECEIVE_ITEM WHERE PLAN_QTY <= RECEIVE_QTY) \r\n"
					+ "        		        		AND T.DATA_AUTH = ? AND T.DOC_TYPE = 'DJ02' AND T2.FINISH_TIME IS NOT NULL \r\n"
					+ "								AND  CURRENT_DATE  <= (T2.FINISH_TIME) AND  T.CREATE_TIME < CURRENT_DATE + INTERVAL '1DAY' \r\n"
					+ "        		        	AND T3.AREA_SN=? 	GROUP BY T2.DOC_NO ";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql4, new Object[] { dataAuth,whCode });
		
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * IQC检验看板(即IQC看板)--当天检验耗时
	 * 
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> dayInspectionTime(String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT T.DOC_NO, ROUND((T.TEST_END_TIME - T.TEST_START_TIME) * 24, 2) AS CONSUME_TIME\r\n"
					+ "  FROM T_QM_INSPECT_INFO T\r\n" 
					//2023年9月27日 修改为只判断送检完成时间为当天
//					+ " WHERE T.TEST_STEP = '1'\r\n" + "   AND T.STATUS = '3'\r\n"
					+ "WHERE 1=1 \r\n" + 
					"	AND T.TEST_END_TIME IS NOT NULL \r\n" + 
					"	AND T.TEST_START_TIME IS NOT NULL "
					+ "   AND TO_CHAR(T.TEST_END_TIME, 'YYYY-MM-DD') =\r\n" + "       TO_CHAR(sysdate , 'YYYY-MM-DD')\r\n"
					+ "   AND T.DATA_AUTH= ?\r\n"
					+ "ORDER BY CONSUME_TIME DESC\r\n" 
					+ "FETCH FIRST 5 ROWS ONLY";
		} else {
			sql = "SELECT T.DOC_NO, cast( EXTRACT(epoch FROM ( (T.TEST_END_TIME - T.TEST_START_TIME)))/3600 as NUMERIC)  AS CONSUME_TIME\r\n"
					+ "  FROM T_QM_INSPECT_INFO T\r\n" 
//					+ " WHERE T.TEST_STEP = '1'\r\n" + "   AND T.STATUS = '3'\r\n"
					+ "WHERE 1=1 \r\n" 
					+ "	AND T.TEST_END_TIME IS NOT NULL \r\n" 
					+ "	AND T.TEST_START_TIME IS NOT NULL "
					+ "   AND TO_CHAR(T.TEST_END_TIME, 'YYYY-MM-DD') =\r\n" + "       TO_CHAR(NOW(), 'YYYY-MM-DD')\r\n"
					+ "   AND T.DATA_AUTH= ?\r\n"
					+ "ORDER BY CONSUME_TIME DESC\r\n" 
					+ "LIMIT 5";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * IQC检验看板(即IQC看板)--前五大不良
	 * 
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> topFiveBad(String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = " SELECT A.*   FROM (SELECT COUNT(T2.ERROR_CODE) AS ERROR_NUM, T2.ERROR_CODE\r\n"
					+ "	FROM T_QM_INSPECT_ITEM_INFO T2           \r\n" + "	LEFT JOIN T_QM_INSPECT_INFO T\r\n"
					+ "	 ON T.ID = T2.DOC_ID   AND T.DATA_AUTH = T2.DATA_AUTH  \r\n"
					+ "         WHERE T.TEST_STEP = '1'\r\n" + "           AND T2.ERROR_CODE IS NOT NULL\r\n"
					+ "           AND T.DATA_AUTH = ?\r\n" + "           AND TO_CHAR(T.CREATE_TIME, 'YYYY-MM-DD') =\r\n"
					+ "               TO_CHAR(sysdate, 'YYYY-MM-DD')\r\n" + "         GROUP BY T2.ERROR_CODE) A\r\n"
					+ " WHERE ROWNUM <= 5\r\n" + " ORDER BY A.ERROR_NUM DESC\r\n";
		} else {
			sql = "SELECT A.*\r\n" + "  FROM (SELECT COUNT(T2.ERROR_CODE) AS ERROR_NUM, T2.ERROR_CODE\r\n"
					+ "          FROM T_QM_INSPECT_ITEM_INFO T2\r\n" + "          LEFT JOIN T_QM_INSPECT_INFO T\r\n"
					+ "            ON T.ID = T2.DOC_ID \r\n" + "           AND T.DATA_AUTH = T2.DATA_AUTH\r\n"
					+ "         WHERE T.TEST_STEP = '1'\r\n" + "           AND T2.ERROR_CODE IS NOT NULL\r\n"
					+ "           AND T.DATA_AUTH = ?\r\n" + "           AND TO_CHAR(T.CREATE_TIME, 'YYYY-MM-DD') =\r\n"
					+ "               TO_CHAR(NOW(), 'YYYY-MM-DD')\r\n" + "         GROUP BY T2.ERROR_CODE) A\r\n"
					+ " ORDER BY A.ERROR_NUM DESC LIMIT 5   \r\n";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * IQC检验看板(即IQC看板)--IQC检验单信息
	 * 
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> checkIQCinfo(String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "	SELECT COALESCE(T.CONNECT_DOC, ' ') CONNECT_DOC,T2.VALUE TEST_STEP_NAME, COALESCE(T.DOC_NO, ' ') DOC_NO,  T3.VALUE INSEPCT_GRADE_NAME, T4.VALUE STATUS_NAME,  T5.ITEM_CODE,   COALESCE(TO_CHAR(T.SEND_END_TIME, 'YYYY-MM-DD HH24:MI:SS'), ' ') SEND_END_TIME,\r\n"
					+ "					       COALESCE(T.SEND_QTY, 0) SEND_QTY,        COALESCE(T.PLAN_QTY, 0) PLAN_QTY,  T.IS_URGENT,\r\n"
					//2023年9月26日 增加限制不超过100
	//				+ "								 COALESCE(DECODE(T.PLAN_QTY,0,0,(T.REAL_QTY/T.PLAN_QTY)*100),0)   as PERSEN\r\n"
					+ "								 ROUND(COALESCE(LEAST(DECODE(T.PLAN_QTY, 0, 0, (T.REAL_QTY / T.PLAN_QTY) * 100), 100), 0), 0) AS PERSEN\r\n"
					+ "						FROM T_QM_INSPECT_INFO T \r\n"
					+ "						 LEFT JOIN SY_DICT_VAL T2 ON T.TEST_STEP = T2.CODE    AND T2.DICT_CODE = 'TEST_STEP'\r\n"
					+ "						  LEFT JOIN SY_DICT_VAL T3     ON T.INSEPCT_GRADE = T3.CODE AND T3.DICT_CODE = 'INSEPCT_GRADE' \r\n"
					+ "							LEFT JOIN SY_DICT_VAL T4 ON T.STATUS = T4.CODE    AND T4.DICT_CODE = 'QM_DOC_STATUS'\r\n"
					+ "							LEFT JOIN T_CO_ITEM T5 ON T.ITEM_CODE_ID=T5.ID WHERE T.TEST_STEP = '1'    AND T.CONNECT_DOC IS NOT NULL\r\n"
					+ "					   AND T.DATA_AUTH =?";
		}else {
			sql = "SELECT \r\n" + 
					"    COALESCE(T.CONNECT_DOC, ' ') AS CONNECT_DOC,\r\n" + 
					"    T2.VALUE AS TEST_STEP_NAME,\r\n" + 
					"    COALESCE(T.DOC_NO, ' ') AS DOC_NO,\r\n" + 
					"    T3.VALUE AS INSEPCT_GRADE_NAME,\r\n" + 
					"    T4.VALUE AS STATUS_NAME,\r\n" + 
					"    T5.ITEM_CODE,\r\n" + 
					"    COALESCE(TO_CHAR(T.SEND_END_TIME, 'YYYY-MM-DD HH24:MI:SS'), ' ') AS SEND_END_TIME,\r\n" + 
					"    COALESCE(T.SEND_QTY, 0) AS SEND_QTY,\r\n" + 
					"    COALESCE(T.PLAN_QTY, 0) AS PLAN_QTY,\r\n" + 
					"    T.IS_URGENT,\r\n" + 
					"    ROUND(COALESCE(LEAST(CASE WHEN T.PLAN_QTY = 0 THEN 0 ELSE (T.REAL_QTY / T.PLAN_QTY) * 100 END, 100), 0), 0) AS PERSEN\r\n" + 
					"FROM \r\n" + 
					"    T_QM_INSPECT_INFO T\r\n" + 
					"LEFT JOIN \r\n" + 
					"    SY_DICT_VAL T2 ON T.TEST_STEP = T2.CODE AND T2.DICT_CODE = 'TEST_STEP'\r\n" + 
					"LEFT JOIN \r\n" + 
					"    SY_DICT_VAL T3 ON T.INSEPCT_GRADE = T3.CODE AND T3.DICT_CODE = 'INSEPCT_GRADE'\r\n" + 
					"LEFT JOIN \r\n" + 
					"    SY_DICT_VAL T4 ON T.STATUS = T4.CODE AND T4.DICT_CODE = 'QM_DOC_STATUS'\r\n" + 
					"LEFT JOIN \r\n" + 
					"    T_CO_ITEM T5 ON T.ITEM_CODE_ID = T5.ID \r\n" + 
					"WHERE \r\n" + 
					"    T.TEST_STEP = '1' AND T.CONNECT_DOC IS NOT NULL\r\n" + 
					"    AND T.DATA_AUTH = ?";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * IQC检验看板(即IQC看板)--七天合格率趋势
	 * 
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> sevenDayRateTrend(String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT\r\n" + "	TEMP_A.TEMP_DATE,\r\n"
					+ "	ROUND( DECODE( TEMP_B.TOTAL_COUNT, 0, 0, ( TEMP_A.ACCEPT_COUNT ) / TEMP_B.TOTAL_COUNT ), 4 ) * 100 AS PASS_RATE \r\n"
					+ "FROM\r\n" + "	(\r\n" + "	SELECT\r\n" + "		C.TIME AS STATIS_DATE,\r\n"
					+ "		C.TEMP_DATE,\r\n" 
					//2023年9月26日 修改B.ACCEPT_COUNT-> B.ACO_COUNT
//					+ "		COALESCE( B.CONCESSION_COUNT, 0 ) AS CONCESSION_COUNT,\r\n"
//					+ "		COALESCE( B.PART_COUNT, 0 ) AS PART_COUNT,\r\n"
//					+ "		COALESCE( B.REJECT_COUNT, 0 ) AS REJECT_COUNT,\r\n"
//					+ "		COALESCE( B.ACCEPT_COUNT, 0 ) AS ACCEPT_COUNT \r\n" + "	FROM\r\n" + "		(\r\n"
					+ "		COALESCE( B.ACO_COUNT, 0 ) AS ACCEPT_COUNT \r\n" + "	FROM\r\n" + "		(\r\n"
					+ "		SELECT\r\n"
					+ "			TO_CHAR( TO_DATE( TO_CHAR( sysdate - 6, 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) + ROWNUM - 1, 'MM-DD' ) AS TIME,\r\n"
					+ "			TO_CHAR( TO_DATE( TO_CHAR( sysdate - 6, 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) + ROWNUM - 1, 'YYYY-MM-DD' ) AS TEMP_DATE \r\n"
					+ "		FROM\r\n"
					+ "			DUAL CONNECT BY ROWNUM <= TRUNC( TO_DATE( TO_CHAR( sysdate, 'YYYY-MM-DD' ), 'YYYY/MM/DD' ) - TO_DATE( TO_CHAR( sysdate - 6, 'YYYY-MM-DD' ), 'YYYY/MM/DD' ) ) + 1 \r\n"
					+ "		) C\r\n" + "		LEFT JOIN (\r\n" + "		SELECT\r\n" + "			D.* \r\n"
					+ "		FROM\r\n" + "			(\r\n" + "			SELECT\r\n" + "				* \r\n"
					+ "			FROM\r\n" + "				(\r\n" + "				SELECT\r\n"
					+ "					COUNT( T.DOC_NO ) AS ACO_COUNT,\r\n"
					+ "					T.REVIEW_RESULT,\r\n"
					+ "					TO_CHAR( T.CREATE_TIME, 'MM-DD' ) AS STATIS_DATE \r\n"
					+ "				FROM\r\n" + "					T_QM_INSPECT_INFO T\r\n"
					+ "					LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID=T2.ID \r\n"
					+ "					AND T.DATA_AUTH = T2.DATA_AUTH \r\n" + "				WHERE 1 = 1 \r\n"
//					+ "					T.REVIEW_RESULT IN ( '1', '2', '3', '4' ) \r\n"
					+ "					AND (T.TEST_RESULT = '1' OR T.REVIEW_RESULT = '1') \r\n"								
					+ "					AND T.STATUS = '5' \r\n" + "					AND T.TEST_STEP = '1' \r\n"
					+ "					AND T.CREATE_TIME IS NOT NULL \r\n" + "    AND T.DATA_AUTH = ? "
					+ "					\r\n"
					+ "					AND T.CREATE_TIME BETWEEN TO_DATE( TO_CHAR( sysdate - 6, 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n"
					+ "					AND TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD') || ' 23:59:59', 'YYYY-MM-DD HH24:MI:SS') \r\n"
					+ "				GROUP BY\r\n" + "					TO_CHAR( T.CREATE_TIME, 'MM-DD' ),\r\n"
					+ "					T.REVIEW_RESULT \r\n" + "				ORDER BY\r\n"
					+ "					TO_CHAR( T.CREATE_TIME, 'MM-DD' ) \r\n"
					+ "				) T \r\n"
//					+ "PIVOT ( SUM( ACO_COUNT ) FOR REVIEW_RESULT IN ( '1' AS CONCESSION_COUNT, '2' AS PART_COUNT, '3' AS REJECT_COUNT, '4' AS ACCEPT_COUNT ) ) \r\n"
					+ "			) D \r\n" + "		) B ON B.STATIS_DATE = C.TIME \r\n" + "	) TEMP_A\r\n"
					+ "	LEFT JOIN (\r\n" + "	SELECT\r\n" + "		C.TIME AS STATIS_DATE,\r\n"
					+ "		C.TEMP_DATE,\r\n" + "		COALESCE( B.TOTAL_COUNT, 0 ) AS TOTAL_COUNT \r\n"
					+ "	FROM\r\n" + "		(\r\n" + "		SELECT\r\n"
					+ "			TO_CHAR( TO_DATE( TO_CHAR( sysdate - 6, 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) + ROWNUM - 1, 'MM-DD' ) AS TIME,\r\n"
					+ "			TO_CHAR( TO_DATE( TO_CHAR( sysdate - 6, 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) + ROWNUM - 1, 'YYYY-MM-DD' ) AS TEMP_DATE \r\n"
					+ "		FROM\r\n"
					+ "			DUAL CONNECT BY ROWNUM <= TRUNC( TO_DATE( TO_CHAR( sysdate, 'YYYY-MM-DD' ), 'YYYY/MM/DD' ) - TO_DATE( TO_CHAR( sysdate - 6, 'YYYY-MM-DD' ), 'YYYY/MM/DD' ) ) + 1 \r\n"
					+ "		) C\r\n" + "		LEFT JOIN (\r\n" + "		SELECT\r\n"
					+ "			COUNT( T.DOC_NO ) AS TOTAL_COUNT,\r\n"
					+ "			TO_CHAR( T.CREATE_TIME, 'MM-DD' ) AS STATIS_DATE \r\n" + "		FROM\r\n"
					+ "			T_QM_INSPECT_INFO T\r\n"
					+ "			LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID=T2.ID   \r\n"
					+ "			AND T.DATA_AUTH = T2.DATA_AUTH \r\n" + "		WHERE 1=1 \r\n"
//					+ "			T.REVIEW_RESULT IN ( '1', '2', '3', '4' ) \r\n" 
					+ "			AND T.STATUS = '5' \r\n"
					+ "			AND T.TEST_STEP = '1' \r\n" + "			AND T.CREATE_TIME IS NOT NULL \r\n"
					+ "    AND T.DATA_AUTH = ? " + "			\r\n"
					+ "			AND T.CREATE_TIME BETWEEN TO_DATE( TO_CHAR( sysdate - 6, 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n"
					+ "			AND TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD') || ' 23:59:59', 'YYYY-MM-DD HH24:MI:SS') \r\n"
					+ "		GROUP BY\r\n" + "			TO_CHAR( T.CREATE_TIME, 'MM-DD' ) \r\n" + "		ORDER BY\r\n"
					+ "			TO_CHAR( T.CREATE_TIME, 'MM-DD' ) \r\n" + "		) B ON B.STATIS_DATE = C.TIME \r\n"
					+ "	) TEMP_B ON TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE \r\n" + "ORDER BY\r\n"
					+ "	TEMP_A.STATIS_DATE";
		} else {
			// 2023年9月27日 修改新sql
						sql = "SELECT\r\n" + "	TEMP_A.TEMP_DATE,\r\n"
								+ "	ROUND( CASE WHEN TEMP_B.TOTAL_COUNT = 0 THEN 0 ELSE TEMP_A.ACCEPT_COUNT / TEMP_B.TOTAL_COUNT END, 4 ) * 100 AS PASS_RATE \r\n"
								+ "FROM\r\n" + "	(\r\n" + "	SELECT C\r\n" + "		.TIME AS STATIS_DATE,\r\n"
								+ "		C.TEMP_DATE,\r\n" + "		COALESCE ( B.ACO_COUNT, 0 ) AS ACCEPT_COUNT \r\n"
								+ "	FROM\r\n" + "		(\r\n" + "		SELECT CURRENT_DATE\r\n"
								+ "			+ s.A AS TEMP_DATE,\r\n"
								+ "			TO_CHAR( CURRENT_DATE + s.A, 'MM-DD' ) AS TIME \r\n" + "		FROM\r\n"
								+ "			generate_series ( - 6, 0, 1 ) AS s ( A ) \r\n" + "		)\r\n"
								+ "		C LEFT JOIN (\r\n" + "		SELECT\r\n" + "			D.* \r\n" + "		FROM\r\n"
								+ "			(\r\n" + "			SELECT\r\n" + "				* \r\n" + "			FROM\r\n"
								+ "				(\r\n" + "				SELECT COUNT\r\n"
								+ "					( T.DOC_NO ) AS ACO_COUNT,\r\n" + "					T.REVIEW_RESULT,\r\n"
								+ "					TO_CHAR( T.CREATE_TIME, 'MM-DD' ) AS STATIS_DATE \r\n"
								+ "				FROM\r\n" + "					T_QM_INSPECT_INFO T \r\n"
								+ "					LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID \r\n"
								+ "					AND T.DATA_AUTH = T2.DATA_AUTH \r\n" + "				WHERE\r\n"
								+ "					1 = 1 \r\n"
								+ "					AND ( T.TEST_RESULT = '1' OR T.REVIEW_RESULT = '1' ) \r\n"
								+ "					AND T.STATUS = '5' \r\n" + "					AND T.TEST_STEP = '1' \r\n"
								+ "					AND T.CREATE_TIME IS NOT NULL \r\n" + "					AND T.DATA_AUTH = ?\r\n"
								+ "					AND T.CREATE_TIME BETWEEN TO_DATE( TO_CHAR( now( ) - INTERVAL '6 day', 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n"
								+ "					AND TO_DATE( TO_CHAR( now( ), 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n"
								+ "				GROUP BY\r\n" + "					TO_CHAR( T.CREATE_TIME, 'MM-DD' ),\r\n"
								+ "					T.REVIEW_RESULT \r\n" + "				ORDER BY\r\n"
								+ "					TO_CHAR( T.CREATE_TIME, 'MM-DD' ) \r\n" + "				) T \r\n"
								+ "			) D \r\n" + "		) B ON B.STATIS_DATE = C.TIME \r\n" + "	) TEMP_A\r\n"
								+ "	LEFT JOIN (\r\n" + "	SELECT C\r\n" + "		.TIME AS STATIS_DATE,\r\n"
								+ "		C.TEMP_DATE,\r\n" + "		COALESCE ( B.TOTAL_COUNT, 0 ) AS TOTAL_COUNT \r\n"
								+ "	FROM\r\n" + "		(\r\n" + "		SELECT CURRENT_DATE\r\n"
								+ "			+ s.A AS TEMP_DATE,\r\n"
								+ "			TO_CHAR( CURRENT_DATE + s.A, 'MM-DD' ) AS TIME \r\n" + "		FROM\r\n"
								+ "			generate_series ( - 6, 0, 1 ) AS s ( A ) \r\n" + "		)\r\n"
								+ "		C LEFT JOIN (\r\n" + "		SELECT COUNT\r\n"
								+ "			( T.DOC_NO ) AS TOTAL_COUNT,\r\n"
								+ "			TO_CHAR( T.CREATE_TIME, 'MM-DD' ) AS STATIS_DATE \r\n" + "		FROM\r\n"
								+ "			T_QM_INSPECT_INFO\r\n"
								+ "			T LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID \r\n"
								+ "			AND T.DATA_AUTH = T2.DATA_AUTH \r\n" + "		WHERE\r\n" + "			1 = 1 \r\n"
								+ "			AND T.STATUS = '5' \r\n" + "			AND T.TEST_STEP = '1' \r\n"
								+ "			AND T.CREATE_TIME IS NOT NULL \r\n" + "			AND T.DATA_AUTH = ?\r\n"
								+ "			AND T.CREATE_TIME BETWEEN TO_DATE( TO_CHAR( now( ) - INTERVAL '6 day', 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n"
								+ "			AND TO_DATE( TO_CHAR( now( ), 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n"
								+ "		GROUP BY\r\n" + "			TO_CHAR( T.CREATE_TIME, 'MM-DD' ) \r\n" + "		ORDER BY\r\n"
								+ "			TO_CHAR( T.CREATE_TIME, 'MM-DD' ) \r\n" + "		) B ON B.STATIS_DATE = C.TIME \r\n"
								+ "	) TEMP_B ON TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE \r\n" + "ORDER BY\r\n"
								+ "	TEMP_A.STATIS_DATE";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
				new Object[] { dataAuth, dataAuth });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * IQC检验看板(即IQC看板)--七天样本不良率
	 * 
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> sampleDefectRate(String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT\r\n" + 
					"	TEMP_A.TEMP_DATE,\r\n" + 
					"	TEMP_B.TOTAL_COUNT,\r\n" + 
					"	TEMP_A.NG_COUNT,\r\n" + 
					"	ROUND(\r\n" + 
					"CASE\r\n" + 
					"WHEN DECODE(TEMP_B.TOTAL_COUNT, 0, 0, (TEMP_A.NG_COUNT) / TEMP_B.TOTAL_COUNT) > 0\r\n" + 
					"AND DECODE(TEMP_B.TOTAL_COUNT, 0, 0, (TEMP_A.NG_COUNT) / TEMP_B.TOTAL_COUNT) < 0.0001 THEN\r\n" + 
					"0.0001\r\n" + 
					"ELSE DECODE(TEMP_B.TOTAL_COUNT, 0, 0, (TEMP_A.NG_COUNT) / TEMP_B.TOTAL_COUNT)\r\n" + 
					"END,\r\n" + 
					"4\r\n" + 
					") * 100 AS BAD_RATE\r\n" + 
					"FROM\r\n" + 
					"	(\r\n" + 
					"	SELECT\r\n" + 
					"		C.TIME AS STATIS_DATE,\r\n" + 
					"		C.TEMP_DATE,\r\n" + 
					"		COALESCE(B.NG_COUNT, 0) AS NG_COUNT\r\n" + 
					"	FROM\r\n" + 
					"		(\r\n" + 
					"		SELECT\r\n" + 
					"			TO_CHAR(TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD') + ROWNUM - 1, 'MM-DD') AS TIME,\r\n" + 
					"			TO_CHAR(TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD') + ROWNUM - 1, 'YYYY-MM-DD') AS TEMP_DATE\r\n" + 
					"		FROM\r\n" + 
					"			DUAL\r\n" + 
					"		CONNECT BY\r\n" + 
					"			ROWNUM <= TRUNC(TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD'), 'YYYY/MM/DD') - TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY/MM/DD')) + 1\r\n" + 
					") C\r\n" + 
					"	LEFT JOIN (\r\n" + 
					"		SELECT\r\n" + 
					"			D.*\r\n" + 
					"		FROM\r\n" + 
					"			(\r\n" + 
					"			SELECT\r\n" + 
					"				*\r\n" + 
					"			FROM\r\n" + 
					"				(\r\n" + 
					"				SELECT\r\n" + 
					"					SUM(T3.ERROR_QTY) AS ACO_COUNT,\r\n" + 
					"					T3.TEST_RESULT,\r\n" + 
					"					TO_CHAR(T3.TEST_TIME , 'MM-DD') AS STATIS_DATE\r\n" + 
					"				FROM\r\n" + 
					"					T_QM_INSPECT_PARENT_INFO T3\r\n" + 
					"				LEFT JOIN T_QM_INSPECT_INFO T ON\r\n" + 
					"					T.ID = T3.DOC_ID\r\n" + 
					"					AND T.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"				LEFT JOIN T_CO_ITEM T2 ON\r\n" + 
					"					T.ITEM_CODE_ID = T2.ID\r\n" + 
					"					AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"				WHERE\r\n" + 
					"					T3.TEST_RESULT = '2'\r\n" + 
					"					AND T.STATUS = '5'\r\n" + 
					"					AND T.TEST_STEP = '1'\r\n" + 
					"					AND T.CREATE_TIME IS NOT NULL\r\n" + 
					"					AND T.DATA_AUTH = ? \r\n" + 
					"					AND T3.TEST_TIME BETWEEN TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD')\r\n" + 
					"AND TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD') || ' 23:59:59', 'YYYY-MM-DD HH24:MI:SS')\r\n" + 
					"				GROUP BY\r\n" + 
					"					TO_CHAR(T3.TEST_TIME, 'MM-DD'),\r\n" + 
					"					T3.TEST_RESULT\r\n" + 
					"				ORDER BY\r\n" + 
					"					TO_CHAR(T3.TEST_TIME, 'MM-DD')\r\n" + 
					") T PIVOT (SUM(ACO_COUNT) FOR TEST_RESULT IN ('1' AS OK_COUNT,\r\n" + 
					"				'2' AS NG_COUNT))\r\n" + 
					") D\r\n" + 
					") B ON\r\n" + 
					"		B.STATIS_DATE = C.TIME\r\n" + 
					") TEMP_A\r\n" + 
					"LEFT JOIN (\r\n" + 
					"	SELECT\r\n" + 
					"		C.TIME AS STATIS_DATE,\r\n" + 
					"		C.TEMP_DATE,\r\n" + 
					"		COALESCE(B.TOTAL_COUNT, 0) AS TOTAL_COUNT\r\n" + 
					"	FROM\r\n" + 
					"		(\r\n" + 
					"		SELECT\r\n" + 
					"			TO_CHAR(TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD') + ROWNUM - 1, 'MM-DD') AS TIME,\r\n" + 
					"			TO_CHAR(TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD') + ROWNUM - 1, 'YYYY-MM-DD') AS TEMP_DATE\r\n" + 
					"		FROM\r\n" + 
					"			DUAL\r\n" + 
					"		CONNECT BY\r\n" + 
					"			ROWNUM <= TRUNC(TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD'), 'YYYY/MM/DD') - TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY/MM/DD')) + 1\r\n" + 
					") C\r\n" + 
					"	LEFT JOIN (\r\n" + 
					"		SELECT\r\n" + 
					"			SUM(T3.TEST_QTY) AS TOTAL_COUNT,\r\n" + 
					"			TO_CHAR(T3.TEST_TIME , 'MM-DD') AS STATIS_DATE\r\n" + 
					"		FROM\r\n" + 
					"			T_QM_INSPECT_PARENT_INFO T3\r\n" + 
					"		LEFT JOIN T_QM_INSPECT_INFO T ON\r\n" + 
					"			T.ID = T3.DOC_ID\r\n" + 
					"			AND T.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"		LEFT JOIN T_CO_ITEM T2 ON\r\n" + 
					"			T.ITEM_CODE_ID = T2.ID\r\n" + 
					"			AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"		WHERE\r\n" + 
					"			1 = 1\r\n" + 
					"			AND T.TEST_RESULT IS NOT NULL\r\n" + 
					"			AND T.STATUS = '5'\r\n" + 
					"			AND T.TEST_STEP = '1'\r\n" + 
					"			AND T.CREATE_TIME IS NOT NULL\r\n" + 
					"			AND T.DATA_AUTH =  ? \r\n" + 
					"			AND T3.TEST_TIME BETWEEN TO_DATE(TO_CHAR(SYSDATE - 6, 'YYYY-MM-DD'), 'YYYY-MM-DD')\r\n" + 
					"AND TO_DATE(TO_CHAR(SYSDATE, 'YYYY-MM-DD') || ' 23:59:59', 'YYYY-MM-DD HH24:MI:SS')\r\n" + 
					"		GROUP BY\r\n" + 
					"			TO_CHAR(T3.TEST_TIME , 'MM-DD')\r\n" + 
					"		ORDER BY\r\n" + 
					"			TO_CHAR(T3.TEST_TIME, 'MM-DD')\r\n" + 
					") B ON\r\n" + 
					"		B.STATIS_DATE = C.TIME\r\n" + 
					") TEMP_B ON\r\n" + 
					"	TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE\r\n" + 
					"ORDER BY\r\n" + 
					"	TEMP_A.STATIS_DATE";
		} else {
			sql = "SELECT\r\n" +

					"	TEMP_A.TEMP_DATE,\r\n" +

					"	TEMP_B.TOTAL_COUNT,\r\n" +

					"	ROUND( CASE WHEN TEMP_B.TOTAL_COUNT = 0 THEN 0 ELSE ( TEMP_A.NG_COUNT ) / TEMP_B.TOTAL_COUNT END, 4 ) * 100 AS BAD_RATE \r\n"
					+

					"FROM\r\n" +

					"	(\r\n" +

					"	SELECT C\r\n" +

					"		.TIME AS STATIS_DATE,\r\n" +

					"		C.TEMP_DATE,\r\n" +

					"		COALESCE ( B.OK_COUNT, 0 ) AS OK_COUNT,\r\n" +

					"		COALESCE ( B.NG_COUNT, 0 ) AS NG_COUNT \r\n" +

					"	FROM\r\n" +

					"		(\r\n" +

					"		SELECT\r\n" +

					"			TO_CHAR(CURRENT_DATE + s.a , 'MM-DD' ) AS TIME,\r\n" +

					"			TO_CHAR( CURRENT_DATE + s.a , 'YYYY-MM-DD' ) AS TEMP_DATE \r\n" +

					"		FROM\r\n" +

					"			generate_series(-6,0,1) as s(a)\r\n" +

					"		)\r\n" +

					"		C LEFT JOIN (\r\n" +

					"		SELECT\r\n" +

					"			D.* \r\n" +

					"		FROM\r\n" +

					"			(\r\n" +

					"			SELECT\r\n" +

					"				T.STATIS_DATE,\r\n" +

					"				SUM(  CASE WHEN T.TEST_RESULT = '1' THEN T.ACO_COUNT ELSE 0 END )AS OK_COUNT,\r\n" +

					"				SUM(  CASE WHEN T.TEST_RESULT = '2' THEN T.ACO_COUNT ELSE 0 END )AS NG_COUNT\r\n" +

					"			FROM\r\n" +

					"				(\r\n" +

					"				SELECT COUNT\r\n" +

					"					( T3.ITEM_SN ) AS ACO_COUNT,\r\n" +

					"					T3.TEST_RESULT,\r\n" +

					"					TO_CHAR( T.CREATE_TIME, 'MM-DD' ) AS STATIS_DATE \r\n" +

					"				FROM\r\n" +

					"					T_QM_INSPECT_PARENT_INFO T3\r\n" +

					"					LEFT JOIN T_QM_INSPECT_INFO T ON  T.ID = T3.DOC_ID  \r\n" +

					"					AND T.DATA_AUTH = T3.DATA_AUTH\r\n" +

					"					LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID=T2.ID \r\n" +

					"					AND T.DATA_AUTH = T2.DATA_AUTH \r\n" +

					"				WHERE\r\n" +

					"					T3.TEST_RESULT IN ( '1', '2' ) \r\n" +

					"					AND T.STATUS = '5' \r\n" +

					"					AND T.TEST_STEP = '1' \r\n" +

					"					AND T.CREATE_TIME IS NOT NULL \r\n" +

					"					AND T.DATA_AUTH = ? \r\n" +

					"					AND T.CREATE_TIME BETWEEN TO_DATE( TO_CHAR( NOW() - interval '6 DAY', 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n"
					+

					"					AND TO_DATE( TO_CHAR( NOW(), 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n" +

					"				GROUP BY\r\n" +

					"					TO_CHAR( T.CREATE_TIME, 'MM-DD' ),\r\n" +

					"					T3.TEST_RESULT\r\n" +

					"				--ORDER BY\r\n" +

					"					--TO_CHAR( T2.CREATE_TIME, 'MM-DD' )\r\n" +

					"				) T  group by STATIS_DATE \r\n" +

					"			) D \r\n" +

					"		) B ON B.STATIS_DATE = C.TIME \r\n" +

					"	) TEMP_A\r\n" +

					"	LEFT JOIN (\r\n" +

					"	SELECT C\r\n" +

					"		.TIME AS STATIS_DATE,\r\n" +

					"		C.TEMP_DATE,\r\n" +

					"		COALESCE ( B.TOTAL_COUNT, 0 ) AS TOTAL_COUNT \r\n" +

					"	FROM\r\n" +

					"		(\r\n" +

					"		SELECT\r\n" +

					"			TO_CHAR( CURRENT_DATE + s.a , 'MM-DD' ) AS TIME,\r\n" +

					"			TO_CHAR( CURRENT_DATE + s.a , 'YYYY-MM-DD' ) AS TEMP_DATE \r\n" +

					"		FROM\r\n" +

					"			generate_series(-6,0,1) as s(a)\r\n" +

					"		)\r\n" +

					"		C LEFT JOIN (\r\n" +

					"		SELECT COUNT\r\n" +

					"			( T3.ITEM_SN ) AS TOTAL_COUNT,\r\n" +

					"			TO_CHAR( T.CREATE_TIME, 'MM-DD' ) AS STATIS_DATE \r\n" +

					"		FROM\r\n" +

					"			T_QM_INSPECT_PARENT_INFO T3\r\n" +

					"			LEFT JOIN T_QM_INSPECT_INFO T ON T.ID = T3.DOC_ID \r\n" +

					"			AND T.DATA_AUTH = T3.DATA_AUTH\r\n" +

					"			LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID=T2.ID \r\n" +

					"			AND T.DATA_AUTH = T2.DATA_AUTH \r\n" +

					"		WHERE\r\n" +

					"			1 = 1 \r\n" +

					"			AND T.STATUS = '5' \r\n" +

					"			AND T.TEST_STEP = '1' \r\n" +

					"			AND T.CREATE_TIME IS NOT NULL \r\n" +

					"			AND T.DATA_AUTH = ? \r\n" +

					"			AND T.CREATE_TIME BETWEEN TO_DATE( TO_CHAR( NOW() - interval '6 DAY', 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n"
					+

					"			AND TO_DATE( TO_CHAR( NOW(), 'YYYY-MM-DD' ), 'YYYY-MM-DD' ) \r\n" +

					"		GROUP BY\r\n" +

					"			TO_CHAR( T.CREATE_TIME, 'MM-DD' ) \r\n" +

					"		ORDER BY\r\n" +

					"			TO_CHAR( T.CREATE_TIME, 'MM-DD' ) \r\n" +

					"		) B ON B.STATIS_DATE = C.TIME \r\n" +

					"	) TEMP_B ON TEMP_A.STATIS_DATE = TEMP_B.STATIS_DATE \r\n" +

					"ORDER BY\r\n" +

					"	TEMP_A.STATIS_DATE";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
				new Object[] { dataAuth, dataAuth });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * IQC检验看板(即IQC看板)--当天检验单汇总
	 * 
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> dayInspectionList(String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {

			sql = "SELECT T4.VALUE STATUS_NAME, "
//					+ "       ROUND(DECODE(B.TOTAL_COUNT, 0, 0, (A.ACO_COUNT) / B.TOTAL_COUNT), 4) * 100 AS PART_RATE\r\n"
					+ "  A.ACO_COUNT AS PART_RATE"
					+ "  FROM (SELECT COUNT(T.STATUS) AS ACO_COUNT, T.STATUS\r\n"
					+ "          FROM T_QM_INSPECT_INFO T\r\n" + "         WHERE T.TEST_STEP = '1'\r\n"
					+ "           AND TO_CHAR(T.CREATE_TIME, 'YYYY-MM-DD') =\r\n"
					+ "               TO_CHAR(sysdate, 'YYYY-MM-DD')\r\n" + "           AND T.DATA_AUTH = ?\r\n"
					+ "         GROUP BY T.STATUS) A\r\n" 
//					+ "  LEFT JOIN (SELECT COUNT(T.DOC_NO) AS TOTAL_COUNT\r\n"
//					+ "               FROM T_QM_INSPECT_INFO T\r\n" + "             \r\n"
//					+ "              WHERE T.TEST_STEP = '1'\r\n"
//					+ "                AND TO_CHAR(T.CREATE_TIME, 'YYYY-MM-DD') =\r\n"
//					+ "                    TO_CHAR(sysdate, 'YYYY-MM-DD')\r\n" + " AND T.DATA_AUTH = ? "
//					+ "                ) B\r\n" + "    ON 1 = 1\r\n" 
					+ "  LEFT JOIN SY_DICT_VAL T4\r\n"
					+ "    ON A.STATUS = T4.CODE\r\n" + "   AND T4.DICT_CODE = 'QM_DOC_STATUS'";
		} else {
			sql = "SELECT T4.VALUE STATUS_NAME,\r\n"

					+ "					       ROUND(CASE WHEN B.TOTAL_COUNT = 0 THEN 0 ELSE A.ACO_COUNT / B.TOTAL_COUNT END , 4) * 100 AS PART_RATE\r\n"

					+ "					  FROM (SELECT COUNT(T.STATUS) AS ACO_COUNT, T.STATUS\r\n"

					+ "					          FROM T_QM_INSPECT_INFO T WHERE T.TEST_STEP = '1'\r\n"

					+ "					           AND TO_CHAR(T.CREATE_TIME, 'YYYY-MM-DD') =\r\n"

					+ "					               TO_CHAR(NOW(), 'YYYY-MM-DD') AND T.DATA_AUTH = ? \r\n"

					+ "					         GROUP BY T.STATUS) A LEFT JOIN (SELECT COUNT(T.DOC_NO) AS TOTAL_COUNT\r\n"

					+ "					               FROM T_QM_INSPECT_INFO T           \r\n"

					+ "					              WHERE T.TEST_STEP = '1' \r\n"

					+ "					                AND TO_CHAR(T.CREATE_TIME, 'YYYY-MM-DD') =\r\n"

					+ "					                    TO_CHAR(NOW(), 'YYYY-MM-DD')\r\n"

					+ "					                AND T.DATA_AUTH = ? ) B ON 1 = 1\r\n"

					+ "					  LEFT JOIN SY_DICT_VAL T4 ON A.STATUS = T4.CODE\r\n"

					+ "					   AND T4.DICT_CODE = 'QM_DOC_STATUS'";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,
				new Object[] { dataAuth });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	

	/**
	 * 发货看板-销售发货单信息(即采购入库单信息)
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> docInfo(String dataAuth,String whCode) {
		String sql = "SELECT\r\n" + 
				"	T.*,\r\n" + 
				"CASE\r\n" + 
				"		WHEN B.FINISH_TIME > B.PLAN_OUTSTOCK_DATE THEN\r\n" + 
				"		'Y' ELSE 'N' \r\n" + 
				"	END IS_OVERTIME \r\n" + 
				"FROM\r\n" + 
				"	(\r\n" + 
				"	SELECT\r\n" + 
				"	  T8.AREA_SN,\r\n" + 
				"		T1.WH_ID,\r\n" + 
				"		T1.CONNECT_DOC,\r\n" + 
				"		T.DOC_NO,\r\n" + 
				"		T3.CUSTOMER,\r\n" + 
				"		T4.VALUE AS VALUE,\r\n" + 
				"		COALESCE( TO_CHAR( T.PLAN_OUTSTOCK_DATE, 'yyyy-MM-dd' ), '暂无时间' ) PLAN_OUTSTOCK_DATE,\r\n" + 
				"		COALESCE(T5.ITEM_CODE,T7.ITEM_CODE) ITEM_CODE,\r\n" + 
				"		T1.PLAN_QTY,\r\n" + 
				"		T1.OUT_QTY,\r\n" + 
				"	ROUND( ( CASE WHEN T1.PLAN_QTY = '0' THEN 0 ELSE T1.OUT_QTY / T1.PLAN_QTY END ), 4 ) * 100 AS INV_PLAN,\r\n" + 
				"	T.IS_URGENT,\r\n" + 
				"	T.DATA_AUTH \r\n" + 
				"FROM\r\n" + 
				"	T_WMS_OUTSTOCK_DOC T\r\n" + 
				"	LEFT JOIN T_WMS_OUTSTOCK_ITEM T1 ON T.ID = T1.OUTSTOCK_DOC_ID \r\n" + 
				"	AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
				"	LEFT JOIN T_WMS_OUTSTOCK_DETAIL T2 ON T2.ITEM_ID = T1.ID \r\n" + 
				"	AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
				"	LEFT JOIN T_CO_CUSTOMER T3 ON T3.ID = T.CUST_ID \r\n" + 
				"	AND T.DATA_AUTH = T3.DATA_AUTH\r\n" + 
				"	LEFT JOIN SY_DICT_VAL T4 ON T4.CODE = T.DOC_STATUS \r\n" + 
				"	AND T4.DICT_CODE = 'DOC_STATUS'\r\n" + 
				"	LEFT JOIN T_CO_ITEM T5 ON T5.ID = T1.ITEM_CODE_ID \r\n" + 
				"	LEFT JOIN T_CO_BOM T6 ON T6.ID = T1.MODEL_CODE_ID \r\n" + 
				"	LEFT JOIN  T_CO_ITEM T7 ON T7.ID = T6.ITEM_CODE_ID \r\n" + 
				"	LEFT JOIN  T_WMS_AREA T8 ON T8.ID = T1.WH_ID \r\n" + 
				"WHERE\r\n" + 
				"	T.DOC_TYPE = 'DJ12' \r\n" + 
				"	AND T.DOC_STATUS <> '3' \r\n" + 
				"	AND T.DATA_AUTH = ?\r\n" + 
				"	AND T3.CUSTOMER IS NOT NULL \r\n" + 
				"	AND T1.PLAN_QTY IS NOT NULL \r\n" + 
				"	AND T1.OUT_QTY IS NOT NULL \r\n" + 
				"	and t8.AREA_SN=?\r\n" + 
				"GROUP BY\r\n" + 
				"T8.AREA_SN,\r\n" + 
				"	T1.WH_ID,\r\n" + 
				"	T1.CONNECT_DOC,\r\n" + 
				"	T.DOC_NO,\r\n" + 
				"	T3.CUSTOMER,\r\n" + 
				"	T4.VALUE,\r\n" + 
				"	PLAN_OUTSTOCK_DATE,\r\n" + 
				"	COALESCE(T5.ITEM_CODE,T7.ITEM_CODE),\r\n" + 
				"	T1.PLAN_QTY,\r\n" + 
				"	T1.OUT_QTY,\r\n" + 
				"	T.IS_URGENT,\r\n" + 
				"	T.DATA_AUTH,\r\n" + 
				"	T1.FIRST_TIME - T1.CREATE_TIME \r\n" + 
				"	) T\r\n" + 
				"	LEFT JOIN T_WMS_OUTSTOCK_DOC B ON T.DOC_NO = B.DOC_NO \r\n" + 
				"	AND T.DATA_AUTH = B.DATA_AUTH  ORDER BY T.PLAN_OUTSTOCK_DATE DESC";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth,whCode });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 发货看板-最近7天库存周转率
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> inventoryRate(String dataAuth,String whId) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT to_char(to_date(A.STATIS_DATE,'yyyy-MM-dd'),'MM-dd')STATIS_DATE,\r\n" + 
					"        ROUND(NVL(DECODE(((INIT_QTY+ITEM_QTY)/2),0,0,OUT_QTY/((INIT_QTY+ITEM_QTY)/2)),0),4)*100 TURNOVERRATE  \r\n" + 
					"                      FROM (SELECT TO_CHAR(SYSDATE - LEVEL + 1, 'YYYY-MM-DD') STATIS_DATE  \r\n" + 
					"                              FROM DUAL T  \r\n" + 
					"                            CONNECT BY LEVEL <= 7) A  \r\n" + 
					"                      LEFT JOIN (select SUM(NVL(INIT_QTY,0))INIT_QTY,SUM(NVL(ITEM_QTY,0))ITEM_QTY,SUM(NVL(OUT_QTY,0)) OUT_QTY,\r\n" + 
					"                             TO_CHAR(TRUNC(T.STATIS_DATE), 'YYYY-MM-DD') DATE_TIME  \r\n" + 
					"                              from T_WMS_STOCK_STATIS T\r\n" + 
					"                               LEFT JOIN  T_WMS_AREA  T1\r\n" + 
					"                               ON T.WH_CODE=T1.ID\r\n" + 
					"                                  WHERE T.STATIS_DATE >= TRUNC(SYSDATE) - 7  \r\n" + 
					"                                    AND T.STATIS_DATE < TRUNC(SYSDATE) + 1    \r\n" + 
					"                                    AND T.DATA_AUTH=?  \r\n" + 
					"                                    AND T1.AREA_SN=? \r\n" + 
					"                                  GROUP BY TO_CHAR(TRUNC(T.STATIS_DATE), 'YYYY-MM-DD')) T2  \r\n" + 
					"                        ON A.STATIS_DATE = T2.DATE_TIME  \r\n" + 
					"                     ORDER BY STATIS_DATE";
		}else {
			sql = "SELECT to_char(to_date(A.STATIS_DATE,'yyyy-MM-dd'),'MM-dd')STATIS_DATE,\r\n" + 
					"					        round(COALESCE(OUT_QTY/NULLIF(((INIT_QTY+ITEM_QTY)/2),0),0),4)*100 TURNOVERRATE  \r\n" + 
					"					                      FROM (\r\n" + 
					"																SELECT\r\n" + 
					"						TO_CHAR( DATE (T), 'YYYY-MM-DD' ) AS STATIS_DATE \r\n" + 
					"					FROM\r\n" + 
					"						generate_series (( CURRENT_TIMESTAMP - INTERVAL '6 day' ) :: DATE, CURRENT_TIMESTAMP :: DATE, '1 days' ) AS T\r\n" + 
					"																\r\n" + 
					"																) A  \r\n" + 
					"					                      LEFT JOIN (select SUM(COALESCE(INIT_QTY,0))INIT_QTY,SUM(COALESCE(ITEM_QTY,0))ITEM_QTY,SUM(COALESCE(OUT_QTY,0)) OUT_QTY,\r\n" + 
					"					                             TO_CHAR(T.STATIS_DATE, 'YYYY-MM-DD') DATE_TIME  \r\n" + 
					"					                              from T_WMS_STOCK_STATIS T\r\n" + 
					"					                               LEFT JOIN  T_WMS_AREA  T1\r\n" + 
					"					                               ON T.WH_CODE=T1.ID\r\n" + 
					"					                                  WHERE T.STATIS_DATE >= now() - INTERVAL '7 day'\r\n" + 
					"					                                    AND T.STATIS_DATE < now() + INTERVAL '1 day'   \r\n" + 
					"					                                    AND T.DATA_AUTH=?  \r\n" + 
					"					                                    AND T1.AREA_SN=? \r\n" + 
					"					                                  GROUP BY TO_CHAR(T.STATIS_DATE, 'YYYY-MM-DD')) T2  \r\n" + 
					"					                        ON A.STATIS_DATE = T2.DATE_TIME  \r\n" + 
					"					                     ORDER BY STATIS_DATE";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,new Object[] { dataAuth, whId });
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 线体看板-制令单信息
	 * @param kbCode
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> getOrderInfo(String kbCode, String dataAuth) {
		String sql = "SELECT\r\n" + 
				"	T.MO_NUMBER,\r\n" + 
				"	T2.ITEM_CODE AS MODEL_CODE,\r\n" + 
				"	T.PROJECT_ID,\r\n" + 
				"	T.TRACK_TYPE,\r\n" + 
				"	T.PRODUCT_SIDE,\r\n" + 
				"	T3.VALUE PRODUCT_SIDE_NAME,\r\n" + 
				"	B.CUSTOMER,\r\n" + 
				"	A.PROJECT_TYPE,\r\n" + 
				"	C.PLAN_QTY,\r\n" + 
				"	C.OUTPUT_QTY,\r\n" + 
				"	C.INPUT_QTY,\r\n" + 
				"	A.PLAN_QTY PRO_PLAN_QTY,\r\n" + 
				"	A.OUTPUT_QTY PRO_OUTPUT_QTY,\r\n" + 
				"	A.INPUT_QTY PRO_INPUT_QTY \r\n" + 
				"FROM\r\n" + 
				"	T_PM_MO_ONLINE T\r\n" + 
				"	LEFT JOIN T_CO_BOM T1 ON T.MODEL_CODE_ID = T1.ID\r\n" + 
				"	LEFT JOIN T_CO_ITEM T2 ON T1.ITEM_CODE_ID = T2.ID\r\n" + 
				"	LEFT JOIN T_PM_PROJECT_BASE A ON T.PROJECT_ID = A.ID\r\n" + 
				"	LEFT JOIN T_CO_CUSTOMER B ON A.CUST_ID = B.ID \r\n" + 
				"	AND A.DATA_AUTH = B.DATA_AUTH\r\n" + 
				"	LEFT JOIN T_PM_MO_BASE C ON T.MO_NUMBER = C.MO_NUMBER \r\n" + 
				"	AND T.DATA_AUTH = C.DATA_AUTH\r\n" + 
				"	LEFT JOIN SY_DICT_VAL T3 ON T.PRODUCT_SIDE = T3.CODE \r\n" + 
				"	AND T3.DICT_CODE = 'PRODUCT_SIDE'\r\n" + 
				"	LEFT JOIN T_CO_KANBAN_CONFIG KB ON T.AREA_ID = KB.AREA_ID\r\n" + 
				"WHERE\r\n" + 
				"	KB.KANBAN_CODE = ? \r\n" + 
				"	AND T.DATA_AUTH = ?";
		
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,new Object[] {kbCode, dataAuth });
//		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 线体看板-产品过站信息
	 * @param kbCode
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> productStationInfo(String dataAuth, String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		Map<String, String> params = new HashMap<String, String>();
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT DISTINCT\r\n" + 
					"	T1.DEVICE_SEQ,\r\n" + 
					"	T1.TABLE_NO,\r\n" + 
					"	T1.LOADPOINT,\r\n" + 
					"	T1.CHANEL_SN,\r\n" + 
					"	T4.ITEM_CODE,\r\n" + 
					"	(\r\n" + 
					"	SELECT\r\n" + 
					"		coalesce( SUM( TA1.ITEM_QTY ), 0 ) \r\n" + 
					"	FROM\r\n" + 
					"		V_WIP_STATION_ITEM TA1 \r\n" + 
					"	WHERE\r\n" + 
					"		TA1.MO_NUMBER = T1.MO_NUMBER \r\n" + 
					"		AND TA1.DATA_AUTH = T1.DATA_AUTH \r\n" + 
					"		AND TA1.TRACK_TYPE = T1.TRACK_TYPE \r\n" + 
					"		AND TA1.LOADPOINT = T1.LOADPOINT \r\n" + 
					"		AND TA1.CHANEL_SN = T1.CHANEL_SN \r\n" + 
					"		AND TA1.ITEM_CODE_ID = T1.ITEM_CODE_ID \r\n" + 
					"	) AS ITEM_QTY,\r\n" + 
//					"	( SELECT ITEM_QTY FROM T_CO_LOW_WARNING_CONFIG WHERE PRODUCT_STEP = T2.PRODUCT_STEP AND DATA_AUTH =: DATA_AUTH \r\n" + 
"	( SELECT ITEM_QTY FROM T_CO_LOW_WARNING_CONFIG WHERE PRODUCT_STEP = T2.PRODUCT_STEP AND DATA_AUTH = ?  \r\n" + 
					"	) AS WARNNUM \r\n" + 
					"FROM\r\n" + 
					"	T_CO_MATERIAL_ONLINE T1\r\n" + 
					"	LEFT JOIN T_PM_PROJECT_BASE T2 ON T1.PROJECT_ID = T2.ID \r\n" + 
					"	LEFT JOIN T_CO_AREA T3 ON T1.AREA_ID=T3.ID\r\n" + 
					"	LEFT JOIN T_CO_ITEM T4 ON T1.ITEM_CODE_ID=T4.ID\r\n" + 
					"WHERE\r\n" + 
					"	(\r\n" + 
					"	SELECT\r\n" + 
					"		coalesce( SUM( TA1.ITEM_QTY ), 0 ) \r\n" + 
					"	FROM\r\n" + 
					"		V_WIP_STATION_ITEM TA1 \r\n" + 
					"	WHERE\r\n" + 
					"		TA1.MO_NUMBER = T1.MO_NUMBER \r\n" + 
					"		AND TA1.DATA_AUTH = T1.DATA_AUTH \r\n" + 
					"		AND TA1.TRACK_TYPE = T1.TRACK_TYPE \r\n" + 
					"		AND TA1.LOADPOINT = T1.LOADPOINT \r\n" + 
					"		AND TA1.CHANEL_SN = T1.CHANEL_SN \r\n" + 
					"		AND TA1.ITEM_CODE_ID = T1.ITEM_CODE_ID \r\n" + 
//					"	) <= ( SELECT ITEM_QTY FROM T_CO_LOW_WARNING_CONFIG WHERE PRODUCT_STEP = T2.PRODUCT_STEP AND DATA_AUTH =: DATA_AUTH2 \r\n" + 
"	) <= ( SELECT ITEM_QTY FROM T_CO_LOW_WARNING_CONFIG WHERE PRODUCT_STEP = T2.PRODUCT_STEP AND DATA_AUTH =? \r\n" + 
					"	) \r\n" + 
//					"	AND T1.DATA_AUTH =: DATA_AUTH3 \r\n" + 
//					"	AND T3.AREA_SN IN ( SELECT AREA_SN FROM T_CO_AREA TA WHERE TA.AREA_SN = : AREA_SN OR TA.PARENT_SN = : AREA_SN2 \r\n" + 
"	AND T1.DATA_AUTH =? \r\n" + 
"	AND T3.AREA_SN IN ( SELECT AREA_SN FROM T_CO_AREA TA WHERE TA.AREA_SN = ?  OR TA.PARENT_SN = ? \r\n" + 
					"	)";
		}else {
			sql = "SELECT DISTINCT\r\n" + 
					"						T1.DEVICE_SEQ,\r\n" + 
					"						T1.TABLE_NO,\r\n" + 
					"						T1.LOADPOINT,\r\n" + 
					"						T1.CHANEL_SN,\r\n" + 
					"						T4.ITEM_CODE,\r\n" + 
					"						(\r\n" + 
					"						SELECT\r\n" + 
					"							coalesce( SUM( TA1.ITEM_QTY ), 0 ) \r\n" + 
					"						FROM\r\n" + 
					"							V_WIP_STATION_ITEM TA1 \r\n" + 
					"						WHERE\r\n" + 
					"							TA1.MO_NUMBER = T1.MO_NUMBER \r\n" + 
					"							AND TA1.DATA_AUTH = T1.DATA_AUTH \r\n" + 
					"							AND TA1.TRACK_TYPE = T1.TRACK_TYPE \r\n" + 
					"							AND TA1.LOADPOINT = T1.LOADPOINT \r\n" + 
					"							AND TA1.CHANEL_SN = T1.CHANEL_SN \r\n" + 
					"							AND TA1.ITEM_CODE_ID = T1.ITEM_CODE_ID \r\n" + 
					"						) AS ITEM_QTY,\r\n" + 
					"	( SELECT ITEM_QTY FROM T_CO_LOW_WARNING_CONFIG WHERE PRODUCT_STEP = T2.PRODUCT_STEP AND DATA_AUTH =? \r\n" + 
					"						) AS WARNNUM \r\n" + 
					"					FROM\r\n" + 
					"						T_CO_MATERIAL_ONLINE T1\r\n" + 
					"						LEFT JOIN T_PM_PROJECT_BASE T2 ON T1.PROJECT_ID = T2.ID \r\n" + 
					"						LEFT JOIN T_CO_AREA T3 ON T1.AREA_ID=T3.ID\r\n" + 
					"						LEFT JOIN T_CO_ITEM T4 ON T1.ITEM_CODE_ID=T4.ID\r\n" + 
					"					WHERE\r\n" + 
					"						(\r\n" + 
					"						SELECT\r\n" + 
					"							coalesce( SUM( TA1.ITEM_QTY ), 0 ) \r\n" + 
					"						FROM\r\n" + 
					"							V_WIP_STATION_ITEM TA1 \r\n" + 
					"						WHERE\r\n" + 
					"							TA1.MO_NUMBER = T1.MO_NUMBER \r\n" + 
					"							AND TA1.DATA_AUTH = T1.DATA_AUTH \r\n" + 
					"							AND TA1.TRACK_TYPE = T1.TRACK_TYPE \r\n" + 
					"							AND TA1.LOADPOINT = T1.LOADPOINT \r\n" + 
					"							AND TA1.CHANEL_SN = T1.CHANEL_SN \r\n" + 
					"							AND TA1.ITEM_CODE_ID = T1.ITEM_CODE_ID \r\n" + 
					"	) <= ( SELECT ITEM_QTY FROM T_CO_LOW_WARNING_CONFIG WHERE PRODUCT_STEP = T2.PRODUCT_STEP AND DATA_AUTH =? \r\n" + 
					"						) \r\n" + 
					"	AND T1.DATA_AUTH =? \r\n" + 
					"	AND T3.AREA_SN IN ( SELECT AREA_SN FROM T_CO_AREA TA WHERE TA.AREA_SN =? OR TA.PARENT_SN = ?\r\n" + 
					"						)";
		}
//		params.put("DATA_AUTH", dataAuth);
//		params.put("DATA_AUTH2", dataAuth);
//		params.put("DATA_AUTH3", dataAuth);
//		params.put("AREA_SN", whCode);
//		params.put("AREA_SN2", whCode);
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,new Object[] {dataAuth, dataAuth , dataAuth, whCode, whCode});
//		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	

	/**
	 * 车间看板-线长
	 * @param kbCode
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> lineInfo(String kbCode,String dataAuth) {
		String sql =  " SELECT T.AREA_SN, T.KB_DATA_AUTH, T.KANBAN_NAME, T2.PHOTO_NAME AS IMG,T2.NAME\r\n" + "  FROM T_CO_KANBAN_CONFIG T\r\n"
				+ "  LEFT JOIN SY_USER T2\r\n" + "    ON T.CREATE_USER = T2.ID\r\n" + " WHERE 1 = 1\r\n"
				+ "   AND T.KANBAN_CODE = :KBCODE AND  T.DATA_AUTH= :DATA_AUTH  ";
		Map<String, String> params = new HashMap<String, String>();
		params.put("KBCODE", kbCode);
		params.put("DATA_AUTH", dataAuth);
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	  * 车间看板--看板配置及用户信息
	 * @param kbCode
	 * @return
	 */
	public List<Map<String, Object>> kanbanConfigInfo(String kbCode,String dataAuth) {
		String sql =  " SELECT T.AREA_SN, T.KB_DATA_AUTH, T.KANBAN_NAME, T2.PHOTO_NAME,T2.NAME,T4.VALUE AS WORK_CLASS\r\n" + "  FROM T_CO_KANBAN_CONFIG T\r\n"
				+ "  LEFT JOIN SY_USER T2\r\n" + "    ON T.CREATE_USER = T2.ID LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL T3 ON T.ID= T3.CODE\r\n" + 
						"LEFT JOIN SY_DICT_VAL T4\r\n" + 
						"ON T3.WORK_CLASS = T4.CODE\r\n" + 
						"AND T4.DICT_CODE = 'CALW_GROUP'\r\n" + " WHERE 1 = 1\r\n"
				+ "   AND T.KANBAN_CODE = :KBCODE AND  T.DATA_AUTH= :DATA_AUTH ";
		Map<String, String> params = new HashMap<String, String>();
		params.put("KBCODE", kbCode);
		params.put("DATA_AUTH", dataAuth);
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	  * 车间看板--线体设备综合效率
	 * @param kbCode
	 * @return
	 */
	public List<Map<String, Object>> lineRate(String kbCode, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		Map<String, String> params = new HashMap<String, String>();
		
		if ("oracle".equals(type) || "dm".equals(type)) {
//			  sql = " SELECT\r\n" + 
//			  		"	OVERALL_NO,\r\n" + 
//			  		"	coalesce( DECODE( OVERALL_NO, 0, 0, ( coalesce( RATE, 0 ) / OVERALL_NO ) * 100 ), 2 ) AS OVERALL_RATE,\r\n" + 
//			  		"	CALENDAR_ID,\r\n" + 
//			  		"	AREA_TYPE,\r\n" + 
//			  		"	RN \r\n" + 
//			  		"FROM\r\n" + 
//			  		"	(\r\n" + 
//			  		"	SELECT\r\n" + 
//			  		"		SUM( coalesce( T1.STANDARD_TIME, 0 ) * T.MO_OUTPUT ) RATE,\r\n" + 
//			  		"		(\r\n" + 
//			  		"		CASE\r\n" + 
//			  		"				\r\n" + 
//			  		"				WHEN T2.CALENDAR_ID IS NULL THEN\r\n" + 
//			  		"				0 ELSE (\r\n" + 
//			  		"				SELECT\r\n" + 
//			  		"					SUM( BB.SUMTIME ) \r\n" + 
//			  		"				FROM\r\n" + 
//			  		"					(\r\n" + 
//			  		"					SELECT\r\n" + 
//			  		"						( F.WORK_END - F.WORK_BEGIN ) * 24 * 60 * 60 - ( F.REST_TOTAL_TIME * 60 ) SUMTIME \r\n" + 
//			  		"					FROM\r\n" + 
//			  		"						T_CO_CALENDAR_WORKTIME F \r\n" + 
//			  		"					WHERE\r\n" + 
//			  		"						F.CALENDAR_ID = T2.CALENDAR_ID \r\n" + 
//			  		"						AND TO_CHAR( sysdate, 'HH24' ) > TO_CHAR( F.WORK_BEGIN, 'HH24' ) UNION ALL\r\n" + 
//			  		"					SELECT\r\n" + 
//			  		"						( TO_DATE( TO_CHAR( sysdate, 'HH24:MI:SS' ), 'HH24:MI:SS' ) - TO_DATE( TO_CHAR( F.WORK_BEGIN, 'HH24:MI:SS' ), 'HH24:MI:SS' ) ) * 24 * 60 * 60 - ( F.REST_TOTAL_TIME * 60 ) SUMTIME \r\n" + 
//			  		"					FROM\r\n" + 
//			  		"						T_CO_CALENDAR_WORKTIME F \r\n" + 
//			  		"					WHERE\r\n" + 
//			  		"						F.CALENDAR_ID = T2.CALENDAR_ID \r\n" + 
//			  		"						AND TO_CHAR( sysdate, 'HH24:MI:SS' ) >= TO_CHAR( F.WORK_BEGIN, 'HH24:MI:SS' ) \r\n" + 
//			  		"						AND TO_CHAR( sysdate, 'HH24:MI:SS' ) < TO_CHAR( F.WORK_END, 'HH24:MI:SS' ) \r\n" + 
//			  		"					) BB \r\n" + 
//			  		"				) \r\n" + 
//			  		"			END \r\n" + 
//			  		"			) OVERALL_NO， T2.CALENDAR_ID,\r\n" + 
//			  		"			T2.AREA_TYPE,\r\n" + 
//			  		"			ROW_NUMBER ( ) OVER ( PARTITION BY T.AREA_SN ORDER BY T2.AREA_TYPE DESC ) RN \r\n" + 
//			  		"		FROM\r\n" + 
//			  		"			T_MID_PRODUCT_STATISTIC T\r\n" + 
//			  		"			LEFT JOIN T_CO_AREA T4 ON T4.AREA_SN = T.AREA_SN\r\n" + 
//			  		"			LEFT JOIN T_CO_KANBAN_CONFIG A ON T.AREA_SN = A.AREA_SN\r\n" + 
//			  		"			LEFT JOIN T_PM_MO_BASE T3 ON T.MO_NUMBER = T3.MO_NUMBER \r\n" + 
//			  		"			AND T4.ID = T3.AREA_ID \r\n" + 
//			  		"			AND T.DATA_AUTH = T3.DATA_AUTH\r\n" + 
//			  		"			LEFT JOIN T_CO_STANDARD_TIME T1 ON T1.MODEL_CODE_ID = T3.MODEL_CODE_ID \r\n" + 
//			  		"			AND T.AREA_SN = T1.AREA_SN \r\n" + 
//			  		"			AND T1.PRODUCT_STEP = T3.PRODUCT_STEP \r\n" + 
//			  		"			AND T1.DATA_AUTH = T.DATA_AUTH\r\n" + 
//			  		"			LEFT JOIN V_APS_CALENDAR_INFO T2 ON T2.AREA_SN = T.AREA_SN \r\n" + 
//			  		"			AND T.DATA_AUTH = T2.DATA_AUTH \r\n" + 
//			  		"			AND START_DATE <= TRUNC( sysdate ) \r\n" + 
//			  		"			AND END_DATE >= TRUNC( sysdate ) \r\n" + 
//			  		"		WHERE\r\n" + 
////			  		"			A.KANBAN_CODE = :KBCODE\r\n" + 
////			  		"			AND "
//			  		 " T.DATA_AUTH = :DATA_AUTH\r\n" + 
//			  		"			AND TO_CHAR( T.WORK_DATE, 'yyyy-MM-dd' ) = SUBSTR( TO_CHAR( sysdate, 'YYYY-MM-DD HH24:MI:SS' ), 1, 10 ) \r\n" + 
//			  		"		GROUP BY\r\n" + 
//			  		"			T.BEGIN_TIME,\r\n" + 
//			  		"			T2.CALENDAR_ID,\r\n" + 
//			  		"			T.AREA_SN,\r\n" + 
//			  		"			T2.AREA_TYPE \r\n" + 
//			  		"		) \r\n" + 
//			  		"WHERE\r\n" + 
//			  		"	RN = 1 ";
//			sql="SELECT A.*,(B.STANDARD_TIME/60) AS STANDARD_TIME\r\n" + 
//					"FROM \r\n" + 
//					"   ( SELECT \r\n" + 
//					"		    A.AREA_SN,\r\n" + 
//					"        T4.AREA_NAME AS COMPARE_NO,\r\n" + 
//					"        SUM(COALESCE(T.MO_OUTPUT, 0)) AS COMPARE_NUM\r\n" + 
//					"			\r\n" + 
//					"        \r\n" + 
//					"    FROM \r\n" + 
//					"        T_MID_PRODUCT_STATISTIC T\r\n" + 
//					"        LEFT JOIN T_CO_AREA A ON T.AREA_SN = A.ID AND T.DATA_AUTH = A.DATA_AUTH\r\n" + 
//					"        LEFT JOIN T_CO_KANBAN_CONFIG KB ON A.PARENT_SN = KB.AREA_SN \r\n" + 
//					"        LEFT JOIN T_PM_MO_BASE T3 ON T.MO_NUMBER = T3.MO_NUMBER\r\n" + 
//					"        LEFT JOIN T_CO_AREA T4 ON T.AREA_SN = T4.ID\r\n" + 
//					"        LEFT JOIN T_CO_STANDARD_TIME T1 ON T.AREA_SN = T1.AREA_SN AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
//					"        LEFT JOIN V_APS_CALENDAR_INFO T2 ON T2.AREA_SN = T.AREA_SN \r\n" + 
//					"                                          AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
//					"                                          AND START_DATE <= TRUNC(sysdate) \r\n" + 
//					"                                          AND END_DATE >= TRUNC(sysdate)\r\n" + 
//					"    WHERE \r\n" + 
//					"        TO_CHAR(T.WORK_DATE, 'yyyy-MM-dd') = SUBSTR(TO_CHAR(sysdate, 'YYYY-MM-DD HH24:MI:SS'), 1, 10)\r\n" + 
//					"			AND KB.KANBAN_CODE =:KBCODE\r\n" + 
//					"    GROUP BY \r\n" + 
//					"        A.AREA_SN, T2.CALENDAR_ID, T2.AREA_TYPE, T4.AREA_NAME\r\n" + 
//					"    ORDER BY \r\n" + 
//					"        A.AREA_SN )  A\r\n" + 
//					"				LEFT JOIN T_CO_STANDARD_TIME B ON  A.AREA_SN=B.AREA_SN";
			sql="SELECT A.*, (B.STANDARD_TIME / 60) AS STANDARD_TIME\r\n" + 
					"FROM (\r\n" + 
					"\r\n" + 
					"(SELECT\r\n" + 
					"	--TO_CHAR(MAX(BEGIN_TIME), 'HH24') AS IN_TIME,\r\n" + 
					"	SUM_CHECK AS COMPARE_NO,\r\n" + 
					"	AREA_SN,\r\n" + 
					"\r\n" + 
					"	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + 
					"	T3.GROUP_CODE\r\n" + 
					"FROM\r\n" + 
					"	T_CO_TECHNICS T1\r\n" + 
					"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
					"	T2.TECH_ID = T1.ID\r\n" + 
					"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" + 
					"WHERE\r\n" + 
					"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS  COMPARE_NUM\r\n" + 
					"	\r\n" + 
					"FROM\r\n" + 
					"	(SELECT MAX(BEGIN_TIME) AS BEGIN_TIME, SUM_CHECK,AREA_SN, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG FROM \r\n" + 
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
					"							select t.AREA_SN,T.KANBAN_NAME from T_CO_KANBAN_CONFIG t   WHERE 1=1 AND T.KANBAN_CODE=:kbCode) A\r\n" + 
					"							LEFT JOIN T_CO_AREA AREA ON  AREA.PARENT_SN=A.AREA_SN)\r\n" + 
					"				AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') =TO_CHAR(SYSDATE,'yyyy-MM-dd')\r\n" + 
					"--			AND T1.IN_TIME BETWEEN TO_DATE('2023-10-19 00:00:00', 'yyyy-MM-dd HH24:mi:ss') AND TO_DATE('2023-10-19 23:59:59', 'yyyy-MM-dd HH24:mi:ss')\r\n" + 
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
					"	SUM_CHECK, AREA_SN) A\r\n" + 
					"LEFT JOIN T_CO_STANDARD_TIME B ON A.AREA_SN = B.AREA_SN)";
		  }else {
			  sql=" SELECT\r\n" + 
			  		"    A.*,\r\n" + 
			  		"    (B.STANDARD_TIME / 60) AS STANDARD_TIME\r\n" + 
			  		"FROM\r\n" + 
			  		"    (\r\n" + 
			  		"        (\r\n" + 
			  		"            SELECT\r\n" + 
			  		"                SUM_CHECK AS COMPARE_NO,\r\n" + 
			  		"                AREA_SN,\r\n" + 
			  		"                SUM (\r\n" + 
			  		"                    CASE\r\n" + 
			  		"                        WHEN GROUP_CODE = (\r\n" + 
			  		"                            SELECT\r\n" + 
			  		"                                T3.GROUP_CODE\r\n" + 
			  		"                            FROM\r\n" + 
			  		"                                T_CO_TECHNICS T1\r\n" + 
			  		"                                LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON T2.TECH_ID = T1.ID\r\n" + 
			  		"                                LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID = T3.ID\r\n" + 
			  		"                            WHERE\r\n" + 
			  		"                                T1.MO_NUMBER = WIP.MO_NUMBER\r\n" + 
			  		"                        )\r\n" + 
			  		"                        AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0)\r\n" + 
			  		"                        ELSE 0\r\n" + 
			  		"                    END\r\n" + 
			  		"                ) AS COMPARE_NUM\r\n" + 
			  		"            FROM\r\n" + 
			  		"                (\r\n" + 
			  		"                    SELECT\r\n" + 
			  		"                        MAX(BEGIN_TIME) AS BEGIN_TIME,\r\n" + 
			  		"                        SUM_CHECK,\r\n" + 
			  		"                        AREA_SN,\r\n" + 
			  		"                        MO_NUMBER,\r\n" + 
			  		"                        PRO_SN,\r\n" + 
			  		"                        MAX(PRO_QTY) AS PRO_QTY,\r\n" + 
			  		"                        GROUP_CODE,\r\n" + 
			  		"                        MAX(ERROR_FLAG) AS ERROR_FLAG\r\n" + 
			  		"                    FROM\r\n" + 
			  		"                        (\r\n" + 
			  		"                            SELECT\r\n" + 
			  		"                                A.BEGIN_TIME,\r\n" + 
			  		"                                A.SUM_CHECK,\r\n" + 
			  		"                                A.AREA_SN,\r\n" + 
			  		"                                A.MO_NUMBER,\r\n" + 
			  		"                                A.PRO_SN,\r\n" + 
			  		"                                B.PRO_QTY,\r\n" + 
			  		"                                B.GROUP_CODE,\r\n" + 
			  		"                                B.ERROR_FLAG\r\n" + 
			  		"                            FROM\r\n" + 
			  		"                                (\r\n" + 
			  		"                                    SELECT\r\n" + 
			  		"                                        T1.IN_TIME AS BEGIN_TIME,\r\n" + 
			  		"                                        MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" + 
			  		"                                        T3.AREA_SN,\r\n" + 
			  		"                                        T1.MO_NUMBER,\r\n" + 
			  		"                                        T1.PRO_SN,\r\n" + 
			  		"                                        T1.ID\r\n" + 
			  		"                                    FROM\r\n" + 
			  		"                                        T_WIP_DETAIL T1\r\n" + 
			  		"                                        LEFT JOIN T_PM_MO_BASE T2 ON T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
			  		"                                        LEFT JOIN T_CO_AREA T3 ON T2.AREA_ID = T3.ID\r\n" + 
			  		"                                        LEFT JOIN T_CO_BOM T5 ON T2.MODEL_CODE_ID = T5.ID\r\n" + 
			  		"                                        LEFT JOIN T_CO_ITEM T4 ON T5.ITEM_CODE_ID = T4.ID\r\n" + 
			  		"                                    WHERE\r\n" + 
			  		"                                        1 = 1\r\n" + 
			  		"                                        AND T1.DATA_AUTH = :DATA_AUTH\r\n" + 
			  		"                                        AND T3.ID IN (\r\n" + 
			  		"                                            SELECT\r\n" + 
			  		"                                                AREA.ID AS AREA_SN\r\n" + 
			  		"                                            FROM\r\n" + 
			  		"                                                (\r\n" + 
			  		"                                                    SELECT\r\n" + 
			  		"                                                        t.AREA_SN,\r\n" + 
			  		"                                                        T.KANBAN_NAME\r\n" + 
			  		"                                                    FROM\r\n" + 
			  		"                                                        T_CO_KANBAN_CONFIG t\r\n" + 
			  		"                                                    WHERE\r\n" + 
			  		"                                                        1 = 1\r\n" + 
			  		"                                                        AND T.KANBAN_CODE = :kbCode\r\n" + 
			  		"                                                ) A\r\n" + 
			  		"                                                LEFT JOIN T_CO_AREA AREA ON AREA.PARENT_SN = A.AREA_SN\r\n" + 
			  		"                                        )\r\n" + 
			  		"                                        AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') = TO_CHAR(current_date  , 'yyyy-MM-dd')\r\n" + 
			  		"                                    GROUP BY\r\n" + 
			  		"                                        T3.AREA_SN,\r\n" + 
			  		"                                        T1.MO_NUMBER,\r\n" + 
			  		"                                        T1.PRO_SN,\r\n" + 
			  		"                                        T1.ID,\r\n" + 
			  		"                                        T1.IN_TIME\r\n" + 
			  		"                                ) A\r\n" + 
			  		"                                LEFT JOIN (\r\n" + 
			  		"                                    SELECT\r\n" + 
			  		"                                        T.ID,\r\n" + 
			  		"                                        T.PRO_SN,\r\n" + 
			  		"                                        T.PRO_QTY,\r\n" + 
			  		"                                        T.GROUP_CODE,\r\n" + 
			  		"                                        T.MO_NUMBER,\r\n" + 
			  		"                                        T.ERROR_FLAG,\r\n" + 
			  		"                                        T10.PROJECT_NO,\r\n" + 
			  		"                                        T.IN_TIME\r\n" + 
			  		"                                    FROM\r\n" + 
			  		"                                        T_WIP_DETAIL T\r\n" + 
			  		"                                        LEFT JOIN T_PM_PROJECT_BASE T10 ON T10.ID = T.PROJECT_ID\r\n" + 
			  		"                                ) B ON B.ID = A.ID\r\n" + 
			  		"                        ) C\r\n" + 
			  		"                    GROUP BY\r\n" + 
			  		"                        AREA_SN,\r\n" + 
			  		"                        MO_NUMBER,\r\n" + 
			  		"                        GROUP_CODE,\r\n" + 
			  		"                        PRO_SN,\r\n" + 
			  		"                        SUM_CHECK\r\n" + 
			  		"                ) WIP\r\n" + 
			  		"            WHERE\r\n" + 
			  		"                GROUP_CODE IS NOT NULL\r\n" + 
			  		"            GROUP BY\r\n" + 
			  		"                SUM_CHECK,\r\n" + 
			  		"                AREA_SN\r\n" + 
			  		"        ) A\r\n" + 
			  		"        LEFT JOIN T_CO_STANDARD_TIME B ON A.AREA_SN = B.AREA_SN\r\n" + 
			  		"    )";
		  }	  
		params.put("kbCode", kbCode);
		params.put("DATA_AUTH", dataAuth);
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	  * 车间看板--产品生产数量
	 * @param kbCode
	 * @return
	 */
	public List<Map<String, Object>> productNum(String kbCode, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql  = "SELECT T.MODEL_CODE AS PRODUCT_NAME, SUM(T.PRO_QTY)AS PRODUCT_NUM\r\n" + 
				"FROM T_WIP_TRACKING T\r\n" + 
				"LEFT JOIN T_CO_KANBAN_CONFIG KB\r\n" + 
				"  ON T.WORK_STATIONSN = KB.AREA_SN\r\n" + 
				" AND KB.KANBAN_CODE = :KBCODE\r\n" + 
				"WHERE T.DATA_AUTH = :DATA_AUTH\r\n" + 
				"GROUP BY  T.MODEL_CODE" 
				;
		Map<String, String> params = new HashMap<String, String>();
		params.put("KBCODE", kbCode);
		params.put("DATA_AUTH", dataAuth);
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	  * 车间看板--AOI不良
	 * @param kbCode
	 * @return
	 */
	public List<Map<String, Object>> aoiBad(String whCode, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql  = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql = "SELECT \r\n" + 
					"    B.ERROR_NAME AS AOI_NO,\r\n" + 
					"    B.BAD_NUM AS AOIBAD_NUM,\r\n" + 
					"		B.BAD_NUM / TOTAL_SUM AS AOI_BAD_RATE	\r\n" + 
					"\r\n" + 
					"FROM (\r\n" + 
					"    SELECT\r\n" + 
					"        COALESCE(SUM(T.NG_QTY), 0) AS BAD_NUM,\r\n" + 
					"        T.WORK_STATIONSN,\r\n" + 
					"        A.ERROR_NAME\r\n" + 
					"    FROM\r\n" + 
					"        T_WIP_ERROR T\r\n" + 
					"    LEFT JOIN\r\n" + 
					"        T_CO_ERROR_CODE A ON T.ERROR_CODE = A.ERROR_CODE AND T.DATA_AUTH = A.DATA_AUTH\r\n" + 
					"    WHERE\r\n" + 
					"        TO_CHAR(T.CREATE_TIME, 'YYYY-MM-DD') = TO_CHAR(SYSDATE, 'YYYY-MM-DD')\r\n" + 
					"    GROUP BY\r\n" + 
					"        T.WORK_STATIONSN,\r\n" + 
					"        A.ERROR_NAME\r\n" + 
					"    ORDER BY\r\n" + 
					"        BAD_NUM DESC\r\n" + 
					") B\r\n" + 
					"LEFT JOIN\r\n" + 
					"T_CO_AREA AREA1 ON AREA1.AREA_SN= B.WORK_STATIONSN \r\n" + 
					"LEFT JOIN T_CO_AREA AREA2 ON AREA2.AREA_SN=AREA1.PARENT_SN\r\n" + 
					"LEFT JOIN T_CO_AREA AREA3 ON AREA3.AREA_SN=AREA2.PARENT_SN\r\n" + 
					"		\r\n" + 
					"CROSS JOIN (\r\n" + 
					"    SELECT\r\n" + 
					"        COALESCE(SUM(BAD_NUM), 0) AS TOTAL_SUM\r\n" + 
					"    FROM\r\n" + 
					"        (\r\n" + 
					"            SELECT\r\n" + 
					"                COALESCE(SUM(T.NG_QTY), 0) AS BAD_NUM\r\n" + 
					"            FROM\r\n" + 
					"                T_WIP_ERROR T\r\n" + 
					"        )\r\n" + 
					") " + 
					"WHERE AREA3.AREA_SN=:AREA_SN \r\n "+"AND   ROWNUM <= 5";
			 }else {
				 sql="SELECT\r\n" + 
				 		"B.ERROR_NAME AS AOI_NO,\r\n" + 
				 		"B.BAD_NUM AS AOIBAD_NUM,\r\n" + 
				 		"B.BAD_NUM / TOTAL_SUM AS AOI_BAD_RATE	\r\n" + 
				 		"FROM (\r\n" + 
				 		"SELECT\r\n" + 
				 		"COALESCE(SUM(T.NG_QTY), 0) AS BAD_NUM,\r\n" + 
				 		"T.WORK_STATIONSN,\r\n" + 
				 		"A.ERROR_NAME\r\n" + 
				 		"FROM\r\n" + 
				 		"T_WIP_ERROR T\r\n" + 
				 		"LEFT JOIN\r\n" + 
				 		"T_CO_ERROR_CODE A ON T.ERROR_CODE = A.ERROR_CODE AND T.DATA_AUTH = A.DATA_AUTH\r\n" + 
				 		"WHERE\r\n" + 
				 		"TO_CHAR(T.CREATE_TIME, 'YYYY-MM-DD') = TO_CHAR(CURRENT_DATE, 'YYYY-MM-DD')\r\n" + 
				 		"GROUP BY\r\n" + 
				 		"T.WORK_STATIONSN,\r\n" + 
				 		"A.ERROR_NAME\r\n" + 
				 		"ORDER BY\r\n" + 
				 		"BAD_NUM DESC\r\n" + 
				 		") B\r\n" + 
				 		"LEFT JOIN\r\n" + 
				 		"T_CO_AREA AREA1 ON AREA1.AREA_SN = B.WORK_STATIONSN\r\n" + 
				 		"LEFT JOIN\r\n" + 
				 		"T_CO_AREA AREA2 ON AREA2.AREA_SN = AREA1.PARENT_SN\r\n" + 
				 		"LEFT JOIN\r\n" + 
				 		"T_CO_AREA AREA3 ON AREA3.AREA_SN = AREA2.PARENT_SN\r\n" + 
				 		"CROSS JOIN (\r\n" + 
				 		"SELECT\r\n" + 
				 		"COALESCE(SUM(BAD_NUM), 0) AS TOTAL_SUM\r\n" + 
				 		"FROM (\r\n" + 
				 		"SELECT\r\n" + 
				 		"COALESCE(SUM(T.NG_QTY), 0) AS BAD_NUM\r\n" + 
				 		"FROM\r\n" + 
				 		"T_WIP_ERROR T\r\n" + 
				 		") S\r\n" + 
				 		") T\r\n" + 
				 		"WHERE\r\n" + 
				 		"AREA3.AREA_SN = :AREA_SN\r\n" + 
				 		"LIMIT\r\n" + 
				 		"5";
			 }
		Map<String, String> params = new HashMap<String, String>();
		params.put("AREA_SN", whCode);
//		params.put("DATA_AUTH", dataAuth);
//		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,params);
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	  * 车间看板--线体直通率对比
	 * @param kbCode
	 * @return
	 */
	public List<Map<String, Object>> linePassRate(String kbCode, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql  = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
//		sql = "SELECT T.BEGIN_TIME,\r\n" + "       T.END_TIME,\r\n"
//				+ "       SUBSTR(T.BEGIN_TIME, 12, 8) BEGIN_TIME_FORMAT,\r\n"
//				+ "       SUBSTR(T.END_TIME, 12, 8) END_TIME_FORMAT,\r\n"
//				+ "       SUBSTR(T.BEGIN_TIME, 12, 2) || '-' || SUBSTR(T.END_TIME, 12, 2) PA_NO,\r\n"
//				+ "       SUM(T.OK_QTY) OK_QTY,\r\n" + "       SUM(T.MO_INPUT) MO_INPUT,\r\n"
//				+ "       (SELECT coalesce(SUM(coalesce(T1.NG_QTY, 0)), 0)\r\n" + "          FROM T_WIP_ERROR T1\r\n"
//				+ "         WHERE T1.TEST_TIME > TO_DATE(T.BEGIN_TIME, 'YYYY-MM-DD HH24:MI:SS')\r\n"
//				+ "           AND T1.TEST_TIME < TO_DATE(T.END_TIME, 'YYYY-MM-DD HH24:MI:SS')) PD_RATE,\r\n"
//				+ "       CASE\r\n" + "         WHEN (ROUND(SUM(T.OK_QTY) / DECODE(SUM(T.MO_INPUT),\r\n"
//				+ "                                            0,\r\n"
//				+ "                                            SUM(T.OK_QTY),\r\n"
//				+ "                                            SUM(T.MO_INPUT)),\r\n"
//				+ "                     4)) > 1 THEN\r\n" + "          1\r\n" + "         ELSE\r\n"
//				+ "          (ROUND(SUM(T.OK_QTY) /\r\n"
//				+ "                 DECODE(SUM(T.MO_INPUT), 0, SUM(T.OK_QTY), SUM(T.MO_INPUT)),\r\n"
//				+ "                 4))\r\n" + "       END AI_RATE\r\n" + "  FROM T_MID_PRODUCT_STATISTIC T\r\n"
//				+ "  LEFT JOIN T_CO_AREA A\r\n" + "    ON T.AREA_SN = A.AREA_SN\r\n"
//				+ "   AND T.DATA_AUTH = A.DATA_AUTH\r\n" + "  LEFT JOIN T_CO_KANBAN_CONFIG KB\r\n"
//				+ "    ON A.PARENT_SN = KB.AREA_SN\r\n" + " WHERE 1 = 1\r\n" + "   AND TO_CHAR(T.WORK_DATE,'yyyy-MM-dd') =\r\n"
//				+ "       SUBSTR(TO_CHAR(sysdate, 'YYYY-MM-DD HH24:MI:SS'), 1, 10)\r\n" + "   AND KB.KANBAN_CODE = :KBCODE\r\n"
//				+ "   AND T.DATA_AUTH = :DATA_AUTH\r\n" + " GROUP BY T.BEGIN_TIME, T.END_TIME\r\n"
//				+ " ORDER BY T.BEGIN_TIME ASC\r\n";
			sql="	SELECT AVG(FPY) AS PD_RATE ,BEGIN_TIME AS PA_NO FROM (\r\n" + 
					"	\r\n" + 
					"	SELECT  MO_NUMBER ,ROUND(EXP(SUM(LN(NULLIF(FPY, 0))))* 100,2) AS  FPY ,ROUND(EXP(SUM(LN(NULLIF(PPM, 0))))* 1000000) AS PPM, BEGIN_TIME FROM (\r\n" + 
					"    SELECT\r\n" + 
					"        A.MO_NUMBER,\r\n" + 
					"			  \r\n" + 
					"        SUM(B.PRO_QTY) AS TOTAL,\r\n" + 
					"        SUM(CASE WHEN B.ERROR_FLAG = 1 THEN B.PRO_QTY ELSE 0 END) /   SUM(B.PRO_QTY) AS PPM,\r\n" + 
					"				SUM(CASE WHEN B.ERROR_FLAG = 0 THEN B.PRO_QTY ELSE 0 END) / SUM(B.PRO_QTY) AS FPY,\r\n" + 
					"				BEGIN_TIME\r\n" + 
					"--				\r\n" + 
					"--				SELECT *\r\n" + 
					"    FROM (\r\n" + 
					"        SELECT \r\n" + 
					"            TO_CHAR(T1.IN_TIME, 'HH24')  AS BEGIN_TIME,\r\n" + 
					"            MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" + 
					"            T3.AREA_SN,\r\n" + 
					"            T1.MO_NUMBER,\r\n" + 
					"            T1.PRO_SN,\r\n" + 
					"            T1.ID\r\n" + 
					"        FROM T_WIP_DETAIL T1\r\n" + 
					"        LEFT JOIN T_PM_MO_BASE T2 ON T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
					"        LEFT JOIN T_CO_AREA T3 ON T2.AREA_ID = T3.ID\r\n" + 
					"        LEFT JOIN T_CO_BOM T5 ON T2.MODEL_CODE_ID = T5.ID\r\n" + 
					"        LEFT JOIN T_CO_ITEM T4 ON T5.ITEM_CODE_ID = T4.ID\r\n" + 
					"        WHERE\r\n" + 
					"            1 = 1\r\n" + 
					"            AND T1.DATA_AUTH = :DATA_AUTH\r\n" + 
					"            AND T3.ID IN (\r\n" + 
					"                SELECT AREA.ID AS AREA_SN \r\n" + 
					"                FROM (\r\n" + 
					"                    SELECT t.AREA_SN, T.KANBAN_NAME \r\n" + 
					"                    FROM T_CO_KANBAN_CONFIG t   \r\n" + 
					"                    WHERE 1=1 AND T.KANBAN_CODE=:kbCode\r\n" + 
					"                ) A\r\n" + 
					"                LEFT JOIN T_CO_AREA AREA ON AREA.PARENT_SN=A.AREA_SN\r\n" + 
					"            )\r\n" + 
					"					AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') = TO_CHAR(SYSDATE-13, 'yyyy-MM-dd')\r\n" + 
					"           -- AND T1.IN_TIME BETWEEN TO_DATE('2023-10-1 00:00:00', 'yyyy-MM-dd HH24:mi:ss') AND TO_DATE('2023-10-20 23:59:59', 'yyyy-MM-dd HH24:mi:ss')\r\n" + 
					"        GROUP BY\r\n" + 
					"            T3.AREA_SN,\r\n" + 
					"            T1.MO_NUMBER,\r\n" + 
					"            T1.PRO_SN,\r\n" + 
					"            T1.ID,\r\n" + 
					"            TO_CHAR(T1.IN_TIME, 'HH24') \r\n" + 
					"    ) A\r\n" + 
					"    LEFT JOIN (\r\n" + 
					"        SELECT\r\n" + 
					"            T.ID,\r\n" + 
					"            T.PRO_SN,\r\n" + 
					"            T.PRO_QTY,\r\n" + 
					"            T.GROUP_CODE,\r\n" + 
					"            T.MO_NUMBER,\r\n" + 
					"            T.ERROR_FLAG,\r\n" + 
					"            T10.PROJECT_NO,\r\n" + 
					"            T.IN_TIME, \r\n" + 
					"            GRUOP.GROUP_TYPE\r\n" + 
					"        FROM\r\n" + 
					"            T_WIP_DETAIL T\r\n" + 
					"        LEFT JOIN T_PM_PROJECT_BASE T10 ON T10.ID = T.PROJECT_ID\r\n" + 
					"        LEFT JOIN T_CO_GROUP GRUOP ON T.GROUP_CODE = GRUOP.GROUP_CODE \r\n" + 
					"    ) B ON B.ID = A.ID\r\n" + 
					"    WHERE\r\n" + 
					"        B.GROUP_TYPE = '2' OR B.GROUP_TYPE = '7'\r\n" + 
					"    GROUP BY A.MO_NUMBER, B.GROUP_CODE, A.BEGIN_TIME)\r\n" + 
					"		GROUP BY  MO_NUMBER, BEGIN_TIME)\r\n" + 
					"		GROUP BY   BEGIN_TIME";
		 }else {
			 sql="SELECT\r\n" + 
			 		"    AVG(FPY) AS PD_RATE,\r\n" + 
			 		"    BEGIN_TIME AS PA_NO\r\n" + 
			 		"FROM\r\n" + 
			 		"    (\r\n" + 
			 		"        SELECT\r\n" + 
			 		"            MO_NUMBER,\r\n" + 
			 		"            ROUND(EXP(SUM(LN(NULLIF(FPY, 0)))) * 100, 2) AS FPY,\r\n" + 
			 		"            ROUND(EXP(SUM(LN(NULLIF(PPM, 0)))) * 1000000) AS PPM,\r\n" + 
			 		"            BEGIN_TIME\r\n" + 
			 		"        FROM\r\n" + 
			 		"            (\r\n" + 
			 		"                SELECT\r\n" + 
			 		"                    A.MO_NUMBER,\r\n" + 
			 		"                    SUM(B.PRO_QTY) AS TOTAL,\r\n" + 
			 		"                    SUM(\r\n" + 
			 		"                        CASE\r\n" + 
			 		"                            WHEN B.ERROR_FLAG = '1' THEN B.PRO_QTY\r\n" + 
			 		"                            ELSE '0'\r\n" + 
			 		"                        END\r\n" + 
			 		"                    ) / SUM(B.PRO_QTY) AS PPM,\r\n" + 
			 		"                    SUM(\r\n" + 
			 		"                        CASE\r\n" + 
			 		"                            WHEN B.ERROR_FLAG = '0' THEN B.PRO_QTY\r\n" + 
			 		"                            ELSE '0'\r\n" + 
			 		"                        END\r\n" + 
			 		"                    ) / SUM(B.PRO_QTY) AS FPY,\r\n" + 
			 		"                    BEGIN_TIME\r\n" + 
			 		"                FROM\r\n" + 
			 		"                    (\r\n" + 
			 		"                        SELECT\r\n" + 
			 		"                            TO_CHAR(T1.IN_TIME, 'HH24') AS BEGIN_TIME,\r\n" + 
			 		"                            MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" + 
			 		"                            T3.AREA_SN,\r\n" + 
			 		"                            T1.MO_NUMBER,\r\n" + 
			 		"                            T1.PRO_SN,\r\n" + 
			 		"                            T1.ID\r\n" + 
			 		"                        FROM\r\n" + 
			 		"                            T_WIP_DETAIL T1\r\n" + 
			 		"                            LEFT JOIN T_PM_MO_BASE T2 ON T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
			 		"                            LEFT JOIN T_CO_AREA T3 ON T2.AREA_ID = T3.ID\r\n" + 
			 		"                            LEFT JOIN T_CO_BOM T5 ON T2.MODEL_CODE_ID = T5.ID\r\n" + 
			 		"                            LEFT JOIN T_CO_ITEM T4 ON T5.ITEM_CODE_ID = T4.ID\r\n" + 
			 		"                        WHERE\r\n" + 
			 		"                            T1.DATA_AUTH = :DATA_AUTH\r\n" + 
			 		"                            AND T3.ID IN (\r\n" + 
			 		"                                SELECT\r\n" + 
			 		"                                    AREA.ID AS AREA_SN\r\n" + 
			 		"                                FROM\r\n" + 
			 		"                                    (\r\n" + 
			 		"                                        SELECT\r\n" + 
			 		"                                            t.AREA_SN,\r\n" + 
			 		"                                            T.KANBAN_NAME\r\n" + 
			 		"                                        FROM\r\n" + 
			 		"                                            T_CO_KANBAN_CONFIG t\r\n" + 
			 		"                                        WHERE\r\n" + 
			 		"                                            T.KANBAN_CODE = :kbCode\r\n" + 
			 		"                                    ) A\r\n" + 
			 		"                                    LEFT JOIN T_CO_AREA AREA ON AREA.PARENT_SN = A.AREA_SN\r\n" + 
			 		"                            )\r\n" + 
			 		"                            AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') = TO_CHAR(CURRENT_DATE, 'yyyy-MM-dd')\r\n" + 
			 		"                        GROUP BY\r\n" + 
			 		"                            T3.AREA_SN,\r\n" + 
			 		"                            T1.MO_NUMBER,\r\n" + 
			 		"                            T1.PRO_SN,\r\n" + 
			 		"                            T1.ID,\r\n" + 
			 		"                            TO_CHAR(T1.IN_TIME, 'HH24')\r\n" + 
			 		"                    ) A\r\n" + 
			 		"                    LEFT JOIN (\r\n" + 
			 		"                        SELECT\r\n" + 
			 		"                            T.ID,\r\n" + 
			 		"                            T.PRO_SN,\r\n" + 
			 		"                            T.PRO_QTY,\r\n" + 
			 		"                            T.GROUP_CODE,\r\n" + 
			 		"                            T.MO_NUMBER,\r\n" + 
			 		"                            T.ERROR_FLAG,\r\n" + 
			 		"                            T10.PROJECT_NO,\r\n" + 
			 		"                            T.IN_TIME,\r\n" + 
			 		"                            GRUOP.GROUP_TYPE\r\n" + 
			 		"                        FROM\r\n" + 
			 		"                            T_WIP_DETAIL T\r\n" + 
			 		"                            LEFT JOIN T_PM_PROJECT_BASE T10 ON T10.ID = T.PROJECT_ID\r\n" + 
			 		"                            LEFT JOIN T_CO_GROUP GRUOP ON T.GROUP_CODE = GRUOP.GROUP_CODE\r\n" + 
			 		"                    ) B ON B.ID = A.ID\r\n" + 
			 		"                WHERE\r\n" + 
			 		"                    B.GROUP_TYPE = '2'\r\n" + 
			 		"                    OR B.GROUP_TYPE = '7'\r\n" + 
			 		"                GROUP BY\r\n" + 
			 		"                    A.MO_NUMBER,\r\n" + 
			 		"                    B.GROUP_CODE,\r\n" + 
			 		"                    A.BEGIN_TIME\r\n" + 
			 		"            ) C\r\n" + 
			 		"        GROUP BY\r\n" + 
			 		"            MO_NUMBER,\r\n" + 
			 		"            BEGIN_TIME\r\n" + 
			 		"    ) C\r\n" + 
			 		"GROUP BY\r\n" + 
			 		"    BEGIN_TIME";
		 }
		Map<String, String> params = new HashMap<String, String>();
		params.put("kbCode", kbCode);
		params.put("DATA_AUTH", dataAuth);
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	  * 车间看板--时段产量
	 * @param kbCode
	 * @return
	 */
	public List<Map<String, Object>> timeProductionForWorkShop(String kbCode, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql  = "";
		Map<String, String> params = new HashMap<String, String>();
		if ("oracle".equals(type) || "dm".equals(type)) {
//				sql = "SELECT\r\n" + 
//						"	T.BEGIN_TIME,\r\n" + 
//						"	T.END_TIME,\r\n" + 
//						"	TO_CHAR(T.BEGIN_TIME, 'hh24:mi:ss')AS BEGIN_TIME_FORMAT,\r\n" + 
//						"	TO_CHAR(T.END_TIME, 'hh24:mi:ss') AS END_TIME_FORMAT,\r\n" + 
//						"	TO_CHAR(T.BEGIN_TIME, 'hh24:mi:ss') || '-' || TO_CHAR(T.END_TIME, 'hh24:mi:ss')AS TIMEPUT_NO,\r\n" + 
//						"	SUM( T.MO_OUTPUT ) TIMEPUT_NUM \r\n" + 
//						"FROM\r\n" + 
//						"	T_MID_PRODUCT_STATISTIC T\r\n" + 
//						"	LEFT JOIN T_CO_AREA A ON T.AREA_SN = A.AREA_SN \r\n" + 
//						"	AND T.DATA_AUTH = A.DATA_AUTH\r\n" + 
//						"	LEFT JOIN T_CO_KANBAN_CONFIG KB ON A.PARENT_SN = KB.AREA_SN \r\n" + 
//						"	AND KB.KANBAN_CODE = :KBCODE \r\n" + 
//						"WHERE\r\n" + 
//						"	1 = 1 \r\n" + 
//						"	AND TO_CHAR( T.WORK_DATE, 'yyyy-MM-dd' ) = SUBSTR( TO_CHAR( sysdate, 'yyyy-mm-dd hh24:mi:ss' ), 1, 10 ) \r\n" + 
////						"	AND T.DATA_AUTH = :DATA_AUTH \r\n" + 
//						"GROUP BY\r\n" + 
//						"	T.BEGIN_TIME,\r\n" + 
//						"	T.END_TIME \r\n" + 
//						"ORDER BY\r\n" + 
//						"	T.BEGIN_TIME ASC";
//			sql="\r\n" + 
//					"SELECT\r\n" + 
//					"   TO_CHAR(DETAIL.IN_TIME,'hh24') AS IN_TIME,\r\n" + 
//					"	SUM( DETAIL.PRO_QTY\r\n" + 
//					"	 ) AS PRO_QTY\r\n" + 
//					"\r\n" + 
//					"FROM\r\n" + 
//					"T_MID_PRODUCT_STATISTIC T\r\n" + 
//					"LEFT JOIN T_CO_AREA A ON T.AREA_SN = A.AREA_SN AND T.DATA_AUTH = A.DATA_AUTH\r\n" + 
//					"LEFT JOIN T_CO_KANBAN_CONFIG KB ON A.PARENT_SN = KB.AREA_SN AND KB.KANBAN_CODE = 'cj'\r\n" + 
//					"LEFT JOIN T_PM_MO_BASE PM ON PM.MO_NUMBER=T.MO_NUMBER\r\n" + 
//					"LEFT JOIN T_CO_TECHNICS_ROUTE ROUTE ON PM.TECH_ID=ROUTE.TECH_ID\r\n" + 
//					"LEFT JOIN T_CO_GROUP GR ON ROUTE.MO_OUTPUT_ID =GR.ID\r\n" + 
//					"LEFT JOIN T_WIP_DETAIL DETAIL ON DETAIL.GROUP_CODE=GR.GROUP_CODE AND DETAIL.MO_NUMBER=T.MO_NUMBER AND DETAIL.PRO_SN=T.AREA_SN\r\n" + 
//					"WHERE\r\n" + 
//					"1=1\r\n" + 
//					"AND TO_CHAR(T.WORK_DATE, 'yyyy-MM-dd') = SUBSTR(TO_CHAR(sysdate, 'yyyy-mm-dd hh24:mi:ss'), 1, 10)\r\n" + 
//					"GROUP BY   TO_CHAR(DETAIL.IN_TIME,'hh24')\r\n" + 
//					"";
			sql="SELECT\r\n" + 
					"	TO_CHAR(MAX(BEGIN_TIME), 'HH24') AS IN_TIME,\r\n" + 
					"	SUM_CHECK,\r\n" + 
					"	SUM(CASE WHEN GROUP_CODE = (SELECT\r\n" + 
					"	T3.GROUP_CODE AS MO_INPUT_ID\r\n" + 
					"FROM\r\n" + 
					"	T_CO_TECHNICS T1\r\n" + 
					"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
					"	T2.TECH_ID = T1.ID\r\n" + 
					"LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID  = T3.ID \r\n" + 
					"WHERE\r\n" + 
					"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_INPUT, \r\n" + 
					"	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + 
					"	T3.GROUP_CODE\r\n" + 
					"FROM\r\n" + 
					"	T_CO_TECHNICS T1\r\n" + 
					"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
					"	T2.TECH_ID = T1.ID\r\n" + 
					"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" + 
					"WHERE\r\n" + 
					"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_OUTPUT, \r\n" + 
					"	SUM(CASE WHEN ERROR_FLAG = '1' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS NG_QTY, \r\n" + 
					"	SUM(CASE WHEN ERROR_FLAG = '3' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS SCRAP_QTY\r\n" + 
					"FROM\r\n" + 
					"	(SELECT MAX(BEGIN_TIME) AS BEGIN_TIME, SUM_CHECK,AREA_SN, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG FROM \r\n" + 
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
					"							select t.AREA_SN,T.KANBAN_NAME from T_CO_KANBAN_CONFIG t   WHERE 1=1 AND T.KANBAN_CODE=:KBCODE) A\r\n" + 
					"							LEFT JOIN T_CO_AREA AREA ON  AREA.PARENT_SN=A.AREA_SN)\r\n" + 
					"				AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') =TO_CHAR(SYSDATE ,'yyyy-MM-dd')\r\n" + 
					"--			AND T1.IN_TIME BETWEEN TO_DATE('2023-10-19 00:00:00', 'yyyy-MM-dd HH24:mi:ss') AND TO_DATE('2023-10-19 23:59:59', 'yyyy-MM-dd HH24:mi:ss')\r\n" + 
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
				 }else {
					 sql="SELECT\r\n" + 
					 		"TO_CHAR(MAX(BEGIN_TIME), 'HH24') AS IN_TIME,\r\n" + 
					 		"SUM_CHECK,\r\n" + 
					 		"SUM(\r\n" + 
					 		"CASE\r\n" + 
					 		"WHEN GROUP_CODE = (\r\n" + 
					 		"SELECT\r\n" + 
					 		"T3.GROUP_CODE AS MO_INPUT_ID\r\n" + 
					 		"FROM\r\n" + 
					 		"T_CO_TECHNICS T1\r\n" + 
					 		"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
					 		"T2.TECH_ID = T1.ID\r\n" + 
					 		"LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID = T3.ID\r\n" + 
					 		"WHERE\r\n" + 
					 		"T1.MO_NUMBER = WIP.MO_NUMBER\r\n" + 
					 		")\r\n" + 
					 		"AND ERROR_FLAG = '0'\r\n" + 
					 		"THEN COALESCE(PRO_QTY, 0)\r\n" + 
					 		"ELSE 0\r\n" + 
					 		"END\r\n" + 
					 		") AS PM_INPUT,\r\n" + 
					 		"SUM(\r\n" + 
					 		"CASE\r\n" + 
					 		"WHEN GROUP_CODE = (\r\n" + 
					 		"SELECT\r\n" + 
					 		"T3.GROUP_CODE\r\n" + 
					 		"FROM\r\n" + 
					 		"T_CO_TECHNICS T1\r\n" + 
					 		"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
					 		"T2.TECH_ID = T1.ID\r\n" + 
					 		"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID = T3.ID\r\n" + 
					 		"WHERE\r\n" + 
					 		"T1.MO_NUMBER = WIP.MO_NUMBER\r\n" + 
					 		")\r\n" + 
					 		"AND ERROR_FLAG = '0'\r\n" + 
					 		"THEN COALESCE(PRO_QTY, 0)\r\n" + 
					 		"ELSE 0\r\n" + 
					 		"END\r\n" + 
					 		") AS PM_OUTPUT,\r\n" + 
					 		"SUM(\r\n" + 
					 		"CASE\r\n" + 
					 		"WHEN ERROR_FLAG = '1'\r\n" + 
					 		"THEN COALESCE(PRO_QTY, 0)\r\n" + 
					 		"ELSE 0\r\n" + 
					 		"END\r\n" + 
					 		") AS NG_QTY,\r\n" + 
					 		"SUM(\r\n" + 
					 		"CASE\r\n" + 
					 		"WHEN ERROR_FLAG = '3'\r\n" + 
					 		"THEN COALESCE(PRO_QTY, 0)\r\n" + 
					 		"ELSE 0\r\n" + 
					 		"END\r\n" + 
					 		") AS SCRAP_QTY\r\n" + 
					 		"FROM\r\n" + 
					 		"(\r\n" + 
					 		"SELECT\r\n" + 
					 		"MAX(BEGIN_TIME) AS BEGIN_TIME,\r\n" + 
					 		"SUM_CHECK,\r\n" + 
					 		"AREA_SN,\r\n" + 
					 		"MO_NUMBER,\r\n" + 
					 		"PRO_SN,\r\n" + 
					 		"MAX(PRO_QTY) AS PRO_QTY,\r\n" + 
					 		"GROUP_CODE,\r\n" + 
					 		"MAX(ERROR_FLAG) AS ERROR_FLAG\r\n" + 
					 		"FROM\r\n" + 
					 		"(\r\n" + 
					 		"SELECT\r\n" + 
					 		"A.BEGIN_TIME,\r\n" + 
					 		"A.SUM_CHECK,\r\n" + 
					 		"A.AREA_SN,\r\n" + 
					 		"A.MO_NUMBER,\r\n" + 
					 		"A.PRO_SN,\r\n" + 
					 		"B.PRO_QTY,\r\n" + 
					 		"B.GROUP_CODE,\r\n" + 
					 		"B.ERROR_FLAG\r\n" + 
					 		"FROM\r\n" + 
					 		"(\r\n" + 
					 		"SELECT\r\n" + 
					 		"T1.IN_TIME AS BEGIN_TIME,\r\n" + 
					 		"MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" + 
					 		"T3.AREA_SN,\r\n" + 
					 		"T1.MO_NUMBER,\r\n" + 
					 		"T1.PRO_SN,\r\n" + 
					 		"T1.ID\r\n" + 
					 		"FROM\r\n" + 
					 		"T_WIP_DETAIL T1\r\n" + 
					 		"LEFT JOIN T_PM_MO_BASE T2 ON\r\n" + 
					 		"T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
					 		"LEFT JOIN T_CO_AREA T3 ON\r\n" + 
					 		"T2.AREA_ID = T3.ID\r\n" + 
					 		"LEFT JOIN T_CO_BOM T5 ON\r\n" + 
					 		"T2.MODEL_CODE_ID = T5.ID\r\n" + 
					 		"LEFT JOIN T_CO_ITEM T4 ON\r\n" + 
					 		"T5.ITEM_CODE_ID = T4.ID\r\n" + 
					 		"WHERE\r\n" + 
					 		"1 = 1\r\n" + 
					 		"AND T1.DATA_AUTH =:DATA_AUTH\r\n" + 
					 		"AND T3.ID IN (\r\n" + 
					 		"SELECT\r\n" + 
					 		"AREA.ID AS AREA_SN\r\n" + 
					 		"FROM\r\n" + 
					 		"(\r\n" + 
					 		"SELECT\r\n" + 
					 		"t.AREA_SN,\r\n" + 
					 		"T.KANBAN_NAME\r\n" + 
					 		"FROM\r\n" + 
					 		"T_CO_KANBAN_CONFIG t\r\n" + 
					 		"WHERE\r\n" + 
					 		"1 = 1\r\n" + 
					 		"AND T.KANBAN_CODE = :kbCode\r\n" + 
					 		") A\r\n" + 
					 		"LEFT JOIN T_CO_AREA AREA ON AREA.PARENT_SN = A.AREA_SN\r\n" + 
					 		")\r\n" + 
					 		"AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') = TO_CHAR(CURRENT_DATE, 'yyyy-MM-dd')\r\n" + 
					 		"-- AND T1.IN_TIME BETWEEN TO_DATE('2023-10-19 00:00:00', 'yyyy-MM-dd HH24:mi:ss') AND TO_DATE('2023-10-19 23:59:59', 'yyyy-MM-dd HH24:mi:ss')\r\n" + 
					 		"GROUP BY\r\n" + 
					 		"T3.AREA_SN,\r\n" + 
					 		"T1.MO_NUMBER,\r\n" + 
					 		"T1.PRO_SN,\r\n" + 
					 		"T1.ID,\r\n" + 
					 		"T1.IN_TIME\r\n" + 
					 		") A\r\n" + 
					 		"LEFT JOIN (\r\n" + 
					 		"SELECT\r\n" + 
					 		"T.ID,\r\n" + 
					 		"T.PRO_SN,\r\n" + 
					 		"T.PRO_QTY,\r\n" + 
					 		"T.GROUP_CODE,\r\n" + 
					 		"T.MO_NUMBER,\r\n" + 
					 		"T.ERROR_FLAG,\r\n" + 
					 		"T10.PROJECT_NO,\r\n" + 
					 		"T.IN_TIME\r\n" + 
					 		"FROM\r\n" + 
					 		"T_WIP_DETAIL T\r\n" + 
					 		"LEFT JOIN T_PM_PROJECT_BASE T10 ON\r\n" + 
					 		"T10.ID = T.PROJECT_ID\r\n" + 
					 		") B ON\r\n" + 
					 		"B.ID = A.ID\r\n" + 
					 		") C\r\n" + 
					 		"GROUP BY\r\n" + 
					 		"AREA_SN,\r\n" + 
					 		"MO_NUMBER,\r\n" + 
					 		"GROUP_CODE,\r\n" + 
					 		"PRO_SN,\r\n" + 
					 		"SUM_CHECK\r\n" + 
					 		") WIP\r\n" + 
					 		"WHERE\r\n" + 
					 		"GROUP_CODE IS NOT NULL\r\n" + 
					 		"GROUP BY\r\n" + 
					 		"SUM_CHECK,\r\n" + 
					 		"AREA_SN";
				 }
		params.put("KBCODE", kbCode);
	params.put("DATA_AUTH", dataAuth);
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	  * 车间看板--预警信息
	 * @param kbCode
	 * @return
	 */
	public List<Map<String, Object>> preWarnInfo(String kbCode, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql  = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
		sql = "SELECT ROWNUM, AA.*\r\n" + 
				"  FROM (SELECT TO_CHAR(T.ALARM_TIME, 'mm/dd hh24:mi:ss') WARN_TIME,\r\n" + 
				"               B.VALUE WARN_TYPE,\r\n" + 
				"               T.CONTENT WARN_CONTENT\r\n" + 
				"          FROM T_QC_WARNING_LOG T\r\n" + 
				"          LEFT JOIN T_CO_AREA A\r\n" + 
				"            ON T.AREA_ID = A.ID\r\n" + 
				"          LEFT JOIN T_CO_KANBAN_CONFIG KB\r\n" + 
				"            ON A.PARENT_SN = KB.AREA_SN\r\n" + 
//				"           AND KB.KANBAN_CODE = :KBCODE\r\n" + 
				"          LEFT JOIN SY_DICT_VAL B\r\n" + 
				"            ON T.ALARM_TYPE = B.CODE\r\n" + 
				"           AND B.DICT_CODE = 'ALARM_TYPE'\r\n" + 
//				"         WHERE T.STATUS = 'N'\r\n" + 
//				"           AND T.DATA_AUTH = :DATA_AUTH\r\n" + 
				"         ORDER BY T.ALARM_TIME DESC) AA\r\n" + 
				" WHERE ROWNUM = 1\r\n" + 
				"";
		}else {
			sql="SELECT\r\n" + 
					"	 row_number() OVER ()   AS    rownum,\r\n" + 
					"	AA.* \r\n" + 
					"FROM\r\n" + 
					"	(\r\n" + 
					"	SELECT\r\n" + 
					"		TO_CHAR( T.ALARM_TIME, 'mm/dd hh24:mi:ss' ) WARN_TIME,\r\n" + 
					"		B.\r\n" + 
					"	VALUE\r\n" + 
					"		WARN_TYPE,\r\n" + 
					"		T.CONTENT WARN_CONTENT \r\n" + 
					"	FROM\r\n" + 
					"		T_QC_WARNING_LOG\r\n" + 
					"		T LEFT JOIN T_CO_AREA A ON T.AREA_SN = A.AREA_SN\r\n" + 
					"		LEFT JOIN T_CO_KANBAN_CONFIG KB ON A.PARENT_SN = KB.AREA_SN \r\n" + 
//					"		AND KB.CODE = : KBCODE\r\n" + 
					"		LEFT JOIN SY_DICT_VAL B ON T.ALARM_TYPE = B.CODE \r\n" + 
					"		AND B.DICT_CODE = 'ALARM_TYPE' \r\n" + 
//					"	WHERE\r\n" + 
//					"		T.STATUS = 'N' \r\n" + 
//					"		AND T.DATA_AUTH = : DATA_AUTH \r\n" + 
					"	ORDER BY\r\n" + 
					"		T.ALARM_TIME DESC \r\n" + 
					"	) AA \r\n" + 
					"\r\n" + 
					"	limit 1";
		}
		 Map<String, String> params = new HashMap<String, String>();
		params.put("KBCODE", kbCode);
		params.put("DATA_AUTH", dataAuth);
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	  * 车间看板--线体效率对比
	 * @param kbCode
	 * @return
	 */
	public List<Map<String, Object>> lineRateCompare(String kbCode, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql  = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
//			sql ="SELECT *\r\n" + 
//					"FROM (\r\n" + 
//					"    SELECT \r\n" + 
//					"        T4.AREA_NAME AS COMPARE_NO,\r\n" + 
//					"        SUM(COALESCE(T.MO_OUTPUT, 0)) AS COMPARE_NUM\r\n" + 
//					
//					"    FROM \r\n" + 
//					"        T_MID_PRODUCT_STATISTIC T\r\n" + 
//					"        LEFT JOIN T_CO_AREA A ON T.AREA_SN = A.ID AND T.DATA_AUTH = A.DATA_AUTH\r\n" + 
//					"        LEFT JOIN T_CO_KANBAN_CONFIG KB ON A.PARENT_SN = KB.AREA_SN \r\n" + 
//					"        LEFT JOIN T_PM_MO_BASE T3 ON T.MO_NUMBER = T3.MO_NUMBER\r\n" + 
//					"        LEFT JOIN T_CO_AREA T4 ON T.AREA_SN = T4.ID\r\n" + 
//					"        LEFT JOIN T_CO_STANDARD_TIME T1 ON T.AREA_SN = T1.AREA_SN AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
//					"        LEFT JOIN V_APS_CALENDAR_INFO T2 ON T2.AREA_SN = T.AREA_SN \r\n" + 
//					"                                          AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
//					"                                          AND START_DATE <= TRUNC(sysdate) \r\n" + 
//					"                                          AND END_DATE >= TRUNC(sysdate)\r\n" + 
//					"    WHERE \r\n" + 
//					"        TO_CHAR(T.WORK_DATE, 'yyyy-MM-dd') = SUBSTR(TO_CHAR(sysdate, 'YYYY-MM-DD HH24:MI:SS'), 1, 10)\r\n" + 
//					"			AND KB.KANBAN_CODE =:KBCODE\r\n" + 
//					"    GROUP BY \r\n" + 
//					"        A.AREA_SN, T2.CALENDAR_ID, T2.AREA_TYPE, T4.AREA_NAME\r\n" + 
//					"    ORDER BY \r\n" + 
//					"        A.AREA_SN\r\n" + 
//					")";
			sql="SELECT\r\n" + 
					"	--TO_CHAR(MAX(BEGIN_TIME), 'HH24') AS IN_TIME,\r\n" + 
					"	SUM_CHECK AS COMPARE_NO,\r\n" + 
					"\r\n" + 
					"	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + 
					"	T3.GROUP_CODE\r\n" + 
					"FROM\r\n" + 
					"	T_CO_TECHNICS T1\r\n" + 
					"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
					"	T2.TECH_ID = T1.ID\r\n" + 
					"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" + 
					"WHERE\r\n" + 
					"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS  COMPARE_NUM\r\n" + 
					"	\r\n" + 
					"FROM\r\n" + 
					"	(SELECT MAX(BEGIN_TIME) AS BEGIN_TIME, SUM_CHECK,AREA_SN, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG FROM \r\n" + 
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
					"							select t.AREA_SN,T.KANBAN_NAME from T_CO_KANBAN_CONFIG t   WHERE 1=1 AND T.KANBAN_CODE=:KBCODE) A\r\n" + 
					"							LEFT JOIN T_CO_AREA AREA ON  AREA.PARENT_SN=A.AREA_SN)\r\n" + 
					"				AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') =TO_CHAR(SYSDATE,'yyyy-MM-dd')\r\n" + 
					"--			AND T1.IN_TIME BETWEEN TO_DATE('2023-10-19 00:00:00', 'yyyy-MM-dd HH24:mi:ss') AND TO_DATE('2023-10-19 23:59:59', 'yyyy-MM-dd HH24:mi:ss')\r\n" + 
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
			 }else {
				 sql="SELECT\r\n" + 
				 		"    --TO_CHAR(MAX(BEGIN_TIME), 'HH24') AS IN_TIME,\r\n" + 
				 		"    SUM_CHECK AS COMPARE_NO,\r\n" + 
				 		"    SUM(\r\n" + 
				 		"        CASE\r\n" + 
				 		"            WHEN GROUP_CODE = (\r\n" + 
				 		"                SELECT\r\n" + 
				 		"                    T3.GROUP_CODE\r\n" + 
				 		"                FROM\r\n" + 
				 		"                    T_CO_TECHNICS T1\r\n" + 
				 		"                    LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON T2.TECH_ID = T1.ID\r\n" + 
				 		"                    LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID = T3.ID\r\n" + 
				 		"                WHERE\r\n" + 
				 		"                    T1.MO_NUMBER = WIP.MO_NUMBER\r\n" + 
				 		"            )\r\n" + 
				 		"            AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0)\r\n" + 
				 		"            ELSE 0\r\n" + 
				 		"        END\r\n" + 
				 		"    ) AS COMPARE_NUM\r\n" + 
				 		"FROM\r\n" + 
				 		"    (\r\n" + 
				 		"        SELECT\r\n" + 
				 		"            MAX(BEGIN_TIME) AS BEGIN_TIME,\r\n" + 
				 		"            SUM_CHECK,\r\n" + 
				 		"            AREA_SN,\r\n" + 
				 		"            MO_NUMBER,\r\n" + 
				 		"            PRO_SN,\r\n" + 
				 		"            MAX(PRO_QTY) AS PRO_QTY,\r\n" + 
				 		"            GROUP_CODE,\r\n" + 
				 		"            MAX(ERROR_FLAG) AS ERROR_FLAG\r\n" + 
				 		"        FROM\r\n" + 
				 		"            (\r\n" + 
				 		"                SELECT\r\n" + 
				 		"                    A.BEGIN_TIME,\r\n" + 
				 		"                    A.SUM_CHECK,\r\n" + 
				 		"                    A.AREA_SN,\r\n" + 
				 		"                    A.MO_NUMBER,\r\n" + 
				 		"                    A.PRO_SN,\r\n" + 
				 		"                    B.PRO_QTY,\r\n" + 
				 		"                    B.GROUP_CODE,\r\n" + 
				 		"                    B.ERROR_FLAG\r\n" + 
				 		"                FROM\r\n" + 
				 		"                    (\r\n" + 
				 		"                        SELECT\r\n" + 
				 		"                            T1.IN_TIME AS BEGIN_TIME,\r\n" + 
				 		"                            MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" + 
				 		"                            T3.AREA_SN,\r\n" + 
				 		"                            T1.MO_NUMBER,\r\n" + 
				 		"                            T1.PRO_SN,\r\n" + 
				 		"                            T1.ID\r\n" + 
				 		"                        FROM\r\n" + 
				 		"                            T_WIP_DETAIL T1\r\n" + 
				 		"                            LEFT JOIN T_PM_MO_BASE T2 ON T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
				 		"                            LEFT JOIN T_CO_AREA T3 ON T2.AREA_ID = T3.ID\r\n" + 
				 		"                            LEFT JOIN T_CO_BOM T5 ON T2.MODEL_CODE_ID = T5.ID\r\n" + 
				 		"                            LEFT JOIN T_CO_ITEM T4 ON T5.ITEM_CODE_ID = T4.ID\r\n" + 
				 		"                        WHERE\r\n" + 
				 		"                            1 = 1\r\n" + 
				 		"                            AND T1.DATA_AUTH = :DATA_AUTH\r\n" + 
				 		"                            AND T3.ID IN (\r\n" + 
				 		"                                SELECT\r\n" + 
				 		"                                    AREA.ID AS AREA_SN\r\n" + 
				 		"                                FROM\r\n" + 
				 		"(\r\n" + 
				 		"                                        select\r\n" + 
				 		"                                            t.AREA_SN,\r\n" + 
				 		"                                            T.KANBAN_NAME\r\n" + 
				 		"                                        from\r\n" + 
				 		"                                            T_CO_KANBAN_CONFIG t\r\n" + 
				 		"                                        WHERE\r\n" + 
				 		"                                            1 = 1\r\n" + 
				 		"                                            AND T.KANBAN_CODE = :kbCode\r\n" + 
				 		"                                    ) A\r\n" + 
				 		"                                    LEFT JOIN T_CO_AREA AREA ON AREA.PARENT_SN = A.AREA_SN\r\n" + 
				 		"                            )\r\n" + 
				 		"                            AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') = TO_CHAR(CURRENT_DATE, 'yyyy-MM-dd') --			AND T1.IN_TIME BETWEEN TO_DATE('2023-10-19 00:00:00', 'yyyy-MM-dd HH24:mi:ss') AND TO_DATE('2023-10-19 23:59:59', 'yyyy-MM-dd HH24:mi:ss')\r\n" + 
				 		"                        GROUP BY\r\n" + 
				 		"                            T3.AREA_SN,\r\n" + 
				 		"                            T1.MO_NUMBER,\r\n" + 
				 		"                            T1.PRO_SN,\r\n" + 
				 		"                            T1.ID,\r\n" + 
				 		"                            T1.IN_TIME\r\n" + 
				 		"                    ) A\r\n" + 
				 		"                    LEFT JOIN (\r\n" + 
				 		"                        SELECT\r\n" + 
				 		"                            T.ID,\r\n" + 
				 		"                            T.PRO_SN,\r\n" + 
				 		"                            T.PRO_QTY,\r\n" + 
				 		"                            T.GROUP_CODE,\r\n" + 
				 		"                            T.MO_NUMBER,\r\n" + 
				 		"                            T.ERROR_FLAG,\r\n" + 
				 		"                            T10.PROJECT_NO,\r\n" + 
				 		"                            T.IN_TIME\r\n" + 
				 		"                        FROM\r\n" + 
				 		"                            T_WIP_DETAIL T\r\n" + 
				 		"                            LEFT JOIN T_PM_PROJECT_BASE T10 ON T10.ID = T.PROJECT_ID\r\n" + 
				 		"                    ) B ON B.ID = A.ID\r\n" + 
				 		"            ) C\r\n" + 
				 		"        GROUP BY\r\n" + 
				 		"            AREA_SN,\r\n" + 
				 		"            MO_NUMBER,\r\n" + 
				 		"            GROUP_CODE,\r\n" + 
				 		"            PRO_SN,\r\n" + 
				 		"            SUM_CHECK\r\n" + 
				 		"    ) WIP\r\n" + 
				 		"WHERE\r\n" + 
				 		"    GROUP_CODE IS NOT NULL\r\n" + 
				 		"GROUP BY\r\n" + 
				 		"    SUM_CHECK,\r\n" + 
				 		"    AREA_SN";
			 }
			Map<String, String> params = new HashMap<String, String>();
			params.put("KBCODE", kbCode);
			params.put("DATA_AUTH", dataAuth);
			List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,params);
			list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
			return list;
	}

	/**
	  * 车间看板--线体当前生产信息
	 * @param kbCode
	 * @return
	 */
	public List<Map<String, Object>> lineNumber(String areaSn, String dataAuth,String kbCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql  = "";
		if ("oracle".equals(type) || "dm".equals(type)) {
//		sql = "SELECT\r\n" + 
//				"T.MO_NUMBER ORDER_NO,\r\n" + 
//				"T4.VALUE STATUS_VAL,\r\n" + 
//				"t2.AREA_SN,\r\n" + 
//				"t2.AREA_NAME,\r\n" + 
//				"C.PLAN_QTY TOTAL_VAL,\r\n" + 
//				"C.OUTPUT_QTY NOW_VAL,\r\n" + 
//				"E.WORK_DATE,\r\n" + 
//" (C.ACTUAL_START_TIME - C.PLAN_START_TIME) * 24 DELAY_VAL,"+
//				"D.ITEM_CODE MACHINE_VAL,\r\n" + 
//				"D.ITEM_SPEC TYPE_VAL,\r\n" + 
//				"CASE\r\n" + 
//				"WHEN COALESCE(F.STANDARD_TIME, 0) != 0 THEN 60 / F.STANDARD_TIME\r\n" + 
//				"ELSE 0\r\n" + 
//				"END UPH_VAL\r\n" + 
//				"FROM\r\n" + 
//				"T_PM_MO_BASE T\r\n" + 
//				"LEFT JOIN\r\n" + 
//				"T_CO_AREA t2 ON t.AREA_ID = t2.id\r\n" + 
//				"LEFT JOIN\r\n" + 
//				"T_CO_AREA T1 ON T1.ID = T.AREA_ID\r\n" + 
//				"LEFT JOIN\r\n" + 
//				"T_PM_PROJECT_BASE A ON T.PROJECT_ID = A.ID\r\n" + 
//				"LEFT JOIN\r\n" + 
//				"T_CO_CUSTOMER B ON A.CUST_ID = B.ID AND A.DATA_AUTH = B.DATA_AUTH\r\n" + 
//				"LEFT JOIN\r\n" + 
//				"T_PM_MO_BASE C ON T.MO_NUMBER = C.MO_NUMBER AND T.DATA_AUTH = C.DATA_AUTH\r\n" + 
//				"LEFT JOIN\r\n" + 
//				"\r\n" + 
//				"T_CO_BOM G ON T.MODEL_CODE_ID = G.ID AND T.DATA_AUTH = G.DATA_AUTH\r\n" + 
//				"LEFT JOIN\r\n" + 
//				"T_CO_ITEM D ON G.ITEM_CODE_ID = D.ID AND T.DATA_AUTH = D.DATA_AUTH\r\n" + 
//				"LEFT JOIN\r\n" + 
//				"SY_DICT_VAL T4 ON T.status = T4.CODE AND T4.DICT_CODE = 'MO_STATUS'\r\n" + 
//				"LEFT JOIN\r\n" + 
//				"(SELECT MAX(WORK_DATE) AS WORK_DATE,MO_NUMBER,AREA_SN,DATA_AUTH FROM T_MID_PRODUCT_STATISTIC GROUP BY MO_NUMBER,AREA_SN,DATA_AUTH) E ON C.MO_NUMBER = E.MO_NUMBER AND  T1.ID = E.AREA_SN AND T.DATA_AUTH = E.DATA_AUTH\r\n" + 
//				"LEFT JOIN\r\n" + 
//				"T_CO_STANDARD_TIME F ON F.MODEL_CODE_ID = C.MODEL_CODE_ID AND T1.AREA_SN = F.AREA_SN AND F.PRODUCT_STEP = C.PRODUCT_STEP AND F.DATA_AUTH = T.DATA_AUTH "  + 		
//				"WHERE \r\n" + 
//				"t.DATA_AUTH= :DATA_AUTH\r\n" + 
//				" AND T.STATUS!='3' AND \r\n" + 
//				"t2.PARENT_SN= :AREA_SN or t2.AREA_SN= :AREA_SN\r\n";
//sql="SELECT A.*, B.FPY_VAL, PPM_VAL \r\n" + 
//		"FROM (\r\n" + 
//		"    SELECT T.MO_NUMBER AS ORDER_NO,\r\n" + 
//		"           T.STATUS AS STATUS_VAL,\r\n" + 
//		"           t2.AREA_SN,\r\n" + 
//		"           t2.AREA_NAME,\r\n" + 
//		"           C.PLAN_QTY AS TOTAL_VAL,\r\n" + 
//		"           C.INPUT_QTY AS NOW_VAL,\r\n" + 
//		"           D.ITEM_CODE AS MACHINE_VAL,\r\n" + 
//		"           D.ITEM_SPEC AS TYPE_VAL,\r\n" + 
//		"           (C.ACTUAL_START_TIME - C.PLAN_START_TIME) * 24 AS DELAY_VAL,\r\n" + 
//		"           CASE\r\n" + 
//		"               WHEN COALESCE(F.STANDARD_TIME, 0) != 0 THEN 60 / F.STANDARD_TIME\r\n" + 
//		"               ELSE 0\r\n" + 
//		"           END AS UPH_VAL\r\n" + 
//		"    FROM T_PM_MO_BASE T\r\n" + 
//		"    LEFT JOIN T_CO_AREA t2 ON T.AREA_ID = t2.id\r\n" + 
//		"    LEFT JOIN T_CO_AREA T1 ON T1.ID = T.AREA_ID\r\n" + 
//		"    LEFT JOIN T_PM_PROJECT_BASE A ON T.PROJECT_ID = A.ID\r\n" + 
//		"    LEFT JOIN T_CO_CUSTOMER B ON A.CUST_ID = B.ID AND A.DATA_AUTH = B.DATA_AUTH\r\n" + 
//		"    LEFT JOIN T_PM_MO_BASE C ON T.MO_NUMBER = C.MO_NUMBER AND T.DATA_AUTH = C.DATA_AUTH\r\n" + 
//		"     LEFT JOIN\r\n" + 
//		"        T_CO_BOM G ON T.MODEL_CODE_ID = G.ID AND T.DATA_AUTH = G.DATA_AUTH\r\n" + 
//		"    LEFT JOIN\r\n" + 
//		"        T_CO_ITEM D ON G.ITEM_CODE_ID = D.ID AND T.DATA_AUTH = D.DATA_AUTH \r\n" + 
//		"    LEFT JOIN T_MID_PRODUCT_STATISTIC E ON C.MO_NUMBER = E.MO_NUMBER AND T1.AREA_SN = E.AREA_SN AND T.DATA_AUTH = E.DATA_AUTH\r\n" + 
//		"    LEFT JOIN T_CO_STANDARD_TIME F ON F.MODEL_CODE_ID = C.MODEL_CODE_ID AND T1.AREA_SN = F.AREA_SN AND F.PRODUCT_STEP = C.PRODUCT_STEP AND F.DATA_AUTH = T.DATA_AUTH\r\n" + 
//		"    WHERE t.DATA_AUTH= :DATA_AUTH\r\n" + 
//		"    AND (t2.PARENT_SN= :AREA_SN OR t2.AREA_SN= :AREA_SN)\r\n" + 
//		") A\r\n" + 
//		"LEFT JOIN (\r\n" + 
//		"    SELECT A.ORDER_NO,\r\n" + 
//		"           CASE WHEN EXP(SUM(LN(NULLIF(A.FPY_VAL, 0)))) IS NULL THEN 0\r\n" + 
//		"                ELSE EXP(SUM(LN(NULLIF(A.FPY_VAL, 0))))\r\n" + 
//		"           END AS FPY_VAL,\r\n" + 
//		"           CASE WHEN EXP(SUM(LN(NULLIF(A.PPM_VAL, 0)))) IS NULL THEN 0\r\n" + 
//		"                ELSE EXP(SUM(LN(NULLIF(A.PPM_VAL, 0))))\r\n" + 
//		"           END AS PPM_VAL\r\n" + 
//		"    FROM (\r\n" + 
//		"        SELECT T.MO_NUMBER AS ORDER_NO,\r\n" + 
//		"               CASE WHEN NULLIF(COALESCE(STA.OK_QTY, 0)+COALESCE(OK_QTY_2, 0)+COALESCE(STA.NG_QTY, 0)+COALESCE(STA.NG_QTY_2, 0), 0) IS NULL THEN NULL\r\n" + 
//		"                    ELSE STA.OK_QTY / (STA.OK_QTY+OK_QTY_2+STA.NG_QTY)\r\n" + 
//		"               END AS FPY_VAL,\r\n" + 
//		"               CASE WHEN NULLIF(COALESCE(STA.OK_QTY, 0)+COALESCE(OK_QTY_2, 0)+COALESCE(STA.NG_QTY, 0)+COALESCE(STA.NG_QTY_2, 0), 0) IS NULL THEN NULL\r\n" + 
//		"                    ELSE STA.NG_QTY / (STA.OK_QTY+OK_QTY_2+STA.NG_QTY)\r\n" + 
//		"               END AS PPM_VAL\r\n" + 
//		"        FROM T_PM_MO_BASE T\r\n" + 
//		"        LEFT JOIN T_CO_AREA t2 ON T.AREA_ID = t2.id\r\n" + 
//		"        LEFT JOIN T_CO_AREA T1 ON T1.ID = T.AREA_ID\r\n" + 
//		"        LEFT JOIN T_PM_PROJECT_BASE A ON T.PROJECT_ID = A.ID\r\n" + 
//		"        LEFT JOIN T_CO_CUSTOMER B ON A.CUST_ID = B.ID AND A.DATA_AUTH = B.DATA_AUTH\r\n" + 
//		"        LEFT JOIN T_PM_MO_BASE C ON T.MO_NUMBER = C.MO_NUMBER AND T.DATA_AUTH = C.DATA_AUTH\r\n" + 
//		"        LEFT JOIN T_CO_BOM G ON T.MODEL_CODE_ID = G.ID AND T.DATA_AUTH = G.DATA_AUTH\r\n" + 
//		"        LEFT JOIN T_CO_ITEM D ON G.ITEM_CODE_ID = D.ID AND T.DATA_AUTH = D.DATA_AUTH\r\n" + 
//		"        LEFT JOIN SY_DICT_VAL T4 ON T.STATUS = T4.CODE AND T4.DICT_CODE = 'MO_STATUS'\r\n" + 
//		"        LEFT JOIN (\r\n" + 
//		"            SELECT MAX(WORK_DATE) AS WORK_DATE, MO_NUMBER, AREA_SN, DATA_AUTH \r\n" + 
//		"            FROM T_MID_PRODUCT_STATISTIC \r\n" + 
//		"            GROUP BY MO_NUMBER, AREA_SN, DATA_AUTH\r\n" + 
//		"        ) E ON C.MO_NUMBER = E.MO_NUMBER AND T1.ID = E.AREA_SN AND T.DATA_AUTH = E.DATA_AUTH\r\n" + 
//		"        LEFT JOIN T_CO_STANDARD_TIME F ON F.MODEL_CODE_ID = C.MODEL_CODE_ID AND T1.AREA_SN = F.AREA_SN AND F.PRODUCT_STEP = C.PRODUCT_STEP AND F.DATA_AUTH = T.DATA_AUTH\r\n" + 
//		"        LEFT JOIN T_WIP_TRACKING TAC ON TAC.MO_NUMBER = T.MO_NUMBER \r\n" + 
//		"        LEFT JOIN T_CO_AREA FC ON FC.ID = TAC.WORK_STATIONID AND FC.PARENT_ID = T2.ID\r\n" + 
//		"        LEFT JOIN T_CO_GROUP GRUOP ON TAC.GROUP_CODE = GRUOP.GROUP_CODE  \r\n" + 
//		"        LEFT JOIN T_MID_GROUP_STATISTIC STA ON STA.GROUP_ID = TAC.GROUP_ID\r\n" + 
//		"        WHERE t.DATA_AUTH = :DATA_AUTH\r\n" + 
//		"        AND T.STATUS != '3'\r\n" + 
//		"        AND (GRUOP.GROUP_TYPE = '2' OR GRUOP.GROUP_TYPE = '7')\r\n" + 
//		"        AND (t2.PARENT_SN = :AREA_SN  OR t2.AREA_SN = :AREA_SN )\r\n" + 
//		"    ) A\r\n" + 
//		"    GROUP BY A.ORDER_NO\r\n" + 
//		") B ON A.ORDER_NO = B.ORDER_NO";
			sql="SELECT \r\n" + 
					"    *\r\n" + 
					"FROM (\r\n" + 
					"    SELECT \r\n" + 
					"        T.MO_NUMBER AS ORDER_NO,\r\n" + 
					"        T.STATUS AS STATUS_VAL,\r\n" + 
					"        t2.AREA_SN,\r\n" + 
					"        t2.AREA_NAME,\r\n" + 
					"        C.PLAN_QTY AS TOTAL_VAL,\r\n" + 
					"        C.INPUT_QTY AS NOW_VAL,\r\n" + 
					"        D.ITEM_CODE AS MACHINE_VAL,\r\n" + 
					"        D.ITEM_SPEC AS TYPE_VAL,\r\n" + 
					"        (C.ACTUAL_START_TIME - C.PLAN_START_TIME) * 24 AS DELAY_VAL,\r\n" + 
					"        CASE\r\n" + 
					"            WHEN COALESCE(F.STANDARD_TIME, 0) != 0 THEN 60 / F.STANDARD_TIME\r\n" + 
					"            ELSE 0\r\n" + 
					"        END AS UPH_VAL\r\n" + 
					"    FROM \r\n" + 
					"        T_PM_MO_BASE T\r\n" + 
					"        LEFT JOIN T_CO_AREA t2 ON T.AREA_ID = t2.id\r\n" + 
					"        LEFT JOIN T_CO_AREA T1 ON T1.ID = T.AREA_ID\r\n" + 
					"        LEFT JOIN T_PM_PROJECT_BASE A ON T.PROJECT_ID = A.ID\r\n" + 
					"        LEFT JOIN T_CO_CUSTOMER B ON A.CUST_ID = B.ID AND A.DATA_AUTH = B.DATA_AUTH\r\n" + 
					"        LEFT JOIN T_PM_MO_BASE C ON T.MO_NUMBER = C.MO_NUMBER AND T.DATA_AUTH = C.DATA_AUTH\r\n" + 
					"        LEFT JOIN T_CO_BOM G ON T.MODEL_CODE_ID = G.ID AND T.DATA_AUTH = G.DATA_AUTH\r\n" + 
					"        LEFT JOIN T_CO_ITEM D ON G.ITEM_CODE_ID = D.ID AND T.DATA_AUTH = D.DATA_AUTH \r\n" + 
					"        LEFT JOIN T_MID_PRODUCT_STATISTIC E ON C.MO_NUMBER = E.MO_NUMBER AND T1.AREA_SN = E.AREA_SN AND T.DATA_AUTH = E.DATA_AUTH\r\n" + 
					"        LEFT JOIN T_CO_STANDARD_TIME F ON F.MODEL_CODE_ID = C.MODEL_CODE_ID AND T1.AREA_SN = F.AREA_SN AND F.PRODUCT_STEP = C.PRODUCT_STEP AND F.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"    WHERE \r\n" + 
					"        t.DATA_AUTH = :DATA_AUTH\r\n" + 
					"        AND (t2.PARENT_SN = :AREA_SN OR t2.AREA_SN = :AREA_SN)\r\n" + 
					") A\r\n" + 
					"JOIN (\r\n" + 
					"SELECT  MO_NUMBER ,ROUND(EXP(SUM(LN(NULLIF(FPY, 0))))* 100,2) AS  FPY ,ROUND(EXP(SUM(LN(NULLIF(PPM, 0))))* 1000000) AS PPM FROM (\r\n" + 
					"    SELECT\r\n" + 
					"        A.MO_NUMBER,\r\n" + 
					"        SUM(B.PRO_QTY) AS TOTAL,\r\n" + 
					"        SUM(CASE WHEN B.ERROR_FLAG = 1 THEN B.PRO_QTY ELSE 0 END) /   SUM(B.PRO_QTY) AS PPM,\r\n" + 
					"				SUM(CASE WHEN B.ERROR_FLAG = 0 THEN B.PRO_QTY ELSE 0 END) / SUM(B.PRO_QTY) AS FPY\r\n" + 
					"				\r\n" + 
					"				\r\n" + 
					"				\r\n" + 
					"    FROM (\r\n" + 
					"        SELECT \r\n" + 
					"            T1.IN_TIME AS BEGIN_TIME,\r\n" + 
					"            MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" + 
					"            T3.AREA_SN,\r\n" + 
					"            T1.MO_NUMBER,\r\n" + 
					"            T1.PRO_SN,\r\n" + 
					"            T1.ID\r\n" + 
					"        FROM T_WIP_DETAIL T1\r\n" + 
					"        LEFT JOIN T_PM_MO_BASE T2 ON T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
					"        LEFT JOIN T_CO_AREA T3 ON T2.AREA_ID = T3.ID\r\n" + 
					"        LEFT JOIN T_CO_BOM T5 ON T2.MODEL_CODE_ID = T5.ID\r\n" + 
					"        LEFT JOIN T_CO_ITEM T4 ON T5.ITEM_CODE_ID = T4.ID\r\n" + 
					"        WHERE\r\n" + 
					"            1 = 1\r\n" + 
					"            AND T1.DATA_AUTH = :DATA_AUTH\r\n" + 
					"            AND T3.ID IN (\r\n" + 
					"                SELECT AREA.ID AS AREA_SN \r\n" + 
					"                FROM (\r\n" + 
					"                    SELECT t.AREA_SN, T.KANBAN_NAME \r\n" + 
					"                    FROM T_CO_KANBAN_CONFIG t   \r\n" + 
					"                    WHERE 1=1 AND T.KANBAN_CODE=:kbCode\r\n" + 
					"                ) A\r\n" + 
					"                LEFT JOIN T_CO_AREA AREA ON AREA.PARENT_SN=A.AREA_SN\r\n" + 
					"            )\r\n" + 
					"					--	AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') = TO_CHAR(SYSDATE-12, 'yyyy-MM-dd')\r\n" + 
					"           -- AND T1.IN_TIME BETWEEN TO_DATE('2023-10-1 00:00:00', 'yyyy-MM-dd HH24:mi:ss') AND TO_DATE('2023-10-20 23:59:59', 'yyyy-MM-dd HH24:mi:ss')\r\n" + 
					"        GROUP BY\r\n" + 
					"            T3.AREA_SN,\r\n" + 
					"            T1.MO_NUMBER,\r\n" + 
					"            T1.PRO_SN,\r\n" + 
					"            T1.ID,\r\n" + 
					"            T1.IN_TIME\r\n" + 
					"    ) A\r\n" + 
					"    LEFT JOIN (\r\n" + 
					"        SELECT\r\n" + 
					"            T.ID,\r\n" + 
					"            T.PRO_SN,\r\n" + 
					"            T.PRO_QTY,\r\n" + 
					"            T.GROUP_CODE,\r\n" + 
					"            T.MO_NUMBER,\r\n" + 
					"            T.ERROR_FLAG,\r\n" + 
					"            T10.PROJECT_NO,\r\n" + 
					"            T.IN_TIME, \r\n" + 
					"            GRUOP.GROUP_TYPE\r\n" + 
					"        FROM\r\n" + 
					"            T_WIP_DETAIL T\r\n" + 
					"        LEFT JOIN T_PM_PROJECT_BASE T10 ON T10.ID = T.PROJECT_ID\r\n" + 
					"        LEFT JOIN T_CO_GROUP GRUOP ON T.GROUP_CODE = GRUOP.GROUP_CODE \r\n" + 
					"    ) B ON B.ID = A.ID\r\n" + 
					"    WHERE\r\n" + 
					"        B.GROUP_TYPE = '2' OR B.GROUP_TYPE = '7'\r\n" + 
					"    GROUP BY A.MO_NUMBER, B.GROUP_CODE)\r\n" + 
					"		GROUP BY  MO_NUMBER\r\n" + 
					") B ON A.ORDER_NO = B.MO_NUMBER";
		 }else {
			 sql="SELECT\r\n" + 
			 		"    *\r\n" + 
			 		"FROM\r\n" + 
			 		"    (\r\n" + 
			 		"        SELECT\r\n" + 
			 		"            T.MO_NUMBER AS ORDER_NO,\r\n" + 
			 		"            T.STATUS AS STATUS_VAL,\r\n" + 
			 		"            t2.AREA_SN,\r\n" + 
			 		"            t2.AREA_NAME,\r\n" + 
			 		"            C.PLAN_QTY AS TOTAL_VAL,\r\n" + 
			 		"            C.INPUT_QTY AS NOW_VAL,\r\n" + 
			 		"            D.ITEM_CODE AS MACHINE_VAL,\r\n" + 
			 		"            D.ITEM_SPEC AS TYPE_VAL,\r\n" + 
			 		"            (C.ACTUAL_START_TIME - C.PLAN_START_TIME) * 24 AS DELAY_VAL,\r\n" + 
			 		"            CASE\r\n" + 
			 		"                WHEN COALESCE(F.STANDARD_TIME, 0) != 0 THEN 60 / F.STANDARD_TIME\r\n" + 
			 		"                ELSE 0\r\n" + 
			 		"            END AS UPH_VAL\r\n" + 
			 		"        FROM\r\n" + 
			 		"            T_PM_MO_BASE T\r\n" + 
			 		"            LEFT JOIN T_CO_AREA t2 ON T.AREA_ID = t2.id\r\n" + 
			 		"            LEFT JOIN T_CO_AREA T1 ON T1.ID = T.AREA_ID\r\n" + 
			 		"            LEFT JOIN T_PM_PROJECT_BASE A ON T.PROJECT_ID = A.ID\r\n" + 
			 		"            LEFT JOIN T_CO_CUSTOMER B ON A.CUST_ID = B.ID\r\n" + 
			 		"            AND A.DATA_AUTH = B.DATA_AUTH\r\n" + 
			 		"            LEFT JOIN T_PM_MO_BASE C ON T.MO_NUMBER = C.MO_NUMBER\r\n" + 
			 		"            AND T.DATA_AUTH = C.DATA_AUTH\r\n" + 
			 		"            LEFT JOIN T_CO_BOM G ON T.MODEL_CODE_ID = G.ID\r\n" + 
			 		"            AND T.DATA_AUTH = G.DATA_AUTH\r\n" + 
			 		"            LEFT JOIN T_CO_ITEM D ON G.ITEM_CODE_ID = D.ID\r\n" + 
			 		"            AND T.DATA_AUTH = D.DATA_AUTH\r\n" + 
			 		"            LEFT JOIN T_MID_PRODUCT_STATISTIC E ON C.MO_NUMBER = E.MO_NUMBER\r\n" + 
			 		"            AND T1.AREA_SN = E.AREA_SN\r\n" + 
			 		"            AND T.DATA_AUTH = E.DATA_AUTH\r\n" + 
			 		"            LEFT JOIN T_CO_STANDARD_TIME F ON F.MODEL_CODE_ID = C.MODEL_CODE_ID\r\n" + 
			 		"            AND T1.AREA_SN = F.AREA_SN\r\n" + 
			 		"            AND F.PRODUCT_STEP = C.PRODUCT_STEP\r\n" + 
			 		"            AND F.DATA_AUTH = T.DATA_AUTH\r\n" + 
			 		"        WHERE\r\n" + 
			 		"            t.DATA_AUTH = :DATA_AUTH\r\n" + 
			 		"            AND (\r\n" + 
			 		"                t2.PARENT_SN = :AREA_SN\r\n" + 
			 		"                OR t2.AREA_SN = :AREA_SN\r\n" + 
			 		"            )\r\n" + 
			 		"    ) A\r\n" + 
			 		"    JOIN (\r\n" + 
			 		"        SELECT\r\n" + 
			 		"            MO_NUMBER,\r\n" + 
			 		"            ROUND(EXP(SUM(LN(NULLIF(FPY, 0)))) * 100, 2) AS FPY,\r\n" + 
			 		"            ROUND(EXP(SUM(LN(NULLIF(PPM, 0)))) * 1000000) AS PPM\r\n" + 
			 		"        FROM\r\n" + 
			 		"            (\r\n" + 
			 		"                SELECT\r\n" + 
			 		"                    A.MO_NUMBER,\r\n" + 
			 		"                    SUM(B.PRO_QTY) AS TOTAL,\r\n" + 
			 		"                    SUM(\r\n" + 
			 		"                        CASE\r\n" + 
			 		"                            WHEN B.ERROR_FLAG = '1' THEN B.PRO_QTY\r\n" + 
			 		"                            ELSE '0'\r\n" + 
			 		"                        END\r\n" + 
			 		"                    ) / SUM(B.PRO_QTY) AS PPM,\r\n" + 
			 		"                    SUM(\r\n" + 
			 		"                        CASE\r\n" + 
			 		"                            WHEN B.ERROR_FLAG = '0' THEN B.PRO_QTY\r\n" + 
			 		"                            ELSE '0'\r\n" + 
			 		"                        END\r\n" + 
			 		"                    ) / SUM(B.PRO_QTY) AS FPY\r\n" + 
			 		"                FROM\r\n" + 
			 		"                    (\r\n" + 
			 		"                        SELECT\r\n" + 
			 		"                            T1.IN_TIME AS BEGIN_TIME,\r\n" + 
			 		"                            MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" + 
			 		"                            T3.AREA_SN,\r\n" + 
			 		"                            T1.MO_NUMBER,\r\n" + 
			 		"                            T1.PRO_SN,\r\n" + 
			 		"                            T1.ID\r\n" + 
			 		"                        FROM\r\n" + 
			 		"                            T_WIP_DETAIL T1\r\n" + 
			 		"                            LEFT JOIN T_PM_MO_BASE T2 ON T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
			 		"                            LEFT JOIN T_CO_AREA T3 ON T2.AREA_ID = T3.ID\r\n" + 
			 		"                            LEFT JOIN T_CO_BOM T5 ON T2.MODEL_CODE_ID = T5.ID\r\n" + 
			 		"                            LEFT JOIN T_CO_ITEM T4 ON T5.ITEM_CODE_ID = T4.ID\r\n" + 
			 		"                        WHERE\r\n" + 
			 		"                            1 = 1\r\n" + 
			 		"                            AND T1.DATA_AUTH = :DATA_AUTH\r\n" + 
			 		"                            AND T3.ID IN (\r\n" + 
			 		"                                SELECT\r\n" + 
			 		"                                    AREA.ID AS AREA_SN\r\n" + 
			 		"                                FROM\r\n" + 
			 		"                                    (\r\n" + 
			 		"                                        SELECT\r\n" + 
			 		"                                            t.AREA_SN,\r\n" + 
			 		"                                            T.KANBAN_NAME\r\n" + 
			 		"                                        FROM\r\n" + 
			 		"                                            T_CO_KANBAN_CONFIG t\r\n" + 
			 		"                                        WHERE\r\n" + 
			 		"                                            1 = 1\r\n" + 
			 		"                                            AND T.KANBAN_CODE = :kbCode\r\n" + 
			 		"                                    ) A\r\n" + 
			 		"                                    LEFT JOIN T_CO_AREA AREA ON AREA.PARENT_SN = A.AREA_SN\r\n" + 
			 		"                            ) --	AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') = TO_CHAR(SYSDATE-12, 'yyyy-MM-dd')\r\n" + 
			 		"                            -- AND T1.IN_TIME BETWEEN TO_DATE('2023-10-1 00:00:00', 'yyyy-MM-dd HH24:mi:ss') AND TO_DATE('2023-10-20 23:59:59', 'yyyy-MM-dd HH24:mi:ss')\r\n" + 
			 		"                        GROUP BY\r\n" + 
			 		"                            T3.AREA_SN,\r\n" + 
			 		"                            T1.MO_NUMBER,\r\n" + 
			 		"                            T1.PRO_SN,\r\n" + 
			 		"                            T1.ID,\r\n" + 
			 		"                            T1.IN_TIME\r\n" + 
			 		"                    ) A\r\n" + 
			 		"                    LEFT JOIN (\r\n" + 
			 		"                        SELECT\r\n" + 
			 		"                            T.ID,\r\n" + 
			 		"                            T.PRO_SN,\r\n" + 
			 		"                            T.PRO_QTY,\r\n" + 
			 		"                            T.GROUP_CODE,\r\n" + 
			 		"                            T.MO_NUMBER,\r\n" + 
			 		"                            T.ERROR_FLAG,\r\n" + 
			 		"                            T10.PROJECT_NO,\r\n" + 
			 		"                            T.IN_TIME,\r\n" + 
			 		"                            GRUOP.GROUP_TYPE\r\n" + 
			 		"                        FROM\r\n" + 
			 		"                            T_WIP_DETAIL T\r\n" + 
			 		"                            LEFT JOIN T_PM_PROJECT_BASE T10 ON T10.ID = T.PROJECT_ID\r\n" + 
			 		"                            LEFT JOIN T_CO_GROUP GRUOP ON T.GROUP_CODE = GRUOP.GROUP_CODE\r\n" + 
			 		"                    ) B ON B.ID = A.ID\r\n" + 
			 		"                WHERE\r\n" + 
			 		"                    B.GROUP_TYPE = '2'\r\n" + 
			 		"                    OR B.GROUP_TYPE = '7'\r\n" + 
			 		"                GROUP BY\r\n" + 
			 		"                    A.MO_NUMBER,\r\n" + 
			 		"                    B.GROUP_CODE\r\n" + 
			 		"            ) C\r\n" + 
			 		"        GROUP BY\r\n" + 
			 		"            MO_NUMBER\r\n" + 
			 		"    ) B ON A.ORDER_NO = B.MO_NUMBER";
		 }
		Map<String, String> params = new HashMap<String, String>();
		params.put("AREA_SN", areaSn);
		params.put("DATA_AUTH", dataAuth);
		params.put("kbCode", kbCode);
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 获取线别信息
	 * @param dataAuth
	 * @param areaType 区域类型
	 * @return
	 */
	public List<Map<String, Object>> getAreaSn(String dataAuth, String areaType,String loginName) {
		Map<String, String> params = new HashMap<String, String>();
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql  = "SELECT \r\n" + 
				"    T.ID,\r\n" + 
				"    T.AREA_SN AS VALUE,\r\n" + 
				"    T.AREA_NAME AS NAME\r\n" + 
				"FROM \r\n" + 
				"    T_CO_AREA T\r\n" + 
				"WHERE \r\n" + 
				"    T.DATA_AUTH = :DATA_AUTH\r\n" + 
				"    AND T.AREA_TYPE = :AREA_TYPE\r\n" + 
				"    AND T.IS_VALID = 'Y'\r\n" + 
				"    AND EXISTS (\r\n" + 
				"        -- 检查线体下是否有工作中心\r\n" + 
				"        SELECT 1 FROM T_CO_AREA T1\r\n" + 
				"        WHERE \r\n" + 
				"            T1.DATA_AUTH = :DATA_AUTH\r\n" + 
				"            AND T1.AREA_TYPE = '2'\r\n" + 
				"            AND T1.IS_VALID = 'Y'\r\n" + 
				"            AND T1.PARENT_ID = T.ID\r\n" + 
				"            AND EXISTS (\r\n" + 
				"                -- 检查工作中心是否有人员配置\r\n" + 
				"                SELECT 1 FROM T_CO_USER_WORK UW\r\n" + 
				"                INNER JOIN T_CO_USER_COMPETENCE UC ON UC.ID = UW.COMPETENCE_ID \r\n" + 
				"                    AND UC.DATA_AUTH = UW.DATA_AUTH \r\n" + 
				"                    AND UC.PERMISSION_TYPE = '1'\r\n" + 
				"                INNER JOIN SY_USER U ON U.ID = UC.USER_ID\r\n" + 
				"                WHERE \r\n" + 
				"                    UW.WORK_CODE = T1.AREA_SN\r\n" + 
				"                    AND UW.DATA_AUTH = :DATA_AUTH\r\n" + 
				"                    AND U.LOGIN_NAME = :LOGIN_NAME\r\n" + 
				"            )\r\n" + 
				"    )\r\n" + 
				"ORDER BY \r\n" + 
				"    T.AREA_SN ";
		params.put("DATA_AUTH", dataAuth);
		params.put("AREA_TYPE", areaType);
		params.put("LOGIN_NAME", loginName);
		logging.error("获取线别信息SQL:"+sql);
		logging.error("获取线别信息SQL参数:"+new Gson().toJson(params));
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql.toString(), params);
		logging.error("获取线别信息返回结果:"+new Gson().toJson(list));
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 根据线体获取工作中心信息
	 * @param loginName
	 * @param dataAuth
	 * @param areaType 区域类型
	 * @param areaSn
	 * @return
	 */
	public List<Map<String, Object>> getWorkStation(String loginName, String dataAuth, String areaType, String areaId) {
		Map<String, String> params = new HashMap<String, String>();
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		List<Map<String, Object>> list1 = new ArrayList<Map<String, Object>>();
		StringBuffer sql = new StringBuffer();
		StringBuffer sql1 = new StringBuffer();
		Map<String, String> params1 = new HashMap<String, String>();
			sql1.append("SELECT T1.VALUE AS LABEL_SORT_VAL,T.AREA_SN AS VALUE, T.AREA_NAME AS NAME FROM T_CO_AREA T "); 
			sql1.append("LEFT JOIN SY_DICT_VAL T1 ON T.TRACK_TYPE=T1.CODE AND T1.DICT_CODE='TRACK_TYPE' ");
			sql1.append("WHERE T.DATA_AUTH=:DATA_AUTH AND T.AREA_TYPE=:AREA_TYPE AND  T.IS_VALID='Y' ");
			params1.put("DATA_AUTH", dataAuth);
			params1.put("AREA_TYPE", areaType);
			sql1.append("AND T.PARENT_ID=:PARENT_ID ORDER BY T.AREA_SN ");
			params1.put("PARENT_ID", areaId);
		if (StrKit.isNotBlank(sql1.toString())) {
			list1 = daoSupport.queryForMapList(sql1.toString(), params1); 
		}
		Logger logging = LoggerFactory.getLogger(This.class);
		logging.error("list1的sql:"+sql1.toString());
		logging.error("list1的参数:"+new Gson().toJson(params1));
		logging.error("list1的结果:"+new Gson().toJson(list1));
		for(int i=0;i<list1.size();i++) {
			List<Map<String, Object>> list2 = new ArrayList<Map<String, Object>>();
			List<Map<String, Object>> list3 = new ArrayList<Map<String, Object>>();
			StringBuffer sql2 = new StringBuffer();
			StringBuffer sql3 = new StringBuffer();
			Map<String, String> params2 = new HashMap<String, String>();
			Map<String, String> params3 = new HashMap<String, String>();
			//通过工作中心SN查询是否存在人员配置
				sql2.append("SELECT T.ID FROM T_CO_USER_WORK T ");
				sql2.append("INNER JOIN T_CO_USER_COMPETENCE T2 ON T2.ID = T.COMPETENCE_ID AND T2.DATA_AUTH = T.DATA_AUTH AND T2.PERMISSION_TYPE = '1' ");
				sql2.append(" WHERE T.WORK_CODE = :WORK_CODE ");
				sql2.append("AND T.DATA_AUTH =:DATA_AUTH ");
				params2.put("WORK_CODE",list1.get(i).get("VALUE")+"");
				params2.put("DATA_AUTH",dataAuth);
			
			if (StrKit.isNotBlank(sql2.toString())) {
				list2 = daoSupport.queryForMapList(sql2.toString(), params2);
			}
			logging.error("list2的sql:"+sql2.toString());
			logging.error("list2的结果:"+new Gson().toJson(list2));
					sql3.append("SELECT T1.VALUE AS LABEL_SORT_VAL,T.AREA_SN AS VALUE, T.AREA_NAME AS NAME FROM T_CO_AREA T "); 
					sql3.append("LEFT JOIN SY_DICT_VAL T1 ON T.TRACK_TYPE=T1.CODE AND T1.DICT_CODE='TRACK_TYPE' ");
					if(list2 != null && list2.size()>0) {
						sql3.append("INNER JOIN T_CO_USER_WORK  T2 ON T2.WORK_CODE = T.AREA_SN AND T2.DATA_AUTH = T.DATA_AUTH ");
						sql3.append("INNER JOIN T_CO_USER_COMPETENCE T3 ON T3.ID = T2.COMPETENCE_ID AND T3.DATA_AUTH = T.DATA_AUTH AND T3.PERMISSION_TYPE = '1' ");
						sql3.append("INNER JOIN SY_USER T4 ON T4.ID = T3.USER_ID ");
					}
					sql3.append("WHERE T.DATA_AUTH=:DATA_AUTH AND T.AREA_TYPE =:AREA_TYPE   ");
					params3.put("DATA_AUTH", dataAuth);
					params3.put("AREA_TYPE", areaType);
					if(list2 != null && list2.size()>0) {
						sql3.append("AND T4.LOGIN_NAME = :LOGIN_NAME ");
						params3.put("LOGIN_NAME", loginName);
					}
					sql3.append("AND T.AREA_SN=:AREA_SN ORDER BY T.AREA_SN ");
					params3.put("AREA_SN", list1.get(i).get("VALUE")+"");
			if (StrKit.isNotBlank(sql3.toString())) {
				list3 = daoSupport.queryForMapList(sql3.toString(), params3);
			}
			logging.error("list3的sql:"+sql3.toString());
			logging.error("list3的结果:"+new Gson().toJson(list3));
			if(list3!=null && list3.size()>0) {
				list.add(list3.get(0));
			}
			
		}
		logging.error("list最终的结果",new Gson().toJson(list));
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 根据工作中心获取指令按钮数据
	 * @param areaSn
	 * @param loginName
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> getCmd(String areaSn, String loginName, String dataAuth) {
		Map<String, String> params = new HashMap<String, String>();
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		String sql = null;
		if (StrKit.isNotBlank(areaSn)) {
				sql = "SELECT DISTINCT A.TCL_CODE, B.TCL_NAME\r\n" + "  FROM T_COMMAND_SET_DETAIL A\r\n"
						+ "  JOIN T_COMMAND_LIST B\r\n" + "    ON A.TCL_CODE = B.TCL_CODE\r\n"
						+ "  JOIN T_WORKSTATION_CMD D\r\n" + "    ON A.TCS_CODE = D.TCS_CODE\r\n"
						+ "  JOIN T_CO_AREA C\r\n" + "    ON C.AREA_SN = D.TW_STATIONSN\r\n"
						+ "   AND C.DATA_AUTH = C.DATA_AUTH\r\n" + "  JOIN T_CO_JOB_CMDLIST T3\r\n"
						+ "    ON B.TCL_CODE = T3.CMJ_TCL_CODE\r\n" + "  JOIN T_CO_JOB T2\r\n"
						+ "    ON T3.JOB_ID = T2.ID\r\n" + "  JOIN T_CO_USER_JOB T1\r\n" + "    ON T1.JOB_ID = T2.ID\r\n"
						+ "  JOIN SY_USER T0\r\n" + "    ON T1.USER_ID = T0.ID\r\n"
						+ " WHERE C.AREA_SN = :WA_AREA_SN\r\n" + "   AND T0.LOGIN_NAME = :LOGIN_NAME\r\n"
						+ "   AND C.DATA_AUTH = :DATA_AUTH\r\n";
//			}
			params.put("WA_AREA_SN", areaSn);
			params.put("LOGIN_NAME", loginName);
			params.put("DATA_AUTH", dataAuth);
		} else {
			list = new ArrayList<Map<String, Object>>();
		}
			list = daoSupport.queryForMapList(sql, params);
			list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 贴片作业查询
	 * @param dataAuth
	 * @param areaSn
	 * @param queryPager
	 * @return
	 */
	public List<Map<String, Object>> queryItemStation(String dataAuth, String areaSn,
			PagingUtils queryPager) {
		Map<String, String> params = new HashMap<String, String>();

		String type = daoSupport.getDbType().getName();
		StringBuffer sql = new StringBuffer();
		sql.append("SELECT A.*,\r\n" 
				+ "           D.VALUE         TRACK_TYPE_NAME,\r\n"
				+ "       E.DEVICE_MODEL,\r\n" + "       F.VALUE         DEVICE_MODEL_NAME\r\n"
				+ "  FROM (SELECT T.DEVICE_SEQ,T2.device_status,T4.VALUE as DEVICE_STATUS_NAME,T.MO_NUMBER,  T3.AREA_SN, T.AREA_ID,\r\n"
				+ "               T2.DEVICE_ID,\r\n" + "               T.TRACK_TYPE,\r\n"
				+ "               T.DATA_AUTH,\r\n" + "               COUNT(T.ID) AS TOTAL_QTY,\r\n"
				+ "               SUM(CASE\r\n" + "                     WHEN T.IS_LOAD = 'Y' THEN\r\n"
				+ "                      1\r\n" + "                     ELSE\r\n" + "                      0\r\n"
				+ "                   END) ONLINE_QTY,\r\n" + "               SUM(CASE\r\n"
				+ "                     WHEN T.IS_LOAD = 'N' THEN\r\n" + "                      1\r\n"
				+ "                     ELSE\r\n" + "                      0\r\n"
				+ "                   END) OFFLINE_QTY,\r\n" + "               SUM(CASE\r\n"
				+ "                     WHEN T.IS_SKIP = 'Y' THEN\r\n" + "                      1\r\n"
				+ "                     ELSE\r\n" + "                      0\r\n"
				+ "                   END) SKIP_QTY\r\n" + "          FROM T_CO_MATERIAL_ONLINE T\r\n"
				+ "          LEFT JOIN T_PM_DEVICE_ONLINE T2\r\n" + "            ON T.MO_NUMBER = T2.MO_NUMBER\r\n");
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql.append("AND T.DEVICE_SEQ = T2.DEVICE_SEQ \r\n");
		}else {
			sql.append("AND T.DEVICE_SEQ = T2.DEVICE_SEQ::TEXT \r\n");
		}
		
		sql.append(  "           AND T.DATA_AUTH = T2.DATA_AUTH LEFT JOIN T_CO_AREA T3 ON T3.ID=T.AREA_ID  left join sy_dict_val T4 on T2.device_status =t4.CODE and T4.dict_code ='ONLINE_DEVICE_TYPE'\r\n" + 
				"	group by\r\n" + 
				"	T.DEVICE_SEQ,T2.DEVICE_STATUS,T4.VALUE , T.MO_NUMBER,\r\n"
				+ "                  T3.AREA_SN, T.AREA_ID,\r\n" + "                  T2.DEVICE_ID,\r\n"
				+ "                  T.TRACK_TYPE,\r\n" + "                  T.DATA_AUTH) A\r\n"
				+ "  LEFT JOIN T_PM_DEVICE_ONLINE B\r\n" + "    ON A.DEVICE_ID = B.DEVICE_ID\r\n"
				+ "AND A.AREA_SN=B.AREA_ID\r\n" + 
				"    AND A.MO_NUMBER=B.MO_NUMBER\r\n"
				+ "  LEFT JOIN T_CO_DEVICE E\r\n" + "    ON B.DEVICE_ID = E.ID\r\n"
				+ "  LEFT JOIN SY_DICT_VAL C\r\n" + "    ON B.DEVICE_STATUS = C.CODE\r\n"
				+ "   AND C.DICT_CODE = 'ONLINE_DEVICE_TYPE'\r\n" + "  LEFT JOIN SY_DICT_VAL D\r\n"
				+ "    ON A.TRACK_TYPE = D.CODE\r\n" + "   AND D.DICT_CODE = 'TRACK_TYPE'\r\n"
				+ "  LEFT JOIN SY_DICT_VAL F\r\n" + "    ON E.DEVICE_MODEL = F.CODE\r\n"
				+ "   AND F.DICT_CODE = 'DEVICE_CLASS' WHERE  A.DATA_AUTH=:DATA_AUTH  ");
		params.put("DATA_AUTH", dataAuth);
		if (StrKit.isNotBlank(areaSn)) {
			sql.append(" AND A.AREA_SN=:areaSn");
			params.put("areaSn", areaSn);
		}
		sql.append(" ORDER BY A.MO_NUMBER");
		
		List<Map<String, Object>> list = null;

		queryPager.setSql(sql.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 获取Table信息
	 * @param dataAuth
	 * @param areaSn
	 * @param moNumber
	 * @param deviceSeq
	 * @param trackType
	 * @return
	 */
	public List<Map<String, Object>> getTable(String dataAuth, String areaSn, String moNumber, String deviceSeq,
			String trackType) {
		String type = daoSupport.getDbType().getName();
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		StringBuffer sql = new StringBuffer();
		Map<String, Object> params = new HashMap<String, Object>();
		sql.append("SELECT DISTINCT T.TABLE_NO\r\n" + 
				"  FROM T_CO_MATERIAL_ONLINE T \r\n" + 
				"	LEFT JOIN T_CO_AREA T1 ON T1.ID=T.AREA_ID "
				+ " WHERE T.DATA_AUTH = :DATA_AUTH\r\n" + "   AND T.MO_NUMBER = :MO_NUMBER\r\n"
				+ "   AND T1.AREA_SN = :AREA_SN\r\n" + "   AND T.TRACK_TYPE = :TRACK_TYPE\r\n");
		
		if ("pg".equals(type)) {
			sql.append( " AND T.DEVICE_SEQ = :DEVICE_SEQ::TEXT\r\n" + " ORDER BY T.TABLE_NO\r\n");
		}else {
			sql.append( " AND T.DEVICE_SEQ = :DEVICE_SEQ\r\n" + " ORDER BY T.TABLE_NO\r\n");
		}
		params.put("DATA_AUTH", dataAuth);
		params.put("MO_NUMBER", moNumber);
		params.put("AREA_SN", areaSn);
		params.put("TRACK_TYPE", trackType);
			params.put("DEVICE_SEQ", deviceSeq);
			
			logging.error("获取Table信息sql="+sql.toString());
			logging.error("获取Table信息params="+new Gson().toJson(params));
			
		if (StrKit.isNotBlank(sql.toString())) {
			list = daoSupport.queryForMapList(sql.toString(), params);
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 获取料站信息
	 * @param dataAuth
	 * @param areaSn
	 * @param moNumber
	 * @param deviceSeq
	 * @param trackType
	 * @param tableNo
	 * @return
	 */
	public List<Map<String, Object>> getLoadpoint(String dataAuth, String areaSn, String moNumber, String deviceSeq,
			String trackType, String tableNo) {
		String type = daoSupport.getDbType().getName();
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		StringBuffer sql = new StringBuffer();
		Map<String, Object> params = new HashMap<String, Object>();
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql.append("SELECT T.LOADPOINT, T.IS_LOAD, T.IS_TRAY, T.IS_SKIP\r\n" + "  FROM T_CO_MATERIAL_ONLINE T\r\n"
					+ " LEFT JOIN T_CO_AREA T1 ON T.AREA_ID = T1.ID \r\n"
					+ " WHERE T.DATA_AUTH = :DATA_AUTH\r\n" + "   AND T.MO_NUMBER = :MO_NUMBER\r\n"
					+ "   AND T1.AREA_SN = :AREA_SN\r\n" + "   AND T.TRACK_TYPE = :TRACK_TYPE\r\n");
			
				sql.append( " AND T.DEVICE_SEQ = :DEVICE_SEQ\r\n" + "   AND T.TABLE_NO = :TABLE_NO\r\n");
			params.put("MO_NUMBER", moNumber);
			params.put("AREA_SN", areaSn);
			params.put("TRACK_TYPE", trackType);
			params.put("DEVICE_SEQ", deviceSeq);
			params.put("TABLE_NO", tableNo);
			params.put("DATA_AUTH", dataAuth);
			
		}else {
			sql.append("SELECT T.LOADPOINT, T.IS_LOAD, T.IS_TRAY, T.IS_SKIP\r\n" + "  FROM T_CO_MATERIAL_ONLINE T \r\n"
					+ " LEFT JOIN T_CO_AREA T1 ON T.AREA_ID = T1.ID \r\n"
					+ " WHERE T.DATA_AUTH = :DATA_AUTH\r\n" + "   AND T.MO_NUMBER = :MO_NUMBER\r\n"
					+ "   AND T1.AREA_SN = :AREA_SN\r\n" + "   AND T.TRACK_TYPE = :TRACK_TYPE\r\n"
					+ "   AND T.DEVICE_SEQ = :DEVICE_SEQ::TEXT\r\n" + "   AND T.TABLE_NO = :TABLE_NO\r\n");
			params.put("MO_NUMBER", moNumber);
			params.put("AREA_SN", areaSn);
			params.put("TRACK_TYPE", trackType);
			params.put("TABLE_NO", tableNo);
			params.put("DATA_AUTH", dataAuth);
			params.put("DEVICE_SEQ", deviceSeq);
		}
		logging.error("获取料站信息sql="+sql.toString());
		logging.error("获取料站信息params="+new Gson().toJson(params));
		if (StrKit.isNotBlank(sql.toString())) {
			list = daoSupport.queryForMapList(sql.toString(), params);
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 获取料站信息
	 * @param dataAuth
	 * @param areaSn
	 * @param moNumber
	 * @param deviceSeq
	 * @param trackType
	 * @param tableNo
	 * @return
	 */
	public List<Map<String, Object>> getLoadpointSum(String dataAuth, String areaSn, String moNumber, String deviceSeq,
			String trackType, String tableNo) {
		String type = daoSupport.getDbType().getName();
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		StringBuffer sql = new StringBuffer();
		Map<String, Object> params = new HashMap<String, Object>();
		if ("oracle".equals(type) || "dm".equals(type)) {
			sql.append("SELECT COUNT(T.ID) AS TOTAL_QTY,\r\n" + "       SUM(CASE\r\n"
					+ "             WHEN T.IS_LOAD = 'Y' THEN\r\n" + "              1\r\n" + "             ELSE\r\n"
					+ "              0\r\n" + "           END) ONLINE_QTY,\r\n" + "       SUM(CASE\r\n"
					+ "             WHEN T.IS_LOAD = 'N' THEN\r\n" + "              1\r\n" + "             ELSE\r\n"
					+ "              0\r\n" + "           END) OFFLINE_QTY,\r\n" + "       SUM(CASE\r\n"
					+ "             WHEN T.IS_SKIP = 'Y' THEN\r\n" + "              1\r\n" + "             ELSE\r\n"
					+ "              0\r\n" + "           END) SKIP_QTY\r\n" + "  FROM T_CO_MATERIAL_ONLINE T\r\n"
					+ " 	LEFT JOIN T_CO_AREA T1 ON T.AREA_ID = T1.ID \r\n"
					+ " WHERE T.DATA_AUTH = :DATA_AUTH\r\n" + "   AND T.MO_NUMBER = :MO_NUMBER\r\n"
					+ "   AND T1.AREA_SN = :AREA_SN\r\n" + "   AND T.TRACK_TYPE = :TRACK_TYPE\r\n"
					+ "   AND T.DEVICE_SEQ = :DEVICE_SEQ\r\n" + "   AND T.TABLE_NO = :TABLE_NO\r\n"
					+ " GROUP BY T.MO_NUMBER,\r\n" + "          T1.AREA_SN,\r\n" + "          T.DEVICE_SEQ,\r\n"
					+ "          T.TRACK_TYPE,\r\n" + "          T.TABLE_NO,\r\n" + "          T.DATA_AUTH\r\n");
			params.put("MO_NUMBER", moNumber);
			params.put("AREA_SN", areaSn);
			params.put("TRACK_TYPE", trackType);
			params.put("DEVICE_SEQ", deviceSeq);
			params.put("TABLE_NO", tableNo);
			params.put("DATA_AUTH", dataAuth);
			
		}else {
			sql.append("SELECT COUNT(T.ID) AS TOTAL_QTY,\r\n" + "       SUM(CASE\r\n"
					+ "             WHEN T.IS_LOAD = 'Y' THEN\r\n" + "              1\r\n" + "             ELSE\r\n"
					+ "              0\r\n" + "           END) ONLINE_QTY,\r\n" + "       SUM(CASE\r\n"
					+ "             WHEN T.IS_LOAD = 'N' THEN\r\n" + "              1\r\n" + "             ELSE\r\n"
					+ "              0\r\n" + "           END) OFFLINE_QTY,\r\n" + "       SUM(CASE\r\n"
					+ "             WHEN T.IS_SKIP = 'Y' THEN\r\n" + "              1\r\n" + "             ELSE\r\n"
					+ "              0\r\n" + "           END) SKIP_QTY\r\n" + "  FROM T_CO_MATERIAL_ONLINE T\r\n"
					+ " 	LEFT JOIN T_CO_AREA T1 ON T.AREA_ID = T1.ID \r\n"
					+ " WHERE T.DATA_AUTH = :DATA_AUTH\r\n" + "   AND T.MO_NUMBER = :MO_NUMBER\r\n"
					+ "   AND T1.AREA_SN = :AREA_SN\r\n" + "   AND T.TRACK_TYPE = :TRACK_TYPE\r\n"
					+ "   AND T.DEVICE_SEQ = :DEVICE_SEQ::TEXT\r\n" + "   AND T.TABLE_NO = :TABLE_NO\r\n"
					+ " GROUP BY T.MO_NUMBER,\r\n" + "          T1.AREA_SN,\r\n" + "          T.DEVICE_SEQ,\r\n"
					+ "          T.TRACK_TYPE,\r\n" + "          T.TABLE_NO,\r\n" + "          T.DATA_AUTH\r\n");
			params.put("DATA_AUTH", dataAuth);
			params.put("MO_NUMBER", moNumber);
			params.put("AREA_SN", areaSn);
			params.put("TRACK_TYPE", trackType);
			params.put("TABLE_NO", tableNo);
			params.put("DEVICE_SEQ", deviceSeq);
		}
		logging.error("getLoadpointSum sql="+sql.toString());
		logging.error("getLoadpointSum params="+new Gson().toJson(params));
		if (StrKit.isNotBlank(sql.toString())) {
			list = daoSupport.queryForMapList(sql.toString(), params);
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 获取料站信息
	 * @param dataAuth
	 * @param areaSn
	 * @param moNumber
	 * @param deviceSeq
	 * @param trackType
	 * @param tableNo
	 * @param isLoad
	 * @param isSkip
	 * @return
	 */
	public List<Map<String, Object>> getLoadpointItem(String dataAuth, String areaSn, String moNumber, String deviceSeq,
			String trackType, String tableNo, String isLoad, String isSkip) {
		String type = daoSupport.getDbType().getName();
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		StringBuffer sql = new StringBuffer();
		Map<String, Object> params = new HashMap<String, Object>();
		if ("oracle".equals(type) || "dm".equals(type)) {
			String tempSql = "SELECT T4.ITEM_CODE, T.LOADPOINT, T6.VALUE AS CHANEL_SN, T.IS_TRAY,T.IS_LOAD,T.IS_SKIP\r\n"
					+ "  FROM T_CO_MATERIAL_ONLINE T\r\n" + "  LEFT JOIN SY_DICT_VAL T2\r\n"
					+ "    ON T.CHANEL_SN = T2.CODE\r\n" + "   AND T2.DICT_CODE = 'CHANEL_SN'\r\n"
					+ "  LEFT JOIN SY_DICT_VAL T3\r\n" + "    ON T.IS_SKIP = T3.CODE\r\n"
					+ "   AND T3.DICT_CODE = 'YOrN'\r\n" 
					+ "   LEFT JOIN T_CO_ITEM T4 ON T4.ID=T.ITEM_CODE_ID \r\n" 
					+ "   LEFT JOIN T_CO_AREA T5 ON T.AREA_ID = T5.ID  LEFT JOIN SY_DICT_VAL T6 ON T6.CODE=T.CHANEL_SN AND T6.DICT_CODE='CHANEL_SN' \r\n" 
					+ " WHERE T.DATA_AUTH = :DATA_AUTH\r\n"
					+ "   AND T.MO_NUMBER = :MO_NUMBER\r\n" + "   AND T5.AREA_SN = :AREA_SN\r\n"
					+ "   AND T.TRACK_TYPE = :TRACK_TYPE\r\n" + "   AND T.DEVICE_SEQ = :DEVICE_SEQ\r\n"
					+ "   AND T.TABLE_NO = :TABLE_NO\r\n";
			params.put("MO_NUMBER", moNumber);
			params.put("AREA_SN", areaSn);
			params.put("TRACK_TYPE", trackType);
			params.put("DEVICE_SEQ", deviceSeq);
			params.put("TABLE_NO", tableNo);
			params.put("DATA_AUTH", dataAuth);
			if (isLoad != null && !"".equals(isLoad)) {
				tempSql += " AND T.IS_LOAD =:IS_LOAD";
				params.put("IS_LOAD", isLoad);
			}
			if (isSkip != null && !"".equals(isSkip)) {
				tempSql += " AND T.IS_SKIP =:IS_SKIP";
				params.put("IS_SKIP", isSkip);
			}
			tempSql += " ORDER BY T4.ITEM_CODE, T.LOADPOINT\r\n";
			sql.append(tempSql);
			
		}else {
			String tempSql = "SELECT T4.ITEM_CODE, T.LOADPOINT, T6.VALUE AS CHANEL_SN, T.IS_TRAY,T.IS_LOAD,T.IS_SKIP\r\n"
					+ "  FROM T_CO_MATERIAL_ONLINE T\r\n" + "  LEFT JOIN SY_DICT_VAL T2\r\n"
					+ "    ON T.CHANEL_SN = T2.CODE\r\n" + "   AND T2.DICT_CODE = 'CHANEL_SN'\r\n"
					+ "  LEFT JOIN SY_DICT_VAL T3\r\n" + "    ON T.IS_SKIP = T3.CODE\r\n"
					+ "   AND T3.DICT_CODE = 'YOrN'\r\n" 
					+ "   LEFT JOIN T_CO_ITEM T4 ON T4.ID=T.ITEM_CODE_ID " + 
					"	  LEFT JOIN T_CO_AREA T5 ON T.AREA_ID = T5.ID  LEFT JOIN SY_DICT_VAL T6 ON T6.CODE=T.CHANEL_SN AND T6.DICT_CODE='CHANEL_SN'"
					+ "  WHERE T.DATA_AUTH = :DATA_AUTH\r\n"
					+ "   AND T.MO_NUMBER = :MO_NUMBER\r\n" + "   AND T5.AREA_SN = :AREA_SN\r\n"
					+ "   AND T.TRACK_TYPE = :TRACK_TYPE\r\n" + "   AND T.DEVICE_SEQ = :DEVICE_SEQ::TEXT\r\n"
					+ "   AND T.TABLE_NO = :TABLE_NO\r\n";
			params.put("MO_NUMBER", moNumber);
			params.put("AREA_SN", areaSn);
			params.put("TRACK_TYPE", trackType);
			params.put("DEVICE_SEQ", deviceSeq);
			params.put("TABLE_NO", tableNo);
			params.put("DATA_AUTH", dataAuth);
			if (isLoad != null && !"".equals(isLoad)) {
				tempSql += " AND T.IS_LOAD =:IS_LOAD";
				params.put("IS_LOAD", isLoad);
			}
			if (isSkip != null && !"".equals(isSkip)) {
				tempSql += " AND T.IS_SKIP =:IS_SKIP";
				params.put("IS_SKIP", isSkip);
			}
			tempSql += " ORDER BY T4.ITEM_CODE, T.LOADPOINT\r\n";
			sql.append(tempSql);
			
		}
		
		logging.error("getLoadpointItem sql="+sql.toString());
		logging.error("getLoadpointItem params="+new Gson().toJson(params));
		if (StrKit.isNotBlank(sql.toString())) {
			list = daoSupport.queryForMapList(sql.toString(), params);
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 获取品质指令集指令名称
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> getQmCmdList(String whCode,String dataAuth, String loginName) {
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		Map<String, Object> params = new HashMap<String, Object>();
//		String sql = "SELECT DISTINCT B.TCL_CODE, B.TCL_NAME\r\n" + 
//				"  FROM T_COMMAND_LIST B\r\n" + 
//				"  JOIN T_CO_JOB_CMDLIST T3\r\n" + 
//				"    ON B.TCL_CODE = T3.CMJ_TCL_CODE\r\n" + 
//				"  JOIN T_CO_JOB T2\r\n" + 
//				"    ON T3.JOB_ID = T2.ID\r\n" + 
//				"  JOIN T_CO_USER_JOB T1\r\n" + 
//				"    ON T1.JOB_ID = T2.ID\r\n" + 
//				"  JOIN SY_USER T0\r\n" + 
//				"    ON T1.USER_ID = T0.ID\r\n" + 
//				" WHERE T0.LOGIN_NAME = :LOGINNAME\r\n" + 
//				"   and B.TCL_CLASSIFY = 'QM'\r\n" + 
//				"   AND T3.DATA_AUTH = :DATAAUTH\r\n" + 
//				"";
		
		String sql = "SELECT DISTINCT\r\n" + 
				"	B.TCL_CODE,\r\n" + 
				"	B.TCL_NAME \r\n" + 
				"FROM\r\n" + 
				"	T_COMMAND_LIST B\r\n" + 
				"	LEFT JOIN T_CO_JOB_CMDLIST T3 ON B.TCL_CODE = T3.CMJ_TCL_CODE \r\n" + 
				"	AND T3.CMJ_TCS_CODE = ( SELECT TCS_CODE FROM T_WORKSTATION_CMD WHERE TW_STATIONSN = :AREA )\r\n" + 
				"	LEFT JOIN T_CO_JOB T2 ON T3.JOB_ID = T2.ID\r\n" + 
				"	LEFT JOIN T_CO_USER_JOB T1 ON T1.JOB_ID = T2.ID\r\n" + 
				"	LEFT JOIN SY_USER T0 ON T1.USER_ID = T0.ID \r\n" + 
				"WHERE\r\n" + 
				"	T0.LOGIN_NAME = :LOGINNAME \r\n" + 
				"	AND B.TCL_CLASSIFY = 'QM' \r\n" + 
				"	AND T3.DATA_AUTH = :DATAAUTH";
		params.put("AREA", whCode);
		params.put("LOGINNAME", loginName);
		params.put("DATAAUTH", dataAuth);
			list = daoSupport.queryForMapList(sql, params);
			list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

		/**
		 * @Description: 物料sn 是否存在母本数据中
		 * @Param: docNo 单号
		 * @Param: dataAuth 组织机构
		 * @Param: itemSn 物料sn
		 * @Author: wzy
		 * @ChangeLog: 2020-9-18 wzy 创建方法 selItemSnByNo
		 */
		public int selItemSnByNo(String docNo, String dataAuth, String itemSn) {
			
			String selSql = " SELECT COUNT(*)  FROM T_QM_INSPECT_PARENT_INFO T   WHERE T.DOC_ID = ? "
					+ " AND T.DATA_AUTH = ?   AND T.ITEM_SN = ? ";
			int count=daoSupport.queryForInt(selSql, new Object[] { docNo, dataAuth, itemSn });
		    return count;
		}
		
		/**
		 * @Description: 获取不良代码 名称 等级
		 * @Param: docNo 检验单号
		 * @Param: dataAuth 组织机构
		 * @Author: wzy
		 * @ChangeLog: 2020-8-14 wzy 创建方法
		 */
		public  Map<String, Object> getErrorInfo(String itemId, String dataAuth) {
			Map<String, Object> map;
			String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
			String sql = "";
			if(!"pg".equals(dbtype)) {
				 sql = " SELECT DISTINCT listagg(ERRORCODE, ',') within group(ORDER BY ERRORCODE) AS ERROR_CODE, \r\n" + 
						"                                   listagg(ERROR_NAME, ',') within group(ORDER BY ERRORCODE) AS ERROR_NAME, \r\n" + 
						"                                   listagg(ERROR_LEVEL, ',') within group(ORDER BY ERRORCODE) AS ERROR_GRADE, \r\n" + 
						"                                   listagg(TA3.VALUE, ',') within group(ORDER BY ERRORCODE) AS ERROR_LEVEL \r\n" + 
						"                     FROM (SELECT REGEXP_SUBSTR(T.ERROR_CODE, '[^,]+', 1, LEVEL) ERRORCODE \r\n" + 
						"                             FROM (SELECT TC1.ERROR_CODE \r\n" + 
						"                                     FROM T_QM_INSPECT_ITEM_INFO TC1 \r\n" + 
						"                                    WHERE TC1.ID = ?) T \r\n" + 
						"                           CONNECT BY LEVEL <= \r\n" + 
						"                                      LENGTH(T.ERROR_CODE) - \r\n" + 
						"                                      LENGTH(REPLACE(T.ERROR_CODE, ',', '')) + 1) TA1 \r\n" + 
						"                     LEFT JOIN T_CO_ERROR_CODE TA2 \r\n" + 
						"                       ON TA2.ERROR_CODE = TA1.ERRORCODE \r\n" + 
						"                      AND TA2.DATA_AUTH = ? \r\n" + 
						"                     LEFT JOIN SY_DICT_VAL TA3\r\n" + 
						"                       ON TA2.ERROR_LEVEL = TA3.CODE\r\n" + 
						"                      AND TA3.DICT_CODE = 'ERROR_LEVEL'\r\n" + 
						"                    WHERE TA1.ERRORCODE IS NOT NULL";
			}else {
				sql = "SELECT\r\n" + 
						"string_agg(TA2.ERROR_CODE, ',' ORDER BY TA2.ERROR_CODE) AS ERROR_CODE,\r\n" + 
						"string_agg(TA2.ERROR_NAME, ',' ORDER BY TA2.ERROR_CODE) AS ERROR_NAME,\r\n" + 
						"string_agg(TA2.ERROR_LEVEL, ',' ORDER BY TA2.ERROR_CODE) AS ERROR_GRADE,\r\n" + 
						"string_agg(TA3.VALUE, ',' ORDER BY TA2.ERROR_CODE) AS ERROR_LEVEL\r\n" + 
						"FROM (\r\n" + 
						"SELECT REGEXP_SPLIT_TO_TABLE(TC1.ERROR_CODE, ',') AS ERRORCODE\r\n" + 
						"FROM T_QM_INSPECT_ITEM_INFO TC1\r\n" + 
						"WHERE TC1.ID = ?\r\n" + 
						") TA1\r\n" + 
						"LEFT JOIN T_CO_ERROR_CODE TA2 ON TA2.ERROR_CODE = TA1.ERRORCODE AND TA2.DATA_AUTH = ? \r\n" + 
						"LEFT JOIN SY_DICT_VAL TA3 ON TA2.ERROR_LEVEL = TA3.CODE AND TA3.DICT_CODE = 'ERROR_LEVEL'\r\n" + 
						"WHERE TA1.ERRORCODE IS NOT NULL\r\n";
			}
			map =ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] { itemId, dataAuth });
			return map;
		}
		

	/**
	 * 根据SN查检验项目结果--样本未抽样
	 * @param docNo
	 * @param dataAuth
	 * @param itemSn
	 * @return
	 */
	public List<Map<String, Object>> getParentInfo(String docNo, String dataAuth, String itemSn) {
		String type = daoSupport.getDbType().getName();
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		Map<String, Object> params = new HashMap<String, Object>();
		String sql = "";
		if (type.equals("pg")) {
			sql = " SELECT  row_number() over() as rownum , ";
		} else {
			sql = " SELECT ROWNUM, ";
		}
		sql += "  T.ID,T.ITEM_SN,T.ITEM_QTY,T.TEST_QTY,T.LOSS_QTY,T.ERROR_QTY,"
				+ " T.TEST_RESULT,T1.VALUE AS TRESULT, T2.NAME AS TEST_USER, "
				+ " TO_CHAR(T.TEST_TIME,'YYYY-MM-DD HH24:MI:SS') AS TEST_TIME,T.MEMO,T3.VR_VALUE,"
				+ " T.SAMPLING_FLAG,T.SAMPLING_QTY " + " FROM T_QM_INSPECT_PARENT_INFO T "
				+ " LEFT JOIN SY_DICT_VAL T1 " + " ON T.TEST_RESULT = T1.CODE AND T1.DICT_CODE='TEST_RESULT' "
				+ " LEFT JOIN SY_USER T2 " + " ON T2.ID = T.TEST_USER " + " LEFT JOIN T_SYS_PARAMETER_INI T3 "
				+ " ON 1=1 AND T3.VR_CLASS = 'QM007' AND T.DATA_AUTH=T3.DATA_AUTH "
				+ " LEFT JOIN T_QM_INSPECT_INFO T4 ON T.DOC_ID=T4.ID \r\n" + 
				"WHERE	T4.DOC_NO=:docNo AND T.DATA_AUTH=:dataAuth ";
		params.put("docNo", docNo);
		params.put("dataAuth", dataAuth);
		if (StrKit.isNotBlank(itemSn)) {
			sql += " AND T.ITEM_SN=:itemSn ";
			params.put("itemSn", itemSn);
		}
			list = daoSupport.queryForMapList(sql.toString(), params);
			list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 根据SN查检验项目结果--
	 * @param itemSn
	 * @param dataAuth
	 * @param docNo
	 * @param object
	 * @return
	 */
	public List<Map<String, Object>> queryQmCheckResultInfo(String itemSn, String dataAuth, String docNo,
			Object object) {
//		itemSn="C WAI A DAOKE12.19$100$1221009";
//		dataAuth="6c6ff394138e488891995c4d408f4062";
//		docNo="JYDH-20221221004";
		String type = daoSupport.getDbType().getName();
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		Map<String, Object> paramsMap = new HashMap<String, Object>();
		String sql = "";
		if (type.equals("pg")) {
			sql = " SELECT  row_number() over() as rownum , ";
		} else {
			sql = " SELECT ROWNUM, ";
		}
		sql += " T.ID,T.TEST_ITEM_SN, T.TEST_ITEM_TYPE,T1.VALUE AS ITEM_TYPE_NAME,T.TEST_ITEM_NAME,T.ERROR_CODE_LIST,T.TEST_QTY,T.TEST_VALUE_LIST, "
				+ "	T.TEST_RANGE,T2.VALUE AS RANGE,T.TEST_UNIT, T3.VALUE AS UNIT, "
				+ " T.MAX_VALUE,T.MIN_VALUE,T.TEST_VALUE,T.TEST_RESULT,T.ERROR_CODE,"
				+ " T4.ERROR_NAME,T6.VALUE AS ERROR_LEVEL,T4.ERROR_LEVEL AS ERROR_GRADE,COALESCE(T.TEST_QTY,0) TEST_QTY,"
				+ " T.ERROR_QTY,T.TEST_DEVICE,T8.VALUE AS TEST_DEVICE_NAME,T.TEST_WAY, " + " T5.VALUE AS WAY,T.TEST_CONTENT,T.MEMO,T.TEST_ORDER,T.IMG_LIST,T.FILE_LIST "
				+ " FROM  T_QM_INSPECT_ITEM_INFO T " + " LEFT JOIN SY_DICT_VAL T1 "
				+ " ON T1.CODE = T.TEST_ITEM_TYPE AND T1.DICT_CODE = 'TEST_ITEM_TYPE' " + " LEFT JOIN SY_DICT_VAL T2 "
				+ " ON T2.CODE = T.TEST_RANGE AND T2.DICT_CODE = 'TEST_RANGE' " + " LEFT JOIN SY_DICT_VAL T3 "
				+ " ON T3.CODE = T.TEST_UNIT AND T3.DICT_CODE = 'TEST_UNIT' " + " LEFT JOIN T_CO_ERROR_CODE T4 "
				+ " ON T4.ERROR_CODE = T.ERROR_CODE AND T4.DATA_AUTH = T.DATA_AUTH " + " LEFT JOIN SY_DICT_VAL T5 "
				+ " ON T5.CODE = T.TEST_WAY AND T5.DICT_CODE='TEST_WAY' " + " LEFT JOIN SY_DICT_VAL T6 "
				+ " ON T6.CODE = T4.ERROR_LEVEL AND T6.DICT_CODE='ERROR_LEVEL'  "
				+ " LEFT JOIN T_CO_DEVICE T7 ON T7.DEVICE_TYPE = T.TEST_DEVICE AND T7.DATA_AUTH=T.DATA_AUTH\r\n" 
				+ " LEFT JOIN SY_DICT_VAL T8 ON T.TEST_DEVICE = T8.CODE AND T8.DICT_CODE = 'DEVICE_TYPE'  "
				+ " LEFT JOIN T_QM_INSPECT_INFO T9 ON T9.ID=T.DOC_ID WHERE T9.DOC_NO=:docNo  AND T.DATA_AUTH=:dataAuth ";
		paramsMap.put("docNo", docNo);
		paramsMap.put("dataAuth", dataAuth);

		if (StrKit.isNotBlank(itemSn)) {
			sql += " AND T.ITEM_SN=:itemSn AND ITEM_SUB_SN IS NULL";
			paramsMap.put("itemSn", itemSn);
		}
		list = daoSupport.queryForMapList(sql.toString(), paramsMap);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 根据SN查检验项目结果--
	 * @param docNo
	 * @param itemSn
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> queryCheckCount(String docNo, String itemSn, String dataAuth) {
		
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		Map<String, Object> paramsMap = new HashMap<String, Object>();
		StringBuffer sql = new StringBuffer();
		
		sql.append("SELECT T.ITEM_QTY,T.TEST_QTY,T.SAMPLING_QTY,T.LOSS_QTY,T.ERROR_QTY ");
		sql.append("FROM T_QM_INSPECT_PARENT_INFO T ");
		sql.append("LEFT JOIN T_QM_INSPECT_INFO T1 ON T1.ID=T.DOC_ID ");
		sql.append("WHERE T.ITEM_SN =:itemSn ");
		sql.append("AND T1.DOC_NO = :docNo ");
		sql.append("AND T.DATA_AUTH= :dataAuth ");
		sql.append("ORDER BY T.CREATE_TIME DESC  ");
		paramsMap.put("itemSn", itemSn);
		paramsMap.put("docNo", docNo);
		paramsMap.put("dataAuth", dataAuth);
		list = daoSupport.queryForMapList(sql.toString(), paramsMap);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	  * 根据SN查检验项目结果--根据不良代码获取不良代码名称
	 * @param errorCode
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> getErrorCodeNameList(String errorCode, String dataAuth) {
		Map<String, Object> map = new HashMap<String, Object>();
		StringBuilder sb = new StringBuilder();
		
		String type = daoSupport.getDbType().getName();
		if ("oracle".equals(type) || "dm".equals(type)) {
			sb.append("SELECT  LISTAGG(TA2.ERROR_NAME, ',') WITHIN GROUP(ORDER BY TA1.ERROR_CODES) AS ERROR_NAME ");
			sb.append(", LISTAGG(TA2.ERROR_LEVEL, ',') within group(order by TA1.ERROR_CODES) as ERROR_LEVEL ");
			sb.append("FROM (SELECT REGEXP_SUBSTR(:errorCode, '[^,]+', 1, LEVEL) ERROR_CODES  ");
			sb.append(" FROM DUAL ");
			sb.append("  CONNECT BY LEVEL <= LENGTH(:errorCode) - LENGTH(REPLACE(:errorCode, ',', '')) + 1) TA1  ");
			sb.append("  LEFT JOIN T_CO_ERROR_CODE TA2  ON TA1.ERROR_CODES = TA2.ERROR_CODE  AND TA2.DATA_AUTH = :DATA_AUTH ");
		}else {
			sb.append("SELECT  string_agg(TA2.ERROR_NAME, ',' ORDER BY TA1.ERROR_CODES) AS ERROR_NAME, ");
			sb.append(" string_agg(TA2.ERROR_LEVEL, ',' ORDER BY TA1.ERROR_CODES) AS ERROR_LEVEL ");
			sb.append("FROM (SELECT regexp_split_to_table(:errorCode, ',') AS ERROR_CODES ) TA1  ");
			sb.append("  LEFT JOIN T_CO_ERROR_CODE TA2  ON TA1.ERROR_CODES = TA2.ERROR_CODE  AND TA2.DATA_AUTH = :DATA_AUTH ");
		}
		
		map.put("DATA_AUTH", dataAuth);
		map.put("errorCode", errorCode);
		List<Map<String, Object>> list = daoSupport.queryForMapList(sb.toString(), map);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	  * 获取不良代码列表
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> getErrorCodeList(String dataAuth) {
		Map<String, Object> map = new HashMap<String, Object>();
		StringBuilder sb = new StringBuilder();
		sb.append("			SELECT T.ERROR_CODE,T.ERROR_NAME,T.ERROR_LEVEL   ");
		sb.append(" FROM T_CO_ERROR_CODE T ");
		sb.append(" WHERE T.DATA_AUTH=:DATA_AUTH ");
		map.put("DATA_AUTH", dataAuth);
		List<Map<String, Object>> list = daoSupport.queryForMapList(sb.toString(), map);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	  * 查询检验结果信息的不良数量
	 * @param docNo
	 * @param itemSn
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> queryQmErrorQty(String docNo, String itemSn, String dataAuth) {
		StringBuffer sql = new StringBuffer();
		Map<String, String> params = new HashMap<String, String>();
		String type = daoSupport.getDbType().getName();
		if ("oracle".equals(type) || "dm".equals(type)) {
		sql.append("SELECT coalesce(SUM(T.ERROR_QTY),0) AS SUM_ERROR_QTY ");
		sql.append("FROM T_QM_INSPECT_ITEM_INFO T ");
		sql.append("LEFT JOIN T_QM_INSPECT_INFO T1 ON T1.ID=T.DOC_ID ");
		sql.append("WHERE T.ITEM_SN= :ITEM_SN  ");
		
		sql.append("AND T1.DOC_NO= :DOC_NO  ");
		sql.append("AND T.DATA_AUTH=:DATA_AUTH ");
		params.put("DOC_NO", docNo);
		params.put("ITEM_SN", itemSn);
		params.put("DATA_AUTH", dataAuth);
		}else {
			sql.append("SELECT COALESCE(SUM(T.ERROR_QTY),0) AS SUM_ERROR_QTY ");
			sql.append("FROM T_QM_INSPECT_ITEM_INFO T ");
			sql.append("LEFT JOIN T_QM_INSPECT_INFO T1 ON T1.ID=T.DOC_ID ");
			sql.append("WHERE T.ITEM_SN= :ITEM_SN  ");
			sql.append("AND T1.DOC_NO= :DOC_NO  ");
			sql.append("AND T.DATA_AUTH=:DATA_AUTH ");
			params.put("DOC_NO", docNo);
			params.put("ITEM_SN", itemSn);
			params.put("DATA_AUTH", dataAuth);
		}
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql.toString(), params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	  * 获取检验项目类型列表
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> getTestItemTypeList(String dataAuth) {
		StringBuffer sql = new StringBuffer();
		Map<String, String> params = new HashMap<String, String>();
		sql.append(" SELECT T.CODE,T.VALUE  ");
		sql.append("FROM SY_DICT_VAL T  ");
		sql.append("WHERE T.DICT_CODE = 'TEST_ITEM_TYPE'  AND T.DATA_AUTH=:DATA_AUTH ");
		params.put("DATA_AUTH", dataAuth);
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql.toString(), params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 获取设备信息列表
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> getDeviceTypeList(String dataAuth) {
		StringBuffer sql = new StringBuffer();
		Map<String, String> params = new HashMap<String, String>();
		sql.append(" SELECT T.CODE,T.VALUE    ");
		sql.append("FROM SY_DICT_VAL T  ");
		sql.append("WHERE T.DICT_CODE = 'DEVICE_TYPE'  AND T.DATA_AUTH=:DATA_AUTH ");
		params.put("DATA_AUTH", dataAuth);
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql.toString(), params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * @Description: 校验多样本子集sn是否存在在T_QM_INSPECT_ITEM_INFO/检验项目结果信息表中
	 * @Param: testItemSn 检验项目代码
	 * @Param: dataAuth 组织机构
	 * @Author: wzy
	 * @ChangeLog: 2020-8-14 wzy 创建方法
	 */
	public  int checkSampleSnbyTestSn(String testItemSn, String docNo, String dataAuth, String itemSn) {
		String sql = " SELECT 1 " + " FROM T_QM_INSPECT_ITEM_INFO T "
				+ " WHERE  T.TEST_ITEM_SN=? AND T.DATA_AUTH = ? AND DOC_ID=? " + " AND (ITEM_SN=? OR ITEM_SUB_SN =? ) ";
		int count =ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { testItemSn, dataAuth, docNo, itemSn, itemSn });
		return count;
	}
	
	/**
	 * 
	 * @MethodName: addInsItem
	 * @Description: 新增检验项目结果信息
	 * @author wangxiang
	 * @param insItemInfo void
	 * @date 2022-11-08 17:21:06
	 */
	public void addInsItem(QmInspectItemInfo insItemInfo) {
		 ServiceFacade.getDaoSupport().insert(insItemInfo);
	}
	
    /**
	 * @Description: 修改检验项目结果信息
	 * @Param: InsMidItemInfo 检验项目结果信息表--实体类
	 * @Author: yy
	 * @ChangeLog: 2022-11-8 wangxiang
	 */
	public void editSampleItemInfo(QmInspectItemInfo insItemInfo, String itemSn) {
		Map<String, Object> param = MapKit.newHashMap();;
		StringBuffer sb = new StringBuffer();
		sb.append(" UPDATE T_QM_INSPECT_ITEM_INFO  SET ");
		sb.append(" EDIT_TIME = :editTime, ");
		sb.append(" EDIT_USER = :editUser, ");
		sb.append(" DATA_AUTH = :dataAuth, ");
		sb.append(" DEPT_ID = :deptId, ");
		sb.append(" DOC_ID = :docNo, ");
		sb.append(" ITEM_SN = :itemSn, ");
		sb.append(" ITEM_SUB_SN = :itemSubSn, ");
		sb.append(" TEST_RESULT = :testResult, ");
		sb.append(" TEST_TIME = :testTime, ");
		sb.append(" TEST_WAY = :testWay, ");
		sb.append(" TEST_USER = :testUser, ");
		if (insItemInfo.getTestValue() != null && !"".equals(insItemInfo.getTestValue())) {
			sb.append(" TEST_VALUE_LIST = :testValueList, ");
			sb.append(" TEST_VALUE = :testValue, ");
			param.put("testValueList", insItemInfo.getTestValue());
			param.put("testValue",insItemInfo.getTestValue());
		}
		sb.append(" TEST_ORDER = :testOrder ,");
		// 上限值 固定值
		if (insItemInfo.getMaxValue() != null && !"".equals(insItemInfo.getMaxValue())) {
			String parseMaxValue = StrKit.toString(insItemInfo.getMaxValue());
			sb.append(" MAX_VALUE = :maxValue, ");
			param.put("maxValue",parseMaxValue);
		}
		sb.append(" MIN_VALUE = :minValue, ");
		sb.append(" TEST_CONTENT = :testContent, ");
		sb.append(" TEST_DEVICE = :testDevice ,");
		sb.append(" TEST_ITEM_NAME = :testItemName, ");
		sb.append(" TEST_ITEM_SN = :testItemSn, ");
		sb.append(" TEST_ITEM_TYPE = :testItemType, ");
		sb.append(" TEST_ORDER = :testOrder, ");
		sb.append(" TEST_RANGE = :testRange, ");
		sb.append(" TEST_UNIT = :testUnit, ");
		sb.append(" ERROR_CODE = :errorCode, ");
		sb.append(" ERROR_CODE_LIST = :errorCodeList, ");
		sb.append(" ERROR_QTY = :errorQty, ");
		sb.append(" MEMO = :memo ,");
		sb.append(" IMG_LIST = :imgList ,");
		sb.append(" FILE_LIST = :fileList, ");
		sb.append(" TEST_QTY = :testQty ");
		param.put("editTime", insItemInfo.getEditTime());
		param.put("editUser", insItemInfo.getEditUser());
		param.put("dataAuth", insItemInfo.getDataAuth());
		param.put("deptId", insItemInfo.getDeptId());
		param.put("docNo", insItemInfo.getDocId());
		param.put("itemSn", insItemInfo.getItemSn());
		param.put("itemSubSn", insItemInfo.getItemSubSn());
		param.put("testResult", insItemInfo.getTestResult());
		param.put("testTime", insItemInfo.getTestTime());
		param.put("testWay", insItemInfo.getTestWay());
		param.put("testUser", insItemInfo.getTestUser());
		param.put("testOrder", insItemInfo.getTestOrder());
		param.put("minValue", insItemInfo.getMinValue());
		param.put("testContent", insItemInfo.getTestContent());
		param.put("testDevice", insItemInfo.getTestDevice());
		param.put("testItemName", insItemInfo.getTestItemName());
		param.put("testItemSn", insItemInfo.getTestItemSn());
		param.put("testItemType", insItemInfo.getTestItemType());
		param.put("testOrder", insItemInfo.getTestOrder());
		param.put("testRange", insItemInfo.getTestRange());
		param.put("testUnit", insItemInfo.getTestUnit());
		param.put("errorCode",  insItemInfo.getErrorCode());
		param.put("errorCodeList", insItemInfo.getErrorCode());
		param.put("errorQty", insItemInfo.getErrorQty());
		param.put("memo", insItemInfo.getMemo());
		param.put("imgList", insItemInfo.getImgList());
		param.put("fileList", insItemInfo.getFileList());
		param.put("testQty", insItemInfo.getTestQty());
		
		sb.append(" WHERE TEST_ITEM_SN =:wh_testItemSn  AND DOC_ID = :wh_docNo  AND DATA_AUTH=:wh_dataAuth AND ITEM_SN =:wh_itemSn" );
		param.put("wh_testItemSn", insItemInfo.getTestItemSn());
		param.put("wh_docNo", insItemInfo.getDocId());
		param.put("wh_dataAuth", insItemInfo.getDataAuth());
		param.put("wh_itemSn", itemSn);
		
		ServiceFacade.getDaoSupport().executeSQL(sb.toString(),param);
	}

	/**
	 * 
	 * @Description: 删除多余的检验项目
	 * @Param: docNo 单号
	 * @Param: dataAuth 组织机构
	 * @Param: itemSn 物料sn
	 * @Param: type 1---》删除多样本sn检验项目 2.删除样本sn检验项目
	 */
	public void delInsItem(String docNo, String dataAuth, String itemSn, String type) {
		String delSql = " DELETE  FROM T_QM_INSPECT_ITEM_INFO   WHERE DOC_ID=? AND DATA_AUTH = ? AND ITEM_SN= ? ";

		delSql += type.equals("1") ? " AND ITEM_SUB_SN IS NOT NULL " : " AND ITEM_SUB_SN IS NULL ";
		daoSupport.executeSQL(delSql, new Object[] { docNo, dataAuth, itemSn });
	}

	/**
	 * 
	 * @Description: 重置检验母本信息
	 * @Param: errorQty 不良数
	 * @Param: realQty 实抽数
	 * @Param: docId 单号ID
	 * @Param: dataAuth 组织机构
	 */
	public void editInsSchemeNum(String errorQty, String realQty, String docId, String dataAuth) {
		String editSql = " UPDATE T_QM_INSPECT_SCHEME_INFO  " + " SET ERROR_QTY = ?, " + " REAL_QTY  = ? "
				+ " WHERE  DOC_ID=? AND DATA_AUTH=? ";
		int interrorQty = Integer.parseInt(errorQty);
		int intrealQty = Integer.parseInt(realQty);
		daoSupport.executeSQL(editSql, new Object[] { interrorQty, intrealQty, docId, dataAuth });
		
	}

	/**
	 * 查询参数配置
	 * @param vrClass
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> getParameterInfo(String vrClass,String dataAuth){
		String sql = "SELECT VR_CLASS,DEL_FLAG,PRG_NAME,VR_DESC,VR_FUNC,VR_ITEM,"
				+ "VR_TYPE,VR_VALUE FROM T_SYS_PARAMETER_INI WHERE VR_CLASS=? and data_auth=? ";
		List<Map<String, Object>> caIdLists = daoSupport.queryForMapList(sql, new Object[] { vrClass,dataAuth });
		caIdLists=daoSupport.convertMapKey(caIdLists, MapKeyCaseType.UPPER);
		return caIdLists;
	}

	/**
	 * 
	 * @Description: 获取检验单数据
	 * @Param: docNo 单号
	 * @Param: dataAuth 组织机构
	 * @return
	 */
	public Map<String, Object> getInsPectByDocNo(String docNo, String dataAuth) {
		String sql = " SELECT TEST_STEP,SEND_DEPT,ITEM_CODE_ID AS ITEM_CODE,CUST_ID AS CUST_CODE,SUPPLIER_ID AS SUPPLIER_CODE,"
				+ " SEND_QTY,INSEPCT_GRADE,TYPE_SETTING_ID,AREA_SN " + " FROM T_QM_INSPECT_INFO T "
				+ " WHERE T.DOC_NO=? AND T.DATA_AUTH = ? ";
		Map<String, Object> map = daoSupport.queryForMap(sql, new Object[] { docNo, dataAuth });
		map=daoSupport.convertMapKey(map, MapKeyCaseType.UPPER);
		return map;
	}

	/**
	 * 
	  * @Description: 判断检验单抽样方案项目类型信息是否存在
	 * @Param: docNo 检验单号
	 * @Param: dataAuth 组织机构
	 * @Param: testItemType 检验项目类型
	 * @return
	 */
	public int checkSchemeInfo(String docNo, String dataAuth, String testItemType, String errorLevel) {
		String sql = "SELECT 1 " + " FROM T_QM_INSPECT_SCHEME_INFO T LEFT JOIN T_QM_INSPECT_SCHEME_INFO_SUB T2 ON T.ID = T2.MAIN_ID "
				+ " WHERE T.DOC_ID = ? AND T.DATA_AUTH=? AND T.TEST_ITEM_TYPE=? " + " AND T2.ERROR_LEVEL =? ";
		int count = daoSupport.queryForInt(sql, new Object[] { docNo, dataAuth, testItemType, errorLevel });
		return count;
	}

	/**
	 * 
	 * @Description: 通过品质单号校验类型
	 * @Param: docNo 品质单号
	 * @Param: dataAuth 组织机构
	 * @Param: sampleType 检验项目类型
	 * @Param: errorGrade 不良等级
	 * @return
	 */
	public int checkSampleType(String docNo,String dataAuth,
			String sampleType,String errorGrade,String insepctGrade) {
		
		String sql = "SELECT 1 FROM T_QM_SAMPLE_TYPE_SETTING_SUB  T "
				+ " LEFT JOIN T_QM_SAMPLING_PLAN B" + 
				"     ON t.PLAN_ID = B.ID "
				+ "  WHERE T.TYPE_SETTING_ID = ("
				+ "  SELECT TYPE_SETTING_ID "
				+ "  FROM T_QM_INSPECT_INFO "
				+ "  WHERE DOC_NO =? AND DATA_AUTH = ? ) "
				+ "  AND T.DATA_AUTH = ? AND TEST_ITEM_TYPE =? "
				+ "  AND (ERROR_LEVEL=? OR T.SAMPLE_SCHEME <> '0') AND COALESCE(B.INSEPCT_GRADE, ' ') = CASE "
				+ "  WHEN B.SAMPLE_SCHEME = '0' THEN "
				+ "  ? ELSE  COALESCE(B.INSEPCT_GRADE, ' ')  END  ";
		int count = daoSupport.queryForInt(sql, new Object[]{docNo,dataAuth,dataAuth,sampleType,errorGrade,insepctGrade});
		
		return count;
	}

	/**
	 * 
	 * @Description: 添加检验项目类型
		 * @Param: testStep 阶别
		 * @Param: sendDept 送检部门
		 * @Param: itemCode 料号
		 * @Param: mEmp 员工
		 * @Param: dataAuth 组织机构
		 * @Param: addType 类型参数
		 * @Param: custCode 客户
		 * @Param: supplierCode 供应商
		 * @Param: docNo 单号
		 * @Param: sendQty 送检数量
		 * @Param: insepctGrade 单号水平等级
		 * @Param: itemType 检验类型
		 * @Param: settinId 检验项目类型设置id
	 * @return
	 */
	public Object[]  addSampleType(String testStep, String sendDept, String itemCode, String mEmp, String dataAuth,
			String addType, String custCode, String supplierCode, String docNo, String sendQty, String insepctGrade,
			String itemType, String settinId, String mLang, String userId) {
		
		// 存储过程
				String proc = "P_QM_SAVE_INS_SCHEME";
				// 入参集合
				Map<Integer, Object> inMap = new HashMap<Integer, Object>();
				inMap.put(1, testStep);
				inMap.put(2, sendDept);
				inMap.put(3, itemCode);
				inMap.put(4, mEmp);
				inMap.put(5, dataAuth);
				inMap.put(6, addType);
				inMap.put(7, custCode);
				inMap.put(8, supplierCode);
				inMap.put(9, docNo);
				inMap.put(10, sendQty);
				inMap.put(11, insepctGrade);
				inMap.put(12, itemType);
				inMap.put(13, settinId);
				inMap.put(14, mLang);
				// 出参集合
				Map<Integer, Integer> outMap = new HashMap<Integer, Integer>();
				outMap.put(15, Types.VARCHAR);
				Object[] result = daoSupport.executeProcedure(proc, inMap, outMap);
				return result;
	}

	/**
	 * @Description: 获取有效期时间
     * @Param: deviceSn 设备SN
     * @Param: dataAuth 组织机构
	 * @return
	 */
	public Map<String, Object> getExpireDate(String deviceSn, String dataAuth) {
		String sql = "  select EXPIRE_DATE from T_CO_DEVICE where DEVICE_SN= ?  and  DATA_AUTH =?";
		Map<String, Object> map = daoSupport.queryForMap(sql, new Object[] {deviceSn, dataAuth});
		map=daoSupport.convertMapKey(map, MapKeyCaseType.UPPER);
		return map;
	}

	/**
	 * @Description: 删除检验项目中间表
	 * @Param: InsMidItemInfo 检验项目中间表--实体类
	 * @param docNo
	 * @param testItemSn
	 * @param dataAuth
	 * @param itemSn
	 * @param loginName
	 * @param userId
	 */
	public void delInsItembyTestSnAndItemSn(String docNo, String testItemSn, String dataAuth,String itemSn,String loginName,String userId) {
		
		String sql="    DELETE FROM T_QM_INSPECT_ITEM_INFO WHERE DOC_ID=? AND TEST_ITEM_SN=? AND DATA_AUTH=? AND ITEM_SN =? ";
		daoSupport.executeSQL(sql,new Object[] {docNo,testItemSn,dataAuth,itemSn});
		
		SysTableChangeLog log= new SysTableChangeLog();
		log.setCreateUser(userId);
		log.setTableName("T_QM_INSPECT_ITEM_INFO");
		log.setDataAuth(dataAuth);
		log.setEmpName(loginName);
		log.setSourceCode("moredev.common.cls.commonmode.DataBaseUtils");
		log.setSourceDataId(null);
		log.setOpType("3");
		
		//添加进操作日志表
		HashMap<String, Object> map=new HashMap<String, Object>();
		map.put("createUser", userId);
		map.put("tableName", "T_QM_INSPECT_ITEM_INFO");
		map.put("dataAuth", dataAuth);
		map.put("empName", loginName);
		map.put("sourceCode", "moredev.common.cls.commonmode.DataBaseUtils");
		map.put("sourceDataId", null);
		map.put("opType", "3");
		log.setOpContent(new Gson().toJson(map));
		log.setId(StrKit.uuid());
		log.setCreateTime(DateKit.currentTime());
		daoSupport.insert(log);
	}

	/**
	 * @Description: 修改设备使用次数
     * @Param: deviceSn 设备SN
     * @Param: dataAuth 组织机构
     * @Param: frequency 样本数
	 */
	public void editUsedTimesBySn(String frequency,String dataAuth,String deviceSn) {
		String upSql =" UPDATE T_CO_DEVICE SET USED_TIMES =COALESCE(USED_TIMES,0)+? "
				+ " WHERE DATA_AUTH = ? AND DEVICE_SN=? ";
		
		ServiceFacade.getDaoSupport().executeSQL(upSql, new Object[] {Integer.valueOf(frequency),dataAuth,deviceSn});
	}

	public void editInsParent(QmInspectParentInfo insParentInfo, String loginName, String userId) {
		String upSql =" UPDATE T_QM_INSPECT_PARENT_INFO SET EDIT_TIME =? "
				+ " ,EDIT_USER = ?  "
				+ " ,DATA_AUTH = ?  "
				+ " ,DEPT_ID = ?  "
				+ " ,ERROR_QTY = ?  "
				+ " ,LOSS_QTY = ?  "
				+ " ,SAMPLING_QTY = ?  "
				+ ", TEST_QTY = ?  "
				+ " ,TEST_RESULT = ?  "
				+ " ,TEST_STATUS = ?  "
				+ " ,TEST_TIME = ?  "
				+ " ,TEST_USER = ?  "
				+ " ,MEMO = ?  "
				+ " WHERE DOC_ID=? AND ITEM_SN=? AND DATA_AUTH=? ";
		daoSupport.executeSQL(upSql, new Object[] {insParentInfo.getCreateTime(),insParentInfo.getCreateUser(), insParentInfo.getDataAuth(),
				insParentInfo.getDeptId(),insParentInfo.getErrorQty(),insParentInfo.getLossQty(),insParentInfo.getSamplingQty(),
				insParentInfo.getTestQty(),insParentInfo.getTestResult(),insParentInfo.getTestStatus(),insParentInfo.getTestTime(),
				insParentInfo.getTestUser(),insParentInfo.getMemo(),insParentInfo.getDocId(),insParentInfo.getItemSn(),insParentInfo.getDataAuth()});
	}
	
	/**
	 * @Description: 获取母本信息
	 * @Param: docNo 检验单号
	 * @Param: dataAuth 组织机构
	 * @Param: itemSn 物料SN
	 * @Author: wzy
	 * @ChangeLog: 2020-8-13 wzy 创建方法 2021-9-23 wzy 过滤掉未检验的数据
	 */
	public  List<Map<String, Object>> getParentInfo(String docNo, String dataAuth, String itemSn, String status) {
		String dbtype =  ServiceFacade.getDaoSupport().getDbType().getName();
		String sql = "";
		if (dbtype.equals("pg")) {
			sql = " SELECT  row_number() over() as rownum , ";
		} else {
			sql = " SELECT ROWNUM, ";
		}
		Map<String, String> map = MapKit.newHashMap();
		sql += "  T.ID,T.ITEM_SN,T.ITEM_QTY,T.TEST_QTY,T.LOSS_QTY,T.ERROR_QTY,"
				+ " T.TEST_RESULT,T1.VALUE AS TEST_RESULT_NAME, T2.NAME AS TEST_USER, "
				+ " TO_CHAR(T.TEST_TIME,'YYYY-MM-DD HH24:MI:SS') AS TEST_TIME,T.MEMO,T3.VR_VALUE,"
				+ " T.SAMPLING_FLAG,T.SAMPLING_QTY " + " FROM T_QM_INSPECT_PARENT_INFO T "
				+ " LEFT JOIN SY_DICT_VAL T1 " + " ON T.TEST_RESULT = T1.CODE AND T1.DICT_CODE='TEST_RESULT' "
				+ " LEFT JOIN SY_USER T2 " + " ON T2.ID = T.TEST_USER " + " LEFT JOIN T_SYS_PARAMETER_INI T3 "
				+ " ON 1=1 AND T3.VR_CLASS = 'QM007' AND T.DATA_AUTH=T3.DATA_AUTH "
				+ " WHERE T.DOC_ID=:docNo AND T.DATA_AUTH=:dataAuth ";
		map.put("docNo", docNo);
		map.put("dataAuth", dataAuth);
		if (StrKit.isNotBlank(itemSn)) {
			sql += " AND T.ITEM_SN=:itemSn ";
			map.put("itemSn", itemSn);
		}
		if (StrKit.isNotBlank(status)) {
			sql += " AND T.TEST_STATUS=:status ";
			map.put("status", status);
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, map);
		list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	

	   /**
		 * @Description: 获取检验单 检测数量和不良数量
		 * @Param: InsMidItemInfo 检验项目中间表--实体类
		 * @Author: yy
		 * @ChangeLog: 2022-10-21 yy 创建方法
		 */
		public  Map<String, Object> getDocQtyMap(String docNo, String dataAuth) {
			Map<String, Object> docQtyMap = MapKit.newHashMap();;
			String QtySql = "SELECT COALESCE(T1.REAL_QTY,0) maxTestQty, COALESCE(T1.ERROR_QTY,0) maxErrorQty,STATUS,TEST_RESULT " + 
					"   FROM T_QM_INSPECT_INFO T1 " + 
					"   WHERE T1.DOC_NO = ? " + 
					"   AND T1.DATA_AUTH = ? ";
			docQtyMap = ServiceFacade.getDaoSupport().queryForMap(QtySql,new Object[] { docNo, dataAuth });
			return MapKeyToUpperCase.upperCaseMap(docQtyMap);
		}
		
		/**
		 * @Description: 获取检验单抽样方案项目类型信息母表关联子表
		 * @Param: docNo 检验单号
		 * @Param: dataAuth 组织机构
		 * @Author: yy
		 * @ChangeLog: 2022-10-17 yy 创建方法
		 */
		public  List<Map<String, Object>> getSchemeInfoNew(String docNo, String dataAuth) {
			String sql = "";
			// 2020- 11-26 zqh
			String dbtype =  ServiceFacade.getDaoSupport().getDbType().getName();
			if (dbtype.equals("pg")) {
				sql = " SELECT  row_number() over() as ROWNUM , ";
			} else {
				sql = " SELECT ROWNUM, ";
			}
			sql +=  "  TA1.* FROM (SELECT TA1.ID,T1.PLAN_NAME,T2.VALUE AS SAMPLE_SCHEME,T.TEST_ITEM_TYPE TEST_ITEM_TYPE_VALUE, T3.VALUE     AS TEST_ITEM_TYPE, " + 
					"               T4.VALUE     AS ERROR_LEVEL, " + 
					"               T5.VALUE     AS TEST_LEVEL, " + 
					"               T.TEST_GRADE, " + 
					"               TA1.AQL_VALUE, " + 
					"               TA1.AC_VALUE, " + 
					"               TA1.RE_VALUE, " + 
					"               T.PLAN_QTY, " + 
					"               T.REAL_QTY, " + 
					"               TA1.ERROR_QTY, " + 
					"               T7.VALUE     AS TEST_RESULT " + 
					"          FROM T_QM_INSPECT_SCHEME_INFO T " + 
					"          LEFT JOIN T_QM_INSPECT_SCHEME_INFO_SUB TA1  ON TA1.MAIN_ID = T.ID " + 
					"          LEFT JOIN T_QM_SAMPLING_PLAN T1   ON T1.ID = T.PLAN_ID AND T.DATA_AUTH = T1.DATA_AUTH " + 
					"          LEFT JOIN SY_DICT_VAL T2  ON T1.SAMPLE_SCHEME = T2.CODE  AND T2.DICT_CODE = 'SAMPLE_SCHEME' " + 
					"          LEFT JOIN SY_DICT_VAL T3  ON T3.CODE = T.TEST_ITEM_TYPE  AND T3.DICT_CODE = 'TEST_ITEM_TYPE' " + 
					"          LEFT JOIN SY_DICT_VAL T4  ON T4.CODE = TA1.ERROR_LEVEL   AND T4.DICT_CODE = 'ERROR_LEVEL' " + 
					"          LEFT JOIN SY_DICT_VAL T5  ON T5.CODE = T.TEST_LEVEL  AND T5.DICT_CODE = 'QMS_TEST_LEVEL' " + 
					"          LEFT JOIN SY_DICT_VAL T7  ON T.TEST_RESULT = T7.CODE  AND T7.DICT_CODE = 'TEST_RESULT' " + 
					"          WHERE T.DOC_ID = ?  AND T.DATA_AUTH = ? " + 
					"          ORDER BY T.TEST_ITEM_TYPE,TA1.ERROR_LEVEL DESC) TA1 ";
			List<Map<String, Object>> list =  ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { docNo, dataAuth });
			list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
			return list;
		}

	
	/**
	 * @Description: 获取检验单抽样方案项目类型信息
	 * @Param: docNo 检验单号
	 * @Param: dataAuth 组织机构
	 * @Author: wzy
	 * @ChangeLog: 2020-8-11 wzy 创建方法
	 */
	public  List<Map<String, Object>> getSchemeInfo(String docNo, String dataAuth) {
		String sql = "";
		// 2020- 11-26 zqh
		String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
		if (dbtype.equals("pg")) {
			sql = " SELECT  row_number() over() AS ROWNUM,T.ID,T1.PLAN_NAME,T2.VALUE AS SAMPLE_SCHEME,";
		} else {
			sql = " SELECT ROWNUM,T.ID,T1.PLAN_NAME,T2.VALUE AS SAMPLE_SCHEME,";
		}

		sql = sql + " T3.VALUE AS TEST_ITEM_TYPE,T4.VALUE AS ERROR_LEVEL, "
				+ " T5.VALUE AS TEST_LEVEL,T6.VALUE AS TEST_GRADE," + " T.AQL_VALUE,T.AC_VALUE,T.RE_VALUE,T.PLAN_QTY,"
				+ " T.REAL_QTY,T.ERROR_QTY,T7.VALUE AS TEST_RESULT ,'0' AS TEST_QTY" + " FROM T_QM_INSPECT_SCHEME_INFO T "
				+ " LEFT JOIN T_QM_SAMPLING_PLAN T1 " + " ON T1.ID = T.PLAN_ID AND T.DATA_AUTH = T1.DATA_AUTH "
				+ " LEFT JOIN SY_DICT_VAL T2 " + " ON T1.SAMPLE_SCHEME = T2.CODE AND T2.DICT_CODE = 'SAMPLE_SCHEME' "
				+ " LEFT JOIN SY_DICT_VAL T3 " + " ON T3.CODE = T.TEST_ITEM_TYPE AND T3.DICT_CODE = 'TEST_ITEM_TYPE' "
				+ " LEFT JOIN SY_DICT_VAL T4 " + " ON T4.CODE = T.ERROR_LEVEL AND T4.DICT_CODE = 'ERROR_LEVEL' "
				+ " LEFT JOIN SY_DICT_VAL T5 " + " ON T5.CODE = T.TEST_LEVEL AND T5.DICT_CODE = 'QMS_TEST_LEVEL' "
				+ " LEFT JOIN SY_DICT_VAL T6 " + " ON T6.CODE = T.TEST_GRADE AND T6.DICT_CODE ='QMS_TEST_GRADE' "
				+ " LEFT JOIN SY_DICT_VAL T7 " + " ON T.TEST_RESULT = T7.CODE AND T7.DICT_CODE = 'TEST_RESULT' "
				+ " WHERE T.DOC_ID=? AND T.DATA_AUTH=? ";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { docNo, dataAuth });

		return list;
	}
	
	  /**
		 * @Description: 更新检验项目结果信息
		 * @Param: InsMidItemInfo 检验项目结果信息表--实体类
		 * @Author: yy
		 * @ChangeLog: 2022-10-17 yy 创建方法 
		 */
		public void getSchemeInfoSub(String docNo, String dataAuth,String userId,String docId) {
			try {
//				GB/T2828.1-2012 获取不良数量
				String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
				String schemeErrorSql=""; 
				if (dbtype.equals("pg")) {
					schemeErrorSql ="SELECT TB1.TEST_ITEM_TYPE,\r\n" + 
							"				                   TB1.ERROR_LEVEL,\r\n" + 
							"				                   MAX(TB1.ERROR_QTY) ERROR_QTY\r\n" + 
							"				              FROM (SELECT TA1.TEST_ITEM_TYPE,\r\n" + 
							"				                           T2.ERROR_LEVEL,\r\n" + 
							"				                           TA1.TEST_ITEM_SN,\r\n" + 
							"				                           COUNT(TA1.ERROR_CODES) ERROR_QTY\r\n" + 
							"				                      FROM (SELECT  T.TEST_ITEM_TYPE,\r\n" + 
							"				                                            T.TEST_ITEM_SN,\r\n" + 
							"				                                            regexp_split_to_table(T.ERROR_CODE,\r\n" + 
							"				                                                         ',') ERROR_CODES,\r\n" + 
							"				                                            T.TEST_QTY,\r\n" + 
							"				                                            T.ITEM_SN,\r\n" + 
							"				                                            T.DATA_AUTH\r\n" + 
							"				                              FROM (SELECT TEST_ITEM_TYPE,TEST_ITEM_SN,ERROR_CODE,TEST_QTY,ITEM_SN,DATA_AUTH FROM T_QM_INSPECT_ITEM_INFO WHERE DOC_ID = ? AND DATA_AUTH = ?  AND ITEM_SN IS NOT NULL ) T) TA1\r\n" + 
							"				                      LEFT JOIN T_CO_ERROR_CODE T2\r\n" + 
							"				                        ON T2.ERROR_CODE = TA1.ERROR_CODES AND T2.DATA_AUTH = TA1.DATA_AUTH \r\n" + 
							"				                     GROUP BY T2.ERROR_LEVEL,\r\n" + 
							"				                              TA1.TEST_ITEM_TYPE,\r\n" + 
							"				                              TA1.TEST_ITEM_SN\r\n" + 
							"				                     ORDER BY ERROR_LEVEL DESC) TB1 WHERE TB1.TEST_ITEM_TYPE IS NOT NULL  \r\n" + 
							"				             GROUP BY TB1.ERROR_LEVEL, TB1.TEST_ITEM_TYPE\r\n" + 
							"				             ORDER BY TB1.ERROR_LEVEL DESC ";
					
				}else {
					schemeErrorSql ="SELECT TB1.TEST_ITEM_TYPE,\r\n" + 
							"                   TB1.ERROR_LEVEL,\r\n" + 
							"                   MAX(TB1.ERROR_QTY) ERROR_QTY\r\n" + 
							"              FROM (SELECT TA1.TEST_ITEM_TYPE,\r\n" + 
							"                           T2.ERROR_LEVEL,\r\n" + 
							"                           TA1.TEST_ITEM_SN,\r\n" + 
							"                           COUNT(TA1.ERROR_CODES) ERROR_QTY\r\n" + 
							"                      FROM (SELECT  T.TEST_ITEM_TYPE,\r\n" + 
							"                                            T.TEST_ITEM_SN,\r\n" + 
							"                                            REGEXP_SUBSTR(T.ERROR_CODE,\r\n" + 
							"                                                          '[^,]+',\r\n" + 
							"                                                          1,\r\n" + 
							"                                                          LEVEL) ERROR_CODES,\r\n" + 
							"                                            T.TEST_QTY,\r\n" + 
							"                                            T.ITEM_SN,\r\n" + 
							"                                            T.DATA_AUTH,LEVEL\r\n" + 
							"                              FROM (SELECT TEST_ITEM_TYPE,TEST_ITEM_SN,ERROR_CODE,TEST_QTY,ITEM_SN,DATA_AUTH FROM T_QM_INSPECT_ITEM_INFO WHERE DOC_ID = ?  AND DATA_AUTH = ? AND ITEM_SN IS NOT NULL ) T\r\n" + 
							"                            CONNECT BY LEVEL <=\r\n" + 
							"                                       LENGTH(T.ERROR_CODE) -\r\n" + 
							"                                       LENGTH(REPLACE(T.ERROR_CODE, ',', '')) + 1) TA1\r\n" + 
							"                      LEFT JOIN T_CO_ERROR_CODE T2\r\n" + 
							"                        ON T2.ERROR_CODE = TA1.ERROR_CODES AND T2.DATA_AUTH = TA1.DATA_AUTH \r\n" + 
							"                     GROUP BY T2.ERROR_LEVEL,\r\n" + 
							"                              TA1.TEST_ITEM_TYPE,\r\n" + 
							"                              TA1.TEST_ITEM_SN\r\n" + 
							"                     ORDER BY ERROR_LEVEL DESC) TB1 WHERE TB1.TEST_ITEM_TYPE IS NOT NULL \r\n" + 
							"             GROUP BY TB1.ERROR_LEVEL, TB1.TEST_ITEM_TYPE\r\n" + 
							"             ORDER BY TB1.ERROR_LEVEL DESC ";
				}
				List<Map<String, Object>> errorList = ServiceFacade.getDaoSupport().queryForMapList(schemeErrorSql, new Object[] {docId,dataAuth });
				
				errorList = MapKeyToUpperCase.upperCaseMapList(errorList);
				 String updateErrorSql=" UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + 
								"    SET ERROR_QTY = 0 \r\n" + 
								"  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n" + 
								"                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n" + 
								"                      WHERE TA1.DOC_ID = ?\r\n" + 
								"                        AND TA1.DATA_AUTH = ?)\r\n" + 
								"    AND T.DATA_AUTH = ? AND T.ERROR_LEVEL IS NOT NULL";
				 ServiceFacade.getDaoSupport().executeSQL(updateErrorSql,new Object[] {docId,dataAuth,dataAuth });
				if (errorList!=null && errorList.size() > 0) {
		           
					for (int i = 0; i < errorList.size(); i++) {//更新检验单抽样方案项目类型信息子表 不良数
						String testItemType = StrKit.toString(errorList.get(i).get("TEST_ITEM_TYPE"));
						String errorLevel = StrKit.toString(errorList.get(i).get("ERROR_LEVEL"));
						BigDecimal errorQty = new BigDecimal((errorList.get(i).get("ERROR_QTY")).toString());
						updateErrorSql=" UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + 
								"    SET ERROR_QTY = ?\r\n" + 
								"  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n" + 
								"                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n" + 
								"                      WHERE TA1.DOC_ID = ?\r\n" + 
								"                        AND TA1.TEST_ITEM_TYPE = ?\r\n" + 
								"                        AND TA1.DATA_AUTH = ?)\r\n" + 
								"    AND T.ERROR_LEVEL = ?\r\n" + 
								"    AND T.DATA_AUTH = ? ";
						 ServiceFacade.getDaoSupport().executeSQL(updateErrorSql,new Object[] {errorQty,docId,testItemType,dataAuth,errorLevel,dataAuth });
					}
				}
				String schemeErrorSqlMIL="";
				if (dbtype.equals("pg")) {
				//MIL-STD-1916  C=0抽样标准 获取不良数量
					schemeErrorSqlMIL ="SELECT TC1.TEST_ITEM_TYPE, \r\n" + 
							"					                           SUM(TC1.ERROR_QTY) ERROR_QTY FROM\r\n" + 
							"					                           (SELECT TB1.TEST_ITEM_TYPE, \r\n" + 
							"					                           TB1.ERROR_LEVEL, \r\n" + 
							"					                           MAX(TB1.ERROR_QTY) ERROR_QTY \r\n" + 
							"					                      FROM (SELECT TA1.TEST_ITEM_TYPE, \r\n" + 
							"					                                   T2.ERROR_LEVEL, \r\n" + 
							"					                                   TA1.TEST_ITEM_SN, \r\n" + 
							"					                                   COUNT(TA1.ERROR_CODES) ERROR_QTY \r\n" + 
							"					                              FROM (SELECT DISTINCT T.TEST_ITEM_TYPE,\r\n" + 
							"				                                            T.TEST_ITEM_SN,\r\n" + 
							"				                                            regexp_split_to_table(T.ERROR_CODE,\r\n" + 
							"				                                                         ',') ERROR_CODES,\r\n" + 
							"				                                            T.TEST_QTY,\r\n" + 
							"				                                            T.ITEM_SN,\r\n" + 
							"				                                            T.DATA_AUTH\r\n" + 
							"				                              FROM (SELECT TEST_ITEM_TYPE,TEST_ITEM_SN,ERROR_CODE,TEST_QTY,ITEM_SN,DATA_AUTH FROM T_QM_INSPECT_ITEM_INFO WHERE DOC_ID = ? AND DATA_AUTH = ?  AND ITEM_SN IS NOT NULL ) T) TA1\r\n" + 
							"					                              LEFT JOIN T_CO_ERROR_CODE T2 \r\n" + 
							"					                                ON T2.ERROR_CODE = TA1.ERROR_CODES AND T2.DATA_AUTH = TA1.DATA_AUTH  \r\n" + 
							"					                             GROUP BY T2.ERROR_LEVEL, \r\n" + 
							"					                                      TA1.TEST_ITEM_TYPE, \r\n" + 
							"					                                      TA1.TEST_ITEM_SN \r\n" + 
							"					                             ORDER BY ERROR_LEVEL DESC) TB1 WHERE TB1.TEST_ITEM_TYPE IS NOT NULL AND TB1.ERROR_LEVEL IS NOT NULL  \r\n" + 
							"					                     GROUP BY TB1.ERROR_LEVEL, TB1.TEST_ITEM_TYPE \r\n" + 
							"					                     ORDER BY TB1.ERROR_LEVEL DESC ) TC1\r\n" + 
							"					                     GROUP BY TC1.TEST_ITEM_TYPE ";
				}else {
					schemeErrorSqlMIL ="SELECT TC1.TEST_ITEM_TYPE, \r\n" + 
							"                           SUM(TC1.ERROR_QTY) ERROR_QTY FROM\r\n" + 
							"                           (SELECT TB1.TEST_ITEM_TYPE, \r\n" + 
							"                           TB1.ERROR_LEVEL, \r\n" + 
							"                           MAX(TB1.ERROR_QTY) ERROR_QTY \r\n" + 
							"                      FROM (SELECT TA1.TEST_ITEM_TYPE, \r\n" + 
							"                                   T2.ERROR_LEVEL, \r\n" + 
							"                                   TA1.TEST_ITEM_SN, \r\n" + 
							"                                   COUNT(TA1.ERROR_CODES) ERROR_QTY \r\n" + 
							"                              FROM (SELECT DISTINCT T.TEST_ITEM_TYPE, \r\n" + 
							"                                                    T.TEST_ITEM_SN, \r\n" + 
							"                                                    REGEXP_SUBSTR(T.ERROR_CODE, \r\n" + 
							"                                                                  '[^,]+', \r\n" + 
							"                                                                  1, \r\n" + 
							"                                                                  LEVEL) ERROR_CODES, \r\n" + 
							"                                                    T.TEST_QTY, \r\n" + 
							"                                                    T.ITEM_SN, \r\n" + 
							"                                                    T.DATA_AUTH,LEVEL \r\n" + 
							"                                      FROM (SELECT TEST_ITEM_TYPE,TEST_ITEM_SN,ERROR_CODE,TEST_QTY,ITEM_SN,DATA_AUTH FROM T_QM_INSPECT_ITEM_INFO WHERE DOC_ID = ?  AND DATA_AUTH = ? AND ITEM_SN IS NOT NULL ) T \r\n" + 
							"                                    CONNECT BY LEVEL <= \r\n" + 
							"                                               LENGTH(T.ERROR_CODE) - \r\n" + 
							"                                               LENGTH(REPLACE(T.ERROR_CODE, ',', '')) + 1) TA1 \r\n" + 
							"                              LEFT JOIN T_CO_ERROR_CODE T2 \r\n" + 
							"                                ON T2.ERROR_CODE = TA1.ERROR_CODES AND T2.DATA_AUTH = TA1.DATA_AUTH  \r\n" + 
							"                             GROUP BY T2.ERROR_LEVEL, \r\n" + 
							"                                      TA1.TEST_ITEM_TYPE, \r\n" + 
							"                                      TA1.TEST_ITEM_SN \r\n" + 
							"                             ORDER BY ERROR_LEVEL DESC) TB1 WHERE TB1.TEST_ITEM_TYPE IS NOT NULL  \r\n" + 
							"                     GROUP BY TB1.ERROR_LEVEL, TB1.TEST_ITEM_TYPE \r\n" + 
							"                     ORDER BY TB1.ERROR_LEVEL DESC ) TC1\r\n" + 
							"                     GROUP BY TC1.TEST_ITEM_TYPE ";
				}
				List<Map<String, Object>> errorListMIL =  ServiceFacade.getDaoSupport().queryForMapList(schemeErrorSqlMIL, new Object[] {docId,dataAuth });
				errorListMIL = MapKeyToUpperCase.upperCaseMapList(errorListMIL);
	            if (dbtype.equals("pg")) {
	             updateErrorSql=" UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + 
							"    SET ERROR_QTY = 0 \r\n" + 
							"  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n" + 
							"                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n" + 
							"                      WHERE TA1.DOC_ID = ?\r\n" + 
							"                        AND TA1.DATA_AUTH = ? )\r\n" + 
							"    AND T.DATA_AUTH = ? AND T.ERROR_LEVEL =''";
	             ServiceFacade.getDaoSupport().executeSQL(updateErrorSql,new Object[] {docId,dataAuth,dataAuth });
	             }else{
	                updateErrorSql=" UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + 
							"    SET ERROR_QTY = 0 \r\n" + 
							"  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n" + 
							"                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n" + 
							"                      WHERE TA1.DOC_ID = ?\r\n" + 
							"                        AND TA1.DATA_AUTH = ? )\r\n" + 
							"    AND T.DATA_AUTH = ? AND T.ERROR_LEVEL IS NULL";
	                ServiceFacade.getDaoSupport().executeSQL(updateErrorSql,new Object[] {docId,dataAuth,dataAuth });
	             }
			if (errorListMIL!=null && errorListMIL.size() > 0) {
	            if (dbtype.equals("pg")) {
				for (int i = 0; i < errorListMIL.size(); i++) {//更新检验单抽样方案项目类型信息子表 不良数
					String testItemType = StrKit.toString(errorListMIL.get(i).get("TEST_ITEM_TYPE"));
					BigDecimal errorQty = new BigDecimal(errorListMIL.get(i).get("ERROR_QTY").toString());
					updateErrorSql=" UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + 
							"    SET ERROR_QTY = ?\r\n" + 
							"  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n" + 
							"                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n" + 
							"                      WHERE TA1.DOC_ID = ?\r\n" + 
							"                        AND TA1.TEST_ITEM_TYPE = ?\r\n" + 
							"                        AND TA1.DATA_AUTH = ?)\r\n" + 
							"    AND T.DATA_AUTH = ? AND T.ERROR_LEVEL =''";
					ServiceFacade.getDaoSupport().executeSQL(updateErrorSql,new Object[] {errorQty,docId,testItemType,dataAuth,dataAuth });
				}
				}else {
					
				for (int i = 0; i < errorListMIL.size(); i++) {//更新检验单抽样方案项目类型信息子表 不良数
					String testItemType = StrKit.toString(errorListMIL.get(i).get("TEST_ITEM_TYPE"));
					BigDecimal errorQty = new BigDecimal(errorListMIL.get(i).get("ERROR_QTY").toString());
					updateErrorSql=" UPDATE T_QM_INSPECT_SCHEME_INFO_SUB T\r\n" + 
							"    SET ERROR_QTY = ?\r\n" + 
							"  WHERE T.MAIN_ID IN (SELECT TA1.ID\r\n" + 
							"                       FROM T_QM_INSPECT_SCHEME_INFO TA1\r\n" + 
							"                      WHERE TA1.DOC_ID = ?\r\n" + 
							"                        AND TA1.TEST_ITEM_TYPE = ?\r\n" + 
							"                        AND TA1.DATA_AUTH = ?)\r\n" + 
							"    AND T.DATA_AUTH = ? AND T.ERROR_LEVEL IS NULL";
					ServiceFacade.getDaoSupport().executeSQL(updateErrorSql,new Object[] {errorQty,docId,testItemType,dataAuth,dataAuth });
				}
				}
			}
			//已抽数
			String testQtySql = "SELECT TA1.TEST_ITEM_TYPE, SUM(TA1.TEST_QTY) TEST_QTY\r\n" + 
					"  FROM (SELECT T.TEST_ITEM_TYPE, MIN(COALESCE(T.TEST_QTY, 0)) TEST_QTY\r\n" + 
					"          FROM T_QM_INSPECT_ITEM_INFO T\r\n" + 
					"         WHERE T.DOC_ID = ? AND T.DATA_AUTH = ? \r\n" + 
					"           AND T.ITEM_SN IS NOT NULL\r\n" + 
					"         GROUP BY T.TEST_ITEM_TYPE, T.ITEM_SN) TA1 WHERE TA1.TEST_ITEM_TYPE IS NOT NULL \r\n" + 
					" GROUP BY TA1.TEST_ITEM_TYPE";
			List<Map<String, Object>> testList = ServiceFacade.getDaoSupport().queryForMapList(testQtySql, new Object[] {docId,dataAuth });
			
			testList = MapKeyToUpperCase.upperCaseMapList(testList);
	        String updateStatus = "UPDATE T_QM_INSPECT_SCHEME_INFO T\r\n" + 
					"     SET TEST_RESULT = '' \r\n" + 
					"   WHERE T.DOC_ID = ?\r\n" + 
					"     AND T.DATA_AUTH = ?";
	        ServiceFacade.getDaoSupport().executeSQL(updateStatus, new Object[] {docId,dataAuth });
	          
			if (testList!=null ) {
				for (int i = 0; i < testList.size(); i++) {
					
					String testQty = StrKit.toString(testList.get(i).get("TEST_QTY"));
					String testItemType = StrKit.toString(testList.get(i).get("TEST_ITEM_TYPE"));
					String updateTestQty = "UPDATE T_QM_INSPECT_SCHEME_INFO T\r\n" + 
							"     SET REAL_QTY = ?,TEST_RESULT = '' \r\n" + 
							"   WHERE T.DOC_ID = ?\r\n" + 
							"     AND T.TEST_ITEM_TYPE = ?\r\n" + 
							"     AND T.DATA_AUTH = ?";
					ServiceFacade.getDaoSupport().executeSQL(updateTestQty, new Object[] {Integer.valueOf(testQty),docId,testItemType,dataAuth });
					
					updateTestQty = "UPDATE T_QM_INSPECT_SCHEME_INFO T\r\n" + 
							"     SET TEST_RESULT = '1'\r\n" + 
							"   WHERE T.DOC_ID = ?\r\n" + 
							"     AND T.TEST_ITEM_TYPE = ?\r\n" + 
							"     AND T.DATA_AUTH = ? AND T.PLAN_QTY <= T.REAL_QTY";
					ServiceFacade.getDaoSupport().executeSQL(updateTestQty, new Object[] {docId,testItemType,dataAuth });
					
					updateTestQty = "UPDATE T_QM_INSPECT_SCHEME_INFO T\r\n" + 
							"     SET TEST_RESULT = '2'\r\n" + 
							"   WHERE T.DOC_ID = ?\r\n" + 
							"     AND T.TEST_ITEM_TYPE = ?\r\n" + 
							"     AND T.DATA_AUTH = ?\r\n" + 
							"     AND EXISTS(SELECT * FROM T_QM_INSPECT_SCHEME_INFO_SUB TA1 WHERE TA1.MAIN_ID = T.ID AND TA1.ERROR_QTY >= TA1.RE_VALUE AND TA1.ERROR_QTY >= TA1.AC_VALUE)";
					ServiceFacade.getDaoSupport().executeSQL(updateTestQty, new Object[] {docId,testItemType,dataAuth });
					
				}
			}
	      //更新检验单数据
			//更新实抽数 不良数
			String updateQtySql = "UPDATE T_QM_INSPECT_INFO T1\r\n" + 
					"         SET REAL_QTY = (SELECT SUM(COALESCE(T.TEST_QTY, 0)) TEST_QTY FROM T_QM_INSPECT_PARENT_INFO T\r\n" + 
					"         WHERE T.DOC_ID=? AND T.DATA_AUTH=?),\r\n" + 
					"             ERROR_QTY = (SELECT SUM(COALESCE(T.ERROR_QTY, 0)) ERROR_QTY FROM T_QM_INSPECT_PARENT_INFO T\r\n" + 
					"         WHERE T.DOC_ID=? AND T.DATA_AUTH=?),\r\n" + 
					"             EDIT_TIME = ?,\r\n" + 
					"             EDIT_USER = ?\r\n" + 
					"         WHERE T1.DOC_NO=? AND T1.DATA_AUTH=?";
			ServiceFacade.getDaoSupport().executeSQL(updateQtySql, new Object[] {docId,dataAuth,docId,dataAuth,DateKit.currentTime(),userId,docNo,dataAuth });
			
			//是否存在未检验完成数据
			int count = 0;
			String checkFinishSql = "SELECT COUNT(1) FROM T_QM_INSPECT_SCHEME_INFO T1 \r\n" + 
					" WHERE (T1.TEST_RESULT IS NULL OR T1.TEST_RESULT='' ) AND T1.DOC_ID = ? AND T1.DATA_AUTH = ?";
		    count = ServiceFacade.getDaoSupport().queryForInt(checkFinishSql, new Object[] {docId,dataAuth });
		    String updateStartTimeSql="";
		    if (dbtype.equals("pg")) {
		    	 updateStartTimeSql = "UPDATE T_QM_INSPECT_INFO T1\r\n" + 
						"   SET TEST_START_TIME = now() \r\n" + 
						" WHERE T1.DOC_NO = ?\r\n" + 
						"   AND T1.DATA_AUTH = ? AND T1.TEST_START_TIME IS NULL";
		    }else {
		    	 updateStartTimeSql = "UPDATE T_QM_INSPECT_INFO T1\r\n" + 
						"   SET TEST_START_TIME = SYSDATE \r\n" + 
						" WHERE T1.DOC_NO = ?\r\n" + 
						"   AND T1.DATA_AUTH = ? AND T1.TEST_START_TIME IS NULL";
		    }
		    
		    ServiceFacade.getDaoSupport().executeSQL(updateStartTimeSql, new Object[] {docNo,dataAuth });
			if (count == 0) {
				//是否存在NG数据
				String checkNgSql ="SELECT COUNT(1) FROM T_QM_INSPECT_SCHEME_INFO T1\r\n" + 
						"WHERE T1.TEST_RESULT ='2' AND T1.DOC_ID = ? AND T1.DATA_AUTH = ?";
		        count = ServiceFacade.getDaoSupport().queryForInt(checkNgSql, new Object[] {docId,dataAuth });
		        if (count > 0) {//存在NG数据
					String updateNgSql = "UPDATE T_QM_INSPECT_INFO T1\r\n" + 
							"   SET STATUS = '4', TEST_RESULT = '2',TEST_END_TIME = ?\r\n" + 
							" WHERE T1.DOC_NO = ?\r\n" + 
							"   AND T1.DATA_AUTH = ?";
					 ServiceFacade.getDaoSupport().executeSQL(updateNgSql, new Object[] {DateKit.currentTime(),docNo,dataAuth });
				}else {//不存在NG数据
					String updateNgSql = "UPDATE T_QM_INSPECT_INFO T1\r\n" + 
							"   SET STATUS = '4', TEST_RESULT = '1',TEST_END_TIME = ?\r\n" + 
							" WHERE T1.DOC_NO = ?\r\n" + 
							"   AND T1.DATA_AUTH = ?";
					 ServiceFacade.getDaoSupport().executeSQL(updateNgSql, new Object[] {DateKit.currentTime(),docNo,dataAuth });
				}
			}else {
				String updateNgSql = "UPDATE T_QM_INSPECT_INFO T1\r\n" + 
						"   SET STATUS = '3', TEST_RESULT = ''\r\n" + 
						"   WHERE T1.DOC_NO = ?\r\n" + 
						"   AND T1.DATA_AUTH = ?";
				ServiceFacade.getDaoSupport().executeSQL(updateNgSql, new Object[] {docNo,dataAuth });
				
			}
			} catch (Exception e) {
//				// TODO: handle exception
//				e.printStackTrace();
			}
		}

	

	/**
	  * 查询库位是否存在
	 * @param storageCode
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> checkArea(String storageCode, String dataAuth) {
		List<Map<String, Object>> list = null;
		StringBuffer sql = new StringBuffer();
		sql.append("SELECT T.ID ");
		sql.append(" FROM T_WMS_AREA T ");
		sql.append(" WHERE T.AREA_SN= ? ");
		sql.append(" AND T.DATA_AUTH=? ");
		try {
			list = daoSupport.queryForMapList(sql.toString(), new Object[] { storageCode, dataAuth });
		} catch (Exception e) {
			list = new ArrayList<Map<String, Object>>();
//			e.printStackTrace();
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * @Description:获取当前组织机构的车间
	 * @param dataAuth 组织机构
	 * @return
	 * @ChangeLog: 2021-9-22 cly 创建方法 selectAllWorkShop
	 */
	public List<Map<String, Object>> selectAllWorkShop(String dataAuth) {
		String sqlForWorkShop = "SELECT AREA_SN ID,AREA_NAME FROM T_CO_AREA WHERE DATA_AUTH=? AND AREA_TYPE='0'";
		List<Map<String, Object>> listWorkShop = daoSupport.queryForMapList(sqlForWorkShop, new Object[] { dataAuth });
		listWorkShop=daoSupport.convertMapKey(listWorkShop, MapKeyCaseType.UPPER);
		return listWorkShop;
	}
	
	/**
	 * @Description:获取检测阶别
	 * @return
	 * @ChangeLog: 2021-9-22 cly 创建方法 selectAllTestStep
	 */
	public  List<Map<String, Object>> selectAllTestStep() {
		String sqlForTestStep = "SELECT DICT_VAL_ID,VALUE,CODE FROM SY_DICT_VAL WHERE DICT_CODE='TEST_STEP'";
		List<Map<String, Object>> listTestStep = daoSupport.queryForMapList(sqlForTestStep, new Object[] {});
		listTestStep=daoSupport.convertMapKey(listTestStep, MapKeyCaseType.UPPER);
		return listTestStep;
	}
	
	/**
	 * @Description:获取当前组织机构的仓库
	 * @return
	 * @ChangeLog: 2021-9-22 cly 创建方法 selectAllWms
	 */
	public List<Map<String, Object>> selectAllWms(String dataAuth) {
		String sqlForWms = "SELECT AREA_SN ID,AREA_NAME FROM T_WMS_AREA WHERE AREA_TYPE='1' AND DATA_AUTH=?";
		List<Map<String, Object>> listWms = daoSupport.queryForMapList(sqlForWms, new Object[] { dataAuth });
		listWms=daoSupport.convertMapKey(listWms, MapKeyCaseType.UPPER);
		return listWms;
	}
	
	/**
	 * @Description:获取所选中车间的的线体
	 * @return
	 * @ChangeLog: 2021-9-22 cly 创建方法 selectLineByWorkGroupId
	 */
	public List<Map<String, Object>> selectLineByWorkGroupId(String dataAuth, String selectedId) {
		String sqlForLine = "SELECT AREA_SN ID, AREA_NAME\r\n" + "  FROM T_CO_AREA\r\n" + " WHERE PARENT_SN =\r\n"
				+ "       (SELECT AREA_SN\r\n" + "          FROM T_CO_AREA\r\n" + "         WHERE DATA_AUTH = ?\r\n"
				+ "           AND AREA_TYPE = '0'\r\n" + "           AND AREA_SN = ?)\r\n" + " AND DATA_AUTH = ?\r\n"
				+ "   AND AREA_TYPE = '1'";
		List<Map<String, Object>> listLine = daoSupport.queryForMapList(sqlForLine, new Object[] { dataAuth, selectedId, dataAuth });
		listLine=daoSupport.convertMapKey(listLine, MapKeyCaseType.UPPER);
		return listLine;
	}
	
	/**
	 * @Description:获取首页KPI 权限及数据
	 * @param loginName 用户
	 * @param dataAuth  组织机构
	 * @return
	 * @ChangeLog: 2021-3-2 caojf 创建方法 SaveReceiveTime
	 */
	public List<Map<String, Object>> getKpiList(String dataAuth, String loginName) {
		// TODO Auto-generated method stub
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT TA.*, TB.TAS_DATA_CONTENT");
		sql.append("  FROM (SELECT DISTINCT T3.TAM_MENU_ID MENU_CODE,");
		sql.append("                        T3.TAM_MOUDLE_NAME MENU_NAME,");
		sql.append("                        T4.TAS_FUN_NAME,");
		sql.append("                        NVL(T4.TAS_PIC_PATH, T3.TAM_PIC_NAME) TAM_PHOTO_PATH,");
		sql.append("                        T4.TAS_SEQ TAM_MENU_SORT,");
		sql.append("                        '1' ALLOW_ACCESS,");
		sql.append("                        T4.ID FUNC_ID");
		sql.append("          FROM SY_USER T1");
		sql.append("          JOIN T_APP_USER T2");
		sql.append("            ON T1.ID = T2.TAU_USER_ID");
		sql.append("          JOIN T_APP_MOUDLE T3");
		sql.append("            ON T2.TAU_MOUDLE_ID = T3.ID");
		sql.append("          JOIN T_APP_SHOWMANAGE T4");
		sql.append("            ON T4.TAS_MENU_ID = T3.TAM_MENU_ID");
		sql.append("           AND T4.ID = T2.TAU_FUN_ID");
		sql.append("         WHERE T1.LOGIN_NAME = ?");
		sql.append("           AND T4.TAS_MENU_ID = '1'");
		sql.append("         ORDER BY TAM_MENU_SORT) TA");
		sql.append("  LEFT JOIN T_APP_SHOWMANAGE TB");
		sql.append("    ON TA.FUNC_ID = TB.ID");
		sql.append(" WHERE ROWNUM <= 4");

		List<Map<String, Object>> listKpi = daoSupport.queryForMapList(sql.toString(), new Object[] { loginName });
		if (listKpi == null || listKpi.size() == 0) {
			sql = new StringBuilder();
			sql.append("SELECT TA.*, TB.TAS_DATA_CONTENT");
			sql.append("  FROM (SELECT DISTINCT T5.TAM_MENU_ID MENU_CODE,");
			sql.append("                        T5.TAM_MOUDLE_NAME MENU_NAME,");
			sql.append("                        T6.TAS_FUN_NAME,");
			sql.append("                        NVL(T6.TAS_PIC_PATH, T5.TAM_PIC_NAME) TAM_PHOTO_PATH,");
			sql.append("                        T6.TAS_SEQ TAM_MENU_SORT,");
			sql.append("                        '1' ALLOW_ACCESS,");
			sql.append("                        T6.ID FUNC_ID");
			sql.append("          FROM SY_USER T1");
			sql.append("          JOIN SY_USER_ROLE T2");
			sql.append("            ON T1.ID = T2.USER_ID");
			sql.append("          JOIN SY_ROLE T3");
			sql.append("            ON T2.ROLE_ID = T3.ID");
			sql.append("          JOIN T_APP_ROLE T4");
			sql.append("            ON T4.TAR_ROLE_ID = T3.ID");
			sql.append("          JOIN T_APP_MOUDLE T5");
			sql.append("            ON T4.TAR_MOUDLE_ID = T5.ID");
			sql.append("          JOIN T_APP_SHOWMANAGE T6");
			sql.append("            ON T6.TAS_MENU_ID = T5.TAM_MENU_ID");
			sql.append("         WHERE T1.LOGIN_NAME = ? ");
			sql.append("           AND T3.DATA_AUTH = ? ");
			sql.append("           AND T6.TAS_MENU_ID = '1'");
			sql.append("         ORDER BY TAM_MENU_SORT) TA");
			sql.append("  LEFT JOIN T_APP_SHOWMANAGE TB");
			sql.append("    ON TA.FUNC_ID = TB.ID");
			sql.append(" WHERE ROWNUM <= 4"); 
			listKpi = daoSupport.queryForMapList(sql.toString(), new Object[] { loginName, dataAuth });
		}
		listKpi=daoSupport.convertMapKey(listKpi, MapKeyCaseType.UPPER);
		return listKpi;
	}
	
	/**
	 * @Description:获取可执行的sql语句
	 * @return
	 * @ChangeLog: 2022-05-13 caojf
	 */
	public String getExecSql(String tasDataContent,String dataAuth,String loginName,String areaSn,String workShopSn,
			String testStep,String whCode) {//,String extField1,String extField2,String extField3) {
		String sqllanguage = daoSupport.getDbType().getName();
		String sql =JsonKit.jsonToMap(tasDataContent, String.class, String.class).get(sqllanguage).toString();
		if (sql == null || sql.equals("")) {
			sql = JsonKit.jsonToMap(tasDataContent, String.class, String.class).get("commql").toString();
		}
		if (sql.contains("{M_DATA_AUTH}")) {
			if (dataAuth == null || "".equals(dataAuth)) {
				sql = sql.replaceAll("\\{M_DATA_AUTH\\}", "''");

			} else {
				sql = sql.replaceAll("\\{M_DATA_AUTH\\}", "'" + dataAuth+ "'"); // 组织机构
			}
		}
		if (sql.contains("{M_DEPT_ID}")) {
			if (dataAuth == null || "".equals(dataAuth)) {
				sql = sql.replaceAll("\\{M_DEPT_ID\\}", "''");

			} else {
				sql = sql.replaceAll("\\{M_DEPT_ID\\}", "'" + dataAuth + "'"); // 组织机构
			}
		}
		if (sql.contains("{M_EMP_NO}")) {
			if (loginName == null || "".equals(loginName)) {
				sql = sql.replaceAll("\\{M_EMP_NO\\}", "''");
			} else {
				sql = sql.replaceAll("\\{M_EMP_NO\\}", "'" + loginName + "'"); // 登录名、员工编码
			}
		}
		if (sql.contains("{M_AREA_SN}")) {
			if (areaSn == null || "".equals(areaSn)) {
				sql = sql.replaceAll("\\{M_AREA_SN\\}", "''");
			} else {
				sql = sql.replaceAll("\\{M_AREA_SN\\}", "'" +areaSn + "'"); // 区域代码
			}
		}
		if (sql.contains("{M_WORKSHOP_SN}")) {
			if (workShopSn == null || "".equals(workShopSn)) {
				sql = sql.replaceAll("\\{M_WORKSHOP_SN\\}", "''");
			} else {
				sql = sql.replaceAll("\\{M_WORKSHOP_SN\\}", "'" + workShopSn + "'"); // 车间代码
			}
		}
		if (sql.contains("{M_TEST_STEP}")) {

			if (testStep == null || "".equals(testStep)) {

				sql = sql.replaceAll("\\{M_TEST_STEP\\}", "''");
			} else {
				sql = sql.replaceAll("\\{M_TEST_STEP\\}", "'" + testStep + "'"); // 检测阶别
			}
		}
		if (sql.contains("{M_WH_CODE}")) {
			if (whCode == null || "".equals(whCode)) {
				sql = sql.replaceAll("\\{M_WH_CODE\\}", "''");
			} else {
				sql = sql.replaceAll("\\{M_WH_CODE\\}", "'" + whCode + "'"); // 仓库编码
			}
		}
//		if (sql.contains("{M_EXT_FIELD1}")) {
//			if (extField1 == null || "".equals(extField1)) {
//				sql = sql.replaceAll("\\{M_EXT_FIELD1\\}", "''");
//			} else {
//				sql = sql.replaceAll("\\{M_EXT_FIELD1\\}", "'" + extField1 + "'"); // 扩展字段一
//			}
//		}
//		if (sql.contains("{M_EXT_FIELD2}")) {
//			if (extField2 == null || "".equals(extField2)) {
//				sql = sql.replaceAll("\\{M_EXT_FIELD2\\}", "''");
//			} else {
//				sql = sql.replaceAll("\\{M_EXT_FIELD2\\}", "'" + extField2 + "'"); // 扩展字段二
//			}
//		}
//		if (sql.contains("{M_EXT_FIELD3}")) {
//			if (extField3 == null || "".equals(extField3)) {
//				sql = sql.replaceAll("\\{M_EXT_FIELD3\\}", "''");
//			} else {
//				sql = sql.replaceAll("\\{M_EXT_FIELD3\\}", "'" + extField3 + "'"); // 扩展字段三
//			}
//		}
		return sql;
	}
	
	/**
	 * @Description:移动工厂数据源数据读取
	 * @param sql 查询语句
	 * @return
	 * @ChangeLog: 2021-3-17 zwm 创建方法
	 */
	public  List<Map<String, Object>> MovingSqlMessage(String sql) {
		List<Map<String, Object>> listMaps = new ArrayList<Map<String, Object>>();
//		Map map = new HashMap();
//		listMaps = daoSupport.queryForMapList(sql, null, map, null, null);
		listMaps= daoSupport.queryForMapList(sql, new Object[] {});
		listMaps=daoSupport.convertMapKey(listMaps, MapKeyCaseType.UPPER);
		return listMaps;
	}
	
	/**
	 * @Description: 查询工厂菜单数据
	 * @Param:
	 * @Return: list
	 * @Author:zwm
	 * @ChangeLog: 2021-2-25 zwm 创建方法
	 */
	public List<Map<String, Object>> selectHomeIcon(String dataAuth, String loginName) {
		// 用户功能表有配置优先取用户配置表
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT DISTINCT T3.TAM_MENU_ID MENU_CODE,");
		sql.append("                T3.TAM_MOUDLE_NAME MENU_NAME,");
		sql.append("                T3.TAM_PIC_NAME TAM_PHOTO_PATH,");
		sql.append("                T3.TAM_SEQ TAM_MENU_SORT,");
		sql.append("                T3.ID MENU_ID,");
		sql.append("                '1' ALLOW_ACCESS");
		sql.append("  FROM SY_USER T1");
		sql.append("  JOIN T_APP_USER T2");
		sql.append("    ON T1.ID = T2.TAU_USER_ID");
		sql.append("  JOIN T_APP_MOUDLE T3");
		sql.append("    ON T2.TAU_MOUDLE_ID = T3.ID");
		sql.append(" WHERE T1.LOGIN_NAME = ? ");
		sql.append("   AND T3.TAM_MENU_ID <> '1'");
		sql.append(" ORDER BY TAM_MENU_SORT");

		List<Map<String, Object>> listMap = daoSupport.queryForMapList(sql.toString(), new Object[] { loginName });
		if (listMap == null || listMap.size() == 0) {
			sql = new StringBuilder();
			sql.append("SELECT DISTINCT T5.TAM_MENU_ID MENU_CODE,");
			sql.append("                T5.TAM_MOUDLE_NAME MENU_NAME,");
			sql.append("                T5.TAM_PIC_NAME TAM_PHOTO_PATH,");
			sql.append("                T5.TAM_SEQ TAM_MENU_SORT,");
			sql.append("                T5.ID MENU_ID,");
			sql.append("                '1' ALLOW_ACCESS");
			sql.append("  FROM SY_USER T1");
			sql.append("  JOIN SY_USER_ROLE T2");
			sql.append("    ON T1.ID = T2.USER_ID");
			sql.append("  JOIN SY_ROLE T3");
			sql.append("    ON T2.ROLE_ID = T3.ID");
			sql.append("  JOIN T_APP_ROLE T4");
			sql.append("    ON T4.TAR_ROLE_ID = T3.ID");
			sql.append("  JOIN T_APP_MOUDLE T5");
			sql.append("    ON T4.TAR_MOUDLE_ID = T5.ID");
			sql.append("  JOIN T_APP_SHOWMANAGE T6");
			sql.append("    ON T6.TAS_MENU_ID = T5.TAM_MENU_ID");
			sql.append(" WHERE T1.LOGIN_NAME = ? ");
			sql.append("   AND T3.DATA_AUTH = ? ");
			sql.append("   AND T6.TAS_MENU_ID <> '1'");
			sql.append(" ORDER BY TAM_MENU_SORT");

			listMap = daoSupport.queryForMapList(sql.toString(), new Object[] { loginName, dataAuth });
		}
		listMap=daoSupport.convertMapKey(listMap, MapKeyCaseType.UPPER);
		return listMap;
	}
	
	/**
	 * @Description:当前菜单有权限的图表 前五个 app限制只能6个
	 * @return
	 * @ChangeLog: 2022-05-13 caojf
	 */
	public List<Map<String, Object>> getUserChartFunc(String loginName,String menuId,String dataAuth) {
		StringBuilder sql = new StringBuilder(); 
		sql.append("WITH TA AS");
		sql.append(" (SELECT DISTINCT T3.TAM_MENU_ID MENU_CODE,");
		sql.append("                  T3.TAM_MOUDLE_NAME MENU_NAME,");
		sql.append("                  NVL(T4.TAS_PIC_PATH, T3.TAM_PIC_NAME) TAM_PHOTO_PATH,");
		sql.append("                  T4.TAS_SEQ TAM_MENU_SORT,");
		sql.append("                  T4.TAS_FUN_NAME,");
		sql.append("                  T3.ID MENU_ID,");
		sql.append("                  T4.TAS_SHOW_TYPE,");
		sql.append("                  '1' ALLOW_ACCESS,");
		sql.append("                  T4.ID FUNC_ID");
		sql.append("    FROM SY_USER T1");
		sql.append("    JOIN T_APP_USER T2");
		sql.append("      ON T1.ID = T2.TAU_USER_ID");
		sql.append("    JOIN T_APP_MOUDLE T3");
		sql.append("      ON T2.TAU_MOUDLE_ID = T3.ID");
		sql.append("    JOIN T_APP_SHOWMANAGE T4");
		sql.append("      ON T4.TAS_MENU_ID = T3.TAM_MENU_ID");
		sql.append("     AND T2.TAU_FUN_ID = T4.ID");
		sql.append("   WHERE T1.LOGIN_NAME = ?");
		sql.append("     AND T3.ID = ?");
		sql.append("   ORDER BY T4.TAS_SEQ)");
		sql.append("SELECT TA.*, TB.TAS_DATA_CONTENT");
		sql.append("  FROM TA");
		sql.append("  LEFT JOIN T_APP_SHOWMANAGE TB");
		sql.append("    ON TA.FUNC_ID = TB.ID");
		sql.append(" WHERE ROWNUM <= 6");


		List<Map<String, Object>> listMap = daoSupport.queryForMapList(sql.toString(),
				new Object[] { loginName, menuId });

		if (listMap == null || listMap.size() == 0) {
			sql = new StringBuilder();
			sql.append("WITH TA AS");
			sql.append(" (SELECT DISTINCT T5.TAM_MENU_ID MENU_CODE,");
			sql.append("                  T5.TAM_MOUDLE_NAME MENU_NAME,");
			sql.append("                  NVL(T6.TAS_PIC_PATH, T5.TAM_PIC_NAME) TAM_PHOTO_PATH,");
			sql.append("                  T6.TAS_SEQ TAM_MENU_SORT,");
			sql.append("                  T6.TAS_FUN_NAME,");
			sql.append("                  T6.ID FUNC_ID,");
			sql.append("                  T5.ID MENU_ID,");
			sql.append("                  T6.TAS_SHOW_TYPE,");
			sql.append("                  '1' ALLOW_ACCESS");
			sql.append("    FROM SY_USER T1");
			sql.append("    JOIN SY_USER_ROLE T2");
			sql.append("      ON T1.ID = T2.USER_ID");
			sql.append("    JOIN SY_ROLE T3");
			sql.append("      ON T2.ROLE_ID = T3.ID");
			sql.append("    JOIN T_APP_ROLE T4");
			sql.append("      ON T4.TAR_ROLE_ID = T3.ID");
			sql.append("    JOIN T_APP_MOUDLE T5");
			sql.append("      ON T4.TAR_MOUDLE_ID = T5.ID");
			sql.append("    JOIN T_APP_SHOWMANAGE T6");
			sql.append("      ON T6.TAS_MENU_ID = T5.TAM_MENU_ID");
			sql.append("     AND T4.TAS_FUN_ID = T6.ID");
			sql.append("   WHERE T1.LOGIN_NAME = ? ");
			sql.append("     AND T3.DATA_AUTH = ? ");
			sql.append("     AND T5.ID = ? ");
			sql.append("   ORDER BY T6.TAS_SEQ)");
			sql.append("SELECT TA.*, TB.TAS_DATA_CONTENT");
			sql.append("  FROM TA");
			sql.append("  LEFT JOIN T_APP_SHOWMANAGE TB");
			sql.append("    ON TA.FUNC_ID = TB.ID");
			sql.append(" WHERE ROWNUM <= 6");

			listMap = daoSupport.queryForMapList(sql.toString(),
					new Object[] {loginName, dataAuth, menuId });
		}
		listMap=daoSupport.convertMapKey(listMap, MapKeyCaseType.UPPER);
		return listMap;

	}

	public List<Map<String, Object>> getFiledsBySJdbc(String sql) {
		List<Map<String, Object>> filedList =daoSupport.queryForMapList(sql, new Object[] {});
		filedList=daoSupport.convertMapKey(filedList, MapKeyCaseType.UPPER);
		return filedList;
	}

	/**
	 * 线体看板--盘点单信息
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> inventoryInfo(String dataAuth,  String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		  String sql="";
		if ("oracle".equals(type) || "dm".equals(type)) {
				 sql = "SELECT T.DOC_NO,\r\n" + 
				 		"	T4.VALUE,\r\n" + 
				 		"	NVL( TO_CHAR( T.INV_DATE, 'yyyy-MM-dd' ), '暂无时间' ) INV_DATE,\r\n" + 
				 		"	T5.AREA_NAME,\r\n" + 
				 		"	T2.ITEM_CODE,\r\n" + 
				 		"	T2.ITEM_NAME,\r\n" + 
				 		"	T2.ITEM_SPEC, "
						+ " CASE"
						+ "           WHEN T1.STOCK_QTY IS NULL THEN" + "            0" + "           ELSE"
						+ "            T1.STOCK_QTY" + "       END STOCK_QTY," + "       CASE"
						+ "           WHEN T1.INV_QTY IS NULL THEN" + "            0" + "           ELSE"
						+ "            T1.INV_QTY" + "       END INV_QTY," + "       CASE"
						+ "           WHEN T1.PROFIT_QTY IS NULL THEN" + "            0" + "           ELSE"
						+ "            T1.PROFIT_QTY" + "       END PROFIT_QTY," + "       T.IS_URGENT,"
						+ "       ROUND((CASE" + "                 WHEN COUNT(T3.INV_STATUS) = '0' THEN"
						+ "                  0" + "                 ELSE" + "                  (COUNT(CASE"
						+ "                             WHEN T3.INV_STATUS = '2' OR T3.INV_STATUS = '3' THEN"
						+ "                              T3.INV_STATUS"
						+ "                         END) / COUNT(T3.INV_STATUS))" + "             END),"
						+ "             4) * 100 AS INV_PLAN" + "  FROM T_WMS_INVENTORY_DOC T"
						+ "  LEFT JOIN T_WMS_INVENTORY_ITEM T1" + "    ON T.ID = T1.DOC_ID"
						+ "   AND T.DATA_AUTH = T1.DATA_AUTH" + "  LEFT JOIN T_CO_ITEM T2"
						+ "    ON T1.ITEM_CODE_ID = T2.ID" + "   AND T1.DATA_AUTH = T2.DATA_AUTH"
						+ "  LEFT JOIN T_WMS_INVENTORY_DETAIL T3" + "    ON T1.ID = T3.ITEM_ID "
						+ "   AND T1.DATA_AUTH = T3.DATA_AUTH" + "  LEFT JOIN SY_DICT_VAL T4"
						+ "    ON T4.CODE = T.INV_DOC_STATUS" + "   AND T4.DICT_CODE = 'INV_DOC_STATUS'"
						+ "  LEFT JOIN T_WMS_AREA T5" + "    ON T5.ID = T1.WH_ID "
						+ "   AND T5.DATA_AUTH = T.DATA_AUTH" + " WHERE ((T.INV_DOC_STATUS = '1' AND"
						+ "       TO_CHAR(T.INV_DATE, 'yyyy-mm-dd') < TO_CHAR(SYSDATE + 1, 'yyyy-mm-dd')) OR"
						+ "       (T.INV_DOC_STATUS <> '1' AND (T.INV_DOC_STATUS = '2' OR T.INV_DOC_STATUS = '3')))"
						+ "   AND T.DATA_AUTH = ?" ;
						if (StrKit.isNotBlank(whCode)) {
							sql += "   AND T5.AREA_SN = ?";
						}
						sql += "   AND T5.AREA_NAME IS NOT NULL" + "   AND T2.ITEM_CODE IS NOT NULL"
						+ "   AND T2.ITEM_NAME IS NOT NULL" + "   AND T2.ITEM_SPEC IS NOT NULL" + " GROUP BY T.DOC_NO,"
						+ "          T.INV_DOC_STATUS," + "          T.INV_DATE," + "          T2.ITEM_CODE,"
						+ "          T2.ITEM_NAME," + "          T2.ITEM_SPEC," + "          T1.STOCK_QTY,"
						+ "          T1.INV_QTY," + "          T1.PROFIT_QTY," + "          T.IS_URGENT,"
						+ "          T4.VALUE," + "          T4.CODE," + "          T5.AREA_NAME" + "";
		  }else {
			  sql="SELECT T\r\n" + 
			  		"	.DOC_NO,\r\n" + 
			  		"	T4.\r\n" + 
			  		"VALUE\r\n" + 
			  		"	,\r\n" + 
			  		"	COALESCE ( TO_CHAR( T.INV_DATE, 'yyyy-MM-dd' ), '暂无时间' ) INV_DATE,\r\n" + 
			  		"	T5.AREA_NAME,\r\n" + 
			  		"	T1.ITEM_CODE,\r\n" + 
			  		"	T2.ITEM_NAME,\r\n" + 
			  		"	T2.ITEM_SPEC,\r\n" + 
			  		"CASE\r\n" + 
			  		"		\r\n" + 
			  		"		WHEN T1.STOCK_QTY IS NULL THEN\r\n" + 
			  		"		0 ELSE T1.STOCK_QTY \r\n" + 
			  		"	END STOCK_QTY,\r\n" + 
			  		"CASE\r\n" + 
			  		"	\r\n" + 
			  		"	WHEN T1.INV_QTY IS NULL THEN\r\n" + 
			  		"	0 ELSE T1.INV_QTY \r\n" + 
			  		"	END INV_QTY,\r\n" + 
			  		"CASE\r\n" + 
			  		"	\r\n" + 
			  		"	WHEN T1.PROFIT_QTY IS NULL THEN\r\n" + 
			  		"	0 ELSE T1.PROFIT_QTY \r\n" + 
			  		"	END PROFIT_QTY,\r\n" + 
			  		"	T.IS_URGENT,\r\n" + 
			  		"	ROUND(\r\n" + 
			  		"		(\r\n" + 
			  		"		CASE\r\n" + 
			  		"				\r\n" + 
			  		"				WHEN COUNT ( T3.INV_STATUS ) = '0' THEN\r\n" + 
			  		"				0 ELSE (\r\n" + 
			  		"				COUNT ( CASE WHEN T3.INV_STATUS = '2' OR T3.INV_STATUS = '3' THEN T3.INV_STATUS END ) / COUNT ( T3.INV_STATUS ) \r\n" + 
			  		"			) \r\n" + 
			  		"		END \r\n" + 
			  		"		),\r\n" + 
			  		"		4 \r\n" + 
			  		"	) * 100 AS INV_PLAN \r\n" + 
			  		"FROM\r\n" + 
			  		"	T_WMS_INVENTORY_DOC\r\n" + 
			  		"	T LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.DOC_NO = T1.DOC_NO \r\n" + 
			  		"	AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
			  		"	LEFT JOIN T_CO_ITEM T2 ON T1.ITEM_CODE = T2.ITEM_CODE \r\n" + 
			  		"	AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
			  		"	LEFT JOIN T_WMS_INVENTORY_DETAIL T3 ON T1.DOC_NO = T3.DOC_NO \r\n" + 
			  		"	AND T1.DATA_AUTH = T3.DATA_AUTH\r\n" + 
			  		"	LEFT JOIN SY_DICT_VAL T4 ON T4.CODE = T.INV_DOC_STATUS \r\n" + 
			  		"	AND T4.DICT_CODE = 'INV_DOC_STATUS'\r\n" + 
			  		"	LEFT JOIN T_WMS_AREA T5 ON T5.AREA_SN = T1.WH_CODE \r\n" + 
			  		"	AND T5.DATA_AUTH = T.DATA_AUTH \r\n" + 
			  		"WHERE\r\n" + 
			  		"	(\r\n" + 
			  		"		( T.INV_DOC_STATUS = '1' AND TO_CHAR( T.INV_DATE, 'yyyy-mm-dd' ) < TO_CHAR( now()+ INTERVAL '1day', 'yyyy-mm-dd' ) ) \r\n" + 
			  		"		OR ( T.INV_DOC_STATUS <> '1' AND ( T.INV_DOC_STATUS = '2' OR T.INV_DOC_STATUS = '3' ) ) \r\n" + 
			  		"	) \r\n" + 
			  		"	AND T.DATA_AUTH = ?\r\n" ;
					if (StrKit.isNotBlank(whCode)) {
						sql += "   AND T5.AREA_SN = ?";
					}
					sql +=
			  		"	AND T5.AREA_NAME IS NOT NULL \r\n" + 
			  		"	AND T1.ITEM_CODE IS NOT NULL \r\n" + 
			  		"	AND T2.ITEM_NAME IS NOT NULL \r\n" + 
			  		"	AND T2.ITEM_SPEC IS NOT NULL \r\n" + 
			  		"GROUP BY\r\n" + 
			  		"	T.DOC_NO,\r\n" + 
			  		"	T.INV_DOC_STATUS,\r\n" + 
			  		"	T.INV_DATE,\r\n" + 
			  		"	T1.ITEM_CODE,\r\n" + 
			  		"	T2.ITEM_NAME,\r\n" + 
			  		"	T2.ITEM_SPEC,\r\n" + 
			  		"	T1.STOCK_QTY,\r\n" + 
			  		"	T1.INV_QTY,\r\n" + 
			  		"	T1.PROFIT_QTY,\r\n" + 
			  		"	T.IS_URGENT,\r\n" + 
			  		"	T4.\r\n" + 
			  		"VALUE\r\n" + 
			  		"	,\r\n" + 
			  		"	T4.CODE,\r\n" + 
			  		"	T5.AREA_NAME";
		  }
		List<Map<String, Object>> list = null;
		if (StrKit.isNotBlank(whCode)) {
			list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth, whCode });
		}else {
			list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth });
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 线体看板--盘盈信息
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> inventoryProfitInfo(String dataAuth,  String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql="";
		if ("oracle".equals(type) || "dm".equals(type)) {
			 sql = "SELECT T5.AREA_NAME, T2.ITEM_CODE, T2.ITEM_NAME, T2.ITEM_SPEC, T3.PROFIT_QTY AS PROFIT"
					+ "  FROM T_WMS_INVENTORY_DOC T" + "  LEFT JOIN T_WMS_INVENTORY_ITEM T1"
					+ "    ON T.ID = T1.DOC_ID " + "   AND T.DATA_AUTH = T1.DATA_AUTH" + "  LEFT JOIN T_CO_ITEM T2"
					+ "    ON T1.ITEM_CODE_ID = T2.ID " + "   AND T1.DATA_AUTH = T2.DATA_AUTH"
					+ "  LEFT JOIN T_WMS_INVENTORY_DETAIL T3" + "    ON T1.ID = T3.ITEM_ID "
					+ "   AND T1.DATA_AUTH = T3.DATA_AUTH" + "   LEFT JOIN T_WMS_AREA T5"
					+ "    ON T5.ID = T1.WH_ID " + "   AND T5.DATA_AUTH = T.DATA_AUTH"
					+ " WHERE (T3.INV_RESULT = '1' OR T3.INV_RESULT = '4')"
					+ "   AND TO_CHAR(T3.INV_TIME, 'yyyy-mm-dd') < TO_CHAR(SYSDATE + 1, 'yyyy-mm-dd')"
					+ "   AND TO_CHAR(T3.INV_TIME, 'yyyy-mm-dd') >= TO_CHAR(SYSDATE, 'yyyy-mm-dd')"
					+ "   AND T3.INV_STATUS <> '3'" + "   AND T.DATA_AUTH = ?" + "";
				if (StrKit.isNotBlank(whCode)) {
					sql += "   AND T5.AREA_SN = ?";
				}
			}else {
				sql="SELECT\r\n" + 
						"	T5.AREA_NAME,\r\n" + 
						"	T3.ITEM_CODE,\r\n" + 
						"	T2.ITEM_NAME,\r\n" + 
						"	T2.ITEM_SPEC,\r\n" + 
						"	T3.PROFIT_QTY AS PROFIT \r\n" + 
						"FROM\r\n" + 
						"	T_WMS_INVENTORY_DOC\r\n" + 
						"	T LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.DOC_NO = T1.DOC_NO \r\n" + 
						"	AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
						"	LEFT JOIN T_CO_ITEM T2 ON T1.ITEM_CODE = T2.ITEM_CODE \r\n" + 
						"	AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
						"	LEFT JOIN T_WMS_INVENTORY_DETAIL T3 ON T1.DOC_NO = T3.DOC_NO \r\n" + 
						"	AND T1.DATA_AUTH = T3.DATA_AUTH\r\n" + 
						"	LEFT JOIN T_WMS_AREA T5 ON T5.AREA_SN = T1.WH_CODE \r\n" + 
						"	AND T5.DATA_AUTH = T.DATA_AUTH \r\n" + 
						"WHERE\r\n" + 
						"	( T3.INV_RESULT = '1' OR T3.INV_RESULT = '4' ) \r\n" + 
						"	AND TO_CHAR( T3.INV_TIME, 'yyyy-mm-dd' ) < TO_CHAR( NOW() + INTERVAL '1DAY', 'yyyy-mm-dd' ) \r\n" + 
						"	AND TO_CHAR( T3.INV_TIME, 'yyyy-mm-dd' ) >= TO_CHAR( NOW(), 'yyyy-mm-dd' ) \r\n" + 
						"	AND T3.INV_STATUS <> '3' \r\n" + 
						"	AND T.DATA_AUTH =? ";
				if (StrKit.isNotBlank(whCode)) {
					sql += "   AND T5.AREA_SN = ?";
				}
			}
		List<Map<String, Object>> list = null;
		if (StrKit.isNotBlank(whCode)) {
			list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth, whCode });
		}else {
			list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth });
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 线体看板--盘盈信息
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> inventoryLossesInfo(String dataAuth,  String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql="";
		if ("oracle".equals(type) || "dm".equals(type)) {
		 sql = "  SELECT T5.AREA_NAME, T2.ITEM_CODE, T2.ITEM_NAME, T2.ITEM_SPEC, T3.PROFIT_QTY AS PROFIT"
				+ "    FROM T_WMS_INVENTORY_DOC T" + "    LEFT JOIN T_WMS_INVENTORY_ITEM T1"
				+ "      ON T.ID = T1.DOC_ID " + "     AND T.DATA_AUTH = T1.DATA_AUTH"
				+ "    LEFT JOIN T_CO_ITEM T2" + "      ON T1.ITEM_CODE_ID = T2.ID "
				+ "     AND T1.DATA_AUTH = T2.DATA_AUTH" + "    LEFT JOIN T_WMS_INVENTORY_DETAIL T3"
				+ "      ON T1.ID = T3.ITEM_ID " + "     AND T1.DATA_AUTH = T3.DATA_AUTH"
				+ "    LEFT JOIN T_WMS_AREA T5" + "      ON T5.ID = T1.WH_ID " 
				+ "     AND T5.DATA_AUTH = T.DATA_AUTH" + "   WHERE T3.INV_RESULT = '2'" 
				+ "     AND TO_CHAR(T3.INV_TIME, 'yyyy-mm-dd') < TO_CHAR(SYSDATE + 1, 'yyyy-mm-dd')"
				+ "     AND TO_CHAR(T3.INV_TIME, 'yyyy-mm-dd') >= TO_CHAR(SYSDATE, 'yyyy-mm-dd')"
				+ "     AND T3.INV_STATUS <> '3'" + "     AND T.DATA_AUTH = ?" + "";
			if (StrKit.isNotBlank(whCode)) {
				sql += "   AND T5.AREA_SN = ?";
			}
		}else {
			sql="SELECT\r\n" + 
					"	T5.AREA_NAME,\r\n" + 
					"	T2.ITEM_CODE,\r\n" + 
					"	T2.ITEM_NAME,\r\n" + 
					"	T2.ITEM_SPEC,\r\n" + 
					"	T3.PROFIT_QTY AS PROFIT \r\n" + 
					"FROM\r\n" + 
					"	T_WMS_INVENTORY_DOC\r\n" + 
					"	T LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ID = T1.DOC_ID \r\n" + 
					"	AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
					"	LEFT JOIN T_CO_ITEM T2 ON T1.ITEM_CODE_ID = T2.ID \r\n" + 
					"	AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"	LEFT JOIN T_WMS_INVENTORY_DETAIL T3 ON T1.ID = T3.ITEM_ID  \r\n" + 
					"	AND T1.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"	LEFT JOIN T_WMS_AREA T5 ON T5.ID = T1.WH_ID \r\n" + 
					"	AND T5.DATA_AUTH = T.DATA_AUTH \r\n" + 
					"WHERE\r\n" + 
					"	T3.INV_RESULT = '2' \r\n" + 
					"	AND TO_CHAR( T3.INV_TIME, 'yyyy-mm-dd' ) < TO_CHAR( NOW() + INTERVAL '1DAY', 'yyyy-mm-dd' ) \r\n" + 
					"	AND TO_CHAR( T3.INV_TIME, 'yyyy-mm-dd' ) >= TO_CHAR(  NOW(), 'yyyy-mm-dd' ) \r\n" + 
					"	AND T3.INV_STATUS <> '3' \r\n" + 
					"	AND T.DATA_AUTH = ?";
			if (StrKit.isNotBlank(whCode)) {
				sql += "   AND T5.AREA_SN = ?";
			}
		}
		List<Map<String, Object>> list = null;
		if (StrKit.isNotBlank(whCode)) {
			list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth, whCode });
		}else {
			list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth });
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 线体看板--盘点准确率
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> inventoryPrecision(String dataAuth,  String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql="";
		if ("oracle".equals(type) || "dm".equals(type)) {
		 sql = "SELECT ROUND((CASE" + "                 WHEN COUNT(T1.PROFIT_QTY) = '0' THEN"
				+ "                  0" + "                 ELSE" + "                  (COUNT(CASE"
				+ "                             WHEN T1.PROFIT_QTY = '0' THEN"
				+ "                              T1.PROFIT_QTY"
				+ "                         END) / COUNT(T1.PROFIT_QTY))" + "             END),"
				+ "             4) * 100 AS ZHUNQUE,"
				+ "       NVL(TO_CHAR(T3.INV_TIME, 'yyyy-MM-dd'), '暂无时间') INV_DATE" + "  FROM T_WMS_INVENTORY_DOC T"
				+ "  LEFT JOIN T_WMS_INVENTORY_ITEM T1" + "    ON T.ID = T1.DOC_ID "
				+ "   AND T.DATA_AUTH = T1.DATA_AUTH" + "  LEFT JOIN T_CO_ITEM T2"
				+ "    ON T1.ITEM_CODE_ID = T2.ID " + "   AND T1.DATA_AUTH = T2.DATA_AUTH"
				+ "  LEFT JOIN T_WMS_INVENTORY_DETAIL T3" + "    ON T1.ID = T3.ITEM_ID "
				+ "   AND T1.DATA_AUTH = T3.DATA_AUTH" + " LEFT JOIN T_WMS_AREA T5 ON T5.ID = T1.WH_ID\r\n" 
				+ "  AND T5.DATA_AUTH = T.DATA_AUTH"
//				+ " WHERE (T.INV_DOC_STATUS = '5' OR T.INV_DOC_STATUS = '6')"
				+ " WHERE T.INV_DOC_STATUS = '8'"
				+ "   AND TO_CHAR(T3.INV_TIME, 'yyyy-mm-dd') >= TO_CHAR(SYSDATE - 6, 'yyyy-mm-dd')"
				+ "   AND TO_CHAR(T3.INV_TIME, 'yyyy-mm-dd') < TO_CHAR(SYSDATE + 1, 'yyyy-mm-dd')"
				+ "   AND T.DATA_AUTH = ?" ;
				if (StrKit.isNotBlank(whCode)) {
					sql += "   AND T5.AREA_SN = ?";
				}
				sql += " GROUP BY TO_CHAR(T3.INV_TIME , 'yyyy-MM-dd')" + " ORDER BY TO_CHAR(T3.INV_TIME , 'yyyy-MM-dd')" + "  ";
		}else {
			sql="SELECT\r\n" + 
					"	ROUND(\r\n" + 
					"		(\r\n" + 
					"		CASE\r\n" + 
					"				\r\n" + 
					"				WHEN COUNT ( T1.PROFIT_QTY ) = '0' THEN\r\n" + 
					"			0 ELSE ( COUNT ( CASE WHEN T1.PROFIT_QTY = '0' THEN T1.PROFIT_QTY END ) / COUNT ( T1.PROFIT_QTY ) ) \r\n" + 
					"		END \r\n" + 
					"		),\r\n" + 
					"		4 \r\n" + 
					"	) * 100 AS ZHUNQUE,\r\n" + 
					"	COALESCE ( TO_CHAR( T.INV_DATE, 'yyyy-MM-dd' ), '暂无时间' ) INV_DATE \r\n" + 
					"FROM\r\n" + 
					"	T_WMS_INVENTORY_DOC\r\n" + 
					"	T LEFT JOIN T_WMS_INVENTORY_ITEM T1 ON T.ID = T1.DOC_ID \r\n" + 
					"	AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
					"	LEFT JOIN T_CO_ITEM T2 ON T1.ITEM_CODE_ID = T2.ID  \r\n" + 
					"	AND T1.DATA_AUTH = T2.DATA_AUTH\r\n" + 
					"	LEFT JOIN T_WMS_INVENTORY_DETAIL T3 ON T1.ID = T3.ITEM_ID  \r\n" + 
					"	AND T1.DATA_AUTH = T3.DATA_AUTH \r\n" +
					"	LEFT JOIN T_WMS_AREA T5 ON T5.ID = T1.WH_ID\r\n" +
					"  	AND T5.DATA_AUTH = T.DATA_AUTH" +
					"WHERE\r\n" + 
//					"	( T.INV_DOC_STATUS = '5' OR T.INV_DOC_STATUS = '6' ) \r\n" + 
					"T.INV_DOC_STATUS = '8'" +
					"	AND TO_CHAR( T.INV_DATE, 'yyyy-mm-dd' ) >= TO_CHAR( NOW() - INTERVAL '6DAY', 'yyyy-mm-dd' ) \r\n" + 
					"	AND TO_CHAR( T.INV_DATE, 'yyyy-mm-dd' ) < TO_CHAR( NOW() + INTERVAL '1DAY', 'yyyy-mm-dd' ) \r\n" + 
					"	AND T.DATA_AUTH =? \r\n" ;
					if (StrKit.isNotBlank(whCode)) {
						sql += "   AND T5.AREA_SN = ?";
					}
					sql += 
					"GROUP BY\r\n" + 
					"	T.INV_DATE \r\n" + 
					"ORDER BY\r\n" + 
					"	T.INV_DATE";
		}
		List<Map<String, Object>> list = null;
		if (StrKit.isNotBlank(whCode)) {
			list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth, whCode });
		}else {
			list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth });
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * 线体看板--盘点单分布
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> inventoryDistribution(String dataAuth,  String whCode) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql="";
		 sql = "SELECT ROUND((CASE" + "                 WHEN COUNT(T.INV_DOC_STATUS) = '0' THEN"
				+ "                  0" + "                 ELSE" + "                  (COUNT(CASE"
				+ "                             WHEN T.INV_DOC_STATUS = '1' THEN"
				+ "                              T.INV_DOC_STATUS" + "                         END) / COUNT(CASE"
				+ "                                           WHEN (T.INV_DOC_STATUS = '1' OR T.INV_DOC_STATUS = '2' OR"
				+ "                                                T.INV_DOC_STATUS = '3' OR T.INV_DOC_STATUS = '7') THEN"
				+ "                                            T.INV_DOC_STATUS"
				+ "                                       END))" + "             END),"
				+ "             4) * 100 AS KAILI," + "       ROUND((CASE"
				+ "                 WHEN COUNT(T.INV_DOC_STATUS) = '0' THEN" + "                  0"
				+ "                 ELSE" + "                  (COUNT(CASE"
				+ "                             WHEN T.INV_DOC_STATUS = '2' THEN"
				+ "                              T.INV_DOC_STATUS" + "                         END) / COUNT(CASE"
				+ "                                           WHEN (T.INV_DOC_STATUS = '1' OR T.INV_DOC_STATUS = '2' OR"
				+ "                                                T.INV_DOC_STATUS = '3' OR T.INV_DOC_STATUS = '7') THEN"
				+ "                                            T.INV_DOC_STATUS"
				+ "                                       END))" + "             END),"
				+ "             4) * 100 AS CAOZUOZHONG," + "       ROUND((CASE"
				+ "                 WHEN COUNT(T.INV_DOC_STATUS) = '0' THEN" + "                  0"
				+ "                 ELSE" + "                  (COUNT(CASE"
				+ "                             WHEN T.INV_DOC_STATUS = '7' THEN"
				+ "                              T.INV_DOC_STATUS" + "                         END) / COUNT(CASE"
				+ "                                           WHEN (T.INV_DOC_STATUS = '1' OR T.INV_DOC_STATUS = '2' OR"
				+ "                                                T.INV_DOC_STATUS = '3' OR T.INV_DOC_STATUS = '7') THEN"
				+ "                                            T.INV_DOC_STATUS"
				+ "                                       END))" + "             END),"
				+ "             4) * 100 AS SHENHE" + "  FROM T_WMS_INVENTORY_DOC T"
				+ "  LEFT JOIN T_WMS_INVENTORY_ITEM T1" + "    ON T.ID = T1.DOC_ID "
				+ "   AND T.DATA_AUTH = T1.DATA_AUTH" + "  LEFT JOIN T_WMS_INVENTORY_DETAIL T2"
				+ "    ON T1.ID = T2.ITEM_ID " + "   AND T1.DATA_AUTH = T2.DATA_AUTH" + " LEFT JOIN T_WMS_AREA T5 ON T5.ID = T1.WH_ID\r\n" 
				+ "  AND T5.DATA_AUTH = T.DATA_AUTH" 
				+ " WHERE T.DATA_AUTH = ?";
				if (StrKit.isNotBlank(whCode)) {
					sql += "   AND T5.AREA_SN = ?";
				}
				List<Map<String, Object>> list = null;
				if (StrKit.isNotBlank(whCode)) {
					list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth, whCode });
				}else {
					list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { dataAuth });
				}
				list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
				return list;
	}
	
	/**
	 * @Description: 获取库存信息
	 * @Param: itemSn 物料SN
	 * @Param: dataAuth 组织机构
	 * @Return: itemList 库存信息
	 * @Author: lqh
	 * @ChangeLog: 2022-11-11 lqh 创建方法
	 */
	public List<Map<String, Object>> getWmsStock(String itemSn, String dataAuth) {
		String getStockInfoSql = " SELECT ID,DEPT_ID, CREATE_USER, to_char(CREATE_TIME,'yyyy-MM-DD HH24:MI:SS') CREATE_TIME, "
				+ "EDIT_USER,to_char(EDIT_TIME,'YYYY-MM-DD HH24:MI:SS') EDIT_TIME, DATA_AUTH,"
				+ "to_char(INSPECT_TIME,'YYYY-MM-DD HH24:MI:SS') INSPECT_TIME, INSTOCK_EMP,"
				+ "to_char(INSTOCK_TIME,'YYYY-MM-DD HH24:MI:SS')  INSTOCK_TIME,TO_CHAR(INVALID_DATE,'YYYY-MM-DD HH24:MI:SS') INVALID_DATE, "
				+ "IN_DOC, IS_FREEZE, IS_INSPECT, IS_RETURN, IS_SCRAP, ITEM_LOT, LIGHT_STATUS, ITEM_QTY, ITEM_SN, "
				+ "LIGHT_DOC, MANUFACTURER, MEMO, OUT_DOC, PACK_FIRST, PACK_FORTH, PACK_SECOND, PACK_THIRD, "
				+ "PRODUCT_DATE, QC_STATUS, STATUS, STOCK_AUTH, STORAGE_TIME, CONSIGNOR, CUST_ID, SUPPLIER_ID, "
				+ "WH_ID, ITEM_CODE_ID, DISTRICT_ID, STORAGE_ID, ITEM_TYPE, ITEM_GENRE, ITEM_ATTR, SN09_CODE, "
				+ "ITEM_CODE, ABC_TYPE FROM T_WMS_STOCK_INFO T " 
				+ " WHERE T.ITEM_SN = ? AND T.DATA_AUTH=? AND T.STATUS NOT IN('14')";
		logging.error("获取库存信息:sql="+getStockInfoSql);
		logging.error("获取库存信息:参数itemSn="+itemSn+",dataAuth:"+dataAuth);
		List<Map<String,Object>> itemList = daoSupport.queryForMapList(getStockInfoSql,
				new Object[] { itemSn, dataAuth });
		logging.error("获取库存信息结果="+(itemList==null ? "空值" : new Gson().toJson(itemList)));
		return itemList;
	}
	
	/**
	  * 获取IPQC巡检列表
	 * @param docNo 单据号
	 * @param areaSn 巡检区域
	 * @param dataAuth 组织机构
	 * @param index
	 * @param pageSize
	 * @param queryPager
	 * @return
	 */
	public List<Map<String, Object>> getInspectionList(String docNo, String areaSn, String dataAuth, String index, String pageSize, PagingUtils queryPager) {
					Map<String, String> params = new HashMap<String, String>();
					StringBuffer sqlStr = new StringBuffer();
					sqlStr.append(
							"SELECT T.ID,T.DOC_NO, \r\n" + 
							"T2.ITEM_CODE, \r\n" + 
							"T.AREA_SN, \r\n" + 
							"T.STATUS, \r\n" + 
							"T3.VALUE AS STATUS_NAME, \r\n" + 
							"T.TEST_RESULT, \r\n" + 
							"T4.VALUE AS TEST_RESULT_NAME, \r\n" + 
							"TO_CHAR(T.CREATE_TIME,'YYYY-DD-MM HH24:mm:ss') AS CREATE_TIME, \r\n" + 
							"T.IPQC_LEVEL, \r\n" + 
							"T5.VALUE AS IPQC_LEVEL_NAME, \r\n" + 
							"T.CHECK_USER, \r\n" + 
							"T6.NAME AS CHECK_USER_NAME,  \r\n" + 
							"TO_CHAR(T.CHECK_TIME,'YYYY-DD-MM HH24:mm:ss') AS CHECK_TIME \r\n" + 
							"FROM T_QM_IPQC_DOC T\r\n" + 
							"LEFT JOIN T_CO_BOM T1 on T.MODEL_CODE_ID=T1.ID\r\n" + 
							"LEFT JOIN T_CO_ITEM T2 on T1.ITEM_CODE_ID=T2.ID\r\n" + 
							"LEFT JOIN SY_DICT_VAL T3 ON T3.DICT_CODE='IPQC_DOC_STATUS' AND T.STATUS=T3.CODE\r\n" + 
							"LEFT JOIN SY_DICT_VAL T4 ON T4.DICT_CODE='TEST_RESULT' AND T.TEST_RESULT=T4.CODE\r\n" + 
							"LEFT JOIN SY_DICT_VAL T5 ON T5.DICT_CODE='IPQC_LEVEL' AND T.IPQC_LEVEL=T5.CODE \r\n" + 
							"LEFT JOIN SY_USER T6 ON T.CREATE_USER=T6.ID \r\n" + 
							"WHERE T.DATA_AUTH=:DATA_AUTH ");
					if (StrKit.isNotEmpty(docNo)) {
						sqlStr.append(" AND T.DOC_NO LIKE  '%' || :DOC_NO || '%' ");
						params.put("DOC_NO", docNo);
					}
					
					if (StrKit.isNotEmpty(areaSn)) {
						sqlStr.append(" AND T.AREA_SN=:AREA_SN ");
						params.put("AREA_SN", areaSn);
					}
					sqlStr.append(" ORDER BY T.CREATE_TIME DESC  ");
					List<Map<String, Object>> list = null;

					params.put("DATA_AUTH", dataAuth);
					
					

					queryPager.setSql(sqlStr.toString());
					queryPager.setParaMap(params);
					list = queryPager.queryInfoList();
					list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
					return list;
     }

	/**
	 * IPQC巡检区域列表
	 * @param dataAuth
	 * @param index
	 * @param pageSize
	 * @param queryPager
	 * @return
	 */
	public List<Map<String, Object>> getInspectionAreaList(String dataAuth, String index, String pageSize,
			PagingUtils queryPager) {
		Map<String, String> params = new HashMap<String, String>();
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				"SELECT T.ID,T1.NAME AS DATA_AUTH_NAME, " + 
				"T.AREA_NAME, \r\n" + 
				"T.AREA_SN, \r\n" + 
				"T.AREA_TYPE, \r\n" + 
				"T2.VALUE AS AREA_TYPE_NAME \r\n" + 
				"FROM T_CO_AREA T \r\n" + 
				"LEFT JOIN SY_DEPT T1 ON T1.ID=T.DATA_AUTH\r\n" + 
				"LEFT JOIN SY_DICT_VAL T2 ON T.AREA_TYPE=T2.CODE AND T2.DICT_CODE='AREA_TYPE'\r\n" + 
				"WHERE T.DATA_AUTH=:DATA_AUTH ");
		List<Map<String, Object>> list = null;

		params.put("DATA_AUTH", dataAuth);

		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * IPQC巡检产品料号列表
	 * @param dataAuth
	 * @param index
	 * @param pageSize
	 * @param queryPager
	 * @return
	 */
	public List<Map<String, Object>> getInspectionItemList(String dataAuth, String index, String pageSize,
			PagingUtils queryPager) {
		Map<String, String> params = new HashMap<String, String>();
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				"SELECT \r\n" + 
				"T.ID,\r\n" + 
				"T1.NAME AS DATA_AUTH_NAME, \r\n" + 
				"T2.ITEM_CODE, \r\n" + 
				"T2.ITEM_NAME, \r\n" + 
				"T2.ITEM_SPEC, \r\n" + 
				"T.MODEL_VER \r\n" + 
				"FROM  T_CO_BOM T\r\n" + 
				"LEFT JOIN SY_DEPT T1 ON T1.ID=T.DATA_AUTH \r\n" + 
				"LEFT JOIN T_CO_ITEM T2 ON T2.ID=T.ITEM_CODE_ID \r\n" + 
				"WHERE T.DATA_AUTH = :DATA_AUTH ");
		List<Map<String, Object>> list = null;

		params.put("DATA_AUTH", dataAuth);

		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * IPQC详情信息
	 * @param docNo 单据号
	 * @param dataAuth 组织机构
	 * @return
	 */
	public List<Map<String, Object>> getInspectionDetailInfo(String docNo,String dataAuth) {
		Map<String, String> params = new HashMap<String, String>();
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				"SELECT \r\n" + 
				"T.ID, \r\n" + 
				"T.AUDIT_MEMO, \r\n" + 
				"T.REASON, \r\n" + 
				"T.SHORT_ACTION, \r\n" + 
				"T.LONG_ACTION \r\n" + 
				"FROM  T_QM_IPQC_DOC T \r\n" + 
				"WHERE T.DOC_NO=:DOC_NO AND T.DATA_AUTH= :DATA_AUTH ");
		List<Map<String, Object>> list = null;

		params.put("DOC_NO", docNo);
		params.put("DATA_AUTH", dataAuth);
		list = daoSupport.queryForMapList(sqlStr.toString(), params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * IPQC详情列表
	 * @param docNo
	 * @param dataAuth
	 * @return
	 */
	public List<Map<String, Object>> getInspectionDetailList(String docNo, String dataAuth) {
		Map<String, String> params = new HashMap<String, String>();
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				"SELECT T.ID AS DOC_ITEM_ID,T1.ID , \r\n" + 
				"T1.IPQC_ITEM_CODE,  \r\n" + 
				"T1.IPQC_ITEM_NAME, \r\n" + 
				"T1.TEST_RANGE, \r\n" + 
				"T2.VALUE AS TEST_RANGE_NAME, \r\n" + 
				"T1.MAX_VALUE, \r\n" + 
				"T1.MIN_VALUE, \r\n" + 
				"T1.IPQC_ITEM_TYPE, \r\n" + 
				"T3.VALUE AS IPQC_ITEM_TYPE_NAME, \r\n" + 
				"T1.TEST_CONTENT, \r\n" + 
				"T.REMARK, \r\n" + 
				"T.TEST_RESULT,  \r\n" + 
				"T4.VALUE AS TEST_RESULT_NAME ,\r\n" + 
				"T.ACTUAL_VALUE \r\n" + 
				"FROM \r\n" + 
				"T_QM_IPQC_DOC_ITEM T \r\n" + 
				"LEFT JOIN T_QM_IPQC_ITEM T1 ON T1.ID=T.TEST_ITEM_ID \r\n" + 
				"LEFT JOIN SY_DICT_VAL T2 ON T2.DICT_CODE='TEST_RANGE' AND T1.TEST_RANGE=T2.CODE \r\n" + 
				"LEFT JOIN SY_DICT_VAL T3 ON T3.DICT_CODE='IPQC_ITEM_TYPE' AND T1.IPQC_ITEM_TYPE=T3.CODE \r\n" + 
				"LEFT JOIN SY_DICT_VAL T4 ON T4.DICT_CODE='TEST_RESULT' AND T.TEST_RESULT=T4.CODE \r\n" + 
				"WHERE T.DOC_NO= :DOC_NO AND T.DATA_AUTH= :DATA_AUTH ");
		List<Map<String, Object>> list = null;

		params.put("DOC_NO", docNo);
		params.put("DATA_AUTH", dataAuth);
		list = daoSupport.queryForMapList(sqlStr.toString(), params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	  * 添加IPQC检验单
	 * @param ipqcDoc
	 */
	public QmIpqcDoc addIpqcDoc(QmIpqcDoc ipqcDoc) {
		QmIpqcDoc doc=daoSupport.insert(ipqcDoc);
		return doc;
	}

	/**
	 * 添加IPQC检验单据检验项目
	 * @param docItem
	 */
	public void addIpqcDocItem(QmIpqcDocItem docItem) {
		daoSupport.insert(docItem);
	}
	
	/**
	  * 编辑IPQC检验单
	 * @param ipqcDoc
	 */
	public void editIpqcDoc(QmIpqcDoc ipqcDoc) {
		daoSupport.update(ipqcDoc);
	}

	/**
	  * 编辑IPQC检验单据检验项目
	 * @param docItem
	 */
	public void editIpqcDocItem(QmIpqcDocItem docItem) {
		daoSupport.update(docItem);
	}
	
	/**
	 * IPQC添加检验单检验项目列表
	 * @param areaSn 巡检区域
	 * @param dataAuth 组织机构
	 * @return
	 */
	public List<Map<String, Object>> getInspectionAddItemList(String areaSn,String dataAuth) {
		Map<String, String> params = new HashMap<String, String>();
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				"SELECT \r\n" + 
				"T2.ID,\r\n" + 
				"T.DATA_AUTH, \r\n" + 
				"T3.NAME DATA_AUTH_NAME, \r\n" + 
				"T2.IPQC_ITEM_CODE,  \r\n" + 
				"T2.IPQC_ITEM_NAME, \r\n" + 
				"T2.IPQC_ITEM_TYPE, \r\n" + 
				"T5.VALUE AS IPQC_ITEM_TYPE_NAME, \r\n" + 
				"T2.TEST_CONTENT,     \r\n" + 
				"T2.TEST_RANGE, \r\n" + 
				"T6.VALUE AS TEST_RANGE_NAME, \r\n" + 
				"T2.MAX_VALUE, \r\n" + 
				"T2.MIN_VALUE, \r\n" + 
				"T1.AREA_SN \r\n" + 
				"FROM T_QM_IPQC_SCHEME_ITEM T\r\n" + 
				"LEFT JOIN T_QM_IPQC_SCHEME T1 ON T1.ID = T.SCHEME_ID AND T.DATA_AUTH = T1.DATA_AUTH\r\n" + 
				"LEFT JOIN T_QM_IPQC_ITEM T2 ON T2.ID = T.ITEM_ID AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
				"LEFT JOIN SY_DEPT T3 ON  T3.ID =T.DATA_AUTH \r\n" + 
				"LEFT JOIN SY_DICT_VAL T5 ON T5.DICT_CODE='IPQC_ITEM_TYPE' AND T2.IPQC_ITEM_TYPE=T5.CODE\r\n" + 
				"LEFT JOIN SY_DICT_VAL T6 ON T6.DICT_CODE='TEST_RANGE' AND T2.TEST_RANGE=T6.CODE\r\n" + 
				"WHERE T.DATA_AUTH =:DATA_AUTH \r\n");
		if (!StrKit.isEmpty(areaSn)) {
			sqlStr.append(" AND T1.AREA_SN  = :AREA_SN ");
			params.put("AREA_SN", areaSn);
		}
		List<Map<String, Object>> list = null;

		params.put("DATA_AUTH", dataAuth);
		
		list = daoSupport.queryForMapList(sqlStr.toString(), params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * @Description: 获取打印数据项信息
	 * @Param:labelId 标签模板ID
	 * @Param: dataAuth 组织机构
	 * @Return: itemList 打印数据项信息
	 */

	public  List<Map<String, Object>> getDataItemsInfo(String labelId, String dataAuth) {

		String sql = "SELECT T.TEMPLATE_ID,T.DATA_ITEMS_NAME,T.DATA_ITEMS_ALIAS, " + " T.BARCODE_ITEM "
				+ " FROM T_CO_LABEL_DATA_ITEMS T " + " WHERE T.TEMPLATE_ID=? AND  COALESCE(T.PICTURE_FLAG,'N')!='Y' ORDER BY SEQ";
		List<Map<String, Object>> itemList = daoSupport.queryForMapList(sql, new Object[] { labelId });
		itemList=daoSupport.convertMapKey(itemList, MapKeyCaseType.UPPER);
		return itemList;
	}
	
	/**
	 * @Description:获取标签模板数据
	 * @Param: delId 模板id
	 * @Return: temMap 标签模板数据
	 * @Author: lcb
	 * @ChangeLog: 2022年10月18日 lcb 创建方法
	 */
	public  Map getTemplateInfo(String delId) {

		String templateSql = "SELECT T.ID,T.LABEL_NAME,T.SAMPLE_MAP FROM T_CO_LABEL_TEMPLATE T WHERE T.ID = ? ";
		Map temMap = daoSupport.queryForMap(templateSql, new Object[] { delId });
		temMap=daoSupport.convertMapKey(temMap, MapKeyCaseType.UPPER);
		return temMap;
	}
	
	/**
	 * @Description: 查询工厂用户数据
	 * @Param:
	 * @Return: list
	 * @Author:zwm
	 * @ChangeLog: 2021-2-22 zwm 创建方法
	 */
	public List<Map<String, Object>> selectAllAppFactory(String dataAuth, String id) {
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		Map map = new HashMap();
		String sql = "SELECT NAME AS name, PHOTO AS img FROM SY_USER WHERE DATA_AUTH =:dataAuth " + "AND ID =:id";
		map.put("dataAuth", dataAuth);
		map.put("id", id);
		listMap =  daoSupport.queryForMapList(sql, map);
		listMap=daoSupport.convertMapKey(listMap, MapKeyCaseType.UPPER);
		return listMap;
	}
	
	/**
	 * @Description:获取该用户的未读标识数
	 * @param loginName 用户
	 * @param dataAuth  组织机构
	 * @return
	 * @ChangeLog: 2021-3-2 zwm 创建方法 SaveReceiveTime
	 */
	public  List<Map<String, Object>> getUnreadMessage(String loginName, String dataAuth) {
		List<Map<String, Object>> listMaps = new ArrayList<Map<String, Object>>();
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = "    SELECT COUNT(STATUS) AS NUM FROM SY_MSG T1  \r\n"
				+ "                LEFT JOIN SY_USER T2 ON T1.USERID = T2.ID  \r\n"
				+ "                WHERE T1.STATUS = '0' AND T2.LOGIN_NAME =:loginName AND T1.DATA_AUTH=:dataAuth ";
		map.put("loginName", loginName);
		map.put("dataAuth", dataAuth);
		listMaps =  daoSupport.queryForMapList(sql, map);
		listMaps=daoSupport.convertMapKey(listMaps, MapKeyCaseType.UPPER);
		return listMaps;
	}
	
	/**
	 * @Description: 查询工厂消息列表数据
	 * @Param:
	 * @Return: list
	 * @Author:zwm
	 * @ChangeLog: 2021-2-26 zwm 创建方法
	 */
	public List<Map<String, Object>> selectMessageList(String dataAuth, String loginName) {
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = "WITH W_T1 AS\r\n" + " (SELECT MAX(T1.CREATE_TIME) CREATE_TIME,\r\n" + "         SUM(CASE\r\n"
				+ "               WHEN STATUS = 0 THEN\r\n" + "                1\r\n" + "               ELSE\r\n"
				+ "                0\r\n" + "             END) UNREAD,\r\n" + "         MAX(T2.ID) USER_ID\r\n"
				+ "    FROM SY_MSG T1\r\n" + "    LEFT JOIN SY_USER T2\r\n" + "      ON T1.USERID = T2.ID\r\n "
				+ "   WHERE T2.LOGIN_NAME = :loginName \r\n" + "     AND T2.DATA_AUTH = :dataAuth \r\n"
				+ "   GROUP BY T1.CREATE_USER),\r\n" + "W_T2 AS\r\n" + " (SELECT MAX(T2.ID) ID, MAX(UNREAD) UNREAD\r\n"
				+ "    FROM W_T1\r\n" + "    JOIN SY_MSG T2\r\n" + "      ON T2.USERID = W_T1.USER_ID\r\n"
				+ "     AND T2.DATA_AUTH =:dataAuth\r\n" + "     AND W_T1.CREATE_TIME = T2.CREATE_TIME\r\n"
				+ "   GROUP BY T2.CREATE_USER)\r\n" + "SELECT W_T2.UNREAD,\r\n" + "       T2.TITLE,\r\n"
				+ "       T2.TYPE,\r\n" + "       T2.TEXT,\r\n"
				+ "       TO_CHAR(T2.CREATE_TIME, 'YYYY-MM-DD HH24:mi:ss') CREATE_TIME,\r\n"
				+ "       T3.NAME SENDER_NAME,\r\n" + "       T3.LOGIN_NAME SENDER,\r\n" + "       T3.PHOTO IMG,\r\n"
				+ "       T2.STATUS\r\n" + "  FROM W_T2\r\n" + "  JOIN SY_MSG T2\r\n" + "    ON W_T2.ID = T2.ID\r\n"
				+ "  LEFT JOIN SY_USER T3\r\n" + "    ON T2.CREATE_USER = T3.ID\r\n" + " ORDER BY T2.CREATE_TIME DESC";
		map.put("dataAuth", dataAuth);
		map.put("loginName", loginName);
		listMap =  daoSupport.queryForMapList(sql, map);
		listMap=daoSupport.convertMapKey(listMap, MapKeyCaseType.UPPER);
		return listMap;
	}
	
	/**
	 * @Description:新增获取时间的信息
	 * @param loginName 用户
	 * @param dataAuth  组织机构
	 * @return
	 * @ChangeLog: 2021-3-2 zwm 创建方法 SaveReceiveTime
	 */
	public void saveReceiveTime(String loginName, String dataAuth) {
		List<Map<String, Object>> listMaps = new ArrayList<Map<String, Object>>();
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = "SELECT ID FROM SY_USER WHERE LOGIN_NAME =:loginName";
		map.put("loginName", loginName);
		listMaps = daoSupport.queryForMapList(sql, map);
		
		String editSql = " UPDATE SY_MSG  " + " SET RECEIVE_TIME = ?, " + " STATUS  = '1' "
				+ " WHERE  USERID=? AND DATA_AUTH=? ";
		daoSupport.executeSQL(editSql, new Object[] { DateKit.currentTime(), listMaps.get(0).get("ID"),dataAuth });
	}
	
	/**
	  * 车间看板--看板PPM数据
	 * @param kbCode
	 * @return
	 */
	public List<Map<String, Object>> kanbanPPMInfo(String dataAuth,String areaSn) {
		String dbType=daoSupport.getDbType().getName();
		String sql ="";
		if ("oracle".equals(dbType) || "dm".equals(dbType)) {
			sql ="		SELECT \r\n" + 
					"	ROUND(coalesce( DECODE( SUM(T.PRO_QTY), 0, 0, ( coalesce( SUM(T.NG_QTY)+SUM(T.SCRAP_QTY), 0 ) / SUM(T.PRO_QTY) ) * 100 ), 0 ), 2) as PPM\r\n" + 
					"	FROM\r\n" + 
					"	T_WIP_TRACKING T\r\n" + 
					"	WHERE T.DATA_AUTH=? AND T.WORK_STATIONSN=? ";
		}else {
			sql ="	SELECT \r\n" + 
					"	  CASE SUM(T.PRO_QTY)\r\n" + 
					"		  WHEN 0 THEN 0\r\n" + 
					"			ELSE ROUND((SUM(T.NG_QTY)+SUM(T.SCRAP_QTY))*100/ SUM(T.PRO_QTY),2)\r\n" + 
					"			END AS PPM\r\n" + 
					"				FROM\r\n" + 
					"	T_WIP_TRACKING T \r\n" + 
					"	WHERE T.DATA_AUTH=? AND T.WORK_STATIONSN=?	 ";
		}
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,new Object[] { dataAuth,areaSn});
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	  * 车间看板--工厂日历数据
	 * @param kbCode
	 * @return
	 */
	public List<Map<String, Object>> kanbanCaladerInfo(String whCode,String dataAuth) {
		String sql ="";
			sql ="	SELECT\r\n" + 
					"	T1.WORK_BEGIN,T1.WORK_END,T1.WORK_CLASS,T2.VALUE AS WORK_CLASS_NAME,t1.CROSS_DAY \r\n" + 
					"FROM\r\n" + 
					"	T_CO_CALENDAR t \r\n" + 
					"	LEFT JOIN T_CO_CALENDAR_WORKTIME T1 ON t1.CALENDAR_ID=T.ID\r\n" + 
					"	LEFT JOIN SY_DICT_VAL T2 ON t2.DICT_CODE='CALW_GROUP' AND T2.CODE=T1.work_class\r\n" + 
					"WHERE\r\n" + 
					"	t.AREA_SN = ? \r\n" + 
					"	AND t.DATA_AUTH = ? ";
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,new Object[] { whCode, dataAuth});
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	/**
	  * 车间看板--时段产量时段
	 * @param kbCode
	 * @return
	 */
	public List<Map<String, Object>> timeForWorkShop(String kbCode, String dataAuth) {
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql  = "";
		Map<String, String> params = new HashMap<String, String>();
		if ("oracle".equals(type) || "dm".equals(type)) {
//				sql = "SELECT TO_CHAR(MIN(BEGIN_TIME) ,'hh24') AS BEGIN_TIME,\r\n" + 
//						"TO_CHAR(MAX(END_TIME),'hh24')AS END_TIME FROM(\r\n" + 
//						"SELECT\r\n" + 
//						"T.BEGIN_TIME,\r\n" + 
//						"T.END_TIME,\r\n" + 
//						"A.AREA_SN,\r\n" + 
//						"TO_CHAR(T.BEGIN_TIME, 'hh24:mi:ss') AS BEGIN_TIME_FORMAT,\r\n" + 
//						"TO_CHAR(T.END_TIME, 'hh24:mi:ss') AS END_TIME_FORMAT,\r\n" + 
//						"TO_CHAR(T.BEGIN_TIME, 'hh24') || '-' || TO_CHAR(T.END_TIME, 'hh24') AS TIMEPUT_NO\r\n" + 
//						"FROM\r\n" + 
//						"T_MID_PRODUCT_STATISTIC T\r\n" + 
//						"LEFT JOIN T_CO_AREA A ON T.AREA_SN = A.ID AND T.DATA_AUTH = A.DATA_AUTH\r\n" + 
//						"LEFT JOIN T_CO_KANBAN_CONFIG KB ON A.PARENT_SN = KB.AREA_SN AND KB.KANBAN_CODE = 'cj'\r\n" + 
//						"WHERE\r\n" + 
//						"1=1\r\n" + 
//						"AND TO_CHAR(T.WORK_DATE, 'yyyy-MM-dd') = SUBSTR(TO_CHAR(sysdate, 'yyyy-mm-dd hh24:mi:ss'), 1, 10)\r\n" + 
//						"GROUP BY\r\n" + 
//						"T.BEGIN_TIME,\r\n" + 
//						"T.END_TIME,\r\n" + 
//						"A.AREA_SN\r\n" + 
//						"ORDER BY\r\n" + 
//						"T.BEGIN_TIME ASC)";
			sql="SELECT MIN(BEGIN_TIME) AS BEGIN_TIME , MAX(BEGIN_TIME) AS END_TIME\r\n" + 
					"	FROM(\r\n" + 
					"	SELECT\r\n" + 
					"	TO_CHAR(MAX(BEGIN_TIME), 'HH24') AS BEGIN_TIME,\r\n" + 
					"	SUM_CHECK,\r\n" + 
					"	SUM(CASE WHEN GROUP_CODE = (SELECT\r\n" + 
					"	T3.GROUP_CODE AS MO_INPUT_ID\r\n" + 
					"FROM\r\n" + 
					"	T_CO_TECHNICS T1\r\n" + 
					"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
					"	T2.TECH_ID = T1.ID\r\n" + 
					"LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID  = T3.ID \r\n" + 
					"WHERE\r\n" + 
					"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_INPUT, \r\n" + 
					"	SUM(CASE WHEN GROUP_CODE = (SELECT \r\n" + 
					"	T3.GROUP_CODE\r\n" + 
					"FROM\r\n" + 
					"	T_CO_TECHNICS T1\r\n" + 
					"LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON\r\n" + 
					"	T2.TECH_ID = T1.ID\r\n" + 
					"LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID  = T3.ID \r\n" + 
					"WHERE\r\n" + 
					"	T1.MO_NUMBER = WIP.MO_NUMBER) AND ERROR_FLAG = '0' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS PM_OUTPUT, \r\n" + 
					"	SUM(CASE WHEN ERROR_FLAG = '1' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS NG_QTY, \r\n" + 
					"	SUM(CASE WHEN ERROR_FLAG = '3' THEN COALESCE(PRO_QTY, 0) ELSE 0 END) AS SCRAP_QTY\r\n" + 
					"FROM\r\n" + 
					"	(SELECT MAX(BEGIN_TIME) AS BEGIN_TIME, SUM_CHECK,AREA_SN, MO_NUMBER, PRO_SN, MAX(PRO_QTY) AS PRO_QTY, GROUP_CODE, MAX(ERROR_FLAG) AS ERROR_FLAG FROM \r\n" + 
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
					"							select t.AREA_SN,T.KANBAN_NAME from T_CO_KANBAN_CONFIG t   WHERE 1=1 AND T.KANBAN_CODE=:KBCODE) A\r\n" + 
					"							LEFT JOIN T_CO_AREA AREA ON  AREA.PARENT_SN=A.AREA_SN)\r\n" + 
					"				AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') =TO_CHAR(SYSDATE ,'yyyy-MM-dd')\r\n" + 
					"--			AND T1.IN_TIME BETWEEN TO_DATE('2023-10-19 00:00:00', 'yyyy-MM-dd HH24:mi:ss') AND TO_DATE('2023-10-19 23:59:59', 'yyyy-MM-dd HH24:mi:ss')\r\n" + 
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
					"	SUM_CHECK, AREA_SN)";
				 }else {
					 sql="SELECT \r\n" + 
					 		"  MIN(BEGIN_TIME) AS BEGIN_TIME,\r\n" + 
					 		"  MAX(BEGIN_TIME) AS END_TIME\r\n" + 
					 		"FROM\r\n" + 
					 		"  (\r\n" + 
					 		"    SELECT\r\n" + 
					 		"      TO_CHAR(MAX(BEGIN_TIME), 'HH24') AS BEGIN_TIME,\r\n" + 
					 		"      SUM_CHECK,\r\n" + 
					 		"      SUM(\r\n" + 
					 		"        CASE\r\n" + 
					 		"          WHEN GROUP_CODE = (\r\n" + 
					 		"            SELECT\r\n" + 
					 		"              T3.GROUP_CODE AS MO_INPUT_ID\r\n" + 
					 		"            FROM\r\n" + 
					 		"              T_CO_TECHNICS T1\r\n" + 
					 		"              LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON T2.TECH_ID = T1.ID\r\n" + 
					 		"              LEFT JOIN T_CO_GROUP T3 ON T2.START_GROUP_ID = T3.ID\r\n" + 
					 		"            WHERE\r\n" + 
					 		"              T1.MO_NUMBER = WIP.MO_NUMBER\r\n" + 
					 		"          )\r\n" + 
					 		"          AND ERROR_FLAG = '0'\r\n" + 
					 		"          THEN COALESCE(PRO_QTY, 0)\r\n" + 
					 		"          ELSE 0\r\n" + 
					 		"        END\r\n" + 
					 		"      ) AS PM_INPUT,\r\n" + 
					 		"      SUM(\r\n" + 
					 		"        CASE\r\n" + 
					 		"          WHEN GROUP_CODE = (\r\n" + 
					 		"            SELECT\r\n" + 
					 		"              T3.GROUP_CODE\r\n" + 
					 		"            FROM\r\n" + 
					 		"              T_CO_TECHNICS T1\r\n" + 
					 		"              LEFT JOIN T_CO_TECHNICS_ROUTE T2 ON T2.TECH_ID = T1.ID\r\n" + 
					 		"              LEFT JOIN T_CO_GROUP T3 ON T2.END_GROUP_ID = T3.ID\r\n" + 
					 		"            WHERE\r\n" + 
					 		"              T1.MO_NUMBER = WIP.MO_NUMBER\r\n" + 
					 		"          )\r\n" + 
					 		"          AND ERROR_FLAG = '0'\r\n" + 
					 		"          THEN COALESCE(PRO_QTY, 0)\r\n" + 
					 		"          ELSE 0\r\n" + 
					 		"        END\r\n" + 
					 		"      ) AS PM_OUTPUT,\r\n" + 
					 		"      SUM(\r\n" + 
					 		"        CASE\r\n" + 
					 		"          WHEN ERROR_FLAG = '1'\r\n" + 
					 		"          THEN COALESCE(PRO_QTY, 0)\r\n" + 
					 		"          ELSE 0\r\n" + 
					 		"        END\r\n" + 
					 		"      ) AS NG_QTY,\r\n" + 
					 		"      SUM(\r\n" + 
					 		"        CASE\r\n" + 
					 		"          WHEN ERROR_FLAG = '3'\r\n" + 
					 		"          THEN COALESCE(PRO_QTY, 0)\r\n" + 
					 		"          ELSE 0\r\n" + 
					 		"        END\r\n" + 
					 		"      ) AS SCRAP_QTY\r\n" + 
					 		"    FROM\r\n" + 
					 		"      (\r\n" + 
					 		"        SELECT\r\n" + 
					 		"          MAX(BEGIN_TIME) AS BEGIN_TIME,\r\n" + 
					 		"          SUM_CHECK,\r\n" + 
					 		"          AREA_SN,\r\n" + 
					 		"          MO_NUMBER,\r\n" + 
					 		"          PRO_SN,\r\n" + 
					 		"          MAX(PRO_QTY) AS PRO_QTY,\r\n" + 
					 		"          GROUP_CODE,\r\n" + 
					 		"          MAX(ERROR_FLAG) AS ERROR_FLAG\r\n" + 
					 		"        FROM\r\n" + 
					 		"          (\r\n" + 
					 		"            SELECT\r\n" + 
					 		"              A.BEGIN_TIME,\r\n" + 
					 		"              A.SUM_CHECK,\r\n" + 
					 		"              A.AREA_SN,\r\n" + 
					 		"              A.MO_NUMBER,\r\n" + 
					 		"              A.PRO_SN,\r\n" + 
					 		"              B.PRO_QTY,\r\n" + 
					 		"              B.GROUP_CODE,\r\n" + 
					 		"              B.ERROR_FLAG\r\n" + 
					 		"            FROM\r\n" + 
					 		"              (\r\n" + 
					 		"                SELECT\r\n" + 
					 		"                  T1.IN_TIME AS BEGIN_TIME,\r\n" + 
					 		"                  MAX(T3.AREA_NAME) AS SUM_CHECK,\r\n" + 
					 		"                  T3.AREA_SN,\r\n" + 
					 		"                  T1.MO_NUMBER,\r\n" + 
					 		"                  T1.PRO_SN,\r\n" + 
					 		"                  T1.ID\r\n" + 
					 		"                FROM\r\n" + 
					 		"                  T_WIP_DETAIL T1\r\n" + 
					 		"                  LEFT JOIN T_PM_MO_BASE T2 ON T1.MO_NUMBER = T2.MO_NUMBER\r\n" + 
					 		"                  LEFT JOIN T_CO_AREA T3 ON T2.AREA_ID = T3.ID\r\n" + 
					 		"                  LEFT JOIN T_CO_BOM T5 ON T2.MODEL_CODE_ID = T5.ID\r\n" + 
					 		"                  LEFT JOIN T_CO_ITEM T4 ON T5.ITEM_CODE_ID = T4.ID\r\n" + 
					 		"                WHERE\r\n" + 
					 		"                  1 = 1\r\n" + 
					 		"                  AND T1.DATA_AUTH = :DATA_AUTH\r\n" + 
					 		"                  AND T3.ID IN (\r\n" + 
					 		"                    SELECT\r\n" + 
					 		"                      AREA.ID AS AREA_SN\r\n" + 
					 		"                    FROM\r\n" + 
					 		"                      (\r\n" + 
					 		"                        SELECT\r\n" + 
					 		"                          t.AREA_SN,\r\n" + 
					 		"                          T.KANBAN_NAME\r\n" + 
					 		"                        FROM\r\n" + 
					 		"                          T_CO_KANBAN_CONFIG t\r\n" + 
					 		"                        WHERE\r\n" + 
					 		"                          1 = 1\r\n" + 
					 		"                          AND T.KANBAN_CODE =:kbCode\r\n" + 
					 		"                      ) A\r\n" + 
					 		"                      LEFT JOIN T_CO_AREA AREA ON AREA.PARENT_SN = A.AREA_SN\r\n" + 
					 		"                  )\r\n" + 
					 		"                  AND TO_CHAR(T1.IN_TIME, 'yyyy-MM-dd') = TO_CHAR(CURRENT_DATE, 'yyyy-MM-dd')\r\n" + 
					 		"                GROUP BY\r\n" + 
					 		"                  T3.AREA_SN,\r\n" + 
					 		"                  T1.MO_NUMBER,\r\n" + 
					 		"                  T1.PRO_SN,\r\n" + 
					 		"                  T1.ID,\r\n" + 
					 		"                  T1.IN_TIME\r\n" + 
					 		"              ) A\r\n" + 
					 		"              LEFT JOIN (\r\n" + 
					 		"                SELECT\r\n" + 
					 		"                  T.ID,\r\n" + 
					 		"                  T.PRO_SN,\r\n" + 
					 		"                  T.PRO_QTY,\r\n" + 
					 		"                  T.GROUP_CODE,\r\n" + 
					 		"                  T.MO_NUMBER,\r\n" + 
					 		"                  T.ERROR_FLAG,\r\n" + 
					 		"                  T10.PROJECT_NO,\r\n" + 
					 		"                  T.IN_TIME\r\n" + 
					 		"                FROM\r\n" + 
					 		"                  T_WIP_DETAIL T\r\n" + 
					 		"                  LEFT JOIN T_PM_PROJECT_BASE T10 ON T10.ID = T.PROJECT_ID\r\n" + 
					 		"              ) B ON B.ID = A.ID\r\n" + 
					 		"          ) C\r\n" + 
					 		"        GROUP BY\r\n" + 
					 		"          AREA_SN,\r\n" + 
					 		"          MO_NUMBER,\r\n" + 
					 		"          GROUP_CODE,\r\n" + 
					 		"          PRO_SN,\r\n" + 
					 		"          SUM_CHECK\r\n" + 
					 		"      ) WIP\r\n" + 
					 		"    WHERE\r\n" + 
					 		"      GROUP_CODE IS NOT NULL\r\n" + 
					 		"    GROUP BY\r\n" + 
					 		"      SUM_CHECK,\r\n" + 
					 		"      AREA_SN\r\n" + 
					 		"  ) C";
				 }
		params.put("KBCODE", kbCode);
		params.put("DATA_AUTH", dataAuth);
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql,params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	  * 获取数据字典列表（有些是无关组织机构的）
	 * @param dictCode 数据字典编码
	 * @return
	 */
	public List<Map<String, Object>> getDictList(String dictCode) {
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		StringBuffer sql = new StringBuffer();
		Map<String, String> params = new HashMap<String, String>();
		sql.append("SELECT\r\n" + 
				"	T.CODE,\r\n" + 
				"	T.VALUE \r\n" + 
				"FROM\r\n" + 
				"	SY_DICT_VAL T \r\n" + 
				"WHERE\r\n" + 
				"	T.DICT_CODE = :DICT_CODE  AND T.IS_DISP ='1' ");
		params.put("DICT_CODE", dictCode);
		if (StrKit.isNotBlank(sql.toString())) {
			list = daoSupport.queryForMapList(sql.toString(), params);
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	  * 获取数据字典列表
	 * @param dictCode 数据字典编码
	 * @param dataAuth 组织机构
	 * @return
	 */
	public List<Map<String, Object>> getDictList(String dictCode,String dataAuth) {
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		StringBuffer sql = new StringBuffer();
		Map<String, String> params = new HashMap<String, String>();
		sql.append("SELECT\r\n" + 
				"	T.CODE,\r\n" + 
				"	T.VALUE \r\n" + 
				"FROM\r\n" + 
				"	SY_DICT_VAL T \r\n" + 
				"WHERE\r\n" + 
				"	T.DICT_CODE = :DICT_CODE \r\n" + 
				"	AND T.DATA_AUTH = :DATA_AUTH");
		params.put("DICT_CODE", dictCode);
		params.put("DATA_AUTH", dataAuth);
		if (StrKit.isNotBlank(sql.toString())) {
			list = daoSupport.queryForMapList(sql.toString(), params);
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * 获取客户列表
	 * @param dataAuth 组织机构
	 * @return
	 */
	public List<Map<String, Object>> getClientList(String dataAuth) {
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		StringBuffer sql = new StringBuffer();
		Map<String, String> params = new HashMap<String, String>();
		sql.append("SELECT\r\n" + 
				"	T.CUSTOMER,\r\n" + 
				"	T.ID \r\n" + 
				"FROM\r\n" + 
				"	T_CO_CUSTOMER T \r\n" + 
				"WHERE\r\n" + 
				
				" T.DATA_AUTH = :DATA_AUTH");
		params.put("DATA_AUTH", dataAuth);
		logging.error("获取客户列表:"+sql.toString()+"，参数:"+new Gson().toJson(params));
		if (StrKit.isNotBlank(sql.toString())) {
			list = daoSupport.queryForMapList(sql.toString(), params);
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	/**
	 * 获取供应商列表
	 * @param dataAuth 组织机构
	 * @return
	 */
	public List<Map<String, Object>> getSupplierList(String dataAuth) {
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		StringBuffer sql = new StringBuffer();
		Map<String, String> params = new HashMap<String, String>();
		sql.append("SELECT\r\n" + 
				"	T.SUPPLIER_NAME,\r\n" + 
				"	T.ID\r\n" + 
				"FROM\r\n" + 
				"	T_CO_SUPPLIER T \r\n" + 
				"WHERE\r\n" + 
				" T.DATA_AUTH = :DATA_AUTH");
		params.put("DATA_AUTH", dataAuth);
		logging.error("获取供应商列表:"+sql.toString()+"，参数:"+new Gson().toJson(params)); 
		if (StrKit.isNotBlank(sql.toString())) {
			list = daoSupport.queryForMapList(sql.toString(), params);
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

}