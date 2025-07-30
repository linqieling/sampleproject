package moredev.qualitycenter.abnormalquality.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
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


import moredev.common.cls.command.HumpTurnUtil;
import moredev.common.cls.command.MultilingualUtil;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import moredev.qmsinfo.abnormalquality.model.entity.CoQeInfo;
import moredev.qmsinfo.abnormalquality.model.entity.WipFreezeInfo;
import moredev.qmsinfo.abnormalquality.model.entity.WipFreezeInfoLog;
import moredev.qualitycenter.abnormalquality.dao.WipFreezeInfoDao;
import moredev.qualitycenter.abnormalquality.service.WipFreezeInfoService;

@Service
public class WipFreezeInfoServiceImpl implements WipFreezeInfoService {
	@Autowired 
	WipFreezeInfoDao wipFreezeInfoDao;

	@Override
	public Response SaveProductFreezeInfo(Map<String, Object> map) {
		// TODO Auto-generated method stub
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		try {
			transactionStatus = transactionManager.getTransaction();
			String[] wtSns =StrKit.toString(map.get("wtSns")).split(",");// 产品sn
			for (int i = 0; i < wtSns.length; i++) {
				String wtSn=wtSns[i];
				List<Map<String, Object>> trackingList = wipFreezeInfoDao.getWipTracking(wtSn,userPrincipal);	
				if (trackingList.size()>0) {
					String moNumber = StrKit.toString(trackingList.get(0).get("MO_NUMBER"));
					String wipTrackingId = StrKit.toString(trackingList.get(0).get("ID")); //产品在制表
					String modelCodeId = StrKit.toString(trackingList.get(0).get("MODEL_CODE_ID"));
					String modelCode = StrKit.toString(trackingList.get(0).get("MODEL_CODE"));
			        int qty = Integer.parseInt(StrKit.toString(trackingList.get(0).get("PRO_QTY")));
			        String proLot = StrKit.toString(trackingList.get(0).get("PRO_LOT"));
			        String areaSn = StrKit.toString(trackingList.get(0).get("PARENT_SN"));
			        String custId =StrKit.toString(trackingList.get(0).get("CUST_ID"));
			        String custCode =StrKit.toString(trackingList.get(0).get("CUST_CODE"));
			        String errorNo = StrKit.toString(trackingList.get(0).get("ERROR_NO"));
			        String docNo = StrKit.toString(trackingList.get(0).get("DOC_NO"));
			        String errorFlag = StrKit.toString(trackingList.get(0).get("ERROR_FLAG"));
			        String inspectLot=StrKit.toString(trackingList.get(0).get("INSPECT_LOT"));
					String wipFreezeInfoId=IdKit.getSortedID();
					//保存 产品冻结信息表
					WipFreezeInfo wipFreezeInfo=new WipFreezeInfo();
					wipFreezeInfo.setId(wipFreezeInfoId);
					wipFreezeInfo.setDataAuth(userPrincipal.getDataAuth());
					wipFreezeInfo.setDeptId(userPrincipal.getDeptId());
					wipFreezeInfo.setCreateTime(DateKit.currentTime());
					wipFreezeInfo.setCreateUser(userPrincipal.getUserId());				
					wipFreezeInfo.setMoNumber(moNumber);
					wipFreezeInfo.setModelCodeId(modelCodeId);
					wipFreezeInfo.setQty(new BigDecimal(qty));
					wipFreezeInfo.setProLot(proLot);
					wipFreezeInfo.setProductSn(wtSn);
					wipFreezeInfo.setAreaSn(areaSn);
					wipFreezeInfo.setCustId(custId);
					wipFreezeInfo.setErrorDoc(errorNo);
					wipFreezeInfo.setInspectLot(docNo);
					wipFreezeInfo.setErrorFlag(errorFlag);		
					wipFreezeInfo.setFreezeFlag("Y");
					wipFreezeInfo.setFreezeEmp(userPrincipal.getUserId());
					wipFreezeInfo.setFreezeTime(DateKit.currentTime());
					wipFreezeInfoDao.saveWipFreezeInfo(wipFreezeInfo);
					//修改 
					WipTracking wipTracking=new WipTracking();
					wipTracking.setId(wipTrackingId);
					wipTracking.setEditTime(DateKit.currentTime());
					wipTracking.setEditUser(userPrincipal.getUserId());
					wipTracking.setErrorFlag("4");
					wipTracking.setIsFreeze("Y");
					wipFreezeInfoDao.updateWipTracking(wipTracking);

					//修改库存表冻结标识
					wipFreezeInfoDao.editStockStatusInfoY(wtSn,dataAuth);

					//保存日志信息
					String wipFreezeInfoLogId=IdKit.getSortedID();
					WipFreezeInfoLog wipFreezeInfoLog=new WipFreezeInfoLog();
					wipFreezeInfoLog.setId(wipFreezeInfoLogId);
					wipFreezeInfoLog.setModelCode(modelCode);
					wipFreezeInfoLog.setCreateTime(DateKit.currentTime());
					wipFreezeInfoLog.setCreateUser(userPrincipal.getUserId());
					wipFreezeInfoLog.setDataAuth(userPrincipal.getDataAuth());
					wipFreezeInfoLog.setCustCode(custCode);
					wipFreezeInfoLog.setErrorDoc(errorNo);
					wipFreezeInfoLog.setErrorFlag(errorFlag);
					wipFreezeInfoLog.setInspectLot(docNo);
					wipFreezeInfoLog.setMoNumber(moNumber);
					wipFreezeInfoLog.setQty(new BigDecimal(qty));	
					wipFreezeInfoDao.saveWipFreezeInfoLogId(wipFreezeInfoLog);			
					}
				else {
					
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("冻结失败，只能冻结当前组织机构下的产品", "default_module"));
				}
				}
				
			transactionManager.commit(transactionStatus);
		}catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}catch (Throwable e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		return Result.success(MultilingualUtil.handleLanguage("冻结成功"));
	}

	@Override
	public Response getErrorItemSnById(Map<String, Object> map) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list =new ArrayList<Map<String,Object>>();
		try {
			String id = StrKit.toString(map.get("id"));//异常单号id
			//品质异常单信息表
			CoQeInfo coQeInfo=wipFreezeInfoDao.getCoQeInfoById(id);
			if (coQeInfo != null) {
				String inspectLot = coQeInfo.getInspectLot();
				list=wipFreezeInfoDao.getWipTrackingByDocId(inspectLot);
			}
		} catch (Exception e) {
			// TODO: handle exception
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),null);
		}
		return Result.success(HumpTurnUtil.toListCamelCase(list));
		
	}
}
