package moredev.dockmanagement.business.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import com.more.fw.api.common.AppToolService;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.ArrayKit;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.util.log.BussLogger;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import moredev.common.cls.commonmode.PagingUtils;
import moredev.dockmanagement.baseinfo.model.entity.DockMessageTemplateBase;
import moredev.dockmanagement.baseinfo.model.entity.DockMessageTemplateDetail;
import moredev.dockmanagement.baseinfo.model.entity.DockParkingPlaceBase;
import moredev.dockmanagement.business.dao.DockCarAppointDao;
import moredev.dockmanagement.business.dao.impl.DockCarAppointDaoImpl;
import moredev.dockmanagement.business.model.entity.DockCarAppoint;
import moredev.dockmanagement.business.service.DockCarAppointService;
import moredev.dockmanagement.mobileterminal.utils.WeChatRequestUtil;

/**
 * 描述：车辆预约表Service接口实现类
 *
 * @author hqj 2023-12-21
 */
@Service
public class DockCarAppointServiceImpl extends BaseServiceImpl<DockCarAppoint> implements DockCarAppointService {

	private DockCarAppointDao dockCarAppointDao = new DockCarAppointDaoImpl();

	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	 * 获取预约列表
	 * 
	 * @param pager
	 * @param date
	 * @Title getCarAppointList
	 * @author nyj
	 * @date 2023年08月23日 11:59:43
	 * @Description: 获取预约列表
	 */
	public Response getCarAppointList(Date date, String dataAuth) {
		if (StrKit.isBlank(dataAuth)) {
		// 权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			dataAuth = userPrincipal.getDataAuth();
		}
		Map<String, String> paramsMap = new HashMap<>();
		String getCarListSql = "SELECT T1.ID, T1.PARKING_PLACE_NAME "
//				+", ( "
//				+ " SELECT COUNT(1) FROM T_DOCK_CAR_APPOINT T2 WHERE T2.PARKING_PLACE_ID = T1.ID AND T2.AUDIT_STATUS != '9' AND T2.AUDIT_STATUS != '1' AND T2.AUDIT_STATUS != '8'  AND( "
//				+ " (T2.APPOINT_BEGIN >= TO_DATE(:beginDate,'yyyy-MM-dd hh24:mi:ss') AND T2.APPOINT_BEGIN <= TO_DATE(:endDate,'yyyy-MM-dd hh24:mi:ss')) "
//				+ "    OR (T2.APPOINT_END >= TO_DATE(:beginDate,'yyyy-MM-dd hh24:mi:ss') AND T2.APPOINT_END <= TO_DATE(:endDate,'yyyy-MM-dd hh24:mi:ss')) "
//				+ "    OR (T2.REALTIME_BEGIN >= TO_DATE(:beginDate,'yyyy-MM-dd hh24:mi:ss') AND T2.REALTIME_BEGIN <= TO_DATE(:endDate,'yyyy-MM-dd hh24:mi:ss')) "
//				+ "    OR (T2.REALTIME_END >= TO_DATE(:beginDate,'yyyy-MM-dd hh24:mi:ss') AND T2.REALTIME_END <= TO_DATE(:endDate,'yyyy-MM-dd hh24:mi:ss')) "
//				+ "    ) "
//				+ ") AS TOTAL "
				+ " FROM T_DOCK_PARKING_PLACE_BASE T1  WHERE T1.PARKING_PLACE_STATUS = '1' AND T1.DATA_AUTH = :dataAuth ";
//				+ "ORDER BY TOTAL DESC";
//		AND AUDIT_STATUS != 6
		// 1 待审核 9 已拒绝 8 已撤销
		String getCarAppointListSql = "SELECT * FROM T_DOCK_CAR_APPOINT "
				+ " WHERE AUDIT_STATUS != '9' AND AUDIT_STATUS != '1' AND AUDIT_STATUS != '8' AND DATA_AUTH = :dataAuth "
//				+ " AND ( "
//				+ " (APPOINT_BEGIN >= TO_DATE(:beginDate,'yyyy-MM-dd hh24:mi:ss') AND APPOINT_BEGIN <= TO_DATE(:endDate,'yyyy-MM-dd hh24:mi:ss')) "
//				+ " OR (APPOINT_END >= TO_DATE(:beginDate,'yyyy-MM-dd hh24:mi:ss') AND APPOINT_END <= TO_DATE(:endDate,'yyyy-MM-dd hh24:mi:ss')) "
//				+ " OR (REALTIME_BEGIN >= TO_DATE(:beginDate,'yyyy-MM-dd hh24:mi:ss') AND REALTIME_BEGIN <= TO_DATE(:endDate,'yyyy-MM-dd hh24:mi:ss')) "
//				+ " OR (REALTIME_END >= TO_DATE(:beginDate,'yyyy-MM-dd hh24:mi:ss') AND REALTIME_END <= TO_DATE(:endDate,'yyyy-MM-dd hh24:mi:ss')) "
//				+ " )"
				+ " AND PARKING_PLACE_ID = :parkingPlaceId" + " ORDER BY APPOINT_BEGIN ";

		String getCarPlaceIsUsedSql = "SELECT COUNT(1) FROM T_DOCK_CAR_APPOINT WHERE AUDIT_STATUS = '3' AND PARKING_PLACE_ID = ?";
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		String dateStr = format.format(date);
		String beginDateStr = dateStr + " 00:00:00";
		String endDateStr = dateStr + " 23:59:59";
		paramsMap.put("dataAuth", dataAuth);
//		paramsMap.put("beginDate", beginDateStr);
//		paramsMap.put("endDate", endDateStr);
		List<Map<String, Object>> mapPagingResult = daoSupport
				.convertMapKey(daoSupport.queryForMapList(getCarListSql, paramsMap), MapKeyCaseType.LOWER);

		for (Map<String, Object> item : mapPagingResult) {
			String parkingPlaceId = String.valueOf(item.get("ID"));
			// 判断当前车位是否被占用
			int total = daoSupport.queryForInt(getCarPlaceIsUsedSql, parkingPlaceId);
			if (total > 0) {
				// 说明被占用
				item.put("IS_USED", true);
			} else {
				item.put("IS_USED", false);
			}
			paramsMap.put("parkingPlaceId", parkingPlaceId);
			List<DockCarAppoint> dockCarAppoints = daoSupport.queryForBeanList(getCarAppointListSql, paramsMap,
					DockCarAppoint.class);
			List<DockCarAppoint> finalDockCarAppoints = appointsFilter(dockCarAppoints,
					DateKit.parseDateTime(beginDateStr), DateKit.parseDateTime(endDateStr));
			item.put("APPOINT_LIST", finalDockCarAppoints);
		}
//		mapPagingResult.setItems(items);
		return Result.success(ServiceFacade.getMessageSource().getProText("获取成功", "default_module"), mapPagingResult);
	}

