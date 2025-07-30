package com.more.buss.db.parameterconfig;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_参数配置模型
 * @author cmk
 * 2024-02-25
 */
@Table("T_SYS_PARAMETER_INI")
@DataVersion
public class SysParameterIni implements BaseDomain {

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
	* 允许删除
	*/
	@Column(name = "DEL_FLAG")
	@JsonProperty("delFlag")
	private String delFlag;
	/**
	* 修改日期
	*/
	@Column(name = "MODIFIED_DATE")
	@JsonProperty("modifiedDate")
	private Date modifiedDate;
	/**
	* 修改用户
	*/
	@Column(name = "MODIFIED_MAN")
	@JsonProperty("modifiedMan")
	private String modifiedMan;
	/**
	* 管控类别
	*/
	@Column(name = "PRG_NAME")
	@JsonProperty("prgName")
	private String prgName;
	/**
	* 项目编码
	*/
	@Column(name = "VR_CLASS")
	@JsonProperty("vrClass")
	private String vrClass;
	/**
	* 默认值
	*/
	@Column(name = "VR_DEF_VALUE")
	@JsonProperty("vrDefValue")
	private String vrDefValue;
	/**
	* 项目描述
	*/
	@Column(name = "VR_DESC")
	@JsonProperty("vrDesc")
	private String vrDesc;
	/**
	* 前台显示
	*/
	@Column(name = "VR_FLAG")
	@JsonProperty("vrFlag")
	private String vrFlag;
	/**
	* 关联功能
	*/
	@Column(name = "VR_FUNC")
	@JsonProperty("vrFunc")
	private String vrFunc;
	/**
	* 项目名称
	*/
	@Column(name = "VR_ITEM")
	@JsonProperty("vrItem")
	private String vrItem;
	/**
	* 备注
	*/
	@Column(name = "VR_MEMO")
	@JsonProperty("vrMemo")
	private String vrMemo;
	/**
	* 显示方式
	*/
	@Column(name = "VR_NAME")
	@JsonProperty("vrName")
	private String vrName;
	/**
	* 排序号
	*/
	@Column(name = "VR_ORDER")
	@JsonProperty("vrOrder")
	private BigDecimal vrOrder;
	/**
	* 管控层级
	*/
	@Column(name = "VR_TYPE")
	@JsonProperty("vrType")
	private String vrType;
	/**
	* 管控项值
	*/
	@Column(name = "VR_VALUE")
	@JsonProperty("vrValue")
	private String vrValue;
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

	public String getDelFlag() {
		return this.delFlag;
	}

	public void setDelFlag(String delFlag) {
		this.delFlag = delFlag;
	}

	public Date getModifiedDate() {
		return this.modifiedDate;
	}

	public void setModifiedDate(Date modifiedDate) {
		this.modifiedDate = modifiedDate;
	}

	public String getModifiedMan() {
		return this.modifiedMan;
	}

	public void setModifiedMan(String modifiedMan) {
		this.modifiedMan = modifiedMan;
	}

	public String getPrgName() {
		return this.prgName;
	}

	public void setPrgName(String prgName) {
		this.prgName = prgName;
	}

	public String getVrClass() {
		return this.vrClass;
	}

	public void setVrClass(String vrClass) {
		this.vrClass = vrClass;
	}

	public String getVrDefValue() {
		return this.vrDefValue;
	}

	public void setVrDefValue(String vrDefValue) {
		this.vrDefValue = vrDefValue;
	}

	public String getVrDesc() {
		return this.vrDesc;
	}

	public void setVrDesc(String vrDesc) {
		this.vrDesc = vrDesc;
	}

	public String getVrFlag() {
		return this.vrFlag;
	}

	public void setVrFlag(String vrFlag) {
		this.vrFlag = vrFlag;
	}

	public String getVrFunc() {
		return this.vrFunc;
	}

	public void setVrFunc(String vrFunc) {
		this.vrFunc = vrFunc;
	}

	public String getVrItem() {
		return this.vrItem;
	}

	public void setVrItem(String vrItem) {
		this.vrItem = vrItem;
	}

	public String getVrMemo() {
		return this.vrMemo;
	}

	public void setVrMemo(String vrMemo) {
		this.vrMemo = vrMemo;
	}

	public String getVrName() {
		return this.vrName;
	}

	public void setVrName(String vrName) {
		this.vrName = vrName;
	}

	public BigDecimal getVrOrder() {
		return this.vrOrder;
	}

	public void setVrOrder(BigDecimal vrOrder) {
		this.vrOrder = vrOrder;
	}

	public String getVrType() {
		return this.vrType;
	}

	public void setVrType(String vrType) {
		this.vrType = vrType;
	}

	public String getVrValue() {
		return this.vrValue;
	}

	public void setVrValue(String vrValue) {
		this.vrValue = vrValue;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}