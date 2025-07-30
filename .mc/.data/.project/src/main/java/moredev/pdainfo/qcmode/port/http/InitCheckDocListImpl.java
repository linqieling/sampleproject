
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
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
  * 获取首检检验列表数据
 * @author 李长斌
 * 2024-10-23
 */
public class InitCheckDocListImpl implements IHttpService<Object> {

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
		// 用户ID
		String userId = context.getRequest().getParameter("userId");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
				
		// 检验单号/料号/制令单号
		String docNo = context.getRequest().getParameter("queryParam");
		// 单据状态
		String docStatus = context.getRequest().getParameter("status");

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

		List<Map<String, Object>> list = getInitCheckDocList(docNo, docStatus, dataAuth, queryPager);
		for (int i = 0; i < list.size(); i++) {
			Map<String, Object> itemMap=list.get(i);
			//获取抽检产品信息
			List<Map<String, Object>> proList =getTestProInfo(itemMap.get("ID").toString());
			itemMap.put("PRO_SN_QTY", proList == null ? 0 : proList.size());
		}
		
		
		HashMap<String, Object> map = new HashMap<String, Object>(16);
		DataBaseUtils dBaseUtils = new DataBaseUtils();
		
		//单据状态列表
		List<Map<String, Object>> statusList = dBaseUtils.getDictList("FAI_STATUS_TYPE");
		map.put("statusList", statusList);
		map.put("contents", list);
		CommonMethod.addPostLog(userId, dataAuth, url, ip, port, requestInfo, new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}

	/**
	 * 获取检验列表
	 * 
	 * 
	 * @param docNo 检验单号
	 * @param docStatus 检验单状态
	 * @return
	 */
	private List<Map<String, Object>> getInitCheckDocList(String docNo,String docStatus, String dataAuth,PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				"	SELECT\n" + 
				"    T.ID,\n" + 
				"    T.DATA_AUTH,\n" + 
				"    T.ITEM_CODE_ID,\n" + 
				"    T.SCHEME_ID,\n" + 
				"    T.QC_GROUP,\n" + 
				"    T.DOC_NO,\n" + 
				"    T.TEST_RESULT,\n" + 
				"    MAX(T2.VALUE) AS TEST_RESULT_NAME,\n" + 
				"    T3.ITEM_CODE,\n" + 
				"    T3.ITEM_NAME,\n" + 
				"    MAX(T4.PRO_SN) AS PRO_SN,\n" + 
				"    MAX(T6.MODEL_VER) AS MODEL_VER,\n" + 
				"    T3.ITEM_SPEC,\n" + 
				"    T.MO_NUMBER,\n" + 
				"    MAX(T7.AREA_SN) AS AREA_SN, MAX(T7.AREA_NAME) AS AREA_NAME,\n" + 
				"    '4' TEST_STEP,\n" + 
				"    '首件检验'  TEST_STEP_NAME,\n" + 
				"    MAX(TO_CHAR(T.CREATE_TIME,'YYYY-MM-DD HH24:mm:ss')) AS CREATE_TIME,\n" + 
				"    T.DOC_STATUS,\n" + 
				"    MAX(T8.VALUE) AS DOC_STATUS_NAME,\n" + 
				"    MAX(T9.QC_QTY) AS QC_QTY\n" + 
				"FROM\n" + 
				"    T_QM_FAI_DOC_INFO T\n" + 
				"    LEFT JOIN SY_DICT_VAL T2 ON T2.DICT_CODE = 'TEST_RESULT' AND T2.CODE = T.TEST_RESULT\n" + 
				"    LEFT JOIN T_CO_ITEM T3 ON T3.ID = T.ITEM_CODE_ID\n" + 
				"    LEFT JOIN T_QM_FAI_SN_INFO T4 ON T.ID = T4.DOC_ID\n" + 
				"    LEFT JOIN T_WIP_TRACKing T5 ON T5.PRO_SN = T4.PRO_SN\n" + 
				"    LEFT JOIN T_CO_BOM T6 ON T5.MODEL_CODE_ID = T6.ID\n" + 
				"    LEFT JOIN T_CO_AREA T7 ON T.AREA_ID = T7.ID\n" + 
				"    LEFT JOIN SY_DICT_VAL T8 ON T8.DICT_CODE = 'FAI_STATUS_TYPE' AND T8.CODE = T.DOC_STATUS\n" + 
				"    LEFT JOIN T_QM_FAI_SCHEME T9 ON T9.ID = T.SCHEME_ID\n" + 
				"WHERE T.DATA_AUTH=:DATA_AUTH\n" );
		params.put("DATA_AUTH", dataAuth);
		if (!StrKit.isAllEmpty(docStatus)) {
			sqlStr.append("AND T.DOC_STATUS=:DOC_STATUS \n");
			params.put("DOC_STATUS", docStatus);
		}
		if (!StrKit.isAllEmpty(docNo)) {
			sqlStr.append("AND (T.DOC_NO LIKE '%' || :DOC_NO || '%' \n" + 
					"	OR T.MO_NUMBER LIKE '%' || :DOC_NO || '%' \n" +  
					"	OR T3.ITEM_CODE LIKE '%' || :DOC_NO || '%' )\n");
			params.put("DOC_NO", docNo);
		}
		
		sqlStr.append("GROUP BY\n" + 
				"    T.ID,\n" + 
				"    T.DATA_AUTH,\n" + 
				"    T.ITEM_CODE_ID,\n" + 
				"    T.SCHEME_ID,\n" + 
				"    T.QC_GROUP,\n" + 
				"    T.DOC_NO,\n" + 
				"    T.TEST_RESULT,\n" + 
				"    T3.ITEM_CODE,\n" + 
				"    T3.ITEM_NAME,\n" + 
				"    T.DOC_STATUS,\n" + 
				"    T3.ITEM_SPEC,\n" + 
				"    T.MO_NUMBER \n");
		
		List<Map<String, Object>> list = null;
		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
    /**
     * @return
     * @Description: 获取抽检产品信息
     * @Author: yy
     * @ChangeLog: 2021-7-22 yy 创建方法
     */
    public  List<Map<String, Object>> getTestProInfo(String dataId) {
        String sql = "SELECT " +
                " T.ID, " +
                " T.PRO_SN AS PRODUCT_SN, " +
                " T.PROJECT_NO, " +
                " T2.PROJECT_NO AS PROJECT_NUMBER, " +
                " T.QC_TIME, " +
                " T.TEST_TIME, " +
                " T.TEST_RESULT, " +
                " T.MO_NUMBER " +
                "FROM " +
                " T_QM_FAI_SN_INFO T " +
                " LEFT JOIN T_PM_PROJECT_BASE T2 ON T2.ID = T.PROJECT_NO " +
                "WHERE " +
                " T.DOC_ID = ? AND T.TEST_RESULT IS NOT NULL";
        List<Map<String, Object>> lists = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{dataId});
        lists = ServiceFacade.getDaoSupport().convertMapKey(lists, MapKeyCaseType.UPPER);
        return lists;
    }
}