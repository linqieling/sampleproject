package moredev.suhclass.gatherinfo.service.impl;

import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import org.springframework.stereotype.Service;
import moredev.suhclass.gatherinfo.dao.SuhElectricalMeasurementDao;
import moredev.suhclass.gatherinfo.service.SuhElectricalMeasurementService;
import moredev.suhclass.gatherinfo.model.entity.SuhElectricalMeasurement;

/**
 * 描述：电测数据信息Service接口实现类
 *
 * @author suh
 * 2025-01-07
 */
@Service
public class SuhElectricalMeasurementServiceImpl extends BaseServiceImpl<SuhElectricalMeasurement> implements SuhElectricalMeasurementService {

    private final SuhElectricalMeasurementDao suhElectricalMeasurementDao;

    public SuhElectricalMeasurementServiceImpl(SuhElectricalMeasurementDao suhElectricalMeasurementDao) {
        this.suhElectricalMeasurementDao = suhElectricalMeasurementDao;
    }

}