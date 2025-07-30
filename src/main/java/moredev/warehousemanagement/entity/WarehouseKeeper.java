package moredev.warehousemanagement.entity;

import com.alibaba.excel.annotation.ExcelProperty;


public class WarehouseKeeper {
	
	@ExcelProperty("库管员")
	private String warehouseKeeper;
	
	@ExcelProperty("超级库管员")
	private String isSuper;
	
	@ExcelProperty("备注")
	private String warehouseKeeperRemark;

	public String getWarehouseKeeperRemark() {
		return warehouseKeeperRemark;
	}

	public void setWarehouseKeeperRemark(String warehouseKeeperRemark) {
		this.warehouseKeeperRemark = warehouseKeeperRemark;
	}

	public String getIsSuper() {
		return isSuper;
	}

	public void setIsSuper(String isSuper) {
		this.isSuper = isSuper;
	}

	public String getWarehouseKeeper() {
		return warehouseKeeper;
	}

	public void setWarehouseKeeper(String warehouseKeeper) {
		this.warehouseKeeper = warehouseKeeper;
	}
	
	@Override
    public String toString() {
        return "Person(warehouseKeeper:" + warehouseKeeper + ",isSuper:" + isSuper + ",warehouseKeeperRemark:" + warehouseKeeperRemark+")";
    }

}
