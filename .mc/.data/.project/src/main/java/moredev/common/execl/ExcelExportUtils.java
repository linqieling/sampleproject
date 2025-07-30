package moredev.common.execl;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.imageio.ImageIO;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.commons.io.IOUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFClientAnchor;
import org.apache.poi.hssf.usermodel.HSSFPatriarch;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.ClientAnchor;
import org.apache.poi.ss.usermodel.ClientAnchor.AnchorType;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.Drawing;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.Picture;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;

import com.more.fw.api.cache.CachingService;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.file.model.UploadFile;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.IoKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.common.utils.file.FileUtil;
import com.more.mes.util.db.EnumDbType;
import com.more.mes.util.log.BussLogger;


import moredev.common.cls.commonmode.MCConstants;
import moredev.common.execl.model.vo.ExportPhotoVo;
import moredev.defaultmodule.util.tableoperateloger.model.entity.ExportTaskProgress;

/**
 * 
 * @Title 导出工具类
 * @description 导出工具类 支持多个sql 自动执行，分数据量分线程下载，支持2003和2007
 * @ClassName ExcelExportUtils
 * @author wzy
 * @see ExcelExportUtils
 * @since 2023年7月12日
 * @Copyright: Copyright (c) 2020
 * @Company:
 */
public class ExcelExportUtils {
	private final Log log = LogFactory.getLog(ExcelExportUtils.class);
	// 最大记录数,超过最大记录数,进行报错提示
	private int MAX_RECORD_NUM = 30000000;//
	// 每个sheet 的记录数，每次sheet进行一次查询
	private int pageSize = 60000;
	// 导出的execl文件名
	private String fileName;
	// execl的字段转换的表头
	private Map<String, HashMap<String, String>> mKeyHeadMap;
	// execl的数据集合
	private Map<String, LinkedHashMap<String, String>> mHeadMap;

	// execl2007
	private SXSSFWorkbook sWorkbook = new SXSSFWorkbook(500);;

	// execl2003
	private HSSFWorkbook workBook = new HSSFWorkbook();;
	// 页面ID
	private String page_id;
	// shhet标题
	private List<String> listSheetName = new ArrayList<String>();

	// 执行sql语句的集合
	private List<String> listSql = new ArrayList<String>();
	// 执行sql语句的参数集合,参数为空时，实例化空的对象
	private List<Map<String, Object>> listParam = new ArrayList<Map<String, Object>>();

	// 保存哪个列数加载图片
	private List<ExportPhotoVo> picturesParam = new ArrayList<ExportPhotoVo>();
	// 要保存的图片集合
	private List<Map<String, String>> pictures;

	// 导出文件扩展名 当查询的记录数超过65535时，需要xlsx格式
	private String extensionName = "xls";

	// 是否保存文件
	private boolean isSavaFile = false;

	// 是否允许导出
	private boolean isExport = true;
	// 不允许导出的提示信息
	private String errorMsg;
	// 是否取消当前任务
	private boolean isCancel = false;

	// 导出参数
	private Map<String, Object> param;
	//多任务导入总记录数
  private  int count;
  //进度条数量统计
  private  volatile Integer countindex=0;
	

	/**
	 * @param fileName 文件名
	 * @param pageId   页面ID
	 */
	public ExcelExportUtils(String fileName, String pageId) {
		mHeadMap = new HashMap<String, LinkedHashMap<String, String>>();
		mKeyHeadMap = new HashMap<String, HashMap<String, String>>();
		this.page_id = pageId;
		if (fileName.lastIndexOf(".") != -1) {
			String extensionName = fileName.substring(fileName.lastIndexOf(".") + 1);// 获取扩展名
			this.extensionName = extensionName.toLowerCase();
			this.fileName = fileName;
		} else {
			this.fileName = fileName + "." + this.extensionName;
		}
	}

	/**
	 * @param fileName 文件名
	 * @param pageId   页面ID
	 * @param param    导出参数
	 */
	public ExcelExportUtils(String fileName, String pageId, Map<String, Object> param) {
		mHeadMap = new HashMap<String, LinkedHashMap<String, String>>();
		mKeyHeadMap = new HashMap<String, HashMap<String, String>>();
		this.page_id = pageId;
		if (fileName.lastIndexOf(".") != -1) {
			String extensionName = fileName.substring(fileName.lastIndexOf(".") + 1);// 获取扩展名
			this.extensionName = extensionName.toLowerCase();
			this.fileName = fileName;
		} else {
			this.fileName = fileName + "." + this.extensionName;
		}
		this.param = param;
	}

	/**
	 * @param fileName   文件名
	 * @param isSaveFile 是否把文件保存到本地
	 * @param pageId     页面ID
	 */
	public ExcelExportUtils(String fileName, String pageId, boolean isSaveFile) {
		mHeadMap = new HashMap<String, LinkedHashMap<String, String>>();
		mKeyHeadMap = new HashMap<String, HashMap<String, String>>();
		this.page_id = pageId;
		if (fileName.lastIndexOf(".") != -1) {
			String extensionName = fileName.substring(fileName.lastIndexOf(".") + 1);// 获取扩展名
			this.extensionName = extensionName.toLowerCase();
			this.fileName = fileName;
		} else {
			this.fileName = fileName + "." + this.extensionName;
		}
		this.isSavaFile = isSaveFile;
	}

