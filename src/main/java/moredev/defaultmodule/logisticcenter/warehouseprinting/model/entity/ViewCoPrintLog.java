package moredev.defaultmodule.logisticcenter.warehouseprinting.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：打印日志虚拟表模型
* @author wzy
* 2023-08-28
*/
@BussVirtualTable
@DataVersion
public class ViewCoPrintLog   {

	/**
	* 主键
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 创建人
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 打印时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 打印人名称
	*/
	@BussVirtualColumn(alias = "CREATE_USER_NAME")
	@JsonProperty("createUserName")
	private String createUserName;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* 物料数量
	*/
	@BussVirtualColumn(alias = "ITEM_QTY")
	@JsonProperty("itemQty")
	private BigDecimal itemQty;
	/**
	* 物料SN
	*/
	@BussVirtualColumn(alias = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 备注
	*/
	@BussVirtualColumn(alias = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 打印内容
	*/
	@BussVirtualColumn(alias = "PRINT_CONTEENT")
	@JsonProperty("printConteent")
	private String printConteent;
	/**
	* 打印来源
	*/
	@BussVirtualColumn(alias = "PRINT_SOURCE")
	@JsonProperty("printSource")
	private String printSource;
	/**
	* 打印类型
	*/
	@BussVirtualColumn(alias = "PRINT_TYPE")
	@JsonProperty("printType")
	private String printType;
	/**
	* 模板ID
	*/
	@BussVirtualColumn(alias = "TEMPLATE_ID")
	@JsonProperty("templateId")
	private String templateId;
	/**
	* 新物料数量
	*/
	@BussVirtualColumn(alias = "ITEM_QTY_NEW")
	@JsonProperty("itemQtyNew")
	private BigDecimal itemQtyNew;
	/**
	* 原物料数量
	*/
	@BussVirtualColumn(alias = "ITEM_QTY_OLD")
	@JsonProperty("itemQtyOld")
	private BigDecimal itemQtyOld;
	/**
	* 新物料SN
	*/
	@BussVirtualColumn(alias = "ITEM_SN_NEW")
	@JsonProperty("itemSnNew")
	private String itemSnNew;
	/**
	* 原物料SN
	*/
	@BussVirtualColumn(alias = "ITEM_SN_OLD")
	@JsonProperty("itemSnOld")
	private String itemSnOld;
	/**
	* 拆分来源
	*/
	@BussVirtualColumn(alias = "SPLIT_SOURCE")
	@JsonProperty("splitSource")
	private String splitSource;
	/**
	* 作业类型
	*/
	@BussVirtualColumn(alias = "OPERATE_TYPE")
	@JsonProperty("operateType")
	private String operateType;
	/**
	* 物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 物料规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 模板名称
	*/
	@BussVirtualColumn(alias = "LABEL_NAME")
	@JsonProperty("labelName")
	private String labelName;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getCreateUserName() {
		return this.createUserName;
	}

	public void setCreateUserName(String createUserName) {
		this.createUserName = createUserName;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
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

	public String getSplitSource() {
		return this.splitSource;
	}

	public void setSplitSource(String splitSource) {
		this.splitSource = splitSource;
	}

	public String getOperateType() {
		return this.operateType;
	}

	public void setOperateType(String operateType) {
		this.operateType = operateType;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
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

	public String getLabelName() {
		return this.labelName;
	}

	public void setLabelName(String labelName) {
		this.labelName = labelName;
	}


}