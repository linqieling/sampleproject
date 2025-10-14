package com.more.buss.db.split;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：PM-条码打印模型
 * @author lql
 * 2025-08-07
 */
@Table("T_CO_ITEM_SPLIT_INFO")
@DataVersion
public class ItemSplitInfo implements BaseDomain {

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
	* 新物料数量
	*/
	@Column(name = "ITEM_QTY_NEW")
	@JsonProperty("itemQtyNew")
	private BigDecimal itemQtyNew;
	/**
	* 原物料数量
	*/
	@Column(name = "ITEM_QTY_OLD")
	@JsonProperty("itemQtyOld")
	private BigDecimal itemQtyOld;
	/**
	* 新物料SN
	*/
	@Column(name = "ITEM_SN_NEW")
	@JsonProperty("itemSnNew")
	private String itemSnNew;
	/**
	* 原物料SN
	*/
	@Column(name = "ITEM_SN_OLD")
	@JsonProperty("itemSnOld")
	private String itemSnOld;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 拆分来源 数据字典SPLIT_SOURCE
	*/
	@Column(name = "SPLIT_SOURCE")
	@JsonProperty("splitSource")
	private String splitSource;
	/**
	* 自动打印
	*/
	@Column(name = "AUTO_FLAG")
	@JsonProperty("autoFlag")
	private String autoFlag;
	/**
	* 原条码打印
	*/
	@Column(name = "OLDSN_FLAG")
	@JsonProperty("oldsnFlag")
	private String oldsnFlag;
	/**
	* 物料料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 作业类型
	*/
	@Column(name = "OPERATE_TYPE")
	@JsonProperty("operateType")
	private String operateType;
	/**
	* 物料名称
	*/
	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 物料规格
	*/
	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 条码模板
	*/
	@Column(name = "TEMPLATE_ID")
	@JsonProperty("templateId")
	private String templateId;
	/**
	* 模板名称
	*/
	@BussVirtualColumn(alias = "TEMPLATE_NAME")
	@JsonProperty("templateName")
	private String templateName;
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

	public BigDecimal getItemQtyNew() {
		return this.itemQtyNew;
	}

	public void setItemQtyNew(BigDecimal itemQtyNew) {
		this.itemQtyNew = itemQtyNew;
	}

	public BigDecimal getItemQtyOld() {
		return this.itemQtyOld;
	}

	public void setItemQtyOld(BigDecimal itemQtyOld) {
		this.itemQtyOld = itemQtyOld;
	}

	public String getItemSnNew() {
		return this.itemSnNew;
	}

	public void setItemSnNew(String itemSnNew) {
		this.itemSnNew = itemSnNew;
	}

	public String getItemSnOld() {
		return this.itemSnOld;
	}

	public void setItemSnOld(String itemSnOld) {
		this.itemSnOld = itemSnOld;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getSplitSource() {
		return this.splitSource;
	}

	public void setSplitSource(String splitSource) {
		this.splitSource = splitSource;
	}

	public String getAutoFlag() {
		return this.autoFlag;
	}

	public void setAutoFlag(String autoFlag) {
		this.autoFlag = autoFlag;
	}

	public String getOldsnFlag() {
		return this.oldsnFlag;
	}

	public void setOldsnFlag(String oldsnFlag) {
		this.oldsnFlag = oldsnFlag;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getOperateType() {
		return this.operateType;
	}

	public void setOperateType(String operateType) {
		this.operateType = operateType;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getTemplateId() {
		return this.templateId;
	}

	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}

	public String getTemplateName() {
		return this.templateName;
	}

	public void setTemplateName(String templateName) {
		this.templateName = templateName;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}