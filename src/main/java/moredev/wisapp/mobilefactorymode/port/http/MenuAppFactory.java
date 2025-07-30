
package moredev.wisapp.mobilefactorymode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import net.bytebuddy.asm.Advice.This;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;

/**
 *
  * 首页数据接口
 * @author 李长斌
 * 2023-05-29
 */
public class MenuAppFactory implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
//		return Result.success("123");
		 String picturePath = "buss/reso/img/factory_app";
		Logger logging = LoggerFactory.getLogger(This.class);
		String jsonString = context.parseRequestBodyAsJson();
		Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
		Map<String, Object> resMap = new HashMap<String, Object>();
		
		String dataAuth =StrKit.toString(requestMap.get("dataAuth"));
		String loginName =StrKit.toString(requestMap.get("loginName"));
		String areaSn=StrKit.toString(requestMap.get("areaSn"));
		String workShopSn=StrKit.toString(requestMap.get("workShopSn"));
		String testStep=StrKit.toString(requestMap.get("testStep"));
		String whCode=StrKit.toString(requestMap.get("whCode"));
//		String extField1=StrKit.toString(requestMap.get("extField1"));
//		String extField2=StrKit.toString(requestMap.get("extField2"));
//		String extField3=StrKit.toString(requestMap.get("extField3"));
		// 查询类型
		String type =StrKit.toString(requestMap.get("type"));
		List<Map<String, Object>> listMenu = new ArrayList<Map<String, Object>>();
		List<Map> listTarget = new ArrayList<Map>();
		List<Map> listAll = new ArrayList<Map>();

		try {
			Map<String, Object> dataMap = new HashMap<String, Object>();
			DataBaseUtils dataBaseUtils = new DataBaseUtils();
			if ("0".equals(type)) {
				// 获取前四个KPI信息
				List<Map<String, Object>> listKpi = new ArrayList<Map<String, Object>>();
				listKpi = dataBaseUtils.getKpiList(dataAuth, loginName);
				if (listKpi.size() != 0) {
					for (int i = 0; i < listKpi.size(); i++) {
						Map kpiMap = listKpi.get(i);
						// 获取数据源配置
						String tasDataContent = kpiMap.get("TAS_DATA_CONTENT").toString();
						String sql = dataBaseUtils.getExecSql(tasDataContent, dataAuth, loginName, areaSn, workShopSn,
								testStep, whCode);//, extField1, extField2, extField3);
						List<Map<String, Object>> listSql = dataBaseUtils.MovingSqlMessage(sql);// 查询查出的sql数据
						String qty = "0";
						if (null != listSql && listSql.size() > 0) {
							for (Map<String, Object> map : listSql) {
								for (String s : map.keySet()) {
									qty = map.get(s) + "";
									break;
								}
							}
						}
						Map mMap = new HashMap();
						mMap.put("IMG",
								"/" + picturePath + "/" + kpiMap.get("TAM_PHOTO_PATH").toString());
						mMap.put("NAME", kpiMap.get("TAS_FUN_NAME").toString());
						mMap.put("QTY", qty);
						listTarget.add(mMap);
					}
				}
				if (listTarget.size() < 4) {
					int limit = listTarget.size();
					for (int i = 0; i < 4 - limit; i++) {
						Map mMap = new HashMap();
						mMap.put("IMG", "");
						mMap.put("NAME", "");
						mMap.put("QTY", "");
						listTarget.add(mMap);
					}
				}
				dataMap.put("MANAGE_TARGET_LIST", listTarget);
				dataMap.put("IMG", "/" + picturePath + "/factory_back.png");
			}
			listMenu = dataBaseUtils.selectHomeIcon(dataAuth, loginName);
			if ("0".equals(type)) {
				listMenu = listMenu.stream().limit(4).collect(Collectors.toList());
			}
			for (Map menu : listMenu) {
				menu.put("TAM_PHOTO_PATH",
						"/" + picturePath + "/" + menu.get("TAM_PHOTO_PATH").toString());
			}
			dataMap.put("MOVE_FACTORY_LIST", listMenu);
			List<Map> indexList = new ArrayList();
			indexList.add(dataMap);
			Map resultMap = new HashMap();
			resultMap.put("indexList",indexList);
			return Result.success(resultMap);
		} catch (Exception e) {
			logging.error("首页数据接口异常:" + this.getClass(), e);
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("首页数据接口")
					+ CommonMethod.getMulLaguageString("异常") + ":" + (e.getMessage() == null ? "" : e.getMessage()));
		}
	}
}
