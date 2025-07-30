package moredev.datacenter.production.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import java.util.Date;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：PM_线体直通率分析模型
 * @author crx
 * 2024-04-26
 */
@BussVirtualTable
@DataVersion
public class LineDirectRateAnaly {

	/**
	* 线体
	*/
	@BussVirtualColumn(alias = "AREA_SN")
	@JsonProperty("areaSn")
	private String areaSn;
	/**
	* 产品id
	*/
	@BussVirtualColumn(alias = "MODEL_CODE_ID")
	@JsonProperty("modelCodeId")
	private String modelCodeId;
	/**
	* 产品料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* 产品名称
	*/
	@BussVirtualColumn(alias = "MODEL_NAME")
	@JsonProperty("modelName")
	private String modelName;
	/**
	* 产品规格
	*/
	@BussVirtualColumn(alias = "MODEL_SPEC")
	@JsonProperty("modelSpec")
	private String modelSpec;
	/**
	* 组织机构
	*/
	@BussVirtualColumn(alias = "DATA_AUTH")
	@JsonProperty("dataAuth")
	private String dataAuth;
	/**
	* 合格数
	*/
	@BussVirtualColumn(alias = "OK_NUM")
	@JsonProperty("okNum")
	private BigDecimal okNum;
	/**
	* 不良数
	*/
	@BussVirtualColumn(alias = "NG_NUM")
	@JsonProperty("ngNum")
	private BigDecimal ngNum;
	/**
	* 统计数
	*/
	@BussVirtualColumn(alias = "TOTAL_NUM")
	@JsonProperty("totalNum")
	private BigDecimal totalNum;
	/**
	* 直通率
	*/
	@BussVirtualColumn(alias = "DIRECT_RATE")
	@JsonProperty("directRate")
	private BigDecimal directRate;
	/**
	* 统计日期
	*/
	@BussVirtualColumn(alias = "STATIS_DATE")
	@JsonProperty("statisDate")
	private Date statisDate;
	/**
	* STATIS_DATE_CHOOSE
	*/
	@BussVirtualColumn(alias = "STATIS_DATE_CHOOSE")
	@JsonProperty("statisDateChoose")
	private Date statisDateChoose;
	/**
	* STATIS_DATE_CHAR
	*/
	@BussVirtualColumn(alias = "STATIS_DATE_CHAR")
	@JsonProperty("statisDateChar")
	private String statisDateChar;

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

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

	public String getModelName() {
		return this.modelName;
	}

	public void setModelName(String modelName) {
		this.modelName = modelName;
	}

	public String getModelSpec() {
		return this.modelSpec;
	}

	public void setModelSpec(String modelSpec) {
		this.modelSpec = modelSpec;
	}

	public String getDataAuth() {
		return this.dataAuth;
	}

	public void setDataAuth(String dataAuth) {
		this.dataAuth = dataAuth;
	}

	public BigDecimal getOkNum() {
		return this.okNum;
	}

	public void setOkNum(BigDecimal okNum) {
		this.okNum = okNum;
	}

	public BigDecimal getNgNum() {
		return this.ngNum;
	}

	public void setNgNum(BigDecimal ngNum) {
		this.ngNum = ngNum;
	}

	public BigDecimal getTotalNum() {
		return this.totalNum;
	}

	public void setTotalNum(BigDecimal totalNum) {
		this.totalNum = totalNum;
	}

	public BigDecimal getDirectRate() {
		return this.directRate;
	}

	public void setDirectRate(BigDecimal directRate) {
		this.directRate = directRate;
	}

	public Date getStatisDate() {
		return this.statisDate;
	}

	public void setStatisDate(Date statisDate) {
		this.statisDate = statisDate;
	}

	public Date getStatisDateChoose() {
		return this.statisDateChoose;
	}

	public void setStatisDateChoose(Date statisDateChoose) {
		this.statisDateChoose = statisDateChoose;
	}

	public String getStatisDateChar() {
		return this.statisDateChar;
	}

	public void setStatisDateChar(String statisDateChar) {
		this.statisDateChar = statisDateChar;
	}


}