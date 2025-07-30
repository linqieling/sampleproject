
package moredev.pdainfo.warehousemode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.PagingUtils;
import net.bytebuddy.asm.Advice.This;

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
 * 待上架清单详情
 * @author 李长斌
 * 2025-02-07
 */
public class WaitDetailImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		logging.error("========待上架清单详情===开始===========");
		Map<String, Object> map = new HashMap<String, Object>();
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();

		HttpServletRequest request = context.getRequest();
		String userId = context.getRequest().getParameter("userId");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		//单据号Id
		String docId = context.getRequest().getParameter("docId");
		//物料料号
		String itemCode = context.getRequest().getParameter("itemCode");
		// 当前页条数
		String pageSize = context.getRequest().getParameter("pageSize");
		// 分页指引 第一次为空 ""
		String index = context.getRequest().getParameter("index");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		
		String requestInfo="";
		
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
		
		Pager pager = new Pager();
		pager.setLimit(StrKit.toInt(index, 0));
		pager.setPageNo(StrKit.toInt(pageSize, 0));
		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);
		
		try {
			requestInfo=CommonMethod.paramsString(request,logging);
			List<Map<String, Object>> list = getWaitDetail(docId,itemCode,dataAuth,queryPager);
			map.put("contents", list);
			
			logging.error("请求参数:" +requestInfo);
			logging.error("返回结果:" +new Gson().toJson(map));
			logging.error("========待上架清单详情===结束===========");
			
			CommonMethod.addPostLog(userId,dataAuth,url, ip, port, requestInfo,
					new Gson().toJson(Result.success(map)), request);
			return Result.success(map);
		} catch (Exception e) {
			logging.error("========待上架清单详情===异常开始===========");
			logging.error("e=" + this.getClass(), e);
			logging.error("========待上架清单详情===异常结束===========");
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("待上架清单详情失败", languageType)+(e.getMessage()==null ? "" : e.getMessage()));
		}
	}
	
	/**
	 * 待上架清单详情
	 * @param docNo 单据号
	 * @param areaName 仓库名称
	 * @param itemCode 料号
	 * @param dataAuth 组织机构
	 * @return
	 */
	public List<Map<String, Object>> getWaitDetail(String docId,String itemCode, String dataAuth,PagingUtils queryPager) {
		Logger logging = LoggerFactory.getLogger(This.class);
		Map<String, String> params = new HashMap<String, String>();
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		StringBuffer sql = new StringBuffer();
			sql.append("SELECT \n" + 
					"	T2.AREA_NAME,\n" + 
					"	T.ITEM_SN,\n" + 
					"	T3.ITEM_NAME,\n" + 
					"	T3.ITEM_CODE,\n" + 
					"	T3.ITEM_SPEC,\n" + 
					"	T.ITEM_QTY \n "); 
			sql.append("FROM T_WMS_RECEIVE_DETAIL T ");
			sql.append("LEFT JOIN T_WMS_AREA T2 ON T.WH_ID = T2.ID ");
			sql.append("LEFT JOIN T_CO_ITEM T3 ON T.ITEM_CODE_ID = T3.ID ");
			sql.append("WHERE T.RECEIVE_DOC_ID =:RECEIVE_DOC_ID AND T.DATA_AUTH=:DATA_AUTH   AND T3.ITEM_CODE=:ITEM_CODE  ");
			params.put("DATA_AUTH", dataAuth);
			params.put("RECEIVE_DOC_ID", docId);
			params.put("ITEM_CODE", itemCode);
			queryPager.setSql(sql.toString());
			queryPager.setParaMap(params);
			logging.error("请求参数:" +new Gson().toJson(params));
			logging.error("sql语句:" +sql.toString());
			list = queryPager.queryInfoList();
			list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
			return list;
	}
}