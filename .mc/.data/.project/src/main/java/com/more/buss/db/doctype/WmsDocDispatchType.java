package com.more.buss.db.doctype;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：单据收发类型模型
 * @author gjx
 * 2024-02-25
 */
@Table("T_WMS_DOC_DISPATCH_TYPE")
@DataVersion
public class WmsDocDispatchType implements BaseDomain {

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
	* 收发类型名称
	*/
	@Column(name = "DISPATCH_NAME")
	@JsonProperty("dispatchName")
	private String dispatchName;
	/**
	* 收发类型前缀
	*/
	@Column(name = "DISPATCH_PREFIX")
	@JsonProperty("dispatchPrefix")
	private String dispatchPrefix;
	/**
	* 收发类型SN
	*/
	@Column(name = "DISPATCH_SN")
	@JsonProperty("dispatchSn")
	private String dispatchSn;
	/**
	* 单据类型SN
	*/
	@Column(name = "DOC_TYPE_SN")
	@JsonProperty("docTypeSn")
	private String docTypeSn;
	/**
	* 交接方式 数据字典HANDOVER_WAYS
	*/
	@Column(name = "HANDOVER_WAYS")
	@JsonProperty("handoverWays")
	private String handoverWays;
	/**
	* 是否禁止删除
	*/
	@Column(name = "IS_FORBID_DEL")
	@JsonProperty("isForbidDel")
	private String isForbidDel;
	/**
	* 是否交接 YN
	*/
	@Column(name = "IS_HANDOVER")
	@JsonProperty("isHandover")
	private String isHandover;
	/**
	* 是否送检 YN
	*/
	@Column(name = "IS_INSPECTION")
	@JsonProperty("isInspection")
	private String isInspection;
	/**
	* 是否MES发发起单据
	*/
	@Column(name = "IS_MES_DOC", defaultValue = "Y")
	@JsonProperty("isMesDoc")
	private String isMesDoc;
	/**
	* 是否同步ERP YN
	*/
	@Column(name = "IS_UPLOAD_ERP")
	@JsonProperty("isUploadErp")
	private String isUploadErp;
	/**
	* 检测类型 数据字典SAMPLE_TYPE
	*/
	@Column(name = "SAMPLE_TYPE")
	@JsonProperty("sampleType")
	private String sampleType;
	/**
	* 检测阶别 数据字典TEST_STEP
	*/
	@Column(name = "TEST_STEP")
	@JsonProperty("testStep")
	private String testStep;
	/**
	* 单据号生成规则
	*/
	@Column(name = "DOC_SN_RULE")
	@JsonProperty("docSnRule")
	private String docSnRule;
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

	public String getDispatchName() {
		return this.dispatchName;
	}

	public void setDispatchName(String dispatchName) {
		this.dispatchName = dispatchName;
	}

	public String getDispatchPrefix() {
		return this.dispatchPrefix;
	}

	public void setDispatchPrefix(String dispatchPrefix) {
		this.dispatchPrefix = dispatchPrefix;
	}

	public String getDispatchSn() {
		return this.dispatchSn;
	}

	public void setDispatchSn(String dispatchSn) {
		this.dispatchSn = dispatchSn;
	}

	public String getDocTypeSn() {
		return this.docTypeSn;
	}

	public void setDocTypeSn(String docTypeSn) {
		this.docTypeSn = docTypeSn;
	}

	public String getHandoverWays() {
		return this.handoverWays;
	}

	public void setHandoverWays(String handoverWays) {
		this.handoverWays = handoverWays;
	}

	public String getIsForbidDel() {
		return this.isForbidDel;
	}

	public void setIsForbidDel(String isForbidDel) {
		this.isForbidDel = isForbidDel;
	}

	public String getIsHandover() {
		return this.isHandover;
	}

	public void setIsHandover(String isHandover) {
		this.isHandover = isHandover;
	}

	public String getIsInspection() {
		return this.isInspection;
	}

	public void setIsInspection(String isInspection) {
		this.isInspection = isInspection;
	}

	public String getIsMesDoc() {
		return this.isMesDoc;
	}

	public void setIsMesDoc(String isMesDoc) {
		this.isMesDoc = isMesDoc;
	}

	public String getIsUploadErp() {
		return this.isUploadErp;
	}

	public void setIsUploadErp(String isUploadErp) {
		this.isUploadErp = isUploadErp;
	}

	public String getSampleType() {
		return this.sampleType;
	}

	public void setSampleType(String sampleType) {
		this.sampleType = sampleType;
	}

	public String getTestStep() {
		return this.testStep;
	}

	public void setTestStep(String testStep) {
		this.testStep = testStep;
	}

	public String getDocSnRule() {
		return this.docSnRule;
	}

	public void setDocSnRule(String docSnRule) {
		this.docSnRule = docSnRule;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}