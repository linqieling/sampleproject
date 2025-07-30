package com.more.mes.base.wms.recheck.info.func;

import java.util.List;
import java.util.Map;

import com.more.buss.db.recheckmanage.RecheckDoc;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractDeleteHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.DeleteFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DeleteForm;
import com.more.fw.api.mvc.annotation.DynamicDeleteHandler;
import com.more.mes.base.wms.recheck.info.BussRecheckInfo;


@DynamicDeleteHandler(pageCode = "pageRecheck",areaCode = "blockRecheck")
public class RecheckInfoDeleteHandler extends AbstractDeleteHandlerAdapter{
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
//		ArrayList<String> ids = new ArrayList<String>();
//		ArrayList<String> testDocs = new ArrayList<String>();
		String dataAuth = context.getUserPrincipal().getDataAuth();
		String userId = context.getUserPrincipal().getUserId();
		for (int i = 0; domainList.size() > i; i++) {
			DeleteFormDomain deleteFormDomain = domainList.get(i);
			BaseDomain domain = deleteFormDomain.getDomain();
			// 库存复检单据ID
			String id = domain.getId();
			// 根据id获得库存复检单据
			RecheckDoc recheckDoc = BussRecheckInfo.getReckeckDoc(id, dataAuth);
			// 对应的检验单号
			String testDoc = recheckDoc.getTestDoc();

//			BussRecheckInfo.editStockForCancel(dataAuth, id);
			List<Map<String, Object>> itemlist = BussRecheckInfo.getRecheckItemSubList(dataAuth, id);
			for (int j = 0; j < itemlist.size(); j++) {
				String itemSn = (String) itemlist.get(j).get("ITEM_SN");
				// 删除母表
				BussRecheckInfo.delInspectParentInfoByItemSn(itemSn, dataAuth, testDoc);
				// 修改物料SN状态 2在库
				BussRecheckInfo.editItemSn("2", itemSn, dataAuth, userId);
			}
			// 删除检验单号
			BussRecheckInfo.delQmDoc(testDoc, dataAuth);
//			// 删除主表及对应的详情
//			BussRecheckInfo.delRecheckDoc(id, dataAuth);
		}
		return super.delete(context, formList, domainList);
	}
}