
package moredev.wmsinfo.wmsmanage.stockmanagement.sched.task.jobx;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.timer.ExecutionWorkContext;
import com.more.fw.api.timer.Job;
import com.more.fw.api.timer.JobExecutionException;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.materialinfo.BussMaterialInfo;

import moredev.wmsinfo.msdmanagement.model.entity.WmsMsdInfo;

public class MsdBakeEndTrig implements Job {
	private static final Logger LOGGER = LoggerFactory.getLogger(BussMaterialInfo.class);

	/**
	 * ExecutionWorkContext 任务执行上下文 Map<String,Object> params 传人参数 Object result
	 * 返回内容
	 */
	@Override
	public void execute(ExecutionWorkContext context) throws JobExecutionException {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WmsMsdInfo> queryWrapper = WrapperBuilder.create(WmsMsdInfo.class);
		queryWrapper.eq(WmsMsdInfo::getStatus, "3");
		List<WmsMsdInfo> wmsMsdInfoList = daoSupport.queryForBeanList(queryWrapper);
		List<String> idList = new ArrayList<String>();
		for (int i = 0; i < wmsMsdInfoList.size(); i++) {
			WmsMsdInfo tempWmsMsdInfo = wmsMsdInfoList.get(i);
			Date bakeTime = tempWmsMsdInfo.getBakeTime();
			BigDecimal bakeTiming = tempWmsMsdInfo.getBakeTiming();
			if (null == bakeTiming) {
				continue;
			}
			Calendar calendar = DateKit.calendar();
			BigDecimal[] divideAndRemainder = bakeTiming.divideAndRemainder(new BigDecimal(1));
			calendar.add(Calendar.HOUR, -divideAndRemainder[0].intValue());
			calendar.add(Calendar.MILLISECOND,
					-divideAndRemainder[1].multiply(new BigDecimal(60 * 60 * 1000)).intValue());
			int compare = DateKit.compare(bakeTime, calendar.getTime());
			if (compare <= 0) {
				idList.add(tempWmsMsdInfo.getId());
			}
		}
		List<Object[]> paramsList = new ArrayList<Object[]>();
		for (int i = 0; i < idList.size(); i++) {
			String id = idList.get(i);
			String SelectSql = "SELECT T2.SING_EXPOSURE_TIME,T.BAKE_TOTAL,T.BAKE_TIMING FROM T_WMS_MSD_INFO T LEFT JOIN T_WMS_MSD_RULE T1 ON T.RULE_ID = T1.ID LEFT JOIN T_WMS_MSD_LEVEL T2 ON T1.MSD_LEVEL = T2.MSD_LEVEL AND T1.DATA_AUTH = T2.DATA_AUTH WHERE T.ID = ?";
			Map<String, Object> map = daoSupport.queryForMap(SelectSql, new Object[] { id });
			List<Object> paramList = new ArrayList<Object>();
			if (null != map) {
				Object tempObj = map.getOrDefault("SING_EXPOSURE_TIME", "");
				Object tempTotal = map.get("BAKE_TOTAL");
				Object tempTiming = map.get("BAKE_TIMING");
				if (StrKit.isNotBlank(tempObj)) {
					int intValue = new BigDecimal(tempObj.toString()).multiply(new BigDecimal(60 * 60 * 1000)).intValue();
					Calendar calendar = DateKit.calendar();
					calendar.add(Calendar.MILLISECOND, intValue);
					paramList.add(calendar.getTime());
				} else {
					paramList.add(DateKit.calendar().getTime());
				}
				if (StrKit.isNotBlank(tempTotal)) {
					BigDecimal bakeTotal = (BigDecimal) tempTotal;
					BigDecimal bakeTiming = (BigDecimal) tempTiming;
					paramList.add(bakeTotal.add(bakeTiming));
				} else {
					paramList.add(new BigDecimal(0));
				}
			}
			paramList.add("1");
			paramList.add(new Date());
			paramList.add(0);
			paramList.add(id);
			paramsList.add(paramList.toArray());
		}
		
		String updateSql = "UPDATE T_WMS_MSD_INFO SET EXPIRE_TIME =? ,BAKE_TOTAL =?, STATUS=?,EXPOSURE_TIME=?,SINGLE_EXPOSURE_TOTAL=? WHERE ID =?";
		if (paramsList.size() > 0) {
			daoSupport.executeBatch(updateSql, paramsList);
		}
//		if (idList.size() > 0) {
//			queryWrapper.in(WmsMsdInfo::getId, idList);
//			WmsMsdInfo wmsMsdInfo = new WmsMsdInfo();
//			wmsMsdInfo.setStatus("1");
//			wmsMsdInfo.setExposureTime(new Date());
//			wmsMsdInfo.setSingleExposureTotal(new BigDecimal(0));
//			daoSupport.update(wmsMsdInfo, true, queryWrapper);
//		}
	}
}