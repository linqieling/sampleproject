package moredev.defaultmodule.configurationcenter.materiel.productbom.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualTable;
import com.more.fw.api.orm.annotation.DataVersion;

import java.math.BigDecimal;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 描述：产品BOM详情虚拟表模型
 * @author zy
 * 2023-12-12
 */
@BussVirtualTable
@DataVersion
public class ViewCoBomDetail {

	/**
	* SPU_ID
	*/
	@BussVirtualColumn(alias = "SPU_ID")
	@JsonProperty("spuId")
	private String spuId;
	/**
	* 主表ID
	*/
	@BussVirtualColumn(alias = "BOM_ID")
	@JsonProperty("bomId")
	private String bomId;
	/**
	* 用料阶别
	*/
	@BussVirtualColumn(alias = "PRODUCT_STEP")
	@JsonProperty("productStep")
	private String productStep;
	/**
	* 物料用量
	*/
	@BussVirtualColumn(alias = "ITEM_QTY")
	@JsonProperty("itemQty")
	private BigDecimal itemQty;
	/**
	* 物料ID
	*/
	@BussVirtualColumn(alias = "ITEM_CODE_ID")
	@JsonProperty("itemCodeId")
	private String itemCodeId;
	/**
	* 物料料号
	*/
	@BussVirtualColumn(alias = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	/**
	* 物料名称
	*/
	@BussVirtualColumn(alias = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;
	/**
	* 物料规格
	*/
	@BussVirtualColumn(alias = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	/**
	* 版本
	*/
	@BussVirtualColumn(alias = "VERSION")
	@JsonProperty("version")
	private String version;
	/**
	* 总点数
	*/
	@BussVirtualColumn(alias = "POINT_QTY")
	@JsonProperty("pointQty")
	private BigDecimal pointQty;
	/**
	* 总点位
	*/
	@BussVirtualColumn(alias = "POINT_LOCATION")
	@JsonProperty("pointLocation")
	private String pointLocation;
	/**
	* 正面用量
	*/
	@BussVirtualColumn(alias = "TOP_POINT_QTY")
	@JsonProperty("topPointQty")
	private BigDecimal topPointQty;
	/**
	* 正面点位
	*/
	@BussVirtualColumn(alias = "TOP_LOCATION")
	@JsonProperty("topLocation")
	private String topLocation;
	/**
	* 反面用量
	*/
	@BussVirtualColumn(alias = "BOT_POINT_QTY")
	@JsonProperty("botPointQty")
	private BigDecimal botPointQty;
	/**
	* 反面点位
	*/
	@BussVirtualColumn(alias = "BOT_LOCATION")
	@JsonProperty("botLocation")
	private String botLocation;
	/**
	* 主键ID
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

	public String getSpuId() {
		return this.spuId;
	}

	public void setSpuId(String spuId) {
		this.spuId = spuId;
	}

	public String getBomId() {
		return this.bomId;
	}

	public void setBomId(String bomId) {
		this.bomId = bomId;
	}

	public String getProductStep() {
		return this.productStep;
	}

	public void setProductStep(String productStep) {
		this.productStep = productStep;
	}

	public BigDecimal getItemQty() {
		return this.itemQty;
	}

	public void setItemQty(BigDecimal itemQty) {
		this.itemQty = itemQty;
	}

	public String getItemCodeId() {
		return this.itemCodeId;
	}

	public void setItemCodeId(String itemCodeId) {
		this.itemCodeId = itemCodeId;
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

	public String getVersion() {
		return this.version;
	}

	public void setVersion(String version) {
		this.version = version;
	}

	public BigDecimal getPointQty() {
		return this.pointQty;
	}

	public void setPointQty(BigDecimal pointQty) {
		this.pointQty = pointQty;
	}

	public String getPointLocation() {
		return this.pointLocation;
	}

	public void setPointLocation(String pointLocation) {
		this.pointLocation = pointLocation;
	}

	public BigDecimal getTopPointQty() {
		return this.topPointQty;
	}

	public void setTopPointQty(BigDecimal topPointQty) {
		this.topPointQty = topPointQty;
	}

	public String getTopLocation() {
		return this.topLocation;
	}

	public void setTopLocation(String topLocation) {
		this.topLocation = topLocation;
	}

	public BigDecimal getBotPointQty() {
		return this.botPointQty;
	}

	public void setBotPointQty(BigDecimal botPointQty) {
		this.botPointQty = botPointQty;
	}

	public String getBotLocation() {
		return this.botLocation;
	}

	public void setBotLocation(String botLocation) {
		this.botLocation = botLocation;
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


}