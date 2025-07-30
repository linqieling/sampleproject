package moredev.dockmanagement.business.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.dockmanagement.baseinfo.model.entity.DockMessageTemplateBase;
import moredev.dockmanagement.baseinfo.model.entity.DockMessageTemplateDetail;
import moredev.dockmanagement.business.dao.DockCarAppointDao;
import moredev.dockmanagement.business.model.entity.DockCarAppoint;

/**
 * 描述：车辆预约表Dao接口实现类
 * @author hqj
 * 2023-12-21
 */
@Repository
public class DockCarAppointDaoImpl extends BaseDaoImpl<DockCarAppoint> implements DockCarAppointDao {

    protected final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public DockMessageTemplateBase getDockMessageTemplateBase(String tmplId, String dataAuth) {
		IWrapper<DockMessageTemplateBase> qWrapper = WrapperBuilder.create(DockMessageTemplateBase.class);
		qWrapper.eq(DockMessageTemplateBase::getAppTemplateId, tmplId).eq(DockMessageTemplateBase::getDataAuth,
				dataAuth);
		DockMessageTemplateBase dockMessageTemplateBase = daoSupport.find(qWrapper);
		return dockMessageTemplateBase;
	}

	@Override
	public List<DockMessageTemplateDetail> getDockMessageTemplateDetail(String id, String keyType, String dataAuth) {
		IWrapper<DockMessageTemplateDetail> qWrapper = WrapperBuilder.create(DockMessageTemplateDetail.class);
		qWrapper.eq(DockMessageTemplateDetail::getTemplateBaseId, id).eq(DockMessageTemplateDetail::getKetType,
				keyType).eq(DockMessageTemplateDetail::getDataAuth, dataAuth);
		List<DockMessageTemplateDetail> dockMessageTemplateDetails = daoSupport.findAll(qWrapper);
		return dockMessageTemplateDetails;
	}

	@Override
	public void deleteTmplInfo(List<String> baseIdList) {
		if (null == baseIdList || baseIdList.size() == 0) {
			return;
		}
		IWrapper<DockMessageTemplateBase> qWrapper = WrapperBuilder.create(DockMessageTemplateBase.class);
		IWrapper<DockMessageTemplateDetail> qdtWrapper = WrapperBuilder.create(DockMessageTemplateDetail.class);
		qWrapper.notIn(DockMessageTemplateBase::getId, baseIdList);
		qdtWrapper.notIn(DockMessageTemplateDetail::getTemplateBaseId, baseIdList);
		daoSupport.delete(qWrapper);
		daoSupport.delete(qdtWrapper);
	}

}