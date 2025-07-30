package moredev.wmsinfo.wmsmanage.stockmanagement.inventory.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;

import com.more.buss.db.wmsinfo.inventory.WmsInventoryDetail;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.TransactionSupport;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.ObjectKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.basic.vo.PagingResultVo;
import com.more.mes.common.barcode.GetSnService;

import moredev.defaultmodule.configurationcenter.warehouse.warehouseinformation.model.entity.WmsBackupMatCmd;
import moredev.defaultmodule.configurationcenter.warehouse.warehouseinformation.model.entity.WmsStockInoutTemp;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDetail;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveItem;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDetail;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;
import moredev.wmsinfo.wmsmanage.stockmanagement.inventory.dao.InventoryDao;
import moredev.wmsinfo.wmsmanage.stockmanagement.inventory.model.entity.WmsInventoryDoc;
import moredev.wmsinfo.wmsmanage.stockmanagement.inventory.model.entity.WmsInventoryDocQuery;
import moredev.wmsinfo.wmsmanage.stockmanagement.inventory.model.entity.WmsInventoryItem;
import moredev.wmsinfo.wmsmanage.stockmanagement.inventory.model.vo.InventoryDetailVo;
import net.bytebuddy.asm.Advice.This;

/**
 * @Title 盘点界面操作InvService
 * @Description 盘点界面操作
 * @ClassName InvService
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-9-26 wzy 创建类
 */
public class InvService {
	private Logger logging = LoggerFactory.getLogger(This.class);

	/**
	 * 
	 * @MethodName: saveInvInfo
	 * @Description: 保存盘点信息
	 * @param inventoryDoc      盘点单主表信息
	 * @param inventoryDocQuery 盘点单主表查询信息
	 * @param invIsItem         是否物料分盘
	 * @param userPrincipal     用户登录信息
	 * @author wzy
	 * @return Object
	 * @date 2022-09-29
	 */
	public Object saveInvInfo(WmsInventoryDoc inventoryDoc, WmsInventoryDocQuery inventoryDocQuery, String invIsItem,
			UserPrincipal userPrincipal) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		boolean isFlag = false;
		String docNo = "";
		GetSnService snService = new GetSnService();
		InventoryDao inventory = new InventoryDao();
		long newtime = DateKit.parse(DateKit.today()).getTime();
		long invDates = inventoryDoc.getInvDate().getTime();
		if (invDates > newtime) {
			isFlag = true;
		}
		try {
			status = transactionManager.getTransaction();
			inventoryDoc.setDataAuth(userPrincipal.getDataAuth());
			inventoryDoc.setCreateUser(userPrincipal.getUserId());
			inventoryDoc.setCreateTime(DateKit.currentTime());
			inventoryDocQuery.setCreateUser(userPrincipal.getUserId());
			inventoryDocQuery.setCreateTime(DateKit.currentTime());
			inventoryDocQuery.setDataAuth(userPrincipal.getDataAuth());
			inventoryDocQuery.setId(IdKit.simpleUUID());
			WmsInventoryItem inventoryItem = new WmsInventoryItem();
			if (StrKit.equals(invIsItem, "Y")) {
				List<Map<String, Object>> itemList = inventory.querySumItem(inventoryDocQuery.getItemList(),
						inventoryDocQuery.getCustList(), inventoryDocQuery.getSupplisrList(),
						inventoryDocQuery.getStoreList(), inventoryDocQuery.getWhList(),
						inventoryDocQuery.getDistrictList(), inventoryDocQuery.getStorageList(),
						userPrincipal.getDataAuth());
				if (null != itemList && itemList.size() > 0) {
					for (int i = 0; i < itemList.size(); i++) {
						// 入库单号
						docNo = snService.getSnForDocNum("DJ17", "", userPrincipal.getUserId(),
								userPrincipal.getDataAuth());

						if (docNo.indexOf("NG") != -1) {
							transactionManager.rollback(status);
							return Result.fail(docNo);
						}
						// docNo =
						// "DJ17"+LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
						inventoryDoc.setDocNo(docNo);
						inventoryDocQuery.setDocNo(docNo);
						String docId = addInventoryDoc(inventoryDoc);
						inventoryDocQuery.setId(IdKit.simpleUUID());
						ServiceFacade.getDaoSupport().insert(inventoryDocQuery);

						String itemId = IdKit.simpleUUID();
						inventoryItem.setDocId(docId);
						inventoryItem.setDataAuth(userPrincipal.getDataAuth());
						inventoryItem.setCreateUser(userPrincipal.getUserId());
						inventoryItem.setCreateTime(DateKit.currentTime());
						inventoryItem.setItemStatus("1");
						addInventoryItem(inventoryItem, itemList.get(i), itemId);

						inventory.insertInvDetail(docId, userPrincipal.getDataAuth(), inventoryDocQuery.getStoreList(),
								"1", inventoryDocQuery.getCustList(), inventoryDocQuery.getSupplisrList(),
								inventoryDocQuery.getDistrictList(), inventoryDocQuery.getStorageList(),
								userPrincipal.getUserId());

						inventory.editStockInfo(userPrincipal.getUserId(),
								getstockStatus(isFlag, inventoryDoc.getInvWay()), userPrincipal.getDataAuth(), docId);

					}
				}
			} else {
				// 入库单号
				docNo = snService.getSnForDocNum("DJ17", "", userPrincipal.getUserId(), userPrincipal.getDataAuth());
				// docNo =
				// "DJ17"+LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
				if (docNo.indexOf("NG") != -1) {
					transactionManager.rollback(status);
					return Result.fail(docNo);

				}
				inventoryDoc.setDocNo(docNo);
				inventoryDocQuery.setDocNo(docNo);
				String docId = addInventoryDoc(inventoryDoc);

				ServiceFacade.getDaoSupport().insert(inventoryDocQuery);
				inventory.insertInvItem(userPrincipal.getDataAuth(), docId, inventoryDocQuery.getItemList(),
						inventoryDocQuery.getCustList(), inventoryDocQuery.getSupplisrList(),
						inventoryDocQuery.getWhList(), inventoryDocQuery.getDistrictList(),
						inventoryDocQuery.getStorageList(), inventoryDocQuery.getStoreList(),
						userPrincipal.getUserId());

				inventory.insertInvDetail(docId, userPrincipal.getDataAuth(), inventoryDocQuery.getStoreList(), "1",
						inventoryDocQuery.getCustList(), inventoryDocQuery.getSupplisrList(),
						inventoryDocQuery.getDistrictList(), inventoryDocQuery.getStorageList(),
						userPrincipal.getUserId());

				inventory.editStockInfo(userPrincipal.getUserId(), getstockStatus(isFlag, inventoryDoc.getInvWay()),
						userPrincipal.getDataAuth(), docId);
			}
			transactionManager.commit(status);
			// transactionManager.rollback(status);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			logging.error("盘点单新增失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("盘点单新增失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("盘点单新增成功", "default_module"));
	}