	/**
	 * 
	 * @Description:根据传入的列表与开始时间及结束时间 将数据进行过滤
	 * @author hqj
	 * @date 2024年1月25日 下午4:15:52
	 * @param dockCarAppoints
	 * @param beginDate
	 * @param endDate
	 * @return
	 */
	private List<DockCarAppoint> appointsFilter(List<DockCarAppoint> dockCarAppoints, Date beginDate, Date endDate) {
		List<DockCarAppoint> result = new ArrayList<DockCarAppoint>();
		for (DockCarAppoint dockCarAppoint : dockCarAppoints) {
			if (isInclude(dockCarAppoint.getAppointBegin(), beginDate, endDate)) {
				result.add(dockCarAppoint);
			} else if (isInclude(dockCarAppoint.getAppointEnd(), beginDate, endDate)) {
				result.add(dockCarAppoint);
			} else if (isInclude(dockCarAppoint.getRealtimeBegin(), beginDate, endDate)) {
				result.add(dockCarAppoint);
			} else if (null == dockCarAppoint.getRealtimeEnd()
					|| isInclude(dockCarAppoint.getRealtimeEnd(), beginDate, endDate)) {
				// 实际离场时间为空，说明还未离场，也加入当前列表
				result.add(dockCarAppoint);
			} else if (null != dockCarAppoint.getRealtimeEnd()
					&& isInclude(beginDate, dockCarAppoint.getRealtimeBegin(), dockCarAppoint.getRealtimeEnd())
					&& isInclude(endDate, dockCarAppoint.getRealtimeBegin(), dockCarAppoint.getRealtimeEnd())) {
				result.add(dockCarAppoint);
			}
		}
		return result;
	}

	private boolean isInclude(Date sourceDate, Date beginDate, Date endDate) {
		boolean result = false;
		if (DateKit.compare(sourceDate, beginDate) >= 0 && DateKit.compare(sourceDate, endDate) <= 0) {
			result = true;
		}
		return result;
	}

	/**
	 * 根据预约类型生成预约单号
	 * 
	 * @param frontStr
	 * @param dataAuth
	 * @Title generateDocNum
	 * @author nyj
	 * @date 2023年08月23日 15:14:39
	 * @Description: 生成预约单号
	 */
	public String generateDocNum(String frontStr, String dataAuth, String appointType) {
		String getMaxDocNumSql = "SELECT COUNT(1) AS TOTAL FROM T_DOCK_CAR_APPOINT WHERE CREATE_TIME >= TO_DATE(:beginStr,'yyyy-MM-dd hh24:mi:ss') AND CREATE_TIME <  TO_DATE(:endStr,'yyyy-MM-dd hh24:mi:ss') AND DATA_AUTH = :dataAuth AND APPOINT_TYPE =:appointType ";
		Map<String, String> paramsMap = new HashMap<>();
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		SimpleDateFormat format2 = new SimpleDateFormat("yyyyMMdd");
		Date nowDate = new Date();
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DATE, 1);
		Date tomorrowDate = cal.getTime();

		String nowDateStr = format.format(nowDate);
		String tomorrowDateStr = format.format(tomorrowDate);
		paramsMap.put("dataAuth", dataAuth);
		paramsMap.put("beginStr", nowDateStr + " 00:00:00");
		paramsMap.put("endStr", tomorrowDateStr + " 00:00:00");
		paramsMap.put("appointType", appointType);
		Map<String, Object> objectMap = MapKeyToUpperCase
				.upperCaseMap(daoSupport.queryForMap(getMaxDocNumSql, paramsMap));
		int totalNum = Integer.parseInt(String.valueOf(objectMap.get("TOTAL")));
		int totalNumG = totalNum + 1;
		String numStr = String.format("%04d", totalNumG);
		String docNumDateStr = format2.format(nowDate);
		return frontStr + docNumDateStr + numStr;
	}

	/**
	 * 根据预约单ID获取预约单详情
	 * 
	 * @param id
	 * @param openId
	 * @param unionId
	 * @Title getCarAppointDetails
	 * @author nyj
	 * @date 2023年08月23日 15:14:39
	 * @Description: 根据ID获取预约单详情
	 */
	public Response getCarAppointDetails(String id, String openId, String unionId) {
		Map<String, String> paramsMap = new HashMap<>();
		String getDetailsSql = " SELECT T1.*, T2.VALUE AS PARKING_PLACE_TYPE_NAME, T3.VALUE AS LOGISTICS_COMPANY_NAME, T4.PARKING_PLACE_NAME AS PARKING_PLACE_NAME_VALUE "
				+ " FROM T_DOCK_CAR_APPOINT T1 "
				+ " LEFT JOIN SY_DICT_VAL T2 ON T2.DICT_CODE = 'PARKING_PLACE_TYPE' AND T2.CODE = T1.APPOINT_TYPE "
				+ " LEFT JOIN SY_DICT_VAL T3 ON T3.DICT_CODE = 'LOGISTICS_COMPANY' AND T3.CODE = T1.LOGISTICS_COMPANY "
				+ " LEFT JOIN T_DOCK_PARKING_PLACE_BASE T4 ON T4.ID = T1.PARKING_PLACE_ID " + " WHERE T1.ID = :id ";
		paramsMap.put("id", id);
		if (StrKit.isNotBlank(openId)) {
			getDetailsSql += " AND T1.OPEN_ID = :openId ";
			paramsMap.put("openId", openId);
		}
		if (StrKit.isNotBlank(unionId)) {
			getDetailsSql += " AND T1.UNION_ID = :unionId ";
			paramsMap.put("unionId", unionId);
		}
		Map<String, Object> detailsInfo = daoSupport.queryForMap(getDetailsSql, paramsMap);
		if (detailsInfo == null) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("没有找到预约单信息", "default_module"));
		} else {
			return Result.success(ServiceFacade.getMessageSource().getProText("获取成功", "default_module"),
					MapKeyToUpperCase.upperCaseMap(detailsInfo));
		}
	}

