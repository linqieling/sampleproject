package moredev.datacenter.quality.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：IPQC巡检检验批合格率模型
* @author nyj
* 2023-05-08
*/
@BussVirtualTable
@DataVersion
public class IpqcCheckRate   {

	/**
	* IPQC巡检单
	*/
	@BussVirtualColumn(alias = "IPQC_CHECK")
	@JsonProperty("ipqcCheck")
	private String ipqcCheck;
	/**
	* 筛选时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
	/**
	* 检验结果
	*/
	@BussVirtualColumn(alias = "REVIEW_RESULT")
	@JsonProperty("reviewResult")
	private String reviewResult;
	/**
	* 产品料号
	*/
	@BussVirtualColumn(alias = "ITEM")
	@JsonProperty("item")
	private String item;
	/**
	* 开立时间
	*/
	@BussVirtualColumn(alias = "OPEN_TIME")
	@JsonProperty("openTime")
	private Date openTime;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 区域类型
	*/
	@BussVirtualColumn(alias = "AREA_TYPE")
	@JsonProperty("areaType")
	private String areaType;
	/**
	* 巡检区域
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;

	public String getIpqcCheck() {
		return this.ipqcCheck;
	}

	public void setIpqcCheck(String ipqcCheck) {
		this.ipqcCheck = ipqcCheck;
	}

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
	}

	public String getReviewResult() {
		return this.reviewResult;
	}

	public void setReviewResult(String reviewResult) {
		this.reviewResult = reviewResult;
	}

	public String getItem() {
		return this.item;
	}

	public void setItem(String item) {
		this.item = item;
	}

	public Date getOpenTime() {
		return this.openTime;
	}

	public void setOpenTime(Date openTime) {
		this.openTime = openTime;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getAreaType() {
		return this.areaType;
	}

	public void setAreaType(String areaType) {
		this.areaType = areaType;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}


}