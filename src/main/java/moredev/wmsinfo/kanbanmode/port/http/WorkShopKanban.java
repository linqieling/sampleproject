
package moredev.wmsinfo.kanbanmode.port.http;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.common.cls.commonmode.CaledarTimeUtil;
import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.productionctrl.productioncontrol.productinput.dao.ProductInputBuss;
import moredev.wmsinfo.kanbanmode.dao.WorkShopKanbanDao;

/**
 *
 * 车间看板
 * 
 * @author 李长斌 2023-03-10
 */
public class WorkShopKanban implements IHttpService<Object> {
	private static final Logger LOGGER = LoggerFactory.getLogger(ProductInputBuss.class);
	private WorkShopKanbanDao workShopKanbanDao=new WorkShopKanbanDao();
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();


	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Map<String, Object> allMap = new HashMap<String, Object>();
		String jsonString = context.parseRequestBodyAsJson();
		Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
		String dataAuth = "";// StrKit.toString(requestMap.get("dataAuth"));
		// 看板仓库
		String whCode = "";
		String whId = "";
		// 看板编码
		String kbCode = StrKit.toString(requestMap.get("kbCode"));
		DataBaseUtils dataBaseUtils = new DataBaseUtils();
		// 数据库类型
		String dbType = daoSupport.getDbType().getName();
			if (StrKit.isNotBlank(kbCode)) {
				// 看板配置
				List<Map<String, Object>> list = workShopKanbanDao.getKanBanInfo(kbCode);
				if (list.size() > 0) {
					dataAuth = list.get(0).get("KB_DATA_AUTH") + "";
					whCode = list.get(0).get("AREA_SN") + "";
					whId = list.get(0).get("AREA_ID") + "";
					allMap.put("kanbanTitle", list.get(0).get("KANBAN_NAME") + "");// 传看板NAME
				}
			}

			// 车间基本信息
			List<Map<String, Object>> workShopBasicInfoList = new ArrayList<Map<String, Object>>();
			Map<String, Object> workClassMap = CaledarTimeUtil.getWorkClass(whCode, dataAuth);
			String workClass1 = StrKit.toString(workClassMap.get("M_GROUP"));
			List<Map<String, Object>> lineList = workShopKanbanDao.kanbanConfigInfo(kbCode, dataAuth,workClass1);
			Map<String, Object> nameMap = new HashMap<String, Object>();
			if (null != lineList && lineList.size() > 0) {
				nameMap = lineList.get(0);
				// 返回http://190.160.2.124:40022/admin/res/platform/mc/userimg/187c24df463c4dac95cd58ea53e97187.jpg
				// PHOTO_NAME ： platform/mc/userimg/187c24df463c4dac95cd58ea53e97187.jpg
				if (dbType.equals("oracle")) {
					String photoName = !StrKit.isEmptyIfStr(nameMap.get("PHOTO_NAME"))
							? StrKit.toString(nameMap.get("PHOTO_NAME"))
							: "";
					nameMap.put("PHOTO", photoName);
				} else {
					String photoName = !StrKit.isEmptyIfStr(nameMap.get("photo_name"))
							? StrKit.toString(nameMap.get("photo_name"))
							: "";
					nameMap.put("VALUE", photoName);
				}

			} else {

				nameMap.put("IMG", "");
				nameMap.put("NAME", "");
			}
			List<Map<String, Object>> basicList = new ArrayList<Map<String, Object>>();

			LocalDate todayDate = LocalDate.now();
	        // 计算前一天的日期
	        LocalDate yesterday = todayDate.minusDays(1);
	        
	        // 自定义格式化器
	        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
	        
	        // 格式化 LocalDate 对象为字符串
	        String yesterdayStr = yesterday.format(formatter);
	        String todayStr = todayDate.format(formatter);
			
			List<Map<String, Object>> ppmList = workShopKanbanDao.kanbanPPMInfo(dataAuth, whId,todayStr);
			
