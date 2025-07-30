package moredev.devicemanagementsystem.devicemanagement.devicelease.controller;

import java.io.IOException;

import javax.annotation.Resource;

import org.json.JSONObject;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.TransactionSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

import moredev.devicemanagementsystem.devicemanagement.devicelease.dao.LeasingUnitDao;
import moredev.devicemanagementsystem.devicemanagement.devicelease.model.entity.AddDeviceFilectrlVO;
import moredev.devicemanagementsystem.devicemanagement.devicelease.model.entity.CoDeviceRent;
import moredev.devicemanagementsystem.devicemanagement.devicelease.service.DeviceLeaseService;


/**
 * 
 * @ClassName: DeviceLeaseController
 * @Description:  设备租借 自定义接口类
 * @author tianrui
 * @date 2023年1月5日
 *
 */
@RestController
@RequestMapping("/webmvc/api/deviceLease/")
public class DeviceLeaseController {
	
	
	@Resource
	DeviceLeaseService deviceLeaseService;
	
	
	@PostMapping("/getDeviceDetails")
	public Response getDeviceDetails(@RequestBody CoDeviceRent coDeviceRent ){
		return deviceLeaseService.getDeviceDetails(coDeviceRent);
	}
	
	@PostMapping("/deviceLeaseReVerify")
	public Response deviceLeaseReVerify(@RequestBody CoDeviceRent coDeviceRent ){
		return deviceLeaseService.deviceLeaseReVerify(coDeviceRent);
	}
	
	@PostMapping("/deviceLeaseVerify")
	public Response deviceLeaseVerify(@RequestBody CoDeviceRent coDeviceRent ){
		return deviceLeaseService.deviceLeaseVerify(coDeviceRent);
	}
	
	@PostMapping("/deviceLeaseVerifyRefuse")
	public Response deviceLeaseVerifyRefuse(@RequestBody CoDeviceRent coDeviceRent ){
		return deviceLeaseService.deviceLeaseVerifyRefuse(coDeviceRent);
	}
	
	@PostMapping("/deviceLeaseReturn")
	public Response deviceLeaseReturn(@RequestBody CoDeviceRent coDeviceRent ){
		return deviceLeaseService.deviceLeaseReturn(coDeviceRent);
	}
	
	@PostMapping("/deviceLeaseDocAdd")
	public Response deviceLeaseDocAdd(@RequestBody AddDeviceFilectrlVO    addDeviceFilectrlVO){
		return deviceLeaseService.deviceLeaseDocAdd(addDeviceFilectrlVO);
	}
	/**
	 * 
	 * @Title: delCoDeviceKeepPlanInfo 
	 * @author cgc
	 * @date 2023年2月16日上午10:03:07
	 * @Description:文档管理删除
	 */
	@PostMapping("/delDeviceLeaseDoc")
	@ResponseBody
	public Object delDeviceLeaseDoc() throws IOException {
		TransactionSupport transactionSupport = ServiceFacade.getTransactionSupport();
		JdbcTransactionManager transactionManager = transactionSupport.getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction();
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
			JSONObject data = new JSONObject(requestPostData);
			String id = data.optString("id");
			LeasingUnitDao.delDeviceLeaseDoc(id);
			//deviceCheckoutPlanService.delDeviceCheckoutPlanInfo(data);
			transactionManager.commit(status);
		} catch (Exception e) {
			transactionManager.rollback(status);
			return Response.fail(ServiceFacade.getMessageSource().getPlatText("FALSE:删除失败"));
		}
		return Response.success(ServiceFacade.getMessageSource().getPlatText("TRUE:删除成功"));
	}
}
