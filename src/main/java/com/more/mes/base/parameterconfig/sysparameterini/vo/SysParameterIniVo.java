package com.more.mes.base.parameterconfig.sysparameterini.vo;

import java.io.Serializable;

public class SysParameterIniVo implements Serializable{

	private static final long serialVersionUID = 1L;
	
	private String id;
	
	/**
	 * 管控类别代码
	 */
	private String prgName;
	/**
	 * 管控类别名称
	 */
	private String prgNameValue;
	/**
	 * 项目编码
	 */
	private String vrClass;
	/**
	 * 管控层级代码
	 */
	private String vrType;
	/**
	 * 管控层级名称
	 */
	private String vrTypeValue;
	/**
	 * 项目名称
	 */
	private String vrItem;
	/**
	 * 管控项值
	 */
	private String vrValue;
	/**
	 * 显示方式
	 */
	private String vrName;
	/**
	 * 项目描述
	 */
	private String vrDesc;
	public String getPrgName() {
		return prgName;
	}
	public void setPrgName(String prgName) {
		this.prgName = prgName;
	}
	public String getPrgNameValue() {
		return prgNameValue;
	}
	public void setPrgNameValue(String prgNameValue) {
		this.prgNameValue = prgNameValue;
	}
	public String getVrClass() {
		return vrClass;
	}
	public void setVrClass(String vrClass) {
		this.vrClass = vrClass;
	}
	public String getVrType() {
		return vrType;
	}
	public void setVrType(String vrType) {
		this.vrType = vrType;
	}
	public String getVrTypeValue() {
		return vrTypeValue;
	}
	public void setVrTypeValue(String vrTypeValue) {
		this.vrTypeValue = vrTypeValue;
	}
	public String getVrItem() {
		return vrItem;
	}
	public void setVrItem(String vrItem) {
		this.vrItem = vrItem;
	}
	public String getVrValue() {
		return vrValue;
	}
	public void setVrValue(String vrValue) {
		this.vrValue = vrValue;
	}
	public String getVrName() {
		return vrName;
	}
	public void setVrName(String vrName) {
		this.vrName = vrName;
	}
	public String getVrDesc() {
		return vrDesc;
	}
	public void setVrDesc(String vrDesc) {
		this.vrDesc = vrDesc;
	}
	public String getId() {
		return id;
	}
	public void setId(String id) {
		this.id = id;
	}
}