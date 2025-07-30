package com.more.mes.common.production.scansn;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Title 生产过程扫码公共返回类
 * @Description 生产过程扫码公共返回类
 * @ClassName ScanSnResult
 * @Author zhoujun
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-4-26 zhoujun 创建类
 */
public class ScanSnResult implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 业务编码(质量检验业务编码)
	 */
	private String bussCode;

	/**
	 * 是否在检验中 默认false
	 */
	private Boolean underInspectionFlag;

	/**
	 * 执行结果 OK/NG
	 */
	private String result;

	/**
	 * 提示信息
	 */
	private String msg;

	/**
	 * 业务数据
	 */
	private Object data;

	/**
	 * 制令单号
	 */
	private String moNumber;

	/**
	 * 计划数量
	 */
	private BigDecimal planQty;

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
	 * 零件号
	 */
	private String customerPn;

	/**
	 * 产品料号
	 */
	private String modelCode;
	/**
	 * 产品规格
	 */
	private String modelSpec;

	/**
	 * 产品名称
	 */
	private String modelName;

	/**
	 * 工作中心ID
	 */
	private String workStationId;

	/**
	 * 工作中心编码
	 */
	private String workStationSn;

	/**
	 * 回火批次内数量
	 */
	private BigDecimal TemperingBatchQty;

	public String getBussCode() {
		return bussCode;
	}

	public String getMsg() {
		return msg;
	}

	public Object getData() {
		return data;
	}

	public String getMoNumber() {
		return moNumber;
	}

	public String getCustomerPn() {
		return customerPn;
	}

	public void setBussCode(String bussCode) {
		this.bussCode = bussCode;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public void setData(Object data) {
		this.data = data;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public void setCustomerPn(String customerPn) {
		this.customerPn = customerPn;
	}

	public String getResult() {
		return result;
	}

	public void setResult(String result) {
		this.result = result;
	}

	public BigDecimal getPlanQty() {
		return planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
	}

	public String getGroupId() {
		return groupId;
	}

	public String getGroupName() {
		return groupName;
	}

	public String getModelCode() {
		return modelCode;
	}

	public String getModelName() {
		return modelName;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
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

	public String getWorkStationId() {
		return workStationId;
	}

	public String getWorkStationSn() {
		return workStationSn;
	}

	public void setWorkStationId(String workStationId) {
		this.workStationId = workStationId;
	}

	public void setWorkStationSn(String workStationSn) {
		this.workStationSn = workStationSn;
	}

	public Boolean getUnderInspectionFlag() {
		return underInspectionFlag;
	}

	public void setUnderInspectionFlag(Boolean underInspectionFlag) {
		this.underInspectionFlag = underInspectionFlag;
	}
	
	public BigDecimal getTemperingBatchQty() {
		return TemperingBatchQty;
	}

	public void setTemperingBatchQty(BigDecimal temperingBatchQty) {
		TemperingBatchQty = temperingBatchQty;
	}

	public static ScanSnResult fail(String errorMsg) {
		ScanSnResult result = new ScanSnResult();
		result.setResult("NG");
		result.setMsg(errorMsg);
		return result;
	}

	public static ScanSnResult fail(String msg, Object data) {
		ScanSnResult result = new ScanSnResult();
		result.setResult("NG");
		result.setMsg(msg);
		result.setData(data);
		return result;
	}

	public static ScanSnResult success(String msg) {
		ScanSnResult result = new ScanSnResult();
		result.setResult("OK");
		result.setMsg(msg);
		return result;
	}

	public static ScanSnResult success(String msg, Object data) {
		ScanSnResult result = new ScanSnResult();
		result.setResult("OK");
		result.setMsg(msg);
		result.setData(data);
		return result;
	}

}