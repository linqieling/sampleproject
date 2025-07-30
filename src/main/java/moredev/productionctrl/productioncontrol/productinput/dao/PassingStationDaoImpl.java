package moredev.productionctrl.productioncontrol.productinput.dao;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.productionctrl.packagemanage.dataacqusitionproject.model.entity.CoTechDcItem;
import moredev.productionctrl.productioncontrol.model.entity.WipDcItemInfo;
import moredev.productionctrl.productioncontrol.productinput.model.vo.PassStationVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author 登录信息
 */
@Repository
public class PassingStationDaoImpl extends BaseDaoImpl<WipTracking> implements IPassingStationDao {

	@Override
	public PassStationVo getTrackIngInfo(String proSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = " SELECT T.*,T2.ITEM_CODE,T2.ITEM_NAME,T2.ITEM_SPEC, T3.ID AS MO_NUMBER_ID"
				+ " FROM T_WIP_TRACKING T "
				+ " LEFT JOIN T_CO_BOM T1 " + " ON T1.ID = T.MODEL_CODE_ID " + " LEFT JOIN T_CO_ITEM T2 "
				+ " ON T2.ID = T1.ITEM_CODE_ID " + " LEFT JOIN T_PM_MO_BASE T3 " + " ON T3.MO_NUMBER = T.MO_NUMBER "
				+ " AND T3.DATA_AUTH = T.DATA_AUTH " + " WHERE T.PRO_SN = ? " + " AND T.DATA_AUTH = ? ";


		return getJdbcDaoSupport().queryForBean(sql, new Object[] { proSn, dataAuth }, PassStationVo.class);
	}


	public int getPassProductt(String moNumer, String groupCode) {
		// TODO Auto-generated method stub
		String sql = " SELECT COALESCE(SUM(OK_QTY + NG_QTY), 0) AS PASS_PRODUCT FROM T_MID_GROUP_STATISTIC WHERE MO_NUMBER = ? AND GROUP_CODE = ?";
		List<Map<String,Object>> list = getJdbcDaoSupport().queryForMapList(sql, new Object[] { moNumer, groupCode });
		if (!list.isEmpty()){
			return Integer.parseInt(list.get(0).get("PASS_PRODUCT").toString());
		}
		return 0;
	}

	public int getLastNum(String scanSn) {
		// TODO Auto-generated method stub
		String sql = " SELECT SUM(OK_QTY + NG_QTY) AS Last_Num FROM T_WIP_TRACKING_LOT WHERE PRO_SN = ?";
		List<Map<String,Object>> list = getJdbcDaoSupport().queryForMapList(sql, new Object[] { scanSn });
		if (!list.isEmpty()){
			return Integer.parseInt(list.get(0).get("Last_Num").toString());
		}
		return 0;
	}
 
	@Override
	public CoTechDcItem getCoTechDcItem(String modelCodeId, String groupId) {
		// TODO Auto-generated method stub
		IWrapper<CoTechDcItem> qWrapper = WrapperBuilder.create(CoTechDcItem.class);
		qWrapper.eq(CoTechDcItem::getModelCodeId, modelCodeId).eq(CoTechDcItem::getGroupId, groupId);
		return getJdbcDaoSupport().queryForBean(qWrapper);
	}

	@Override
	public List<WipDcItemInfo> getWipDcItemInfo(String proSn, String dataAuth, String groupId) {
		IWrapper<WipDcItemInfo> qWrapper = WrapperBuilder.create(WipDcItemInfo.class);
		qWrapper.eq(WipDcItemInfo::getProSn, proSn).eq(WipDcItemInfo::getDataAuth, dataAuth)
				.eq(WipDcItemInfo::getGroupId, groupId);
		return getJdbcDaoSupport().queryForBeanList(qWrapper);
	}

	@Override
	public List<WipDcItemInfo> checkWipDcItemInfo(String proSn, String dataAuth) {
		IWrapper<WipDcItemInfo> qWrapper = WrapperBuilder.create(WipDcItemInfo.class);
		qWrapper.eq(WipDcItemInfo::getProSn, proSn).eq(WipDcItemInfo::getDataAuth, dataAuth)
				.eq(WipDcItemInfo::getIsReq, "Y").isNull(WipDcItemInfo::getItemValue);
		return getJdbcDaoSupport().queryForBeanList(qWrapper);
	}

