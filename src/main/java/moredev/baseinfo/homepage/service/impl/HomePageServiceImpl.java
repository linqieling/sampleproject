package moredev.baseinfo.homepage.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import moredev.baseinfo.homepage.dao.HomePageDao;
import moredev.baseinfo.homepage.service.HomePageService;

@Service
public class HomePageServiceImpl implements HomePageService{
	@Autowired
	private HomePageDao homePageDao;
	
	@Override
	public Response getUpperPartData(Map<String, Object> map) {
		// TODO Auto-generated method stub
		Map<String, Object> map2=new HashMap<String, Object>();
		try {			
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			//获取库存物料种类
			Map<String, Object> map3=homePageDao.getInventoryType(userPrincipal.getDataAuth());
			//获取今天收料总数量
			Map<String, Object> map4=homePageDao.getQuantityReceived(userPrincipal.getDataAuth());
			//获取待检数量
			Map<String, Object> map5=homePageDao.getReceivingInspectedNum(userPrincipal.getDataAuth());
			//今日发货总数量
			Map<String, Object> map6=homePageDao.getDeliverGoodsNum(userPrincipal.getDataAuth());
			map2.put("inventoryTypeNum", map3.get("INVENTORY_TYPE_NUM"));
			map2.put("quantityReceived", map4.get("QUANTITY_RECEIVED"));
			map2.put("receivingInspectedNum",map5.get( "RECEIVING_INSPECTED_NUM"));
			map2.put("deliverGoodsNum",map6.get("DELIVER_GOODS_NUM"));
			return Result.success(map2);
		} catch (Exception e) {
			// TODO: handle exception
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("数据获取失败", "default_module"));
		}	
	}

	@Override
	public Response getPlannedReceipt(Map<String, Object> map) {
		// TODO Auto-generated method stub
		Map<String, Object> map2=new HashMap<String, Object>();
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			//今日计划采购入库单
			Map<String, Object> map3=homePageDao.getPlaneReceiptCount(userPrincipal.getDataAuth());
			//同比昨日
			Map<String, Object> map4=homePageDao.getPlaneReceiptYoy(userPrincipal.getDataAuth());
			//逾期
			Map<String, Object> map5=homePageDao.getPlaneReceiptOverdue(userPrincipal.getDataAuth());
			List<Map<String, Object>> list=homePageDao.getPlaneReceiptList(userPrincipal.getDataAuth());
			map2.put("planeReceiptCount",map3.get("PLANE_RECEIPT_COUNT"));
			map2.put("planeReceiptYoy",map4.get("PLANE_RECEIPT_YOY"));
			map2.put("planeReceiptOverdue",map5.get("PLANE_RECEIPT_OVERDUE"));
			map2.put("planeReceiptList",MapKeyToUpperCase.upperCaseMapList(list));
			return Result.success(map2);
		}catch (Exception e) {
			// TODO: handle exception
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("数据获取失败", "default_module"));
		}
	}

	@Override
	public Response getPlannedReceiptCountCard(Map<String, Object> map) {
		// TODO Auto-generated method stub
		Map<String, Object> map2=new HashMap<String, Object>();
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			//今日的采购入库单物料数量
			Map<String, Object> map3=homePageDao.getPurchaseWarehousingReceivingNum(userPrincipal.getDataAuth());
			//同比
			Map<String, Object> map4=homePageDao.getPurchaseWarehousingReceivingYoy(userPrincipal.getDataAuth());
			//逾期
			Map<String, Object> map5=homePageDao.getPurchaseWarehousingReceivingOverdue(userPrincipal.getDataAuth());
			map2.put("purchaseWarehousingReceivingNum", map3.get("PURCHASE_WAREHOUSING_RECEIVING_NUM"));
			map2.put("purchaseWarehousingReceivingYoy",map4.get("PURCHASE_WAREHOUSING_RECEIVING_YOY"));
			map2.put("purchaseWarehousingReceivingOverdue",map5.get("PURCHASE_WAREHOUSING_RECEIVING_OVERDUE"));
			List<Map<String, Object>> list=homePageDao.getPurchaseWarehousingReceivingList(userPrincipal.getDataAuth());
			map2.put("purchaseWarehousingReceivingList",MapKeyToUpperCase.upperCaseMapList(list));
			return Result.success(map2);
		}catch (Exception e) {
			// TODO: handle exception
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("数据获取失败", "default_module"));
		}
	}

	@Override
	public Response getSalesInvoice(Map<String, Object> map) {
		// TODO Auto-generated method stub
		Map<String, Object> map2=new HashMap<String, Object>();
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			//今日的销售发货单
			Map<String, Object> map3=homePageDao.getSalesInvoiceNum(userPrincipal.getDataAuth());
			//今日的销售发货单-同比
			Map<String, Object> map4=homePageDao.getSalesInvoiceYoy(userPrincipal.getDataAuth());
			//今日的销售发货单-逾期
			Map<String, Object> map5=homePageDao.getSalesInvoiceOverdue(userPrincipal.getDataAuth());
			//折线图
			List<Map<String, Object>> list=homePageDao.getSalesInvoiceList(userPrincipal.getDataAuth());
			map2.put("salesInvoiceNum", map3.get("SALES_INVOICE_NUM"));
			map2.put("salesInvoiceYoy",map4.get("SALES_INVOICE_YOY"));
			map2.put("salesInvoiceOverdue",map5.get("SALES_INVOICE_OVERDUE"));
			map2.put("salesInvoiceList",MapKeyToUpperCase.upperCaseMapList(list));
			return Result.success(map2);
		}catch (Exception e) {
			// TODO: handle exception
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("数据获取失败", "default_module"));
		}
	}

	@Override
	public Response getSalesInvoiceCount(Map<String, Object> map) {
		// TODO Auto-generated method stub
		Map<String, Object> map2=new HashMap<String, Object>();
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			//今日的销售发货单产品数量
			Map<String, Object> map3=homePageDao.getSalesInvoiceModelNum(userPrincipal.getDataAuth());
			//今日的销售发货单产品数量-同比
			Map<String, Object> map4=homePageDao.getSalesInvoiceModelYoy(userPrincipal.getDataAuth());
			//今日的销售发货单数量-逾期
			Map<String, Object> map5=homePageDao.getSalesInvoiceModelOverdue(userPrincipal.getDataAuth());
			//折线图
			List<Map<String, Object>> list=homePageDao.getSalesInvoiceModelList(userPrincipal.getDataAuth());
			map2.put("salesInvoiceModelNum", map3.get("SALES_INVOICE_MODEL_NUM"));
			map2.put("salesInvoiceModelYoy",map4.get("SALES_INVOICE_MODEL_YOY"));
			map2.put("salesInvoiceModelOverdue",map5.get("SALES_INVOICE_MODEL_OVERDUE"));
			map2.put("salesInvoiceModelList",MapKeyToUpperCase.upperCaseMapList(list));
			return Result.success(map2);
		}catch (Exception e) {
			// TODO: handle exception
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("数据获取失败", "default_module"));
		}
	}

	@Override
	public Response getWareReceiptAndDelivery(Map<String, Object> map) {
		// TODO Auto-generated method stub
		Map<String, Object> map2=new HashMap<String, Object>();
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			List<Map<String, Object>> list1=homePageDao.getPalnAndSjReceiveNum(userPrincipal.getDataAuth());
			List<Map<String, Object>> list2=homePageDao.getPalnAndSjOutNum(userPrincipal.getDataAuth());
			map2.put("palnAndSjReceiveNum",MapKeyToUpperCase.upperCaseMapList(list1));
			map2.put("palnAndSjOutNum",MapKeyToUpperCase.upperCaseMapList(list2));
			return Result.success(map2);
		}catch (Exception e) {
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("数据获取失败", "default_module"));
		}
		
	}

	@Override
	public Response getAreaNumReceiptPie(Map<String, Object> map) {
		// TODO Auto-generated method stub
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			List<Map<String, Object>> list =homePageDao.getAreaNumReceiptPie(userPrincipal.getDataAuth());
			return Result.success(MapKeyToUpperCase.upperCaseMapList(list));
		}catch (Exception e) {
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("数据获取失败", "default_module"));
		}
	}

	@Override
	public Response getAreaNumOutPie(Map<String, Object> map) {
		// TODO Auto-generated method stub
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			List<Map<String, Object>> list =homePageDao.getAreaNumOutPie(userPrincipal.getDataAuth());
			return Result.success(MapKeyToUpperCase.upperCaseMapList(list));
		}catch (Exception e) {
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("数据获取失败", "default_module"));
		}
	}

}
