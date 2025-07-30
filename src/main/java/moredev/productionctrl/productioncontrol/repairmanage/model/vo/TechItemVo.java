package moredev.productionctrl.productioncontrol.repairmanage.model.vo;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;
import com.more.fw.api.orm.annotation.BussVirtualTable;

@BussVirtualTable
public class TechItemVo {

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

	@BussVirtualColumn(alias = "ITEM_GENRE")
	@JsonProperty("itemGenre")
	private String itemGenre;

	@BussVirtualColumn(alias = "ITEM_GENRE_NAME")
	@JsonProperty("itemGenreName")
	private String itemGenreName;

	@BussVirtualColumn(alias = "ITEM_SOURCE")
	@JsonProperty("itemSource")
	private String itemSource;

	@BussVirtualColumn(alias = "ITEM_SOURCE_NAME")
	@JsonProperty("itemSourceName")
	private String itemSourceName;

	@BussVirtualColumn(alias = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;

	@BussVirtualColumn(alias = "ITEM_TYPE_NAME")
	@JsonProperty("itemTypeName")
	private String itemTypeName;

	@BussVirtualColumn(alias = "WORKSTATION_ID")
	@JsonProperty("workstationId")
	private String workstationId;

	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;

	@BussVirtualColumn(alias = "GROUP_ID")
	@JsonProperty("groupId")
	private String groupId;

	@BussVirtualColumn(alias = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;

	@BussVirtualColumn(alias = "ASSY_SEQ")
	@JsonProperty("assySeq")
	private BigDecimal assySeq;

	@BussVirtualColumn(alias = "KEYP_QTY")
	@JsonProperty("keypQty")
	private BigDecimal keypQty;

	@BussVirtualColumn(alias = "IS_VALID")
	@JsonProperty("isValid")
	private String isValid;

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

	public String getItemSpec() {
		return itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getItemGenre() {
		return itemGenre;
	}

	public void setItemGenre(String itemGenre) {
		this.itemGenre = itemGenre;
	}

	public String getItemGenreName() {
		return itemGenreName;
	}

	public void setItemGenreName(String itemGenreName) {
		this.itemGenreName = itemGenreName;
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

	public String getItemType() {
		return itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public String getItemTypeName() {
		return itemTypeName;
	}

	public void setItemTypeName(String itemTypeName) {
		this.itemTypeName = itemTypeName;
	}

	public String getWorkstationId() {
		return workstationId;
	}

	public void setWorkstationId(String workstationId) {
		this.workstationId = workstationId;
	}

	public String getAreaName() {
		return areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getGroupId() {
		return groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getGroupName() {
		return groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public BigDecimal getAssySeq() {
		return assySeq;
	}

	public void setAssySeq(BigDecimal assySeq) {
		this.assySeq = assySeq;
	}

	public BigDecimal getKeypQty() {
		return keypQty;
	}

	public void setKeypQty(BigDecimal keypQty) {
		this.keypQty = keypQty;
	}

	public String getIsValid() {
		return isValid;
	}

	public void setIsValid(String isValid) {
		this.isValid = isValid;
	}

}
