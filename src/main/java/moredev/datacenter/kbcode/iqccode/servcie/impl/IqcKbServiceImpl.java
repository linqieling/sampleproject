package moredev.datacenter.kbcode.iqccode.servcie.impl;

import java.util.List;

import com.more.buss.db.kanban.KanbanConfig;

import moredev.datacenter.kbcode.common.KbCommonUtil;
import moredev.datacenter.kbcode.iqccode.dao.IqcKbDao;
import moredev.datacenter.kbcode.iqccode.dao.impl.IqcKbDaoImpl;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcBadRate;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcConsumeTime;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcDocInfo;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcErrorInfo;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcPassRate;
import moredev.datacenter.kbcode.iqccode.model.entity.KbIqcTodaySum;
import moredev.datacenter.kbcode.iqccode.servcie.IqcKbServcie;

public class IqcKbServiceImpl implements IqcKbServcie {

	private IqcKbDao iqcKbDao = new IqcKbDaoImpl();

	@Override
	public void addKbIqcDocInfo() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo("1");
		// 查询
		List<KbIqcDocInfo> kbIqcDocInfoList = iqcKbDao.getKbIqcDocInfo();
		iqcKbDao.deleteKbIqcDocInfo(kbIqcDocInfoList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbIqcDocInfo> kbIqcDocInfos = iqcKbDao.getKbIqcDocInfoByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbIqcDocInfos.size() > 0) {
					kbIqcDocInfos.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
						e.setAreaId(areaId);
					});
					iqcKbDao.addKbIqcDocInfo(kbIqcDocInfos);
				}

			}
		}
	}

	@Override
	public void addKbIqcConsumeTime() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo("1");
		// 查询
		List<KbIqcConsumeTime> kbIqcConsumeTimeList = iqcKbDao.getKbIqcConsumeTime();
		iqcKbDao.deleteKbIqcConsumeTime(kbIqcConsumeTimeList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbIqcConsumeTime> kbIqcConsumeTimes = iqcKbDao.getKbIqcConsumeTimeByAreaIdAndDataAuth(areaId,
						kbDataAuth);
				if (kbIqcConsumeTimes.size() > 0) {
					kbIqcConsumeTimes.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
					});
					iqcKbDao.addKbIqcConsumeTime(kbIqcConsumeTimes);
				}

			}
		}
	}

	@Override
	public void addKbIqcErrorInfo() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo("1");
		// 查询
		List<KbIqcErrorInfo> kbIqcErrorInfoList = iqcKbDao.getKbIqcErrorInfo();
		iqcKbDao.deleteKbIqcErrorInfo(kbIqcErrorInfoList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbIqcErrorInfo> kbIqcErrorInfos = iqcKbDao.getKbIqcErrorInfoByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbIqcErrorInfos.size() > 0) {
					kbIqcErrorInfos.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
					});
					iqcKbDao.addKbIqcErrorInfo(kbIqcErrorInfos);
				}

			}
		}

	}

	@Override
	public void addKbIqcPassRate() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo("1");
		// 查询
		List<KbIqcPassRate> kbIqcPassRateList = iqcKbDao.getKbIqcPassRate();
		iqcKbDao.deleteKbIqcPassRate(kbIqcPassRateList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbIqcPassRate> kbIqcPassRates = iqcKbDao.getKbIqcPassRateByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbIqcPassRates.size() > 0) {
					kbIqcPassRates.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
						e.setAreaId(areaId);
					});
					iqcKbDao.addKbIqcPassRate(kbIqcPassRates);
				}

			}
		}

	}

	@Override
	public void addKbIqcBadRate() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo("1");
		// 查询
		List<KbIqcBadRate> kbIqcBadRateList = iqcKbDao.getKbIqcBadRate();
		iqcKbDao.deleteKbIqcBadRate(kbIqcBadRateList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbIqcBadRate> kbIqcBadRates = iqcKbDao.getKbIqcBadRateByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbIqcBadRates.size() > 0) {
					kbIqcBadRates.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
						e.setAreaId(areaId);
					});
					iqcKbDao.addKbIqcBadRate(kbIqcBadRates);
				}

			}
		}
	}

	@Override
	public void addKbIqcTodaySum() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo("1");
		// 查询
		List<KbIqcTodaySum> kbIqcTodaySumList = iqcKbDao.getKbIqcTodaySum();
		iqcKbDao.deleteKbIqcTodaySum(kbIqcTodaySumList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbIqcTodaySum> kbIqcTodaySums = iqcKbDao.getKbIqcTodaySumByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbIqcTodaySums.size() > 0) {
					kbIqcTodaySums.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
						e.setAreaId(areaId);
					});
					iqcKbDao.addKbIqcTodaySum(kbIqcTodaySums);
				}

			}
		}
	}

}
