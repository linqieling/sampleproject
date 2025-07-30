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
 * 描述：PM-打印日志表模型
 * @author luoqinghan
 * 2024-02-25
 */
@Table("T_CO_PRINT_LOG")
@DataVersion
public class PrintLog implements BaseDomain {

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
	* 物料料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料数量
	*/
	@Column(name = "ITEM_QTY")
	@JsonProperty("itemQty")
	private BigDecimal itemQty;
	/**
	* 物料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 打印内容
	*/
	@Column(name = "PRINT_CONTEENT")
	@JsonProperty("printConteent")
	private String printConteent;
	/**
	* 打印来源 数据字典PRINT_SOURCE
	*/
	@Column(name = "PRINT_SOURCE")
	@JsonProperty("printSource")
	private String printSource;
	/**
	* 打印类型 数据字典PRINT_TYPE
	*/
	@Column(name = "PRINT_TYPE")
	@JsonProperty("printType")
	private String printType;
	/**
	* 模板ID
	*/
	@Column(name = "TEMPLATE_ID")
	@JsonProperty("templateId")
	private String templateId;
	/**
	* 新物料数量
	*/
	@BussVirtualColumn(alias = "T2ITEM_QTY_NEW")
	@JsonProperty("t2itemQtyNew")
	private BigDecimal t2itemQtyNew;
	/**
	* 原物料数量
	*/
	@BussVirtualColumn(alias = "T2ITEM_QTY_OLD")
	@JsonProperty("t2itemQtyOld")
	private BigDecimal t2itemQtyOld;
	/**
	* 新物料SN
	*/
	@BussVirtualColumn(alias = "T2ITEM_SN_NEW")
	@JsonProperty("t2itemSnNew")
	private String t2itemSnNew;
	/**
	* 原物料SN
	*/
	@BussVirtualColumn(alias = "T2ITEM_SN_OLD")
	@JsonProperty("t2itemSnOld")
	private String t2itemSnOld;
	/**
	* 拆分来源（数据字典）
	*/
	@BussVirtualColumn(alias = "T2SPLIT_SOURCE")
	@JsonProperty("t2splitSource")
	private String t2splitSource;
	/**
	* 物料料号1
	*/
	@BussVirtualColumn(alias = "T3ITEM_CODE")
	@JsonProperty("t3itemCode")
	private String t3itemCode;
	/**
	* 作业类型
	*/
	@BussVirtualColumn(alias = "T3OPERATE_TYPE")
	@JsonProperty("t3operateType")
	private String t3operateType;
	/**
	* 物料名称1
	*/
	@BussVirtualColumn(alias = "T4ITEM_NAME")
	@JsonProperty("t4itemName")
	private String t4itemName;
	/**
	* 物料规格
	*/
	@BussVirtualColumn(alias = "T4ITEM_SPEC")
	@JsonProperty("t4itemSpec")
	private String t4itemSpec;
	/**
	* 模板名称
	*/
	@BussVirtualColumn(alias = "T5LABEL_NAME")
	@JsonProperty("t5labelName")
	private String t5labelName;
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

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public BigDecimal getItemQty() {
		return this.itemQty;
	}

	public void setItemQty(BigDecimal itemQty) {
		this.itemQty = itemQty;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getPrintConteent() {
		return this.printConteent;
	}

	public void setPrintConteent(String printConteent) {
		this.printConteent = printConteent;
	}

	public String getPrintSource() {
		return this.printSource;
	}

	public void setPrintSource(String printSource) {
		this.printSource = printSource;
	}

	public String getPrintType() {
		return this.printType;
	}

	public void setPrintType(String printType) {
		this.printType = printType;
	}

	public String getTemplateId() {
		return this.templateId;
	}

	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}

	public BigDecimal getT2itemQtyNew() {
		return this.t2itemQtyNew;
	}

	public void setT2itemQtyNew(BigDecimal t2itemQtyNew) {
		this.t2itemQtyNew = t2itemQtyNew;
	}

	public BigDecimal getT2itemQtyOld() {
		return this.t2itemQtyOld;
	}

	public void setT2itemQtyOld(BigDecimal t2itemQtyOld) {
		this.t2itemQtyOld = t2itemQtyOld;
	}

	public String getT2itemSnNew() {
		return this.t2itemSnNew;
	}

	public void setT2itemSnNew(String t2itemSnNew) {
		this.t2itemSnNew = t2itemSnNew;
	}

	public String getT2itemSnOld() {
		return this.t2itemSnOld;
	}

	public void setT2itemSnOld(String t2itemSnOld) {
		this.t2itemSnOld = t2itemSnOld;
	}

	public String getT2splitSource() {
		return this.t2splitSource;
	}

	public void setT2splitSource(String t2splitSource) {
		this.t2splitSource = t2splitSource;
	}

	public String getT3itemCode() {
		return this.t3itemCode;
	}

	public void setT3itemCode(String t3itemCode) {
		this.t3itemCode = t3itemCode;
	}

	public String getT3operateType() {
		return this.t3operateType;
	}

	public void setT3operateType(String t3operateType) {
		this.t3operateType = t3operateType;
	}

	public String getT4itemName() {
		return this.t4itemName;
	}

	public void setT4itemName(String t4itemName) {
		this.t4itemName = t4itemName;
	}

	public String getT4itemSpec() {
		return this.t4itemSpec;
	}

	public void setT4itemSpec(String t4itemSpec) {
		this.t4itemSpec = t4itemSpec;
	}

	public String getT5labelName() {
		return this.t5labelName;
	}

	public void setT5labelName(String t5labelName) {
		this.t5labelName = t5labelName;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}