package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.impl;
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
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.FixtureInfoDao;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureScrapLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureStockInfo;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.FixtureInfoService;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrder;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;

@Service
public class FixtureInfoServiceImpl extends BaseServiceImpl<Object> implements FixtureInfoService {

	
	@Autowired
	FixtureInfoDao fixtureInfoDao;
	@Override
	public Map<String, Object> getStorageCode(String storageId, String dataAuth) {
		// TODO Auto-generated method stub
		Map<String, Object> map=fixtureInfoDao.getStorageCode(storageId,dataAuth);
		return map;
	}
	@Override
	public Map<String, Object> getIsInQc(String itemCodeId) {
		// TODO Auto-generated method stub
		Map<String, Object> map=fixtureInfoDao.getIsInQc(itemCodeId);
		return map;
	}
	@Override
	public Map<String, Object> getInOnlineQc(String itemCodeId) {
		// TODO Auto-generated method stub
		Map<String, Object> map=fixtureInfoDao.getInOnlineQc(itemCodeId);
		return map;
	}
	@Override
	public Map<String, Object> getStockInfo(String itemCodeId, String storageId, String dataAuth) {
		// TODO Auto-generated method stub
		Map<String, Object> map=fixtureInfoDao.getStockInfo(itemCodeId,storageId,dataAuth);
		return map;
	}
	@Override
	public Map<String, Object> getFixtureItemByCode(String itemCodeId, String dataAuth) {
		// TODO Auto-generated method stub
		Map<String, Object> map=fixtureInfoDao.getFixtureItemByCode(itemCodeId,dataAuth);
		return map;
	}
	@Override
	public Map<String, Object> getDefaultCheckRule(String dataAuth) {
		// TODO Auto-generated method stub
		Map<String, Object> map=fixtureInfoDao.getDefaultCheckRule(dataAuth);
		return map;
	}
	@Override
	public String checkSnByProcedure(String dataAuth, String itemSn, String checkSnRule) {
		// TODO Auto-generated method stub
		String map=fixtureInfoDao.checkSnByProcedure(dataAuth,itemSn,checkSnRule);
		return map;
	}
	@Override
	public Map<String, Object> getFixtureStockInfoByItemSn(String tempItemSn, String dataAuth) {
		// TODO Auto-generated method stub
		Map<String, Object> map=fixtureInfoDao.getFixtureStockInfoByItemSn(tempItemSn,dataAuth);
		return map;
	}
	@Override
	public void saveFixtureSnLog(FixtureSnLog fixtureSnLog) {
		// TODO Auto-generated method stub
		fixtureInfoDao.saveFixtureSnLog(fixtureSnLog);
	}
	@Override
	public FixtureStockInfo getFixtureStockInfoById(String id) {
		// TODO Auto-generated method stub
		FixtureStockInfo fixtureStockInfo=fixtureInfoDao.getFixtureStockInfoById(id);
		return fixtureStockInfo;
	}
	@Override
	public void editPurchaseOrderDetail(String poDetailId) {
		// TODO Auto-generated method stub
		fixtureInfoDao.editPurchaseOrderDetail(poDetailId);
		
	}
	@Override
	public Response delFixtureStockInfoById(String id, String type) {
		// TODO Auto-generated method stub
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			String[] ids = id.split(",");
			for (int i = 0; i < ids.length; i++) {
				FixtureStockInfo fixtureStockInfo = fixtureInfoDao.getFixtureStockInfoById(ids[i]);
				String poDetailId = fixtureStockInfo.getPoDetailId();
				if ("1".equals(type) &&StrKit.isNotBlank(poDetailId) && !"".equals(poDetailId)) {
					fixtureInfoDao.editPurchaseOrderDetail(poDetailId);
				}
				fixtureInfoDao.delFixtureStockInfoById(ids[i]);
			}			
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("删除失败", "default_module"));
		}
		return  Result.success(MultilingualUtil.handleLanguage("删除成功"));
	}
	@Override
	public Response getScrapFixturesList(String id) {
		// TODO Auto-generated method stub
		try {
			List<Map<String,Object>> list=fixtureInfoDao.getScrapFixturesList(id);
			return Result.success(HumpTurnUtil.toListCamelCase(list));
		} catch (Exception e) {
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),MultilingualUtil.handleLanguage("初始化失败"));
		}
		
	}
	@Override
	public Response scrapFixturesAdd(Map<String, Object> map) {
		// TODO Auto-generated method stub
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			transactionStatus = transactionManager.getTransaction();
			String scrapType = StrKit.toString(map.get("scrapType")); //报废类型
			String scrapReason = StrKit.toString(map.get("scrapReason"));//报废原因
			List<Map<String, Object>> list=(List<Map<String, Object>>)(map.get("children"));//制具库存信息
			for (int i = 0; i < list.size(); i++) {
				Map<String, Object> fixturesInfoMap = list.get(i);
				String id =StrKit.toString(fixturesInfoMap.get("id"));
				String itemCodeId =StrKit.toString(fixturesInfoMap.get("itemCodeId"));
				String itemSn =StrKit.toString(fixturesInfoMap.get("itemSn"));
				//新增报废信息
				FixtureScrapLog fixtureScrapLog=new FixtureScrapLog();
				fixtureScrapLog.setId(IdKit.getSortedID());
				fixtureScrapLog.setItemCodeId(itemCodeId);
				fixtureScrapLog.setItemSn(itemSn);
				fixtureScrapLog.setScrapReason(scrapReason);
				fixtureScrapLog.setScrapType(scrapType);
				fixtureScrapLog.setDeptId(userPrincipal.getDeptId());
				fixtureScrapLog.setDataAuth(userPrincipal.getDataAuth());
				fixtureScrapLog.setCreateTime(DateKit.currentTime());
				fixtureScrapLog.setCreateUser(userPrincipal.getUserId());
				fixtureInfoDao.scrapFixturesAdd(fixtureScrapLog);				
				FixtureStockInfo fixtureStockInfo =new FixtureStockInfo();
				fixtureStockInfo.setId(id);
				fixtureStockInfo.setStatus("5");				
				fixtureInfoDao.FixtureStockInfoEdit(fixtureStockInfo);
				//新增操作日志
				FixtureStockInfo fixtureStockInfoById = fixtureInfoDao.getFixtureStockInfoById(id);								
				FixtureSnLog fixtureSnLog=new FixtureSnLog();
				fixtureSnLog.setId(IdKit.getSortedID());
				fixtureSnLog.setCreateTime(DateKit.currentTime());
				fixtureSnLog.setCreateUser(userPrincipal.getUserId());
				fixtureSnLog.setDeptId(userPrincipal.getDeptId());
				fixtureSnLog.setDataAuth(userPrincipal.getDataAuth());
				fixtureSnLog.setItemSn(itemSn);
				fixtureSnLog.setItemCodeId(itemCodeId);
				fixtureSnLog.setStatus(fixtureStockInfoById.getStatus());
				fixtureSnLog.setFlatness(fixtureStockInfoById.getFlatness());
				fixtureSnLog.setTinckness(fixtureStockInfoById.getTinckness());
				fixtureSnLog.setTensionLt(fixtureStockInfoById.getTensionLt());
				fixtureSnLog.setTensionRb(fixtureStockInfoById.getTensionLb());
				fixtureSnLog.setTensionC(fixtureStockInfoById.getTensionC());
				fixtureSnLog.setTensionRt(fixtureStockInfoById.getTensionRt());
				fixtureSnLog.setTensionRb(fixtureStockInfoById.getTensionRb());		
				fixtureSnLog.setOperateType("报废");
				fixtureSnLog.setEmpName(userPrincipal.getUserDetails().getName());
				fixtureSnLog.setOperateWay("2");
				fixtureInfoDao.saveFixtureSnLog(fixtureSnLog);
				
			}
			transactionManager.commit(transactionStatus);
		}catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),MultilingualUtil.handleLanguage("报废失败"));
		}
		return Result.success(MultilingualUtil.handleLanguage("报废成功"));
		
	} 
	
	@Override
	public List<Map<String, Object>> getPoNum(String poDetailId, String itemCodeId, String dataAuth) {
		// TODO Auto-generated method stub
		 List<Map<String, Object>> list=fixtureInfoDao.getPoNum(poDetailId,itemCodeId,dataAuth);
		return list;
	}
	@Override
	public void editPodetail(int num, String poDetailId, String itemCodeId, String dataAuth) {
		// TODO Auto-generated method stub
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		
		try {
			transactionStatus = transactionManager.getTransaction();
			PurchaseOrderDetail  purchaseOrderDetail=new PurchaseOrderDetail();
			purchaseOrderDetail.setId(poDetailId);
			purchaseOrderDetail.setEditUser(userPrincipal.getUserId());
			purchaseOrderDetail.setEditTime(DateKit.currentTime());
			purchaseOrderDetail.setReceiveNum(new BigDecimal(num));
			ServiceFacade.getDaoSupport().update(purchaseOrderDetail);			
			transactionManager.commit(transactionStatus);
		}catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
		}						
	}
	
	@Override
	public void editPoInfoStatus(String status, String poDetailId, String dataAuth) {
		// TODO Auto-generated method stub
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			transactionStatus = transactionManager.getTransaction();
			PurchaseOrder  purchaseOrder=new PurchaseOrder();
			purchaseOrder.setId(poDetailId);
			purchaseOrder.setEditUser(userPrincipal.getUserId());
			purchaseOrder.setEditTime(DateKit.currentTime());
			purchaseOrder.setStatus(status);
			ServiceFacade.getDaoSupport().update(purchaseOrder);			
			transactionManager.commit(transactionStatus);
		}catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
		}						
	}

	
	@Override
	public void editPodetailNew(int num, String poDetailId, String itemCodeId, String dataAuth, String userId) {
		// TODO Auto-generated method stub
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			PurchaseOrderDetail  purchaseOrderDetail=new PurchaseOrderDetail();
			purchaseOrderDetail.setId(poDetailId);
			purchaseOrderDetail.setEditUser(userId);
			purchaseOrderDetail.setEditTime(DateKit.currentTime());
			purchaseOrderDetail.setReceiveNum(new BigDecimal(num));
			ServiceFacade.getDaoSupport().update(purchaseOrderDetail);			
			transactionManager.commit(transactionStatus);
		}catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
		}						
	}
	
	@Override
	public void editPoInfoStatusNew(String status, String poDetailId, String dataAuth, String userId) {
		// TODO Auto-generated method stub
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			PurchaseOrder  purchaseOrder=new PurchaseOrder();
			purchaseOrder.setId(poDetailId);
			purchaseOrder.setEditUser(userId);
			purchaseOrder.setEditTime(DateKit.currentTime());
			purchaseOrder.setStatus(status);
			ServiceFacade.getDaoSupport().update(purchaseOrder);			
			transactionManager.commit(transactionStatus);
		}catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
		}						
	}
	@Override
	public Response scrapAccesDel(Map<String, Object> map) {
        // 数据库事务
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;
        try {
            transactionStatus = transactionManager.getTransaction();
            List<Map<String, Object>> list=(List<Map<String, Object>>)(map.get("datas"));//要删除的制具库存信息
            String isReduce = map.get("isReduce").toString();
            for (int i = 0; i < list.size(); i++) {
            	Map<String, Object> fixturesInfoMap = list.get(i);
            	String id = fixturesInfoMap.get("id").toString();
            	FixtureStockInfo fixtureStockInfo = fixtureInfoDao.getFixtureStockInfoById(id);
            	if ("Y".equals(isReduce) && fixtureStockInfo != null && fixtureStockInfo.getPoDetailId() != null) {
            		PurchaseOrderDetail wms = ServiceFacade.getDaoSupport().find(fixtureStockInfo.getPoDetailId(), PurchaseOrderDetail.class);
            		BigDecimal number = wms.getReceiveNum();  
                    BigDecimal result = number.subtract(BigDecimal.ONE);  // 减去1
                    
                    if (result.compareTo(BigDecimal.ZERO) < 0) {  // 如果结果小于0
                        result = BigDecimal.ZERO;  // 将结果设为0
                    }
            		wms.setReceiveNum(result);
            		ServiceFacade.getDaoSupport().update(wms);
    			}
            	fixtureInfoDao.delFixtureStockInfoById(id);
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
}
