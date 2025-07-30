package moredev.datacenter.production.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：解除产品关联日志表模型
 * @author zxm
 * 2024-02-25
 */
@Table("T_WIP_SN_RELATION_TEMP")
@DataVersion
public class WipSnRelationTemp implements BaseDomain {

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
	* 原关联ID
	*/
	@Column(name = "SN_RELID")
	@JsonProperty("snRelid")
	private String snRelid;
	/**
	* 制令单号
	*/
	@Column(name = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 产品SN
	*/
	@Column(name = "PRO_SN")
	@JsonProperty("proSn")
	private String proSn;
	/**
	* 关联sn数量
	*/
	@Column(name = "LINK_SN_QTY")
	@JsonProperty("linkSnQty")
	private BigDecimal linkSnQty;
	/**
	* 关联数量
	*/
	@Column(name = "LINK_QTY")
	@JsonProperty("linkQty")
	private BigDecimal linkQty;
	/**
	* 作业类型  数据字典rel_type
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
	* pcb物料sn
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* pcb  料号
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 关联工作中心
	*/
	@Column(name = "LINK_WORKSTATION")
	@JsonProperty("linkWorkstation")
	private String linkWorkstation;
	/**
	* 备注
	*/
	@Column(name = "MEMO")
	@JsonProperty("memo")
	private String memo;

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

	public String getSnRelid() {
		return this.snRelid;
	}

	public void setSnRelid(String snRelid) {
		this.snRelid = snRelid;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getProSn() {
		return this.proSn;
	}

	public void setProSn(String proSn) {
		this.proSn = proSn;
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

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getLinkWorkstation() {
		return this.linkWorkstation;
	}

	public void setLinkWorkstation(String linkWorkstation) {
		this.linkWorkstation = linkWorkstation;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}


}