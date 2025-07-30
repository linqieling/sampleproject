
package moredev.dockmanagement.mobileterminal.port.http;

import org.json.JSONObject;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;

import moredev.dockmanagement.mobileterminal.utils.RailWayCommonUtil;

/**
 *
 * 根据组织机构Id获取车位数据列表
 * 
 * @author 黄琦杰 2023-12-21
 */
public class GetPackingPlaceList implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String requestPostData = context.getRequestPostData();
		JSONObject jo = new JSONObject(requestPostData);
		// 组织机构Id
		String dataAuth = jo.optString("factoryId");
		RailWayCommonUtil rwcu = new RailWayCommonUtil();
		return rwcu.getPackingPlaceList(jo, dataAuth);
	}

}
