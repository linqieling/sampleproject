package moredev.productionctrl.packagemanage.productworkreport.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description:投料相关信息
 * @version 1.0
 * @author hqj
 * @date 2024年1月5日 下午2:20:54
 */
public class FeedInfoVo {
	@Column(name = "IS_FEED")
	@JsonProperty("isFeed")
	private String isFeed;

	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;

	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;

	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;

	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;

	@Column(name = "IS_OPTIONAL")
	@JsonProperty("isOptional")
	private String isOptional;

	@Column(name = "CONTROL_QTY")
	@JsonProperty("controlQty")
	private String controlQty;


	@Column(name = "PLAN_QTY")
	@JsonProperty("planQty")
	private String planQty;


	@Column(name = "ONLINE_QTY")
	@JsonProperty("onlineQty")
	private String onlineQty;

	@Column(name = "TOTAL_FEED_QTY")
	@JsonProperty("totalFeedQty")
	private Integer totalFeedQty;

	public String getIsFeed() {
		return isFeed;
	}

	public void setIsFeed(String isFeed) {
		this.isFeed = isFeed;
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

	public String getItemCodeId() {
		return itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getIsOptional() {
		return isOptional;
	}

	public void setIsOptional(String isOptional) {
		this.isOptional = isOptional;
	}

	public String getControlQty() {
		return controlQty;
	}

	public void setControlQty(String controlQty) {
		this.controlQty = controlQty;
	}

	public String getOnlineQty() {
		return onlineQty;
	}



	public Integer getTotalFeedQty() {
		return totalFeedQty; 
	}

	public void setTotalFeedQty(Integer totalFeedQty) {
		this.totalFeedQty = totalFeedQty;
	}


	public void setOnlineQty(String onlineQty) {
		this.onlineQty = onlineQty; 
	}


	public String getPlanQty() {
		return planQty;
	} 

	public void setPlanQty(String planQty) {
		this.planQty = planQty;
	}



}

