package moredev.productionctrl.packmanage.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：配置包装容器信息树形数据虚拟表模型
* @author lgh
* 2023-08-11
*/
@BussVirtualTable
@DataVersion
public class ViewPackContainerInfoTree   {

	/**
	* 主键
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 创建人
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 部门ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 容器SN
	*/
	@BussVirtualColumn(alias = "CONTAINER_SN")
	@JsonProperty("containerSn")
	private String containerSn;
	/**
	* 父级容器SN
	*/
	@BussVirtualColumn(alias = "PARENT_SN")
	@JsonProperty("parentSn")
	private String parentSn;
	/**
	* 包装层级
	*/
	@BussVirtualColumn(alias = "PACK_LEVEL")
	@JsonProperty("packLevel")
	private String packLevel;
	/**
	* 已装数量
	*/
	@BussVirtualColumn(alias = "PACK_QTY")
	@JsonProperty("packQty")
	private BigDecimal packQty;
	/**
	* 容量
	*/
	@BussVirtualColumn(alias = "CAPACITY")
	@JsonProperty("capacity")
	private BigDecimal capacity;
	/**
	* 状态
	*/
	@BussVirtualColumn(alias = "CONTAINER_FLAG")
	@JsonProperty("containerFlag")
	private String containerFlag;
	/**
	* 工作中心SN
	*/
	@BussVirtualColumn(alias = "WORK_STATIONSN")
	@JsonProperty("workStationsn")
	private String workStationsn;
	/**
	* 产品料号ID
	*/
	@BussVirtualColumn(alias = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;
	/**
	* 制令单号
	*/
	@BussVirtualColumn(alias = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 各级节点名称
	*/
	@BussVirtualColumn(alias = "LEVEL_NAME")
	@JsonProperty("levelName")
	private String levelName;
	/**
	* 状态名
	*/
	@BussVirtualColumn(alias = "CONTAINER_FLAG_NAME")
	@JsonProperty("containerFlagName")
	private String containerFlagName;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getContainerSn() {
		return this.containerSn;
	}

	public void setContainerSn(String containerSn) {
		this.containerSn = containerSn;
	}

	public String getParentSn() {
		return this.parentSn;
	}

	public void setParentSn(String parentSn) {
		this.parentSn = parentSn;
	}

	public String getPackLevel() {
		return this.packLevel;
	}

	public void setPackLevel(String packLevel) {
		this.packLevel = packLevel;
	}

	public BigDecimal getPackQty() {
		return this.packQty;
	}

	public void setPackQty(BigDecimal packQty) {
		this.packQty = packQty;
	}

	public BigDecimal getCapacity() {
		return this.capacity;
	}

	public void setCapacity(BigDecimal capacity) {
		this.capacity = capacity;
	}

	public String getContainerFlag() {
		return this.containerFlag;
	}

	public void setContainerFlag(String containerFlag) {
		this.containerFlag = containerFlag;
	}

	public String getWorkStationsn() {
		return this.workStationsn;
	}

	public void setWorkStationsn(String workStationsn) {
		this.workStationsn = workStationsn;
	}

	public String getModelCodeId() {
		return this.modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getLevelName() {
		return this.levelName;
	}

	public void setLevelName(String levelName) {
		this.levelName = levelName;
	}

	public String getContainerFlagName() {
		return this.containerFlagName;
	}

	public void setContainerFlagName(String containerFlagName) {
		this.containerFlagName = containerFlagName;
	}


}