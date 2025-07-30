package moredev.productionplan.productpointlist.preparedoc.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：检查项目虚拟表模型
* @author cjf
* 2023-06-27
*/
@BussVirtualTable
@DataVersion
public class ViewPmPrepareItem   {

	/**
	* 主键
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 项目编号
	*/
	@BussVirtualColumn(alias = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 项目名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 项目类型
	*/
	@BussVirtualColumn(alias = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* 生产阶别
	*/
	@BussVirtualColumn(alias = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	* 影响因素
	*/
	@BussVirtualColumn(alias = "AFFECT_INFO")
	@JsonProperty("affectInfo")
	private String affectInfo;
	/**
	* 责任部门
	*/
	@BussVirtualColumn(alias = "CHECK_DEPT")
	@JsonProperty("checkDept")
	private String checkDept;
	/**
	* 确认人
	*/
	@BussVirtualColumn(alias = "CHECK_USER")
	@JsonProperty("checkUser")
	private String checkUser;
	/**
	* 审核人
	*/
	@BussVirtualColumn(alias = "AUDIT_USER")
	@JsonProperty("auditUser")
	private String auditUser;
	/**
	* 责任部门名称
	*/
	@BussVirtualColumn(alias = "CHECK_DEPT_NAME")
	@JsonProperty("checkDeptName")
	private String checkDeptName;
	/**
	* 确认人名称
	*/
	@BussVirtualColumn(alias = "CHECK_USER_NAME")
	@JsonProperty("checkUserName")
	private String checkUserName;
	/**
	* 审核人名称
	*/
	@BussVirtualColumn(alias = "AUDIT_USER_NAME")
	@JsonProperty("auditUserName")
	private String auditUserName;
	/**
	* 项目类型名称
	*/
	@BussVirtualColumn(alias = "ITEM_TYPE_NAME")
	@JsonProperty("itemTypeName")
	private String itemTypeName;
	/**
	* 阶别名称
	*/
	@BussVirtualColumn(alias = "PRODUCT_STEP_NAME")
	@JsonProperty("productStepName")
	private String productStepName;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemType() {
		return this.itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getAffectInfo() {
		return this.affectInfo;
	}

	public void setAffectInfo(String affectInfo) {
		this.affectInfo = affectInfo;
	}

	public String getCheckDept() {
		return this.checkDept;
	}

	public void setCheckDept(String checkDept) {
		this.checkDept = checkDept;
	}

	public String getCheckUser() {
		return this.checkUser;
	}

	public void setCheckUser(String checkUser) {
		this.checkUser = checkUser;
	}

	public String getAuditUser() {
		return this.auditUser;
	}

	public void setAuditUser(String auditUser) {
		this.auditUser = auditUser;
	}

	public String getCheckDeptName() {
		return this.checkDeptName;
	}

	public void setCheckDeptName(String checkDeptName) {
		this.checkDeptName = checkDeptName;
	}

	public String getCheckUserName() {
		return this.checkUserName;
	}

	public void setCheckUserName(String checkUserName) {
		this.checkUserName = checkUserName;
	}

	public String getAuditUserName() {
		return this.auditUserName;
	}

	public void setAuditUserName(String auditUserName) {
		this.auditUserName = auditUserName;
	}

	public String getItemTypeName() {
		return this.itemTypeName;
	}

	public void setItemTypeName(String itemTypeName) {
		this.itemTypeName = itemTypeName;
	}

	public String getProductStepName() {
		return this.productStepName;
	}

	public void setProductStepName(String productStepName) {
		this.productStepName = productStepName;
	}


}