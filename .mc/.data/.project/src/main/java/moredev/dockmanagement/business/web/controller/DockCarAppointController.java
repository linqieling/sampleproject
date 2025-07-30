package moredev.dockmanagement.business.web.controller;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.log.BussLogger;

import moredev.dockmanagement.business.model.entity.DockCarAppoint;
import moredev.dockmanagement.business.service.DockCarAppointService;
import moredev.dockmanagement.business.service.impl.DockCarAppointServiceImpl;
import moredev.dockmanagement.mobileterminal.service.MessagePushService;
import moredev.dockmanagement.mobileterminal.utils.RailWayCommonUtil;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2024年1月2日 上午10:26:18
 */
@RestController
@RequestMapping("/webmvc/api/dockCarAppoint")
public class DockCarAppointController {
	@Autowired
	DockCarAppointService dockCarAppointService = new DockCarAppointServiceImpl();

	
	MessagePushService messagePushService = new MessagePushService();
	private static final String ENABLED = "1"; // 启用
	private static final String DISABLED = "2";// 停用
	@PostMapping("/save")
	@ResponseBody
	public Object save() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject jo = new JSONObject(requestPostData);
		RailWayCommonUtil rwcu = new RailWayCommonUtil();
		return rwcu.dockCarAppointSave(jo);
	}

	@PostMapping("/getPackingPlaceList")
	@ResponseBody
	public Object getPackingPlaceList() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject jo = new JSONObject(requestPostData);
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		RailWayCommonUtil rwcu = new RailWayCommonUtil();
		return rwcu.getPackingPlaceList(jo, dataAuth);
	}

