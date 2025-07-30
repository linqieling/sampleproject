package com.more.buss.db.wmsinfo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.buss.orm.model.BaseDomain;
import java.util.Date;
import com.more.fw.api.orm.annotation.Column;

/**
 * 描述：PM_仓库物料冻结信息表模型
 * @author wy
 * 2024-02-25
 */
@Table("T_WMS_FREEZE_INFO")
@DataVersion
public class WmsFreezeInfo implements BaseDomain {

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
	* 冻结前产品状态
	*/
	@Column(name = "ERROR_FLAG")
	@JsonProperty("errorFlag")
	private String errorFlag;
	/**
	* 冻结操作员
	*/
	@Column(name = "FREEZE_EMP")
	@JsonProperty("freezeEmp")
	private String freezeEmp;
	/**
	* 冻结状态
	*/
	@Column(name = "FREEZE_FLAG")
	@JsonProperty("freezeFlag")
	private String freezeFlag;
	/**
	* 冻结说明
	*/
	@Column(name = "FREEZE_MEMO")
	@JsonProperty("freezeMemo")
	private String freezeMemo;
	/**
	* 冻结时间
	*/
	@Column(name = "FREEZE_TIME")
	@JsonProperty("freezeTime")
	private Date freezeTime;
	/**
	* 物料料号
	*/
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料数量
	*/
	@Column(name = "ITEM_NUM")
	@JsonProperty("itemNum")
	private BigDecimal itemNum;
	/**
	* 物料SN
	*/
	@Column(name = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 批次
	*/
	@Column(name = "LOT")
	@JsonProperty("lot")
	private String lot;
	/**
	* 解冻操作员
	*/
	@Column(name = "THAW_EMP")
	@JsonProperty("thawEmp")
	private String thawEmp;
	/**
	* 解冻说明
	*/
	@Column(name = "THAW_MEMO")
	@JsonProperty("thawMemo")
	private String thawMemo;
	/**
	* 解冻时间
	*/
	@Column(name = "THAW_TIME")
	@JsonProperty("thawTime")
	private Date thawTime;
	/**
	* 关联单号
	*/
	@Column(name = "CONNECT_DOC")
	@JsonProperty("connectDoc")
	private String connectDoc;
	/**
	* 检验单号
	*/
	@Column(name = "INSPECT_SN")
	@JsonProperty("inspectSn")
	private String inspectSn;
	/**
	* 生产日期
	*/
	@Column(name = "PRODUCE_DATE")
	@JsonProperty("produceDate")
	private Date produceDate;
	/**
	* 入库日期
	*/
	@Column(name = "RECEIVE_DATE")
	@JsonProperty("receiveDate")
	private Date receiveDate;
	/**
	* 客户ID
	*/
	@Column(name = "CUST_ID")
	@JsonProperty("custId")
	private String custId;
	/**
	* 供应商ID
	*/
	@Column(name = "SUPPLIER_ID")
	@JsonProperty("supplierId")
	private String supplierId;
	/**
	* 物料ID
	*/
	@Column(name = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 仓库ID
	*/
	@Column(name = "WH_ID")
	@JsonProperty("whId")
	private String whId;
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

	public String getErrorFlag() {
		return this.errorFlag;
	}

	public void setErrorFlag(String errorFlag) {
		this.errorFlag = errorFlag;
	}

	public String getFreezeEmp() {
		return this.freezeEmp;
	}

	public void setFreezeEmp(String freezeEmp) {
		this.freezeEmp = freezeEmp;
	}

	public String getFreezeFlag() {
		return this.freezeFlag;
	}

	public void setFreezeFlag(String freezeFlag) {
		this.freezeFlag = freezeFlag;
	}

	public String getFreezeMemo() {
		return this.freezeMemo;
	}

	public void setFreezeMemo(String freezeMemo) {
		this.freezeMemo = freezeMemo;
	}

	public Date getFreezeTime() {
		return this.freezeTime;
	}

	public void setFreezeTime(Date freezeTime) {
		this.freezeTime = freezeTime;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public BigDecimal getItemNum() {
		return this.itemNum;
	}

	public void setItemNum(BigDecimal itemNum) {
		this.itemNum = itemNum;
	}

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public String getLot() {
		return this.lot;
	}

	public void setLot(String lot) {
		this.lot = lot;
	}

	public String getThawEmp() {
		return this.thawEmp;
	}

	public void setThawEmp(String thawEmp) {
		this.thawEmp = thawEmp;
	}

	public String getThawMemo() {
		return this.thawMemo;
	}

	public void setThawMemo(String thawMemo) {
		this.thawMemo = thawMemo;
	}

	public Date getThawTime() {
		return this.thawTime;
	}

	public void setThawTime(Date thawTime) {
		this.thawTime = thawTime;
	}

	public String getConnectDoc() {
		return this.connectDoc;
	}

	public void setConnectDoc(String connectDoc) {
		this.connectDoc = connectDoc;
	}

	public String getInspectSn() {
		return this.inspectSn;
	}

	public void setInspectSn(String inspectSn) {
		this.inspectSn = inspectSn;
	}

	public Date getProduceDate() {
		return this.produceDate;
	}

	public void setProduceDate(Date produceDate) {
		this.produceDate = produceDate;
	}

	public Date getReceiveDate() {
		return this.receiveDate;
	}

	public void setReceiveDate(Date receiveDate) {
		this.receiveDate = receiveDate;
	}

	public String getCustId() {
		return this.custId;
	}

	public void setCustId(String custId) {
		this.custId = custId;
	}

	public String getSupplierId() {
		return this.supplierId;
	}

	public void setSupplierId(String supplierId) {
		this.supplierId = supplierId;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getWhId() {
		return this.whId;
	}

	public void setWhId(String whId) {
		this.whId = whId;
	}

	public Long getDataVersion() {
		return this.dataVersion;
	}

	public void setDataVersion(Long dataVersion) {
		this.dataVersion = dataVersion;
	}


}