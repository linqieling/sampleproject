
package moredev.pdainfo.qcmode.port.http;

import java.util.List;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.pdainfo.qcmode.port.entiy.QmFaiSnInfoExtend;
import moredev.qmsinfo.faimodule.model.entity.QmFaiSnInfo;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author 林桂辉
 * 2024-11-27
 */
public class GetFaiProSnInfoList implements IHttpService<Object> {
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
		IWrapper<QmFaiSnInfoExtend> qIWrapper = WrapperBuilder.create(QmFaiSnInfoExtend.class);
		qIWrapper.eq(QmFaiSnInfoExtend::getDataAuth,dataAuth).eq(QmFaiSnInfoExtend::getDocId, docId)
		.like(StrKit.isNotBlank(queryParam),QmFaiSnInfo::getProSn,queryParam).orderByDesc(QmFaiSnInfoExtend::getQcTime);		
		Pager pager = Pager.byPage(index, pageSize);
		PagingResult<QmFaiSnInfoExtend> pageForBeanList = daoSupport.pageForBeanList(pager,qIWrapper);
		List<QmFaiSnInfoExtend> items = pageForBeanList.getItems();
		for (QmFaiSnInfoExtend qmFaiSnInfoExtend : items) {
			String qcTimeStr = DateKit.format(qmFaiSnInfoExtend.getQcTime(), "yyyy-MM-dd HH:mm:ss");
			String createTimeStr = DateKit.format(qmFaiSnInfoExtend.getCreateTime(), "yyyy-MM-dd HH:mm:ss");
			String testTimeStr = DateKit.format(qmFaiSnInfoExtend.getTestTime(), "yyyy-MM-dd HH:mm:ss");
			String editTimeStr = DateKit.format(qmFaiSnInfoExtend.getEditTime(), "yyyy-MM-dd HH:mm:ss");
			qmFaiSnInfoExtend.setQcTimeStr(qcTimeStr);
			qmFaiSnInfoExtend.setTestTimeStr(testTimeStr);
			qmFaiSnInfoExtend.setCreateTimeStr(createTimeStr);
			qmFaiSnInfoExtend.setEditTimeStr(editTimeStr);
		}
		pageForBeanList.setItems(items);
		return Result.success(pageForBeanList);
	}

}
