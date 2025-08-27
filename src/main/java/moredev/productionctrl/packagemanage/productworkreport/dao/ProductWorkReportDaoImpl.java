package moredev.productionctrl.packagemanage.productworkreport.dao;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.customer.func.CustomerInsertHandler;
import com.more.mes.util.log.BussLogger;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.datacenter.production.model.entity.MidSpotItemInfo;
import moredev.datacenter.production.model.entity.WipStationItem;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnline;
import moredev.mesinfo.productionplan.productiontasks.model.vo.EsopInfoVo;
import moredev.mesinfo.productionplan.productiontasks.model.vo.PmProjectDetailVo;
import moredev.mesinfo.productionplan.productiontasks.model.vo.ProcessPassVo;
import moredev.mjlife.mjinfo.model.entity.MjInfo;
import moredev.productionctrl.packagemanage.dataacqusitionproject.model.entity.CoTechDcItemSub;
import moredev.productionctrl.packagemanage.productworkreport.model.entity.WipTrackingLot;
import moredev.productionctrl.packagemanage.productworkreport.model.vo.FeedInfoVo;
import moredev.productionctrl.packagemanage.productworkreport.model.vo.MoInfoVo;
import moredev.productionctrl.packagemanage.productworkreport.model.vo.UpFileVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import moredev.suhclass.equipment.model.entity.CoMoldOnlin;
import moredev.wmsinfo.msdmanagement.model.entity.WmsMsdInfo;
import moredev.wmsinfo.msdmanagement.model.entity.WmsMsdRuleDetail;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sync.SyncBase;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.*;

public class ProductWorkReportDaoImpl extends BaseDaoImpl implements IProductWorkReportDao {

	private final Log log = LogFactory.getLog(ProductWorkReportDaoImpl.class);
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public List<Map<String, Object>> getGroupInfo(String moId, String dataAuth) {
		String sql = "SELECT T.*\r\n" + "  FROM (SELECT B.ID,\r\n" + "               A.ID AS ROUTE_GROUP_ID,\r\n"
				+ "               A.GROUP_ID,\r\n" + "               A.GROUP_CODE,\r\n"
				+ "               A.GROUP_NAME,\r\n"+ "               E.AREA_NAME,\r\n"  + "               D.GROUP_TYPE,\r\n"
				//+ "               --SUM(COALESCE(C.OK_QTY, 0)) OK_QTY,\r\n"
				//+ "               --SUM(COALESCE(C.NG_QTY, 0)) NG_QTY,\r\n"
				+ "               COALESCE(C.OK_QTY, 0) OK_QTY,\r\n"
				+ "               COALESCE(C.NG_QTY, 0) NG_QTY,\r\n"
				+ "               A.GROUP_REAL_SEQ AS GROUP_SEQ\r\n"
				+ "          FROM T_CO_TECHNICS_ROUTE_GROUP A\r\n" + "          JOIN T_PM_MO_BASE B\r\n"
				+ "            ON B.TECH_ID = A.TECH_ID\r\n" + "           AND B.DATA_AUTH = A.DATA_AUTH\r\n"
				+ "          LEFT JOIN ( SELECT \n" +
				"\t\t\t\tmo_Id,\n" +
				"\t\t\t\tGROUP_ID,\n" +
				"\t\t\t\tDATA_AUTH,\n" +
				"\t\t\t\tSUM( COALESCE ( ok_qty, 0 ) ) ok_qty,\n" +
				"\t\t\t\tSUM( COALESCE ( ng_qty, 0 ) ) ng_qty \n" +
				"\t\t\tFROM\n" +
				"\t\t\t\tT_WIP_TRACKING_LOT \n" +
				"\t\t\tGROUP BY mo_Id,GROUP_ID,DATA_AUTH ) C\r\n" + "            ON C.MO_ID = B.ID\r\n"
				+ "           AND C.GROUP_ID = A.ID\r\n" + "           AND C.DATA_AUTH = A.DATA_AUTH\r\n"
				+ "          LEFT JOIN T_CO_GROUP D\r\n" + "            ON A.GROUP_CODE = D.GROUP_CODE\r\n"
				+ "           AND A.DATA_AUTH = D.DATA_AUTH\r\n"
				+ "           LEFT JOIN T_CO_AREA E ON B.AREA_ID = E.PARENT_ID\r\n"+ "           AND A.GROUP_CODE = E.group_code\r\n"
				+ "         WHERE D.GROUP_TYPE <> '3'\r\n"
				+ "           AND B.ID = ?\r\n" + "           AND A.DATA_AUTH = ?\r\n" + "         GROUP BY B.ID,\r\n"
				+ "                  A.ID,\r\n" + "                  A.GROUP_ID,\r\n"
				+ "                  A.GROUP_CODE,\r\n" + "                  A.GROUP_NAME,\r\n"+ "                  E.AREA_NAME,\r\n"
				+ "                  C.OK_QTY,\r\n"+ "                  C.NG_QTY,\r\n"
				+ "                  D.GROUP_TYPE,\r\n" + "                  A.GROUP_REAL_SEQ) T\r\n"
				+ " ORDER BY T.GROUP_SEQ\r\n";
		List<Map<String,Object>> mList  = daoSupport.queryForMapList(sql, moId, dataAuth);

		mList = daoSupport.convertMapKey(mList, MapKeyCaseType.UPPER);
		return mList;
	}

	@Override
	public List<Map<String, Object>> getUserWork(String userId, String moId, String groupId, String dataAuth) {
		Map map = new HashMap();
		String sql = "SELECT A.DATA_AUTH,\r\n" + "       A.USER_ID,\r\n" + "       C.ID         AS WORK_STATION_ID,\r\n"
				+ "       C.AREA_SN    AS WORK_STATION_SN,\r\n" + "       C.AREA_NAME  AS WORK_STATION_NAME,\r\n"
				+ "       C.GROUP_CODE,\r\n"+ "      D.group_type AS GROUP_TYPE,\r\n" + "       D.ID         AS GROUP_ID\r\n";
				if(StrKit.isNotBlank(moId)){
					sql += "       ,tci.pack_num\r\n";
				}
				sql += "  FROM T_CO_USER_COMPETENCE A\r\n" + "  JOIN T_CO_USER_WORK B\r\n"
				+ "    ON B.COMPETENCE_ID = A.ID\r\n" + "   AND B.DATA_AUTH = A.DATA_AUTH\r\n"
				+ "  JOIN T_CO_AREA C\r\n" + "    ON C.AREA_SN = B.WORK_CODE\r\n" + "   AND C.AREA_TYPE = '2'\r\n"
				+ "   AND C.DATA_AUTH = A.DATA_AUTH\r\n" + "  JOIN T_CO_GROUP D\r\n"
				+ "    ON D.GROUP_CODE = C.GROUP_CODE\r\n" + "   AND D.DATA_AUTH = A.DATA_AUTH\r\n";
		String joinSql = "";
		String whereSql = " WHERE A.DATA_AUTH = :dataAuth\r\n" + "   AND D.ID = :groupId\r\n";
		map.put("dataAuth", dataAuth);
		map.put("groupId", groupId);
		String orderSql = " ORDER BY C.AREA_SN\r\n";

		if (StrKit.isNotBlank(userId)) {
			whereSql += "   AND A.USER_ID = :userId\r\n";
			map.put("userId", userId);
		}
		if (StrKit.isNotBlank(moId)) {
			joinSql += "   JOIN T_PM_MO_BASE E\r\n" + "    ON E.AREA_ID = C.PARENT_ID\r\n"
					+ "   AND E.DATA_AUTH = A.DATA_AUTH\r\n"
					+ "   JOIN T_CO_BOM TCB ON E.model_code_id = tcb.id\r\n"
					+ "   JOIN t_co_item tci ON tcb.item_code_id = tci.id\r\n";
			whereSql += "   AND E.ID = :moId\r\n";
			map.put("moId", moId);
		}
		sql = sql + joinSql + whereSql + orderSql;
//		BussLogger.productInfo(this.getClass(), "getUserWork sql------:" + sql);
		log.info("[批次报工]------------------》：sql"+sql);
		log.info("[批次报工]------------------》：map"+map);
		List<Map<String,Object>> mList = daoSupport.queryForMapList(sql, map);
		mList = daoSupport.convertMapKey(mList, MapKeyCaseType.UPPER);
		return mList;
	}

	public void saveTrackingLot(String id, String dataAuth, Date createTime, String createUser, String proSn,
			String groupId, BigDecimal okQty, BigDecimal ngQty, Date reportTime, String reportUser,
			BigDecimal workTimes, String errorCode, String errorName, String groupName, String moId,String actualWeight) {
		WipTrackingLot wipTrackingLot = new WipTrackingLot();
		wipTrackingLot.setId(id);
		wipTrackingLot.setDataAuth(dataAuth);
		wipTrackingLot.setCreateTime(createTime);
		wipTrackingLot.setCreateUser(createUser);
		wipTrackingLot.setProSn(proSn);
		wipTrackingLot.setGroupId(groupId);
		wipTrackingLot.setOkQty(okQty);
		wipTrackingLot.setNgQty(ngQty);
		wipTrackingLot.setReportTime(reportTime);
		wipTrackingLot.setReportUser(reportUser);
		wipTrackingLot.setWorkTimes(workTimes);
		wipTrackingLot.setErrorCode(errorCode);
		wipTrackingLot.setErrorName(errorName);
		wipTrackingLot.setGroupName(groupName);
		wipTrackingLot.setMoId(moId);
		wipTrackingLot.setActualWeight(actualWeight);
		daoSupport.insert(wipTrackingLot);
	}

