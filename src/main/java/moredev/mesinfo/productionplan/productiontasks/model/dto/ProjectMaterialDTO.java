package moredev.mesinfo.productionplan.productiontasks.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectDetail;

/**
 * @Description:TODO
 * @version 1.0
 * @author cqf
 * @date 2024年9月9日 下午10:55:10
 */
public class ProjectMaterialDTO {
	
	private String itemCode;
	
	private String itemCodeId;
	
	private String itemName; 
	
	private String itemSpec;
	
	private Integer singleQty;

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

	public Integer getSingleQty() {
		return singleQty;
	}

	public void setSingleQty(Integer singleQty) {
		this.singleQty = singleQty;
	}

	public String getItemCodeId() {
		return itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}
	
}

