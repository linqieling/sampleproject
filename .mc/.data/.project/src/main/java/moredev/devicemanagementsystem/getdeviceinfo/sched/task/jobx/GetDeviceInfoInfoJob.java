
package moredev.devicemanagementsystem.getdeviceinfo.sched.task.jobx;

import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.constants.MCConstants;

import cn.hutool.http.HttpUtil;
import moredev.configinfo.deviceconfiguration.deviceinfo.model.entity.CoDevice;
import moredev.configinfo.deviceconfiguration.deviceinfo.model.entity.CoDeviceLoadpoint;
import moredev.devicemanagementsystem.getdeviceinfo.BussGetDeviceInfo;
import moredev.wmsinfo.oveninfo.model.entity.WmsOven;

/**
 *
 * @author 蔡韩生 2023-05-23
 */
public class GetDeviceInfoInfoJob implements Job {
	private Logger logging = LoggerFactory.getLogger(GetDeviceInfoInfoJob.class);

	/**
	 * ExecutionWorkContext 任务执行上下文 Map<String,Object> params 传人参数 Object result
	 * 返回内容
	 */
	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
		String name = "updateDevice";
		BussGetDeviceInfo bussGetDeviceInfo = new BussGetDeviceInfo();
		// 删除的数据不是逻辑删除，暂时获得不到，只能全表同步
		try {
			// status = transactionManager.getTransaction();
			Map<String,Object> paramMap = bussGetDeviceInfo.getLastUpdateTime(name);
			String dataStr = HttpUtil.post(MCConstants.APP_PATH + "http/interface/deviceInfo/GetDeviceInfoHttp",paramMap);
			JSONObject resultJsonObject = new JSONObject(dataStr);
			List<CoDevice> coDevices = JsonKit.parseJsonI18n(resultJsonObject.getJSONArray("coDevices").toString(),
					CoDevice.class);
			List<CoDeviceLoadpoint> coDeviceLoadpoints = JsonKit.parseJsonI18n(
					resultJsonObject.getJSONArray("coDeviceLoadpoints").toString(), CoDeviceLoadpoint.class);
//
//			Map<String, List> result = JsonKit.jsonToMap(dataStr, String.class, List.class);
//			List<Map<String,Object>> coDeviceMaps =  result.get("coDevices");
//			List<Map<String,Object>> coDeviceLoadpointMaps =  result.get("coDeviceLoadpoints");
//			
//			logging.info(coDeviceLoadpointMaps.toString());
//			logging.info("------------------------------------------------");
//			List<CoDevice> coDevices = new ArrayList<CoDevice>();
//			List<CoDeviceLoadpoint> coDeviceLoadpoints = new ArrayList<CoDeviceLoadpoint>();
			if (coDeviceLoadpoints != null && coDeviceLoadpoints.size() > 0) {
				//删除原表
				bussGetDeviceInfo.deletcoDeviceLoadpoints();
				ServiceFacade.getDaoSupport().insert(coDeviceLoadpoints.toArray());
			}
			if (coDevices != null && coDevices.size() > 0) {
				//删除原表
				bussGetDeviceInfo.deletcoDevices();
				for (int i = 0; i < coDevices.size(); i++) {
					CoDevice coDevice = coDevices.get(i);
//					CoDevice coDevice = this.mapToCoDevice(tempMap);
//					CoDevice coDevice = JSONObject.parseObject(JSONObject.toJSONString(tempMap),CoDevice.class);
                    if( StrKit.toString(coDevice.getDeviceType()).equals("4")) {
                    	//是否为烘烤机                     
                      int count = bussGetDeviceInfo.getCountOverInfo(coDevice.getDeviceSn(), coDevice.getDataAuth());
      	              if (count == 0) {
      					WmsOven wmsOven = new WmsOven();
      					wmsOven.setId(IdKit.simpleUUID());
      					wmsOven.setDataAuth(coDevice.getDataAuth());
  						wmsOven.setCreateTime(coDevice.getCreateTime());
      					wmsOven.setOvenSn(coDevice.getDeviceSn());
      					wmsOven.setOvenStatus("1");
      					wmsOven.setIsOccupy("Y");
      					ServiceFacade.getDaoSupport().insert(wmsOven);
      	              }
                    } 
				}
				ServiceFacade.getDaoSupport().insert(coDevices.toArray());
			}
			// transactionManager.commit(status);
		} catch (Exception e) {
			// transactionManager.rollback(status);
			logging.error("设备信息同步失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.toString());
		}
	}
}
