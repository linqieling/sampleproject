package com.more.mes.base.wms.scrap.func;

import java.util.ArrayList;
import java.util.List;

import com.more.buss.db.wms.scrap.ScrapDetail;
import com.more.buss.db.wms.scrap.ScrapDoc;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractDeleteHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.DeleteFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DeleteForm;
import com.more.fw.api.mvc.annotation.DynamicDeleteHandler;
import com.more.fw.api.security.UserPrincipal;
import com.more.mes.base.wms.scrap.BussScrap;

/**
 * 
 * @ClassName: ScrapDocDeleteHandler
 * @Description: 报废管理-删除Handel
 * @author wangxiang
 * @date 2023-01-04 09:45:02
 */
@DynamicDeleteHandler(pageCode = "pageScrapDoc",areaCode = "blockScrapDoc")
public class ScrapDocDeleteHandler extends AbstractDeleteHandlerAdapter{
	/**
	* 数据接收处理,可以得到浏览器提交的body参数
	* <br/>可以做一些Http的头部校验
	*
	* @param context 请求上下文
	* @return requestBody请求体
	* @throws Exception 异常
	*/
	@Override
	public String dataAccept(OpenRequestContext context) throws Exception {
		return super.dataAccept(context);
	}
	/**
	* 数据绑定处理，可以得到由body参数转化的视图对象
	* <br/>可以对请求的数据做些处理，比如根据一些条件进行增减
	*
	* @param context     请求上下文
	* @param requestBody 请求体
	* @return 视图对象
	* @throws Exception 异常
	*/
	@Override
	public List<DeleteForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {
		return super.dataBind(context, requestBody);
	}
	/**
	* 数据转换处理，可以得到由视图对象转化的领域对象
	*
	* @param context  请求上下文
	* @param formList 视图对象
	* @return 领域对象
	* @throws Exception 异常
	*/
	@Override
	public List<DeleteFormDomain> convertToDomain(OpenRequestContext context, List<DeleteForm> formList)
			throws Exception {
		return super.convertToDomain(context, formList);
	}
	/**
	* 数据权限处理
	* <br/> 验证操作的数据模型是否在页面数据源之内
	* <br/> 验证操作的数据是否在行权限范围内
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	*/
	@Override
	public void dataPermission(OpenRequestContext context, List<DeleteForm> formList, List<DeleteFormDomain> domainList)
			throws Exception {
		super.dataPermission(context, formList, domainList);
	}
	/**
	* 数据删除处理
	* <br/> 将领域对象删除，如果页面数据源有关联表，删除主表时级联删除子表数据
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @return 结果
	* @throws Exception 异常
	*/
	@Override
	public Object delete(OpenRequestContext context, List<DeleteForm> formList, List<DeleteFormDomain> domainList)
			throws Exception {
		UserPrincipal userPrincipal = context.getUserPrincipal();
		for (DeleteFormDomain deleteFormDomain : domainList) {
			ScrapDoc scrapDoc = (ScrapDoc) deleteFormDomain.getDomain();
			scrapDoc = BussScrap.GetScrapDocInfo(scrapDoc.getId());
			List<ScrapDetail> scrapDtList = BussScrap.getScrapDetailList(scrapDoc.getId());
			String dataAuth = scrapDoc.getDataAuth();
			List<String> itemSnList = new ArrayList<String>();

			for (int i = 0; i < scrapDtList.size(); i++) {
				ScrapDetail scrapDetail = scrapDtList.get(i);
				dataAuth = scrapDetail.getDataAuth();
				itemSnList.add(scrapDetail.getItemSn());
			}
			BussScrap bussScrap = new BussScrap();
			// 被删除的数据重新修改为在库状态
			bussScrap.updateScrapDtStatus(itemSnList, dataAuth, "2");
			// 更新MSD信息的状态为密封
			bussScrap.updateMsdInfoStatus(itemSnList, scrapDoc, userPrincipal, "2");
		}
		return super.delete(context, formList, domainList);
	}
}