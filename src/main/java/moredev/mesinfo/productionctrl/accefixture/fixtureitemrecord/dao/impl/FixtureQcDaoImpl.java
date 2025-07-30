package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.FixtureQcDao;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureQcInfo;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureQcInfoLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureQcItem;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureStockInfo;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;

@Repository
public class FixtureQcDaoImpl extends BaseDaoImpl<FixtureQcInfo> implements FixtureQcDao{

	
	//入库检验
	@Override
	public Object saveFixtureQcInfo(HttpServletRequest request, Map<String, Object> map) {
		
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		// TODO Auto-generated method stub
		String itemSn = (String) map.get("itemSn");
		String testResult = (String) map.get("testResult");
		
		

		//获取检验项目
        List<Map<String, Object>> list = (List<Map<String, Object>>) map.get("tb_shuju");
			
		if(list!=null && list.size()>0) {
			for(int i=0;i<list.size();i++) {
				Map<String, Object> map1 = (Map<String, Object>) list.get(i);
				String testItemName = (String) map1.get("testItemName");
				String testItemCode = (String) map1.get("testItemCode");
				String testRange = (String) map1.get("testRange");
				String testResultInside = (String) map1.get("testResult");
				String testUnit = (String) map1.get("testUnit");
				
				int testValue = 0;
				if(map1.get("testValue")!=null) {
 					testValue = (int) map1.get("testValue");
 				}
 				
 				int minValue = 0;
 				if(map1.get("minValue")!=null) {
 					minValue = (int) map1.get("minValue");
 				}
 				
 				int maxValue = 0;
 				if(map1.get("maxValue")!=null) {
 					maxValue = (int) map1.get("maxValue");
 				}
 				
 				//上限/固定值
 			
 				
				FixtureQcInfoLog fixtureQcInfoLog= new FixtureQcInfoLog();
				fixtureQcInfoLog.setId(IdKit.simpleUUID());
				fixtureQcInfoLog.setItemSn(itemSn);
				fixtureQcInfoLog.setTestItemCode(testItemCode);
				fixtureQcInfoLog.setTestItemName(testItemName);
				fixtureQcInfoLog.setTestRange(testRange);
				fixtureQcInfoLog.setTestResult(testResultInside);
				fixtureQcInfoLog.setTestUnit(testUnit);
				fixtureQcInfoLog.setQcType("1");
			
			
				
	
				
				BigDecimal maxValue0 = null;
				BigDecimal maxValue1 = new BigDecimal(maxValue); 
				maxValue0 = maxValue1;
				
				BigDecimal minValue0 = null;
				BigDecimal minValue1 = new BigDecimal(minValue); 
				minValue0 = minValue1;
			
				BigDecimal testValue0 = null;
				BigDecimal testValue1 = new BigDecimal(testValue); 
				testValue0 = testValue1;
				
				fixtureQcInfoLog.setMaxValue(maxValue0);
				fixtureQcInfoLog.setMinValue(minValue0);
				fixtureQcInfoLog.setTestValue(testValue0);
				ServiceFacade.getDaoSupport().insert(fixtureQcInfoLog);
			}
			//循环结束

			
			IWrapper<FixtureQcInfo> queryWrapper01 = WrapperBuilder.create(FixtureQcInfo.class);
	        queryWrapper01 = queryWrapper01.eq(FixtureQcInfo::getItemSn,itemSn);
	        List<FixtureQcInfo> fixtureQcInfoList = ServiceFacade.getDaoSupport().queryForBeanList(queryWrapper01);
	        if(fixtureQcInfoList==null||fixtureQcInfoList.isEmpty()) {
	        	FixtureQcInfo  fixtureQcInfo = new FixtureQcInfo();
				fixtureQcInfo.setId(IdKit.simpleUUID());
				fixtureQcInfo.setDataAuth(dataAuth);
				fixtureQcInfo.setIsLastRecord("1");
				fixtureQcInfo.setItemSn(itemSn);
				fixtureQcInfo.setTestResult(testResult);
				ServiceFacade.getDaoSupport().insert(fixtureQcInfo);
	        }
	        if(fixtureQcInfoList.size()>0) {
	        	for(int i=0;i<fixtureQcInfoList.size();i++) {
	        		fixtureQcInfoList.get(i).setTestResult(testResult);
	        		ServiceFacade.getDaoSupport().update(fixtureQcInfoList.get(i));
	        	}
	        }

	        

			
			
			IWrapper<FixtureStockInfo> queryWrapper22 = WrapperBuilder.create(FixtureStockInfo.class);
	        queryWrapper22 = queryWrapper22.eq(FixtureStockInfo::getItemSn,itemSn);
	        FixtureStockInfo fixtureStockInfo = ServiceFacade.getDaoSupport().queryForBean(queryWrapper22);
	        fixtureStockInfo.setTestStatus("2");//更改为库存状态为已检验
	        ServiceFacade.getDaoSupport().update(fixtureStockInfo);
			

	        
			FixtureSnLog fixtureSnLog = new FixtureSnLog();
			fixtureSnLog.setId(IdKit.simpleUUID());
			fixtureSnLog.setDataAuth(dataAuth);
			fixtureSnLog.setDeptId(dataAuth);
			fixtureSnLog.setEditUser(userPrincipal.getPersonName());
			fixtureSnLog.setEmpName(userPrincipal.getPersonName());
			fixtureSnLog.setFlatnessOld(fixtureStockInfo.getFlatness());
	        fixtureSnLog.setTensionLb(fixtureStockInfo.getTensionLb());
	        fixtureSnLog.setTensionLt(fixtureStockInfo.getTensionLt());
	        fixtureSnLog.setTensionRb(fixtureStockInfo.getTensionRb());
	        fixtureSnLog.setTensionRt(fixtureStockInfo.getTensionRt());
	        fixtureSnLog.setTensionC(fixtureStockInfo.getTensionC());
	        fixtureSnLog.setFlatness(fixtureStockInfo.getFlatness());
	        fixtureSnLog.setTinckness(fixtureStockInfo.getTinckness());
			fixtureSnLog.setItemSn(itemSn);
			fixtureSnLog.setOperateCode("入库检验");
			fixtureSnLog.setOperateType("入库检验");//操作类型为入库检验
			ServiceFacade.getDaoSupport().insert(fixtureSnLog);
			
		}
		else {
			return Result.fail(ServiceFacade.getMessageSource().getProText("请选择检验项目","mes_info"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("入库检验成功","mes_info"));

	}

	@Override
	public Object getFixtureStock(HttpServletRequest request, Map<String, Object> map) {
		// TODO Auto-generated method stub
		return null;
	}

	//审核
	@Override
	public Object examine(HttpServletRequest request, Map<String, Object> map) {
		// TODO Auto-generated method stub
		String auditResult = (String) map.get("examineResult");
		String itemSn = (String) map.get("itemSn");
		
		//改变库存信息中审核状态
		
        FixtureStockInfo fixtureStockInfo = getFixtureStockInfoBySn(itemSn);
        if(fixtureStockInfo != null) {
        	//fixtureStockInfo.setTestStatus("3");
        	fixtureStockInfo.setAuditResult(auditResult);
        	String testResult = fixtureStockInfo.getTestResult();

			// 审核通过且检验结果为OK时，设置状态为在库
			if ("1".equals(auditResult) && "1".equals(testResult)) {
        		fixtureStockInfo.setStatus("2");
			}
        }
        ServiceFacade.getDaoSupport().update(fixtureStockInfo);
        
      //zy 审核成功需要给采购明细单 接收数量加一  2023.08.29
        if ("1".equals(auditResult) && fixtureStockInfo != null && fixtureStockInfo.getPoDetailId() != null) {
    		PurchaseOrderDetail wms = ServiceFacade.getDaoSupport().find(fixtureStockInfo.getPoDetailId(), PurchaseOrderDetail.class);
    		BigDecimal number = wms.getReceiveNum() == null ? BigDecimal.ZERO : wms.getReceiveNum();  
            BigDecimal result = number.add(BigDecimal.ONE);  // 加1
    		wms.setReceiveNum(result);
    		ServiceFacade.getDaoSupport().update(wms);
		}
        
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		

		
        //新增检验履历纪律
		FixtureSnLog fixtureSnLog = new FixtureSnLog();
		fixtureSnLog.setId(IdKit.simpleUUID());
		fixtureSnLog.setDataAuth(dataAuth);
		fixtureSnLog.setDeptId(dataAuth);
		fixtureSnLog.setEditUser(userPrincipal.getPersonName());
		fixtureSnLog.setEmpName(userPrincipal.getPersonName());
		fixtureSnLog.setFlatnessOld(fixtureStockInfo.getFlatness());
        fixtureSnLog.setTensionLb(fixtureStockInfo.getTensionLb());
        fixtureSnLog.setTensionLt(fixtureStockInfo.getTensionLt());
        fixtureSnLog.setTensionRb(fixtureStockInfo.getTensionRb());
        fixtureSnLog.setTensionRt(fixtureStockInfo.getTensionRt());
        fixtureSnLog.setTensionC(fixtureStockInfo.getTensionC());
        fixtureSnLog.setFlatness(fixtureStockInfo.getFlatness());
        fixtureSnLog.setTinckness(fixtureStockInfo.getTinckness());
      


		fixtureSnLog.setItemSn(itemSn);
		fixtureSnLog.setOperateType("审核");//操作类型为审核
		ServiceFacade.getDaoSupport().insert(fixtureSnLog);
		
		IWrapper<FixtureQcInfo> queryWrapper = WrapperBuilder.create(FixtureQcInfo.class);
        queryWrapper = queryWrapper.eq(FixtureQcInfo::getItemSn,itemSn);
        List<FixtureQcInfo> fixtureQcInfos = ServiceFacade.getDaoSupport().queryForBeanList(queryWrapper);
        if(fixtureQcInfos!=null && fixtureQcInfos.size()>0) {
        	for(int i=0;i<fixtureQcInfos.size();i++) {
            	fixtureQcInfos.get(i).setAuditResult(auditResult);
            	fixtureQcInfos.get(i).setAuditTime(DateKit.currentTime());
            	fixtureQcInfos.get(i).setAuditUser(userPrincipal.getUserId());
            	ServiceFacade.getDaoSupport().update(fixtureQcInfos.get(i));
        	}

        }
        return Result.success(ServiceFacade.getMessageSource().getProText("审核成功","mes_info"));
	}

	//重新检验
	@Override
	public Object saveFixtureReQcInfo(HttpServletRequest request, Map<String, Object> map) {
		// TODO Auto-generated method stub
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		// TODO Auto-generated method stub
		String itemSn = (String) map.get("itemSn");
		String testResult = (String) map.get("testResult");


		//获取检验项目
		List<Map<String, Object>> list = (List<Map<String, Object>>) map.get("tb_shuju");
			
			if(list!=null && list.size()>0) {
			for(int i=0;i<list.size();i++) {
				Map<String, Object> map1 = (Map<String, Object>) list.get(i);
				String testItemName = (String) map1.get("testItemName");
				String testItemCode = (String) map1.get("testItemCode");
				String testRange = (String) map1.get("testRange");
				String testResultInside = (String) map1.get("testResult");
				String testUnit = (String) map1.get("testUnit");
				
				FixtureQcInfoLog  fixtureQcInfoLog  = new FixtureQcInfoLog();
				fixtureQcInfoLog.setId(IdKit.simpleUUID());
				fixtureQcInfoLog.setDataAuth(dataAuth);
				fixtureQcInfoLog.setItemSn(itemSn);
				fixtureQcInfoLog.setTestItemCode(testItemCode);
				fixtureQcInfoLog.setTestItemName(testItemName);
				fixtureQcInfoLog.setQcType("2");//检验类型为重新检验
				
				ServiceFacade.getDaoSupport().insert(fixtureQcInfoLog);
				}
			

			IWrapper<FixtureQcInfo> fixtureQcInfoQueryWrapper = WrapperBuilder.create(FixtureQcInfo.class);
			fixtureQcInfoQueryWrapper = fixtureQcInfoQueryWrapper.eq(FixtureQcInfo::getItemSn,itemSn);
	        List<FixtureQcInfo> fixtureQcInfos = ServiceFacade.getDaoSupport().queryForBeanList(fixtureQcInfoQueryWrapper);
	        if(fixtureQcInfos!=null && fixtureQcInfos.size()>0) {
	        	//将审核结果置为未审核
	        	fixtureQcInfos.get(0).setAuditResult("3");
	        	fixtureQcInfos.get(0).setTestResult(testResult);
	        	ServiceFacade.getDaoSupport().update(fixtureQcInfos.get(0));
	        }
	        

			
			
			IWrapper<FixtureStockInfo> queryWrapper22 = WrapperBuilder.create(FixtureStockInfo.class);
	        queryWrapper22 = queryWrapper22.eq(FixtureStockInfo::getItemSn,itemSn);
	        FixtureStockInfo fixtureStockInfo = ServiceFacade.getDaoSupport().queryForBean(queryWrapper22);
	        fixtureStockInfo.setTestStatus("2");
	        ServiceFacade.getDaoSupport().update(fixtureStockInfo);
			
			FixtureSnLog fixtureSnLog = new FixtureSnLog();
			fixtureSnLog.setId(IdKit.simpleUUID());
			fixtureSnLog.setDataAuth(dataAuth);
			fixtureSnLog.setDeptId(dataAuth);
			fixtureSnLog.setEditUser(userPrincipal.getPersonName());
			fixtureSnLog.setEmpName(userPrincipal.getPersonName());
			fixtureSnLog.setFlatnessOld(fixtureStockInfo.getFlatness());
	        fixtureSnLog.setTensionLb(fixtureStockInfo.getTensionLb());
	        fixtureSnLog.setTensionLt(fixtureStockInfo.getTensionLt());
	        fixtureSnLog.setTensionRb(fixtureStockInfo.getTensionRb());
	        fixtureSnLog.setTensionRt(fixtureStockInfo.getTensionRt());
	        fixtureSnLog.setTensionC(fixtureStockInfo.getTensionC());
	        fixtureSnLog.setFlatness(fixtureStockInfo.getFlatness());
	        fixtureSnLog.setTinckness(fixtureStockInfo.getTinckness());
	        

	
	
			fixtureSnLog.setItemSn(itemSn);
			fixtureSnLog.setOperateType("重新检验");//操作类型为入库检验
			ServiceFacade.getDaoSupport().insert(fixtureSnLog);
			
		}
		else {
			return Result.fail(ServiceFacade.getMessageSource().getProText("请选择重新检验项目","mes_info"));
		}
		
		return Result.success(ServiceFacade.getMessageSource().getProText("重新检验成功","mes_info"));
	}

	//保存测试值
	public Object saveTestValue(HttpServletRequest request, Map<String, Object> map) {
		// TODO Auto-generated method stub
		String testItemCode = (String) map.get("testItemCode");
		String testResult = (String) map.get("testResult");
		int testVaule = (int) map.get("testValue");
		BigDecimal testValue0 = null;
		BigDecimal testValue1 = new BigDecimal(testVaule);
		testValue0 = testValue1;
		
		IWrapper<FixtureQcItem> queryWrapper = WrapperBuilder.create(FixtureQcItem.class);
        queryWrapper = queryWrapper.eq(FixtureQcItem::getTestItemCode,testItemCode);
        List<FixtureQcItem> list = ServiceFacade.getDaoSupport().queryForBeanList(queryWrapper);
        if(list!=null &&list.size()>0) {
        	list.get(0).setTestValue(testValue0);
        	list.get(0).setTestResult(testResult);
        	ServiceFacade.getDaoSupport().update(list.get(0));
        }
		
		return Result.success(ServiceFacade.getMessageSource().getProText("测试结果保存成功","mes_info"));
	}

	//检验履历功能数据初始化
	@Override
	public Object init(Map<String, Object> map) {
		PagingResult<Map<String, Object>> pagingResult = new PagingResult<Map<String,Object>>();
		String snString = (String) map.get("sn");
		Map<String, String> sqlParaMap = new HashMap<String, String>();
		String sql = "select * from T_FIXTURE_QC_INFO_LOG ";
		Pager pager = Pager.byPage(1, 10);
		if (StrKit.isNotBlank(snString)) {
			sql += " where ITEM_SN=:SN ";
			sqlParaMap.put("SN",snString );
		}
		pagingResult =  ServiceFacade.getDaoSupport().pageForMapList(sql, pager,sqlParaMap);
	
	    return Result.success(pagingResult);
		
	}
	
	@Override
	public FixtureStockInfo getFixtureStockInfoBySn(String itemSn) {
		IWrapper<FixtureStockInfo> queryWrapper22 = WrapperBuilder.create(FixtureStockInfo.class);
        queryWrapper22 = queryWrapper22.eq(FixtureStockInfo::getItemSn,itemSn);
        FixtureStockInfo fixtureStockInfo = ServiceFacade.getDaoSupport().queryForBean(queryWrapper22);
        return fixtureStockInfo;
		
	}
	
	@Override
	public  List<FixtureQcInfo> getFixtureQcInfosBySn(String itemSn){
		IWrapper<FixtureQcInfo> queryWrapper = WrapperBuilder.create(FixtureQcInfo.class);
		queryWrapper = queryWrapper.eq(FixtureQcInfo::getItemSn, itemSn).orderByDesc(FixtureQcInfo::getTestTime);
	    List<FixtureQcInfo> fixtureQcInfos = ServiceFacade.getDaoSupport().queryForBeanList(queryWrapper);
	    return fixtureQcInfos;
	}

	@Override
	public List<FixtureQcInfo> getFixtureQcInfos(String itemSn) {
		// TODO Auto-generated method stub
		return null;
	}


	public static List<Map<String, Object>> getFixureTypeInfo(String id) {
		String sql = " SELECT * FROM T_FIXTURE_QC_ITEM T WHERE T.ITEM_ID = (SELECT id FROM T_FIXTURE_ITEM T2 WHERE t2.ITEM_CODE_ID = ?) AND T.QC_TYPE = '1'";
		List<Map<String, Object>> list =  ServiceFacade.getDaoSupport().queryForMapList(sql, id);
		list = MapKeyToUpperCase.upperCaseMapList(list);
		return list;
	}

	@Override
	public void saveFixtureQcInfoNew(List<FixtureQcInfo> fixtureQcInfoList) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().insertBatch(fixtureQcInfoList);
	}
	
	@Override
	public void editFixtureQcInfoNew(List<FixtureQcInfo> fixtureQcInfoList) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().updateBatch(fixtureQcInfoList);
	}
	
