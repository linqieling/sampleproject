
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
 * 获取样本检验记录列表
 * @author 李长斌
 * 2024-09-18
 */
public class SampleCheckRecordListImpl implements IHttpService<Object> {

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
		// 检验险别编码
		String testStep = context.getRequest().getParameter("testStep");
		// 关联单号
		String connectDoc = context.getRequest().getParameter("connectDocNo");
		// 物料SN
		String itemSn = context.getRequest().getParameter("itemSn");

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

		List<Map<String, Object>> list = getCheckRecordList(docNo, testStep, connectDoc, itemSn, dataAuth, queryPager);
		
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
	 * 获取样本检验记录列表
	 * 
	 * @param docNo    检验单号
	 * @param testStep 检验险别
	 * @param connectDoc   关联单号
	 * @param itemSn   物料SN
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getCheckRecordList(String docNo, String testStep, String connectDoc, String itemSn,
			String dataAuth,  PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				" SELECT T.ID,T4.DOC_NO,T5.VALUE AS TEST_STEP_NAME,T4.CONNECT_DOC,T.ITEM_SN,T6.ITEM_CODE,T3.VALUE AS TEST_STATUS_NAME, ");
		sqlStr.append(
				" T2.VALUE AS TEST_RESULT_NAME,T13.VALUE AS HANDLE_NAME,T.ITEM_QTY,T.SAMPLING_QTY,T.TEST_QTY,T.ERROR_QTY,T.LOSS_QTY, ");
		sqlStr.append(
				" T7.NAME AS SEND_USER,TO_CHAR(T4.SEND_END_TIME,'YYYY-MM-DD HH24:MI:SS') AS SEND_END_TIME,T.SAMPLING_FLAG,T8.NAME AS SAMPLING_USER,TO_CHAR(T.SAMPLING_TIME,'YYYY-MM-DD HH24:MI:SS') AS SAMPLING_TIME,T9.NAME AS SAMPLING_HO_USER ,T10.NAME AS TEST_USER ,  ");
		sqlStr.append(" TO_CHAR(T.TEST_TIME,'YYYY-MM-DD HH24:MI:SS') AS TEST_TIME,T11.NAME AS RETURN_USER ,T12.NAME AS RETURN_HO_USER,TO_CHAR(T.RETURN_TIME,'YYYY-MM-DD HH24:MI:SS') AS RETURN_TIME,AREA_NAME,T6.ITEM_NAME,T6.ITEM_SPEC  ");
		sqlStr.append(" FROM T_QM_INSPECT_PARENT_INFO T  ");
		sqlStr.append(" LEFT JOIN SY_DICT_VAL T2 ON T2.DICT_CODE='TEST_RESULT' AND T.TEST_RESULT = T2.CODE ");
		sqlStr.append(" LEFT JOIN SY_DICT_VAL T3 ON T3.DICT_CODE='TEST_FLAG' AND T.TEST_STATUS = T3.CODE ");
		sqlStr.append(" LEFT JOIN SY_DICT_VAL T13 ON T13.DICT_CODE='QM_HANDLE' AND T.HANDLE = T13.CODE ");
		sqlStr.append(" LEFT JOIN T_QM_INSPECT_INFO T4 ON T4.ID=T.DOC_ID ");
		sqlStr.append(" LEFT JOIN SY_DICT_VAL T5 ON  T5.DICT_CODE='TEST_STEP' AND T5.CODE = T4.TEST_STEP  ");
		sqlStr.append(" LEFT JOIN T_CO_ITEM T6 ON T4.ITEM_CODE_ID=T6.ID   ");
		sqlStr.append(" LEFT JOIN SY_USER T7 ON T7.ID=T4.SEND_USER   ");
		sqlStr.append(" LEFT JOIN SY_USER T8 ON T8.ID=T.SAMPLING_USER  ");
		sqlStr.append(" LEFT JOIN SY_USER T9 ON T9.ID=T.SAMPLING_HO_USER  ");
		sqlStr.append(" LEFT JOIN SY_USER T10 ON T10.ID=T.TEST_USER  ");
		sqlStr.append(" LEFT JOIN SY_USER T11 ON T11.ID=T.RETURN_USER  ");
		sqlStr.append(" LEFT JOIN SY_USER T12 ON T12.ID=T.RETURN_HO_USER  ");
		sqlStr.append(" WHERE T.DATA_AUTH=:DATA_AUTH   ");
		params.put("DATA_AUTH", dataAuth);
		if (StrKit.isNotEmpty(docNo)) {
			sqlStr.append(" AND T4.DOC_NO LIKE '%' || :DOC_NO || '%' ");
			params.put("DOC_NO", docNo);
		}
		if (StrKit.isNotEmpty(testStep)) {
			sqlStr.append(" AND T4.TEST_STEP =:TEST_STEP  ");
			params.put("TEST_STEP", testStep);
		}
		if (StrKit.isNotEmpty(connectDoc)) {
			sqlStr.append(" AND T4.CONNECT_DOC LIKE  '%' || :CONNECT_DOC || '%'  ");
			params.put("CONNECT_DOC", connectDoc);
		}
		if (StrKit.isNotEmpty(itemSn)) {
			sqlStr.append(" AND T.ITEM_SN LIKE  '%' || :ITEM_SN || '%' ");
			params.put("ITEM_SN", itemSn);
		}

		List<Map<String, Object>> list = null;
		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}