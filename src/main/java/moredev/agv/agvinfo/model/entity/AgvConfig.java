package moredev.agv.agvinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：AGV配送基础数据配置信息表模型
 * @author hqj
 * 2024-02-25
 */
@Table("T_AGV_CONFIG")
@DataVersion
public class AgvConfig implements BaseDomain {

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
	* 物料id
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 待转区（堆垛区）
	*/
	@Column(name = "STACKING_AREA")
	@JsonProperty("stackingArea")
	private String stackingArea;
	/**
	* 待转区库容
	*/
	@Column(name = "STACKING_AREA_VOLUME")
	@JsonProperty("stackingAreaVolume")
	private BigDecimal stackingAreaVolume;
	/**
	* 来料待检区
	*/
	@Column(name = "ITEM_TEST_AREA")
	@JsonProperty("itemTestArea")
	private String itemTestArea;
	/**
	* 成品待检区
	*/
	@Column(name = "PRODUCT_TEST_AREA")
	@JsonProperty("productTestArea")
	private String productTestArea;
	/**
	* 入库仓库
	*/
	@Column(name = "IN_WH_ID")
	@JsonProperty("inWhId")
	private String inWhId;
	/**
	* 配送仓库
	*/
	@Column(name = "DELIVERY_WH_ID")
	@JsonProperty("deliveryWhId")
	private String deliveryWhId;
	/**
	* 首工序容器
	*/
	@Column(name = "GROUP_CONTAINER")
	@JsonProperty("groupContainer")
	private String groupContainer;
	/**
	* 首工序容器容量
	*/
	@Column(name = "GROUP_CONTAINER_VOLUME")
	@JsonProperty("groupContainerVolume")
	private BigDecimal groupContainerVolume;
	/**
	* 是否同楼层优先配送
	*/
	@Column(name = "IS_SF_DELIVERY")
	@JsonProperty("isSfDelivery")
	private String isSfDelivery;
	/**
	* 总仓配送逻辑
	*/
	@Column(name = "STORE_DELIVERY_LOGIC")
	@JsonProperty("storeDeliveryLogic")
	private String storeDeliveryLogic;
	/**
	* 次优先入库仓
	*/
	@Column(name = "SECOND_IN_WH")
	@JsonProperty("secondInWh")
	private String secondInWh;
	/**
	* 容器料号ID
	*/
	@Column(name = "CONTAINER_CODE_ID")
	@JsonProperty("containerCodeId")
	private String containerCodeId;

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

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getStackingArea() {
		return this.stackingArea;
	}

	public void setStackingArea(String stackingArea) {
		this.stackingArea = stackingArea;
	}

	public BigDecimal getStackingAreaVolume() {
		return this.stackingAreaVolume;
	}

	public void setStackingAreaVolume(BigDecimal stackingAreaVolume) {
		this.stackingAreaVolume = stackingAreaVolume;
	}

	public String getItemTestArea() {
		return this.itemTestArea;
	}

	public void setItemTestArea(String itemTestArea) {
		this.itemTestArea = itemTestArea;
	}

	public String getProductTestArea() {
		return this.productTestArea;
	}

	public void setProductTestArea(String productTestArea) {
		this.productTestArea = productTestArea;
	}

	public String getInWhId() {
		return this.inWhId;
	}

	public void setInWhId(String inWhId) {
		this.inWhId = inWhId;
	}

	public String getDeliveryWhId() {
		return this.deliveryWhId;
	}

	public void setDeliveryWhId(String deliveryWhId) {
		this.deliveryWhId = deliveryWhId;
	}

	public String getGroupContainer() {
		return this.groupContainer;
	}

	public void setGroupContainer(String groupContainer) {
		this.groupContainer = groupContainer;
	}

	public BigDecimal getGroupContainerVolume() {
		return this.groupContainerVolume;
	}

	public void setGroupContainerVolume(BigDecimal groupContainerVolume) {
		this.groupContainerVolume = groupContainerVolume;
	}

	public String getIsSfDelivery() {
		return this.isSfDelivery;
	}

	public void setIsSfDelivery(String isSfDelivery) {
		this.isSfDelivery = isSfDelivery;
	}

	public String getStoreDeliveryLogic() {
		return this.storeDeliveryLogic;
	}

	public void setStoreDeliveryLogic(String storeDeliveryLogic) {
		this.storeDeliveryLogic = storeDeliveryLogic;
	}

	public String getSecondInWh() {
		return this.secondInWh;
	}

	public void setSecondInWh(String secondInWh) {
		this.secondInWh = secondInWh;
	}

	public String getContainerCodeId() {
		return this.containerCodeId;
	}

	public void setContainerCodeId(String containerCodeId) {
		this.containerCodeId = containerCodeId;
	}


}