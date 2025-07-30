package moredev.devicemanagementsystem.getdeviceinfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.configinfo.deviceconfiguration.deviceinfo.model.entity.CoDevice;
import moredev.configinfo.deviceconfiguration.deviceinfo.model.entity.CoDeviceLoadpoint;

public class BussGetDeviceInfoService {

	public static Map<String, Object> getDeviceInfo(String lastTime) {
		String sql = "SELECT *\r\n" + "  FROM T_CO_DEVICE ";
		String addSql = "";
		String editSql = "";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String dbType = daoSupport.getDbType().getName();
		Map<String, Object> resMap = new HashMap<String, Object>();
		if(null == lastTime) {
			List<CoDevice> coDevices = daoSupport.queryForBeanList(sql,CoDevice.class);
			resMap.put("coDevices", coDevices);
		}else {
			if ("pg".equals(dbType)) {
				addSql = " WHERE CREATE_TIME::TIMESTAMP >= TO_TIMESTAMP(?,'yyyy/mm/dd hh24:mi:ss')";
				editSql = " WHERE EDIT_TIME ::TIMESTAMP>= TO_TIMESTAMP(?,'yyyy/mm/dd hh24:mi:ss') and CREATE_TIME::TIMESTAMP < TO_TIMESTAMP(?,'yyyy/mm/dd hh24:mi:ss')";
			} else {
				addSql = " WHERE (CREATE_TIME >= TO_DATE(?,'yyyy/mm/dd hh24:mi:ss') )";
				editSql = " WHERE   (EDIT_TIME >= TO_DATE(?,'yyyy/mm/dd hh24:mi:ss') and create_time < TO_DATE(?,'yyyy/mm/dd hh24:mi:ss'))\r\n";
			}
			List<CoDevice> addCoDevices = daoSupport.queryForBeanList(sql + addSql, new Object[] { lastTime },
					CoDevice.class);
			List<CoDevice> editCoDevices = daoSupport.queryForBeanList(sql + editSql, new Object[] { lastTime, lastTime },
					CoDevice.class);
			resMap.put("addCoDevices", addCoDevices);
			resMap.put("editCoDevices", editCoDevices);
		}
		return resMap;
	}

	public static Map<String, Object> getCoDeviceLoadpoint(String lastTime) {
		String sql = "SELECT *\r\n" + "  FROM T_CO_DEVICE_LOADPOINT ";
		String addSql = "";
		String editSql = "";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String dbType = daoSupport.getDbType().getName();
		Map<String, Object> resMap = new HashMap<String, Object>();
		if(null == lastTime) {
			List<CoDeviceLoadpoint> coDeviceLoadpoints = daoSupport.queryForBeanList(sql,CoDeviceLoadpoint.class);
			resMap.put("coDeviceLoadpoints", coDeviceLoadpoints);
		}else {
			if ("pg".equals(dbType)) {
				addSql = " WHERE CREATE_TIME::TIMESTAMP >= TO_TIMESTAMP(?,'yyyy/mm/dd hh24:mi:ss')";
				editSql = " WHERE EDIT_TIME ::TIMESTAMP>= TO_TIMESTAMP(?,'yyyy/mm/dd hh24:mi:ss') and CREATE_TIME::TIMESTAMP < TO_TIMESTAMP(?,'yyyy/mm/dd hh24:mi:ss')";
			} else {
				addSql = " WHERE (CREATE_TIME >= TO_DATE(?,'yyyy/mm/dd hh24:mi:ss') )";
				editSql = " WHERE   (EDIT_TIME >= TO_DATE(?,'yyyy/mm/dd hh24:mi:ss') and create_time < TO_DATE(?,'yyyy/mm/dd hh24:mi:ss'))\r\n";
			}
			List<CoDeviceLoadpoint> addCoDeviceLoadpoints = daoSupport.queryForBeanList(sql + addSql,
					new Object[] { lastTime }, CoDeviceLoadpoint.class);
			List<CoDeviceLoadpoint> editCoDeviceLoadpoints = daoSupport.queryForBeanList(sql + editSql,
					new Object[] { lastTime, lastTime }, CoDeviceLoadpoint.class);
			resMap.put("addCoDeviceLoadpoints", addCoDeviceLoadpoints);
			resMap.put("editCoDeviceLoadpoints", editCoDeviceLoadpoints);
		}
		
		return resMap;
	}

}
