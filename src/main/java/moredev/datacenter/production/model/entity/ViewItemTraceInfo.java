package moredev.datacenter.production.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：物料损耗率信息虚拟表模型
 * @author crx
 * 2024-08-05
 */
@BussVirtualTable
@DataVersion
public class ViewItemTraceInfo {

	/**
	* 制令单ID
	*/
	@BussVirtualColumn(alias = "DATAID")
	@JsonProperty("dataid")
	private String dataid;
	/**
	* 物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 计划数量
	*/
	@BussVirtualColumn(alias = "PLAN_QTY")
	@JsonProperty("planQty")
	private BigDecimal planQty;
	/**
	* 物料ID
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 制令单号
	*/
	@BussVirtualColumn(alias = "CONNECT_DOC")
	@JsonProperty("connectDoc")
	private String connectDoc;
	/**
	* 物料名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 物料规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 实际发料数
	*/
	@BussVirtualColumn(alias = "STOREISSUECOUNT")
	@JsonProperty("storeissuecount")
	private BigDecimal storeissuecount;
	/**
	* 实际剩余数量
	*/
	@BussVirtualColumn(alias = "RESIDUECOUNT")
	@JsonProperty("residuecount")
	private BigDecimal residuecount;
	/**
	* 退料时间
	*/
	@BussVirtualColumn(alias = "RECEIVE_DATE")
	@JsonProperty("receiveDate")
	private Date receiveDate;
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 物料理论用量
	*/
	@BussVirtualColumn(alias = "THEORYCOUNT")
	@JsonProperty("theorycount")
	private BigDecimal theorycount;
	/**
	* 损耗率
	*/
	@BussVirtualColumn(alias = "WASTAGERATE")
	@JsonProperty("wastagerate")
	private String wastagerate;
	/**
	* 生产面别
	*/
	@BussVirtualColumn(alias = "VALUE")
	@JsonProperty("value")
	private String value;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATAAUTHNAME")
	@JsonProperty("dataauthname")
	private String dataauthname;
	/**
	* 线体
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;

	public String getDataid() {
		return this.dataid;
	}

	public void setDataid(String dataid) {
		this.dataid = dataid;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public BigDecimal getPlanQty() {
		return this.planQty;
	}

	public void setPlanQty(BigDecimal planQty) {
		this.planQty = planQty;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
	}

	public String getConnectDoc() {
		return this.connectDoc;
	}

	public void setConnectDoc(String connectDoc) {
		this.connectDoc = connectDoc;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public BigDecimal getStoreissuecount() {
		return this.storeissuecount;
	}

	public void setStoreissuecount(BigDecimal storeissuecount) {
		this.storeissuecount = storeissuecount;
	}

	public BigDecimal getResiduecount() {
		return this.residuecount;
	}

	public void setResiduecount(BigDecimal residuecount) {
		this.residuecount = residuecount;
	}

	public Date getReceiveDate() {
		return this.receiveDate;
	}

	public void setReceiveDate(Date receiveDate) {
		this.receiveDate = receiveDate;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public BigDecimal getTheorycount() {
		return this.theorycount;
	}

	public void setTheorycount(BigDecimal theorycount) {
		this.theorycount = theorycount;
	}

	public String getWastagerate() {
		return this.wastagerate;
	}

	public void setWastagerate(String wastagerate) {
		this.wastagerate = wastagerate;
	}

	public String getValue() {
		return this.value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getDataauthname() {
		return this.dataauthname;
	}

	public void setDataauthname(String dataauthname) {
		this.dataauthname = dataauthname;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}


}