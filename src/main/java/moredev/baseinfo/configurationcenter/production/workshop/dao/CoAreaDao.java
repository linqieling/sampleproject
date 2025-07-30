package moredev.baseinfo.configurationcenter.production.workshop.dao;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.baseinfo.configurationcenter.production.workshop.model.vo.CoAreaChargeVo;
import moredev.baseinfo.configurationcenter.production.workshop.model.vo.CoAreaDeviceVo;
import moredev.baseinfo.configurationcenter.production.workshop.model.vo.CoAreaVo;
import moredev.baseinfo.configurationcenter.production.workshop.model.vo.WorkUserInfoVo;
import moredev.common.cls.commonmode.CommonDao;

/**
 * @Description:车间建模相关数据库操作类
 * @version 1.0
 * @author hqj
 * @date 2022年10月21日 上午11:20:00
 */
@Component
public class CoAreaDao extends CommonDao {

	private static final Logger LOGGER = LoggerFactory.getLogger(CoAreaDao.class);

	public void isExist(String areaSn, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT COUNT(0)  FROM T_CO_AREA WHERE AREA_SN = ?  AND DATA_AUTH = ?";
		int count = daoSupport.queryForInt(selectSql, areaSn, dataAuth);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("编码已存在:", "default_module") + areaSn);
		}
	}

	public String getUserCompetence(String userId, String permissionType, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String result = "";
		String selectSql = "SELECT ID FROM T_CO_USER_COMPETENCE WHERE USER_ID = ? AND PERMISSION_TYPE = ? AND DATA_AUTH = ?";
		List<Map<String, Object>> resultMap = daoSupport.queryForMapList(selectSql, userId, permissionType, dataAuth);
		if (resultMap != null && resultMap.size() > 0) {
			result = resultMap.get(0).getOrDefault("ID", "").toString();
		}
		return result;
	}

	public List<CoAreaDeviceVo> getCoAreaDeviceList(String id, UserPrincipal userPrincipal) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT T.ID AS ID ," + "T.DEVICE_ID AS DEVICE_ID , " + "T2.DEVICE_SN AS DEVICE_SN,"
				+ "T2.DEVICE_NAME AS DEVICE_NAME," + " T2.DEVICE_TYPE AS DEVICE_TYPE," + "T.AREA_ID AS AREA_ID,"
				+ "T.DEVICE_SEQ AS DEVICE_SEQ" + " FROM T_CO_AREA_DEVICE T " + "LEFT JOIN T_CO_DEVICE T2 "
				+ "ON T.DEVICE_ID = T2.ID " + "WHERE T.AREA_ID = ?";
		List<CoAreaDeviceVo> CoAreaDeviceVoList = daoSupport.queryForBeanList(selectSql, new Object[] { id },
				CoAreaDeviceVo.class);
		return CoAreaDeviceVoList;
	}

	public List<CoAreaChargeVo> getCoAreaChargeList(String id, UserPrincipal userPrincipal) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT * FROM T_CO_AREA_CHARGE WHERE AREA_ID = ?";
		List<CoAreaChargeVo> CoAreaChargeVoList = daoSupport.queryForBeanList(selectSql, new Object[] { id },
				CoAreaChargeVo.class);
		return CoAreaChargeVoList;
	}

	public List<WorkUserInfoVo> getWorkUserInfoVoList(String areaSn, UserPrincipal userPrincipal) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT T1.USER_ID AS ID,T2.LOGIN_NAME AS LOGIN_NAME,"
				+ "T2.NAME AS USER_NAME,T2.DEPT_ID AS DEPT_ID,T3.NAME AS DEPT_NAME FROM T_CO_USER_WORK T "
				+ "LEFT JOIN T_CO_USER_COMPETENCE T1 ON T.COMPETENCE_ID = T1.ID "
				+ "LEFT JOIN SY_USER T2 ON T1.USER_ID = T2.ID" + " LEFT JOIN SY_DEPT T3 ON T2.DEPT_ID = T3.ID"
				+ " WHERE T.WORK_CODE = ? AND T.DATA_AUTH = ?";
		List<WorkUserInfoVo> WorkUserInfoVoList = daoSupport.queryForBeanList(selectSql,
				new Object[] { areaSn, userPrincipal.getDataAuth() }, WorkUserInfoVo.class);

		return WorkUserInfoVoList;
	}

	public Object[] getCommandInfo(String areaSn, UserPrincipal userPrincipal) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT TCS_CODE FROM T_WORKSTATION_CMD WHERE TW_STATIONSN = ? AND DATA_AUTH = ?";
		List<Map<String, Object>> mapList = daoSupport.queryForMapList(selectSql, areaSn, userPrincipal.getDataAuth());
		List<String> resultList = new ArrayList<String>();
		for (Map<String, Object> map : mapList) {
			resultList.add(map.get("TCS_CODE").toString());
		}
		return resultList.toArray();
	}

	public void deleteAreaChargeByAreaId(String areaId) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String deleteSql = "DELETE FROM T_CO_AREA_CHARGE WHERE AREA_ID = ?";
		daoSupport.executeSQL(deleteSql, areaId);
	}

	public void deleteAreaDeviceByAreaId(String areaId) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String deleteSql = "DELETE FROM T_CO_AREA_DEVICE WHERE AREA_ID = ?";
		daoSupport.executeSQL(deleteSql, areaId);
	}

	public void deleteCommandSetByAreaSn(String areaSn, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String deleteSql = "DELETE FROM T_WORKSTATION_CMD WHERE TW_STATIONSN = ? AND DATA_AUTH = ?";
		daoSupport.executeSQL(deleteSql, areaSn, dataAuth);
	}

	public void deleteCommandUserInfoByAreaSn(String areaSn, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String deleteSql = "DELETE FROM T_CO_USER_WORK WHERE WORK_CODE = ? AND DATA_AUTH = ?";
		daoSupport.executeSQL(deleteSql, areaSn, dataAuth);
	}

	public void deleteWorkStationByAreaSn(String areaSn, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String deleteSql = "DELETE FROM T_WORKSTATION WHERE TW_STATIONSN = ? AND DATA_AUTH = ?";
		daoSupport.executeSQL(deleteSql, areaSn, dataAuth);
	}

	public void updateCoArea(CoArea coArea) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		daoSupport.update(coArea);
	}

	public void deleteCoAreaByParentSn(String areaSn, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT ID,AREA_SN FROM T_CO_AREA WHERE PARENT_SN = ? AND DATA_AUTH = ?";
		List<Map<String, Object>> childMaps = daoSupport.queryForMapList(selectSql, areaSn, dataAuth);
		for (int i = 0; i < childMaps.size(); i++) {
			Map<String, Object> map = childMaps.get(i);
			deleteCoAreaByParentSn(map.get("AREA_SN").toString(), dataAuth);
			daoSupport.delete(map.get("ID").toString(), CoArea.class);
		}
	}

	public CoAreaVo get(String id) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		return daoSupport.find(id, CoAreaVo.class);
	}

	public CoArea findCoAreaById(String id) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		return daoSupport.find(id, CoArea.class);
	}

	public Boolean checkExitPmMoBase(String id) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String selectSql = "SELECT\r\n" + "	count(1) \r\n" + "FROM\r\n" + "	T_PM_MO_ONLINE T \r\n" + "WHERE\r\n"
				+ "	AREA_ID IN (\r\n" + "	SELECT\r\n" + "		T1.ID \r\n" + "	FROM\r\n" + "		T_CO_AREA T1 \r\n"
				+ "	WHERE\r\n" + "		T1.ID = ? \r\n" + "		OR T1.PARENT_ID = ? \r\n"
				+ "	OR T1.ID = ( SELECT T2.PARENT_ID FROM T_CO_AREA T2 WHERE T2.ID = ? ) \r\n" + "	)";
		int count = daoSupport.queryForInt(selectSql, id, id, id);
		if (count > 0) {
			return false;
		} else {
			return true;
		}
	}

	public int countByGroupCode(String groupCode, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String sql = " SELECT  1 FROM  T_CO_AREA T WHERE " + " EXISTS ( " + " SELECT 1 " + " FROM T_CO_GROUP T1 "
				+ " WHERE T1.DATA_AUTH = ? " + " AND T1.ID = ? " + " AND T1.GROUP_CODE = T.GROUP_CODE "
				+ " AND T.DATA_AUTH = T1.DATA_AUTH ) " + " AND DATA_AUTH = ? ";
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql, dataAuth, groupCode, dataAuth);
		int count = StrKit.toInt(StrKit.toString(list.size()), 0);
		return count;
	}

	public List<CoArea> findWorkShopByDataAuth(String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		return daoSupport.findAll(
				WrapperBuilder.create(CoArea.class).eq(CoArea::getAreaType, "0"));
	}
}
