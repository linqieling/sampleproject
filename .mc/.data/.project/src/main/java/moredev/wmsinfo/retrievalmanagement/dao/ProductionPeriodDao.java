package moredev.wmsinfo.retrievalmanagement.dao;

import java.util.List;
import java.util.Map;

import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.security.UserPrincipal;

public interface ProductionPeriodDao {


	PagingResult<Map<String, Object>> getWipProductionPeriodList(String areaId, String dateTpye, String serachDataAuth,
			String benTime, String endTime, String dataAuth, Pager pager);

	List<Map<String, Object>> getWipProductionPeriodList(String areaId, String dateTpye, String serachDataAuth,
			String time, UserPrincipal userPrincipal);

}
