package moredev.baseinfo.configurationcenter.warehouse.storagetactics.dao;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

/**
 * @Description: 仓库存储策略数据库操作类
 * @version 1.0
 * @author hqj
 * @date 2022年10月12日 上午9:11:11
 */
public class StorageTacticsDao {

	/**
	 * 
	 * @Description:判断仓库存储策略中是否存在相同管控类型、存储位置的有效管控策略
	 * @author hqj
	 * @date 2022年10月14日 上午11:15:04
	 * @param controlType
	 * @param areaSn
	 * @param dataAuth
	 * @return
	 */
	public boolean isStorageTacticsExist(String controlType, String areaId, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT COUNT(0) FROM T_WMS_STORAGE_TACTICS WHERE IS_VALID = ? AND AREA_ID=? AND CONTROL_TYPE = ? AND DATA_AUTH=?";
		int count = daoSupport.queryForInt(selectSql, "Y", areaId, controlType, dataAuth);
		boolean result = false;
		if (count > 0) {
			result = true;
		}
		return result;
	}

	/**
	 * 
	 * @Description: 将指定 管控类型、存储位置 的数据更新为无效状态
	 * @author hqj
	 * @date 2022年10月14日 上午11:16:14
	 * @param controlType
	 * @param areaSn
	 * @param dataAuth
	 */
	public void updateValidWithControlTypeAndAreaId(String controlType, String areaSn, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String updateSql = "UPDATE T_WMS_STORAGE_TACTICS SET IS_VALID = 'N' WHERE AREA_ID=? AND CONTROL_TYPE = ? AND DATA_AUTH=?";
		daoSupport.executeSQL(updateSql, areaSn, controlType, dataAuth);
	}

	/**
	 * 
	 * @Description:将除传入的主键数据外 指定 管控类型、存储位置的数据更新为无效状态
	 * @author hqj
	 * @date 2022年10月14日 上午11:17:28
	 * @param controlType
	 * @param areaSn
	 * @param storageTacticsId
	 * @param dataAuth
	 */
	public void updateValidWithControlTypeAndAreaSn(String controlType, String areaSn, String storageTacticsId,
			String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String updateSql = "UPDATE T_WMS_STORAGE_TACTICS SET IS_VALID = 'N' WHERE AREA_ID=? AND CONTROL_TYPE = ? AND DATA_AUTH=? AND ID != ?";
		daoSupport.executeSQL(updateSql, areaSn, controlType, dataAuth, storageTacticsId);
	}

	/**
	 * 
	 * @Description: 判断除指定数据外其余指定 管控类型、存储位置的仓库存储策略是否存在有效
	 * @author hqj
	 * @date 2022年10月14日 上午11:22:57
	 * @param controlType
	 * @param areaSn
	 * @param storageTacticsId
	 * @param dataAuth
	 * @return
	 */
	public boolean isStorageTacticsExist(String controlType, String areaSn, String storageTacticsId, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT COUNT(0) FROM T_WMS_STORAGE_TACTICS WHERE IS_VALID = ? AND AREA_ID=? AND CONTROL_TYPE = ? AND DATA_AUTH=? AND ID != ?";
		int count = daoSupport.queryForInt(selectSql, "Y", areaSn, controlType, dataAuth, storageTacticsId);
		boolean result = false;
		if (count > 0) {
			result = true;
		}
		return result;
	}

}

