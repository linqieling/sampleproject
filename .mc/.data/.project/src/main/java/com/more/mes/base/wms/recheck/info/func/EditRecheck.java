package com.more.mes.base.wms.recheck.info.func;

import com.more.buss.db.recheckmanage.RecheckDetail;
import com.more.buss.db.recheckmanage.RecheckDoc;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.mes.base.wms.recheck.info.BussRecheckInfo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@DynamicUpdateHandler(pageCode = "pageMateriaEdit",areaCode = "blockEditMateria")
public class EditRecheck extends AbstractUpdateHandlerAdapter {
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
	public List<UpdateForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {
		return super.dataBind(context, requestBody);
	}
	/**
	* 数据转换处理，可以得到由视图对象转化的领域对象
	* <br/>可以调整保存到数据库中的数据格式，比如视图对象中是数组对象保存到数据库中是以逗号（，）分割的字符串
	*
	* @param context  请求上下文
	* @param formList 视图对象
	* @return 领域对象
	* @throws Exception 异常
	*/
	@Override
	public List<UpdateFormDomain> convertToDomain(OpenRequestContext context, List<UpdateForm> formList) throws Exception {
		return super.convertToDomain(context, formList);
	}
	/**
	* 数据有效性校验处理
	* <br/>验证视图对象的值是否符合控件配置的校验、xss校验、字段长度，系统跳过指定的不需要验证的字段和系统默认字段
	* <br/>可以调整需要跳过的验证的字段，不需要xss验证的字段
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	*/
	@Override
	public void dataValidate(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
		super.dataValidate(context, formList, domainList);
	}
	/**
	* 数据权限处理
	* <br/> 验证操作的数据模型是否在页面数据源之内
	* <br/> 验证操作的字段是否在列权限范围内
	* <br/> 验证操作的数据是否在行权限范围内
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	*/
	@Override
	public void dataPermission(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
		super.dataPermission(context, formList, domainList);
	}
	/**
	* 数据修改处理
	* <br/> 将领域对象保存数据库，如果是主子表，强制调整子表关联字段值等于主表关联字段值
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @return 成功返回200，不返回对象
	* @throws Exception 异常
	 */
	@Override
	public Object update(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
		String dataAuth = context.getUserPrincipal().getDataAuth();
		String userId = context.getUserPrincipal().getUserId();
		RecheckDoc recheckDoc = (RecheckDoc) domainList.get(0).getDomain();
		List<Map> statuss = BussRecheckInfo.getRecheckInfo(recheckDoc.getId());
		BigDecimal qty = new BigDecimal("0");
		String status =statuss.get(0).get("STATUS")+"";
		//需要删除的id
		ArrayList<String> delIds = new ArrayList<String>();
		//需要删除的item数量
		ArrayList<BigDecimal> delItemQyt = new ArrayList<BigDecimal>();
		//需要添加的itemSn
		ArrayList<String> addItemSns = new ArrayList<String>(); 
		//需要添加的item数量
		ArrayList<BigDecimal> addItemQyt = new ArrayList<BigDecimal>();
		//需要添加的仓库
		ArrayList<String> addWhId = new ArrayList<String>(); 
		//需要添加的库区
		ArrayList<String> addDistrictId = new ArrayList<String>(); 
		//需要添加的库位
		ArrayList<String> addStorageId = new ArrayList<String>(); 
		 //需要添加的批次号
		ArrayList<String> addItemLot = new ArrayList<String>();
		for(int i = 0 ; i < domainList.get(0).getChildren().size(); i++) {
			String sysAction = domainList.get(0).getChildren().get(i).getSysAction();
			RecheckDetail recheckDetail = (RecheckDetail) domainList.get(0).getChildren().get(i).getDomain();
			if("delete".equals(sysAction)) {
				delIds.add(recheckDetail.getId());
				delItemQyt.add(recheckDetail.getItemQty());
			}
			if("add".equals(sysAction)) {
				addItemSns.add(recheckDetail.getItemSn());
				addItemQyt.add(recheckDetail.getItemQty());
				addWhId.add(recheckDetail.getWhId());
				addDistrictId.add(recheckDetail.getDistrictId());
				addStorageId.add(recheckDetail.getStorageId());
				addItemLot.add(recheckDetail.getItemLot());
			}
		}
		if(!delIds.isEmpty()) {
			//需要删除的itemSn
			List<Map<String,Object>> itemSn = BussRecheckInfo.getItemSn(delIds);
			for (int i = 0; i < delIds.size(); i++) {
				//修改物料SN状态  2在库
				BussRecheckInfo.editItemSn("2", itemSn.get(i).get("ITEM_SN").toString(), dataAuth,userId);
				 //删除物料详情
				BussRecheckInfo.delRecheckItem(delIds.get(i), dataAuth);     
				// 删除检验目表信息
				BussRecheckInfo.delInspectParentInfoByItemSn(itemSn.get(i).get("ITEM_SN").toString(), dataAuth, recheckDoc.getTestDoc());
		 		if(!addItemQyt.isEmpty() && addItemQyt.get(i) != null ) {
		 			qty = qty.divide(delItemQyt.get(i));
	    		}
			}
		}
    	for (int i = 0; i < addItemSns.size(); i++) {   
    		 //添加复检详细信息
    		RecheckDetail recheckDetail = (RecheckDetail) domainList.get(0).getChildren().get(i).getDomain();
    		String uuid1 = IdKit.fastSimpleUUID();
    		//添加的母本表信息
    		BussRecheckInfo.saveInspectParentInfo(uuid1, recheckDoc.getTestDoc(), addItemSns.get(i), addItemQyt.get(i), dataAuth,DateKit.currentTime(),userId);
    		RecheckDetail addRecheckDetail = new RecheckDetail();
    		addRecheckDetail.setDocId(recheckDoc.getId());
    		addRecheckDetail.setDataAuth(dataAuth);
    		addRecheckDetail.setId(uuid1);
    		addRecheckDetail.setItemSn(addItemSns.get(i));
    		addRecheckDetail.setItemQty(addItemQyt.get(i));
    		if(!addItemQyt.isEmpty() && addItemQyt.get(i) != null) {
        		qty = qty.add(addItemQyt.get(i));
    		}
    		addRecheckDetail.setWhId(addWhId.get(i));
    		addRecheckDetail.setDistrictId(addDistrictId.get(i));
    		addRecheckDetail.setStorageId(addStorageId.get(i));
    		addRecheckDetail.setItemLot(addItemLot.get(i));
    		//出库入库  人时间
    		//添加复检物料详情
    		BussRecheckInfo.saveRecheckDocDetail(addRecheckDetail);
    		//修改物料SN状态  13待检
    		BussRecheckInfo.editItemSn("13", addItemSns.get(i), dataAuth,userId);
    	}
    	recheckDoc.setItemQty(qty);
    	recheckDoc.setEditTime(DateKit.currentTime());
    	recheckDoc.setEditUser(userId);
    	BussRecheckInfo.editRecheckItem(recheckDoc);	
		return true;
	}
}
