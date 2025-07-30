package moredev.dockmanagement.mobileterminal.service.impl;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

import moredev.dockmanagement.baseinfo.model.entity.DockParkingPlaceBase;
import moredev.dockmanagement.business.model.entity.DockCarAppoint;
import moredev.dockmanagement.mobileterminal.service.TemplateValTranceService;

/**
 * @Description: 字段转换类 该类将车位的Id字段转为车位名称
 * @version 1.0
 * @author hqj
 * @date 2024年1月24日 上午11:21:02
 */
public class ParkingPlaceDataTranceImpl implements TemplateValTranceService {

	@Override
	public String dataTrance(DockCarAppoint dockCarAppoint, String pushNode) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		DockParkingPlaceBase dockParkingPlaceBase = daoSupport.find(dockCarAppoint.getParkingPlaceId(),
				DockParkingPlaceBase.class);
		return dockParkingPlaceBase.getParkingPlaceName();
	}

}

