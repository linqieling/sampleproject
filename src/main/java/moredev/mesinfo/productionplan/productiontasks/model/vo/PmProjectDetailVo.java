package moredev.mesinfo.productionplan.productiontasks.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.Column;

import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectDetail;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年2月8日 下午10:55:10
 */
public class PmProjectDetailVo extends PmProjectDetail {
	@Column(name = "ITEM_NAME")
	@JsonProperty("itemName")
	private String itemName;

	@Column(name = "ITEM_SPEC")
	@JsonProperty("itemSpec")
	private String itemSpec;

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

