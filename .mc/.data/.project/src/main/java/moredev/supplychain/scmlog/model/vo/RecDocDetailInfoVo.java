package moredev.supplychain.scmlog.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2024年1月23日 下午5:45:19
 */
public class RecDocDetailInfoVo {
	@Column(name = "ITEM_SEQ")
	@JsonProperty("itemNumber")
	private String itemNumber;

	@Column(name = "ITEM_CODE")
	@JsonProperty("materialCode")
	private String materialCode;

	@Column(name = "ITEM_NAME")
	@JsonProperty("materialName")
	private String materialName;

	@Column(name = "PLAN_QTY")
	@JsonProperty("planNumber")
	private String planNumber;

	public String getItemNumber() {
		return itemNumber;
	}

	public void setItemNumber(String itemNumber) {
		this.itemNumber = itemNumber;
	}

	public String getMaterialCode() {
		return materialCode;
	}

	public void setMaterialCode(String materialCode) {
		this.materialCode = materialCode;
	}

	public String getMaterialName() {
		return materialName;
	}

	public void setMaterialName(String materialName) {
		this.materialName = materialName;
	}

	public String getPlanNumber() {
		return planNumber;
	}

	public void setPlanNumber(String planNumber) {
		this.planNumber = planNumber;
	}

}

