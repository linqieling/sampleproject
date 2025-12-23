package moredev.ldgclass.warehouse.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：仓库明细记录虚拟表模型
 * @author diguang.li
 * 2025-12-19
 */
@BussVirtualTable
@DataVersion
public class WmsWarehouseRecord {

	/**
	* DOC_NO
	*/
	@BussVirtualColumn(alias = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* DOC_STATUS
	*/
	@BussVirtualColumn(alias = "DOC_STATUS")
	@JsonProperty("docStatus")
	private String docStatus;
	/**
	* CREATE_TIME
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* CREATE_USER
	*/
	@BussVirtualColumn(alias = "CREATE_USER")
	@JsonProperty("createUser")
	private String createUser;
	/**
	* ITEM_CODE
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* RECEIVE_QTY
	*/
	@BussVirtualColumn(alias = "RECEIVE_QTY")
	@JsonProperty("receiveQty")
	private BigDecimal receiveQty;
	/**
	* IN_WH
	*/
	@BussVirtualColumn(alias = "IN_WH")
	@JsonProperty("inWh")
	private String inWh;
	/**
	* OUT_WH
	*/
	@BussVirtualColumn(alias = "OUT_WH")
	@JsonProperty("outWh")
	private String outWh;
	/**
	* DEPT_ID
	*/
	@BussVirtualColumn(alias = "DEPT_ID")
	@JsonProperty("deptId")
	private String deptId;
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* DOC_TYPE
	*/
	@BussVirtualColumn(alias = "DOC_TYPE")
	@JsonProperty("docType")
	private String docType;

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getDocStatus() {
		return this.docStatus;
	}

	public void setDocStatus(String docStatus) {
		this.docStatus = docStatus;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getCreateUser() {
		return this.createUser;
	}

	public void setCreateUser(String createUser) {
		this.createUser = createUser;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public BigDecimal getReceiveQty() {
		return this.receiveQty;
	}

	public void setReceiveQty(BigDecimal receiveQty) {
		this.receiveQty = receiveQty;
	}

	public String getInWh() {
		return this.inWh;
	}

	public void setInWh(String inWh) {
		this.inWh = inWh;
	}

	public String getOutWh() {
		return this.outWh;
	}

	public void setOutWh(String outWh) {
		this.outWh = outWh;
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

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDocType() {
		return this.docType;
	}

	public void setDocType(String docType) {
		this.docType = docType;
	}


}