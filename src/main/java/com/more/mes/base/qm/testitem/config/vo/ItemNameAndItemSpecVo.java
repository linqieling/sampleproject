package com.more.mes.base.qm.testitem.config.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

/**  
 * @ClassName: TestItemConfigVo
 * @Description: 物料名称和规格
 * @author chs
 * @date 2022-09-27 03:19:35 
*/

public class ItemNameAndItemSpecVo {
	
	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;
	
	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;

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
