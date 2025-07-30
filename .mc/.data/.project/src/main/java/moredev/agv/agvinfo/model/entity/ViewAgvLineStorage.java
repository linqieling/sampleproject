package moredev.agv.agvinfo.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：AGV线边仓虚拟表模型
* @author nyj
* 2023-07-14
*/
@BussVirtualTable
@DataVersion
public class ViewAgvLineStorage   {

	/**
	* 库位ID
	*/
	@BussVirtualColumn(alias = "STORAGE_ID")
	@JsonProperty("storageId")
	private String storageId;
	/**
	* 组织机构ID
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 工作中心ID
	*/
	@BussVirtualColumn(alias = "WORKSTATION_ID")
	@JsonProperty("workstationId")
	private String workstationId;
	/**
	* 工作中心名称
	*/
	@BussVirtualColumn(alias = "WORK_NAME")
	@JsonProperty("workName")
	private String workName;
	/**
	* 工作中心SN
	*/
	@BussVirtualColumn(alias = "WORK_SN")
	@JsonProperty("workSn")
	private String workSn;
	/**
	* 线体SN
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 线体名称
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* 仓库名称
	*/
	@BussVirtualColumn(alias = "STORAGE_NAME")
	@JsonProperty("storageName")
	private String storageName;
	/**
	* 是否AGV属性
	*/
	@BussVirtualColumn(alias = "IS_AGV")
	@JsonProperty("isAgv")
	private String isAgv;
	/**
	* 是否AGV操作点
	*/
	@BussVirtualColumn(alias = "IS_AGV_OPERATE")
	@JsonProperty("isAgvOperate")
	private String isAgvOperate;

	public String getStorageId() {
		return this.storageId;
	}

	public void setStorageId(String storageId) {
		this.storageId = storageId;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getWorkstationId() {
		return this.workstationId;
	}

	public void setWorkstationId(String workstationId) {
		this.workstationId = workstationId;
	}

	public String getWorkName() {
		return this.workName;
	}

	public void setWorkName(String workName) {
		this.workName = workName;
	}

	public String getWorkSn() {
		return this.workSn;
	}

	public void setWorkSn(String workSn) {
		this.workSn = workSn;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getStorageName() {
		return this.storageName;
	}

	public void setStorageName(String storageName) {
		this.storageName = storageName;
	}

	public String getIsAgv() {
		return this.isAgv;
	}

	public void setIsAgv(String isAgv) {
		this.isAgv = isAgv;
	}

	public String getIsAgvOperate() {
		return this.isAgvOperate;
	}

	public void setIsAgvOperate(String isAgvOperate) {
		this.isAgvOperate = isAgvOperate;
	}


}