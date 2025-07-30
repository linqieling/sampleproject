package com.more.mes.base.wms.outstock.func;

import java.util.ArrayList;
import java.util.List;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.outmateriel.BussOutMateriel;
import com.more.mes.base.wms.outstock.BussOutStock;
import com.more.mes.common.barcode.GetSnService;

import moredev.common.cls.command.MultilingualUtil;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectBase;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;

@DynamicInsertHandler(pageCode = "pageSoldOutOrderAdd", areaCode = "blockSoldOutOrderAdd")
public class SaveSoldOutQuery extends AbstractInsertHandlerAdapter {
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
		// 单表单
		InsertFormDomain domain = domainList.get(0);
		BaseDomain baseDomain = domain.getDomain();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		// List<OutStockItem> outStockItemLIst =
		// (List<OutStockItem>)domain.getChildren();
		// 得到持久化的domain对象
		WmsOutstockDoc outStockDoc = (WmsOutstockDoc) baseDomain;
		GetSnService gss = new GetSnService();
		String docNo = gss.getSnForDocNum("DJ12", outStockDoc.getDispatchSn(), userPrincipal.getUserId(), dataAuth);
		if (docNo.indexOf("NG") != -1) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), docNo);
		}
		// String docId = outStockDoc.getId();
		outStockDoc.setDocNo(docNo);// 入库单号
		outStockDoc.setDocStatus("1");
		outStockDoc.setIsUploadErp("N");
		outStockDoc.setLightFlag("N");
		outStockDoc.setDocSource("1");

		// 物料清单
		List<? extends InsertFormDomain> children = domain.getChildren();
		if (children.size() == 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("没有添加产品清单"));
		}
		List<WmsOutstockItem> outStockItemList = new ArrayList<WmsOutstockItem>();
		String msg="";
		String msg2="";
		for (int i = 0; i < children.size(); i++) {
			WmsOutstockItem outStockItem = (WmsOutstockItem) children.get(i).getDomain();
			String controlType = outStockItem.getControlType();
			String controlValue = outStockItem.getControlValue();
			String connectDoc = outStockItem.getConnectDoc();
			// 2024-03-15 lgh 新增工单类型是否要校验销售单号一致
			if (StrKit.equals(controlType, "4")) {
				int projectNoCount = BussOutStock.isExistProjectNo(controlValue, dataAuth);
				if (projectNoCount == 0) {
					msg += controlValue+" ";
					continue;
				}
				PmProjectBase pmProjectBase = BussOutStock.getPmProjectBaseInfo(controlValue, dataAuth);
				// 销售单号
				if (pmProjectBase !=null) {
					String salesNo = pmProjectBase.getSalesNo();
					// 工单信息有维护才校验销售单号是否一致
					if (StrKit.isNotBlank(salesNo)) {
						if (!StrKit.equals(salesNo, connectDoc)) {
							msg2 += salesNo +" ";
							continue;
						}
					}
				}
			}
			outStockItem.setDocNo(outStockDoc.getDocNo());
			outStockItem.setOutstockDocId(outStockDoc.getId());
			outStockItem.setStatus("1");
			outStockItemList.add(outStockItem);
		}
		String projectNoMsg="填写的工单号:%s工单信息里面没有找到对应的工单号";
		String connectDocNoMsg="填写的销售单号%s与对应的工单信息的销售单号不一致";
	    if (StrKit.isNotBlank(msg)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText(projectNoMsg,"default_module",msg));
		}
	    if (StrKit.isNotBlank(msg2)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText(connectDocNoMsg,"default_module",msg2));
		}
		BussOutMateriel.addOutMaterielDoc(outStockDoc, outStockItemList);
		return true;
	}
}
