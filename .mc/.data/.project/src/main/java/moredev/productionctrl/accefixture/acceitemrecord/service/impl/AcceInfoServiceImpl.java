package moredev.productionctrl.accefixture.acceitemrecord.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;

import moredev.common.cls.command.HumpTurnUtil;
import moredev.common.cls.command.MultilingualUtil;
import moredev.productionctrl.accefixture.acceitemrecord.dao.AcceInfoDao;
import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceScrapLog;
import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceSnLog;
import moredev.productionctrl.accefixture.acceitemrecord.model.entity.AcceStockInfo;
import moredev.productionctrl.accefixture.acceitemrecord.service.AcceInfoService;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;

@Service
public class AcceInfoServiceImpl extends BaseServiceImpl<Object> implements AcceInfoService {

	@Autowired
	AcceInfoDao acceInfoDao;

	@Override
	public Map<String, Object> getIsControl(String dataAuth) {
		// TODO Auto-generated method stub
		Map<String, Object> map = acceInfoDao.getIsControl(dataAuth);
		return map;
	}

	@Override
	public Map<String, Object> getStorageCode(String storageId, String dataAuth) {
		// TODO Auto-generated method stub
		Map<String, Object> map = acceInfoDao.getStorageCode(storageId, dataAuth);
		return map;
	}

	@Override
	public Map<String, Object> getStockInfo(String itemCodeId, String productLot, String storageId, String dataAuth) {
		// TODO Auto-generated method stub
		Map<String, Object> map = acceInfoDao.getStockInfo(itemCodeId, productLot, storageId, dataAuth);
		return map;
	}

	@Override
	public Map<String, Object> getStockInfo(String itemCodeId, String storageId, String dataAuth) {
		// TODO Auto-generated method stub
		Map<String, Object> map = acceInfoDao.getStockInfo(itemCodeId, storageId, dataAuth);
		return map;
	}

	@Override
	public Map<String, Object> getAcceItemByCode(String itemCodeId, String dataAuth) {
		// TODO Auto-generated method stub
		Map<String, Object> map = acceInfoDao.getAcceItemByCode(itemCodeId, dataAuth);
		return map;
	}

	@Override
	public Map<String, Object> getDefaultCheckRule(String dataAuth) {
		// TODO Auto-generated method stub
		Map<String, Object> map = acceInfoDao.getDefaultCheckRule(dataAuth);
		return map;
	}

	@Override
	public String checkSnByProcedure(String dataAuth, String itemSn, String checkSnRule) {
		// TODO Auto-generated method stub
		String map = acceInfoDao.checkSnByProcedure(dataAuth, itemSn, checkSnRule);
		return map;
	}

	@Override
	public Map<String, Object> getAcceStockInfoByItemSn(String tempItemSn, String dataAuth) {
		// TODO Auto-generated method stub
		Map<String, Object> map = acceInfoDao.getAcceStockInfoByItemSn(tempItemSn, dataAuth);
		return map;
	}

	@Override
	public void saveAcceSnLog(AcceSnLog acceSnLog) {
		// TODO Auto-generated method stub
		acceInfoDao.saveAcceSnLog(acceSnLog);
	}

	@Override
	public AcceStockInfo getAcceStockInfoById(String id) {
		// TODO Auto-generated method stub
		AcceStockInfo acceStockInfo = acceInfoDao.getAcceStockInfoById(id);
		return acceStockInfo;
	}

	@Override
	public void editPurchaseOrderDetail(String poDetailId) {
		// TODO Auto-generated method stub
		acceInfoDao.editPurchaseOrderDetail(poDetailId);

	}

