package com.more.mes.base.materialinfo.vo;

import java.util.List;

public class ReplaceItem {
	
	private List<ReplaceMainItem> replaceMainItems;
	
	
	private List<ReplaceDetailItem> replaceDetailItems;


	public List<ReplaceMainItem> getReplaceMainItems() {
		return replaceMainItems;
	}


	public void setReplaceMainItems(List<ReplaceMainItem> replaceMainItems) {
		this.replaceMainItems = replaceMainItems;
	}


	public List<ReplaceDetailItem> getReplaceDetailItems() {
		return replaceDetailItems;
	}

	public void setReplaceDetailItems(List<ReplaceDetailItem> replaceDetailItems) {
		this.replaceDetailItems = replaceDetailItems;
	}
	
	
	
}
