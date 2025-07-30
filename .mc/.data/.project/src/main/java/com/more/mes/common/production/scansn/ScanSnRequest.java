package com.more.mes.common.production.scansn;

import java.io.Serializable;
import java.util.List;

import moredev.productionctrl.packmanage.packoperation.model.vo.TechItemDetailDto;

/**
 * @Title 生产过程扫码公共请求类
 * @Description 生产过程扫码公共请求类
 * @ClassName ScanSnRequest
 * @Author zhoujun
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-4-26 zhoujun 创建类
 */
public class ScanSnRequest implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 工作中心ID
	 */
	private String workStationId;

	/**
	 * 工作中心编码
	 */
	private String workStationSn;

	/**
	 * 工序ID
	 */
	private String groupId;
	/**
	 * 工序编号
	 */
	private String groupCode;

	/**
	 * 工序名称
	 */
	private String groupName;

	/**
	 * 批次号
	 */
	private String itemSn;

	/**
	 * 条码SN
	 */
	private String sn;

	/**
	 * 制令单编号
	 */
	private String moNumber;

	/**
	 * 零件号
	 */
	private String customerPn;

	/**
	 * 产品料号
	 */
	private String modelCode;
	/**
	 * 产品名称
	 */
	private String modelName;
	/**
	 * 产品规格
	 */
	private String modelSpec;

	/**
	 * 业务编码(质量检验业务编码)
	 */
	private String bussCode;

	/**
	 * 检验单号（检验业务时使用）
	 */
	private String docNo;

	/**
	 * 扫码来源（扫码动作的来源分为 生产作业、检验作业、巡检作业、复检作业 ）
	 */
	private String scanSnResource;

	/**
	 * 动作类型，类型枚举见：ProductWorkTypeEnum 枚举
	 */
	private String type;

	/**
	 * 多语言语种
	 */
	private String lang;

	/**
	 * 数量
	 */
	private String qty;

	/**
	 * 当前工序是否是工艺中最开始的工序
	 */
	private String isFirstInput;

	/**
	 * 下一工序ID
	 */
	private String nextGroupId;

	/**
	 * 不良代码，多个使用"|"符分隔
	 */
	private String ecStr;

	/**
	 * 设备ID
	 */
	private String deviceId;

	/**
	 * 设备SN
	 */
	private String deviceSn;

	/**
	 * 设备名称
	 */
	private String deviceName;

	/**
	 * 产品生产关键物料信息(装配作业页面请求用)
	 */
	private List<TechItemDetailDto> techItemDetailList;

	/**
	 * 回火炉炉号(回火过站请求用)
	 */
	private String furnaceNo;

	/**
	 * 回火批次号(回火过站请求用)
	 */
	private String temperingBatchNo;

	public String getWorkStationId() {
		return workStationId;
	}

	public String getWorkStationSn() {
		return workStationSn;
	}

	public String getSn() {
		return sn;
	}

	public String getMoNumber() {
		return moNumber;
	}

	public String getCustomerPn() {
		return customerPn;
	}

	public String getModelCode() {
		return modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getType() {
		return type;
	}

	public void setWorkStationId(String workStationId) {
		this.workStationId = workStationId;
	}

	public void setWorkStationSn(String workStationSn) {
		this.workStationSn = workStationSn;
	}

	public void setSn(String sn) {
		this.sn = sn;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public void setCustomerPn(String customerPn) {
		this.customerPn = customerPn;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getLang() {
		return lang;
	}

	public void setLang(String lang) {
		this.lang = lang;
	}

	public String getQty() {
		return qty;
	}

	public void setQty(String qty) {
		this.qty = qty;
	}

	public String getIsFirstInput() {
		return isFirstInput;
	}

	public void setIsFirstInput(String isFirstInput) {
		this.isFirstInput = isFirstInput;
	}

	public String getNextGroupId() {
		return nextGroupId;
	}

	public void setNextGroupId(String nextGroupId) {
		this.nextGroupId = nextGroupId;
	}

	public String getEcStr() {
		return ecStr;
	}

	public void setEcStr(String ecStr) {
		this.ecStr = ecStr;
	}

	public String getDeviceId() {
		return deviceId;
	}

	public String getDeviceSn() {
		return deviceSn;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}

	public void setDeviceSn(String deviceSn) {
		this.deviceSn = deviceSn;
	}

	public List<TechItemDetailDto> getTechItemDetailList() {
		return techItemDetailList;
	}

	public void setTechItemDetailList(List<TechItemDetailDto> techItemDetailList) {
		this.techItemDetailList = techItemDetailList;
	}

	public String getGroupId() {
		return groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getItemSn() {
		return itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getBussCode() {
		return bussCode;
	}

	public void setBussCode(String bussCode) {
		this.bussCode = bussCode;
	}

	public String getGroupName() {
		return groupName;
	}

	public String getModelName() {
		return modelName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public void setModelName(String modelName) {
		this.modelName = modelName;
	}

	public String getGroupCode() {
		return groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getModelSpec() {
		return modelSpec;
	}

	public void setModelSpec(String modelSpec) {
		this.modelSpec = modelSpec;
	}

	public String getScanSnResource() {
		return scanSnResource;
	}

	public void setScanSnResource(String scanSnResource) {
		this.scanSnResource = scanSnResource;
	}

	public String getDeviceName() {
		return deviceName;
	}

	public void setDeviceName(String deviceName) {
		this.deviceName = deviceName;
	}

	public String getDocNo() {
		return docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getFurnaceNo() {
		return furnaceNo;
	}

	public void setFurnaceNo(String furnaceNo) {
		this.furnaceNo = furnaceNo;
	}

	public String getTemperingBatchNo() {
		return temperingBatchNo;
	}

	public void setTemperingBatchNo(String temperingBatchNo) {
		this.temperingBatchNo = temperingBatchNo;
	}

}