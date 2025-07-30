package moredev.configinfo.faiconfig.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：首件检验配置模型
 * @author jinhanru
 * 2023-12-05
 */
@Table("T_QM_FAI_SCHEME")
@DataVersion
public class QmFaiScheme implements BaseDomain {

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
	* 是否有效（YN）
	*/
	@Column(name = "IS_VALID")
	@JsonProperty("isValid")
	private String isValid;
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
	* 产品过站数
	*/
	@Column(name = "PASS_QTY")
	@JsonProperty("passQty")
	private BigDecimal passQty;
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
	* 抽检工序
	*/
	@Column(name = "QC_GROUP")
	@JsonProperty("qcGroup")
	private String qcGroup;
	/**
	* 抽检数量
	*/
	@Column(name = "QC_QTY")
	@JsonProperty("qcQty")
	private BigDecimal qcQty;
	/**
	* 维修回流工序
	*/
	@Column(name = "REPAIRE_REFLOW_GROUP")
	@JsonProperty("repaireReflowGroup")
	private String repaireReflowGroup;
	/**
	* 方案名称
	*/
	@Column(name = "SCHEME_NAME")
	@JsonProperty("schemeName")
	private String schemeName;
	/**
	* 每班触发
	*/
	@Column(name = "TRRIG_SHIFT")
	@JsonProperty("trrigShift")
	private String trrigShift;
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

	public String getIsValid() {
		return this.isValid;
	}

	public void setIsValid(String isValid) {
		this.isValid = isValid;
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

	public BigDecimal getPassQty() {
		return this.passQty;
	}

	public void setPassQty(BigDecimal passQty) {
		this.passQty = passQty;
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

	public String getQcGroup() {
		return this.qcGroup;
	}

	public void setQcGroup(String qcGroup) {
		this.qcGroup = qcGroup;
	}

	public BigDecimal getQcQty() {
		return this.qcQty;
	}

	public void setQcQty(BigDecimal qcQty) {
		this.qcQty = qcQty;
	}

	public String getRepaireReflowGroup() {
		return this.repaireReflowGroup;
	}

	public void setRepaireReflowGroup(String repaireReflowGroup) {
		this.repaireReflowGroup = repaireReflowGroup;
	}

	public String getSchemeName() {
		return this.schemeName;
	}

	public void setSchemeName(String schemeName) {
		this.schemeName = schemeName;
	}

	public String getTrrigShift() {
		return this.trrigShift;
	}

	public void setTrrigShift(String trrigShift) {
		this.trrigShift = trrigShift;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}