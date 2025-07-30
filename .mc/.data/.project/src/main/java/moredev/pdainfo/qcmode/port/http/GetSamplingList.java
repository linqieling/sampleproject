
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectParentInfo;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author 林桂辉
 * 2024-11-27
 */
public class GetSamplingList implements IHttpService<Object> {
	
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String dataAuth = context.getRequest().getParameter("dataAuth");
		String userId = context.getRequest().getParameter("userId");
		String testStep = context.getRequest().getParameter("testStep");
		String docId = context.getRequest().getParameter("docId");
		String queryParam = context.getRequest().getParameter("queryParam");
		String pageSizeStr = context.getRequest().getParameter("pageSize");
		String indexStr = context.getRequest().getParameter("index");
		
		
		int pageSize = Integer.parseInt(pageSizeStr);
		int index = Integer.parseInt(indexStr);
		IWrapper<QmInspectParentInfo> qIWrapper = WrapperBuilder.create(QmInspectParentInfo.class);
		qIWrapper.eq(QmInspectParentInfo::getDataAuth,dataAuth).eq(QmInspectParentInfo::getDocId, docId)
		.like(StrKit.isNotBlank(queryParam),QmInspectParentInfo::getItemSn,queryParam);		
		Pager pager = Pager.byPage(index, pageSize);
		PagingResult<QmInspectParentInfo> pageForBeanList = daoSupport.pageForBeanList(pager,qIWrapper);
		return Result.success(pageForBeanList);
	}

}
