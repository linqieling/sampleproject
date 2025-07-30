package moredev.wmsinfo.receivemanagement.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：入库单ERP关联信息模型
 * @author yuqian
 * 2024-02-25
 */
@Table("T_WMS_RECEIVE_ERP_INFO")
@DataVersion
public class WmsReceiveErpInfo implements BaseDomain {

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
	* 入库单物料行ID
	*/
	@Column(name = "ITEM_ID")
	@JsonProperty("itemId")
	private String itemId;
	/**
	* 入库单号
	*/
	@Column(name = "RECEIVE_DOC")
	@JsonProperty("receiveDoc")
	private String receiveDoc;
	/**
	* 采购单号
	*/
	@Column(name = "PO_DOC")
	@JsonProperty("poDoc")
	private String poDoc;
	/**
	* 采购单行项目
	*/
	@Column(name = "PO_ITEM_SEQ")
	@JsonProperty("poItemSeq")
	private String poItemSeq;
	/**
	* 计划数量
	*/
	@Column(name = "PO_PLAN_NUM", defaultValue = "0")
	@JsonProperty("poPlanNum")
	private BigDecimal poPlanNum;
	/**
	* 同步数量
	*/
	@Column(name = "SYNC_NUM", defaultValue = "0")
	@JsonProperty("syncNum")
	private BigDecimal syncNum;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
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

	public String getItemId() {
		return this.itemId;
	}

	public void setItemId(String itemId) {
		this.itemId = itemId;
	}

	public String getReceiveDoc() {
		return this.receiveDoc;
	}

	public void setReceiveDoc(String receiveDoc) {
		this.receiveDoc = receiveDoc;
	}

	public String getPoDoc() {
		return this.poDoc;
	}

	public void setPoDoc(String poDoc) {
		this.poDoc = poDoc;
	}

	public String getPoItemSeq() {
		return this.poItemSeq;
	}

	public void setPoItemSeq(String poItemSeq) {
		this.poItemSeq = poItemSeq;
	}

	public BigDecimal getPoPlanNum() {
		return this.poPlanNum;
	}

	public void setPoPlanNum(BigDecimal poPlanNum) {
		this.poPlanNum = poPlanNum;
	}

	public BigDecimal getSyncNum() {
		return this.syncNum;
	}

	public void setSyncNum(BigDecimal syncNum) {
		this.syncNum = syncNum;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}