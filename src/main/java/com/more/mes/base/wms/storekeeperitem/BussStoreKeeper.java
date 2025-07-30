package com.more.mes.base.wms.storekeeperitem;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.buss.db.wms.storekeeperitem.ItemControl;
import com.more.buss.db.wms.storekeeperitem.ItemControlDetail;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * 
 * @ClassName: BussStoreKeeper
 * @Description: 库管员公用类
 * @author wangxiang
 * @date 2022-10-21 02:32:53
 */
public class BussStoreKeeper {
	
	
	/**
	 * 
	 * @MethodName: getControlUserId
	 * @Description: 判断当前组织机构下是否已存在该用户
	 * @author wangxiang
	 * @param userId
	 * @param dataAuth
	 * @return int
	 * @date 2022-10-21 03:41:28
	 */
	public static int getControlUserId(String userId,String dataAuth) {
		
		String sql="SELECT count(1) FROM T_WMS_ITEM_CONTROL WHERE STORE_EMP = ? AND DATA_AUTH=?";
		
		int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] {userId,dataAuth});
			
		return count;
	}
	
	/**
	 * 
	 * @MethodName: getMaterialGroupControId
	 * @Description: 获取库管员物料分组数据
	 * @author wangxiang
	 * @param controlId
	 * @param dataAuth
	 * @return List<Map<String, Object>>
	 * @date 2022-10-24 02:20:15
	 */
	public static List<Map<String, Object>> getMaterialGroupControId(String controlId,String dataAuth) {
		StringBuffer sb = new StringBuffer();
		sb.append(" SELECT T1.CONTROL_VALUE AS  ID ,T2.VALUE  AS TITLE FROM T_WMS_ITEM_CONTROL_DETAIL T1 ");
		sb.append(" LEFT JOIN SY_DICT_VAL T2 ON T1.CONTROL_VALUE = T2.CODE AND T2.DICT_CODE='ITEM_GENRE' ");
		sb.append(" WHERE T1.CONTROL_ID =? ");
//		sb.append(" AND T1.DATA_AUTH = ? ");
		sb.append(" AND T1.CONTROL_TYPE='1'  ");
//		return ServiceFacade.getDaoSupport().queryForMapList(sb.toString(), new Object[] {controlId,dataAuth});
		return ServiceFacade.getDaoSupport().queryForMapList(sb.toString(), new Object[] {controlId});
	}
	
	/**
	 * 
	 * @MethodName: getWarehouseMapControId
	 * @Description:  获取库管员仓库物库区列表
	 * @author wangxiang
	 * @param controlId
	 * @param dataAuth
	 * @return List<Map<String, Object>>
	 * @date 2022-10-24 02:20:15
	 */
	public static List<Map<String, Object>> getWarehouseMapControId(String controlId, String dataAuth) {
		StringBuffer sb = new StringBuffer();
		sb.append(" SELECT T2.ID AS ID ,T2.AREA_NAME AS TITLE FROM T_WMS_ITEM_CONTROL_DETAIL T1 ");
		sb.append(" LEFT JOIN T_WMS_AREA T2 ON T1.CONTROL_VALUE = T2.ID AND T2.AREA_TYPE='1' ");
		sb.append(" WHERE T1.CONTROL_ID =? ");
//		sb.append(" AND T1.DATA_AUTH = ? ");
		sb.append(" AND T1.CONTROL_TYPE='3' ");
//		return ServiceFacade.getDaoSupport().queryForMapList(sb.toString(), new Object[] {controlId,dataAuth});
		return ServiceFacade.getDaoSupport().queryForMapList(sb.toString(), new Object[] {controlId});
	}
	/**
	 * 
	 * @MethodName: getDistrictCodesMapControlId
	 * @Description: 获取库管员物库区列表
	 * @author controlId
	 * @param controlId
	 * @param dataAuth
	 * @return List<Map<String, Object>>
	 * @date 2022-10-24 02:20:15
	 */
	public static List<Map<String, Object>> getDistrictCodesMapControlId(String controlId, String dataAuth) {
		StringBuffer sb = new StringBuffer();
		sb.append(" SELECT T2.ID AS ID ,T2.AREA_NAME AS TITLE FROM T_WMS_ITEM_CONTROL_DETAIL T1 ");
		sb.append(" INNER JOIN T_WMS_AREA T2 ON T1.CONTROL_VALUE = T2.ID AND T2.AREA_TYPE='2' ");
		sb.append(" WHERE T1.CONTROL_ID =? ");
//		sb.append(" AND T1.DATA_AUTH = ? ");
		sb.append(" AND T1.CONTROL_TYPE='4'  ");
//		return ServiceFacade.getDaoSupport().queryForMapList(sb.toString(), new Object[] {controlId,dataAuth});
		return ServiceFacade.getDaoSupport().queryForMapList(sb.toString(), new Object[] {controlId});

	}
	

	/**
	 * 
	 * @MethodName: getDistrictCodesMapControlId
	 * @Description: 获取库管员物库区列表(根据仓库获取)
	 * @author wangxiang
	 * @param controlId
	 * @param superiorSn
	 * @param dataAuth
	 * @return List<Map<String,Object>>
	 * @date 2022-10-25 03:51:44
	 */
	public static List<Map<String, Object>> getDistrictCodesMapControlId(String controlId, String superiorSn,String dataAuth) {
		Map<String,Object> paramMap = new HashMap<String, Object>();
		StringBuffer sb = new StringBuffer();
		sb.append(" SELECT T2.ID AS ID ,T2.AREA_NAME AS TITLE FROM T_WMS_ITEM_CONTROL_DETAIL T1 ");
		sb.append(" LEFT JOIN T_WMS_AREA T2 ON T1.CONTROL_VALUE = T2.ID AND T2.AREA_TYPE='2' ");
		sb.append(" WHERE T1.CONTROL_ID =:controlId ");
//		sb.append(" AND T1.DATA_AUTH = :dataAuth  ");
		sb.append(" AND T1.CONTROL_TYPE='4'  ");
		if(StrKit.isNotBlank(superiorSn)) {

			sb.append(" AND T2.superior_ID = :superiorSn ");
			paramMap.put("superiorSn",superiorSn);
		}
		paramMap.put("controlId",controlId);
//		paramMap.put("dataAuth",dataAuth);
		
		return ServiceFacade.getDaoSupport().queryForMapList(sb.toString(), paramMap);
	}
	/**
	 * 
	 * @MethodName: addItemControl
	 * @Description: 新增库管员
	 * @author wangxiang
	 * @param itemControl void
	 * @date 2022-10-21 03:41:19
	 */
	public static void addItemControl(ItemControl itemControl) {
		
		 ServiceFacade.getDaoSupport().insert(itemControl);
	}

	/**
	 * 
	 * @MethodName: updateItemControl
	 * @Description: 更新库管员数据
	 * @author wangxiang
	 * @param itemControl void
	 * @date 2022-10-25 08:02:16
	 */
	public static void updateItemControl(ItemControl itemControl) {
		
		 ServiceFacade.getDaoSupport().update(itemControl);
	}

	/**
	 * 
	 * @MethodName: addControlDetail
	 * @Description: 新增明细
	 * @author wangxiang
	 * @param itemControlDetail void
	 * @date 2022-10-21 04:29:35
	 */
	public static void addControlDetail(ItemControlDetail itemControlDetail) {
		 ServiceFacade.getDaoSupport().insert(itemControlDetail);
	}

	/**
	 * 
	 * @MethodName: clearControlDetail
	 * @Description: 清除明细
	 * @author wangxiang
	 * @param controlId void
	 * @date 2022-10-25 08:08:24
	 */
	public static void clearControlDetail(String controlId) {
		
		ServiceFacade.getDaoSupport().executeSQL(" DELETE FROM T_WMS_ITEM_CONTROL_DETAIL WHERE CONTROL_ID =? ",controlId);
	}
	/**
	 * 
	 * @MethodName: getWmsAreaByStoreEmp
	 * @Description: 根据库管员获取仓库数据
	 * @author wangxiang
	 * @param controlId
	 * @param controlType
	 * @param dataAuth
	 * @return List<Map<String,Object>>
	 * @date 2022-10-25 05:23:27
	 */
	public static List<Map<String, Object>> getWmsAreaByStoreEmp(String controlId,String controlType, String dataAuth) {
		StringBuffer sb = new StringBuffer();
		sb.append(" SELECT T3.ID,T3.AREA_SN,T3.AREA_NAME,T3.SUPERIOR_ID,T3.AREA_TYPE FROM T_WMS_ITEM_CONTROL T1 ");
		sb.append(" LEFT JOIN T_WMS_ITEM_CONTROL_DETAIL T2 ON T1.ID = T2.CONTROL_ID ");
		sb.append(" LEFT JOIN T_WMS_AREA T3 ON T2.CONTROL_VALUE = T3.ID  AND T3.DATA_AUTH = T1.DATA_AUTH ");
		sb.append(" WHERE T1.ID= ? AND T1.DATA_AUTH= ? ");
		if("3".equals(controlType)) {
			sb.append(" AND T2.CONTROL_TYPE= '3' AND T3.AREA_TYPE= '1' ");
		}else if("4".equals(controlType)) {
			sb.append(" AND T2.CONTROL_TYPE= '4' AND T3.AREA_TYPE= '2' ");
		}
		
		List<Map<String, Object>> resList = ServiceFacade.getDaoSupport().queryForMapList(sb.toString(),new Object [] {controlId,dataAuth});
		return resList;
	}

	/**
	 * 
	 * @MethodName: getMaterialListByControlId
	 * @Description: 获取库管员物料列表
	 * @author wangxiang
	 * @param controlId
	 * @return List<CoItemView>
	 * @date 2022-10-25 07:49:04
	 */
	public static List<Map<String, Object>> getMaterialListByControlId(String controlId) {
		StringBuffer sb = new StringBuffer();
		sb.append(" SELECT T3.ID,T3.ITEM_CODE,T3.ITEM_NAME,T3.ITEM_SPEC,T4.ITEM_ATTR ITEM_ATTR_VALUE,T4.ITEM_GENRE ITEM_GENRE_VALUE, ");
		sb.append(" V1.VALUE AS ITEM_ATTR,V2.VALUE AS  ITEM_GENRE,V3.VALUE AS  ABC_TYPE ,T4.ABC_TYPE ABC_TYPE_VALUE ");
		sb.append(" FROM  T_WMS_ITEM_CONTROL T1 ");
		sb.append(" LEFT JOIN T_WMS_ITEM_CONTROL_DETAIL t2 on t1.id = t2.CONTROL_ID ");
		sb.append(" LEFT JOIN T_CO_ITEM T3 ON T2.CONTROL_VALUE = T3.ID ");
		sb.append(" LEFT JOIN T_CO_ITEM_EXTEND t4 on t3.id = t4.ITEM_ID ");
		sb.append(" LEFT JOIN SY_DICT_VAL V1 ON T4.ITEM_ATTR = V1.CODE  AND V1.DICT_CODE='ITEM_ATTR' ");
		sb.append(" LEFT JOIN SY_DICT_VAL V2 ON T4.ITEM_GENRE = V2.CODE  AND V1.DICT_CODE='ITEM_GENRE' ");
		sb.append(" LEFT JOIN SY_DICT_VAL V3 ON T4.ABC_TYPE = V3.CODE  AND V1.DICT_CODE='ABC_TYPE' ");
		sb.append(" WHERE T1.id = ? ");
		sb.append(" AND  T2.CONTROL_TYPE='2' ");
		
		return ServiceFacade.getDaoSupport().queryForMapList(sb.toString(),controlId); 
	}

	public static void main(String[] args) {
		StringBuffer sb = new StringBuffer();
		sb.append(" SELECT T3.ID,T3.ITEM_CODE,T3.ITEM_NAME,T3.ITEM_SPEC, ");
		sb.append(" V1.VALUE AS ITEM_ATTR,V2.VALUE AS  ITEM_GENRE,V3.VALUE AS  ABC_TYPE ");
		sb.append(" FROM  T_WMS_ITEM_CONTROL T1 ");
		sb.append(" LEFT JOIN T_WMS_ITEM_CONTROL_DETAIL t2 on t1.id = t2.CONTROL_ID ");
		sb.append(" LEFT JOIN T_CO_ITEM T3 ON T2.CONTROL_VALUE = T3.ID ");
		sb.append(" LEFT JOIN T_CO_ITEM_EXTEND t4 on t3.id = t4.ITEM_ID ");
		sb.append(" LEFT JOIN SY_DICT_VAL V1 ON T4.ITEM_ATTR = V1.CODE  AND V1.DICT_CODE='ITEM_ATTR' ");
		sb.append(" LEFT JOIN SY_DICT_VAL V2 ON T4.ITEM_GENRE = V2.CODE  AND V1.DICT_CODE='ITEM_GENRE' ");
		sb.append(" LEFT JOIN SY_DICT_VAL V3 ON T4.ABC_TYPE = V3.CODE  AND V1.DICT_CODE='ABC_TYPE' ");
		sb.append(" WHERE T1.id = ? ");
		sb.append(" AND  T2.CONTROL_TYPE='2' ");
		System.out.println(sb.toString());
	}


}
