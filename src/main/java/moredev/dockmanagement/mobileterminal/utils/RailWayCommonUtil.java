package moredev.dockmanagement.mobileterminal.utils;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.json.JSONObject;

import com.more.fw.api.dict.DictSource;
import com.more.fw.api.dict.model.DictData;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.dockmanagement.baseinfo.model.entity.DockMessageTemplateBase;
import moredev.dockmanagement.baseinfo.model.entity.DockParkingPlaceBase;
import moredev.dockmanagement.business.model.entity.DockCarAppoint;
import moredev.dockmanagement.business.service.impl.DockCarAppointServiceImpl;
import moredev.dockmanagement.mobileterminal.service.MessagePushService;

/**
 * @Description:月台管理模块通用功能工具类
 * @version 1.0
 * @author hqj
 * @date 2023年12月21日 下午3:22:22
 */
public class RailWayCommonUtil {
	/**
	 * 
	 * @Description: 将传入的字典的转换为key/val形式的map数组
	 * @author hqj
	 * @date 2024年1月25日 上午10:29:24
	 * @param dictCode
	 * @param module
	 * @return
	 */
	public List<Map<String, String>> getDictDataMapList(String dictCode, String module) {
		DictSource dictSource = ServiceFacade.getDictSource();
		List<DictData> productDictData = dictSource.getProductDictData(dictCode, module);
		
		List<Map<String, String>> resList = productDictData.stream()
			    .map(dictData -> {
			        Map<String, String> tmpMap = new HashMap<>();
			        tmpMap.put("key", dictData.getCode());
			        tmpMap.put("value", dictData.getValue());
			        return tmpMap;
			    })
			    .collect(Collectors.toList());
		return resList;
	}

	/**
	 * 
	 * @Description: 校验单据时间是否存在重叠
	 * @author hqj
	 * @date 2024年1月25日 上午10:41:58
	 * @param dockCarAppoints
	 * @param appointBegin
	 * @param appointEnd
	 * @param id
	 * @return
	 */
	public List<DockCarAppoint> checkDockCarAppoints(List<DockCarAppoint> dockCarAppoints, Date appointBegin,
			Date appointEnd, String id) {
		List<DockCarAppoint> result = new ArrayList<DockCarAppoint>();
		if (null == dockCarAppoints || dockCarAppoints.size() == 0) {

		} else {
			for (DockCarAppoint dockCarAppoint : dockCarAppoints) {
				if (StrKit.isNotBlank(id) && id.equals(dockCarAppoint.getId())) {
					continue;
				}
				String auditStatus = dockCarAppoint.getAuditStatus();
				Date tmpBegin = dockCarAppoint.getAppointBegin();
				Date tmpend = dockCarAppoint.getAppointEnd();
				Date realtimeBegin = dockCarAppoint.getRealtimeBegin();
				// 待进场 即审核通过的单据 根据预约时间是否交叉判断
				if ("2".equals(auditStatus)) {
					if(checkDateIntersect(tmpBegin,tmpend,appointBegin,appointEnd)) {
						result.add(dockCarAppoint);
					}
				} else if ("3".equals(auditStatus)) {
					// 待出厂 按进厂时间与预约结束时间计算 （存在逻辑问题 ，如果进厂时间晚于预约结束时间 如何处理）
					if (checkDateIntersect(realtimeBegin, tmpend, appointBegin, appointEnd)) {
						result.add(dockCarAppoint);
					}
				}
			}
		}
		return result;
	}

	/**
	 * 
	 * @Description: 校验传入时间是否存在重叠
	 * @author hqj
	 * @date 2024年1月25日 上午10:42:50
	 * @param tmpBegin
	 * @param tmpend
	 * @param appointBegin
	 * @param appointEnd
	 * @return
	 */
	private boolean checkDateIntersect(Date tmpBegin, Date tmpend, Date appointBegin, Date appointEnd) {
		boolean result = false;
		// 开始时间被包含 判定交叉
		if (DateKit.compare(appointBegin, tmpBegin) <= 0 && DateKit.compare(appointEnd, tmpBegin) >= 0) {
			result = true;
		}
		// 结束时间被包含 判定交叉
		if (DateKit.compare(appointBegin, tmpend) <= 0 && DateKit.compare(appointEnd, tmpend) >= 0) {
			result = true;
		}
			return result;
	}
	
	/**
	 * 
	 * @Description:根据传入单据体判断是否存在重叠的时间，存在则返回true 不存在返回false
	 * @author hqj
	 * @date 2024年1月25日 上午10:44:06
	 * @param dockCarAppoint
	 * @return
	 */
	public boolean checkDateIntersect(DockCarAppoint dockCarAppoint) {
		boolean result = false;
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<String> statusList = new ArrayList<String>();
		statusList.add("2");
		statusList.add("3");
		String sql = "SELECT * FROM T_DOCK_CAR_APPOINT T WHERE T.PARKING_PLACE_ID = ? AND T.AUDIT_STATUS IN ('"
				+ StrKit.join("','", statusList.toArray()) + "')";
//		IWrapper<DockCarAppoint> qWrapper = WrapperBuilder.create(DockCarAppoint.class);
//		qWrapper.eq(DockCarAppoint::getParkingPlaceId, dockCarAppoint.getParkingPlaceId())
//				.in(DockCarAppoint::getAuditStatus, statusList);
		List<DockCarAppoint> dockCarAppoints = daoSupport.queryForBeanList(sql,
				new Object[] { dockCarAppoint.getParkingPlaceId() }, DockCarAppoint.class);
		RailWayCommonUtil rwcu = new RailWayCommonUtil();
		List<DockCarAppoint> finalAppoints = rwcu.checkDockCarAppoints(dockCarAppoints,
				dockCarAppoint.getAppointBegin(), dockCarAppoint.getAppointEnd(), dockCarAppoint.getId());
		if (null != finalAppoints && finalAppoints.size() > 0) {
			result = true;
		}
		return result;

	}

