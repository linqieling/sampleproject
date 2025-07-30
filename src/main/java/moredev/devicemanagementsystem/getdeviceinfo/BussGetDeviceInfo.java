package moredev.devicemanagementsystem.getdeviceinfo;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.supplychain.scmlog.model.entity.SyncCloud;

public class BussGetDeviceInfo {

	/**  
	* @Description: 获取最近更新时间
	* @param @return    参数  
	* @return Map<String,Object>    返回类型  
	* @author chs
	* @date 2023年5月23日 
	*/  
	public Map<String,Object> getLastUpdateTime(String name) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String sql = "select value,id from T_SYNC_CLOUD where name = ?";
		Map<String,Object> upDateTimeMap =  ServiceFacade.getDaoSupport().queryForMap(sql,new Object[] {name});
		if(upDateTimeMap == null) {
			Map<String,Object> tempMap = new HashMap<String, Object>();
			tempMap.put("value",sdf.format(new Date()));
			SyncCloud syncCloud = new SyncCloud();
			syncCloud.setCreateTime(DateKit.currentTime());
			syncCloud.setId(IdKit.fastSimpleUUID());
			syncCloud.setName(name);
			syncCloud.setValue(sdf.format(DateKit.currentTime()));
			ServiceFacade.getDaoSupport().insert(syncCloud);
			return tempMap;
		}else {
			SyncCloud syncCloud = new SyncCloud();
			syncCloud.setId(upDateTimeMap.get("id").toString());
			syncCloud.setValue(sdf.format(DateKit.currentTime()));
			ServiceFacade.getDaoSupport().update(syncCloud);
		}
		return upDateTimeMap;
	}

	/**
	 * @Description:获取最后调用时间
	 * @author hqj
	 * @date 2023年9月4日 上午11:22:28
	 * @param name
	 * @return
	 */
	public String getLastTime(String name) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String sql = "select * from T_SYNC_CLOUD where name = ?";
		SyncCloud syncCloud = ServiceFacade.getDaoSupport().queryForBean(sql, new Object[] { name },SyncCloud.class);
		String result = "";
		if (syncCloud == null) {
			syncCloud = new SyncCloud();
			syncCloud.setCreateTime(DateKit.currentTime());
			syncCloud.setId(IdKit.fastSimpleUUID());
			syncCloud.setName(name);
			syncCloud.setValue(sdf.format(DateKit.currentTime()));
			ServiceFacade.getDaoSupport().insert(syncCloud);
		} else {
			result = syncCloud.getValue();
			syncCloud.setValue(sdf.format(DateKit.currentTime()));
			ServiceFacade.getDaoSupport().update(syncCloud);
		}
		return result;
	}

	public void deletcoDeviceLoadpoints() {
		// TODO Auto-generated method stub
		String deleteSql = "delete from T_CO_DEVICE_LOADPOINT";
		ServiceFacade.getDaoSupport().executeSQL(deleteSql);
	}

	public void deletcoDevices() {
		// TODO Auto-generated method stub
		String deleteSql = "delete from T_CO_DEVICE";
		ServiceFacade.getDaoSupport().executeSQL(deleteSql);
	}

	/**
	 * @Description: 判断是否存在
	 * @Param: modelAction
	 * @Return:
	 * @Author: zxm
	 * @ChangeLog: 2023-6-20 wzy 创建方法 getCountOverInfo
	 */
	public static int getCountOverInfo(String overSn, String dataAuth) {

		String sql = " SELECT 1   FROM T_WMS_OVEN  WHERE OVEN_SN =? AND DATA_AUTH = ?";
		int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { overSn, dataAuth });
		return count;
	}
}
