package moredev.wmsinfo.wmsmanage.stockmanagement.inventory.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：盘点单信息主表相关属性模型
 * @author wzy
 * 2024-02-25
 */
@Table("T_WMS_INVENTORY_DOC_QUERY")
@DataVersion
public class WmsInventoryDocQuery implements BaseDomain {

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
	* 盘点单号
	*/
	@Column(name = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 物料列表
	*/
	@Column(name = "ITEM_LIST")
	@JsonProperty("itemList")
	private String itemList;
	/**
	* 供应商列表
	*/
	@Column(name = "SUPPLISR_LIST")
	@JsonProperty("supplisrList")
	private String supplisrList;
	/**
	* 客户列表
	*/
	@Column(name = "CUST_LIST")
	@JsonProperty("custList")
	private String custList;
	/**
	* 仓库列表
	*/
	@Column(name = "WH_LIST")
	@JsonProperty("whList")
	private String whList;
	/**
	* 库区列表
	*/
	@Column(name = "DISTRICT_LIST")
	@JsonProperty("districtList")
	private String districtList;
	/**
	* 库位列表
	*/
	@Column(name = "STORAGE_LIST")
	@JsonProperty("storageList")
	private String storageList;
	/**
	* 库管员
	*/
	@Column(name = "STORE_LIST")
	@JsonProperty("storeList")
	private String storeList;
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

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getItemList() {
		return this.itemList;
	}

	public void setItemList(String itemList) {
		this.itemList = itemList;
	}

	public String getSupplisrList() {
		return this.supplisrList;
	}

	public void setSupplisrList(String supplisrList) {
		this.supplisrList = supplisrList;
	}

	public String getCustList() {
		return this.custList;
	}

	public void setCustList(String custList) {
		this.custList = custList;
	}

	public String getWhList() {
		return this.whList;
	}

	public void setWhList(String whList) {
		this.whList = whList;
	}

	public String getDistrictList() {
		return this.districtList;
	}

	public void setDistrictList(String districtList) {
		this.districtList = districtList;
	}

	public String getStorageList() {
		return this.storageList;
	}

	public void setStorageList(String storageList) {
		this.storageList = storageList;
	}

	public String getStoreList() {
		return this.storeList;
	}

	public void setStoreList(String storeList) {
		this.storeList = storeList;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}