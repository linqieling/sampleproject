package moredev.wmsinfo.wmsmanage.allot.model.vo;

import moredev.wmsinfo.wmsmanage.allot.model.entity.WmsAllotItem;

/**
 * @Title 调拨单物料对象
 * @Description 调拨单VO对象
 * @ClassName WmsAllotItemVo
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-11-3 wzy 创建类
 */
public class WmsAllotItemVo extends WmsAllotItem {

	private String waiInWh;

	private String waiOutWh;

	private String itemCode;

	public String getWaiInWh() {
		return waiInWh;
	}

	public void setWaiInWh(String waiInWh) {
		this.waiInWh = waiInWh;
	}

	public String getWaiOutWh() {
		return waiOutWh;
	}

	public void setWaiOutWh(String waiOutWh) {
		this.waiOutWh = waiOutWh;
	}

	public String getItemCode() {
		return itemCode;
	}

	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}

}
