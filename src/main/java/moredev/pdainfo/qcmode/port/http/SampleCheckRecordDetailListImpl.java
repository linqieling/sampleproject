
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
 * 获取样本检验记录详情列表
 * @author 李长斌
 * 2024-09-19
 */
public class SampleCheckRecordDetailListImpl implements IHttpService<Object> {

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

		List<Map<String, Object>> list = getCheckRecordDetailList(docNo, itemSn, dataAuth, queryPager);
		
		for (int i = 0; i < list.size(); i++) {
			//前端需要唯一ID 所以需要生成
			String id = IdKit.simpleUUID();
			Map<String, Object> itemMap = list.get(i);
			itemMap.put("ID", id);
		}
		
		for (int i = 0; i < list.size(); i++) {
			Map<String, Object> itemMap = list.get(i);
			if (list.get(i).get("ERROR_CODE_LIST") == null) {
				itemMap.put("ERROR_NAME_LIST", "");
				itemMap.put("ERROR_LEVEL_LIST", "");
			}else {
				//不良代码列表字符串
				String errorCodeListString = list.get(i).get("ERROR_CODE_LIST").toString();
				List<Map<String, Object>> errorCodeList=getErrorCodeNameList(errorCodeListString,dataAuth);
				if (errorCodeList!=null && errorCodeList.size()>0) {
					itemMap.put("ERROR_NAME_LIST", errorCodeList.get(0).get("ERROR_NAME"));
					itemMap.put("ERROR_LEVEL_LIST", errorCodeList.get(0).get("ERROR_LEVEL"));
				}else {
					itemMap.put("ERROR_NAME_LIST", "");
					itemMap.put("ERROR_LEVEL_LIST", "");
				}
			}
		}
		
		HashMap<String, Object> map = new HashMap<String, Object>(16);
		map.put("contents", list);
		CommonMethod.addLogForPost(url, ip, port, requestInfo,
				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}

	/**
	  * 获取样本检验记录详情列表
	 * 
	 * @param docNo    检验单号
	 * @param itemSn   物料SN
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getCheckRecordDetailList(String docNo, String itemSn,
			String dataAuth,  PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				" SELECT T.ERROR_QTY,T.ID,T2.DOC_NO,T3.VALUE AS TEST_RESULT_NAME,T.TEST_ITEM_SN,T.TEST_ITEM_NAME,T4.VALUE AS TEST_ITEM_TYPE_NAME,T5.VALUE AS TEST_RANGE_NAME,T6.VALUE AS TEST_UNIT_NAME, ");
		sqlStr.append(
				" T.MIN_VALUE,T.MAX_VALUE,T.TEST_QTY,T2.REAL_QTY,T.ERROR_CODE_NUM_LIST,T.ERROR_CODE_LIST,T.TEST_DEVICE,T7.VALUE AS TEST_WAY_NAME,T.TEST_CONTENT ");
		sqlStr.append(
				" FROM T_QM_INSPECT_ITEM_INFO T   ");
		sqlStr.append(" LEFT JOIN T_QM_INSPECT_INFO T2 ON T2.ID=T.DOC_ID  ");
		sqlStr.append(" LEFT JOIN SY_DICT_VAL T3 ON T3.DICT_CODE='TEST_RESULT' AND T.TEST_RESULT = T3.CODE ");
		sqlStr.append(" LEFT JOIN SY_DICT_VAL T4 ON T4.DICT_CODE='TEST_ITEM_TYPE' AND T.TEST_ITEM_TYPE = T4.CODE ");
		sqlStr.append(" LEFT JOIN SY_DICT_VAL T5 ON T5.DICT_CODE='TEST_RANGE' AND T.TEST_RANGE = T5.CODE ");
		sqlStr.append(" LEFT JOIN SY_DICT_VAL T6 ON T6.DICT_CODE='TEST_UNIT' AND T.TEST_UNIT = T6.CODE ");
		sqlStr.append(" LEFT JOIN SY_DICT_VAL T7 ON T7.DICT_CODE='TEST_WAY' AND T.TEST_WAY = T7.CODE ");
		sqlStr.append(" WHERE T.DATA_AUTH=:DATA_AUTH   ");
		params.put("DATA_AUTH", dataAuth);
		sqlStr.append(" AND T2.DOC_NO =:DOC_NO ");
		params.put("DOC_NO", docNo);
		sqlStr.append(" AND T.ITEM_SN =:ITEM_SN  ");
		params.put("ITEM_SN", itemSn);

		List<Map<String, Object>> list = null;
		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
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
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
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
}