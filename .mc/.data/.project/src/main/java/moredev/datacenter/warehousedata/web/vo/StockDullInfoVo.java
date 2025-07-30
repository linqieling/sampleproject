package moredev.datacenter.warehousedata.web.vo;

import com.more.buss.db.stockmateria.WmsStockInfo;

/**
 * 库存呆滞报表
 * @author more
 *2022-12-14
 */
public class StockDullInfoVo extends WmsStockInfo{
	
	private String name;
	
	public String getName() {
		return this.name;
	}

	public void setName(String monthValue) {
		this.name = name;
	}
}
