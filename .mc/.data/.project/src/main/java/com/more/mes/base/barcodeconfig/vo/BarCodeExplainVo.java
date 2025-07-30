package com.more.mes.base.barcodeconfig.vo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Title 条码管理--条码校验规则解析明细视图数据模型
 * @Description 条码校验规则解析明细视图数据模型
 * @ClassName BarCodeRuleVo
 * @Author zhoujun
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-4-23 zhoujun 创建类
 */
public class BarCodeExplainVo implements Serializable {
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

	public String getColumnContent() {
		return columnContent;
	}

	public void setColumnContent(String columnContent) {
		this.columnContent = columnContent;
	}

	public String getColumnName() {
		return columnName;
	}

	public void setColumnName(String columnName) {
		this.columnName = columnName;
	}

	public BigDecimal getConentLength() {
		return conentLength;
	}

	public void setConentLength(BigDecimal conentLength) {
		this.conentLength = conentLength;
	}

	public String getDataSource() {
		return dataSource;
	}

	public void setDataSource(String dataSource) {
		this.dataSource = dataSource;
	}

	public String getFilterColumn() {
		return filterColumn;
	}

	public void setFilterColumn(String filterColumn) {
		this.filterColumn = filterColumn;
	}

	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getMethodName() {
		return methodName;
	}

	public void setMethodName(String methodName) {
		this.methodName = methodName;
	}

	public BigDecimal getPrefixLen() {
		return prefixLen;
	}

	public void setPrefixLen(BigDecimal prefixLen) {
		this.prefixLen = prefixLen;
	}

	public String getRuleId() {
		return ruleId;
	}

	public void setRuleId(String ruleId) {
		this.ruleId = ruleId;
	}

	public BigDecimal getStartPos() {
		return startPos;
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