//	/**
//	 * 审核员修改预约时间或审核通过或不通过
//	 * 
//	 * @param id
//	 * @param auditStatus
//	 * @param parkingPlaceId
//	 * @param beginDate
//	 * @param endDate
//	 * @Title auditEditAppoint
//	 * @author nyj
//	 * @date 2023年08月23日 15:47:26
//	 * @Description: 审核员修改预约时间或审核通过或不通过
//	 */
//	public Response auditEditAppoint(String id, String auditStatus, String parkingPlaceId, Date beginDate,
//			Date endDate) {
//		// 权限
//		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
//		String userId = userPrincipal.getUserId();
//		String dataAuth = userPrincipal.getDataAuth();
//		// 根据ID获取预约信息
//		DockCarAppoint dockCarAppoint = daoSupport.find(id, DockCarAppoint.class);
//		if (dockCarAppoint == null) {
//			return Result.fail(ServiceFacade.getMessageSource().getProText("没有找到预约单信息", "default_module"));
//		}
//		String getDictSql = "SELECT CODE, VALUE FROM SY_DICT_VAL WHERE DICT_CODE = ? AND CODE = ? ";
//		// 校验时间是否符合
//		BussCheck.checkBeginTimeAndEndTime(beginDate, endDate);
//		if ("9".equals(auditStatus)) {
//			// 审核不通过
//			if ("1".equals(dockCarAppoint.getStatus())) {
//				// 只有待审核状态才可以拒绝
//				dockCarAppoint.setStatus(auditStatus);
//				dockCarAppoint.setDispatchAuditTime(new Date());
//				dockCarAppoint.setDispatchAuditUser(userId);
//				daoSupport.update(dockCarAppoint);
//				appMsgPushService.addMsg(PushMsgTypeEnum.AUDIT_FAIL.getPushMsgType(), id, true, "1", 0);
//				return Result.success(ServiceFacade.getMessageSource().getProText("已拒绝", "default_module"));
//			} else {
//				return Result.fail(ServiceFacade.getMessageSource().getProText("当前预约单状态非待审核不能进行拒绝操作", "default_module"));
//			}
//		} else if ("2".equals(auditStatus)) {
//			// 审核通过
//			if (!"1".equals(dockCarAppoint.getStatus())) {
//				// 若不是待审核状态则不能再次审核通过了
//				return Result.fail(ServiceFacade.getMessageSource().getProText("当前预约单已经通过审核无需再次通过审核", "default_module"));
//			}
//			// 判断是否要重新判断车位是否可用标识
//			boolean needRejudge = false;
//			// 校验是否修改了车位信息
//			if (parkingPlaceId != null && !parkingPlaceId.equals(dockCarAppoint.getParkingPlaceId())) {
//				needRejudge = true;
//			}
//			// 校验是否修改了预约时间信息
//			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//			String newBeginDateStr = sdf.format(beginDate);
//			String newEndDateStr = sdf.format(endDate);
//			String oldBeginDateStr = sdf.format(dockCarAppoint.getAppointBegin());
//			String oldEndDateStr = sdf.format(dockCarAppoint.getAppointEnd());
//			if (!oldBeginDateStr.equals(newBeginDateStr) || !oldEndDateStr.equals(newEndDateStr)) {
//				needRejudge = true;
//			}
//			// 若需要进行重新判断
//			String msg = ServiceFacade.getMessageSource().getProText("审核成功", "default_module");
//			Date changeBeforeAppointBegin = dockCarAppoint.getAppointBegin();
//			if (needRejudge) {
//				String parkingPlaceName = BussCheck.checkParkingPlace(dataAuth, parkingPlaceId,
//						dockCarAppoint.getAppointType(), beginDate, endDate, dockCarAppoint.getId());
//				// 若没有报错就可以进行修改了
//				dockCarAppoint.setParkingPlaceId(parkingPlaceId);
//				dockCarAppoint.setAppointBegin(beginDate);
//				dockCarAppoint.setAppointEnd(endDate);
//				dockCarAppoint.setParkingPlaceName(parkingPlaceName);
//
//				msg = ServiceFacade.getMessageSource().getProText("修改并审核成功", "default_module");
//			}
//			dockCarAppoint.setStatus(auditStatus);
//			dockCarAppoint.setDispatchAuditTime(new Date());
//			dockCarAppoint.setDispatchAuditUser(userId);
//			daoSupport.update(dockCarAppoint);
//
//			Map logisticsCompanyMap = daoSupport.queryForMap(getDictSql,
//					new Object[] { "LOGISTICS_COMPANY", dockCarAppoint.getLogisticsCompany() });
//			Map<String, Object> map = new HashMap<String, Object>();
//			map.put("appointmentEndTime", newEndDateStr);
//			map.put("appointmentStartTime", newBeginDateStr);
//			map.put("name", dockCarAppoint.getName());
//			map.put("phone", dockCarAppoint.getPhone());
//			map.put("licencePlateNumber", dockCarAppoint.getCarNumber());
//			map.put("visitorCompany", logisticsCompanyMap.get("VALUE"));
//			map.put("orderId", dockCarAppoint.getAppointDocNum());
//			try {
//				HttpUtil.post(DYConstant.DEYE_RESERVATION, JsonKit.toJson(map));
//			} catch (JsonProcessingException e) {
//				e.printStackTrace();
//			}
//
//			appMsgPushService.addMsg(PushMsgTypeEnum.AUDIT_SUCCESS.getPushMsgType(), id, true, "1", 0);
//			appMsgPushService.addMsg(PushMsgTypeEnum.AUDIT_EDIT.getPushMsgType(), id, true, "1",
//					changeBeforeAppointBegin.compareTo(beginDate));
//			return Result.success(msg);
//		} else if (StrKit.isBlank(auditStatus)) {
//			// 若用户没有选择拒绝或者通过，那么只做修改操作
//			// 判断是否要重新判断车位是否可用标识
//			boolean needRejudge = false;
//			// 校验是否修改了车位信息
//			if (parkingPlaceId != null && !parkingPlaceId.equals(dockCarAppoint.getParkingPlaceId())) {
//				needRejudge = true;
//			}
//			// 校验是否修改了预约时间信息
//			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//			String newBeginDateStr = sdf.format(beginDate);
//			String newEndDateStr = sdf.format(endDate);
//			String oldBeginDateStr = sdf.format(dockCarAppoint.getAppointBegin());
//			String oldEndDateStr = sdf.format(dockCarAppoint.getAppointEnd());
//			if (!oldBeginDateStr.equals(newBeginDateStr) || !oldEndDateStr.equals(newEndDateStr)) {
//				needRejudge = true;
//			}
//			// 若需要进行重新判断
//			if (needRejudge) {
//				String parkingPlaceName = BussCheck.checkParkingPlace(dataAuth, parkingPlaceId,
//						dockCarAppoint.getAppointType(), beginDate, endDate, dockCarAppoint.getId());
//				// 若没有报错就可以进行修改了
//				Date changeBeforeAppointBegin = dockCarAppoint.getAppointBegin();
//				dockCarAppoint.setParkingPlaceId(parkingPlaceId);
//				dockCarAppoint.setAppointBegin(beginDate);
//				dockCarAppoint.setAppointEnd(endDate);
//				dockCarAppoint.setParkingPlaceName(parkingPlaceName);
//				daoSupport.update(dockCarAppoint);
//
//				if ("2".equals(dockCarAppoint.getStatus())) {
//					Map logisticsCompanyMap = daoSupport.queryForMap(getDictSql,
//							new Object[] { "LOGISTICS_COMPANY", dockCarAppoint.getLogisticsCompany() });
//					Map<String, Object> map = new HashMap<String, Object>();
//					map.put("appointmentEndTime", newEndDateStr);
//					map.put("appointmentStartTime", newBeginDateStr);
//					map.put("name", dockCarAppoint.getName());
//					map.put("phone", dockCarAppoint.getPhone());
//					map.put("licencePlateNumber", dockCarAppoint.getCarNumber());
//					map.put("visitorCompany", logisticsCompanyMap.get("VALUE"));
//					map.put("orderId", dockCarAppoint.getAppointDocNum());
//					try {
//						HttpUtil.post(DYConstant.DEYE_RESERVATION, JsonKit.toJson(map));
//					} catch (JsonProcessingException e) {
//						e.printStackTrace();
//					}
//				}
//
//				appMsgPushService.addMsg(PushMsgTypeEnum.AUDIT_EDIT.getPushMsgType(), id, true, "1",
//						changeBeforeAppointBegin.compareTo(beginDate));
//				return Result.success(ServiceFacade.getMessageSource().getProText("修改成功", "default_module"));
//			} else {
//				// 没有变动无需修改
//				return Result.success(ServiceFacade.getMessageSource().getProText("修改成功", "default_module"));
//			}
//		} else {
//			// 传入其他状态提示异常
//			return Result.fail(ServiceFacade.getMessageSource().getProText("状态信息异常,请联系管理员", "default_module"));
//		}
//	}

	/**
	 * 门卫出厂确认和进厂确认
	 * 
	 * @param id
	 * @param auditStatus
	 * @Title doorkeeperAuditAppoint
	 * @author nyj
	 * @date 2023年08月23日 17:11:53
	 * @Description: 门卫出厂确认和进厂确认
	 */
	public Response doorkeeperAuditAppoint(String id, String auditStatus) {
		// 权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String userId = userPrincipal.getUserId();
		// 根据ID获取预约信息
		DockCarAppoint dockCarAppoint = daoSupport.find(id, DockCarAppoint.class);
		if (dockCarAppoint == null) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("没有找到预约单信息", "default_module"));
		}
		if ("3".equals(auditStatus)) {
			if ("2".equals(dockCarAppoint.getAuditStatus())) {
				// 判断当前车位是否已经被占用
				String getCarPlaceIsUsedSql = "SELECT COUNT(1) FROM T_DOCK_CAR_APPOINT WHERE STATUS = '3' AND PARKING_PLACE_ID = ?";
				int total = daoSupport.queryForInt(getCarPlaceIsUsedSql, dockCarAppoint.getParkingPlaceId());
				if (total > 0) {
					// 被占用了无法进厂
					return Result.fail(ServiceFacade.getMessageSource().getProText("当前车位已被占用无法进厂", "default_module"));
				}
				// 若门卫选择车辆进厂，且当前预约单状态是待进厂状态，那么进行进厂操作
				Date date = new Date();
				dockCarAppoint.setRealtimeBegin(date);
				dockCarAppoint.setDoorkeeperAuditUser(userId);

				dockCarAppoint.setAuditStatus(auditStatus);
				daoSupport.update(dockCarAppoint);
//				appMsgPushService.addMsg(PushMsgTypeEnum.DOORKEEPER_AUDIT_IN.getPushMsgType(), id, true, "1", 0);
				return Result.success(ServiceFacade.getMessageSource().getProText("已完成进厂确认", "default_module"));
			} else {
				return Result.fail(ServiceFacade.getMessageSource().getProText("当前预约单状态非待进厂无法进行进厂操作", "default_module"));
			}
		} else if ("4".equals(auditStatus)) {
			if ("3".equals(dockCarAppoint.getAuditStatus())) {
				// 若门卫选择车辆出厂，且当前预约单状态是已进厂状态，那么进行出厂操作
				Date date = new Date();
				dockCarAppoint.setRealtimeEnd(date);
				dockCarAppoint.setDoorkeeperAuditUser(userId);
				dockCarAppoint.setAuditStatus(auditStatus);
				daoSupport.update(dockCarAppoint);
//				appMsgPushService.addMsg(PushMsgTypeEnum.DOORKEEPER_AUDIT_OUT.getPushMsgType(), id, true, "1", 0);
				return Result.success(ServiceFacade.getMessageSource().getProText("已完成出厂确认", "default_module"));
			} else {
				return Result.fail(ServiceFacade.getMessageSource().getProText("当前预约单状态非已进厂无法进行出厂操作", "default_module"));
			}
		} else {
			// 传入其他状态提示异常
			return Result.fail(ServiceFacade.getMessageSource().getProText("状态信息异常,请联系管理员", "default_module"));
		}
	}

	/**
	 * 获取预约类型/物流公司
	 * 
	 * @Title getDictBaseInfo
	 * @author nyj
	 * @date 2023年08月23日 17:15:24
	 * @Description: 获取预约类型/物流公司
	 */
	public Response getDictBaseInfo() {
		String getDictSql = "SELECT CODE, VALUE FROM SY_DICT_VAL WHERE DICT_CODE = ?";
		// 获取预约类型
		List<Map<String, Object>> parkingPlaceTypeList = daoSupport.queryForMapList(getDictSql,
				new Object[] { "PARKING_PLACE_TYPE" });
		// 获取物流公司
		List<Map<String, Object>> logisticsCompanyList = daoSupport.queryForMapList(getDictSql,
				new Object[] { "LOGISTICS_COMPANY" });
		Map<String, Object> rsMap = new HashMap<>();
		rsMap.put("PARKING_PLACE_TYPE", MapKeyToUpperCase.upperCaseMapList(parkingPlaceTypeList));
		rsMap.put("LOGISTICS_COMPANY", MapKeyToUpperCase.upperCaseMapList(logisticsCompanyList));
		return Result.success(ServiceFacade.getMessageSource().getProText("基础数据字典信息获取成功", "default_module"), rsMap);
	}

	/**
	 * 获取历史预约记录
	 */
	@Override
	public Response getAppointHistoryList(String searchContent, String openId, String unionId, PagingUtils queryPager) {
		// 数据基础信息权限数据
		Map<String, String> paramsMap = new HashMap<>();
		String getAppointHistoryListSql = " SELECT T1.*, T2.VALUE AS PARKING_PLACE_TYPE_NAME,T3.VALUE AS AUDIT_STATUS_NAME, T4.PARKING_PLACE_NAME AS PARKING_PLACE_NAME_VALUE"
				+ " FROM T_DOCK_CAR_APPOINT T1 "
				+ " LEFT JOIN SY_DICT_VAL T2 ON T2.DICT_CODE = 'PARKING_PLACE_TYPE' AND T2.CODE = T1.APPOINT_TYPE "
				+ " LEFT JOIN SY_DICT_VAL T3 ON T3.DICT_CODE = 'CAR_APPOINT_STATUS' AND T3.CODE = T1.AUDIT_STATUS "
				+ " LEFT JOIN T_DOCK_PARKING_PLACE_BASE T4 ON T4.ID = T1.PARKING_PLACE_ID WHERE  T1.UNION_ID = :unionId ";
		paramsMap.put("unionId", unionId);
		if (StrKit.isNotBlank(searchContent)) {
			// 查询条件 模糊查询
			getAppointHistoryListSql += " AND (" + " T1.APPOINT_DOC_NUM LIKE '%' || :searchContent || '%' OR "
					+ " T1.NAME LIKE '%' || :searchContent || '%' OR "
					+ " T1.PHONE LIKE '%' || :searchContent || '%' OR "
					+ " T1.CAR_NUMBER LIKE '%' || :searchContent || '%' OR "
					+ " T4.PARKING_PLACE_NAME LIKE '%' || :searchContent || '%' OR "
					+ " T3.VALUE LIKE '%' || :searchContent || '%' OR "
					+ " T2.VALUE LIKE '%' || :searchContent || '%' OR "
					+ " T1.REMARKS LIKE '%' || :searchContent || '%' " + " ) ";
			paramsMap.put("searchContent", searchContent);
		}
		getAppointHistoryListSql += " ORDER BY T1.CREATE_TIME DESC";
		queryPager.setSql(getAppointHistoryListSql);
		queryPager.setParaMap(paramsMap);
		List<Map<String, Object>> maps = queryPager.queryInfoList();
		return Result.success(ServiceFacade.getMessageSource().getProText("获取成功", "default_module"),
				MapKeyToUpperCase.upperCaseMapList(maps));
	}

	/**
	 * 取消预约单
	 * 
	 * @param id
	 * @param openId
	 * @param unionId
	 * @param source
	 * @Title cancelCarAppoint
	 * @author nyj
	 * @date 2023年09月01日 13:50:27
	 * @Description: 查看预约记录列表
	 */
	public Response cancelCarAppoint(String id, String openId, String unionId, String dataAuth, String dept,
			String userId) {
		// 根据id获取预约单信息
		DockCarAppoint dockCarAppoint = daoSupport.find(id, DockCarAppoint.class);
		if (dockCarAppoint == null) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("预约单不存在", "default_module"));
		}
		String status = dockCarAppoint.getAuditStatus();
		String appointOpenId = dockCarAppoint.getOpenId();
		String appointUnionId = dockCarAppoint.getUnionId();
		if (StrKit.isNotBlank(openId)) {
			if (!appointOpenId.equals(openId)) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("只能取消当前微信授权用户的预约单", "default_module"));
			}
			if (StrKit.isNotBlank(appointUnionId) && !appointUnionId.equals(unionId)) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("只能取消当前微信授权用户的预约单", "default_module"));
			}
		}
		if ("1".equals(status) || "2".equals(status)) {
			dockCarAppoint.setAuditStatus("6");
			dockCarAppoint.setDataAuth(dataAuth);
			dockCarAppoint.setDeptId(dept);
			dockCarAppoint.setEditUser(userId);
			dockCarAppoint.setEditTime(new Date());
			daoSupport.update(dockCarAppoint);
			// 给用户发送取消信息
//			try {
//				appMsgPushService.addMsg(PushMsgTypeEnum.AUDIT_CANCEL.getPushMsgType(), id, true, "1", 0);
//			} catch (Exception ex) {
//				ex.printStackTrace();
//				LOGGER.error("给用户发送取消信息失败! CarAppointService");
//			}
//			if (!"1".equals(source)) {
//				// TODO...若为用户取消 给某个权限下用户发系统消息
//			}
			return Result.success(ServiceFacade.getMessageSource().getProText("预约单取消成功", "default_module"));
		} else {
			// 预约单状态不对 不能取消
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("当前预约单状态无法取消", "default_module"));
		}
	}

