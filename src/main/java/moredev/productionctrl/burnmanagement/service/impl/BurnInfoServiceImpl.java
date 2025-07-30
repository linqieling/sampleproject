package moredev.productionctrl.burnmanagement.service.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;

import moredev.productionctrl.burnmanagement.dao.BurnInfoDao;
import moredev.productionctrl.burnmanagement.model.entity.WipBurnInfo;
import moredev.productionctrl.burnmanagement.service.BurnInfoService;

@Service
public class BurnInfoServiceImpl extends BaseServiceImpl<Object> implements BurnInfoService {
	@Autowired
	BurnInfoDao burnInfoDao;
	
	@Override
	public List<Map<String, Object>> getListByCodeEtc(String modelCodeId,String modelVer,String productSide, String softName, String softVer, String jigCode, String dataAuth) {
		List<Map<String, Object>> list=burnInfoDao.getListByCodeEtc(modelCodeId, modelVer, productSide, softName, softVer, jigCode, dataAuth);
		return list;
	}
	@Override
	public List<Map<String, Object>> getItemInfo(String itemCodeId,String softName,String softVer,String jigcode,String dataAuth) {
		
		List<Map<String, Object>> list=burnInfoDao.getItemInfo(itemCodeId,softName,softVer,jigcode, dataAuth);
		return list;
	}
	@Override
	public Map<String, Object> getItemBomInfo(String itemCodeId, String dataAuth) {
		Map<String, Object> map=burnInfoDao.getItemBomInfo(itemCodeId, dataAuth);
		return map;
	}
	@Override
	public List<Map<String, Object>> getModelInfoById(String modelCodeId, String modelVer, String productSide,
			String softName, String softVer, String jigCode, String dataAuth, String id) {
		List<Map<String, Object>> list=burnInfoDao.getModelInfoById(modelCodeId, modelVer, productSide,softName, softVer, jigCode, dataAuth, id);
		return list;
	}
	@Override
	public List<Map<String, Object>> getModelInfoById(String modelCodeId, String modelVer, String productSide,
			String dataAuth, String id) {
		List<Map<String, Object>> list=burnInfoDao.getModelInfoById(modelCodeId, modelVer, productSide,dataAuth, id);
		return list;
	}
	@Override
	public List<Map<String, Object>> getItemInfoById(String itemCodeId, String softName, String softVer, String jigCode,
			String dataAuth, String id) {
		List<Map<String, Object>> list=burnInfoDao.getItemInfoById(itemCodeId, softName, softVer,jigCode,dataAuth, id);
		return list;
	}
	@Override
	public List<Map<String, Object>> getItemInfoById(String itemCodeId, String dataAuth, String id) {
		List<Map<String, Object>> list=burnInfoDao.getItemInfoById(itemCodeId,dataAuth, id);
		return list;
	}
	@Override
	public List<Map<String, Object>> queryMaintenanceJigStockInfo(String jigSn) {
		List<Map<String, Object>> list=burnInfoDao.queryMaintenanceJigStockInfo(jigSn);
		return list;
	}
	@Override
	public List<Map<String, Object>> getJigSnCheckItem(String itemSn, String jigSn, String jigType) {
		List<Map<String, Object>> list=burnInfoDao.getJigSnCheckItem(itemSn,jigSn,jigType);
		return list;
	}
	@Override
	public int checkJigStatus(String jigSn) {
		return  burnInfoDao.checkJigStatus(jigSn);
	}
	@Override
	public int getTestCountInWorkstation(String workstationSn, String itemSn) {
		return  burnInfoDao.getTestCountInWorkstation(workstationSn,itemSn);
	}
	@Override
	public int getTestGroupCount(String workstationSn ) {
		return  burnInfoDao.getTestGroupCount(workstationSn);
	}
	@Override
	public void editJigStockNum(String jigSn) {
		   burnInfoDao.editJigStockNum(jigSn);
	}
	@Override
	public int getMaterielBurnSame(String jigSn, String itemSn, String softVer) {
		return   burnInfoDao.getMaterielBurnSame(jigSn,itemSn,softVer);
	}
	@Override
	public List<Map<String, Object>> getMaterielBurnQty(String jigSn, String itemSn, String softVer) {
		return burnInfoDao.getMaterielBurnQty(jigSn,itemSn,softVer);
	}
	@Override
	public List<Map<String, Object>> getMaterielQty(String itemSn ) {
		// TODO Auto-generated method stub
		return burnInfoDao.getMaterielQty(itemSn );
	}
	 @Override
	 public List getProSnRelIdInfo(String proSn, String dataAuth) {
		 return burnInfoDao.getProSnRelIdInfo(proSn, dataAuth);
	 }
	@Override
	public List<Map<String, Object>> getModelInfoById(String modelCodeId, String productSide, String dataAuth) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list=burnInfoDao.getModelInfoById(modelCodeId, productSide, dataAuth);
		return list;
	}
	@Override
	public List<Map<String, Object>> getItemInfoById(String itemCodeId, String dataAuth) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list=burnInfoDao.getItemInfoById(itemCodeId,dataAuth);
		return list;
	}
	@Override
	public void updateBatch(List<Map<String, Object>> list) {
		// TODO Auto-generated method stub
		burnInfoDao.updateBatch(list);
	}

	@Override
	public List<WipBurnInfo> getBurnInfoList(String jigSn, String itemSn, String softVer, String dataAuth) {
		// TODO Auto-generated method stub
		return burnInfoDao.getBurnInfoList(jigSn, itemSn, softVer, dataAuth);
	}

	@Override
	public int getItemSnInfo(String itemSn, String dataAuth) {
		// TODO Auto-generated method stub
		return burnInfoDao.getItemSnInfo(itemSn, dataAuth);
	}

}
