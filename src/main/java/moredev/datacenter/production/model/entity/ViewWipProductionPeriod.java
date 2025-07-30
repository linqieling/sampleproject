package moredev.datacenter.production.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：PM_车间生产时段虚拟表模型
* @author wxy
* 2023-04-25
*/
@BussVirtualTable
@DataVersion
public class ViewWipProductionPeriod   {

	/**
	* 时间范围
	*/
	@BussVirtualColumn(alias = "TIME")
	@JsonProperty("time")
	private String time;
	/**
	* 车间ID
	*/
	@BussVirtualColumn(alias = "AREA_ID")
	@JsonProperty("areaId")
	private String areaId;
	/**
	* 车间名称
	*/
	@BussVirtualColumn(alias = "AREA_NAME")
	@JsonProperty("areaName")
	private String areaName;
	/**
	* 组织机构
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
	* 投入数量
	*/
	@BussVirtualColumn(alias = "INPUT_QTY")
	@JsonProperty("inputQty")
	private String inputQty;
	/**
	* 产出数量
	*/
	@BussVirtualColumn(alias = "OUTPUT_QTY")
	@JsonProperty("outputQty")
	private String outputQty;
	/**
	* 计划数量
	*/
	@BussVirtualColumn(alias = "PLAN_QTY")
	@JsonProperty("planQty")
	private String planQty;
	/**
	* 报废数量
	*/
	@BussVirtualColumn(alias = "SCRAP_QTY")
	@JsonProperty("scrapQty")
	private String scrapQty;
	/**
	* 时间维度
	*/
	@BussVirtualColumn(alias = "DATE_TPYE")
	@JsonProperty("dateTpye")
	private String dateTpye;

	public String getTime() {
		return this.time;
	}

	public void setTime(String time) {
		this.time = time;
	}

	public String getAreaId() {
		return this.areaId;
	}

	public void setAreaId(String areaId) {
		this.areaId = areaId;
	}

	public String getAreaName() {
		return this.areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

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

	public String getInputQty() {
		return this.inputQty;
	}

	public void setInputQty(String inputQty) {
		this.inputQty = inputQty;
	}

	public String getOutputQty() {
		return this.outputQty;
	}

	public void setOutputQty(String outputQty) {
		this.outputQty = outputQty;
	}

	public String getPlanQty() {
		return this.planQty;
	}

	public void setPlanQty(String planQty) {
		this.planQty = planQty;
	}

	public String getScrapQty() {
		return this.scrapQty;
	}

	public void setScrapQty(String scrapQty) {
		this.scrapQty = scrapQty;
	}

	public String getDateTpye() {
		return this.dateTpye;
	}

	public void setDateTpye(String dateTpye) {
		this.dateTpye = dateTpye;
	}


}