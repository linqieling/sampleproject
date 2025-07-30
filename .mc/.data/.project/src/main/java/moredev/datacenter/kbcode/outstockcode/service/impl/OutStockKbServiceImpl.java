package moredev.datacenter.kbcode.outstockcode.service.impl;

import java.util.List;

import com.more.buss.db.kanban.KanbanConfig;

import moredev.datacenter.kbcode.common.KbCommonUtil;
import moredev.datacenter.kbcode.outstockcode.dao.OutStockKbDao;
import moredev.datacenter.kbcode.outstockcode.dao.impl.OutStockKbDaoImpl;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockDocInfo;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockDocStatus;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockInventoryRate;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockItemQty;
import moredev.datacenter.kbcode.outstockcode.model.entity.KbOutStockTodayTime;
import moredev.datacenter.kbcode.outstockcode.service.OutStockKbServcie;


public class OutStockKbServiceImpl implements OutStockKbServcie {
	
	private OutStockKbDao outStockKbDao=new OutStockKbDaoImpl();

	@Override
	public void addKbOutStockDocInfo() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbOutStockDocInfo> kbOutStockDocInfoList = outStockKbDao.getKbOutStockDocInfo();
		outStockKbDao.deleteKbOutStockDocInfo(kbOutStockDocInfoList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbOutStockDocInfo> kbOutStockDocInfos = outStockKbDao.getKbOutStockDocInfoByAreaIdAndDataAuth(areaId,
						kbDataAuth);
				if (kbOutStockDocInfos.size() > 0) {
					kbOutStockDocInfos.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
					});
					outStockKbDao.addKbOutStockDocInfo(kbOutStockDocInfos);
				}

			}
		}
	}

	@Override
	public void addKbOutStockDocStatus() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbOutStockDocStatus> kbOutStockDocStatuList = outStockKbDao.getKbOutStockDocStatus();
		outStockKbDao.deleteKbOutStockDocStatus(kbOutStockDocStatuList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbOutStockDocStatus> kbOutStockDocStatus = outStockKbDao
						.getKbOutStockDocStatusByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbOutStockDocStatus.size() > 0) {
					kbOutStockDocStatus.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
					});
					outStockKbDao.addKbOutStockDocStatus(kbOutStockDocStatus);
				}

			}
		}
	}

	@Override
	public void addKbOutStockItemQty() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbOutStockItemQty> kbOutStockItemQtieList = outStockKbDao.getKbOutStockItemQty();
		outStockKbDao.deleteKbOutStockItemQty(kbOutStockItemQtieList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbOutStockItemQty> kbOutStockItemQties = outStockKbDao
						.getKbOutStockItemQtyByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbOutStockItemQties.size() > 0) {
					kbOutStockItemQties.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
					});
					outStockKbDao.addKbOutStockItemQty(kbOutStockItemQties);
				}

			}
		}
	}

	@Override
	public void addKbOutStockTodayTime() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbOutStockTodayTime> kbOutStockTodayTimeList = outStockKbDao.getKbOutStockTodayTime();
		outStockKbDao.deleteKbOutStockTodayTime(kbOutStockTodayTimeList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbOutStockTodayTime> kbOutStockTodayTimes = outStockKbDao
						.getKbOutStockTodayTimeByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbOutStockTodayTimes.size() > 0) {
					kbOutStockTodayTimes.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
						e.setAreaId(areaId);
					});
					outStockKbDao.addKbOutStockTodayTime(kbOutStockTodayTimes);
				}

			}
		}
	}

	@Override
	public void addKbOutStockInventoryRate() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbOutStockInventoryRate> kbOutStockInventoryRateList = outStockKbDao.getKbOutStockInventoryRate();
		outStockKbDao.deleteKbOutStockInventoryRate(kbOutStockInventoryRateList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbOutStockInventoryRate> kbOutStockInventoryRates = outStockKbDao
						.getKbOutStockInventoryRateByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbOutStockInventoryRates.size() > 0) {
					kbOutStockInventoryRates.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
						e.setAreaId(areaId);
					});
					outStockKbDao.addKbOutStockInventoryRate(kbOutStockInventoryRates);
				}

			}
		}
	}

}
