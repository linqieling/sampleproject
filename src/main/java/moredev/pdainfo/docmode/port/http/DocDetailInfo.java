
package moredev.pdainfo.docmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 单据作业明细单据明细信息
 * 
 * @author lcb
 * @Date 2022年10月9日
 */
public class DocDetailInfo implements IHttpService<Object> {

	private static final Logger logger = LoggerFactory.getLogger(DocList.class);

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
		// 物料料号
		String itemCode = context.getRequest().getParameter("itemCode");
		// 单据号
		String docNo = context.getRequest().getParameter("docNo");
		// 单据类型
		String docType = context.getRequest().getParameter("docType");
		// 仓库
		String wmsArea = context.getRequest().getParameter("wmsArea");
		// 单据ITEM ID
		String itemId = context.getRequest().getParameter("itemId");
		
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户名不能为空",languageType));
		}

		

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空",languageType));
		}

		// 表头结果集合
		Map<String, Object> resultMap = new LinkedHashMap<String, Object>();
		Map<String, String> headTitle = new LinkedHashMap<String, String>();
		
		resultMap.put("title", headTitle);
		DataBaseUtils dbUtil = new DataBaseUtils();
		
		List<Map<String, Object>> controlList=dbUtil.checkControlWhCode(dataAuth);
		String controlValue="0";
		if (controlList.size()>0) {
			controlValue = (String) controlList.get(0).get("VR_VALUE");
		}
		
		List<Map<String, Object>> list = getDocItemInfoList(controlValue,dataAuth, docNo, itemCode, wmsArea, docType,itemId,
				headTitle);
		
		 Iterator<Map.Entry<String, String>> entries = headTitle.entrySet().iterator();
         while(entries.hasNext()){
             Map.Entry<String, String> entry = entries.next();
             String key = entry.getKey();
             String value = entry.getValue();
             headTitle.put(key, CommonMethod.getMulLaguageString(value,languageType));
         }
		// 结果map
		Map<String, Object> map = new LinkedHashMap<String, Object>();
		map.put("contentmap", resultMap);
		map.put("contents", list);
		return Result.success(map);
	}
	
	/**
	 * 获取待处理单据的ITEM信息 controlValue 管控值 0 or 1
	 * 
	 * @return
	 */
	public List<Map<String, Object>> getDocItemInfoList(String controlValue, String dataAuth, String docNo,
			String itemCode, String wmsArea, String docType,String itemId, Map<String, String> headTitle) {
		
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();

		Map<String, String> params = new HashMap<String, String>();
		String sql = getSql(controlValue, docType, params, headTitle, dataAuth, docNo, itemCode, wmsArea,itemId);

		logger.info("DJ50详情SQL: " + sql);
		logger.info("DJ50详情参数: " + params);

		if (StrKit.isNotBlank(sql)) {
			list = daoSupport.queryForMapList(sql.toString(), params);
		}
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	private String getSql(String controlValue, String docType, Map<String, String> params,
			Map<String, String> headTitle, String dataAuth, String docNo, String itemCode, String wmsArea,String itemId) {
		StringBuffer sql = new StringBuffer();
		switch (docType) {
		// 入库
		case "DJ02":// 采购入库单
		case "DJ03":// 生产退料
		case "DJ04":// 成品客退单
		case "DJ06":// 其他入库 ,ROWNUM NUM

			sql.append(
					"SELECT T.ID,T3.ITEM_CODE,T.ITEM_SEQ,T2.AREA_NAME,T.PLAN_QTY,T.RECEIVE_QTY,T3.ITEM_NAME,T3.ITEM_SPEC ,T3.ITEM_NAME ITEM_NAME1,T3.ITEM_SPEC ITEM_SPEC1,T3.ITEM_NAME ITEM_NAME2,T3.ITEM_SPEC ITEM_SPEC2,T3.ITEM_NAME ITEM_NAME3,T3.ITEM_SPEC ITEM_SPEC3,T3.ITEM_NAME ITEM_NAME4,T3.ITEM_SPEC ITEM_SPEC4,T3.ITEM_NAME ITEM_NAME5,T3.ITEM_SPEC ITEM_SPEC5 "
					+ " FROM T_WMS_RECEIVE_ITEM T ");
			sql.append(" LEFT JOIN T_WMS_AREA T2 ON T.WH_ID=T2.ID AND T.DATA_AUTH=T2.DATA_AUTH ");
			sql.append(" LEFT JOIN T_CO_ITEM T3 ON T3.ID=T.ITEM_CODE_ID	AND T.DATA_AUTH = T3.DATA_AUTH ");
			sql.append(" LEFT JOIN T_WMS_RECEIVE_DOC T4 ON T4.ID=T.RECEIVE_DOC_ID  AND T.DATA_AUTH = T4.DATA_AUTH  ");
			sql.append(" WHERE 1=1 ");
			if (StrKit.isNotBlank(itemCode)) {
				sql.append(" AND T3.ITEM_CODE LIKE ");
				sql.append("'%'");
				sql.append("|| :itemCode");
				sql.append("|| '%'");
				params.put("itemCode", itemCode);
			}
			if (StrKit.isNotBlank(wmsArea) && controlValue.equals("1")) {
				sql.append(" AND T2.AREA_SN = :WH_CODE ");
				params.put("WH_CODE", wmsArea);
			}
			if (StrKit.isNotBlank(itemId)) {

				sql.append(" AND T.ID = :itemId ");

				params.put("itemId", itemId);

			}
			sql.append(" AND T.DATA_AUTH=:DATA_AUTH AND T4.DOC_NO=:DOC_NO ");
			//sql.append(" ORDER BY T.RECEIVE_QTY NULLS FIRST,T.ITEM_SEQ");
			sql.append(" ORDER BY T.ITEM_SEQ DESC");
			params.put("DATA_AUTH", dataAuth);
			params.put("DOC_NO", docNo);
			headTitle.put("ID", "ID");
			headTitle.put("ITEM_SEQ", "项次");
			headTitle.put("ITEM_CODE", "物料料号");
			headTitle.put("PLAN_QTY", "计划数量");
			headTitle.put("RECEIVE_QTY", "实际数量");
			headTitle.put("AREA_NAME", "仓库");
			headTitle.put("ITEM_NAME", "名称");
			headTitle.put("ITEM_SPEC", "规格");
			break;
		case "DJ05":// 完工入库单
		case "DJ07":// 完工不良入库单
			sql.append("SELECT T.ID,T5.ITEM_CODE,T.ITEM_SEQ,T2.AREA_NAME,T.PLAN_QTY,T.RECEIVE_QTY  ");
			sql.append("FROM T_WMS_RECEIVE_ITEM T   ");
			sql.append("LEFT JOIN T_WMS_AREA T2 ON T.WH_ID=T2.ID AND T.DATA_AUTH=T2.DATA_AUTH     ");
			sql.append("LEFT JOIN T_CO_BOM T4 ON T4.ID=T.MODEL_CODE_ID	AND T.DATA_AUTH = T4.DATA_AUTH  ");
			sql.append("LEFT JOIN T_CO_ITEM T5 ON T5.ID=T4.ITEM_CODE_ID	AND T.DATA_AUTH = T5.DATA_AUTH  ");
			sql.append("LEFT JOIN T_WMS_RECEIVE_DOC T6 ON T6.ID=T.RECEIVE_DOC_ID  AND T.DATA_AUTH = T6.DATA_AUTH  ");
			sql.append(" WHERE 1=1 ");

			if (StrKit.isNotBlank(itemCode)) {
				sql.append(" AND T5.ITEM_CODE LIKE ");
				sql.append("'%'");
				sql.append("|| :itemCode");
				sql.append("|| '%'");
				params.put("itemCode", itemCode);
			}
			if (StrKit.isNotBlank(wmsArea) && controlValue.equals("1")) {
				sql.append(" AND T2.AREA_SN = :WH_CODE ");
				params.put("WH_CODE", wmsArea);
			}
			if (StrKit.isNotBlank(itemId)) {

				sql.append(" AND T.ID = :itemId ");

				params.put("itemId", itemId);

			}
			sql.append(" AND T.DATA_AUTH=:DATA_AUTH AND T6.DOC_NO=:DOC_NO ");
			//sql.append(" ORDER BY T.RECEIVE_QTY NULLS FIRST,T.ITEM_SEQ");
			sql.append(" ORDER BY T.ITEM_SEQ DESC");
			params.put("DATA_AUTH", dataAuth);
			params.put("DOC_NO", docNo);
			headTitle.put("ID", "ID");
			headTitle.put("ITEM_SEQ", "项次");
			headTitle.put("ITEM_CODE", "物料料号");
			headTitle.put("PLAN_QTY", "计划数量");
			headTitle.put("RECEIVE_QTY", "实际数量");
			headTitle.put("AREA_NAME", "仓库");
			break;
		case "DJ10":// 返工出库
		case "DJ12":// 销售发货
			sql.append("SELECT T.ID,T4.ITEM_CODE,T.ITEM_SEQ,T2.AREA_NAME,T.PLAN_QTY,T.OUT_QTY RECEIVE_QTY ");
			sql.append("FROM T_WMS_OUTSTOCK_ITEM T  ");
			sql.append(" LEFT JOIN T_WMS_AREA T2 ON T.WH_ID=T2.ID AND T.DATA_AUTH=T2.DATA_AUTH   ");
			sql.append(" LEFT JOIN T_CO_BOM T3 ON T.MODEL_CODE_ID=T3.ID AND T.DATA_AUTH=T3.DATA_AUTH   ");
			sql.append(" LEFT JOIN T_CO_ITEM T4 ON T4.ID=T3.ITEM_CODE_ID	AND T.DATA_AUTH = T4.DATA_AUTH    ");
			sql.append(" WHERE 1=1 ");
			if (StrKit.isNotBlank(itemCode)) {
				sql.append(" AND T4.ITEM_CODE LIKE ");
				sql.append("'%'");
				sql.append("|| :itemCode");
				sql.append("|| '%'");
				params.put("itemCode", itemCode);
			}
			if (StrKit.isNotBlank(wmsArea) && controlValue.equals("1")) {
				sql.append(" AND T2.AREA_SN = :WH_CODE ");
				params.put("WH_CODE", wmsArea);
			}
			if (StrKit.isNotBlank(itemId)) {

				sql.append(" AND T.ID = :itemId ");

				params.put("itemId", itemId);

			}
			sql.append(" AND T.DATA_AUTH=:DATA_AUTH AND T.DOC_NO=:DOC_NO ");
//			sql.append(" ORDER BY T.OUT_QTY NULLS FIRST,T.ITEM_SEQ");
			sql.append(" ORDER BY T.ITEM_SEQ");
			params.put("DATA_AUTH", dataAuth);
			params.put("DOC_NO", docNo);
			headTitle.put("ID", "ID");
			headTitle.put("ITEM_SEQ", "项次");
			headTitle.put("ITEM_CODE", "物料料号");
			headTitle.put("PLAN_QTY", "计划数量");
			headTitle.put("RECEIVE_QTY", "实际数量");
			headTitle.put("AREA_NAME", "仓库");
			break;
		// 出库
		case "DJ11":// 生产领料
		case "DJ14":// 其他出库
		case "DJ13":// 采购退料单 ,ROWNUM SEQ
			sql.append("SELECT T.ID,T3.ITEM_CODE,T.ITEM_SEQ,T2.AREA_NAME,T.PLAN_QTY,T.OUT_QTY RECEIVE_QTY ");
			sql.append(
					"FROM T_WMS_OUTSTOCK_ITEM T LEFT JOIN T_WMS_AREA T2 ON T.WH_ID=T2.ID AND T.DATA_AUTH=T2.DATA_AUTH ");
			sql.append(" LEFT JOIN T_CO_ITEM T3 ON T3.ID=T.ITEM_CODE_ID	AND T.DATA_AUTH = T3.DATA_AUTH ");
			sql.append(" LEFT JOIN T_WMS_OUTSTOCK_DOC T4 ON T.OUTSTOCK_DOC_ID=T4.ID AND T.DATA_AUTH = T4.DATA_AUTH  ");
			sql.append(" WHERE 1=1 ");
			if (StrKit.isNotBlank(itemCode)) {
				sql.append(" AND T3.ITEM_CODE LIKE ");
				sql.append("'%'");
				sql.append("|| :itemCode");
				sql.append("|| '%'");
				params.put("itemCode", itemCode);
			}
			if (StrKit.isNotBlank(wmsArea) && controlValue.equals("1")) {
				sql.append(" AND T2.AREA_SN = :WH_CODE ");
				params.put("WH_CODE", wmsArea);
			}
			if (StrKit.isNotBlank(itemId)) {

				sql.append(" AND T.ID = :itemId ");

				params.put("itemId", itemId);

			}
			sql.append(" AND T.DATA_AUTH=:DATA_AUTH AND T4.DOC_NO=:DOC_NO ");
//			sql.append(" ORDER BY T.OUT_QTY NULLS FIRST,T.ITEM_SEQ");
			sql.append(" ORDER BY T.ITEM_SEQ DESC");
			params.put("DATA_AUTH", dataAuth);
			params.put("DOC_NO", docNo);
			headTitle.put("ID", "ID");
			headTitle.put("ITEM_SEQ", "项次");
			headTitle.put("ITEM_CODE", "物料料号");
			headTitle.put("PLAN_QTY", "计划数量");
			headTitle.put("RECEIVE_QTY", "实际数量");
			headTitle.put("AREA_NAME", "仓库");
			break;
		case "DJ15":// 调拨单 ,ROWNUM SEQ
			sql.append(
					"SELECT T.ID,T4.ITEM_CODE,T.ITEM_SEQ,T3.AREA_NAME OUT_AREA_NAME,T2.AREA_NAME IN_AREA_NAME,T.PLAN_QTY,T.RECEIVE_QTY,T.HANDOVER_QTY ");
			sql.append("FROM T_WMS_ALLOT_ITEM T ");
			sql.append("LEFT JOIN T_WMS_AREA T2 ON T.IN_WH_ID=T2.ID AND T.DATA_AUTH=T2.DATA_AUTH ");
			sql.append("LEFT JOIN T_WMS_AREA T3 ON T.OUT_WH_ID=T3.ID AND T.DATA_AUTH=T3.DATA_AUTH ");
			sql.append(" LEFT JOIN T_CO_ITEM T4 ON T4.ID=T.ITEM_CODE_ID	AND T.DATA_AUTH = T4.DATA_AUTH ");
			sql.append(" LEFT JOIN T_WMS_ALLOT_DOC T5 ON T5.ID=T.DOC_ID	AND T.DATA_AUTH = T5.DATA_AUTH  ");
			sql.append(" WHERE 1=1 ");
			if (StrKit.isNotBlank(itemCode)) {
				sql.append(" AND T4.ITEM_CODE LIKE ");
				sql.append("'%'");
				sql.append("|| :itemCode");
				sql.append("|| '%'");
				params.put("itemCode", itemCode);
			}
			// 调拨出仓库和入仓库都查
			if (StrKit.isNotBlank(wmsArea) && controlValue.equals("1")) {
				sql.append(" AND (T2.AREA_SN = :WAI_IN_WH OR T3.AREA_SN =:WAI_IN_WH) ");
				params.put("WAI_IN_WH", wmsArea);
			}
			if (StrKit.isNotBlank(itemId)) {

				sql.append(" AND T.ID = :itemId ");

				params.put("itemId", itemId);

			}
			sql.append(" AND T.DATA_AUTH=:DATA_AUTH AND T5.DOC_NO=:DOC_NO ");
//			sql.append(" ORDER BY T.RECEIVE_QTY NULLS FIRST,T.ITEM_SEQ");
			sql.append(" ORDER BY T.ITEM_SEQ");
			params.put("DATA_AUTH", dataAuth);
			params.put("DOC_NO", docNo);
			headTitle.put("ID", "ID");
			headTitle.put("ITEM_SEQ", "项次");
			headTitle.put("ITEM_CODE", "物料料号");
			headTitle.put("PLAN_QTY", "计划数量");
			headTitle.put("RECEIVE_QTY", "调出数量");
			headTitle.put("HANDOVER_QTY", "调入数量");
			headTitle.put("OUT_AREA_NAME", "调出仓库");
			headTitle.put("IN_AREA_NAME", "调入仓库");
			break;
		case "DJ18":// 报废单 ,ROWNUM SEQ
			sql.append(
					"SELECT T.ID,T4.ITEM_CODE,T.ITEM_SN,T3.AREA_NAME,T.SCRAP_QTY RECEIVE_QTY FROM T_WMS_SCRAP_DETAIL T ");
			sql.append(" LEFT JOIN T_WMS_SCRAP_DOC T2 ON T.DOC_ID=T2.ID");
			sql.append(" LEFT JOIN T_WMS_AREA T3 ON T.WH_ID=T3.ID AND T.DATA_AUTH=T3.DATA_AUTH ");
			sql.append(" LEFT JOIN T_CO_ITEM T4 ON T4.ID=T.ITEM_CODE_ID	AND T.DATA_AUTH = T4.DATA_AUTH ");
			sql.append(" WHERE 1=1 ");
			if (StrKit.isNotBlank(itemCode)) {
				sql.append(" AND T4.ITEM_CODE LIKE ");
				sql.append("'%'");
				sql.append("|| :itemCode");
				sql.append("|| '%'");
				params.put("itemCode", itemCode);
			}
			if (StrKit.isNotBlank(wmsArea) && controlValue.equals("1")) {
				sql.append(" AND T3.AREA_SN = :WH_CODE");
				params.put("WH_CODE", wmsArea);
			}
			if (StrKit.isNotBlank(itemId)) {

				sql.append(" AND T.ID = :itemId ");

				params.put("itemId", itemId);

			}
			sql.append(" AND T.DATA_AUTH=:DATA_AUTH AND T2.DOC_NO=:DOC_NO ");
			sql.append(" ORDER BY T.SCRAP_QTY NULLS FIRST");
			params.put("DATA_AUTH", dataAuth);
			params.put("DOC_NO", docNo);
			headTitle.put("ID", "ID");
			headTitle.put("ITEM_CODE", "物料料号");
			headTitle.put("ITEM_SN", "物料SN");
			headTitle.put("AREA_NAME", "仓库");
			headTitle.put("RECEIVE_QTY", "报废数量");
			break;
			case "DJ50"://销售订单 
				sql.append("SELECT " +
						"t.id, " +
						"t3.item_code, " +
						"t.item_seq AS ITEM_SEQ, " +
						"'' AS AREA_NAME, " + // 仅保留单行注释（换行后），或直接删除
						"t.plan_num AS PLAN_QTY, " +
						"t.receive_num AS RECEIVE_QTY, " +
						"t3.item_name, " +
						"t3.item_spec " +
						"FROM t_sales_order_detail t " +
						"LEFT JOIN t_sales_order t2 ON t.sales_id = t2.id AND t.data_auth = t2.data_auth " +
						"LEFT JOIN t_co_item t3 ON t3.id = t.item_code_id AND t.data_auth = t3.data_auth " +
						"WHERE 1=1 ");
				if (StrKit.isNotBlank(itemCode)) {
					sql.append(" AND t3.ITEM_CODE LIKE '%' || :itemCode || '%' ");
					params.put("itemCode", itemCode);
				}
				if (StrKit.isNotBlank(itemId)) {
					sql.append(" AND t.ID = :itemId ");
					params.put("itemId", itemId);
				}
				sql.append(" AND t.data_auth = :DATA_AUTH " +
						"AND t2.doc_no = :DOC_NO " +
						"AND t2.doc_type = 'DJ50' " +
						"ORDER BY t.ITEM_SEQ DESC ");
				params.put("DATA_AUTH", dataAuth);
				params.put("DOC_NO", docNo);
				headTitle.put("ID", "ID");
				headTitle.put("ITEM_SEQ", "项次"); 
				headTitle.put("ITEM_CODE", "物料料号");
				headTitle.put("PLAN_QTY", "计划数量");
				headTitle.put("RECEIVE_QTY", "实际数量");
				headTitle.put("AREA_NAME", "仓库");
				headTitle.put("ITEM_NAME", "名称");
				headTitle.put("ITEM_SPEC", "规格");
				break;
		default:
			break;
		}
		return sql.toString();
	}
}