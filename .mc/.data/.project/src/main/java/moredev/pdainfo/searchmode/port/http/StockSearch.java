
package moredev.pdainfo.searchmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;

import moredev.common.cls.commonmode.PagingUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
  * 库存查询列表
 * 
 * @author lcb
 * @Date 2022年10月21日
 */
public class StockSearch implements IHttpService<Object> {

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
		// 物料料号
		String itemCode = context.getRequest().getParameter("itemCode");
		// 当前页条数
		String pageSize = context.getRequest().getParameter("pageSize");
		// 分页指引 第一次为空 ""
		String index = context.getRequest().getParameter("index");
		// 物料SN
		String itemSn = context.getRequest().getParameter("itemSn");
		// 容器SN
		String containerSn = context.getRequest().getParameter("containerSn");
		// 库位编码
		String areaCode = context.getRequest().getParameter("areaCode");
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

		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);

		List<Map<String, Object>> list = getStockSearchList(itemSn, containerSn, areaCode, itemCode, dataAuth, index, pageSize, queryPager);
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		int count = queryPager.getPageCount();
		// 单个物料信息集合
		HashMap<String, Object> itemMap = new HashMap<String, Object>();
		itemMap.put("totalRecord", count);
		
		 if(list.size()==1) {
			 if (ServiceFacade.getDaoSupport().getDbType().getName().equals("oracle")) {
                 if (StrKit.isNotEmpty(StrKit.toString(list.get(0).get("ITEM_CODE")))) {
					 itemMap.put("ITEM_CODE", list.get(0).get("ITEM_CODE").toString());
				}
				if (StrKit.isNotEmpty(StrKit.toString(list.get(0).get("ITEM_NAME")))) {
					 itemMap.put("ITEM_NAME", list.get(0).get("ITEM_NAME").toString());
				}
				if (StrKit.isNotEmpty(StrKit.toString(list.get(0).get("ITEM_SPEC")))) {
					 itemMap.put("ITEM_SPEC", list.get(0).get("ITEM_SPEC").toString());
				}
			}else {
				if (StrKit.isNotEmpty(StrKit.toString(list.get(0).get("item_code")))) {
					 itemMap.put("ITEM_CODE", list.get(0).get("item_code").toString());
				}
				if (StrKit.isNotEmpty(StrKit.toString(list.get(0).get("item_name")))) {
					 itemMap.put("ITEM_NAME", list.get(0).get("item_name").toString());
				}
				if (StrKit.isNotEmpty(StrKit.toString(list.get(0).get("item_spec")))) {
					 itemMap.put("ITEM_SPEC", list.get(0).get("item_spec").toString());
				}
			}
                
         }
		 map.put("contentmap", itemMap);
		 
		return Result.success(map);
	}
	
	/**
	  * 单据查询列表
	 * @param itemSn 物料SN
	 * @param containerSn 容器SN
	 * @param areaCode 库位编码
	 * @param itemCode 物料料号
	 * @param dataAuth 组织机构
	 * @param index    分页指引
	 * @param pageSize 当前页的条数
	 */
	public List<Map<String, Object>> getStockSearchList(String itemSn,String containerSn,String areaCode,String itemCode, String dataAuth, String index, String pageSize,
			PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>();

		StringBuffer sql = new StringBuffer();

		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			sql.append(
					"SELECT (row_number() over()) AS COL_COUNT , T.ID,T.ITEM_SN,T3.ITEM_CODE,T3.ITEM_NAME,T3.ITEM_SPEC,T2.CUSTOMER,T4.SUPPLIER_NAME,TO_CHAR(T.INSTOCK_TIME,'yyyy-MM-dd hh24:mi:ss') INSTOCK_TIME, ");
		} else {
			sql.append(
					"SELECT ROWNUM AS COL_COUNT , T.ID,T.ITEM_SN,T3.ITEM_CODE,T3.ITEM_NAME,T3.ITEM_SPEC,T2.CUSTOMER,T4.SUPPLIER_NAME,TO_CHAR(T.INSTOCK_TIME,'yyyy-MM-dd hh24:mi:ss') INSTOCK_TIME, ");
		}
		
		sql.append("T.ITEM_LOT,T.ITEM_QTY,T5.AREA_NAME WH_CODE_NAME,T6.AREA_NAME  DISTRICT_CODE_NAME, ");
		sql.append(
				"T7.AREA_NAME STORAGE_CODE_NAME,T8.VALUE QC_STATUS_NAME,T9.VALUE STATUS_NAME FROM T_WMS_STOCK_INFO T  ");
		sql.append("LEFT JOIN T_CO_CUSTOMER T2 ON T.CUST_ID=T2.ID AND T2.DATA_AUTH=T.DATA_AUTH  ");
		sql.append("LEFT JOIN T_CO_ITEM T3 ON T3.ID=T.ITEM_CODE_ID  AND T3.DATA_AUTH=T.DATA_AUTH  ");
		sql.append("LEFT JOIN T_CO_SUPPLIER T4 ON T4.ID=T.SUPPLIER_ID AND T4.DATA_AUTH=T.DATA_AUTH  ");
		sql.append("LEFT JOIN T_WMS_AREA T5 ON T5.ID=T.WH_ID AND T5.DATA_AUTH=T.DATA_AUTH  ");
		sql.append("LEFT JOIN T_WMS_AREA T6 ON T6.ID=T.DISTRICT_ID AND T6.DATA_AUTH=T.DATA_AUTH ");
		sql.append("LEFT JOIN T_WMS_AREA T7 ON T7.ID=T.STORAGE_ID AND T7.DATA_AUTH=T.DATA_AUTH ");
		sql.append("LEFT JOIN SY_DICT_VAL T8 ON T8.DICT_CODE='QC_STATUS' AND T8.CODE=T.QC_STATUS  ");
		sql.append("LEFT JOIN SY_DICT_VAL T9 ON T9.DICT_CODE='ITEM_SN_STATUS' AND T9.CODE=T.STATUS ");
		sql.append(" WHERE  T.DATA_AUTH = :dataAuth ");
		params.put("dataAuth", dataAuth);
		if (StrKit.isNotBlank(itemCode)) {
			sql.append(" AND T3.ITEM_CODE LIKE ");
			sql.append(" '%' || :ITEM_CODE || '%'  ");
			params.put("ITEM_CODE", itemCode);
		}
		
		if (StrKit.isNotBlank(itemSn)) {
			sql.append(" AND T.ITEM_SN LIKE ");
			sql.append(" '%' || :ITEM_SN || '%'  ");
			params.put("ITEM_SN", itemSn);
		}
		
		if (StrKit.isNotBlank(containerSn)) {
			sql.append(" AND (  T.PACK_FIRST LIKE '%' || :CONTAINER_SN || '%' ");
			sql.append(" OR T.PACK_SECOND LIKE '%' || :CONTAINER_SN || '%' ");
			sql.append(" OR T.PACK_THIRD LIKE '%' || :CONTAINER_SN || '%' ");
			sql.append(" OR T.PACK_FORTH LIKE '%' || :CONTAINER_SN || '%' )");
			params.put("CONTAINER_SN", containerSn);
		}
		
		if (StrKit.isNotBlank(areaCode)) {
			sql.append(" AND T7.AREA_SN = :AREA_SN ");
			params.put("AREA_SN", areaCode);
		}

		List<Map<String, Object>> list = null;

		queryPager.setSql(sql.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}