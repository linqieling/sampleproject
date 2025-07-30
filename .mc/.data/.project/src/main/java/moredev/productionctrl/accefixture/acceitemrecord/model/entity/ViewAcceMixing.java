package moredev.productionctrl.accefixture.acceitemrecord.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：辅料搅拌虚拟表模型
 * @author crx
 * 2024-08-26
 */
@BussVirtualTable
@DataVersion
public class ViewAcceMixing {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* 辅料料号ID
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 辅料SN
	*/
	@BussVirtualColumn(alias = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 状态
	*/
	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 搅拌放行
	*/
	@BussVirtualColumn(alias = "MIXING_PASS")
	@JsonProperty("mixingPass")
	private String mixingPass;
	/**
	* 搅拌开始时间
	*/
	@BussVirtualColumn(alias = "MIXING_BEGIN")
	@JsonProperty("mixingBegin")
	private Date mixingBegin;
	/**
	* 搅拌结束时间
	*/
	@BussVirtualColumn(alias = "MIXING_END")
	@JsonProperty("mixingEnd")
	private Date mixingEnd;
	/**
	* 搅拌时长下限(min)
	*/
	@BussVirtualColumn(alias = "MIXING_MIN")
	@JsonProperty("mixingMin")
	private BigDecimal mixingMin;
	/**
	* 搅拌时长上限(min)
	*/
	@BussVirtualColumn(alias = "MIXING_MAX")
	@JsonProperty("mixingMax")
	private BigDecimal mixingMax;
	/**
	* 辅料类型
	*/
	@BussVirtualColumn(alias = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* 辅料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 辅料名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 搅拌状态
	*/
	@BussVirtualColumn(alias = "MIXING_STATUS")
	@JsonProperty("mixingStatus")
	private String mixingStatus;
	/**
	* 辅料规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 已搅拌时长(min)
	*/
	@BussVirtualColumn(alias = "THAWING_LENGTH")
	@JsonProperty("thawingLength")
	private BigDecimal thawingLength;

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

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getMixingPass() {
		return this.mixingPass;
	}

	public void setMixingPass(String mixingPass) {
		this.mixingPass = mixingPass;
	}

	public Date getMixingBegin() {
		return this.mixingBegin;
	}

	public void setMixingBegin(Date mixingBegin) {
		this.mixingBegin = mixingBegin;
	}

	public Date getMixingEnd() {
		return this.mixingEnd;
	}

	public void setMixingEnd(Date mixingEnd) {
		this.mixingEnd = mixingEnd;
	}

	public BigDecimal getMixingMin() {
		return this.mixingMin;
	}

	public void setMixingMin(BigDecimal mixingMin) {
		this.mixingMin = mixingMin;
	}

	public BigDecimal getMixingMax() {
		return this.mixingMax;
	}

	public void setMixingMax(BigDecimal mixingMax) {
		this.mixingMax = mixingMax;
	}

	public String getItemType() {
		return this.itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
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

	public String getMixingStatus() {
		return this.mixingStatus;
	}

	public void setMixingStatus(String mixingStatus) {
		this.mixingStatus = mixingStatus;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public BigDecimal getThawingLength() {
		return this.thawingLength;
	}

	public void setThawingLength(BigDecimal thawingLength) {
		this.thawingLength = thawingLength;
	}


}