	/**
	 * @Description: 盘点主表
	 * @Param: InventoryDoc 盘点单信息主表实体类
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-09-29 wzy 创建方法
	 */
	private String addInventoryDoc(WmsInventoryDoc inventoryDoc) {
		inventoryDoc.setId(IdKit.simpleUUID());
		// 1:人工创建
		inventoryDoc.setDocCreateType("1");
		inventoryDoc.setDocType("DJ17");
		inventoryDoc.setInvDocStatus("1");
		inventoryDoc.setIsUploadErp("N");
		ServiceFacade.getDaoSupport().insert(inventoryDoc);
		return inventoryDoc.getId();
	}

	/**
	 * @Description: 盘点物料
	 * @Param: inventoryItem 盘点单物料主表实体类
	 * @Param: itemList 库存数据
	 * @Param: itemId 物料id
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-09-29 wzy 创建方法
	 */
	private void addInventoryItem(WmsInventoryItem inventoryItem, Map itemList, String itemId) {
		inventoryItem.setId(itemId);
		inventoryItem.setItemCodeId(itemList.get("ITEM_CODE_ID").toString());
		inventoryItem.setStockQty(new BigDecimal(itemList.get("ITEM_NUM").toString()));
		inventoryItem.setWhId(StrKit.toString(itemList.get("WH_ID")));

		ServiceFacade.getDaoSupport().insert(inventoryItem);
	}

	/**
	 * @Description: 盘点状态
	 * @Param: isFlag 当前日期是否大于盘点日期 true/false
	 * @Param: invWay 盘点方式
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-09-29 wzy 创建方法
	 */
	public String getstockStatus(boolean isFlag, String invWay) {
		String status = "";
		if (isFlag == true) {
			status = "8";
		} else {
			if ("2".equals(invWay)) {
				status = "7";
			} else {
				status = "6";
			}
		}
		return status;
	}

