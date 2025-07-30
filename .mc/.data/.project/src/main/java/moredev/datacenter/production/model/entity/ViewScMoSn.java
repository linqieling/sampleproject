package moredev.datacenter.production.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：制令单产品虚拟表模型
* @author cgc
* 2023-05-31
*/
@BussVirtualTable
@DataVersion
public class ViewScMoSn   {

	/**
	* 产品SN
	*/
	@BussVirtualColumn(alias = "PRO_SN")
	@JsonProperty("proSn")
	private String proSn;
	/**
	* 制令单号
	*/
	@BussVirtualColumn(alias = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 工单号
	*/
	@BussVirtualColumn(alias = "PROJECT_NO")
	@JsonProperty("projectNo")
	private String projectNo;

	public String getProSn() {
		return this.proSn;
	}

	public void setProSn(String proSn) {
		this.proSn = proSn;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public String getProjectNo() {
		return this.projectNo;
	}

	public void setProjectNo(String projectNo) {
		this.projectNo = projectNo;
	}


}