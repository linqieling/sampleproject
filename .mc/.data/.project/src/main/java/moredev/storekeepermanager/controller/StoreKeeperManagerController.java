package moredev.storekeepermanager.controller;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletResponse;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.more.fw.api.buss.base.HttpRequestContext;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserAuthDetail;
import com.more.fw.api.security.UserDetail;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.IoKit;
import com.more.fw.common.tools.ObjectKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.storekeeperitem.BussStoreKeeper;

import moredev.storekeepermanager.dto.StoreKeeperManagerFilter;
import moredev.storekeepermanager.dto.StoreKeeperManagerFilter.Filter;
import moredev.storekeepermanager.dto.StorekeeperDto;

@RestController
@RequestMapping("/webmvc/api/StoreKeeperManager")
public class StoreKeeperManagerController {

	private static final Logger LOGGER = LoggerFactory.getLogger(StoreKeeperManagerController.class);

	@PostMapping("/outputExcel")
	public Object outputExcel(Object StoreKeeperManagerFilter)
			throws JsonParseException, JsonMappingException, IOException {
		HttpRequestContext httpRequestContext = HttpRequestContextHolder.getHttpRequestContext();
		String contextPath = httpRequestContext.getRequest().getContextPath();
		UserPrincipal userPrincipal = httpRequestContext.getUserPrincipal();
		String requestPostData = httpRequestContext.getRequestPostData();
		// 接收查询条件
		ObjectMapper objectMapper = new ObjectMapper();
		JsonNode jsonNode = objectMapper.readTree(requestPostData);
		StoreKeeperManagerFilter filter = objectMapper.convertValue(jsonNode.get("filter"),
				StoreKeeperManagerFilter.class);
		String sqlString = "SELECT DISTINCT T1.ID AS ID, T3.NAME AS DATA_AUTH, T2.NAME AS STORE_USER, T1.IS_SUPER AS IS_SUPER  FROM T_WMS_ITEM_CONTROL T1 \r\n"
				+ "LEFT JOIN SY_USER T2 ON T1.STORE_EMP = T2.ID \r\n"
				+ "LEFT JOIN SY_DEPT T3 ON T1.DATA_AUTH = T3.ID \r\n"
				+ "LEFT JOIN T_WMS_ITEM_CONTROL_DETAIL T4 ON T4.CONTROL_ID = T1.ID \r\n" + "WHERE 1=1 ";

		String createWhereSqlString = createWhereSqlString(sqlString, filter);

		List<StorekeeperDto> userList = ServiceFacade.getDaoSupport().queryForBeanList(createWhereSqlString,
				StorekeeperDto.class);

		// 从存储介质中，读取指定的文件流（解密）
		InputStream is = null;
		OutputStream output = null;
		try {
			// 读取文件
			HttpServletResponse response = HttpRequestContextHolder.getHttpRequestContext().getResponse();
			String dbType = ServiceFacade.getDaoSupport().getDbType().getName();
			String url = "";
			String path = ServiceFacade.getAppToolService().getExtResourcesPath();
			// if ("pg".equals(dbType)) {
			// url = "/appdata/mc-buss{}/mc-buss/ext/resources/storekeeper_manager_doc.xls";
			// } else {
			// url =
			// "/appdata/mc-cloud-orcl/dev/mc-buss{}/mc-buss/ext/resources/storekeeper_manager_doc.xls";
			// }
			// url = StrKit.format(url, contextPath);
			// 2023.12.13, 修改文件路径为平台方法
			url = path + "/storekeeper_manager_doc.xls";
			is = new FileInputStream(url);
			HSSFWorkbook wkb = new HSSFWorkbook(is);
			if (userList.isEmpty()) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("请选择要导出的数据", "default_module"));
			}
			for (int j = 0; j < userList.size(); j++) {
				StorekeeperDto storekeeper = userList.get(j);
				if (storekeeper.getId().isEmpty()) {
					continue;
				}
				// 存入主表
				HSSFSheet sheet = wkb.getSheetAt(0);
				int startRow = 1;

				// 设置样式
				HSSFCellStyle style = wkb.createCellStyle();
				HSSFFont font = wkb.createFont();
				font.setFontHeightInPoints((short) 10);
				font.setFontName("宋体");
				style.setFont(font);

				HSSFRow row = sheet.createRow(startRow + j);
				row.setHeightInPoints(15);

				// 创建单元格并将对象的属性写入到单元格中
				int cellNum = 0;
				HSSFCell cell = row.createCell(cellNum++);
				cell.setCellValue(storekeeper.getDataAuth());

				cell = row.createCell(cellNum++);
				cell.setCellValue(storekeeper.getStoreUser());

				cell = row.createCell(cellNum++);
				cell.setCellValue(storekeeper.getIsSuper());
				// 样式赋值
				cell.setCellStyle(style);

				// 查询获取数据
				String sql = "SELECT T3.ID, T3.ITEM_CODE, T3.ITEM_NAME, T3.ITEM_SPEC,\n"
						+ "V1.VALUE AS ITEM_ATTR, V2.VALUE AS ITEM_GENRE, V3.VALUE AS ABC_TYPE\n"
						+ "FROM T_WMS_ITEM_CONTROL T1\n"
						+ "LEFT JOIN T_WMS_ITEM_CONTROL_DETAIL t2 ON t1.id = t2.CONTROL_ID\n"
						+ "LEFT JOIN T_CO_ITEM T3 ON T2.CONTROL_VALUE = T3.ID\n"
						+ "LEFT JOIN T_CO_ITEM_EXTEND t4 ON t3.id = t4.ITEM_ID\n"
						+ "LEFT JOIN SY_DICT_VAL V1 ON T4.ITEM_ATTR = V1.CODE AND V1.DICT_CODE = 'ITEM_ATTR'\n"
						+ "LEFT JOIN SY_DICT_VAL V2 ON T4.ITEM_GENRE = V2.CODE AND V2.DICT_CODE = 'ITEM_GENRE'\n"
						+ "LEFT JOIN SY_DICT_VAL V3 ON T4.ABC_TYPE = V3.CODE AND V3.DICT_CODE = 'MATERIAL_ABC_TYPE'\n"
						+ "WHERE T2.CONTROL_TYPE = '2'\n" + "AND T2.CONTROL_ID = ?";
				List<Map<String, Object>> itemControlDetail = ServiceFacade.getDaoSupport().queryForMapList(sql,
						new Object[] { storekeeper.getId() });
				// 存入数据
				if (itemControlDetail.size() > 0) {

					HSSFSheet sheetSon = wkb.getSheetAt(1);

					int startRowSon = sheetSon.getLastRowNum();

					for (int i = 0; i < itemControlDetail.size(); i++) {
						Map<String, Object> stringObjectMap = itemControlDetail.get(i);
						HSSFRow rowSon = sheetSon.createRow(startRowSon + i + 1);
						rowSon.setHeightInPoints(15);

						// 创建单元格并将 Student 对象的属性写入到单元格中
						int cellNumSon = 0;
						HSSFCell cellSon = rowSon.createCell(cellNumSon++);
						cellSon.setCellValue(storekeeper.getStoreUser());

						cellSon = rowSon.createCell(cellNumSon++);
						if (StrKit.isNotBlank(stringObjectMap.get("ITEM_CODE"))) {
							cellSon.setCellValue(stringObjectMap.get("ITEM_CODE").toString());
						}

						cellSon = rowSon.createCell(cellNumSon++);
						if (StrKit.isNotBlank(stringObjectMap.get("ITEM_NAME"))) {
							cellSon.setCellValue(stringObjectMap.get("ITEM_NAME").toString());
						}

						cellSon = rowSon.createCell(cellNumSon++);
						if (StrKit.isNotBlank(stringObjectMap.get("ITEM_SPEC"))) {
							cellSon.setCellValue(stringObjectMap.get("ITEM_SPEC").toString());
						}

						cellSon = rowSon.createCell(cellNumSon++);
						if (StrKit.isNotBlank(stringObjectMap.get("ITEM_ATTR"))) {
							cellSon.setCellValue(stringObjectMap.get("ITEM_ATTR").toString());
						}

						cellSon = rowSon.createCell(cellNumSon++);
						if (StrKit.isNotBlank(stringObjectMap.get("ITEM_GENRE"))) {
							cellSon.setCellValue(stringObjectMap.get("ITEM_GENRE").toString());
						}

						cellSon = rowSon.createCell(cellNumSon++);
						if (StrKit.isNotBlank(stringObjectMap.get("ABC_TYPE"))) {
							cellSon.setCellValue(stringObjectMap.get("ABC_TYPE").toString());
						}

						// 样式赋值
						cellSon.setCellStyle(style);
					}

				}

				// 获取表单数据
				DaoSupport dao = ServiceFacade.getDaoSupport();

				// 物料分组
				List<Map<String, Object>> materialGroupMap = null;
				List<Map<String, Object>> warehouseMap = null;
				List<Map<String, Object>> districtCodesMap = null;

				Map<String, Object> resMap = new HashMap<String, Object>();
				materialGroupMap = BussStoreKeeper.getMaterialGroupControId(storekeeper.getId(), null);

				// 存入数据表
				if (materialGroupMap.size() > 0) {
					HSSFSheet sheet2 = wkb.getSheetAt(2);

					int startRow2 = sheet2.getLastRowNum();

					for (int i = 0; i < materialGroupMap.size(); i++) {
						Map<String, Object> stringObjectMap = materialGroupMap.get(i);
						HSSFRow row2 = sheet2.createRow(startRow2 + i + 1);
						row2.setHeightInPoints(15);

						// 创建单元格并将 Student 对象的属性写入到单元格中
						int cellNum2 = 0;
						HSSFCell cell2 = row2.createCell(cellNum2++);
						cell2.setCellValue(storekeeper.getStoreUser());

						cell2 = row2.createCell(cellNum2++);
						if (StrKit.isNotBlank(stringObjectMap.get("TITLE"))) {
							cell2.setCellValue(stringObjectMap.get("TITLE").toString());
						}

						// 样式赋值
						cell2.setCellStyle(style);
					}
				}
				warehouseMap = BussStoreKeeper.getWarehouseMapControId(storekeeper.getId(), null);

				if (warehouseMap.size() > 0) {
					for (int i = 0; i < warehouseMap.size(); i++) {
						Map<String, Object> stringObjectMap = warehouseMap.get(i);
						List<Map<String, Object>> districtMapList = new ArrayList<Map<String, Object>>();
						if (StrKit.isNotBlank(stringObjectMap.get("ID"))) {
							districtMapList = BussStoreKeeper.getDistrictCodesMapControlId(storekeeper.getId(),
									stringObjectMap.get("ID").toString(), null); // 库区列表
						}
						if (districtMapList.size() > 0) {
							HSSFSheet sheet3 = wkb.getSheetAt(3);

							int startRow3 = sheet3.getLastRowNum();
							for (int k = 0; k < districtMapList.size(); k++) {
								Map<String, Object> stringObjectMap1 = districtMapList.get(k);
								HSSFRow row3 = sheet3.createRow(startRow3 + k + 1);
								row3.setHeightInPoints(15);

								// 创建单元格并将 Student 对象的属性写入到单元格中
								int cellNum3 = 0;
								HSSFCell cell3 = row3.createCell(cellNum3++);
								cell3.setCellValue(storekeeper.getStoreUser());

								cell3 = row3.createCell(cellNum3++);
								cell3.setCellValue(stringObjectMap.get("TITLE").toString());

								cell3 = row3.createCell(cellNum3++);
								if (StrKit.isNotBlank(stringObjectMap1.get("TITLE"))) {
									cell3.setCellValue(stringObjectMap1.get("TITLE").toString());
								}

								// 样式赋值
								cell3.setCellStyle(style);

							}
						}
					}
				}
			}
			output = response.getOutputStream();
			response.reset();
			response.setHeader("Content-disposition",
					"attachment; filename=" + java.net.URLEncoder.encode("库管员导出", "UTF-8") + ".xls");
			response.setContentType("application/msexcel");
			wkb.write(output);
		} catch (Exception e) {
			LOGGER.error("操作失败:" + this.getClass(), e);
			return Response.fail("400", e.getMessage());
		} finally {
			// 需要注意的是：需要二次开发主动关闭流
			IoKit.close(output);
			IoKit.close(is);
		}
		return Response.success();
	}

	private String createWhereSqlString(String sql, StoreKeeperManagerFilter filter) {
		StringBuilder stringBuilder = new StringBuilder();
		stringBuilder.append(sql);

		Field[] declaredFields = filter.getClass().getDeclaredFields();
		try {
			for (Field field : declaredFields) {
				field.setAccessible(true);
				Object value;

				value = field.get(filter);

				if (value instanceof Filter) {
					Filter filterItem = (Filter) value;
					if (filterItem != null && filterItem.getOp() != null && filterItem.getValue() != null
							&& ObjectKit.isNotEmpty(filterItem.getValue())) {
						stringBuilder.append(" AND ").append(getDbFieldName(field.getName()));
						switch (filterItem.getOp()) {
							case "eq":
								stringBuilder.append(" = ").append("'").append(filterItem.getValue()).append("'");
								break;
							case "like":
								stringBuilder.append(" LIKE '%").append(filterItem.getValue()).append("' ");
								break;
							case "contain":
								List value1 = (List) filterItem.getValue();
								stringBuilder.append(" LIKE '%").append((String) value1.get(0)).append("' ");
								break;

						}
					}

				}

				// 判断属性值是否为空
				else {
					if (value != null && !StrKit.isBlank(value.toString())) {
						// 拼接属性名和属性值到 SQL 语句
						stringBuilder.append(" AND ").append("T1.DATA_AUTH").append(" = ");

						if (value instanceof String && StrKit.isBlank(value.toString())) {
							stringBuilder.append("'").append(value).append("'");
						} else if (value instanceof Number || value instanceof Boolean) {
							stringBuilder.append(value);
						} else {
							stringBuilder.append("'").append(value.toString()).append("'");
						}
					} else {
						UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext()
								.getUserPrincipal();
						UserDetail userDetail = userPrincipal.getUserDetails();
						List<UserAuthDetail> orgList = userPrincipal.getUserAuthDetails();
						List<String> collect = orgList.stream().map(UserAuthDetail::getId).collect(Collectors.toList());
						// 将列表转换成指定格式的字符串
						StringBuilder whereDataAuth = new StringBuilder();
						whereDataAuth.append("('");
						for (int i = 0; i < collect.size(); i++) {
							whereDataAuth.append(collect.get(i));

							if (i != collect.size() - 1) {
								whereDataAuth.append("','");
							}
						}
						whereDataAuth.append("')");
						String result = whereDataAuth.toString();
						stringBuilder.append(" AND ").append("T1.DATA_AUTH").append(" IN ").append(result);
					}
				}
			}
		} catch (IllegalArgumentException | IllegalAccessException e) {
			// TODO 自动生成的 catch 块
			throw new ExtApiException("fail", e.getMessage());
		}

		return stringBuilder.toString();
	}

	private String getDbFieldName(String name) {
		switch (name) {
			case "storeEmp":
				return "T1.STORE_EMP";
			case "itemCodeId":
				return "T4.CONTROL_VALUE";
			default:
				return null;
		}

	}
}