	/**
	 * @Description: 获取上一工序良品数之和
	 * @Param: moNumber 制令单 dataAuth 组织机构
	 * @Return: map
	 * @Author: csj
	 * @ChangeLog: 2023-03-27 csj 创建方法
	 * 
	 */ 
	public Map<String, Object> getlastOkQtyTotal(String moId, String groupId, String dataAuth) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = "SELECT SUM(COALESCE(C.OK_QTY, 0)) TOTAL_QTY\r\n" + "  FROM T_CO_TECHNICS_ROUTE_CONTROL T\r\n"
				+ "  LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T2\r\n" + "    ON T.TECH_ID = T2.TECH_ID\r\n"
				+ "   AND T.SOURCE_ID = T2.ID\r\n" + "  LEFT JOIN T_CO_GROUP T3\r\n" + "    ON T2.GROUP_ID = T3.ID\r\n"
				+ "  LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T4\r\n" + "    ON T.TARGET_ID = T4.ID\r\n"
				+ "  LEFT JOIN T_CO_TECHNICS T5\r\n" + "    ON T.TECH_ID = T5.ID\r\n"
				+ "  LEFT JOIN T_PM_MO_BASE T6\r\n" + "    ON T5.ID = T6.TECH_ID\r\n"
				+ "  LEFT JOIN T_WIP_TRACKING_LOT C\r\n" + "    ON C.MO_ID = T6.ID\r\n"
				+ "   AND C.GROUP_ID = T2.ID\r\n" + "   AND C.DATA_AUTH = T.DATA_AUTH\r\n" + " WHERE T6.ID = ?\r\n"
				+ "   AND T4.ID = ?\r\n" + "   AND T.DATA_AUTH = ?";
		 Map<String, Object> mMap  = daoSupport.queryForMap(sql, new Object[] { moId, groupId, dataAuth });
		 mMap = daoSupport.convertMapKey(mMap, MapKeyCaseType.UPPER);
		 return mMap;
		

	}


	/**
	 * 产品
	 * @Description: 获取上一工序良品数之和
	 * @Param: moNumber 制令单 dataAuth 组织机构
	 * @Return: map
	 * @Author: 林茄玲 
	 * @ChangeLog: 2023-03-27 csj 创建方法
	 *
	 */
	public Map<String, Object> getProductlastOkQtyTotal(String moId, String groupId, String dataAuth) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = "SELECT SUM(COALESCE(C.PRO_QTY, 0) - COALESCE(C.NG_QTY, 0)) TOTAL_QTY\r\n" + "  FROM T_CO_TECHNICS_ROUTE_CONTROL T\r\n"
				+ "  LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T2\r\n" + "    ON T.TECH_ID = T2.TECH_ID\r\n"
				+ "   AND T.SOURCE_ID = T2.ID\r\n" + "  LEFT JOIN T_CO_GROUP T3\r\n" + "    ON T2.GROUP_ID = T3.ID\r\n"
				+ "  LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T4\r\n" + "    ON T.TARGET_ID = T4.ID\r\n"
				+ "  LEFT JOIN T_CO_TECHNICS T5\r\n" + "    ON T.TECH_ID = T5.ID\r\n"
				+ "  LEFT JOIN T_PM_MO_BASE T6\r\n" + "    ON T5.ID = T6.TECH_ID\r\n"
				+ "  LEFT JOIN T_WIP_TRACKING C\r\n" + "    ON C.MO_NUMBER = T6.MO_NUMBER\r\n"
				+ "   AND C.GROUP_ID = T2.ID\r\n" + "   AND C.DATA_AUTH = T.DATA_AUTH\r\n" + " WHERE T6.ID = ?\r\n"
				+ "   AND T4.ID = ?\r\n" + "   AND T.DATA_AUTH = ?";
		Map<String, Object> mMap  = daoSupport.queryForMap(sql, new Object[] { moId, groupId, dataAuth });
		mMap = daoSupport.convertMapKey(mMap, MapKeyCaseType.UPPER);
		return mMap;


	}

	/**
	 * @Description: 获取当前工序已过站数量
	 * @Param: moNumber 制令单 dataAuth 组织机构
	 * @Return: map
	 * @Author: csj
	 * @ChangeLog: 2023-03-27 csj 创建方法
	 *
	 */
	public Map<String, Object> getPassQtyTotal(String moId, String groupId, String dataAuth) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = "SELECT SUM(T.PRO_QTY) + SUM(COALESCE(T.NG_QTY, 0)) PASS_QTY\r\n" + "  FROM T_WIP_DETAIL T\r\n"
				+ "  LEFT JOIN T_WIP_TRACKING T8\r\n" + "    ON T.PRO_SN = T8.PRO_SN\r\n"
				+ "   AND T8.DATA_AUTH = T.DATA_AUTH\r\n" + "  LEFT JOIN T_PM_MO_BASE T2\r\n"
				+ "    ON T8.MO_NUMBER = T2.MO_NUMBER\r\n" + "   AND T.DATA_AUTH = T2.DATA_AUTH\r\n"
				+ " WHERE T2.ID = ?\r\n" + "   AND T.GROUP_ID = ?\r\n" + "   AND T.DATA_AUTH = ?\r\n";

		 Map<String, Object> mMap  = daoSupport.queryForMap(sql, new Object[] { moId, groupId, dataAuth });
		 mMap = daoSupport.convertMapKey(mMap, MapKeyCaseType.UPPER);
		 return mMap;

	}

	/**
	 * @Description: 获取制令单计划数
	 * @Param: moNumber 制令单 dataAuth 组织机构
	 * @Return: map
	 * @Author: csj
	 * @ChangeLog: 2023-03-27 csj 创建方法
	 *
	 */
	public Map<String, Object> getMoPlanQty(String moId, String dataAuth) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = "SELECT COALESCE(T.PLAN_QTY, 0) PLAN_QTY FROM T_PM_MO_BASE T WHERE T.ID=? AND T.DATA_AUTH=?";
		Map<String, Object> mMap  = daoSupport.queryForMap(sql, new Object[] { moId, dataAuth });
		mMap = daoSupport.convertMapKey(mMap, MapKeyCaseType.UPPER);
		return mMap; 

	}

	/**
	 * @Description: 获取物料作业信息
	 * @Param: moNumber 制令单 dataAuth 组织机构
	 * @Return: map
	 * @Author: csj
	 * @ChangeLog: 2023-03-27 csj 创建方法
	 *
	 */
	public List<Map<String, Object>> getWipStationItemList(String moNumber, String workStationId, String dataAuth) {
		return getWipStationItemList(moNumber, workStationId, dataAuth, null);
	}

	/**
	 * @Description: 获取物料作业信息
	 * @Param: moNumber 制令单 dataAuth 组织机构
	 * @Return: map
	 * @Author: csj
	 * @ChangeLog: 2023-03-27 csj 创建方法
	 *
	 */
	public List<Map<String, Object>> getWipStationItemList(String moNumber, String workStationId, String dataAuth,
			String actionType) {
		Map map = new HashMap();
		String sql = "select * from (SELECT T.ID,\r\n" + "       T.IS_ONLINE,\r\n" + "       T.ITEM_SN,\r\n"
				+ "       T2.ITEM_CODE,\r\n" + "       T2.ITEM_NAME,\r\n"
				+ "       COALESCE(T.ITEM_QTY, 0) ITEM_QTY,\r\n" + "       T.ITEM_LOT,\r\n"
				+ "       T3.VALUE ACTION_TYPE,\r\n" + "       T4.NAME CREATE_USER,\r\n"
				+ "       TO_CHAR(T.CREATE_TIME, 'YYYYMMDD HH24:MI:SS') CREATE_TIME,\r\n"
				+ "       T.ITEM_CODE_ID,T10.IS_OPTIONAL,\r\n" + "       CASE\r\n"
				+ "         WHEN T10.IS_OPTIONAL = 'N' THEN\r\n" + "          NULL\r\n"
				+ "         WHEN (T10.IS_OPTIONAL = 'Y' AND T.IS_SC_USE = 'Y') THEN\r\n" + "          'Y'\r\n"
				+ "         WHEN T.IS_SC_USE = 'N' THEN\r\n" + "          'N'\r\n" + "         ELSE\r\n"
				+ "          NULL\r\n" + "       END AS IS_SC_USE,\r\n" + "       CASE\r\n"
				+ "         WHEN COALESCE(T11.ID, '') = '' THEN\r\n" + "          'N'\r\n"
				+ "         WHEN COALESCE(T11.ID, '') <> '' THEN\r\n" + "          'Y'\r\n" + "         ELSE\r\n"
				+ "          'N'\r\n" + "       END AS IS_REPLACE_ITEM,\r\n" + "       T10.CONTROL_QTY ITEM_USE_QTY\r\n"
				+ "  FROM T_WIP_STATION_ITEM t\r\n" + "  LEFT JOIN T_CO_ITEM T2\r\n"
				+ "    ON T.ITEM_CODE_ID = T2.ID\r\n" + "  LEFT JOIN SY_DICT_VAL T3\r\n"
				+ "    ON T.ACTION_TYPE = T3.CODE\r\n" + "   AND T3.DICT_CODE = 'ACTION_TYPE'\r\n"
				+ "  LEFT JOIN SY_USER T4\r\n" + "    ON T.CREATE_USER = T4.ID\r\n" + "  LEFT JOIN T_PM_MO_BASE T5\r\n"
				+ "    ON T.MO_NUMBER = T5.MO_NUMBER\r\n" + "   AND T.DATA_AUTH = T5.DATA_AUTH\r\n"
				+ "  LEFT JOIN T_PM_PROJECT_DETAIL A\r\n" + "    ON T5.PROJECT_ID = A.PROJECT_ID\r\n"
				+ "   AND T.ITEM_CODE_ID = A.ITEM_CODE_ID\r\n" + "  LEFT JOIN T_CO_AREA T6\r\n"
				+ "    ON T.WORKSTATION_ID = T6.ID\r\n" + "  LEFT JOIN T_CO_GROUP T7\r\n"
				+ "    ON T6.GROUP_CODE = T7.GROUP_CODE\r\n" + "   AND T.DATA_AUTH = T7.DATA_AUTH\r\n"
				+ "  LEFT JOIN T_CO_BOM T8\r\n" + "    ON T5.MODEL_CODE_ID = T8.ID\r\n"
				+ "  LEFT JOIN T_CO_TECH_ITEM T9\r\n" + "    ON T8.ID = T9.MODEL_CODE_ID\r\n"
				+ "   AND T7.ID = T9.GROUP_ID\r\n" + "  LEFT JOIN T_CO_TECH_ITEM_SUB T10\r\n"
				+ "    ON T9.ID = T10.TI_ID\r\n" + "   AND T.ITEM_CODE_ID = T10.ITEM_CODE_ID\r\n"
				+ "  LEFT JOIN T_CO_ITEM_REPLACE T11\r\n" + "    ON T.ITEM_CODE_ID = T11.REPLACE_ITEM_ID\r\n"
				+ " AND 1=CASE WHEN ((T11.REPLACE_TYPE = '2' and A.PROJECT_ID = T11.PROJECT_ID) OR T11.REPLACE_TYPE = '1') THEN 1 ELSE 0 END\r\n"
				+ " WHERE T.MO_NUMBER = :moNumber\r\n" + "   AND T.DATA_AUTH = :dataAuth\r\n";
		if (StrKit.isNotBlank(workStationId)) {
			sql += " AND T.WORKSTATION_ID =:workStationId ";
			map.put("workStationId", workStationId);
		}
		if (StrKit.isNotBlank(actionType)) {
			sql += " AND T.ACTION_TYPE in ('0','2') ";
			map.put("actionType", actionType);
		}
//		sql += "UNION ALL\r\n" + "SELECT T.ID,\r\n" + "       T.IS_ONLINE,\r\n" + "       T.ITEM_SN,\r\n"
//				+ "       T2.ITEM_CODE,\r\n" + "       T2.ITEM_NAME,\r\n"
//				+ "       COALESCE(T.ITEM_QTY, 0) ITEM_QTY,\r\n" + "       T.ITEM_LOT,\r\n"
//				+ "       T3.VALUE ACTION_TYPE,\r\n" + "       T4.NAME CREATE_USER,\r\n"
//				+ "       TO_CHAR(T.CREATE_TIME, 'YYYYMMDD HH24:MI:SS') CREATE_TIME,\r\n"
//				+ "       T.ITEM_CODE_ID,T10.IS_OPTIONAL,\r\n" + "       CASE\r\n"
//				+ "         WHEN T10.IS_OPTIONAL = 'N' THEN\r\n" + "          NULL\r\n"
//				+ "         WHEN (T10.IS_OPTIONAL = 'Y' AND T.IS_SC_USE = 'Y') THEN\r\n" + "          'Y'\r\n"
//				+ "         WHEN T.IS_SC_USE = 'N' THEN\r\n" + "          'N'\r\n" + "         ELSE\r\n"
//				+ "          NULL\r\n" + "       END AS IS_SC_USE,\r\n" + "       CASE\r\n"
//				+ "         WHEN COALESCE(T11.ID, '') = '' THEN\r\n" + "          'N'\r\n"
//				+ "         WHEN COALESCE(T11.ID, '') <> '' THEN\r\n" + "          'Y'\r\n" + "         ELSE\r\n"
//				+ "          'N'\r\n" + "       END AS IS_REPLACE_ITEM,\r\n" + "       T10.CONTROL_QTY ITEM_USE_QTY\r\n"
//				+ "  FROM T_WIP_STATION_ITEM_LOG t\r\n" + "  LEFT JOIN T_CO_ITEM T2\r\n"
//				+ "    ON T.ITEM_CODE_ID = T2.ID\r\n" + "  LEFT JOIN SY_DICT_VAL T3\r\n"
//				+ "    ON T.ACTION_TYPE = T3.CODE\r\n" + "   AND T3.DICT_CODE = 'ACTION_TYPE'\r\n"
//				+ "  LEFT JOIN SY_USER T4\r\n" + "    ON T.CREATE_USER = T4.ID\r\n" + "  LEFT JOIN T_PM_MO_BASE T5\r\n"
//				+ "    ON T.MO_NUMBER = T5.MO_NUMBER\r\n" + "   AND T.DATA_AUTH = T5.DATA_AUTH\r\n"
//				+ "  LEFT JOIN T_PM_PROJECT_DETAIL A\r\n" + "    ON T5.PROJECT_ID = A.PROJECT_ID\r\n"
//				+ "   AND T.ITEM_CODE_ID = A.ITEM_CODE_ID\r\n" + "  LEFT JOIN T_CO_AREA T6\r\n"
//				+ "    ON T.WORKSTATION_ID = T6.ID\r\n" + "  LEFT JOIN T_CO_GROUP T7\r\n"
//				+ "    ON T6.GROUP_CODE = T7.GROUP_CODE\r\n" + "   AND T.DATA_AUTH = T7.DATA_AUTH\r\n"
//				+ "  LEFT JOIN T_CO_BOM T8\r\n" + "    ON T5.MODEL_CODE_ID = T8.ID\r\n"
//				+ "  LEFT JOIN T_CO_TECH_ITEM T9\r\n" + "    ON T8.ID = T9.MODEL_CODE_ID\r\n"
//				+ "   AND T7.ID = T9.GROUP_ID\r\n" + "  LEFT JOIN T_CO_TECH_ITEM_SUB T10\r\n"
//				+ "    ON T9.ID = T10.TI_ID\r\n" + "   AND T.ITEM_CODE_ID = T10.ITEM_CODE_ID\r\n"
//				+ "  LEFT JOIN T_CO_ITEM_REPLACE T11\r\n" + "    ON T.ITEM_CODE_ID = T11.REPLACE_ITEM_ID\r\n"
//				+ " WHERE T.MO_NUMBER = :moNumber\r\n" + "   AND T.DATA_AUTH = :dataAuth\r\n";
//		if (StrKit.isNotBlank(workStationId)) {
//			sql += " AND T.WORKSTATION_ID =:workStationId ";
//			map.put("workStationId", workStationId);
//		}
//		if (StrKit.isNotBlank(actionType)) {
//			sql += " AND T.ACTION_TYPE =:actionType ";
//			map.put("actionType", actionType);
//		}
		sql += " ) T order by T.ACTION_TYPE,T.CREATE_TIME ";
		map.put("moNumber", moNumber);
		map.put("dataAuth", dataAuth);
		sql = sql;
		List<Map<String,Object>> mList = daoSupport.queryForMapList(sql, map);
		mList = daoSupport.convertMapKey(mList, MapKeyCaseType.UPPER);
		return mList;
	}

	/**
	 * @Description: 获取物料作业信息
	 * @Param: moNumber 制令单 dataAuth 组织机构
	 * @Return: map
	 * @Author: csj
	 * @ChangeLog: 2023-03-27 csj 创建方法
	 *
	 */
	public List<Map<String, Object>> getWipStationItemListNoLog(String moNumber, String workStationId, String dataAuth,
			String actionType) {
		Map map = new HashMap();
		String sql = "select * from (SELECT T.ID,\r\n" + "       T.IS_ONLINE,\r\n" + "       T.ITEM_SN,\r\n"
				+ "       T2.ITEM_CODE,\r\n" + "     T2.ITEM_SPEC,T2.ITEM_NAME,\r\n"
				+ "       COALESCE(T.ITEM_QTY, 0) ITEM_QTY,\r\n" + "       T.ITEM_LOT,\r\n"
				+ "       T3.VALUE ACTION_TYPE,\r\n" + "       T4.NAME CREATE_USER,\r\n"
				+ "       TO_CHAR(T.CREATE_TIME, 'YYYY-MM-DD HH24:MI:SS') CREATE_TIME,\r\n"
				+ "       T.ITEM_CODE_ID,T10.IS_OPTIONAL,\r\n" + "       CASE\r\n"
				+ "         WHEN T10.IS_OPTIONAL = 'N' THEN\r\n" + "          NULL\r\n"
				+ "         WHEN (T10.IS_OPTIONAL = 'Y' AND T.IS_SC_USE = 'Y') THEN\r\n" + "          'Y'\r\n"
				+ "         WHEN T.IS_SC_USE = 'N' THEN\r\n" + "          'N'\r\n" + "         ELSE\r\n"
				+ "          NULL\r\n" + "       END AS IS_SC_USE,\r\n" + "       CASE\r\n"
				+ "         WHEN COALESCE(T11.ID, '') = '' THEN\r\n" + "          'N'\r\n"
				+ "         WHEN COALESCE(T11.ID, '') <> '' THEN\r\n" + "          'Y'\r\n" + "         ELSE\r\n"
				+ "          'N'\r\n" + "       END AS IS_REPLACE_ITEM,T.ITEM_CODE_STATION,\r\n"
				+ "       T10.CONTROL_QTY ITEM_USE_QTY\r\n"
				+ "  FROM V_WIP_STATION_ITEM t\r\n" + "  LEFT JOIN T_CO_ITEM T2\r\n"
				+ "    ON T.ITEM_CODE_ID = T2.ID\r\n" + "  LEFT JOIN SY_DICT_VAL T3\r\n"
				+ "    ON T.ACTION_TYPE = T3.CODE\r\n" + "   AND T3.DICT_CODE = 'ACTION_TYPE'\r\n"
				+ "  LEFT JOIN SY_USER T4\r\n" + "    ON T.CREATE_USER = T4.ID\r\n" + "  LEFT JOIN T_PM_MO_BASE T5\r\n"
				+ "    ON T.MO_NUMBER = T5.MO_NUMBER\r\n" + "   AND T.DATA_AUTH = T5.DATA_AUTH\r\n"
				+ "  LEFT JOIN T_PM_PROJECT_DETAIL A\r\n" + "    ON T5.PROJECT_ID = A.PROJECT_ID AND T5.PRODUCT_STEP = A.PRODUCT_STEP \r\n"
				+ "   AND T.ITEM_CODE_ID = A.ITEM_CODE_ID\r\n" + "  LEFT JOIN T_CO_AREA T6\r\n"
				+ "    ON T.WORKSTATION_ID = T6.ID\r\n" + "  LEFT JOIN T_CO_GROUP T7\r\n"
				+ "    ON T6.GROUP_CODE = T7.GROUP_CODE\r\n" + "   AND T.DATA_AUTH = T7.DATA_AUTH\r\n"
				+ "  LEFT JOIN T_CO_BOM T8\r\n" + "    ON T5.MODEL_CODE_ID = T8.ID\r\n"
				+ "  LEFT JOIN T_CO_TECH_ITEM T9\r\n" + "    ON T8.ID = T9.MODEL_CODE_ID\r\n"
				+ "   AND T7.ID = T9.GROUP_ID\r\n" + "  LEFT JOIN T_CO_TECH_ITEM_SUB T10\r\n"
				+ "    ON T9.ID = T10.TI_ID\r\n" + "   AND T.ITEM_CODE_STATION = T10.ITEM_CODE_ID\r\n"
				+ "  LEFT JOIN T_CO_ITEM_REPLACE T11\r\n" + "    ON T.ITEM_CODE_ID = T11.REPLACE_ITEM_ID\r\n"
				+ " AND 1=CASE WHEN ((T11.REPLACE_TYPE = '2' and A.PROJECT_ID = T11.PROJECT_ID) OR T11.REPLACE_TYPE = '1') THEN 1 ELSE 0 END\r\n"
				+ " WHERE  T.MO_NUMBER = :moNumber\r\n" + "   AND T.DATA_AUTH = :dataAuth AND T.ITEM_QTY>0 \r\n";
		if (StrKit.isNotBlank(workStationId)) {
			sql += " AND T.WORKSTATION_ID =:workStationId ";
			map.put("workStationId", workStationId);
		}
//		if (StrKit.isNotBlank(actionType)) {
//			sql += " AND T.ACTION_TYPE in ('0','2') ";
//			map.put("actionType", actionType);
//		}
//		sql += "UNION ALL\r\n" + "SELECT T.ID,\r\n" + "       T.IS_ONLINE,\r\n" + "       T.ITEM_SN,\r\n"
//				+ "       T2.ITEM_CODE,\r\n" + "       T2.ITEM_NAME,\r\n"
//				+ "       COALESCE(T.ITEM_QTY, 0) ITEM_QTY,\r\n" + "       T.ITEM_LOT,\r\n"
//				+ "       T3.VALUE ACTION_TYPE,\r\n" + "       T4.NAME CREATE_USER,\r\n"
//				+ "       TO_CHAR(T.CREATE_TIME, 'YYYYMMDD HH24:MI:SS') CREATE_TIME,\r\n"
//				+ "       T.ITEM_CODE_ID,T10.IS_OPTIONAL,\r\n" + "       CASE\r\n"
//				+ "         WHEN T10.IS_OPTIONAL = 'N' THEN\r\n" + "          NULL\r\n"
//				+ "         WHEN (T10.IS_OPTIONAL = 'Y' AND T.IS_SC_USE = 'Y') THEN\r\n" + "          'Y'\r\n"
//				+ "         WHEN T.IS_SC_USE = 'N' THEN\r\n" + "          'N'\r\n" + "         ELSE\r\n"
//				+ "          NULL\r\n" + "       END AS IS_SC_USE,\r\n" + "       CASE\r\n"
//				+ "         WHEN COALESCE(T11.ID, '') = '' THEN\r\n" + "          'N'\r\n"
//				+ "         WHEN COALESCE(T11.ID, '') <> '' THEN\r\n" + "          'Y'\r\n" + "         ELSE\r\n"
//				+ "          'N'\r\n" + "       END AS IS_REPLACE_ITEM,\r\n" + "       T10.CONTROL_QTY ITEM_USE_QTY\r\n"
//				+ "  FROM T_WIP_STATION_ITEM_LOG t\r\n" + "  LEFT JOIN T_CO_ITEM T2\r\n"
//				+ "    ON T.ITEM_CODE_ID = T2.ID\r\n" + "  LEFT JOIN SY_DICT_VAL T3\r\n"
//				+ "    ON T.ACTION_TYPE = T3.CODE\r\n" + "   AND T3.DICT_CODE = 'ACTION_TYPE'\r\n"
//				+ "  LEFT JOIN SY_USER T4\r\n" + "    ON T.CREATE_USER = T4.ID\r\n" + "  LEFT JOIN T_PM_MO_BASE T5\r\n"
//				+ "    ON T.MO_NUMBER = T5.MO_NUMBER\r\n" + "   AND T.DATA_AUTH = T5.DATA_AUTH\r\n"
//				+ "  LEFT JOIN T_PM_PROJECT_DETAIL A\r\n" + "    ON T5.PROJECT_ID = A.PROJECT_ID\r\n"
//				+ "   AND T.ITEM_CODE_ID = A.ITEM_CODE_ID\r\n" + "  LEFT JOIN T_CO_AREA T6\r\n"
//				+ "    ON T.WORKSTATION_ID = T6.ID\r\n" + "  LEFT JOIN T_CO_GROUP T7\r\n"
//				+ "    ON T6.GROUP_CODE = T7.GROUP_CODE\r\n" + "   AND T.DATA_AUTH = T7.DATA_AUTH\r\n"
//				+ "  LEFT JOIN T_CO_BOM T8\r\n" + "    ON T5.MODEL_CODE_ID = T8.ID\r\n"
//				+ "  LEFT JOIN T_CO_TECH_ITEM T9\r\n" + "    ON T8.ID = T9.MODEL_CODE_ID\r\n"
//				+ "   AND T7.ID = T9.GROUP_ID\r\n" + "  LEFT JOIN T_CO_TECH_ITEM_SUB T10\r\n"
//				+ "    ON T9.ID = T10.TI_ID\r\n" + "   AND T.ITEM_CODE_ID = T10.ITEM_CODE_ID\r\n"
//				+ "  LEFT JOIN T_CO_ITEM_REPLACE T11\r\n" + "    ON T.ITEM_CODE_ID = T11.REPLACE_ITEM_ID\r\n"
//				+ " WHERE T.MO_NUMBER = :moNumber\r\n" + "   AND T.DATA_AUTH = :dataAuth\r\n";
//		if (StrKit.isNotBlank(workStationId)) {
//			sql += " AND T.WORKSTATION_ID =:workStationId ";
//			map.put("workStationId", workStationId);
//		}
//		if (StrKit.isNotBlank(actionType)) {
//			sql += " AND T.ACTION_TYPE =:actionType ";
//			map.put("actionType", actionType);
//		}
		sql += " ) T order by T.ITEM_CODE_STATION,T.ACTION_TYPE,T.CREATE_TIME ";
		map.put("moNumber", moNumber);
		map.put("dataAuth", dataAuth);
		sql = sql;

		List<Map<String,Object>> mList = daoSupport.queryForMapList(sql, map);
		mList = daoSupport.convertMapKey(mList, MapKeyCaseType.UPPER);
		return mList; 
	}

	/**
	 * @Description: 调用料盘下料，校验物料SN存储
	 * @Param: dataAuth 组织机构
	 * @Param: AreaSn 线别SN
	 * @Param: trackType 轨道
	 * @Author: csj
	 * @ChangeLog: 2023-03-28 csj 创建方法
	 */
	public Object[] xlCheckMaterial(String dataAuth, String itemSn, String workStationId, String locale) {
		// TODO Auto-generated method stub
		String proc = "P_SMT_XL_CHECK_MATERIAL";
		// 存储过程前5个为入参
		Object[] inArgs = new Object[] { dataAuth, itemSn, workStationId, locale };
		int[] outTypes = new int[] { Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.VARCHAR,
				Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.VARCHAR };
		Object[] result = daoSupport.executeProcedure(proc, inArgs, outTypes);
		return result;
	}

	/**
	 * @Description: 调用SMT下料保存作业信息存储
	 * @Param: dataAuth 组织机构
	 * @Param: AreaSn 线别SN
	 * @Param: trackType 轨道
	 * @Author: csj
	 * @ChangeLog: 2023-03-28 csj 创建方法
	 */

	public Map<String, Object> xlSaveInfo(String dataAuth, String mark, String areaSn, String truckSn,
			String loadpointSn, String itemSn, String itemCode, String itemCodeId, String moNumber, String proFace,
			String tableNo, String emp, String trackType, String locale, String workStationSn, String workStationId,
			String curCmdCode, String deviceSn, BigDecimal deviceSeq) {
		// TODO Auto-generated method stub
		String proc = "P_SMT_XL_SAVE_INFO";
		// 存储过程前5个为入参
		Map<String, Object> params = new HashMap<>();
		params.put("M_DATA_AUTH", dataAuth);
		params.put("M_MARK", mark);
		params.put("M_AREA_SN", areaSn);
		params.put("M_TRUCK_SN", truckSn);
		params.put("M_LOADPOINT_SN", loadpointSn);
		params.put("M_ITEM_SN", itemSn);
		params.put("M_ITEM_CODE", itemCode);
		// params.put("M_ITEM_CODE_ID", itemCodeId);
		params.put("M_MO_NUMBER", moNumber);
		params.put("M_PROC_FACE", proFace);
		params.put("M_TABLE_NO", tableNo);
		params.put("M_EMP", emp);
		params.put("M_TRACK_TYPE", trackType);
		params.put("M_LANG", locale);
		params.put("M_WORK_STATIONSN", workStationSn);
		params.put("M_WORK_STATIONID", workStationId);
		params.put("M_CUR_CMD_CODE", curCmdCode);
		params.put("M_DEVICE_SN", deviceSn);
		params.put("M_DEVICE_SEQ", deviceSeq);
		Map<String, Object> result = daoSupport.executeProcedure("P_SMT_XL_SAVE_INFO", params);
		return result;
	}

	public Object[] xlSaveInfo2(String dataAuth, String mark, String areaSn, String truckSn, String loadpointSn,
			String itemSn, String itemCode, String itemCodeId, String moNumber, String proFace, String tableNo,
			String emp, String trackType, String locale, String workStationSn, String workStationId, String curCmdCode,
			String deviceSn, BigDecimal deviceSeq) {
		String proc = "P_SMT_XL_SAVE_INFO";
		// 存储过程前5个为入参
		Object[] inArgs = new Object[] { dataAuth, mark, areaSn, truckSn, loadpointSn, itemSn, itemCode, itemCodeId,
				moNumber, proFace, tableNo, emp, trackType, locale, workStationSn, workStationId, curCmdCode, deviceSn,
				deviceSeq+"" };
		int[] outTypes = new int[] { Types.VARCHAR, Types.VARCHAR, Types.VARCHAR };
		Object[] result = daoSupport.executeProcedure(proc, inArgs, outTypes);
		return result;
	}

	/**
	 * @Description: 获取物料作业信息
	 * @Param: moNumber 制令单 dataAuth 组织机构
	 * @Return: map
	 * @Author: csj
	 * @ChangeLog: 2023-03-27 csj 创建方法
	 *
	 */
	public Map<String, Object> getWipStationItem(String itemId) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = "SELECT T.ID, T.ITEM_SN, T.WORKSTATION_ID, T2.AREA_SN WORKSTATION_SN "
				+ "  FROM T_WIP_STATION_ITEM T   LEFT JOIN T_CO_AREA T2   ON T.WORKSTATION_ID = T2.ID "
				+ " WHERE T.ID = ? ";
		Map<String, Object> mMap  = daoSupport.queryForMap(sql, new Object[] { itemId });
		mMap = daoSupport.convertMapKey(mMap, MapKeyCaseType.UPPER);
		return mMap;

	}

	/**
	 * @Description: 获取工序信息
	 * @Param: moNumber 制令单 dataAuth 组织机构
	 * @Return: map
	 * @Author: csj
	 * @ChangeLog: 2023-03-27 csj 创建方法
	 *
	 */
	public Map<String, Object> getGroupInfo(String moId, String groupId, String dataAuth, String workStationId) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = " SELECT T.ID          WORKSTATIONID,\r\n" + "       T.AREA_SN     WORKSTATIONSN,\r\n"
				+ "       T3.GROUP_TYPE,\r\n" + "       T4.START_FLAG,\r\n"+ "       T4.END_FLAG\r\n"
				+ "  FROM T_CO_AREA T\r\n"
				+ "  LEFT JOIN T_PM_MO_BASE T2\r\n" + "    ON T.PARENT_ID = T2.AREA_ID\r\n"
				+ "   AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + "  LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T4\r\n"
				+ "    ON T2.TECH_ID = T4.TECH_ID\r\n" + "   AND T.DATA_AUTH = T4.DATA_AUTH\r\n"
				+ "  LEFT JOIN T_CO_GROUP T3\r\n" + "    ON T4.GROUP_CODE = T3.GROUP_CODE\r\n"
				+ "   AND T.GROUP_CODE = T3.GROUP_CODE\r\n" + "   AND T.DATA_AUTH = T3.DATA_AUTH\r\n"
				+ " WHERE T2.ID = ?\r\n" + "   AND T4.ID = ?\r\n" + "   AND T.DATA_AUTH = ? AND T.ID=?\r\n";
