package moredev.productionctrl.productioncontrol.productinput.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;
import com.more.fw.api.orm.annotation.BussVirtualTable;

import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;

@BussVirtualTable
public class PassStationVo extends WipTracking {

	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;

	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;


	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;

	@BussVirtualColumn(alias = "MO_NUMBER_ID")
	@JsonProperty("moNumberId")
	private String moNumberId;

	@BussVirtualColumn(alias = "PASS_PRODUCT")
	@JsonProperty("passProduct")
	private int passProduct;

	@BussVirtualColumn(alias = "Last_Num")
	@JsonProperty("lastNum")
	private int lastNum;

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

	public String getMoNumberId() {
		return moNumberId;
	}

	public void setMoNumberId(String moNumberId) {
		this.moNumberId = moNumberId;
	}

	public int getPassProduct() {
		return passProduct;
	}

	public void setPassProduct(int passProduct) {
		this.passProduct = passProduct;
	}


	public int getLastNum() {
		return lastNum;
	}

	public void setLastNum(int lastNum) {
		this.lastNum = lastNum;
	}

}