			Map<String, Object> basMap = new HashMap<String, Object>();
			//计算PPM
			BigDecimal ppmValue = getPpmValue(ppmList);
			basMap.put("VALUE", ppmValue);
			List<Map<String, Object>> caladerList = workShopKanbanDao.kanbanCaladerInfo(whCode, dataAuth);

			
			List<Map<String, Object>> yesPpmList = workShopKanbanDao.kanbanPPMInfo(dataAuth, whId,yesterdayStr);
			BigDecimal yesPpmValue = getPpmValue(yesPpmList);
			
			int resultStatus = ppmValue.compareTo(yesPpmValue);
			if (resultStatus > 0 ) {
				basMap.put("STATUS", "上升");
			}else if (resultStatus < 0){
				basMap.put("STATUS", "下降");
			}else {
				basMap.put("STATUS", "");
			}
			basMap.put("NAME", "PPM");
			basicList.add(basMap);

			Map<String, Object> basMap1 = new HashMap<String, Object>();
			basMap1.put("NAME", "班次");
			String workClass = (String) nameMap.get("WORK_CLASS");
			if (StrKit.isNotBlank(workClass)) {
				basMap1.put("VALUE", workClass);
			} else {
				basMap1.put("VALUE", null);
			}
			basicList.add(basMap1);
			nameMap.put("BASIC_INFO", basicList);
//			basMap.put("VALUE", "早");
			// 当前时间
			Date nowDate = DateKit.currentTime();
			// 创建日期时间格式化对象
			SimpleDateFormat sdf = new SimpleDateFormat("YYYY-MM-DD HH:mm:ss");

			if (caladerList != null) {
				for (int i = 0; i < caladerList.size(); i++) {
//					if (!StrKit.isEmptyIfStr(caladerList.get(i).get("CROSS_DAY"))) {
//						//不跨天
//						if ("N".equals(StrKit.toString(caladerList.get(i).get("CROSS_DAY")))) {
					if (!StrKit.isEmptyIfStr(caladerList.get(i).get("WORK_BEGIN"))
							&& !StrKit.isEmptyIfStr(caladerList.get(i).get("WORK_END"))) {
						// 开始时间
						Date beginDate =new Date();
						try {
							beginDate = sdf.parse(StrKit.toString(caladerList.get(i).get("WORK_BEGIN")));
						} catch (ParseException e) {
							// TODO Auto-generated catch block
						}
						if (DateKit.compare(nowDate, beginDate) < 0) {
							break;
						}
						if (!StrKit.isEmptyIfStr(caladerList.get(i).get("WORK_END"))) {
							// 结束时间
							Date endDate =new Date();
							try {
								endDate = sdf.parse(StrKit.toString(caladerList.get(i).get("WORK_END")));
							} catch (ParseException e) {
								// TODO Auto-generated catch block
							}
							if (DateKit.compare(nowDate, endDate) > 0) {
								break;
							}
						}

						basMap.put("VALUE",
								!StrKit.isEmptyIfStr(caladerList.get(i).get("WORK_CLASS_NAME"))
										? !StrKit.isEmptyIfStr(caladerList.get(i).get("WORK_CLASS_NAME"))
										: "");
					} else {
						basMap.put("VALUE", "");
					}
//						}
//						//跨天
//						else {
//							
//						}
//					}
				}
			}
			Map<String, Object> basMap3=new HashMap<String, Object>();
			basicList = new ArrayList<Map<String, Object>>();
			basMap3.put("NAME", "负责人");
			basMap3.put("VALUE", nameMap.get("NAME"));
			basicList.add(basMap3);
			nameMap.put("BASIC_PEOPLE", basicList);
			workShopBasicInfoList.add(nameMap);
			allMap.put("workShopBasicInfoList", workShopBasicInfoList);

