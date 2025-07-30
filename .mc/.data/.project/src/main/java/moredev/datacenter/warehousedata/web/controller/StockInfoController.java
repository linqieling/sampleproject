package moredev.datacenter.warehousedata.web.controller;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletResponse;

import com.more.mes.util.db.EnumDbType;
import moredev.datacenter.warehousedata.model.entity.ImportInventoryVo;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.fw.api.cache.CachingService;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.common.utils.constants.MCConstants;

import cn.hutool.core.lang.Pair;
import cn.hutool.http.HttpUtil;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.common.execl.ExcelExportUtils;
import moredev.datacenter.warehousedata.model.entity.ViewTwsStockDetail;
import moredev.datacenter.warehousedata.service.IStockInfoService;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;

@RestController
@RequestMapping("/webmvc/api/stockInfo")
public class StockInfoController {
	private final Log log = LogFactory.getLog(ExcelExportUtils.class);
	@Autowired
	private IStockInfoService infoService;

	/**
	 * 
	 * @MethodName: stockLightUp  666 777
	 * @Description: 库存查询亮灯
	 * @author wzy
	 * @param stockDetails 库存明细虚拟表
	 * @return Object
	 * @date 2023-5-25
	 */
	@RequestMapping(value = "/stockLightUp", method = RequestMethod.POST)
	@ResponseBody
	public Object stockLightUp(@RequestBody Map<String, Object> map) {
		List<ViewTwsStockDetail> stockDetails = null;
		try {
			stockDetails = JsonKit.parseJsonI18n(JsonKit.toJson(map.get("stockInfo")), ViewTwsStockDetail.class);
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			// e.printStackTrace();
		}
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return infoService.stockLightOn(userPrincipal, stockDetails, "28");

	}

	/**
	 * 
	 * @MethodName: stockLightOff
	 * @Description: 库存查询灭灯
	 * @author wzy
	 * @param stockDetails 库存明细虚拟表
	 * @return Object
	 * @date 2023-5-25
	 */
	@RequestMapping(value = "/stockLightOff", method = RequestMethod.POST)
	@ResponseBody
	public Object stockLightOff(@RequestBody Map<String, Object> map) {
		List<ViewTwsStockDetail> stockDetails = null;
		try {
			stockDetails = JsonKit.parseJsonI18n(JsonKit.toJson(map.get("stockInfo")), ViewTwsStockDetail.class);
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			// e.printStackTrace();
		}
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return infoService.stockLightOn(userPrincipal, stockDetails, "29");

	}

