package com.more.mes.base.materialinfo.vo;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.more.buss.db.materialinfo.CoBom;
import com.more.fw.api.orm.annotation.BussVirtualColumn;

/**
 * 
 * @ClassName: CoBomVo
 * @Description: 产品bom虚拟模型
 * @author wangxiang
 * @date 2022-11-28 16:18:40
 */
public class CoBomVo  extends CoBom{
	
	/**
	 * 物料名称
	 */
	@BussVirtualColumn	
	@JsonProperty("itemName")
	private String itemName;
	
	/**
	 * 物料规格
	 */
	@BussVirtualColumn
	@JsonProperty("itemSpec")
	private String itemSpec;
	

	/**
	 * 明细数据
	 */
	private List<CoBomDetailVo> detailList;
	
	

	public List<CoBomDetailVo> getDetailList() {
		return detailList;
	}

	public void setDetailList(List<CoBomDetailVo> detailList) {
		this.detailList = detailList;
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