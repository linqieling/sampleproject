package moredev.productionctrl.productioncontrol.repairmanage.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.fw.api.orm.annotation.BussVirtualColumn;
import com.more.fw.api.orm.annotation.BussVirtualTable;

import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;

@BussVirtualTable
public class TrackingVo extends WipTracking {

	@BussVirtualColumn(alias = "PARENT_SN")
	@JsonProperty("parentSn")
	private String parentSn;

	public String getParentSn() {
		return parentSn;
	}

	public void setParentSn(String parentSn) {
		this.parentSn = parentSn;
	}

}