	/**
	 * @Description 获取 n2tpm 项目中 PM_工装库存信息 表的 所有 工装SN,校验其请求参数jigSn 是否存在于工装SN中，并检查其状态
	 * @author senfan
	 * @param request
	 * @return
	 */
	@PostMapping("/getStockInfo")
	@ResponseBody
	public Response getStockInfo() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		// 获取json参数
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		Map<String, String> maps = (Map) JSON.parse(requestPostData);
		String jigSn = maps.get("jigSn");
		if (StrKit.isBlank(jigSn)) {
			return Result.fail("烧录座sn为空");
		}
		Map<String, Object> map = new HashMap<>();
		map.put("dataAuth", userPrincipal.getDataAuth());
		String bodyString = JSON.toJSONString(map);
		String dataStr = HttpUtil.post(MCConstants.APP_PATH + "http/interface/getStockInfoSN", bodyString);
		List<String> list = JSON.parseArray(dataStr, String.class);
		List<Pair> pairs = list.stream().map(a -> {
			String[] split = a.split(",", 2);
			return new Pair(split[0], split[1]);
		}).collect(Collectors.toList());
		for (Pair pair : pairs) {
			if (StrKit.equals((String) pair.getKey(), jigSn)) {
				String value = (String) pair.getValue();
				// 第一个为状态 第二个为保养状态
				String[] split = value.split(",");
				// 烧录座保养状态过期
				if (StrKit.equals(split[1], "3")) {
					return Result.fail("烧录座保养状态过期");
				}
				// 状态为 5 报废 6 禁用 7 故障 8 维修确认
				if (StrKit.equals(split[0], "5")) {
					return Result.fail("烧录座状态报废");
				}
				if (StrKit.equals(split[0], "6")) {
					return Result.fail("烧录座状态禁用");
				}
				if (StrKit.equals(split[0], "7")) {
					return Result.fail("烧录座状态故障");
				}
				if (StrKit.equals(split[0], "8")) {
					return Result.fail("烧录座状态维修确认");
				}
				return Result.success("success");
			}
		}
		return Result.fail("烧录座sn不存在工装信息表中");
	}

	/**
	 * @author senfan
	 * @Description 校验产品SN的工艺流程下一站与工作中心工序是否相同
	 * @return
	 */
	@PostMapping("/vertify")
	@ResponseBody
	public Response vertify() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		Map<String, String> map = (Map) JSON.parse(requestPostData);
		String itemSn = map.get("itemSn");
		String workstationId = map.get("workstationId");

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<CoArea> coAreaWrapper = WrapperBuilder.create(CoArea.class);
		coAreaWrapper.eq("ID", workstationId);
		CoArea coArea = daoSupport.find(coAreaWrapper);
		if (coArea == null) {
			return Result.fail("工作中心 不存在");
		}

		IWrapper<WipTracking> wipTrackingWrapper = WrapperBuilder.create(WipTracking.class);
		wipTrackingWrapper.eq("PRO_SN", itemSn);
		WipTracking wipTracking = daoSupport.find(wipTrackingWrapper);
		if (wipTracking == null) {
			return Result.fail("产品SN不存在");
		}
		String codAreaID = coArea.getGroupCode();
		String wipTrackingId = wipTracking.getNextGroupCode();
		if (StrKit.isBlank(codAreaID) || StrKit.isBlank(wipTrackingId)) {
			return Result.fail("数据库错误");
		}

		if (StrKit.equals(codAreaID, wipTrackingId)) {
			return Result.success("success", true);
		} else {
			return Result.fail("产品SN的工艺流程下一站与工作中心工序不同 ");
		}
	}

	@PostMapping("/export")
	public Response export(@RequestBody ImportInventoryVo importInventoryVo) throws JobExecutionException {
		Map<String, String> result = new HashMap<String, String>();
		
		String sql = "select\r\n" +
				"    A.NAME,\r\n" +
				"    A.ITEM_CODE ,\r\n" +
				"    A.ITEM_NAME ,\r\n" +
				"    A.ITEM_ATTR ,\r\n" +
				"    A.ITEM_QTY ,\r\n" +
				"    A.WH_NAME ,\r\n" +
				"    A.SUPPLIER_NAME ,\r\n" +
				"    A.CUST_NAME ,\r\n" +
				"    A.ITEM_LOT ,\r\n" +
				"    A.ITEM_GENRE ,\r\n" +
				"    A.ITEM_TYPE ,\r\n" +
				"    A.ITEM_MODEL ,\r\n" +
				"    A.ABC_TYPE ,\r\n" +
				"    A.status \r\n" +
				"from\r\n" +
				"    (\r\n" +
				"        select\r\n" +
				"            t.id,\r\n" +
				"            t.data_auth,\r\n" +
				"            t.DEPT_ID,\r\n" +
				"            t.CREATE_USER,\r\n" +
				"            t2.name,\r\n" +
				"            ted.ITEM_MODEL,\r\n" +
				"            t3.area_name WH_NAME,\r\n" +
				"            t4.area_name district_name,\r\n" +
				"            t5.area_name storage_name,\r\n" +
				"            t.item_sn ITEM_SN,\r\n" +
				"            t.status status,\r\n" +
				"            t.QC_STATUS QC_STATUS,\r\n" +
				"            t1.item_code,\r\n" +
				"            t1.item_name item_name,\r\n" +
				"            ted.ITEM_ATTR ITEM_ATTR1,\r\n" +
				"            a.value ITEM_ATTR,\r\n" +
				"            t.item_qty,\r\n" +
				"            t.ITEM_LOT,\r\n" +
				"            t1.item_spec,\r\n" +
				"            t6.supplier_CODE SUPPLIER_CODE,\r\n" +
				"            t6.supplier_name SUPPLIER_NAME,\r\n" +
				"            t7.customer CUST_NAME,\r\n" +
				"            t7.CUST_CODE,\r\n" +
				"            b.value ITEM_GENRE,\r\n" +
				"            ted.ITEM_GENRE ITEM_GENRE1,\r\n" +
				"            ted.ITEM_TYPE ITEM_TYPE1,\r\n" +
				"            c.value ITEM_TYPE,\r\n" +
				"            d.value ABC_TYPE,\r\n" +
				"            ted.ABC_TYPE ABC_TYPE1,\r\n" +
				"            t.PACK_FIRST,\r\n" +
				"            t.PACK_SECOND,\r\n" +
				"            t.PACK_THIRD,\r\n" +
				"            t.PACK_FORTH,\r\n" +
				"            t.MANUFACTURER,\r\n" +
				"            t.IN_DOC,\r\n" +
				"            t.OUT_DOC,\r\n" +
				"            t.LIGHT_DOC,\r\n" +
				"            T.INSTOCK_TIME INSTOCK_TIME,\r\n" +
				"            t8.name INSTOCK_EMP,\r\n" +
				"            T9.FIRST_INSTOCK_TIME FIRST_INSTOCK_TIME,\r\n" +
				"            T9.PRODUCT_DATE PRODUCT_DATE,\r\n" +
				"            t10.name EDIT_USER,\r\n" +
				"            T.EDIT_TIME EDIT_TIME,\r\n" +
				"            f.value ITEM_SN_SOURCE,\r\n" +
				"            t9.ITEM_INIT_QTY,\r\n" +
				"            t.IS_FREEZE,\r\n" +
				"            t.LIGHT_STATUS,\r\n" +
				"            T.IS_INSPECT,\r\n" +
				"            T.IS_RETURN,\r\n" +
				"            t.WH_ID,\r\n" +
				"            t.item_code_id,\r\n" +
				"            'SUMMARY_METHOD' SUMMARY_METHOD\r\n" +
				"        from\r\n" +
				"            T_WMS_STOCK_INFO t\r\n" +
				"            LEFT JOIN t_co_item t1 ON t.item_code_id = t1.id\r\n" +
				"            and t1.data_auth = t.data_auth\r\n" +
				"            left join T_CO_ITEM_EXTEND ted ON t1.id = ted.item_id\r\n" +
				"            and t1.data_auth = ted.data_auth\r\n" +
				"            left join sy_dept t2 on t2.id = t.data_auth\r\n" +
				"            left join t_wms_area t3 on t3.id = t.WH_id\r\n" +
				"            and t3.data_auth = t.data_auth\r\n" +
				"            left join t_wms_area t4 on t4.id = t.DISTRICT_id\r\n" +
				"            and t4.data_auth = t.data_auth\r\n" +
				"            left join t_wms_area t5 on t5.id = t.STORAGE_id\r\n" +
				"            and t5.data_auth = t.data_auth\r\n" +
				"            left join t_co_supplier t6 on t6.id = t.SUPPLIER_id\r\n" +
				"            and t.data_auth = t6.data_auth\r\n" +
				"            left join t_co_customer t7 on t7.id = t.CUST_id\r\n" +
				"            and t.data_auth = t7.data_auth\r\n" +
				"            left join sy_dict_val a on a.code = ted.ITEM_ATTR\r\n" +
				"            and a.dict_code = 'ITEM_ATTR'\r\n" +
				"            left join sy_dict_val b on b.code = ted.ITEM_GENRE\r\n" +
				"            and b.dict_code = 'ITEM_GENRE'\r\n" +
				"            left join sy_dict_val c on c.code = ted.ITEM_TYPE\r\n" +
				"            and c.dict_code = 'ITEM_TYPE'\r\n" +
				"            left join sy_dict_val d on d.code = ted.ABC_TYPE\r\n" +
				"            and d.dict_code = 'MATERIAL_ABC_TYPE'\r\n" +
				"            left join sy_user t8 on t8.ID = t.INSTOCK_EMP\r\n" +
				"            left join T_CO_ITEM_SN_INFO t9 on t9.ITEM_SN = T.ITEM_SN\r\n" +
				"            AND T9.DATA_AUTH = T.DATA_AUTH\r\n" +
				"            left join sy_user t10 on t10.ID = t.EDIT_USER\r\n" +
				"            left join sy_dict_val f on f.code = t9.ITEM_SN_SOURCE\r\n" +
				"            and f.dict_code = 'ITEM_SN_SOURCE'\r\n" +
				"    ) A\r\n" +
				"where\r\n" +
				"    1 = 1 ";

		String sqlDetail = "select\r\n" +
				"    A.NAME AS 组织机构,\r\n" +
				"    A.WH_NAME AS 仓库,\r\n" +
				"    A.DISTRICT_NAME AS 库区,\r\n" +
				"    A.STORAGE_NAME AS 库位,\r\n" +
				"    A.ITEM_SN AS 物料SN,\r\n" +
				"    A.STATUS AS 状态,\r\n" +
				"    A.QC_STATUS AS 品质状态,\r\n" +
				"    A.IS_FREEZE AS 冻结标识,\r\n" +
				"    A.LIGHT_STATUS AS 亮灯标识,\r\n" +
				"    A.IS_INSPECT AS 是否检验,\r\n" +
				"    A.IS_RETURN AS 是否退料,\r\n" +
				"    A.ITEM_CODE AS 物料料号,\r\n" +
				"    A.ITEM_CODE AS 物料料号,\r\n" +
				"    A.ITEM_NAME AS 物料名称,\r\n" +
				"    A.ITEM_ATTR AS 生产分类,\r\n" +
				"    A.ITEM_QTY AS 库存数量,\r\n" +
				"    A.PACK_FIRST AS 一级容器,\r\n" +
				"    A.PACK_SECOND AS 二级容器,\r\n" +
				"    A.PACK_THIRD AS 三级容器,\r\n" +
				"    A.PACK_FORTH AS 四级容器,\r\n" +
				"    A.IN_DOC AS 入库单号,\r\n" +
				"    A.OUT_DOC AS 出库单号,\r\n" +
				"    A.LIGHT_DOC AS 亮灯单号,\r\n" +
				"    A.INSTOCK_TIME AS 入库时间,\r\n" +
				"    A.INSTOCK_EMP AS 入库人\r\n" +
				"from\r\n" +
				"    (\r\n" +
				"        select\r\n" +
				"            t.id,\r\n" +
				"            t.data_auth,\r\n" +
				"            t.DEPT_ID,\r\n" +
				"            t.CREATE_USER,\r\n" +
				"            t2.name,\r\n" +
				"            ted.ITEM_MODEL,\r\n" +
				"            t3.area_name WH_NAME,\r\n" +
				"            t4.area_name district_name,\r\n" +
				"            t5.area_name storage_name,\r\n" +
				"            t.item_sn ITEM_SN,\r\n" +
				"            t.status status,\r\n" +
				"            t.QC_STATUS QC_STATUS,\r\n" +
				"            t1.item_code,\r\n" +
				"            t1.item_name item_name,\r\n" +
				"            ted.ITEM_ATTR ITEM_ATTR1,\r\n" +
				"            a.value ITEM_ATTR,\r\n" +
				"            t.item_qty,\r\n" +
				"            t.ITEM_LOT,\r\n" +
				"            t1.item_spec,\r\n" +
				"            t6.supplier_CODE SUPPLIER_CODE,\r\n" +
				"            t6.supplier_name SUPPLIER_NAME,\r\n" +
				"            t7.customer CUST_NAME,\r\n" +
				"            t7.CUST_CODE,\r\n" +
				"            b.value ITEM_GENRE,\r\n" +
				"            ted.ITEM_GENRE ITEM_GENRE1,\r\n" +
				"            ted.ITEM_TYPE ITEM_TYPE1,\r\n" +
				"            c.value ITEM_TYPE,\r\n" +
				"            d.value ABC_TYPE,\r\n" +
				"            ted.ABC_TYPE ABC_TYPE1,\r\n" +
				"            t.PACK_FIRST,\r\n" +
				"            t.PACK_SECOND,\r\n" +
				"            t.PACK_THIRD,\r\n" +
				"            t.PACK_FORTH,\r\n" +
				"            t.MANUFACTURER,\r\n" +
				"            t.IN_DOC,\r\n" +
				"            t.OUT_DOC,\r\n" +
				"            t.LIGHT_DOC,\r\n" +
				"            T.INSTOCK_TIME INSTOCK_TIME,\r\n" +
				"            t8.name INSTOCK_EMP,\r\n" +
				"            T9.FIRST_INSTOCK_TIME FIRST_INSTOCK_TIME,\r\n" +
				"            T9.PRODUCT_DATE PRODUCT_DATE,\r\n" +
				"            t10.name EDIT_USER,\r\n" +
				"            T.EDIT_TIME EDIT_TIME,\r\n" +
				"            f.value ITEM_SN_SOURCE,\r\n" +
				"            t9.ITEM_INIT_QTY,\r\n" +
				"            t.IS_FREEZE,\r\n" +
				"            t.LIGHT_STATUS,\r\n" +
				"            T.IS_INSPECT,\r\n" +
				"            T.IS_RETURN,\r\n" +
				"            t.WH_ID,\r\n" +
				"            t.item_code_id,\r\n" +
				"            'SUMMARY_METHOD' SUMMARY_METHOD\r\n" +
				"        from\r\n" +
				"            T_WMS_STOCK_INFO t\r\n" +
				"            LEFT JOIN t_co_item t1 ON t.item_code_id = t1.id\r\n" +
				"            and t1.data_auth = t.data_auth\r\n" +
				"            left join T_CO_ITEM_EXTEND ted ON t1.id = ted.item_id\r\n" +
				"            and t1.data_auth = ted.data_auth\r\n" +
				"            left join sy_dept t2 on t2.id = t.data_auth\r\n" +
				"            left join t_wms_area t3 on t3.id = t.WH_id\r\n" +
				"            and t3.data_auth = t.data_auth\r\n" +
				"            left join t_wms_area t4 on t4.id = t.DISTRICT_id\r\n" +
				"            and t4.data_auth = t.data_auth\r\n" +
				"            left join t_wms_area t5 on t5.id = t.STORAGE_id\r\n" +
				"            and t5.data_auth = t.data_auth\r\n" +
				"            left join t_co_supplier t6 on t6.id = t.SUPPLIER_id\r\n" +
				"            and t.data_auth = t6.data_auth\r\n" +
				"            left join t_co_customer t7 on t7.id = t.CUST_id\r\n" +
				"            and t.data_auth = t7.data_auth\r\n" +
				"            left join sy_dict_val a on a.code = ted.ITEM_ATTR\r\n" +
				"            and a.dict_code = 'ITEM_ATTR'\r\n" +
				"            left join sy_dict_val b on b.code = ted.ITEM_GENRE\r\n" +
				"            and b.dict_code = 'ITEM_GENRE'\r\n" +
				"            left join sy_dict_val c on c.code = ted.ITEM_TYPE\r\n" +
				"            and c.dict_code = 'ITEM_TYPE'\r\n" +
				"            left join sy_dict_val d on d.code = ted.ABC_TYPE\r\n" +
				"            and d.dict_code = 'MATERIAL_ABC_TYPE'\r\n" +
				"            left join sy_user t8 on t8.ID = t.INSTOCK_EMP\r\n" +
				"            left join T_CO_ITEM_SN_INFO t9 on t9.ITEM_SN = T.ITEM_SN\r\n" +
				"            AND T9.DATA_AUTH = T.DATA_AUTH\r\n" +
				"            left join sy_user t10 on t10.ID = t.EDIT_USER\r\n" +
				"            left join sy_dict_val f on f.code = t9.ITEM_SN_SOURCE\r\n" +
				"            and f.dict_code = 'ITEM_SN_SOURCE'\r\n" +
				"    )A\r\n" +
				"where\r\n" +
				"    1 = 1 ";

		// 获取CachingService对象
		CachingService cachingService = ServiceFacade.getCachingService();
		HttpServletResponse response = HttpRequestContextHolder.getHttpRequestContext().getResponse();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			if (null == importInventoryVo) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("传参为空", "default_module"));
			}
			if (StrKit.isBlank(importInventoryVo.getPageId())) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("pageId为空", "default_module"));
			}
			ExcelExportUtils export = new ExcelExportUtils(ServiceFacade.getMessageSource().getProText("库存信息", "default_module"),
					StrKit.toString(importInventoryVo.getPageId()), true);
			log.info("11111111111111111111111");
			String importSql = buildSqlStatement(importInventoryVo, sql);
			String buildSqlimport = buildSqlimport(importInventoryVo.getSummaryMethod(),importSql);
			log.info(buildSqlimport);
			log.info("11111111111111111111111");
			String importSqlDetail = buildSqlStatement(importInventoryVo, sqlDetail);

			Map<String, Object> paraMap = new HashMap<String, Object>();
			Map<String, Object> paraMap1 = new HashMap<String, Object>();

			export.setTask("Sheet1", buildSqlimport, paraMap);
			export.setTask("Sheet2", importSqlDetail, paraMap1);

			result = export.downLoadExcel(null, response, null);
		} catch (Exception e) {
			// e.printStackTrace();
			// 往缓存写入数据
			cachingService.put(
					"export_" + StrKit.toString(importInventoryVo.getPageId()) + "_" + userPrincipal.getUserId(),
					"export_" + StrKit.toString(importInventoryVo.getPageId()) + "_" + userPrincipal.getUserId(),
					"NG:导出失败");
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.toString());
		}
		if (StrKit.equals(result.get("res"), "NG")) {
			return Response.fail(result.get("msg"));
		}
		return Response.success();
	}

	@PostMapping("/readProgressBar")
	public Object readProgressBar(@RequestBody Map<String, Object> map) {

		if (null == map || map.isEmpty()) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("传参为空", "default_module"));
		}
		if (StrKit.isBlank(StrKit.toString(map.get("pageId")))) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("pageId为空", "default_module"));
		}
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		CachingService cachingService = ServiceFacade.getCachingService();
		String obj = cachingService.getValue(
				"export_" + StrKit.toString(map.get("pageId")) + "_" + userPrincipal.getUserId(),
				"export_" + StrKit.toString(map.get("pageId")) + "_" + userPrincipal.getUserId(), String.class);
		// log.info(
		// "obj::" + obj);
		// log.info(
		// "readProgressBar::" + "export_" + StrKit.toString(map.get("pageId")) + "_" +
		// userPrincipal.getUserId());
		if (StrKit.equals(obj, "OK")) {
			cachingService.remove("export_" + StrKit.toString(map.get("pageId")) + "_" + userPrincipal.getUserId(),
					"export_" + StrKit.toString(map.get("pageId")) + "_" + userPrincipal.getUserId());
		}
		
		return Result.success(StrKit.isBlank(obj) ? "0" : obj);
		
	}

	// 拼接查询条件的SQL
	public static String buildSqlimport(ArrayList<String> summaryMethod, String importantSql) {
		StringBuilder stringBuilder = new StringBuilder();
		stringBuilder.append(importantSql);

		try {
			String sqlHead = " select T.NAME          AS 组织机构,\r\n" + 
					"       T.ITEM_CODE     AS 物料料号,\r\n" + 
					"       T.ITEM_NAME     AS 物料名称,\r\n" + 
					"       T.ITEM_ATTR     AS 生产分类,\r\n" + 
					"       SUM(T.ITEM_QTY)     AS 库存数量  ";
			String Sqlgroup = " GROUP BY  T.NAME,T.ITEM_CODE,T.ITEM_NAME,T.ITEM_ATTR ";
			if( summaryMethod.size()>0) {
				for(int i=0;i<summaryMethod.size();i++) {
					String type = summaryMethod.get(i);
					switch(type) {
					case "1":
						sqlHead += " ,T.WH_NAME AS 仓库  ";
						Sqlgroup += " ,T.WH_NAME ";
						break;
					case "2":
						sqlHead += " ,T.SUPPLIER_NAME AS 供应商  ";
						Sqlgroup += " ,T.SUPPLIER_NAME ";
						break;
					
					case "3":
						sqlHead += " ,T.CUST_NAME AS 客户  ";
						Sqlgroup += " ,T.CUST_NAME ";
						break;
					
					case "4":
						sqlHead += " ,T.ITEM_LOT AS 批次号  ";
						Sqlgroup += " ,T.ITEM_LOT ";
						break;
					
					case "5":
						sqlHead += " ,T.ITEM_GENRE AS 物料分组  ";
						Sqlgroup += " ,T.ITEM_GENRE ";
						break;					
					case "6":
						sqlHead += " ,T.ITEM_TYPE AS 存货类别  ";
						Sqlgroup += " ,T.ITEM_TYPE ";
						break;
					
					case "7":
						sqlHead += " ,T.ITEM_MODEL AS 机型  ";
						Sqlgroup += " ,T.ITEM_MODEL ";
						break;
					
					case "8":
						sqlHead += " ,T.ABC_TYPE AS ABC类  ";
						Sqlgroup += " ,T.ABC_TYPE ";
						break;
					
					case "9":
						sqlHead += " ,T.status AS 状态  ";
						Sqlgroup += " ,T.status ";
						break;
					}
				}
			}
			stringBuilder.insert(0, sqlHead + " FROM ( ");
			stringBuilder.append(" ) T " + Sqlgroup);
		} catch (Exception e) {
			// e.printStackTrace();
		}
		return stringBuilder.toString();
	}
	public static String buildSqlStatement(ImportInventoryVo backendData, String importantSql) {
		StringBuilder stringBuilder = new StringBuilder();
		stringBuilder.append(importantSql);

		try {
			// 获取 Filter 对象的所有属性  123 456
			Field[] filterFields = backendData.getFilter().getClass().getDeclaredFields();

			for (Field field : filterFields) {
				field.setAccessible(true);
				Object value = field.get(backendData.getFilter());
				if (value instanceof ImportInventoryVo.Filter.FilterItem) {
					ImportInventoryVo.Filter.FilterItem filterItem = (ImportInventoryVo.Filter.FilterItem) value;
					if (filterItem != null && filterItem.getOp() != null && filterItem.getValue() != null) {
						stringBuilder.append(" AND ").append(humpToUnderline(field.getName()));
						switch (filterItem.getOp()) {
							case "eq":
								stringBuilder.append(" = ").append("'").append(filterItem.getValue()).append("'");
								break;
							case "like":
								stringBuilder.append(" LIKE'%").append(filterItem.getValue()).append("%' ");
								break;
							case "contain":
								List value1 = (List) filterItem.getValue();
								stringBuilder.append(" LIKE'%").append((String) value1.get(0)).append("%' ");
								break;
						}
					}
				}
				else if(value instanceof ImportInventoryVo.Filter.TimeFilterItem){
					ImportInventoryVo.Filter.TimeFilterItem timeFilterItem = (ImportInventoryVo.Filter.TimeFilterItem)value;

					if (timeFilterItem!= null && timeFilterItem.getItems()!= null &&timeFilterItem.getItems().size()>0) {
						if (timeFilterItem.getItems().get(0)!=null){
                             if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())){
								 stringBuilder.append(" AND ").append(" ((EXTRACT(EPOCH FROM INSTOCK_TIME) - EXTRACT(EPOCH FROM TIMESTAMP '1970-01-01 00:00:00')) * 1000) > ").append(timeFilterItem.getItems().get(0).getValue());
							 }
                             else{
								 stringBuilder.append(" AND ").append(" (CAST(INSTOCK_TIME AS DATE) - TO_DATE('1970-01-01 00:00:00', 'YYYY-MM-DD HH24:MI:SS')) * 86400 * 1000>").append(timeFilterItem.getItems().get(0).getValue());
							 }

						}
						if (timeFilterItem.getItems().get(1)!=null){
							if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())){
								stringBuilder.append(" AND ").append(" ((EXTRACT(EPOCH FROM INSTOCK_TIME) - EXTRACT(EPOCH FROM TIMESTAMP '1970-01-01 00:00:00')) * 1000) < ").append(timeFilterItem.getItems().get(1).getValue());
							}
							else{
								stringBuilder.append(" AND ").append(" (CAST(INSTOCK_TIME AS DATE) - TO_DATE('1970-01-01 00:00:00', 'YYYY-MM-DD HH24:MI:SS')) * 86400 * 1000 <").append(timeFilterItem.getItems().get(1).getValue());
							}
						}
					}
				}
				// 判断属性值是否为空
				else {
					if (value != null && !StrKit.isBlank(value.toString())) {
						// 拼接属性名和属性值到 SQL 语句
						stringBuilder.append(" AND ")
								.append("DATA_AUTH")
								.append(" = ");
						if (value instanceof String && StrKit.isBlank(value.toString())) {
							stringBuilder.append("'").append(value).append("'");
						} else if (value instanceof Number || value instanceof Boolean) {
							stringBuilder.append(value);
						} else {
							stringBuilder.append("'").append(value.toString()).append("'");
						}
					}
				}
			}
		} catch (IllegalAccessException e) {
			// e.printStackTrace();
		}
		return stringBuilder.toString();
	}
	/**
	 * @param name 转换前的驼峰式命名的字符串
	 * @return 转换后下划线大写方式命名的字符串
	 */
	public static String humpToUnderline(String name) {
		StringBuilder result = new StringBuilder();
		if (name != null && name.length() > 0) {
			// 将第一个字符处理成大写
			result.append(name.substring(0, 1).toUpperCase());
			// 循环处理其余字符
			for (int i = 1; i < name.length(); i++) {
				String s = name.substring(i, i + 1);
				// 在大写字母前添加下划线
				if (s.equals(s.toUpperCase()) && !Character.isDigit(s.charAt(0))) {
					result.append("_");
				}
				// 其他字符直接转成大写
				result.append(s.toUpperCase());
			}
		}
		return result.toString();
	}
}

