
package moredev.wmsinfo.kanbanmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.wmsinfo.kanbanmode.dao.InventoryKanbanDao;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;

/**
 *
  * 盘点看板
 * @author 李长斌
 * 2023-06-16
 */
public class InventoryKanban implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(this.getClass());
		Map<String, Object> map = new HashMap<String, Object>();
		String jsonString = context.parseRequestBodyAsJson();
		Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
		String dataAuth = "";// StrKit.toString(requestMap.get("dataAuth"));
		String whCode = "";
		dataAuth = StrKit.toString(requestMap.get("dataAuth"));
		whCode = StrKit.toString(requestMap.get("whCode"));
		// 看板编码
		String kbCode = StrKit.toString(requestMap.get("kbCode"));
		try {
			InventoryKanbanDao kanbanDao = new InventoryKanbanDao();
			if (StrKit.isNotBlank(kbCode)) {
				// 看板配置
				List<Map<String, Object>> list = kanbanDao.getKanBanInfo(kbCode);
				if (list.size() > 0) {
//					dataAuth = list.get(0).get("KB_DATA_AUTH") + "";
					map.put("kanbanTitle", list.get(0).get("KANBAN_NAME") + "");// 传看板NAME
					dataAuth = list.get(0).get("KB_DATA_AUTH") + "";
					whCode = list.get(0).get("AREA_SN") + "";
				}

			}
			// 盘点单信息
			List<Map<String, Object>> list = kanbanDao.inventoryInfo(dataAuth, whCode);
			// 盘盈信息
			List<Map<String, Object>> list2 = kanbanDao.inventoryProfitInfo(dataAuth, whCode);
			// 盘亏信息
			List<Map<String, Object>> list3 = kanbanDao.inventoryLossesInfo(dataAuth, whCode);
			// 盘点准确率
			List<Map<String, Object>> list4 = kanbanDao.inventoryPrecision(dataAuth, whCode);
			// 盘点单分布
			// zy 2023.10.11 需要返回共7种状态
			List<Map<String, Object>> list5temp = kanbanDao.inventoryDistribution(dataAuth, whCode);
			List<Map<String, Object>> list5 = new ArrayList<Map<String, Object>>();
			if (list5temp != null && list5temp.size() > 0) {
				for (Map<String, Object> temp : list5temp) {
					Map<String, Object> map2 = new HashMap<String, Object>();
					map2.put("NAME", temp.get("STATUS"));
//					map2.put("COUNT", temp.get("PERCENTAGE"));
					map2.put("VALUE", temp.get("COUNT"));
					list5.add(map2);
				}
//				for (int i = 0; i < list5temp.size(); i++) {
					
//					if (StrKit.isNotBlank(list5temp.get(i).get("KAILI"))) {
//						Map<String, Object> map2 = new HashMap<String, Object>();
//						map2.put("name", "开立");
//						map2.put("value", list5temp.get(i).get("KAILI"));
//						list5.add(map2);
//					}
//					if (StrKit.isNotBlank(list5temp.get(i).get("CAOZUOZHONG"))) {
//						Map<String, Object> map2 = new HashMap<String, Object>();
//						map2.put("name", "操作中");
//						map2.put("value", list5temp.get(i).get("CAOZUOZHONG"));
//						list5.add(map2);
//					}
//					if (StrKit.isNotBlank(list5temp.get(i).get("SHENHE"))) {
//						Map<String, Object> map2 = new HashMap<String, Object>();
//						map2.put("name", "发起审核");
//						map2.put("value", list5temp.get(i).get("SHENHE"));
//						list5.add(map2);
//					}
//				}
			}
			// 盘点单信息
			map.put("inventoryInfo", list);
			// 盘盈信息
			map.put("inventoryProfitInfo", list2);
			// 盘亏信息
			map.put("inventoryLossesInfo", list3); 
			// 盘点准确率
			map.put("inventoryPrecision", list4); 
			// 盘点单分布
			map.put("inventoryDistribution", list5); 
		} catch (Exception e) {
			logging.error("盘点看板异常:" + this.getClass(), e);
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("盘点看板")
					+ CommonMethod.getMulLaguageString("异常") + ":" + (e.getMessage() == null ? "" : e.getMessage()));
		}
//		CommonMethod.addLog(url, ip, port, jsonString, new Gson().toJson(Result.success(map)));
		return Result.success(map);
	}
}