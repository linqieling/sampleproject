package moredev.productionctrl.packmanage.packtacticsset.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.productionctrl.packmanage.packoperation.model.entity.PackContainerInfo;
import moredev.productionctrl.packmanage.packtacticsset.model.entity.PackTacticsConnectInfo;
import moredev.productionctrl.packmanage.packtacticsset.model.entity.PackTacticsDetail;
import moredev.productionctrl.packmanage.packtacticsset.model.entity.PackTacticsInfo;
import moredev.productionctrl.packmanage.packtacticsset.model.vo.PackTacticsConnectInfoVo;
import moredev.productionctrl.packmanage.packtacticsset.model.vo.PacktacticsInfoVo;

/**
 * 
 * @ClassName: PackTacticsDao
 * @Description: 包装策略持久层
 * @author wangxiang
 * @date 2023-02-17 17:17:24
 */
public class PackTacticsDao {

	/**
	 * 
	 * @MethodName: TacticsCodeIsExist
	 * @Description: 包装策略设置是否存在
	 * @author wangxiang
	 * @param tacticsCode
	 * @param dataAuth
	 * @return boolean 存在返回true,否则 false
	 * @date 2023-02-17 17:22:06
	 */
	public static boolean TacticsCodeIsExist(String tacticsCode, String dataAuth) {
		
		String sql = "SELECT * FROM T_PACK_TACTICS_INFO WHERE TACTICS_CODE = ?  AND DATA_AUTH = ?";
		
		List<PackTacticsInfo>  list = ServiceFacade.getDaoSupport().queryForBeanList(sql,new Object[] {tacticsCode,dataAuth},PackTacticsInfo.class);
		
		if(list.size() > 0) {
			return true;
		}else {
			return false;
		}
	}
	
	/**
	 * 
	 * @MethodName: TacticsCodeIsExist
	 * @Description: 包装策略设置是否存在
	 * @author wangxiang
	 * @param tacticsCode
	 * @param dataAuth
	 * @param id
	 * @return boolean	存在返回true,否则 false
	 * @date 2023-02-17 17:26:39
	 */
	public static boolean TacticsCodeIsExist(String tacticsCode, String dataAuth,String id) {
		
		String sql = "SELECT * FROM T_PACK_TACTICS_INFO WHERE TACTICS_CODE = ?  AND DATA_AUTH = ? AND ID != ? ";
		
		List<PackTacticsInfo>  list = ServiceFacade.getDaoSupport().queryForBeanList(sql,new Object[] {tacticsCode,dataAuth,id},PackTacticsInfo.class);
		
		if(list.size() > 0) {
			return true;
		}else {
			return false;
		}
	}

