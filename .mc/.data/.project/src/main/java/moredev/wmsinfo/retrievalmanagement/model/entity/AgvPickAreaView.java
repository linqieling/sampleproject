package moredev.wmsinfo.retrievalmanagement.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：AGV拣货配置库位视图模型
* @author ztf
* 2023-06-28
*/
@BussVirtualTable
@DataVersion
public class AgvPickAreaView   {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 库位名称
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* 库位编码
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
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

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}


}