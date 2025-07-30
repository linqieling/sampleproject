package com.more.mes.base.barcodeconfig.vo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Title 条码管理--条码校验规则视图数据模型
 * @Description 条码校验规则视图数据模型
 * @ClassName BarCodeRuleVo
 * @Author zhoujun
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-4-23 zhoujun 创建类
 */
public class BarCodeRuleVo implements Serializable {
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
	List<BarCodeExplainVo> barCodeExplainList;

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

	public String getAnalyticType() {
		return analyticType;
	}

	public void setAnalyticType(String analyticType) {
		this.analyticType = analyticType;
	}

	public BigDecimal getBarcodeLength() {
		return barcodeLength;
	}

	public void setBarcodeLength(BigDecimal barcodeLength) {
		this.barcodeLength = barcodeLength;
	}

	public String getBarcodeType() {
		return barcodeType;
	}

	public void setBarcodeType(String barcodeType) {
		this.barcodeType = barcodeType;
	}

	public String getCheckChar() {
		return checkChar;
	}

	public void setCheckChar(String checkChar) {
		this.checkChar = checkChar;
	}

	public String getDefaultFlag() {
		return defaultFlag;
	}

	public void setDefaultFlag(String defaultFlag) {
		this.defaultFlag = defaultFlag;
	}

	public String getMatchChar() {
		return matchChar;
	}

	public void setMatchChar(String matchChar) {
		this.matchChar = matchChar;
	}

	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getRuleName() {
		return ruleName;
	}

	public void setRuleName(String ruleName) {
		this.ruleName = ruleName;
	}

	public String getSeparator() {
		return separator;
	}

	public void setSeparator(String separator) {
		this.separator = separator;
	}

	public BigDecimal getStartPos() {
		return startPos;
	}

	public void setStartPos(BigDecimal startPos) {
		this.startPos = startPos;
	}

	public String getValidFlag() {
		return validFlag;
	}

	public void setValidFlag(String validFlag) {
		this.validFlag = validFlag;
	}

	public List<BarCodeExplainVo> getBarCodeExplainList() {
		return barCodeExplainList;
	}

	public void setBarCodeExplainList(List<BarCodeExplainVo> barCodeExplainList) {
		this.barCodeExplainList = barCodeExplainList;
	}
}