package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：PM_制具库存信息模型
 * @author hqj
 * 2024-02-21
 */
@Table("T_FIXTURE_STOCK_INFO")
@DataVersion
public class FixtureStockInfo implements BaseDomain {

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
	* 入库时间
	*/
	@Column(name = "INSTOCK_TIME")
	@JsonProperty("instockTime")
	private Date instockTime;
	/**
	* 入库操作人
	*/
	@Column(name = "INSTOCK_EMP")
	@JsonProperty("instockEmp")
	private String instockEmp;
	/**
	* 生产日期
	*/
	@Column(name = "PRODUCT_DATE")
	@JsonProperty("productDate")
	private Date productDate;
	/**
	* 平整度  μm
	*/
	@Column(name = "FLATNESS")
	@JsonProperty("flatness")
	private BigDecimal flatness;
	/**
	* 厚度  μm
	*/
	@Column(name = "TINCKNESS")
	@JsonProperty("tinckness")
	private BigDecimal tinckness;
	/**
	* 左上张力  N/cm
	*/
	@Column(name = "TENSION_LT")
	@JsonProperty("tensionLt")
	private BigDecimal tensionLt;
	/**
	* 左下张力  N/cm
	*/
	@Column(name = "TENSION_LB")
	@JsonProperty("tensionLb")
	private BigDecimal tensionLb;
	/**
	* 中心张力  N/cm
	*/
	@Column(name = "TENSION_C")
	@JsonProperty("tensionC")
	private BigDecimal tensionC;
	/**
	* 右上张力  N/cm
	*/
	@Column(name = "TENSION_RT")
	@JsonProperty("tensionRt")
	private BigDecimal tensionRt;
	/**
	* 右下张力  N/cm
	*/
	@Column(name = "TENSION_RB")
	@JsonProperty("tensionRb")
	private BigDecimal tensionRb;
	/**
	* 保养时间
	*/
	@Column(name = "MAINTAIN_TIME")
	@JsonProperty("maintainTime")
	private Date maintainTime;
	/**
	* 检验状态
	*/
	@Column(name = "TEST_STATUS")
	@JsonProperty("testStatus")
	private String testStatus;
	/**
	* 保养操作人
	*/
	@Column(name = "MAINTAIN_USER")
	@JsonProperty("maintainUser")
	private String maintainUser;
	/**
	* 管控规则方式  1.按料号  2.个性化
	*/
	@Column(name = "CONTROL_TYPE")
	@JsonProperty("controlType")
	private String controlType;
	/**
	* 当前使用次数
	*/
	@Column(name = "USE_COUNT")
	@JsonProperty("useCount")
	private BigDecimal useCount;
	/**
	* 累计使用次数
	*/
	@Column(name = "TOTAL_USE_COUNT")
	@JsonProperty("totalUseCount")
	private BigDecimal totalUseCount;
	/**
	* 最大印刷次数
	*/
	@Column(name = "MAX_USE_COUNT")
	@JsonProperty("maxUseCount")
	private BigDecimal maxUseCount;
	/**
	* 使用周期上限  天
	*/
	@Column(name = "MAX_USE_CYCLE")
	@JsonProperty("maxUseCycle")
	private BigDecimal maxUseCycle;
	/**
	* 保养次数
	*/
	@Column(name = "MAINTAIN_COUNT")
	@JsonProperty("maintainCount")
	private BigDecimal maintainCount;
	/**
	* 保养周期  天
	*/
	@Column(name = "MAINTAIN_CYCLE")
	@JsonProperty("maintainCycle")
	private BigDecimal maintainCycle;
	/**
	* 保养提醒次数
	*/
	@Column(name = "REMIND_COUNT")
	@JsonProperty("remindCount")
	private BigDecimal remindCount;
	/**
	* 保养提醒天数  天
	*/
	@Column(name = "REMIND_DAY")
	@JsonProperty("remindDay")
	private BigDecimal remindDay;
	/**
	* 标签模板
	*/
	@Column(name = "TEMPLATE_ID")
	@JsonProperty("templateId")
	private String templateId;
	/**
	* 入库检验管控  Y/N
	*/
	@Column(name = "IS_IN_QC")
	@JsonProperty("isInQc")
	private String isInQc;
	/**
	* 上线前QC检验管控  Y/N
	*/
	@Column(name = "IN_ONLINE_QC")
	@JsonProperty("inOnlineQc")
	private String inOnlineQc;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 采购单
	*/
	@Column(name = "PO_DOC")
	@JsonProperty("poDoc")
	private String poDoc;
	/**
	* 领用人
	*/
	@Column(name = "USE_EMP")
	@JsonProperty("useEmp")
	private String useEmp;
	/**
	* 领用时间
	*/
	@Column(name = "USE_TIME")
	@JsonProperty("useTime")
	private Date useTime;
	/**
	* 归还人
	*/
	@Column(name = "RETURN_EMP")
	@JsonProperty("returnEmp")
	private String returnEmp;
	/**
	* 归还时间
	*/
	@Column(name = "RETURN_TIME")
	@JsonProperty("returnTime")
	private Date returnTime;
	/**
	* 库位SN
	*/
	@Column(name = "STORAGE_CODE")
	@JsonProperty("storageCode")
	private String storageCode;
	/**
	* 上线人
	*/
	@Column(name = "ONLINE_EMP")
	@JsonProperty("onlineEmp")
	private String onlineEmp;
	/**
	* 上线时间
	*/
	@Column(name = "ONLINE_TIME")
	@JsonProperty("onlineTime")
	private Date onlineTime;
	/**
	* 下线人
	*/
	@Column(name = "OFFLINE_EMP")
	@JsonProperty("offlineEmp")
	private String offlineEmp;
	/**
	* 下线时间
	*/
	@Column(name = "OFFLINE_TIME")
	@JsonProperty("offlineTime")
	private Date offlineTime;
	/**
	* 清洗人
	*/
	@Column(name = "CLEAN_EMP")
	@JsonProperty("cleanEmp")
	private String cleanEmp;
	/**
	* 清洗时间
	*/
	@Column(name = "CLEAN_TIME")
	@JsonProperty("cleanTime")
	private Date cleanTime;
	/**
	* 供应商编码
	*/
	@Column(name = "SUPPLIER_CODE")
	@JsonProperty("supplierCode")
	private String supplierCode;
	/**
	* 制具料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 制具SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 状态  数据字典:FIXTURE_STATUS
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 制具料号ID（物料ID）
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 供应商id
	*/
	@Column(name = "SUPPLIER_ID")
	@JsonProperty("supplierId")
	private String supplierId;
	/**
	* 保养状态
	*/
	@BussVirtualColumn(alias = "MAINTAIN_STATUS")
	@JsonProperty("maintainStatus")
	private String maintainStatus;
	/**
	* 入库方式
	*/
	@Column(name = "INSTOCK_TYPE")
	@JsonProperty("instockType")
	private String instockType;
	/**
	* 保存同时打印标签
	*/
	@Column(name = "IS_PRINT")
	@JsonProperty("isPrint")
	private String isPrint;
	/**
	* 采购明细ID
	*/
	@Column(name = "PO_DETAIL_ID")
	@JsonProperty("poDetailId")
	private String poDetailId;
	/**
	* 库位ID
	*/
	@Column(name = "STORAGE_ID")
	@JsonProperty("storageId")
	private String storageId;
	/**
	* 保养状态2
	*/
	@Column(name = "MAINTAIN_STATUS2")
	@JsonProperty("maintainStatus2")
	private String maintainStatus2;
	/**
	* 检验结果
	*/
	@Column(name = "TEST_RESULT")
	@JsonProperty("testResult")
	private String testResult;
	/**
	* 审核结果
	*/
	@Column(name = "AUDIT_RESULT")
	@JsonProperty("auditResult")
	private String auditResult;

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

