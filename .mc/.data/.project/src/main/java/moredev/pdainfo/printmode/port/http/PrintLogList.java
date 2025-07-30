
package moredev.pdainfo.printmode.port.http;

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

import javax.servlet.http.HttpServletRequest;

import com.google.gson.Gson;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 打印日志查询界面 / 查询接口
 * 
 * @author 李长斌 2023-05-09
 */
public class PrintLogList implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		HttpServletRequest request = context.getRequest();
		String requestInfo = CommonMethod.paramsString(request);
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 用户ID
		String userId = context.getRequest().getParameter("userId");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 当前页条数
		String pageSize = context.getRequest().getParameter("pageSize");
		// 分页指引 第一次为空 ""
		String index = context.getRequest().getParameter("index");
		// 物料SN
		String itemSn = context.getRequest().getParameter("itemSn");
		// 打印人
		String printUser = context.getRequest().getParameter("printPeople");
		// 打印类型
		String printType = context.getRequest().getParameter("printType");
		
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户名不能为空",languageType));
		}

		
		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空",languageType));
		}

		if (StrKit.isEmpty(pageSize)) {
			pageSize = "20";
		}

		Pager pager = new Pager();
		pager.setLimit(StrKit.toInt(index, 0));
		pager.setPageNo(StrKit.toInt(pageSize, 0));
		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);

		List<Map<String, Object>> list = getPrintLogList(itemSn,printType,printUser, dataAuth, index, pageSize, queryPager);
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		CommonMethod.addPostLog(userId, dataAuth, url, ip, port, requestInfo, new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}

	/**
	 * 打印日志查询界面/查询接口
	 * 
	 * @param itemSn  物料SN
	 * @param printType  打印类型
	 * @param printUser  打印人
	 * @param dataAuth
	 * @param index
	 * @param pageSize
	 * @param queryPager
	 * @return
	 */

	public List<Map<String, Object>> getPrintLogList(String itemSn,String printType,String printUser,String dataAuth, String index, String pageSize,
			PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		StringBuffer sqlStr = new StringBuffer();

		sqlStr.append(" SELECT T1.ID,T8.VALUE AS PRINT_TYPE_NAME ,\r\n" + "       T1.CREATE_USER,\r\n"
				+ "       T1.CREATE_TIME,\r\n" + "       T7.NAME CREATE_USER_NAME,\r\n" + "       T1.DATA_AUTH,\r\n"
				+ "       T6.NAME DATA_AUTH_NAME,\r\n" + "       T1.ITEM_QTY,\r\n" + "       T1.ITEM_SN,\r\n"
				+ "       T1.MEMO,\r\n" + "       T1.PRINT_CONTEENT,\r\n" + "       T1.PRINT_SOURCE,\r\n"
				+ "       T1.PRINT_TYPE,\r\n" + "       T1.TEMPLATE_ID,\r\n" + "       T2.ITEM_QTY_NEW,\r\n"
				+ "       T2.ITEM_QTY_OLD,\r\n" + "       T2.ITEM_SN_NEW,\r\n" + "       T2.ITEM_SN_OLD,\r\n"
				+ "       T2.SPLIT_SOURCE,\r\n" + "       T3.OPERATE_TYPE,\r\n" + "       T4.ITEM_CODE,\r\n"
				+ "       T4.ITEM_NAME,\r\n" + "       T4.ITEM_SPEC,\r\n" + "       T5.LABEL_NAME      \r\n"
				+ "  FROM T_CO_PRINT_LOG T1\r\n" + "  LEFT JOIN T_CO_ITEM_SPLIT_INFO T2\r\n"
				+ "    ON T2.ID = T1.ID\r\n" + "   AND T2.DATA_AUTH = T1.DATA_AUTH\r\n"
				+ "  LEFT JOIN T_CO_ITEM_SN_LOG T3\r\n" + "    ON T3.ID = T1.ID\r\n"
				+ "   AND T3.DATA_AUTH = T1.DATA_AUTH\r\n" + "  LEFT JOIN T_CO_ITEM T4\r\n"
				+ "    ON T3.ITEM_CODE = T4.ITEM_CODE\r\n" + "   AND T4.DATA_AUTH = T3.DATA_AUTH\r\n"
				+ "  LEFT JOIN T_CO_LABEL_TEMPLATE T5\r\n" + "    ON T1.TEMPLATE_ID = T5.ID\r\n"
				+ "   LEFT JOIN SY_DEPT T6\r\n" + "   ON T6.ID=T1.DATA_AUTH\r\n" + "  LEFT JOIN SY_USER T7\r\n"
				+ "  ON T7.ID=T1.CREATE_USER LEFT JOIN SY_DICT_VAL T8 ON T1.PRINT_TYPE=T8.CODE AND T8.DICT_CODE='PRINT_TYPE' WHERE T1.DATA_AUTH=:DATA_AUTH ");
		Map<String, String> params = new HashMap<String, String>();
		params.put("DATA_AUTH", dataAuth);
		if (StrKit.isNotEmpty(itemSn)) {
			sqlStr.append(" AND T1.ITEM_SN LIKE  '%' || :ITEM_SN || '%'  ");
			params.put("ITEM_SN", itemSn);
		}
		if (StrKit.isNotEmpty(printType)) {
			sqlStr.append(" AND T1.PRINT_TYPE=:PRINT_TYPE  ");
			params.put("PRINT_TYPE", printType);
		}
		if (StrKit.isNotEmpty(printUser)) {
			sqlStr.append(" AND T7.NAME LIKE  '%' || :PRINTER || '%'  ");
			params.put("PRINTER", printUser);
		}
		sqlStr.append("   ORDER BY T1.CREATE_TIME DESC");

		List<Map<String, Object>> list = null;

		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}