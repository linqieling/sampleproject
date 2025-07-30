package moredev.configinfo.ipqcinspection.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：检验单_巡检项目信息虚拟表模型
* @author psp
* 2023-10-07
*/
@BussVirtualTable
@DataVersion
public class ViewQmIpqcItem   {

	/**
	* 主键
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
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
	* 项目代码
	*/
	@BussVirtualColumn(alias = "IPQC_ITEM_CODE")
	@JsonProperty("ipqcItemCode")
	private String ipqcItemCode;
	/**
	* 项目名称
	*/
	@BussVirtualColumn(alias = "IPQC_ITEM_NAME")
	@JsonProperty("ipqcItemName")
	private String ipqcItemName;
	/**
	* 项目类型
	*/
	@BussVirtualColumn(alias = "IPQC_ITEM_TYPE")
	@JsonProperty("ipqcItemType")
	private String ipqcItemType;
	/**
	* 检验内容
	*/
	@BussVirtualColumn(alias = "TEST_CONTENT")
	@JsonProperty("testContent")
	private String testContent;
	/**
	* 值域
	*/
	@BussVirtualColumn(alias = "TEST_RANGE")
	@JsonProperty("testRange")
	private String testRange;
	/**
	* 上限值/固定值
	*/
	@BussVirtualColumn(alias = "MAX_VALUE")
	@JsonProperty("maxValue")
	private String maxValue;
	/**
	* 下限值
	*/
	@BussVirtualColumn(alias = "MIN_VALUE")
	@JsonProperty("minValue")
	private BigDecimal minValue;
	/**
	* 区域编码
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 产品料号ID
	*/
	@BussVirtualColumn(alias = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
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

	public String getIpqcItemCode() {
		return this.ipqcItemCode;
	}

	public void setIpqcItemCode(String ipqcItemCode) {
		this.ipqcItemCode = ipqcItemCode;
	}

	public String getIpqcItemName() {
		return this.ipqcItemName;
	}

	public void setIpqcItemName(String ipqcItemName) {
		this.ipqcItemName = ipqcItemName;
	}

	public String getIpqcItemType() {
		return this.ipqcItemType;
	}

	public void setIpqcItemType(String ipqcItemType) {
		this.ipqcItemType = ipqcItemType;
	}

	public String getTestContent() {
		return this.testContent;
	}

	public void setTestContent(String testContent) {
		this.testContent = testContent;
	}

	public String getTestRange() {
		return this.testRange;
	}

	public void setTestRange(String testRange) {
		this.testRange = testRange;
	}

	public String getMaxValue() {
		return this.maxValue;
	}

	public void setMaxValue(String maxValue) {
		this.maxValue = maxValue;
	}

	public BigDecimal getMinValue() {
		return this.minValue;
	}

	public void setMinValue(BigDecimal minValue) {
		this.minValue = minValue;
	}

	public String getAreaSn() {
		return this.areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}

	public String getModelCodeId() {
		return this.modelCodeId;
	}

	public void setModelCodeId(String modelCodeId) {
		this.modelCodeId = modelCodeId;
	}


}