package com.more.mes.base.barcodeconfig.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

public class BarCodeExplainDto implements Serializable {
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
	 * 内容 A:料号，B:数量，C:批号，D:供应商代码，E:追溯码，G:生产日期
	 */
	private String columnContent;
	/**
	 * 对应列名
	 */
	private String columnName;
	/**
	 * 内容长度
	 */
	private BigDecimal conentLength;
	/**
	 * 数据源对象
	 */
	private String dataSource;
	/**
	 * 过滤字段
	 */
	private String filterColumn;
	/**
	 * 备注
	 */
	private String memo;
	/**
	 * 解析方法名
	 */
	private String methodName;
	/**
	 * 前缀长度
	 */
	private BigDecimal prefixLen;
	/**
	 * 条码规则ID
	 */
	private String ruleId;
	/**
	 * 起始位置
	 */
	private BigDecimal startPos;

	/**
	 * 后缀长度
	 */
	private BigDecimal suffixLen;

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

	public String getColumnContent() {
		return columnContent;
	}

	public String getColumnName() {
		return columnName;
	}

	public BigDecimal getConentLength() {
		return conentLength;
	}

	public String getDataSource() {
		return dataSource;
	}

	public String getFilterColumn() {
		return filterColumn;
	}

	public String getMemo() {
		return memo;
	}

	public String getMethodName() {
		return methodName;
	}

	public BigDecimal getPrefixLen() {
		return prefixLen;
	}

	public String getRuleId() {
		return ruleId;
	}

	public BigDecimal getStartPos() {
		return startPos;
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

	public void setColumnContent(String columnContent) {
		this.columnContent = columnContent;
	}

	public void setColumnName(String columnName) {
		this.columnName = columnName;
	}

	public void setConentLength(BigDecimal conentLength) {
		this.conentLength = conentLength;
	}

	public void setDataSource(String dataSource) {
		this.dataSource = dataSource;
	}

	public void setFilterColumn(String filterColumn) {
		this.filterColumn = filterColumn;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public void setMethodName(String methodName) {
		this.methodName = methodName;
	}

	public void setPrefixLen(BigDecimal prefixLen) {
		this.prefixLen = prefixLen;
	}

	public void setRuleId(String ruleId) {
		this.ruleId = ruleId;
	}

	public void setStartPos(BigDecimal startPos) {
		this.startPos = startPos;
	}

	public BigDecimal getSuffixLen() {
		return suffixLen;
	}

	public void setSuffixLen(BigDecimal suffixLen) {
		this.suffixLen = suffixLen;
	}

}