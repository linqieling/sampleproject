package moredev.productionctrl.productioncontrol.repairmanage.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：组织机构下的部门信息模型
* @author wzy
* 2023-10-23
*/
@BussVirtualTable
@DataVersion
public class ViewSubDept   {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 部门名称
	*/
	@BussVirtualColumn(alias = "NAME")
	@JsonProperty("name")
	private String name;
	/**
	* ERP编码
	*/
	@BussVirtualColumn(alias = "ERP_CODE")
	@JsonProperty("erpCode")
	private String erpCode;
	/**
	* 单位编码
	*/
	@BussVirtualColumn(alias = "DEP_SN")
	@JsonProperty("depSn")
	private String depSn;
	/**
	* 上级单位ID
	*/
	@BussVirtualColumn(alias = "UP_ID")
	@JsonProperty("upId")
	private String upId;
	/**
	* 是否组织机构
	*/
	@BussVirtualColumn(alias = "IS_AUTH")
	@JsonProperty("isAuth")
	private String isAuth;
	/**
	* 分区随机码(00~99)
	*/
	@BussVirtualColumn(alias = "PARTITION_CODE")
	@JsonProperty("partitionCode")
	private String partitionCode;
	/**
	* 节点层级字段
	*/
	@BussVirtualColumn(alias = "PATH")
	@JsonProperty("path")
	private String path;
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

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getErpCode() {
		return this.erpCode;
	}

	public void setErpCode(String erpCode) {
		this.erpCode = erpCode;
	}

	public String getDepSn() {
		return this.depSn;
	}

	public void setDepSn(String depSn) {
		this.depSn = depSn;
	}

	public String getUpId() {
		return this.upId;
	}

	public void setUpId(String upId) {
		this.upId = upId;
	}

	public String getIsAuth() {
		return this.isAuth;
	}

	public void setIsAuth(String isAuth) {
		this.isAuth = isAuth;
	}

	public String getPartitionCode() {
		return this.partitionCode;
	}

	public void setPartitionCode(String partitionCode) {
		this.partitionCode = partitionCode;
	}

	public String getPath() {
		return this.path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}


}