	/**
	 * 
	 * @MethodName: queryPacktacticssetById
	 * @Description: 获取包装策略设置明细(含明细与指定类型关联关系)
	 * @author wangxiang
	 * @param id
	 * @param type
	 * @return PacktacticsInfoVo
	 * @date 2023-02-20 11:50:58
	 */
	public static PacktacticsInfoVo queryPacktacticssetById(String id,String type) {
		
		PacktacticsInfoVo info = ServiceFacade.getDaoSupport().queryForBean(" SELECT * FROM T_PACK_TACTICS_INFO WHERE ID = ? ",new Object[] { id }, PacktacticsInfoVo.class);
		
		List<PackTacticsDetail> detailList = ServiceFacade.getDaoSupport().queryForBeanList(" SELECT * FROM T_PACK_TACTICS_DETAIL WHERE TACTICS_ID = ?  ",new Object[] { id }, PackTacticsDetail.class);
		List<PackTacticsConnectInfoVo> connectInfoList  = null;
		StringBuffer connecSql  = new StringBuffer(" SELECT T.*,T1.TACTICS_CODE,T1.TACTICS_NAME," );
		//客户
		if("1".equals(type)) {
			 connecSql.append(" T2.CUST_CODE,T2.CUSTOMER AS CUST_NAME ,T2.CUST_ABBREVIATION ");
			 connecSql.append(" FROM T_PACK_TACTICS_CONNECT_INFO  T ");
			 connecSql.append(" LEFT JOIN T_CO_CUSTOMER T2 ON T.CUST_ID = T2.ID ");
		//产品
		}else if ("2".equals(type)) {
			connecSql.append(" T3.ITEM_CODE,T3.ITEM_NAME,T3.ITEM_SPEC   ");
			connecSql.append(" FROM T_PACK_TACTICS_CONNECT_INFO  T ");
			connecSql.append(" LEFT JOIN T_CO_BOM T2  ON T.MODEL_CODE_ID = T2.ID ");
			connecSql.append(" LEFT JOIN T_CO_ITEM T3 ON  T2.ITEM_CODE_ID = T3.ID ");
		}else if ("3".equals(type)){
			connecSql.append(" T2.PROJECT_NO,T3.MODEL_VER,T4.ITEM_CODE,T4.ITEM_NAME,T4.ITEM_SPEC ");
			connecSql.append(" FROM T_PACK_TACTICS_CONNECT_INFO  T ");
			connecSql.append(" LEFT JOIN T_PM_PROJECT_BASE T2 ON T.PROJECT_ID = T2.ID  ");
			connecSql.append(" LEFT JOIN T_CO_BOM T3 ON T2.MODEL_CODE_ID = T3.ID");
			connecSql.append(" LEFT JOIN T_CO_ITEM T4 ON T3.ITEM_CODE_ID = T4.ID ");
			
		}else if ("4".equals(type)){
			connecSql.append(" T2.CUST_CODE,T2.CUSTOMER AS CUST_NAME ,T2.CUST_ABBREVIATION,T3.MODEL_VER,T4.ITEM_CODE,T4.ITEM_NAME,T4.ITEM_SPEC ");
			connecSql.append(" FROM T_PACK_TACTICS_CONNECT_INFO  T ");
			connecSql.append(" LEFT JOIN T_CO_CUSTOMER T2 ON T.CUST_ID = T2.ID  ");
			connecSql.append(" LEFT JOIN T_CO_BOM T3 ON T.MODEL_CODE_ID = T3.ID");
			connecSql.append(" LEFT JOIN T_CO_ITEM T4 ON T3.ITEM_CODE_ID = T4.ID ");
			
		}else {
			 connecSql.append(" T1.ID FROM T_PACK_TACTICS_CONNECT_INFO  T ");
		}
		
//		connecSql.append(" T2.CUST_CODE,T2.CUSTOMER AS CUST_NAME ,T2.CUST_ABBREVIATION,   ");
//		connecSql.append(" T4.ITEM_CODE,T4.ITEM_NAME,T4.ITEM_SPEC   ");
//		connecSql.append(" FROM T_PACK_TACTICS_CONNECT_INFO  T ");
//		connecSql.append(" LEFT JOIN  T_PACK_TACTICS_INFO T1 ON T.TACTICS_ID = T1.ID  ");
//		connecSql.append(" LEFT JOIN T_CO_CUSTOMER T2 ON T.CUST_ID = T2.ID ");
//		connecSql.append(" LEFT JOIN T_CO_BOM T3  ON T.MODEL_CODE_ID = T3.ID ");
//		connecSql.append(" LEFT JOIN T_CO_ITEM T4 ON  T3.ITEM_CODE_ID = T4.ID ");
		connecSql.append(" LEFT JOIN  T_PACK_TACTICS_INFO T1 ON T.TACTICS_ID = T1.ID  ");
		connecSql.append(" WHERE T.TACTICS_ID = ? AND T.SETTING_TYPE=? " );
		
		connectInfoList =  ServiceFacade.getDaoSupport().queryForBeanList(connecSql.toString(),new Object[] { id ,type},PackTacticsConnectInfoVo.class);
		
		info.setDetailList(detailList);
		info.setConnectInfoList(connectInfoList);
		return info;
	}

