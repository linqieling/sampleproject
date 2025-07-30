package com.more.mes.base.wms.itemlock;

import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.sdk.ServiceFacade;

/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2022年11月15日 下午2:22:53
 * @description
 */
public class BussItemUnlock {
	
	/**
	 * 
	 * @Title: showWmsStockInfoBySn 
	 * @author cgc
	 * @date 2022年11月15日下午2:22:57
	 * @Description:在物料锁定列表根据物料SN,在库存物料信息表查找对应的数据
	 */
	public static WmsStockInfo showWmsStockInfoBySn(String itemSn , String dataAuth) {
		WmsStockInfo wmsStockInfo = ServiceFacade.getDaoSupport().queryForBean(
				"SELECT T.* FROM T_WMS_STOCK_INFO T WHERE T.ITEM_SN = ? AND T.DATA_AUTH = ? ", new Object[] { itemSn , dataAuth }, WmsStockInfo.class);
		return wmsStockInfo;

	}
	
	/**
	 * 
	 * @Title: updateForDoUnLock 
	 * @author cgc
	 * @date 2022年11月15日下午2:29:37
	 * @Description:解锁成功后更改库存物料信息表Status、修改人、修改时间
	 */
	public static void updateForDoUnLock(WmsStockInfo wmsStockInfo) {
		// 更新非空字段
		ServiceFacade.getDaoSupport().update(wmsStockInfo, true);

	}
	
	/**
	 * 
	 * @Title: delItemLock 
	 * @author cgc
	 * @date 2022年11月15日下午2:35:25
	 * @Description:解锁后删除仓库备料亮灯中间信息表的数据
	 */
	public static void delItemLock(String itemSn , String dataAuth) {
		String selectSql = "DELETE FROM T_WMS_MID_LIGHT_INFO T WHERE T.ITEM_SN = ? AND T.DATA_AUTH = ? ";
		ServiceFacade.getDaoSupport().executeSQL( selectSql , itemSn , dataAuth);
	}
}