//	/**
//	 * 检测预约单过期
//	 * 
//	 * @Title checkCarAppointExpire
//	 * @author nyj
//	 * @date 2023年09月01日 16:42:07
//	 * @Description: 检测预约单过期
//	 */
//	public void checkCarAppointExpire() {
//		// 更新所有预约单状态
//		Map<String, String> wxBaseInfoMap = WXUtils.getDataAuthIdAndDeptIdAndUserId();
//		String carAppointExpireH = wxBaseInfoMap.get("CAR_APPOINT_EXPIRE_H");
//		if (StrKit.isBlank(carAppointExpireH)) {
//			// 若没有参数则就不执行
//			return;
//		}
//		try {
//			int expireH = Integer.parseInt(carAppointExpireH);
//			if (expireH < 0) {
//				// 小于0 不执行
//				return;
//			}
//			int minutes = expireH * 60;
//			String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
//			String updateStr = "";
//			if (dbtype.equals("pg")) {
//				updateStr = "UPDATE T_DOCK_CAR_APPOINT SET STATUS = '5' where APPOINT_END <= current_timestamp - interval '"
//						+ minutes + " minutes'  AND STATUS IN ('1', '2')";
//			} else {
//				updateStr = "UPDATE T_DOCK_CAR_APPOINT SET STATUS = '5' WHERE APPOINT_END  <= to_date(trunc(sysdate, 'mi') - "
//						+ minutes + " / (24 * 60)) AND STATUS IN ('1', '2')";
//			}
//			daoSupport.executeSQL(updateStr);
//		} catch (Exception ex) {
//			ex.printStackTrace();
//			LOGGER.error("检测预约单过期异常!CarAppointService.java -> checkCarAppointExpire." + ex.getMessage());
//		}
//	}

	/**
	 * 修改预约单状态
	 * 
	 * @param id
	 * @param status
	 * @Title editCarAppoint
	 * @author nyj
	 * @date 2023年09月01日 17:30:53
	 * @Description: 修改预约单状态
	 */
	public Response editCarAppoint(String appointDocNum, String status) {
		try {
			String sql = "SELECT * FROM T_DOCK_CAR_APPOINT WHERE APPOINT_DOC_NUM = ? ";
			DockCarAppoint dockCarAppoint = daoSupport.queryForBean(sql, new Object[] { appointDocNum },
					DockCarAppoint.class);
			if (dockCarAppoint == null) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("未找到对应预约单", "default_module"));
			}
			// 原始状态校验，只有待进厂才能改成已进场。只有待出厂才能改成已出厂
			String beforeStatus = dockCarAppoint.getAuditStatus();
			if ("3".equals(status)) {
				if (!"2".equals(beforeStatus)) {
					return Result.fail(ServiceFacade.getMessageSource().getProText("原预约单状态为待进场状态才能更新为已进厂", "default_module"));
				}
			} else if ("4".equals(status)) {
				if (!"3".equals(beforeStatus)) {
					return Result.fail(ServiceFacade.getMessageSource().getProText("原预约单状态为待出厂状态才能更新为已出厂", "default_module"));
				}
			}

			dockCarAppoint.setAuditStatus(status);
			daoSupport.update(dockCarAppoint);
			// TODO... 记录日志
			return Result.success(ServiceFacade.getMessageSource().getProText("修改成功", "default_module"));
		} catch (Exception ex) {
			BussLogger.productInfo(this.getClass(),
					"修改预约单状态异常!CarAppointService.java -> editCarAppoint." + ex.getMessage());
			return Result.fail(ServiceFacade.getMessageSource().getProText("修改预约单状态异常", "default_module"));
		}
	}

	/**
	 * 用于判断车辆是否可以进场
	 * 
	 * @param id
	 * @param status
	 * @Title judgeAppointEnter
	 * @author yhp
	 * @date 2023年09月01日 17:30:53
	 * @Description: 用于判断车辆是否可以进场
	 */
	public Response judgeAppointEnter(String appointDocNum) {
		try {
			String sql = "SELECT * FROM T_DOCK_CAR_APPOINT WHERE APPOINT_DOC_NUM = ? ";
			DockCarAppoint dockCarAppoint = daoSupport.queryForBean(sql, new Object[] { appointDocNum },
					DockCarAppoint.class);
			if (dockCarAppoint == null) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("未找到对应预约单", "default_module"));
			}
			if (!"2".equals(dockCarAppoint.getAuditStatus())) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("只有待进场的状态才可以进场", "default_module"));
			}
			Date nowTime = new Date();
			// 当前时间是否处于预约单时间内
			if (nowTime.compareTo(dockCarAppoint.getAppointBegin()) < 0
					|| nowTime.compareTo(dockCarAppoint.getAppointEnd()) > 0) {
				String beginStr = DateKit.formatDateTime(dockCarAppoint.getAppointBegin());
				String endStr = DateKit.formatDateTime(dockCarAppoint.getAppointEnd());
				return Result.fail("当前时间不在预约时间段(" + beginStr + "~" + endStr + ")内");
			}
			// 车位上是否已经有车
			String getAppointSql = "SELECT count(1) FROM T_DOCK_CAR_APPOINT WHERE PARKING_PLACE_ID = ? "
					+ " AND STATUS = '3' ";
			int total = daoSupport.queryForInt(getAppointSql, new Object[] { dockCarAppoint.getParkingPlaceId() });
			if (total > 0) {
				return Result.success("当前车位已被占用");
			}

			return Result.success(ServiceFacade.getMessageSource().getProText("可以进场", "default_module"));
		} catch (Exception ex) {
			BussLogger.productInfo(this.getClass(),
					"修改预约单状态异常!CarAppointService.java -> judgeAppointEnter." + ex.getMessage());
			return Result.fail(ServiceFacade.getMessageSource().getProText("接口异常", "default_module"));
		}
	}

	/**
	 * 获取预约单信息
	 * 
	 * @param ids
	 * @param status
	 * @param createDateStr
	 * @Title getCarAppointList
	 * @author hqj
	 * @date 2024年1月2日16:32:10
	 * @Description: 获取预约单信息
	 */
	public Object getCarAppointList(String ids, String status, String createDateStr) {
		String getCarAppointListSql = " SELECT T1.*, T2.VALUE AS PARKING_PLACE_TYPE_NAME, T4.PARKING_PLACE_NAME_VALUE "
				+ " FROM T_DOCK_CAR_APPOINT T1 "
				+ " LEFT JOIN SY_DICT_VAL T2 ON T2.DICT_CODE = 'PARKING_PLACE_TYPE' AND T2.CODE = T1.APPOINT_TYPE "
				+ " LEFT JOIN T_DOCK_PARKING_PLACE_BASE T4 ON T4.ID = T1.PARKING_PLACE_ID " + " WHERE 1 = 1 ";
		Map<String, String> paramsMap = new HashMap<>();
		if (StrKit.isNotBlank(ids)) {
			String[] split = ids.split(",");
			String joinStrIds = ArrayKit.join(split, "','");
			getCarAppointListSql += " AND T1.ID IN ('" + joinStrIds + "') ";
		}
		if (StrKit.isNotBlank(status)) {
			paramsMap.put("status", status);
			getCarAppointListSql += " AND T1.STATUS = :status ";
		}
		if (StrKit.isNotBlank(createDateStr)) {
			paramsMap.put("createDateStr", createDateStr);
			getCarAppointListSql += " AND T1.CREATE_TIME >= TO_DATE(:createDateStr,'yyyy-MM-dd hh24:mi:ss') ";
		}
		getCarAppointListSql += " ORDER BY T1.CREATE_TIME ASE ";
		Pager pager = new Pager();
		pager.setLimit(0);
		pager.setPageNo(500);
		PagingResult<Map<String, Object>> mapPagingResult = daoSupport.pageForMapList(getCarAppointListSql, pager,
				paramsMap);
		return Result.success(ServiceFacade.getMessageSource().getProText("获取成功", "default_module"), mapPagingResult.getItems());
	}

	@Override
	public Object syncWechatTemplate() {

		String templateList = WeChatRequestUtil.getTemplateList();

		JSONObject jo = new JSONObject(templateList);
		String errCode = jo.optString("errcode");
		if ("0".equals(errCode)) {
			JSONArray ja = jo.optJSONArray("data");
			if (null != ja) {
				AppToolService appToolService = ServiceFacade.getAppToolService();
				UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
				String dataAuth = userPrincipal.getDataAuth();
				List<DockMessageTemplateBase> insertBaseList = new ArrayList<DockMessageTemplateBase>();
				List<DockMessageTemplateBase> updateBaseList = new ArrayList<DockMessageTemplateBase>();
				List<DockMessageTemplateDetail> insertDtList = new ArrayList<DockMessageTemplateDetail>();
				List<DockMessageTemplateDetail> delList = new ArrayList<DockMessageTemplateDetail>();
				List<String> baseIdList = new ArrayList<String>();
				for (int i = 0; i < ja.length(); i++) {
					JSONObject tmpJo = ja.getJSONObject(i);
					String tmplId = tmpJo.getString("priTmplId");

					String title = tmpJo.getString("title");
					String content = tmpJo.getString("content");
					String type = tmpJo.optString("type");
					DockMessageTemplateBase dockMessageTemplateBase = dockCarAppointDao
							.getDockMessageTemplateBase(tmplId, dataAuth);
					if (null == dockMessageTemplateBase) {
						dockMessageTemplateBase = new DockMessageTemplateBase();
						appToolService.addSysDefCol(dockMessageTemplateBase, userPrincipal);
						dockMessageTemplateBase.setId(IdKit.fastSimpleUUID());
						dockMessageTemplateBase.setAppTemplateContent(content);
						dockMessageTemplateBase.setAppTemplateTitle(title);
						dockMessageTemplateBase.setAppTemplateType(type);
						dockMessageTemplateBase.setAppTemplateId(tmplId);
						insertBaseList.add(dockMessageTemplateBase);
					} else {
						baseIdList.add(dockMessageTemplateBase.getId());
						dockMessageTemplateBase.setAppTemplateContent(content);
						dockMessageTemplateBase.setAppTemplateTitle(title);
						dockMessageTemplateBase.setAppTemplateType(type);
						dockMessageTemplateBase.setAppTemplateId(tmplId);
						updateBaseList.add(dockMessageTemplateBase);
					}

					List<String> analysisTmplContents = analysisTmplContent(content);
					List<String> analysisContents = analysisTmplContent(dockMessageTemplateBase.getTemplateContent());
					List<DockMessageTemplateDetail> dockMessageTemplateDetails = dockCarAppointDao
							.getDockMessageTemplateDetail(dockMessageTemplateBase.getId(), "1", dataAuth);
					for (int j = 0; j < analysisTmplContents.size(); j++) {
						String tmplContent = analysisTmplContents.get(j);
						DockMessageTemplateDetail dockMessageTemplateDetail = getDockMessageTemplateDetail(
								dockMessageTemplateDetails, tmplContent);
						if (null == dockMessageTemplateDetail) {
							dockMessageTemplateDetail = new DockMessageTemplateDetail();
							appToolService.addSysDefCol(dockMessageTemplateDetail, userPrincipal);
							dockMessageTemplateDetail.setTemplateKey(tmplContent);
							dockMessageTemplateDetail.setTemplateBaseId(dockMessageTemplateBase.getId());
							dockMessageTemplateDetail.setId(IdKit.fastSimpleUUID());
							dockMessageTemplateDetail.setKetType("1");
							insertDtList.add(dockMessageTemplateDetail);
						}
					}
					// 过滤被小程序内部模板使用到的Key
					for (String contentStr : analysisContents) {
						getDockMessageTemplateDetail(dockMessageTemplateDetails, contentStr);
					}
					delList.addAll(dockMessageTemplateDetails);
				}
				dockCarAppointDao.deleteTmplInfo(baseIdList);
				daoSupport.insertBatch(insertBaseList);
				daoSupport.insertBatch(insertDtList);
				daoSupport.updateBatch(updateBaseList);
				if (delList.size() > 0) {
					daoSupport.delete(delList.toArray());
				}
			}
			return Result.success();
		} else {
			return Result.fail(ServiceFacade.getMessageSource().getProText("微信服务请求异常：", "default_module") + templateList);
		}

	}

	private DockMessageTemplateDetail getDockMessageTemplateDetail(
			List<DockMessageTemplateDetail> dockMessageTemplateDetails, String tmplContent) {
		for (int i = 0; i < dockMessageTemplateDetails.size(); i++) {
			DockMessageTemplateDetail dockMessageTemplateDetail = dockMessageTemplateDetails.get(i);
			if (tmplContent.equals(dockMessageTemplateDetail.getTemplateKey())) {
				dockMessageTemplateDetails.remove(i);
				return dockMessageTemplateDetail;
			}
		}
		return null;
	}

	@Override
	public List<String> analysisTmplContent(String content) {
		List<String> resultList = new ArrayList<String>();
		if (StrKit.isBlank(content)) {
			return resultList;
		}
		String pattern = "\\{\\{(.*?)\\}\\}";
		Pattern regex = Pattern.compile(pattern);
		Matcher matcher = regex.matcher(content);

		while (matcher.find()) {
			String match = matcher.group(1);
			resultList.add(match);
		}
		return resultList;
	}

	/**
	 * 获取公告消息列表
	 * 
	 * @param readStatus
	 * @param msgType
	 * @param openId
	 * @param unionId
	 * @param queryPager
	 * @param source
	 * @title getMessageList
	 * @author nyj
	 * @date 2023年08月28日 14:37:38
	 * @Description: 新增通知公告信息
	 */
	@Override
	public Response getMessageList(String readStatus, String unionId, PagingUtils queryPager) {
		// 数据基础信息权限数据
		Map<String, String> paramsMap = new HashMap<>();
		String getMsgListSql = "SELECT TO_CHAR(T1.CREATE_TIME,'yyyy-MM-dd HH24:MI:SS') AS CREATE_TIME_STR, T1.ID, T1.IS_READ, T1.CONTENT,T1.TITLE,T1.APPOINT_PEOPLE "
				+ " FROM T_DOCK_MESSAGE T1 " + " WHERE T1.UNION_ID = :unionId  ";
		paramsMap.put("unionId", unionId);
		if (StrKit.isNotBlank(readStatus)) {
			getMsgListSql += " AND T1.READ_STATUS = :readStatus ";
			paramsMap.put("readStatus", readStatus);
		}
		getMsgListSql += " ORDER BY T1.CREATE_TIME DESC";
		queryPager.setSql(getMsgListSql);
		queryPager.setParaMap(paramsMap);
		List<Map<String, Object>> maps = queryPager.queryInfoList();
		return Result.success(ServiceFacade.getMessageSource().getProText("获取成功", "default_module"),
				MapKeyToUpperCase.upperCaseMapList(maps));
	}

	@Override
	public void updateParkingPlaceStatus(String id, String status) {
		DockParkingPlaceBase dockParkingPlaceBase = new DockParkingPlaceBase();
		dockParkingPlaceBase.setId(id);
		dockParkingPlaceBase.setParkingPlaceStatus(status);
//		String updateSql = "UPDATE T_DOCK_PARKING_PLACE_BASE SET PARKING_PLACE_STATUS = ? WHERE ID = ?";
		daoSupport.update(dockParkingPlaceBase, true);
	}

	@Override
	public boolean parkingPlaceIsUsed(String parkingPlaceId) {
		boolean res = false;
		String getCarPlaceIsUsedSql = "SELECT COUNT(1) FROM T_DOCK_CAR_APPOINT WHERE AUDIT_STATUS = '3' AND PARKING_PLACE_ID = ?";
		// 判断当前车位是否被占用
		int total = daoSupport.queryForInt(getCarPlaceIsUsedSql, parkingPlaceId);
		if (total > 0) {
			// 说明被占用
			res = true;
		}
		return res;
	}
	@Override
	// 
	public boolean checkParkingPlaceAppointmentInfo(String id) {
		// 校验当前月台是否还有待进厂,待出厂的单据
		 IWrapper<DockCarAppoint> dockCarAppointWrapper = WrapperBuilder.create(DockCarAppoint.class);
		 dockCarAppointWrapper.eq(DockCarAppoint::getParkingPlaceId, id);
		 boolean isExist = daoSupport.queryForBeanList(dockCarAppointWrapper).stream()
				    .anyMatch(dockCarAppoint -> "2".equals(dockCarAppoint.getAuditStatus()) || "3".equals(dockCarAppoint.getAuditStatus()));
		 return isExist;
	}

}
