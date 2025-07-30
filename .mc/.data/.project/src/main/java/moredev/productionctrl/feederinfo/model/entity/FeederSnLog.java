package moredev.productionctrl.feederinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：SN操作记录模型
 * @author lcz
 * 2024-02-25
 */
@Table("T_FEEDER_SN_LOG")
@DataVersion
public class FeederSnLog implements BaseDomain {

	/**
	* ID
	*/
	@Column(name = "ID", pk = true)
	@JsonProperty("id")
	private String id;
	/**
	* DEPT_ID
	*/
	@Column(name = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* CREATE_USER
	*/
	@Column(name = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* CREATE_TIME
	*/
	@Column(name = "CREATE_TIME", setTimeWhenInsert = true)
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* EDIT_USER
	*/
	@Column(name = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* EDIT_TIME
	*/
	@Column(name = "EDIT_TIME", setTimeWhenUpdate = true)
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* DATA_AUTH
	*/
	@Column(name = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* FEEDER_SN
	*/
	@Column(name = "FEEDER_SN")
	@JsonProperty("feederSn")
	private String feederSn;
	/**
	* FEEDER类型
	*/
	@Column(name = "FEEDER_TYPE")
	@JsonProperty("feederType")
	private String feederType;
	/**
	* FEEDER规格
	*/
	@Column(name = "FEEDER_SPEC")
	@JsonProperty("feederSpec")
	private String feederSpec;
	/**
	* 作业代码
	*/
	@Column(name = "OPERATE_CODE")
	@JsonProperty("operateCode")
	private String operateCode;
	/**
	* 作业类型
	*/
	@Column(name = "OPERATE_TYPE")
	@JsonProperty("operateType")
	private String operateType;
	/**
	* 状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 作业员名字
	*/
	@Column(name = "EMP_NAME")
	@JsonProperty("empName")
	private String empName;
	/**
	* 作业方式
	*/
	@Column(name = "OPERATE_WAY")
	@JsonProperty("operateWay")
	private String operateWay;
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

	public String getFeederSn() {
		return this.feederSn;
	}

	public void setFeederSn(String feederSn) {
		this.feederSn = feederSn;
	}

	public String getFeederType() {
		return this.feederType;
	}

	public void setFeederType(String feederType) {
		this.feederType = feederType;
	}

	public String getFeederSpec() {
		return this.feederSpec;
	}

	public void setFeederSpec(String feederSpec) {
		this.feederSpec = feederSpec;
	}

	public String getOperateCode() {
		return this.operateCode;
	}

	public void setOperateCode(String operateCode) {
		this.operateCode = operateCode;
	}

	public String getOperateType() {
		return this.operateType;
	}

	public void setOperateType(String operateType) {
		this.operateType = operateType;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getEmpName() {
		return this.empName;
	}

	public void setEmpName(String empName) {
		this.empName = empName;
	}

	public String getOperateWay() {
		return this.operateWay;
	}

	public void setOperateWay(String operateWay) {
		this.operateWay = operateWay;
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