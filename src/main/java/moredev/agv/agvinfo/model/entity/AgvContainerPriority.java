package moredev.agv.agvinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：容器优先级信息表模型
 * @author hqj
 * 2024-02-25
 */
@Table("T_AGV_CONTAINER_PRIORITY")
@DataVersion
public class AgvContainerPriority implements BaseDomain {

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
	* 容器料号ID
	*/
	@Column(name = "CONTAINER_CODE_ID")
	@JsonProperty("containerCodeId")
	private String containerCodeId;
	/**
	* 容量
	*/
	@Column(name = "VOLUME")
	@JsonProperty("volume")
	private BigDecimal volume;
	/**
	* 1级优先级库位类型
	*/
	@Column(name = "FIRST_STORAGE_TYPE")
	@JsonProperty("firstStorageType")
	private String firstStorageType;
	/**
	* 2级优先级库位类型
	*/
	@Column(name = "SECOND_STORAGE_TYPE")
	@JsonProperty("secondStorageType")
	private String secondStorageType;
	/**
	* 3级优先级库位类型
	*/
	@Column(name = "THREE_STORAGE_TYPE")
	@JsonProperty("threeStorageType")
	private String threeStorageType;
	/**
	* 4级优先级库位类型
	*/
	@Column(name = "FOUR_STORAGE_TYPE")
	@JsonProperty("fourStorageType")
	private String fourStorageType;
	/**
	* 5级优先级库位类型
	*/
	@Column(name = "FIVE_STORAGE_TYPE")
	@JsonProperty("fiveStorageType")
	private String fiveStorageType;
	/**
	* 6级优先级库位类型
	*/
	@Column(name = "SIX_STORAGE_TYPE")
	@JsonProperty("sixStorageType")
	private String sixStorageType;
	/**
	* 7级优先级库位类型
	*/
	@Column(name = "SEVEN_STORAGE_TYPE")
	@JsonProperty("sevenStorageType")
	private String sevenStorageType;
	/**
	* 8级优先级库位类型
	*/
	@Column(name = "EIGHT_STORAGE_TYPE")
	@JsonProperty("eightStorageType")
	private String eightStorageType;
	/**
	* 9级优先级库位类型
	*/
	@Column(name = "NINE_STORAGE_TYPE")
	@JsonProperty("nineStorageType")
	private String nineStorageType;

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

	public String getContainerCodeId() {
		return this.containerCodeId;
	}

	public void setContainerCodeId(String containerCodeId) {
		this.containerCodeId = containerCodeId;
	}

	public BigDecimal getVolume() {
		return this.volume;
	}

	public void setVolume(BigDecimal volume) {
		this.volume = volume;
	}

	public String getFirstStorageType() {
		return this.firstStorageType;
	}

	public void setFirstStorageType(String firstStorageType) {
		this.firstStorageType = firstStorageType;
	}

	public String getSecondStorageType() {
		return this.secondStorageType;
	}

	public void setSecondStorageType(String secondStorageType) {
		this.secondStorageType = secondStorageType;
	}

	public String getThreeStorageType() {
		return this.threeStorageType;
	}

	public void setThreeStorageType(String threeStorageType) {
		this.threeStorageType = threeStorageType;
	}

	public String getFourStorageType() {
		return this.fourStorageType;
	}

	public void setFourStorageType(String fourStorageType) {
		this.fourStorageType = fourStorageType;
	}

	public String getFiveStorageType() {
		return this.fiveStorageType;
	}

	public void setFiveStorageType(String fiveStorageType) {
		this.fiveStorageType = fiveStorageType;
	}

	public String getSixStorageType() {
		return this.sixStorageType;
	}

	public void setSixStorageType(String sixStorageType) {
		this.sixStorageType = sixStorageType;
	}

	public String getSevenStorageType() {
		return this.sevenStorageType;
	}

	public void setSevenStorageType(String sevenStorageType) {
		this.sevenStorageType = sevenStorageType;
	}

	public String getEightStorageType() {
		return this.eightStorageType;
	}

	public void setEightStorageType(String eightStorageType) {
		this.eightStorageType = eightStorageType;
	}

	public String getNineStorageType() {
		return this.nineStorageType;
	}

	public void setNineStorageType(String nineStorageType) {
		this.nineStorageType = nineStorageType;
	}


}