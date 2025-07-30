package moredev.qmsinfo.qualityrestriction.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：抽样检验类型AQL值虚拟表模型
* @author hqj
* 2022-11-02
*/
@BussVirtualTable
public class ViewQmSamplingAqlVal   {

	/**
	* AQL_VALUE
	*/
	@BussVirtualColumn(alias = "AQL_VALUE")
	@JsonProperty("aqlValue")
	private BigDecimal aqlValue;
	/**
	* DATA_AUTH
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* PLAN_ID
	*/
	@BussVirtualColumn(alias = "PLAN_ID")
	@JsonProperty("planId")
	private String planId;

	public BigDecimal getAqlValue() {
		return this.aqlValue;
	}

	public void setAqlValue(BigDecimal aqlValue) {
		this.aqlValue = aqlValue;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getPlanId() {
		return this.planId;
	}

	public void setPlanId(String planId) {
		this.planId = planId;
	}


}