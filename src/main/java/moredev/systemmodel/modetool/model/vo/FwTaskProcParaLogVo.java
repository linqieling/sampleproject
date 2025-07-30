package moredev.systemmodel.modetool.model.vo;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.orm.annotation.Column;

public class FwTaskProcParaLogVo implements BaseDomain {

	@Column(name = "TFTL_ID")
	@JsonProperty("tftlId")
	private String tftlId;

	@Column(name = "TFTRL_NAME")
	@JsonProperty("tftrlName")
	private String tftrlName;

	@Column(name = "TFTPL_NAME")
	@JsonProperty("tftplName")
	private String tftplName;

	@Column(name = "TFTPL_VALUE")
	@JsonProperty("tftplValue")
	private String tftplValue;

	@Column(name = "TFTPL_TYPE")
	@JsonProperty("tftplType")
	private String tftplType;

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

	public String getTftplName() {
		return tftplName;
	}

	public void setTftplName(String tftplName) {
		this.tftplName = tftplName;
	}

	public String getTftplValue() {
		return tftplValue;
	}

	public void setTftplValue(String tftplValue) {
		this.tftplValue = tftplValue;
	}

	public String getTftplType() {
		return tftplType;
	}

	public void setTftplType(String tftplType) {
		this.tftplType = tftplType;
	}

}
