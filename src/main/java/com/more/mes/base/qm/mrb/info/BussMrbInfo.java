package com.more.mes.base.qm.mrb.info;

import java.util.List;
import java.util.Map;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;
import com.more.mes.base.qm.mrb.info.vo.QmInspectItemInfoVo;
import com.more.mes.base.qm.mrb.info.vo.QmMrbInfoVo;
import com.more.mes.util.db.EnumDbType;

import moredev.defaultmodule.mrbinfo.model.entity.QmMrbAuditInfo;
import moredev.defaultmodule.mrbinfo.model.entity.QmMrbInfo;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;

/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2022年11月15日 下午3:08:21
 * @description
 */
public class BussMrbInfo {
	
	/**
	 * 
	 * @Title: queryEerrorInfoList 
	 * @author cgc
	 * @date 2022年11月2日下午4:41:45
	 * @Description:获取检验不良信息列表  S
	 */
	public List<QmInspectItemInfoVo> queryEerrorInfoList(String docId,String dataAuth) {   
		String selectSql = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			selectSql = "select max(ITEM_SN) ITEM_SN,\r\n" + 
			 		"       max(DATA_AUTH) DATA_AUTH,\r\n" + 
			 		"       max(ERROR_QTY) ERROR_QTY,\r\n" + 
			 		"       id,\r\n" + 
			 		"       max(DOC_ID) DOC_ID,\r\n" + 
			 		"       max(TEST_ITEM_SN) TEST_ITEM_SN,\r\n" + 
			 		"       max(TEST_ITEM_TYPE) TEST_ITEM_TYPE,\r\n" + 
			 		"       string_agg(ERROR_CODE,',' order by ERROR_CODE)AS ERROR_CODE,\r\n" + 
			 		"       string_agg(ERROR_NAME,',' order by ERROR_NAME) AS ERROR_NAME,\r\n" + 
			 		"       string_agg(ERROR_LEVEL,',' order by ERROR_LEVEL) AS ERROR_LEVEL\r\n" + 
			 		"  from (select T.DATA_AUTH,\r\n" + 
			 		"               T.DOC_ID,\r\n" + 
			 		"               T.ITEM_SN,\r\n" + 
			 		"               T3.VALUE         AS TEST_ITEM_TYPE,\r\n" + 
			 		"               T.TEST_ITEM_NAME AS TEST_ITEM_SN,\r\n" + 
			 		"               T.ERROR_CODE,\r\n" + 
			 		"               T2.ERROR_NAME,\r\n" + 
			 		"               T4.VALUE         AS ERROR_LEVEL,\r\n" + 
			 		"               T.ERROR_QTY,\r\n" + 
			 		"               T.ID\r\n" + 
			 		"          from (SELECT T1.TEST_RESULT,\r\n" + 
			 		"                       T1.DOC_ID,\r\n" + 
			 		"                       T1.TEST_ITEM_TYPE,\r\n" + 
			 		"                       T1.DATA_AUTH,\r\n" + 
			 		"                       T1.ERROR_QTY,\r\n" + 
			 		"                       T1.ITEM_SN,\r\n" + 
			 		"                       T1.TEST_ITEM_NAME,\r\n" + 
			 		"                       T1.ID,\r\n" + 
			 		"                       unnest(string_to_array(T1.ERROR_CODE,',')) as ERROR_CODE\r\n" + 
			 		"                  FROM T_QM_INSPECT_ITEM_INFO T1) T\r\n" + 
			 		"          LEFT JOIN T_CO_ERROR_CODE T2\r\n" + 
			 		"            ON T.ERROR_CODE = T2.ERROR_CODE\r\n" + 
			 		"           AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
			 		"          LEFT JOIN SY_DICT_VAL T3\r\n" + 
			 		"            ON T3.CODE = T.TEST_ITEM_TYPE\r\n" + 
			 		"           AND T3.DICT_CODE = 'TEST_ITEM_TYPE'\r\n" + 
			 		"          LEFT JOIN SY_DICT_VAL T4\r\n" + 
			 		"            ON T4.CODE = T2.ERROR_LEVEL\r\n" + 
			 		"           AND T4.DICT_CODE = 'ERROR_LEVEL'\r\n" + 
			 		"         WHERE T.TEST_RESULT = '2'\r\n" + 
			 		"           AND T.DOC_ID = ? \r\n" + 
			 		"           AND T.DATA_AUTH = ? ) TT \r\n" + 
			 		" group by TT.id" ;
		}else {
			 selectSql = "select max(ITEM_SN) ITEM_SN,\r\n" + 
				 		"       max(DATA_AUTH) DATA_AUTH,\r\n" + 
				 		"       max(ERROR_QTY) ERROR_QTY,\r\n" + 
				 		"       id,\r\n" + 
				 		"       max(DOC_ID) DOC_ID,\r\n" + 
				 		"       max(TEST_ITEM_SN) TEST_ITEM_SN,\r\n" + 
				 		"       max(TEST_ITEM_TYPE) TEST_ITEM_TYPE,\r\n" + 
				 		"       LISTAGG(ERROR_CODE, ',') within group(order by ERROR_CODE) as ERROR_CODE,\r\n" + 
				 		"       LISTAGG(ERROR_NAME, ',') within group(order by ERROR_NAME) as ERROR_NAME,\r\n" + 
				 		"       LISTAGG(ERROR_LEVEL, ',') within group(order by ERROR_LEVEL) as ERROR_LEVEL\r\n" + 
				 		"  from (select T.DATA_AUTH,\r\n" + 
				 		"               T.DOC_ID,\r\n" + 
				 		"               T.ITEM_SN,\r\n" + 
				 		"               T3.VALUE         AS TEST_ITEM_TYPE,\r\n" + 
				 		"               T.TEST_ITEM_NAME AS TEST_ITEM_SN,\r\n" + 
				 		"               T.ERROR_CODE,\r\n" + 
				 		"               T2.ERROR_NAME,\r\n" + 
				 		"               T4.VALUE         AS ERROR_LEVEL,\r\n" + 
				 		"               T.ERROR_QTY,\r\n" + 
				 		"               T.ID\r\n" + 
				 		"          from (SELECT T1.TEST_RESULT,\r\n" + 
				 		"                       T1.DOC_ID,\r\n" + 
				 		"                       T1.TEST_ITEM_TYPE,\r\n" + 
				 		"                       T1.DATA_AUTH,\r\n" + 
				 		"                       T1.ERROR_QTY,\r\n" + 
				 		"                       T1.ITEM_SN,\r\n" + 
				 		"                       T1.TEST_ITEM_NAME,\r\n" + 
				 		"                       T1.ID,\r\n" + 
				 		"                       T2.COLUMN_VALUE AS ERROR_CODE\r\n" + 
				 		"                  FROM T_QM_INSPECT_ITEM_INFO T1,\r\n" + 
				 		"                       TABLE(SPLIT(T1.ERROR_CODE)) T2) T\r\n" + 
				 		"          LEFT JOIN T_CO_ERROR_CODE T2\r\n" + 
				 		"            ON T.ERROR_CODE = T2.ERROR_CODE\r\n" + 
				 		"           AND T.DATA_AUTH = T2.DATA_AUTH\r\n" + 
				 		"          LEFT JOIN SY_DICT_VAL T3\r\n" + 
				 		"            ON T3.CODE = T.TEST_ITEM_TYPE\r\n" + 
				 		"           AND T3.DICT_CODE = 'TEST_ITEM_TYPE'\r\n" + 
				 		"          LEFT JOIN SY_DICT_VAL T4\r\n" + 
				 		"            ON T4.CODE = T2.ERROR_LEVEL\r\n" + 
				 		"           AND T4.DICT_CODE = 'ERROR_LEVEL'\r\n" + 
				 		"         WHERE T.TEST_RESULT = '2'\r\n" + 
				 		"           AND T.DOC_ID = ? \r\n" + 
				 		"           AND T.DATA_AUTH = ? ) \r\n" + 
				 		" group by id" ;
		}

