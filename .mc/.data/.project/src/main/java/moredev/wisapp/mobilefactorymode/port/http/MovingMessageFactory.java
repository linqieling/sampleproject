
package moredev.wisapp.mobilefactorymode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.common.cls.factorymode.AppChartDataModel;
import moredev.common.cls.factorymode.AppChartModel;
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
 * 移动工厂图表数据
 * @author 李长斌
 * 2023-05-29
 */
public class MovingMessageFactory implements IHttpService<Object> {

	private String[] chartPart = new String[] { "onePart", "twoPart", "threePart", "fourPart", "fivePart", "sixPart" };
	
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Map<String, Object> resMap = new HashMap<String, Object>();
		List<Map<String, Object>> listMaps = new ArrayList<Map<String, Object>>();
		Logger logging = LoggerFactory.getLogger(This.class);
		String jsonString = context.parseRequestBodyAsJson();
		Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
		String dataAuth =StrKit.toString(requestMap.get("dataAuth"));
		String loginName =StrKit.toString(requestMap.get("loginName"));
		String areaSn=StrKit.toString(requestMap.get("areaSn"));
		String workShopSn=StrKit.toString(requestMap.get("workShopSn"));
		String testStep=StrKit.toString(requestMap.get("testStep"));
		String whCode=StrKit.toString(requestMap.get("whCode"));
//		String extField1=StrKit.toString(requestMap.get("extField1"));
//		String extField2=StrKit.toString(requestMap.get("extField2"));
//		String extField3=StrKit.toString(requestMap.get("extField3"));
		String menuId =StrKit.toString(requestMap.get("menuId"));
		DataBaseUtils dataBaseUtils = new DataBaseUtils();
		if (menuId == null) {
			return Result.fail(ResponseCode.BAD_REQUEST, "param is error");
		}

		Map<String, AppChartModel> resultMap = new HashMap<String, AppChartModel>();
		List<Map> mResultList = new ArrayList<Map>();
		listMaps = dataBaseUtils.getUserChartFunc(loginName, menuId, dataAuth);// 获取当前有权限的图表前6个
		String menuCode = "";
		if (listMaps != null && listMaps.size() > 0) {
			for (int i = 0; i < listMaps.size(); i++) {
				Map mMap = listMaps.get(i);
				String tasDataContent = StrKit.toString(mMap.get("TAS_DATA_CONTENT"));
				// 图表类型 1.折线柱状图 2.饼图 3.南丁格尔图 4.文本
				String chartType = StrKit.toString(mMap.get("TAS_SHOW_TYPE"));
				
				String sql = dataBaseUtils.getExecSql(tasDataContent, dataAuth, loginName, areaSn, workShopSn,
						 testStep, whCode);
				List<Map<String, Object>> dataList = dataBaseUtils.MovingSqlMessage(sql);// 查询查出的sql数据

				menuCode = mMap.get("MENU_CODE").toString();
				AppChartModel appChart = new AppChartModel();
				AppChartDataModel appData = new AppChartDataModel();
				if ("3".equals(menuCode)) {
					for (int j = 0; j < dataList.size(); j++) {
						Map data = dataList.get(j);
						List<String> keyList = new ArrayList<String>();
						List<String> valueList = new ArrayList<String>();
						int _i = 0;
						
						for (Object key : data.keySet()) {
							String _key = StrKit.toString(key);
							String _value = StrKit.toString(data.get(_key));
							keyList.add(_key);
							//valueList.add("**SEQ" + _i + "**" + _value);
							valueList.add(_value);
							_i++;
						}
						
						Map _map = new HashMap();
						_map.put("keyList", keyList);
						_map.put("valueList", valueList);
						mResultList.add(_map);
					}
				} else {
					resultMap.put(chartPart[i], appChart);
					appChart.setTitle(StrKit.toString(mMap.get("TAS_FUN_NAME")));
					if ("2".equals(chartType) || "3".equals(chartType)) {
						// 饼图和南丁格尔图
						appChart.setType("pie");
						if ("3".equals(chartType)) {
							// 南丁格尔图
							appChart.setRoseType("area");
						}
						for (int j = 0; j < dataList.size(); j++) {
							Map data = dataList.get(j);
							appData = new AppChartDataModel();
							appData.setName(StrKit.toString(data.get("NAME")));
							appData.setValue(Double.valueOf(StrKit.toString(data.get("VALUE"))));
							appChart.setSeriesName(StrKit.toString(data.get("SUB_TITLE")));
							appChart.getSeriesData().add(appData);
						}
					} else {
						System.out.println("sql="+sql);
						// 折线和柱状图
						List<Map<String, Object>> filedList = ServiceFacade.getDaoSupport().queryForMapList(sql,new Object[] {});
//								modelService.getFiledsBySJdbc(sql, new Object[] {});
						List<String> filedValues = filedList.stream()
								.filter(x -> StrKit.toString(x.get("filedName")).startsWith("VALUE_"))
								.map(x -> StrKit.toString(x.get("filedName"))).collect(Collectors.toList());
						String subTitle = "";
						appChart.setType("basicChart");

						for (int filedIndex = 0; filedIndex < filedValues.size(); filedIndex++) {
							String filed = filedValues.get(filedIndex);
							// 循环数据字段 固定VALUE_开头
							String chartTypeName = "";
							String chartDataName = "";
							if (filed.startsWith("VALUE_BAR_")) {
								chartTypeName = "bar";
								chartDataName = filed.replace("VALUE_BAR_", "");
							}
							if (filed.startsWith("VALUE_LINE_")) {
								chartTypeName = "line";
								chartDataName = filed.replace("VALUE_LINE_", "");
							}
							appData = new AppChartDataModel();
							appData.setName(StrKit.toString(chartDataName));
							appData.setType(chartTypeName);
							for (int j = 0; j < dataList.size(); j++) {
								Map<String, Object> data = dataList.get(j);
								appData.getData().add(Double.valueOf(StrKit.toString(data.get(filed))));
								if (filedIndex == 0) {
									appChart.setUnitName(StrKit.toString(data.get("UNIT_NAME")));
									appChart.getEchartsXaxis().add(StrKit.toString(data.get("NAME")));
								}
							}
							appChart.getSeriesData().add(appData);
						}
					}
				}
			}
		
//		service.setResult(resMap);
//		return Result.fail(ResponseCode.BAD_REQUEST, "sqqqq");
	}
		if ("3".equals(menuCode)) {
//			resMap.put("json", "{\"data\":" + CommMethod.toJson(mResultList) + "}");
			return Result.success(mResultList);
		} else {
//			resMap.put("json", "{\"data\":" + CommMethod.toJson(resultMap) + "}");
			return Result.success(resultMap);
		}
	}
}