	/**
	 * 
	 * @MethodName: queryConnectByCusIdOutWithTacticsId
	 * @Description: 获取客户与其他策略的关联关系
	 * @author wangxiang
	 * @param custId
	 * @param tacticsId
	 * @return PackTacticsConnectInfo
	 * @date 2023-02-20 17:14:31
	 */
	public static PackTacticsConnectInfoVo queryConnectByCustIdOutWithTacticsId(String custId, String tacticsId) {
		
		StringBuffer sql =  new StringBuffer(" SELECT T.CUST_ID,T2.CUST_CODE,T2.CUSTOMER AS CUST_NAME,T.TACTICS_ID,T1.TACTICS_CODE,T1.TACTICS_NAME ");
		sql.append(" FROM  T_PACK_TACTICS_CONNECT_INFO T "); 
		sql.append(" LEFT JOIN T_PACK_TACTICS_INFO T1 ON T.TACTICS_ID = T1.ID  " );
		sql.append(" LEFT JOIN T_CO_CUSTOMER T2 ON T.CUST_ID = T2.ID  ");
		sql.append(" WHERE T.CUST_ID = ? AND SETTING_TYPE ='1' AND T.TACTICS_ID != ? ");
		
		return ServiceFacade.getDaoSupport().queryForBean(sql.toString(),new Object[] {custId,tacticsId},PackTacticsConnectInfoVo.class);
	}

	
	/**
	 * 
	 * @MethodName: queryConnectByModelCodeId
	 * @Description: 获取产品与其他策略的关联关系
	 * @author wangxiang
	 * @param modelCodeId
	 * @param tacticsId
	 * @return PackTacticsConnectInfoVo
	 * @date 2023-02-21 11:08:20
	 */
	public static PackTacticsConnectInfoVo queryConnectByModelCodeId(String modelCodeId,String dataAuth) {
		StringBuffer sql =  new StringBuffer(" SELECT T.MODEL_CODE_ID,T3.ITEM_CODE,T3.ITEM_NAME,T3.ITEM_SPEC,T.TACTICS_ID,T1.TACTICS_CODE,T1.TACTICS_NAME ");
		sql.append(" FROM  T_PACK_TACTICS_CONNECT_INFO T "); 
		sql.append(" LEFT JOIN T_PACK_TACTICS_INFO T1 ON T.TACTICS_ID = T1.ID  " );
		sql.append(" LEFT JOIN T_CO_BOM T2  ON T.MODEL_CODE_ID = T2.ID ");
		sql.append(" LEFT JOIN T_CO_ITEM T3 ON  T2.ITEM_CODE_ID = T3.ID ");
		sql.append(" WHERE T.MODEL_CODE_ID = ? AND SETTING_TYPE ='2' AND T.DATA_AUTH = ?  ");
		return ServiceFacade.getDaoSupport().queryForBean(sql.toString(),new Object[] {modelCodeId,dataAuth},PackTacticsConnectInfoVo.class);
	}

	/**
	 * 
	 * @MethodName: queryConnectByModelCodeIdOutWithTacticsId
	 * @Description: 获取产品与其他策略的关联关系
	 * @author wangxiang
	 * @param modelCodeId
	 * @param tacticsId
	 * @return PackTacticsConnectInfoVo
	 * @date 2023-02-21 11:08:20
	 */
	public static PackTacticsConnectInfoVo queryConnectByModelCodeIdOutWithTacticsId(String modelCodeId, String tacticsId,String dataAuth) {
		
		StringBuffer sql =  new StringBuffer(" SELECT T.MODEL_CODE_ID,T3.ITEM_CODE,T3.ITEM_NAME,T3.ITEM_SPEC,T.TACTICS_ID,T1.TACTICS_CODE,T1.TACTICS_NAME ");
		sql.append(" FROM  T_PACK_TACTICS_CONNECT_INFO T "); 
		sql.append(" LEFT JOIN T_PACK_TACTICS_INFO T1 ON T.TACTICS_ID = T1.ID  " );
		sql.append(" LEFT JOIN T_CO_BOM T2  ON T.MODEL_CODE_ID = T2.ID ");
		sql.append(" LEFT JOIN T_CO_ITEM T3 ON  T2.ITEM_CODE_ID = T3.ID ");
		sql.append(" WHERE T.MODEL_CODE_ID = ? AND SETTING_TYPE ='2'  AND T.DATA_AUTH = ?  AND T.TACTICS_ID != ? ");
		return ServiceFacade.getDaoSupport().queryForBean(sql.toString(),new Object[] {modelCodeId,dataAuth,tacticsId},PackTacticsConnectInfoVo.class);
	}
	
	
	/**
	 * 
	 * @MethodName: queryConnectByProjectOutWithTacticsId
	 * @Description: 获取工单与其他策略的关联关系
	 * @author wangxiang
	 * @param projectId
	 * @param tacticsId
	 * @return PackTacticsConnectInfoVo
	 * @date 2023-02-21 14:35:28
	 */
	public static PackTacticsConnectInfoVo queryConnectByProjectOutWithTacticsId(String projectId, String tacticsId) {
		
		StringBuffer sql =  new StringBuffer(" SELECT T.PROJECT_ID,T2.PROJECT_NO,T.TACTICS_ID,T1.TACTICS_CODE,T1.TACTICS_NAME ");
		sql.append(" FROM  T_PACK_TACTICS_CONNECT_INFO T "); 
		sql.append(" LEFT JOIN T_PACK_TACTICS_INFO T1 ON T.TACTICS_ID = T1.ID  " );
		sql.append(" LEFT JOIN T_PM_PROJECT_BASE T2 ON T.PROJECT_ID = T2.ID  ");
		sql.append(" WHERE T.PROJECT_ID = ? AND SETTING_TYPE ='3' AND T.TACTICS_ID != ? ");
		return ServiceFacade.getDaoSupport().queryForBean(sql.toString(),new Object[] {projectId,tacticsId},PackTacticsConnectInfoVo.class);
	}

