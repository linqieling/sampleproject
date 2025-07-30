package moredev.systemmodel.datacollection.dao;

import java.util.List;

import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnline;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopInfo;
import moredev.systemmodel.datacollection.model.vo.CalendarVo;
import moredev.systemmodel.datacollection.model.vo.GroupQulityVo;
import moredev.systemmodel.datacollection.model.vo.TopFiveVo;
import moredev.systemmodel.datacollection.model.vo.WorkGroupVo;

public interface IDctCommonWbsDao extends BaseDao<CoArea> {

	CoArea selGroupCode(String workId);

	List<WorkGroupVo> getWorkGroupInfo(String parentSn, String groupCode, String dataAuth);

	List<TopFiveVo> getTopFiveError(String workStation, String dataAuth);

	List<CalendarVo> getCalendarByAreaSN(String dataAuth, String areaSn);

	List<GroupQulityVo> getGroupQulityNum(String workDate, String areaSn, String groupCode, String dataAuth,
			String moNumber);

	PmMoOnline getOnlineMo(String areaId, String dataAuthId, String moNumber);

	CoGroup getProcessInfo(String dataAuth, String groupCode);

	CoEsopInfo getEsopFile(String modelCodeId, String proSide, String proStep, String groupId, String dataAuth,
			String isDetault, String isValid);

}
