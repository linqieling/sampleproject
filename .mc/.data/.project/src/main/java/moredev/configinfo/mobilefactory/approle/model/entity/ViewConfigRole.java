package moredev.configinfo.mobilefactory.approle.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：已配置角色权限虚拟表勿动模型
 * @author zy
 * 2023-11-23
 */
@BussVirtualTable
@DataVersion
public class ViewConfigRole {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* UP_ID
	*/
	@BussVirtualColumn(alias = "UP_ID")
	@JsonProperty("upId")
	private String upId;
	/**
	* VALUE
	*/
	@BussVirtualColumn(alias = "VALUE")
	@JsonProperty("value")
	private String value;
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* TAR_ROLE_ID
	*/
	@BussVirtualColumn(alias = "TAR_ROLE_ID")
	@JsonProperty("tarRoleId")
	private String tarRoleId;
	/**
	* TYPE
	*/
	@BussVirtualColumn(alias = "TYPE")
	@JsonProperty("type")
	private String type;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getUpId() {
		return this.upId;
	}

	public void setUpId(String upId) {
		this.upId = upId;
	}

	public String getValue() {
		return this.value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getTarRoleId() {
		return this.tarRoleId;
	}

	public void setTarRoleId(String tarRoleId) {
		this.tarRoleId = tarRoleId;
	}

	public String getType() {
		return this.type;
	}

	public void setType(String type) {
		this.type = type;
	}


}