	/**
	 * 
	 * @MethodName: queryConnectByCustIdAndModelCodeIdOutWithTacticsId
	 * @Description: 获取客户、产品与其他策略的关联关系
	 * @author wangxiang
	 * @param custId
	 * @param modelCodeId
	 * @param tacticsId
	 * @return PackTacticsConnectInfoVo
	 * @date 2023-02-21 16:27:57
	 */
	public static PackTacticsConnectInfoVo queryConnectByCustIdAndModelCodeIdOutWithTacticsId(String custId, String modelCodeId, String tacticsId) {
		StringBuffer sql =  new StringBuffer(" SELECT T.CUST_ID,T2.CUST_CODE,T2.CUSTOMER AS CUST_NAME,T.MODEL_CODE_ID,T4.ITEM_CODE,t4.ITEM_NAME,T.TACTICS_ID,T1.TACTICS_CODE,T1.TACTICS_NAME ");
		sql.append(" FROM  T_PACK_TACTICS_CONNECT_INFO T "); 
		sql.append(" LEFT JOIN T_PACK_TACTICS_INFO T1 ON T.TACTICS_ID = T1.ID  " );
		sql.append(" LEFT JOIN T_CO_CUSTOMER T2 ON T.CUST_ID = T2.ID  ");
		
		sql.append(" LEFT JOIN T_CO_BOM T3 ON T.MODEL_CODE_ID = T3.ID  ");
		sql.append(" LEFT JOIN T_CO_ITEM T4 ON T3.ITEM_CODE_ID = T4.ID  ");
		
		sql.append(" WHERE T.CUST_ID = ?  AND T.MODEL_CODE_ID =? AND SETTING_TYPE ='4' AND T.TACTICS_ID != ? ");
		
		return ServiceFacade.getDaoSupport().queryForBean(sql.toString(),new Object[] {custId,modelCodeId,tacticsId},PackTacticsConnectInfoVo.class);
	}

	
	/**
	 * 
	 * @MethodName: queryConnectByItemModelOutWithTacticsId
	 * @Description: 
	 * @author wangxiang
	 * @param itemModel
	 * @param dataAuth
	 * @param tacticsId
	 * @return PackTacticsConnectInfoVo
	 * @date 2023-02-21 17:55:31
	 */
	public static PackTacticsConnectInfoVo queryConnectByItemModelOutWithTacticsId(String itemModel, String dataAuth, String tacticsId) {
		
		String sql =" SELECT T.*,T1.TACTICS_CODE,T1.TACTICS_NAME FROM T_PACK_TACTICS_CONNECT_INFO T 	"
				+ "LEFT JOIN T_PACK_TACTICS_INFO T1 ON T.TACTICS_ID = T1.ID  "  + 
				" WHERE T.ITEM_MODEL = ? AND T.SETTING_TYPE ='5' AND T.DATA_AUTH = ?  AND T.TACTICS_ID != ?   ";
		
		return ServiceFacade.getDaoSupport().queryForBean(sql.toString(),new Object[] {itemModel,dataAuth,tacticsId},PackTacticsConnectInfoVo.class);

	}
	
	/**
	 * 
	 * @MethodName: delConnectInfoByIdAndType
	 * @Description: 根据类型,Id 删除关联关系
	 * @author wangxiang
	 * @param tacticsId
	 * @param type void
	 * @date 2023-02-20 19:12:47
	 */
	public static void delConnectInfoByIdAndType(String tacticsId, String type) {
		
		String delSql = " DELETE FROM T_PACK_TACTICS_CONNECT_INFO  WHERE TACTICS_ID = ? AND SETTING_TYPE = ?  ";
		
		ServiceFacade.getDaoSupport().executeSQL(delSql, new Object[] {tacticsId,type});
		
	}

