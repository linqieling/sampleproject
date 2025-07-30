package moredev.qmsinfo.abnormalquality.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：产品冻结信息表模型
 * @author psp
 * 2024-02-25
 */
@Table("T_WIP_FREEZE_INFO")
@DataVersion
public class WipFreezeInfo implements BaseDomain {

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
	* 线别
	*/
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 异常单号
	*/
	@Column(name = "ERROR_DOC")
	@JsonProperty("errorDoc")
	private String errorDoc;
	/**
	* 冻结前产品状态0正常、1不良、2维修、3报废、4冻结
	*/
	@Column(name = "ERROR_FLAG")
	@JsonProperty("errorFlag")
	private String errorFlag;
	/**
	* 冻结操作员
	*/
	@Column(name = "FREEZE_EMP")
	@JsonProperty("freezeEmp")
	private String freezeEmp;
	/**
	* 冻结状态YN
	*/
	@Column(name = "FREEZE_FLAG")
	@JsonProperty("freezeFlag")
	private String freezeFlag;
	/**
	* 冻结时间
	*/
	@Column(name = "FREEZE_TIME")
	@JsonProperty("freezeTime")
	private Date freezeTime;
	/**
	* 检验批号
	*/
	@Column(name = "INSPECT_LOT")
	@JsonProperty("inspectLot")
	private String inspectLot;
	/**
	* 生产批号
	*/
	@Column(name = "PRO_LOT")
	@JsonProperty("proLot")
	private String proLot;
	/**
	* 制令单
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 数量
	*/
	@Column(name = "QTY")
	@JsonProperty("qty")
	private BigDecimal qty;
	/**
	* 生产面别（0：单面，1正面，2反面，3阴阳面）
	*/
	@Column(name = "PRODUCT_SIDE")
	@JsonProperty("productSide")
	private String productSide;
	/**
	* 产品SN
	*/
	@Column(name = "PRODUCT_SN")
	@JsonProperty("productSn")
	private String productSn;
	/**
	* 解冻操作员
	*/
	@Column(name = "THAW_EMP")
	@JsonProperty("thawEmp")
	private String thawEmp;
	/**
	* 解冻时间
	*/
	@Column(name = "THAW_TIME")
	@JsonProperty("thawTime")
	private Date thawTime;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 机种ID
	*/
	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;
	/**
	* 客户ID
	*/
	@Column(name = "CUST_ID")
	@JsonProperty("custId")
	private String custId;
	/**
	* 解冻原因
	*/
	@Column(name = "CAUSE")
	@JsonProperty("cause")
	private String cause;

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

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getErrorDoc() {
		return this.errorDoc;
	}

	public void setErrorDoc(String errorDoc) {
		this.errorDoc = errorDoc;
	}

	public String getErrorFlag() {
		return this.errorFlag;
	}

	public void setErrorFlag(String errorFlag) {
		this.errorFlag = errorFlag;
	}

	public String getFreezeEmp() {
		return this.freezeEmp;
	}

	public void setFreezeEmp(String freezeEmp) {
		this.freezeEmp = freezeEmp;
	}

	public String getFreezeFlag() {
		return this.freezeFlag;
	}

	public void setFreezeFlag(String freezeFlag) {
		this.freezeFlag = freezeFlag;
	}

	public Date getFreezeTime() {
		return this.freezeTime;
	}

	public void setFreezeTime(Date freezeTime) {
		this.freezeTime = freezeTime;
	}

	public String getInspectLot() {
		return this.inspectLot;
	}

	public void setInspectLot(String inspectLot) {
		this.inspectLot = inspectLot;
	}

	public String getProLot() {
		return this.proLot;
	}

	public void setProLot(String proLot) {
		this.proLot = proLot;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public BigDecimal getQty() {
		return this.qty;
	}

	public void setQty(BigDecimal qty) {
		this.qty = qty;
	}

	public String getProductSide() {
		return this.productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	public String getProductSn() {
		return this.productSn;
	}

	public void setProductSn(String productSn) {
		this.productSn = productSn;
	}

	public String getThawEmp() {
		return this.thawEmp;
	}

	public void setThawEmp(String thawEmp) {
		this.thawEmp = thawEmp;
	}

	public Date getThawTime() {
		return this.thawTime;
	}

	public void setThawTime(Date thawTime) {
		this.thawTime = thawTime;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getModelCodeId() {
		return this.modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public String getCustId() {
		return this.custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getCause() {
		return this.cause;
	}

	public void setCause(String cause) {
		this.cause = cause;
	}


}