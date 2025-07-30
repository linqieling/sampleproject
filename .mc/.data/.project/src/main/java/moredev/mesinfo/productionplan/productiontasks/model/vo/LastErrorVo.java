package moredev.mesinfo.productionplan.productiontasks.model.vo;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

public class LastErrorVo {

	@Column(name = "ID")
	@JsonProperty("id")
	private String id;

	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;

	@Column(name = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;

	@Column(name = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;

	@Column(name = "GROUP_ID")
	@JsonProperty("groupId")
	private String groupId;

	@Column(name = "GROUP_SEQ")
	@JsonProperty("groupSeq")
	private String groupSeq;

	@Column(name = "TECHNICS_NAME")
	@JsonProperty("technicsName")
	private String technicsName;

	@Column(name = "TECH_ID")
	@JsonProperty("techId")
	private String techId;

	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;

	@Column(name = "ERROR_CODE")
	@JsonProperty("errorCode")
	private String errorCode;

	@Column(name = "ERROR_NAME")
	@JsonProperty("errorName")
	private String errorName;

	@Column(name = "NG_QTY")
	@JsonProperty("ngQty")
	private BigDecimal ngQty;

	@Column(name = "BAD_COUNT")
	@JsonProperty("badCount")
	private BigDecimal badCount;

	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getMoNumber() {
		return moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getGroupName() {
		return groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getGroupCode() {
		return groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getGroupId() {
		return groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getGroupSeq() {
		return groupSeq;
	}

	public void setGroupSeq(String groupSeq) {
		this.groupSeq = groupSeq;
	}

	public String getTechnicsName() {
		return technicsName;
	}

	public void setTechnicsName(String technicsName) {
		this.technicsName = technicsName;
	}

	public String getTechId() {
		return techId;
	}

	public void setTechId(String techId) {
		this.techId = techId;
	}

	public String getDataAuth() {
		return dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getErrorCode() {
		return errorCode;
	}

	public void setErrorCode(String errorCode) {
		this.errorCode = errorCode;
	}

	public String getErrorName() {
		return errorName;
	}

	public void setErrorName(String errorName) {
		this.errorName = errorName;
	}

	public BigDecimal getNgQty() {
		return ngQty;
	}

	public void setNgQty(BigDecimal ngQty) {
		this.ngQty = ngQty;
	}

	public BigDecimal getBadCount() {
		return badCount;
	}

	public void setBadCount(BigDecimal badCount) {
		this.badCount = badCount;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

}