	public Date getInstockTime() {
		return this.instockTime;
	}

	public void setInstockTime(Date instockTime) {
		this.instockTime = instockTime;
	}

	public String getInstockEmp() {
		return this.instockEmp;
	}

	public void setInstockEmp(String instockEmp) {
		this.instockEmp = instockEmp;
	}

	public Date getProductDate() {
		return this.productDate;
	}

	public void setProductDate(Date productDate) {
		this.productDate = productDate;
	}

	public BigDecimal getFlatness() {
		return this.flatness;
	}

	public void setFlatness(BigDecimal flatness) {
		this.flatness = flatness;
	}

	public BigDecimal getTinckness() {
		return this.tinckness;
	}

	public void setTinckness(BigDecimal tinckness) {
		this.tinckness = tinckness;
	}

	public BigDecimal getTensionLt() {
		return this.tensionLt;
	}

	public void setTensionLt(BigDecimal tensionLt) {
		this.tensionLt = tensionLt;
	}

	public BigDecimal getTensionLb() {
		return this.tensionLb;
	}

	public void setTensionLb(BigDecimal tensionLb) {
		this.tensionLb = tensionLb;
	}

	public BigDecimal getTensionC() {
		return this.tensionC;
	}

	public void setTensionC(BigDecimal tensionC) {
		this.tensionC = tensionC;
	}

