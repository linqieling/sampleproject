package moredev.systemmodel.datacollection.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：数据采集工作中心虚拟表模型
* @author ztf
* 2023-10-30
*/
@BussVirtualTable
@DataVersion
public class ViewCollectionWorkCenter   {

	/**
	* MKEY
	*/
	@BussVirtualColumn(alias = "MKEY")
	@JsonProperty("mkey")
	private String mkey;
	/**
	* 工作中心
	*/
	@BussVirtualColumn(alias = "WORK_CENTER")
	@JsonProperty("workCenter")
	private String workCenter;
	/**
	* 工作中心名称
	*/
	@BussVirtualColumn(alias = "WORK_NAME")
	@JsonProperty("workName")
	private String workName;
	/**
	* 线别
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 线别名称
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* 工序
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
	/**
	* 组织机构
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
	* 工序ID
	*/
	@BussVirtualColumn(alias = "GROUP_ID")
	@JsonProperty("groupId")
	private String groupId;
	/**
	* 有效标识
	*/
	@BussVirtualColumn(alias = "IS_VALID")
	@JsonProperty("isValid")
	private String isValid;

	public String getMkey() {
		return this.mkey;
	}

	public void setMkey(String mkey) {
		this.mkey = mkey;
	}

	public String getWorkCenter() {
		return this.workCenter;
	}

	public void setWorkCenter(String workCenter) {
		this.workCenter = workCenter;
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

	public String getGroupId() {
		return this.groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getIsValid() {
		return this.isValid;
	}

	public void setIsValid(String isValid) {
		this.isValid = isValid;
	}


}