
package moredev.defaultmodule.configurationcenter.materialcontrol.port.http;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.common.tools.JsonKit;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.service.CoItemService;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author 黄俣昇
 * 2023-01-30
 */
public class GetItemInfoImpl implements IHttpService<Object> {
	Logger logging = LoggerFactory.getLogger(GetItemInfoImpl.class);
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String jsonInfo = context.getRequestPostData();
		logging.error("GetItemInfoImpl==>jsonInfo==>" + jsonInfo);
		Map<String, String> map = JsonKit.jsonToMap(jsonInfo, String.class, String.class);
		// String[] lastTimes = map.get("LAST_TIME");
		String lastTime=null; 
		if (null != map && map.size() > 0) {
			lastTime = map.get("LAST_TIME");
		}
		Map<String,Object> result = new HashMap<String, Object>();
		CoItemService coItemService = new CoItemService();
		result.put("coItemList", coItemService.getItemInfo(lastTime));
		result.put("coItemDelList", coItemService.getItemInfo(lastTime));
		result.put("coItemExtendList", coItemService.getItemExtendInfo(lastTime));
		return result;
	}

}
