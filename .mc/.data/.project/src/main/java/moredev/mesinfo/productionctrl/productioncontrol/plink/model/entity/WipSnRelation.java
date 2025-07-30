package moredev.mesinfo.productionctrl.productioncontrol.plink.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_产品组别关联表模型
 * @author ztf
 * 2024-02-25
 */
@Table("T_WIP_SN_RELATION")
@DataVersion
public class WipSnRelation implements BaseDomain {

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
	* PCB料号ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 制令单号
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 作业类型（数据字典：REL_TYPE）
	*/
	@Column(name = "REL_TYPE")
	@JsonProperty("relType")
	private String relType;
	/**
	* 关联时间
	*/
	@Column(name = "REL_TIME")
	@JsonProperty("relTime")
	private Date relTime;
	/**
	* 关联操作员
	*/
	@Column(name = "REL_USER")
	@JsonProperty("relUser")
	private String relUser;
	/**
	* 关联SN数量
	*/
	@Column(name = "LINK_SN_QTY")
	@JsonProperty("linkSnQty")
	private BigDecimal linkSnQty;
	/**
	* 关联产品数量
	*/
	@Column(name = "LINK_QTY")
	@JsonProperty("linkQty")
	private BigDecimal linkQty;
	/**
	* 分板标识（Y/N）
	*/
	@Column(name = "IS_SPLIT")
	@JsonProperty("isSplit")
	private String isSplit;
	/**
	* 分板时间
	*/
	@Column(name = "SPLIT_TIME")
	@JsonProperty("splitTime")
	private Date splitTime;
	/**
	* 分板操作员
	*/
	@Column(name = "SPLIT_USER")
	@JsonProperty("splitUser")
	private String splitUser;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 关联工作中心
	*/
	@Column(name = "LINK_WORKSTATION")
	@JsonProperty("linkWorkstation")
	private String linkWorkstation;
	/**
	* 分板工作中心
	*/
	@Column(name = "SPLIT_WORKSTATION")
	@JsonProperty("splitWorkstation")
	private String splitWorkstation;
	/**
	* 板边条码
	*/
	@Column(name = "PANEL_SN")
	@JsonProperty("panelSn")
	private String panelSn;
	/**
	* PCB物料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_ID")
	@JsonProperty("itemId")
	private String itemId;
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

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getRelType() {
		return this.relType;
	}

	public void setRelType(String relType) {
		this.relType = relType;
	}

	public Date getRelTime() {
		return this.relTime;
	}

	public void setRelTime(Date relTime) {
		this.relTime = relTime;
	}

	public String getRelUser() {
		return this.relUser;
	}

	public void setRelUser(String relUser) {
		this.relUser = relUser;
	}

	public BigDecimal getLinkSnQty() {
		return this.linkSnQty;
	}

	public void setLinkSnQty(BigDecimal linkSnQty) {
		this.linkSnQty = linkSnQty;
	}

	public BigDecimal getLinkQty() {
		return this.linkQty;
	}

	public void setLinkQty(BigDecimal linkQty) {
		this.linkQty = linkQty;
	}

	public String getIsSplit() {
		return this.isSplit;
	}

	public void setIsSplit(String isSplit) {
		this.isSplit = isSplit;
	}

	public Date getSplitTime() {
		return this.splitTime;
	}

	public void setSplitTime(Date splitTime) {
		this.splitTime = splitTime;
	}

	public String getSplitUser() {
		return this.splitUser;
	}

	public void setSplitUser(String splitUser) {
		this.splitUser = splitUser;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getLinkWorkstation() {
		return this.linkWorkstation;
	}

	public void setLinkWorkstation(String linkWorkstation) {
		this.linkWorkstation = linkWorkstation;
	}

	public String getSplitWorkstation() {
		return this.splitWorkstation;
	}

	public void setSplitWorkstation(String splitWorkstation) {
		this.splitWorkstation = splitWorkstation;
	}

	public String getPanelSn() {
		return this.panelSn;
	}

	public void setPanelSn(String panelSn) {
		this.panelSn = panelSn;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getItemId() {
		return this.itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}