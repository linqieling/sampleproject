
package moredev.pdainfo.warehousemode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.common.cls.commonmode.PagingUtils;
import net.bytebuddy.asm.Advice.This;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 待上架清单
 * @author 李长斌
 * 2024-09-09
 */
public class WaitListImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		Map<String, Object> map = new HashMap<String, Object>();
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();

		HttpServletRequest request = context.getRequest();
		
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		//单据号
		String docNo = context.getRequest().getParameter("docNo");
		//仓库名称
		String areaName = context.getRequest().getParameter("areaName");
		//料号
		String itemCode = context.getRequest().getParameter("itemCode");
		
		// 当前页条数
		String pageSize = context.getRequest().getParameter("pageSize");
		// 分页指引 第一次为空 ""
		String index = context.getRequest().getParameter("index");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
		String requestInfo="";
		
		Pager pager = new Pager();
		pager.setLimit(StrKit.toInt(index, 0));
		pager.setPageNo(StrKit.toInt(pageSize, 0));
		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);
		
		try {
			requestInfo=CommonMethod.paramsString(request,logging);
			//先取出单据号,物料对应的列表
			List<Map<String, Object>> list = getWaitList(docNo, areaName, itemCode,dataAuth,index,pageSize,queryPager);
//			//2 根据单据号,物料取详情
//			for (int i = 0; i < list.size(); i++) {
//				List<Map<String, Object>> itemList = getWaitDetail(list.get(i).get("ID").toString(), list.get(i).get("ITEM_CODE").toString(), dataAuth);
//				Map<String, Object> itemMap=list.get(i);
//				itemMap.put("ITEM_SN_COUNT", itemList.size());
//				String total = "0";
//				BigDecimal totalDecimal = new BigDecimal(total);
//				for (int j = 0; j < itemList.size(); j++) {
//					BigDecimal qtyDecimal = new BigDecimal(itemList.get(j).get("ITEM_QTY") == null ? "0" : itemList.get(j).get("ITEM_QTY").toString());
//					totalDecimal =totalDecimal.add(qtyDecimal);
////					itemMap.put("ITEM_TOTAL_COUNT", itemList.get(j).get("ITEM_QTY") == null ? "0" : itemList.get(j).get("ITEM_QTY").toString());
//				}
//				itemMap.put("ITEM_TOTAL_COUNT", totalDecimal.toString());
////				itemMap.put("ITEM_TOTAL_COUNT", itemList.get(i).get("ITEM_QTY") == null ? "0" : itemList.get(i).get("ITEM_QTY").toString());
//			}
			map.put("contents", list);
//			CommonMethod.addLogForPost(url, ip, port, requestInfo,
//					new Gson().toJson(Result.success(map)), request);
			return Result.success(map);
		} catch (Exception e) {
			logging.error("========待上架清单列表===异常开始===========");
			logging.error("e=" + this.getClass(), e);
			logging.error("========待上架清单列表===异常结束===========");
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("待上架清单列表失败",languageType)+(e.getMessage()==null ? "" : e.getMessage()));
		}
	}
	
	/**
	 * 待上架清单
	 * @param docNo 单据号
	 * @param areaName 仓库名称
	 * @param itemCode 料号
	 * @param dataAuth 组织机构
	 * @return
	 */
	public List<Map<String, Object>> getWaitList(String docNo, String areaName, String itemCode, String dataAuth,
			String index, String pageSize, PagingUtils queryPager) {
		Logger logging = LoggerFactory.getLogger(This.class);
		Map<String, String> params = new HashMap<String, String>();
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		StringBuffer sql = new StringBuffer();
	
			sql.append("SELECT T.DOC_NO AS DOC_NO,T3.ITEM_CODE AS ITEM_CODE,T4.AREA_NAME,T4.AREA_SN,T3.ITEM_NAME,  "); 
			sql.append(" T3.ITEM_SPEC,sum(COALESCE(T2.ITEM_QTY, 0)) AS ITEM_TOTAL_COUNT , count(T2.ITEM_SN) AS ITEM_SN_COUNT,T.ID ");
			sql.append(" FROM T_WMS_RECEIVE_DOC T ");
			sql.append("LEFT JOIN T_WMS_RECEIVE_ITEM T1 ON T1.RECEIVE_DOC_ID=T.ID ");
			sql.append("LEFT JOIN T_WMS_RECEIVE_DETAIL t2 ON T2.ITEM_ID=T1.ID ");
			sql.append("LEFT JOIN T_CO_ITEM t3 ON T1.ITEM_CODE_ID=T3.ID ");
			sql.append("LEFT JOIN T_WMS_AREA T4 ON T1.WH_ID=T4.ID ");
			sql.append("WHERE T.DATA_AUTH=:DATA_AUTH AND T.DOC_TYPE='DJ02' AND T1.STATUS IN('1','2','13') AND T2.LISTING_SIGN='N' ");
			
			if (StrKit.isNotEmpty(docNo)) {
				sql.append("AND T.DOC_NO LIKE '%' || :DOC_NO || '%'  ");
				params.put("DOC_NO", docNo);
			}
			if (StrKit.isNotEmpty(areaName)) {
				sql.append("AND T4.AREA_NAME LIKE '%' || :AREA_NAME || '%' ");
				params.put("AREA_NAME", areaName);
			}
			if (StrKit.isNotEmpty(itemCode)) {
				sql.append("AND T3.ITEM_CODE LIKE '%' || :ITEM_CODE || '%' ");
				params.put("ITEM_CODE", itemCode);
			}
			sql.append("GROUP BY T.DOC_NO,T3.ITEM_CODE,T4.AREA_NAME,T4.AREA_SN,T3.ITEM_NAME,T3.ITEM_SPEC,T.ID ");
			params.put("DATA_AUTH", dataAuth);
			queryPager.setSql(sql.toString());
			queryPager.setParaMap(params);
			logging.error("清单sql=" + sql.toString());
			logging.error("清单sql参数=" + new Gson().toJson(params));
			list = queryPager.queryInfoList();
			list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
			logging.error("清单sql返回=" + new Gson().toJson(list));
			return list;
	}
	
	/**
	  * 根据单据号,物料取详情
	 * @param docNo 单据号
	 * @param areaName 仓库名称
	 * @param itemCode 料号
	 * @param dataAuth 组织机构
	 * @return
	 */
	public List<Map<String, Object>> getWaitDetail(String docId,String itemCode, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport() ;
		Logger logging = LoggerFactory.getLogger(This.class);
		Map<String, String> params = new HashMap<String, String>();
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		StringBuffer sql = new StringBuffer();
			sql.append("SELECT T2.DOC_NO,T.ITEM_QTY ,T3.ITEM_CODE \n");  
			sql.append("	FROM T_WMS_RECEIVE_DOC T2  ");
			sql.append(" LEFT JOIN T_WMS_RECEIVE_ITEM T1 ON T1.RECEIVE_DOC_ID = T2.ID   \n");
			sql.append(" LEFT JOIN T_WMS_RECEIVE_DETAIL T ON T2.ID = T.receive_doc_id  \n ");
			sql.append(" LEFT JOIN T_CO_ITEM T3 ON T1.ITEM_CODE_ID = T3.ID   \n ");
			sql.append("WHERE  T2.ID =:RECEIVE_DOC_ID AND T2.DATA_AUTH=:DATA_AUTH AND T3.ITEM_CODE=:ITEM_CODE ");
			params.put("DATA_AUTH", dataAuth);
			params.put("RECEIVE_DOC_ID", docId);
			params.put("ITEM_CODE", itemCode);
			logging.error("清单详情sql=" + sql.toString());
			logging.error("清单详情sql参数=" + new Gson().toJson(params));
			list = daoSupport.queryForMapList(sql.toString(), params);
			list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
			logging.error("清单详情sql返回=" + new Gson().toJson(list));
			return list;
	}
}
