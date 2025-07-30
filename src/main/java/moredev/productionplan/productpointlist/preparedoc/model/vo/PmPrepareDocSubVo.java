package moredev.productionplan.productpointlist.preparedoc.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import moredev.productionplan.productpointlist.preparedoc.model.entity.PmPrepareDocSub;

public class PmPrepareDocSubVo extends PmPrepareDocSub{
	
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	
	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	
	
	@Column(name = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	
	@Column(name = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	
	@Column(name = "AFFECT_INFO")
	@JsonProperty("affectInfo")
	private String affectInfo;
	
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	
	@Column(name = "CHECK_USER_NAME")
	@JsonProperty("checkUserName")
	private String checkUserName;
	
	@Column(name = "AUDIT_USER_NAME")
	@JsonProperty("auditUserName")
	private String auditUserName;

	public String getItemSn() {
		return itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getItemName() {
		return itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemType() {
		return itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public String getProductStep() {
		return productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getAffectInfo() {
		return affectInfo;
	}

	public void setAffectInfo(String affectInfo) {
		this.affectInfo = affectInfo;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getCheckUserName() {
		return checkUserName;
	}

	public void setCheckUserName(String checkUserName) {
		this.checkUserName = checkUserName;
	}

	public String getAuditUserName() {
		return auditUserName;
	}

	public void setAuditUserName(String auditUserName) {
		this.auditUserName = auditUserName;
	}
	
	
	
}
