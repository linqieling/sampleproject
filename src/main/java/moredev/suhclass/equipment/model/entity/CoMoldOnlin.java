package moredev.suhclass.equipment.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：模具在线表模型
 * @author ljl
 * 2025-07-29
 */
@Table("T_CO_MOLD_ONLIN")
@DataVersion
public class CoMoldOnlin implements BaseDomain {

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
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 模具编号
	*/
	@Column(name = "MOLD_NO")
	@JsonProperty("moldNo")
	private String moldNo;
	/**
	* 上线人
	*/
	@Column(name = "ONLIN_EMP")
	@JsonProperty("onlinEmp")
	private String onlinEmp;
	/**
	* 上线时间
	*/
	@Column(name = "ONLIN_TIME")
	@JsonProperty("onlinTime")
	private Date onlinTime;
	/**
	* 制令单号
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 工作中心id
	*/
	@Column(name = "WORKSTION_ID")
	@JsonProperty("workstionId")
	private String workstionId;
	/**
	* 工序
	*/
	@Column(name = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;
	/**
	* 工序编码
	*/
	@Column(name = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 状态：0使用，1下线，2结束
	*/
	@Column(name = "IS_ONLINE", defaultValue = "0")
	@JsonProperty("isOnline")
	private String isOnline;
	/**
	* 下线时间
	*/
	@Column(name = "OFFLINE_TIME")
	@JsonProperty("offlineTime")
	private Date offlineTime;
	/**
	* 结束时间
	*/
	@Column(name = "END_TIME")
	@JsonProperty("endTime")
	private Date endTime;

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

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getMoldNo() {
		return this.moldNo;
	}

	public void setMoldNo(String moldNo) {
		this.moldNo = moldNo;
	}

	public String getOnlinEmp() {
		return this.onlinEmp;
	}

	public void setOnlinEmp(String onlinEmp) {
		this.onlinEmp = onlinEmp;
	}

	public Date getOnlinTime() {
		return this.onlinTime;
	}

	public void setOnlinTime(Date onlinTime) {
		this.onlinTime = onlinTime;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getWorkstionId() {
		return this.workstionId;
	}

	public void setWorkstionId(String workstionId) {
		this.workstionId = workstionId;
	}

	public String getGroupName() {
		return this.groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getGroupCode() {
		return this.groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getIsOnline() {
		return this.isOnline;
	}

	public void setIsOnline(String isOnline) {
		this.isOnline = isOnline;
	}

	public Date getOfflineTime() {
		return this.offlineTime;
	}

	public void setOfflineTime(Date offlineTime) {
		this.offlineTime = offlineTime;
	}

	public Date getEndTime() {
		return this.endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
	}


}