package moredev.defaultmodule.configurationcenter.warehouse.storekeeper.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：库管员虚拟表模型
* @author wzy
* 2023-08-08
*/
@BussVirtualTable
@DataVersion
public class ViewItemControl   {

	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 部门ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 库管员
	*/
	@BussVirtualColumn(alias = "STORE_EMP")
	@JsonProperty("storeEmp")
	private String storeEmp;
	/**
	* 库管员名称
	*/
	@BussVirtualColumn(alias = "NAME")
	@JsonProperty("name")
	private String name;

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getStoreEmp() {
		return this.storeEmp;
	}

	public void setStoreEmp(String storeEmp) {
		this.storeEmp = storeEmp;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}


}