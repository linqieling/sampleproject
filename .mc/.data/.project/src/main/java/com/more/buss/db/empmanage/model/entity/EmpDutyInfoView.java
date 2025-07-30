package com.more.buss.db.empmanage.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：员工在岗情况统计模型
 * @author zy
 * 2023-12-25
 */
@BussVirtualTable
@DataVersion
public class EmpDutyInfoView {

	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* 员工ID
	*/
	@BussVirtualColumn(alias = "EMP_ID")
	@JsonProperty("empId")
	private String empId;
	/**
	* 员工姓名
	*/
	@BussVirtualColumn(alias = "EMP_NAME")
	@JsonProperty("empName")
	private String empName;
	/**
	* 制令单号
	*/
	@BussVirtualColumn(alias = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 线别
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 工作中心
	*/
	@BussVirtualColumn(alias = "WORKSTATION_SN")
	@JsonProperty("workstationSn")
	private String workstationSn;
	/**
	* 离岗时间
	*/
	@BussVirtualColumn(alias = "OFF_TIME")
	@JsonProperty("offTime")
	private Date offTime;
	/**
	* 上岗时间
	*/
	@BussVirtualColumn(alias = "ON_TIME")
	@JsonProperty("onTime")
	private Date onTime;
	/**
	* 工作时长
	*/
	@BussVirtualColumn(alias = "WORK_TIME")
	@JsonProperty("workTime")
	private BigDecimal workTime;

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public String getEmpId() {
		return this.empId;
	}

	public void setEmpId(String empId) {
		this.empId = empId;
	}

	public String getEmpName() {
		return this.empName;
	}

	public void setEmpName(String empName) {
		this.empName = empName;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getWorkstationSn() {
		return this.workstationSn;
	}

	public void setWorkstationSn(String workstationSn) {
		this.workstationSn = workstationSn;
	}

	public Date getOffTime() {
		return this.offTime;
	}

	public void setOffTime(Date offTime) {
		this.offTime = offTime;
	}

	public Date getOnTime() {
		return this.onTime;
	}

	public void setOnTime(Date onTime) {
		this.onTime = onTime;
	}

	public BigDecimal getWorkTime() {
		return this.workTime;
	}

	public void setWorkTime(BigDecimal workTime) {
		this.workTime = workTime;
	}


}