			// 线体设备综合效率(X轴,综合效率) ?
			List<Map<String, Object>> lineRateList = new ArrayList<Map<String, Object>>();
			lineRateList = workShopKanbanDao.lineRate(kbCode, dataAuth);
//			List<Map<String, String>> lineRateLists = new ArrayList<Map<String, String>>();
//			Date now = new Date();
//			 定义日期格式
//			SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm");
//			SimpleDateFormat today = new SimpleDateFormat("yyyy-MM-dd");
//			Date today1 =new Date();
//			try {
//				today1 = dateFormat.parse(dateFormat.format(now));
//			} catch (ParseException e1) {
//			}
			// 格式化日期，输出年月日
//			String currentDate = today.format(now);
//			GetFactoryCalendarList getFactoryCalendarList = new GetFactoryCalendarList();
//			if (lineRateList != null && lineRateList.size() > 0) {
//				for (int i = 0; i < lineRateList.size(); i++) {
//					HashMap<String, String> lineRateMap = new HashMap<String, String>();
//					HashMap<String, String> hashMap2 = lineRateMap;
//					HashMap<String, String> hashMap = hashMap2;
//					HashMap<String, String> parmMap = hashMap;
//
//					parmMap.put("areaSn", (String) lineRateList.get(i).get("AREA_SN"));
//					parmMap.put("nowDate", currentDate);
//					parmMap.put("dataAuth", dataAuth);
//					FactoryCalendarVo getworkTime = getFactoryCalendarList.getworkTime(parmMap);
//					List<CurrentListVo> currentListVos = getworkTime.getCurrentListVos();
//					List<CurrentListVo> resultList = currentListVos.stream()
//							// 过滤早班、晚班、午班的工作时间
//							.filter(currentListVo -> Arrays.asList("A1", "A2", "A3").contains(currentListVo.getType()))
//							// 生成新的列表
//							.peek(currentListVo -> {
//								try {
//
//									currentListVo.setStartTime(
//											dateFormat.parse(dateFormat.format(currentListVo.getStartTime())));
//								} catch (ParseException e) {
//								}
//							}).peek(currentListVo -> {
//								try {
//									currentListVo.setEndTime(
//											dateFormat.parse(dateFormat.format(currentListVo.getEndTime())));
//								} catch (ParseException e) {
//								}
//							}).collect(Collectors.toList());
//					int workTime = 0;
//					HashMap<String, String> lineRate = new HashMap<String, String>();
//					for (int j = 0; j < resultList.size(); j++) {
//
//						if (today1.compareTo(resultList.get(j).getEndTime()) >= 0) {
//							workTime += Math
//									.round(TimeUnit.MILLISECONDS.toMinutes(resultList.get(j).getEndTime().getTime()
//											- resultList.get(j).getStartTime().getTime()));
//						} else {
//							if (today1.compareTo(resultList.get(j).getStartTime()) > 0) {
//
//								workTime += Math.round(TimeUnit.MILLISECONDS
//										.toMinutes(today1.getTime() - resultList.get(j).getStartTime().getTime()));
//							}
//							break;
//						}
//					}
//					BigDecimal STANDARD_TIME = lineRateList.get(i).get("STANDARD_TIME") != null
//							? (BigDecimal) lineRateList.get(i).get("STANDARD_TIME")
//							: new BigDecimal("0");
//					BigDecimal COMPARE_NUM = lineRateList.get(i).get("COMPARE_NUM") != null
//							? (BigDecimal) lineRateList.get(i).get("COMPARE_NUM")
//							: new BigDecimal("0");
//					if (workTime == 0) {
//						lineRate.put("OVERALL_NO",StrKit.toString(lineRateList.get(i).get("COMPARE_NO")));
//						lineRate.put("OVERALL_NO","0%");
//						lineRateLists.add(lineRate);
//					} else {
//						BigDecimal result = STANDARD_TIME.multiply(COMPARE_NUM).divide(new BigDecimal(workTime), 0,
//								RoundingMode.HALF_UP);					
//						lineRate.put("OVERALL_NO",StrKit.toString(lineRateList.get(i).get("COMPARE_NO")));
//						lineRate.put("OVERALL_NO",String.valueOf(result.intValue())+"%");
//						lineRateLists.add(lineRate);
//					}
//
//				}
//
//			}

			allMap.put("lineRateList", lineRateList);

			// 产品生产数量
			List<Map<String, Object>> productNumList = workShopKanbanDao.productNum(whId, dataAuth);
			allMap.put("productNumList", productNumList);

			// AOI不良
			List<Map<String, Object>> aoiBadList = workShopKanbanDao.aoiBad(whId, dataAuth);
			allMap.put("aoiBadList", aoiBadList);

