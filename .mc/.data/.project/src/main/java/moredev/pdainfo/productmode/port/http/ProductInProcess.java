
package moredev.pdainfo.productmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.PagingUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 在制产品查询
 * @author 李长斌
 * 2024-06-14
 */
public class ProductInProcess implements IHttpService<Object> {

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
		// 产品SN
		String proSn = context.getRequest().getParameter("proSn");
		// 产品料号
		String itemCode = context.getRequest().getParameter("itemCode");
		// 车间名称
		String workShopName = context.getRequest().getParameter("workShopName");
		// 线体名称
		String lineName = context.getRequest().getParameter("lineName");
		// 工序
		String groupCode = context.getRequest().getParameter("groupCode");
		// 当前页条数
		String pageSize = context.getRequest().getParameter("pageSize");
		// 分页指引 第一次为空 ""
		String index = context.getRequest().getParameter("index");
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空", languageType));
		}

		Pager pager = new Pager();
		pager.setLimit(StrKit.toInt(index, 0));
		pager.setPageNo(StrKit.toInt(pageSize, 0));
		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);

		List<Map<String, Object>> list = getProductInProcessList(proSn,itemCode,workShopName,lineName,groupCode,dataAuth,queryPager) ;
		if (list==null || list.size()==0) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("列表无数据", languageType));
		}
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		HttpServletRequest request = context.getRequest();
		String requestInfo=CommonMethod.paramsString(request);
		return Result.success(map);
	}
	
	/**
	  * 获取工序过站详情列表
	 * @param proSn 产品SN
	 * @param itemCode 产品料号
	 * @param workShopName 车间名称
	 * @param lineName 线体名称
	 * @param groupCode 工序
	 * @param dataAuth 组织机构
	 * @param queryPager
	 * @return
	 */
	public List<Map<String, Object>> getProductInProcessList(String proSn,String itemCode,String workShopName,String lineName, String groupCode,String dataAuth, PagingUtils queryPager) {
		
			List<Map<String, Object>> list = new ArrayList<Map<String,Object>>();
			Map<String, String> params = new HashMap<String, String>();

			StringBuffer sql = new StringBuffer();
			sql.append(
					"  SELECT\n" + 
					"	T.PRO_SN,--产品SN\n" + 
					"	T9.ITEM_CODE AS MODEL_CODE,--产品料号\n" + 
					"	T9.ITEM_NAME,--产品名称\n" + 
					"	T9.ITEM_SPEC,--产品规格\n" + 
					"	T8.MODEL_VER,--产品版本\n" + 
					"	T.GROUP_CODE,--工序\n" + 
					"	T.PRO_QTY,--数量\n" + 
					"	T10.PROJECT_NO,--工单\n" + 
					"	T.MO_NUMBER,--制令单\n" + 
					"	T4.AREA_NAME AS LINE_NAME,--线体\n" + 
					"	T5.AREA_NAME AS WORKSHOP_NAME,--车间\n" + 
					"	T6.GROUP_NAME --工序名称\n" + 
					"FROM\n" + 
					"	T_WIP_DETAIL T\n" + 
					"	LEFT JOIN T_CO_AREA T3 ON T3.ID = T.WORK_STATIONID \n" + 
					"	AND T3.DATA_AUTH = T.DATA_AUTH\n" + 
					"	LEFT JOIN T_CO_AREA T4 ON T3.PARENT_ID = T4.ID \n" + 
					"	AND T4.DATA_AUTH = T3.DATA_AUTH\n" + 
					"	LEFT JOIN T_CO_AREA T5 ON T4.PARENT_ID = T5.ID \n" + 
					"	AND T5.DATA_AUTH = T4.DATA_AUTH\n" + 
					"	LEFT JOIN T_CO_GROUP T6 ON T6.GROUP_CODE = T.GROUP_CODE \n" + 
					"	AND T6.DATA_AUTH = T.DATA_AUTH\n" + 
					"	LEFT JOIN T_CO_BOM T8 ON T8.ID = T.MODEL_CODE_ID\n" + 
					"	LEFT JOIN T_CO_ITEM T9 ON T8.ITEM_CODE_ID = T9.ID\n" + 
					"	LEFT JOIN T_PM_PROJECT_BASE T10 ON T10.ID = T.PROJECT_ID \n" );
			sql.append("WHERE T.DATA_AUTH =:DATA_AUTH \n" );
			params.put("DATA_AUTH", dataAuth);
			if (!StrKit.isEmpty(proSn)) {
				sql.append("AND T.PRO_SN LIKE '%' || :PRO_SN || '%' \n" ); 
				params.put("PRO_SN", proSn);
			}
			
			if (!StrKit.isEmpty(itemCode)) {
				sql.append(" AND T9.ITEM_CODE LIKE '%' || :ITEM_CODE || '%' \n" );
				params.put("ITEM_CODE", itemCode);
			}
			
			if (!StrKit.isEmpty(workShopName)) {
				sql.append(" AND T5.AREA_NAME LIKE '%' || :AREA_NAME || '%' \n" );
				params.put("AREA_NAME", workShopName);
			}
			
			if (!StrKit.isEmpty(lineName)) {
				sql.append("  AND T4.AREA_NAME LIKE '%' || :LINE_NAME || '%' \n" );
				params.put("LINE_NAME", lineName);
			}
			
			if (!StrKit.isEmpty(groupCode)) {
				sql.append(" AND T6.GROUP_NAME LIKE '%' || :GROUP_NAME || '%' \n" );
				params.put("GROUP_NAME", groupCode);
			}
			sql.append(" ORDER BY T.IN_TIME ASC \n" );
				queryPager.setSql(sql.toString());
				queryPager.setParaMap(params);
				list = queryPager.queryInfoList();
			list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
			return list;
	}
}