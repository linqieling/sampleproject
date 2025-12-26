package moredev.mesinfo.productionplan.productiontasks.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：工单配阻信息表模型
 * @author lj
 * 2025-05-19
 */
@Table("T_PM_PROJECT_RESISTOR_INFO")
@DataVersion
public class PmProjectResistorInfo implements BaseDomain {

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
	* 配阻信息表主键
	*/
	@Column(name = "RESISTOR_CONFIG_INFO_ID")
	@JsonProperty("resistorConfigInfoId")
	private String resistorConfigInfoId;
	/**
	* BIN值
	*/
	@Column(name = "BIN")
	@JsonProperty("bin")
	private String bin;
	/**
	* LED物料ID
	*/
	@Column(name = "LED_ITEM_CODE_ID")
	@JsonProperty("ledItemCodeId")
	private String ledItemCodeId;
	/**
	* 电阻物料ID
	*/
	@Column(name = "RESISTANCE_ITEM_CODE_ID")
	@JsonProperty("resistanceItemCodeId")
	private String resistanceItemCodeId;
	/**
	* 工单ID
	*/
	@Column(name = "PROJECT_ID")
	@JsonProperty("projectId")
	private String projectId;
	/**
	* 位号
	*/
	@Column(name = "POSITION_NUM")
	@JsonProperty("positionNum")
	private String positionNum;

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

	public String getResistorConfigInfoId() {
		return this.resistorConfigInfoId;
	}

	public void setResistorConfigInfoId(String resistorConfigInfoId) {
		this.resistorConfigInfoId = resistorConfigInfoId;
	}

	public String getBin() {
		return this.bin;
	}

	public void setBin(String bin) {
		this.bin = bin;
	}

	public String getLedItemCodeId() {
		return this.ledItemCodeId;
	}

	public void setLedItemCodeId(String ledItemCodeId) {
		this.ledItemCodeId = ledItemCodeId;
	}

	public String getResistanceItemCodeId() {
		return this.resistanceItemCodeId;
	}

	public void setResistanceItemCodeId(String resistanceItemCodeId) {
		this.resistanceItemCodeId = resistanceItemCodeId;
	}

	public String getProjectId() {
		return this.projectId;
	}

	public void setProjectId(String projectId) {
		this.projectId = projectId;
	}

	public String getPositionNum() {
		return this.positionNum;
	}

	public void setPositionNum(String positionNum) {
		this.positionNum = positionNum;
	}


}