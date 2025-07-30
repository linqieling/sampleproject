package moredev.productionctrl.technology.ecnchangemanage.service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.more.fw.api.common.AppToolService;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.api.storage.StorageService;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import com.more.mes.common.barcode.GetSnService;

import moredev.productionctrl.technology.ecnchangemanage.dao.ECNChangeManagDaoImpl;
import moredev.productionctrl.technology.ecnchangemanage.model.entity.CoEcnInfo;
import moredev.productionctrl.technology.ecnchangemanage.model.entity.CoEcnItem;
import moredev.productionctrl.technology.ecnchangemanage.model.entity.CoEcnProduct;

@Service
public class ECNChangeManagSreviceImpl  extends BaseServiceImpl<CoEcnInfo> implements IECNChangeManagSrevice {
	
	private ECNChangeManagDaoImpl ECNChangeManagDaoImpl = new ECNChangeManagDaoImpl();
	AppToolService appToolService = ServiceFacade.getAppToolService();
	private static final Logger LOGGER = LoggerFactory.getLogger(ECNChangeManagSreviceImpl.class);
	private static final StorageService storageService = ServiceFacade.getStorageService();
	
	@Override
	public Object getProjectDetails(JSONObject data){
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String modelId = data.optString("modelId");
		String projectNo = data.optString("projectNo");
		String itemCode = data.optString("itemCode");
		int page = data.optInt("page");
		int pageSize = data.optInt("pageSize");
		Pager pager = Pager.byPage(page, pageSize);
		return ECNChangeManagDaoImpl.getProjectDetails(modelId, projectNo, itemCode, userPrincipal.getDataAuth(), pager);
	}
	
