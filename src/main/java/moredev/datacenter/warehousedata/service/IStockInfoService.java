package moredev.datacenter.warehousedata.service;

import java.util.List;

import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.mvc.service.BaseService;

import moredev.datacenter.warehousedata.model.entity.ViewTwsStockDetail;

public interface IStockInfoService extends BaseService<WmsStockInfo> {

	/**
	 * 
	 * @MethodName: stockLightUp
	 * @Description: 库存查询亮灯
	 * @author wzy
	 * @param stockDetails 库存明细虚拟表
	 * @return Object
	 * @date 2023-5-25
	 */
	Object stockLightOn(UserPrincipal userPrincipal, List<ViewTwsStockDetail> stockDetails, String type);

}
