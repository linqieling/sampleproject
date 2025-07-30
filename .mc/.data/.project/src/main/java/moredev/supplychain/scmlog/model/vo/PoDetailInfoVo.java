package moredev.supplychain.scmlog.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2024年2月23日 下午2:15:42
 */
public class PoDetailInfoVo {
	@Column(name = "ITEM_NUMBER")
	@JsonProperty("itemNumber")
	private String itemNumber;

	@Column(name = "MATERIAL_CODE")
	@JsonProperty("materialCode")
	private String materialCode;

	@Column(name = "PLAN_NUMBER")
	@JsonProperty("planNumber")
	private String planNumber;

	@Column(name = "EXT_COLUMN1")
	@JsonProperty("extColumn1")
	private String extColumn1;

	@Column(name = "RECEIVE_DATE")
	@JsonProperty("receiveDate")
	private String receiveDate;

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

	public String getPlanNumber() {
		return planNumber;
	}

	public void setPlanNumber(String planNumber) {
		this.planNumber = planNumber;
	}

	public String getExtColumn1() {
		return extColumn1;
	}

	public void setExtColumn1(String extColumn1) {
		this.extColumn1 = extColumn1;
	}

	public String getReceiveDate() {
		return receiveDate;
	}

	public void setReceiveDate(String receiveDate) {
		this.receiveDate = receiveDate;
	}

}

