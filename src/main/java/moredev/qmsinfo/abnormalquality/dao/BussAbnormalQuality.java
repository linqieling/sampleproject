package moredev.qmsinfo.abnormalquality.dao;

import java.math.BigDecimal;
import java.util.*;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import io.jsonwebtoken.lang.Collections;
import moredev.qmsinfo.abnormalquality.model.entity.CoQeInfo;
import moredev.qmsinfo.abnormalquality.model.entity.ModelQualityError;
import moredev.qmsinfo.abnormalquality.model.entity.WipFreezeInfo;
import moredev.qmsinfo.abnormalquality.model.entity.WipFreezeInfoLog;

public class BussAbnormalQuality {

	/**
	 * @Description:通过产品sn获取产品信息
	 * 
	 * @Author: yy
	 * @ChangeLog: 2021-7-6 yy 创建方法
	 */
	public static Map<String, Object> getWIPProSnInfo(String proSn, String dataAuth) {
		Map resultList=new HashMap<>();
		String codeSql="SELECT T.PRO_SN     AS MKEY,\r\n" + 
				"       T.PRO_SN     AS VAL,\r\n" + 
				"       T.PRO_SN,\r\n" + 
				"       T.MO_NUMBER,\r\n" + 
				"       B.GROUP_CODE         AS GROUP_ID,\r\n" + 
				"       B.AREA_SN    AS GROUP_SN,\r\n" + 
				"       B.AREA_NAME  AS GROUP_NAME,\r\n" + 
				"       C.ID         AS AREA_ID,\r\n" + 
				"       C.AREA_SN,\r\n" + 
				"       C.AREA_NAME,\r\n" + 
				"       T.MODEL_CODE_ID,\r\n" + 
				"       A.ITEM_NAME,\r\n" + 
				"       A.ITEM_SPEC,\r\n" + 
				"       T.PRO_QTY,\r\n" + 
				"       T3.CODE AS   PRODUCT_STEP,\r\n" + 
				"       T3.VALUE  AS   PRODUCT_STEP_NAME\r\n" + 
				"  FROM T_WIP_TRACKING T\r\n" + 
				"  LEFT JOIN T_QM_INSPECT_PARENT_INFO T1\r\n" + 
				"    ON T1.ITEM_SN = T.PRO_SN AND T1.DATA_AUTH = T.DATA_AUTH \r\n" + 
				"  LEFT JOIN T_CO_ITEM A\r\n" + 
				"    ON A.ITEM_CODE = T.MODEL_CODE\r\n" + 
				"   AND A.DATA_AUTH = T.DATA_AUTH\r\n" + 
				"  LEFT JOIN T_CO_AREA B\r\n" + 
				"    ON B.AREA_SN = T.WORK_STATIONSN\r\n" + 
				"   AND A.DATA_AUTH = T.DATA_AUTH\r\n" + 
				"  LEFT JOIN T_CO_AREA C\r\n" + 
				"    ON C.AREA_SN = B.PARENT_SN\r\n" + 
				"   AND C.DATA_AUTH = B.DATA_AUTH\r\n" + 
				"  LEFT JOIN T_PM_MO_BASE T2\r\n" + 
				"    ON T.MO_NUMBER = T2.MO_NUMBER\r\n" + 
				"   AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
				"  LEFT JOIN SY_DICT_VAL T3\r\n" + 
				"    ON T3.DICT_CODE = 'PRODUCT_STEP'\r\n" + 
				"   AND T3.CODE = T2.PRODUCT_STEP\r\n" + 
				" WHERE  T.IS_FREEZE = 'Y'" + 
				"   AND T.DATA_AUTH = ?\r\n" + 
				"   AND T.PRO_SN=?";
		resultList = ServiceFacade.getDaoSupport().queryForMap(codeSql, new Object[] { dataAuth,proSn });
		return resultList == null ? resultList: MapKeyToUpperCase.upperCaseMap(resultList);
	}

	
	/**
	 * @Description:通过产品sn获取产品信息
	 * @Author: zxm
	 * @ChangeLog: 2023-8-4 zxm 创建方法
	 */
	public static Map<String, Object> getTrackingSnInfo(String proSn, String dataAuth) {
		String codeSql="SELECT *   FROM T_WIP_TRACKING T \r\n" +
						" WHERE T.ERROR_FLAG = 4 \r\n" + 
						" AND T.DATA_AUTH = ? \r\n" + 
						" AND T.PRO_SN=?";
		Map<String,Object> resultList = ServiceFacade.getDaoSupport().queryForMap(codeSql, new Object[] { dataAuth,proSn });
		return resultList;
	}

