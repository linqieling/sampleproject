
package moredev.dockmanagement.mobileterminal.port.http;

import java.util.List;
import java.util.Map;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;

import moredev.dockmanagement.mobileterminal.utils.RailWayCommonUtil;

/**
 *  获取车位类型
 * @author 黄琦杰
 * 2023-12-21
 */
public class ParkingPlaceTypeGet implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		RailWayCommonUtil railWayCommonUtil = new RailWayCommonUtil();
		List<Map<String, String>> resList = railWayCommonUtil.getDictDataMapList("RAILWAY_TYPE", "dock_management");
		return Result.success(resList);
	}



}
