package moredev.productionctrl.feederinfo.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserAuthDetail;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import com.more.mes.util.db.EnumDbType;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import cn.hutool.core.convert.Convert;
import moredev.common.cls.command.MultilingualUtil;
import moredev.productionctrl.feederinfo.dao.IFeederStockInfoDao;
import moredev.productionctrl.feederinfo.dao.MaintenanceInfoDao;
import moredev.productionctrl.feederinfo.model.entity.FeederMaintainDetail;
import moredev.productionctrl.feederinfo.model.entity.FeederMaintainInfo;
import moredev.productionctrl.feederinfo.model.entity.FeederMaintainItem;
import moredev.productionctrl.feederinfo.model.entity.FeederRepairInfo;
import moredev.productionctrl.feederinfo.model.entity.FeederSnLog;
import moredev.productionctrl.feederinfo.model.entity.FeederStockInfo;
import moredev.productionctrl.feederinfo.service.MaintenanceInfoService;
import moredev.productionctrl.productioncontrol.wipxraycheck.util.McFileUtil;

/**
 * 
 * @Title FEEDER维保信息
 * @description FEEDER维保信息
 * @ClassName MaintenanceInfoServiceImpl.java
 * @author mkc
 * @version 1.0 developer 2023年8月10日 下午5:32:51 created
 * @see MaintenanceInfoServiceImpl.java
 * @since 2023年8月10日 下午5:32:51
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
@Service
public class MaintenanceInfoServiceImpl extends BaseServiceImpl<FeederMaintainInfo> implements MaintenanceInfoService {
	private static final Logger LOGGER = LoggerFactory.getLogger(FeederStockInfoServiceImpl.class);
	
	DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	
	@Autowired
	private MaintenanceInfoDao maintenanceInfoDao;
	
	@Autowired
	private IFeederStockInfoDao feederStockInfoDao;
	
	/**
	 * 获取需要维保信息列表
	 *
	 * @param paramMap
	 * @return
	 */
	@Override
	public Map<String, Object> getFeederRepairList(Map<String, Object> paramMap) {
		Map<String, Object> resMap = new HashMap<>();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String userId = userPrincipal.getUserId();
		List<UserAuthDetail> userAuthDetails = userPrincipal.getUserAuthDetails();
		List<String> userAuthList = new ArrayList<String>();
		for (UserAuthDetail userAuthDetail : userAuthDetails) {
			userAuthList.add(userAuthDetail.getId());
		}
		String userAuths = "('" + StrKit.join("','", userAuthList.toArray()) + "')";

		String dataAuth = Convert.toStr(paramMap.get("dataAuth"));
		String feederSn = Convert.toStr(paramMap.get("feederSn"));
		String feederSpec = Convert.toStr(paramMap.get("feederSpec"));
		String status = Convert.toStr(paramMap.get("status"));
		String feederType = Convert.toStr(paramMap.get("feederType"));
		String maintainStatus = Convert.toStr(paramMap.get("maintainStatus"));
		int page = Convert.toInt(paramMap.get("page"),1);
		int pageSize = Convert.toInt(paramMap.get("pageSize"),10);
		Pager pager = Pager.byPage(page, pageSize);
		Map<String, Object> map = new HashMap<>();
		String maintainStatusSql = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			maintainStatusSql = ",CASE WHEN ((COALESCE(T1.CURRENT_USE_QTY,0) >= COALESCE(T1.MAINTAIN_QTY,0)) OR \r\n" + 
					"					              (CLOCK_TIMESTAMP() >= (T1.MAINTAIN_TIME + (coalesce(T1.MAINTAIN_DAY, 0)||'day')::INTERVAL))) THEN  '3' \r\n" + 
					"					         WHEN ((COALESCE(T1.CURRENT_USE_QTY,0) >= (COALESCE(T1.MAINTAIN_QTY,0) - COALESCE(T1.REMAIN_QTY,0))) OR \r\n" + 
					"					              (CLOCK_TIMESTAMP() >= (T1.MAINTAIN_TIME + (coalesce(T1.MAINTAIN_DAY, 0)||'day')::INTERVAL - (coalesce(T1.								REMAIN_DAY, 0)||'day')::INTERVAL))) THEN   '2' \r\n" + 
					"					          ELSE  '1'  END  AS MAINTAIN_STATUS   ";
		}else{
			maintainStatusSql = ",CASE\r\n" + 
					"                   WHEN ((COALESCE(T1.CURRENT_USE_QTY,0) >= COALESCE(T1.MAINTAIN_QTY,0)) OR\r\n" + 
					"                        (SYSDATE >= (T1.MAINTAIN_TIME + T1.MAINTAIN_DAY))) THEN\r\n" + 
					"                    '3'\r\n" + 
					"                   WHEN ((COALESCE(T1.CURRENT_USE_QTY,0) >= (COALESCE(T1.MAINTAIN_QTY,0) - COALESCE(T1.REMAIN_QTY,0))) OR\r\n" + 
					"                        (SYSDATE >= (T1.MAINTAIN_TIME + T1.MAINTAIN_DAY - T1.REMAIN_DAY))) THEN\r\n" + 
					"                    '2'\r\n" + 
					"                   ELSE\r\n" + 
					"                    '1'\r\n" + 
					"               END AS MAINTAIN_STATUS  ";
			
		}
		String sql = "SELECT * FROM (SELECT T7.NAME AS DATA_AUTH_NAME,T1.ID,T2.NAME AS CREATENAME,T3.NAME AS EDITNAME,T1.DATA_AUTH,T1.FEEDER_SN,T4.VALUE AS STATUS,T1.FEEDER_ID,\n"
				+ "T5.VALUE AS FEEDER_SPEC,T1.FEEDER_SPEC AS FEEDER_SPEC_VALUE,T6.VALUE AS FEEDER_TYPE,T1.FEEDER_TYPE AS FEEDER_TYPE_KEY,T1.CREATE_USER,T1.CREATE_TIME,T1.EDIT_USER,T1.EDIT_TIME,T1.STATUS AS STATUS_VALUE\n"
				+
				maintainStatusSql +
				"FROM T_FEEDER_STOCK_INFO  T1\n" +
				"LEFT JOIN SY_USER T2 ON T2.ID=T1.CREATE_USER\n" +
				"LEFT JOIN SY_USER T3 ON T3.ID=T1.EDIT_USER\n" +
				"LEFT JOIN SY_DICT_VAL T4 ON  T4.CODE=T1.STATUS AND T4.DICT_CODE='FEEDER_STATUS'\n" +
				"LEFT JOIN SY_DICT_VAL T5 ON  T5.CODE=T1.FEEDER_SPEC AND T5.DICT_CODE='FEEDER_SPEC'\n" +
				"LEFT JOIN SY_DICT_VAL T6 ON  T6.CODE=T1.FEEDER_TYPE AND T6.DICT_CODE='FEEDER_TYPE'\n" +
				"LEFT JOIN SY_DEPT T7 ON  T7.ID=T1.DATA_AUTH ) T WHERE 1=1 \n";
		String sqlWhere = "and T.MAINTAIN_STATUS in ('2','3') \n";
		if (StrKit.isNotBlank(dataAuth)) {
			sqlWhere += " AND T.DATA_AUTH = :dataAuth ";
			map.put("dataAuth", dataAuth);
		} else {
			sqlWhere += " AND T.DATA_AUTH in " + userAuths;
		}
		if (StrKit.isNotBlank(feederSn)) {
			sqlWhere += " AND T.FEEDER_SN LIKE '%' || :feederSn || '%' ";
			map.put("feederSn", feederSn);
		}
		if (StrKit.isNotBlank(feederSpec)) {
			sqlWhere += " AND T.FEEDER_SPEC_VALUE = :feederSpec ";
			map.put("feederSpec", feederSpec);
		}
		if (StrKit.isNotBlank(status)) {
			sqlWhere += " AND T.STATUS_VALUE = :status ";
			map.put("status", status);
		}
		if (StrKit.isNotBlank(feederType)) {
			sqlWhere += " AND T.FEEDER_TYPE_KEY =  :feederType ";
			map.put("feederType", feederType);
		}
		if (StrKit.isNotBlank(maintainStatus)) {
			sqlWhere += " AND T.MAINTAIN_STATUS = :maintainStatus ";
			map.put("maintainStatus", maintainStatus);
		}
		String orderBy =  " ORDER BY T.CREATE_TIME DESC ";
		try {
			PagingResult<Map<String, Object>> pageResult = daoSupport.pageForMapList(sql + sqlWhere + orderBy, pager, map);
			long count = pageResult.getTotalRecord();
			List<Map<String, Object>> resList = pageResult.getItems();
			resList = MapKeyToUpperCase.upperCaseMapList(resList);
			resMap.put("msg", "获取成功");
			resMap.put("code", ResponseCode.SUCCESS.getCode());
			resMap.put("data", resList);
			resMap.put("count", count);
		}catch (Exception e) {
			LOGGER.error("获取需要维保信息列表异常：",e);
			resMap.put("msg", "获取需要维保信息列表异常:" + e.getMessage());
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
        }
        return resMap;
    }

	/**
	 * 获取维修履历列表
	 *
	 * @param paramMap
	 * @return
	 */
	@Override
	public Map<String, Object> getRepairLogList(Map<String, Object> paramMap) {
		Map<String, Object> resMap = new HashMap<>();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String userId = userPrincipal.getUserId();
		String dataAuth = Convert.toStr(paramMap.get("dataAuth"));
		String feederSn = Convert.toStr(paramMap.get("feederSn"));
		String feederSpec = Convert.toStr(paramMap.get("feederSpec"));
		String status = Convert.toStr(paramMap.get("status"));
		String feederType = Convert.toStr(paramMap.get("feederType"));
		String maintainStatus = Convert.toStr(paramMap.get("maintainStatus"));
		int page = Convert.toInt(paramMap.get("page"), 1);
		int pageSize = Convert.toInt(paramMap.get("pageSize"), 10);
		Pager pager = Pager.byPage(page, pageSize);
		Map<String, Object> map = new HashMap<>();
		String maintainStatusSql = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			maintainStatusSql = ",CASE WHEN ( (T4.CURRENT_USE_QTY >= (T4.MAINTAIN_QTY -  T4.REMAIN_QTY )) or (CLOCK_TIMESTAMP() >= (T4.MAINTAIN_TIME +(coalesce(T4.MAINTAIN_DAY, 0)||'day')::INTERVAL- (coalesce(T4.REMAIN_DAY, 0)||'day')::INTERVAL )  )) THEN '2'\n" +
					"WHEN ( (T4.CURRENT_USE_QTY >= T4.MAINTAIN_QTY ) or (CLOCK_TIMESTAMP() >= (T4.MAINTAIN_TIME +(coalesce(T4.MAINTAIN_DAY, 0)||'day')::INTERVAL)  )) THEN '3'\n" +
					"ELSE '1' END AS MAINTAIN_STATUS\n";
		} else {
			maintainStatusSql = ",CASE WHEN ((T4.CURRENT_USE_QTY >= (T4.MAINTAIN_QTY - T4.REMAIN_QTY)) OR (SYSDATE >= (T4.MAINTAIN_TIME + T4.MAINTAIN_DAY - T4.REMAIN_DAY))) THEN '2'\n" +
					"WHEN ((T4.CURRENT_USE_QTY >= T4.MAINTAIN_QTY) OR (SYSDATE >= (T4.MAINTAIN_TIME + T4.MAINTAIN_DAY))) THEN '3'\n" +
					"ELSE '1' END AS MAINTAIN_STATUS\n";
			
		}
		String sql = "SELECT * FROM (SELECT T1.CREATE_TIME,T1.DATA_AUTH,T6.NAME AS DATA_AUTH_NAME,T1.FEEDER_SN,T4.FEEDER_SPEC,T4.FEEDER_TYPE,T4.FEEDER_ID,T2.NAME AS REPORT_USER,T1.REPORT_REASON,T1.REPORT_TIME,\n" +
				"T3.NAME AS REPAIR_USER,T1.REPAIR_TIME,T5.ERROR_NAME AS ERROR_CODE,T1.ERROR_CODE AS ERROR_CODE_VALUE,T1.REPAIR_WAY,T1.ERROR_RESAON,T1.REPAIR_CHECK,T4.STATUS \n"
				+
				maintainStatusSql +
				"FROM T_FEEDER_REPAIR_INFO T1\n" +
				"LEFT JOIN SY_USER T2 ON T2.ID=T1.REPORT_USER \n" +
				"LEFT JOIN SY_USER T3 ON T3.ID=T1.REPAIR_USER  \n" +
				"LEFT JOIN T_FEEDER_STOCK_INFO T4 ON T4.FEEDER_SN=T1.FEEDER_SN AND T1.DATA_AUTH=T4.DATA_AUTH \n" +
				"LEFT JOIN T_CO_ERROR_CODE T5 ON T1.ERROR_CODE = T5.ERROR_CODE AND T5.ERROR_CLASS = '3'  AND T5.STATUS = '1' \n" +
				"LEFT JOIN SY_DEPT T6 ON  T6.ID=T1.DATA_AUTH ) T WHERE 1=1\n";
		String sqlWhere = "";
		if (StrKit.isNotBlank(dataAuth)) {
			sqlWhere += " AND T.DATA_AUTH = :dataAuth ";
			map.put("dataAuth", dataAuth);
		} else {
			sqlWhere += " AND T.DATA_AUTH in ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID = :userId )  ";
			map.put("userId", userId);
		}
		if (StrKit.isNotBlank(feederSn)) {
			sqlWhere += " AND T.FEEDER_SN LIKE '%' || :feederSn || '%' ";
			map.put("feederSn", feederSn);
		}
		if (StrKit.isNotBlank(feederSpec)) {
			sqlWhere += " AND T.FEEDER_SPEC = :feederSpec ";
			map.put("feederSpec", feederSpec);
		}
		if (StrKit.isNotBlank(status)) {
			sqlWhere += " AND T.STATUS = :status ";
			map.put("status", status);
		}
		if (StrKit.isNotBlank(feederType)) {
			sqlWhere += " AND T.FEEDER_TYPE = :feederType ";
			map.put("feederType", feederType);
		}
		if (StrKit.isNotBlank(maintainStatus)) {
			sqlWhere += " AND T.MAINTAIN_STATUS = :maintainStatus ";
			map.put("maintainStatus", maintainStatus);
		}
		String orderBy = " ORDER BY T.CREATE_TIME DESC ";
		try {
			PagingResult<Map<String, Object>> pageResult = daoSupport.pageForMapList(sql + sqlWhere + orderBy, pager, map);
			long count = pageResult.getTotalRecord();
			List<Map<String, Object>> resList = pageResult.getItems();
			resList = MapKeyToUpperCase.upperCaseMapList(resList);
			resMap.put("msg", "获取成功");
			resMap.put("code", ResponseCode.SUCCESS.getCode());
			resMap.put("data", resList);
			resMap.put("count", count);
		} catch (Exception e) {
			LOGGER.error("获取维修履历列表异常：", e);
			resMap.put("msg", "获取维修履历列表异常：" + e.getMessage());
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
		}
		return resMap;
	}

	/**
	 * 获取保养履历列表
	 *
	 * @param paramMap
	 * @return
	 */
	@Override
	public Map<String, Object> getMaintainLogList(Map<String, Object> paramMap) {
		Map<String, Object> resMap = new HashMap<>();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String userId = userPrincipal.getUserId();
		String dataAuth = Convert.toStr(paramMap.get("dataAuth"));
		String feederSn = Convert.toStr(paramMap.get("feederSn"));
		String feederSpec = Convert.toStr(paramMap.get("feederSpec"));
		String status = Convert.toStr(paramMap.get("status"));
		String feederType = Convert.toStr(paramMap.get("feederType"));
		String maintainStatus = Convert.toStr(paramMap.get("maintainStatus"));
		int page = Convert.toInt(paramMap.get("page"), 1);
		int pageSize = Convert.toInt(paramMap.get("pageSize"), 10);
		Pager pager = Pager.byPage(page, pageSize);
		Map<String, Object> map = new HashMap<>();
		String maintainStatusSql = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			maintainStatusSql = ",CASE WHEN ( (T3.CURRENT_USE_QTY >= (T3.MAINTAIN_QTY -  T3.REMAIN_QTY )) or (CLOCK_TIMESTAMP() >= (T3.MAINTAIN_TIME +(coalesce(T3.MAINTAIN_DAY, 0)||'day')::INTERVAL- (coalesce(T3.REMAIN_DAY, 0)||'day')::INTERVAL )  )) THEN '2'\n" +
					"WHEN ( (T3.CURRENT_USE_QTY >= T3.MAINTAIN_QTY ) or (CLOCK_TIMESTAMP() >= (T3.MAINTAIN_TIME +(coalesce(T3.MAINTAIN_DAY, 0)||'day')::INTERVAL)  )) THEN '3'\n" +
					"ELSE '1' END AS MAINTAIN_STATUS\n";
		} else {
			maintainStatusSql = ",CASE WHEN ((T3.CURRENT_USE_QTY >= (T3.MAINTAIN_QTY - T3.REMAIN_QTY)) OR (SYSDATE >= (T3.MAINTAIN_TIME + T3.MAINTAIN_DAY - T3.REMAIN_DAY))) THEN '2'\n" +
					"WHEN ((T3.CURRENT_USE_QTY >= T3.MAINTAIN_QTY) OR (SYSDATE >= (T3.MAINTAIN_TIME + T3.MAINTAIN_DAY))) THEN '3'\n" +
					"ELSE '1' END AS MAINTAIN_STATUS\n";
			
		}
		String sql = "SELECT * FROM (SELECT T1.DATA_AUTH,T4.NAME AS DATA_AUTH_NAME,T2.FEEDER_SN,T5.NAME AS CREATE_USER,TO_CHAR(T2.MAINTAIN_TIME, 'yyyy-MM-dd HH24:mi:ss') AS CREATE_TIME,\n" +
				"T1.MAINTAIN_ITEM_CODE,T1.MAINTAIN_ITEM_NAME,T1.MAINTAIN_WAY,T1.MAINTAIN_CONTENT,T3.FEEDER_TYPE,T3.STATUS,T3.FEEDER_SPEC\n"
				+
				maintainStatusSql +
				"FROM T_FEEDER_MAINTAIN_DETAIL T1\n" +
				"LEFT JOIN T_FEEDER_MAINTAIN_INFO T2 ON T1.MAINTAIN_ID = T2.ID\n" +
				"LEFT JOIN T_FEEDER_STOCK_INFO T3 ON T2.FEEDER_SN = T3.FEEDER_SN AND T2.DATA_AUTH = T3.DATA_AUTH\n" +
				"LEFT JOIN SY_DEPT T4 ON T4.ID = T1.DATA_AUTH\n" +
				"LEFT JOIN SY_USER T5 ON T2.MAINTAIN_USER = T5.ID) T WHERE 1=1\n";
		String sqlWhere = "";
		if (StrKit.isNotBlank(dataAuth)) {
			sqlWhere += " AND T.DATA_AUTH = :dataAuth ";
			map.put("dataAuth", dataAuth);
		} else {
			sqlWhere += " AND T.DATA_AUTH in ( SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID = :userId )  ";
			map.put("userId", userId);
		}
		if (StrKit.isNotBlank(feederSn)) {
			sqlWhere += " AND T.FEEDER_SN LIKE '%' || :feederSn || '%' ";
			map.put("feederSn", feederSn);
		}
		if (StrKit.isNotBlank(feederSpec)) {
			sqlWhere += " AND T.FEEDER_SPEC = :feederSpec ";
			map.put("feederSpec", feederSpec);
		}
		if (StrKit.isNotBlank(status)) {
			sqlWhere += " AND T.STATUS = :status ";
			map.put("status", status);
		}
		if (StrKit.isNotBlank(feederType)) {
			sqlWhere += " AND T.FEEDER_TYPE  = :feederType ";
			map.put("feederType", feederType);
		}
		if (StrKit.isNotBlank(maintainStatus)) {
			sqlWhere += " AND T.MAINTAIN_STATUS = :maintainStatus ";
			map.put("maintainStatus", maintainStatus);
		}
		String orderBy = " ORDER BY T.CREATE_TIME DESC ";
		try {
			PagingResult<Map<String, Object>> pageResult = daoSupport.pageForMapList(sql + sqlWhere + orderBy, pager, map);
			long count = pageResult.getTotalRecord();
			List<Map<String, Object>> resList = pageResult.getItems();
			resList = MapKeyToUpperCase.upperCaseMapList(resList);
			resMap.put("msg", "获取成功");
			resMap.put("code", ResponseCode.SUCCESS.getCode());
			resMap.put("data", resList);
			resMap.put("count", count);
		} catch (Exception e) {
			LOGGER.error("获取保养履历列表异常：", e);
			resMap.put("msg", "获取保养履历列表异常：" + e.getMessage());
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
		}
		return resMap;
	}

	/**
	 * 获取保养项目列表
	 * @param dataAuth
	 * @return
	 */
	@Override
	public List<Map<String, Object>> getMainTainItemList(String dataAuth) {
		List<Map<String, Object>> mainTainItemList = maintenanceInfoDao.getMainTainItemList(dataAuth);
		mainTainItemList = MapKeyToUpperCase.upperCaseMapList(mainTainItemList);
		return mainTainItemList;
	}

	/**
	 * 获取FEEDER信息
	 * @param paramMap
	 * @return
	 */
	@Override
	public List<Map<String, Object>> getFeederSnList(Map<String, Object> paramMap) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String userId = userPrincipal.getUserId();
		String feederSnStr = Convert.toStr(paramMap.get("feederSn"));
		String[] feederSnArray = feederSnStr.split(",");
		Set<Map<String, Object>> feederList = new HashSet<>();
		Map<String, Object> feederInfo = null;
		for (String feederSn : feederSnArray) {
			feederInfo = maintenanceInfoDao.getFeederSnInfo(feederSn, userId, dataAuth);
			if (feederInfo != null) {
				feederInfo = MapKeyToUpperCase.upperCaseMap(feederInfo);
				feederList.add(feederInfo);
			}
		}
		return new ArrayList<>(feederList);
	}

	/**
	 * 保存保养信息
	 *
	 * @param paramMap
	 * @author mkc
	 * @since 2023年8月11日 上午9:59:02
	 */
	@Override
	public Map<String, Object> addMainTainInfo(Map<String, Object> paramMap) {
		Map<String, Object> resMap = new HashMap<>();
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try{
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			//保养人
			String maintainUser = Convert.toStr(paramMap.get("maintainUser"), "");
			//feedersn
			String feedersn = Convert.toStr(paramMap.get("FEEDERSN"));
			//保养项目CODE
			String maintainstr = Convert.toStr(paramMap.get("maintainstr"), "");
			//保养名称
			String maintainnamestr = Convert.toStr(paramMap.get("maintainnamestr"), "");
			//保养方法
			String maintainwaystr = Convert.toStr(paramMap.get("maintainwaystr"), "");
			//保养内容
			String maintaincontentstr = Convert.toStr(paramMap.get("maintaincontentstr"), "");
			String[] feederarr = feedersn.split(",");
			String[] maintainItemArr = maintainstr.split(",");
			String[] maintainnameArr = maintainnamestr.split(",");
			String[] maintainwayArr = maintainwaystr.split(",");
			String[] maintaincontentarr = maintaincontentstr.split(",");
			FeederMaintainInfo feederMaintainInfo = new FeederMaintainInfo();
			FeederMaintainDetail feederMaintainDetail = new FeederMaintainDetail();
			for (int i = 0; i < feederarr.length; i++) {
				//主表
				feederMaintainInfo = new FeederMaintainInfo();
				feederMaintainInfo.setFeederSn(feederarr[i]);
				feederMaintainInfo.setMaintainUser(maintainUser);
				feederMaintainInfo.setMaintainTime(DateKit.currentTime());
				ServiceFacade.getAppToolService().addSysDefCol(feederMaintainInfo, userPrincipal);
				FeederMaintainInfo insert = daoSupport.insert(feederMaintainInfo);
				for (int j = 0; j < maintainItemArr.length; j++) {
					//详情
					feederMaintainDetail = new FeederMaintainDetail();
					feederMaintainDetail.setMaintainId(insert.getId());
					feederMaintainDetail.setMaintainItemCode(maintainItemArr[j]);
					feederMaintainDetail.setMaintainItemName(maintainnameArr[j]);
					feederMaintainDetail.setMaintainWay(maintainwayArr[j]);
					feederMaintainDetail.setMaintainContent(maintaincontentarr[j]);
					ServiceFacade.getAppToolService().addSysDefCol(feederMaintainDetail, userPrincipal);
					daoSupport.insert(feederMaintainDetail);
				}
				//修改feeder信息
				editFeederInfoWithMaintain(feederarr[i], userPrincipal.getDataAuth(), maintainUser);
			}
		
			transactionManager.commit(status);
			resMap.put("msg", "保存报修成功");
			resMap.put("code", ResponseCode.SUCCESS.getCode());
		} catch (Exception e) {
			transactionManager.rollback(status);
			LOGGER.error("保存报修异常：", e);
			resMap.put("msg", "保存报修异常：" + e.getMessage());
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
		}
		return resMap;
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
	public void editFeederInfoWithMaintain(String feederSn, String dataAuth, String maintainUser) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		FeederStockInfo feederStockInfo = maintenanceInfoDao.editFeederInfoWithMaintain(feederSn, dataAuth, maintainUser);
		// 插入操作日志表
		FeederSnLog feederSnLog = new FeederSnLog();
		feederSnLog.setFeederSn(feederSn);
		feederSnLog.setFeederType(feederStockInfo.getFeederType());
		feederSnLog.setFeederSpec(feederStockInfo.getFeederSpec());
		feederSnLog.setOperateType("保养");
		feederSnLog.setStatus(feederStockInfo.getStatus());
		ServiceFacade.getAppToolService().addSysDefCol(feederSnLog, userPrincipal);
		daoSupport.insert(feederSnLog);
	}

	/**
	 * 保存报修信息
	 *
	 * @param paramMap
	 * @author mkc
	 * @since 2023年8月15日 下午1:36:28
	 */
	@Override
	public Map<String, Object> addFeederReport(Map<String, Object> paramMap) {
		Map<String, Object> resMap = new HashMap<>();
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction();
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String userId = userPrincipal.getUserId();
			String id = Convert.toStr(paramMap.get("id"));
			String reasonForRepair = Convert.toStr(paramMap.get("reasonForRepair"));
			String feederSn = Convert.toStr(paramMap.get("feederSn"));
			FeederStockInfo feederStockInfo = feederStockInfoDao.getFeederStockById(id);
			if(feederStockInfo == null){
				transactionManager.rollback(status);
				resMap.put("msg", "FEEDER信息不存在");
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				return resMap;
			}
			if (!"0".equals(feederStockInfo.getStatus()) && !"1".equals(feederStockInfo.getStatus())) {
				transactionManager.rollback(status);
				resMap.put("msg", "仅正常/禁用状态下能够进行报修");
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				return resMap;
			}
			if (StrKit.isBlank(reasonForRepair)) {
				transactionManager.rollback(status);
				resMap.put("msg", "报修原因不能为空");
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				return resMap;
			}

			//修改FEEDER库存信息为报修状态
			feederStockInfo.setStatus("4");
			feederStockInfo.setEditTime(new Date());
			feederStockInfo.setEditUser(userId);
			daoSupport.update(feederStockInfo);
			
			//新增报修信息
			FeederRepairInfo feederRepairInfo = new FeederRepairInfo();
			feederRepairInfo.setFeederSn(feederSn);
			feederRepairInfo.setReportUser(userId);
			feederRepairInfo.setReportReason(reasonForRepair);
			feederRepairInfo.setReportTime(new Date());
			ServiceFacade.getAppToolService().addSysDefCol(feederRepairInfo,userPrincipal);
			daoSupport.insert(feederRepairInfo);
			
			transactionManager.commit(status);
			resMap.put("msg", "保存报修成功");
			resMap.put("code", ResponseCode.SUCCESS.getCode());
		} catch (Exception e) {
			transactionManager.rollback(status);
			LOGGER.error("保存报修异常：", e);
			resMap.put("msg", "保存报修异常：" + e.getMessage());
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
		}
		return resMap;
	}

	/**
	 * 保存维修信息
	 *
	 * @param paramMap
	 * @author mkc
	 * @since 2023年8月15日 下午5:17:19
	 */
	@SuppressWarnings({ "unchecked" })
	@Override
	public Map<String, Object> addFeederRepair(Map<String, Object> paramMap) {
		Map<String, Object> resMap = new HashMap<>();
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String userId = userPrincipal.getUserId();
			//不良代码
			String errorCode = Convert.toStr(paramMap.get("errorCode"));
			//维修方式
			String repairWay = Convert.toStr(paramMap.get("repairWay"));
			//故障原因
			String errorResaon = Convert.toStr(paramMap.get("errorResaon"));
			//报告文件
			List<Map<String,Object>> fileList = (List<Map<String, Object>>) paramMap.get("fileInfo");
			//报告图片
			List<Map<String,Object>> imageList = (List<Map<String, Object>>) paramMap.get("imageInfo");
			//维修SN
			List<Map<String, Object>> feederSnList = (List<Map<String, Object>>) paramMap.get("feederSnList");
	
			if (StrKit.isBlank(errorCode)) {
				resMap.put("msg", "不良代码不能为空");
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				return resMap;
			}
			if (StrKit.isBlank(repairWay)) {
				resMap.put("msg", "维修方法不能为空");
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				return resMap;
			}
			if (StrKit.isBlank(errorResaon)) {
				resMap.put("msg", "故障原因不能为空");
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				return resMap;
			}
			if (feederSnList == null || feederSnList.isEmpty()) {
				resMap.put("msg", "FEEDER信息不能为空");
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				return resMap;
			}
			status = transactionManager.getTransaction();
			//处理附件信息
			String fileInfo = "";
			if (fileList != null && !feederSnList.isEmpty()) {
				fileInfo = IdKit.fastSimpleUUID();
				for (Map<String,Object> fileInfoMap : fileList) {
					McFileUtil.updateFileGroupId(fileInfo, Convert.toStr(fileInfoMap.get("id")));
				}
			}
			String imageInfo = "";
			if (imageList != null && !imageList.isEmpty()) {
				imageInfo = IdKit.fastSimpleUUID();
				for (Map<String,Object> imageInfoMap : imageList) {
					McFileUtil.updateFileGroupId(imageInfo, Convert.toStr(imageInfoMap.get("id")));
				}
			}
			for(Map<String, Object> feederSnMap : feederSnList){
				String repairId = Convert.toStr(feederSnMap.get("REPAIR_ID"));
				String feederSnId = Convert.toStr(feederSnMap.get("ID"));
				String feederSn = Convert.toStr(feederSnMap.get("FEEDER_SN"));
				FeederStockInfo feederStockInfo = feederStockInfoDao.getFeederStockById(feederSnId);
				if (feederStockInfo == null) {
					transactionManager.rollback(status);
					resMap.put("msg", "FEEDER信息不存在");
					resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
					return resMap;
				}
				//修改FEEDER库存信息为报修状态
				feederStockInfo.setStatus("5");
				feederStockInfo.setEditTime(new Date());
				feederStockInfo.setEditUser(userId);
				daoSupport.update(feederStockInfo);
				//新增/修改维修信息
				FeederRepairInfo feederRepairInfo = new FeederRepairInfo();
				feederRepairInfo.setFeederSn(feederSn);
				feederRepairInfo.setErrorResaon(errorResaon);
				feederRepairInfo.setErrorCode(errorCode);
				feederRepairInfo.setImageInfo(imageInfo);
				feederRepairInfo.setFileInfo(fileInfo);
				feederRepairInfo.setRepairWay(repairWay);
				feederRepairInfo.setRepairUser(userId);
				feederRepairInfo.setRepairTime(DateKit.currentTime());
				//这边的不良代码是必填的，所以肯定是修改，不知道是不是有其他入口
				if(StrKit.isBlank(errorCode)){
					ServiceFacade.getAppToolService().addSysDefCol(feederRepairInfo, userPrincipal);
					daoSupport.insert(feederRepairInfo);
				}else{
					feederRepairInfo.setId(repairId);
					feederRepairInfo.setEditTime(new Date());
					feederRepairInfo.setEditUser(userId);
					daoSupport.update(feederRepairInfo, true);
				}
				//添加T_FEEDER_SN_LOG 数据
				String feederSnLogId = IdKit.getSortedID();
				FeederSnLog feederSnLog = new FeederSnLog();   
				feederSnLog.setId(feederSnLogId);
				feederSnLog.setDataAuth(userPrincipal.getDataAuth());
				feederSnLog.setDeptId(userPrincipal.getDeptId());
				feederSnLog.setCreateTime(DateKit.currentTime());
				feederSnLog.setCreateUser(userPrincipal.getUserId());
				feederSnLog.setFeederSn(feederStockInfo.getFeederSn());
				feederSnLog.setFeederSpec(feederStockInfo.getFeederSpec());
				feederSnLog.setFeederType(feederStockInfo.getFeederType());
				feederSnLog.setOperateType("维修");
				feederSnLog.setStatus("5");
				feederSnLog.setEmpName(userPrincipal.getLoginName());
				feederStockInfoDao.addFeederSnLog(feederSnLog);
				
			}
			transactionManager.commit(status);
			resMap.put("msg", "保存维修成功");
			resMap.put("code", ResponseCode.SUCCESS.getCode());
		} catch (Exception e) {
			transactionManager.rollback(status);
			LOGGER.error("保存维修异常：", e);
			resMap.put("msg", "保存维修异常：" + e.getMessage());
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
		}
		return resMap;
	}

	/**
	 * 保存维修确认信息
	 *
	 * @param paramMap
	 * @author mkc
	 * @since 2023年8月16日 下午5:17:19
	 */
	@SuppressWarnings({ "unchecked" })
	@Override
	public Map<String, Object> addRepairSure(Map<String, Object> paramMap) {
		Map<String, Object> resMap = new HashMap<>();
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String userId = userPrincipal.getUserId();
			//确认结果OK  NG
			String sureResult = Convert.toStr(paramMap.get("sureResult"));
			//维修确认
			String repairCheck = Convert.toStr(paramMap.get("repairCheck"));
			//维修SN
			List<Map<String, Object>> feederSnList = (List<Map<String, Object>>) paramMap.get("feederSnList");
			
			if (StrKit.isBlank(sureResult)) {
				resMap.put("msg", "确认结果不能为空");
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				return resMap;
			}
			if (StrKit.isBlank(repairCheck)) {
				resMap.put("msg", "维修确认不能为空");
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				return resMap;
			}
			if (feederSnList == null || feederSnList.isEmpty()) {
				resMap.put("msg", "FEEDER信息不能为空");
				resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
				return resMap;
			}
			status = transactionManager.getTransaction();
			for(Map<String, Object> feederSnMap : feederSnList){
				String repairId = Convert.toStr(feederSnMap.get("REPAIR_ID"));
				String feederSnId = Convert.toStr(feederSnMap.get("ID"));
				
				//修改维修信息
				FeederRepairInfo feederRepairInfo = new FeederRepairInfo();
				feederRepairInfo.setId(repairId);
				feederRepairInfo.setRepairCheck(repairCheck);
				feederRepairInfo.setRepairUser(userId);
				feederRepairInfo.setRepairTime(new Date());
				feederRepairInfo.setEditTime(new Date());
				feederRepairInfo.setEditUser(userId);
				daoSupport.update(feederRepairInfo, true);
				
				FeederStockInfo feederStockInfo = feederStockInfoDao.getFeederStockById(feederSnId);
				if (feederStockInfo == null) {
					transactionManager.rollback(status);
					resMap.put("msg", "FEEDER信息不存在");
					resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
					return resMap;
				}
				feederStockInfo.setEditTime(new Date());
				feederStockInfo.setEditUser(userId);
				String repairStatus="";
				if("OK".equals(sureResult)){
					//修改状态为正常
					repairStatus="1";
					feederStockInfo.setStatus(repairStatus);
				}else{
					//修改状态为故障，可继续对其维修
					repairStatus="4";
					feederStockInfo.setStatus(repairStatus);
				}
				daoSupport.update(feederStockInfo);
				//添加T_FEEDER_SN_LOG 数据
				String feederSnLogId = IdKit.getSortedID();
				FeederSnLog feederSnLog = new FeederSnLog();   
				feederSnLog.setId(feederSnLogId);
				feederSnLog.setDataAuth(userPrincipal.getDataAuth());
				feederSnLog.setDeptId(userPrincipal.getDeptId());
				feederSnLog.setCreateTime(DateKit.currentTime());
				feederSnLog.setCreateUser(userPrincipal.getUserId());
				feederSnLog.setFeederSn(feederStockInfo.getFeederSn());
				feederSnLog.setFeederSpec(feederStockInfo.getFeederSpec());
				feederSnLog.setFeederType(feederStockInfo.getFeederType());
				feederSnLog.setOperateType("维修确认");
				feederSnLog.setStatus(repairStatus);
				feederSnLog.setEmpName(userPrincipal.getLoginName());
				feederStockInfoDao.addFeederSnLog(feederSnLog);
			}
			transactionManager.commit(status);
			resMap.put("msg", "维修确认成功");
			resMap.put("code", ResponseCode.SUCCESS.getCode());
		} catch (Exception e) {
			transactionManager.rollback(status);
			LOGGER.error("维修确认异常：", e);
			resMap.put("msg", "维修确认异常：" + e.getMessage());
			resMap.put("code", ResponseCode.SERVER_ERROR.getCode());
		}
		return resMap;
	}

	@Override
	public Response addOrUpdateMaintainItemDetail(Map<String, Object> paramMap) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		try {
			status = transactionManager.getTransaction();
			String json = JsonKit.toJson(paramMap.get("data"));
			if (StrKit.isNotBlank(json)) {
				List<FeederMaintainItem> feederMaintainItems2 = daoSupport.findAll(FeederMaintainItem.class);
				if (feederMaintainItems2.size()>0) {
					daoSupport.deleteBatch(feederMaintainItems2);
				}
				List<FeederMaintainItem> feederMaintainItems = JsonKit.parseJson(json, FeederMaintainItem.class);
				for (FeederMaintainItem feederMaintainItem : feederMaintainItems) {
					String id = feederMaintainItem.getId();
					if (StrKit.isBlank(id)) {
						feederMaintainItem.setId(IdKit.getSortedID());
						feederMaintainItem.setDataAuth(userPrincipal.getDataAuth());
						feederMaintainItem.setDeptId(userPrincipal.getDeptId());
						feederMaintainItem.setCreateTime(DateKit.currentTime());
						feederMaintainItem.setCreateUser(userPrincipal.getUserId());
					}
				}
				daoSupport.insertBatch(feederMaintainItems);
			}
			transactionManager.commit(status);
		} catch (Throwable e) {
			transactionManager.rollback(status);
			// TODO: handle exception
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),MultilingualUtil.handleLanguage("保存失败"));
		}
		return Result.success(MultilingualUtil.handleLanguage("保存成功"));
	}


}
