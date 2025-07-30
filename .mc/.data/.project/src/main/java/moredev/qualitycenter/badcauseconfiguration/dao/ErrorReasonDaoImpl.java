package moredev.qualitycenter.badcauseconfiguration.dao;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.qualitycenter.badcauseconfiguration.model.entity.CoErrorReason;

@Repository
public class ErrorReasonDaoImpl extends BaseDaoImpl<CoErrorReason> implements IErrorReasonDao {
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public long findErrorReason(String reasonCode, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<CoErrorReason> qWrapper = WrapperBuilder.create(CoErrorReason.class);
		qWrapper.eq(CoErrorReason::getReasonCode, reasonCode).eq(CoErrorReason::getDataAuth, dataAuth);
		return daoSupport.count(qWrapper);
	}

}