			DaoSupport daoSupport = ServiceFacade.getDaoSupport();  

			List<QmInspectItemInfoVo> qmInspectItemInfoVos = daoSupport.queryForBeanList(selectSql, new Object[] { docId,dataAuth },QmInspectItemInfoVo.class);
			return qmInspectItemInfoVos;
	}
	
	/**
	 * 
	 * @Title: queryMrbList 
	 * @author cgc
	 * @date 2022年11月14日下午8:28:42
	 * @Description:获取MRB信息表中检验单号列表
	 */
	public List<SelectorDataSourceVo> queryMrbList(String dataAuth) {
			List<SelectorDataSourceVo> dataList = ServiceFacade.getDaoSupport().queryForBeanList(
					"SELECT T.ID AS LABEL,T.DOC_ID AS VALUE FROM T_QM_MRB_INFO T WHERE T.DATA_AUTH =?", new Object[] { dataAuth }, SelectorDataSourceVo.class);
			return dataList;
	}
	
	/**
	 * 
	 * @Title: checkMRBAuditInfoOver 
	 * @author cgc
	 * @date 2022年11月9日下午1:48:28
	 * @Description: 部门评审人员是否全部评审完校验
	 */
	public static boolean checkMrbAuditInfoOver(String mrbId,String dataAuth) {
		int n = ServiceFacade.getDaoSupport().queryForInt("SELECT COUNT(1) FROM T_QM_MRB_AUDIT_INFO T WHERE T.MRB_ID = ? AND T.DATA_AUTH = ? AND T.REVIEW_RESULT IS NULL", mrbId , dataAuth);
		if(n == 0 ) {
			return false;
		}else {
			return true;
		}
	}
	
	/**
	 * 
	 * @Title: queryExemptionInfoById 
	 * @author cgc
	 * @date 2022年11月9日下午5:08:06
	 * @Description:部门审核初始化数据
	 */
	
	public static QmMrbInfoVo queryQmMrbInfoById(String id) {

		QmMrbInfoVo qmMrbInfo = ServiceFacade.getDaoSupport().queryForBean(
				"SELECT T.ALARM_TYPE,T.DOC_ID,T1.TEST_STEP,T1.ITEM_CODE_ID,T1.SUPPLIER_ID,T1.TEST_END_TIME "
				+"FROM T_QM_MRB_INFO T left join T_QM_INSPECT_INFO T1 ON T.DOC_ID = T1.DOC_ID WHERE T.ID = ?",
				new Object[] { id }, QmMrbInfoVo.class);

		return qmMrbInfo;

	}
	
	/**
	 * 
	 * @Title: queryQmMrbAuditInfoById 
	 * @author cgc
	 * @date 2022年11月10日上午9:17:32
	 * @Description:部门评审信息列表获取
	 */
	public static List<QmMrbAuditInfo> queryQmMrbAuditInfoById(String mrbId,String dataAuth) {
		 String selectSql = "select * from T_QM_MRB_AUDIT_INFO T WHERE T.MRB_ID = ? AND T.DATA_AUTH =?" ;
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			List<QmMrbAuditInfo> qmAuditInfos = daoSupport.queryForBeanList(selectSql, new Object[] { mrbId,dataAuth },QmMrbAuditInfo.class);
			return qmAuditInfos;
	}
	
	
	/**
	 * 
	 * @Title: showQmMrbAuditInfoById 
	 * @author cgc
	 * @date 2022年11月10日上午10:06:30
	 * @Description:
	 */
	public static QmMrbAuditInfo showQmMrbAuditInfoById(String id , String userId) {
		QmMrbAuditInfo qmMrbAuditInfo = ServiceFacade.getDaoSupport().queryForBean(
				" SELECT T.* FROM T_QM_MRB_AUDIT_INFO T WHERE T.MRB_ID = ? AND T.USER_ID = ?", new Object[] { id , userId }, QmMrbAuditInfo.class);
		return qmMrbAuditInfo;

	}
	
	/**
	 * 
	 * @Title: updateForDoDeptReview
	 * @author cgc
	 * @date 2022年11月10日上午10:17:51
	 * @Description:
	 */
	public static void updateForDoDeptReview(QmMrbAuditInfo qmMrbAuditInfo) {
		// 更新非空字段
		ServiceFacade.getDaoSupport().update(qmMrbAuditInfo, true);

	}
	
	public static void updateForDoReview(QmMrbInfo qmMrbInfo) {
		// 更新非空字段
		ServiceFacade.getDaoSupport().update(qmMrbInfo, true);

	}
	
	/**
	 * 
	 * @Title: showQmMrbInfoById 
	 * @author cgc
	 * @date 2022年11月10日下午4:50:52
	 * @Description:
	 */
	public static QmMrbInfo showQmMrbInfoById(String id , String dataAuth) {
		QmMrbInfo qmMrbInfo = ServiceFacade.getDaoSupport().queryForBean(
				" SELECT T.* FROM T_QM_MRB_INFO T WHERE T.ID = ? AND T.DATA_AUTH =?", new Object[] { id , dataAuth }, QmMrbInfo.class);
		return qmMrbInfo;

	}

	/**
	 * 
	 * @Title: checkIsReviewer 
	 * @author cgc
	 * @date 2022年11月10日下午4:52:36
	 * @Description:校验是否为审核人
	 */
	public static boolean checkIsReviewer(String mrbId,String dataAuth,String userId,String deptId) {
		int n = ServiceFacade.getDaoSupport().queryForInt("SELECT COUNT(1) FROM T_QM_MRB_AUDIT_INFO T WHERE T.MRB_ID = ? AND T.USER_ID =? ", mrbId ,userId);
		if(n == 0 ) {
			return false;
		}else {
			return true;
		}
	}
	
	/**
	 * 
	 * @MethodName: saveMRBInfo
	 * @Description: 新增MRB信息
	 * @author wangxiang
	 * @param modelMRBInfo void
	 * @date 2022-11-10 16:58:07
	 */
	public static void saveMrbInfo(QmMrbInfo modelMrbInfo) {
		
		ServiceFacade.getDaoSupport().insert(modelMrbInfo);
	}

	/**
	 * 
	 * @MethodName: saveMRBAuditUser
	 * @Description: 新增MRB评审信息
	 * @author wangxiang
	 * @param modelMRBAuditInfo void
	 * @date 2022-11-10 17:02:11
	 */
	public static void saveMrbAuditUser(QmMrbAuditInfo modelMrbAuditInfo) {
		ServiceFacade.getDaoSupport().insert(modelMrbAuditInfo);
	}

	/**
	 * 校验该检验单是否进行过评审
	 * @Title: checkDocReview 
	 * @author cgc
	 * @date 2022年11月14日上午9:37:10
	 * @Description:校验该检验单是否进行过评审,选择的检验单的REVIEW_RESULT不为空
	 */
	public static void isExistDocReview(String docId, String dataAuth) {
		int count = ServiceFacade.getDaoSupport().queryForInt("SELECT COUNT(1) FROM T_QM_INSPECT_INFO T WHERE T.ID = ? AND T.DATA_AUTH = ? AND T.REVIEW_RESULT IS NOT NULL", docId , dataAuth);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("该检验单存在评审结果，不可新增MRB单据", "default_module"));
		}
	}
	
	/**
	 * 
	 * @Title: isExistDocInsert 
	 * @author cgc
	 * @date 2022年11月14日下午4:55:07
	 * @Description:校验该检验单是否进行过评审,选择的检验单在MRB评审信息表中没有数据
	 */
	public static void isExistDocInsert(String docId, String dataAuth) {
		int count = ServiceFacade.getDaoSupport().queryForInt("SELECT COUNT(1) FROM T_QM_MRB_INFO T WHERE T.DOC_ID = ? AND T.DATA_AUTH = ?", docId , dataAuth);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("该检验单存在评审结果，不可新增MRB单据", "default_module"));
		}
	}
	
	
	/**
	 * 
	 * @MethodName: editInspectionparent
	 * @Description: 修改母本处理方式
	 * @author wangxiang
	 * @param docId
	 * @param dataAuth
	 * @param handle
	 * @param userId void
	 * @date 2023-02-14 14:24:36
	 */
	public static void editInspectionparent(String docId, String dataAuth, String handle, String userId) {
		String one = "1";
		
		String sql = " UPDATE T_QM_INSPECT_PARENT_INFO SET EDIT_TIME = ? ,EDIT_USER =? ,HANDLE =? "+
					 " WHERE DOC_ID = ? AND DATA_AUTH =?";
			if(one.equals(handle)) {
				sql  += " AND ( TEST_RESULT ='1' or TEST_RESULT IS NULL) ";
			}
			ServiceFacade.getDaoSupport().executeSQL(sql,new Object[] {DateKit.currentTime(),userId,handle,docId,dataAuth});	
	}
	
	
	/**
	 * 
	 * @MethodName: editInspectionParentForConcession
	 * @Description: 让步接收，母本接收方式处理为接收
	 * @author wangxiang
	 * @param docId
	 * @param userId void
	 * @date 2023-02-14 14:28:54
	 */
	public static void editInspectionParentForConcession(String docId,String userId) {

		String sql = " UPDATE T_QM_INSPECT_PARENT_INFO SET EDIT_TIME = ? ,EDIT_USER =? ,HANDLE ='1'   WHERE DOC_ID = ? ";
		
		ServiceFacade.getDaoSupport().executeSQL(sql,new Object[] {DateKit.currentTime(),userId,docId});	
		
	}

	/**
	 * 
	 * @MethodName: editWipProductOffline
	 * @Description: 让步接收，下线表不良改为正常
	 * @author wzy
	 * @param docId
	 * @date 2023-08-8 14:28:54
	 */
	public static void editWipProductOffline(String docId) {

		String sql = " UPDATE T_WIP_PRODUCT_OFFLINE SET ERROR_FLAG ='0'  WHERE PRO_SN IN "
				+ " ( SELECT ITEM_SN FROM T_QM_INSPECT_PARENT_INFO WHERE DOC_ID = ? ) ";

		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] { docId });

	}

	/**
     * @Description: 删除MRB信息
     * @Param: qmDocNo 品质单号
     * @Param: dataAuth 组织机构
     * @Param: modelAction modelAction
     * @Author: wzy
     * @ChangeLog: 2020-9-22 wzy 创建方法 delMrbInfo
     */
	public static void delMrbInfo(String docId, String dataAuth) {
	
		String sql = " delete from T_QM_MRB_INFO where  DOC_ID =? AND  DATA_AUTH=? ";
		
		ServiceFacade.getDaoSupport().executeSQL(sql,new Object[] {docId,dataAuth});
	}

	/**
	 * 
	 * @MethodName: getInspectionId
	 * @Description: 获取品质检验单ID
	 * @author wangxiang
	 * @param docNo
	 * @param dataAuth
	 * @return Map<String,Object>
	 * @date 2022-11-16 16:57:41
	 */
	public static Map<String, Object> getInspectionId(String docId, String dataAuth) {

		String sql = "SELECT ID,TEST_STEP  FROM T_QM_INSPECT_INFO T  WHERE T.ID = ?  AND T.DATA_AUTH = ? " ;

		Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(sql, new Object[] { docId,dataAuth });

		return map;
	}

	/**
     * @Description: 修改品质检验单
     * @Param: modelMRBAuditUser 
     * 
     * @Author: yyz
     * @ChangeLog: 2020-8-21 yyz 创建方法
     */
	
	public static void editInspection(QmInspectInfo inspectInfo) {
		
		ServiceFacade.getDaoSupport().update(inspectInfo);
	}
	
	/**
     * @Description: 修改品质检验单(评审结果)
     * @Param: modelMRBAuditUser 
     * 
     * @Author: yy
     * @ChangeLog: 2023-1-09 yy 创建方法
     */
	
	public static void editInspectionReviewStatus(String docId,String reviewResult) {
		String editSql = " UPDATE T_QM_INSPECT_INFO  SET REVIEW_RESULT = ? WHERE ID = ? ";
		ServiceFacade.getDaoSupport().executeSQL(editSql, new Object[] { reviewResult, docId });
	}

	/**
     * @Description: 根据母本表下的SN库存信息
     * @Param: dataAuth 组织机构
     * @Author:zqh
     * @ChangeLog: 2020-9-30 zqh 创建方法
     */
	public static void editStorageByInspP(String docId, String dataAuth, String userId, String qcstatus) {

		String sql = "SELECT ITEM_SN FROM T_QM_INSPECT_PARENT_INFO WHERE DOC_ID = ? AND DATA_AUTH = ? ";
		
		List<Map<String, Object>> plist  = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {docId, dataAuth });
		
		for (int i = 0; i < plist.size(); i++) {
			
			String updateSql = " update T_WMS_STOCK_INFO set EDIT_TIME = ? , EDIT_USER = ? , QC_STATUS = ?  where item_sn = ? and data_auth = ? ";
			String itemSn = StrKit.toString(plist.get(i).get("ITEM_SN") );
			
			int count = ServiceFacade.getDaoSupport().executeSQL(updateSql, new Object[] {DateKit.currentTime(),userId,qcstatus,itemSn, dataAuth});
			
		}
	}
}