	/**
	 * @Description: 获取物料汇总信息
	 * @Param: map 前端传参信息
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-8 wzy 创建方法
	 */
	public Object getItemSumByInit(Map<String, Object> map) {
		InventoryDao inventory = new InventoryDao();
		PagingResult<Map<String, Object>> pagingResult;
		PagingResultVo<Map<String, Object>> sumPagingResultVo = new PagingResultVo<Map<String, Object>>();
		HashMap<String, Object> paramMap = MapKit.newHashMap();
		try {
			int offset = StrKit.toInt(StrKit.toString(map.get("offset")), 1);
			int limit = StrKit.toInt(StrKit.toString(map.get("limit")), 10);
			String id = StrKit.toString(map.get("id"));
			Pager pager = Pager.byPage(offset, limit);
			pagingResult = inventory.getStockItemDoc(id, pager);
			BeanUtils.copyProperties(pagingResult, sumPagingResultVo);
			sumPagingResultVo.setTotal(pagingResult.getTotalRecord());
		} catch (Exception e) {
			// TODO: handle exception
			logging.error("初始化物料汇总信息失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("初始化物料汇总信息失败", "default_module"));
		}
		return Result.success(sumPagingResultVo);
	}

	/**
	 * @Description: 获取物料汇总信息
	 * @Param: map 前端传参信息
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-8 wzy 创建方法
	 */
	public Object getInvDetailByInit(Map<String, Object> map) {
		InventoryDao inventory = new InventoryDao();
		PagingResult<Map<String, Object>> pagingResult;
		PagingResultVo<Map<String, Object>> sumPagingResultVo = new PagingResultVo<Map<String, Object>>();
		try {
			int offset = StrKit.toInt(StrKit.toString(map.get("stockOffset")), 1);
			int limit = StrKit.toInt(StrKit.toString(map.get("stockLimit")), 10);
			String id = StrKit.toString(map.get("id"));
			Pager pager = Pager.byPage(offset, limit);
			pagingResult = inventory.getStockItemDetail(id, pager);
			BeanUtils.copyProperties(pagingResult, sumPagingResultVo);
			sumPagingResultVo.setTotal(pagingResult.getTotalRecord());
		} catch (Exception e) {
			// TODO: handle exception
			logging.error("初始化盘点明细信息失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("初始化盘点明细信息失败", "default_module"));
		}
		return Result.success(sumPagingResultVo);
	}

	/**
	 * @Description: 删除盘点明细信息
	 * @Param: map 前端传参信息
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-12 wzy 创建方法
	 */
	public Object delInvDetailById(Map<String, Object> map, UserPrincipal userPrincipal) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		InventoryDao inventory = new InventoryDao();
		PagingResult<Map<String, Object>> pagingResult;
		PagingResultVo<Map<String, Object>> sumPagingResultVo = new PagingResultVo<Map<String, Object>>();
		try {
			status = transactionManager.getTransaction();
			List<Map<String, Object>> json = (List<Map<String, Object>>) map.get("detailInfo");
			// 删除盘点明细信息，修改库存状态
			for (Map<String, Object> detailMap : json) {
				String detailId = StrKit.toString(detailMap.get("ID"));
				inventory.delDetailInfo(detailId);
				inventory.updateStockStatus(userPrincipal.getDataAuth(), StrKit.toString(detailMap.get("ITEM_SN")));
			}
			// 盘点单id
			String docId = StrKit.toString(map.get("docId"));
			inventory.delInventoryItemInfo(docId, userPrincipal.getDataAuth());
			inventory.updateInventoryItemItemQty(userPrincipal.getDataAuth(), docId);
			transactionManager.commit(status);
			// 获取盘点明细信息
			int offset = StrKit.toInt(StrKit.toString(map.get("stockOffset")), 1);
			int limit = StrKit.toInt(StrKit.toString(map.get("stockLimit")), 10);

			Pager pager = Pager.byPage(offset, limit);
			pagingResult = inventory.getStockItemDetail(docId, pager);
			BeanUtils.copyProperties(pagingResult, sumPagingResultVo);
			sumPagingResultVo.setTotal(pagingResult.getTotalRecord());

		} catch (Exception e) {

			// TODO: handle exception
			transactionManager.rollback(status);
			logging.error("移除盘点明细信息失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("移除盘点明细信息失败", "default_module"));
		}
		return Result.success(sumPagingResultVo);
	}

	/**
	 * @Description: 修改盘点信息
	 * @Param: map 前端返回信息
	 * @Param: userPrincipal 用户登录信息
	 * @Param:
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-12 wzy 创建方法
	 */
	public Object editInventoryInfo(Map<String, Object> map, UserPrincipal userPrincipal) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		WmsInventoryDoc inventoryDoc;
		WmsInventoryDocQuery inventoryDocQuery;
		InventoryDao bussInventory = new InventoryDao();
		boolean isFlag = false;
		try {
			status = transactionManager.getTransaction();
			inventoryDoc = JsonKit.fromJsonI18n(JsonKit.toJson(map.get("wmsInventoryDoc")), WmsInventoryDoc.class);
			inventoryDoc.setEditUser(userPrincipal.getUserId());
			inventoryDoc.setEditTime(DateKit.currentTime());
			List<String> stockIdInfo = StrKit.isNotBlank(map.get("docDetaile"))
					? (ArrayList<String>) map.get("docDetaile")
					: new ArrayList<String>();

			ServiceFacade.getDaoSupport().update(inventoryDoc);
			// 新增物料SN
			if (null != stockIdInfo && stockIdInfo.size() > 0) {
				bussInventory.insertInventoryItem(inventoryDoc.getId(), inventoryDoc.getDataAuth(),
						StrKit.join(",", stockIdInfo), userPrincipal.getUserId());
				bussInventory.insertInventoryItemDetial(inventoryDoc.getId(), inventoryDoc.getDataAuth(),
						StrKit.join(",", stockIdInfo), userPrincipal.getUserId());
			}

			long newtime = DateKit.parse(DateKit.today()).getTime();
			long invDates = inventoryDoc.getInvDate().getTime();
			if (invDates > newtime) {
				isFlag = true;
			}
			bussInventory.updateStockStauts(inventoryDoc.getId(), getstockStatus(isFlag, inventoryDoc.getInvWay()),
					inventoryDoc.getDataAuth());

			bussInventory.delInventoryItemInfo(inventoryDoc.getId(), inventoryDoc.getDataAuth());
			bussInventory.updateInventoryItemItemQty(inventoryDoc.getDataAuth(), inventoryDoc.getId());
			transactionManager.commit(status);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			logging.error("修改盘点信息失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("修改盘点信息失败", "default_module"));
		}

		return Result.success(ServiceFacade.getMessageSource().getProText("修改成功", "default_module"));

	}

	/**
	 * @Description: 修改盘点信息
	 * @Param: map 前端返回信息
	 * @Param: userPrincipal 用户登录信息
	 * @Param:
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-12 wzy 创建方法
	 */
	public Object delInventoryDoc(Map<String, Object> map, UserPrincipal userPrincipal) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		InventoryDao bussInventory = new InventoryDao();
		try {
			String auth = userPrincipal.getDataAuth();
			String docId = "";
			status = transactionManager.getTransaction();
			// 删除的盘点单集合
			boolean flag = true;
			List<Map<String, Object>> invList = JsonKit.fromJson(JsonKit.toJson(map.get("invDocVal")), List.class);
			for (Map<String, Object> docMap : invList) {
				if (!StrKit.toString(docMap.get("dataAuth")).equals(auth)) {
					flag = false;
					break;
				}
				bussInventory.editStockInfo(userPrincipal.getUserId(), "2", auth, StrKit.toString(docMap.get("id")));
				docId = StrKit.isBlank(docId) ? StrKit.toString(docMap.get("id"))
						: docId + "," + StrKit.toString(docMap.get("id"));
			}
			if (!flag) {
				transactionManager.rollback(status);
				return Result.fail(ServiceFacade.getMessageSource().getProText("组织机构不同，不允许删除", "default_module"));
			}
			if (StrKit.isNotBlank(docId)) {
				bussInventory.delInvItemDetail(auth, docId);
				bussInventory.delInvItem(auth, docId);
				bussInventory.delInvDoc(auth, docId);
			}
			transactionManager.commit(status);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			logging.error("修改盘点信息失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("删除盘点信息失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("删除成功", "default_module"));
	}

	/**
	 * @Description: 关结盘点信息
	 * @Param: map 前端返回信息
	 * @Param: userPrincipal 用户登录信息
	 * @Param:
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-12 wzy 创建方法
	 */
	public Object closeInventoryDoc(Map<String, Object> map, UserPrincipal userPrincipal) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		InventoryDao bussInventory = new InventoryDao();
		try {
			String auth = userPrincipal.getDataAuth();
			String userId = userPrincipal.getUserId();
			status = transactionManager.getTransaction();
			WmsInventoryDoc inventoryDoc = JsonKit.fromJsonI18n(JsonKit.toJson(map.get("invDocVal")),
					WmsInventoryDoc.class);
			WmsInventoryDoc inventory = ServiceFacade.getDaoSupport().find(inventoryDoc.getId(), WmsInventoryDoc.class);
			if (inventory.getInvDocStatus().equals("5") || inventory.getInvDocStatus().equals("6")) {
				transactionManager.rollback(status);
				return Result.fail(ServiceFacade.getMessageSource().getProText("盘点单已关结", "default_module"));
			} else if (inventory.getInvDocStatus().equals("8")) {
				transactionManager.rollback(status);
				return Result.fail(ServiceFacade.getMessageSource().getProText("单据已审核通过", "default_module"));
			} else if (inventory.getInvDocStatus().equals("7")) {
				transactionManager.rollback(status);
				return Result.fail(ServiceFacade.getMessageSource().getProText("单据已发起审核", "default_module"));
			}
			// 关结盘点单
			inventoryDoc.setCloseEmp(userId);
			inventoryDoc.setCloseTime(DateKit.currentTime());
			inventoryDoc.setAuditEmp(userId);
			inventoryDoc.setAuditTime(DateKit.currentTime());
			inventoryDoc.setInvDocStatus("6");
			ServiceFacade.getDaoSupport().update(inventoryDoc);
			bussInventory.upadateStockInfo(inventoryDoc.getId(), auth);

			bussInventory.editItemStatus(inventoryDoc.getId(), auth, "4");
			transactionManager.commit(status);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			logging.error("关结盘点信息失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("关结盘点信息失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("关结成功", "default_module"));
	}

	/**
	 * @Description: 盘点审核 获取盘点明细
	 * @Param: map 前端返回信息
	 * @Param: userPrincipal 用户登录信息
	 * @Param:
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-19 wzy 创建方法
	 */
	public Object getItemInfoByAudit(Map<String, Object> map, UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		InventoryDao inventory = new InventoryDao();
		PagingResult<Map<String, Object>> pagingResult;
		PagingResultVo<Map<String, Object>> sumPagingResultVo = new PagingResultVo<Map<String, Object>>();
		try {
			// 过滤条件
			InventoryDetailVo invDetailVo = JsonKit.fromJson(JsonKit.toJson(map.get("invDetail")),
					InventoryDetailVo.class);
			invDetailVo.setDataAuth(userPrincipal.getDataAuth());
			// 获取分页信息
			int offset = StrKit.toInt(StrKit.toString(map.get("offset")), 1);
			int limit = StrKit.toInt(StrKit.toString(map.get("limit")), 10);
			Pager pager = Pager.byPage(offset, limit);
			pagingResult = inventory.getItemInfoByAudit(invDetailVo, pager);
			BeanUtils.copyProperties(pagingResult, sumPagingResultVo);
			sumPagingResultVo.setTotal(pagingResult.getTotalRecord());
		} catch (Exception e) {
			// TODO: handle exception
			logging.error("获取盘点审核明细信息:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("获取盘点审核明细信息失败", "default_module"));
		}
		return Result.success(sumPagingResultVo);
	}

	/**
	 * 
	 * @MethodName: editInventoryZero
	 * @Description: 盘点审核对明细进行盘0操作
	 * @author wzy
	 * @param map
	 * @param UserPrincipal 用户登录信息
	 * @return Object
	 * @date 2022-10-19
	 */
	public Object editInventoryZeroService(Map<String, Object> map, UserPrincipal userPrincipal) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		InventoryDao bussInventory = new InventoryDao();
		PagingResult<Map<String, Object>> pagingResult;
		PagingResultVo<Map<String, Object>> sumPagingResultVo = new PagingResultVo<Map<String, Object>>();
		PagingResultVo<Map<String, Object>> auditPagingResultVo = new PagingResultVo<Map<String, Object>>();
		Map<String, Object> resMap = new HashMap<String, Object>();
		try {
			String auth = userPrincipal.getDataAuth();
			String userId = userPrincipal.getUserId();
			status = transactionManager.getTransaction();
			
			// 获取盘点单信息
			WmsInventoryDoc inventoryDoc = JsonKit.fromJson(JsonKit.toJson(map.get("invDocNoInfo")),
					WmsInventoryDoc.class);
		
			// 获取盘点明细信息
			List<Map<String, Object>> inventoryDetailList = JsonKit.fromJson(JsonKit.toJson(map.get("invDetailInfo")),
					List.class);
			// 修改盘点明细信息
			for (Map<String, Object> detailMap : inventoryDetailList) {
				bussInventory.updateInventoryDetail("2", "3", userId, 0, StrKit.toString(detailMap.get("ID")));
			}
			// 修改盘点物料信息
			bussInventory.updateItemStatus(inventoryDoc.getId(), auth);
			
			//查询带盘点信息的参数
			InventoryDetailVo inventoryDetail = new InventoryDetailVo();
			inventoryDetail.setDataAuth(auth);
			inventoryDetail.setInvStatus("1");
			inventoryDetail.setDocNo(inventoryDoc.getDocNo());

			// 获取分页信息
			int offset = 1;
			int limit = 10;
			Pager pager = Pager.byPage(offset, limit);
			// 重新获取待盘点信息
			pagingResult = bussInventory.getItemInfoByAudit(inventoryDetail, pager);
			BeanUtils.copyProperties(pagingResult, sumPagingResultVo);
			sumPagingResultVo.setTotal(pagingResult.getTotalRecord());
			// 获取待审核信息
			inventoryDetail.setInvStatus("2");
			pagingResult = bussInventory.getItemInfoByAudit(inventoryDetail, pager);
			BeanUtils.copyProperties(pagingResult, auditPagingResultVo);
			auditPagingResultVo.setTotal(pagingResult.getTotalRecord());
			resMap.put("invList", sumPagingResultVo);
			resMap.put("auditList", auditPagingResultVo);
			resMap.put("msg", ServiceFacade.getMessageSource().getProText("盘0成功", "default_module"));
			
			// 修改盘点信息
			inventoryDoc.setEditTime(DateKit.currentTime());
			inventoryDoc.setEditUser(userId);
			if (sumPagingResultVo.getTotal() > 0) {
				// 盘点中
				inventoryDoc.setInvDocStatus("2");
			}else {
				// 盘点完成
				inventoryDoc.setInvDocStatus("3");
			}
			ServiceFacade.getDaoSupport().update(inventoryDoc);
			
			transactionManager.commit(status);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			logging.error("盘0失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("盘0失败", "default_module"));
		}
		return Result.success(resMap);
	}

	/**
	 * 
	 * @MethodName: cancelInvZero
	 * @Description: 盘点审核对明细进行取消盘0操作
	 * @author wzy
	 * @param map
	 * @param UserPrincipal 用户登录信息
	 * @return Object
	 * @date 2022-10-19
	 */
	public Object cancelInvZero(Map<String, Object> map, UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		InventoryDao bussInventory = new InventoryDao();
		PagingResult<Map<String, Object>> pagingResult;
		PagingResultVo<Map<String, Object>> sumPagingResultVo = new PagingResultVo<Map<String, Object>>();
		PagingResultVo<Map<String, Object>> auditPagingResultVo = new PagingResultVo<Map<String, Object>>();
		Map<String, Object> resMap = new HashMap<String, Object>();
		try {
			boolean flag = true;
			String auth = userPrincipal.getDataAuth();
			String userId = userPrincipal.getUserId();
			status = transactionManager.getTransaction();
			// 获取盘点明细信息
			List<Map<String, Object>> inventoryDetailList = JsonKit.fromJson(JsonKit.toJson(map.get("invDetailInfo")),
					List.class);
			WmsInventoryDetail invDetail;
			// 修改盘点明细信息
			for (Map<String, Object> detailMap : inventoryDetailList) {
				invDetail = ServiceFacade.getDaoSupport().find(StrKit.toString(detailMap.get("ID")),
						WmsInventoryDetail.class);
				if (!invDetail.getInvResult().equals("3")) {
					flag = false;
					break;
				}
				bussInventory.updateInvDetail("1", "", userId, StrKit.toString(detailMap.get("ID")));
			}
			if (!flag) {
				transactionManager.rollback(status);
				return Result.fail(ServiceFacade.getMessageSource().getProText("请选择盘零的物料SN", "default_module"));
			}
			// 获取盘点单信息
			WmsInventoryDoc inventoryDoc = JsonKit.fromJson(JsonKit.toJson(map.get("invDocNoInfo")),
					WmsInventoryDoc.class);

			// 修改盘点信息
			ServiceFacade.getDaoSupport().update(inventoryDoc);
			// 判断是否所有物料状态都为待盘点    将状态设置为开立
			List<WmsInventoryDetail> wlist = bussInventory.getInventoryDetailInfo(inventoryDoc.getId(), auth,
					" and t.INV_STATUS !='1' ");
			if (null == wlist || wlist.size() == 0) {
				inventoryDoc.setEditTime(DateKit.currentTime());
				inventoryDoc.setEditUser(userId);
				inventoryDoc.setInvDocStatus("1");
				ServiceFacade.getDaoSupport().update(inventoryDoc);
			}else {
				//盘点中
				inventoryDoc.setEditTime(DateKit.currentTime());
				inventoryDoc.setEditUser(userId);
				inventoryDoc.setInvDocStatus("2");
				ServiceFacade.getDaoSupport().update(inventoryDoc);
			}
			// 修改盘点物料信息
			bussInventory.editItemStatus(inventoryDoc.getId(), auth);

			// 获取分页信息
			int offset = 1;
			int limit = 10;
			Pager pager = Pager.byPage(offset, limit);
			// 重新获取待盘点信息
			InventoryDetailVo inventoryDetail = new InventoryDetailVo();
			inventoryDetail.setDataAuth(auth);
			inventoryDetail.setInvStatus("1");
			inventoryDetail.setDocNo(inventoryDoc.getDocNo());
			pagingResult = bussInventory.getItemInfoByAudit(inventoryDetail, pager);
			BeanUtils.copyProperties(pagingResult, sumPagingResultVo);
			sumPagingResultVo.setTotal(pagingResult.getTotalRecord());
			// 获取待审核信息
			inventoryDetail.setInvStatus("2");
			pagingResult = bussInventory.getItemInfoByAudit(inventoryDetail, pager);
			BeanUtils.copyProperties(pagingResult, auditPagingResultVo);
			auditPagingResultVo.setTotal(pagingResult.getTotalRecord());
			resMap.put("invList", sumPagingResultVo);
			resMap.put("auditList", auditPagingResultVo);
			resMap.put("msg", ServiceFacade.getMessageSource().getProText("取消盘0成功", "default_module"));
			transactionManager.commit(status);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			logging.error("取消盘0失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("取消盘0失败", "default_module"));
		}
		return Result.success(resMap);
	}

	/**
	 * 
	 * @MethodName: editInventoryZero
	 * @Description: 获取盘点单状态
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2022-10-19
	 */
	public Object getInventoryDocStatus(Map<String, Object> map, UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		WmsInventoryDoc inventoryDoc;
		try {
			String id = StrKit.toString(map.get("ID"));
			inventoryDoc = ServiceFacade.getDaoSupport().find(id, WmsInventoryDoc.class);
		} catch (Exception e) {
			// TODO: handle exception
			logging.error("获取盘点状态失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("获取盘点状态失败", "default_module"));
		}
		return Result.success(inventoryDoc);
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
	public Object invInitiateAudits(Map<String, Object> map, UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		InventoryDao bussInventory = new InventoryDao();
		Map<String, Object> resMap = new HashMap<String, Object>();
		String msg = "";
		try {
			String auth = userPrincipal.getDataAuth();
			String userId = userPrincipal.getUserId();
			status = transactionManager.getTransaction();

			// 获取盘点单信息
			WmsInventoryDoc inventoryDoc = ServiceFacade.getDaoSupport().find(StrKit.toString(map.get("id")),
					WmsInventoryDoc.class);
			// String invRange=inventoryDoc.getInvRange();
			// 验证盘点单的状态
			String invDocStatus = inventoryDoc.getInvDocStatus();
			if (!"2".equals(invDocStatus) && !"3".equals(invDocStatus)) {
				msg = "盘点单的状态不对，不能提交流程";
			}
			List<WmsInventoryDetail> wlist = bussInventory.getInventoryDetailInfo(inventoryDoc.getId(), auth,
					" AND T.INV_STATUS ='1' ");
			if (null != wlist && wlist.size() > 0 && inventoryDoc.getInvRange().equals("1")) {
				msg = "存在待盘点的物料,不允许提交审核";
			}
			if (StrKit.isNotBlank(msg)) {
				transactionManager.rollback(status);
				return Result.fail(msg);
			}

			inventoryDoc.setInvDocStatus("7");
			inventoryDoc.setProcessId("1");
			inventoryDoc.setEditTime(DateKit.currentTime());
			inventoryDoc.setEditUser(userId);
			ServiceFacade.getDaoSupport().update(inventoryDoc);
			transactionManager.commit(status);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			logging.error("发起审核失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("发起审核失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("发起审核成功", "default_module"));
	}

	/**
	 * 
	 * @MethodName: saveDocAutitService
	 * @Description: 盘点审核
	 * @author wzy
	 * @param UserPrincipal 当前用户登录信息
	 * @param map
	 * @return Object
	 * @date 2022-10-20
	 */
	public Object saveDocAutitService(Map<String, Object> map, UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		TransactionSupport transactionSupport = ServiceFacade.getTransactionSupport(); // 流水码使用单独事务提交
		JdbcTransactionDefinition transactionDefinition = transactionSupport.getTransactionDefinition();
		transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
		JdbcTransactionManager transactionManager = transactionSupport.getTransactionManager();
		JdbcTransactionStatus status = transactionManager.getTransaction(transactionDefinition);
		
		InventoryDao bussInventory = new InventoryDao();
		Map<String, Object> resMap = new HashMap<String, Object>();
		String msg = "";
		try {
			String auth = userPrincipal.getDataAuth();
			String userId = userPrincipal.getUserId();
			// 获取盘点单信息
			WmsInventoryDoc inventoryDoc = ServiceFacade.getDaoSupport().find(StrKit.toString(map.get("id")),
					WmsInventoryDoc.class);
			if (ObjectKit.isEmpty(inventoryDoc) ) {
				msg = "未获取到盘点单信息";
			}
//			List<WmsInventoryDoc> list =new ArrayList<WmsInventoryDoc>();
//			if (list.size() ==0 ) {
//				msg = "未获取到盘点单信息";
//			}
			String docId = inventoryDoc.getId();
			String invRange = inventoryDoc.getInvRange();
			if (invRange.equals("1")) {
				List<WmsInventoryDetail> wlist = bussInventory.getInventoryDetailInfo(docId, auth,
						" AND T.INV_STATUS ='1' ");
				if (null != wlist && wlist.size() > 0) {
					msg = "存在待盘点的物料,不允许提交审核";
				}
			}

			if (StrKit.isNotBlank(msg)) {
				transactionManager.rollback(status);
				return Result.fail(msg);
			}

			bussInventory.auditInvDetail(DateKit.currentTime(), "2", "3", docId, auth, userId);

			
			String res = this.light(userPrincipal.getDataAuth(), inventoryDoc.getDocNo(), null, "13",
					userPrincipal.getLoginName(), userPrincipal.getLocale());
			if (!res.equals("OK")) {
				transactionManager.rollback(status);
				return Result.fail(res);
			}
			ExecuteLightUp(inventoryDoc.getDocNo(), userPrincipal.getDataAuth());
			// 单号
			String docNo = null;
			// 判断盘点物料表盈亏数量是否为0，不为0则生成对应的入库单或出库单,盘0的也生成出库单
			List<WmsInventoryItem> iList = bussInventory.getInventoryItem(docId, auth);
			if (iList != null && iList.size() > 0) {
				WmsStockInoutTemp stockInoutTemp = new WmsStockInoutTemp();
				stockInoutTemp.setDataAuth(auth);
				stockInoutTemp.setStatisDate(DateKit.currentTime());
				stockInoutTemp.setStatus(new BigDecimal(0));
				stockInoutTemp.setCreateTime(DateKit.currentTime());
				stockInoutTemp.setCreateUser(userId);
				// 根据物料料号获取盘点的物料sn
				boolean tempFlag = false;
				// 入库单号
				String wrdDocNum = null;
				String wrdDocId = null;
				// 其他出库单号
				String wodDocNum = null;
				String wodDocId = null;
				// 物料行id
				String itemId = null;
				// 物料行id
				String itemCode = null;
				// 物料料号id
				String itemCodeId = null;
				GetSnService getSnService = new GetSnService();
				// 入库单号
				wrdDocNum = getSnService.getSnForDocNum("DJ06", "", userId, auth);
				wrdDocId = IdKit.simpleUUID();
				// 出库单号
				wodDocNum = getSnService.getSnForDocNum("DJ14", "", userId, auth);
				wodDocId = IdKit.simpleUUID();
				for (WmsInventoryItem inventoryItem : iList) {

					docNo = inventoryDoc.getDocNo();
					itemId = inventoryItem.getId();
					// itemCode = inventoryItem.getItemCode();
					itemCodeId = inventoryItem.getItemCodeId();
					List<WmsInventoryDetail> deList = bussInventory.getInventoryDetailByIetmId(itemId, auth);
					// 修改盘点物料盈亏数量
					bussInventory.editInventoryItem(docId, auth, itemId);
					// 修改盘点明细审核信息
					bussInventory.editInventoryDetailInfo(docId, itemId, auth, userId);
					int outCount = 1;
					int inCount = 1;
					for (WmsInventoryDetail inventoryDetail : deList) {
						BigDecimal profit = inventoryDetail.getProfitQty();
						BigDecimal stockQty = inventoryDetail.getStockQty();
						BigDecimal inventoryNum = inventoryDetail.getInvQty();
						BigDecimal tempNum = inventoryNum.subtract(stockQty);
						String tempId = "";
						// 盘盈（盘盈数量>0）则要其他入库
						if (profit.compareTo(new BigDecimal(0)) > 0) {
							// 判断是否有当前盘点单号关联的其他入库单
							WmsReceiveItem inItem = bussInventory.getReDocQtyInfo(docNo, itemCodeId, auth);
							if (tempNum.compareTo(new BigDecimal(0)) != 0) {

								if (null != inItem) {
									// 修改
									// 给物料列表ID赋值
									tempId = inItem.getId();
									inItem.setEditTime(DateKit.currentTime());
									inItem.setEditUser(userId);
									inItem.setPlanQty(inItem.getPlanQty().add(tempNum));
									inItem.setReceiveQty(inItem.getReceiveQty().add(tempNum));
									inItem.setHandoverQty(inItem.getHandoverQty().add(tempNum));
									ServiceFacade.getDaoSupport().update(inItem);
									// 添加入库出库临时表
									stockInoutTemp.setInQty(inItem.getReceiveQty());
									stockInoutTemp.setId(IdKit.simpleUUID());
									stockInoutTemp.setItemCodeId(itemCodeId);
									ServiceFacade.getDaoSupport().insert(stockInoutTemp);
								} else {
									inItem = new WmsReceiveItem();
									tempId = IdKit.simpleUUID();
									// 添加入库物料表信息
									inItem.setId(tempId);
									inItem.setReceiveDocId(wrdDocId);
									inItem.setStatus("3");
									inItem.setItemCodeId(itemCodeId);
									inItem.setItemSeq(new BigDecimal(inCount));
									inItem.setPlanQty(tempNum);
									inItem.setReceiveQty(tempNum);
									// inItem.setGifQty(new BigDecimal(0));
									inItem.setHandoverQty(tempNum);
									inItem.setWhId(inventoryDetail.getWhId());
									inItem.setConnectDoc(docNo);
									inItem.setDataAuth(auth);
									inItem.setCreateUser(userId);
									inItem.setCreateTime(DateKit.currentTime());
									ServiceFacade.getDaoSupport().insert(inItem);

									// 添加入库表信息
									WmsReceiveDoc receiveDoc = new WmsReceiveDoc();
									receiveDoc.setDataAuth(auth);
									receiveDoc.setCreateUser(userId);
									receiveDoc.setCreateTime(DateKit.currentTime());
									receiveDoc.setId(IdKit.simpleUUID());
									receiveDoc.setDocNo(wrdDocNum);
									receiveDoc.setPlanReceiveDate(DateKit.currentTime());
									receiveDoc.setReceiveDate(DateKit.currentTime());
									ServiceFacade.getDaoSupport().insert(receiveDoc);
									// 添加出入库临时信息表
									stockInoutTemp.setInQty(tempNum);
									stockInoutTemp.setId(IdKit.simpleUUID());
									stockInoutTemp.setItemCodeId(itemCodeId);
									ServiceFacade.getDaoSupport().insert(stockInoutTemp);
									inCount++;
								}
								// 添加物料明细信息
								WmsReceiveDetail itemDetail = new WmsReceiveDetail();
								itemDetail.setDataAuth(auth);
								itemDetail.setId(IdKit.simpleUUID());
								itemDetail.setItemId(tempId);
								itemDetail.setItemSn(inventoryDetail.getItemSn());
								itemDetail.setItemCodeId(itemCodeId);
								itemDetail.setItemQty(inventoryDetail.getProfitQty());
								itemDetail.setItemLot(inventoryDetail.getItemLot());
								itemDetail.setHandoverEmp(userId);
								itemDetail.setHandoverTime(DateKit.currentTime());
								itemDetail.setWhId(inventoryDetail.getWhId());
								itemDetail.setStorageId(inventoryDetail.getStorageId());
								itemDetail.setDistrictId(inventoryDetail.getDistrictId());
								itemDetail.setPackFirst(inventoryDetail.getPackFirst());
								itemDetail.setPackSecond(inventoryDetail.getPackSecond());
								itemDetail.setPackThird(inventoryDetail.getPackThird());
								itemDetail.setPackForth(inventoryDetail.getPackForth());
								itemDetail.setCreateUser(userId);
								itemDetail.setCreateTime(DateKit.currentTime());
								ServiceFacade.getDaoSupport().insert(itemDetail);

								String itemSn = inventoryDetail.getItemSn();
								// 库存信息表是否有当前物料snxin 没有 则添加
								int count = bussInventory.getStockItemSn(itemSn, auth);
								if (count == 0) {
									bussInventory.addStockInfo(itemSn, userId, auth);
								}
							}

						} else {
							// 盘亏（盘盈数量<0）或者盘0 则要其他出库
							WmsOutstockItem outItem = bussInventory.getOutDocQtyInfo(docNo, itemCodeId, auth);
							if (tempNum.compareTo(new BigDecimal(0)) != 0) {
								String tempIid = "";
								if (null != outItem) {
									// 其他出库物料信息修改
									tempId = outItem.getId();
									outItem.setPlanQty(outItem.getPlanQty().add(tempNum.abs()));
									outItem.setOutQty(outItem.getOutQty().add(tempNum.abs()));
									outItem.setHandoverQty(outItem.getHandoverQty().add(tempNum.abs()));
									outItem.setEditUser(userId);
									outItem.setEditTime(DateKit.currentTime());
									ServiceFacade.getDaoSupport().update(outItem);
									// 新增出入库临时表信息
									stockInoutTemp.setOutQty(outItem.getOutQty());
									stockInoutTemp.setId(IdKit.simpleUUID());
									stockInoutTemp.setItemCodeId(itemCodeId);
									ServiceFacade.getDaoSupport().insert(stockInoutTemp);
								} else {
									// 新增出库物料信息
									tempIid = IdKit.simpleUUID();
									outItem = new WmsOutstockItem();
									outItem.setId(tempIid);
									outItem.setPlanQty(tempNum.abs());
									outItem.setOutQty(tempNum.abs());
									outItem.setDataAuth(auth);
									outItem.setCreateUser(userId);
									outItem.setCreateTime(DateKit.currentTime());
									outItem.setOutstockDocId(wodDocId);
									outItem.setStatus("3");
									outItem.setItemCodeId(itemCodeId);
									outItem.setItemSeq(new BigDecimal(outCount));
									outItem.setConnectDoc(docNo);
									outItem.setHandoverQty(tempNum.abs());
									outItem.setWhId(inventoryDetail.getWhId());
									outItem.setOutstockDocId(wodDocId);
									ServiceFacade.getDaoSupport().insert(outItem);
									// 插入出入库单临时信息
									stockInoutTemp.setOutQty(outItem.getOutQty());
									stockInoutTemp.setId(IdKit.simpleUUID());
									stockInoutTemp.setItemCodeId(itemCodeId);
									ServiceFacade.getDaoSupport().insert(stockInoutTemp);
									outCount++;
								}
								// 插入出库单详细信息
								WmsOutstockDetail outDetail = new WmsOutstockDetail();
								outDetail.setId(IdKit.simpleUUID());
								outDetail.setDataAuth(auth);
								outDetail.setCreateUser(userId);
								outDetail.setCreateTime(DateKit.currentTime());
								outDetail.setItemId(tempIid);
								outDetail.setItemSn(inventoryDetail.getItemSn());
								outDetail.setItemCodeId(itemCodeId);
								outDetail.setItemQty(inventoryDetail.getProfitQty().abs());
								outDetail.setItemLot(inventoryDetail.getItemLot());
								outDetail.setWhId(inventoryItem.getWhId());
								outDetail.setStorageId(inventoryDetail.getStorageId());
								outDetail.setDistrictId(inventoryDetail.getDistrictId());
								//容器信息  psp 2023-9-25 
								outDetail.setPackFirst(inventoryDetail.getPackFirst());
								outDetail.setPackSecond(inventoryDetail.getPackSecond());
								outDetail.setPackThird(inventoryDetail.getPackThird());
								outDetail.setPackForth(inventoryDetail.getPackForth());
								outDetail.setHandoverTime(DateKit.currentTime());
								outDetail.setHandoverEmp(userId);
								ServiceFacade.getDaoSupport().insert(outDetail);
							}
						}
					}
					
				}

				List<WmsInventoryDetail> pList = bussInventory.getwInvDetail("1", docId, auth);
				if (null != pList && !pList.isEmpty()) {
					WmsReceiveDoc receiveDoc = new WmsReceiveDoc();
					receiveDoc.setId(wrdDocId);
					receiveDoc.setDocNo(wrdDocNum);
					receiveDoc.setDocType("DJ06");
					receiveDoc.setDocStatus("3");
					receiveDoc.setIsUrgent("N");
					receiveDoc.setDataAuth(auth);
					receiveDoc.setCreateUser(userId);
					receiveDoc.setCreateTime(DateKit.currentTime());
					receiveDoc.setCloseEmp(userId);
					receiveDoc.setCloseTime(DateKit.currentTime());
					receiveDoc.setIsUploadErp("N");
					receiveDoc.setPlanReceiveDate(DateKit.currentTime());
					receiveDoc.setReceiveDate(DateKit.currentTime());
					ServiceFacade.getDaoSupport().insert(receiveDoc);
				}
				pList = bussInventory.getwInvDetail("2", docId, auth);
				if (null != pList && !pList.isEmpty()) {
					// 插入出库单信息
					WmsOutstockDoc stockDoc = new WmsOutstockDoc();
					stockDoc.setId(wodDocId);
					stockDoc.setDocType("DJ14");
					stockDoc.setDocNo(wodDocNum);
					stockDoc.setDocStatus("3");
					stockDoc.setOutstockDate(DateKit.currentTime());
					stockDoc.setPlanOutstockDate(DateKit.currentTime());
					stockDoc.setIsUrgent("N");
					stockDoc.setIsUploadErp("N");
					stockDoc.setIsUrgent("N");
					stockDoc.setCreateUser(userId);
					stockDoc.setCreateTime(DateKit.currentTime());
					stockDoc.setCloseEmp(userId);
					stockDoc.setCloseTime(DateKit.currentTime());
					stockDoc.setIsUploadErp("N");
					stockDoc.setDataAuth(auth);
					ServiceFacade.getDaoSupport().insert(stockDoc);
				}
			}
			// 根据盘点物料明细表盘盈数量不为0的数据调整对应物料SN的库存数据，库存数量=盘点数量
			List<WmsInventoryDetail> pList = bussInventory.getwInvDetail("3", docId, auth);
			if (pList != null && pList.size() > 0) {
				String itemSn = null;
				String upSql = "";
				for (WmsInventoryDetail inventoryDetail : pList) {
					// 修改库存数量=盘点数量
					bussInventory.editStockInfo(inventoryDetail.getInvQty(), DateKit.currentTime(), userId,
							inventoryDetail.getItemSn(), auth);
				}
			}
			// 若为盘0物料，将盘0物料库存信息复制到库存日志表，删除库存信息表数据
			bussInventory.addStockInfoHistory(ServiceFacade.getMessageSource().getProText("盘点单据审核-盘0插入数据", "default_module"), docNo,
					auth, userId, userPrincipal.getDeptId());

			// 删除库存信息表数据
			bussInventory.delStockInfo(docId, auth);

			bussInventory.upadateStockInfo("1", docId, auth);

			// 修改盘点明细物料状态为盘点完成
			bussInventory.editItemStatus(docId, auth, "3");

			// 将盘点状态改成审核通过8
			inventoryDoc.setInvDocStatus("8");
			inventoryDoc.setAuditEmp(userId);
			inventoryDoc.setAuditTime(DateKit.currentTime());
			inventoryDoc.setEditUser(userId);
			inventoryDoc.setEditTime(DateKit.currentTime());
			ServiceFacade.getDaoSupport().update(inventoryDoc);
			transactionManager.commit(status);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			logging.error("单据审核失败:" + this.getClass(), e);
//			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//					ServiceFacade.getMessageSource().getProText("单据审核失败", "default_module"));
			return Result.fail(ServiceFacade.getMessageSource().getProText("单据审核失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("单据审核成功", "default_module"));
	}

	/**
	 * 
	 * @MethodName: jejectInfoService
	 * @Description: 盘点审核-拒绝
	 * @author wzy
	 * @param map
	 * @param userPrincipal 登录用户信息
	 * @return Object
	 * @date 2022-10-26
	 */
	public Object jejectInfoService(Map<String, Object> map, UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		InventoryDao bussInventory = new InventoryDao();
		Map<String, Object> resMap = new HashMap<String, Object>();
		String msg = "";
		try {
			String auth = userPrincipal.getDataAuth();
			String userId = userPrincipal.getUserId();
			status = transactionManager.getTransaction();
			// 获取盘点单信息
			WmsInventoryDoc inventoryDoc = ServiceFacade.getDaoSupport().find(StrKit.toString(map.get("id")),
					WmsInventoryDoc.class);
			inventoryDoc.setCloseEmp(userId);
			inventoryDoc.setCloseTime(DateKit.currentTime());
			inventoryDoc.setEditUser(userId);
			inventoryDoc.setEditTime(DateKit.currentTime());
			inventoryDoc.setAuditEmp(userId);
			inventoryDoc.setAuditTime(DateKit.currentTime());
			inventoryDoc.setInvDocStatus("9");

			String res = this.light(userPrincipal.getDataAuth(), inventoryDoc.getDocNo(), null, "13",
					userPrincipal.getLoginName(), userPrincipal.getLocale());
			if (!res.equals("OK")) {
				transactionManager.rollback(status);
				return Result.fail(res);
			}
			ExecuteLightUp(inventoryDoc.getDocNo(), userPrincipal.getDataAuth());
			ServiceFacade.getDaoSupport().update(inventoryDoc);

			// 将盘点物料明细移至盘点单明细日志表内
			bussInventory.addStockInfoHistory("盘点关结", inventoryDoc.getId(), auth, userId, userPrincipal.getDeptId());
			// 审核/单据关结/删除，则修改库存表状态为之前状态
			bussInventory.upadateStockInfo("1", inventoryDoc.getId(), auth);
			// 修改盘点明细信息
			bussInventory.editInventoryDetailInfo(inventoryDoc.getId(), null, auth, userId);
			transactionManager.commit(status);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			logging.error("单据审核失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("单据审核失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("处理成功", "default_module"));
	}

	public Object light(String dataAuth, String whCode, String type, String loginName, String mLang) {
		// TODO Auto-generated method stub
		JdbcTransactionDefinition definition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
//		// 配置事务传播行为： 总是开启新事务
		definition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction(definition);
			String res = this.light(dataAuth, null, whCode, null, null, type, null, loginName, mLang);
			if (!res.equals("OK")) {
				transactionManager.rollback(status);
				return Result.fail(ResponseCode.BAD_REQUEST, res);
			}
			this.ExecuteLightUp(whCode, dataAuth);
			transactionManager.commit(status);
		} catch (Throwable e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}

		return Result.success(getLightResMsg(type));
	}

	private String getLightResMsg(String type) {
		String msg = "";
		switch (type) {
		case "9":
			msg = ServiceFacade.getMessageSource().getProText("亮灯成功", "default_module");
			break;
		case "13":
			msg = ServiceFacade.getMessageSource().getProText("灭灯成功", "default_module");
			break;
		default:
			break;
		}
		return msg;
	}

	/**
	 * 
	 * 根据单据号和组织机构 获取单据亮灯的命令信息
	 * 
	 * @param docNo       单据号
	 * @param dataAuth    组织机构
	 * @param modelAction
	 */
	private void ExecuteLightUp(String docNo, String dataAuth) {
		// TODO Auto-generated method stub
		try {
			InventoryDao bussInventory = new InventoryDao();
			List<WmsBackupMatCmd> cmdList = bussInventory.getcmdList(docNo, dataAuth);
			String cmd = null;
			if (cmdList != null && cmdList.size() > 0) {
				int num = cmdList.size();
				String offCmd = "";// 灭灯
				String ligCmd = "";// 亮灯
				String flaCmd = "";// 闪灯
				for (int i = 0; i < num; i++) {
					cmd = (String) cmdList.get(i).getCmd();
					if (StrKit.isNotBlank(cmd) && !"null".equals(cmd)) {
						if (cmd.indexOf("@@OFF") != -1) { // 有灭灯指令
							String[] cmdStr = cmd.split("@@OFF");
							offCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
						}
						if (cmd.indexOf("@@LIGHT") != -1) { // 有亮灯指令
							String[] cmdStr = cmd.split("@@LIGHT");
							ligCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
						}
						if (cmd.indexOf("@@FLASH") != -1) { // 有闪灯指令
							String[] cmdStr = cmd.split("@@FLASH");
							flaCmd += cmdStr[1].substring(cmdStr[1].indexOf("[") + 1, cmdStr[1].indexOf("]"));
						}
					}
				}
				String lightCmd = offCmd + ligCmd + flaCmd;
				com.more.led.executor.Shelfexecutor shelf = new com.more.led.executor.Shelfexecutor();
				Boolean isTrue = shelf.Execute(lightCmd);
			}
		} catch (Exception e) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}
	}

	/**
	 * 
	 * 根据单号 执行亮灯/灭灯的存储过程
	 * 
	 * @param dataAuth    组织机构
	 * @param docNo       单据号
	 * @param whCode      仓库
	 * @param type        操作类型
	 * @param modelAction
	 * @return
	 */
	public String light(String dataAuth, String docNo, String whCode, String type, String loginName, String mLang) {
		return this.light(dataAuth, docNo, whCode, null, null, type, null, loginName, mLang);
	}

	/**
	 * 执行亮灯/灭灯的存储过程
	 * 
	 * @param dataAuth  组织机构(M_DATA_AUTH)
	 * @param docNo     单据号(M_DOC_NO)
	 * @param whCode    仓库(M_WH_CODE)
	 * @param storageSn 库位(M_STORAGE_SN)
	 * @param sn        物料条码(M_SN)
	 * @param mark      操作码(M_MARK) 用户(M_EMP)
	 * @return
	 */
	public String light(String dataAuth, String docNo, String whCode, String storageSn, String sn, String mark,
			String itemCodeId, String loginName, String mLang) {
		InventoryDao bussInventory = new InventoryDao();
		return bussInventory.light(dataAuth, docNo, whCode, storageSn, storageSn, mark, null, null, null, itemCodeId,
				loginName, mLang);
	}

	public Object checkLightDoc(String dataAuth, String docNoId, String type, String loginName, String locale) {
		// TODO Auto-generated method stub
		WmsInventoryDoc inventoryDoc = ServiceFacade.getDaoSupport().find(docNoId, WmsInventoryDoc.class);
		if (StrKit.equals(inventoryDoc.getInvDocStatus(), "5") || StrKit.equals(inventoryDoc.getInvDocStatus(), "6")) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("单据已关结", "default_module"));
		}
		if (StrKit.equals(inventoryDoc.getInvDocStatus(), "4")) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("单据已审核", "default_module"));
		}
		if (StrKit.equals(inventoryDoc.getInvDocStatus(), "7")) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("单据已发起审核", "default_module"));
		}
		JdbcTransactionDefinition definition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
//		// 配置事务传播行为： 总是开启新事务
		definition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction(definition);
			String res = this.light(dataAuth, inventoryDoc.getDocNo(), null, type, loginName, locale);
			if (!res.equals("OK")) {
				transactionManager.rollback(status);
				return Result.fail(ResponseCode.BAD_REQUEST, res);
			}
			this.ExecuteLightUp(inventoryDoc.getDocNo(), dataAuth);
			transactionManager.commit(status);
		} catch (Throwable e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}

		return Result.success(getLightResMsg(type));
	}

}