	public BigDecimal getTensionRt() {
		return this.tensionRt;
	}

	public void setTensionRt(BigDecimal tensionRt) {
		this.tensionRt = tensionRt;
	}

	public BigDecimal getTensionRb() {
		return this.tensionRb;
	}

	public void setTensionRb(BigDecimal tensionRb) {
		this.tensionRb = tensionRb;
	}

	public Date getMaintainTime() {
		return this.maintainTime;
	}

	public void setMaintainTime(Date maintainTime) {
		this.maintainTime = maintainTime;
	}

	public String getTestStatus() {
		return this.testStatus;
	}

	public void setTestStatus(String testStatus) {
		this.testStatus = testStatus;
	}

	public String getMaintainUser() {
		return this.maintainUser;
	}

	public void setMaintainUser(String maintainUser) {
		this.maintainUser = maintainUser;
	}

	public String getControlType() {
		return this.controlType;
	}

	public void setControlType(String controlType) {
		this.controlType = controlType;
	}

	public BigDecimal getUseCount() {
		return this.useCount;
	}

	public void setUseCount(BigDecimal useCount) {
		this.useCount = useCount;
	}

	public BigDecimal getTotalUseCount() {
		return this.totalUseCount;
	}

	public void setTotalUseCount(BigDecimal totalUseCount) {
		this.totalUseCount = totalUseCount;
	}

	public BigDecimal getMaxUseCount() {
		return this.maxUseCount;
	}

	public void setMaxUseCount(BigDecimal maxUseCount) {
		this.maxUseCount = maxUseCount;
	}

	public BigDecimal getMaxUseCycle() {
		return this.maxUseCycle;
	}

	public void setMaxUseCycle(BigDecimal maxUseCycle) {
		this.maxUseCycle = maxUseCycle;
	}

	public BigDecimal getMaintainCount() {
		return this.maintainCount;
	}

	public void setMaintainCount(BigDecimal maintainCount) {
		this.maintainCount = maintainCount;
	}

	public BigDecimal getMaintainCycle() {
		return this.maintainCycle;
	}

	public void setMaintainCycle(BigDecimal maintainCycle) {
		this.maintainCycle = maintainCycle;
	}

	public BigDecimal getRemindCount() {
		return this.remindCount;
	}

	public void setRemindCount(BigDecimal remindCount) {
		this.remindCount = remindCount;
	}

	public BigDecimal getRemindDay() {
		return this.remindDay;
	}

	public void setRemindDay(BigDecimal remindDay) {
		this.remindDay = remindDay;
	}

	public String getTemplateId() {
		return this.templateId;
	}

