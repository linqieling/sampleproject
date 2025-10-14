package moredev.suhclass.equipment.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：永捷测试信息模型
 * @author diguang.li
 * 2025-09-19
 */
@BussVirtualTable
@DataVersion
public class ScYjEmInfo {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 部门
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 创建人
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 测试设备
	*/
	@BussVirtualColumn(alias = "TEST_DEVICE")
	@JsonProperty("testDevice")
	private String testDevice;
	/**
	* 创建时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 修改人
	*/
	@BussVirtualColumn(alias = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* DATA_VERSION
	*/
	@BussVirtualColumn(alias = "DATA_VERSION")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 修改时间
	*/
	@BussVirtualColumn(alias = "EDIT_TIME")
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_NAME")
	@JsonProperty("dataName")
	private String dataName;
	/**
	* 打印批次
	*/
	@BussVirtualColumn(alias = "PRINT_BATCH")
	@JsonProperty("printBatch")
	private String printBatch;
	/**
	* 测试明细
	*/
	@BussVirtualColumn(alias = "TEST_DETAIL")
	@JsonProperty("testDetail")
	private String testDetail;
	/**
	* 测试SN
	*/
	@BussVirtualColumn(alias = "TEST_SN")
	@JsonProperty("testSn")
	private String testSn;
	/**
	* 测试结果
	*/
	@BussVirtualColumn(alias = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* 测试批次号
	*/
	@BussVirtualColumn(alias = "TEST_BATCHNO")
	@JsonProperty("testBatchno")
	private String testBatchno;
	/**
	* 打印设备
	*/
	@BussVirtualColumn(alias = "PRINT_DEVICE")
	@JsonProperty("printDevice")
	private String printDevice;
	/**
	* 制令单号
	*/
	@BussVirtualColumn(alias = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public String getTestDevice() {
		return this.testDevice;
	}

	public void setTestDevice(String testDevice) {
		this.testDevice = testDevice;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getEditUser() {
		return this.editUser;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public Date getEditTime() {
		return this.editTime;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDataName() {
		return this.dataName;
	}

	public void setDataName(String dataName) {
		this.dataName = dataName;
	}

	public String getPrintBatch() {
		return this.printBatch;
	}

	public void setPrintBatch(String printBatch) {
		this.printBatch = printBatch;
	}

	public String getTestDetail() {
		return this.testDetail;
	}

	public void setTestDetail(String testDetail) {
		this.testDetail = testDetail;
	}

	public String getTestSn() {
		return this.testSn;
	}

	public void setTestSn(String testSn) {
		this.testSn = testSn;
	}

	public String getTestResult() {
		return this.testResult;
	}

	public void setTestResult(String testResult) {
		this.testResult = testResult;
	}

	public String getTestBatchno() {
		return this.testBatchno;
	}

	public void setTestBatchno(String testBatchno) {
		this.testBatchno = testBatchno;
	}

	public String getPrintDevice() {
		return this.printDevice;
	}

	public void setPrintDevice(String printDevice) {
		this.printDevice = printDevice;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}


}