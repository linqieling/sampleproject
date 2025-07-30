package moredev.datacenter.logistics.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.lang.Long;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：PM_物料追溯模型
* @author cgc
* 2023-05-31
*/
@BussVirtualTable
@DataVersion
public class SnLogReport   {

	/**
	* 物料SN
	*/
	@BussVirtualColumn(alias = "ITEM_SN")
	@JsonProperty("itemSn")
	private String itemSn;
	/**
	* 物料数量
	*/
	@BussVirtualColumn(alias = "ITEM_QTY")
	@JsonProperty("itemQty")
	private BigDecimal itemQty;
	/**
	* 物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 作业代码
	*/
	@BussVirtualColumn(alias = "OPERATE_CODE")
	@JsonProperty("operateCode")
	private String operateCode;
	/**
	* 作业类型
	*/
	@BussVirtualColumn(alias = "OPERATE_TYPE")
	@JsonProperty("operateType")
	private String operateType;
	/**
	* 单据类型
	*/
	@BussVirtualColumn(alias = "DOC_TYPE")
	@JsonProperty("docType")
	private String docType;
	/**
	* 作业员名字
	*/
	@BussVirtualColumn(alias = "EMP_NAME")
	@JsonProperty("empName")
	private String empName;
	/**
	* 文本
	*/
	@BussVirtualColumn(alias = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 备注
	*/
	@BussVirtualColumn(alias = "MEMO")
	@JsonProperty("memo")
	private String memo;
	/**
	* 主键
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 部门
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* 创建人
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* 创建时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 修改人
	*/
	@BussVirtualColumn(alias = "EDIT_USER")
	@JsonProperty("editUser")
	private String editUser;
	/**
	* 修改时间
	*/
	@BussVirtualColumn(alias = "EDIT_TIME")
	@JsonProperty("editTime")
	private Date editTime;
	/**
	* 作业区域
	*/
	@BussVirtualColumn(alias = "OPERATE_AREA")
	@JsonProperty("operateArea")
	private String operateArea;
	/**
	* 作业设备IP
	*/
	@BussVirtualColumn(alias = "DEVICE_IP")
	@JsonProperty("deviceIp")
	private String deviceIp;
	/**
	* 物料状态
	*/
	@BussVirtualColumn(alias = "ITEM_STATUS")
	@JsonProperty("itemStatus")
	private String itemStatus;
	/**
	* 品质状态
	*/
	@BussVirtualColumn(alias = "QM_STATUS")
	@JsonProperty("qmStatus")
	private String qmStatus;
	/**
	* MSD状态
	*/
	@BussVirtualColumn(alias = "MSD_STATUS")
	@JsonProperty("msdStatus")
	private String msdStatus;
	/**
	* 作业子区域
	*/
	@BussVirtualColumn(alias = "OPERATE_SUB_AREA")
	@JsonProperty("operateSubArea")
	private String operateSubArea;
	/**
	* 组织属性
	*/
	@BussVirtualColumn(alias = "STOCK_AUTH")
	@JsonProperty("stockAuth")
	private String stockAuth;
	/**
	* ITEM_ID
	*/
	@BussVirtualColumn(alias = "ITEM_ID")
	@JsonProperty("itemId")
	private String itemId;
	/**
	* DATA_VERSION
	*/
	@BussVirtualColumn(alias = "DATA_VERSION")
	@JsonProperty("dataVersion")
	private Long dataVersion;
	/**
	* ITEM_CODE_ID
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* TYPE_NAME
	*/
	@BussVirtualColumn(alias = "TYPE_NAME")
	@JsonProperty("typeName")
	private String typeName;

	public String getItemSn() {
		return this.itemSn;
	}

	public void setItemSn(String itemSn) {
		this.itemSn = itemSn;
	}

	public BigDecimal getItemQty() {
		return this.itemQty;
	}

	public void setItemQty(BigDecimal itemQty) {
		this.itemQty = itemQty;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getOperateCode() {
		return this.operateCode;
	}

	public void setOperateCode(String operateCode) {
		this.operateCode = operateCode;
	}

	public String getOperateType() {
		return this.operateType;
	}

	public void setOperateType(String operateType) {
		this.operateType = operateType;
	}

	public String getDocType() {
		return this.docType;
	}

	public void setDocType(String docType) {
		this.docType = docType;
	}

	public String getEmpName() {
		return this.empName;
	}

	public void setEmpName(String empName) {
		this.empName = empName;
	}

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getMemo() {
		return this.memo;
	}

	public void setMemo(String memo) {
		this.memo = memo;
	}

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDeptId() {
		return this.deptId;
	}

	public void setDeptId(String deptId) {
		this.deptId = deptId;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getEditUser() {
		return this.editUser;
	}

	public void setEditUser(String editUser) {
		this.editUser = editUser;
	}

	public Date getEditTime() {
		return this.editTime;
	}

	public void setEditTime(Date editTime) {
		this.editTime = editTime;
	}

	public String getOperateArea() {
		return this.operateArea;
	}

	public void setOperateArea(String operateArea) {
		this.operateArea = operateArea;
	}

	public String getDeviceIp() {
		return this.deviceIp;
	}

	public void setDeviceIp(String deviceIp) {
		this.deviceIp = deviceIp;
	}

	public String getItemStatus() {
		return this.itemStatus;
	}

	public void setItemStatus(String itemStatus) {
		this.itemStatus = itemStatus;
	}

	public String getQmStatus() {
		return this.qmStatus;
	}

	public void setQmStatus(String qmStatus) {
		this.qmStatus = qmStatus;
	}

	public String getMsdStatus() {
		return this.msdStatus;
	}

	public void setMsdStatus(String msdStatus) {
		this.msdStatus = msdStatus;
	}

	public String getOperateSubArea() {
		return this.operateSubArea;
	}

	public void setOperateSubArea(String operateSubArea) {
		this.operateSubArea = operateSubArea;
	}

	public String getStockAuth() {
		return this.stockAuth;
	}

	public void setStockAuth(String stockAuth) {
		this.stockAuth = stockAuth;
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

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getTypeName() {
		return this.typeName;
	}

	public void setTypeName(String typeName) {
		this.typeName = typeName;
	}


}