	@Override
	public void editFixtureQcStatus(String userId,Date date,String temSn,String dataAuth) {
		// TODO Auto-generated method stub
		String editSql = "UPDATE T_FIXTURE_STOCK_INFO\r\n"
				+ "   SET TEST_STATUS = '2', EDIT_USER = ? \r\n"
				//, EDIT_TIME = ?\r\n"
				+ " WHERE ITEM_SN = ? AND DATA_AUTH = ? ";
		ServiceFacade.getDaoSupport().executeSQL(editSql,userId,temSn,dataAuth);
	}
	
	@Override
	public void saveFixtureSnLogNew(FixtureSnLog fixtureSnLog) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().insert(fixtureSnLog);
	}
	
	public static void isExistFixtureQcInfoBySn(String itemSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "select COUNT(1) FROM T_FIXTURE_STOCK_INFO T WHERE T.ITEM_SN = ? AND T.DATA_AUTH=? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, itemSn, dataAuth );
		if(count == 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("SN不存在", "default_module"));
		}
	}
	
	public static void getAcceStatus(String itemSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "select COUNT(1)  FROM T_FIXTURE_STOCK_INFO T WHERE T.ITEM_SN=? AND T.STATUS=? AND T.DATA_AUTH=?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, itemSn, "1", dataAuth );
		if(count == 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("SN不为未入库状态", "default_module"));
		}
	}
	
	@Override
	public void updateIsLastRecord(String itemSn,String dataAuth) {
		// TODO Auto-generated method stub
		String editSql = "UPDATE T_FIXTURE_QC_INFO SET IS_LAST_RECORD = '0' WHERE ITEM_SN = ? AND DATA_AUTH = ?";
		ServiceFacade.getDaoSupport().executeSQL(editSql,itemSn,dataAuth);
	}
}
