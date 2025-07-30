package moredev.devicemanagementsystem.devicemanagement.devicelease.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import moredev.devicemanagementsystem.devicemanagement.devicelease.model.entity.AddDeviceFilectrlVO;
import moredev.devicemanagementsystem.devicemanagement.devicelease.model.entity.CoDeviceFilectrl;
import moredev.devicemanagementsystem.devicemanagement.devicelease.model.entity.CoDeviceRent;
import moredev.devicemanagementsystem.devicemanagement.devicelease.model.entity.CoDeviceRenthistory;
import moredev.devicemanagementsystem.devicemanagement.devicelease.model.entity.FileInfoVO;

@Service
public class DeviceLeaseService {
	private static final Logger LOGGER = LoggerFactory.getLogger(DeviceLeaseService.class);
	DaoSupport daoSupport= ServiceFacade.getDaoSupport();
	
	
	
	/**
	 * 
	 * @Title: getDeviceDetails
	 * @Description: 获得设备租借设备明细
	 * @param @param coDeviceRent
	 * @param @return 参数
	 * @author tianrui
	 * @date 2022年12月23日
	 * @return Response 返回类型
	 * @throws
	 */
	public Response getDeviceDetails(CoDeviceRent coDeviceRent) {
		Map<String, Object> queryParamersMap=new  HashMap<String, Object>();
		queryParamersMap.put("rentId", coDeviceRent.getId());
		String queryDeviceDetailsListSql=
				"SELECT " + 
			" TD.DEVICE_SN \"TCODEVICE#deviceSn\", " + 
			" TD.DEVICE_NAME \"TCODEVICE#deviceName\"," + 
			" TD.DEVICE_MODEL \"TCODEVICE#deviceModel\"," + 
			" TD.DEVICE_TYPE \"TCODEVICE#deviceType\", " + 
			" TD.DEVICE_GENRE \"TCODEVICE#deviceGenre\", " + 
			" TD.MANUFACTURER \"TCODEVICE#manufacturer\", " + 
			" SU.SUPPLIER_NAME \"TCODEVICE#suppdevice#supplierName\", " + 
			" TD.PRODECT_DATE \"TCODEVICE#prodectDate\", " + 
			" TD.DELIVERY_DATE \"TCODEVICE#deliveryDate\" " + 
			"FROM  T_CO_DEVICE_DEVICEDETAIL  T  " + 
			"LEFT JOIN T_CO_DEVICE  TD  ON T.DEVICE_ID=TD.ID " +
			"LEFT JOIN T_CO_SUPPLIER SU ON SU.ID = TD.SUPPLIER_ID " +
			"WHERE  T.RENT_ID=:rentId ";
		
//		List<Map<String, Object>> deviceDetailsList=MapKeyToUpperCase.upperCaseMapList(
//			daoSupport.queryForMapList(queryDeviceDetailsListSql,queryParamersMap))
//			.stream().map(dp->{
//				Map<String, Object> map=new HashMap();
//				map.put("TCODEVICE#deviceSn", dp.get("TCODEVICE#DEVICESN"));
//				map.put("TCODEVICE#deviceName", dp.get("TCODEVICE#DEVICENAME"));
//				map.put("TCODEVICE#deviceModel", dp.get("TCODEVICE#DEVICEMODEL"));
//				map.put("TCODEVICE#deviceType", dp.get("TCODEVICE#DEVICETYPE"));
//				map.put("TCODEVICE#deviceGenre", dp.get("TCODEVICE#DEVICEGENRE"));
//				map.put("TCODEVICE#manufacturer", dp.get("TCODEVICE#MANUFACTURER"));
//				map.put("TCODEVICE#suppdevice#supplierName", dp.get("TCODEVICE#SUPPDEVICE#SUPPLIERNAME"));
//				map.put("TCODEVICE#prodectDate", dp.get("TCODEVICE#PRODECTDATE"));
//				map.put("TCODEVICE#deliveryDate", dp.get("TCODEVICE#DELIVERYDATE"));
//			    return map;
//			}).collect(Collectors.toList());
		List<Map<String, Object>> deviceDetailsList = daoSupport.queryForMapList(queryDeviceDetailsListSql,queryParamersMap);
		
		return Result.success(deviceDetailsList);
	}
	
