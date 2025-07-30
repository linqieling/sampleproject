package moredev.qmsinfo.qualityrestriction.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：物料追溯_质量模型
* @author lgh
* 2023-10-19
*/
@BussVirtualTable
@DataVersion
public class ViewItemFormQuity   {

	/**
	* 检验单号
	*/
	@BussVirtualColumn(alias = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 检验阶别
	*/
	@BussVirtualColumn(alias = "TEST_STEP_NAME")
	@JsonProperty("testStepName")
	private String testStepName;
	/**
	* 检验类型
	*/
	@BussVirtualColumn(alias = "SAMPLE_TYPE_NAME")
	@JsonProperty("sampleTypeName")
	private String sampleTypeName;
	/**
	* 状态
	*/
	@BussVirtualColumn(alias = "STATUS_NAME")
	@JsonProperty("statusName")
	private String statusName;
	/**
	* 物料sn
	*/
	@BussVirtualColumn(alias = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 检验结果
	*/
	@BussVirtualColumn(alias = "TEST_RESULT_NAME")
	@JsonProperty("testResultName")
	private String testResultName;
	/**
	* 客户
	*/
	@BussVirtualColumn(alias = "CUST_NAME")
	@JsonProperty("custName")
	private String custName;
	/**
	* 供应商
	*/
	@BussVirtualColumn(alias = "SUPPLIER_NAME")
	@JsonProperty("supplierName")
	private String supplierName;
	/**
	* 送检人
	*/
	@BussVirtualColumn(alias = "SEND_USER_NAME")
	@JsonProperty("sendUserName")
	private String sendUserName;
	/**
	* 送检时间
	*/
	@BussVirtualColumn(alias = "SEND_END_TIME")
	@JsonProperty("sendEndTime")
	private String sendEndTime;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 创建人
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 部门ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getTestStepName() {
		return this.testStepName;
	}

	public void setTestStepName(String testStepName) {
		this.testStepName = testStepName;
	}

	public String getSampleTypeName() {
		return this.sampleTypeName;
	}

	public void setSampleTypeName(String sampleTypeName) {
		this.sampleTypeName = sampleTypeName;
	}

	public String getStatusName() {
		return this.statusName;
	}

	public void setStatusName(String statusName) {
		this.statusName = statusName;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getTestResultName() {
		return this.testResultName;
	}

	public void setTestResultName(String testResultName) {
		this.testResultName = testResultName;
	}

	public String getCustName() {
		return this.custName;
	}

	public void setCustName(String custName) {
		this.custName = custName;
	}

	public String getSupplierName() {
		return this.supplierName;
	}

	public void setSupplierName(String supplierName) {
		this.supplierName = supplierName;
	}

	public String getSendUserName() {
		return this.sendUserName;
	}

	public void setSendUserName(String sendUserName) {
		this.sendUserName = sendUserName;
	}

	public String getSendEndTime() {
		return this.sendEndTime;
	}

	public void setSendEndTime(String sendEndTime) {
		this.sendEndTime = sendEndTime;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}


}