package moredev.baseinfo.configurationcenter.materiel.materialinfo.dao;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;
import moredev.common.cls.commonmode.CommonDao;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年10月30日 上午11:36:14
 */
public class CoItemDao extends CommonDao {

	/**
	 * 
	 * @Description:根据物料料号获取对应条件的数据数量
	 * @author hqj
	 * @date 2022年12月6日 上午10:28:31
	 * @param itemCode
	 * @param dataAuth
	 * @return
	 */
	public long getCoItemCountByItemCode(String itemCode, String dataAuth) {
		IWrapper<CoItem> queryWrapper = WrapperBuilder.create(CoItem.class);
		queryWrapper.eq(CoItem::getItemCode, itemCode).eq(CoItem::getDataAuth, dataAuth);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		long count = daoSupport.count(queryWrapper);
		return count;
	}

//
//	/**
//	 * 
//	 * @Description:根据主键获取T_CO_ITEM_EXTEND表中的数据，返回CoItemExtend对象
//	 * @author hqj
//	 * @date 2022年10月31日 上午9:53:10
//	 * @param id
//	 * @return
//	 */
//	public CoItemExtend getCoItemExtendById(String id) {
//		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
//		CoItemExtend coItemExtend = daoSupport.find(id, CoItemExtend.class);
//		return coItemExtend;
//	}
	
	public List<CoItem> getCoItemInfo(String lastTime){
		String sql = "SELECT *\r\n" + 
				"  FROM T_CO_ITEM " ;
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map<String, Object>> tempItemInfoMap = new ArrayList<Map<String, Object>>();
		if(StringUtils.isNotBlank(lastTime)) {
			String dbType = daoSupport.getDbType().getName();
			if("pg".equals(dbType)) {
				sql += " WHERE (CREATE_TIME::TIMESTAMP >= TO_TIMESTAMP(?,'yyyy/mm/dd hh24:mi:ss') AND EDIT_TIME IS NULL)\r\n" + 
						"    OR (EDIT_TIME ::TIMESTAMP>= TO_TIMESTAMP(?,'yyyy/mm/dd hh24:mi:ss'))\r\n";
			}else {
				sql += " WHERE (CREATE_TIME >= TO_DATE(?,'yyyy/mm/dd hh24:mi:ss') AND EDIT_TIME IS NULL)\r\n" + 
						"    OR (EDIT_TIME >= TO_DATE(?,'yyyy/mm/dd hh24:mi:ss'))\r\n";
			}
			return daoSupport.queryForBeanList(sql,new Object[]{lastTime,lastTime},CoItem.class);
		}else {
			return daoSupport.queryForBeanList(sql,CoItem.class);
		}
	}
	
	public List<CoItemExtend> getCoItemExtendInfo(String lastTime){
		String sql = "SELECT *\r\n" + 
				"  FROM T_CO_ITEM_EXTEND\r\n";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map<String, Object>> tempItemExtendList = new ArrayList<Map<String, Object>>();
		if(StringUtils.isNotBlank(lastTime)) {
			String dbType = daoSupport.getDbType().getName();
			if("pg".equals(dbType)) {
				sql += " WHERE (CREATE_TIME::TIMESTAMP >= TO_TIMESTAMP(?,'yyyy/mm/dd hh24:mi:ss') AND EDIT_TIME IS NULL)\r\n" + 
						"    OR (EDIT_TIME ::TIMESTAMP>= TO_TIMESTAMP(?,'yyyy/mm/dd hh24:mi:ss'))\r\n";
			}else {
				sql += " WHERE (CREATE_TIME >= TO_DATE(?,'yyyy/mm/dd hh24:mi:ss') AND EDIT_TIME IS NULL)\r\n" + 
						"    OR (EDIT_TIME >= TO_DATE(?,'yyyy/mm/dd hh24:mi:ss'))\r\n";
			}
			return daoSupport.queryForBeanList(sql,new Object[]{lastTime,lastTime},CoItemExtend.class);
		}else {
			return daoSupport.queryForBeanList(sql,CoItemExtend.class);
		}
	}

	public List<CoItem> getDelCoItemInfo(String lastTime) {
		// TODO Auto-generated method stub

		String sql = "SELECT ITEM_ID AS ID \r\n" + "  FROM T_CO_ITEM_LOG ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map<String, Object>> tempItemInfoMap = new ArrayList<Map<String, Object>>();
		if (StringUtils.isNotBlank(lastTime)) {
			String dbType = daoSupport.getDbType().getName();
			if ("pg".equals(dbType)) {
				sql += " WHERE (CREATE_TIME::TIMESTAMP >= TO_TIMESTAMP(?,'yyyy/mm/dd hh24:mi:ss') AND EDIT_TIME IS NULL)\r\n"
						+ "    OR (EDIT_TIME ::TIMESTAMP>= TO_TIMESTAMP(?,'yyyy/mm/dd hh24:mi:ss'))\r\n";
			} else {
				sql += " WHERE (CREATE_TIME >= TO_DATE(?,'yyyy/mm/dd hh24:mi:ss') AND EDIT_TIME IS NULL)\r\n"
						+ "    OR (EDIT_TIME >= TO_DATE(?,'yyyy/mm/dd hh24:mi:ss'))\r\n";
			}
			return daoSupport.queryForBeanList(sql, new Object[] { lastTime, lastTime }, CoItem.class);
		} else {
			return daoSupport.queryForBeanList(sql, CoItem.class);
		}

	}

}

