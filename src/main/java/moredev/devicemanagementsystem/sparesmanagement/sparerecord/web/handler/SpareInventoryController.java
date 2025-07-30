package moredev.devicemanagementsystem.sparesmanagement.sparerecord.web.handler;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.devicemanagementsystem.sparesmanagement.model.entity.SpareInfo;
import moredev.devicemanagementsystem.sparesmanagement.model.entity.SpareTotal;
import moredev.devicemanagementsystem.sparesmanagement.sparebuy.model.entity.SpareRecord;
import moredev.devicemanagementsystem.sparesmanagement.sparerecord.model.entity.SpareDetail;
import moredev.devicemanagementsystem.sparesmanagement.sparerecord.model.entity.SpareInventory;
import moredev.devicemanagementsystem.sparesmanagement.sparerecord.model.entity.SpareOrder;
import moredev.devicemanagementsystem.sparesmanagement.sparerecord.model.entity.SpareRecordDetail;
import moredev.devicemanagementsystem.sparesmanagement.sparerecord.service.SpareInventoryService;

@RestController
@RequestMapping("/webmvc/api/spareinventory")
public class SpareInventoryController {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(SpareInventoryController.class);
	
	@Resource
	private SpareInventoryService spareInventoryService;
	
	/**
	 * 
		 * 
		 * @ClassName: planToCheck
		 * @Description:提审
		 * @author wangtianhao
		 * @date 2022年12月27日 上午11:36:23
	 */
	@PutMapping("/planToCheck/{id}")
	public Response planToCheck(@PathVariable("id") String id) {
		return spareInventoryService.planToCheck(id);
	}
	
	/**
	 * 
		 * 
		 * @ClassName: close
		 * @Description:关结
		 * @author wangtianhao
		 * @date 2022年12月27日 上午11:37:04
	 */
	@PutMapping("/close/{id}")
	public Response close(@PathVariable("id") String id) {
		return spareInventoryService.close(id);
	}
	
	/**
	 * 
		 * 
		 * @ClassName: withdrawal
		 * @Description:退审
		 * @author wangtianhao
		 * @date 2022年12月27日 上午11:37:21
	 */
	@PutMapping("/withdrawal/{id}")
	public Response withdrawal(@PathVariable("id") String id) {
		return spareInventoryService.withdrawal(id);
	}
	
	/**
	 * 
		 * 
		 * @ClassName: process
		 * @Description:审核
		 * @author wangtianhao
		 * @date 2022年12月27日 上午11:37:42
	 */
	@PutMapping("/process/{id}")
	public Response process(@PathVariable("id") String id) {
		return spareInventoryService.process(id);
	}
	
	/**
	 * 
		 * 
		 * @ClassName: findInventory
		 * @Description:查询备件盘点主表信息
		 * @author wangtianhao
		 * @date 2022年12月28日 下午2:22:18
	 */
	@PostMapping("/findInventory")
	public Object findInventory(@RequestBody Map<String, Object> map) {
		
		String id = "";
		if (map.containsKey("id")) {
			id = StrKit.isBlankIfStr(map.get("id")) ? "":StrKit.toString(map.get("id"));
		}
		
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		SpareInventory spareInventory = daoSupport.find(id, SpareInventory.class);
		
		if (spareInventory != null) {
			return spareInventory;
		} else {			
			return Response.fail("该数据不存在，请刷新页面");
		}
		
	}
	
	/**
	 * 
		 * 
		 * @ClassName: findSpareDetailBySn
		 * @Description:通过备件编号获取备件信息
		 * @author wangtianhao
		 * @date 2022年12月28日 下午3:54:50
	 */
	@PostMapping("/findSpareDetailBySn")
	public Object findSpareDetailBySn(@RequestBody Map<String, Object> map) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		
		String id = "";
		String spareSn = "";
		if (map.containsKey("id") && map.containsKey("spareSn")) {
			id = StrKit.isBlankIfStr(map.get("id")) ? "":StrKit.toString(map.get("id"));
			spareSn = StrKit.isBlankIfStr(map.get("spareSn")) ? "":StrKit.toString(map.get("spareSn"));
		}
		
