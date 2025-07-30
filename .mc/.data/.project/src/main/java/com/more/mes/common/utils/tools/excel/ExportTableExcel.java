package com.more.mes.common.utils.tools.excel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.buss.view.ModelRequestContext;

/**
 * 
 * @Title execl导出调用类
 * @description execl导出调用类
 * @ClassName ExportTableExcel
 * @author yuqian
 * @version 1.0 developer 2022年3月29日 created
 * @see ExportTableExcel
 * @since 2022年3月29日
 * @Copyright: Copyright (c) 2022
 * @Company: morelean
 */
public class ExportTableExcel {

	/**
	 * 导出excel
	 * @param modelAction
	 * @param modelService
	 * @param tableName 表名
	 * @param mMap 表头
	 * @param resList 数据
	 * @return
	 */
	public void exportExcel(ModelRequestContext context,String tableName,Map<String,String> mMap,List<Map> resList) {
	//public String exportExcel(ModelRequestContext context,String tableName,Map<String,String> mMap,List<Map> resList) {
		Map<String, Map<String, String>> mHeadMap = new HashMap<String, Map<String, String>>();
		Map<String, List<Map>> mTableMap = new HashMap<String, List<Map>>();
		mHeadMap.put(tableName, mMap);
		mTableMap.put(tableName, resList);
		ExcelOperator eo = new ExcelOperator();
		try {
			eo.mHeadMap = mHeadMap;
			eo.downLoadExcel(context.getResponse(), mTableMap,tableName);
		} catch (Exception e) {
			e.printStackTrace();
		}
		//return ModelAction.AJAX;
	}
}
