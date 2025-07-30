package com.more.buss.db.templateconfiguration;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：模板数据项数据源配置信息表模型
 * @author cjf
 * 2024-02-25
 */
@Table("T_CO_LABEL_ITEM_DATASOURCE")
@DataVersion
public class CoLabelItemDatasource implements BaseDomain {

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
	* 码制
	*/
	@Column(name = "BARCODE_TYPE")
	@JsonProperty("barcodeType")
	private String barcodeType;
	/**
	* 边框
	*/
	@Column(name = "BORDER_FLAG")
	@JsonProperty("borderFlag")
	private String borderFlag;
	/**
	* 列数
	*/
	@Column(name = "COLUMN_COUNT")
	@JsonProperty("columnCount")
	private BigDecimal columnCount;
	/**
	* 数据项列名
	*/
	@Column(name = "COLUMN_NAME")
	@JsonProperty("columnName")
	private String columnName;
	/**
	* 列宽PX
	*/
	@Column(name = "COLUMN_WIDTH")
	@JsonProperty("columnWidth")
	private BigDecimal columnWidth;
	/**
	* 展示方式
	*/
	@Column(name = "DISPLAY_WAY")
	@JsonProperty("displayWay")
	private String displayWay;
	/**
	* 数据项别名
	*/
	@Column(name = "ITEM_ALIAS")
	@JsonProperty("itemAlias")
	private String itemAlias;
	/**
	* 打印方式
	*/
	@Column(name = "PRINT_WAY")
	@JsonProperty("printWay")
	private String printWay;
	/**
	* 行数
	*/
	@Column(name = "ROW_COUNT")
	@JsonProperty("rowCount")
	private BigDecimal rowCount;
	/**
	* 模板ID
	*/
	@Column(name = "TEMPLATE_ID")
	@JsonProperty("templateId")
	private String templateId;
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

	public String getBarcodeType() {
		return this.barcodeType;
	}

	public void setBarcodeType(String barcodeType) {
		this.barcodeType = barcodeType;
	}

	public String getBorderFlag() {
		return this.borderFlag;
	}

	public void setBorderFlag(String borderFlag) {
		this.borderFlag = borderFlag;
	}

	public BigDecimal getColumnCount() {
		return this.columnCount;
	}

	public void setColumnCount(BigDecimal columnCount) {
		this.columnCount = columnCount;
	}

	public String getColumnName() {
		return this.columnName;
	}

	public void setColumnName(String columnName) {
		this.columnName = columnName;
	}

	public BigDecimal getColumnWidth() {
		return this.columnWidth;
	}

	public void setColumnWidth(BigDecimal columnWidth) {
		this.columnWidth = columnWidth;
	}

	public String getDisplayWay() {
		return this.displayWay;
	}

	public void setDisplayWay(String displayWay) {
		this.displayWay = displayWay;
	}

	public String getItemAlias() {
		return this.itemAlias;
	}

	public void setItemAlias(String itemAlias) {
		this.itemAlias = itemAlias;
	}

	public String getPrintWay() {
		return this.printWay;
	}

	public void setPrintWay(String printWay) {
		this.printWay = printWay;
	}

	public BigDecimal getRowCount() {
		return this.rowCount;
	}

	public void setRowCount(BigDecimal rowCount) {
		this.rowCount = rowCount;
	}

	public String getTemplateId() {
		return this.templateId;
	}

	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}