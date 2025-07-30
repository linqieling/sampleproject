package moredev.datacenter.kbcode.common;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.more.buss.db.kanban.KanbanConfig;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;


public class KbCommonUtil {
	 DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	/**
	 *  获取看板配置的数据
	 */
	public static List<KanbanConfig> getKanbCanConfigInfo() {
		List<KanbanConfig> kanbanConfigs = ServiceFacade.getDaoSupport().findAll(KanbanConfig.class);	
		List<KanbanConfig> configs = kanbanConfigs.stream()
		        .collect(Collectors.toMap(data -> data.getAreaId() + "|" + data.getDataAuth(), data -> data, (existing, replacement) -> existing))
		        .values()
		        .stream()
		        .collect(Collectors.toList());
		return configs;
	}
	
	public static List<KanbanConfig> getKanbCanConfigInfo(String kanbanType) {

		IWrapper<KanbanConfig> wrapper = WrapperBuilder.create(KanbanConfig.class);
		wrapper.eq(KanbanConfig::getKanbanType, kanbanType);
		List<KanbanConfig> kanbanConfigs = ServiceFacade.getDaoSupport().queryForBeanList(wrapper);	
		List<KanbanConfig> configs = kanbanConfigs.stream()
		        .collect(Collectors.toMap(data -> data.getAreaId() + "|" + data.getDataAuth(), data -> data, (existing, replacement) -> existing))
		        .values()
		        .stream()
		        .collect(Collectors.toList());
		return configs;
	}
	
	public static KanbanConfig getKanbCanConfigInfoByKbCode(String kbCode) {
		IWrapper<KanbanConfig> wrapper = WrapperBuilder.create(KanbanConfig.class);
		wrapper.eq(KanbanConfig::getKanbanCode, kbCode);
		KanbanConfig kbKanbanConfig = ServiceFacade.getDaoSupport().queryForBean(wrapper);
		return kbKanbanConfig;
		
	}
	
	/**
	 * 查询看板配置明细人员信息
	 * @param KbCode
	 * @param dataAuth
	 */
	public static List<Map<String, Object>> getKanbCanConfigUserInfo(String kbCode,String dataAuth,String workClass) {
		List<Map<String, Object>> list=new ArrayList<Map<String,Object>>();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();		
		String sql =  "SELECT T.AREA_SN,\n" + 
				"	T.KB_DATA_AUTH,\n" + 
				"	T.KANBAN_NAME,\n" + 
				"	T2.PHOTO_NAME ,\n" + 
				"	T2.NAME USER_NAME,\n" + 
				"	T4.VALUE AS WORK_CLASS,\n" + 
				"	T3.CODE\n" + 
				"FROM\n" + 
				"	T_CO_KANBAN_CONFIG T \n" + 
				"	LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL T3 ON T.ID = T3.CODE\n" + 
				"	LEFT JOIN SY_USER T2 ON T3.NAME_USER = T2.ID \n" + 
				"	LEFT JOIN SY_DICT_VAL T4 \n" + 
				"	 ON T3.WORK_CLASS = T4.CODE \n" + 
				"	AND T4.DICT_CODE = 'CALW_GROUP' \n" + 
				"WHERE  T.KANBAN_CODE = ? \n" + 
				"	AND T.DATA_AUTH =?";
		list = daoSupport.queryForMapList(sql,kbCode,dataAuth);
		if (list.size()> 1) {
			String sql2 =  "SELECT T.AREA_SN,\n" + 
					"	T.KB_DATA_AUTH,\n" + 
					"	T.KANBAN_NAME,\n" + 
					"	T2.PHOTO_NAME ,\n" + 
					"	T2.NAME USER_NAME,\n" + 
					"	T4.VALUE AS WORK_CLASS,\n" + 
					"	T3.CODE\n" + 
					"FROM\n" + 
					"	T_CO_KANBAN_CONFIG T \n" + 
					"	LEFT JOIN T_CO_KANBAN_CONFIG_DETAIL T3 ON T.ID = T3.CODE\n" + 
					"	LEFT JOIN SY_USER T2 ON T3.NAME_USER = T2.ID \n" + 
					"	LEFT JOIN SY_DICT_VAL T4 \n" + 
					"	 ON T3.WORK_CLASS = T4.CODE \n" + 
					"	AND T4.DICT_CODE = 'CALW_GROUP' \n" + 
					"WHERE  T.KANBAN_CODE = ?\n" + 
					"  AND T3.WORK_CLASS =?\n" + 
					"	AND T.DATA_AUTH = ?";
			list = daoSupport.queryForMapList(sql2,kbCode,workClass,dataAuth);
		}			
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

}
