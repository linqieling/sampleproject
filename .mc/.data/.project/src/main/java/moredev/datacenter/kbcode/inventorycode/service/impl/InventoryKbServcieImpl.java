package moredev.datacenter.kbcode.inventorycode.service.impl;

import java.util.List;

import com.more.buss.db.kanban.KanbanConfig;

import moredev.datacenter.kbcode.common.KbCommonUtil;
import moredev.datacenter.kbcode.inventorycode.dao.InventoryDao;
import moredev.datacenter.kbcode.inventorycode.dao.impl.InventoryDaoImpl;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryDocInfo;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryDocStatus;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryStockPercent;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryTodayLoss;
import moredev.datacenter.kbcode.inventorycode.model.entity.KbInventoryTodayProfit;
import moredev.datacenter.kbcode.inventorycode.service.InventoryKbServcie;

public class InventoryKbServcieImpl implements InventoryKbServcie {
	private InventoryDao inventoryDao = new InventoryDaoImpl();

	@Override
	public void addKbInventoryDocInfo() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbInventoryDocInfo> kbInventoryDocInfoList = inventoryDao.getKbInventoryDocInfo();
		inventoryDao.deleteKbInventoryDocInfo(kbInventoryDocInfoList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbInventoryDocInfo> kbInventoryDocInfos = inventoryDao
						.getKbInventoryDocInfoByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbInventoryDocInfos.size() > 0) {
					kbInventoryDocInfos.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
						e.setAreaId(areaId);
					});
					inventoryDao.addKbInventoryDocInfo(kbInventoryDocInfos);
				}

			}
		}
	}

	@Override
	public void addKbInventoryDocStatus() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbInventoryDocStatus> kbInventoryDocStatuList = inventoryDao.getKbInventoryDocStatus();
		inventoryDao.deleteKbInventoryDocStatus(kbInventoryDocStatuList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbInventoryDocStatus> kbInventoryDocStatus = inventoryDao
						.getKbInventoryDocStatusByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbInventoryDocStatus.size() > 0) {
					kbInventoryDocStatus.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
						e.setAreaId(areaId);
					});
					inventoryDao.addKbInventoryDocStatus(kbInventoryDocStatus);
				}

			}
		}
	}

	@Override
	public void addKbInventoryStockPercent() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbInventoryStockPercent> kbInventoryStockPercentList = inventoryDao.getKbInventoryStockPercent();
		inventoryDao.deleteKbInventoryStockPercent(kbInventoryStockPercentList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbInventoryStockPercent> kbInventoryStockPercents = inventoryDao
						.getKbInventoryStockPercentByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbInventoryStockPercents.size() > 0) {
					kbInventoryStockPercents.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
						e.setAreaId(areaId);
					});
					inventoryDao.addKbInventoryStockPercent(kbInventoryStockPercents);
				}

			}
		}
	}

	@Override
	public void addKbInventoryTodayLoss() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbInventoryTodayLoss> kbKbInventoryTodayLosseList = inventoryDao.getKbInventoryTodayLoss();
		inventoryDao.deleteKbInventoryTodayLoss(kbKbInventoryTodayLosseList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbInventoryTodayLoss> kbInventoryTodayLosses = inventoryDao
						.getKbInventoryTodayLossByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbInventoryTodayLosses.size() > 0) {
					kbInventoryTodayLosses.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
						e.setAreaId(areaId);
					});
					inventoryDao.addKbInventoryTodayLoss(kbInventoryTodayLosses);
				}

			}
		}
	}

	@Override
	public void addKbInventoryTodayProfit() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbInventoryTodayProfit> kbKbInventoryTodayLosseList = inventoryDao.getKbInventoryTodayProfit();
		inventoryDao.deleteKbInventoryTodayProfit(kbKbInventoryTodayLosseList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbInventoryTodayProfit> kbInventoryTodayLosses = inventoryDao
						.getKbInventoryTodayProfitByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbInventoryTodayLosses.size() > 0) {
					kbInventoryTodayLosses.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
						e.setAreaId(areaId);
					});
					inventoryDao.addKbInventoryTodayProfit(kbInventoryTodayLosses);
				}

			}
		}
	}

}