	public void setTemplateId(String templateId) {
		this.templateId = templateId;
	}

	public String getIsInQc() {
		return this.isInQc;
	}

	public void setIsInQc(String isInQc) {
		this.isInQc = isInQc;
	}

	public String getInOnlineQc() {
		return this.inOnlineQc;
	}

	public void setInOnlineQc(String inOnlineQc) {
		this.inOnlineQc = inOnlineQc;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getPoDoc() {
		return this.poDoc;
	}

	public void setPoDoc(String poDoc) {
		this.poDoc = poDoc;
	}

	public String getUseEmp() {
		return this.useEmp;
	}

	public void setUseEmp(String useEmp) {
		this.useEmp = useEmp;
	}

	public Date getUseTime() {
		return this.useTime;
	}

	public void setUseTime(Date useTime) {
		this.useTime = useTime;
	}

	public String getReturnEmp() {
		return this.returnEmp;
	}

	public void setReturnEmp(String returnEmp) {
		this.returnEmp = returnEmp;
	}

	public Date getReturnTime() {
		return this.returnTime;
	}

	public void setReturnTime(Date returnTime) {
		this.returnTime = returnTime;
	}

	public String getStorageCode() {
		return this.storageCode;
	}

	public void setStorageCode(String storageCode) {
		this.storageCode = storageCode;
	}

	public String getOnlineEmp() {
		return this.onlineEmp;
	}

	public void setOnlineEmp(String onlineEmp) {
		this.onlineEmp = onlineEmp;
	}

	public Date getOnlineTime() {
		return this.onlineTime;
	}

	public void setOnlineTime(Date onlineTime) {
		this.onlineTime = onlineTime;
	}

	public String getOfflineEmp() {
		return this.offlineEmp;
	}

	public void setOfflineEmp(String offlineEmp) {
		this.offlineEmp = offlineEmp;
	}

	public Date getOfflineTime() {
		return this.offlineTime;
	}

	public void setOfflineTime(Date offlineTime) {
		this.offlineTime = offlineTime;
	}

	public String getCleanEmp() {
		return this.cleanEmp;
	}

	public void setCleanEmp(String cleanEmp) {
		this.cleanEmp = cleanEmp;
	}

	public Date getCleanTime() {
		return this.cleanTime;
	}

	public void setCleanTime(Date cleanTime) {
		this.cleanTime = cleanTime;
	}

	public String getSupplierCode() {
		return this.supplierCode;
	}

	public void setSupplierCode(String supplierCode) {
		this.supplierCode = supplierCode;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getSupplierId() {
		return this.supplierId;
	}

	public void setSupplierId(String supplierId) {
		this.supplierId = supplierId;
	}

	public String getMaintainStatus() {
		return this.maintainStatus;
	}

	public void setMaintainStatus(String maintainStatus) {
		this.maintainStatus = maintainStatus;
	}

	public String getInstockType() {
		return this.instockType;
	}

	public void setInstockType(String instockType) {
		this.instockType = instockType;
	}

	public String getIsPrint() {
		return this.isPrint;
	}

	public void setIsPrint(String isPrint) {
		this.isPrint = isPrint;
	}

	public String getPoDetailId() {
		return this.poDetailId;
	}

	public void setPoDetailId(String poDetailId) {
		this.poDetailId = poDetailId;
	}

	public String getStorageId() {
		return this.storageId;
	}

	public void setStorageId(String storageId) {
		this.storageId = storageId;
	}

	public String getMaintainStatus2() {
		return this.maintainStatus2;
	}

	public void setMaintainStatus2(String maintainStatus2) {
		this.maintainStatus2 = maintainStatus2;
	}

	public String getTestResult() {
		return this.testResult;
	}

	public void setTestResult(String testResult) {
		this.testResult = testResult;
	}

	public String getAuditResult() {
		return this.auditResult;
	}

	public void setAuditResult(String auditResult) {
		this.auditResult = auditResult;
	}


}