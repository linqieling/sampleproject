package moredev.datacenter.warehousedata.web.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;




/**
 * 库龄分析页面数据
 * @author zwn
 *2022-12-14
 */
public class GetInventoryStatisVo {
	
	/**
	* 无差异sn数
	*/
	@BussVirtualColumn(alias = "ACO_COUNT")
	@JsonProperty("acoCount")
	private String acoCount;
	
	/**
	* 总盘点sn数
	*/
	@BussVirtualColumn(alias = "TOTAL_COUNT")
	@JsonProperty("totalCount")
	private String totalCount;
	
	/**
	* 盘点时间
	*/
	@BussVirtualColumn(alias = "STATIS_DATE")
	@JsonProperty("statisDate")
	private String statisDate;
	
	/**
	* 临时时间
	*/
	@BussVirtualColumn(alias = "TEMP_DATE")
	@JsonProperty("tempDate")
	private String tempDate;
	
	
	/**
	* 目标准确率
	*/
	@BussVirtualColumn(alias = "TARGET_RATE")
	@JsonProperty("targetRate")
	private String targetRate;
	
	
	/**
	* 盘点准确率
	*/
	@BussVirtualColumn(alias = "ACCURACY_RATE")
	@JsonProperty("accuracyRate")
	private String accuracyRate;


	public String getAcoCount() {
		return acoCount;
	}


	public void setAcoCount(String acoCount) {
		this.acoCount = acoCount;
	}


	public String getTotalCount() {
		return totalCount;
	}


	public void setTotalCount(String totalCount) {
		this.totalCount = totalCount;
	}


	public String getStatisDate() {
		return statisDate;
	}


	public void setStatisDate(String statisDate) {
		this.statisDate = statisDate;
	}


	public String getTempDate() {
		return tempDate;
	}


	public void setTempDate(String tempDate) {
		this.tempDate = tempDate;
	}


	public String getTargetRate() {
		return targetRate;
	}


	public void setTargetRate(String targetRate) {
		this.targetRate = targetRate;
	}


	public String getAccuracyRate() {
		return accuracyRate;
	}


	public void setAccuracyRate(String accuracyRate) {
		this.accuracyRate = accuracyRate;
	}
	
	
	

	

}
