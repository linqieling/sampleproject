package moredev.qualitycenter.errorduty.dao;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.qualitycenter.errorduty.model.entity.CoErrorDuty;

@Repository
public class ErrorDutyDaoImpl extends BaseDaoImpl<CoErrorDuty> implements IErrorDutyDao {

	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public long findErrorDuty(String dutyCode, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<CoErrorDuty> qWrapper = WrapperBuilder.create(CoErrorDuty.class);
		qWrapper.eq(CoErrorDuty::getDutyCode, dutyCode).eq(CoErrorDuty::getDataAuth, dataAuth);
		return daoSupport.count(qWrapper);
	}

}
