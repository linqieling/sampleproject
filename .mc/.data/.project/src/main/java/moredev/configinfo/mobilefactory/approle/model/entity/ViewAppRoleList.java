package moredev.configinfo.mobilefactory.approle.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：角色功能列表勿动模型
* @author cgc
* 2023-05-31
*/
@BussVirtualTable
@DataVersion
public class ViewAppRoleList   {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 角色名称
	*/
	@BussVirtualColumn(alias = "ROLE_NAME")
	@JsonProperty("roleName")
	private String roleName;
	/**
	* 角色名称ID
	*/
	@BussVirtualColumn(alias = "ROLE_ID")
	@JsonProperty("roleId")
	private String roleId;
	/**
	* 菜单
	*/
	@BussVirtualColumn(alias = "MENU_NAME")
	@JsonProperty("menuName")
	private String menuName;
	/**
	* 菜单编码
	*/
	@BussVirtualColumn(alias = "MENU_CODE")
	@JsonProperty("menuCode")
	private String menuCode;
	/**
	* 功能模块
	*/
	@BussVirtualColumn(alias = "MOUDLE_NAME")
	@JsonProperty("moudleName")
	private String moudleName;
	/**
	* 功能细项
	*/
	@BussVirtualColumn(alias = "FUN_NAME")
	@JsonProperty("funName")
	private String funName;
	/**
	* 显示顺序
	*/
	@BussVirtualColumn(alias = "TAR_SEQ")
	@JsonProperty("tarSeq")
	private BigDecimal tarSeq;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getRoleName() {
		return this.roleName;
	}

	public void setRoleName(String roleName) {
		this.roleName = roleName;
	}

	public String getRoleId() {
		return this.roleId;
	}

	public void setRoleId(String roleId) {
		this.roleId = roleId;
	}

	public String getMenuName() {
		return this.menuName;
	}

	public void setMenuName(String menuName) {
		this.menuName = menuName;
	}

	public String getMenuCode() {
		return this.menuCode;
	}

	public void setMenuCode(String menuCode) {
		this.menuCode = menuCode;
	}

	public String getMoudleName() {
		return this.moudleName;
	}

	public void setMoudleName(String moudleName) {
		this.moudleName = moudleName;
	}

	public String getFunName() {
		return this.funName;
	}

	public void setFunName(String funName) {
		this.funName = funName;
	}

	public BigDecimal getTarSeq() {
		return this.tarSeq;
	}

	public void setTarSeq(BigDecimal tarSeq) {
		this.tarSeq = tarSeq;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}


}