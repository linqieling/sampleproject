package moredev.datacenter.kbcode.iqccode.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：IQC看板_IQC检验单信息模型
 * @author admin
 * 2025-05-28
 */
@Table("T_KB_IQC_DOC_INFO")
@DataVersion
public class KbIqcDocInfo implements BaseDomain {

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
	* 关联单号
	*/
	@Column(name = "CONNECT_DOC")
	@JsonProperty("connectDoc")
	private String connectDoc;
	/**
	* 检验阶别
	*/
	@Column(name = "TEST_STEP_NAME")
	@JsonProperty("testStepName")
	private String testStepName;
	/**
	* 单据号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 检验等级
	*/
	@Column(name = "INSEPCT_GRADE_NAME")
	@JsonProperty("insepctGradeName")
	private String insepctGradeName;
	/**
	* 检验状态
	*/
	@Column(name = "STATUS_NAME")
	@JsonProperty("statusName")
	private String statusName;
	/**
	* 物料料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 送检时间
	*/
	@Column(name = "SEND_END_TIME")
	@JsonProperty("sendEndTime")
	private String sendEndTime;
	/**
	* 送检数量
	*/
	@Column(name = "SEND_QTY")
	@JsonProperty("sendQty")
	private BigDecimal sendQty;
	/**
	* 计划数量
	*/
	@Column(name = "PLAN_QTY")
	@JsonProperty("planQty")
	private BigDecimal planQty;
	/**
	* 检验进度
	*/
	@Column(name = "PERSEN")
	@JsonProperty("persen")
	private String persen;
	/**
	* 是否紧急
	*/
	@Column(name = "IS_URGENT")
	@JsonProperty("isUrgent")
	private String isUrgent;
	/**
	* 仓库ID
	*/
	@Column(name = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	* 物料品名
	*/
	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 物料规格
	*/
	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 供应商简称
	*/
	@Column(name = "SUPPLIER_SHORTNAME")
	@JsonProperty("supplierShortname")
	private String supplierShortname;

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

	public String getConnectDoc() {
		return this.connectDoc;
	}

	public void setConnectDoc(String connectDoc) {
		this.connectDoc = connectDoc;
	}

	public String getTestStepName() {
		return this.testStepName;
	}

	public void setTestStepName(String testStepName) {
		this.testStepName = testStepName;
	}

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getInsepctGradeName() {
		return this.insepctGradeName;
	}

	public void setInsepctGradeName(String insepctGradeName) {
		this.insepctGradeName = insepctGradeName;
	}

	public String getStatusName() {
		return this.statusName;
	}

	public void setStatusName(String statusName) {
		this.statusName = statusName;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getSendEndTime() {
		return this.sendEndTime;
	}

	public void setSendEndTime(String sendEndTime) {
		this.sendEndTime = sendEndTime;
	}

	public BigDecimal getSendQty() {
		return this.sendQty;
	}

	public void setSendQty(BigDecimal sendQty) {
		this.sendQty = sendQty;
	}

	public BigDecimal getPlanQty() {
		return this.planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
	}

	public String getPersen() {
		return this.persen;
	}

	public void setPersen(String persen) {
		this.persen = persen;
	}

	public String getIsUrgent() {
		return this.isUrgent;
	}

	public void setIsUrgent(String isUrgent) {
		this.isUrgent = isUrgent;
	}

	public String getAreaId() {
		return this.areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getSupplierShortname() {
		return this.supplierShortname;
	}

	public void setSupplierShortname(String supplierShortname) {
		this.supplierShortname = supplierShortname;
	}


}