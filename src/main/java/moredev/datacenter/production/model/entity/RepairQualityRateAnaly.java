package moredev.datacenter.production.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：PM_维修合格率分析模型
* @author zy
* 2023-09-05
*/
@BussVirtualTable
@DataVersion
public class RepairQualityRateAnaly   {

	/**
	* 线体
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 制令单号
	*/
	@BussVirtualColumn(alias = "MO_NUMBER")
	@JsonProperty("moNumber")
	private String moNumber;
	/**
	* 结束时间
	*/
	@BussVirtualColumn(alias = "ENDTIME")
	@JsonProperty("endtime")
	private Date endtime;
	/**
	* 开始时间
	*/
	@BussVirtualColumn(alias = "BEGINTIME")
	@JsonProperty("begintime")
	private Date begintime;

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getMoNumber() {
		return this.moNumber;
	}

	public void setMoNumber(String moNumber) {
		this.moNumber = moNumber;
	}

	public Date getEndtime() {
		return this.endtime;
	}

	public void setEndtime(Date endtime) {
		this.endtime = endtime;
	}

	public Date getBegintime() {
		return this.begintime;
	}

	public void setBegintime(Date begintime) {
		this.begintime = begintime;
	}


}