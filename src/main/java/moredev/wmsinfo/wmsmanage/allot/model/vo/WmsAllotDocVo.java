package moredev.wmsinfo.wmsmanage.allot.model.vo;

import java.util.List;

import moredev.wmsinfo.wmsmanage.allot.model.entity.WmsAllotDoc;

/**
 * @Title 调拨单VO对象
 * @Description 调拨单VO对象
 * @ClassName WmsAllotDocVo
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-11-3 wzy 创建类
 */
public class WmsAllotDocVo extends WmsAllotDoc {

	private List<WmsAllotItemVo> itemList;

	public List<WmsAllotItemVo> getItemList() {
		return itemList;
	}

	public void setItemList(List<WmsAllotItemVo> itemList) {
		this.itemList = itemList;
	}

}
