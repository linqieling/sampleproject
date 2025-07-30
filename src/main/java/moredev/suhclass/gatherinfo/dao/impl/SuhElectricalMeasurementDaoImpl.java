package moredev.suhclass.gatherinfo.dao.impl;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import org.springframework.stereotype.Repository;
import moredev.suhclass.gatherinfo.dao.SuhElectricalMeasurementDao;
import moredev.suhclass.gatherinfo.model.entity.SuhElectricalMeasurement;

/**
 * 描述：电测数据信息Dao接口实现类
 * @author suh
 * 2025-01-07
 */
@Repository
public class SuhElectricalMeasurementDaoImpl extends BaseDaoImpl<SuhElectricalMeasurement> implements SuhElectricalMeasurementDao {

    protected final DaoSupport daoSupport = ServiceFacade.getDaoSupport();

}