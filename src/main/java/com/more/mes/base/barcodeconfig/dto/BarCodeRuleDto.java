package com.more.mes.base.barcodeconfig.dto;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public class BarCodeRuleDto {
	private static final long serialVersionUID = 1L;
	/**
	 * 创建时间
	 */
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
	 * 解析类型
	 */
	private String analyticType;
	/**
	 * 条码长度
	 */
	private BigDecimal barcodeLength;
	/**
	 * 条码类型
	 */
	private String barcodeType;
	/**
	 * 检验字符
	 */
	private String checkChar;
	/**
	 * 是否默认
	 */
	private String defaultFlag;
	/**
	 * 是否默认
	 */
	private String isDefault;
	/**
	 * 匹配字符
	 */
	private String matchChar;
	/**
	 * 备注
	 */
	private String memo;
	/**
	 * 规则名称
	 */
	private String ruleName;
	/**
	 * 分隔符
	 */
	private String separator;
	/**
	 * 起始位置
	 */
	private BigDecimal startPos;
	/**
	 * 是否有效
	 */
	private String validFlag;

	/****************** 以下为拓展参数 *********************/

	/**
	 * 条码固定内容解析明细信息
	 */
	List<BarCodeExplainDto> barCodeExplainList;

	public Date getCreateTime() {
		return createTime;
	}

	public String getCreateUser() {
		return createUser;
	}

	public String getDataAuth() {
		return dataAuth;
	}

	public String getDeptId() {
		return deptId;
	}

	public Date getEditTime() {
		return editTime;
	}

	public String getEditUser() {
		return editUser;
	}

	public String getId() {
		return id;
	}

	public String getAnalyticType() {
		return analyticType;
	}

	public BigDecimal getBarcodeLength() {
		return barcodeLength;
	}

	public String getBarcodeType() {
		return barcodeType;
	}

	public String getCheckChar() {
		return checkChar;
	}

	public String getDefaultFlag() {
		return defaultFlag;
	}

	public String getMatchChar() {
		return matchChar;
	}

	public String getMemo() {
		return memo;
	}

	public String getRuleName() {
		return ruleName;
	}

	public String getSeparator() {
		return separator;
	}

	public BigDecimal getStartPos() {
		return startPos;
	}

	public String getValidFlag() {
		return validFlag;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public void setId(String id) {
		this.id = id;
	}

	public void setAnalyticType(String analyticType) {
		this.analyticType = analyticType;
	}

	public void setBarcodeLength(BigDecimal barcodeLength) {
		this.barcodeLength = barcodeLength;
	}

	public void setBarcodeType(String barcodeType) {
		this.barcodeType = barcodeType;
	}

	public void setCheckChar(String checkChar) {
		this.checkChar = checkChar;
	}

	public void setDefaultFlag(String defaultFlag) {
		this.defaultFlag = defaultFlag;
	}

	public void setMatchChar(String matchChar) {
		this.matchChar = matchChar;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public void setRuleName(String ruleName) {
		this.ruleName = ruleName;
	}

	public void setSeparator(String separator) {
		this.separator = separator;
	}

	public void setStartPos(BigDecimal startPos) {
		this.startPos = startPos;
	}

	public void setValidFlag(String validFlag) {
		this.validFlag = validFlag;
	}

	public List<BarCodeExplainDto> getBarCodeExplainList() {
		return barCodeExplainList;
	}

	public void setBarCodeExplainList(List<BarCodeExplainDto> barCodeExplainList) {
		this.barCodeExplainList = barCodeExplainList;
	}

	public String getIsDefault() {
		return isDefault;
	}

	public void setIsDefault(String isDefault) {
		this.isDefault = isDefault;
	}

}