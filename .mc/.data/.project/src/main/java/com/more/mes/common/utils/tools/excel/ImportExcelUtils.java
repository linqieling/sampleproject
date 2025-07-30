package com.more.mes.common.utils.tools.excel;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.multipart.MultipartFile;

/**
 * 
 * @Title 导入工具类
 * @description 导入工具类
 * @ClassName ImportExcelUtils
 * @author yuqian
 * @version 1.0 developer 2022年10月19日 created
 * @see ImportExcelUtils
 * @since 2022年10月19日
 * @Copyright: Copyright (c) 2022
 * @Company: morelean
 */
public class ImportExcelUtils {/**
	 * @Description: excel导入读取数据，将数据转换为 List<Map<Integer, Object>> 
	 * @param file
	 * @param type excel文档类型 xls或xlsx
	 * @param cellNum 导入的文档的列数
	 * @param startNum 从第几行开始读取数据
	 * @return
	 */
	public static List<Map<Integer, Object>> getExcelListMapData(MultipartFile file, String type, Integer cellNum,Integer startNum) {
		try {
			InputStream is = null;
			Workbook wookbook = null;

			if (type.equals("xls")) {
				is = file.getInputStream();
				wookbook = new HSSFWorkbook(is);
			} else {
				is = file.getInputStream();
				wookbook = new XSSFWorkbook(is);
			}
			// 得到一个工作表
			Sheet sheet = wookbook.getSheetAt(0);
			// 获得表头
			Row rowHead = sheet.getRow(0);
			// 判断表头是否正确
			if (rowHead.getPhysicalNumberOfCells() != cellNum) {
				System.out.println("表头的数量不对!");
			}
			// 获得数据的总行数
			int totalRowNum = sheet.getLastRowNum();
			List<Map<Integer, Object>> listMap = new ArrayList<Map<Integer, Object>>();

			// 获得所有数据 模板前两行不读
			for (int i = startNum; i <= totalRowNum; i++) {
				// 获得第i行对象
				Row row = sheet.getRow(i);
				row.cellIterator();
				// 获得获得第i行第0列的 String类型对象
				Cell cell = row.getCell((short) i);
				Map<Integer, Object> map = new HashMap<Integer, Object>();
				// 获取每个单元格的数据
				for (Integer k = 0; k < cellNum; k++) {
					map.put(k, cell.getRow().getCell(k));
				}
				listMap.add(map);
			}
			return listMap;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

}
