package moredev.productionctrl.productioncontrol.repairmanage.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：维修工作中心虚拟表模型
* @author ztf
* 2023-09-20
*/
@BussVirtualTable
@DataVersion
public class ViewRepairWorkstation   {

	/**
	* 工作中心ID
	*/
	@BussVirtualColumn(alias = "MKEY")
	@JsonProperty("mkey")
	private String mkey;
	/**
	* 工作中心名称
	*/
	@BussVirtualColumn(alias = "VAL")
	@JsonProperty("val")
	private String val;
	/**
	* 工作中心编码
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 线别
	*/
	@BussVirtualColumn(alias = "PARENT_SN")
	@JsonProperty("parentSn")
	private String parentSn;
	/**
	* 线别名称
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
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;

	public String getMkey() {
		return this.mkey;
	}

	public void setMkey(String mkey) {
		this.mkey = mkey;
	}

	public String getVal() {
		return this.val;
	}

	public void setVal(String val) {
		this.val = val;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getParentSn() {
		return this.parentSn;
	}

	public void setParentSn(String parentSn) {
		this.parentSn = parentSn;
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


}