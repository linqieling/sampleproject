package moredev.datacenter.kbcode.workshopcode.dao.impl;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.datacenter.kbcode.workshopcode.dao.WorkShopKbGetInfoDao;
import moredev.datacenter.kbcode.workshopcode.model.entity.*;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class WorkShopKbGetInfoDaoImpl implements WorkShopKbGetInfoDao {
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public List<KbWorkShopBasicInfo> getKbWorkShopBasicInfoByAreaIdAndDataAuth(String workShopId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbWorkShopBasicInfo> wrapper = WrapperBuilder.create(KbWorkShopBasicInfo.class);
		wrapper.eq(KbWorkShopBasicInfo::getWorkShopId, workShopId).eq(KbWorkShopBasicInfo::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbWorkShopMoNumberInfo> getKbWorkShopMoNumberInfoByAreaIdAndDataAuth(String workShopId,
			String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbWorkShopMoNumberInfo> wrapper = WrapperBuilder.create(KbWorkShopMoNumberInfo.class);
		wrapper.eq(KbWorkShopMoNumberInfo::getWorkShopId, workShopId).eq(KbWorkShopMoNumberInfo::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<Map<String, Object>> getKbWorkShopGroupPassInfoByAreaIdAndDataAuth(String workShopId, String dataAuth) {
		String sql = "WITH parent_areas AS (\n" +
				"    SELECT area_sn FROM t_co_area WHERE parent_id = ?\n" +
				"), child_areas AS (\n" +
				"    SELECT area_sn FROM t_co_area WHERE parent_sn IN (SELECT area_sn FROM parent_areas)\n" +
				"       AND area_type = '2' AND data_auth = ?\n" +
				"), filtered_data AS (\n" +
				"    SELECT \n" +
				"        T.group_name,\n" +
				"        CASE\n" +
				"            WHEN COALESCE(SUM(T.OK_QTY + T.NG_QTY), 0) > 0 THEN\n" +
				"                COALESCE(SUM(T.OK_QTY + T.NG_QTY), 0) \n" +
				"            ELSE \n" +
				"                COALESCE(SUM(T.NG_QTY), 0) \n" +
				"        END PASSNUM,\n" +
				"        COALESCE(SUM(T.OK_QTY_2), 0) T_OK_PCS,\n" +
				"        COALESCE(SUM(T.NG_QTY), 0) NG_PCS,\n" +
				"        COALESCE(SUM(T.NG_QTY_2), 0) T_NG_PCS,\n" +
				"        COALESCE(SUM(T.SCRAP_QTY), 0) SCRAP_QTY \n" +
				"    FROM\n" +
				"        T_MID_GROUP_STATISTIC T \n" +
				"    WHERE\n" +
				"        T.GROUP_CODE IN (SELECT area_sn FROM child_areas)\n" +
				"        AND T.DATA_AUTH = ? \n" +
				"        AND T.create_time >= CURRENT_DATE - INTERVAL '0 day'\n" +
				"        AND T.create_time < CURRENT_DATE + INTERVAL '1 day'\n" +
				"    GROUP BY\n" +
				"        T.group_name\n" +
				")\n" +
				"SELECT \n" +
				"    ROW_NUMBER() OVER (ORDER BY group_name) AS SEQ,\n" +
				"    group_name,\n" +
				"    PASSNUM,\n" +
				"    T_OK_PCS,\n" +
				"    NG_PCS,\n" +
				"    T_NG_PCS,\n" +
				"    SCRAP_QTY\n" +
				"FROM filtered_data";
		return daoSupport.queryForMapList(sql, new Object[]{workShopId, dataAuth, dataAuth});
	}

	@Override
	public List<KbWorkShopWarnInfo> getKbWorkShopWarnInfoByAreaIdAndDataAuth(String workShopId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbWorkShopWarnInfo> wrapper = WrapperBuilder.create(KbWorkShopWarnInfo.class);
		wrapper.eq(KbWorkShopWarnInfo::getWorkShopId, workShopId).eq(KbWorkShopWarnInfo::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbWorkShopProductNum> getKbWorkShopProductNumByAreaIdAndDataAuth(String workShopId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbWorkShopProductNum> wrapper = WrapperBuilder.create(KbWorkShopProductNum.class);
		wrapper.eq(KbWorkShopProductNum::getWorkShopId, workShopId).eq(KbWorkShopProductNum::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbWorkShopTopFiveBad> getKbWorkShopTopFiveBadByAreaIdAndDataAuth(String workShopId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbWorkShopTopFiveBad> wrapper = WrapperBuilder.create(KbWorkShopTopFiveBad.class);
		wrapper.eq(KbWorkShopTopFiveBad::getWorkShopId, workShopId).eq(KbWorkShopTopFiveBad::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbWorkShopTimeProduct> getKbWorkShopTimeProductByAreaIdAndDataAuth(String workShopId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbWorkShopTimeProduct> wrapper = WrapperBuilder.create(KbWorkShopTimeProduct.class);
		wrapper.eq(KbWorkShopTimeProduct::getWorkShopId, workShopId).eq(KbWorkShopTimeProduct::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbWorkShopQualityTrend> getKbWorkShopQualityTrendByAreaIdAndDataAuth(String workShopId,
			String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbWorkShopQualityTrend> wrapper = WrapperBuilder.create(KbWorkShopQualityTrend.class);
		wrapper.eq(KbWorkShopQualityTrend::getWorkShopId, workShopId).eq(KbWorkShopQualityTrend::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbWorkShopProductCompare> getKbWorkShopProductCompareByAreaIdAndDataAuth(String workShopId,
			String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbWorkShopProductCompare> wrapper = WrapperBuilder.create(KbWorkShopProductCompare.class);
		wrapper.eq(KbWorkShopProductCompare::getWorkShopId, workShopId).eq(KbWorkShopProductCompare::getDataAuth,
				dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

	@Override
	public List<KbWorkShopPassRate> getKbWorkShopPassRateByAreaIdAndDataAuth(String workShopId, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<KbWorkShopPassRate> wrapper = WrapperBuilder.create(KbWorkShopPassRate.class);
		wrapper.eq(KbWorkShopPassRate::getWorkShopId, workShopId).eq(KbWorkShopPassRate::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(wrapper);
	}

}
