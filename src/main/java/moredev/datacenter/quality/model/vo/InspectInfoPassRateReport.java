package moredev.datacenter.quality.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：IQC检验批合格率模型
* @author wx
* 2023-02-08
*/
@BussVirtualTable
public class InspectInfoPassRateReport   {
	
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;

	/**
	* STATIS_DATE
	*/
	@BussVirtualColumn(alias = "STATIS_DATE")
	@JsonProperty("statisDate")
	private String statisDate;
	/**
	* 检验批数
	*/
	@BussVirtualColumn(alias = "TOTAL_COUNT")
	@JsonProperty("totalCount")
	private BigDecimal totalCount;
	/**
	* 让步接收批数
	*/
	@BussVirtualColumn(alias = "CONCESSION_COUNT")
	@JsonProperty("concessionCount")
	private BigDecimal concessionCount;
	/**
	* 部分接收批数
	*/
	@BussVirtualColumn(alias = "PART_COUNT")
	@JsonProperty("partCount")
	private BigDecimal partCount;
	/**
	* 拒绝批数
	*/
	@BussVirtualColumn(alias = "REJECT_COUNT")
	@JsonProperty("rejectCount")
	private BigDecimal rejectCount;
	/**
	* 允许批数
	*/
	@BussVirtualColumn(alias = "ACCEPT_COUNT")
	@JsonProperty("acceptCount")
	private BigDecimal acceptCount;
	/**
	* 合格率
	*/
	@BussVirtualColumn(alias = "PASS_RATE")
	@JsonProperty("passRate")
	private String passRate;
	/**
	* 目标合格率
	*/
	@BussVirtualColumn(alias = "TARGET_PASS_RATE")
	@JsonProperty("targetPassRate")
	private String targetPassRate;
	/**
	* 物料id
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 供应商id
	*/
	@BussVirtualColumn(alias = "SUPPLIER_ID")
	@JsonProperty("supplierId")
	private String supplierId;
	/**
	* 物料分组
	*/
	@BussVirtualColumn(alias = "ASITEM_GENRE")
	@JsonProperty("asitemGenre")
	private String asitemGenre;
	/**
	* 筛选时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;

	public String getStatisDate() {
		return this.statisDate;
	}

	public void setStatisDate(String statisDate) {
		this.statisDate = statisDate;
	}

	public BigDecimal getTotalCount() {
		return this.totalCount;
	}

	public void setTotalCount(BigDecimal totalCount) {
		this.totalCount = totalCount;
	}

	public BigDecimal getConcessionCount() {
		return this.concessionCount;
	}

	public void setConcessionCount(BigDecimal concessionCount) {
		this.concessionCount = concessionCount;
	}

	public BigDecimal getPartCount() {
		return this.partCount;
	}

	public void setPartCount(BigDecimal partCount) {
		this.partCount = partCount;
	}

	public BigDecimal getRejectCount() {
		return this.rejectCount;
	}

	public void setRejectCount(BigDecimal rejectCount) {
		this.rejectCount = rejectCount;
	}

	public BigDecimal getAcceptCount() {
		return this.acceptCount;
	}

	public void setAcceptCount(BigDecimal acceptCount) {
		this.acceptCount = acceptCount;
	}

	public String getPassRate() {
		return this.passRate;
	}

	public void setPassRate(String passRate) {
		this.passRate = passRate;
	}

	public String getTargetPassRate() {
		return this.targetPassRate;
	}

	public void setTargetPassRate(String targetPassRate) {
		this.targetPassRate = targetPassRate;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getSupplierId() {
		return this.supplierId;
	}

	public void setSupplierId(String supplierId) {
		this.supplierId = supplierId;
	}

	public String getAsitemGenre() {
		return this.asitemGenre;
	}

	public void setAsitemGenre(String asitemGenre) {
		this.asitemGenre = asitemGenre;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getDataAuth() {
		return dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}


}