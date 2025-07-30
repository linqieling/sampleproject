package moredev.configinfo.outmoinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：时序备料表模型
 * @author wzy
 * 2024-02-25
 */
@Table("T_WMS_OUT_MO_INFO")
@DataVersion
public class WmsOutMoInfo implements BaseDomain {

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
	* 当前备料数
	*/
	@Column(name = "CURRENT_QTY")
	@JsonProperty("currentQty")
	private BigDecimal currentQty;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 制令单号
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 下次备料数
	*/
	@Column(name = "NEXT_QTY")
	@JsonProperty("nextQty")
	private BigDecimal nextQty;
	/**
	* 下次备料时间
	*/
	@Column(name = "NEXT_TIME")
	@JsonProperty("nextTime")
	private Date nextTime;
	/**
	* 制令单计划数量
	*/
	@Column(name = "PLAN_QTY")
	@JsonProperty("planQty")
	private BigDecimal planQty;
	/**
	* 备料间隔（H）
	*/
	@Column(name = "PREPARE_INTERVAL")
	@JsonProperty("prepareInterval")
	private BigDecimal prepareInterval;
	/**
	* 当前备料时间
	*/
	@Column(name = "PRESENT_TIME")
	@JsonProperty("presentTime")
	private Date presentTime;
	/**
	* 生产面别
	*/
	@Column(name = "PRODUCT_SIDE")
	@JsonProperty("productSide")
	private String productSide;
	/**
	* 标准工时
	*/
	@Column(name = "STANDARD_HOUR")
	@JsonProperty("standardHour")
	private BigDecimal standardHour;
	/**
	* 状态
	*/
	@Column(name = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 累计备料数
	*/
	@Column(name = "TOTAL_QTY")
	@JsonProperty("totalQty")
	private BigDecimal totalQty;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 产品料号ID
	*/
	@Column(name = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;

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

	public BigDecimal getCurrentQty() {
		return this.currentQty;
	}

	public void setCurrentQty(BigDecimal currentQty) {
		this.currentQty = currentQty;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public BigDecimal getNextQty() {
		return this.nextQty;
	}

	public void setNextQty(BigDecimal nextQty) {
		this.nextQty = nextQty;
	}

	public Date getNextTime() {
		return this.nextTime;
	}

	public void setNextTime(Date nextTime) {
		this.nextTime = nextTime;
	}

	public BigDecimal getPlanQty() {
		return this.planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
	}

	public BigDecimal getPrepareInterval() {
		return this.prepareInterval;
	}

	public void setPrepareInterval(BigDecimal prepareInterval) {
		this.prepareInterval = prepareInterval;
	}

	public Date getPresentTime() {
		return this.presentTime;
	}

	public void setPresentTime(Date presentTime) {
		this.presentTime = presentTime;
	}

	public String getProductSide() {
		return this.productSide;
	}

	public void setProductSide(String productSide) {
		this.productSide = productSide;
	}

	public BigDecimal getStandardHour() {
		return this.standardHour;
	}

	public void setStandardHour(BigDecimal standardHour) {
		this.standardHour = standardHour;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public BigDecimal getTotalQty() {
		return this.totalQty;
	}

	public void setTotalQty(BigDecimal totalQty) {
		this.totalQty = totalQty;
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


}