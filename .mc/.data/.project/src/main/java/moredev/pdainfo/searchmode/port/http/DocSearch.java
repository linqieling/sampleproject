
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
  * 获取单据查询列表
 * @author lcb
 * @Date 2022年10月21日
 */
public class DocSearch implements IHttpService<Object> {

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
				// 单据类型
				String docType = context.getRequest().getParameter("docType");
				// 当前页条数
				String pageSize = context.getRequest().getParameter("pageSize");
				// 分页指引 第一次为空 ""
				String index = context.getRequest().getParameter("index");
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

				List<Map<String, Object>> list = getDocSearchList(docNo,docType,dataAuth,index,pageSize,queryPager) ;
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
	 * @param docNo    单据号
	 * @param docType  单据类型
	 * @param dataAuth 组织机构
	 * @param index    分页指引
	 * @param pageSize 当前页的条数
	 */
	public List<Map<String, Object>> getDocSearchList(String docNo, String docType, String dataAuth, String index,
			String pageSize, PagingUtils queryPager) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>();

		StringBuffer sqlStr = new StringBuffer();

		sqlStr.append("SELECT T.DOC_TYPE,B.TYPE_NAME DOC_TYPE_DESC,T.DOC_NO,T.CREATEDATE, ");
		sqlStr.append(" T.PLAN_DATE,T.CUSTSUPNAME,T.DOC_STATUS,T.DOC_STATUS_VALUE,T.CONNECT_DOC  ");
		sqlStr.append(" FROM V_PDA_ALL_DOC_INFO T  ");
		sqlStr.append(" LEFT JOIN T_WMS_DOC_TYPE B ON T.DATA_AUTH=B.DATA_AUTH ");
		sqlStr.append(" AND T.DOC_TYPE=B.TYPE_SN ");
		sqlStr.append(" WHERE T.DATA_AUTH=:DATA_AUTH  ");
		sqlStr.append(" AND T.IS_PDA_DISPLAY ='Y'  ");
		params.put("DATA_AUTH", dataAuth);
		if (StrKit.isNotEmpty(docNo)) {
			sqlStr.append(" AND T.DOC_NO LIKE  '%' || :DOC_NO || '%' ");
			sqlStr.append(" OR T.CONNECT_DOC LIKE  '%' || :DOC_NO || '%' ");
			params.put("DOC_NO", docNo);
		}
		if (StrKit.isNotEmpty(docType)) {
			sqlStr.append(" AND T.DOC_TYPE =:DOC_TYPE  ");
			params.put("DOC_TYPE", docType);
		}
		
		sqlStr.append(" ORDER BY T.CREATEDATE ");
		List<Map<String, Object>> list = null;

		queryPager.setSql(sqlStr.toString());
		queryPager.setParaMap(params);
		list = queryPager.queryInfoList();
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}