	@Override
	public Response delAcceStockInfoById(String id, String type) {
		// TODO Auto-generated method stub
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			String[] ids = id.split(",");
			for (int i = 0; i < ids.length; i++) {
				AcceStockInfo acceStockInfo = acceInfoDao.getAcceStockInfoById(ids[i]);
				String poDetailId = acceStockInfo.getPoDetailId();
				if ("1".equals(type) && StrKit.isNotBlank(poDetailId) && !"".equals(poDetailId)) {
					acceInfoDao.editPurchaseOrderDetail(poDetailId);
				}
				acceInfoDao.delAcceStockInfoById(ids[i]);
			}
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("删除失败", "default_module"));
		}
		return Result.success(MultilingualUtil.handleLanguage("删除成功"));
	}

	@Override
	public Response getScrapAccesList(String id) {
		// TODO Auto-generated method stub
		try {
			List<Map<String, Object>> list = acceInfoDao.getScrapAccesList(id);
			return Result.success(HumpTurnUtil.toListCamelCase(list));
		} catch (Exception e) {
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("初始化失败"));
		}

	}

	@Override
	public Response ScrapAccesAdd(Map<String, Object> map) {
		// TODO Auto-generated method stub
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			transactionStatus = transactionManager.getTransaction();
			String scrapType = StrKit.toString(map.get("scrapType")); // 报废类型
			String scrapReason = StrKit.toString(map.get("scrapReason"));// 报废原因
			List<Map<String, Object>> list = (List<Map<String, Object>>) (map.get("children"));// 辅料库存信息
			for (int i = 0; i < list.size(); i++) {
				Map<String, Object> accesInfoMap = list.get(i);
				String id = StrKit.toString(accesInfoMap.get("id"));
				String itemCodeId = StrKit.toString(accesInfoMap.get("itemCodeId"));
				String itemSn = StrKit.toString(accesInfoMap.get("itemSn"));
				AcceScrapLog acceScrapLog = new AcceScrapLog();
				acceScrapLog.setId(IdKit.getSortedID());
				acceScrapLog.setItemCodeId(itemCodeId);
				acceScrapLog.setItemSn(itemSn);
				acceScrapLog.setScrapReason(scrapReason);
				acceScrapLog.setScrapType(scrapType);
				acceScrapLog.setDeptId(userPrincipal.getDeptId());
				acceScrapLog.setDataAuth(userPrincipal.getDataAuth());
				acceScrapLog.setCreateTime(DateKit.currentTime());
				acceScrapLog.setCreateUser(userPrincipal.getUserId());
				acceInfoDao.ScrapAccesAdd(acceScrapLog);
				AcceStockInfo acceStockInfo = new AcceStockInfo();
				acceStockInfo.setId(id);
				acceStockInfo.setStatus("7");
				acceInfoDao.AcceStockInfoEdit(acceStockInfo);
				AcceSnLog acceSnLog = new AcceSnLog();
				acceSnLog.setId(IdKit.getSortedID());
				acceSnLog.setCreateTime(DateKit.currentTime());
				acceSnLog.setCreateUser(userPrincipal.getUserId());
				acceSnLog.setDeptId(userPrincipal.getDeptId());
				acceSnLog.setDataAuth(userPrincipal.getDataAuth());
				acceSnLog.setItemSn(itemSn);
				acceSnLog.setItemCodeId(itemCodeId);
				acceSnLog.setOperateType("禁用");
				acceSnLog.setEmpName(userPrincipal.getUserDetails().getName());
				acceSnLog.setOperateWay("2");
				acceInfoDao.saveAcceSnLog(acceSnLog);

			}
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("报废失败"));
		}
		return Result.success(MultilingualUtil.handleLanguage("报废成功"));
	}

	@Override
	public List<Map<String, Object>> getPoNum(String poDetailId, String itemCodeId, String dataAuth) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list = acceInfoDao.getPoNum(poDetailId, itemCodeId, dataAuth);
		return list;
	}

	@Override
	public void editPodetail(int num, String poDetailId, String itemCodeId, String dataAuth) {
		// TODO Auto-generated method stub
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			transactionStatus = transactionManager.getTransaction();
			PurchaseOrderDetail purchaseOrderDetail = new PurchaseOrderDetail();
			purchaseOrderDetail.setId(poDetailId);
			purchaseOrderDetail.setEditUser(userPrincipal.getUserId());
			purchaseOrderDetail.setEditTime(DateKit.currentTime());
			purchaseOrderDetail.setReceiveNum(new BigDecimal(num));
			ServiceFacade.getDaoSupport().update(purchaseOrderDetail);
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
		}

	}

	@Override
	public void editPodetailNew(int num, String poDetailId, String itemCodeId, String dataAuth, String userId) {
		// TODO Auto-generated method stub
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		// UserPrincipal userPrincipal =
		// HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			transactionStatus = transactionManager.getTransaction();
			String sql = "select * from T_WMS_PO_DETAIL T where T.ID = ?";
			PurchaseOrderDetail purchaseOrderDetail = ServiceFacade.getDaoSupport().queryForBean(sql, new Object[] { poDetailId },  PurchaseOrderDetail.class);
			BigDecimal oldNum = purchaseOrderDetail.getReceiveNum();
			BigDecimal newNum = new BigDecimal(num);
			purchaseOrderDetail.setId(poDetailId);
			purchaseOrderDetail.setEditUser(userId);
			purchaseOrderDetail.setReceiveNum(oldNum.add(newNum));
			ServiceFacade.getDaoSupport().update(purchaseOrderDetail);
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
		}

	}

	@Override
	public Map<String, Object> getControlRules(Map<String, Object> map) {
		// TODO Auto-generated method stub
		Map<String, Object> list = acceInfoDao.getControlRules(map);
		return list;
	}

}
