package moredev.datacenter.production.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：维修人员工作量统计虚拟表模型
* @author cgc
* 2023-04-10
*/
@BussVirtualTable
@DataVersion
public class ViewMaintenanceWorkload   {

	/**
	* 组织机构id
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* 产品料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 维修人
	*/
	@BussVirtualColumn(alias = "REPAIR_USER")
	@JsonProperty("repairUser")
	private String repairUser;
	/**
	* 维修结果
	*/
	@BussVirtualColumn(alias = "REPAIR_RESULT")
	@JsonProperty("repairResult")
	private String repairResult;
	/**
	* 维修总数量
	*/
	@BussVirtualColumn(alias = "REPAIRCOUNT")
	@JsonProperty("repaircount")
	private BigDecimal repaircount;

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

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getRepairUser() {
		return this.repairUser;
	}

	public void setRepairUser(String repairUser) {
		this.repairUser = repairUser;
	}

	public String getRepairResult() {
		return this.repairResult;
	}

	public void setRepairResult(String repairResult) {
		this.repairResult = repairResult;
	}

	public BigDecimal getRepaircount() {
		return this.repaircount;
	}

	public void setRepaircount(BigDecimal repaircount) {
		this.repaircount = repaircount;
	}


}