			// 生产直通率对比
			List<Map<String, Object>> massPassRateWorkShopList2 = new ArrayList<Map<String,Object>>();
			List<Map<String, Object>> massPassRateWorkShopList = workShopKanbanDao.linePassRate(whId, dataAuth);
			if (massPassRateWorkShopList.size()>0) {
				List<String> timeNameWorkShops = massPassRateWorkShopList.stream()
						.map(n -> StrKit.toString(n.get("TIME_NAME"))).distinct()
						.collect(Collectors.toList());
				
				
 				timeNameWorkShops.stream().forEach(n -> {
 					
 					//相同时间点下 不同的线体
					List<String> areaIdLists = massPassRateWorkShopList.stream()
							.filter(item -> StrKit.equals(StrKit.toString(item.get("TIME_NAME")),n))
							.map(item -> StrKit.toString(item.get("AREA_ID"))).distinct()
							.collect(Collectors.toList());
					List<BigDecimal>  fpyList =new ArrayList<BigDecimal>();
					areaIdLists.stream().forEach(m ->{
						List<Map<String, Object>> massLineList = massPassRateWorkShopList.stream()
								.filter(k -> StrKit.equals(StrKit.toString(k.get("TIME_NAME")),n))
								.filter(k -> StrKit.equals(StrKit.toString(k.get("AREA_ID")),m))
								.collect(Collectors.toList());

						 BigDecimal fypRate = massLineList.stream()
						    		.map(item-> new BigDecimal(StrKit.toString(item.get("FYP_RATE"))))
						    		.reduce(BigDecimal.ONE, BigDecimal::multiply)
						    		.multiply(new BigDecimal(100))
						    		.setScale(2, RoundingMode.HALF_UP);				 
						 fpyList.add(fypRate);
						 
					});	    
					BigDecimal fyp = fpyList.stream()
						    .reduce(BigDecimal.ZERO, BigDecimal::add) // 将所有元素加起来
						    .divide(BigDecimal.valueOf(fpyList.size()), 2, RoundingMode.HALF_UP);
					fpyList.clear();					
					Map<String, Object>  map =new HashMap<String, Object>();
					map.put("PA_NO",n);
					map.put("PD_RATE",fyp);
					massPassRateWorkShopList2.add(map);
				});
				
			}	
			Collections.sort(massPassRateWorkShopList2, new Comparator<Map<String, Object>>() {
	            @Override
	            public int compare(Map<String, Object> o1, Map<String, Object> o2) {
	                // 假设PA_NO的值是String类型
	                Integer val1 = Integer.valueOf(StrKit.toString(o1.get("PA_NO")));
	                Integer val2 = Integer.valueOf(StrKit.toString(o2.get("PA_NO")));
	                return val1.compareTo(val2);
	            }
	        });
			massPassRateWorkShopList2.stream()
		    .forEach(item ->item.put("PA_NO", item.get("PA_NO") + "点"));
			allMap.put("linePassRateList", massPassRateWorkShopList2);
			//时段产量
			List<Map<String, Object>> timeProductionLists = new ArrayList<Map<String, Object>>();
			timeProductionLists = workShopKanbanDao.timeForWorkShop(whId, dataAuth);
			allMap.put("timeProductionList", timeProductionLists);

			// 预警信息
			List<Map<String, Object>> preWarnInfoList = new ArrayList<Map<String, Object>>();
			preWarnInfoList = workShopKanbanDao.preWarnInfo(whId, dataAuth);
			allMap.put("preWarnInfoList", preWarnInfoList);