		SpareDetail spareDetail = daoSupport.queryForBean("SELECT SPARE_CODE,SPARE_NAME,STOCK_SN,STOCK_SUM FROM T_SPARE_DETAIL WHERE SPARE_SN=? AND INVENTORY_ID=?",
				new Object[] {spareSn,id}, SpareDetail.class);
		
		return spareDetail;
		
	}
	
	/**
	 * 
		 * 
		 * @ClassName: findSpareDetailByCode
		 * @Description:根据备件编码获取备件信息
		 * @author wangtianhao
		 * @date 2022年12月28日 下午4:42:23
	 */
	@PostMapping("/findSpareDetailByCode")
	public Object findSpareDetailByCode(@RequestBody Map<String, Object> map) {

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String dbType = daoSupport.getDbType().getName().toLowerCase();
		String id = "";
		String spareCode = "";
		if (map.containsKey("id") && map.containsKey("spareCode")) {
			id = StrKit.isBlankIfStr(map.get("id")) ? "":StrKit.toString(map.get("id"));
			spareCode = StrKit.isBlankIfStr(map.get("spareCode")) ? "":StrKit.toString(map.get("spareCode"));
		}
		String sql = "";
		if ("pg".equals(dbType)) {
			sql = "SELECT SPARE_NAME FROM T_SPARE_DETAIL WHERE (SPARE_SN IS NULL OR SPARE_SN = '') AND SPARE_CODE=? AND INVENTORY_ID=? limit 1";
		} else {
			sql = "SELECT SPARE_NAME FROM T_SPARE_DETAIL WHERE (SPARE_SN IS NULL OR SPARE_SN = '') AND SPARE_CODE=? AND INVENTORY_ID=? AND rownum=1";
		}

		SpareDetail spareDetail = daoSupport.queryForBean(sql, new Object[] {spareCode,id}, SpareDetail.class);

		return spareDetail;
	}
	
	/**
	 * 
		 * 
		 * @ClassName: findSpareDetailBySotckSn
		 * @Description:根据库位查询备件信息
		 * @author wangtianhao
		 * @date 2022年12月28日 下午5:18:14
	 */
	@PostMapping("/findSpareDetailBySotckSn")
	public Object findSpareDetailBySotckSn(@RequestBody Map<String, Object> map) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		
		String id = "";
		String spareCode = "";
		String stockSn = "";
		if (map.containsKey("id") && map.containsKey("spareCode") && map.containsKey("stockSn")) {
			id = StrKit.isBlankIfStr(map.get("id")) ? "":StrKit.toString(map.get("id"));
			spareCode = StrKit.isBlankIfStr(map.get("spareCode")) ? "":StrKit.toString(map.get("spareCode"));
			stockSn = StrKit.isBlankIfStr(map.get("stockSn")) ? "":StrKit.toString(map.get("stockSn"));
		}
		
		SpareDetail spareDetail = daoSupport.queryForBean("SELECT STOCK_SUM FROM T_SPARE_DETAIL WHERE (SPARE_SN IS NULL OR SPARE_SN = '') AND SPARE_CODE=? AND INVENTORY_ID=? AND STOCK_SN=?",
				new Object[] {spareCode,id,stockSn}, SpareDetail.class);
		
		return spareDetail;
	}
	
	/**
	 * 
		 * 
		 * @ClassName: inventory
		 * @Description:盘点
		 * @author wangtianhao
		 * @date 2022年12月29日 上午11:13:03
	 */
	@PostMapping("/inventory")
	public Response inventory(@RequestBody Map<String, Object> map) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		
		String id = "";
		String userId = "";
		String spareSn = "";
		String spareCode = "";
		String spareName = "";
		String stockSn = "";
		String stockSum = "";
		String inventoryNum = "";
		StringBuilder querySpareDetail = new StringBuilder("SELECT ID,STATUS FROM T_SPARE_DETAIL "
				+ "WHERE INVENTORY_ID=? AND SPARE_CODE=? AND SPARE_NAME=? AND STOCK_SN=? AND STOCK_SUM=?");
		
		//获取前端传过来的数据
		if (map.containsKey("id") && map.containsKey("userId") && map.containsKey("spareSn") && map.containsKey("spareCode")
				&& map.containsKey("spareName") && map.containsKey("stockSn") && map.containsKey("stockSum") && map.containsKey("inventoryNum")) {
			id = StrKit.isBlankIfStr(map.get("id")) ? "":StrKit.toString(map.get("id"));
			userId = StrKit.isBlankIfStr(map.get("userId")) ? "":StrKit.toString(map.get("userId"));
			spareSn = StrKit.isBlankIfStr(map.get("spareSn")) ? "":StrKit.toString(map.get("spareSn"));
			spareCode = StrKit.isBlankIfStr(map.get("spareCode")) ? "":StrKit.toString(map.get("spareCode"));
			spareName = StrKit.isBlankIfStr(map.get("spareName")) ? "":StrKit.toString(map.get("spareName"));
			stockSn = StrKit.isBlankIfStr(map.get("stockSn")) ? "":StrKit.toString(map.get("stockSn"));
			stockSum = StrKit.isBlankIfStr(map.get("stockSum")) ? "":StrKit.toString(map.get("stockSum"));
			inventoryNum = StrKit.isBlankIfStr(map.get("inventoryNum")) ? "":StrKit.toString(map.get("inventoryNum"));
		}
		Date date = new Date();

