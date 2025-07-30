package moredev.productionctrl.productioncontrol.repairmanage.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;
import com.more.fw.api.orm.annotation.BussVirtualTable;

@BussVirtualTable
public class DetailErrorVo {

	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;

	@BussVirtualColumn(alias = "ERROR_REASON")
	@JsonProperty("errorReason")
	private String errorReason;

	@BussVirtualColumn(alias = "REASON_DESC")
	@JsonProperty("reasonDesc")
	private String reasonDesc;

	@BussVirtualColumn(alias = "REPAIR_WAY_NAME")
	@JsonProperty("repairWayName")
	private String repairWayName;

	@BussVirtualColumn(alias = "DUTY_DEPT_NAME")
	@JsonProperty("dutyDeptName")
	private String dutyDeptName;

	@BussVirtualColumn(alias = "REPAIR_RESULT_NAME")
	@JsonProperty("repairResultName")
	private String repairResultName;

	@BussVirtualColumn(alias = "ERROR_ITEM")
	@JsonProperty("errorItem")
	private String errorItem;

	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;

	@BussVirtualColumn(alias = "MEMO")
	@JsonProperty("memo")
	private String memo;

	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;

	@BussVirtualColumn(alias = "ERROR_DUTY")
	@JsonProperty("errorDuty")
	private String errorDuty;
	
	public String getAreaName() {
		return areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getErrorReason() {
		return errorReason;
	}

	public void setErrorReason(String errorReason) {
		this.errorReason = errorReason;
	}

	public String getReasonDesc() {
		return reasonDesc;
	}

	public void setReasonDesc(String reasonDesc) {
		this.reasonDesc = reasonDesc;
	}

	public String getRepairWayName() {
		return repairWayName;
	}

	public void setRepairWayName(String repairWayName) {
		this.repairWayName = repairWayName;
	}

	public String getDutyDeptName() {
		return dutyDeptName;
	}

	public void setDutyDeptName(String dutyDeptName) {
		this.dutyDeptName = dutyDeptName;
	}

	public String getRepairResultName() {
		return repairResultName;
	}

	public void setRepairResultName(String repairResultName) {
		this.repairResultName = repairResultName;
	}

	public String getErrorItem() {
		return errorItem;
	}

	public void setErrorItem(String errorItem) {
		this.errorItem = errorItem;
	}

	public String getItemName() {
		return itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getMemo() {
		return memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getItemSpec() {
		return itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getErrorDuty() {
		return errorDuty;
	}

	public void setErrorDuty(String errorDuty) {
		this.errorDuty = errorDuty;
	}
	

}
