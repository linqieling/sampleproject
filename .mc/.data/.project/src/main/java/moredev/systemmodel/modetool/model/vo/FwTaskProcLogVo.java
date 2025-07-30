package moredev.systemmodel.modetool.model.vo;

import java.math.BigDecimal;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.orm.annotation.Column;

public class FwTaskProcLogVo implements BaseDomain {

	@Column(name = "TFTL_ID")
	@JsonProperty("tftlId")
	private String tftlId;

	@Column(name = "TFTRL_NAME")
	@JsonProperty("tftrlName")
	private String tftrlName;

	@Column(name = "TFTRL_ST_DATE")
	@JsonProperty("tftrlStDate")
	private String tftrlStDate;

	@Column(name = "TFTRL_EN_DATE")
	@JsonProperty("tftrlEnDate")
	private String tftrlEnDate;

	@Column(name = "TFTRL_PROCE_MIL")
	@JsonProperty("tftrlProceMil")
	private BigDecimal tftrlProceMil;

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

	public String getTftrlName() {
		return tftrlName;
	}

	public void setTftrlName(String tftrlName) {
		this.tftrlName = tftrlName;
	}

	public String getTftrlStDate() {
		return tftrlStDate;
	}

	public void setTftrlStDate(String tftrlStDate) {
		this.tftrlStDate = tftrlStDate;
	}

	public String getTftrlEnDate() {
		return tftrlEnDate;
	}

	public void setTftrlEnDate(String tftrlEnDate) {
		this.tftrlEnDate = tftrlEnDate;
	}

	public BigDecimal getTftrlProceMil() {
		return tftrlProceMil;
	}

	public void setTftrlProceMil(BigDecimal tftrlProceMil) {
		this.tftrlProceMil = tftrlProceMil;
	}

}
