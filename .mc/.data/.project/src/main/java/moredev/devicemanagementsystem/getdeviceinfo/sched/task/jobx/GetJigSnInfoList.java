
package moredev.devicemanagementsystem.getdeviceinfo.sched.task.jobx;

import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.constants.MCConstants;
import com.more.mes.util.log.BussLogger;

import cn.hutool.http.HttpUtil;
import moredev.devicemanagementsystem.getdeviceinfo.BussGetDeviceInfo;
import moredev.productionctrl.jigmodel.model.entity.JigStockInfo;
/**
 *
 * @author 黄琦杰
 * 2023-09-04
 */
public class GetJigSnInfoList implements Job {
  /**
   * ExecutionWorkContext 任务执行上下文
   *  Map<String,Object> params 传人参数
   *  Object result 返回内容
  */
  @Override
  public void execute(ExecutionWorkContext context) throws JobExecutionException {
		String name = "getJigSnInfoList";
		String methodUrl = "http/interface/device/getJigSnInfoList";
		BussGetDeviceInfo bussGetDeviceInfo = new BussGetDeviceInfo();
		JSONObject paramMap = new JSONObject();
		String beginTime = bussGetDeviceInfo.getLastTime(name);
		paramMap.put("beginTime", beginTime);
		String dataStr = HttpUtil.post(MCConstants.APP_PATH + methodUrl, paramMap.toString());
		BussLogger.productInfo(this.getClass(), dataStr);
		JSONObject jo = new JSONObject(dataStr);
		int totalPage = jo.optInt("totalPage", 1);
		JSONArray items = jo.getJSONArray("items");
		dealJsonData(items);
		List<JigStockInfo> jigStockInfos = JsonKit.parseJsonI18n(items.toString(), JigStockInfo.class);
		for (int i = 2; i <= totalPage; i++) {
			paramMap.put("pageNo", i);
			String tempRes = HttpUtil.post(MCConstants.APP_PATH + methodUrl, paramMap.toString());
			JSONObject tempJo = new JSONObject(tempRes);
			JSONArray tempItems = tempJo.getJSONArray("items");
			dealJsonData(tempItems);
			List<JigStockInfo> tmpJigStockInfos = JsonKit.parseJsonI18n(tempItems.toString(), JigStockInfo.class);
			jigStockInfos.addAll(tmpJigStockInfos);
		}
		ServiceFacade.getDaoSupport().insertOrUpdate(jigStockInfos.toArray());
  }

	private void dealJsonData(JSONArray items) {
		for (int i = 0; i < items.length(); i++) {
			JSONObject tempJo = items.getJSONObject(i);
			tempJo.put("itemCodeId", tempJo.get("itemId"));
			tempJo.put("jigSn", tempJo.get("sn"));
			tempJo.put("jigType", tempJo.get("type"));
			tempJo.put("poDocId", tempJo.get("poDoc"));
			tempJo.put("supplierId", tempJo.get("supplierCode"));
		}
	}
}
