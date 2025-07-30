package moredev.datacenter.kbcode.workshopcode.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：车间看板_车间基础信息模型
 * @author lgh
 * 2024-05-30
 */
@Table("T_KB_WORK_SHOP_BASIC_INFO")
@DataVersion
public class KbWorkShopBasicInfo implements BaseDomain {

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
	* 员工的图片
	*/
	@Column(name = "PEOPLE_IMG")
	@JsonProperty("peopleImg")
	private String peopleImg;
	/**
	* 员工的名称
	*/
	@Column(name = "PEOPLE_NAME")
	@JsonProperty("peopleName")
	private String peopleName;
	/**
	* 负责人
	*/
	@Column(name = "CHARGE_PEOPLE")
	@JsonProperty("chargePeople")
	private String chargePeople;
	/**
	* ppm值
	*/
	@Column(name = "PPM_VALUE")
	@JsonProperty("ppmValue")
	private BigDecimal ppmValue;
	/**
	* 班次
	*/
	@Column(name = "CLASS_TYPE")
	@JsonProperty("classType")
	private String classType;
	/**
	* 车间ID
	*/
	@Column(name = "WORK_SHOP_ID")
	@JsonProperty("workShopId")
	private String workShopId;
	/**
	* 与昨天比较的ppm状态
	*/
	@Column(name = "PPM_STATUS")
	@JsonProperty("ppmStatus")
	private String ppmStatus;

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

	public String getPeopleImg() {
		return this.peopleImg;
	}

	public void setPeopleImg(String peopleImg) {
		this.peopleImg = peopleImg;
	}

	public String getPeopleName() {
		return this.peopleName;
	}

	public void setPeopleName(String peopleName) {
		this.peopleName = peopleName;
	}

	public String getChargePeople() {
		return this.chargePeople;
	}

	public void setChargePeople(String chargePeople) {
		this.chargePeople = chargePeople;
	}

	public BigDecimal getPpmValue() {
		return this.ppmValue;
	}

	public void setPpmValue(BigDecimal ppmValue) {
		this.ppmValue = ppmValue;
	}

	public String getClassType() {
		return this.classType;
	}

	public void setClassType(String classType) {
		this.classType = classType;
	}

	public String getWorkShopId() {
		return this.workShopId;
	}

	public void setWorkShopId(String workShopId) {
		this.workShopId = workShopId;
	}

	public String getPpmStatus() {
		return this.ppmStatus;
	}

	public void setPpmStatus(String ppmStatus) {
		this.ppmStatus = ppmStatus;
	}


}