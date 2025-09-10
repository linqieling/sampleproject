package moredev.configinfo.processconfiguration.operationinformation.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_工序基础信息表模型
 * @author lql
 * 2025-08-22
 */
@Table("T_CO_GROUP")
@DataVersion
public class CoGroup implements BaseDomain {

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
	* 预警提醒方式
	*/
	@Column(name = "ALARM_TYPE")
	@JsonProperty("alarmType")
	private String alarmType;
	/**
	* 同种不良连续
	*/
	@Column(name = "BAD_COUNT")
	@JsonProperty("badCount")
	private BigDecimal badCount;
	/**
	* 达到不良次数
	*/
	@Column(name = "CONTROL_TYPE")
	@JsonProperty("controlType")
	private String controlType;
	/**
	* 工序编码
	*/
	@Column(name = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 工序描述
	*/
	@Column(name = "GROUP_DESC")
	@JsonProperty("groupDesc")
	private String groupDesc;
	/**
	* 工序名称
	*/
	@Column(name = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;
	/**
	* 工序类别数据
	*/
	@Column(name = "GROUP_TYPE")
	@JsonProperty("groupType")
	private String groupType;
	/**
	* 图片名称
	*/
	@Column(name = "PHOTO_NAME")
	@JsonProperty("photoName")
	private String photoName;
	/**
	* 图片路径
	*/
	@Column(name = "PHOTO_PATH")
	@JsonProperty("photoPath")
	private String photoPath;
	/**
	* 生产阶别数据字典PRODUCT_STEP
	*/
	@Column(name = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	* 允许测试次数
	*/
	@Column(name = "TEST_COUNT")
	@JsonProperty("testCount")
	private BigDecimal testCount;
	/**
	* 上传图片
	*/
	@Column(name = "UPLOADIMG")
	@JsonProperty("uploadimg")
	private String uploadimg;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 是否管控模具
	*/
	@Column(name = "ISMOLD")
	@JsonProperty("ismold")
	private String ismold;
	/**
	* 技能上岗时间
	*/
	@Column(name = "STARTING_TIME")
	@JsonProperty("startingTime")
	private Date startingTime;
	/**
	* 技能到期时间
	*/
	@Column(name = "EXPIRATION_TIME")
	@JsonProperty("expirationTime")
	private Date expirationTime;
	/**
	* 是否打印标签
	*/
	@Column(name = "ISPRINT", defaultValue = "N")
	@JsonProperty("isprint")
	private String isprint;
	/**
	* 是否需要拆标签
	*/
	@Column(name = "IS_DISMANTLE", defaultValue = "N")
	@JsonProperty("isDismantle")
	private String isDismantle;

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

	public String getAlarmType() {
		return this.alarmType;
	}

	public void setAlarmType(String alarmType) {
		this.alarmType = alarmType;
	}

	public BigDecimal getBadCount() {
		return this.badCount;
	}

	public void setBadCount(BigDecimal badCount) {
		this.badCount = badCount;
	}

	public String getControlType() {
		return this.controlType;
	}

	public void setControlType(String controlType) {
		this.controlType = controlType;
	}

	public String getGroupCode() {
		return this.groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getGroupDesc() {
		return this.groupDesc;
	}

	public void setGroupDesc(String groupDesc) {
		this.groupDesc = groupDesc;
	}

	public String getGroupName() {
		return this.groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public String getGroupType() {
		return this.groupType;
	}

	public void setGroupType(String groupType) {
		this.groupType = groupType;
	}

	public String getPhotoName() {
		return this.photoName;
	}

	public void setPhotoName(String photoName) {
		this.photoName = photoName;
	}

	public String getPhotoPath() {
		return this.photoPath;
	}

	public void setPhotoPath(String photoPath) {
		this.photoPath = photoPath;
	}

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public BigDecimal getTestCount() {
		return this.testCount;
	}

	public void setTestCount(BigDecimal testCount) {
		this.testCount = testCount;
	}

	public String getUploadimg() {
		return this.uploadimg;
	}

	public void setUploadimg(String uploadimg) {
		this.uploadimg = uploadimg;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getIsmold() {
		return this.ismold;
	}

	public void setIsmold(String ismold) {
		this.ismold = ismold;
	}

	public Date getStartingTime() {
		return this.startingTime;
	}

	public void setStartingTime(Date startingTime) {
		this.startingTime = startingTime;
	}

	public Date getExpirationTime() {
		return this.expirationTime;
	}

	public void setExpirationTime(Date expirationTime) {
		this.expirationTime = expirationTime;
	}

	public String getIsprint() {
		return this.isprint;
	}

	public void setIsprint(String isprint) {
		this.isprint = isprint;
	}

	public String getIsDismantle() {
		return this.isDismantle;
	}

	public void setIsDismantle(String isDismantle) {
		this.isDismantle = isDismantle;
	}


}