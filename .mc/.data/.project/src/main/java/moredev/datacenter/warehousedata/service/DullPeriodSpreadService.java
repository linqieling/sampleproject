package moredev.datacenter.warehousedata.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import moredev.datacenter.warehousedata.dao.DullPeriodSpreadDao;
import net.bytebuddy.asm.Advice.This;
import oracle.net.aso.k;



/**
 * @Title 呆滞周期分布显示DullPeriodSpread
 * @Description 呆滞周期分布显示
 * @ClassName DullPeriodSpread
 * @Author zwn
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-26 zwn 创建类 
 */
public class DullPeriodSpreadService {
	
	private Logger logging = LoggerFactory.getLogger(This.class);
	
	
	/**
	 * 呆滞周期分布条件查询结果
	 * @param whCode 仓库
	 * @param itemAttr 生产分类
	 * @param itemCode  物料料号
	 * @param itemGenre 物料分组
	 * @param itemType 存货类别
	 * @param dullPeriod 呆滞周期
	 * @param dullNum  呆滞数量
	 * @param dullRate 呆滞周期比例分布
	 * @return
	 */
	public  List<Map<String, Object>> censusDullPeriodSpread(String  whCode,String itemAttr,String itemCode,String itemGenre,
			String itemType,String dullPeriod,String dullNum,String dullRate,String dataAuth) {
		DullPeriodSpreadDao dullSSDao = new DullPeriodSpreadDao();
		 List<Map<String, Object>> dullpsList= dullSSDao.queryDullPeriodSpreadList(whCode, itemAttr, itemCode, itemGenre,
				itemType, dullPeriod, dullNum, dullRate, dataAuth);
		 List<Map<String, Object>> list=  new ArrayList<>();
		 //对数据进行处理
		 for (Map<String, Object> map : dullpsList) {
			 
			 Map<String,Object>  addMap = new HashMap<>();
			 //转换大小写   
			 for(String key:  map.keySet()) {
//				if( key.equals("DULLNUM")) {
//					addMap.put("dullnum", map.get("DULLNUM"));
//				}
//				
//				if( key.equals("DULLPERIOD")) {
//					addMap.put("dullPeriod", map.get("DULLPERIOD"));
//				}
				
				if( key.equals("DULLRATE")) {
					String aString =  map.get("DULLRATE").equals("%")?"0%":(String) map.get("DULLRATE");
					String[] split = aString.split("\\.");
					if(split[0].equals("")) {						
						addMap.put(key.toLowerCase(), "0" + aString);
					} else {
						addMap.put(key.toLowerCase(), aString);
					}
				}
				else if (key.equals("MONTH_COUNT")) {
					
				}
				else {
					addMap.put(key.toLowerCase(), map.get(key));
				}
			
//				dullpsList.remove(map);
				
				
			 }
				list.add(addMap);

			
		}
		
		
		return list;
	}
	
	
	
	
	
	
	
	

}
