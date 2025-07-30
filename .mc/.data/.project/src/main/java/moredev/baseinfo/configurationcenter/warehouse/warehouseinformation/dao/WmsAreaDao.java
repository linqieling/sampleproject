package moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.buss.db.common.workstation.WorkStation;
import com.more.buss.db.common.workstation.WorkStationCmd;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsAreaLamp;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.vo.WmsAreaVo;
import moredev.common.cls.commonmode.CommonDao;
import moredev.defaultmodule.configurationcenter.warehouse.warehouseinformation.model.entity.WmsBackupMatCmd;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年12月9日 下午3:38:19
 */
public class WmsAreaDao extends CommonDao {

	public long getAreaCountByShelfSn(String dataAuth, String superiorId, String shelfSn, String areaId) {
		IWrapper<WmsArea> qWrapper = WrapperBuilder.create(WmsArea.class);
		qWrapper.eq(WmsArea::getSuperiorId, superiorId).eq(WmsArea::getShelfSn, shelfSn)
				.eq(WmsArea::getDataAuth, dataAuth).neq(StrKit.isNotBlank(areaId), WmsArea::getId, areaId);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		long count = daoSupport.count(qWrapper);
		return count;
	}

	public long getAreaCountByAreaSn(String dataAuth, String areaSn) {
		IWrapper<WmsArea> qWrapper = WrapperBuilder.create(WmsArea.class);
		qWrapper.eq(WmsArea::getDataAuth, dataAuth).eq(WmsArea::getAreaSn, areaSn);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		long count = daoSupport.count(qWrapper);
		return count;
	}

	public long getAreaCountByShelfIp(String dataAuth, String shelfIp) {
		IWrapper<WmsArea> qWrapper = WrapperBuilder.create(WmsArea.class);
		qWrapper.eq(WmsArea::getDataAuth, dataAuth).eq(WmsArea::getShelfIp, shelfIp);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		long count = daoSupport.count(qWrapper);
		return count;
	}

	public void deleteAreaLamp(String areaId, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WmsAreaLamp> qWrapper = WrapperBuilder.create(WmsAreaLamp.class);
		qWrapper.eq(WmsAreaLamp::getAreaId, areaId).eq(WmsAreaLamp::getDataAuth, dataAuth);
		daoSupport.delete(qWrapper);
	}

	public void deleteWorkStation(String areaSn, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WorkStation> qWrapper = WrapperBuilder.create(WorkStation.class);
		qWrapper.eq(WorkStation::getTwStationSn, areaSn).eq(WorkStation::getDataAuth, dataAuth);
		daoSupport.delete(qWrapper);
	}

	public void deleteWorkStationCmd(String areaSn, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WorkStationCmd> qWrapper = WrapperBuilder.create(WorkStationCmd.class);
		qWrapper.eq(WorkStationCmd::getTwStationSn, areaSn).eq(WorkStationCmd::getDataAuth, dataAuth);
		daoSupport.delete(qWrapper);
	}

	public WmsArea find(String id, Class<WmsArea> clazz) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		return daoSupport.find(id, clazz);
	}

	public WmsAreaVo findWmsAreaVo(String id, Class<WmsAreaVo> clazz) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		return daoSupport.find(id, clazz);
	}

	public List<WmsArea> getAreaListBySuperiorId(String areaId, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WmsArea> qWrapper = WrapperBuilder.create(WmsArea.class);
		qWrapper.eq(WmsArea::getSuperiorId, areaId).eq(WmsArea::getDataAuth, dataAuth);
		List<WmsArea> wmsAreaList = daoSupport.findAll(qWrapper);
		return wmsAreaList;
	}

	public void updateWorkStationNameByAreaSn(String areaSn, String areaName, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WorkStation> qWrapper = WrapperBuilder.create(WorkStation.class);
		qWrapper.eq(WorkStation::getTwStationId, areaSn).eq(WorkStation::getDataAuth, dataAuth);
		WorkStation workStation = new WorkStation();
		workStation.setTwStationName(areaName);
		daoSupport.update(workStation, true, qWrapper);
	}

	public void updateWorkStationCmdInfoByAreaSn(String relateOrderset, String areaSn, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WorkStationCmd> qWrapper = WrapperBuilder.create(WorkStationCmd.class);
		qWrapper.eq(WorkStationCmd::getTwStationSn, areaSn).eq(WorkStationCmd::getDataAuth, dataAuth);
		WorkStationCmd workStationCmd = new WorkStationCmd();
		workStationCmd.setTcsCode(relateOrderset);
		daoSupport.update(workStationCmd, true, qWrapper);
	}

	public String light(String dataAuth, String docNo, String whCode, String storageSn, String sn, String mark,
			String itemCode, String lot, String customer, String itemCodeId, String loginName, String mLang) {
		// TODO Auto-generated method stub
		Map<String, Object> inArgIndexValueMap = new HashMap<String, Object>();
		inArgIndexValueMap.put("M_DATA_AUTH", dataAuth);
		inArgIndexValueMap.put("M_DOC_NO", docNo);
		inArgIndexValueMap.put("M_WH_ID", whCode);
		inArgIndexValueMap.put("M_STORAGE_ID", storageSn);
		inArgIndexValueMap.put("M_SN", sn);
		inArgIndexValueMap.put("M_ITEM_CODE", itemCode);
		inArgIndexValueMap.put("M_ITEM_CODE_ID", itemCodeId);
		inArgIndexValueMap.put("M_LOT", lot);
		inArgIndexValueMap.put("M_CUSTOMER", customer);
		inArgIndexValueMap.put("M_MARK", mark);
		inArgIndexValueMap.put("M_EMP", loginName);
		inArgIndexValueMap.put("M_LANG", mLang);
		Map<String, Object> result = ServiceFacade.getDaoSupport().executeProcedure("P_W_STOCK_LIGHT",
				inArgIndexValueMap);
		return StrKit.toString(result.get("RES"));
	}

	public List<WmsBackupMatCmd> getcmdList(String docNo, String dataAuth) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WmsBackupMatCmd> qWrapper = WrapperBuilder.create(WmsBackupMatCmd.class);
		qWrapper.eq(WmsBackupMatCmd::getDocNum, docNo).eq(WmsBackupMatCmd::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(qWrapper);
	}

	public WmsArea getAreaListById(String areaId, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WmsArea> qWrapper = WrapperBuilder.create(WmsArea.class);
		qWrapper.eq(WmsArea::getId, areaId).eq(WmsArea::getDataAuth, dataAuth);
		return daoSupport.queryForBean(qWrapper);
	}

}

