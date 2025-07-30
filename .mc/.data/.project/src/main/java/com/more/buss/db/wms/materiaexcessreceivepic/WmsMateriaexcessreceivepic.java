package com.more.buss.db.wms.materiaexcessreceivepic;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：物料超收发表模型
 * @author chs
 * 2024-02-25
 */
@Table("T_WMS_MATERIAEXCESSRECEIVEPIC")
@DataVersion
public class WmsMateriaexcessreceivepic implements BaseDomain {

	/**
	* 主键
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	* 部门
	*/
	@Column(name = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 创建人
	*/
	@Column(name = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 创建时间
	*/
	@Column(name = "CREATE_TIME", setTimeWhenInsert = true)
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 修改人
	*/
	@Column(name = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* 修改时间
	*/
	@Column(name = "EDIT_TIME", setTimeWhenUpdate = true)
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* 组织机构
	*/
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 物料ABC类
	*/
	@Column(name = "ABC_TYPE")
	@JsonProperty("abcType")
	private String abcType;
	/**
	* 物料超收发类型
	*/
	@Column(name = "EXCESS_RECEIVE_PIC_TYPE")
	@JsonProperty("excessReceivePicType")
	private String excessReceivePicType;
	/**
	* 超收比率
	*/
	@Column(name = "EXCESS_RECEIVE_RATE")
	@JsonProperty("excessReceiveRate")
	private BigDecimal excessReceiveRate;
	/**
	* 超发比率
	*/
	@Column(name = "EXCESS_PIC_RATE")
	@JsonProperty("excessPicRate")
	private BigDecimal excessPicRate;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;

	@Override
	public String getId() {
		return this.id;
	}

	@Override
	public void setId(String id) {
		this.id = id;
	}

	@Override
	public String getDeptId() {
		return this.deptId;
	}

	@Override
	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	@Override
	public String getCreateUser() {
		return this.createUser;
	}

	@Override
	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	@Override
	public Date getCreateTime() {
		return this.createTime;
	}

	@Override
	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	@Override
	public String getEditUser() {
		return this.editUser;
	}

	@Override
	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	@Override
	public Date getEditTime() {
		return this.editTime;
	}

	@Override
	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	@Override
	public String getDataAuth() {
		return this.dataAuth;
	}

	@Override
	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getAbcType() {
		return this.abcType;
	}

	public void setAbcType(String abcType) {
		this.abcType = abcType;
	}

	public String getExcessReceivePicType() {
		return this.excessReceivePicType;
	}

	public void setExcessReceivePicType(String excessReceivePicType) {
		this.excessReceivePicType = excessReceivePicType;
	}

	public BigDecimal getExcessReceiveRate() {
		return this.excessReceiveRate;
	}

	public void setExcessReceiveRate(BigDecimal excessReceiveRate) {
		this.excessReceiveRate = excessReceiveRate;
	}

	public BigDecimal getExcessPicRate() {
		return this.excessPicRate;
	}

	public void setExcessPicRate(BigDecimal excessPicRate) {
		this.excessPicRate = excessPicRate;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}