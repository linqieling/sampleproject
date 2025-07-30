package moredev.productionctrl.technologymanagement.processflow.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：工艺流程工序表模型
 * @author wx
 * 2024-02-25
 */
@Table("T_CO_TECHNICS_ROUTE_GROUP")
@DataVersion
public class CoTechnicsRouteGroup implements BaseDomain {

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
	* 工序编码
	*/
	@Column(name = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 工序ID
	*/
	@Column(name = "GROUP_ID")
	@JsonProperty("groupId")
	private String groupId;
	/**
	* 工序名称
	*/
	@Column(name = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;
	/**
	* 工序真实顺序
	*/
	@Column(name = "GROUP_REAL_SEQ")
	@JsonProperty("groupRealSeq")
	private BigDecimal groupRealSeq;
	/**
	* 工序顺序
	*/
	@Column(name = "GROUP_SEQ")
	@JsonProperty("groupSeq")
	private BigDecimal groupSeq;
	/**
	* 工序类型（数据字典  CRC_GROUP_TYPE）
	*/
	@Column(name = "GROUP_TYPE")
	@JsonProperty("groupType")
	private String groupType;
	/**
	* 是否开启自定义参数
	*/
	@Column(name = "CUST_ATTR_FLAG")
	@JsonProperty("custAttrFlag")
	private String custAttrFlag;
	/**
	* 结束工序YN
	*/
	@Column(name = "END_FLAG")
	@JsonProperty("endFlag")
	private String endFlag;
	/**
	* 开始工序YN
	*/
	@Column(name = "START_FLAG")
	@JsonProperty("startFlag")
	private String startFlag;
	/**
	* 工艺ID
	*/
	@Column(name = "TECH_ID")
	@JsonProperty("techId")
	private String techId;
	/**
	* 多分支工序
	*/
	@Column(name = "MULTI_BRANCH")
	@JsonProperty("multiBranch")
	private String multiBranch;
	/**
	* 包装层级
	*/
	@Column(name = "PACK_LEVEL")
	@JsonProperty("packLevel")
	private String packLevel;
	/**
	* 强管控工序YN
	*/
	@Column(name = "CONTROL_FLAG", defaultValue = "N")
	@JsonProperty("controlFlag")
	private String controlFlag;
	/**
	* 开启首检YN
	*/
	@Column(name = "FAI_FLAG", defaultValue = "Y")
	@JsonProperty("faiFlag")
	private String faiFlag;
	/**
	* 开启自检YN
	*/
	@Column(name = "SELF_FLAG", defaultValue = "Y")
	@JsonProperty("selfFlag")
	private String selfFlag;
	/**
	* 开启专检YN
	*/
	@Column(name = "SPECIAL_FLAG", defaultValue = "Y")
	@JsonProperty("specialFlag")
	private String specialFlag;
	/**
	* 是否父节点
	*/
	@Column(name = "IS_PARENT", defaultValue = "N")
	@JsonProperty("isParent")
	private String isParent;
	/**
	* 父工序ID
	*/
	@Column(name = "PARENT_GROUP_ID")
	@JsonProperty("parentGroupId")
	private String parentGroupId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 分支工序
	*/
	@Column(name = "BRANCH_PROCESS")
	@JsonProperty("branchProcess")
	private String branchProcess;
	/**
	* 汇合工序
	*/
	@Column(name = "COMBINE_PROCESS")
	@JsonProperty("combineProcess")
	private String combineProcess;
	/**
	* 是否存在半成品
	*/
	@Column(name = "HAS_BRANCH_CO_ITEM")
	@JsonProperty("hasBranchCoItem")
	private String hasBranchCoItem;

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

	public String getGroupCode() {
		return this.groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getGroupId() {
		return this.groupId;
	}

	public void setGroupId(String groupId) {
		this.groupId = groupId;
	}

	public String getGroupName() {
		return this.groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public BigDecimal getGroupRealSeq() {
		return this.groupRealSeq;
	}

	public void setGroupRealSeq(BigDecimal groupRealSeq) {
		this.groupRealSeq = groupRealSeq;
	}

	public BigDecimal getGroupSeq() {
		return this.groupSeq;
	}

	public void setGroupSeq(BigDecimal groupSeq) {
		this.groupSeq = groupSeq;
	}

	public String getGroupType() {
		return this.groupType;
	}

	public void setGroupType(String groupType) {
		this.groupType = groupType;
	}

	public String getCustAttrFlag() {
		return this.custAttrFlag;
	}

	public void setCustAttrFlag(String custAttrFlag) {
		this.custAttrFlag = custAttrFlag;
	}

	public String getEndFlag() {
		return this.endFlag;
	}

	public void setEndFlag(String endFlag) {
		this.endFlag = endFlag;
	}

	public String getStartFlag() {
		return this.startFlag;
	}

	public void setStartFlag(String startFlag) {
		this.startFlag = startFlag;
	}

	public String getTechId() {
		return this.techId;
	}

	public void setTechId(String techId) {
		this.techId = techId;
	}

	public String getMultiBranch() {
		return this.multiBranch;
	}

	public void setMultiBranch(String multiBranch) {
		this.multiBranch = multiBranch;
	}

	public String getPackLevel() {
		return this.packLevel;
	}

	public void setPackLevel(String packLevel) {
		this.packLevel = packLevel;
	}

	public String getControlFlag() {
		return this.controlFlag;
	}

	public void setControlFlag(String controlFlag) {
		this.controlFlag = controlFlag;
	}

	public String getFaiFlag() {
		return this.faiFlag;
	}

	public void setFaiFlag(String faiFlag) {
		this.faiFlag = faiFlag;
	}

	public String getSelfFlag() {
		return this.selfFlag;
	}

	public void setSelfFlag(String selfFlag) {
		this.selfFlag = selfFlag;
	}

	public String getSpecialFlag() {
		return this.specialFlag;
	}

	public void setSpecialFlag(String specialFlag) {
		this.specialFlag = specialFlag;
	}

	public String getIsParent() {
		return this.isParent;
	}

	public void setIsParent(String isParent) {
		this.isParent = isParent;
	}

	public String getParentGroupId() {
		return this.parentGroupId;
	}

	public void setParentGroupId(String parentGroupId) {
		this.parentGroupId = parentGroupId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getBranchProcess() {
		return this.branchProcess;
	}

	public void setBranchProcess(String branchProcess) {
		this.branchProcess = branchProcess;
	}

	public String getCombineProcess() {
		return this.combineProcess;
	}

	public void setCombineProcess(String combineProcess) {
		this.combineProcess = combineProcess;
	}

	public String getHasBranchCoItem() {
		return this.hasBranchCoItem;
	}

	public void setHasBranchCoItem(String hasBranchCoItem) {
		this.hasBranchCoItem = hasBranchCoItem;
	}


}