//	@PostMapping("/getDockCarAppointList")
//	@ResponseBody
//	public Object getDockCarAppointList() {
//		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
//		JSONObject jo = new JSONObject(requestPostData);
//		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
//		String dataAuth = userPrincipal.getDataAuth();
//		RailWayCommonUtil rwcu = new RailWayCommonUtil();
//		return rwcu.getd(jo, dataAuth);
//	}

	@PostMapping("/getDocInfo")
	@ResponseBody
	public Object getDocInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject jo = new JSONObject(requestPostData);
		String id = jo.optString("id");
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		DockCarAppoint dockCarAppoint = daoSupport.find(id, DockCarAppoint.class);
		return Result.success(dockCarAppoint);
	}

	@PostMapping("/audit")
	@ResponseBody
	public Object audit() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		JSONObject jo = new JSONObject(requestPostData);
		// 单据Id
		String id = jo.optString("id");
		// 是否通过 Y/N
		String isPass = jo.optString("isPass");
		// 预约开始时间
		Long appointBegin = jo.optLong("appointBegin");
		// 预约结束时间
		Long appointEnd = jo.optLong("appointEnd");
		// 备注
		String remarks = jo.optString("remarks");
		// 车位Id
		String parkingPlaceId = jo.optString("parkingPlaceId");
		String auditStatus = "9";
		boolean isChange = false;
		LocalDateTime currentDateTime = LocalDateTime.now();
		LocalDateTime appointBeginTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(appointBegin), ZoneId.systemDefault());
		LocalDateTime appointEndTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(appointEnd), ZoneId.systemDefault());
		 if (appointBeginTime.isBefore(currentDateTime) ||appointEndTime.isBefore(currentDateTime)) {
			  return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("预约开始时间或预约结束时间不能早于当天", "default_module"));
		  }
		if ("Y".contentEquals(isPass)) {
			auditStatus = "2";
			DockCarAppoint dockCarAppoint = dockCarAppointService.find(id);
			Date oldAppointBegin = dockCarAppoint.getAppointBegin();
			Date oldAppointEnd = dockCarAppoint.getAppointEnd();
			String oldParkingPlaceId = dockCarAppoint.getParkingPlaceId();
			// 存在变更，推送类型改为审核变更
			if (DateKit.compare(oldAppointBegin, DateKit.date(appointBegin)) != 0
					|| DateKit.compare(oldAppointEnd, DateKit.date(appointEnd)) != 0
					|| !oldParkingPlaceId.equals(parkingPlaceId)) {
				isChange = true;
			}
			dockCarAppoint.setParkingPlaceId(parkingPlaceId);
			dockCarAppoint.setAppointEnd(DateKit.date(appointEnd));
			dockCarAppoint.setAppointBegin(DateKit.date(appointBegin));
			RailWayCommonUtil rwcu = new RailWayCommonUtil();
			if (DateKit.compare(dockCarAppoint.getAppointBegin(), dockCarAppoint.getAppointEnd()) > 0) {
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("预约结束时间不能早于预约开始时间", "default_module"));
			}
			if (DateKit.compare(dockCarAppoint.getAppointBegin(), dockCarAppoint.getAppointEnd()) == 0) {
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("预约开始时间不能等于预约结束时间", "default_module"));
			}
			
			if (rwcu.checkDateIntersect(dockCarAppoint)) {
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("预约时间校验失败，存在与当前时间交叉的预约时间！", "default_module"));
			}
			// 校验车位状态
			if (rwcu.checkParkingPlaceStatus(parkingPlaceId)) {
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("当前车位已不为启用状态，禁止审核通过！", "default_module"));
			}
		}

		DockCarAppoint dockCarAppoint = new DockCarAppoint();
		dockCarAppoint.setAppointBegin(DateKit.date(appointBegin));
		dockCarAppoint.setAppointEnd(DateKit.date(appointEnd));
		dockCarAppoint.setDispatchAuditUser(userPrincipal.getUserId());
		dockCarAppoint.setDispatchAuditTime(DateKit.currentTime());
		dockCarAppoint.setId(id);
		dockCarAppoint.setParkingPlaceId(parkingPlaceId);
		dockCarAppoint.setAuditStatus(auditStatus);
		dockCarAppoint.setRemarks(remarks);
		ServiceFacade.getAppToolService().editSysDefCol(dockCarAppoint, userPrincipal);
		dockCarAppointService.update(dockCarAppoint);
		try {
			if (isChange) {
				auditStatus = "7";
			}
			messagePushService.pushMessage(id, auditStatus);
		} catch (Exception e) {
			BussLogger.productInfo(this.getClass(), "消息推送失败");
			return Result.success();
		}
		return Result.success();
	}

	@PostMapping("/access")
	@ResponseBody
	public Object access() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject jo = new JSONObject(requestPostData);
		String id = jo.optString("id");
		String accessType = jo.optString("accessType");
		DockCarAppoint dockCarAppoint = new DockCarAppoint();
		dockCarAppoint.setId(id);
		String status = "3";
		// 1 为进厂 2为出厂
		if ("1".contentEquals(accessType)) {
			DockCarAppoint tmpDockCarAppoint = dockCarAppointService.find(id);
			if (dockCarAppointService.parkingPlaceIsUsed(tmpDockCarAppoint.getParkingPlaceId())) {
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("当前车位还存在未出厂的车辆，禁止进厂！", "default_module"));
			} else {
				status = "3";
				dockCarAppoint.setRealtimeBegin(DateKit.currentTime());
			}
		} else {
			status = "4";
			dockCarAppoint.setRealtimeEnd(DateKit.currentTime());
		}
		dockCarAppoint.setAuditStatus(status);
		dockCarAppointService.update(dockCarAppoint);
		MessagePushService messagePushService = new MessagePushService();
		try {
			messagePushService.pushMessage(dockCarAppoint.getId(), status);
		} catch (Exception e) {
			BussLogger.productInfo(this.getClass(), "消息推送失败");
			return Result.success();
		}
		return Result.success();
	}

	@PostMapping("/updateParkingPlaceStatus")
	@ResponseBody
	public Object updateParkingPlaceStatus() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject jo = new JSONObject(requestPostData);
		String id = jo.optString("id");
		String status = jo.optString("status");
		// wy 月台停用时，需要校验当前月台是否还有待进厂、待出厂的单据
		if (DISABLED.equals(status) && dockCarAppointService.checkParkingPlaceAppointmentInfo(id)) {
		    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
		            ServiceFacade.getMessageSource().getProText("当前月台还有待进厂、待出厂的单据", "defalut_model"));
		}
		dockCarAppointService.updateParkingPlaceStatus(id, status);
		return Result.success();
	}

	@PostMapping("/cancle")
	@ResponseBody
	public Object cancle() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject jo = new JSONObject(requestPostData);
		String id = jo.optString("id");
		DockCarAppoint dockCarAppoint = new DockCarAppoint();
		dockCarAppoint.setId(id);
		dockCarAppoint.setAuditStatus("8");
		dockCarAppointService.update(dockCarAppoint, true);
		try {
			messagePushService.pushMessage(dockCarAppoint.getId(), "8");
		} catch (Exception e) {
			BussLogger.productInfo(this.getClass(), "消息推送失败");
			return Result.success();
		}
		return Result.success();
	}

	/**
	 * 获取车辆预约信息列表
	 * 
	 * @Title getCarAppointList
	 * @author nyj
	 * @date 2023年08月22日 17:04:43
	 * @Description: 单据展示：待审核、待进厂、待出厂、已出厂单据；审核拒绝的单据不予展示
	 */
	@PostMapping("/getCarAppointList")
	@ResponseBody
	public Response getCarAppointList() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		BussLogger.productInfo(this.getClass(),
				DateKit.now() + "----getCarAppointList----接收到请求----：" + requestPostData);
		JSONObject jsonObject = new JSONObject(requestPostData);
//		Integer page = jsonObject.optInt("page");
//		Integer pageSize = jsonObject.optInt("pageSize");
		String dateStr = jsonObject.optString("dateStr");
		String dataAuth = jsonObject.optString("dataAuth");
		if (StrKit.isBlank(dateStr)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("请选择日期", "default_module"));
		} else {
			Date date = DateKit.parseDate(dateStr);
			return dockCarAppointService.getCarAppointList(date, dataAuth);
		}
	}

	/**
	 * 获取车辆预约信息列表
	 * 
	 * @Title getCarAppointList
	 * @author nyj
	 * @date 2023年08月22日 17:04:43
	 * @Description: 单据展示：待审核、待进厂、待出厂、已出厂单据；审核拒绝的单据不予展示
	 */
	@PostMapping("/getDictVal")
	@ResponseBody
	public Response getDictVal() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject jsonObject = new JSONObject(requestPostData);
		String dictCode = jsonObject.optString("dictCode");
		String moduleCode = jsonObject.optString("moduleCode");
		RailWayCommonUtil railWayCommonUtil = new RailWayCommonUtil();
		List<Map<String, String>> resList = railWayCommonUtil.getDictDataMapList(dictCode, moduleCode);
		return Result.success(resList);
	}

}
