package moredev.suhclass.gatherinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：临时包装生产箱包主表模型
 * @author ljl
 * 2025-09-09
 */
@Table("T_SUH_PACK_PRINT")
@DataVersion
public class SuhPackPrint implements BaseDomain {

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
	* 包装SN
	*/
	@Column(name = "PACK_SN")
	@JsonProperty("packSn")
	private String packSn;
	/**
	* 包装数量
	*/
	@Column(name = "PACK_NUM")
	@JsonProperty("packNum")
	private BigDecimal packNum;
	/**
	* 产品编码
	*/
	@Column(name = "MODEL_CODE")
	@JsonProperty("modelCode")
	private String modelCode;
	/**
	* 重量
	*/
	@Column(name = "PACK_WEIGHT")
	@JsonProperty("packWeight")
	private String packWeight;
	/**
	* 包装状态
	*/
	@Column(name = "PACK_STATUS")
	@JsonProperty("packStatus")
	private String packStatus;
	/**
	* 包装计划数量
	*/
	@Column(name = "PACK_PLAN_NUM")
	@JsonProperty("packPlanNum")
	private BigDecimal packPlanNum;
	/**
	* 小包装打印次数
	*/
	@Column(name = "MIN_PACK_PRINT_COUNT")
	@JsonProperty("minPackPrintCount")
	private BigDecimal minPackPrintCount;
	/**
	* 工位
	*/
	@Column(name = "STATION")
	@JsonProperty("station")
	private String station;
	/**
	* 尾包是否打印
	*/
	@Column(name = "IS_TAIL_PACKET_PRINT")
	@JsonProperty("isTailPacketPrint")
	private String isTailPacketPrint;
	/**
	* 袋包装计划数
	*/
	@Column(name = "BAG_PLAN_NUM")
	@JsonProperty("bagPlanNum")
	private BigDecimal bagPlanNum;
	/**
	* 零件号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 容器sn
	*/
	@Column(name = "CONTAINERSN")
	@JsonProperty("containersn")
	private String containersn;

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

	public String getPackSn() {
		return this.packSn;
	}

	public void setPackSn(String packSn) {
		this.packSn = packSn;
	}

	public BigDecimal getPackNum() {
		return this.packNum;
	}

	public void setPackNum(BigDecimal packNum) {
		this.packNum = packNum;
	}

	public String getModelCode() {
		return this.modelCode;
	}

	public void setModelCode(String modelCode) {
		this.modelCode = modelCode;
	}

	public String getPackWeight() {
		return this.packWeight;
	}

	public void setPackWeight(String packWeight) {
		this.packWeight = packWeight;
	}

	public String getPackStatus() {
		return this.packStatus;
	}

	public void setPackStatus(String packStatus) {
		this.packStatus = packStatus;
	}

	public BigDecimal getPackPlanNum() {
		return this.packPlanNum;
	}

	public void setPackPlanNum(BigDecimal packPlanNum) {
		this.packPlanNum = packPlanNum;
	}

	public BigDecimal getMinPackPrintCount() {
		return this.minPackPrintCount;
	}

	public void setMinPackPrintCount(BigDecimal minPackPrintCount) {
		this.minPackPrintCount = minPackPrintCount;
	}

	public String getStation() {
		return this.station;
	}

	public void setStation(String station) {
		this.station = station;
	}

	public String getIsTailPacketPrint() {
		return this.isTailPacketPrint;
	}

	public void setIsTailPacketPrint(String isTailPacketPrint) {
		this.isTailPacketPrint = isTailPacketPrint;
	}

	public BigDecimal getBagPlanNum() {
		return this.bagPlanNum;
	}

	public void setBagPlanNum(BigDecimal bagPlanNum) {
		this.bagPlanNum = bagPlanNum;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getContainersn() {
		return this.containersn;
	}

	public void setContainersn(String containersn) {
		this.containersn = containersn;
	}


}