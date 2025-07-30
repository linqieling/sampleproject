package com.more.buss.db.barcodeconfigura;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：条码规则固定内容解析表模型
 * @author orcladmin
 * 2024-02-25
 */
@Table("T_CO_BARCODE_EXPLAIN")
@DataVersion
public class CoBarcodeExplain implements BaseDomain {

	/**
	* 主键
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	* 部门
	*/
	@Column(name = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 创建人
	*/
	@Column(name = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 创建时间
	*/
	@Column(name = "CREATE_TIME", setTimeWhenInsert = true)
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 修改人
	*/
	@Column(name = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* 修改时间
	*/
	@Column(name = "EDIT_TIME", setTimeWhenUpdate = true)
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* 组织机构
	*/
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 条码规则主键
	*/
	@Column(name = "RULE_ID")
	@JsonProperty("ruleId")
	private String ruleId;
	/**
	* 内容A:料号，B:数量，C:批号，D:供应商代码，E:追溯码，G:生产日期
	*/
	@Column(name = "COLUMN_CONTENT")
	@JsonProperty("columnContent")
	private String columnContent;
	/**
	* 数据源对象
	*/
	@Column(name = "DATA_SOURCE")
	@JsonProperty("dataSource")
	private String dataSource;
	/**
	* 过滤字段
	*/
	@Column(name = "FILTER_COLUMN")
	@JsonProperty("filterColumn")
	private String filterColumn;
	/**
	* 对应列名
	*/
	@Column(name = "COLUMN_NAME")
	@JsonProperty("columnName")
	private String columnName;
	/**
	* 起始位置
	*/
	@Column(name = "START_POS")
	@JsonProperty("startPos")
	private BigDecimal startPos;
	/**
	* 内容长度
	*/
	@Column(name = "CONENT_LENGTH")
	@JsonProperty("conentLength")
	private BigDecimal conentLength;
	/**
	* 解析方法名
	*/
	@Column(name = "METHOD_NAME")
	@JsonProperty("methodName")
	private String methodName;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 前缀长度
	*/
	@Column(name = "PREFIX_LEN")
	@JsonProperty("prefixLen")
	private BigDecimal prefixLen;
	/**
	* 后缀长度
	*/
	@Column(name = "SUFFIX_LEN")
	@JsonProperty("suffixLen")
	private BigDecimal suffixLen;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;

	@Override
	public String getId() {
		return this.id;
	}

	@Override
	public void setId(String id) {
		this.id = id;
	}

	@Override
	public String getDeptId() {
		return this.deptId;
	}

	@Override
	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	@Override
	public String getCreateUser() {
		return this.createUser;
	}

	@Override
	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	@Override
	public Date getCreateTime() {
		return this.createTime;
	}

	@Override
	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	@Override
	public String getEditUser() {
		return this.editUser;
	}

	@Override
	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	@Override
	public Date getEditTime() {
		return this.editTime;
	}

	@Override
	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	@Override
	public String getDataAuth() {
		return this.dataAuth;
	}

	@Override
	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getRuleId() {
		return this.ruleId;
	}

	public void setRuleId(String ruleId) {
		this.ruleId = ruleId;
	}

	public String getColumnContent() {
		return this.columnContent;
	}

	public void setColumnContent(String columnContent) {
		this.columnContent = columnContent;
	}

	public String getDataSource() {
		return this.dataSource;
	}

	public void setDataSource(String dataSource) {
		this.dataSource = dataSource;
	}

	public String getFilterColumn() {
		return this.filterColumn;
	}

	public void setFilterColumn(String filterColumn) {
		this.filterColumn = filterColumn;
	}

	public String getColumnName() {
		return this.columnName;
	}

	public void setColumnName(String columnName) {
		this.columnName = columnName;
	}

	public BigDecimal getStartPos() {
		return this.startPos;
	}

	public void setStartPos(BigDecimal startPos) {
		this.startPos = startPos;
	}

	public BigDecimal getConentLength() {
		return this.conentLength;
	}

	public void setConentLength(BigDecimal conentLength) {
		this.conentLength = conentLength;
	}

	public String getMethodName() {
		return this.methodName;
	}

	public void setMethodName(String methodName) {
		this.methodName = methodName;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public BigDecimal getPrefixLen() {
		return this.prefixLen;
	}

	public void setPrefixLen(BigDecimal prefixLen) {
		this.prefixLen = prefixLen;
	}

	public BigDecimal getSuffixLen() {
		return this.suffixLen;
	}

	public void setSuffixLen(BigDecimal suffixLen) {
		this.suffixLen = suffixLen;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}