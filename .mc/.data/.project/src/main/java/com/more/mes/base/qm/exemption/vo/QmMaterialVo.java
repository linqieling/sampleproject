package com.more.mes.base.qm.exemption.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;
/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2022年11月15日 下午3:58:20
 * @description
 */
public class QmMaterialVo {
	
	@Column(name = "ITEM_CODE")
	@JsonProperty("itemCode")
	private String itemCode;
	
	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	
	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;

	public String getItemCode() {
		return itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}
	
	public String getItemSpec() {
		return itemSpec;
	}

	public void setItemSpec(String itemSpec) {
		this.itemSpec = itemSpec;
	}

	public String getItemName() {
		return itemName;
	}

	public void setItemName(String itemName) {
		this.itemName = itemName;
	}
}