	/**
	 * 
	 * @Description: 获取字段的数据库名称 与值的Map映射
	 * @author hqj
	 * @date 2024年1月25日 上午10:48:20
	 * @param dockCarAppoint
	 * @return
	 * @throws IllegalArgumentException
	 * @throws IllegalAccessException
	 */
	public static Map<String, Object> getFieldMap(DockCarAppoint dockCarAppoint)
			throws IllegalArgumentException, IllegalAccessException {
		Map<String, Object> res = new HashMap<String, Object>();
		Field[] declaredFields = dockCarAppoint.getClass().getDeclaredFields();
		for (Field field : declaredFields) {
			field.setAccessible(true);
			Column column = field.getAnnotation(Column.class);
			if (null == column) {
				continue;
			}
			String dbName = column.name();
			Object fieldValObj = field.get(dockCarAppoint);
			res.put(dbName, fieldValObj);
		}
		return res;
	}

	/**
	 * @Description:预约单据保存方法
	 * @author hqj
	 * @date 2024年1月25日 上午11:01:01
	 * @param jo
	 * @return
	 */
	public Object dockCarAppointSave(JSONObject jo) {
		try {
			DockCarAppoint dockCarAppoint = JsonKit.fromJsonI18n(jo.toString(), DockCarAppoint.class);
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			String dataAuth = dockCarAppoint.getDataAuth();
			if (StrKit.isBlank(dataAuth)) {
				UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
				if (null != userPrincipal) {
					dataAuth = userPrincipal.getDataAuth();
					dockCarAppoint.setDataAuth(dataAuth);
				}
			}
			// 校验车位状态
			if (checkParkingPlaceStatus(dockCarAppoint.getParkingPlaceId())) {
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("当前车位已不为启用状态，禁止预约！", "default_module"));
			}
			if (DateKit.compare(dockCarAppoint.getAppointBegin(), dockCarAppoint.getAppointEnd()) > 0) {
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("预约结束时间不能早于预约开始时间", "default_module"));
			}
			 if (DateKit.compare(dockCarAppoint.getAppointBegin(), dockCarAppoint.getAppointEnd()) ==0) {
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("预约开始时间不能等于预约结束时间", "default_module"));
			}
			 LocalDateTime currentDateTime = LocalDateTime.now();
			  LocalDateTime appointBegin= dockCarAppoint.getAppointBegin().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
			  LocalDateTime appointend= dockCarAppoint.getAppointEnd().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
			  if (appointBegin.isBefore(currentDateTime) ||appointend.isBefore(currentDateTime)) {
				  return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("预约开始时间或预约结束时间不能早于当前时间", "default_module"));
			  }
			if (checkDateIntersect(dockCarAppoint)) {
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("预约时间校验失败，存在与当前时间交叉的预约时间！", "default_module"));
			} else {
				DockCarAppointServiceImpl dockCarAppointServiceImpl = new DockCarAppointServiceImpl();
				String appointType = dockCarAppoint.getAppointType();
				String typeStr = "";
				if ("1".equals(appointType)) {
					typeStr = "FH";
				} else {
					typeStr = "SH";
				}
				String generateDocNum = dockCarAppointServiceImpl.generateDocNum(typeStr, dataAuth,
						dockCarAppoint.getAppointType());
				dockCarAppoint.setAppointDocNum(generateDocNum);
				// 通过校验保存数据
				daoSupport.insert(dockCarAppoint);
				MessagePushService messagePushService = new MessagePushService();
				messagePushService.pushMessage(dockCarAppoint.getId(), "1");
				return Result.success();
			}
			}
		 catch (Exception e) {
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),e.toString());
		}
	}

	public Object getPackingPlaceList(JSONObject jo, String dataAuth) {
		String parkingPlaceType = jo.optString("placeType");
		String selectSql = "SELECT ID AS KEY,PARKING_PLACE_NAME AS VALUE FROM T_DOCK_PARKING_PLACE_BASE WHERE PARKING_PLACE_STATUS = ? AND DATA_AUTH = ? AND PARKING_PLACE_TYPE =?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map<String, Object>> res = daoSupport.queryForMapList(selectSql,
				new Object[] { "1", dataAuth, parkingPlaceType });
		List<Map<String, Object>> resList = daoSupport.convertMapKey(res, MapKeyCaseType.LOWER);
		return Result.success(resList);
	}

	public Object getTmplList() {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<DockMessageTemplateBase> dockMessageTemplateBases = daoSupport.findAll(DockMessageTemplateBase.class);
		// 存在多组织机构，将数据结构返回改为set，去重处理
		Set<String> tmplIdList = new HashSet<String>();
		for (DockMessageTemplateBase dockMessageTemplateBase : dockMessageTemplateBases) {
			tmplIdList.add(dockMessageTemplateBase.getAppTemplateId());
		}
		return Result.success(tmplIdList);
	}

	public boolean checkParkingPlaceStatus(String parkingPlaceId) {
		boolean res = true;
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		DockParkingPlaceBase dockParkingPlaceBase = daoSupport.find(parkingPlaceId, DockParkingPlaceBase.class);
		// 车位不为空且状态为启用时返回false
		if (null != dockParkingPlaceBase && "1".equals(dockParkingPlaceBase.getParkingPlaceStatus())) {
			res = false;
		}

		return res;
	}
}

