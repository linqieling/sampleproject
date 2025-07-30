package com.more.mes.base.snconfigure.func.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

public class BarcodeConfigDetailDto implements Serializable {
	private static final long serialVersionUID = 1L;
	/**
	 * 创建时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date createTime;
	/**
	 * 创建人
	 */
	private String createUser;
	/**
	 * 组织机构
	 */
	private String dataAuth;
	/**
	 * 部门
	 */
	private String deptId;
	/**
	 * 修改时间
	 */
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date editTime;
	/**
	 * 修改人
	 */
	private String editUser;
	/**
	 * 主键
	 */
	private String id;
	/**
	 * 码段 数据字典CODE_SEGMENT 1、数据源 2、文本 3、日期变量
	 */
	private String codeSegment;
	/**
	 * 条码配置ID
	 */
	private String configureId;
	/**
	 * 配置顺序
	 */
	private BigDecimal configureSeq;
	/**
	 * 数据源配置类型
	 */
	private String configureType;
	/**
	 * 数据源配置内容
	 */
	private String configureVal;
	/**
	 * 唯一性管控
	 */
	private String controlFlag;
	/**
	 * 填充字符
	 */
	private String fillChar;
	/**
	 * 填充方式 数据字典FILL_TYPE 1、无填充 2、左填充 3、右填充
	 */
	private String fillType;
	/**
	 * 长度
	 */
	private BigDecimal itemLen;
	/**
	 * 值域
	 */
	private String itemValue;
	/**
	 * 起始流水号
	 */
	private String startNum;
	/**
	 * 流水号计算
	 */
	private String startReset;
	/**
	 * 最大长度
	 */
	private BigDecimal MaxItemLen;

	public BigDecimal getMaxItemLen() {
		return MaxItemLen;
	}

	public void setMaxItemLen(BigDecimal maxItemLen) {
		MaxItemLen = maxItemLen;
	}

	public Date getCreateTime() {
		return createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getCreateUser() {
		return createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public String getDataAuth() {
		return dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDeptId() {
		return deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public Date getEditTime() {
		return editTime;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public String getEditUser() {
		return editUser;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCodeSegment() {
		return codeSegment;
	}

	public void setCodeSegment(String codeSegment) {
		this.codeSegment = codeSegment;
	}

	public String getConfigureId() {
		return configureId;
	}

	public void setConfigureId(String configureId) {
		this.configureId = configureId;
	}

	public BigDecimal getConfigureSeq() {
		return configureSeq;
	}

	public void setConfigureSeq(BigDecimal configureSeq) {
		this.configureSeq = configureSeq;
	}

	public String getConfigureType() {
		return configureType;
	}

	public void setConfigureType(String configureType) {
		this.configureType = configureType;
	}

	public String getConfigureVal() {
		return configureVal;
	}

	public void setConfigureVal(String configureVal) {
		this.configureVal = configureVal;
	}

	public String getControlFlag() {
		return controlFlag;
	}

	public void setControlFlag(String controlFlag) {
		this.controlFlag = controlFlag;
	}

	public String getFillChar() {
		return fillChar;
	}

	public void setFillChar(String fillChar) {
		this.fillChar = fillChar;
	}

	public String getFillType() {
		return fillType;
	}

	public void setFillType(String fillType) {
		this.fillType = fillType;
	}

	public BigDecimal getItemLen() {
		return itemLen;
	}

	public void setItemLen(BigDecimal itemLen) {
		this.itemLen = itemLen;
	}

	public String getItemValue() {
		return itemValue;
	}

	public void setItemValue(String itemValue) {
		this.itemValue = itemValue;
	}

	public String getStartNum() {
		return startNum;
	}

	public void setStartNum(String startNum) {
		this.startNum = startNum;
	}

	public String getStartReset() {
		return startReset;
	}

	public void setStartReset(String startReset) {
		this.startReset = startReset;
	}

}