//		String sql = "SELECT T2.ID AS WORKSTATIONID,T2.AREA_SN AS WORKSTATIONSN,T3.GROUP_TYPE,T.START_FLAG "
//				+ "FROM N2BASE.T_CO_TECHNICS_ROUTE_GROUP T "
//				+ "LEFT JOIN N2BASE.T_PM_MO_BASE T1 ON T1.TECH_ID = T.TECH_ID "
//				+ "LEFT JOIN N2BASE.T_CO_AREA T2 ON T1.AREA_ID = T2.PARENT_ID "
//				+ "LEFT JOIN N2BASE.T_CO_GROUP T3 ON T.GROUP_CODE = T2.GROUP_CODE AND T.GROUP_CODE= T3.GROUP_CODE "
//				+ "AND T1.DATA_AUTH = T3.DATA_AUTH  "
//				+ "WHERE T1.ID = ? AND T.ID = ? AND T2.ID = ? AND T2.DATA_AUTH = ?";

		Map<String, Object> mMap  = daoSupport.queryForMap(sql, new Object[] { moId, groupId, dataAuth, workStationId });
		mMap = daoSupport.convertMapKey(mMap, MapKeyCaseType.UPPER);
		return mMap;

	}

	/**
	 * @Description: 获取线别SN
	 * @Param: moNumber 制令单 dataAuth 组织机构
	 * @Return: map
	 * @Author: csj
	 * @ChangeLog: 2023-03-27 csj 创建方法
	 *
	 */
	public Map<String, Object> getWipStationSn(String workStationId) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = "SELECT T.*, T2.ID GROUP_ID\r\n" + "  FROM T_CO_AREA T\r\n" + "  LEFT JOIN T_CO_GROUP T2\r\n"
				+ "    ON T.GROUP_CODE = T2.GROUP_CODE\r\n" + "   AND T.DATA_AUTH = T2.DATA_AUTH\r\n"
				+ " WHERE T.ID = ?";
		Map<String, Object> mMap  = daoSupport.queryForMap(sql, new Object[] { workStationId });
		mMap = daoSupport.convertMapKey(mMap, MapKeyCaseType.UPPER);
		return mMap;
	}

	/**
	 * @Description: 调用投料比对校验物料存储
	 * @Param: dataAuth 组织机构
	 * @Param: AreaSn 线别SN
	 * @Param: trackType 轨道
	 * @Author: csj
	 * @ChangeLog: 2023-03-28 csj 创建方法
	 */
	public Object[] dipTlCheckItem(String dataAuth, String itemSn, String moNumber, String workStationId,
			String locale) {
		// TODO Auto-generated method stub
		String proc = "P_DIP_TL_CHECK_SN";
		// 存储过程前5个为入参
		Object[] inArgs = new Object[] { dataAuth, itemSn, moNumber, workStationId, locale };
		int[] outTypes = new int[] { Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.VARCHAR, Types.VARCHAR,
				Types.VARCHAR };
		Object[] result = daoSupport.executeProcedure(proc, inArgs, outTypes);
		return result;
	}

	/**
	 * @Description: 调用保存制令单的投料比对记录存储
	 * @Param: dataAuth 组织机构
	 * @Param: AreaSn 线别SN
	 * @Param: trackType 轨道
	 * @Author: csj
	 * @ChangeLog: 2023-03-28 csj 创建方法
	 */
	public Object[] dipTlSaveItem(String dataAuth, String itemSn, String itemCode, String itemCodeId, String lot,
			String num, String workStationId, String workStationSn, String moNumber, String locale, String emp,
			String curCmdCode, String deviceSn) {
		// TODO Auto-generated method stub
		String proc = "P_DIP_TL_SAVE_SN";
		// 存储过程前5个为入参
		Object[] inArgs = new Object[] { dataAuth, itemSn, itemCode, itemCodeId, lot, num, workStationId, workStationSn,
				moNumber, locale, emp, curCmdCode, deviceSn };
		int[] outTypes = new int[] { Types.VARCHAR };
		Object[] result = daoSupport.executeProcedure(proc, inArgs, outTypes);
		return result;
	}

	/**
	 * @Description: 根据制令单ID获取工单bom信息
	 * @Param: dataAuth 组织机构
	 * @Author: csj
	 * @ChangeLog: 2023-03-28 csj 创建方法
	 */
	public List<PmProjectDetailVo> getBomListByMoId(String moNumberId) {
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT T.ID,");
		sql.append("       T.ITEM_CODE_ID,");
		sql.append("       T.PRODUCT_STEP,");
		sql.append("       T2.ITEM_CODE,");
		sql.append("       T2.ITEM_NAME,");
		sql.append("       T2.ITEM_SPEC,");
		sql.append("       T4.value ITEM_UNIT,");
		sql.append("       T.POINT_LOCATION,");
		sql.append("       T.ITEM_QTY");
		sql.append("  FROM T_PM_PROJECT_DETAIL T");
		sql.append("  LEFT JOIN T_CO_ITEM T2");
		sql.append("    ON T.ITEM_CODE_ID = T2.ID");
		sql.append("  LEFT JOIN T_PM_MO_BASE T3");
		sql.append("    ON T.PROJECT_ID = T3.PROJECT_ID");
		sql.append("  LEFT JOIN sy_dict_val T4");
		sql.append("    ON T.ITEM_UNIT = T4.code and T4.dict_code = 'ITEM_UNIT'");
		sql.append(" WHERE T3.ID = ? ");
		sql.append("   AND T.PRODUCT_STEP = T3.PRODUCT_STEP");

		return daoSupport.queryForBeanList(sql.toString(), new Object[] { moNumberId }, PmProjectDetailVo.class);
	}

	/**
	 * 根据模具编号获取模具上线信息
	 * @param moldNo
	 * @return
	 */
	public List<CoMoldOnlin> getMoldOnlineByNo(String moldNo){
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT * FROM t_co_mold_onlin WHERE mold_no = ? AND is_online = '0'");
		return daoSupport.queryForBeanList(sql.toString(), new Object[] { moldNo }, CoMoldOnlin.class);
	}

	/**
	 * 根据模具编号获取模具信息
	 * @param moldNo
	 * @return
	 */
	public List<MjInfo> getMoldListByNo(String moldNo){
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT * FROM t_mj_info WHERE code = ? ");
		return daoSupport.queryForBeanList(sql.toString(), new Object[] { moldNo }, MjInfo.class);
	}

	/**
	 * 根据模具编号获取模具信息
	 * @param itemCode
	 * @return
	 */
	public List<CoItem> getItemListByNo(String itemCode,String itemSn){
		StringBuilder sql = new StringBuilder();
		sql.append(" SELECT DISTINCT t1.* FROM t_co_item t1 ");
		sql.append(" LEFT JOIN t_wms_stock_info t2 on t1.id = t2.item_code_id ");
		sql.append(" WHERE t1.item_code LIKE ? ");
		sql.append(" OR t2.item_sn = ? ");
		return daoSupport.queryForBeanList(sql.toString(), new Object[] { "%"+itemCode+"%",itemSn }, CoItem.class);
	}



	/**
	 * 获取产品绑定模具
	 * @param modelCode
	 * @return
	 */
	public List<MjInfo> getProductMold(String modelCode){
		StringBuilder sql = new StringBuilder();
		sql.append(" SELECT * FROM T_MJ_INFO  ");
		sql.append(" WHERE  ");
		sql.append(" item_ids IN (  ");
		sql.append(" SELECT ID FROM t_co_item WHERE item_code IN(  ");
		sql.append(" SELECT t2.mold_item_code FROM t_co_product_mold t1   ");
		sql.append(" LEFT JOIN t_co_product_mold_sub t2 ON t1.ID = t2.pm_id WHERE t1.item_code = ? )  ");
		sql.append(" )AND last_life_num > 0   ");
		return daoSupport.queryForBeanList(sql.toString(), new Object[] { modelCode }, MjInfo.class);
	}

	/**
	 * 是否为模具产品绑定的模具
	 * @param moldNo
	 * @param moNumber
	 * @return
	 */
	public int getIsProductModel(String moldNo,String moNumber){
		String sql = "SELECT COUNT\n" +
				"\t( 1 ) \n" +
				"FROM\n" +
				"\tt_mj_info t1\n" +
				"\tLEFT JOIN t_co_item t2 ON t1.item_ids = t2.ID \n" +
				"WHERE\n" +
				"\tt1.code = ? \n" +
				"\tAND t2.item_code IN (\n" +
				"\tSELECT\n" +
				"\t\ts2.mold_item_code \n" +
				"\tFROM\n" +
				"\t\tt_co_product_mold s1\n" +
				"\t\tLEFT JOIN t_co_product_mold_sub s2 ON s1.ID = s2.pm_id \n" +
				"\tWHERE\n" +
				"\t\ts1.item_code_id = ( SELECT t2.item_code_id FROM t_pm_mo_base t1 LEFT JOIN t_co_bom t2 ON t1.model_code_id = t2.ID WHERE t1.mo_number = ? ) \n" +
				"\t)";
		return daoSupport.queryForInt(sql.toString(), new Object[] { moldNo,moNumber});
	}

	/**
	 * 当前工序是否已上线模具
	 * @param moNumber
	 * @param workStationId
	 * @return
	 */
	public int getMoldIsOnLine(String moNumber,String workStationId){
		String sql = "SELECT COUNT(1) FROM t_co_mold_onlin WHERE mo_number = ? AND workstion_id = ? AND is_online = '0'";
		return daoSupport.queryForInt(sql, new Object[] { moNumber,workStationId});
	}



	/**
	 * 下线模具（旧）
	 * @param moNumber
	 * @param groupCode
	 */
	public int deleOnLineMold(String moNumber,String groupCode){
		String sql = "DELETE FROM t_co_mold_onlin WHERE mo_number = ? AND group_code = ? ";
		int res = daoSupport.executeSQL(sql, new Object[] { moNumber,groupCode});
		return res;
	}

	/**
	 * 下线模具（新）
	 * @param moNumber
	 * @param groupCode
	 */
	public int offLineMold(String moNumber,String groupCode){
		String sql = "UPDATE t_co_mold_onlin SET  is_online = '1', offline_time = ?   WHERE mo_number = ? AND group_code = ? ";
		int res = daoSupport.executeSQL(sql, new Object[] { new Date(), moNumber,groupCode});
		return res;
	}

	/**
	 * 结束模具
	 * @param moNumber
	 * @param groupCode
	 */
	public int getMoldIsEndLineByCode(String moNumber,String groupCode){
		String sql = "UPDATE t_co_mold_onlin SET is_online = '2', end_time = now() " +
				"WHERE id = ( " +
				"    SELECT id FROM t_co_mold_onlin WHERE mo_number = ? AND group_code = ? AND is_online = '0' ORDER BY create_time DESC LIMIT 1" +
				")";
		return daoSupport.executeSQL(sql, new Object[] {moNumber,groupCode});
	}


	public int getMoldIsOnLineByCode(String moNumber,String groupCode){
		String sql = "SELECT COUNT(1) FROM t_co_mold_onlin WHERE mo_number = ? AND group_code = ? ";
		return daoSupport.queryForInt(sql, new Object[] { moNumber,groupCode});
	}
	/**
	 * 保存上线信息
	 * @param userPrincipal
	 * @param moldNo
	 * @param moNumber
	 * @param workStationId
	 * @param groupName
	 * @return
	 */
	public String saveMoldInfo(UserPrincipal userPrincipal, String moldNo, String moNumber, String workStationId, String groupName,String groupCode){
		String res = "";
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		String dataAuth = userPrincipal.getDataAuth();
		try {
			status = transactionManager.getTransaction();
			CoMoldOnlin moldOnlin = new CoMoldOnlin();
			moldOnlin.setId(SyncBase.GetUUid());
			moldOnlin.setCreateTime(new Date());
			moldOnlin.setCreateUser(userPrincipal.getUserId());
			moldOnlin.setDataAuth(dataAuth);
			moldOnlin.setOnlinEmp(userPrincipal.getUserId());
			moldOnlin.setOnlinTime(new Date());
			moldOnlin.setMoldNo(moldNo);
			moldOnlin.setMoNumber(moNumber);
			moldOnlin.setWorkstionId(workStationId);
			moldOnlin.setGroupName(groupName);
			moldOnlin.setGroupCode(groupCode);
			moldOnlin.setIsOnline("0");
			daoSupport.insert(moldOnlin);
			res = "上线成功";
			transactionManager.commit(status);
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(status);
			res = "NG";
			BussLogger.productInfo(this.getClass(), BussLogger.getStackMsg(e));
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.toString());
		}
		return res;
	}

	/**
	 * 模具下线（旧）
	 * @param id
	 * @return
	 */
	public String moldOffline(UserPrincipal userPrincipal,String id){
		String res = "";
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		String dataAuth = userPrincipal.getDataAuth();
		try {
			status = transactionManager.getTransaction();
			String sql = "delete from t_co_mold_onlin where id = ? ";
			daoSupport.executeSQL(sql, new Object[] { id });
			res = "下线成功";
			transactionManager.commit(status);
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(status);
			res = "NG";
			BussLogger.productInfo(this.getClass(), BussLogger.getStackMsg(e));
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.toString());
		}
		return res;
	}


	/**
	 * 模具下线（新）
	 * @param id
	 * @return
	 */
	public String offline(UserPrincipal userPrincipal,String id){
		String res = "";
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		String dataAuth = userPrincipal.getDataAuth();
		try {
			status = transactionManager.getTransaction();
			String sql = "update t_co_mold_onlin set is_online = '1', offline_time = ? where id = ? ";
			daoSupport.executeSQL(sql, new Object[] { new Date(), id });
			res = "下线成功";
			transactionManager.commit(status);
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(status);
			res = "NG";
			BussLogger.productInfo(this.getClass(), BussLogger.getStackMsg(e));
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.toString());
		}
		return res;
	}

	public List<CoTechDcItemSub> getCraftParamListByMoId(String moNumberId,String workStationId){
		StringBuilder sql = new StringBuilder();
		sql.append(" SELECT ");
		sql.append("  t6.param_attr AS item_name,t7.VALUE AS item_type, ");
		sql.append("  CASE ");
		sql.append("  WHEN t6.max_value = '固定值' THEN ");
		sql.append("  t6.max_value ELSE NULL  ");
		sql.append("  END AS fixed_value, ");
		sql.append("  t6.max_value AS upper_limit,t6.min_value AS lower_limit, ");
		sql.append("  t6.reference_value, t8.VALUE AS item_unit ");
		sql.append(" FROM ");
		sql.append("  t_pm_mo_base t1 ");
		sql.append(" LEFT JOIN t_co_mold_onlin t2 on t1.mo_number = t2.mo_number  ");
		sql.append(" AND t2.workstion_id = ?  ");
		sql.append(" LEFT JOIN t_mj_info t3 on t2.mold_no = t3.code ");
		sql.append(" LEFT JOIN t_co_item t4 on t3.item_ids = t4.id ");
		sql.append(" LEFT JOIN t_co_technics_param t5 ON t4.id = t5.item_id ");
		sql.append(" LEFT JOIN t_co_technics_param_sub t6 ON t5.ID = t6.param_id ");
		sql.append(" LEFT JOIN sy_dict_val t7 ON t6.param_range = t7.code AND t7.dict_code = 'ITEM_CLASS' ");
		sql.append(" LEFT JOIN sy_dict_val t8 ON t6.param_unit = t8.code AND t8.dict_code = 'ITEM_UNIT'  ");
		sql.append(" WHERE t1.id = ? ");
		return daoSupport.queryForBeanList(sql.toString(), new Object[] { workStationId,moNumberId }, CoTechDcItemSub.class);
	}

	public List<CoMoldOnlin> getMoldOnLineList(String moNumber,String workStationId){
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT\n" +
				"  t1.id,\n" +
				"\tt1.mold_no,\n" +
				"\tt2.name onlin_emp,\n" +
				"\tTO_CHAR(t1.onlin_time, 'YYYY-MM-DD HH24:MI:SS') onlin_time,\n" +
				"\tt1.mo_number,\n" +
				"\tt1.group_name\n" +
				"FROM\n" +
				"\tt_co_mold_onlin t1\n" +
				"\tLEFT JOIN sy_user t2 on t1.onlin_emp = t2.id\n" +
				"WHERE mo_number = ? AND workstion_id = ?  AND is_online = '0' ");
		return daoSupport.queryForBeanList(sql.toString(), new Object[] { moNumber,workStationId }, CoMoldOnlin.class);
	}

	/**
	 * @param groupId
	 * @Description: 根据制令单ID获取ESOP信息
	 * @Param: dataAuth 组织机构
	 * @Author: csj
	 * @ChangeLog: 2023-03-28 csj 创建方法
	 */
	public List<EsopInfoVo> getEsopInfoByMoId(String moNumberId, String groupId) {
		List<Object> paraList = new ArrayList<Object>();
		String selectSql = " SELECT T3.ID,\r\n" + "       T2.FILE_CODE,\r\n" + "       T2.FILE_NAME,\r\n"
				+ "       T2.FILE_VER,\r\n" + "       T5.GROUP_NAME,\r\n" + "       T2.ANNEX,\r\n"
				+ "       T1.IS_DEFAULT,\r\n" + "       T1.IS_VALID\r\n" + "  FROM T_CO_ESOP_FILE_MODEL_INFO_SUB T\r\n"
				+ "  LEFT JOIN T_CO_ESOP_MODEL_INFO T1\r\n" + "    ON T.ESOP_MODEL_ID = T1.ID\r\n"
				+ "  LEFT JOIN T_CO_ESOP_INFO T2\r\n" + "    ON T.ESOP_FILE_ID = T2.ID\r\n"
				+ "  LEFT JOIN T_PM_MO_BASE T3\r\n" + "    ON T3.MODEL_CODE_ID = T1.MODEL_CODE_ID\r\n"
				+ "   AND T1.PRODUCT_STEP = T3.PRODUCT_STEP\r\n" + "   AND T1.PRODUCT_SIDE = T3.PRODUCT_SIDE\r\n"
				+ "   AND T.DATA_AUTH = T3.DATA_AUTH\r\n" + "  LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T4\r\n"
				+ "    ON T4.TECH_ID = T3.TECH_ID\r\n" + "   AND T1.GROUP_ID = T4.GROUP_ID\r\n"
				+ "  LEFT JOIN T_CO_GROUP T5\r\n" + "    ON T4.GROUP_ID = T5.ID\r\n"
				+ " WHERE T3.ID = ? /* AND T.IS_DEFAULT = 'Y'*/ AND T.IS_VALID = 'Y' ";
		paraList.add(moNumberId);
		if (StrKit.isNotBlank(groupId)) {
			selectSql += " AND T1.GROUP_ID = ?";
			paraList.add(groupId);
		}
		log.error("moNUmberId:"+moNumberId);
		log.error("groupId:"+groupId);
		log.error(selectSql);
		return daoSupport.queryForBeanList(selectSql, paraList.toArray(), EsopInfoVo.class);
	}

	/**
	 * @Description: 根据制令单ID获取工艺信息
	 * @Param: moNumber 制令单 dataAuth 组织机构
	 * @Return: map
	 * @Author: csj
	 * @ChangeLog: 2023-03-27 csj 创建方法
	 *
	 */
	public Map<String, Object> getTechPhotoByMoId(String moNumberId) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = " SELECT *\r\n" + "  FROM T_CO_TECHNICS T\r\n" + "  LEFT JOIN T_PM_MO_BASE T2\r\n"
				+ "    ON T.ID = T2.TECH_ID\r\n" + " WHERE T2.ID = ? ";
		Map<String, Object> mMap  = daoSupport.queryForMap(sql, new Object[] { moNumberId });
		mMap = daoSupport.convertMapKey(mMap, MapKeyCaseType.UPPER);
		return mMap;
	}

	/**
	 * @Description: 调用过站保存SN信息存储
	 * @Param: dataAuth 组织机构
	 * @Param: AreaSn 线别SN
	 * @Param: trackType 轨道
	 * @Author: csj
	 * @ChangeLog: 2023-03-28 csj 创建方法
	 */

	public Map<String, Object> scBatchSaveSnAct(String dataAuth, String sn, String workStationId, String workStationSn,
			String emp, String locale, String moNumber, String mNum, String isInput, String nextGroupId, String ecStr,
			String pointStr, String errorQty, String deviceSn, String serverSn, String curCmdCode) {
		// TODO Auto-generated method stub
		String proc = "P_SC_BATCH_SAVE_SN_ACT";
		// 存储过程前5个为入参
		Map<String, Object> params = new HashMap<>();
		params.put("M_DATA_AUTH", dataAuth);
		params.put("M_SN", sn);
		params.put("M_WORK_STATIONID", workStationId);
		params.put("M_WORK_STATIONSN", workStationSn);
		params.put("M_EMP", emp);
		params.put("M_LANG", locale);
		params.put("M_MO_NUMBER", moNumber);
		params.put("M_QTY", mNum);
		params.put("M_IS_INPUT", isInput);
		params.put("M_NEXT_GROUP_ID", nextGroupId);
		params.put("M_EC_STR", ecStr);
		params.put("M_POINT_STR", pointStr);
		params.put("M_ERROR_QTY", errorQty);
		params.put("M_DEVICE_SN", deviceSn);
		params.put("M_SERVER_SN", serverSn);
		params.put("M_CUR_CMD_CODE", curCmdCode);
		Map<String, Object> result = daoSupport.executeProcedure("P_SC_BATCH_SAVE_SN_ACT", params);
		return result;
	}

	/**
	 * @Description: 获取制令单计划数
	 * @Param: moNumber 制令单 dataAuth 组织机构
	 * @Return: map
	 * @Author: csj
	 * @ChangeLog: 2023-03-27 csj 创建方法
	 *
	 */
	public Map<String, Object> getMoInfo(String moId, String dataAuth) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = "SELECT T.* FROM T_PM_MO_BASE T WHERE T.ID=? AND T.DATA_AUTH=?";
		Map<String, Object> mMap  = daoSupport.queryForMap(sql, new Object[] { moId, dataAuth });
		mMap = daoSupport.convertMapKey(mMap, MapKeyCaseType.UPPER);
		return mMap;
	}

	/**
	 * @Description: 获取制令单计划数
	 * @Param: moNumber 制令单 dataAuth 组织机构
	 * @Return: map
	 * @Author: csj
	 * @ChangeLog: 2023-03-27 csj 创建方法
	 *
	 */
	public Map<String, Object> getAreaInfo(String workStationId, String dataAuth) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = "SELECT T.* FROM T_CO_AREA T WHERE T.ID=? AND T.DATA_AUTH=?";
		Map<String, Object> mMap  = daoSupport.queryForMap(sql, new Object[] { workStationId, dataAuth });
		mMap = daoSupport.convertMapKey(mMap, MapKeyCaseType.UPPER);
		return mMap;
	}

	/**
	 * @Description: 修改是否使用标志
	 * @param dataId
	 * @return
	 * @Author: csj
	 * @ChangeLog: 2023-02-22 csj 创建方法
	 *
	 */
	public void editIsScUseFlag(String isScUse, String userId, String dataId) {
		String editSql = "UPDATE T_WIP_STATION_ITEM T\r\n" + "   SET IS_SC_USE = ?, EDIT_USER = ?, EDIT_TIME = ?\r\n"
				+ " WHERE EXISTS (SELECT *\r\n" + "          FROM T_WIP_STATION_ITEM A1\r\n"
				+ "         WHERE A1.MO_NUMBER = T.MO_NUMBER\r\n"
				+ "           AND A1.WORKSTATION_ID = T.WORKSTATION_ID\r\n"
				+ "           AND A1.DATA_AUTH = T.DATA_AUTH\r\n" + "           AND A1.TRACK_TYPE = T.TRACK_TYPE\r\n"
				+ "           AND A1.ITEM_CODE_ID = T.ITEM_CODE_ID\r\n" + "         AND  A1.ID = ?) ";
		daoSupport.executeSQL(editSql, new Object[] { isScUse, userId, DateKit.currentTime(), dataId });
	}

	/**
	 * @Description: 根据制令单ID获取工艺信息
	 * @Param: moNumber 制令单 dataAuth 组织机构
	 * @Return: map
	 * @Author: csj
	 * @ChangeLog: 2023-03-27 csj 创建方法
	 *
	 */
	public Map<String, Object> isExistTechItemExist(String moNumber, String dataAuth, String itemCodeId,
			String techItemId) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = " SELECT COUNT(T2.ID)\r\n" + "  FROM T_CO_TECH_ITEM T\r\n"
				+ "  LEFT JOIN T_CO_TECH_ITEM_SUB T2\r\n" + "    ON T.ID = T2.TI_ID\r\n"
				+ "  LEFT JOIN T_PM_MO_BASE T3\r\n" + "    ON T.MODEL_CODE_ID = T3.MODEL_CODE_ID\r\n"
				+ "   AND T.PRODUCT_STEP = T3.PRODUCT_STEP\r\n" + "  LEFT JOIN T_CO_GROUP T4\r\n"
				+ "    ON T.GROUP_ID = T4.ID\r\n" + " WHERE T3.MO_NUMBER = ?\r\n" + "   AND T.DATA_AUTH = ?\r\n"
				+ "   AND T2.ITEM_CODE_ID = ? AND T.ID = ?";
		Map<String, Object> mMap  = daoSupport.queryForMap(sql, new Object[] { moNumber, dataAuth, itemCodeId, techItemId });
		mMap = daoSupport.convertMapKey(mMap, MapKeyCaseType.UPPER);
		return mMap;

	}

	/**
	 * @Description: 获取关键物料管控ID
	 * @Param: moNumber 制令单 dataAuth 组织机构
	 * @Return: map
	 * @Author: csj
	 * @ChangeLog: 2023-03-27 csj 创建方法
	 *
	 */
	public Map<String, Object> getTechItemId(String moNumber, String groupId, String dataAuth) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = " SELECT T.ID\r\n" + "  FROM T_CO_TECH_ITEM T\r\n" + "  LEFT JOIN T_PM_MO_BASE T2\r\n"
				+ "    ON T.MODEL_CODE_ID = T2.MODEL_CODE_ID\r\n" + "   AND T.PRODUCT_STEP = T2.PRODUCT_STEP\r\n"
				+ " WHERE T2.MO_NUMBER = ?\r\n" + "   AND T.GROUP_ID = ?\r\n" + "   AND T.DATA_AUTH = ? ";
		Map<String, Object> mMap  = daoSupport.queryForMap(sql, new Object[] { moNumber, groupId, dataAuth });
		mMap = daoSupport.convertMapKey(mMap, MapKeyCaseType.UPPER);
		return mMap;

	}

	/**
	 * @Description: 获取文件信息
	 * @Param: groupId 文件ID
	 * @Return: map
	 * @Author: wzy
	 * @ChangeLog: 2023-04-21 wzy 创建方法
	 *
	 */
	@Override
	public List<UpFileVo> getFileInfoList(String groupId) {
		// TODO Auto-generated method stub
		String sql = "select  SHOW_NAME as name,PATH as url from ms_upload_file where group_id = ? ";
		return daoSupport.queryForBeanList(sql, new Object[] { groupId }, UpFileVo.class);
	}

	public String checkMsdMaterial(String itemCodeId, String itemSn, String dataAuth) {
		String msg = "";
		IWrapper<CoItemExtend> qWrapper = WrapperBuilder.create(CoItemExtend.class);
		qWrapper.eq(CoItemExtend::getItemId, itemCodeId).eq(CoItemExtend::getDataAuth, dataAuth);
		CoItemExtend coItemExtend = daoSupport.find(qWrapper);
		if (null != coItemExtend) {
			String isMsd = coItemExtend.getIsMsd();
			// 是MSD物料 进入校验
			if ("Y".equals(isMsd)) {
				IWrapper<WmsMsdInfo> msdWrapper = WrapperBuilder.create(WmsMsdInfo.class);
				msdWrapper.eq(WmsMsdInfo::getItemSn, itemSn).eq(WmsMsdInfo::getItemCodeId, itemCodeId)
						.eq(WmsMsdInfo::getDataAuth, dataAuth);
				WmsMsdInfo wmsMsdInfo = daoSupport.find(msdWrapper);
				if (null != wmsMsdInfo) {
					Date expireTime = wmsMsdInfo.getExpireTime();
					// 单次暴露到期时间是否超出
					if (DateKit.compare(wmsMsdInfo.getExpireTime(), DateKit.currentTime()) > 0) {
						msg = "单次暴露到期时间超出,禁止投入!";
						return msg;
					}
					// 物料是否超出过期时间
					if (null != expireTime && DateKit.compare(expireTime, DateKit.currentTime()) < 0) {
						msg = "物料超出过期时间，禁止投入！";
						return msg;
					}
					String ruleId = wmsMsdInfo.getRuleId();
					BigDecimal bakeLowerLimit = wmsMsdInfo.getBakeLowerLimit();
					BigDecimal bakeUpperLimit = wmsMsdInfo.getBakeUpperLimit();
					// 是否存在MSD规则
					if (StrKit.isNotBlank(ruleId)) {
						IWrapper<WmsMsdRuleDetail> ruleDetailWrapper = WrapperBuilder.create(WmsMsdRuleDetail.class);
						ruleDetailWrapper.eq(WmsMsdRuleDetail::getBakeLowerLimit, bakeLowerLimit)
								.eq(WmsMsdRuleDetail::getBakeUpperLimit, bakeUpperLimit)
								.eq(WmsMsdRuleDetail::getRuleId, ruleId);
						// 查询MSD物料规则明细
						WmsMsdRuleDetail wmsMsdRuleDetail = daoSupport.find(ruleDetailWrapper);
						// MSD物料规则明细不为空进入判断暴露时长是否超出上下限时间
						if(null != wmsMsdRuleDetail) {
							BigDecimal exposureLowerLimit = wmsMsdRuleDetail.getExposureLowerLimit();
							BigDecimal exposureUpperLimit = wmsMsdRuleDetail.getExposureUpperLimit();
							BigDecimal exposureTotal = wmsMsdInfo.getExposureTotal();
							if (exposureTotal.compareTo(exposureLowerLimit) < 0) {
								msg = "物料暴露时长未达到下限时间，禁止投入！";
								return msg;
							}
							if (exposureTotal.compareTo(exposureUpperLimit) > 0) {
								msg = "物料暴露时长超出上限时间，禁止投入！";
								return msg;
							}
						}
					}
				}
			}
		}
		return msg;
	}

	public String checkMaterialIsExpair(String itemSn, String dataAuth) {
		String msg = "";
		IWrapper<MidSpotItemInfo> qWrapper = WrapperBuilder.create(MidSpotItemInfo.class);
		qWrapper.eq(MidSpotItemInfo::getItemSn, itemSn).eq(MidSpotItemInfo::getDataAuth, dataAuth);
		MidSpotItemInfo midSpotItemInfo = daoSupport.queryForBean(qWrapper);
		if (null != midSpotItemInfo) {
			Date invalidDate = midSpotItemInfo.getInvalidDate();
			if (null != invalidDate && DateKit.compare(invalidDate, DateKit.currentTime()) < 0) {
				msg = "所用物料超出保质期";
			}
		}
		return msg;
	}

	public Map<String, Map<String, Object>> getKeypSnTemplateList(String modelCodeId, String groupId,
			String moNumberId) {
		List<Object> paramList = new ArrayList<Object>();
        //蔡仁雄，bug：36434，添加管控提示信息
		String selectSql = "SELECT T.ITEM_CODE_ID,T3.ITEM_CODE, T3.ITEM_NAME,T3.ITEM_SPEC,V1.VALUE AS ITEM_GENRE,T.TIPS_MSG ,T1.ASSY_SEQ,T1.CONTROL_QTY FROM T_CO_TECH_ITEM_RULE T "
				+ "LEFT JOIN T_CO_TECH_ITEM_SUB T1 ON T.ITEM_CODE_ID = T1.ITEM_CODE_ID "
				+ "LEFT JOIN T_CO_TECH_ITEM T2 ON T1.TI_ID = T2.ID "
				+ "LEFT JOIN T_CO_ITEM T3 ON T.ITEM_CODE_ID = T3.ID "
				+ "LEFT JOIN T_CO_ITEM_EXTEND T4 ON T.ITEM_CODE_ID = T4.ITEM_ID "
				+ "LEFT JOIN SY_DICT_VAL V1 ON V1.DICT_CODE ='ITEM_GENRE' AND V1.CODE=T4.ITEM_GENRE "
				+ "WHERE T.IS_ENABLED = 'Y' AND T2.MODEL_CODE_ID = ? AND T2.GROUP_ID = ? ";
		paramList.add(modelCodeId);
		paramList.add(groupId);
		PmMoBase pmMoBase = daoSupport.find(moNumberId, PmMoBase.class);
		if (null != pmMoBase) {
//			if (StrKit.isNotBlank(pmMoBase.getProductSide())) {
//				selectSql += " AND T2.PRODUCT_SIDE = ?";
//				paramList.add(pmMoBase.getProductSide());
//			}
			if (StrKit.isNotBlank(pmMoBase.getProductStep())) {
				selectSql += " AND T2.PRODUCT_STEP = ?";
				paramList.add(pmMoBase.getProductStep());
			}
		}
		selectSql += " ORDER BY T1.ASSY_SEQ ";
		List<Map<String, Object>> tmpResMapList = daoSupport.queryForMapList(selectSql, paramList.toArray());
		tmpResMapList = daoSupport.convertMapKey(tmpResMapList, MapKeyCaseType.UPPER);
		Map<String, Map<String, Object>> resMap = new LinkedHashMap<String, Map<String, Object>>();
		for (int i = 0; i < tmpResMapList.size(); i++) {
			Map<String, Object> map = tmpResMapList.get(i);
			resMap.put(StrKit.toString(map.get("ITEM_CODE_ID")), map);
		}


		return resMap;
	}

	public List<Map<String, Object>> getKeypSnList(String groupId, String moNumberId, String proSn) {
		String selectSql = "SELECT T.ID,T.ITEM_CODE_ID,T.KEYP_SN,T.KEYP_TIME,T.KEYP_QTY,"
				+ "T1.NAME AS OPERATION_USER FROM T_WIP_KEYP_INFO T "
				+ "LEFT JOIN SY_USER T1 ON T.OPERATION_USER = T1.ID "
				+ "WHERE  T.GROUP_ID = ? AND T.MO_NUMBER_ID = ? AND T.PRO_SN = ? AND T.IS_VALID = 'Y'";
		List<Map<String, Object>> resMapList = daoSupport.queryForMapList(selectSql,
				new Object[] { groupId, moNumberId, proSn });
		resMapList = daoSupport.convertMapKey(resMapList, MapKeyCaseType.UPPER);
		//合并相同物料行
		Map<String, Map<String, Object>> mergedMap = new HashMap<>();

        for (Map<String, Object> record : resMapList) {
            String itemCodeId = (String) record.get("ITEM_CODE_ID");
            if (mergedMap.containsKey(itemCodeId)) {
				Map<String, Object> existingRecord = mergedMap.get(itemCodeId);

                // KEYP_QTY 数字相加
                BigDecimal existingQty = NumberKit.toBigDecimal(existingRecord.get("KEYP_QTY").toString());
                BigDecimal newQty = NumberKit.toBigDecimal(record.get("KEYP_QTY").toString());
                existingRecord.put("KEYP_QTY", existingQty.add(newQty));

                // KEYP_TIME 取最大值
                Date existingTime = (Date) existingRecord.get("KEYP_TIME");
                Date newTime = (Date) record.get("KEYP_TIME");
                if (newTime != null && (existingTime == null || newTime.after(existingTime))) {
                    existingRecord.put("KEYP_TIME", newTime);
                }

                // KEYP_SN 合并并用逗号分隔
                String existingSn = (String) existingRecord.get("KEYP_SN");
                String newSn = (String) record.get("KEYP_SN");
                existingRecord.put("KEYP_SN", existingSn + "," + newSn);
            } else {
                mergedMap.put(itemCodeId, new HashMap<>(record));
            }
        }
        resMapList = new ArrayList<>(mergedMap.values());
		return resMapList;
	}

	public PmMoOnline getMoOnlineInfo(String moId) {
		PmMoOnline pmMoOnline = null;
		PmMoBase pmMoBase = daoSupport.find(moId, PmMoBase.class);
		if (null != pmMoBase) {
			IWrapper<PmMoOnline> qWrapper = WrapperBuilder.create(PmMoOnline.class);
			qWrapper.eq(PmMoOnline::getDataAuth, pmMoBase.getDataAuth()).eq(PmMoOnline::getMoNumber,
					pmMoBase.getMoNumber());
			pmMoOnline = daoSupport.find(qWrapper);
		}
		return pmMoOnline;
	}

	public CoGroup getIsMold(String groupCode,String dataAuth) {
		CoGroup coGroup = null;
		IWrapper<CoGroup> qWrapper = WrapperBuilder.create(CoGroup.class);
		qWrapper.eq(CoGroup::getDataAuth, dataAuth).eq(CoGroup::getGroupCode,
				groupCode);
		coGroup = daoSupport.find(qWrapper);

		return coGroup;
	}

	/**
	 * 获取在制信息
	 * @param proSn
	 * @return
	 */
	public WipTracking getWipTracking(String proSn){
		WipTracking wipTracking = null;
		IWrapper<WipTracking> qWrapper = WrapperBuilder.create(WipTracking.class);
		qWrapper.eq(WipTracking::getProSn, proSn);
		wipTracking = daoSupport.find(qWrapper);
		return wipTracking;
	}

	/**
	 * 获取在线模具
	 * @param moId
	 * @param workStaonId
	 * @return
	 */

	public List<Map<String,Object>> getOnLineMoldInfo(String moId,String workStaonId) {
		PmMoBase pmMoBase = daoSupport.find(moId, PmMoBase.class);
		String sql = "SELECT\n" +
				"\tt1.mold_no,t4.holenumber,t5.diecasting_num \n" +
				"FROM\n" +
				"t_co_mold_onlin t1\n" +
				"LEFT JOIN t_mj_info t2 on t1.mold_no = t2. code\n" +
				"LEFT JOIN t_co_item t3 on t2.item_ids = t3.id\n" +
				"LEFT JOIN t_co_item_extend t4 on t3.id = t4.item_id\n" +
				"LEFT JOIN t_co_product_mold_sub t5 on t3.id = t5.mold_item_code_id\n" +
				"WHERE t1.mo_number = ? AND  t1.is_online = '0' \n" +
				"AND t1.workstion_id = ? ORDER BY t1.create_time DESC LIMIT 1";
		return daoSupport.queryForMapList(sql, new Object[]{ pmMoBase.getMoNumber(),workStaonId});
	}

	/**
	 * 获取制令单管控关键物料
	 * @param moId
	 * @param groupId
	 * @return
	 */
	public List<Map<String,Object>> getTechItemItem(String moId,String groupId){
		PmMoBase pmMoBase = daoSupport.find(moId, PmMoBase.class);
		String sql = "SELECT\n" +
				"  t4.id,\n" +
				"\tt4.item_code,\n" +
				"\tt4.item_name\n" +
				"FROM\n" +
				"\tt_pm_mo_base t1\n" +
				"\tLEFT JOIN t_co_tech_item t2 on t1.model_code_id = t2.model_code_id\n" +
				"\tLEFT JOIN t_co_tech_item_sub t3 on t2.id = t3.ti_id\n" +
				"\tLEFT JOIN t_co_item t4 on t3.item_code_id = t4.id\n" +
				"WHERE\n" +
				"\tt1.mo_number = ?\n" +
				"\tAND t2.group_id = ?\n" +
				"GROUP BY\n" +
				"  t4.id,\n" +
				"\tt4.item_code,\n" +
				"\tt4.item_name";
		return daoSupport.queryForMapList(sql,pmMoBase.getMoNumber(),groupId);
	}

	/**
	 * 获取投料物料信息
	 * @param moId
	 * @param workstionId
	 * @return
	 */
	public List<Map<String,Object>> getFeedRecordInfo(String moId,String workstionId){
		PmMoBase pmMoBase = daoSupport.find(moId, PmMoBase.class);
		String sql = "SELECT\n" +
				"\titem_code_id \n" +
				"FROM\n" +
				"\tt_sc_feeding_record_info \n" +
				"WHERE\n" +
				"\tmo_number = ?\n" +
				"\tAND workstion_id = ?";
		return daoSupport.queryForMapList(sql,pmMoBase.getMoNumber(),workstionId);
	}

	public void updateMoldLifeNum(String moldNo,float num){
		String sql = "UPDATE t_mj_info SET usage_frequency = usage_frequency+?,last_life_num = life_num - usage_frequency - ? WHERE code = ? ";
		daoSupport.executeSQL(sql, new Object[]{ num,num,moldNo});
	}

	public int getMoldOnlineInfo(String moId,String workStaionId) {
		PmMoBase pmMoBase = daoSupport.find(moId, PmMoBase.class);
		String selectSql = "SELECT\n" +
				"\tCOUNT(1) \n" +
				"FROM\n" +
				"t_co_mold_onlin t1\n" +
				"LEFT JOIN t_mj_info t2 on t1.mold_no = t2. code\n" +
				"LEFT JOIN t_co_item t3 on t2.item_ids = t3.id\n" +
				"WHERE t1.mo_number = ? \n" +
				"AND t1.workstion_id = ?\n" +
				"AND t1.is_online = '0'\n" +
				"AND t3.item_code IN (\n" +
				"\tSELECT\n" +
				"\t\ts2.mold_item_code \n" +
				"\tFROM\n" +
				"\t\tt_co_product_mold s1  \n" +
				"\t\tLEFT JOIN t_co_product_mold_sub s2 on s1.id = s2.pm_id\n" +
				"\t\twhere s1.item_code_id = (SELECT item_code_id FROM t_co_bom WHERE id = ?) \n" +
				")";
		return  daoSupport.queryForInt(selectSql, new Object[] { pmMoBase.getMoNumber(),workStaionId,pmMoBase.getModelCodeId()});
	}

	public Map<String, List<WipStationItem>> getWipStationItemMap(String[] itemIds) {
		IWrapper<WipStationItem> qWrapper = WrapperBuilder.create(WipStationItem.class);
		qWrapper.in(WipStationItem::getId, Arrays.asList(itemIds)).orderByDesc(WipStationItem::getItemCodeStation,
				WipStationItem::getLoadTime, WipStationItem::getCreateTime);
		List<WipStationItem> list = daoSupport.queryForBeanList(qWrapper);
		Map<String, List<WipStationItem>> resMap = new HashMap<String, List<WipStationItem>>();
		for (WipStationItem wipStationItem : list) {
			String itemCodeStation = wipStationItem.getItemCodeStation();
			if (resMap.containsKey(itemCodeStation)) {
				List<WipStationItem> tmpList = resMap.get(itemCodeStation);
				tmpList.add(wipStationItem);
				resMap.put(itemCodeStation, tmpList);
			} else {
				List<WipStationItem> tmpList = new ArrayList<WipStationItem>();
				tmpList.add(wipStationItem);
				resMap.put(itemCodeStation, tmpList);
			}
		}
		return resMap;
	}

	public MoInfoVo getMoInfoByAreaId(String areaId) {
		String selectSql = "SELECT T.ID AS MO_ONLINE_ID,T1.ID AS MO_ID,T1.MODEL_CODE_ID,T1.MO_NUMBER,T3.ITEM_NAME AS MODEL_NAME,T3.ITEM_CODE AS MODEL_CODE ,"
				+ "T3.ITEM_SPEC AS MODEL_SPEC,T2.MODEL_VER FROM T_PM_MO_ONLINE T "
				+ "LEFT JOIN T_PM_MO_BASE T1 ON T.MO_NUMBER = T1.MO_NUMBER AND T.DATA_AUTH = T1.DATA_AUTH "
				+ "LEFT JOIN T_CO_BOM T2 ON T2.ID = T1.MODEL_CODE_ID "
				+ "LEFT JOIN T_CO_ITEM T3 ON T3.ID = T2.ITEM_CODE_ID WHERE T.AREA_ID = ?";
		MoInfoVo moInfoVo = daoSupport.queryForBean(selectSql, new Object[] { areaId }, MoInfoVo.class);
		return moInfoVo;
	}

	public List<FeedInfoVo> getFeedInfo(String workStationId, String moId) {
		CoArea coArea = daoSupport.find(workStationId, CoArea.class);
		PmMoBase moBase = daoSupport.find(moId, PmMoBase.class);
		IWrapper<CoGroup> gWrapper = WrapperBuilder.create(CoGroup.class);
		gWrapper.eq(CoGroup::getDataAuth, coArea.getDataAuth()).eq(CoGroup::getGroupCode, coArea.getGroupCode());
		CoGroup coGroup = daoSupport.find(gWrapper);
		String selectSql = "SELECT T.ITEM_CODE_ID,T.CONTROL_QTY,T.IS_OPTIONAL,T2.ITEM_CODE,T2.ITEM_NAME,T2.ITEM_SPEC,T4.ONLINE_QTY "
				+ " FROM T_CO_TECH_ITEM_SUB T LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID "
				+ " LEFT JOIN (SELECT T3.ITEM_CODE_STATION AS ITEM_CODE_ID,SUM(T3.ITEM_QTY) AS ONLINE_QTY  FROM V_WIP_STATION_ITEM T3 WHERE T3.WORKSTATION_ID = ? AND T3.MO_NUMBER = ? GROUP BY T3.ITEM_CODE_STATION ) T4 ON T.ITEM_CODE_ID = T4.ITEM_CODE_ID  "
				+ " WHERE T.TI_ID IN (SELECT ID FROM T_CO_TECH_ITEM T1 WHERE T1.MODEL_CODE_ID = ? AND T1.GROUP_ID = ? AND T1.PRODUCT_STEP = ?)"
				// 2024-04-28，林逸轩，#38655，增加过滤条件关键件不展示
				+ " and not exists(select 1 from T_CO_TECH_ITEM_RULE R where R.ITEM_CODE_ID = T.item_code_id and R.data_auth = T.data_auth and R.is_enabled = 'Y')";
		List<FeedInfoVo> feedInfoVos = daoSupport.queryForBeanList(selectSql,
				new Object[] { workStationId, moBase.getMoNumber(), moBase.getModelCodeId(), coGroup.getId(),
						moBase.getProductStep() },
				FeedInfoVo.class);
		for (FeedInfoVo feedInfoVo : feedInfoVos) {
			if (StrKit.isBlank(feedInfoVo.getOnlineQty())) {
				feedInfoVo.setIsFeed("N");
			} else {
				feedInfoVo.setIsFeed("Y");
			}
		}
		return feedInfoVos;
	}



	public List<FeedInfoVo> getFeedInfoNew(String workStationId, String moId) {
		CoArea coArea = daoSupport.find(workStationId, CoArea.class);
		PmMoBase moBase = daoSupport.find(moId, PmMoBase.class);
		IWrapper<CoGroup> gWrapper = WrapperBuilder.create(CoGroup.class);
		gWrapper.eq(CoGroup::getDataAuth, coArea.getDataAuth()).eq(CoGroup::getGroupCode, coArea.getGroupCode());
		CoGroup coGroup = daoSupport.find(gWrapper);

		String selectSql = " SELECT T.ITEM_CODE_ID,T.CONTROL_QTY,T.IS_OPTIONAL,T2.ITEM_CODE,T2.ITEM_NAME,T2.ITEM_SPEC,COALESCE(T4.ONLINE_QTY, 0) AS ONLINE_QTY,COALESCE(SUM(T5.feed_qty), 0) AS TOTAL_FEED_QTY"
				+ " FROM T_CO_TECH_ITEM_SUB T "
				+ " LEFT JOIN T_CO_ITEM T2 ON T.ITEM_CODE_ID = T2.ID "
				+ " LEFT JOIN (SELECT ITEM_CODE_STATION AS ITEM_CODE_ID,SUM(ITEM_QTY) AS ONLINE_QTY "
				+ " FROM T_WIP_STATION_ITEM WHERE WORKSTATION_ID = ? AND MO_NUMBER = ? "
				+ " GROUP BY ITEM_CODE_STATION) T4 ON T.ITEM_CODE_ID = T4.ITEM_CODE_ID " 
				+ " LEFT JOIN t_sc_feeding_record_info T5 ON T5.ITEM_CODE_ID = T.ITEM_CODE_ID AND T5.workstion_id = ? AND T5.MO_NUMBER = ? "
				+ " WHERE T.TI_ID IN (SELECT ID FROM T_CO_TECH_ITEM WHERE MODEL_CODE_ID = ? AND GROUP_ID = ? AND PRODUCT_STEP = ?) "
				+ " AND NOT EXISTS(SELECT 1 FROM T_CO_TECH_ITEM_RULE WHERE ITEM_CODE_ID = T.item_code_id AND data_auth = T.data_auth AND is_enabled = 'Y') "
				+ " GROUP BY T.ITEM_CODE_ID, T.CONTROL_QTY,T.IS_OPTIONAL, T2.ITEM_CODE,T2.ITEM_NAME,T2.ITEM_SPEC,T4.ONLINE_QTY ";
 
		List<FeedInfoVo> feedInfoVos = daoSupport.queryForBeanList(selectSql,
				new Object[] { workStationId, moBase.getMoNumber(), workStationId,  moBase.getMoNumber(), moBase.getModelCodeId(), coGroup.getId(),
						moBase.getProductStep() },
				FeedInfoVo.class);

		LOGGER.debug("feedInfoVos 内容: {}", feedInfoVos); 
//		LOGGER.info("55555555555555555555555555"+feedInfoVos.size());

		if (feedInfoVos != null) {
			feedInfoVos.removeIf(Objects::isNull);
			for (FeedInfoVo feedInfoVo : feedInfoVos) {
				//是否投料：根据投料数量判断
				Integer qty = feedInfoVo.getTotalFeedQty();
				if (qty != null && qty > 0){
					feedInfoVo.setIsFeed("Y");
				} else {
					feedInfoVo.setIsFeed("N");
				}

				String control_qty = feedInfoVo.getControlQty();
				BigDecimal plan_qty = moBase.getPlanQty();
				//需投料数量
				if (control_qty != null && plan_qty != null){
					BigDecimal control = new BigDecimal(control_qty);
					BigDecimal plan_num = control.multiply(plan_qty);
					feedInfoVo.setPlanQty(plan_num.toString());
				} else {
					feedInfoVo.setPlanQty("0");
				}

			}
		}

		return feedInfoVos;
	}




	private static final Logger LOGGER = LoggerFactory.getLogger(CustomerInsertHandler.class);

	public List<ProcessPassVo> getProcessPass(String moNumber, String groupCode) {
		LOGGER.info("4444444444444444444444444444444444444444"+moNumber);
		LOGGER.info("5555555555555555555555555555555555555"+groupCode);
		String sql="SELECT W.*, U.ID AS UID, U.NAME AS UNAME" +
				"  FROM T_WIP_TRACKING W" +
				"  LEFT JOIN SY_USER U ON U.ID = W.CREATE_USER" +
				" WHERE W.MO_NUMBER = ? AND W.GROUP_CODE = ? ";

		return daoSupport.queryForBeanList(sql, new Object[] { moNumber, groupCode  }, ProcessPassVo.class);

	}
}
