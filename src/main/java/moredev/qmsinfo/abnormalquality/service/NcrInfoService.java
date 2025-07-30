package moredev.qmsinfo.abnormalquality.service;

import org.springframework.stereotype.Service;

import moredev.qmsinfo.abnormalquality.dao.BussAbnormalQuality;

@Service
public class NcrInfoService {
	
	private BussAbnormalQuality  abnormalQualityDao = new BussAbnormalQuality();

	public void saveFreezeInfo(String proSn,String checkLot,String errorDoc,String userId,String dataAuth,String deptId) {
		abnormalQualityDao.saveFreezeInfo(proSn, checkLot, errorDoc, userId, dataAuth, deptId);
	}
}
