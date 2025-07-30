package com.more.mes.base.syslog;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年8月29日 上午9:26:12
 */
public class BussSysOperationLog {
	/**
	 * 
	 * @Description:获取系统日志操作主表数据
	 * @author hqj
	 * @date 2022年8月29日 上午10:27:47
	 * @param id
	 * @return
	 */
	public List<Map<String, Object>> getSysOperationLog(String id) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT T.ID,T.USER_NAME,T.OP_TYPE,T.CREATE_TIME FROM T_SYS_OPERATION_LOG T WHERE SOURCE_DATA_ID = ? ";
		List<Map<String,Object>> mainLogList = daoSupport.queryForMapList(selectSql, id);
		daoSupport.convertMapKey(mainLogList, MapKeyCaseType.LOWER);
		List<Map<String,Object>> resultList = new ArrayList<Map<String,Object>>();
		for (int i = 0; i < mainLogList.size(); i++) {
			Map<String, Object> map = mainLogList.get(i);
			String log_id = (String)map.get("id");
			//判断是否有详细日志，方便前端渲染
			if(hasChildren(log_id,daoSupport)) {
				map.put("hasChildren", true);
			}else {
				map.put("hasChildren", false);
			}
			resultList.add(map);
		}
		return resultList;
	}
	
	/**
	 * 
	 * @Description:判断主日志是否具有详细日志
	 * @author hqj
	 * @date 2022年8月29日 上午10:44:51
	 * @param log_id
	 * @param daoSupport
	 * @return
	 */
	private boolean hasChildren(String log_id, DaoSupport daoSupport) {
		boolean result = false;
		String selectSql = "SELECT COUNT(1) FROM T_SYS_OPERATION_LOG_DETAIL T WHERE LOG_ID = ?";
		int count = daoSupport.queryForInt(selectSql,log_id);
		if(count > 0 ) {
			result = true;
		}
		return result;
	}
	
	/**
	 * 
	 * @Description:根据主日志ID获取详细字段变更日志
	 * @author hqj
	 * @date 2022年8月29日 上午10:45:34
	 * @param log_id
	 * @return
	 */
	public List<Map<String, Object>> getSysOperationDetailLog(String log_id) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT T.ID,T.FIELD_CODE,T.FIELD_NAME,T.OLD_VALUE,T.NEW_VALUE FROM T_SYS_OPERATION_LOG_DETAIL T WHERE LOG_ID = ?";
		List<Map<String,Object>> detailLogList = daoSupport.queryForMapList(selectSql,log_id);
		daoSupport.convertMapKey(detailLogList, MapKeyCaseType.LOWER);
		return detailLogList;
	}
}

