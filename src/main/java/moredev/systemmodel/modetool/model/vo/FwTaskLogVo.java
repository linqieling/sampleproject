package moredev.systemmodel.modetool.model.vo;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.orm.annotation.Column;

public class FwTaskLogVo implements BaseDomain {

	@Column(name = "TFTL_ID")
	@JsonProperty("tftlId")
	private String tftlId;

	@Column(name = "TFP_MAC")
	@JsonProperty("tfpMac")
	private String tfpMac;

	@Column(name = "TFTL_NAME")
	@JsonProperty("tftlName")
	private String tftlName;

	@Column(name = "TFTL_IN_DATE")
	@JsonProperty("tftlInDate")
	private String tftlInDate;

	@Column(name = "TFTL_PROCE_DATE")
	@JsonProperty("tftlProceDate")
	private String tftlProceDate;

	@Column(name = "TFTL_PROCE_EN_DATE")
	@JsonProperty("tftlProceEnDate")
	private String tftlProceEnDate;

	@Column(name = "TFTL_OUT_DATE")
	@JsonProperty("tftlOutDate")
	private String tftlOutDate;

	@Column(name = "TFTL_OUT_EN_DATE")
	@JsonProperty("tftlOutEnDate")
	private String tftlOutEnDate;

	@Column(name = "TFTL_WAIT")
	@JsonProperty("tftlWait")
	private BigDecimal tftlWait;

	@Column(name = "TFTL_PROCE")
	@JsonProperty("tftlProce")
	private BigDecimal tftlProce;

	@Column(name = "TFTL_RES_WAIT")
	@JsonProperty("tftlResWait")
	private BigDecimal tftlResWait;

	@Column(name = "TFTL_RES")
	@JsonProperty("tftlRes")
	private BigDecimal tftlRes;

	@Column(name = "TFTL_DMP_ID")
	@JsonProperty("tftlDmpId")
	private String tftlDmpId;

	@Override
	public String getId() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setId(String id) {
		// TODO Auto-generated method stub

	}

	@Override
	public String getDataAuth() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setDataAuth(String dataAuth) {
		// TODO Auto-generated method stub

	}

	@Override
	public String getCreateUser() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setCreateUser(String createUser) {
		// TODO Auto-generated method stub

	}

	@Override
	public Date getCreateTime() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setCreateTime(Date createTime) {
		// TODO Auto-generated method stub

	}

	@Override
	public String getEditUser() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setEditUser(String editUser) {
		// TODO Auto-generated method stub

	}

	@Override
	public Date getEditTime() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setEditTime(Date editTime) {
		// TODO Auto-generated method stub

	}

	@Override
	public String getDeptId() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void setDeptId(String deptId) {
		// TODO Auto-generated method stub

	}

	public String getTftlId() {
		return tftlId;
	}

	public void setTftlId(String tftlId) {
		this.tftlId = tftlId;
	}

	public String getTfpMac() {
		return tfpMac;
	}

	public void setTfpMac(String tfpMac) {
		this.tfpMac = tfpMac;
	}

	public String getTftlName() {
		return tftlName;
	}

	public void setTftlName(String tftlName) {
		this.tftlName = tftlName;
	}

	public String getTftlInDate() {
		return tftlInDate;
	}

	public void setTftlInDate(String tftlInDate) {
		this.tftlInDate = tftlInDate;
	}

	public String getTftlProceDate() {
		return tftlProceDate;
	}

	public void setTftlProceDate(String tftlProceDate) {
		this.tftlProceDate = tftlProceDate;
	}

	public String getTftlProceEnDate() {
		return tftlProceEnDate;
	}

	public void setTftlProceEnDate(String tftlProceEnDate) {
		this.tftlProceEnDate = tftlProceEnDate;
	}

	public String getTftlOutDate() {
		return tftlOutDate;
	}

	public void setTftlOutDate(String tftlOutDate) {
		this.tftlOutDate = tftlOutDate;
	}

	public String getTftlOutEnDate() {
		return tftlOutEnDate;
	}

	public void setTftlOutEnDate(String tftlOutEnDate) {
		this.tftlOutEnDate = tftlOutEnDate;
	}

	public BigDecimal getTftlWait() {
		return tftlWait;
	}

	public void setTftlWait(BigDecimal tftlWait) {
		this.tftlWait = tftlWait;
	}

	public BigDecimal getTftlProce() {
		return tftlProce;
	}

	public void setTftlProce(BigDecimal tftlProce) {
		this.tftlProce = tftlProce;
	}

	public BigDecimal getTftlResWait() {
		return tftlResWait;
	}

	public void setTftlResWait(BigDecimal tftlResWait) {
		this.tftlResWait = tftlResWait;
	}

	public BigDecimal getTftlRes() {
		return tftlRes;
	}

	public void setTftlRes(BigDecimal tftlRes) {
		this.tftlRes = tftlRes;
	}

	public String getTftlDmpId() {
		return tftlDmpId;
	}

	public void setTftlDmpId(String tftlDmpId) {
		this.tftlDmpId = tftlDmpId;
	}

}
