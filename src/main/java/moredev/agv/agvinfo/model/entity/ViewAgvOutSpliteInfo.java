package moredev.agv.agvinfo.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：AGV出库拆分信息虚拟表模型
* @author nyj
* 2023-07-12
*/
@BussVirtualTable
@DataVersion
public class ViewAgvOutSpliteInfo   {

	/**
	* 组织机构ID
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* 原物料SN
	*/
	@BussVirtualColumn(alias = "ITEM_SN_OLD")
	@JsonProperty("itemSnOld")
	private String itemSnOld;
	/**
	* 原物料数量
	*/
	@BussVirtualColumn(alias = "ITEM_QTY_OLD")
	@JsonProperty("itemQtyOld")
	private BigDecimal itemQtyOld;
	/**
	* 新物料SN
	*/
	@BussVirtualColumn(alias = "ITEM_SN_NEW")
	@JsonProperty("itemSnNew")
	private String itemSnNew;
	/**
	* 新物料数量
	*/
	@BussVirtualColumn(alias = "ITEM_QTY_NEW")
	@JsonProperty("itemQtyNew")
	private BigDecimal itemQtyNew;
	/**
	* 拆分数量
	*/
	@BussVirtualColumn(alias = "SPLITE_QTY")
	@JsonProperty("spliteQty")
	private BigDecimal spliteQty;
	/**
	* 物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 区域
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* NAME
	*/
	@BussVirtualColumn(alias = "NAME")
	@JsonProperty("name")
	private String name;
	/**
	* 创建时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 区域ID
	*/
	@BussVirtualColumn(alias = "WORKSTATION_ID")
	@JsonProperty("workstationId")
	private String workstationId;
	/**
	* 出库单ID
	*/
	@BussVirtualColumn(alias = "DOC_NO_ID")
	@JsonProperty("docNoId")
	private String docNoId;

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public String getItemSnOld() {
		return this.itemSnOld;
	}

	public void setItemSnOld(String itemSnOld) {
		this.itemSnOld = itemSnOld;
	}

	public BigDecimal getItemQtyOld() {
		return this.itemQtyOld;
	}

	public void setItemQtyOld(BigDecimal itemQtyOld) {
		this.itemQtyOld = itemQtyOld;
	}

	public String getItemSnNew() {
		return this.itemSnNew;
	}

	public void setItemSnNew(String itemSnNew) {
		this.itemSnNew = itemSnNew;
	}

	public BigDecimal getItemQtyNew() {
		return this.itemQtyNew;
	}

	public void setItemQtyNew(BigDecimal itemQtyNew) {
		this.itemQtyNew = itemQtyNew;
	}

	public BigDecimal getSpliteQty() {
		return this.spliteQty;
	}

	public void setSpliteQty(BigDecimal spliteQty) {
		this.spliteQty = spliteQty;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getName() {
		return this.name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getWorkstationId() {
		return this.workstationId;
	}

	public void setWorkstationId(String workstationId) {
		this.workstationId = workstationId;
	}

	public String getDocNoId() {
		return this.docNoId;
	}

	public void setDocNoId(String docNoId) {
		this.docNoId = docNoId;
	}


}