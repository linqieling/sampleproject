package moredev.agv.agvinfo.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：AGV区域信息视图模型
* @author gb
* 2023-07-03
*/
@BussVirtualTable
@DataVersion
public class AgvAreaView   {

	/**
	* 主键
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 面别
	*/
	@BussVirtualColumn(alias = "AREA_FACE")
	@JsonProperty("areaFace")
	private String areaFace;
	/**
	* 名称
	*/
	@BussVirtualColumn(alias = "VAL")
	@JsonProperty("val")
	private String val;
	/**
	* 仓库编码
	*/
	@BussVirtualColumn(alias = "MKEY")
	@JsonProperty("mkey")
	private String mkey;
	/**
	* 类别
	*/
	@BussVirtualColumn(alias = "AREA_TYPE")
	@JsonProperty("areaType")
	private String areaType;
	/**
	* 上级ID
	*/
	@BussVirtualColumn(alias = "SUPERIOR_ID")
	@JsonProperty("superiorId")
	private String superiorId;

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

	public String getAreaFace() {
		return this.areaFace;
	}

	public void setAreaFace(String areaFace) {
		this.areaFace = areaFace;
	}

	public String getVal() {
		return this.val;
	}

	public void setVal(String val) {
		this.val = val;
	}

	public String getMkey() {
		return this.mkey;
	}

	public void setMkey(String mkey) {
		this.mkey = mkey;
	}

	public String getAreaType() {
		return this.areaType;
	}

	public void setAreaType(String areaType) {
		this.areaType = areaType;
	}

	public String getSuperiorId() {
		return this.superiorId;
	}

	public void setSuperiorId(String superiorId) {
		this.superiorId = superiorId;
	}


}