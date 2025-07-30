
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
import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.common.cls.commonmode.PagingUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 获取IQC、FQC、OQC检验列表数据
 * @author 李长斌
 * 2024-10-10
 */
public class IpadCheckDocListImpl implements IHttpService<Object> {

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
				
		// 检验单号/料号/工单号
		String docNo = context.getRequest().getParameter("queryParam");
		// 单据状态
		String docStatus = context.getRequest().getParameter("status");
		// 检测阶别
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

		List<Map<String, Object>> list = getIpadCheckDocList(docNo, docStatus,testStep, dataAuth, queryPager);
		
//		for (int i = 0; i < list.size(); i++) {
//			//前端需要唯一ID 所以需要生成
//			String id = IdKit.simpleUUID();
//			Map<String, Object> itemMap = list.get(i);
//			itemMap.put("ID", id);
//		}
		HashMap<String, Object> map = new HashMap<String, Object>(16);
		DataBaseUtils dBaseUtils = new DataBaseUtils();
		//单据状态列表
		List<Map<String, Object>> statusList = dBaseUtils.getDictList("QM_DOC_STATUS");
		map.put("statusList", statusList);
		map.put("contents", list);
		CommonMethod.addLogForPost(url, ip, port, requestInfo,
				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}

	/**
	 * 获取IQC、FQC、OQC检验列表
	 * 
	 * 
	 * @param docNo 检验单号
	 * @param docStatus 检验单状态
	 * @param testStep 检验阶别
	 * @return
	 */
	private List<Map<String, Object>> getIpadCheckDocList(String docNo,String docStatus,String testStep, String dataAuth,PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				"	SELECT \n" + 
				"T.ID,T.ID AS CHECK_ID,T.DATA_AUTH,\n" + 
				"T.DOC_NO,T.TEST_RESULT,\n" + 
				"T1.VALUE AS TEST_RESULT_NAME,--检验结果\n" + 
				"T.REVIEW_RESULT,T2.VALUE AS REVIEW_RESULT_NAME,--评审结果\n" + 
				"T3.ITEM_CODE,--物料料号\n" + 
				"T3.ITEM_NAME,--物料名称\n" + 
				"T3.ITEM_SPEC,--物料规格\n" + 
				"T4.SUPPLIER_NAME,--供应商\n" + 
				"T.TEST_STEP,T5.VALUE AS TEST_STEP_NAME,--检验阶别\n" + 
				"T.DOC_TYPE,T6.VALUE AS DOC_TYPE_NAME,--单据类型\n" + 
				"T7.VALUE AS STATUS_NAME,T.STATUS,\n" + 
				"TO_CHAR( T.CREATE_TIME, 'YYYY-MM-DD HH24:MI:SS' ) AS CREATE_TIME --创建时间\n" + 
				"FROM T_QM_INSPECT_INFO T\n" + 
				"LEFT JOIN SY_DICT_VAL T1 ON T.TEST_RESULT = T1.CODE AND T1.DICT_CODE = 'TEST_RESULT'\n" + 
				"LEFT JOIN SY_DICT_VAL T2 ON T.REVIEW_RESULT = T2.CODE AND T2.DICT_CODE = 'REVIEW_RESULT'\n" + 
				"LEFT JOIN T_CO_ITEM T3 ON T.ITEM_CODE_ID = T3.ID\n" + 
				"LEFT JOIN T_CO_SUPPLIER T4 ON T.SUPPLIER_ID = T4.ID\n" + 
				"LEFT JOIN SY_DICT_VAL T5 ON T.TEST_STEP = T5.CODE AND T5.DICT_CODE = 'TEST_STEP'\n" + 
				"LEFT JOIN SY_DICT_VAL T6 ON T.DOC_TYPE = T6.CODE AND T6.DICT_CODE = 'QM_DOC_TYPE'\n" + 
				"LEFT JOIN SY_DICT_VAL T7 ON T.STATUS = T7.CODE AND T7.DICT_CODE = 'QM_DOC_STATUS'\n" + 
				"WHERE T.DATA_AUTH=:DATA_AUTH AND T.TEST_STEP=:TEST_STEP\n");
		params.put("DATA_AUTH", dataAuth);
		params.put("TEST_STEP", testStep);
		if (!StrKit.isEmpty(docNo)) {
//			sqlStr.append("AND (T.DOC_NO=:DOC_NO OR T3.ITEM_CODE=:DOC_NO) ");
			sqlStr.append("AND (T.DOC_NO LIKE '%' || :DOC_NO || '%' \n" + 
					"	OR T3.ITEM_CODE LIKE '%' || :DOC_NO || '%'  OR T.CONNECT_DOC LIKE '%' || :DOC_NO || '%' ) \n");
			params.put("DOC_NO", docNo);
		}
		
		if (!StrKit.isEmpty(docStatus)) {
			sqlStr.append("AND T.STATUS=:STATUS");
			params.put("STATUS", docStatus);
		}
		List<Map<String, Object>> list = null;
		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}