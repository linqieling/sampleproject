
package moredev.dockmanagement.messagmenotice.sched.task.jobx;

import java.util.Calendar;
import java.util.List;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.DateKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import moredev.dockmanagement.business.model.entity.DockCarAppoint;
import moredev.dockmanagement.business.model.entity.DockMessage;
import moredev.dockmanagement.mobileterminal.service.MessagePushService;

/**
 *
 * @author 黄琦杰 2024-01-03
 */
public class ReservationNotice implements Job {
	/**
	 * ExecutionWorkContext 任务执行上下文 Map<String,Object> params 传人参数 Object result
	 * 返回内容
	 */
	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
		DateTime yesterday = DateKit.yesterday();
		DateTime tomorrow = DateKit.tomorrow();
		Calendar calendar = DateKit.calendar();
		calendar.add(Calendar.MINUTE, 30);
		String before = DateKit.format(calendar.getTime(), DatePattern.NORM_DATETIME_MINUTE_PATTERN);
		Calendar calendar1 = DateKit.calendar();
		calendar1.add(Calendar.MINUTE, -30);
		String after = DateKit.format(calendar1.getTime(), DatePattern.NORM_DATETIME_MINUTE_PATTERN);
		MessagePushService messagePushService = new MessagePushService();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<DockCarAppoint> qWrapper = WrapperBuilder.create(DockCarAppoint.class);
		// 查询获取预约时间大于昨天小于明天且状态为待进场的所有单据
		qWrapper.lt(DockCarAppoint::getAppointBegin, tomorrow).gt(DockCarAppoint::getAppointBegin, yesterday)
				.eq(DockCarAppoint::getAuditStatus, "2");
		List<DockCarAppoint> dockCarAppointList = daoSupport.findAll(qWrapper);
		for (DockCarAppoint dockCarAppoint : dockCarAppointList) {
			String begin = DateKit.format(dockCarAppoint.getAppointBegin(), DatePattern.NORM_DATETIME_MINUTE_PATTERN);
			// 当前时间加30分与预约时间相同时，推送预约提醒
			try {
				if (before.equals(begin) && !isPush(dockCarAppoint.getId(), "5")) {
					messagePushService.pushMessage(dockCarAppoint.getId(), "5");
				}
				if (after.equals(begin) && !isPush(dockCarAppoint.getId(), "6")) {
					messagePushService.pushMessage(dockCarAppoint.getId(), "6");
				}
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
//			DateKit.minute(date)
		}
	}

	public boolean isPush(String id, String status) {
		boolean res = false;
		IWrapper<DockMessage> qWrapper = WrapperBuilder.create(DockMessage.class);
		qWrapper.eq(DockMessage::getAppointId, id).eq(DockMessage::getPushNode, status);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<DockMessage> dockMessageList = daoSupport.findAll(qWrapper);
		if (null != dockMessageList && dockMessageList.size() > 0) {
			res = true;
		}
		return res;
	}

	public static void main(String[] args) {
		System.out.println(DateKit.format(DateKit.currentTime(), DatePattern.NORM_DATETIME_MINUTE_PATTERN));
		Calendar calendar = DateKit.calendar();
		calendar.add(Calendar.MINUTE, 30);
		String before = DateKit.format(calendar.getTime(), DatePattern.NORM_DATETIME_MINUTE_PATTERN);
		System.out.println(before);
	}
}
