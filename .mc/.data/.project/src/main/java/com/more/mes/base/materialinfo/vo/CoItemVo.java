package com.more.mes.base.materialinfo.vo;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;

/**
 * 
 * @ClassName: CoItemVo
 * @Description: 物料虚拟模型
 * @author wangxiang
 * @date 2022-08-23 10:46:50
 */
public class CoItemVo  extends CoItem{
	
	/**
	 * 物料分组
	 */
	private String itemGenreName;
	/**
	 * 物料ABC类
	 */
	private String abcTypeName;
	/**
	 * 存货类别
	 */
	private String itemTypeName;

	public String getItemGenreName() {
		return itemGenreName;
	}

	public void setItemGenreName(String itemGenreName) {
		this.itemGenreName = itemGenreName;
	}

	public String getAbcTypeName() {
		return abcTypeName;
	}

	public void setAbcTypeName(String abcTypeName) {
		this.abcTypeName = abcTypeName;
	}

	public String getItemTypeName() {
		return itemTypeName;
	}

	public void setItemTypeName(String itemTypeName) {
		this.itemTypeName = itemTypeName;
	}
	
	
	
  
}