	@Override
	@Transactional
	public Object saveEcnInfo(JSONObject data){
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		JSONObject mainInfo = data.optJSONObject("mainInfo");
		JSONArray ECNItemaddList = data.optJSONArray("ECNItemaddList");
		JSONArray ECNItemDelList = data.optJSONArray("ECNItemDelList");
		JSONArray ECNItemChangeQtyList = data.optJSONArray("ECNItemChangeQtyList");
		JSONArray ECNItemChangeItemList = data.optJSONArray("ECNItemChangeItemList");
		JSONObject EcnProductMap = data.optJSONObject("EcnProductMap");
		JSONArray receiveDepts = mainInfo.optJSONArray("receiveDept");
		String receiveDept = "";
		for(int i =0;i<receiveDepts.length();i++) {
			if(receiveDept == "") {
				receiveDept = receiveDepts.optString(i);
			}else {
				receiveDept= receiveDept + "," + receiveDepts.optString(i);
			}
		}
		
		//主表保存
		CoEcnInfo coEcnInfo = new CoEcnInfo();
		appToolService.addSysDefCol(coEcnInfo, userPrincipal);
		GetSnService gss = new GetSnService();
		String ecnNo = gss.getECNDocNum("", "", userPrincipal.getUserId(), userPrincipal.getDataAuth());// 获取ECN编号
		if (ecnNo.equals("NG:条码生成规则未配置")) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("条码生成规则未配置", "default_module"));
		}
		coEcnInfo.setEcnNo(ecnNo);
		coEcnInfo.setEcrNo(mainInfo.optString("ecrNo"));
		coEcnInfo.setModelId(mainInfo.optString("modelId"));
		coEcnInfo.setChangeType(mainInfo.optString("changeType"));
		coEcnInfo.setUrgency(mainInfo.optString("urgency"));
		coEcnInfo.setChangeTerm(mainInfo.optString("changeTerm"));
		coEcnInfo.setChangeRange(mainInfo.optString("changeRange"));
		coEcnInfo.setImportType(mainInfo.optString("importType"));
		coEcnInfo.setChangeReason(mainInfo.optString("changeReason"));
		coEcnInfo.setReceiveDept(receiveDept);
		Long startTime = mainInfo.optLong("startTime");
		if(startTime>0) {
			coEcnInfo.setStartTime(new Date(startTime));
		}
		Long endTime = mainInfo.optLong("endTime");
		if(endTime>0) {
			coEcnInfo.setEndTime(new Date(endTime));
		}
		coEcnInfo.setEcnState("1");
		JSONArray files = mainInfo.optJSONArray("filePath");
		
		if(files.length()>0) {
			String filePathId = IdKit.fastSimpleUUID();
			for(int i=0;i<files.length();i++) {
				JSONObject file = files.optJSONObject(i);
				ECNChangeManagDaoImpl.updateFileGroupId(filePathId, file.optString("id"));
			}
			coEcnInfo.setFilePath(filePathId);
		}
		
		ECNChangeManagDaoImpl.insertEcnInfo(coEcnInfo);
		
		//物料明细-新增物料 保存
		if(ECNItemaddList.length()>0) {
			for(int i=0;i<ECNItemaddList.length();i++) {
				JSONObject ECNItemadd = ECNItemaddList.optJSONObject(i);
				CoEcnItem coEcnItem = new CoEcnItem();
				appToolService.addSysDefCol(coEcnItem, userPrincipal);
				coEcnItem.setItemId(ECNItemadd.optString("ITEM_ID"));
				coEcnItem.setItemQty(ECNItemadd.optBigDecimal("ITEM_QTY", new BigDecimal(0)));
				coEcnItem.setProductStep(ECNItemadd.optString("PRODUCT_STEP"));
				coEcnItem.setChangeType("1");
				coEcnItem.setEcnId(coEcnInfo.getId());
				coEcnItem.setItemUnit(ECNItemadd.optString("ITEM_UNIT"));
				coEcnItem.setPointLocation(ECNItemadd.optString("POINT_LOCATION"));
				ECNChangeManagDaoImpl.insertEcnItem(coEcnItem);
			}
		}
		
		//物料明细-删除物料 保存
		if(ECNItemDelList.length()>0) {
			for(int i=0;i<ECNItemDelList.length();i++) {
				JSONObject ECNItemDel = ECNItemDelList.optJSONObject(i);
				CoEcnItem coEcnItem = new CoEcnItem();
				appToolService.addSysDefCol(coEcnItem, userPrincipal);
				coEcnItem.setItemId(ECNItemDel.optString("ITEM_ID"));
				coEcnItem.setItemQty(ECNItemDel.optBigDecimal("ITEM_QTY", new BigDecimal(0)));
				coEcnItem.setProductStep(ECNItemDel.optString("PRODUCT_STEP"));
				coEcnItem.setChangeType("2");
				coEcnItem.setEcnId(coEcnInfo.getId());
				coEcnItem.setItemUnit(ECNItemDel.optString("ITEM_UNIT"));
				coEcnItem.setPointLocation(ECNItemDel.optString("POINT_LOCATION"));
				coEcnItem.setBomId(ECNItemDel.optString("BOM_ID"));
				ECNChangeManagDaoImpl.insertEcnItem(coEcnItem);
			}
		}
		
		// 物料明细-用量变更 保存
		if(ECNItemChangeQtyList.length()>0) {
			for(int i=0;i<ECNItemChangeQtyList.length();i++) {
				JSONObject ECNItemChangeQty = ECNItemChangeQtyList.optJSONObject(i);
				CoEcnItem coEcnItem = new CoEcnItem();
				appToolService.addSysDefCol(coEcnItem, userPrincipal);
				coEcnItem.setItemId(ECNItemChangeQty.optString("ITEM_ID"));
				coEcnItem.setItemQty(ECNItemChangeQty.optBigDecimal("ITEM_QTY", new BigDecimal(0)));
				coEcnItem.setProductStep(ECNItemChangeQty.optString("PRODUCT_STEP"));
				coEcnItem.setChangeType("3");
				coEcnItem.setEcnId(coEcnInfo.getId());
				coEcnItem.setItemUnit(ECNItemChangeQty.optString("ITEM_UNIT"));
				coEcnItem.setPointLocation(ECNItemChangeQty.optString("POINT_LOCATION"));
				coEcnItem.setBomId(ECNItemChangeQty.optString("BOM_ID"));
				coEcnItem.setChangeQty(ECNItemChangeQty.optBigDecimal("CHANGE_QTY",  new BigDecimal(0)));
				ECNChangeManagDaoImpl.insertEcnItem(coEcnItem);
			}
		}
		
		// 物料明细-物料变更 保存
		if(ECNItemChangeItemList.length()>0) {
			for(int i=0;i<ECNItemChangeItemList.length();i++) {
				JSONObject ECNItemChangeItem = ECNItemChangeItemList.optJSONObject(i);
				CoEcnItem coEcnItem = new CoEcnItem();
				appToolService.addSysDefCol(coEcnItem, userPrincipal);
				coEcnItem.setItemId(ECNItemChangeItem.optString("ITEM_ID"));
				coEcnItem.setItemQty(ECNItemChangeItem.optBigDecimal("ITEM_QTY", new BigDecimal(0)));
				coEcnItem.setProductStep(ECNItemChangeItem.optString("PRODUCT_STEP"));
				coEcnItem.setChangeType("4");
				coEcnItem.setEcnId(coEcnInfo.getId());
				coEcnItem.setItemUnit(ECNItemChangeItem.optString("ITEM_UNIT"));
				coEcnItem.setPointLocation(ECNItemChangeItem.optString("POINT_LOCATION"));
				coEcnItem.setBomId(ECNItemChangeItem.optString("BOM_ID"));
				coEcnItem.setChangeQty(ECNItemChangeItem.optBigDecimal("CHANGE_QTY",  new BigDecimal(0)));
				coEcnItem.setChangeItemId(ECNItemChangeItem.optJSONArray("CHANGE_ITEM_ID").optString(0));
				ECNChangeManagDaoImpl.insertEcnItem(coEcnItem);
			}
		}
		
		// 产品处理方式
		if(EcnProductMap.length()>0) {
			CoEcnProduct coEcnProduct = new CoEcnProduct();
			appToolService.addSysDefCol(coEcnProduct, userPrincipal);
			coEcnProduct.setEcnId(coEcnInfo.getId());
			coEcnProduct.setWipHandel(EcnProductMap.optString("wipHandel"));
			coEcnProduct.setWipQty(EcnProductMap.optBigDecimal("wipQty", new BigDecimal(0)));
			Long wipDate = EcnProductMap.optLong("wipDate");
			if(wipDate>0) {
				coEcnProduct.setWipDate(new Date(wipDate));
			}
			coEcnProduct.setStockHandel(EcnProductMap.optString("stockHandel"));
			coEcnProduct.setStockQty(EcnProductMap.optBigDecimal("stockQty", new BigDecimal(0)));
			Long stockDate = EcnProductMap.optLong("stockDate");
			if(stockDate>0) {
				coEcnProduct.setStockDate(new Date(stockDate));
			}
			coEcnProduct.setOutHandel(EcnProductMap.optString("outHandel"));
			coEcnProduct.setOutQty(EcnProductMap.optBigDecimal("outQty", new BigDecimal(0)));
			Long outDate = EcnProductMap.optLong("outDate");
			if(outDate>0) {
				coEcnProduct.setOutDate(new Date(outDate));
			}
			ECNChangeManagDaoImpl.insertEcnProduct(coEcnProduct);
		}
		return Result.success("新增成功");
	}

	@Override
	public Object getECNItem(JSONObject data) {
		String ecnId = data.optString("ecnId");
		Map map = new HashMap();
		map.put("ECNItemaddList", ECNChangeManagDaoImpl.getEcnItem(ecnId, "1"));
		map.put("ECNItemDelList", ECNChangeManagDaoImpl.getEcnItem(ecnId, "2"));
		map.put("ECNItemChangeQtyList", ECNChangeManagDaoImpl.getEcnItem(ecnId, "3"));
		map.put("ECNItemChangeItemList", ECNChangeManagDaoImpl.getEcnItem(ecnId, "4"));
		return map;
	}

	@Override
	@Transactional
	public Object editECNInfo(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		JSONObject mainInfo = data.optJSONObject("mainInfo");
		JSONArray ECNItemaddList = data.optJSONArray("ECNItemaddList");
		JSONArray ECNItemDelList = data.optJSONArray("ECNItemDelList");
		JSONArray ECNItemChangeQtyList = data.optJSONArray("ECNItemChangeQtyList");
		JSONArray ECNItemChangeItemList = data.optJSONArray("ECNItemChangeItemList");
		JSONObject EcnProductMap = data.optJSONObject("EcnProductMap");
		JSONArray receiveDepts = mainInfo.optJSONArray("receiveDept");
		String receiveDept = "";
		for(int i =0;i<receiveDepts.length();i++) {
			if(receiveDept == "") {
				receiveDept = receiveDepts.optString(i);
			}else {
				receiveDept= receiveDept + "," + receiveDepts.optString(i);
			}
		}
		
		//主表保存
		CoEcnInfo coEcnInfo = new CoEcnInfo();
		appToolService.editSysDefCol(coEcnInfo, userPrincipal);
		coEcnInfo.setId(mainInfo.optString("ecnId"));
		coEcnInfo.setChangeType(mainInfo.optString("changeType"));
		coEcnInfo.setUrgency(mainInfo.optString("urgency"));
		coEcnInfo.setChangeTerm(mainInfo.optString("changeTerm"));
		coEcnInfo.setChangeRange(mainInfo.optString("changeRange"));
		coEcnInfo.setImportType(mainInfo.optString("importType"));
		coEcnInfo.setChangeReason(mainInfo.optString("changeReason"));
		coEcnInfo.setReceiveDept(receiveDept);
		Long startTime = mainInfo.optLong("startTime");
		if(startTime>0) {
			coEcnInfo.setStartTime(new Date(startTime));
		}
		Long endTime = mainInfo.optLong("endTime");
		if(endTime>0) {
			coEcnInfo.setEndTime(new Date(endTime));
		}
		
		Map<String,Object> map = ECNChangeManagDaoImpl.getFileGroupId(coEcnInfo.getId());
		JSONArray files = mainInfo.optJSONArray("filePath");
		if(StrKit.isNotBlank(map) && map.size()>0 && StrKit.isNotBlank(map.get("FILE_PATH"))) {
			List<Map<String,Object>> fileList = ECNChangeManagDaoImpl.getFilePath(map.get("FILE_PATH").toString());
			if(StrKit.isNotBlank(fileList) && fileList.size()>0) {
				if(files.length()>0) {
					
					for(int i=0;i<files.length();i++) {
						JSONObject file = files.optJSONObject(i);
						ECNChangeManagDaoImpl.updateFileGroupId(map.get("FILE_PATH").toString(), file.optString("id"));
					}
					
					for(int j=0;j<fileList.size();j++) {
						Map<String,Object> file1 = fileList.get(j);
						boolean flag = false;
						for(int z=0; z<files.length();z++) {
							JSONObject file2 = files.optJSONObject(z);
							if(file2.optString("id").equals(file1.get("ID"))) {
								flag = true;
								break;
							}
						}
						if(!flag) {
							this.deleteFile(file1.get("ID").toString(), file1.get("PATH").toString());
						}
					}
					
				}else {
					for(int i=0;i<fileList.size();i++) {
						Map<String,Object> file = fileList.get(i);
						this.deleteFile(file.get("ID").toString(), file.get("PATH").toString());
					}
					coEcnInfo.setFilePath("");
				}				
			}else {
				for(int i=0;i<files.length();i++) {
					JSONObject file = files.optJSONObject(i);
					ECNChangeManagDaoImpl.updateFileGroupId(map.get("FILE_PATH").toString(), file.optString("id"));
				}
			}
		}else if(files.length()>0) {
			String filePathId = IdKit.fastSimpleUUID();
			for(int i=0;i<files.length();i++) {
				JSONObject file = files.optJSONObject(i);
				ECNChangeManagDaoImpl.updateFileGroupId(filePathId, file.optString("id"));
			}
			coEcnInfo.setFilePath(filePathId);
		}
		
		ECNChangeManagDaoImpl.editEcnInfo(coEcnInfo);
		
		//删除已有ecn物料信息
		ECNChangeManagDaoImpl.deleteEcnItem(coEcnInfo.getId());
		
		//物料明细-新增物料 保存
		if(ECNItemaddList.length()>0) {
			for(int i=0;i<ECNItemaddList.length();i++) {
				JSONObject ECNItemadd = ECNItemaddList.optJSONObject(i);
				CoEcnItem coEcnItem = new CoEcnItem();
				appToolService.addSysDefCol(coEcnItem, userPrincipal);
				coEcnItem.setItemId(ECNItemadd.optString("ITEM_ID"));
				coEcnItem.setItemQty(ECNItemadd.optBigDecimal("ITEM_QTY", new BigDecimal(0)));
				coEcnItem.setProductStep(ECNItemadd.optString("PRODUCT_STEP"));
				coEcnItem.setChangeType("1");
				coEcnItem.setEcnId(coEcnInfo.getId());
				coEcnItem.setItemUnit(ECNItemadd.optString("ITEM_UNIT"));
				coEcnItem.setPointLocation(ECNItemadd.optString("POINT_LOCATION"));
				ECNChangeManagDaoImpl.insertEcnItem(coEcnItem);
			}
		}
		
		//物料明细-删除物料 保存
		if(ECNItemDelList.length()>0) {
			for(int i=0;i<ECNItemDelList.length();i++) {
				JSONObject ECNItemDel = ECNItemDelList.optJSONObject(i);
				CoEcnItem coEcnItem = new CoEcnItem();
				appToolService.addSysDefCol(coEcnItem, userPrincipal);
				coEcnItem.setItemId(ECNItemDel.optString("ITEM_ID"));
				coEcnItem.setItemQty(ECNItemDel.optBigDecimal("ITEM_QTY", new BigDecimal(0)));
				coEcnItem.setProductStep(ECNItemDel.optString("PRODUCT_STEP"));
				coEcnItem.setChangeType("2");
				coEcnItem.setEcnId(coEcnInfo.getId());
				coEcnItem.setItemUnit(ECNItemDel.optString("ITEM_UNIT"));
				coEcnItem.setPointLocation(ECNItemDel.optString("POINT_LOCATION"));
				coEcnItem.setBomId(ECNItemDel.optString("BOM_ID"));
				ECNChangeManagDaoImpl.insertEcnItem(coEcnItem);
			}
		}
		
		// 物料明细-用量变更 保存
		if(ECNItemChangeQtyList.length()>0) {
			for(int i=0;i<ECNItemChangeQtyList.length();i++) {
				JSONObject ECNItemChangeQty = ECNItemChangeQtyList.optJSONObject(i);
				CoEcnItem coEcnItem = new CoEcnItem();
				appToolService.addSysDefCol(coEcnItem, userPrincipal);
				coEcnItem.setItemId(ECNItemChangeQty.optString("ITEM_ID"));
				coEcnItem.setItemQty(ECNItemChangeQty.optBigDecimal("ITEM_QTY", new BigDecimal(0)));
				coEcnItem.setProductStep(ECNItemChangeQty.optString("PRODUCT_STEP"));
				coEcnItem.setChangeType("3");
				coEcnItem.setEcnId(coEcnInfo.getId());
				coEcnItem.setItemUnit(ECNItemChangeQty.optString("ITEM_UNIT"));
				coEcnItem.setPointLocation(ECNItemChangeQty.optString("POINT_LOCATION"));
				coEcnItem.setBomId(ECNItemChangeQty.optString("BOM_ID"));
				coEcnItem.setChangeQty(ECNItemChangeQty.optBigDecimal("CHANGE_QTY",  new BigDecimal(0)));
				ECNChangeManagDaoImpl.insertEcnItem(coEcnItem);
			}
		}
		
		// 物料明细-物料变更 保存
		if(ECNItemChangeItemList.length()>0) {
			for(int i=0;i<ECNItemChangeItemList.length();i++) {
				JSONObject ECNItemChangeItem = ECNItemChangeItemList.optJSONObject(i);
				CoEcnItem coEcnItem = new CoEcnItem();
				appToolService.addSysDefCol(coEcnItem, userPrincipal);
				coEcnItem.setItemId(ECNItemChangeItem.optString("ITEM_ID"));
				coEcnItem.setItemQty(ECNItemChangeItem.optBigDecimal("ITEM_QTY", new BigDecimal(0)));
				coEcnItem.setProductStep(ECNItemChangeItem.optString("PRODUCT_STEP"));
				coEcnItem.setChangeType("4");
				coEcnItem.setEcnId(coEcnInfo.getId());
				coEcnItem.setItemUnit(ECNItemChangeItem.optString("ITEM_UNIT"));
				coEcnItem.setPointLocation(ECNItemChangeItem.optString("POINT_LOCATION"));
				coEcnItem.setBomId(ECNItemChangeItem.optString("BOM_ID"));
				coEcnItem.setChangeQty(ECNItemChangeItem.optBigDecimal("CHANGE_QTY",  new BigDecimal(0)));
				coEcnItem.setChangeItemId(ECNItemChangeItem.optJSONArray("CHANGE_ITEM_ID").optString(0));
				ECNChangeManagDaoImpl.insertEcnItem(coEcnItem);
			}
		}
		
		//删除已有ecn产品处理方式
		ECNChangeManagDaoImpl.deleteEcnProduct(coEcnInfo.getId());
		
		// 产品处理方式
		if(EcnProductMap.length()>0) {
			CoEcnProduct coEcnProduct = new CoEcnProduct();
			appToolService.addSysDefCol(coEcnProduct, userPrincipal);
			coEcnProduct.setEcnId(coEcnInfo.getId());
			coEcnProduct.setWipHandel(EcnProductMap.optString("wipHandel"));
			coEcnProduct.setWipQty(EcnProductMap.optBigDecimal("wipQty", new BigDecimal(0)));
			Long wipDate = EcnProductMap.optLong("wipDate");
			if(wipDate>0) {
				coEcnProduct.setWipDate(new Date(wipDate));
			}
			coEcnProduct.setStockHandel(EcnProductMap.optString("stockHandel"));
			coEcnProduct.setStockQty(EcnProductMap.optBigDecimal("stockQty", new BigDecimal(0)));
			Long stockDate = EcnProductMap.optLong("stockDate");
			if(stockDate>0) {
				coEcnProduct.setStockDate(new Date(stockDate));
			}
			coEcnProduct.setOutHandel(EcnProductMap.optString("outHandel"));
			coEcnProduct.setOutQty(EcnProductMap.optBigDecimal("outQty", new BigDecimal(0)));
			Long outDate = EcnProductMap.optLong("outDate");
			if(outDate>0) {
				coEcnProduct.setOutDate(new Date(outDate));
			}
			ECNChangeManagDaoImpl.insertEcnProduct(coEcnProduct);
		}
		return Result.success("修改成功");
	}
	
	@Override
	@Transactional
	public Object deleteECNInfo(JSONObject data) {
		
		String ecnIds = data.optString("ecnIds");
		String[] ecnId = ecnIds.split(",");
		if(StrKit.isNotBlank(ecnIds) && ecnId.length>0) {
			for(int i=0;i<ecnId.length;i++) {
				Map<String,Object> map = ECNChangeManagDaoImpl.getFileGroupId(ecnId[i]);
				ECNChangeManagDaoImpl.deleteEcnInfo(ecnId[i]);
				ECNChangeManagDaoImpl.deleteEcnItem(ecnId[i]);
				ECNChangeManagDaoImpl.deleteEcnProduct(ecnId[i]);
				if(StrKit.isNotBlank(map) && map.size()>0 && StrKit.isNotBlank(map.get("FILE_PATH"))) {
					List<Map<String,Object>> fileList = ECNChangeManagDaoImpl.getFilePath(map.get("FILE_PATH").toString());
					if(StrKit.isNotBlank(fileList) && fileList.size()>0) {
						for(int j=0;j<fileList.size();j++) {
							Map<String,Object> file = fileList.get(j);
							this.deleteFile(file.get("ID").toString(), file.get("PATH").toString());
						}
					}
				}
				
			}
		}
		
		return Result.success("删除成功");
	}
	
	
	public void deleteFile(String fileId,String filePath) {
		try {
			ServiceFacade.getStorageService().deleteProtectFile(filePath);
			ServiceFacade.getStorageService().deletePublicFile(filePath);
			String sql= "delete from ms_upload_file where id = ?";
			ServiceFacade.getDaoSupport().executeSQL(sql,fileId);
		}catch (Exception e) {
			LOGGER.info("存储文件删除失败,异常信息:{}"+ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("存储文件删除失败", "default_module"));
		}
	}

	@Override
	public Object submitExamine(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String ecnId = data.optString("ecnId");
		CoEcnInfo coEcnInfo = new CoEcnInfo();
		appToolService.editSysDefCol(coEcnInfo, userPrincipal);
		coEcnInfo.setId(ecnId);
		coEcnInfo.setEcnState("2");
		ECNChangeManagDaoImpl.editEcnInfo(coEcnInfo);
//		ECNChangeManagDaoImpl.updateEcnState(ecnId, "2");
		return Result.success("提交成功");
	}

	@Override
	public Object examine(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		CoEcnInfo coEcnInfo = new CoEcnInfo();
		appToolService.editSysDefCol(coEcnInfo, userPrincipal);
		coEcnInfo.setId(data.optString("ecnId"));
		coEcnInfo.setAuditMemo(data.optString("auditMemo"));
		coEcnInfo.setAuditTime(DateKit.currentTime());
		coEcnInfo.setAuditUser(userPrincipal.getUserId());
		coEcnInfo.setEcnState(data.optString("ecnState"));
		ECNChangeManagDaoImpl.editEcnInfo(coEcnInfo);
		return Result.success("审核成功");
	}

	@Override
	public Object getProQty(String modelCode, String dataAuth) {
		// TODO Auto-generated method stub
		return ECNChangeManagDaoImpl.getProQty(modelCode,dataAuth);
		
	}

	@Override
	public Object getStockInfo(String modelCode, String dataAuth) {
		// TODO Auto-generated method stub
		return ECNChangeManagDaoImpl.getStockInfo(modelCode,dataAuth);
		
	}

	@Override
	public Object getOutInfo(String modelCode, String dataAuth) {
		// TODO Auto-generated method stub
		return ECNChangeManagDaoImpl.getOutInfo(modelCode,dataAuth);
		
	}
}
