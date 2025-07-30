package com.more.buss.db.templateconfiguration;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：打印数据项信息模型
 * @author yuqian
 * 2024-02-25
 */
@Table("T_CO_LABEL_DATA_ITEMS")
@DataVersion
public class LabelDataItems implements BaseDomain {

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
	* 允许显示
	*/
	@Column(name = "ALLOW_DISPLAY")
	@JsonProperty("allowDisplay")
	private String allowDisplay;
	/**
	* 允许编辑
	*/
	@Column(name = "ALLOW_EDIT")
	@JsonProperty("allowEdit")
	private String allowEdit;
	/**
	* 条码数据项标识
	*/
	@Column(name = "BARCODE_ITEM")
	@JsonProperty("barcodeItem")
	private String barcodeItem;
	/**
	* 数据匹配项
	*/
	@Column(name = "COLUMN_DATA")
	@JsonProperty("columnData")
	private String columnData;
	/**
	* 数据类型
	*/
	@Column(name = "COLUMN_TYPE")
	@JsonProperty("columnType")
	private String columnType;
	/**
	* 数据项别名
	*/
	@Column(name = "DATA_ITEMS_ALIAS")
	@JsonProperty("dataItemsAlias")
	private String dataItemsAlias;
	/**
	* 数据项名
	*/
	@Column(name = "DATA_ITEMS_NAME")
	@JsonProperty("dataItemsName")
	private String dataItemsName;
	/**
	* 必填标识
	*/
	@Column(name = "EMPTY_FLAG")
	@JsonProperty("emptyFlag")
	private String emptyFlag;
	/**
	* 第二项数据源标识
	*/
	@Column(name = "EXTERNAL_SOURCE")
	@JsonProperty("externalSource")
	private String externalSource;
	/**
	* 标签样式
	*/
	@Column(name = "LABELCSS")
	@JsonProperty("labelcss")
	private String labelcss;
	/**
	* 标签张数计算项
	*/
	@Column(name = "LABEL_COUNT")
	@JsonProperty("labelCount")
	private String labelCount;
	/**
	* 匹配料号
	*/
	@Column(name = "MATCH_CODE")
	@JsonProperty("matchCode")
	private String matchCode;
	/**
	* 图片数据项
	*/
	@Column(name = "PICTURE_FLAG")
	@JsonProperty("pictureFlag")
	private String pictureFlag;
	/**
	* 图片原始文件名
	*/
	@Column(name = "PICTURE_NAME_S")
	@JsonProperty("pictureNameS")
	private String pictureNameS;
	/**
	* 图片路径
	*/
	@Column(name = "PICTURE_PATH")
	@JsonProperty("picturePath")
	private String picturePath;
	/**
	* 序号
	*/
	@Column(name = "SEQ")
	@JsonProperty("seq")
	private BigDecimal seq;
	/**
	* 来源数据项ID
	*/
	@Column(name = "SOURCE_ITEM_ID")
	@JsonProperty("sourceItemId")
	private String sourceItemId;
	/**
	* 标签模板ID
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

	public String getAllowDisplay() {
		return this.allowDisplay;
	}

	public void setAllowDisplay(String allowDisplay) {
		this.allowDisplay = allowDisplay;
	}

	public String getAllowEdit() {
		return this.allowEdit;
	}

	public void setAllowEdit(String allowEdit) {
		this.allowEdit = allowEdit;
	}

	public String getBarcodeItem() {
		return this.barcodeItem;
	}

	public void setBarcodeItem(String barcodeItem) {
		this.barcodeItem = barcodeItem;
	}

	public String getColumnData() {
		return this.columnData;
	}

	public void setColumnData(String columnData) {
		this.columnData = columnData;
	}

	public String getColumnType() {
		return this.columnType;
	}

	public void setColumnType(String columnType) {
		this.columnType = columnType;
	}

	public String getDataItemsAlias() {
		return this.dataItemsAlias;
	}

	public void setDataItemsAlias(String dataItemsAlias) {
		this.dataItemsAlias = dataItemsAlias;
	}

	public String getDataItemsName() {
		return this.dataItemsName;
	}

	public void setDataItemsName(String dataItemsName) {
		this.dataItemsName = dataItemsName;
	}

	public String getEmptyFlag() {
		return this.emptyFlag;
	}

	public void setEmptyFlag(String emptyFlag) {
		this.emptyFlag = emptyFlag;
	}

	public String getExternalSource() {
		return this.externalSource;
	}

	public void setExternalSource(String externalSource) {
		this.externalSource = externalSource;
	}

	public String getLabelcss() {
		return this.labelcss;
	}

	public void setLabelcss(String labelcss) {
		this.labelcss = labelcss;
	}

	public String getLabelCount() {
		return this.labelCount;
	}

	public void setLabelCount(String labelCount) {
		this.labelCount = labelCount;
	}

	public String getMatchCode() {
		return this.matchCode;
	}

	public void setMatchCode(String matchCode) {
		this.matchCode = matchCode;
	}

	public String getPictureFlag() {
		return this.pictureFlag;
	}

	public void setPictureFlag(String pictureFlag) {
		this.pictureFlag = pictureFlag;
	}

	public String getPictureNameS() {
		return this.pictureNameS;
	}

	public void setPictureNameS(String pictureNameS) {
		this.pictureNameS = pictureNameS;
	}

	public String getPicturePath() {
		return this.picturePath;
	}

	public void setPicturePath(String picturePath) {
		this.picturePath = picturePath;
	}

	public BigDecimal getSeq() {
		return this.seq;
	}

	public void setSeq(BigDecimal seq) {
		this.seq = seq;
	}

	public String getSourceItemId() {
		return this.sourceItemId;
	}

	public void setSourceItemId(String sourceItemId) {
		this.sourceItemId = sourceItemId;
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