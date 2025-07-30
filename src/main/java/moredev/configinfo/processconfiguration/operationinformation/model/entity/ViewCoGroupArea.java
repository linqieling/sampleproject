package moredev.configinfo.processconfiguration.operationinformation.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：工序基础信息关联区域车间虚拟表模型
 * @author lj
 * 2024-04-09
 */
@BussVirtualTable
@DataVersion
public class ViewCoGroupArea {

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
	* 工序名称
	*/
	@BussVirtualColumn(alias = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;
	/**
	* 线体ID
	*/
	@BussVirtualColumn(alias = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	* 工序编码
	*/
	@BussVirtualColumn(alias = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 生产阶别数据字典PRODUCT_STEP
	*/
	@BussVirtualColumn(alias = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	* 工序类别
	*/
	@BussVirtualColumn(alias = "GROUP_TYPE")
	@JsonProperty("groupType")
	private String groupType;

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

	public String getGroupName() {
		return this.groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getAreaId() {
		return this.areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}

	public String getGroupCode() {
		return this.groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getGroupType() {
		return this.groupType;
	}

	public void setGroupType(String groupType) {
		this.groupType = groupType;
	}


}