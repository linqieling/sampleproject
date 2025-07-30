package moredev.datacenter.kbcode.workshopcode.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：车间看板_制令单信息区域模型
 * @author lgh
 * 2024-05-28
 */
@Table("T_KB_WORK_SHOP_MO_NUMBER_INFO")
@DataVersion
public class KbWorkShopMoNumberInfo implements BaseDomain {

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
	* 线体状态
	*/
	@Column(name = "STATUS_NAME")
	@JsonProperty("statusName")
	private String statusName;
	/**
	* 制令单号
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 机种
	*/
	@Column(name = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;
	/**
	* ppm值
	*/
	@Column(name = "PPM_VALUE")
	@JsonProperty("ppmValue")
	private BigDecimal ppmValue;
	/**
	* 物料规格
	*/
	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 延时
	*/
	@Column(name = "DELAY")
	@JsonProperty("delay")
	private BigDecimal delay;
	/**
	* fpy值
	*/
	@Column(name = "FPY_VALUE")
	@JsonProperty("fpyValue")
	private BigDecimal fpyValue;
	/**
	* fpy2值
	*/
	@Column(name = "FPY2_VALUE")
	@JsonProperty("fpy2Value")
	private BigDecimal fpy2Value;
	/**
	* 生产数
	*/
	@Column(name = "PRODUCT_QTY")
	@JsonProperty("productQty")
	private BigDecimal productQty;
	/**
	* 生产总数
	*/
	@Column(name = "PRODUCE_COUNT_QTY")
	@JsonProperty("produceCountQty")
	private BigDecimal produceCountQty;
	/**
	* 线体名称
	*/
	@Column(name = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* 车间ID
	*/
	@Column(name = "WORK_SHOP_ID")
	@JsonProperty("workShopId")
	private String workShopId;
	/**
	* 线体SN
	*/
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;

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

	public String getStatusName() {
		return this.statusName;
	}

	public void setStatusName(String statusName) {
		this.statusName = statusName;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getModelCode() {
		return this.modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public BigDecimal getPpmValue() {
		return this.ppmValue;
	}

	public void setPpmValue(BigDecimal ppmValue) {
		this.ppmValue = ppmValue;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public BigDecimal getDelay() {
		return this.delay;
	}

	public void setDelay(BigDecimal delay) {
		this.delay = delay;
	}

	public BigDecimal getFpyValue() {
		return this.fpyValue;
	}

	public void setFpyValue(BigDecimal fpyValue) {
		this.fpyValue = fpyValue;
	}

	public BigDecimal getFpy2Value() {
		return this.fpy2Value;
	}

	public void setFpy2Value(BigDecimal fpy2Value) {
		this.fpy2Value = fpy2Value;
	}

	public BigDecimal getProductQty() {
		return this.productQty;
	}

	public void setProductQty(BigDecimal productQty) {
		this.productQty = productQty;
	}

	public BigDecimal getProduceCountQty() {
		return this.produceCountQty;
	}

	public void setProduceCountQty(BigDecimal produceCountQty) {
		this.produceCountQty = produceCountQty;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getWorkShopId() {
		return this.workShopId;
	}

	public void setWorkShopId(String workShopId) {
		this.workShopId = workShopId;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}


}