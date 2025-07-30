package moredev.wmsinfo.retrievalmanagement.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：JIT备料配置虚拟表勿动模型
* @author chs
* 2023-04-06
*/
@BussVirtualTable
@DataVersion
public class ViewWmsOutMoConfig   {

	/**
	* 生产阶别
	*/
	@BussVirtualColumn(alias = "VALUE")
	@JsonProperty("value")
	private String value;
	/**
	* 生产阶别编码
	*/
	@BussVirtualColumn(alias = "CODE")
	@JsonProperty("code")
	private String code;
	/**
	* 组织机构名称
	*/
	@BussVirtualColumn(alias = "DATA_AUTH_NAME")
	@JsonProperty("dataAuthName")
	private String dataAuthName;
	/**
	* ID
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
	* 生产阶别值
	*/
	@BussVirtualColumn(alias = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	* 是否开启时序备料
	*/
	@BussVirtualColumn(alias = "IS_OPEN")
	@JsonProperty("isOpen")
	private String isOpen;
	/**
	* 是否全部制令单自动生成领料单
	*/
	@BussVirtualColumn(alias = "IS_AUTO")
	@JsonProperty("isAuto")
	private String isAuto;
	/**
	* 备料间隔
	*/
	@BussVirtualColumn(alias = "PREPARE_INTERVAL")
	@JsonProperty("prepareInterval")
	private BigDecimal prepareInterval;
	/**
	* 备料提前期
	*/
	@BussVirtualColumn(alias = "ADVANCE_TIME")
	@JsonProperty("advanceTime")
	private BigDecimal advanceTime;

	public String getValue() {
		return this.value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getCode() {
		return this.code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public String getDataAuthName() {
		return this.dataAuthName;
	}

	public void setDataAuthName(String dataAuthName) {
		this.dataAuthName = dataAuthName;
	}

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

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public String getIsOpen() {
		return this.isOpen;
	}

	public void setIsOpen(String isOpen) {
		this.isOpen = isOpen;
	}

	public String getIsAuto() {
		return this.isAuto;
	}

	public void setIsAuto(String isAuto) {
		this.isAuto = isAuto;
	}

	public BigDecimal getPrepareInterval() {
		return this.prepareInterval;
	}

	public void setPrepareInterval(BigDecimal prepareInterval) {
		this.prepareInterval = prepareInterval;
	}

	public BigDecimal getAdvanceTime() {
		return this.advanceTime;
	}

	public void setAdvanceTime(BigDecimal advanceTime) {
		this.advanceTime = advanceTime;
	}


}