	/**
     * 
     * @Title: deviceLeaseVerifyRefuse
     * @Description: 设备租借单审核通过接口
     * @param @param coDeviceRent
     * @param @return 参数
     * @author tianrui
     * @date 2022年12月27日
     * @return Response 返回类型
     * @throws
     */
	public  Response  deviceLeaseVerifyRefuse(CoDeviceRent coDeviceRent) {
		// 数据库事务
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = transactionManager.getTransaction();// 事务
		
	    try {
	    	coDeviceRent.setStatus("3");
			coDeviceRent.setReviewPeople(userPrincipal.getUserId());
			coDeviceRent.setReviewTime(DateKit.currentTime());
//			if(coDeviceRent.getRentType() !=null && "2".equals(coDeviceRent.getRentType())) {
//				coDeviceRent.setStatus("2");
//				coDeviceRent.setReviewPeople(userPrincipal.getUserId());
//				coDeviceRent.setReviewTime(DateKit.currentTime());
//			}else {
//				coDeviceRent.setReviewPeople(userPrincipal.getUserId());
//				coDeviceRent.setReviewTime(DateKit.currentTime());
//				coDeviceRent.setStatus("3");
//			}
			daoSupport.update(coDeviceRent);
			
		
			CoDeviceRenthistory  coDeviceRenthistory=new CoDeviceRenthistory();
			coDeviceRenthistory.setId(StrKit.uuid().replace("-", ""));
			coDeviceRenthistory.setRentId(coDeviceRent.getId());
			coDeviceRenthistory.setRemark(coDeviceRent.getRemark());
			coDeviceRenthistory.setCreateTime(DateKit.currentTime());
			
			
			coDeviceRenthistory.setDataAuth(userPrincipal.getDataAuth());
			coDeviceRenthistory.setCreateUser(userPrincipal.getUserId());
			coDeviceRenthistory.setDeptId(userPrincipal.getDeptId());
			coDeviceRenthistory.setOperatePeople(userPrincipal.getUserId());
			
		
			coDeviceRenthistory.setOperateTime(DateKit.currentTime());
			coDeviceRenthistory.setOperateType("6");
			daoSupport.insert(coDeviceRenthistory);
			
			
			transactionManager.commit(transactionStatus);
	    } 
        catch (Exception e) {
			// TODO: handle exception
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			LOGGER.info("设备租借审核拒绝失败,异常信息:{}",ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getPlatText(e.getMessage()));
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getPlatText("设备租借审核失败"));
	    }
		return Result.success("审核拒绝成功");
	}
	
	
	 /**
     * 
     * @Title: deviceLeaseReVerify
     * @Description: 设备租借重新发起审核接口
     * @param @param coDeviceRent
     * @param @return 参数
     * @author tianrui
     * @date 2022年12月27日
     * @return Response 返回类型
     * @throws
     */
	public  Response  deviceLeaseReVerify(CoDeviceRent coDeviceRent) {
		// 数据库事务
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = transactionManager.getTransaction();// 事务
		
	    try {
	    	coDeviceRent.setStatus("1");
			coDeviceRent.setReviewPeople(userPrincipal.getUserId());
			coDeviceRent.setReviewTime(DateKit.currentTime());
//			if(coDeviceRent.getRentType() !=null && "2".equals(coDeviceRent.getRentType())) {
//				coDeviceRent.setStatus("2");
//				coDeviceRent.setReviewPeople(userPrincipal.getUserId());
//				coDeviceRent.setReviewTime(DateKit.currentTime());
//			}else {
//				coDeviceRent.setReviewPeople(userPrincipal.getUserId());
//				coDeviceRent.setReviewTime(DateKit.currentTime());
//				coDeviceRent.setStatus("3");
//			}
			daoSupport.update(coDeviceRent);
			
		
			CoDeviceRenthistory  coDeviceRenthistory=new CoDeviceRenthistory();
			coDeviceRenthistory.setId(StrKit.uuid().replace("-", ""));
			coDeviceRenthistory.setRentId(coDeviceRent.getId());
			coDeviceRenthistory.setRemark(coDeviceRent.getRemark());
			coDeviceRenthistory.setCreateTime(DateKit.currentTime());
			
			
			coDeviceRenthistory.setDataAuth(userPrincipal.getDataAuth());
			coDeviceRenthistory.setCreateUser(userPrincipal.getUserId());
			coDeviceRenthistory.setDeptId(userPrincipal.getDeptId());
			coDeviceRenthistory.setOperatePeople(userPrincipal.getUserId());
			
		
			coDeviceRenthistory.setOperateTime(DateKit.currentTime());
			coDeviceRenthistory.setOperateType("7");
			daoSupport.insert(coDeviceRenthistory);
			
			
			transactionManager.commit(transactionStatus);
	    } 
        catch (Exception e) {
			// TODO: handle exception
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			LOGGER.info("设备租借重新发起审核失败,异常信息:{}",ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getPlatText(e.getMessage()));
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getPlatText("设备租借审核失败"));
	    }
		return Result.success("重新发起审核成功");
	}
	
	
	
	
    /**
     * 
     * @Title: deviceLeaseVerify
     * @Description: 设备租借单审核通过接口
     * @param @param coDeviceRent
     * @param @return 参数
     * @author tianrui
     * @date 2022年12月27日
     * @return Response 返回类型
     * @throws
     */
	public  Response  deviceLeaseVerify(CoDeviceRent coDeviceRent) {
		// 数据库事务
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = transactionManager.getTransaction();// 事务
		
	    try {
	    	coDeviceRent.setStatus("2");
			coDeviceRent.setReviewPeople(userPrincipal.getUserId());
			coDeviceRent.setReviewTime(DateKit.currentTime());
//			if(coDeviceRent.getRentType() !=null && "2".equals(coDeviceRent.getRentType())) {
//				coDeviceRent.setStatus("2");
//				coDeviceRent.setReviewPeople(userPrincipal.getUserId());
//				coDeviceRent.setReviewTime(DateKit.currentTime());
//			}else {
//				coDeviceRent.setReviewPeople(userPrincipal.getUserId());
//				coDeviceRent.setReviewTime(DateKit.currentTime());
//				coDeviceRent.setStatus("3");
//			}
			daoSupport.update(coDeviceRent);
			
		
			CoDeviceRenthistory  coDeviceRenthistory=new CoDeviceRenthistory();
			coDeviceRenthistory.setId(StrKit.uuid().replace("-", ""));
			coDeviceRenthistory.setRentId(coDeviceRent.getId());
			coDeviceRenthistory.setRemark(coDeviceRent.getRemark());
			coDeviceRenthistory.setCreateTime(DateKit.currentTime());
			
			
			coDeviceRenthistory.setDataAuth(userPrincipal.getDataAuth());
			coDeviceRenthistory.setCreateUser(userPrincipal.getUserId());
			coDeviceRenthistory.setDeptId(userPrincipal.getDeptId());
			coDeviceRenthistory.setOperatePeople(userPrincipal.getUserId());
			
		
			coDeviceRenthistory.setOperateTime(DateKit.currentTime());
			coDeviceRenthistory.setOperateType("5");
			daoSupport.insert(coDeviceRenthistory);
			
			
			transactionManager.commit(transactionStatus);
	    } 
        catch (Exception e) {
			// TODO: handle exception
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			LOGGER.info("设备租借审核失败,异常信息:{}",ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getPlatText(e.getMessage()));
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getPlatText("设备租借审核失败"));
	    }
		return Result.success("审核成功");
	}
	
	/**
	 * 
	 * @Title: deviceLeaseReturn
	 * @Description: 设备租借单归还接口
	 * @param @param coDeviceRent
	 * @param @return 参数
	 * @author tianrui
	 * @date 2022年12月27日
	 * @return Response 返回类型
	 * @throws
	 */
	public  Response  deviceLeaseReturn(CoDeviceRent coDeviceRent) {
		// 数据库事务
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = transactionManager.getTransaction();// 事务
	    try {
			
			coDeviceRent.setStatus("4");
			daoSupport.update(coDeviceRent);
			
		
			CoDeviceRenthistory  coDeviceRenthistory=new CoDeviceRenthistory();
			coDeviceRenthistory.setId(StrKit.uuid().replace("-", ""));
			coDeviceRenthistory.setRentId(coDeviceRent.getId());
			coDeviceRenthistory.setRemark(coDeviceRent.getRemark());
			coDeviceRenthistory.setCreateTime(DateKit.currentTime());
			
			
			coDeviceRenthistory.setDataAuth(userPrincipal.getDataAuth());
			coDeviceRenthistory.setCreateUser(userPrincipal.getUserId());
			coDeviceRenthistory.setDeptId(userPrincipal.getDeptId());
			coDeviceRenthistory.setOperatePeople(userPrincipal.getUserId());
			
		
			coDeviceRenthistory.setOperateTime(DateKit.currentTime());
			coDeviceRenthistory.setOperateType("3");
			daoSupport.insert(coDeviceRenthistory);
			transactionManager.commit(transactionStatus);
	    } 
       catch (Exception e) {
			// TODO: handle exception
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			LOGGER.info("设备租借归还失败,异常信息:{}",ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getPlatText(e.getMessage()));
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getPlatText("设备租借归还失败"));
	   }
		return Result.success("归还成功");
	}
	
	
	
	/**
	 * 
	 * @Title: deviceLeaseDocAdd
	 * @Description:设备租借单文档新增
	 * @param @param addDeviceFilectrlVO
	 * @param @return 参数
	 * @author tianrui
	 * @date 2022年12月27日
	 * @return Response 返回类型
	 * @throws
	 */
	public Response deviceLeaseDocAdd(AddDeviceFilectrlVO addDeviceFilectrlVO) {
		// 数据库事务
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = transactionManager.getTransaction();// 事务
	    try {
	    	List<FileInfoVO> fileInfos=addDeviceFilectrlVO.getFileInfoList();
	    	CoDeviceRent coDeviceRent=addDeviceFilectrlVO.getCoDeviceRent();
	        if(fileInfos.size()==0) {
	    		return Result.fail("文件上传失败");
			}
			/**
			 * 设备租借文档表数据新增  按上传文件数量新增
			 */
	    	Map<String, Object> queryFileGroup=new HashMap<String, Object>();
	    	List<CoDeviceFilectrl> coDeviceFilectrls=new ArrayList<CoDeviceFilectrl>();
	    	for (FileInfoVO fileInfo : fileInfos) {
	    		CoDeviceFilectrl deviceFilectrl=new CoDeviceFilectrl();
	    		
	    		deviceFilectrl.setId(StrKit.uuid().replace("-", ""));
	    		deviceFilectrl.setRentId(coDeviceRent.getId());
	    		deviceFilectrl.setFifeUrl(fileInfo.getFifeUrl());
	    		deviceFilectrl.setFileName(fileInfo.getFileName());
	    		deviceFilectrl.setFifeSize(fileInfo.getFifeSize());
	    		deviceFilectrl.setFileType(addDeviceFilectrlVO.getFileType());
	    		deviceFilectrl.setFileId(fileInfo.getFileId());
	    		coDeviceFilectrls.add(deviceFilectrl);
			}
	    	daoSupport.insert(coDeviceFilectrls.toArray());
	    	
	    	/**
	    	 * 设备履历表新增一条数据
	    	 */
	    	CoDeviceRenthistory  coDeviceRenthistory=new CoDeviceRenthistory();
			coDeviceRenthistory.setId(StrKit.uuid().replace("-", ""));
			coDeviceRenthistory.setRentId(coDeviceRent.getId());
			coDeviceRenthistory.setRemark(coDeviceRent.getRemark());
			coDeviceRenthistory.setCreateTime(DateKit.currentTime());
			coDeviceRenthistory.setDataAuth(userPrincipal.getDataAuth());
			coDeviceRenthistory.setCreateUser(userPrincipal.getUserId());
			coDeviceRenthistory.setDeptId(userPrincipal.getDeptId());
			coDeviceRenthistory.setOperatePeople(userPrincipal.getUserId());
			coDeviceRenthistory.setOperateTime(DateKit.currentTime());
			coDeviceRenthistory.setFileType(addDeviceFilectrlVO.getFileType());
			coDeviceRenthistory.setOperateType("2");
			daoSupport.insert(coDeviceRenthistory);
			transactionManager.commit(transactionStatus);
	    }
	    catch (Exception e) {
			// TODO: handle exception
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			LOGGER.info("文件上传失败,异常信息:{}",ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getPlatText(e.getMessage()));
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getPlatText("文件上传失败"));
		}
			   
	    return Result.success("文件上传成功");
	}
	
	
}
