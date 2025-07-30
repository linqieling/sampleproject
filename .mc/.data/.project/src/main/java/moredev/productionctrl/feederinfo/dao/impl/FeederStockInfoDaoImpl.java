package moredev.productionctrl.feederinfo.dao.impl;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.productionctrl.feederinfo.dao.IFeederStockInfoDao;
import moredev.productionctrl.feederinfo.model.entity.FeederChanelInfo;
import moredev.productionctrl.feederinfo.model.entity.FeederRepairInfo;
import moredev.productionctrl.feederinfo.model.entity.FeederScrapInfo;
import moredev.productionctrl.feederinfo.model.entity.FeederSnLog;
import moredev.productionctrl.feederinfo.model.entity.FeederStockInfo;
import moredev.productionctrl.feederinfo.model.entity.form.MaintenanceInfoDTO;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class FeederStockInfoDaoImpl extends BaseDaoImpl<FeederStockInfo> implements IFeederStockInfoDao{
	
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public MaintenanceInfoDTO getMaintenanceInfoDTO(String id) {
		// TODO Auto-generated method stub		
		String sql ="select t2.MAINTAIN_ITEM_CODE as MAINTAIN_ITEM_CODE,\r\n" + 
				"       t2.MAINTAIN_CONTENT   as MAINTAIN_CONTENT,\r\n" + 
				"       t2.MAINTAIN_WAY       as MAINTAIN_WAY,\r\n" + 
				"       t2.MAINTAIN_ITEM_NAME as MAINTAIN_ITEM_NAME,\r\n" + 
				"       t1.MAINTAIN_USER      as MAINTAIN_USER,\r\n" + 
				"       t1.MAINTAIN_USER      as MAINTAIN_USER\r\n" + 
				"from T_FEEDER_MAINTAIN_INFO t1\r\n" + 
				"         left join T_FEEDER_MAINTAIN_DETAIL t2 on t1.ID = t2.MAINTAIN_ID\r\n" + 
				"    and t1.DATA_AUTH = t2.DATA_AUTH\r\n" + 
				"where t1.ID =:id;";
		
		Map<String, Object> paramMap = new HashMap<String, Object>();
		
		paramMap.put("id",id);
		
		return daoSupport.queryForBean(sql, paramMap, MaintenanceInfoDTO.class);
	}

	@Override
	public int getFeederStockInfoByFeederSn(String feederSn, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<FeederStockInfo> create = WrapperBuilder.create(FeederStockInfo.class);
		create.eq(FeederStockInfo::getFeederSn, feederSn)
		.eq(FeederStockInfo::getDataAuth,dataAuth);
		int count = (int)daoSupport.count(create);
		return count;
	}

	@Override
	public int getFeederStockInfoByFeederId(String feederId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<FeederStockInfo> create = WrapperBuilder.create(FeederStockInfo.class);
		create.eq(FeederStockInfo::getFeederId, feederId)
		.eq(FeederStockInfo::getDataAuth,dataAuth);
		int count = (int)daoSupport.count(create);
		return count;
	}

	@Override
	public void addFeederChanelInfo(FeederChanelInfo feederChanelInfo) {
		// TODO Auto-generated method stub
		daoSupport.insert(feederChanelInfo);
	}

	@Override
	public void addFeederStockInfo(FeederStockInfo feederStockInfo) {
		// TODO Auto-generated method stub
		daoSupport.insert(feederStockInfo);
	}

	@Override
	public void updateFeederChanelInfo(FeederChanelInfo feederChanelInfo) {
		// TODO Auto-generated method stub
		daoSupport.update(feederChanelInfo);
	}

	@Override
	public FeederStockInfo getFeederStockById(String id) {
		// TODO Auto-generated method stub
		IWrapper<FeederStockInfo> create = WrapperBuilder.create(FeederStockInfo.class);
		create.eq(FeederStockInfo::getId, id);
		FeederStockInfo queryForBean = daoSupport.queryForBean(create);
		return queryForBean;
	}

	@Override
	public void addFeederScrapInfo(FeederScrapInfo feederScrapInfo) {
		// TODO Auto-generated method stub
		daoSupport.insert(feederScrapInfo);
	}

	@Override
	public void updateFeederStockInfo(FeederStockInfo feederStockInfo) {
		// TODO Auto-generated method stub
		daoSupport.update(feederStockInfo);
	}

	@Override
	public void addFeederRepairInfo(FeederRepairInfo feederRepairInfo) {
		// TODO Auto-generated method stub
		daoSupport.insert(feederRepairInfo);
	}

	@Override
	public void addFeederSnLog(FeederSnLog feederSnLog) {
		// TODO Auto-generated method stub
		daoSupport.insert(feederSnLog);
	}

	/**
	 * 判断feeder是否存在
	 * @param feederId
	 * @param dataAuth
	 * @param id
	 * @return
	 * @author mkc
	 * @since 2023年8月11日 下午4:58:24
	 */
	@Override
	public int getFeederStockInfoByFeederIdEdit(String feederId, String dataAuth, String id) {
		IWrapper<FeederStockInfo> create = WrapperBuilder.create(FeederStockInfo.class);
		create.eq(FeederStockInfo::getFeederId, feederId)
		.eq(FeederStockInfo::getDataAuth,dataAuth).neq(FeederStockInfo::getId, id);
		int count = (int)daoSupport.count(create);
		return count;
	}

	/**
	 * 获取FEEDER保养信息
	 *
	 * @param dataAuth
	 * @param feederSn
	 * @param status
	 * @return
	 * @author mkc
	 * @since 2023年8月15日 上午11:13:10
	 */
	@Override
	public List<Map<String, Object>> getFeederInfo(String dataAuth, String feederSn, String status) {
		Map<String, Object> map = new HashMap<>();
		String sql = "select T.ID AS REPAIR_ID,T1.FEEDER_ID,T1.ID,T1.FEEDER_SN ,T.REPORT_TIME,to_char( T.REPORT_TIME, 'yyyy-MM-dd HH24:mi:ss' ) AS REPORT_TIME_FORMAT ,T2.VALUE AS FEEDER_TYPE ,T.REPORT_REASON,T3.NAME||'('||T3.LOGIN_NAME||')' AS REPORTNAME ,T1.PRODUCT_DATE,to_char( T1.PRODUCT_DATE, 'yyyy-MM-dd HH24:mi:ss' ) AS PRODUCT_DATE_FORMAT ,"
				+ "T4.ERROR_NAME AS ERROR_CODE,T.REPAIR_WAY,T.ERROR_RESAON,T.FILE_INFO,T.IMAGE_INFO ,T1.MAINTAIN_TIME, to_char( T1.MAINTAIN_TIME, 'yyyy-MM-dd HH24:mi:ss' ) AS MAINTAIN_TIME_FORMAT "
				+ " ,t5.value as feeder_spec " + "from T_FEEDER_STOCK_INFO  t1 \r\n"
				+ "left join T_FEEDER_REPAIR_INFO t   on t.FEEDER_SN =T1.FEEDER_SN AND T.DATA_AUTH =T1.DATA_AUTH\r\n"
				+ "LEFT JOIN SY_DICT_VAL T2 ON T1.FEEDER_TYPE = T2.CODE AND T2.DICT_CODE = 'FEEDER_TYPE'\r\n"
				+ " LEFT JOIN T_CO_ERROR_CODE T4 ON T.ERROR_CODE = T4.ERROR_CODE AND T.DATA_AUTH=T4.DATA_AUTH "
				+ "LEFT JOIN SY_DICT_VAL T5 ON T1.Feeder_Spec = T5.CODE AND T5.DICT_CODE = 'FEEDER_SPEC' "
				+ " LEFT JOIN SY_USER T3 ON T.REPORT_USER = T3.ID" + " WHERE  1=1  and T1.DATA_AUTH=:dataAuth ";
		if (feederSn != null) {
			sql += " AND T1.FEEDER_SN =:feederSn ";
		}
		if (StrKit.isNotBlank(status)) {
			sql += " and t1.STATUS =:status";
		}
		map.put("dataAuth", dataAuth);
		map.put("feederSn", feederSn);
		map.put("status", status);
		List<Map<String, Object>> resultList = daoSupport.queryForMapList(sql, map);
		return resultList;
	}

	/**
	 * 获取 FEEDER维修信息
	 *
	 * @param dataAuth
	 * @param feederSn
	 * @param status
	 * @return
	 * @author mkc
	 * @since 2023年8月15日 上午11:13:15
	 */
	@Override
	public List<Map<String, Object>> getFeederRepairInfo(String dataAuth, String feederSn, String status) {
		Map<String, Object> map = new HashMap<>();
		String sql = "select T.ID AS REPAIR_ID, T1.FEEDER_ID,T1.ID,T.FEEDER_SN ,T.REPORT_TIME,to_char( T.REPORT_TIME, 'yyyy-MM-dd HH24:mi:ss' ) AS REPORT_TIME_FORMAT ,T2.VALUE AS FEEDER_TYPE,T1.FEEDER_TYPE AS FEEDER_TYPE_VALUE ,T.REPORT_REASON,T3.NAME||'('||T3.LOGIN_NAME||')' AS REPORTNAME ,T1.PRODUCT_DATE,to_char( T1.PRODUCT_DATE, 'yyyy-MM-dd HH24:mi:ss' ) AS PRODUCT_DATE_FORMAT ,"
				+ "T4.ERROR_NAME AS ERROR_CODE,T.REPAIR_WAY,T.ERROR_RESAON,T.FILE_INFO,T.IMAGE_INFO ,T1.MAINTAIN_TIME, to_char( T1.MAINTAIN_TIME, 'yyyy-MM-dd HH24:mi:ss' ) AS MAINTAIN_TIME_FORMAT "
				+ " ,t5.value as feeder_spec " + "from T_FEEDER_REPAIR_INFO t \r\n"
				+ "left join T_FEEDER_STOCK_INFO  t1  on t.FEEDER_SN =T1.FEEDER_SN AND T.DATA_AUTH =T1.DATA_AUTH\r\n"
				+ "LEFT JOIN SY_DICT_VAL T2 ON T1.FEEDER_TYPE = T2.CODE AND T2.DICT_CODE = 'FEEDER_TYPE'\r\n"
				+ " LEFT JOIN T_CO_ERROR_CODE T4 ON T.ERROR_CODE = T4.ERROR_CODE AND T.DATA_AUTH=T4.DATA_AUTH  "
				+ "LEFT JOIN SY_DICT_VAL T5 ON T1.Feeder_Spec = T5.CODE AND T5.DICT_CODE = 'FEEDER_SPEC' "
				+ " LEFT JOIN SY_USER T3 ON T.REPORT_USER = T3.ID" + " WHERE  1=1  and T1.DATA_AUTH=:dataAuth ";
		if (feederSn != null) {
			sql += " AND T1.FEEDER_SN =:feederSn ";
		}
		if (StrKit.isNotBlank(status)) {
			sql += " and t1.STATUS =:status";
		}
		sql +="  ORDER BY t.report_time DESC";
		map.put("dataAuth", dataAuth);
		map.put("feederSn", feederSn);
		map.put("status", status);
		List<Map<String, Object>> resultList = daoSupport.queryForMapList(sql, map);
		return resultList;
	}

	/**
	 *
	 * @MethodName: isMeetDelCondition
	 * @Description: 判断FEEDER台账是否满足删除条件
	 * @author 郭俊雄
	 * @param id
	 * @return boolean
	 * @date 2024-06-24
	 */
	public boolean isMeetDelCondition(String id) {

		FeederStockInfo order =  ServiceFacade.getDaoSupport().queryForBean("SELECT * FROM T_FEEDER_STOCK_INFO WHERE ID = ? ",new Object[] {id}, FeederStockInfo.class);
		//状态满足正常状态
		if("1".equals(order.getStatus())) {
			return true;
		}
		return false;
	}
}
