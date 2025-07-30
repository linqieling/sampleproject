package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_制具报废记录模型
 * @author hqj
 * 2024-02-25
 */
@Table("T_FIXTURE_SCRAP_LOG")
@DataVersion
public class FixtureScrapLog implements BaseDomain {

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
	* 制具料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 制具料号ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 制具SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 报废原因
	*/
	@Column(name = "SCRAP_REASON")
	@JsonProperty("scrapReason")
	private String scrapReason;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 报废类型 数据字典:FIXTURE_SCRAP_TYPE
	*/
	@Column(name = "SCRAP_TYPE")
	@JsonProperty("scrapType")
	private String scrapType;
	/**
	* 数据版本号
	*/
	@Column(name = "DATA_VERSION", defaultValue = "0")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* 报废时间
	*/
	@Column(name = "SCRAP_TIME")
	@JsonProperty("scrapTime")
	private Date scrapTime;
	/**
	* 制具规格
	*/
	@Column(name = "TIEM_SPE")
	@JsonProperty("tiemSpe")
	private String tiemSpe;
	/**
	* 制具名称
	*/
	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 制具类型
	*/
	@Column(name = "ITEM_TYPE")
	@JsonProperty("itemType")
	private String itemType;
	/**
	* 入库人
	*/
	@Column(name = "INSTOCK_EMP")
	@JsonProperty("instockEmp")
	private String instockEmp;
	/**
	* 入库时间
	*/
	@Column(name = "STORAGE_TIME")
	@JsonProperty("storageTime")
	private Date storageTime;
	/**
	* 报废人
	*/
	@Column(name = "SCRAP_USER")
	@JsonProperty("scrapUser")
	private String scrapUser;
	/**
	* 供应商
	*/
	@Column(name = "SUPPLIER_NAME")
	@JsonProperty("supplierName")
	private String supplierName;
	/**
	* 采购单
	*/
	@Column(name = "PO_DOC")
	@JsonProperty("poDoc")
	private String poDoc;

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

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getScrapReason() {
		return this.scrapReason;
	}

	public void setScrapReason(String scrapReason) {
		this.scrapReason = scrapReason;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getScrapType() {
		return this.scrapType;
	}

	public void setScrapType(String scrapType) {
		this.scrapType = scrapType;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}

	public Date getScrapTime() {
		return this.scrapTime;
	}

	public void setScrapTime(Date scrapTime) {
		this.scrapTime = scrapTime;
	}

	public String getTiemSpe() {
		return this.tiemSpe;
	}

	public void setTiemSpe(String tiemSpe) {
		this.tiemSpe = tiemSpe;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemType() {
		return this.itemType;
	}

	public void setItemType(String itemType) {
		this.itemType = itemType;
	}

	public String getInstockEmp() {
		return this.instockEmp;
	}

	public void setInstockEmp(String instockEmp) {
		this.instockEmp = instockEmp;
	}

	public Date getStorageTime() {
		return this.storageTime;
	}

	public void setStorageTime(Date storageTime) {
		this.storageTime = storageTime;
	}

	public String getScrapUser() {
		return this.scrapUser;
	}

	public void setScrapUser(String scrapUser) {
		this.scrapUser = scrapUser;
	}

	public String getSupplierName() {
		return this.supplierName;
	}

	public void setSupplierName(String supplierName) {
		this.supplierName = supplierName;
	}

	public String getPoDoc() {
		return this.poDoc;
	}

	public void setPoDoc(String poDoc) {
		this.poDoc = poDoc;
	}


}