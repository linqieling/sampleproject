package moredev.productionctrl.productioncontrol.productinput.model.vo;

import moredev.datacenter.production.model.entity.WipKeypInfo;

/**
 * 
 * @ClassName: WipKeypInfoVo
 * @Description: 组装件视图
 * @author wangxiang
 * @date 2023-04-04 14:14:53
 */
public class WipKeypInfoVo extends  WipKeypInfo{
	
	/**  
	 * @Fields serialVersionUID : 
	 * @author wangxiang
	 * @date 2023-04-06 09:53:13
	 */  
	private static final long serialVersionUID = -4159350378180459225L;
	
	/**
	 * 物料料号
	 */
	private String itemCode;
	/**
	 * 物料名称
	 */
	private String itemName;
	/**
	 * 管控数量，需求数量
	 */
	private String controlQty;
	
	public String getItemCode() {
		return itemCode;
	}
	public void setItemCode(String itemCode) {
		this.itemCode = itemCode;
	}
	public String getItemName() {
		return itemName;
	}
	public void setItemName(String itemName) {
		this.itemName = itemName;
	}
	public String getControlQty() {
		return controlQty;
	}
	public void setControlQty(String controlQty) {
		this.controlQty = controlQty;
	}

	

}
