package moredev.productionctrl.feederinfo.dao.impl;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.DateKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.productionctrl.feederinfo.dao.MaintenanceInfoDao;
import moredev.productionctrl.feederinfo.model.entity.FeederMaintainInfo;
import moredev.productionctrl.feederinfo.model.entity.FeederStockInfo;

/**
 * 
 * @Title FEEDER维保信息
 * @description FEEDER维保信息
 * @ClassName MaintenanceInfoDaoImpl.java
 * @author mkc
 * @version 1.0 developer 2023年8月10日 下午5:33:53 created
 * @see MaintenanceInfoDaoImpl.java
 * @since 2023年8月10日 下午5:33:53
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
@Repository
public class MaintenanceInfoDaoImpl extends BaseDaoImpl<FeederMaintainInfo> implements MaintenanceInfoDao {
	DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	 * 获取保养项目列表
	 * @param dataAuth
	 * @return
	 */
	@Override
	public List<Map<String, Object>> getMainTainItemList(String dataAuth) {
		List<Map<String, Object>> mainTainItemList = daoSupport.queryForMapList("select t.id,t.maintain_item_code,t.maintain_item_name,t.maintain_way,t.maintain_content  from T_FEEDER_MAINTAIN_ITEM t"
				+ " WHERE 1=1 and T.DATA_AUTH= ? ", dataAuth);
		return mainTainItemList;
	}

	/**
	 * 获取FEEDER信息
	 * @param feederSn
	 * @param userId
	 * @param dataAuth
	 * @return
	 */
	@Override
	public Map<String, Object> getFeederSnInfo(String feederSn, String userId, String dataAuth) {
		String sql = "SELECT T1.FEEDER_ID,\r\n" + "       T1.ID,\r\n" + "       T1.FEEDER_SN,\r\n"
				+ "       T2.VALUE AS FEEDER_TYPE,\r\n"
				+ "       T3.NAME || '(' || T3.LOGIN_NAME || ')' AS REPORTNAME,\r\n"
				+ "       TO_CHAR(T1.PRODUCT_DATE, 'yyyy-MM-dd HH24:mi:ss') AS PRODUCT_DATE,\r\n"
				+ "       TO_CHAR(T1.MAINTAIN_TIME, 'yyyy-MM-dd HH24:mi:ss') AS MAINTAIN_TIME,\r\n"
				+ "       T5.VALUE AS FEEDER_SPEC " + "  FROM T_FEEDER_STOCK_INFO T1\r\n"
				+ "  LEFT JOIN SY_DICT_VAL T2\r\n" + "    ON T1.FEEDER_TYPE = T2.CODE\r\n"
				+ "   AND T2.DICT_CODE = 'FEEDER_TYPE'\r\n" + "  LEFT JOIN SY_DICT_VAL T5\r\n"
				+ "    ON T1.FEEDER_SPEC = T5.CODE\r\n" + "   AND T5.DICT_CODE = 'FEEDER_SPEC'\r\n"
				+ "  LEFT JOIN SY_USER T3\r\n" + "    ON T3.ID = :userId\r\n"
				+ " WHERE 1 = 1 and T1.DATA_AUTH=:dataAuth AND T1.STATUS = '1' ";
		if (feederSn != null) {
			sql += "AND T1.FEEDER_SN = :feederSn ";
		}
		Map<String, Object> pMap = new HashMap<>();
		pMap.put("userId", userId);
		pMap.put("dataAuth", dataAuth);
		pMap.put("feederSn", feederSn);
		Map<String, Object> feederInfo = daoSupport.queryForMap(sql, pMap);
		return feederInfo;
	}

	/**
	 * 修改feeder信息
	 *
	 * @param feederSn
	 * @param dataAuth
	 * @param maintainUser
	 * @author mkc
	 * @since 2023年8月11日 上午9:44:21
	 */
	@Override
	public FeederStockInfo editFeederInfoWithMaintain(String feederSn, String dataAuth, String maintainUser) {
		//获取feeder信息
		IWrapper<FeederStockInfo> feederStockInfoWrapper = WrapperBuilder.create(FeederStockInfo.class);
		feederStockInfoWrapper.eq(FeederStockInfo::getFeederSn, feederSn)
				.eq(FeederStockInfo::getDataAuth, dataAuth);
		FeederStockInfo feederStockInfo = daoSupport.queryForBean(feederStockInfoWrapper);
		feederStockInfo.setMaintainTime(DateKit.currentTime());
		feederStockInfo.setStatus("1");
		feederStockInfo.setMaintainUser(maintainUser);
		feederStockInfo.setCurrentUseQty(BigDecimal.ZERO);
		daoSupport.update(feederStockInfo);
		return feederStockInfo;
	}
}