	/**
	 * 
	 * @MethodName: saveConnectInfo
	 * @Description: 保存关联关系
	 * @author wangxiang
	 * @param dataList void
	 * @date 2023-02-20 19:27:07
	 */
	public static void saveConnectInfo(List<PackTacticsConnectInfo> dataList) {
		ServiceFacade.getDaoSupport().insert(dataList.toArray());
	}

	/**
	 * 
	 * @MethodName: delConnectInfoByCustId
	 * @Description: 解除客户与其他策略的关联关系
	 * @author wangxiang
	 * @param string void
	 * @date 2023-02-20 20:13:45
	 */
	public static void delConnectInfoByCustId(String custId) {
		
		String delSql = " DELETE FROM T_PACK_TACTICS_CONNECT_INFO  WHERE CUST_ID = ? AND SETTING_TYPE ='1'  ";
		
		ServiceFacade.getDaoSupport().executeSQL(delSql, new Object[] {custId});
	}

	/**
	 * 
	 * @MethodName: delConnectInfoByModelCodeId
	 * @Description: 解除产品与其他策略的关联关系
	 * @author wangxiang
	 * @param modelCodeId void
	 * @date 2023-02-21 11:32:24
	 */
	public static void delConnectInfoByModelCodeId(String modelCodeId) {
		
		String delSql = " DELETE FROM T_PACK_TACTICS_CONNECT_INFO  WHERE MODEL_CODE_ID = ? AND SETTING_TYPE ='2'  ";
		
		ServiceFacade.getDaoSupport().executeSQL(delSql, new Object[] {modelCodeId});
	}

	/**
	 * 
	 * @MethodName: delConnectInfoByModelProjectId
	 * @Description: 解除工单与其他策略的关联关系
	 * @author wangxiang
	 * @param projectId void
	 * @date 2023-02-21 14:51:53
	 */
	public static void delConnectInfoByProjectId(String projectId) {
		
		String delSql = " DELETE FROM T_PACK_TACTICS_CONNECT_INFO  WHERE PROJECT_ID = ? AND SETTING_TYPE ='3'  ";
		
		ServiceFacade.getDaoSupport().executeSQL(delSql, new Object[] {projectId});
	}

	/**
	 * 
	 * @MethodName: delConnectInfoByCustIdAndModelCodeId
	 * @Description: 解除客户/产品 与其他策略的关联关系
	 * @author wangxiang
	 * @param custId
	 * @param modelCodeId void
	 * @date 2023-02-21 16:24:48
	 */
	public static void delConnectInfoByCustIdAndModelCodeId(String custId, String modelCodeId) {
		
		String delSql = " DELETE FROM T_PACK_TACTICS_CONNECT_INFO  WHERE CUST_ID =?  AND MODEL_CODE_ID = ? AND SETTING_TYPE ='4'  ";
		
		ServiceFacade.getDaoSupport().executeSQL(delSql, new Object[] {custId,modelCodeId});
	}

	/**
	 * 
	 * @MethodName: delConnectInfoByItemModel
	 * @Description: 解除机型与其他策略的关联关系
	 * @author wangxiang
	 * @param itemModel
	 * @param dataAuth void
	 * @date 2023-02-21 17:45:49
	 */
	public static void delConnectInfoByItemModel(String itemModel, String dataAuth) {
		

		String delSql = " DELETE FROM T_PACK_TACTICS_CONNECT_INFO  WHERE ITEM_MODEL =?  AND DATA_AUTH = ? AND SETTING_TYPE ='5'  ";
		
		ServiceFacade.getDaoSupport().executeSQL(delSql, new Object[] {itemModel,dataAuth});
		
	}

