package moredev.datacenter.production.model.entity;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
* 描述：SMT工序测试不良统计记录虚拟表模型
* @author fjx
* 2023-07-07
*/
@BussVirtualTable
@DataVersion
public class ViewTMidGroupStatistic   {

	/**
	* 工序统计信息ID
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
	* 线别编码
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
	* 工序编码
	*/
	@BussVirtualColumn(alias = "GROUP_CODE")
	@JsonProperty("groupCode")
	private String groupCode;
	/**
	* 班别
	*/
	@BussVirtualColumn(alias = "WORK_CLASS")
	@JsonProperty("workClass")
	private String workClass;
	/**
	* 工序名称
	*/
	@BussVirtualColumn(alias = "GROUP_NAME")
	@JsonProperty("groupName")
	private String groupName;
	/**
	* 测试产品数量
	*/
	@BussVirtualColumn(alias = "TEST_QTY")
	@JsonProperty("testQty")
	private BigDecimal testQty;
	/**
	* 不合格产品数量
	*/
	@BussVirtualColumn(alias = "NG_QTY")
	@JsonProperty("ngQty")
	private BigDecimal ngQty;
	/**
	* 不合格率
	*/
	@BussVirtualColumn(alias = "NG_RATE")
	@JsonProperty("ngRate")
	private BigDecimal ngRate;
	/**
	* 测试工序编码
	*/
	@BussVirtualColumn(alias = "GROUP_CODE2")
	@JsonProperty("groupCode2")
	private String groupCode2;
	/**
	* 工作中心
	*/
	@BussVirtualColumn(alias = "WORK_STATIONSN")
	@JsonProperty("workStationsn")
	private String workStationsn;
	/**
	* 生产面别
	*/
	@BussVirtualColumn(alias = "VALUE")
	@JsonProperty("value")
	private String value;
	/**
	* 产品料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 规格信息
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;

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

	public String getGroupCode() {
		return this.groupCode;
	}

	public void setGroupCode(String groupCode) {
		this.groupCode = groupCode;
	}

	public String getWorkClass() {
		return this.workClass;
	}

	public void setWorkClass(String workClass) {
		this.workClass = workClass;
	}

	public String getGroupName() {
		return this.groupName;
	}

	public void setGroupName(String groupName) {
		this.groupName = groupName;
	}

	public BigDecimal getTestQty() {
		return this.testQty;
	}

	public void setTestQty(BigDecimal testQty) {
		this.testQty = testQty;
	}

	public BigDecimal getNgQty() {
		return this.ngQty;
	}

	public void setNgQty(BigDecimal ngQty) {
		this.ngQty = ngQty;
	}

	public BigDecimal getNgRate() {
		return this.ngRate;
	}

	public void setNgRate(BigDecimal ngRate) {
		this.ngRate = ngRate;
	}

	public String getGroupCode2() {
		return this.groupCode2;
	}

	public void setGroupCode2(String groupCode2) {
		this.groupCode2 = groupCode2;
	}

	public String getWorkStationsn() {
		return this.workStationsn;
	}

	public void setWorkStationsn(String workStationsn) {
		this.workStationsn = workStationsn;
	}

	public String getValue() {
		return this.value;
	}

	public void setValue(String value) {
		this.value = value;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}


}