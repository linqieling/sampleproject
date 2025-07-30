package com.more.mes.base.wms.wmsstock.vo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

public class WmsStockVo {
	/**
	* 物料SN
	*/
	@BussVirtualColumn
	@JsonProperty("itemSn")
	private String itemSn;
	
	
	/**
	* 物料SNOp
	*/
	@BussVirtualColumn
	@JsonProperty("itemSnOp")
	private String itemSnOp;


	/**
	* 物料料号
	*/
	@BussVirtualColumn
	@JsonProperty("itemCode")
	private ArrayList<String> itemCode;
	
	/**
	* 物料料号OP
	*/
	@BussVirtualColumn
	@JsonProperty("itemCodeOp")
	private String itemCodeOp;
	
	/**
	* 仓库
	*/
	@BussVirtualColumn
	@JsonProperty("whCode")
	private ArrayList<String> whCode;
	
	
	/**
	* 仓库Op
	*/
	@BussVirtualColumn
	@JsonProperty("whCodeOp")
	private String whCodeOp;
	
	/**
	* 库区
	*/
	@BussVirtualColumn
	@JsonProperty("districtCode")
	private ArrayList<String> districtCode;
	
	/**
	* 库区Op
	*/
	@BussVirtualColumn
	@JsonProperty("districtCodeOp")
	private String districtCodeOp;
	/**
	* 库位Op
	*/
	@BussVirtualColumn
	@JsonProperty("storageCodeOp")
	private String storageCodeOp;
	
	/**
	* 库位
	*/
	@BussVirtualColumn
	@JsonProperty("storageCode")
	private ArrayList<String> storageCode;
	
	/**
	* 物料状态
	*/
	@BussVirtualColumn
	@JsonProperty("status")
	private ArrayList<String> status;
	
	
	/**
	* 物料状态Op
	*/
	@BussVirtualColumn
	@JsonProperty("statusOp")
	private String statusOp;
	
	/**
	* 供应商
	*/
	@BussVirtualColumn
	@JsonProperty("supplierCode")
	private ArrayList<String> supplierCode;
	
	/**
	* 供应商Op
	*/
	@BussVirtualColumn
	@JsonProperty("supplierCode")
	private String supplierCodeOp;
	
	/**
	* 客户
	*/
	@BussVirtualColumn
	@JsonProperty("custCode")
	private ArrayList<String> custCode;
	
	
	/**
	* 客户Op
	*/
	@BussVirtualColumn
	@JsonProperty("custCodeOp")
	private String custCodeOp;
	
	/**
	*物料品名
	*/
	@BussVirtualColumn
	@JsonProperty("itemName")
	private String itemName;
	
	/**
	*物料品名OP
	*/
	@BussVirtualColumn
	@JsonProperty("itemNameOp")
	private String itemNameOp;
	
	/**
	* 物料规格
	*/
	@BussVirtualColumn
	@JsonProperty("itemSpec")
	private String itemSpec;
	
	/**
	* 物料规格OP
	*/
	@BussVirtualColumn
	@JsonProperty("itemSpecOp")
	private String itemSpecOp;
	
	/**
	* 机型
	*/
	@BussVirtualColumn
	@JsonProperty("itemModel")
	private String itemModel;
	
	/**
	* 机型OP
	*/
	@BussVirtualColumn
	@JsonProperty("itemModelOp")
	private String itemModelOp;
	
	/**
	* 物料分组
	*/
	@BussVirtualColumn
	@JsonProperty("itemGenre")
	private ArrayList<String> itemGenre;
	
	/**
	* 物料分组Op
	*/
	@BussVirtualColumn
	@JsonProperty("itemGenreOp")
	private String itemGenreOp;
	/**
	* 存货类别
	*/
	@BussVirtualColumn
	@JsonProperty("itemType")
	private ArrayList<String> itemType;
	
	/**
	* 存货类别Op
	*/
	@BussVirtualColumn
	@JsonProperty("itemTypeOp")
	private String itemTypeOp;
	
	/**
	* 物料ABC类
	*/
	@BussVirtualColumn
	@JsonProperty("abcTypye")
	private ArrayList<String> abcTypye;
	
	
	/**
	* 物料ABC类Op
	*/
	@BussVirtualColumn
	@JsonProperty("abcTypyeOp")
	private String abcTypyeOp;
	