	/**
	 * 
	 * @MethodName: updateStatus
	 * @Description: 策略状态修改
	 * @author wangxiang
	 * @param id
	 * @param status void
	 * @date 2023-02-22 15:10:28
	 */
	public static void updateStatus(String id, String status) {
		
		String sql = " UPDATE  T_PACK_TACTICS_INFO SET STATUS = ? WHERE ID = ? ";
		
		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {status,id});

	}


	/**
	 * @Description 根据产品料号和包装层级获取策略信息
	 * @param modelCodeId 产品Bom ID
	 * @param packLevel 包装层级
	 * @param dataAuth 组织机构
	 * @return
	 */
	public static List<PackTacticsDetail> getPackTacticsDetailList(List<String> modelCodeId,String packLevel, String dataAuth){
		String sql = "SELECT T.LABEL_ID FROM T_PACK_TACTICS_DETAIL T LEFT JOIN T_PACK_TACTICS_CONNECT_INFO T1 ON "
				+ " T.TACTICS_ID = T1.TACTICS_ID WHERE T1.MODEL_CODE_ID in (:modelCodeId) and t.PACK_LEVEL = :packLevel AND"
				+ " T.DATA_AUTH = :dataAuth GROUP BY T.LABEL_ID";
		Map<String, Object> paramMap = new HashMap<String, Object>();
		paramMap.put("modelCodeId", modelCodeId);
		paramMap.put("packLevel", packLevel);
		paramMap.put("dataAuth", dataAuth);
		return ServiceFacade.getDaoSupport().queryForBeanList(sql, paramMap, PackTacticsDetail.class);
	}
	
	
	/**
	 * 
	 * @MethodName: getTacticsInfoById
	 * @Description: 
	 * @author wangxiang
	 * @param tacticsId
	 * @return PackTacticsInfo
	 * @date 2023-03-01 15:04:52
	 */
	public  static PackTacticsInfo getTacticsInfoById( String tacticsId) {
		return ServiceFacade.getDaoSupport().find(tacticsId, PackTacticsInfo.class);
	}

	public  static List<PackContainerInfo> getPackContainerInfoByWorkStationsnAndModelCodeId( String workStationsn,String modelCodeId,String dataAuth) {
		IWrapper<PackContainerInfo> create = WrapperBuilder.create(PackContainerInfo.class);
		create.eq(PackContainerInfo::getModelCodeId, modelCodeId)
		.eq(PackContainerInfo::getDataAuth, dataAuth)
		//.eq(PackContainerInfo::getWorkStationsn, workStationsn)
		;
		List<PackContainerInfo> queryForBeanList = ServiceFacade.getDaoSupport().queryForBeanList(create);
		return queryForBeanList;
	}
	
	public  static PackContainerInfo getChildPackContainerInfoByWorkStationsnAndModelCodeId( String workStationsn,String modelCodeId,String dataAuth,String containerSn) {
		IWrapper<PackContainerInfo> create = WrapperBuilder.create(PackContainerInfo.class);
		create.eq(PackContainerInfo::getModelCodeId, modelCodeId)
		.eq(PackContainerInfo::getDataAuth, dataAuth)
		.eq(PackContainerInfo::getContainerSn,containerSn);
		//.eq(PackContainerInfo::getWorkStationsn, workStationsn)
		PackContainerInfo queryForBeanList = ServiceFacade.getDaoSupport().queryForBean(create);
		return queryForBeanList;
	}
	
	
	public  static List<Map<String, Object>> getPackTacticsListByPackLevel(String modelCodeId,String dataAuth,String packLevel) {
		String  sql ="SELECT T.LABEL_ID,T.PRINT_LABEL\r\n" + 
				"  FROM T_PACK_TACTICS_DETAIL T\r\n" + 
				"  LEFT JOIN T_CO_LABEL_TEMPLATE T1\r\n" + 
				"    ON T.LABEL_ID = T1.ID\r\n" + 
				"  LEFT JOIN T_CO_BARCODE_RULE T2\r\n" + 
				"    ON T.SN_CHECK_RULE = T2.ID\r\n" + 
				"  LEFT JOIN T_CO_SN_CONFIGURE T3\r\n" + 
				"    ON T.SN_GEN_RULE = T3.ID\r\n" + 
				" WHERE EXISTS  (SELECT 1\r\n" + 
				"          FROM T_PACK_TACTICS_CONNECT_INFO T4\r\n" + 
				"         WHERE T.TACTICS_ID = T4.TACTICS_ID\r\n" + 
				"           AND T4.SETTING_TYPE = '2'\r\n" + 
				"           AND T4.MODEL_CODE_ID = ?\r\n" + 
				"           AND T4.DATA_AUTH = ?  )\r\n" + 
				" AND T.PACK_LEVEL=?";
		List<Map<String, Object>> list =ServiceFacade.getDaoSupport().queryForMapList(sql,modelCodeId,dataAuth,packLevel);
		return list;
	}

	
	

}
