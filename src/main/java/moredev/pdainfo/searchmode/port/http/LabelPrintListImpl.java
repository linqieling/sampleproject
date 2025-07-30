
package moredev.pdainfo.searchmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.PagingUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 原材料标签打印记录列表
 * 
 * @author 李长斌 2025-03-27
 */
public class LabelPrintListImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 当前IP
		String currentIp = context.getRequest().getParameter("custRequestIp");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 单据号
		String docNo = context.getRequest().getParameter("docNo");
		// 物料SN
		String itemSn = context.getRequest().getParameter("itemSn");
		// 物料ID
		String itemCodeId = context.getRequest().getParameter("itemCodeId");
		// 打印人
		String printUser = context.getRequest().getParameter("printUser");
		// 当前页条数
		String pageSize = context.getRequest().getParameter("pageSize");
		// 分页指引 第一次为空 ""
		String index = context.getRequest().getParameter("index");
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户名不能为空"));
		}

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空"));
		}

		if (StrKit.isEmpty(pageSize)) {
			pageSize = "20";
		}

		Pager pager = new Pager();
		pager.setLimit(StrKit.toInt(index, 0));
		pager.setPageNo(StrKit.toInt(pageSize, 0));
		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);

		List<Map<String, Object>> list = getLabelPrintList(itemSn, docNo, itemCodeId, printUser, dataAuth, queryPager);
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		int count = queryPager.getPageCount();
		// 数量集合
		HashMap<String, Object> countMap = new HashMap<String, Object>();
		countMap.put("totalRecord", count);
		map.put("contentmap", countMap);
		return Result.success(map);
	}

	/**
	 * 单据查询列表
	 * 
	 * @param itemSn     物料SN
	 * @param docNo      单据号
	 * @param itemCodeId 物料ID
	 * @param printUser  打印人
	 * @param dataAuth   组织机构
	 * @param index      分页指引
	 * @param pageSize   当前页的条数
	 */
	public List<Map<String, Object>> getLabelPrintList(String itemSn, String docNo, String itemCodeId, String printUser,
			String dataAuth, PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>();

		StringBuffer sqlStr = new StringBuffer();

		sqlStr.append("SELECT T.ITEM_SN,T.DOC_NO,T.ITEM_CODE,T.PRINT_USER,T1.NAME AS PRINT_USER_NAME, \n ");
		sqlStr.append(
				"T2.LABEL_NAME,T3.ITEM_NAME,T3.ITEM_SPEC,T.ITEM_QTY,TO_CHAR( T.PRINT_TIME, 'YYYY-MM-DD HH24:MI:SS' ) AS CREATE_TIME  \n ");
		sqlStr.append(" FROM T_WMS_RECEIVE_PRINT_INFO T  ");
		sqlStr.append(" LEFT JOIN SY_USER T1 ON T1.ID= T.PRINT_USER ");
		sqlStr.append(" LEFT JOIN T_CO_LABEL_TEMPLATE T2 ON T2.ID=T.TEMPLATE_ID \n ");
		sqlStr.append(" LEFT JOIN T_CO_ITEM T3 ON T3.ID=T.ITEM_CODE_ID \n ");
		sqlStr.append(" WHERE T.DATA_AUTH=:DATA_AUTH  ");
		params.put("DATA_AUTH", dataAuth);

		if (StrKit.isNotEmpty(itemSn)) {
			sqlStr.append(" AND T.ITEM_SN=:ITEM_SN  ");
			params.put("ITEM_SN", itemSn);
		}

		if (StrKit.isNotEmpty(docNo)) {
			sqlStr.append(" AND T.DOC_NO=:DOC_NO ");
			params.put("DOC_NO", docNo);
		}

		if (StrKit.isNotEmpty(itemCodeId)) {
			sqlStr.append(" AND T.ITEM_CODE_ID=:ITEM_CODE_ID ");
			params.put("ITEM_CODE_ID", itemCodeId);
		}

		if (StrKit.isNotEmpty(printUser)) {
			sqlStr.append(" AND T1.NAME =:PRINT_USER ");
			params.put("PRINT_USER", printUser);
		}
		sqlStr.append(" ORDER BY T.PRINT_TIME DESC \n ");
		List<Map<String, Object>> list = null;

		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}