			// 线体产量对比
			List<Map<String, Object>> lineRateCompareList =workShopKanbanDao.lineRateCompare(kbCode, dataAuth);
			List<Map<String, Object>> lineRateCompareList1 = new ArrayList<Map<String, Object>>();
			IWrapper<CoArea> cIWrapper = WrapperBuilder.create(CoArea.class);
			cIWrapper.eq(CoArea::getParentId, whId)
			.eq(CoArea::getDataAuth, dataAuth);
			List<CoArea> coAreas = daoSupport.queryForBeanList(cIWrapper);
			if (coAreas.size()>0) {
				for (CoArea coArea : coAreas) {
					List<String> comPareNum = lineRateCompareList.stream()
						    .filter(item -> StrKit.equals(StrKit.toString(item.get("COMPARE_NO")), coArea.getAreaName()))
						    .map(item -> String.valueOf(item.get("COMPARE_NUM")))
						    .collect(Collectors.toList());
					Map<String, Object> map =new HashMap<String, Object>();
					map.put("COMPARE_NO",coArea.getAreaName());
					map.put("COMPARE_NUM", comPareNum.isEmpty() ? "0" : comPareNum.get(0));	
					lineRateCompareList1.add(map);
				}
			}
			allMap.put("lineRateCompareList", lineRateCompareList1);

			// 线体当前生产信息
			List<Map<String, Object>> numberList = workShopKanbanDao.lineNumber(whId, dataAuth, kbCode);
			List<Map<String, Object>> currentLineProductInfoList = new ArrayList<Map<String, Object>>();
			
			List<Map<String, Object>> fpyList = workShopKanbanDao.kanbanMoFPYInfo(dataAuth, whId);

			if (null != numberList && numberList.size() > 0) {
				for (int i = 0; i < numberList.size(); i++) {
					Map<String, Object> map = new HashMap<String, Object>();
					// map.put("NAME", "SERIES");
					map.put("SERIES", numberList.get(i).get("AREA_NAME"));
					// map.put("NAME", "STATUS_NAME");
					map.put("STATUS_NAME", "线体状态");
					// map.put("NAME", "STATUS_VAL");
					map.put("STATUS_VAL", numberList.get(i).get("STATUS_NAME"));
					// map.put("NAME", "TOTAL_VAL");
					map.put("TOTAL_VAL", numberList.get(i).get("PRODUCE_COUNT_QTY"));
					// map.put("NAME", "NOW_VAL");
					if (numberList.get(i).get("PRODUCT_QTY") != null) {
						map.put("NOW_VAL", numberList.get(i).get("PRODUCT_QTY"));
					} else {
						map.put("NOW_VAL", 0);
					}

					// map.put("NAME", "ORDER_NAME");
					map.put("ORDER_NAME", "制令单号");
					// map.put("NAME", "ORDER_NO");
					map.put("ORDER_NO", numberList.get(i).get("MO_NUMBER"));
					// map.put("NAME", "MACHINE_NAME");
					map.put("MACHINE_NAME", "机种");
					// map.put("NAME", "MACHINE_VAL");
					map.put("MACHINE_VAL", numberList.get(i).get("MODEL_CODE"));
					// map.put("NAME", "PPM_NAME");
					
					String moNumber = StrKit.toString(numberList.get(i).get("MO_NUMBER"));
					String areaSn = StrKit.toString(numberList.get(i).get("AREA_SN"));
					String delay=StrKit.toString(numberList.get(i).get("DELAY"));
					if (ppmList.size() >0) {						
						List<Map<String, Object>> moNumberList = ppmList.stream()
					            .filter(k -> StrKit.equals(StrKit.toString(k.get("MO_NUMBER")),moNumber))
					            .filter(k -> StrKit.equals(StrKit.toString(k.get("AREA_SN")),areaSn))
					            .collect(Collectors.toList());					
						if(moNumberList.size() >0) {
							BigDecimal moNumberPpm = moNumberList.stream()
						            .map(k -> new BigDecimal(StrKit.toString(k.get("PPM"))))
						            .reduce(BigDecimal.ONE, BigDecimal::multiply)
							        .setScale(0, RoundingMode.HALF_UP);
							map.put("PPM_VAL", moNumberPpm);
						}else {
							map.put("PPM_VAL", 0);
						}
					}else {
						map.put("PPM_VAL", 0);
					}
					
					
					BigDecimal delayBig=workShopKanbanDao.getAreaRestCountTime(areaSn,dataAuth,delay,moNumber);
					
					map.put("PPM_NAME", "PPM");
					// map.put("NAME", "PPM_VAL");
					
					// map.put("NAME", "TYPE_NAME");
					map.put("TYPE_NAME", "规格");
					// map.put("NAME", "TYPE_VAL");
					map.put("TYPE_VAL", numberList.get(i).get("ITEM_SPEC"));
					// map.put("NAME", "DELAY_NAME");
					map.put("DELAY_NAME", "延时");
					// map.put("NAME", "DELAY_VAL");
					map.put("DELAY_VAL", delayBig);
					// map.put("NAME", "FPY_NAME");
					
					List<Map<String, Object>> massLineList = fpyList.stream()
							.filter(k -> StrKit.equals(StrKit.toString(k.get("AREA_SN")),areaSn))
							.filter(k -> StrKit.equals(StrKit.toString(k.get("MO_NUMBER")),moNumber))
							.collect(Collectors.toList());

					if (massLineList.size()>0) {
						 BigDecimal fypRate = massLineList.stream()
						    		.map(item-> new BigDecimal(StrKit.toString(item.get("FPY"))))
						    		.reduce(BigDecimal.ONE, BigDecimal::multiply)
						    		.multiply(new BigDecimal(100))
						    		.setScale(2, RoundingMode.HALF_UP);		
						 map.put("FPY_VAL", fypRate);
					}else {
						map.put("FPY_VAL", 0);
					}
					map.put("FPY_NAME", "FPY");
					// map.put("NAME", "FPY_NAME1");
					// map.put("FPY_NAME1", "FPY2");
					// map.put("NAME", "FPY_VAL");

					// map.put("NAME", "FPY_VAL1");
					// map.put("FPY_VAL1", numberList.get(0).get("FPY_VAL1"));
					// map.put("NAME", "UPH_NAME");
					map.put("UPH_NAME", "UPH");
					// map.put("NAME", "UPH_VAL");
					map.put("UPH_VAL", "");
					currentLineProductInfoList.add(map);
				}
			}
			allMap.put("currentLineProductInfoList", currentLineProductInfoList);

