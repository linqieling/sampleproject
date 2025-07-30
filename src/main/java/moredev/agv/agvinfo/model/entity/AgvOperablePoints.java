package moredev.agv.agvinfo.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：AGV可操作点位视图模型
* @author nyj
* 2023-06-14
*/
@BussVirtualTable
@DataVersion
public class AgvOperablePoints   {

	/**
	* 库位ID
	*/
	@BussVirtualColumn(alias = "STORAGE_ID")
	@JsonProperty("storageId")
	private String storageId;
	/**
	* 库位名称
	*/
	@BussVirtualColumn(alias = "WH_NAME")
	@JsonProperty("whName")
	private String whName;
	/**
	* 库位SN
	*/
	@BussVirtualColumn(alias = "WH_SN")
	@JsonProperty("whSn")
	private String whSn;
	/**
	* 库位类型
	*/
	@BussVirtualColumn(alias = "WH_TYPE")
	@JsonProperty("whType")
	private String whType;
	/**
	* 工作中心ID
	*/
	@BussVirtualColumn(alias = "WORKSTATION_ID")
	@JsonProperty("workstationId")
	private String workstationId;
	/**
	* 工作中心名称
	*/
	@BussVirtualColumn(alias = "WS_NAME")
	@JsonProperty("wsName")
	private String wsName;
	/**
	* 工作中心SN
	*/
	@BussVirtualColumn(alias = "WS_SN")
	@JsonProperty("wsSn")
	private String wsSn;
	/**
	* 工作中心类型
	*/
	@BussVirtualColumn(alias = "WS_TYPE")
	@JsonProperty("wsType")
	private String wsType;
	/**
	* 物料ID
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 物料编码
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 物料规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 容量
	*/
	@BussVirtualColumn(alias = "VOLUME")
	@JsonProperty("volume")
	private BigDecimal volume;
	/**
	* 是否为容器
	*/
	@BussVirtualColumn(alias = "IS_CONTAINER")
	@JsonProperty("isContainer")
	private String isContainer;
	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 组织机构ID
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 物料类型
	*/
	@BussVirtualColumn(alias = "AREA_TYPE")
	@JsonProperty("areaType")
	private String areaType;

	public String getStorageId() {
		return this.storageId;
	}

	public void setStorageId(String storageId) {
		this.storageId = storageId;
	}

	public String getWhName() {
		return this.whName;
	}

	public void setWhName(String whName) {
		this.whName = whName;
	}

	public String getWhSn() {
		return this.whSn;
	}

	public void setWhSn(String whSn) {
		this.whSn = whSn;
	}

	public String getWhType() {
		return this.whType;
	}

	public void setWhType(String whType) {
		this.whType = whType;
	}

	public String getWorkstationId() {
		return this.workstationId;
	}

	public void setWorkstationId(String workstationId) {
		this.workstationId = workstationId;
	}

	public String getWsName() {
		return this.wsName;
	}

	public void setWsName(String wsName) {
		this.wsName = wsName;
	}

	public String getWsSn() {
		return this.wsSn;
	}

	public void setWsSn(String wsSn) {
		this.wsSn = wsSn;
	}

	public String getWsType() {
		return this.wsType;
	}

	public void setWsType(String wsType) {
		this.wsType = wsType;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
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

	public BigDecimal getVolume() {
		return this.volume;
	}

	public void setVolume(BigDecimal volume) {
		this.volume = volume;
	}

	public String getIsContainer() {
		return this.isContainer;
	}

	public void setIsContainer(String isContainer) {
		this.isContainer = isContainer;
	}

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

	public String getAreaType() {
		return this.areaType;
	}

	public void setAreaType(String areaType) {
		this.areaType = areaType;
	}


}