	/**
	 * @Description:修改库存物料状态为冻结(FQC)
	 * 
	 * @Author: yy
	 * @ChangeLog: 2021-7-13 yy 创建方法
	 */
	public static void editFQCStatusInfo(String outDoc, String dataAuth) {
		
		String sql = " update T_WIP_TRACKING  set ERROR_FLAG='4' where  MO_NUMBER=? and DATA_AUTH=?" ;
		
		ServiceFacade.getDaoSupport().executeSQL(sql,new Object[] {outDoc,dataAuth});
	}


	/**
	 * @Description:保存冻结信息
	 * 
	 * @Author: yy
	 * @ChangeLog: 2021-6-10 yy 创建方法
	 */
	public static void saveFreezeInfo(String proSn,String checkLot,String errorDoc,String userId,String dataAuth,String deptId) {
			List<Map<String,Object>> trackingList = new ArrayList<Map<String,Object>>();
			
			String sql="select T1.MO_NUMBER,T1.MODEL_CODE_ID,T1.PRO_QTY,T1.PRO_LOT,T2.PARENT_SN,T1.CUST_CODE,T1.ERROR_FLAG,T4.DOC_NO AS ERROR_NO,T5.DOC_NO \r\n" + 
					"            from T_WIP_TRACKING T1 \r\n" + 
					"            LEFT JOIN T_CO_AREA T2 \r\n" + 
					"              ON T2.ID = T1.WORK_STATIONID \r\n" + 
					"              AND T2.DATA_AUTH = T1.DATA_AUTH\r\n" + 
					"            LEFT JOIN T_QM_INSPECT_PARENT_INFO T3 \r\n" + 
					"            on t3.ITEM_SN = t1.PRO_SN \r\n" + 
					"            AND T3.DATA_AUTH = T1.DATA_AUTH\r\n" + 
					"			 LEFT JOIN T_CO_QE_INFO T4 \r\n" +
					"            on T4.PRO_SN = T1.PRO_SN \r\n" +
					"            AND T4.DATA_AUTH = T1.DATA_AUTH\r\n" + 
					"			LEFT JOIN T_QM_INSPECT_INFO T5 \r\n" + 
					"			ON T5.ID = T3.DOC_ID\r\n" + 
					" where T1.PRO_SN = ? \r\n" + 
					" and T1.data_auth = ? ";
			trackingList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {proSn, dataAuth});
			//2024.4.28 hesh 修复bug编号 37607
			if(null != trackingList && trackingList.size() > 0) {
				//2024.4.16 hesh 修复bug编号 36385 生产冻结信息保存操作，未正常保存异常单号
				//查询T_CO_QE_INFO表
			    String qeInfoSql = " SELECT DOC_NO FROM T_CO_QE_INFO WHERE DATA_AUTH = ? AND PRO_SN like ? ";
				List<Map<String,Object>> qeInfoList = ServiceFacade.getDaoSupport().queryForMapList(qeInfoSql, new Object[] {dataAuth, "%"+proSn+"%"});
				String moNumber = (String)trackingList.get(0).get("MO_NUMBER");
				String modelCodeId = (String)trackingList.get(0).get("MODEL_CODE_ID");
		        BigDecimal qty = new BigDecimal(trackingList.get(0).get("PRO_QTY").toString());
		        String proLot = (String)trackingList.get(0).get("PRO_LOT");
		        String areaSn = (String)trackingList.get(0).get("PARENT_SN");
		        String custCode = (String)trackingList.get(0).get("CUST_CODE");
		        String errorNo = (String)trackingList.get(0).get("ERROR_NO");
		        String docNo = (String)trackingList.get(0).get("DOC_NO");
		        String errorFlag =(String)(trackingList.get(0).get("ERROR_FLAG"));
				WipFreezeInfo wipFreezeInfo = new WipFreezeInfo();
				
				if(null != qeInfoList && qeInfoList.size() > 0) {
					errorNo = String.valueOf(qeInfoList.get(0).get("DOC_NO"));
				}else {
					//若不存在，则查询T_CO_QE_INFO表信息
					String qeProInfoSql = " SELECT T1.DOC_NO FROM T_CO_QE_INFO T1 LEFT JOIN T_CO_QE_PRO_INFO T2 "
							+ "ON T1.ID = T2.DOC_ID WHERE  T2.DATA_AUTH = ? and T2.PRO_SN = ? \r\n";
					List<Map<String,Object>> qeProInfoList = ServiceFacade.getDaoSupport().queryForMapList(qeProInfoSql, new Object[] {dataAuth, proSn});
					if(!Collections.isEmpty(qeProInfoList)) {
						errorNo = String.valueOf(qeProInfoList.get(0).get("DOC_NO"));
					}
				}
				wipFreezeInfo.setId(IdKit.fastSimpleUUID());
				wipFreezeInfo.setDataAuth(dataAuth);
				wipFreezeInfo.setDeptId(deptId);
				wipFreezeInfo.setAreaSn(areaSn);
				wipFreezeInfo.setProductSn(proSn);
				wipFreezeInfo.setMoNumber(moNumber);
				wipFreezeInfo.setModelCodeId(modelCodeId);
				wipFreezeInfo.setQty(qty);
				wipFreezeInfo.setProLot(proLot);
				wipFreezeInfo.setErrorFlag(errorFlag);
				wipFreezeInfo.setErrorDoc(errorNo);
				wipFreezeInfo.setInspectLot(docNo);
				wipFreezeInfo.setFreezeFlag("Y");
				wipFreezeInfo.setFreezeEmp(userId);
				wipFreezeInfo.setFreezeTime(DateKit.currentTime());
				wipFreezeInfo.setCreateUser(userId);
				wipFreezeInfo.setCreateTime(DateKit.currentTime());
				ServiceFacade.getDaoSupport().insert(wipFreezeInfo);
			}
	}


	/**
	 * @Description:保存冻结信息日志(proSn)
	 * 
	 * @Author: yy
	 * @ChangeLog: 2021-6-10 yy 创建方法
	 */
	public static void saveFreezeLog(String proSn, String checkLot, String errorDoc, String userId, String dataAuth, String deptId) {
		
		String sql = "SELECT * FROM T_WIP_TRACKING WHERE PRO_SN=? AND DATA_AUTH=?";
		List<Map<String,Object>>  trackingList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {proSn, dataAuth});
		
		//2024.4.28 hesh 修复bug编号 37607
		if(null != trackingList && trackingList.size() > 0) {
			String areaSn = (String)trackingList.get(0).get("WT_AREA_SN");
			String moNumber = (String)trackingList.get(0).get("MO_NUMBER");
			String modelCode = (String)trackingList.get(0).get("MODEL_CODE");
			//String productSide = (String)trackingList.get(0).get("PROCESS_FACE");
	        BigDecimal qty = new BigDecimal(trackingList.get(0).get("PRO_QTY").toString());
	        String proLot = (String)trackingList.get(0).get("PRO_LOT");
	        String custCode = (String)trackingList.get(0).get("CUST_CODE");
	        String errorFlag = trackingList.get(0).get("ERROR_FLAG").toString();
	        
	        WipFreezeInfoLog wipFreezeInfoLog = new WipFreezeInfoLog();
	        wipFreezeInfoLog.setId(IdKit.fastSimpleUUID());
	        wipFreezeInfoLog.setDataAuth(dataAuth);
	        wipFreezeInfoLog.setDeptId(deptId);
	        wipFreezeInfoLog.setAreaSn(areaSn);
	        wipFreezeInfoLog.setCustCode(custCode);
	        wipFreezeInfoLog.setErrorDoc(errorDoc);
	        wipFreezeInfoLog.setErrorFlag(errorFlag);
	        wipFreezeInfoLog.setInspectLot(checkLot);
	        wipFreezeInfoLog.setProLot(proLot);
	        wipFreezeInfoLog.setModelCode(modelCode);
	        wipFreezeInfoLog.setMoNumber(moNumber);
	        wipFreezeInfoLog.setQty(qty);
	        wipFreezeInfoLog.setCreateUser(userId);
	        wipFreezeInfoLog.setCreateTime(DateKit.currentTime());
	        ServiceFacade.getDaoSupport().insert(wipFreezeInfoLog);
		}
	}


	/**
	 * 
	 * @MethodName: editOQCStatusInfo
	 * @Description: 修改库存物料状态为冻结
	 * @author wangxiang
	 * @param outDoc
	 * @param dataAuth void
	 * @date 2022-11-10 16:39:22
	 */
	public static void editOQCStatusInfo(String outDoc, String dataAuth) {
		
		String sql = " update  T_WMS_STOCK_INFO set IS_FREEZE='Y' where OUT_DOC=? and DATA_AUTH=? ";
		
		ServiceFacade.getDaoSupport().executeSQL(sql,new Object[] {outDoc,dataAuth});
		
	}


	/**
	 * 
	 * @MethodName: saveAbnormalQualityInfoOQC
	 * @Description: 保存品质异常单（Model）
	 * @author wangxiang
	 * @param modelQualityError
	 * @param errorIds
	 * @param context void
	 * @date 2022-11-10 16:18:16
	 */
	public static void saveAbnormalQualityInfoOQC(ModelQualityError modelQualityError, String[] errorIds, ModelRequestContext context) {
		
		CoQeInfo QeInfo = new CoQeInfo();
		QeInfo.setId(IdKit.fastSimpleUUID());
		QeInfo.setDataAuth(context.getUserPrincipal().getDataAuth());
		QeInfo.setDeptId(context.getUserPrincipal().getDeptId());
		QeInfo.setDocNo(modelQualityError.getDocNo());
		QeInfo.setMoNumber(modelQualityError.getMoNumber());
		QeInfo.setModelCode( modelQualityError.getModelCode());
		QeInfo.setProSn(modelQualityError.getProSn());
		QeInfo.setCustId(modelQualityError.getCustId());
		QeInfo.setInspectLot(modelQualityError.getInspectLot());
		QeInfo.setModelName(modelQualityError.getModelName());
		QeInfo.setModelSpec( modelQualityError.getModelSpec());
		
		if(null != modelQualityError.getSubmitQty()) {
			QeInfo.setSubmitQty(modelQualityError.getSubmitQty());
		}
		if(null != modelQualityError.getInspectQty()) {
			QeInfo.setInspectQty(modelQualityError.getInspectQty());
		}
		if(null != modelQualityError.getErrorQty()) {
			QeInfo.setErrorQty(modelQualityError.getErrorQty());
		}
		QeInfo.setAreaSn(modelQualityError.getAreaSn());
		QeInfo.setWorkStationid(modelQualityError.getWorkStationId());
		QeInfo.setProductStep(modelQualityError.getProductStep());
		QeInfo.setCreateTime(DateKit.currentTime());
		QeInfo.setCreateUser(context.getUserPrincipal().getUserId());
		QeInfo.setDocStatus("1");
		
		ServiceFacade.getDaoSupport().insert(QeInfo);
		
	}
	
	/**
	 * 
	 * @Title: insertCoQeInfo 
	 * @author cgc
	 * @date 2023年3月16日下午4:09:07
	 * @Description:
	 */
	public static void insertCoQeInfo(CoQeInfo coQeInfo) {
		 ServiceFacade.getDaoSupport().insert(coQeInfo);
	}
	
	public static List<Map<String, Object>> getNcrInfoDetail(String id,String dataAuth) {
		String sql = " select PRO_SN from T_CO_QE_PRO_INFO where DOC_ID = ? and DATA_AUTH = ? ";
		List<Map<String, Object>> coList = ServiceFacade.getDaoSupport().queryForMapList(sql, id, dataAuth);
		//判断产品SN是否已被冻结
		Iterator<Map<String, Object>> iterator = coList.iterator();
		while (iterator.hasNext()) {
			Map<String, Object> map = iterator.next();
			String proSn = (String) map.get("PRO_SN"); 
			IWrapper<WipFreezeInfo> qWrapper = WrapperBuilder.create(WipFreezeInfo.class);
			qWrapper.eq(WipFreezeInfo::getProductSn, proSn).eq(WipFreezeInfo::getDataAuth, dataAuth);
			WipFreezeInfo wipFreezeInfo =  ServiceFacade.getDaoSupport().queryForBean(qWrapper);
			if (wipFreezeInfo != null && wipFreezeInfo.getFreezeFlag().equals("Y")) {
				iterator.remove();
			}
		}

		return ServiceFacade.getDaoSupport().convertMapKey(coList, MapKeyCaseType.UPPER);
	}

	public static boolean getInspectLotCount(String proSn,String dataAuth) {
		String sql = "SELECT 1 FROM T_QM_INSPECT_INFO T " + " WHERE EXISTS ( SELECT 1 FROM T_QM_INSPECT_PARENT_INFO t1 "
				+ " WHERE T1.ITEM_SN in " + proSn + " AND T1.DATA_AUTH=? " + " AND T1.DOC_ID = T.ID ) ";
		int count = ServiceFacade.getDaoSupport().queryForInt(sql,dataAuth);
		if(count == 1) {
			return true;
		}else {
			return false;
		}
	}
	
	public static boolean getInspectLotCountSingle(String proSn,String dataAuth) {
		String sql = "SELECT count(1) FROM T_QM_INSPECT_PARENT_INFO WHERE ITEM_SN = ? AND DATA_AUTH=?";
		int count = ServiceFacade.getDaoSupport().queryForInt(sql,proSn,dataAuth);
		if(count >= 1) {
			return true;
		}else {
			return false;
		}
	}


	public static Map<String, Object> getWIPProSnInfoNormal(String proSn, String dataAuth) {
		Map resultList=new HashMap<>();
		String codeSql="SELECT DISTINCT T.PRO_SN     AS MKEY,\r\n" + 
				"       T.PRO_SN     AS VAL,\r\n" + 
				"       T.PRO_SN,\r\n" + 
				"       T.MO_NUMBER,\r\n" + 
				"       B.GROUP_CODE         AS GROUP_ID,\r\n" + 
				"       B.AREA_SN    AS GROUP_SN,\r\n" + 
				"       B.AREA_NAME  AS GROUP_NAME,\r\n" + 
				"       C.ID         AS AREA_ID,\r\n" + 
				"       C.AREA_SN,\r\n" + 
				"       C.AREA_NAME,\r\n" + 
				"       T.MODEL_CODE_ID,\r\n" + 
				"       A.ITEM_NAME,\r\n" + 
				"       A.ITEM_SPEC,\r\n" + 
				"       T.PRO_QTY,\r\n" + 
				"       T3.CODE AS   PRODUCT_STEP,\r\n" + 
				"       T3.VALUE  AS   PRODUCT_STEP_NAME\r\n" + 
				"  FROM T_WIP_TRACKING T\r\n" + 
				"  LEFT JOIN T_QM_INSPECT_PARENT_INFO T1\r\n" + 
				"    ON T1.ITEM_SN = T.PRO_SN AND T1.DATA_AUTH = T.DATA_AUTH \r\n" + 
				"  LEFT JOIN T_CO_ITEM A\r\n" + 
				"    ON A.ITEM_CODE = T.MODEL_CODE\r\n" + 
				"   AND A.DATA_AUTH = T.DATA_AUTH\r\n" + 
				"  LEFT JOIN T_CO_AREA B\r\n" + 
				"    ON B.AREA_SN = T.WORK_STATIONSN\r\n" + 
				"   AND A.DATA_AUTH = T.DATA_AUTH\r\n" + 
				"  LEFT JOIN T_CO_AREA C\r\n" + 
				"    ON C.AREA_SN = B.PARENT_SN\r\n" + 
				"   AND C.DATA_AUTH = B.DATA_AUTH\r\n" + 
				"  LEFT JOIN T_PM_MO_BASE T2\r\n" + 
				"    ON T.MO_NUMBER = T2.MO_NUMBER\r\n" + 
				"   AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
				"  LEFT JOIN SY_DICT_VAL T3\r\n" + 
				"    ON T3.DICT_CODE = 'PRODUCT_STEP'\r\n" + 
				"   AND T3.CODE = T2.PRODUCT_STEP\r\n" + 
				" WHERE T.DATA_AUTH = ?\r\n" + 
				"   AND T.PRO_SN=?";
		resultList = ServiceFacade.getDaoSupport().queryForMap(codeSql, new Object[] { dataAuth,proSn });
		return MapKeyToUpperCase.upperCaseMap(resultList);
	}
}
