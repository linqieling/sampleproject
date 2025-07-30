package moredev.systemmodel.datacollection.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：单据物料信息虚拟表模型
* @author chs
* 2023-04-06
*/
@BussVirtualTable
@DataVersion
public class ViewWmsDocItem   {

	/**
	* ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 单号
	*/
	@BussVirtualColumn(alias = "DOC_NO")
	@JsonProperty("docNo")
	private String docNo;
	/**
	* 物料俩号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 状态字典
	*/
	@BussVirtualColumn(alias = "STATUS")
	@JsonProperty("status")
	private String status;
	/**
	* 计划数量
	*/
	@BussVirtualColumn(alias = "PLAN_QTY")
	@JsonProperty("planQty")
	private BigDecimal planQty;
	/**
	* 收发数量
	*/
	@BussVirtualColumn(alias = "INOUT_QTY")
	@JsonProperty("inoutQty")
	private BigDecimal inoutQty;
	/**
	* 交接数量
	*/
	@BussVirtualColumn(alias = "HANDOVER_QTY")
	@JsonProperty("handoverQty")
	private BigDecimal handoverQty;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "AUTHNAME")
	@JsonProperty("authname")
	private String authname;
	/**
	* 状态值
	*/
	@BussVirtualColumn(alias = "VALUE")
	@JsonProperty("value")
	private String value;
	/**
	* 单据类型
	*/
	@BussVirtualColumn(alias = "DOC_TYPE")
	@JsonProperty("docType")
	private String docType;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getDocNo() {
		return this.docNo;
	}

	public void setDocNo(String docNo) {
		this.docNo = docNo;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getStatus() {
		return this.status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public BigDecimal getPlanQty() {
		return this.planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
	}

	public BigDecimal getInoutQty() {
		return this.inoutQty;
	}

	public void setInoutQty(BigDecimal inoutQty) {
		this.inoutQty = inoutQty;
	}

	public BigDecimal getHandoverQty() {
		return this.handoverQty;
	}

	public void setHandoverQty(BigDecimal handoverQty) {
		this.handoverQty = handoverQty;
	}

	public String getAuthname() {
		return this.authname;
	}

	public void setAuthname(String authname) {
		this.authname = authname;
	}

	public String getValue() {
		return this.value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getDocType() {
		return this.docType;
	}

	public void setDocType(String docType) {
		this.docType = docType;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}


}