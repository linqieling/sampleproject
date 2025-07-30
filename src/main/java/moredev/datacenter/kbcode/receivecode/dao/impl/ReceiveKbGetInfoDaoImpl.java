package moredev.datacenter.kbcode.receivecode.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.datacenter.kbcode.receivecode.dao.ReceiveKbGetInfoDao;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocInfo;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocItemQty;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocPutawayInfo;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocSlow;
import moredev.datacenter.kbcode.receivecode.model.entity.KbReceiveDocStatus;

@Repository
public class ReceiveKbGetInfoDaoImpl implements ReceiveKbGetInfoDao {
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	@Override
	public List<KbReceiveDocInfo> getKbReceiveDocInfoByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub

		IWrapper<KbReceiveDocInfo> kIWrapper = WrapperBuilder.create(KbReceiveDocInfo.class);
		kIWrapper.eq(KbReceiveDocInfo::getDataAuth, dataAuth).eq(KbReceiveDocInfo::getAreaId, areaId);
		List<KbReceiveDocInfo> kbReceiveDocInfos = daoSupport.queryForBeanList(kIWrapper);
		return kbReceiveDocInfos;
	}

	@Override
	public List<KbReceiveDocStatus> getkbReceiveDocStatuByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbReceiveDocStatus> kIWrapper = WrapperBuilder.create(KbReceiveDocStatus.class);
		kIWrapper.eq(KbReceiveDocStatus::getDataAuth, dataAuth).eq(KbReceiveDocStatus::getAreaId, areaId);
		List<KbReceiveDocStatus> kbReceiveDocStatus = daoSupport.queryForBeanList(kIWrapper);
		return kbReceiveDocStatus;
	}

	@Override
	public List<KbReceiveDocItemQty> getkbReceiveDocSlowByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbReceiveDocItemQty> kIWrapper = WrapperBuilder.create(KbReceiveDocItemQty.class);
		kIWrapper.eq(KbReceiveDocItemQty::getDataAuth, dataAuth).eq(KbReceiveDocItemQty::getAreaId, areaId);
		List<KbReceiveDocItemQty> kbReceiveDocItemQties = daoSupport.queryForBeanList(kIWrapper);
		return kbReceiveDocItemQties;
	}

	@Override
	public List<KbReceiveDocSlow> getKbReceiveDocSlowsByAreaIdAndDataAuth(String areaId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbReceiveDocSlow> kIWrapper = WrapperBuilder.create(KbReceiveDocSlow.class);
		kIWrapper.eq(KbReceiveDocSlow::getDataAuth, dataAuth).eq(KbReceiveDocSlow::getAreaId, areaId);
		List<KbReceiveDocSlow> kbReceiveDocSlows = daoSupport.queryForBeanList(kIWrapper);
		return kbReceiveDocSlows;
	}

	@Override
	public List<KbReceiveDocPutawayInfo> getKbReceiveDocPutawayInfosByAreaIdAndDataAuth(String areaId,
			String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbReceiveDocPutawayInfo> kIWrapper = WrapperBuilder.create(KbReceiveDocPutawayInfo.class);
		kIWrapper.eq(KbReceiveDocPutawayInfo::getDataAuth, dataAuth).eq(KbReceiveDocPutawayInfo::getAreaId, areaId);
		List<KbReceiveDocPutawayInfo> kbReceiveDocInfos = daoSupport.queryForBeanList(kIWrapper);
		return kbReceiveDocInfos;
	}

}
