package moredev.configinfo.mobilefactory.appuser.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：用户功能所有人模型勿动模型
* @author cgc
* 2023-05-31
*/
@BussVirtualTable
@DataVersion
public class ViewUserManageAll   {

	/**
	* 导航菜单
	*/
	@BussVirtualColumn(alias = "MENU_ID")
	@JsonProperty("menuId")
	private String menuId;
	/**
	* 导航菜单编码
	*/
	@BussVirtualColumn(alias = "MENU_CODE")
	@JsonProperty("menuCode")
	private String menuCode;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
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
	* APP功能模块ID
	*/
	@BussVirtualColumn(alias = "TAR_MOUDLE_ID")
	@JsonProperty("tarMoudleId")
	private String tarMoudleId;
	/**
	* 功能细项ID
	*/
	@BussVirtualColumn(alias = "TAS_FUN_ID")
	@JsonProperty("tasFunId")
	private String tasFunId;
	/**
	* 显示类型
	*/
	@BussVirtualColumn(alias = "SHOW_TYPE")
	@JsonProperty("showType")
	private String showType;
	/**
	* 显示顺序
	*/
	@BussVirtualColumn(alias = "TAS_SEQ")
	@JsonProperty("tasSeq")
	private BigDecimal tasSeq;
	/**
	* 用户APP配置表ID
	*/
	@BussVirtualColumn(alias = "TAS_USER_ID")
	@JsonProperty("tasUserId")
	private String tasUserId;

	public String getMenuId() {
		return this.menuId;
	}

	public void setMenuId(String menuId) {
		this.menuId = menuId;
	}

	public String getMenuCode() {
		return this.menuCode;
	}

	public void setMenuCode(String menuCode) {
		this.menuCode = menuCode;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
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

	public String getTarMoudleId() {
		return this.tarMoudleId;
	}

	public void setTarMoudleId(String tarMoudleId) {
		this.tarMoudleId = tarMoudleId;
	}

	public String getTasFunId() {
		return this.tasFunId;
	}

	public void setTasFunId(String tasFunId) {
		this.tasFunId = tasFunId;
	}

	public String getShowType() {
		return this.showType;
	}

	public void setShowType(String showType) {
		this.showType = showType;
	}

	public BigDecimal getTasSeq() {
		return this.tasSeq;
	}

	public void setTasSeq(BigDecimal tasSeq) {
		this.tasSeq = tasSeq;
	}

	public String getTasUserId() {
		return this.tasUserId;
	}

	public void setTasUserId(String tasUserId) {
		this.tasUserId = tasUserId;
	}


}