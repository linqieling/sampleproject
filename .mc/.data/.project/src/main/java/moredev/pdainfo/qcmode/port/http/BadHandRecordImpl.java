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
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.PagingUtils;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import com.google.gson.Gson;
import com.more.buss.db.badcode.CoErrorCode;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 不良处理记录
 * 
 * @author 李长斌 2024-09-10
 */
public class BadHandRecordImpl implements IHttpService<Object> {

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
		// 处理方式
		String handlerType = context.getRequest().getParameter("handlerType");
		// 物料SN
		String itemSn = context.getRequest().getParameter("itemSN");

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

		List<Map<String, Object>> list = getBadRecordList(docNo, testStep, handlerType, itemSn, dataAuth, queryPager);
		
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
	 * 获取不良记录列表
	 * 
	 * @param docNo    检验单号
	 * @param testStep 检验险别
	 * @param handle   处理方式
	 * @param itemSn   物料SN
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getBadRecordList(String docNo, String testStep, String handle, String itemSn,
			String dataAuth,  PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				" SELECT T.ID,T1.DOC_NO,T1.TEST_STEP,T3.VALUE AS TEST_STEP_NAME, T2.TEST_ITEM_NAME, T2.TEST_RESULT,T5.VALUE AS TEST_RESULT_NAME, ");
		sqlStr.append(
				" T.ITEM_SN,T4.ITEM_CODE,T4.ITEM_NAME,T4.ITEM_SPEC,T2.ERROR_CODE,T6.ERROR_NAME,T.HANDLE,T7.VALUE AS HANDLE_NAME,T.REPLACE_SN  ");
		sqlStr.append(" FROM  T_QM_INSPECT_ERROR_INFO T  ");
		sqlStr.append(" LEFT JOIN T_QM_INSPECT_INFO T1 ON T.DOC_ID = T1.ID  ");
		sqlStr.append(" LEFT JOIN T_QM_INSPECT_ITEM_INFO T2 ON T2.DOC_ID=T1.ID ");
		sqlStr.append(" LEFT JOIN SY_DICT_VAL T3 ON  T3.DICT_CODE='TEST_STEP' AND T3.CODE = T1.TEST_STEP ");
		sqlStr.append(" LEFT JOIN T_CO_ITEM T4 ON T.ITEM_CODE_ID=T4.ID  ");
		sqlStr.append(" LEFT JOIN SY_DICT_VAL T5 ON T5.DICT_CODE='TEST_RESULT' AND T5.CODE = T2.TEST_RESULT  ");
		sqlStr.append(" LEFT JOIN T_CO_ERROR_CODE T6 ON T6.ERROR_CODE = T2.ERROR_CODE  ");
		sqlStr.append(" LEFT JOIN SY_DICT_VAL T7 ON T7.DICT_CODE='QM_HANDLE' AND T7.CODE=T.HANDLE ");
		sqlStr.append(" WHERE T.DATA_AUTH=:DATA_AUTH   ");
		params.put("DATA_AUTH", dataAuth);
		if (StrKit.isNotEmpty(docNo)) {
			sqlStr.append(" AND T1.DOC_NO LIKE '%' || :DOC_NO || '%' ");
			params.put("DOC_NO", docNo);
		}
		if (StrKit.isNotEmpty(testStep)) {
			sqlStr.append(" AND T1.TEST_STEP =:TEST_STEP  ");
			params.put("TEST_STEP", testStep);
		}
		if (StrKit.isNotEmpty(handle)) {
			sqlStr.append(" AND T.HANDLE=:HANDLE  ");
			params.put("HANDLE", handle);
		}
		if (StrKit.isNotEmpty(itemSn)) {
			sqlStr.append(" AND T.ITEM_SN LIKE  '%' || :ITEM_SN || '%' ");
			params.put("ITEM_SN", itemSn);
		}
		

		List<Map<String, Object>> list = null;
		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list.forEach(map -> {
		    String errorCodes = StrKit.toString(map.get("ERROR_CODE"));
		    if (StrKit.isNotBlank(errorCodes)) {
		        String[] errorCodeArr = errorCodes.split(",");
		        List<String> errorNames = Arrays.stream(errorCodeArr)
		            .filter(StrKit::isNotBlank) 
		            .map(errorCode -> {
		                IWrapper<CoErrorCode> wrapper = WrapperBuilder.create(CoErrorCode.class);
		                wrapper.eq(CoErrorCode::getDataAuth, dataAuth).eq(CoErrorCode::getErrorCode, errorCode);
		                CoErrorCode coErrorCode = daoSupport.queryForBean(wrapper);
		                return coErrorCode != null ? coErrorCode.getErrorName() : null;
		            })
		            .filter(Objects::nonNull) 
		            .collect(Collectors.toList()); 
		        map.put("ERROR_NAME", String.join(",", errorNames));
		    }
		});
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		
		return list;
	}
}