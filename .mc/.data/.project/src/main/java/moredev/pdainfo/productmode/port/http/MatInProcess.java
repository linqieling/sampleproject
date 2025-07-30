
package moredev.pdainfo.productmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.PagingUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 在制物料查询
 * @author 李长斌
 * 2024-06-25
 */
public class MatInProcess implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		MessageSource source=ServiceFacade.getMessageSource();
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 当前IP
		String currentIp = context.getRequest().getParameter("custRequestIp");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 物料SN
		String itemSn = context.getRequest().getParameter("itemSn");
		// 物料料号
		String itemCode = context.getRequest().getParameter("itemCode");
		// 出库单号
		String outDoc = context.getRequest().getParameter("outDoc");
		// 当前页条数
		String pageSize = context.getRequest().getParameter("pageSize");
		// 分页指引 第一次为空 ""
		String index = context.getRequest().getParameter("index");
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
		}

		Pager pager = new Pager();
		pager.setLimit(StrKit.toInt(index, 0));
		pager.setPageNo(StrKit.toInt(pageSize, 0));
		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);

		List<Map<String, Object>> list = getMatInProcessList(itemSn,itemCode,outDoc,dataAuth,queryPager) ;
		if (list==null || list.size()==0) {
			return Result.success("列表无数据");
		}
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		return Result.success(map);
	}
	
	/**
	 * 获取在制物料查询列表
	 * @param itemSn 物料SN
	 * @param itemCode 物料料号
	 * @param outDoc 出库单号
	 * @param dataAuth 组织机构
	 * @param queryPager
	 * @return
	 */
	public List<Map<String, Object>> getMatInProcessList(String itemSn,String itemCode,String outDoc,String dataAuth, PagingUtils queryPager) {
		
			List<Map<String, Object>> list = null;
			Map<String, String> params = new HashMap<String, String>();

			StringBuffer sql = new StringBuffer();
			if(ServiceFacade.getDaoSupport().getDbType().getName().equals("pg") ||
					ServiceFacade.getDaoSupport().getDbType().getName().equals("dm")) {
				sql.append(
						"SELECT\n" + 
						"	T1.ITEM_SN,\n" + 
						"	T6.ITEM_NAME,\n" + 
						"	T6.ITEM_CODE,\n" + 
						"	T6.ITEM_SPEC,\n" + 
						"	T1.ITEM_QTY,\n" + 
						"	T1.DATA_AUTH,\n" + 
						"	T9.SUPPLIER_NAME,\n" + 
						"	T1.ITEM_LOT,\n" + 
						"	T1.IS_NO_USED,\n" + 
						"	T1.ITEM_CODE_ID,\n" + 
						"	T1.OUT_DOC,\n" + 
						"	T1.SUPPLIER_ID,\n" + 
						"	T1.INVALID_DATE,\n" + 
						"	T1.CREATE_USER,\n" + 
						"	TO_CHAR(T1.CREATE_TIME,'YYYY-MM-DD HH:mm:ss') AS CREATE_TIME,\n" + 
						"	T1.EDIT_USER,\n" + 
						"	T1.EDIT_TIME,\n" + 
						"	T1.STATUS,\n" + 
						"	COALESCE(T5.PARENT_ID, T8.FACTORY_FLOOR_ID) AS PARENT_ID,\n" + 
						"  COALESCE(T2.PROJECT_ID, T8.ID) AS PROJECT_ID,\n" + 
						"CASE\n" + 
						"  WHEN T7.MO_NUMBER IS NOT NULL  \n" + 
						"	THEN T7.MO_NUMBER\n" + 
						"	WHEN T4.PICK_DOC_TYPE  = '4' \n" + 
						"	THEN NULL ELSE T1.MO_NUMBER \n" + 
						"	END MO_NUMBER,\n" + 
						"CASE\n" + 
						"	WHEN T7.PROJECT_NO IS NOT NULL  \n" + 
						"	THEN T7.PROJECT_NO\n" + 
						"	WHEN T4.PICK_DOC_TYPE = '4' \n" + 
						"	THEN T1.MO_NUMBER ELSE T3.PROJECT_NO \n" + 
						"	END PROJECT_NO \n" + 
						"FROM\n" + 
						"	T_MID_SPOT_ITEM_INFO T1\n" + 
						"	LEFT JOIN T_PM_MO_BASE T2 ON T1.MO_NUMBER = T2.MO_NUMBER\n" + 
						"	LEFT JOIN T_PM_PROJECT_BASE T3 ON T2.PROJECT_ID = T3.ID\n" + 
						"	LEFT JOIN T_WMS_OUTSTOCK_DOC T4 ON T1.OUT_DOC = T4.DOC_NO\n" + 
						"	LEFT JOIN T_CO_AREA T5 ON T2.AREA_ID = T5.ID\n" + 
						"	LEFT JOIN T_CO_ITEM T6 ON T1.ITEM_CODE_ID = T6.ID\n" + 
						"	LEFT JOIN (SELECT T11.MAIN_ID,\n" + 
						"											STRING_AGG(T11.MO_NUMBER, ',' ORDER BY T11.MO_NUMBER) AS MO_NUMBER,\n" + 
						"											STRING_AGG(DISTINCT T11.PROJECT_NO, ',' ORDER BY T11.PROJECT_NO) AS PROJECT_NO\n" + 
						"								FROM (SELECT\n" + 
						"									T8.MAIN_ID,\n" + 
						"									T8.MO_NUMBER,\n" + 
						"									COALESCE(T8.PROJECT_NO, T10.PROJECT_NO) AS PROJECT_NO \n" + 
						"								FROM\n" + 
						"									T_MID_SPOT_ITEM_DETAILS T8\n" + 
						"									LEFT JOIN T_PM_MO_BASE T9 ON T8.MO_NUMBER = T9.MO_NUMBER \n" + 
						"									AND T8.DATA_AUTH = T9.DATA_AUTH\n" + 
						"									LEFT JOIN T_PM_PROJECT_BASE T10 ON T9.PROJECT_ID = T10.ID \n" + 
						"								) T11\n" + 
						"								GROUP BY\n" + 
						"									T11.MAIN_ID) T7 \n" + 
						"ON T1.ID = T7.MAIN_ID \n" + 
						"LEFT JOIN T_PM_PROJECT_BASE T8 ON T1.MO_NUMBER = T8.PROJECT_NO \n" + 
						"	AND T1.DATA_AUTH = T8.DATA_AUTH\n" + 
						"	LEFT JOIN T_CO_SUPPLIER T9 ON T1.SUPPLIER_ID = T9.ID \n" + 
						"WHERE T1.DATA_AUTH = :DATA_AUTH\n");  
			}else {
				sql.append(
						"SELECT\n" + 
						"    T1.ITEM_SN,\n" + 
						"    T6.ITEM_NAME,\n" + 
						"    T6.ITEM_CODE,\n" + 
						"    T6.ITEM_SPEC,\n" + 
						"    T1.ITEM_QTY,\n" + 
						"    T1.DATA_AUTH,\n" + 
						"    T9.SUPPLIER_NAME,\n" + 
						"    T1.ITEM_LOT,\n" + 
						"    T1.IS_NO_USED,\n" + 
						"    T1.ITEM_CODE_ID,\n" + 
						"    T1.OUT_DOC,\n" + 
						"    T1.SUPPLIER_ID,\n" + 
						"    T1.INVALID_DATE,\n" + 
						"    T1.CREATE_USER,\n" + 
						"    TO_CHAR(T1.CREATE_TIME,'YYYY-MM-DD HH:mm:ss') AS CREATE_TIME,\n" + 
						"    T1.EDIT_USER,\n" + 
						"    T1.EDIT_TIME,\n" + 
						"    T1.STATUS,\n" + 
						"    COALESCE(T5.PARENT_ID, T8.FACTORY_FLOOR_ID) AS PARENT_ID,\n" + 
						"    COALESCE(T2.PROJECT_ID, T8.ID) AS PROJECT_ID,\n" + 
						"    CASE\n" + 
						"        WHEN T7.MO_NUMBER IS NOT NULL  \n" + 
						"        THEN T7.MO_NUMBER\n" + 
						"        WHEN T4.PICK_DOC_TYPE  = '4' \n" + 
						"        THEN NULL ELSE T1.MO_NUMBER \n" + 
						"    END MO_NUMBER,\n" + 
						"    CASE\n" + 
						"        WHEN T7.PROJECT_NO IS NOT NULL  \n" + 
						"        THEN T7.PROJECT_NO\n" + 
						"        WHEN T4.PICK_DOC_TYPE = '4' \n" + 
						"        THEN T1.MO_NUMBER ELSE T3.PROJECT_NO \n" + 
						"    END PROJECT_NO \n" + 
						"FROM\n" + 
						"    T_MID_SPOT_ITEM_INFO T1\n" + 
						"    LEFT JOIN T_PM_MO_BASE T2 ON T1.MO_NUMBER = T2.MO_NUMBER\n" + 
						"    LEFT JOIN T_PM_PROJECT_BASE T3 ON T2.PROJECT_ID = T3.ID\n" + 
						"    LEFT JOIN T_WMS_OUTSTOCK_DOC T4 ON T1.OUT_DOC = T4.DOC_NO\n" + 
						"    LEFT JOIN T_CO_AREA T5 ON T2.AREA_ID = T5.ID\n" + 
						"    LEFT JOIN T_CO_ITEM T6 ON T1.ITEM_CODE_ID = T6.ID\n" + 
						"    LEFT JOIN (\n" + 
						"        SELECT\n" + 
						"            T11.MAIN_ID,\n" + 
						"            LISTAGG(T11.MO_NUMBER, ',') WITHIN GROUP (ORDER BY T11.MO_NUMBER) AS MO_NUMBER,\n" + 
						"            LISTAGG(T11.PROJECT_NO, ',') WITHIN GROUP (ORDER BY T11.PROJECT_NO) AS PROJECT_NO\n" + 
						"        FROM\n" + 
						"            (SELECT\n" + 
						"    T8.MAIN_ID,\n" + 
						"    T8.MO_NUMBER,\n" + 
						"    COALESCE(T8.PROJECT_NO, T10.PROJECT_NO) AS PROJECT_NO \n" + 
						"FROM\n" + 
						"    T_MID_SPOT_ITEM_DETAILS T8\n" + 
						"    LEFT JOIN T_PM_MO_BASE T9 ON T8.MO_NUMBER = T9.MO_NUMBER \n" + 
						"    AND T8.DATA_AUTH = T9.DATA_AUTH\n" + 
						"    LEFT JOIN T_PM_PROJECT_BASE T10 ON T9.PROJECT_ID = T10.ID \n" + 
						"GROUP BY\n" + 
						"    T8.MAIN_ID,\n" + 
						"    T8.MO_NUMBER,\n" + 
						"    COALESCE(T8.PROJECT_NO, T10.PROJECT_NO)) T11 \n" + 
						"        GROUP BY\n" + 
						"            T11.MAIN_ID\n" + 
						"    ) T7 ON T1.ID = T7.MAIN_ID \n" + 
						"    LEFT JOIN T_PM_PROJECT_BASE T8 ON T1.MO_NUMBER = T8.PROJECT_NO \n" + 
						"    AND T1.DATA_AUTH = T8.DATA_AUTH\n" + 
						"    LEFT JOIN T_CO_SUPPLIER T9 ON T1.SUPPLIER_ID = T9.ID\n" + 
						"WHERE T1.DATA_AUTH = :DATA_AUTH\n");    
			}
			
					
					if (!StrKit.isEmpty(itemSn)) {
						sql.append(" AND T1.ITEM_SN LIKE '%' || :ITEM_SN || '%'  \n");
						params.put("ITEM_SN", itemSn);
					}
					if (!StrKit.isEmpty(itemCode)) {
						sql.append("AND T6.ITEM_CODE LIKE '%' || :ITEM_CODE || '%'   \n");
						params.put("ITEM_CODE", itemCode);
					}
					if (!StrKit.isEmpty(outDoc)) {
						sql.append("AND T1.OUT_DOC LIKE '%' || :OUT_DOC || '%' \n");
						params.put("OUT_DOC", outDoc);
					}
				params.put("DATA_AUTH", dataAuth);
				queryPager.setSql(sql.toString());
				queryPager.setParaMap(params);
				list = queryPager.queryInfoList();
			list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
			return list;
	}
}