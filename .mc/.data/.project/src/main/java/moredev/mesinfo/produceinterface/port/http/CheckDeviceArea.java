
package moredev.mesinfo.produceinterface.port.http;

import com.more.fw.api.http.IHttpServiceContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;
/**
 * 校验车间建模是否存在该设备
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author yy
 * 2024-01-16
 */
public class CheckDeviceArea implements IHttpService<Object> {

	@Override
	public Response exeFunc(IHttpServiceContext context) {
		Map<String, String[]> map = context.getParamMap();
		String[] deviceIds = map.get("deviceId");//设备ID
		String deviceId=deviceIds[0];
		Map<String, Object> resMap =new HashMap<String, Object>();
		String sql = "SELECT T2.AREA_NAME, T3.DEVICE_NAME\n" + 
				"  FROM T_CO_AREA_DEVICE T1\n" + 
				"  LEFT JOIN T_CO_AREA T2\n" + 
				"    ON T1.AREA_ID = T2.ID\n" + 
				"  LEFT JOIN T_CO_DEVICE T3\n" + 
				"    ON T1.DEVICE_ID = T3.ID\n" + 
				" WHERE T1.DEVICE_ID IN ('" + StrKit.join("','", StrKit.split(deviceId, ",")) + "')";
		List<Map<String, Object>> resList = MapKeyToUpperCase.upperCaseMapList(ServiceFacade.getDaoSupport().queryForMapList(sql));
		
		if (CollKit.isNotEmpty(resList)) {
			String returnStr = ServiceFacade.getMessageSource().getProText("NG:存在车间建模表维护的设备，不可删除。", "default_module");
			for (int i = 0; i < resList.size(); i++) {
				String areaName = StrKit.toString(resList.get(i).get("AREA_NAME"));
				String deviceName = StrKit.toString(resList.get(i).get("DEVICE_NAME"));
				if (i==0) {
					returnStr = returnStr +deviceName+"("+areaName+")";
				}else {
					returnStr = returnStr +","+deviceName+"("+areaName+")";
				}
			}
			resMap.put("res", "NG");
			resMap.put("msg", returnStr);
		}else {
			resMap.put("res", "OK");
			resMap.put("msg", deviceIds+"::"+deviceId);
		}
		return Result.success(resMap);
	}

}
