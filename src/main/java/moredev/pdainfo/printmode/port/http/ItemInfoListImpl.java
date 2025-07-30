
package moredev.pdainfo.printmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 原材料标签打印-获取物料列表
 * @author 李长斌
 * 2025-03-17
 */
public class ItemInfoListImpl implements IHttpService<Object> {

private static final Logger logger = LoggerFactory.getLogger(ItemInfoListImpl.class);
	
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
		// 单据ID
		String docId = context.getRequest().getParameter("docId");
		
		String requestInfo=CommonMethod.paramsString(context.getRequest());
//		logger.error("物料列表进来参数:"+requestInfo);
		
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户名不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
		}

		List<Map<String, Object>> list = getItemInfoList(docId,dataAuth) ;
//		logger.error("DocList查询结果:"+new Gson().toJson(list));
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		return Result.success(map);
	}
	
	/**
	 * 获取物料列表
	 * @param docId 单据号ID
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getItemInfoList(String docId,String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			Map<String, String> params = new HashMap<String, String>();

			StringBuffer sqlStr = new StringBuffer();
			sqlStr.append("SELECT\n" + 
					"	RECITEM.DOC_NO AS DOC_NO,-- 入库单号\n" + 
					"	ITEM.ITEM_CODE AS ITEM_CODE,-- 物料料号\n" + 
					"	ITEM.ITEM_NAME AS ITEM_NAME,-- 物料名称\n" + 
					"	ITEM.ITEM_SPEC AS ITEM_SPEC,-- 物料规格\n" + 
					"	SUM( RECITEM.PLAN_QTY ) AS PLAN_QTY,-- 计划数量\n" + 
					"	SUM( RECITEM.PRINT_QTY ) AS PRINT_QTY,-- 已打印数量\n" + 
					"	RECITEM.ITEM_CODE_ID AS ITEM_CODE_ID,-- 物料ID\n" + 
					"	RECITEM.RECEIVE_DOC_ID AS RECEIVE_DOC_ID,-- 入库单ID\n" + 
					"	RECDOC.DOC_TYPE AS DOC_TYPE,-- 单据类型\n" + 
					"	SUPPLIER.ID AS SUPPLIER_ID,-- 供应商ID\n" + 
					"	SUPPLIER.SUPPLIER_CODE AS SUPPLIER_CODE,-- 供应商编号\n" + 
					"	SUPPLIER.SUPPLIER_NAME AS SUPPLIER_NAME,-- 供应商名称\n" + 
					"	RECITEM.DATA_AUTH AS DATA_AUTH, -- 组织机构\n" + 
					"        EXTEND.MIN_PACK AS MIN_PACK --最小包装量 \n ");
			sqlStr.append(" FROM T_WMS_RECEIVE_ITEM RECITEM \n  ");
			sqlStr.append("  LEFT JOIN T_CO_ITEM_EXTEND EXTEND ON RECITEM.ITEM_CODE_ID = EXTEND.ITEM_ID \n  ");
			sqlStr.append("  LEFT JOIN T_CO_ITEM ITEM ON RECITEM.ITEM_CODE_ID = ITEM.ID \n  ");
			sqlStr.append("  LEFT JOIN T_WMS_RECEIVE_DOC RECDOC ON RECITEM.RECEIVE_DOC_ID = RECDOC.ID \n  ");
			sqlStr.append("  LEFT JOIN T_CO_SUPPLIER SUPPLIER ON RECDOC.SUPPLIER_ID = SUPPLIER.ID  \n  ");
			sqlStr.append("  WHERE RECDOC.ID =:DOC_ID \n  ");
			sqlStr.append(" AND RECITEM.DATA_AUTH=:DATA_AUTH \n  ");
			sqlStr.append(" GROUP BY\n" + 
					"	RECITEM.DOC_NO,\n" + 
					"	ITEM.ITEM_CODE,\n" + 
					"	ITEM.ITEM_NAME,\n" + 
					"	ITEM.ITEM_SPEC,\n" + 
					"	RECITEM.ITEM_CODE_ID,\n" + 
					"	RECITEM.RECEIVE_DOC_ID,\n" + 
					"	RECDOC.DOC_TYPE,\n" + 
					"	SUPPLIER.ID,\n" + 
					"	SUPPLIER.SUPPLIER_CODE,\n" + 
					"	SUPPLIER.SUPPLIER_NAME,\n" + 
					"	RECITEM.DATA_AUTH,\n" + 
					"        EXTEND.MIN_PACK \n  ");
			
			List<Map<String, Object>> list = null;
			params.put("DATA_AUTH", dataAuth);
			params.put("DOC_ID", docId);
			list = daoSupport.queryForMapList(sqlStr.toString(),params);
			list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
			return list;
	}
}