//		String sql = "SELECT INVENTORY_NUM,WSI_STATUS FROM T_WMS_SPARE_INVENTORY WHERE ID=?";
		SpareInventory spareInventory = daoSupport.find(id, SpareInventory.class);
		String count = "";
		String wsi_status = "";
		if(spareInventory != null) {
			count = spareInventory.getInventoryNum() == null ? "0" : spareInventory.getInventoryNum();
			wsi_status	= spareInventory.getStatus();
		}

		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();

		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		
		try {
			transactionStatus = transactionManager.getTransaction();
			
			SpareDetail spareDetail = null;
			//判断是否为批量
			if (!spareSn.isEmpty()) {
				String status ="";
				if(spareDetail != null) {
					status 		= spareDetail.getStatus();
					spareCode 	= spareDetail.getSpareCode();
				}
				int counts = Integer.parseInt(count);
				int invenCount = Integer.valueOf(inventoryNum);
				int stockCounts = Integer.parseInt(stockSum);

				if ("2".equals(status)) {
					counts = counts + 1;
				}

				spareInventory.setInventoryNum(String.valueOf(counts));
				spareInventory.setLastTime(date);
				spareInventory.setStatus("3");
				daoSupport.update(spareInventory);

				// 个体
				querySpareDetail.append(" AND SPARE_SN=?");
				spareDetail = daoSupport.queryForBean(querySpareDetail.toString(), new Object[] {id,spareCode,spareName,stockSn,stockSum,spareSn}, SpareDetail.class);
				spareDetail.setStatus("1");
				spareDetail.setProfitLoss(String.valueOf(invenCount - stockCounts));
				spareDetail.setInventoryNum(String.valueOf(invenCount));
				spareDetail.setInventoryTime(date);
				spareDetail.setInventoryPeople(userId);
				daoSupport.update(spareDetail);
			} else {
				// 批量
				querySpareDetail.append(" AND (SPARE_SN IS NULL OR SPARE_SN = '') ");
				spareDetail = daoSupport.queryForBean(querySpareDetail.toString(), new Object[] {id,spareCode,spareName,stockSn,stockSum}, SpareDetail.class);

				String status = spareDetail.getStatus();

				int counts = Integer.parseInt(count);
				int invenCount = Integer.valueOf(inventoryNum);
				int stockCounts = Integer.parseInt(stockSum);
				if ("2".equals(status)) {
					counts = counts + 1;
				}

				spareInventory.setInventoryNum(String.valueOf(counts));
				spareInventory.setLastTime(date);
				if (!"7".equals(wsi_status)) {
					spareInventory.setStatus("3");
				}
				daoSupport.update(spareInventory);

				spareDetail.setStatus("1");
				spareDetail.setProfitLoss(String.valueOf(invenCount - stockCounts));
				spareDetail.setInventoryNum(String.valueOf(invenCount));
				spareDetail.setInventoryTime(date);
				spareDetail.setInventoryPeople(userId);
				daoSupport.update(spareDetail);

			}

			String sql3 = " SELECT  PROFIT_LOSS,  INVENTORY_NUM  FROM T_SPARE_DETAIL T "
					+ " WHERE T.DATA_AUTH =?  AND T.INVENTORY_ID =?  AND T.SPARE_CODE=? "
					+ " AND T.STATUS='1'";
			List<Map<String, Object>> itemList3 = MapKeyToUpperCase.upperCaseMapList(daoSupport.queryForMapList(sql3,
					new Object[] { dataAuth, spareInventory.getId(), spareCode }));
			int inventSum = 0;
			int profitLoss = 0;
			if (itemList3 != null) {
				for (int i = 0; i < itemList3.size(); i++) {
					inventSum += Integer.valueOf((String) itemList3.get(i).get("INVENTORY_NUM"));
					profitLoss += Integer.valueOf((String) itemList3.get(i).get("PROFIT_LOSS"));
				}
			}
			String sapreOrderSql = "SELECT * FROM T_SPARE_ORDER WHERE INVENTORY_ID=? AND SPARE_CODE=?";
			SpareOrder spareOrder = daoSupport.queryForBean(sapreOrderSql, new Object[]{spareInventory.getId(), spareCode}, SpareOrder.class);
			//修改状态为3 已盘点 
			spareOrder.setStatus("3");
			spareOrder.setProfitLoss(String.valueOf(profitLoss));
			spareOrder.setInventoryNum(String.valueOf(inventSum));
			daoSupport.update(spareOrder);

			//事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			//事务回滚
			transactionManager.rollback(transactionStatus);
			LOGGER.info("备件盘点，盘点方法，异常编码:{}异常信息:{}",ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getPlatText(e.getMessage()));
			return Result.fail("盘点失败，请稍后重试");
		}
		
		return Result.success("盘点成功");
	}
	
	/**
	 * 
		 * 
		 * @ClassName: findProcessDetail
		 * @Description:获取审核页面所需要的数据
		 * @author wangtianhao
		 * @date 2022年12月29日 下午2:46:35
	 */
	@PostMapping("/findProcessDetail/{id}")
	public Object findProcessDetail(@PathVariable("id") String id) {
		
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, Object> map = new HashMap<String, Object>();
		
		SpareInventory spareInventory = daoSupport.find(id, SpareInventory.class);
		List<SpareDetail> spareDetails = daoSupport.queryForBeanList("SELECT SPARE_SN,SPARE_CODE,SPARE_NAME,STATUS," +
						"SPARE_CLASS,STOCK_SUM,INVENTORY_NUM,INVENTORY_TIME,PROFIT_LOSS,SUPPLIER,WH_CODE,STOCK_AREA,STOCK_SN,t2.SUPPLIER_NAME "
				+ " FROM T_SPARE_DETAIL  t " +
						" LEFT JOIN T_CO_SUPPLIER t2 on t.SUPPLIER = t2.id WHERE INVENTORY_ID=?",
				new Object[] {id}, SpareDetail.class);
		
		map.put("spareInventory", spareInventory);
		map.put("spareDetails", spareDetails);
		
		return Result.success(map);
		
	}
	
	/**
	 * 
		 * 
		 * @ClassName: process
		 * @Description:审核
		 * @author wangtianhao
		 * @date 2022年12月29日 下午5:30:23
	 */
	@PostMapping("/process")
	public Object process(@RequestBody Map<String, Object> map) {
		
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Date date = new Date();
		
		String id = "";
		String userId = "";
		String dataAuth = "";
		int spareNum = 0;
		int singleNum = 0;
		int lotNum = 0;
		
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = transactionManager.getTransaction();
		
		try {
			if (map.containsKey("id") && map.containsKey("userId") && map.containsKey("dataAuth")) {
				id = StrKit.isBlankIfStr(map.get("id")) ? "":StrKit.toString(map.get("id"));
				userId = StrKit.isBlankIfStr(map.get("userId")) ? "":StrKit.toString(map.get("userId"));
				dataAuth = StrKit.isBlankIfStr(map.get("dataAuth")) ? "":StrKit.toString(map.get("dataAuth"));
			}
			
			//修改盘点表数据
			SpareInventory spareInventory = daoSupport.find(id, SpareInventory.class);
			spareInventory.setStatus("5");
			spareInventory.setThisTime(spareInventory.getPlanTime());
//			spareInventory.setCountedNum();

			Calendar calendar = new GregorianCalendar();
			calendar.setTime(spareInventory.getPlanTime());

			if (spareInventory.getInventoryType().equals("1")) {
				calendar.add(Calendar.DATE, Integer.parseInt(spareInventory.getInventoryCycle()));
				spareInventory.setPlanTime(calendar.getTime());
			} else if (spareInventory.getInventoryType().equals("2")) {
				calendar.add(Calendar.WEEK_OF_YEAR, Integer.parseInt(spareInventory.getInventoryCycle()));
				spareInventory.setPlanTime(calendar.getTime());
			} else if (spareInventory.getInventoryType().equals("3")) {
				calendar.add(Calendar.MONTH, Integer.parseInt(spareInventory.getInventoryCycle()));
				spareInventory.setPlanTime(calendar.getTime());
			}

//			daoSupport.update(spareInventory,true);
			
			//添加盘点记录
			SpareRecord spareRecord = new SpareRecord();
			spareRecord.setCreateUser(userId);
			spareRecord.setDeptId(spareInventory.getDeptId());
			spareRecord.setDataAuth(dataAuth);
			spareRecord.setCreateTime(date);
			spareRecord.setInventoryId(id);
			spareRecord.setInventoryNum(spareInventory.getInventoryNum());
			spareRecord.setInventoryTime(spareInventory.getLastTime());
			spareRecord.setPlanName(spareInventory.getPlanName());
			spareRecord.setStockNum(spareInventory.getStockNum());
			spareRecord.setCheckMan(userId);
			spareRecord.setCheckTime(date);
			
			//获取盘点记录主键
			SpareRecord record = daoSupport.insert(spareRecord);
			
			List<SpareDetail> spareDetails = daoSupport.queryForBeanList("SELECT INVENTORY_NUM,INVENTORY_PEOPLE,INVENTORY_TIME,PROFIT_LOSS,"
					+ "SPARE_CLASS,SPARE_CODE,SPARE_NAME,SPARE_SN,STATUS,STOCK_AREA,STOCK_SN,STOCK_SUM,WH_CODE,SUPPLIER "
					+ "FROM T_SPARE_DETAIL WHERE INVENTORY_ID=?", new Object[] {id}, SpareDetail.class);

			int total = 0;
			//根据备件明细添加盘点记录明细
			for (int i = 0; i < spareDetails.size(); i++) {
				
				SpareDetail spareDetail = spareDetails.get(i);
				SpareRecordDetail spareRecordDetail = new SpareRecordDetail();
				spareRecordDetail.setDataAuth(dataAuth);
				spareRecordDetail.setCheckTime(date);
				spareRecordDetail.setCheckPeople(userId);
				spareRecordDetail.setCreateTime(date);
				spareRecordDetail.setDeptId(spareInventory.getDeptId());
				spareRecordDetail.setCreateUser(userId);
				if (spareDetail.getInventoryNum() == null) {
					spareRecordDetail.setInventoryNum(spareDetail.getStockSum());
					spareRecordDetail.setProfitLoss("0");
				} else {				
					spareRecordDetail.setInventoryNum(spareDetail.getInventoryNum());
					spareRecordDetail.setProfitLoss(spareDetail.getProfitLoss());
				}
				spareRecordDetail.setInventoryPeople(spareDetail.getInventoryPeople());
				spareRecordDetail.setInventoryTime(spareDetail.getInventoryTime());
				spareRecordDetail.setSpareClass(spareDetail.getSpareClass());
				spareRecordDetail.setSpareCode(spareDetail.getSpareCode());
				spareRecordDetail.setSpareName(spareDetail.getSpareName());
				spareRecordDetail.setSpareSn(spareDetail.getSpareSn());
				spareRecordDetail.setStatus(spareDetail.getStatus());
				spareRecordDetail.setStockArea(spareDetail.getStockArea());
				spareRecordDetail.setStockSn(spareDetail.getStockSn());
				spareRecordDetail.setStockNum(spareDetail.getStockSn());
				spareRecordDetail.setWhCode(spareDetail.getWhCode());
				spareRecordDetail.setSupplier(spareDetail.getSupplier());
				spareRecordDetail.setRecordId(record.getId());
				
				daoSupport.insert(spareRecordDetail);
				
				//获取物料编码
				CoItem coItem = daoSupport.queryForBean("SELECT ID FROM T_CO_ITEM WHERE ITEM_CODE=? AND ITEM_NAME=? AND ITEM_SPEC=? AND DATA_AUTH = ?",
						new Object[] {spareDetail.getSpareCode(),spareDetail.getSpareName(),spareDetail.getSpareClass(), dataAuth}, CoItem.class);
				
				//判断是否盘点完成
				if (spareDetail.getStatus() != null && "1".equals(spareDetail.getStatus())) {
					
					//判断是否为批量或个体，修改备品库存信息表数据
					if (spareDetail.getSpareSn() != null) {//个体
						
						SpareInfo spareInfo = daoSupport.queryForBean("SELECT ID FROM T_SPARE_INFO WHERE DATA_AUTH=? AND ITEM_SN=?", 
								new Object[] {dataAuth,spareDetail.getSpareSn()}, SpareInfo.class);
						
						if (spareInfo != null) {						
							spareInfo.setItemNum(new BigDecimal(spareDetail.getInventoryNum()));
							daoSupport.update(spareInfo, true);
						}
						
					} else {//批量
						
						SpareInfo spareInfo = daoSupport.queryForBean("SELECT ID FROM T_SPARE_INFO WHERE DATA_AUTH=? AND (ITEM_SN IS NULL OR ITEM_SN = '') AND ITEM_CODE_ID=? AND STOCK_SN=? ",
								new Object[] { dataAuth,coItem.getId(),spareDetail.getStockSn()}, SpareInfo.class);
						
						if (spareInfo != null) {						
							spareInfo.setItemNum(new BigDecimal(spareDetail.getInventoryNum()));
							daoSupport.update(spareInfo, true);
						}
						
					}
					
					SpareTotal spareTotal = daoSupport.queryForBean("SELECT ID FROM T_SPARE_TOTAL WHERE DATA_AUTH=? AND ITEM_CODE_ID=?", new Object[] {dataAuth,coItem.getId()}, SpareTotal.class);
					
					if (spareTotal != null) {
						
						//修改备品库存汇总表数据
						List<SpareInfo> spareInfos = daoSupport.queryForBeanList("SELECT ITEM_SN,ITEM_NUM FROM T_SPARE_INFO WHERE DATA_AUTH=? AND ITEM_CODE_ID=? AND ITEM_NUM<>0", 
								new Object[] {dataAuth,coItem.getId()}, SpareInfo.class);
						
						for (int j = 0; j < spareInfos.size(); j++) {
							spareNum += Integer.parseInt(spareInfos.get(j).getItemNum().toString());
							
							if (spareInfos.get(j).getItemSn() != null) {
								singleNum += Integer.parseInt(spareInfos.get(j).getItemNum().toString());
							} else {
								lotNum += Integer.parseInt(spareInfos.get(j).getItemNum().toString());
							}
							
						}
						
						spareTotal.setStockNum(new BigDecimal(spareNum));
						spareTotal.setLotNum(new BigDecimal(lotNum));
						spareTotal.setSingleNum(new BigDecimal(singleNum));
						
						spareNum = 0;
						lotNum = 0;
						singleNum = 0;
						
						daoSupport.update(spareTotal, true);
						
					}
					
				}
				
			}

			List<SpareOrder> orderDetails = daoSupport.queryForBeanList("SELECT * FROM T_SPARE_ORDER WHERE INVENTORY_ID=?", new Object[] {id}, SpareOrder.class);
			for (int i = 0; i < orderDetails.size(); i++) {
				if ("2".equals(orderDetails.get(i).getStatus())) {
					total++;
				}
			}
			spareInventory.setCountedNum(total + "");
			daoSupport.update(spareInventory,true);
			//事务提交
			transactionManager.commit(transactionStatus);
			
		} catch (Exception e) {
			//事务回滚
			transactionManager.rollback(transactionStatus);
			spareNum = 0;
			lotNum = 0;
			singleNum = 0;
			LOGGER.info("备件盘点，审核，异常编码:{}异常信息:{}",ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getPlatText(e.getMessage()));
			return Result.fail("盘点失败，请稍后重试");
		}
		
		return Result.success("审核成功");
		
	}
	
}
