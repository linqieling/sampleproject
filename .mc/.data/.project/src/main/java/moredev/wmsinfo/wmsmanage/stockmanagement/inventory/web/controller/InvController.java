package moredev.wmsinfo.wmsmanage.stockmanagement.inventory.web.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.doctype.WmsDocType;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.basic.vo.PagingResultVo;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;

import moredev.wmsinfo.wmsmanage.stockmanagement.inventory.dao.InventoryDao;
import moredev.wmsinfo.wmsmanage.stockmanagement.inventory.model.entity.WmsInventoryDoc;
import moredev.wmsinfo.wmsmanage.stockmanagement.inventory.model.entity.WmsInventoryDocQuery;
import moredev.wmsinfo.wmsmanage.stockmanagement.inventory.service.InvService;
import net.bytebuddy.asm.Advice.This;

/**
 * @Title 盘点界面操作
 * @Description 盘点界面操作
 * @ClassName InvController
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-26 wzy 创建类
 */
@RestController
@RequestMapping("/webmvc/api/inventory")
public class InvController {
	private static Logger logging = LoggerFactory.getLogger(This.class);

	/**
	 * 
	 * @MethodName: getWhCodeInfo
	 * @Description: 获取仓库/库区/库位等信息
	 * @author wzy
	 * @param map  map 信息
	 * @return Object
	 * @date 2022-09-29 05:53:02
	 */
	@RequestMapping(value = "/getWhCodeInfo", method = RequestMethod.POST)
	@ResponseBody
	public Object getWhCodeInfo(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String areaSn = StrKit.toString(map.get("areaSn"));
		areaSn = areaSn.substring(1, areaSn.length() - 1);
		String[] areaSnArr = StrKit.splitToArray(areaSn, ',');
		if (areaSnArr.length < 1) {
			return Result.success(new ArrayList<SelectorDataSourceVo>());
		}
		String areaType = StrKit.toString(map.get("areaType"));
		InventoryDao inventory = new InventoryDao();
		return Result.success(inventory.getWhCode(areaSnArr, userPrincipal.getDataAuth(), areaType));
	}

