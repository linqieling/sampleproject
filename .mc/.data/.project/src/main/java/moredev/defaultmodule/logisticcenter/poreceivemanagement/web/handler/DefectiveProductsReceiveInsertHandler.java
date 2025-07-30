package moredev.defaultmodule.logisticcenter.poreceivemanagement.web.handler;


import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;
import com.more.fw.api.security.UserPrincipal;

import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import moredev.wmsinfo.receivemanagement.products.service.ProductsReceiveService;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author 周晓梅 2023-04-19
 */
@DynamicInsertHandler(pageCode = "pageDefectiveProductsReceiveAdd", areaCode = "blockDefectiveProductsReceiveAdd")
public class DefectiveProductsReceiveInsertHandler extends AbstractInsertHandlerAdapter {
	/**
	 * 数据接收处理,可以得到浏览器提交的body参数 <br/>
	 * 可以做一些Http的头部校验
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
	 * 数据绑定处理，可以得到由body参数转化的视图对象 <br/>
	 * 可以对请求的数据做些处理，比如根据一些条件进行增减
	 *
	 * @param context     请求上下文
	 * @param requestBody 请求体
	 * @return 视图对象
	 * @throws Exception 异常
	 */
	@Override
	public List<InsertForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {
		return super.dataBind(context, requestBody);
	}

	/**
	 * 数据转换处理，可以得到由视图对象转化的领域对象 <br/>
	 * 可以调整保存到数据库中的数据格式，比如视图对象中是数组对象保存到数据库中是以逗号（，）分割的字符串
	 *
	 * @param context  请求上下文
	 * @param formList 视图对象
	 * @return 领域对象
	 * @throws Exception 异常
	 */
	@Override
	public List<InsertFormDomain> convertToDomain(OpenRequestContext context, List<InsertForm> formList)
			throws Exception {
		return super.convertToDomain(context, formList);
	}

	/**
	 * 数据有效性校验处理 <br/>
	 * 验证视图对象的值是否符合控件配置的校验、xss校验、字段长度，系统跳过指定的不需要验证的字段和系统默认字段 <br/>
	 * 可以调整需要跳过的验证的字段，不需要xss验证的字段
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @throws Exception 异常
	 */
	@Override
	public void dataValidate(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList)
			throws Exception {
		super.dataValidate(context, formList, domainList);

		ProductsReceiveService productsReceiveService = new ProductsReceiveService();
		for (InsertFormDomain insertFormDomain : domainList) {
			BaseDomain domain = insertFormDomain.getDomain();
			if (domain instanceof WmsReceiveDoc) {
				List<? extends InsertFormDomain> children = insertFormDomain.getChildren();
				productsReceiveService.checkItemSeq(children);
			}
		}
	}

	/**
	 * 数据权限处理 <br/>
	 * 验证操作的数据模型是否在页面数据源之内 <br/>
	 * 验证操作的字段是否在列权限范围内
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @throws Exception 异常
	 */
	@Override
	public void dataPermission(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList)
			throws Exception {
		super.dataPermission(context, formList, domainList);
	}

	/**
	 * 数据保存处理 <br/>
	 * 将领域对象保存数据库，如果是主子表，强制调整子表关联字段值等于主表关联字段值
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @return 成功返回添加对象
	 * @throws Exception 异常
	 */
	@Override
	public Object save(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList)
			throws Exception {
		UserPrincipal userPrincipal = context.getUserPrincipal();
		AppToolService appToolService = ServiceFacade.getAppToolService();
		GetSnService getSnService = new GetSnService();
		for (InsertFormDomain insertFormDomain : domainList) {
			BaseDomain baseDomain = insertFormDomain.getDomain();
			// 得到持久化的domain对象
			WmsReceiveDoc receiveDoc = (WmsReceiveDoc) baseDomain;
			String id = IdKit.fastSimpleUUID();
			String docNo = getSnService.getSnForDocNum("DJ07", receiveDoc.getDispatchSn(), userPrincipal.getUserId(),
					userPrincipal.getDataAuth());
			if (docNo.indexOf("NG") != -1) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), docNo);
			}
			receiveDoc.setDocNo(docNo);// 入库单号
			receiveDoc.setDocStatus("1");
			receiveDoc.setIsUploadErp("N");
			receiveDoc.setDocSource("1");
			receiveDoc.setId(id);
			appToolService.addSysDefCol(receiveDoc, userPrincipal);

			// 物料清单
			List<? extends InsertFormDomain> children = insertFormDomain.getChildren();
			List<WmsReceiveItem> receiveItemlist = new ArrayList<WmsReceiveItem>();

			for (int i = 0; i < children.size(); i++) {
				WmsReceiveItem receiveItem = (WmsReceiveItem) children.get(i).getDomain();
				receiveItem.setId(IdKit.fastSimpleUUID());
				appToolService.addSysDefCol(receiveItem, userPrincipal);
				receiveItem.setDocNo(docNo);
				receiveItem.setReceiveDocId(id);// 关联入库单
				receiveItem.setStatus("1");
				receiveItemlist.add(receiveItem);
			}
//			new BussReceive().addReceiveDoc(receiveDoc, receiveItemlist);
		}
		return super.save(context, formList, domainList);
		// return super.save(context, formList, domainList);
	}

	/**
	 * 数据保存完成后处理 <br/>
	 * 在save方法完成后执行，该方法不在事务内，运行报错不会回滚已保存的数据
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @throws Exception 异常
	 * @since 4.2.2
	 */
	@Override
	public void saveCompleted(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList)
			throws Exception {
		super.saveCompleted(context, formList, domainList);
	}
}
