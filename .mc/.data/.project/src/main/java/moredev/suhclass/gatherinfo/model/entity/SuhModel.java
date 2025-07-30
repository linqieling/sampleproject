package moredev.suhclass.gatherinfo.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：产品配置信息虚拟表模型
 * @author suh
 * 2025-01-15
 */
@BussVirtualTable
@DataVersion
public class SuhModel {

	/**
	* 产品ID
	*/
	@BussVirtualColumn(alias = "ID")
	@JsonProperty("id")
	private String id;
	/**
	* 零件号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 零件名
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 产品规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 客户料号
	*/
	@BussVirtualColumn(alias = "SUP_ITEM_CODE")
	@JsonProperty("supItemCode")
	private String supItemCode;
	/**
	* 条码规则名称
	*/
	@BussVirtualColumn(alias = "CONFIGURE_NAME")
	@JsonProperty("configureName")
	private String configureName;
	/**
	* 产品包装数
	*/
	@BussVirtualColumn(alias = "PACKAGE_TOTAL")
	@JsonProperty("packageTotal")
	private BigDecimal packageTotal;
	/**
	* 最小包装数
	*/
	@BussVirtualColumn(alias = "SMALL_PACKAGE")
	@JsonProperty("smallPackage")
	private BigDecimal smallPackage;
	/**
	* 是否气密
	*/
	@BussVirtualColumn(alias = "IS_AIRTIGHT")
	@JsonProperty("isAirtight")
	private String isAirtight;
	/**
	* 是否电测
	*/
	@BussVirtualColumn(alias = "IS_VOLTAGE")
	@JsonProperty("isVoltage")
	private String isVoltage;
	/**
	* 是否网网络分析
	*/
	@BussVirtualColumn(alias = "IS_NETWORK")
	@JsonProperty("isNetwork")
	private String isNetwork;

	public String getId() {
		return this.id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getItemCode() {
		return this.itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemName() {
		return this.itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return this.itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getSupItemCode() {
		return this.supItemCode;
	}

	public void setSupItemCode(String supItemCode) {
		this.supItemCode = supItemCode;
	}

	public String getConfigureName() {
		return this.configureName;
	}

	public void setConfigureName(String configureName) {
		this.configureName = configureName;
	}

	public BigDecimal getPackageTotal() {
		return this.packageTotal;
	}

	public void setPackageTotal(BigDecimal packageTotal) {
		this.packageTotal = packageTotal;
	}

	public BigDecimal getSmallPackage() {
		return this.smallPackage;
	}

	public void setSmallPackage(BigDecimal smallPackage) {
		this.smallPackage = smallPackage;
	}

	public String getIsAirtight() {
		return this.isAirtight;
	}

	public void setIsAirtight(String isAirtight) {
		this.isAirtight = isAirtight;
	}

	public String getIsVoltage() {
		return this.isVoltage;
	}

	public void setIsVoltage(String isVoltage) {
		this.isVoltage = isVoltage;
	}

	public String getIsNetwork() {
		return this.isNetwork;
	}

	public void setIsNetwork(String isNetwork) {
		this.isNetwork = isNetwork;
	}


}