	/**
	* 生产分类
	*/
	@BussVirtualColumn
	@JsonProperty("itemAttr")
	private ArrayList<String> itemAttr;
	
	/**
	* 生产分类Op
	*/
	@BussVirtualColumn
	@JsonProperty("itemAttrOp")
	private String itemAttrOp;
	
	/**
	* 容器SN
	*/
	@BussVirtualColumn
	@JsonProperty("packFirst")
	private String packFirst;
	
	/**
	* 容器SNOp
	*/
	@BussVirtualColumn
	@JsonProperty("packFirstOp")
	private String packFirstOp;
	/**
	* 批次号
	*/
	@BussVirtualColumn
	@JsonProperty("itemLot")
	private String itemLot;
	
	/**
	* 批次号Op
	*/
	@BussVirtualColumn
	@JsonProperty("itemLotOp")
	private String itemLotOp;
	/**
	* 入库单号
	*/
	@BussVirtualColumn
	@JsonProperty("inDoc")
	private String inDoc;
	
	/**
	* 入库单号Op
	*/
	@BussVirtualColumn
	@JsonProperty("inDocOp")
	private String inDocOp;
	
	/**
	* 出库单号
	*/
	@BussVirtualColumn
	@JsonProperty("outDoc")
	private String outDoc;
	
	/**
	* 出库单号Op
	*/
	@BussVirtualColumn
	@JsonProperty("outDocOp")
	private String outDocOp;
	
	/**
	* 亮灯单号
	*/
	@BussVirtualColumn
	@JsonProperty("lightDoc")
	private String lightDoc;
	
	/**
	* 亮灯单号Op
	*/
	@BussVirtualColumn
	@JsonProperty("lightDocOp")
	private String lightDocOp;
	

	/**
	* 是否冻结
	*/
	@BussVirtualColumn
	@JsonProperty("isFreeze")
	private ArrayList<String> isFreeze;
	
	/**
	* 是否冻结Op
	*/
	@BussVirtualColumn
	@JsonProperty("isFreezeOp")
	private String isFreezeOp;
	
	/**
	* 亮灯标识Op
	*/
	@BussVirtualColumn
	@JsonProperty("lightStatusOp")
	private String lightStatusOp;
	
	/**
	* 亮灯标识
	*/
	@BussVirtualColumn
	@JsonProperty("lightStatus")
	private ArrayList<String> lightStatus;
	
	
	
	/**
	* 汇总仓库
	*/
	@BussVirtualColumn
	@JsonProperty("1")
	private String groupWh;
	
	/**
	* 汇总供应商
	*/
	@BussVirtualColumn
	@JsonProperty("2")
	private String groupSupplier;
	
	/**
	* 汇总客户
	*/
	@BussVirtualColumn
	@JsonProperty("3")
	private String groupCustome;
	
	/**
	* 汇总批次号
	*/
	@BussVirtualColumn
	@JsonProperty("4")
	private String groupItemLot;
	
	/**
	* 汇总物料分组
	*/
	@BussVirtualColumn
	@JsonProperty("5")
	private String groupItemAttr;
	
	/**
	* 汇总存货类别
	*/
	@BussVirtualColumn
	@JsonProperty("6")
	private String groupItemType;
	
	
	/**
	* 汇总机型
	*/
	@BussVirtualColumn
	@JsonProperty("7")
	private String groupItemModel;
	
	/**
	* 汇总物料ABC类
	*/
	@BussVirtualColumn
	@JsonProperty("8")
	private String groupAbcType;
	
	
	/**
	* 汇总物料状态
	*/
	@BussVirtualColumn
	@JsonProperty("9")
	private String groupStatus;
	


	/**
	* 初始页数
	*/
	@BussVirtualColumn
	@JsonProperty("offset")
	private int offset;
	

	/**
	* 分页数
	*/
	@BussVirtualColumn
	@JsonProperty("limit")
	private int limit;


