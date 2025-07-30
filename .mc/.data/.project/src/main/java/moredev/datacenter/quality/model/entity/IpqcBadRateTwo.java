package moredev.datacenter.quality.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：IPQC巡检样本不良率样式二模型
* @author zy
* 2023-11-06
*/
@BussVirtualTable
@DataVersion
public class IpqcBadRateTwo   {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* AREA_SN
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* AREA_NAME
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* DOC_NO
	*/
	@BussVirtualColumn(alias = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* STATUS
	*/
	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* REVIEW_RESULT
	*/
	@BussVirtualColumn(alias = "REVIEW_RESULT")
	@JsonProperty("reviewResult")
	private String reviewResult;
	/**
	* INSPECT_ITEM_NUM
	*/
	@BussVirtualColumn(alias = "INSPECT_ITEM_NUM")
	@JsonProperty("inspectItemNum")
	private BigDecimal inspectItemNum;
	/**
	* BAD_ITEM_NUM
	*/
	@BussVirtualColumn(alias = "BAD_ITEM_NUM")
	@JsonProperty("badItemNum")
	private BigDecimal badItemNum;
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* DATA_AUTH_NAME
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* AREA_TYPE
	*/
	@BussVirtualColumn(alias = "AREA_TYPE")
	@JsonProperty("areaType")
	private String areaType;
	/**
	* CREATE_TIME
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getReviewResult() {
		return this.reviewResult;
	}

	public void setReviewResult(String reviewResult) {
		this.reviewResult = reviewResult;
	}

	public BigDecimal getInspectItemNum() {
		return this.inspectItemNum;
	}

	public void setInspectItemNum(BigDecimal inspectItemNum) {
		this.inspectItemNum = inspectItemNum;
	}

	public BigDecimal getBadItemNum() {
		return this.badItemNum;
	}

	public void setBadItemNum(BigDecimal badItemNum) {
		this.badItemNum = badItemNum;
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

	public String getAreaType() {
		return this.areaType;
	}

	public void setAreaType(String areaType) {
		this.areaType = areaType;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}


}