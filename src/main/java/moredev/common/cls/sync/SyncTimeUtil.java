package moredev.common.cls.sync;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年1月29日 下午5:43:00
 */
public class SyncTimeUtil {
	private static Map<String, Date> syncTimeMap = null;
	private static Map<String, Date> currentTimeMap = new HashMap<String, Date>();
	public static Date getSyncDate(String methodName) {
		getSyncTimeMap();
		currentTimeMap.put(methodName, DateKit.currentTime());
		if (syncTimeMap.containsKey(methodName)) {
			return syncTimeMap.get(methodName);
		} else {
			insertSyncTime(methodName);
			return null;
		}
	}

	private static void insertSyncTime(String methodName) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String insertSql = "INSERT INTO T_SYNC_CLOUD (ID,NAME,TYPE,VALUE) VALUES(?,?,?,?) ";
		daoSupport.executeSQL(insertSql,
				new Object[] { IdKit.simpleUUID(), methodName, '3', DateKit.formatDateTime(DateKit.currentTime()) });
	}

	private static void getSyncTimeMap() {
		if (syncTimeMap == null) {
			initSyncTimeMap();
		}
	}

	private static void initSyncTimeMap() {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT NAME,VALUE FROM T_SYNC_CLOUD WHERE TYPE = '3'";
		List<Map<String, Object>> tempMaps = daoSupport.queryForMapList(selectSql);
		syncTimeMap = new HashMap<String, Date>();
		for (int i = 0; i < tempMaps.size(); i++) {
			Map<String, Object> timeMap = tempMaps.get(i);
			syncTimeMap.put(timeMap.get("name").toString(), DateKit.parse(timeMap.get("value").toString()));
		}
	}

	public static void update(String methodName) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		syncTimeMap.put(methodName, currentTimeMap.get(methodName));
		String updateSql = "UPDATE T_SYNC_CLOUD SET VALUE = ? WHERE NAME = ?";
		daoSupport.executeSQL(updateSql,
				new Object[] { DateKit.formatDateTime(currentTimeMap.get(methodName)), methodName });
	}

}

