package moredev.configinfo.qualityconfiguration.fqcscheme.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：FQC检验配置模型
 * @author wzy
 * 2024-02-25
 */
@Table("T_QM_FQC_SCHEME")
@DataVersion
public class QmFqcScheme implements BaseDomain {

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
	* 自动抽样Y/N
	*/
	@Column(name = "AUTO_SAMPLING")
	@JsonProperty("autoSampling")
	private String autoSampling;
	/**
	* 抽检工序
	*/
	@Column(name = "FQC_GROUP")
	@JsonProperty("fqcGroup")
	private String fqcGroup;
	/**
	* 抽检数量
	*/
	@Column(name = "FQC_LOT_QTY")
	@JsonProperty("fqcLotQty")
	private BigDecimal fqcLotQty;
	/**
	* 有效标识Y/N
	*/
	@Column(name = "IS_VAILD")
	@JsonProperty("isVaild")
	private String isVaild;
	/**
	* 锁定工序
	*/
	@Column(name = "LOCK_GROUP")
	@JsonProperty("lockGroup")
	private String lockGroup;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 良品回流工序
	*/
	@Column(name = "OK_REFLOW_GROUP")
	@JsonProperty("okReflowGroup")
	private String okReflowGroup;
	/**
	* 生产面别
	*/
	@Column(name = "PRODUCT_SIDE")
	@JsonProperty("productSide")
	private String productSide;
	/**
	* 生产阶别
	*/
	@Column(name = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	* 维修工序
	*/
	@Column(name = "REPAIRE_GROUP")
	@JsonProperty("repaireGroup")
	private String repaireGroup;
	/**
	* 维修回流工序
	*/
	@Column(name = "REPAIRE_REFLOW_GROUP")
	@JsonProperty("repaireReflowGroup")
	private String repaireReflowGroup;
	/**
	* 抽样频率
	*/
	@Column(name = "SAMPLING_RATE")
	@JsonProperty("samplingRate")
	private BigDecimal samplingRate;
	/**
	* 方案名称
	*/
	@Column(name = "SCHEME_NAME")
	@JsonProperty("schemeName")
	private String schemeName;
	/**
	* 批次划分方式
	*/
	@Column(name = "SPLIT_LOT_TYPE")
	@JsonProperty("splitLotType")
	private String splitLotType;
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

	public String getAutoSampling() {
		return this.autoSampling;
	}

	public void setAutoSampling(String autoSampling) {
		this.autoSampling = autoSampling;
	}

	public String getFqcGroup() {
		return this.fqcGroup;
	}

	public void setFqcGroup(String fqcGroup) {
		this.fqcGroup = fqcGroup;
	}

	public BigDecimal getFqcLotQty() {
		return this.fqcLotQty;
	}

	public void setFqcLotQty(BigDecimal fqcLotQty) {
		this.fqcLotQty = fqcLotQty;
	}

	public String getIsVaild() {
		return this.isVaild;
	}

	public void setIsVaild(String isVaild) {
		this.isVaild = isVaild;
	}

	public String getLockGroup() {
		return this.lockGroup;
	}

	public void setLockGroup(String lockGroup) {
		this.lockGroup = lockGroup;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getOkReflowGroup() {
		return this.okReflowGroup;
	}

	public void setOkReflowGroup(String okReflowGroup) {
		this.okReflowGroup = okReflowGroup;
	}

	public String getProductSide() {
		return this.productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getRepaireGroup() {
		return this.repaireGroup;
	}

	public void setRepaireGroup(String repaireGroup) {
		this.repaireGroup = repaireGroup;
	}

	public String getRepaireReflowGroup() {
		return this.repaireReflowGroup;
	}

	public void setRepaireReflowGroup(String repaireReflowGroup) {
		this.repaireReflowGroup = repaireReflowGroup;
	}

	public BigDecimal getSamplingRate() {
		return this.samplingRate;
	}

	public void setSamplingRate(BigDecimal samplingRate) {
		this.samplingRate = samplingRate;
	}

	public String getSchemeName() {
		return this.schemeName;
	}

	public void setSchemeName(String schemeName) {
		this.schemeName = schemeName;
	}

	public String getSplitLotType() {
		return this.splitLotType;
	}

	public void setSplitLotType(String splitLotType) {
		this.splitLotType = splitLotType;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}