	/**
	 * 
	 * @MethodName: getItemInfo
	 * @Description: 获取物料汇总/库存物料明细信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-09-29 05:53:02
	 */
	@RequestMapping(value = "/getItemInfo", method = RequestMethod.POST)
	@ResponseBody
	public Object getItemInfo(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		PagingResult<Map<String, Object>> pagingResult;
		PagingResultVo<Map<String, Object>> sumPagingResultVo = new PagingResultVo<Map<String, Object>>();
		PagingResultVo<Map<String, Object>> stockPagingResultVo = new PagingResultVo<Map<String, Object>>();
		HashMap<String, Object> paramMap = MapKit.newHashMap();
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String itemCode = StrKit.isBlankIfStr(map.get("invItemVal")) ? "" : StrKit.toString(map.get("invItemVal"));
			String custCode = StrKit.isBlankIfStr(map.get("invCustVal")) ? "" : StrKit.toString(map.get("invCustVal"));
			String supCode = StrKit.isBlankIfStr(map.get("invSupplisrVal")) ? ""
					: StrKit.toString(map.get("invSupplisrVal"));
			String whCode = StrKit.isBlankIfStr(map.get("invWhVal")) ? "" : StrKit.toString(map.get("invWhVal"));
			String districtCode = StrKit.isBlankIfStr(map.get("invDistrictVal")) ? ""
					: StrKit.toString(map.get("invDistrictVal"));
			String storageCode = StrKit.isBlankIfStr(map.get("invStorageVal")) ? ""
					: StrKit.toString(map.get("invStorageVal"));
			String storeEmp = StrKit.isBlankIfStr(map.get("invStorectVal")) ? ""
					: StrKit.toString(map.get("invStorectVal"));
			int offset = StrKit.toInt(StrKit.toString(map.get("offset")), 1);
			int limit = StrKit.toInt(StrKit.toString(map.get("limit")), 10);
			int stockOffset = StrKit.toInt(StrKit.toString(map.get("stockOffset")), 1);
			int stockLimit = StrKit.toInt(StrKit.toString(map.get("stockLimit")), 10);
			String auth = userPrincipal.getDataAuth();
			InventoryDao inventory = new InventoryDao();

			Pager pager = Pager.byPage(offset, limit);
			pagingResult = inventory.querySumItemByPage(itemCode, custCode, supCode, storeEmp, whCode, districtCode,
					storageCode, auth, pager);
			BeanUtils.copyProperties(pagingResult, sumPagingResultVo);
			sumPagingResultVo.setTotal(pagingResult.getTotalRecord());

			pager = Pager.byPage(stockOffset, stockLimit);
			pagingResult = inventory.queryStockItem(itemCode, custCode, supCode, storeEmp, whCode, districtCode,
					storageCode, auth, null, pager);
			BeanUtils.copyProperties(pagingResult, stockPagingResultVo);
			stockPagingResultVo.setTotal(pagingResult.getTotalRecord());

			paramMap.put("sumList", sumPagingResultVo);
			paramMap.put("stockList", stockPagingResultVo);
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("获取信息失败","default_module"));
		}
		return Result.success(paramMap);
	}

	/**
	 * 
	 * @MethodName: getItemSum
	 * @Description: 获取物料汇总信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-09-29 05:53:02
	 */
	@RequestMapping(value = "/getItemSum", method = RequestMethod.POST)
	@ResponseBody
	public Object getItemSum(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		PagingResult<Map<String, Object>> pagingResult;
		PagingResultVo<Map<String, Object>> sumPagingResultVo = new PagingResultVo<Map<String, Object>>();
		HashMap<String, Object> paramMap = MapKit.newHashMap();
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String itemCode = StrKit.isBlankIfStr(map.get("invItemVal")) ? "" : StrKit.toString(map.get("invItemVal"));
			String custCode = StrKit.isBlankIfStr(map.get("invCustVal")) ? "" : StrKit.toString(map.get("invCustVal"));
			String supCode = StrKit.isBlankIfStr(map.get("invSupplisrVal")) ? ""
					: StrKit.toString(map.get("invSupplisrVal"));
			String whCode = StrKit.isBlankIfStr(map.get("invWhVal")) ? "" : StrKit.toString(map.get("invWhVal"));
			String districtCode = StrKit.isBlankIfStr(map.get("invDistrictVal")) ? ""
					: StrKit.toString(map.get("invDistrictVal "));
			String storageCode = StrKit.isBlankIfStr(map.get("invStorageVal")) ? ""
					: StrKit.toString(map.get("invStorageVal"));
			String storeEmp = StrKit.isBlankIfStr(map.get("invStorectVal")) ? ""
					: StrKit.toString(map.get("invStorectVal"));
			int offset = StrKit.toInt(StrKit.toString(map.get("offset")), 1);
			int limit = StrKit.toInt(StrKit.toString(map.get("limit")), 10);
			String auth = userPrincipal.getDataAuth();
			InventoryDao inventory = new InventoryDao();

			Pager pager = Pager.byPage(offset, limit);
			pagingResult = inventory.querySumItemByPage(itemCode, custCode, supCode, storeEmp, whCode, districtCode,
					storageCode, auth, pager);
			BeanUtils.copyProperties(pagingResult, sumPagingResultVo);
			sumPagingResultVo.setTotal(pagingResult.getTotalRecord());

		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("获取信息失败","default_module"));
		}
		return Result.success(sumPagingResultVo);
	}

	/**
	 * 
	 * @MethodName: getItemStock
	 * @Description: 获取库存物料明细信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-09-29
	 */
	@RequestMapping(value = "/getItemStock", method = RequestMethod.POST)
	@ResponseBody
	public Object getItemStock(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		PagingResult<Map<String, Object>> pagingResult;
		PagingResultVo<Map<String, Object>> stockPagingResultVo = new PagingResultVo<Map<String, Object>>();
		HashMap<String, Object> paramMap = MapKit.newHashMap();
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String itemCode = StrKit.isBlankIfStr(map.get("invItemVal")) ? "" : StrKit.toString(map.get("invItemVal"));
			String custCode = StrKit.isBlankIfStr(map.get("invCustVal")) ? "" : StrKit.toString(map.get("invCustVal"));
			String supCode = StrKit.isBlankIfStr(map.get("invSupplisrVal")) ? ""
					: StrKit.toString(map.get("invSupplisrVal"));
			String whCode = StrKit.isBlankIfStr(map.get("invWhVal")) ? "" : StrKit.toString(map.get("invWhVal"));
			String districtCode = StrKit.isBlankIfStr(map.get("invDistrictVal")) ? ""
					: StrKit.toString(map.get("invDistrictVal "));
			String storageCode = StrKit.isBlankIfStr(map.get("invStorageVal")) ? ""
					: StrKit.toString(map.get("invStorageVal"));
			String storeEmp = StrKit.isBlankIfStr(map.get("invStorectVal")) ? ""
					: StrKit.toString(map.get("invStorectVal"));
			String itemSn = StrKit.isBlankIfStr(map.get("itemSn")) ? "" : StrKit.toString(map.get("itemSn"));
			int stockOffset = StrKit.toInt(StrKit.toString(map.get("stockOffset")), 1);
			int stockLimit = StrKit.toInt(StrKit.toString(map.get("stockLimit")), 10);
			String auth = userPrincipal.getDataAuth();
			InventoryDao inventory = new InventoryDao();

			Pager pager = Pager.byPage(stockOffset, stockLimit);
			pagingResult = inventory.queryStockItem(itemCode, custCode, supCode, storeEmp, whCode, districtCode,
					storageCode, auth, itemSn, pager);
			BeanUtils.copyProperties(pagingResult, stockPagingResultVo);
			stockPagingResultVo.setTotal(pagingResult.getTotalRecord());

			paramMap.put("stockList", stockPagingResultVo);
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("获取信息失败","default_module"));
		}
		return Result.success(stockPagingResultVo);
	}

	/**
	 * 
	 * @MethodName: saveInvInfo
	 * @Description: 保存盘点信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-09-29
	 */
	@RequestMapping(value = "/saveInvInfo", method = RequestMethod.POST)
	@ResponseBody
	public Object saveInvInfo(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		WmsInventoryDoc inventoryDoc;
		WmsInventoryDocQuery inventoryDocQuery;
		InvService invService = new InvService();
		String invIsItem;
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			inventoryDoc = JsonKit.fromJsonI18n(JsonKit.toJson(map.get("docArr")), WmsInventoryDoc.class);
			inventoryDocQuery = JsonKit.fromJson(JsonKit.toJson(map.get("docQueryArr")), WmsInventoryDocQuery.class);
			invIsItem = StrKit.toString(map.get("invIsItem"));
			return invService.saveInvInfo(inventoryDoc, inventoryDocQuery, invIsItem, userPrincipal);
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("保存盘点信息失败","default_module"));
		}
	}

	/**
	 * 
	 * @MethodName: getItemSumByInit
	 * @Description: 获取物料汇总
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-10-9
	 */
	@RequestMapping(value = "/getItemSumByInit", method = RequestMethod.POST)
	@ResponseBody
	public Object getItemSumByInit(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		InvService invService = new InvService();
		return invService.getItemSumByInit(map);
	}

	/**
	 * 
	 * @MethodName: getInvDetailByInit
	 * @Description: 获取盘点物料明细信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-10-9
	 */
	@RequestMapping(value = "/getInvDetailByInit", method = RequestMethod.POST)
	@ResponseBody
	public Object getInvDetailByInit(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		InvService invService = new InvService();
		return invService.getInvDetailByInit(map);
	}

	/**
	 * 
	 * @MethodName: editInvInfo
	 * @Description: 修改盘点信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-10-8
	 */
	@RequestMapping(value = "/editInvInfo", method = RequestMethod.POST)
	@ResponseBody
	public Object editInvInfo(HttpServletRequest request, @RequestBody Map<String, Object> map) {

		InvService invService = new InvService();
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			return invService.editInventoryInfo(map, userPrincipal);
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("保存盘点信息失败","default_module"));
		}
	}

	/**
	 * 
	 * @MethodName: delInvDetail
	 * @Description: 删除盘点明细信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-10-8
	 */
	@RequestMapping(value = "/delInvDetail", method = RequestMethod.POST)
	@ResponseBody
	public Object delInvDetail(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		InvService invService = new InvService();
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			return invService.delInvDetailById(map, userPrincipal);
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("删除盘点明细信息失败","default_module"));
		}
	}

	/**
	 * 
	 * @MethodName: delInventoryDoc
	 * @Description: 删除盘点信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-10-8
	 */
	@RequestMapping(value = "/delInventoryDoc", method = RequestMethod.POST)
	@ResponseBody
	public Object delInventoryDoc(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		InvService invService = new InvService();

		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		return invService.delInventoryDoc(map, userPrincipal);

	}

	/**
	 * 
	 * @MethodName: closeInventoryDoc
	 * @Description: 关结盘点信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-10-14
	 */
	@RequestMapping(value = "/closeInventoryDoc", method = RequestMethod.POST)
	@ResponseBody
	public Object closeInventoryDoc(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		InvService invService = new InvService();

		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		return invService.closeInventoryDoc(map, userPrincipal);

	}

	/**
	 * 
	 * @MethodName: getItemInfoByAudit
	 * @Description: 盘点审核获取盘点明细信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-10-19
	 */
	@RequestMapping(value = "/getItemInfoByAudit", method = RequestMethod.POST)
	@ResponseBody
	public Object getItemInfoByAudit(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		InvService invService = new InvService();

		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		return invService.getItemInfoByAudit(map, userPrincipal);

	}

	/**
	 * 
	 * @MethodName: editInventoryZero
	 * @Description: 盘点审核对明细进行盘0操作
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-10-19
	 */
	@RequestMapping(value = "/editInventoryZero", method = RequestMethod.POST)
	@ResponseBody
	public Object editInventoryZero(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		InvService invService = new InvService();

		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		return invService.editInventoryZeroService(map, userPrincipal);

	}

	/**
	 * 
	 * @MethodName: cancelInvZero
	 * @Description: 盘点审核对明细进行取消盘0操作
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-10-19
	 */
	@RequestMapping(value = "/cancelInvZero", method = RequestMethod.POST)
	@ResponseBody
	public Object cancelInvZero(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		InvService invService = new InvService();

		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		return invService.cancelInvZero(map, userPrincipal);

	}

	/**
	 * 
	 * @MethodName: getInvDocNoStatus
	 * @Description: 盘点审核对明细进行取消盘0操作
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-10-19
	 */
	@RequestMapping(value = "/getInvDocNoStatus", method = RequestMethod.POST)
	@ResponseBody
	public Object getInvDocNoStatus(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		InvService invService = new InvService();

		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		return invService.getInventoryDocStatus(map, userPrincipal);

	}

	/**
	 * 
	 * @MethodName: invInitiateAudit
	 * @Description: 盘点发起审核
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-10-19
	 */
	@RequestMapping(value = "/invInitiateAudits", method = RequestMethod.POST)
	@ResponseBody
	public Object invInitiateAudits(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		InvService invService = new InvService();

		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		return invService.invInitiateAudits(map, userPrincipal);

	}

	/**
	 * 
	 * @MethodName: SaveDocAutitInfo
	 * @Description: 盘点审核-通过
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-10-20
	 */
	@RequestMapping(value = "/saveAutitInfo", method = RequestMethod.POST)
	@ResponseBody
	public Object saveAutitInfo(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		InvService invService = new InvService();

		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();

		return invService.saveDocAutitService(map, userPrincipal);

	}

	/**
	 * 
	 * @MethodName: saveDocJejectInfo
	 * @Description: 盘点审核-拒绝
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-10-20
	 */
	@RequestMapping(value = "/saveDocJejectInfo", method = RequestMethod.POST)
	@ResponseBody
	public Object saveDocJejectInfo(HttpServletRequest request, @RequestBody Map<String, Object> map) {
		InvService invService = new InvService();

		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();


		return invService.jejectInfoService(map, userPrincipal);

	}

	/**
	 * 
	 * @MethodName: inventoryDocLigthUp
	 * @Description: 单据亮灯
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-5-19
	 */
	@RequestMapping(value = "/inventoryDocLigthUp", method = RequestMethod.POST)
	@ResponseBody
	public Object inventoryDocLigthUp() {
		InvService invService = new InvService();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String docNoId = data.optString("docNoId");
		return invService.checkLightDoc(userPrincipal.getDataAuth(), docNoId, "9", userPrincipal.getLoginName(),
				userPrincipal.getLocale());

	}

	/**
	 * 
	 * @MethodName: inventoryDocLigthOff
	 * @Description: 单据灭灯
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-5-19
	 */
	@RequestMapping(value = "/inventoryDocLigthOff", method = RequestMethod.POST)
	@ResponseBody
	public Object inventoryDocLigthOff() {
		InvService invService = new InvService();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String docNoId = data.optString("docNoId");
		return invService.checkLightDoc(userPrincipal.getDataAuth(), docNoId, "13", userPrincipal.getLoginName(),
				userPrincipal.getLocale());

	}
	
	@PostMapping("/getInventoryType")
	@ResponseBody
	public Response getInventoryType() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String docType = data.optString("docType");
		String dataAuth = userPrincipal.getDataAuth();
		// 校验请求参数是否为空
		if (StrKit.isBlank(docType)) {
			return Result.fail(ResponseCode.BAD_REQUEST);
		}
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WmsDocType> querWrapper = WrapperBuilder.create(WmsDocType.class);
		querWrapper.eq("TYPE_SN", docType);
		querWrapper.eq("DATA_AUTH", dataAuth);
		try {
			WmsDocType wmsDocType = daoSupport.find(querWrapper);
			if (wmsDocType == null) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("数据库错误","default_module"));
			}
			String typeName = wmsDocType.getTypeName();
			if (StrKit.isBlank(typeName)) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("数据库错误","default_module"));
			}
			return Result.success("success",typeName);
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(), e.getMessage());
		}
	}

}
