package moredev.configinfo.mobilefactory.appuser.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：用户功能当前用户模型勿动模型
* @author cgc
* 2023-05-31
*/
@BussVirtualTable
@DataVersion
public class ViewUserManageUser   {

	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 导航菜单字典编码
	*/
	@BussVirtualColumn(alias = "MENU_CODE")
	@JsonProperty("menuCode")
	private String menuCode;
	/**
	* 导航菜单
	*/
	@BussVirtualColumn(alias = "MENU_ID")
	@JsonProperty("menuId")
	private String menuId;
	/**
	* 功能模块
	*/
	@BussVirtualColumn(alias = "MOUDLE_NAME")
	@JsonProperty("moudleName")
	private String moudleName;
	/**
	* 功能细项
	*/
	@BussVirtualColumn(alias = "TAS_FUN_NAME")
	@JsonProperty("tasFunName")
	private String tasFunName;
	/**
	* 显示类型
	*/
	@BussVirtualColumn(alias = "SHOW_TYPE")
	@JsonProperty("showType")
	private String showType;

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getMenuCode() {
		return this.menuCode;
	}

	public void setMenuCode(String menuCode) {
		this.menuCode = menuCode;
	}

	public String getMenuId() {
		return this.menuId;
	}

	public void setMenuId(String menuId) {
		this.menuId = menuId;
	}

	public String getMoudleName() {
		return this.moudleName;
	}

	public void setMoudleName(String moudleName) {
		this.moudleName = moudleName;
	}

	public String getTasFunName() {
		return this.tasFunName;
	}

	public void setTasFunName(String tasFunName) {
		this.tasFunName = tasFunName;
	}

	public String getShowType() {
		return this.showType;
	}

	public void setShowType(String showType) {
		this.showType = showType;
	}


}