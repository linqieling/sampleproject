package moredev.dockmanagement.business.service;

import java.util.Date;
import java.util.List;

import com.more.fw.api.result.Response;
import com.more.fw.sdk.mvc.service.BaseService;

import moredev.common.cls.commonmode.PagingUtils;
import moredev.dockmanagement.business.model.entity.DockCarAppoint;

/**
 * 描述：车辆预约表Service接口
 *
 * @author hqj
 * 2023-12-21
 */
public interface DockCarAppointService extends BaseService<DockCarAppoint> {

	Object getAppointHistoryList(String searchContent, String openId, String unionId, PagingUtils queryPager);

	Object syncWechatTemplate();

	List<String> analysisTmplContent(String content);

	Response getMessageList(String readStatus, String unionId, PagingUtils queryPager);

	void updateParkingPlaceStatus(String id, String status);

	Response getCarAppointList(Date date, String dataAuth);
	boolean checkParkingPlaceAppointmentInfo(String id);
	boolean parkingPlaceIsUsed(String parkingPlaceId);

}