package com.more.buss.db.wms.scrap.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.buss.db.wms.scrap.ScrapDetail;
import com.more.fw.api.orm.annotation.Column;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年12月21日 下午5:42:20
 */
public class ScrapDetailVo extends ScrapDetail {

	/**
	 * 仓库名称
	 */
	@Column(name = "AREA_NAME")
	@JsonProperty("wmsArea#areaName")
	private String areaName;

	/**
	 * 物料料号
	 */
	@Column(name = "ITEM_CODE")
	@JsonProperty("coItem#itemCode")
	private String itemCode;

	/**
	 * 物料名称
	 */
	@Column(name = "ITEM_NAME")
	@JsonProperty("coItem#itemName")
	private String itemName;

	/**
	 * 物料规格
	 */
	@Column(name = "ITEM_SPEC")
	@JsonProperty("coItem#itemSpec")
	private String itemSpec;

	public String getAreaName() {
		return areaName;
	}

	public void setAreaName(String areaName) {
		this.areaName = areaName;
	}

	public String getItemCode() {
		return itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

	public String getItemName() {
		return itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}

	public String getItemSpec() {
		return itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

}

