package moredev.datacenter.kbcode.receivecode.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.more.buss.db.kanban.KanbanConfig;

import moredev.datacenter.kbcode.common.KbCommonUtil;
import moredev.datacenter.kbcode.receivecode.dao.ReceiveKbDao;
import moredev.datacenter.kbcode.receivecode.dao.impl.ReceiveKbDaoImpl;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocInfo;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocItemQty;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocPutawayInfo;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocSlow;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocStatus;
import moredev.datacenter.kbcode.receivecode.service.ReceiveKbService;

@Service
public class ReceiveKbServiceImpl implements ReceiveKbService {

	private ReceiveKbDao receiveKbDao = new ReceiveKbDaoImpl();

	/**
	 * 采购入库单信息
	 */
	@Override
	public void addReceiveDocInfo() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询
		List<KbReceiveDocInfo> kbReceiveDocInfoList = receiveKbDao.getKbReceiveDocInfo();
		receiveKbDao.deleteReceiveDocInfo(kbReceiveDocInfoList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				//获取采购入库信息数据
				List<KbReceiveDocInfo> kbReceiveDocInfos = receiveKbDao.getReceiveDocInfoByAreaIdAndDataAuth(areaId,
						kbDataAuth);
				if (kbReceiveDocInfos.size() > 0) {
					kbReceiveDocInfos.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
					});
					receiveKbDao.addReceiveDocInfo(kbReceiveDocInfos);
				}

			}
		}

	}

	@Override
	public void addReceiveDocStatus() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		// 查询 收料看板_当天单据的状态占比
		List<KbReceiveDocStatus> kbReceiveDocStatuList = receiveKbDao.getKbReceiveDocStatus();
		receiveKbDao.deleteReceiveDocStatus(kbReceiveDocStatuList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				List<KbReceiveDocStatus> kbReceiveDocStatus = receiveKbDao
						.getReceiveDocStatusByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbReceiveDocStatus.size() > 0) {
					receiveKbDao.deleteReceiveDocStatus(kbReceiveDocStatus);
					kbReceiveDocStatus.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
					});
					receiveKbDao.addReceiveDocStatus(kbReceiveDocStatus);
				}

			}
		}
	}

	@Override
	public void addReceiveDocItemQtyTop5() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		List<KbReceiveDocItemQty> kbReceiveDocItemQtieList = receiveKbDao.getKbReceiveDocItemQty();
		receiveKbDao.deleteReceiveDocItemQty(kbReceiveDocItemQtieList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				List<KbReceiveDocItemQty> kbReceiveDocItemQties = receiveKbDao
						.getReceiveDocItemQtyByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbReceiveDocItemQties.size() > 0) {

					kbReceiveDocItemQties.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
					});
					receiveKbDao.addReceiveDocItemQty(kbReceiveDocItemQties);
				}

			}
		}
	}

	@Override
	public void addReceiveDocSlowTop5() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		List<KbReceiveDocSlow> keDocSlowList = receiveKbDao.getKbReceiveDocSlow();
		receiveKbDao.deleteReceiveDocSlow(keDocSlowList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();

				List<KbReceiveDocSlow> keDocSlows = receiveKbDao.getReceiveDocSlowByAreaIdAndDataAuth(areaId,
						kbDataAuth);
				if (keDocSlows.size() > 0) {

					keDocSlows.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
					});
					receiveKbDao.addReceiveDocSlow(keDocSlows);
				}

			}
		}
	}

	@Override
	public void addReceiveDocPutawayInfo() {
		// TODO Auto-generated method stub
		List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
		List<KbReceiveDocPutawayInfo> kbReceiveDocPutawayInfoList = receiveKbDao.getKbReceiveDocPutawayInfo();
		receiveKbDao.deleteReceiveDocPutawayInfo(kbReceiveDocPutawayInfoList);
		if (kanbCanConfigInfos.size() > 0) {
			for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
				KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
				String areaId = kanbanConfig.getAreaId();
				String deptId = kanbanConfig.getDeptId();
				String createUser = kanbanConfig.getCreateUser();
				String kbDataAuth = kanbanConfig.getKbDataAuth();
				List<KbReceiveDocPutawayInfo> kbReceiveDocPutawayInfos = receiveKbDao
						.getReceiveDocPutawayInfoByAreaIdAndDataAuth(areaId, kbDataAuth);
				if (kbReceiveDocPutawayInfos.size() > 0) {

					kbReceiveDocPutawayInfos.forEach(e -> {
						e.setDataAuth(kbDataAuth);
						e.setDeptId(deptId);
						e.setCreateUser(createUser);
					});
					receiveKbDao.addReceiveDocPutawayInfo(kbReceiveDocPutawayInfos);
				}

			}
		}
	}

}
