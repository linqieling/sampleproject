package moredev.productionctrl.productioncontrol.repairmanage.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;
import com.more.fw.api.orm.annotation.BussVirtualTable;

@BussVirtualTable
public class WipKeypInfoVo {

	@BussVirtualColumn(alias = "WORKSTATION_ID")
	@JsonProperty("workstationId")
	private String workstationId;

	@BussVirtualColumn(alias = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;

	@BussVirtualColumn(alias = "KEYP_ID")
	@JsonProperty("keypId")
	private String keypId;

	@BussVirtualColumn(alias = "KEYP_SN")
	@JsonProperty("keypSn")
	private String keypSn;

	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;

	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;

	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;

	@BussVirtualColumn(alias = "KEYP_QTY")
	@JsonProperty("keypQty")
	private String keypQty;

	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;

	@BussVirtualColumn(alias = "STATUS_NAME")
	@JsonProperty("statusName")
	private String statusName;

	@BussVirtualColumn(alias = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;

	@BussVirtualColumn(alias = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;

	@BussVirtualColumn(alias = "ITEM_SOURCE")
	@JsonProperty("itemSource")
	private String itemSource;

	@BussVirtualColumn(alias = "ITEM_SOURCE_NAME")
	@JsonProperty("itemSourceName")
	private String itemSourceName;

	@BussVirtualColumn(alias = "IS_VALID")
	@JsonProperty("isValid")
	private String isValid;

	@BussVirtualColumn(alias = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;

	@BussVirtualColumn(alias = "HANDLE_TYPE")
	@JsonProperty("handleType")
	private String handleType;

	@BussVirtualColumn(alias = "PRODUCT_STEP_PRO")
	@JsonProperty("productStepPro")
	private String productStepPro;

	public String getWorkstationId() {
		return workstationId;
	}

	public void setWorkstationId(String workstationId) {
		this.workstationId = workstationId;
	}

	public String getAreaId() {
		return areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}

	public String getKeypId() {
		return keypId;
	}

	public void setKeypId(String keypId) {
		this.keypId = keypId;
	}

	public String getKeypSn() {
		return keypSn;
	}

	public void setKeypSn(String keypSn) {
		this.keypSn = keypSn;
	}

	public String getItemCode() {
		return itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemName() {
		return itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getKeypQty() {
		return keypQty;
	}

	public void setKeypQty(String keypQty) {
		this.keypQty = keypQty;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getStatusName() {
		return statusName;
	}

	public void setStatusName(String statusName) {
		this.statusName = statusName;
	}

	public String getGroupCode() {
		return groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getGroupName() {
		return groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getItemSource() {
		return itemSource;
	}

	public void setItemSource(String itemSource) {
		this.itemSource = itemSource;
	}

	public String getItemSourceName() {
		return itemSourceName;
	}

	public void setItemSourceName(String itemSourceName) {
		this.itemSourceName = itemSourceName;
	}

	public String getIsValid() {
		return isValid;
	}

	public void setIsValid(String isValid) {
		this.isValid = isValid;
	}

	public String getProductStep() {
		return productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getHandleType() {
		return handleType;
	}

	public void setHandleType(String handleType) {
		this.handleType = handleType;
	}

	public String getProductStepPro() {
		return productStepPro;
	}

	public void setProductStepPro(String productStepPro) {
		this.productStepPro = productStepPro;
	}

	public String getItemSpec() {
		return itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec; 
	}
}
