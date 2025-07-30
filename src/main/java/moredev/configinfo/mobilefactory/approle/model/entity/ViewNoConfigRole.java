package moredev.configinfo.mobilefactory.approle.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：未配置角色权限虚拟表勿动模型
 * @author zy
 * 2023-11-23
 */
@BussVirtualTable
@DataVersion
public class ViewNoConfigRole {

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
	* MANAGE_ID
	*/
	@BussVirtualColumn(alias = "MANAGE_ID")
	@JsonProperty("manageId")
	private String manageId;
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

	public String getManageId() {
		return this.manageId;
	}

	public void setManageId(String manageId) {
		this.manageId = manageId;
	}

	public String getType() {
		return this.type;
	}

	public void setType(String type) {
		this.type = type;
	}


}