	public String getItemSn() {
		return itemSn;
	}


	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}


	public String getItemSnOp() {
		return itemSnOp;
	}


	public void setItemSnOp(String itemSnOp) {
		this.itemSnOp = itemSnOp;
	}


	public ArrayList<String> getItemCode() {
		return itemCode;
	}


	public void setItemCode(ArrayList<String> itemCode) {
		this.itemCode = itemCode;
	}


	public String getItemCodeOp() {
		return itemCodeOp;
	}


	public void setItemCodeOp(String itemCodeOp) {
		this.itemCodeOp = itemCodeOp;
	}


	public ArrayList<String> getWhCode() {
		return whCode;
	}


	public void setWhCode(ArrayList<String> whCode) {
		this.whCode = whCode;
	}


	public String getWhCodeOp() {
		return whCodeOp;
	}


	public void setWhCodeOp(String whCodeOp) {
		this.whCodeOp = whCodeOp;
	}


	public ArrayList<String> getDistrictCode() {
		return districtCode;
	}


	public void setDistrictCode(ArrayList<String> districtCode) {
		this.districtCode = districtCode;
	}


	public String getDistrictCodeOp() {
		return districtCodeOp;
	}


	public void setDistrictCodeOp(String districtCodeOp) {
		this.districtCodeOp = districtCodeOp;
	}


	public String getStorageCodeOp() {
		return storageCodeOp;
	}


	public void setStorageCodeOp(String storageCodeOp) {
		this.storageCodeOp = storageCodeOp;
	}


	public ArrayList<String> getStorageCode() {
		return storageCode;
	}


	public void setStorageCode(ArrayList<String> storageCode) {
		this.storageCode = storageCode;
	}


	public ArrayList<String> getStatus() {
		return status;
	}


	public void setStatus(ArrayList<String> status) {
		this.status = status;
	}


	public String getStatusOp() {
		return statusOp;
	}


	public void setStatusOp(String statusOp) {
		this.statusOp = statusOp;
	}


	public ArrayList<String> getSupplierCode() {
		return supplierCode;
	}


	public void setSupplierCode(ArrayList<String> supplierCode) {
		this.supplierCode = supplierCode;
	}


	public String getSupplierCodeOp() {
		return supplierCodeOp;
	}


	public void setSupplierCodeOp(String supplierCodeOp) {
		this.supplierCodeOp = supplierCodeOp;
	}


	public ArrayList<String> getCustCode() {
		return custCode;
	}


	public void setCustCode(ArrayList<String> custCode) {
		this.custCode = custCode;
	}


	public String getCustCodeOp() {
		return custCodeOp;
	}


	public void setCustCodeOp(String custCodeOp) {
		this.custCodeOp = custCodeOp;
	}


	public String getItemName() {
		return itemName;
	}


	public void setItemName(String itemName) {
		this.itemName = itemName;
	}


	public String getItemNameOp() {
		return itemNameOp;
	}


	public void setItemNameOp(String itemNameOp) {
		this.itemNameOp = itemNameOp;
	}


	public String getItemSpec() {
		return itemSpec;
	}


	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}


	public String getItemSpecOp() {
		return itemSpecOp;
	}


	public void setItemSpecOp(String itemSpecOp) {
		this.itemSpecOp = itemSpecOp;
	}


	public String getItemModel() {
		return itemModel;
	}


	public void setItemModel(String itemModel) {
		this.itemModel = itemModel;
	}


	public String getItemModelOp() {
		return itemModelOp;
	}


	public void setItemModelOp(String itemModelOp) {
		this.itemModelOp = itemModelOp;
	}


	public ArrayList<String> getItemGenre() {
		return itemGenre;
	}


	public void setItemGenre(ArrayList<String> itemGenre) {
		this.itemGenre = itemGenre;
	}


	public String getItemGenreOp() {
		return itemGenreOp;
	}


	public void setItemGenreOp(String itemGenreOp) {
		this.itemGenreOp = itemGenreOp;
	}


	public ArrayList<String> getItemType() {
		return itemType;
	}


	public void setItemType(ArrayList<String> itemType) {
		this.itemType = itemType;
	}


	public String getItemTypeOp() {
		return itemTypeOp;
	}


	public void setItemTypeOp(String itemTypeOp) {
		this.itemTypeOp = itemTypeOp;
	}


	public ArrayList<String> getAbcTypye() {
		return abcTypye;
	}


	public void setAbcTypye(ArrayList<String> abcTypye) {
		this.abcTypye = abcTypye;
	}


	public String getAbcTypyeOp() {
		return abcTypyeOp;
	}


	public void setAbcTypyeOp(String abcTypyeOp) {
		this.abcTypyeOp = abcTypyeOp;
	}


	public ArrayList<String> getItemAttr() {
		return itemAttr;
	}


	public void setItemAttr(ArrayList<String> itemAttr) {
		this.itemAttr = itemAttr;
	}


	public String getItemAttrOp() {
		return itemAttrOp;
	}


	public void setItemAttrOp(String itemAttrOp) {
		this.itemAttrOp = itemAttrOp;
	}


	public String getPackFirst() {
		return packFirst;
	}


	public void setPackFirst(String packFirst) {
		this.packFirst = packFirst;
	}


	public String getPackFirstOp() {
		return packFirstOp;
	}


	public void setPackFirstOp(String packFirstOp) {
		this.packFirstOp = packFirstOp;
	}


	public String getItemLot() {
		return itemLot;
	}


	public void setItemLot(String itemLot) {
		this.itemLot = itemLot;
	}


	public String getItemLotOp() {
		return itemLotOp;
	}


	public void setItemLotOp(String itemLotOp) {
		this.itemLotOp = itemLotOp;
	}


	public String getInDoc() {
		return inDoc;
	}


	public void setInDoc(String inDoc) {
		this.inDoc = inDoc;
	}


	public String getInDocOp() {
		return inDocOp;
	}


	public void setInDocOp(String inDocOp) {
		this.inDocOp = inDocOp;
	}


	public String getOutDoc() {
		return outDoc;
	}


	public void setOutDoc(String outDoc) {
		this.outDoc = outDoc;
	}


	public String getOutDocOp() {
		return outDocOp;
	}


	public void setOutDocOp(String outDocOp) {
		this.outDocOp = outDocOp;
	}


	public String getLightDoc() {
		return lightDoc;
	}


	public void setLightDoc(String lightDoc) {
		this.lightDoc = lightDoc;
	}


	public String getLightDocOp() {
		return lightDocOp;
	}


	public void setLightDocOp(String lightDocOp) {
		this.lightDocOp = lightDocOp;
	}


	public ArrayList<String> getIsFreeze() {
		return isFreeze;
	}


	public void setIsFreeze(ArrayList<String> isFreeze) {
		this.isFreeze = isFreeze;
	}


	public String getIsFreezeOp() {
		return isFreezeOp;
	}


	public void setIsFreezeOp(String isFreezeOp) {
		this.isFreezeOp = isFreezeOp;
	}


	public String getLightStatusOp() {
		return lightStatusOp;
	}


	public void setLightStatusOp(String lightStatusOp) {
		this.lightStatusOp = lightStatusOp;
	}


	public ArrayList<String> getLightStatus() {
		return lightStatus;
	}


	public void setLightStatus(ArrayList<String> lightStatus) {
		this.lightStatus = lightStatus;
	}


	public String getGroupWh() {
		return groupWh;
	}


	public void setGroupWh(String groupWh) {
		this.groupWh = groupWh;
	}


	public String getGroupSupplier() {
		return groupSupplier;
	}


	public void setGroupSupplier(String groupSupplier) {
		this.groupSupplier = groupSupplier;
	}


	public String getGroupCustome() {
		return groupCustome;
	}


	public void setGroupCustome(String groupCustome) {
		this.groupCustome = groupCustome;
	}


	public String getGroupItemLot() {
		return groupItemLot;
	}


	public void setGroupItemLot(String groupItemLot) {
		this.groupItemLot = groupItemLot;
	}


	public String getGroupItemAttr() {
		return groupItemAttr;
	}


	public void setGroupItemAttr(String groupItemAttr) {
		this.groupItemAttr = groupItemAttr;
	}


	public String getGroupItemType() {
		return groupItemType;
	}


	public void setGroupItemType(String groupItemType) {
		this.groupItemType = groupItemType;
	}


	public String getGroupItemModel() {
		return groupItemModel;
	}


	public void setGroupItemModel(String groupItemModel) {
		this.groupItemModel = groupItemModel;
	}


	public String getGroupAbcType() {
		return groupAbcType;
	}


	public void setGroupAbcType(String groupAbcType) {
		this.groupAbcType = groupAbcType;
	}


	public String getGroupStatus() {
		return groupStatus;
	}


	public void setGroupStatus(String groupStatus) {
		this.groupStatus = groupStatus;
	}


	public int getOffset() {
		return offset;
	}


	public void setOffset(int offset) {
		this.offset = offset;
	}


	public int getLimit() {
		return limit;
	}


	public void setLimit(int limit) {
		this.limit = limit;
	}
	
	


	
}
