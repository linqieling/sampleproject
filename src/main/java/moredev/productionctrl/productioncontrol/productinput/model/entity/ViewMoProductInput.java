package moredev.productionctrl.productioncontrol.productinput.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：制令单产品投入模型
 * @author cjf
 * 2024-08-16
 */
@BussVirtualTable
@DataVersion
public class ViewMoProductInput {

	/**
	* 制令单ID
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
	* 制令单号
	*/
	@BussVirtualColumn(alias = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 工艺ID
	*/
	@BussVirtualColumn(alias = "TECH_ID")
	@JsonProperty("techId")
	private String techId;
	/**
	* 开始工序编码
	*/
	@BussVirtualColumn(alias = "START_GROUP")
	@JsonProperty("startGroup")
	private String startGroup;
	/**
	* 结束工序编码
	*/
	@BussVirtualColumn(alias = "END_GROUP")
	@JsonProperty("endGroup")
	private String endGroup;
	/**
	* 在线制令单ID
	*/
	@BussVirtualColumn(alias = "ONLINE_MO_NUMBER_ID")
	@JsonProperty("onlineMoNumberId")
	private String onlineMoNumberId;
	/**
	* 制令单状态
	*/
	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 在线制令单线体ID
	*/
	@BussVirtualColumn(alias = "ONLINE_AREA_ID")
	@JsonProperty("onlineAreaId")
	private String onlineAreaId;
	/**
	* 工单号
	*/
	@BussVirtualColumn(alias = "PROJECT_NO")
	@JsonProperty("projectNo")
	private String projectNo;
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
	* 产品ID
	*/
	@BussVirtualColumn(alias = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;
	/**
	* 产品料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 产品名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 产品规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 产品版本
	*/
	@BussVirtualColumn(alias = "MODEL_VER")
	@JsonProperty("modelVer")
	private String modelVer;
	/**
	* 开始工序ID
	*/
	@BussVirtualColumn(alias = "START_GROUP_ID")
	@JsonProperty("startGroupId")
	private String startGroupId;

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

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getTechId() {
		return this.techId;
	}

	public void setTechId(String techId) {
		this.techId = techId;
	}

	public String getStartGroup() {
		return this.startGroup;
	}

	public void setStartGroup(String startGroup) {
		this.startGroup = startGroup;
	}

	public String getEndGroup() {
		return this.endGroup;
	}

	public void setEndGroup(String endGroup) {
		this.endGroup = endGroup;
	}

	public String getOnlineMoNumberId() {
		return this.onlineMoNumberId;
	}

	public void setOnlineMoNumberId(String onlineMoNumberId) {
		this.onlineMoNumberId = onlineMoNumberId;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getOnlineAreaId() {
		return this.onlineAreaId;
	}

	public void setOnlineAreaId(String onlineAreaId) {
		this.onlineAreaId = onlineAreaId;
	}

	public String getProjectNo() {
		return this.projectNo;
	}

	public void setProjectNo(String projectNo) {
		this.projectNo = projectNo;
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

	public String getModelCodeId() {
		return this.modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getModelVer() {
		return this.modelVer;
	}

	public void setModelVer(String modelVer) {
		this.modelVer = modelVer;
	}

	public String getStartGroupId() {
		return this.startGroupId;
	}

	public void setStartGroupId(String startGroupId) {
		this.startGroupId = startGroupId;
	}


}