	/**
	 * @param fileName   文件名
	 * @param isSaveFile 是否把文件保存到本地
	 * @param pageId     页面ID
	 * @param param      导出参数
	 */
	public ExcelExportUtils(String fileName, String pageId, boolean isSaveFile, Map<String, Object> param) {
		mHeadMap = new HashMap<String, LinkedHashMap<String, String>>();
		mKeyHeadMap = new HashMap<String, HashMap<String, String>>();
		this.page_id = pageId;
		if (fileName.lastIndexOf(".") != -1) {
			String extensionName = fileName.substring(fileName.lastIndexOf(".") + 1);// 获取扩展名
			this.extensionName = extensionName.toLowerCase();
			this.fileName = fileName;
		} else {
			this.fileName = fileName + "." + this.extensionName;
		}
		this.isSavaFile = isSaveFile;
		this.param = param;
	}

	/**
	 * @param fileName 文件名
	 * @param pageSize 每个sheet的行数
	 * @param pageId   页面ID
	 * @param param    导出参数
	 */
	public ExcelExportUtils(String fileName, String pageId, int pageSize, Map<String, Object> param) {
		mHeadMap = new HashMap<String, LinkedHashMap<String, String>>();
		mKeyHeadMap = new HashMap<String, HashMap<String, String>>();
		this.pageSize = pageSize;
		this.page_id = pageId;
		if (fileName.lastIndexOf(".") != -1) {
			String extensionName = fileName.substring(fileName.lastIndexOf(".") + 1);// 获取扩展名
			this.extensionName = extensionName.toLowerCase();
			this.fileName = fileName;
		} else {
			this.fileName = fileName + "." + this.extensionName;
		}
		this.param = param;
	}

	/**
	 * @param fileName   文件名
	 * @param pageSize   每个sheet的行数
	 * @param isSaveFile 是否把文件保存到本地
	 * @param pageId     页面ID
	 */
	public ExcelExportUtils(String fileName, String pageId, int pageSize, boolean isSaveFile) {
		mHeadMap = new HashMap<String, LinkedHashMap<String, String>>();
		mKeyHeadMap = new HashMap<String, HashMap<String, String>>();
		this.pageSize = pageSize;
		this.page_id = pageId;
		if (fileName.lastIndexOf(".") != -1) {
			String extensionName = fileName.substring(fileName.lastIndexOf(".") + 1);// 获取扩展名
			this.extensionName = extensionName.toLowerCase();
			this.fileName = fileName;
		} else {
			this.fileName = fileName + "." + this.extensionName;
		}
		this.isSavaFile = isSaveFile;
	}

	/**
	 * @param fileName   文件名F
	 * @param pageSize   每个sheet的行数
	 * @param isSaveFile 是否把文件保存到本地
	 * @param pageId     页面ID
	 * @param param      导出参数
	 */
	public ExcelExportUtils(String fileName, String pageId, int pageSize, boolean isSaveFile,
			Map<String, Object> param) {
		mHeadMap = new HashMap<String, LinkedHashMap<String, String>>();
		mKeyHeadMap = new HashMap<String, HashMap<String, String>>();
		this.pageSize = pageSize;
		this.page_id = pageId;
		if (fileName.lastIndexOf(".") != -1) {
			String extensionName = fileName.substring(fileName.lastIndexOf(".") + 1);// 获取扩展名
			this.extensionName = extensionName.toLowerCase();
			this.fileName = fileName;
		} else {
			this.fileName = fileName + "." + this.extensionName;
		}
		this.isSavaFile = isSaveFile;
		this.param = param;
	}


	/**
	 * 
	 * 读取内容mapList的内容并存到对应的 workBook2003/2007 上
	 * 
	 * @param userId
	 * @param pageId
	 * 
	 * @param mapList 数据集合
	 * @return
	 * @throws Exception
	 */
	private void convertToExcel(String sheetName, List<Map<String, Object>> resList, ExportPhotoVo exportPhoto,
			String pageId, String userId)
			throws Exception {
		if (this.extensionName.equals("xlsx")) {
			convertToExcel2007(sheetName, resList, pageId, userId);
		} else {
			convertToExcel2003(sheetName, resList, exportPhoto, pageId, userId);
		}
		resList.clear();
	}

