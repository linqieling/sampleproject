package moredev.qmsinfo.faimodule.faiinfo.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：首件设备信息模型
* @author yhp
* 2023-07-25
*/
@BussVirtualTable
@DataVersion
public class ViewFirstDevice   {

	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 设备名称
	*/
	@BussVirtualColumn(alias = "DEVICE_NAME")
	@JsonProperty("deviceName")
	private String deviceName;
	/**
	* 设备ID
	*/
	@BussVirtualColumn(alias = "DEVICE_ID")
	@JsonProperty("deviceId")
	private String deviceId;

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDeviceName() {
		return this.deviceName;
	}

	public void setDeviceName(String deviceName) {
		this.deviceName = deviceName;
	}

	public String getDeviceId() {
		return this.deviceId;
	}

	public void setDeviceId(String deviceId) {
		this.deviceId = deviceId;
	}


}