package moredev.common.execl;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;

import com.more.fw.api.cache.CachingService;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.log.BussLogger;

/**
 * 
 * @Title 分页sheet线程处理
 * @description 分页sheet线程处理
 * @ClassName PageTaskThread
 * @author wzy
 * @version 1.0 developer 2023年7月12日 created
 * @see PageTaskThread
 * @Company: morelean
 */
public class PageTaskThread extends Thread {
	private  static final Log log = LogFactory.getLog(PageTaskThread.class);
	private CountDownLatch countDownLatch;
	private Sheet sheet;
	private CellStyle textStyle;
	private List<Map<String, Object>> resList;
	private CellStyle headTextStyle;
	private Map<String, String> keyHeadMap;
	private String pageId;
	private String userId;
	private int totalCount;
	private Integer indexCount;
	public PageTaskThread(CountDownLatch countDownLatch2, Sheet sheet, List<Map<String, Object>> resList,
			CellStyle headTextStyle, CellStyle textStyle, Map<String, String> keyHeadMap, String pageId,
			String userId,int totalCount,Integer countindex) {
		this.countDownLatch = countDownLatch2;
		this.sheet = sheet;
		this.resList = resList;
		this.textStyle = textStyle;
		this.headTextStyle = headTextStyle;
		this.keyHeadMap = keyHeadMap;
		this.pageId = pageId;
		this.userId = userId;
		this.totalCount=totalCount;
		this.indexCount=countindex;
		log.info("王毅进度条测试----"+countindex);
	}

	@Override
	public void run() {

		try {
			// 获取CachingService对象
			CachingService cachingService = ServiceFacade.getCachingService();
			Map<String, Object> headMap = this.resList.get(0);
			// 设置表头
			log.info("王毅进度条测试----"+indexCount);
			Row hdrow = sheet.createRow(0);
			int i = 0;
			for (String columnName : headMap.keySet()) {
				
				// sheet.autoSizeColumn(i);//列设置自动调整宽度
				Cell cell = hdrow.createCell(i);
				cell.setCellStyle(headTextStyle);
				// cell.setCellType(XSSFCell.CELL_TYPE_STRING);
				// cell.setCellValue(getColumnText(columnName));
				cell.setCellValue(columnName);
				i++;
			}
			int total_count = resList.size();
			for (int index = 0; index < total_count; index++) {
				Map<String, Object> map = resList.get(index);
				// 设置内容
				Row row = sheet.createRow(index + 1);
				i = 0;
				for (String columnName : map.keySet()) {
					if (!"RN".equals(columnName)) {
						Cell cell = row.createCell(i);
						cell.setCellStyle(textStyle);
						// cell.setCellType(XSSFCell.CELL_TYPE_STRING);
						cell.setCellValue(map.get(columnName) == null ? "" : map.get(columnName).toString());
						// cell.setCellValue(map.get(columnName).toString());
						i++;
						cell = null;
					}
				}
				row = null;
				map = null;
				log.info("王毅进度条测试----"+indexCount);
				double progress = Double.valueOf(indexCount++) / Double.valueOf(totalCount);// * Double.valueOf(100);
				String progressBar = String.format("%.2f", progress);
				// 往缓存写入数据
				cachingService.put("export_" + pageId + "_" + userId, "export_" + pageId + "_" + userId, progressBar);
			}
//            //设置自适应
//            i = 0;
//            for(String columnName : headMap.keySet()) {
//                sheet.autoSizeColumn(i);//列设置自动调整宽度
//                sheet.setColumnWidth(i, sheet.getColumnWidth(i) * 15 / 10);
//                i++;
//            }
		} catch (Exception e) {
			BussLogger.productError(this.getClass(), e);
			e.printStackTrace();
		} finally {
			// 清空释放内存
			resList.clear();//
			resList = null;
			this.sheet = null;
			this.headTextStyle = null;
			this.headTextStyle = null;
			if (countDownLatch != null) {
				countDownLatch.countDown();
			}
		}
	}
	// 获取表头描述
	private String getColumnText(String columnName) {
		if (keyHeadMap != null && keyHeadMap.size() > 0) {
			if (keyHeadMap.get(columnName) != null) {
				return keyHeadMap.get(columnName);
			}
		}
		return columnName;
	}

}