	/**
	 * 
	 * 读取内容mapList的内容并存到workBook2007 上
	 * 
	 * @param userId
	 * @param pageId
	 * 
	 * @param mapList 数据集合
	 * @return
	 * @throws Exception
	 */
	private void convertToExcel2007(String sheetName, List<Map<String, Object>> resList, String pageId, String userId) {
		if (resList.size() > 0) {
			// 创建HSSFWorkbook对象(excel的文档对象)
			Sheet sheet = null;
			// HSSFSheet sheet= null;
			CellStyle textStyle = getTextStyle(sWorkbook);// 内容单元格样式
			CellStyle headTextStyle = getHeadTextStyle(sWorkbook);// 表头单元格样式 加粗

			sheet = sWorkbook.createSheet(sheetName);
			// 设置表头
			Row hdrow = sheet.createRow(0);
			LinkedHashMap<String, String> headMap = mHeadMap.get(sheetName);
			int i = 0;
			for (String columnName : headMap.keySet()) {
				sheet.autoSizeColumn(i);// 列设置自动调整宽度
				Cell cell = hdrow.createCell(i);
				cell.setCellStyle(headTextStyle);
				// cell.setCellType(XSSfcXSSFCell);
				cell.setCellValue(getColumnText(sheetName, columnName));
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

						i++;
					}
				}
			}
			// 设置自适应
			int size = headMap.keySet().size();
			for (int j = 0; j < size; j++) {
				sheet.autoSizeColumn(j);// 列设置自动调整宽度
				int colWidth = sheet.getColumnWidth(j);
				if (colWidth > 30 * 256) {
					// 2021-11-18 wzy 防止字段太长-导致导出失败
					sheet.setColumnWidth(j, sheet.getColumnWidth(j) * 12 / 10);
				} else {
					sheet.setColumnWidth(j, 6000);
				}

			}
		}

	}

	/**
	 * 
	 * 读取内容mapList的内容并存到workBook2003 上
	 * 
	 * @param userId
	 * @param pageId
	 * 
	 * @param mapList 数据集合
	 * @return
	 * @throws Exception
	 * 
	 */
	@SuppressWarnings({})
	private void convertToExcel2003(String sheetName, List<Map<String, Object>> resList, ExportPhotoVo exportPhoto,
			String pageId, String userId)
			throws Exception {
		// 获取CachingService对象
		CachingService cachingService = ServiceFacade.getCachingService();
		// Sheet sheet = null;
		HSSFSheet sheet = null; // = wb.createSheet("sheet1");
		CellStyle textStyle = getTextStyle(workBook);// 内容单元格样式
		CellStyle headTextStyle = getHeadTextStyle(workBook);// 表头单元格样式 加粗

		sheet = workBook.createSheet(sheetName);
		// 画图的顶级管理器，一个sheet只能获取一个（一定要注意这点）
		HSSFPatriarch patriarch = sheet.createDrawingPatriarch();
		ByteArrayOutputStream byteArrayOut = new ByteArrayOutputStream();
		// 设置表头
		Row hdrow = sheet.createRow(0);
		LinkedHashMap<String, String> headMap = mHeadMap.get(sheetName);
		int i = 0;
		for (String columnName : headMap.keySet()) {
			sheet.autoSizeColumn(i);// 列设置自动调整宽度

			Cell cell = hdrow.createCell(i);
			cell.setCellStyle(headTextStyle);
			// cell.setCellType(XSSFCell.CELL_TYPE_STRING);
			cell.setCellValue(getColumnText(sheetName, columnName));

			i++;
		}

		int total_count = resList.size();
		int totalcount=totalCount();
		for (int index = 0; index < total_count; index++) {
			Map<String, Object> map = resList.get(index);

			// 设置内容
			Row row = sheet.createRow(index + 1);
			i = 0;
			for (String columnName : map.keySet()) {
				if (!"RN".equals(columnName)) {
					if (String.valueOf(i).equals(exportPhoto.getPhotoCell())) {
						BufferedImage bufferImg = null;
						HSSFClientAnchor anchor = null;
						Cell cell = row.createCell(i);
						if (StrKit.isNotBlank(map.get(columnName))) {
							File[] files = new File[1];
							files[0] = new File(exportPhoto.getPhotoPath() + "/"
									+ (map.get(columnName) == null ? "" : map.get(columnName).toString()));
							File[] file = (File[]) files;
							// 如果文件夹不存在则创建
							if (!files[0].exists() && !files[0].isDirectory()) {
								cell.setCellValue("");
								i++;
								continue;
							}
							if (file == null || file.length == 0) {
								cell.setCellValue("");
							} else {
								HSSFCellStyle style = workBook.createCellStyle();
								style.setVerticalAlignment(VerticalAlignment.CENTER);
								style.setAlignment(HorizontalAlignment.CENTER);
								row.setHeightInPoints(150);
								for (int x = 0; x < file.length; x++) {
									if (x > 0) {
										cell = row.createCell(i);
										cell.setCellStyle(style);
									}
									bufferImg = ImageIO.read(file[x]);
									ImageIO.write(bufferImg, "jpg", byteArrayOut);
									anchor = new HSSFClientAnchor(0, 0, 1023, 255, (short) i, row.getRowNum(),
											(short) i, row.getRowNum());
									anchor.setAnchorType(AnchorType.DONT_MOVE_AND_RESIZE);
									patriarch.createPicture(anchor, workBook.addPicture(byteArrayOut.toByteArray(),
											HSSFWorkbook.PICTURE_TYPE_JPEG));

								}

							}
						} else {
							cell.setCellValue("");
						}
					} else {
						Cell cell = row.createCell(i);
						cell.setCellStyle(textStyle);

						// cell.setCellType(XSSFCell.CELL_TYPE_STRING);
						cell.setCellValue(map.get(columnName) == null ? "" : map.get(columnName).toString());
					}
					i++;
				}
			}
			//double progress = Double.valueOf(index + 1) / Double.valueOf(total_count);// * Double.valueOf(100);
//多任务导出进度条问题  wy2023/4/23
			
			double progress = Double.valueOf(++countindex) / Double.valueOf(totalcount);// * Double.valueOf(100);
			log.error("wycountindex--------"+countindex);
			log.error("wytotalcount--------"+totalcount);
			log.error("wyprogress--------"+progress);
			String progressBar = String.format("%.2f", progress);
//			log.info("progressBar::" + progressBar);
			// 往缓存写入数据
			cachingService.put("export_" + pageId + "_" + userId, "export_" + pageId + "_" + userId, progressBar);
		}
//		log.info("convertToExcel2003::" + "export_" + pageId + "_" + userId);
		// 设置自适应
		int size = headMap.keySet().size();
		for (int j = 0; j < size; j++) {
			// 往缓存写入数据
			cachingService.put("export_" + pageId + "_" + userId, "export_" + pageId + "_" + userId, "OK:列自适应中。。");
			if (String.valueOf(j).equals(exportPhoto.getPhotoCell())) {
				sheet.autoSizeColumn(j);// 列设置自动调整宽度
				sheet.setColumnWidth(j, sheet.getColumnWidth(j) * 150 / 10);
			} else {
				sheet.autoSizeColumn(j);// 列设置自动调整宽度
				int colWidth = sheet.getColumnWidth(j);
				// 2021-11-18 wzy 防止字段太长-导致导出失败
				if (colWidth > 30 * 256) {
					sheet.setColumnWidth(j, sheet.getColumnWidth(j) * 12 / 10);
				} else {
					sheet.setColumnWidth(j, 6000);
				}

			}

		}
	}

	/**
	 * 
	 * 设置内容样式
	 *
	 * @param workBook
	 * @return
	 */
	private CellStyle getTextStyle(Workbook workBook) {
		CellStyle textStyle = workBook.createCellStyle();// 内容单元格样式
		DataFormat dataFormat = workBook.createDataFormat();
		textStyle.setDataFormat(dataFormat.getFormat("@"));
		textStyle.setWrapText(true);// 换行
		// 设置边框
		textStyle.setBorderBottom(BorderStyle.THIN);
		textStyle.setBorderTop(BorderStyle.THIN);
		textStyle.setBorderRight(BorderStyle.THIN);
		textStyle.setBorderLeft(BorderStyle.THIN);
		return textStyle;
	}

	/**
	 * 
	 * 设置表头样式
	 *
	 * @param workBook
	 * @return
	 */
	private CellStyle getHeadTextStyle(Workbook workBook) {
		CellStyle headTextStyle = workBook.createCellStyle();// 表头单元格样式 加粗
		DataFormat headDataFormat = workBook.createDataFormat();
		headTextStyle.setDataFormat(headDataFormat.getFormat("@"));

		Font font = workBook.createFont();// 设置字体
		// font.setBold
		// font.setBoldweight(XSSFFont.BOLDWEIGHT_BOLD);
		headTextStyle.setFont(font); // 设置粗体

		// 设置边框
		headTextStyle.setBorderBottom(BorderStyle.THIN);
		headTextStyle.setBorderTop(BorderStyle.THIN);
		headTextStyle.setBorderRight(BorderStyle.THIN);
		headTextStyle.setBorderLeft(BorderStyle.THIN);
		return headTextStyle;
	}

	// 获取表头描述
	private String getColumnText(String sheetName, String columnName) {
		if (mKeyHeadMap != null && mKeyHeadMap.size() > 0) {
			Map<String, String> headMap = this.mKeyHeadMap.get(sheetName);
			if (headMap != null && headMap.size() > 0) {
				if (headMap.get(columnName) != null) {
					return headMap.get(columnName);
				}
			}
		}
		return columnName;
	}

	public Map<String, String> downLoadExcel(HttpServletResponse response, String userId) throws Exception {
		return this.downLoadExcel(null, response, userId);
	}

	public Map<String, String> downLoadExcel(HttpSession session, HttpServletResponse response, String userId)
			throws Exception {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		// 获取CachingService对象
		CachingService cachingService = ServiceFacade.getCachingService();
		// 往缓存写入数据
		cachingService.put("export_" + this.page_id + "_" + userPrincipal.getUserId(),
				"export_" + this.page_id + "_" + userPrincipal.getUserId(), 0);
		log.info("downLoadExcel111:::" + "export_" + this.page_id + "_" + userPrincipal.getUserId());
		long beginTime = System.currentTimeMillis();
		Map<String, String> result = new HashMap<String, String>();
		if (this.listSql.size() > 0) {
			sWorkbook.setCompressTempFiles(true);
			int totalCount = totalCount();
			// 保存到数据库
			if (chkTaskExists(this.page_id)) {
				if (isSavaFile) {
					insertTask(userId);// 插入任务
				}
				int size = this.listSql.size();
				for (int i = 0; i < size; i++) {
					// 判断是否取消当前 否 继续执行任务
					if (!getIsCancel(session)) {
						String sql = this.listSql.get(i);
						String sheetName = this.listSheetName.get(i);
						Map<String, Object> paramMap = this.listParam.get(i);
						this.picturesParam.get(i);
						QuerySql(session, i + 1, sheetName, sql, paramMap, this.picturesParam.get(i),
								userPrincipal.getUserId(),totalCount);
					}
				}
				// sql没有报错的话，再进行数量的验证
				if (isExport) {
					// 判断导出sheet的数量>0
					int sheetSize = 0;
					if (this.extensionName.equals("xlsx")) {
						sheetSize = sWorkbook.getNumberOfSheets();
					} else {
						sheetSize = workBook.getNumberOfSheets();
					}
					if (sheetSize == 0) {
						isExport = false;
						errorMsg = "SQL查询结果为空";
					}
				}
				// 取消任务标记 更新任务状态
				if (getIsCancel(session) || "SQL查询结果为空".equals(errorMsg) || "执行SQL异常".equals(errorMsg)) {
					cancelTask();
				}
			} else {
				this.isExport = false;
				this.errorMsg = "当前页面已存在导出任务，请等当前页面任务完成后再操作";
			}
		}

		if (this.isExport) {
			export(response, result, userPrincipal.getUserId());
		} else {
			result.put("res", "NG");
			result.put("msg", this.errorMsg);
		}
		long endTime = System.currentTimeMillis();
		BussLogger.productInfo(this.getClass(), "downLoadExcel执行时间：" + (endTime - beginTime) / 500);
		return result;
	}

	/**
	 * 
	 * 根据页面id判断 是否已存在任务 2021-06-28 xk 修改判断条件
	 *
	 * @param pageId
	 * @return
	 */
	@SuppressWarnings("unchecked")
	private boolean chkTaskExists(String pageId) {
		boolean result = false;
		// 判断是否保存文件
		if (isSavaFile) {
			JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			JdbcTransactionStatus status = null;
			try {
				String sql = "select count(1) from T_EXPORT_TASK_PROGRESS where PAGE_ID=? and TASK_STATE = '1'";
				int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { this.page_id });
				if (count == 0) {
					result = true;
					// 判断当前页面的 任务量是否超过10个，超过的话，删除掉最早的一个(取消的优先删除)
					sql = "select ID from T_EXPORT_TASK_PROGRESS where PAGE_ID=? and TASK_STATE in('2','3') order by TASK_STATE desc ,CREATE_TIME asc";
					List<ExportTaskProgress> list = ServiceFacade.getDaoSupport().queryForBeanList(sql,
							new Object[] { this.page_id }, ExportTaskProgress.class);
					if (list.size() > 9) {
						status = transactionManager.getTransaction();
						ExportTaskProgress progress = new ExportTaskProgress();
						progress.setId(list.get(0).getId());
						ServiceFacade.getDaoSupport().delete(progress);
						transactionManager.commit(status);
					}
				}
			} catch (Exception e) {
				transactionManager.rollback(status);
				e.printStackTrace();
			}
		} else {
			result = true;
		}

		return result;
	}


	/**
	 * 
	 * 插入任务
	 *
	 */
	@SuppressWarnings("unchecked")
	private void insertTask(String userId) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			ExportTaskProgress exportTask = new ExportTaskProgress();
			AppToolService appToolService = ServiceFacade.getAppToolService();
			status = transactionManager.getTransaction();
			appToolService.addSysDefCol(exportTask, userPrincipal);
			exportTask.setPageId(this.getPage_id());
			exportTask.setTaskQty(new BigDecimal(this.listSql.size()));
			exportTask.setCurTaskQty(new BigDecimal(1));
			exportTask.setCurTaskProgress(new BigDecimal(0));
			exportTask.setTaskState("1");
			exportTask.setTotalTaskProgress(new BigDecimal(0));
			exportTask.setParam(JsonKit.toJson(param));// HttpUtil.map2json(param)
			ServiceFacade.getDaoSupport().insert(exportTask);
			transactionManager.commit(status);
		} catch (Exception e) {
			transactionManager.rollback(status);
			e.printStackTrace();
		}
	}

	/**
	 * 
	 * 判断是否取消任务
	 *
	 * @return true 取消任务 false 没有取消任务
	 */
	public boolean getIsCancel(HttpSession session) {
		// 没有取消任务
		if (!isCancel) {
			// 到session里面判断
			if (null != session && StrKit.isNotBlank(session.getAttribute(this.page_id + "flag"))) {
				if ("true".equals(session.getAttribute(this.page_id + "flag"))) {
					isCancel = true;
				}
			}
		}
		return isCancel;
	}

	/**
	 * 执行sql语句 返回集合 List<Map<String,Object>>
	 * 
	 * @param sql
	 * @return
	 */
	@SuppressWarnings("unchecked")
	private void QuerySql(HttpSession session, int seq, String sheetName, String sql, Map<String, Object> paramMap,
			ExportPhotoVo exportPhoto, String userId,int totalCount) {
		// List<Map<String,Object>> list = null;
		try {
			Map<String, Object> updateParam = new HashMap<String, Object>();
			// 判断sql的记录数合法
			String countSql = "select count(1) COUNT from (" + sql + ") T";
			List<Map<String, Object>> countList = ServiceFacade.getDaoSupport().queryForMapList(countSql, paramMap);
			int count = Integer.parseInt(countList.get(0).get("COUNT").toString());
//			count = 1000000;
			if (count > this.MAX_RECORD_NUM) {
				isExport = false;
				errorMsg = "记录数超过最大导出数";
			} else if (count == 0) {
//                isExport = false;
//                errorMsg = "SQL查询结果为空";
				ExportTaskProgress exportTask = new ExportTaskProgress();
				if (isSavaFile) {
					if (seq == this.listSql.size()) {
						exportTask.setCurTaskProgress(new BigDecimal(100));
						exportTask.setTotalTaskProgress(new BigDecimal(100));
					} else {
						exportTask.setCurTaskQty(new BigDecimal(seq + 1));
						exportTask.setTotalTaskProgress(
								BigDecimal.valueOf(Math.round((float) seq * 100 / this.listSql.size())));
					}
					this.updataTask(exportTask);
				}

			} else {
				if (this.extensionName.equals("xls") && this.pageSize > 65535) {
					isExport = false;
					errorMsg = "xls格式的分页数不能超过65535";
				} else {
					// 记录事超过分页数
					if (count > this.pageSize) {
						int size = this.pageSize;
						int countSqlNum = count % size == 0 ? count / size : count / size + 1;// 生成几个sheet
						// list=new ArrayList<Map<String,Object>>();
						long beginTime = System.currentTimeMillis();
						CountDownLatch countDownLatch = new CountDownLatch(countSqlNum);
						int threadNum = 1;
						if (countSqlNum > 20) {
							threadNum = countSqlNum / 10 > 15 ? 15 : countSqlNum / 10;
						}
						
						ExecutorService executor = Executors.newFixedThreadPool(threadNum);// 开多少个线程

						Sheet sheet = null;
						CellStyle headTextStyle = null;
						CellStyle textStyle = null;
						List<Thread> listThreads = new ArrayList<Thread>();
						for (int i = 0; i < countSqlNum; i++) {
							// 没有取消任务
							if (!getIsCancel(session)) {
								int minNum = i * this.pageSize;
								int maxNum = (i + 1) * this.pageSize;
								long beginTime2 = System.currentTimeMillis();
								String newSql = "select * from (select row_rn.*, rownum rn from (" + sql + ")"
										+ "  row_rn where rownum <= " + maxNum + ") where rn > " + minNum;
								if (EnumDbType.PG_DB_TYPE.getDbType()
										.equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
									newSql = "select * from (" + sql + ") t limit offset+" + (maxNum - minNum)
											+ " offset " + minNum;
								}
								List<Map<String, Object>> tempList = ServiceFacade.getDaoSupport()
										.queryForMapList(newSql, paramMap);
								long endTime = System.currentTimeMillis();
								BussLogger.productInfo(this.getClass(),
										"QuerySql执行时间：" + (endTime - beginTime2) / 1000 + ";" + newSql);

								if (this.extensionName.equals("xlsx")) {
									sheet = this.sWorkbook.createSheet(sheetName + i);
									headTextStyle = this.getHeadTextStyle(sWorkbook);
									textStyle = this.getTextStyle(sWorkbook);
								} else {
									sheet = this.workBook.createSheet(sheetName + i);
									headTextStyle = this.getHeadTextStyle(workBook);
									textStyle = this.getTextStyle(workBook);
								}
								Map<String, String> keyHeadMap = mKeyHeadMap.get(sheetName);
								log.info("wy------"+countindex);
								Thread thread = new PageTaskThread(countDownLatch, sheet, tempList, headTextStyle,
										textStyle, keyHeadMap, this.page_id, userId,totalCount,countindex);
								executor.execute(thread);
								listThreads.add(thread);
								BussLogger.productInfo(this.getClass(), "listThreads size：" + listThreads.size());
								if (isSavaFile) {
									Map<String, Object> CuruPdateParam = new HashMap<String, Object>();

									float curTaskProgress = Math.round((float) (i + 1) * 100 / countSqlNum);
									float totalTaskProgress = Math.round((float) (seq - 1) / this.listSql.size())
											+ curTaskProgress;
									ExportTaskProgress exportTask = new ExportTaskProgress();
									exportTask.setCurTaskProgress(new BigDecimal(StrKit.toString(curTaskProgress)));// 当前进度
									exportTask.setTotalTaskProgress(new BigDecimal(StrKit.toString(totalTaskProgress)));// 总任务进度
									this.updataTask(exportTask); //
								}
							}
						}
						executor.shutdown();
						// 没有取消任务
						if (!getIsCancel(session)) {
							try {
								countDownLatch.await();
							} catch (InterruptedException e) {
								BussLogger.productError(this.getClass(), e);
								e.printStackTrace();
							}

						} else {
							executor.shutdownNow();
							// 中断正在执行的线程
							int threadSize = listThreads.size();
							for (int i = 0; i < threadSize; i++) {
								Thread thread = listThreads.get(i);
								String state = thread.getState().toString();
								log.info(state);
								if (!state.equals("TERMINATED")) {
									thread.interrupt();
								}
							}
						}

						if (isSavaFile) {
							ExportTaskProgress exportTask = new ExportTaskProgress();
							// 总任务的总进度
							if (seq == this.listSql.size()) {
								exportTask.setCurTaskProgress(new BigDecimal(100));// 当前进度
								exportTask.setTotalTaskProgress(new BigDecimal(100));// 总任务进度
							} else {
								exportTask.setCurTaskQty(new BigDecimal(seq + 1));
								exportTask.setTotalTaskProgress(
										new BigDecimal(Math.round((float) seq * 100 / this.listSql.size())));// 总任务进度
							}
							this.updataTask(exportTask); //
						}

						long endTime = System.currentTimeMillis();
						BussLogger.productInfo(this.getClass(), "生成执行时间：" + (endTime - beginTime) / 1000);
					} else {
						long beginTime = System.currentTimeMillis();
						List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, paramMap);
						long endTime = System.currentTimeMillis();
						BussLogger.productInfo(this.getClass(), "QuerySql执行时间：" + (endTime - beginTime) / 1000);

						// 设置表头
						this.setHead(list, sheetName);
						beginTime = System.currentTimeMillis();
						convertToExcel(sheetName, list, exportPhoto, this.page_id, userId);
						endTime = System.currentTimeMillis();
						BussLogger.productInfo(this.getClass(), "生成执行时间：" + (endTime - beginTime) / 1000);
						// 保存文件
						if (isSavaFile) {
							ExportTaskProgress exportTask = new ExportTaskProgress();
							if (seq == this.listSql.size()) {
								exportTask.setCurTaskProgress(new BigDecimal(100));// 当前进度
								exportTask.setTotalTaskProgress(new BigDecimal(100));// 总任务进度
							} else {
								exportTask.setCurTaskQty(new BigDecimal(seq + 1));
								exportTask.setTotalTaskProgress(
										new BigDecimal(
												StrKit.toString(Math.round((float) seq * 100 / this.listSql.size()))));// 总任务进度
							}
							this.updataTask(exportTask); //
						}
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			BussLogger.productError(this.getClass(), e);
			isExport = false;
			errorMsg = "执行SQL异常";
		}
	}
	// 取消任务
	private void cancelTask() {
		ExportTaskProgress exportTask = new ExportTaskProgress();
		exportTask.setTaskState("3");
		this.updataTask(exportTask);// 取消任务
		this.isExport = false;
		if ("SQL查询结果为空".equals(errorMsg) || "执行SQL异常".equals(errorMsg)) {
		} else {
			this.errorMsg = "当前页面任务已取消";
		}
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		// 获取CachingService对象
		CachingService cachingService = ServiceFacade.getCachingService();
		// 往缓存写入数据
		cachingService.put("export_" + this.page_id + "_" + userPrincipal.getUserId(),
				"export_" + this.page_id + "_" + userPrincipal.getUserId(), "OK");
	}

	/**
	 * 添加sheetname,sql和参数
	 * 
	 * @param sql
	 * @param param
	 */
	public void setTask(String sheetName, String sql, Map<String, Object> param) {
		ExportPhotoVo exportPhoto = new ExportPhotoVo();
		setTask(sheetName, sql, param, exportPhoto);
	}

	/**
	 * 添加sheetname,sql和参数,加载图片列数
	 * 
	 * @param sql
	 * @param param
	 */
	public void setTask(String sheetName, String sql, Map<String, Object> param, ExportPhotoVo exportPhoto) {
		if (!this.listSheetName.contains(sheetName)) {
			this.listSheetName.add(sheetName);
			this.listSql.add(sql);
			if (null == param || param.isEmpty()) {
				this.listParam.add(new HashMap<String, Object>());
			} else {
				this.listParam.add(param);
			}

			this.picturesParam.add(exportPhoto);

		}
	}

	/**
	 * 
	 * 添加sheetname,sql和参数
	 *
	 * @param sheetName
	 * @param sql
	 */
	public void setTask(String sheetName, String sql) {

		setTask(sheetName, sql, null, new ExportPhotoVo());
		/*
		 * if(!this.listSheetName.contains(sheetName)) {
		 * this.listSheetName.add(sheetName); this.listSql.add(sql);
		 * this.listParam.add(new HashMap<String,Object>()); }
		 */
	}

	/**
	 * 
	 * 更新任务状态
	 *
	 * @param param
	 */
	@SuppressWarnings({ "unchecked", "rawtypes" })
	private void updataTask(ExportTaskProgress exportTask) {

		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction();
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

			IWrapper<ExportTaskProgress> qWrapper = WrapperBuilder.create(ExportTaskProgress.class);
			qWrapper.eq(ExportTaskProgress::getPageId, this.page_id).eq(ExportTaskProgress::getTaskState, "1");
			AppToolService appToolService = ServiceFacade.getAppToolService();
			appToolService.editSysDefCol(exportTask, userPrincipal);
			ServiceFacade.getDaoSupport().update(exportTask, qWrapper);
			transactionManager.commit(status);
		} catch (Exception e) {
			transactionManager.rollback(status);
			e.printStackTrace();
		}
	}

	/**
	 * 查询结果的字段设置表头
	 * 
	 * @param list
	 * @param sheetName
	 */
	private void setHead(List<Map<String, Object>> list, String sheetName) {
		// 查询结果大于0且表头不包含该查询集合的表头
		if (list.size() > 0 && !this.mHeadMap.containsKey(sheetName)) {
			if (!this.mHeadMap.containsKey(sheetName)) {
				Map<String, Object> tempMap = list.get(0);
				LinkedHashMap<String, String> headMap = new LinkedHashMap<String, String>();
				for (String columnName : tempMap.keySet()) {
					headMap.put(columnName, columnName);
				}
				this.mHeadMap.put(sheetName, headMap);
			}
		}
	}

	/**
	 * 
	 * 根据是否生成本地文件导出
	 *
	 * @param response
	 * @param result
	 * @throws Exception
	 */
	private void export(HttpServletResponse response, Map<String, String> result, String userId) throws Exception {
		InputStream in = null;
		InputStream inFile = null;
		FileOutputStream outFile = null;
		OutputStream output = response.getOutputStream();
		String path;
		// 获取CachingService对象
		CachingService cachingService = ServiceFacade.getCachingService();
		try {
			// fileName = StringUtils.isBlank(fileName) ? "exportExcel.xlsx" : fileName;
			if (this.extensionName.equals("xls")) {
				convertToPicture(this.workBook);
			} else {
				convertToPicture(this.sWorkbook);
			}

			response.reset();
			response.setHeader("Content-disposition",
					"attachment; filename=" + java.net.URLEncoder.encode(fileName, "UTF-8"));
			response.setContentType("application/msexcel");
			String tempPath = ServiceFacade.getAppToolService().getTemp();
			String parentFile = tempPath + MCConstants.EXPORT_FILE_PATH;
			File dir = new File(parentFile);
			if (!dir.exists()) {
				dir.mkdirs();
			}
			
			String fileName = String.valueOf(System.currentTimeMillis()) + "." + this.extensionName;
			Long file_size = 0L;
			// 往缓存写入数据
			cachingService.put("export_" + this.page_id + "_" + userId, "export_" + this.page_id + "_" + userId,
					"OK:输出文件中。。。");
			log.info("export::" + "export_" + this.page_id + "_" + userId);
			// 将文件写入到磁盘中
			outFile = new FileOutputStream(parentFile + fileName);
			if (this.extensionName.equals("xls")) {
				workBook.write(outFile);
			} else {
				sWorkbook.write(outFile);
			}


			File file = new File(parentFile + fileName);
			// 修改 需要关闭资源
			in = new FileInputStream(file);

			int len = 0;
			byte[] buffer = new byte[1024];
			while ((len = in.read(buffer)) > 0) {
				output.write(buffer, 0, len);
			}

			UploadFile resultFile = null;
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			UploadFile uploadFile = new UploadFile();
			uploadFile.setShowName(fileName);
			uploadFile.setCreateTime(DateKit.currentTime());
			uploadFile.setCreateUser(userPrincipal.getUserId());
			uploadFile.setDataAuth(userPrincipal.getDataAuth());
			uploadFile.setDeptId(userPrincipal.getDeptId());
			uploadFile.setGroupId(IdKit.simpleUUID());
			uploadFile.setDataId(IdKit.simpleUUID());
			inFile = new FileInputStream(file);
			// 保存数据到文件附件表，并将文件保存到指定的文件存储设备/目录
			resultFile = ServiceFacade.getFileService().uploadDataFile(uploadFile, inFile, true, false);
			// path = ServiceFacade.getStorageService().uploadPublicFile("/dataexport/" +
			// fileName, in, false);
			output.flush();
			sWorkbook.dispose();
			// 不保存文件的话，删除
			file_size = file.length() / 1024;
			if (!this.isSavaFile) {
				FileUtil.deleteFile(parentFile + fileName);
			} else {
				if (!this.extensionName.equals("xls")) {
					sWorkbook.dispose();
				}

			}
			// 往缓存写入数据
			cachingService.put("export_" + this.page_id + "_" + userId, "export_" + this.page_id + "_" + userId, "OK");
			sWorkbook = null; //
			workBook = null;
			result.put("res", "OK");
			result.put("msg", "导出成功");
			if (isSavaFile) {
				ExportTaskProgress exportTask = new ExportTaskProgress();
				exportTask.setTaskState("2");
				exportTask.setFilePath(resultFile.getGroupId());
				exportTask.setFileSize(BigDecimal.valueOf(file_size));
				this.updataTask(exportTask);// 任务完成
			}

		} catch (IOException e) {
			BussLogger.productError(this.getClass(), e);
			throw new Exception(ServiceFacade.getMessageSource().getPlatText("导出异常") + ":", e);
		} finally {
			// 在最后都将关闭资源
			IoKit.close(in);
			IoKit.close(inFile);
			IoKit.close(output);
			IoKit.close(outFile);
		}
	}

	private void convertToPicture(Workbook workBook) {
		if (this.pictures != null && this.pictures.size() > 0) {
			int size = this.pictures.size();
			for (int i = 0; i < size; i++) {
				Map<String, String> tempMap = this.pictures.get(i);
				String sheetName = tempMap.get("sheetName");
				String filePath = tempMap.get("filePath");
				String extname = filePath.substring(filePath.lastIndexOf(".") + 1);// 获取扩展名
				if (extname.toUpperCase().equals("PNG")) {
					File file = new File(filePath);
					if (file.exists()) {
						Sheet picSheet = workBook.createSheet(sheetName);
						InsertPicture(workBook, picSheet, file.getAbsolutePath());
					}
				}
			}
		}
	}

	private void InsertPicture(Workbook wb, Sheet sheet, String filePath) {
		try {
			// add picture data to this workbook.
			InputStream is = new FileInputStream(filePath);
			byte[] bytes = IOUtils.toByteArray(is);
			int pictureIdx = wb.addPicture(bytes, Workbook.PICTURE_TYPE_PNG);
			is.close();
			CreationHelper helper = wb.getCreationHelper();
			// Create the drawing patriarch. This is the top level container for all shapes.
			Drawing drawing = sheet.createDrawingPatriarch();
			// add a picture shape
			ClientAnchor anchor = helper.createClientAnchor();
			// set top-left corner of the picture,
			// subsequent call of Picture#resize() will operate relative to it
			anchor.setCol1(2);
			anchor.setRow1(2);
			Picture pict = drawing.createPicture(anchor, pictureIdx);
			// auto-size picture relative to its top-left corner
			pict.resize();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * @Description: 多任务执行 总记录数
	
	 * @return int
	 * @version v1.0
	 * @author wy
	 * @date 2024年2月21日 
	 */
	private int totalCount() {
		int size = this.listSql.size();
		int totalcount=0;
		for (int i = 0; i < size; i++) {
			// 判断是否取消当前 否 继续执行任务
		
				String sql = this.listSql.get(i);
				String countSql = "select count(1) COUNT from (" + sql + ") T";
				List<Map<String, Object>> countList = ServiceFacade.getDaoSupport().queryForMapList(countSql);
			totalcount = Integer.parseInt(countList.get(0).get("COUNT").toString());
				
				
				
			}
		return totalcount;
		}
		
	
	public int getPageSize() {
		return pageSize;
	}

	public void setPageSize(int pageSize) {
		this.pageSize = pageSize;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getExtensionName() {
		return extensionName;
	}

	public void setExtensionName(String extensionName) {
		this.extensionName = extensionName;
	}

	public List<Map<String, String>> getPictures() {
		return pictures;
	}

	public void setPictures(List<Map<String, String>> pictures) {
		this.pictures = pictures;
	}

	public String getPage_id() {
		return page_id;
	}

	public void setPage_id(String page_id) {
		this.page_id = page_id;
	}

	public boolean isCancel() {
		return isCancel;
	}

	public void setCancel(boolean isCancel) {
		this.isCancel = isCancel;
	}
	

}