	@Override
	public List<WipDcItemInfo> getDcItemSubInfo(String tiId) {
		// TODO Auto-generated method stub
		String sql = " SELECT ITEM_NAME,ITEM_TYPE,IS_REQ,ITEM_UNIT,FIXED_VALUE, " + " LOWER_LIMIT,UPPER_LIMIT "
				+ " FROM T_CO_TECH_DC_ITEM_SUB " + " WHERE TI_ID = ? ";
		return getJdbcDaoSupport().queryForBeanList(sql, new Object[] { tiId }, WipDcItemInfo.class);
	}

	@Override
	public void insertWipDcItemInfo(WipDcItemInfo[] itemInfos) {
		// TODO Auto-generated method stub
		getJdbcDaoSupport().insert(itemInfos);
	}

	@Override
	public String passSaveSnAct(String dataAuth, String proSn, String workStationId, String workStationSn,
			String loginName, String locale, String moNumber, String isInput, String nextGroupId) {
		// TODO Auto-generated method stub

		return passSaveSnAct(dataAuth, proSn, workStationId, workStationSn, loginName, locale, moNumber, isInput,
				nextGroupId, null);
	}

	@Override
	public String passSaveSnAct(String dataAuth, String proSn, String workStationId, String workStationSn,
			String loginName, String locale, String moNumber, String isInput, String nextGroupId, String errorCode) {
		// TODO Auto-generated method stub
		Map<String, Object> params = new HashMap<>(10);
		params.put("M_DATA_AUTH", dataAuth);
		params.put("M_SN", proSn);
		params.put("M_WORK_STATIONID", workStationId);
		params.put("M_WORK_STATIONSN", workStationSn);
		params.put("M_EMP", loginName);
		params.put("M_LANG", locale);
		params.put("M_MO_NUMBER", moNumber);
		params.put("M_IS_INPUT", isInput);
		params.put("M_NEXT_GROUP_ID", nextGroupId);
		params.put("M_EC_STR", errorCode);
		Map<String, Object> result = getJdbcDaoSupport().executeProcedure("P_SC_SAVE_SN_ACT", params);
		// 获取结果
		return String.valueOf(result.get("RES"));
	}

	@Override
	public Map<String, Object> scCheckEcAct(String dataAuth, String workStationId, String workStationSn, String proSn,
			String loginName, String errorCode, String local) {
		// 构建参数
		Map<String, Object> params = new HashMap<>(8);
		params.put("M_DATA_AUTH", dataAuth);
		params.put("M_EC", proSn);
		params.put("M_WORK_STATIONID", workStationId);
		params.put("M_WORK_STATIONSN", workStationSn);
		params.put("M_EMP", loginName);
		params.put("M_LANG", local);
		params.put("M_EC_STR", errorCode);
		Map<String, Object> result = getJdbcDaoSupport().executeProcedure("P_SC_CHECK_EC_ACT", params);
		return result;
	}
 
	@Override
	public BigDecimal getPassStationNum(String groupId, String dataAuth) {
		String selectSql = "SELECT SUM(S1.OK_QTY) AS TOTAL_QTY FROM T_MID_GROUP_STATISTIC S1 WHERE S1.GROUP_ID IN (SELECT ID  FROM T_CO_TECHNICS_ROUTE_GROUP S WHERE S.GROUP_ID = ?  ) AND S1.DATA_AUTH = ?";
		DaoSupport daoSupport = getJdbcDaoSupport();
		Map<String, Object> queryForMap = daoSupport.queryForMap(selectSql,new Object[] {groupId,dataAuth});
		queryForMap = daoSupport.convertMapKey(queryForMap, MapKeyCaseType.UPPER);
		BigDecimal res = BigDecimal.ZERO;
		if (null != queryForMap && !queryForMap.isEmpty()) {
			res = new BigDecimal(StrKit.toString(queryForMap.get("TOTAL_QTY")));
		}
		return res;
	}
}
