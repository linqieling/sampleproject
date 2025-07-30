package moredev.configinfo.peoplepermissions.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：工作中心视图模型
* @author chs
* 2023-04-06
*/
@BussVirtualTable
@DataVersion
public class CoWorkstationView   {

	/**
	* 工作中心主键
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 组织机构编码
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DEPT_NAME")
	@JsonProperty("deptName")
	private String deptName;
	/**
	* 工作中心编码
	*/
	@BussVirtualColumn(alias = "WORK_SN")
	@JsonProperty("workSn")
	private String workSn;
	/**
	* 工作中心名称
	*/
	@BussVirtualColumn(alias = "WORK_NAME")
	@JsonProperty("workName")
	private String workName;
	/**
	* 线体编码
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
	* 工序编码
	*/
	@BussVirtualColumn(alias = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 工序名称
	*/
	@BussVirtualColumn(alias = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDeptName() {
		return this.deptName;
	}

	public void setDeptName(String deptName) {
		this.deptName = deptName;
	}

	public String getWorkSn() {
		return this.workSn;
	}

	public void setWorkSn(String workSn) {
		this.workSn = workSn;
	}

	public String getWorkName() {
		return this.workName;
	}

	public void setWorkName(String workName) {
		this.workName = workName;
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

	public String getGroupCode() {
		return this.groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getGroupName() {
		return this.groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}


}