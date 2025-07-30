
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.IdKit;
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
 * 获取检验单信息列表
 * @author 李长斌
 * 2024-09-19
 */
public class CheckInfoListImpl implements IHttpService<Object> {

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
				
		// 检验单号
		String docNo = context.getRequest().getParameter("docNo");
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

		List<Map<String, Object>> list = getCheckInfoList(docNo, testStep, dataAuth, queryPager);
		
		for (int i = 0; i < list.size(); i++) {
			//前端需要唯一ID 所以需要生成
			String id = IdKit.simpleUUID();
			Map<String, Object> itemMap = list.get(i);
			itemMap.put("ID", id);
		}
		
		HashMap<String, Object> map = new HashMap<String, Object>(16);
		map.put("contents", list);
		CommonMethod.addLogForPost(url, ip, port, requestInfo,
				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}

	/**
	 * 获取检验单信息列表
	 * 
	 * @param docNo    检验单号
	 * @param testStep   检验阶别
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getCheckInfoList(String docNo, String testStep,
			String dataAuth,  PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		//StringBuffer sqlStr = new StringBuffer();
		String sqlStr ="SELECT ID, DOC_ID, DOC_NO, TEST_STEP_NAME, STATUS_NAME, TEST_RESULT_NAME,TEST_STEP,DATA_AUTH\n" + 
				"  FROM (SELECT T.ID,\n" + 
				"               T.ID     AS DOC_ID,\n" + 
				"               T.DOC_NO,\n" + 
				"               T2.VALUE AS TEST_STEP_NAME,\n" + 
				"               T3.VALUE AS STATUS_NAME,\n" + 
				"               T4.VALUE AS TEST_RESULT_NAME,\n" + 
				"               T.TEST_STEP,T.DATA_AUTH\n" + 
				"          FROM T_QM_INSPECT_INFO T\n" + 
				"          LEFT JOIN SY_DICT_VAL T2\n" + 
				"            ON T2.DICT_CODE = 'TEST_STEP'\n" + 
				"           AND T2.CODE = T.TEST_STEP\n" + 
				"          LEFT JOIN SY_DICT_VAL T3\n" + 
				"            ON T3.DICT_CODE = 'QM_DOC_STATUS'\n" + 
				"           AND T3.CODE = T.STATUS\n" + 
				"          LEFT JOIN SY_DICT_VAL T4\n" + 
				"            ON T4.DICT_CODE = 'TEST_RESULT'\n" + 
				"           AND T.TEST_RESULT = T4.CODE\n" + 
				"        UNION ALL\n" + 
				"        SELECT T.ID,\n" + 
				"               T.ID AS DOC_ID,\n" + 
				"               T.DOC_NO,\n" + 
				"               '首件检验' AS TEST_STEP_NAME,\n" + 
				"               T3.VALUE AS STATUS_NAME,\n" + 
				"               T4.VALUE AS TEST_RESULT_NAME,\n" + 
				"               '4' AS TEST_STEP,T.DATA_AUTH\n" + 
				"          FROM T_QM_FAI_DOC_INFO T\n" + 
				"          LEFT JOIN SY_DICT_VAL T3\n" + 
				"            ON T3.DICT_CODE = 'FAI_STATUS_TYPE'\n" + 
				"           AND T3.CODE = T.DOC_STATUS\n" + 
				"          LEFT JOIN SY_DICT_VAL T4\n" + 
				"            ON T4.DICT_CODE = 'TEST_RESULT'\n" + 
				"           AND T.TEST_RESULT = T4.CODE) T  WHERE T.DATA_AUTH=:DATA_AUTH  ";
		params.put("DATA_AUTH", dataAuth);
		if (StrKit.isNotEmpty(docNo)) {
			sqlStr += " AND T.DOC_NO LIKE  '%' || :DOC_NO || '%'  ";
			params.put("DOC_NO", docNo);
		}
		if (StrKit.isNotEmpty(testStep)) {
			sqlStr +=  " AND T.TEST_STEP =:TEST_STEP " ;
			params.put("TEST_STEP", testStep);
		}
		List<Map<String, Object>> list = null;
		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
}