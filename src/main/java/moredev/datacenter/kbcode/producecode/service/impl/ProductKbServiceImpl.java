package moredev.datacenter.kbcode.producecode.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.more.buss.db.kanban.KanbanConfig;

import moredev.datacenter.kbcode.common.KbCommonUtil;
import moredev.datacenter.kbcode.producecode.dao.ProductKbDao;
import moredev.datacenter.kbcode.producecode.dao.impl.ProductKbDaoImpl;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceDocInfo;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayItemNum;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayStatus;
import moredev.datacenter.kbcode.producecode.model.entity.KbProduceTodayTime;
import moredev.datacenter.kbcode.producecode.service.ProductKbService;

@Service
public class ProductKbServiceImpl implements ProductKbService {
	private ProductKbDao productKbDao = new ProductKbDaoImpl();

	@Override
	public void addKbProduceDocInfo() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbProduceDocInfo> kbProduceDocInfoList = productKbDao.getKbProduceDocInfo();
		productKbDao.deleteKbProduceDocInfo(kbProduceDocInfoList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbProduceDocInfo> kbProduceDocInfos = productKbDao.getKbProduceDocInfoByAreaIdAndDataAuth(areaId,
						kbDataAuth);
				if (kbProduceDocInfos.size() > 0) {
					kbProduceDocInfos.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
					});
					productKbDao.addKbProduceDocInfo(kbProduceDocInfos);
				}

			}
		}
	}

	@Override
	public void addKbProduceTodayStatus() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbProduceTodayStatus> kbProduceTodayStatuList = productKbDao.getKbProduceTodayStatus();
		productKbDao.deleteKbProduceTodayStatus(kbProduceTodayStatuList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbProduceTodayStatus> kbProduceTodayStatus = productKbDao
						.getKbProduceTodayStatusByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbProduceTodayStatus.size() > 0) {
					kbProduceTodayStatus.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
					});
					productKbDao.addKbProduceTodayStatus(kbProduceTodayStatus);
				}

			}
		}
	}

	@Override
	public void addKbProduceTodayItemNum() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbProduceTodayItemNum> kbProduceTodayItemNumList = productKbDao.getKbProduceTodayItemNum();
		productKbDao.deleteKbProduceTodayItemNum(kbProduceTodayItemNumList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbProduceTodayItemNum> kbProduceTodayItemNums = productKbDao
						.getKbProduceTodayItemNumByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbProduceTodayItemNums.size() > 0) {
					kbProduceTodayItemNums.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
					});
					productKbDao.addKbProduceTodayItemNum(kbProduceTodayItemNums);
				}

			}
		}
	}

	@Override
	public void addKbProduceTodayTime() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbProduceTodayTime> kbProduceTodayTimeList = productKbDao.getKbProduceTodayTimem();
		productKbDao.deleteKbProduceTodayTime(kbProduceTodayTimeList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				// 获取采购入库信息数据
				List<KbProduceTodayTime> kbProduceTodayTimes = productKbDao
						.getKbProduceTodayTimeByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbProduceTodayTimes.size() > 0) {
					kbProduceTodayTimes.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
						e.setAreaId(areaId);
					});
					productKbDao.addKbProduceTodayTime(kbProduceTodayTimes);
				}

			}
		}
	}

}
