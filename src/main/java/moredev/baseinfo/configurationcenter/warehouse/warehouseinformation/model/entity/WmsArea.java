package moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：仓库建模信息表模型
 * @author haoliang.luo
 * 2024-11-22
 */
@Table("T_WMS_AREA")
@DataVersion
public class WmsArea implements BaseDomain {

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
	* 面别
	*/
	@Column(name = "AREA_FACE")
	@JsonProperty("areaFace")
	private String areaFace;
	/**
	* 备注  文本
	*/
	@Column(name = "AREA_MEMO")
	@JsonProperty("areaMemo")
	private String areaMemo;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 名称
	*/
	@Column(name = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* 编码
	*/
	@Column(name = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 类别
	*/
	@Column(name = "AREA_TYPE")
	@JsonProperty("areaType")
	private String areaType;
	/**
	* 容积
	*/
	@Column(name = "AREA_VOLUME")
	@JsonProperty("areaVolume")
	private BigDecimal areaVolume;
	/**
	* 电子货架库位管控数量
	*/
	@Column(name = "CONTROL_QTY")
	@JsonProperty("controlQty")
	private BigDecimal controlQty;
	/**
	* 货位流水号
	*/
	@Column(name = "FLOW_NO")
	@JsonProperty("flowNo")
	private String flowNo;
	/**
	* 货位流水位数
	*/
	@Column(name = "FLOW_NUM")
	@JsonProperty("flowNum")
	private BigDecimal flowNum;
	/**
	* 灯序列
	*/
	@Column(name = "LAMP_SEQ")
	@JsonProperty("lampSeq")
	private BigDecimal lampSeq;
	/**
	* 关联指令集
	*/
	@Column(name = "RELATE_ORDERSET")
	@JsonProperty("relateOrderset")
	private String relateOrderset;
	/**
	* 可视化配置信息
	*/
	@Column(name = "SET_INFO")
	@JsonProperty("setInfo")
	private String setInfo;
	/**
	* 货架服务IP
	*/
	@Column(name = "SHELF_IP")
	@JsonProperty("shelfIp")
	private String shelfIp;
	/**
	* 货架硬体编码
	*/
	@Column(name = "SHELF_SN")
	@JsonProperty("shelfSn")
	private String shelfSn;
	/**
	* 容量
	*/
	@Column(name = "STORAGE_CAPACITY")
	@JsonProperty("storageCapacity")
	private BigDecimal storageCapacity;
	/**
	* 仓库标识
	*/
	@Column(name = "STORAGE_FLAG")
	@JsonProperty("storageFlag")
	private String storageFlag;
	/**
	* 货架类别
	*/
	@Column(name = "STORAGE_TYPE")
	@JsonProperty("storageType")
	private String storageType;
	/**
	* 货位归属层数
	*/
	@Column(name = "STOREY_NO")
	@JsonProperty("storeyNo")
	private BigDecimal storeyNo;
	/**
	* 上级编码
	*/
	@Column(name = "SUPERIOR_SN")
	@JsonProperty("superiorSn")
	private String superiorSn;
	/**
	* 有效标志
	*/
	@Column(name = "VALID_FLAG")
	@JsonProperty("validFlag")
	private String validFlag;
	/**
	* 仓库类型
	*/
	@Column(name = "WAREHOUSE_TYPE")
	@JsonProperty("warehouseType")
	private String warehouseType;
	/**
	* 上级ID
	*/
	@Column(name = "SUPERIOR_ID")
	@JsonProperty("superiorId")
	private String superiorId;
	/**
	* ERP创建时间
	*/
	@Column(name = "ERP_CREATE_TIME")
	@JsonProperty("erpCreateTime")
	private Date erpCreateTime;
	/**
	* ERP修改时间
	*/
	@Column(name = "ERP_EDIT_TIME")
	@JsonProperty("erpEditTime")
	private Date erpEditTime;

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

	public String getAreaFace() {
		return this.areaFace;
	}

	public void setAreaFace(String areaFace) {
		this.areaFace = areaFace;
	}

	public String getAreaMemo() {
		return this.areaMemo;
	}

	public void setAreaMemo(String areaMemo) {
		this.areaMemo = areaMemo;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getAreaType() {
		return this.areaType;
	}

	public void setAreaType(String areaType) {
		this.areaType = areaType;
	}

	public BigDecimal getAreaVolume() {
		return this.areaVolume;
	}

	public void setAreaVolume(BigDecimal areaVolume) {
		this.areaVolume = areaVolume;
	}

	public BigDecimal getControlQty() {
		return this.controlQty;
	}

	public void setControlQty(BigDecimal controlQty) {
		this.controlQty = controlQty;
	}

	public String getFlowNo() {
		return this.flowNo;
	}

	public void setFlowNo(String flowNo) {
		this.flowNo = flowNo;
	}

	public BigDecimal getFlowNum() {
		return this.flowNum;
	}

	public void setFlowNum(BigDecimal flowNum) {
		this.flowNum = flowNum;
	}

	public BigDecimal getLampSeq() {
		return this.lampSeq;
	}

	public void setLampSeq(BigDecimal lampSeq) {
		this.lampSeq = lampSeq;
	}

	public String getRelateOrderset() {
		return this.relateOrderset;
	}

	public void setRelateOrderset(String relateOrderset) {
		this.relateOrderset = relateOrderset;
	}

	public String getSetInfo() {
		return this.setInfo;
	}

	public void setSetInfo(String setInfo) {
		this.setInfo = setInfo;
	}

	public String getShelfIp() {
		return this.shelfIp;
	}

	public void setShelfIp(String shelfIp) {
		this.shelfIp = shelfIp;
	}

	public String getShelfSn() {
		return this.shelfSn;
	}

	public void setShelfSn(String shelfSn) {
		this.shelfSn = shelfSn;
	}

	public BigDecimal getStorageCapacity() {
		return this.storageCapacity;
	}

	public void setStorageCapacity(BigDecimal storageCapacity) {
		this.storageCapacity = storageCapacity;
	}

	public String getStorageFlag() {
		return this.storageFlag;
	}

	public void setStorageFlag(String storageFlag) {
		this.storageFlag = storageFlag;
	}

	public String getStorageType() {
		return this.storageType;
	}

	public void setStorageType(String storageType) {
		this.storageType = storageType;
	}

	public BigDecimal getStoreyNo() {
		return this.storeyNo;
	}

	public void setStoreyNo(BigDecimal storeyNo) {
		this.storeyNo = storeyNo;
	}

	public String getSuperiorSn() {
		return this.superiorSn;
	}

	public void setSuperiorSn(String superiorSn) {
		this.superiorSn = superiorSn;
	}

	public String getValidFlag() {
		return this.validFlag;
	}

	public void setValidFlag(String validFlag) {
		this.validFlag = validFlag;
	}

	public String getWarehouseType() {
		return this.warehouseType;
	}

	public void setWarehouseType(String warehouseType) {
		this.warehouseType = warehouseType;
	}

	public String getSuperiorId() {
		return this.superiorId;
	}

	public void setSuperiorId(String superiorId) {
		this.superiorId = superiorId;
	}

	public Date getErpCreateTime() {
		return this.erpCreateTime;
	}

	public void setErpCreateTime(Date erpCreateTime) {
		this.erpCreateTime = erpCreateTime;
	}

	public Date getErpEditTime() {
		return this.erpEditTime;
	}

	public void setErpEditTime(Date erpEditTime) {
		this.erpEditTime = erpEditTime;
	}


}