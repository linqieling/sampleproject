package moredev.datacenter.quality.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：IPQC不合格巡检项目分析报表模型
* @author ztf
* 2023-10-23
*/
@BussVirtualTable
@DataVersion
public class IpqcBadItem   {

	/**
	* 筛选时间
	*/
	@BussVirtualColumn(alias = "CREATE_TIME")
	@JsonProperty("createTime")
	private Date createTime;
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
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 不合格项目代码
	*/
	@BussVirtualColumn(alias = "BAD_ITEM_CODE")
	@JsonProperty("badItemCode")
	private String badItemCode;
	/**
	* 数量
	*/
	@BussVirtualColumn(alias = "BAD_ITEM_NUM")
	@JsonProperty("badItemNum")
	private BigDecimal badItemNum;

	public Date getCreateTime() {
		return this.createTime;
	}

	public void setCreateTime(Date createTime) {
		this.createTime = createTime;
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

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public String getBadItemCode() {
		return this.badItemCode;
	}

	public void setBadItemCode(String badItemCode) {
		this.badItemCode = badItemCode;
	}

	public BigDecimal getBadItemNum() {
		return this.badItemNum;
	}

	public void setBadItemNum(BigDecimal badItemNum) {
		this.badItemNum = badItemNum;
	}


}