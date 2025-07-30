package moredev.wmsinfo.logisticcenter.returnmanagement.port.vo;

import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;

public class WmsOutstockItemVo extends WmsOutstockItem{
	private String areaSn;

	public String getAreaSn() {
		return areaSn;
	}

	public void setAreaSn(String areaSn) {
		this.areaSn = areaSn;
	}
}