		return Result.success(allMap);
	}
	
	public BigDecimal getPpmValue(List<Map<String, Object>> ppmList) {
		List<String> areaIds = ppmList.stream()
				.map(n -> StrKit.toString(n.get("AREA_ID"))).distinct()
				.collect(Collectors.toList());
		if (areaIds.size()>0) {
			List<BigDecimal> areaIdPpms=new ArrayList<BigDecimal>(); 
			areaIds.forEach(n -> {
				List<String> moNumbers = ppmList.stream()
						.filter(item -> StrKit.equals(StrKit.toString(item.get("AREA_ID")),n))
						.map(item -> StrKit.toString(item.get("MO_NUMBER"))).distinct()
						.collect(Collectors.toList());
			  
			  if (moNumbers.size() >0){
				  List<BigDecimal> moNumberPpms=new ArrayList<BigDecimal>(); 
				  moNumbers.stream().forEach(m -> {
					    List<Map<String, Object>> numberPpms = ppmList.stream()
					            .filter(k -> StrKit.equals(StrKit.toString(k.get("AREA_ID")), n))
					            .filter(k -> StrKit.equals(StrKit.toString(k.get("MO_NUMBER")), m))
					            .collect(Collectors.toList());
					    BigDecimal moNumberPpm = numberPpms.stream()
					            .map(k -> new BigDecimal(StrKit.toString(k.get("PPM"))))
					            .reduce(BigDecimal.ONE, BigDecimal::multiply)
					            .divide(BigDecimal.valueOf(moNumbers.size()),8,RoundingMode.HALF_UP);
					    moNumberPpms.add(moNumberPpm);
					});
				  
					BigDecimal areaIdPpm = moNumberPpms.stream()
							.reduce(BigDecimal.ZERO, BigDecimal::add)
							.divide(BigDecimal.valueOf(areaIds.size()), 8, RoundingMode.HALF_UP);
					moNumberPpms.clear();
					areaIdPpms.add(areaIdPpm);
			   }
			 });  
			BigDecimal ppm = areaIdPpms.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
			.setScale(0, RoundingMode.HALF_UP);
			areaIdPpms.clear();
			return ppm;
		}
		return new BigDecimal(0);
	}

}
