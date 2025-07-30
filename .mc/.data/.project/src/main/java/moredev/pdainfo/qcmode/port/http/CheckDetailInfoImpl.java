
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.PagingUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.google.gson.Gson;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 获取检验单详情
 * @author 李长斌
 * 2024-09-20
 */
public class CheckDetailInfoImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		HttpServletRequest request = context.getRequest();
		String requestInfo=CommonMethod.paramsString(request);
		
		MessageSource source = ServiceFacade.getMessageSource();
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
				
		// 检验单ID号
		String docId = context.getRequest().getParameter("docId");
		// 检验阶别
		String testStep = context.getRequest().getParameter("testStep");

		// 当前页条数
		String pageSize = context.getRequest().getParameter("pageSize");
		// 分页指引 第一次为空 ""
		String index = context.getRequest().getParameter("index");
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户名不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(pageSize)) {
			pageSize = "20";
		}

		Pager pager = new Pager();
		pager.setLimit(StrKit.toInt(index, 0));
		pager.setPageNo(StrKit.toInt(pageSize, 0));
		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);

		List<Map<String, Object>> list = getCheckDetailInfo(docId, testStep, dataAuth, queryPager);
		
		for (int i = 0; i < list.size(); i++) {
			//前端需要唯一ID 所以需要生成
			String id = IdKit.simpleUUID();
			Map<String, Object> itemMap = list.get(i);
			itemMap.put("ID", id);
		}
		
		HashMap<String, Object> map = new HashMap<String, Object>(16);
		//检验项目类型列表
		List<Map<String, Object>> testItemTypeList = getCheckItemTypeList(docId, dataAuth);
		map.put("testItemTypeList", testItemTypeList);
		//样本信息列表
		List<Map<String, Object>> parentInfoList = getParentInfo(docId, dataAuth, null, null);
		map.put("sampleInfoList", parentInfoList);
		map.put("contents", list);
		CommonMethod.addLogForPost(url, ip, port, requestInfo,
				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}

	/**
	  * 检验项目类型列表
	 * @param docId
	 * @param dataAuth
	 * @return
	 */
	private List<Map<String, Object>> getCheckItemTypeList(String docId, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		 String dbtype = daoSupport.getDbType().getName();
		StringBuffer sqlStr = new StringBuffer();
		 if (dbtype.equals("pg")) {
			 sqlStr.append( " SELECT  row_number() over() as ROWNUM , ");
	        } else {
	        	sqlStr.append( " SELECT ROWNUM, ");
	        }
		Map<String, String> params = new HashMap<String, String>(16); 
		sqlStr.append(
				"	TA1.* \n" + 
				"FROM\n" + 
				"	(\n" + 
				"	SELECT\n" + 
				"		TA1.ID,\n" + 
				"		T1.PLAN_NAME,\n" + 
				"		T2.VALUE AS SAMPLE_SCHEME,\n" + 
				"		T.TEST_ITEM_TYPE TEST_ITEM_TYPE_VALUE,\n" + 
				"		T3.VALUE AS TEST_ITEM_TYPE,\n" + 
				"		T4.VALUE AS ERROR_LEVEL,\n" + 
				"		T5.VALUE AS TEST_LEVEL,\n" + 
				"		T.TEST_GRADE,\n" + 
				"		TA1.AQL_VALUE,\n" + 
				"		TA1.AC_VALUE,\n" + 
				"		TA1.RE_VALUE,\n" + 
				"		T.PLAN_QTY,\n" + 
				"		T.REAL_QTY,\n" + 
				"		TA1.ERROR_QTY,\n" + 
				"		T7.VALUE AS TEST_RESULT \n" + 
				"	FROM\n" + 
				"		T_QM_INSPECT_SCHEME_INFO T\n" + 
				"		LEFT JOIN T_QM_INSPECT_SCHEME_INFO_SUB TA1 ON TA1.MAIN_ID = T.ID\n" + 
				"		LEFT JOIN T_QM_SAMPLING_PLAN T1 ON T1.ID = T.PLAN_ID \n" + 
				"		AND T.DATA_AUTH = T1.DATA_AUTH\n" + 
				"		LEFT JOIN SY_DICT_VAL T2 ON T1.SAMPLE_SCHEME = T2.CODE \n" + 
				"		AND T2.DICT_CODE = 'SAMPLE_SCHEME'\n" + 
				"		LEFT JOIN SY_DICT_VAL T3 ON T3.CODE = T.TEST_ITEM_TYPE \n" + 
				"		AND T3.DICT_CODE = 'TEST_ITEM_TYPE'\n" + 
				"		LEFT JOIN SY_DICT_VAL T4 ON T4.CODE = TA1.ERROR_LEVEL \n" + 
				"		AND T4.DICT_CODE = 'ERROR_LEVEL'\n" + 
				"		LEFT JOIN SY_DICT_VAL T5 ON T5.CODE = T.TEST_LEVEL \n" + 
				"		AND T5.DICT_CODE = 'TEST_LEVEL'\n" + 
				"		LEFT JOIN SY_DICT_VAL T7 ON T.TEST_RESULT = T7.CODE \n" + 
				"		AND T7.DICT_CODE = 'TEST_RESULT' \n" + 
				"	WHERE\n" + 
				"		T.DOC_ID =:DOC_ID \n" + 
				"		AND T.DATA_AUTH =:DATA_AUTH \n" + 
				"	ORDER BY\n" + 
				"		T.TEST_ITEM_TYPE,\n" + 
				"	TA1.ERROR_LEVEL DESC \n" + 
				"	) TA1 ");
		params.put("DOC_ID",docId);
		params.put("DATA_AUTH",dataAuth);
		List<Map<String, Object>> list = daoSupport.queryForMapList(sqlStr.toString(),params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	  * 获取检验单详情
	 * 
	 * @param docId    检验单ID号
	 * @param testStep   检验阶别
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getCheckDetailInfo(String docId, String testStep,
			String dataAuth,  PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				" SELECT T.ID,T.ID AS DOC_ID,TO_CHAR(T.SEND_END_TIME,'YYYY-MM-DD HH24:mi:ss') AS SEND_END_TIME,TO_CHAR(T.TEST_START_TIME,'YYYY-MM-DD HH24:mi:ss') AS START_TIME, "
				+ "T9.NAME SEND_USER,T.DOC_NO,T3.ITEM_CODE,T3.ITEM_NAME,\n" + 
				"T3.ITEM_SPEC,\n" + 
				"T4.SUPPLIER_NAME,\n" + 
				"T.SEND_QTY,\n" + 
				"T.PLAN_QTY, \n" + 
				"T.REAL_QTY,\n" + 
				"T.ERROR_QTY,\n" + 
				"T5.VALUE AS STATUS_NAME,\n" + 
				"T6.VALUE AS INSEPCT_GRADE_NAME,\n" + 
				" T10.NAME SEND_DEPT,\n" + 
				" TO_CHAR(T.CREATE_TIME,'YYYY-MM-DD HH24:mi:ss') CREATE_TIME,\n" + 
				" T11.NAME CREATE_USER,\n" + 
				"T2.VALUE AS TEST_RESULT_NAME,\n" + 
				"T.CONNECT_DOC,\n" + 
				"T7.CONFIG_NAME,\n" + 
				"TO_CHAR(T.TEST_START_TIME,'YYYY-MM-DD HH24:mi:ss') TEST_START_TIME,\n" + 
				"T8.VALUE AS REVIEW_RESULT_NAME,\n" + 
				"T.MEMO,T12.CUSTOMER AS CUST_NAME  \n ");
		sqlStr.append(
				" FROM T_QM_INSPECT_INFO T  ");
		sqlStr.append(" LEFT JOIN SY_DICT_VAL T2 ON  T2.DICT_CODE='TEST_RESULT' AND T.TEST_RESULT = T2.CODE  ");
		sqlStr.append(" LEFT JOIN T_CO_ITEM T3 ON T3.ID=T.ITEM_CODE_ID  ");
		sqlStr.append(" LEFT JOIN T_CO_SUPPLIER T4 ON T4.ID=T.SUPPLIER_ID  ");
		sqlStr.append(" LEFT JOIN SY_DICT_VAL T5 ON  T5.DICT_CODE='QM_DOC_STATUS' AND T5.CODE = T.STATUS ");
		sqlStr.append(" LEFT JOIN SY_DICT_VAL T6 ON  T6.DICT_CODE='INSEPCT_GRADE' AND T6.CODE = T.INSEPCT_GRADE ");
		sqlStr.append(" LEFT JOIN T_QM_SAMPLE_CONFIG T7 ON T7.ID=T.CONFIG_ID  ");
		sqlStr.append(" LEFT JOIN SY_DICT_VAL T8 ON  T8.DICT_CODE='REVIEW_RESULT' AND T8.CODE = T.REVIEW_RESULT ");
		sqlStr.append(" LEFT JOIN SY_USER T9 ON T9.ID=T.SEND_USER ");
		sqlStr.append(" LEFT JOIN SY_DEPT T10 ON T10.ID = T.SEND_DEPT ");
		sqlStr.append(" LEFT JOIN SY_USER T11 ON T11.ID = T.CREATE_USER ");
		sqlStr.append(" LEFT JOIN T_CO_CUSTOMER T12 ON T12.ID = T.CUST_ID ");
		sqlStr.append(" WHERE T.DATA_AUTH=:DATA_AUTH   ");
		params.put("DATA_AUTH", dataAuth);
		sqlStr.append(" AND T.ID=:DOC_ID   ");
		params.put("DOC_ID", docId);
		sqlStr.append(" AND T.TEST_STEP=:TEST_STEP  ");
		params.put("TEST_STEP", testStep);
		List<Map<String, Object>> list = null;
		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	 /**
     * @Description: 获取母本信息
     * @Param: docId 检验单ID号
     * @Param: dataAuth 组织机构
     * @Param: itemSn 物料SN
     * @Author: wzy
     * @ChangeLog: 2020-8-13 wzy 创建方法 2021-9-23 wzy 过滤掉未检验的数据
     */
    public static List<Map<String, Object>> getParentInfo(String docId, String dataAuth, String itemSn, String status) {
    	DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String dbtype = daoSupport.getDbType().getName();
        String sql = "";
        if (dbtype.equals("pg")) {
            sql = " SELECT  row_number() over() as rownum , ";
        } else {
            sql = " SELECT ROWNUM, ";
        }
        Map<String, String> map = MapKit.newHashMap();
        sql += "  T.ID,T.ITEM_SN,T.ITEM_QTY,T.TEST_QTY,T.LOSS_QTY,T.ERROR_QTY,"
                + " T.TEST_RESULT,T1.VALUE AS TEST_RESULT_NAME, T2.NAME AS TEST_USER, "
                + " TO_CHAR(T.TEST_TIME,'YYYY-MM-DD HH24:MI:SS') AS TEST_TIME,T.MEMO,T3.VR_VALUE,T5.ITEM_CODE,\n" + 
                "	T5.ITEM_NAME,\n" + 
                "	T5.ITEM_SPEC,"
                + " T.SAMPLING_FLAG,T.SAMPLING_QTY " + " FROM T_QM_INSPECT_PARENT_INFO T "
                + " LEFT JOIN SY_DICT_VAL T1 " + " ON T.TEST_RESULT = T1.CODE AND T1.DICT_CODE='TEST_RESULT' "
                + " LEFT JOIN SY_USER T2 " + " ON T2.ID = T.TEST_USER " + " LEFT JOIN T_SYS_PARAMETER_INI T3 "
                + " ON 1=1 AND T3.VR_CLASS = 'QM007' AND T.DATA_AUTH=T3.DATA_AUTH 	LEFT JOIN T_QM_INSPECT_INFO T4 ON T4.ID = T.DOC_ID \n" + 
                "	LEFT JOIN T_CO_ITEM T5 ON T4.ITEM_CODE_ID = T5.ID  "
                + " WHERE T.DOC_ID=:docId AND T.DATA_AUTH=:dataAuth ";
        map.put("docId", docId);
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
        list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
        return list;
    }

}
