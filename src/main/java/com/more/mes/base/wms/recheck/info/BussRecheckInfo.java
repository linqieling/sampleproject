package com.more.mes.base.wms.recheck.info;

import java.math.BigDecimal;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.more.buss.db.recheckmanage.RecheckDetail;
import com.more.buss.db.recheckmanage.RecheckDoc;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.wms.recheck.info.vo.RecheckItemVo;
import com.more.mes.util.db.EnumDbType;

import moredev.defaultmodule.logisticcenter.recheckmanage.web.handler.AddRecheckInfoNew;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectParentInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @ClassName: BussRecheckInfo
 * @Description: 库存复检公用
 * @author chs
 * @date 2022-12-04 04:21:28
 */
public class BussRecheckInfo {
	private static final Logger logger = LoggerFactory.getLogger(BussRecheckInfo.class);
	/**
	 * @Description: 获取库存物料
	 * @param @param recheckItemVo
	 * @param @param dataAuthor 参数
	 * @return void 返回类型
	 * @author chs
	 * @date 2022年10月21日
	 */
	public PagingResult<Map<String, Object>> getRecheckItemList(RecheckItemVo recheckItemVo, String dataAuthor,
			Pager pager) {
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			Map<String, Object> sqlParaMap = new HashMap(16); 
			String sql = "SELECT DISTINCT T3.ID,T3.ITEM_SN,T3.ITEM_QTY, "
					+ "  T3.WH_ID,T3.DISTRICT_ID,T3.STORAGE_ID,T3.ITEM_LOT,"
					+ " T3.IS_INSPECT,TT.ITEM_CODE,TT.ITEM_NAME,TT.ITEM_SPEC,T3.QC_STATUS, T1.CYCLE,"
					+ "TO_CHAR( COALESCE(T3.INSPECT_TIME,T3.INSTOCK_TIME)+(T1.CYCLE || ' day')::interval,'YYYY-MM-DD HH24:MI:SS') AS INSPECTLIMIT ,"
					+ " T3.SUPPLIER_ID,T4.SUPPLIER_NAME ,T3.CUST_ID,T5.CUSTOMER , "
					+ " TO_CHAR( T3.INSPECT_TIME,'YYYY-MM-DD HH24:MI:SS') AS INSPECT_TIME,"
					+ " TO_CHAR( T3.INSTOCK_TIME,'YYYY-MM-DD HH24:MI:SS') AS INSTOCK_TIME,"
					+ " T6.AREA_NAME AS WHNAME,T7.AREA_NAME AS DISTRICTNAME , T8.AREA_NAME AS STORAGENAME"
					+ ", CASE WHEN COALESCE(T3.INSPECT_TIME,T3.INSTOCK_TIME)+(T1.CYCLE || ' day')::interval>=NOW() THEN '未超期' "
					+ "  WHEN  COALESCE(T3.INSPECT_TIME,T3.INSTOCK_TIME)+(T1.CYCLE || ' day')::interval<NOW()  THEN '超期'    END ISOVER "
					+ "  FROM T_WMS_RECHECK_SCHEME  T1 "
					+ " LEFT JOIN T_CO_ITEM_EXTEND T2 ON T1.ID=T2.RECHECK_ID AND T2.DATA_AUTH=T1.DATA_AUTH "
					+ " LEFT JOIN T_CO_ITEM TT ON TT.ID=T2.ITEM_ID AND T2.DATA_AUTH=T1.DATA_AUTH "
					+ " LEFT JOIN T_WMS_STOCK_INFO T3 ON T3.ITEM_CODE_ID=T2.ITEM_ID  AND T2.DATA_AUTH =T3.DATA_AUTH "
					+ "LEFT JOIN T_CO_SUPPLIER T4 ON T3.SUPPLIER_ID=T4.ID AND T3.DATA_AUTH=T4.DATA_AUTH "
					+ "LEFT JOIN T_CO_CUSTOMER T5 ON T3.CUST_ID=T5.ID AND T3.DATA_AUTH=T5.DATA_AUTH "
					+ "LEFT JOIN T_WMS_AREA T6 ON T3.WH_ID=T6.ID "
					+ "LEFT JOIN T_WMS_AREA T7 ON T3.DISTRICT_ID=T7.ID "
					+ "LEFT JOIN T_WMS_AREA T8 ON T3.STORAGE_ID=T8.ID "
					+ "WHERE  T3.ITEM_SN IS NOT NULL  \r\n" + 
					"AND NOT EXISTS(\r\n" + 
					"	SELECT TI.ITEM_SN FROM T_QM_RECHECK_DETAIL TI  LEFT JOIN T_QM_RECHECK_DOC TT  ON TI.DOC_ID =TT.ID \r\n" + 
					"	LEFT JOIN T_QM_INSPECT_INFO TR ON TT.TEST_DOC=TR.DOC_NO AND TT.DATA_AUTH=TR.DATA_AUTH \r\n" + 
					"	WHERE TR.STATUS NOT IN ('6','5') AND TI.ITEM_SN = T3.ITEM_SN\r\n" + 
					")"
					+ " AND T3.STATUS='2'  AND T1.DATA_AUTH=:dataAuth   AND T2.ITEM_ID=:itemId  ";
			if (StrKit.isNotBlank(recheckItemVo.getBegintime())) {
				sql += " and (COALESCE(t3.inspect_time,t3.instock_time)+ (T1.CYCLE || ' day')::interval ) >=  to_date( :begintime,'yyyy-mm-dd hh24:mi:ss') ";
				sqlParaMap.put("begintime", recheckItemVo.getBegintime());
			}
			if (StrKit.isNotBlank(recheckItemVo.getEndtime())) {
				sql += " and (COALESCE(t3.inspect_time,t3.instock_time)+ (T1.CYCLE || ' day')::interval ) <=  to_date( :endtime,'yyyy-mm-dd hh24:mi:ss') ";
				sqlParaMap.put("endtime", recheckItemVo.getEndtime());
			}
			if (StrKit.isNotBlank(recheckItemVo.getWhId())) {
				sql += " and t3.wh_Id=:whId ";
				sqlParaMap.put("whId", recheckItemVo.getWhId());
			}
			if (StrKit.isNotBlank(recheckItemVo.getCustId())) {
				sql += " and t3.cust_id=:custId ";
				sqlParaMap.put("custId", recheckItemVo.getCustId());
			}
			if (StrKit.isNotBlank(recheckItemVo.getItemSn())) {
				sql += "and t3.item_sn like '%" + recheckItemVo.getItemSn() + "%'";
				sqlParaMap.put("itemSn", recheckItemVo.getItemSn());
			}
			if (StrKit.isNotBlank(recheckItemVo.getItemLot())) {
				sql += "and t3.item_lot like '%" + recheckItemVo.getItemLot() + "%'";
				sqlParaMap.put("lot", recheckItemVo.getItemLot());
			}
			if (StrKit.isNotBlank(recheckItemVo.getSupplierId())) {
				sql += "and t3.supplier_id =:supplierId ";
				sqlParaMap.put("supplierId", recheckItemVo.getSupplierId());
			}
			// 勾选超期
			if ("Y".equals(recheckItemVo.getIsOver())) {
				sql += " and COALESCE(t3.inspect_time,t3.instock_time)+(T1.CYCLE || ' day')::interval < NOW()";
			} else {
				sql += " and COALESCE(t3.inspect_time,t3.instock_time)+(T1.CYCLE || ' day')::interval >= NOW()";
			}
			sqlParaMap.put("itemId", recheckItemVo.getItemId());
			sqlParaMap.put("dataAuth", dataAuthor);
			PagingResult<Map<String, Object>> pagingResult = new PagingResult<Map<String, Object>>();
			pagingResult = ServiceFacade.getDaoSupport().pageForMapList(sql, pager, sqlParaMap);
			List<Map<String,Object>> list = pagingResult.getItems();
			
			for (int i = 0; i < list.size(); i++) {
				Map<String, Object> map = list.get(i);
				Map<String, Object> resultMap = new HashMap<>();
				Set<String> keySet = map.keySet();
				for (String key : keySet) {
					String newKey = key.toUpperCase();
					resultMap.put(newKey, map.get(key));
				}
				list.set(i, resultMap);
			}
			
			return pagingResult;
		}else {
			Map<String, Object> sqlParaMap = new HashMap(16);
			String sql = "SELECT DISTINCT T3.ID,T3.ITEM_SN,T3.ITEM_QTY, "
					+ " T3.WH_ID,T3.DISTRICT_ID,T3.STORAGE_ID,T3.ITEM_LOT,"
					+ " T3.IS_INSPECT,TT.ITEM_CODE,TT.ITEM_NAME,TT.ITEM_SPEC,T3.QC_STATUS, T1.CYCLE,"
					+ " TO_CHAR( COALESCE(T3.INSPECT_TIME,T3.INSTOCK_TIME)+T1.CYCLE,'YYYY-MM-DD HH24:MI:SS') AS INSPECTLIMIT ,"
					+ " T3.SUPPLIER_ID,T4.SUPPLIER_NAME ,T3.CUST_ID,T5.CUSTOMER , "
					+ " TO_CHAR( T3.INSPECT_TIME,'YYYY-MM-DD HH24:MI:SS') AS INSPECT_TIME,"
					+ " TO_CHAR( T3.INSTOCK_TIME,'YYYY-MM-DD HH24:MI:SS') AS INSTOCK_TIME,"
					+ " T6.AREA_NAME AS WHNAME,T7.AREA_NAME AS DISTRICTNAME , T8.AREA_NAME AS STORAGENAME"
					+ ", CASE WHEN COALESCE(T3.INSPECT_TIME,T3.INSTOCK_TIME)+T1.CYCLE-SYSDATE>= 0 THEN '未超期' "
					+ "  WHEN  COALESCE(T3.INSPECT_TIME,T3.INSTOCK_TIME)+T1.CYCLE-SYSDATE< 0  THEN '超期'    END ISOVER "
					+ "  FROM T_WMS_RECHECK_SCHEME  T1 "
					+ " LEFT JOIN T_CO_ITEM_EXTEND T2 ON T1.ID=T2.RECHECK_ID AND T2.DATA_AUTH=T1.DATA_AUTH "
					+ " LEFT JOIN T_CO_ITEM TT ON TT.ID=T2.ITEM_ID AND T2.DATA_AUTH=T1.DATA_AUTH "
					+ " LEFT JOIN T_WMS_STOCK_INFO T3 ON T3.ITEM_CODE_ID=T2.ITEM_ID  AND T2.DATA_AUTH =T3.DATA_AUTH "
					+ "LEFT JOIN T_CO_SUPPLIER T4 ON T3.SUPPLIER_ID=T4.ID AND T3.DATA_AUTH=T4.DATA_AUTH "
					+ "LEFT JOIN T_CO_CUSTOMER T5 ON T3.CUST_ID=T5.ID AND T3.DATA_AUTH=T5.DATA_AUTH "
					+ "LEFT JOIN T_WMS_AREA T6 ON T3.WH_ID=T6.ID "
					+ "LEFT JOIN T_WMS_AREA T7 ON T3.DISTRICT_ID=T7.ID "
					+ "LEFT JOIN T_WMS_AREA T8 ON T3.STORAGE_ID=T8.ID "
					+ "WHERE  T3.ITEM_SN IS NOT NULL  \r\n" + 
					"AND NOT EXISTS(\r\n" + 
					"	SELECT TI.ITEM_SN FROM T_QM_RECHECK_DETAIL TI  LEFT JOIN T_QM_RECHECK_DOC TT  ON TI.DOC_ID =TT.ID \r\n" + 
					"	LEFT JOIN T_QM_INSPECT_INFO TR ON TT.TEST_DOC=TR.DOC_NO AND TT.DATA_AUTH=TR.DATA_AUTH \r\n" + 
					"	WHERE TR.STATUS NOT IN ('6','5') AND TI.ITEM_SN = T3.ITEM_SN\r\n" + 
					")"
					+ " AND T3.STATUS='2'  AND T1.DATA_AUTH=:dataAuth   AND T2.ITEM_ID=:itemId  ";
			if (StrKit.isNotBlank(recheckItemVo.getBegintime())) {
				sql += " and (COALESCE(t3.inspect_time,t3.instock_time)+ t1.cycle ) >=  to_date( :begintime,'yyyy-mm-dd hh24:mi:ss') ";
				sqlParaMap.put("begintime", recheckItemVo.getBegintime());
			}
			if (StrKit.isNotBlank(recheckItemVo.getEndtime())) {
				sql += " and (COALESCE(t3.inspect_time,t3.instock_time)+ t1.cycle ) <=  to_date( :endtime,'yyyy-mm-dd hh24:mi:ss') ";
				sqlParaMap.put("endtime", recheckItemVo.getEndtime());
			}
			if (StrKit.isNotBlank(recheckItemVo.getWhId())) {
				sql += " and t3.wh_Id=:whId ";
				sqlParaMap.put("whId", recheckItemVo.getWhId());
			}
			if (StrKit.isNotBlank(recheckItemVo.getCustId())) {
				sql += " and t3.cust_id=:custId ";
				sqlParaMap.put("custId", recheckItemVo.getCustId());
			}
			if (StrKit.isNotBlank(recheckItemVo.getItemSn())) {
				sql += "and t3.item_sn like '%" + recheckItemVo.getItemSn() + "%'";
				sqlParaMap.put("itemSn", recheckItemVo.getItemSn());
			}
			if (StrKit.isNotBlank(recheckItemVo.getItemLot())) {
				sql += "and t3.item_lot like '%" + recheckItemVo.getItemLot() + "%'";
				sqlParaMap.put("lot", recheckItemVo.getItemLot());
			}
			if (StrKit.isNotBlank(recheckItemVo.getSupplierId())) {
				sql += "and t3.supplier_id =:supplierId ";
				sqlParaMap.put("supplierId", recheckItemVo.getSupplierId());
			}
			// 勾选超期
			if ("Y".equals(recheckItemVo.getIsOver())) {
				sql += " and COALESCE(t3.inspect_time,t3.instock_time)+t1.cycle < sysdate";
			} else {
				sql += " and COALESCE(t3.inspect_time,t3.instock_time)+t1.cycle >= sysdate";
			}
			sqlParaMap.put("itemId", recheckItemVo.getItemId());
			sqlParaMap.put("dataAuth", dataAuthor);
			PagingResult<Map<String, Object>> pagingResult = new PagingResult<Map<String, Object>>();
			pagingResult = ServiceFacade.getDaoSupport().pageForMapList(sql, pager, sqlParaMap);
			return pagingResult;
		}
	}

	/**
	 * @Description: 执行生成检验批的存储过程
	 * @param @param dataAuth
	 * @param @param itemCode
	 * @param @param itemSn
	 * @param @param qty
	 * @param @param poDoc
	 * @param @param testStep
	 * @param @param whcode 参数
	 * @return void 返回类型
	 * @author chs
	 * @date 2022年10月25日
	 */
	public static Object[] saveBatch(String dataAuth, String itemCode, String itemId, String itemSn, String qty,
			String poDoc, String testStep, String whcode, String deptId, String loginName, String language) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Object> param = new ArrayList<Object>();
		param.add(testStep);
		param.add(deptId);
		param.add(itemCode);
		param.add(itemId);
		param.add(itemSn);
		param.add(qty);
		param.add(poDoc);
		param.add(loginName);
		param.add(dataAuth);
		param.add(whcode);
		param.add("3");
		//iqc检验groupid为空就行
		String groupId = "";
		param.add(groupId);
		param.add(language);
		logger.info("saveBatch入参={}", JsonKit.toJsonSilence(param));
		int[] outMap = new int[] { Types.VARCHAR, Types.VARCHAR };

		Object[] relist = daoSupport.executeProcedure("P_QM_SAVE_BATCH", param.toArray(), outMap);
		return relist;
	}

	/**
	 * @Description: 新增复检单
	 * @param @param recheckDoc 参数
	 * @return void 返回类型
	 * @author chs
	 * @date 2022年10月25日
	 */
	public static void saverecheckDoc(RecheckDoc recheckDoc) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		daoSupport.insert(recheckDoc);
	}

	/**
	 * @Description: 获取品质检验单ID
	 * @param dataAuth 组织机构
	 * @param docNo    品质检验单
	 * @return void 返回类型
	 * @author chs
	 * @date 2022年10月25日
	 */
	public static QmInspectInfo getInspectInfo(String docNo, String dataAuth) {
		Map<String, Object> map = new HashMap<String, Object>();
		String sql = " SELECT * FROM T_QM_INSPECT_INFO " + " WHERE 1=1 ";
		if (StrKit.isNotBlank(docNo)) {
			sql += " AND DOC_NO =:docNo";
			map.put("docNo", docNo);
		}
		if (StrKit.isNotBlank(dataAuth)) {
			sql += " AND DATA_AUTH =:dataAuth";
			map.put("dataAuth", dataAuth);
		}
		return ServiceFacade.getDaoSupport().queryForBean(sql, map, QmInspectInfo.class);
	}

	/**
	 * @Description: 删除检验母表信息
	 * @param @param string
	 * @param @param dataAuth
	 * @param @param iqcDoc 参数
	 * @return void 返回类型
	 * @author chs
	 * @date 2022年10月25日
	 */
	public static void delInspectParentInfoByItemSn(String itemSn, String dataAuth, String docNo) {
		// TODO Auto-generated method stub
		String delSql = "DELETE FROM T_QM_INSPECT_PARENT_INFO WHERE item_sn = ? and data_auth = ? and DOC_ID = ?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		daoSupport.executeSQL(delSql, new Object[] { itemSn, dataAuth, docNo });
	}

	/**
	 * @Description:检验母本表插入当前送检母本信息
	 * @param @param uuid1
	 * @param @param iqcDoc
	 * @param @param string
	 * @param @param string2
	 * @param @param dataAuth 参数
	 * @return void 返回类型
	 * @author chs
	 * @date 2022年10月25日
	 */
	public static void saveInspectParentInfo(String uuid1, String docId, String itemSn, BigDecimal itemsnqty,
			String dataAuth, Date createTime, String userId) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		QmInspectParentInfo qmInspectParentInfo = new QmInspectParentInfo();
		qmInspectParentInfo.setId(uuid1);
		qmInspectParentInfo.setCreateTime(createTime);
		qmInspectParentInfo.setCreateUser(userId);
		qmInspectParentInfo.setDocId(docId);
		qmInspectParentInfo.setItemSn(itemSn);
		qmInspectParentInfo.setItemQty(itemsnqty);
		qmInspectParentInfo.setTestStatus("2");
		qmInspectParentInfo.setDataAuth(dataAuth);
		daoSupport.insert(qmInspectParentInfo);
	}

	/**
	 * @Description: 新增复检单物料详情
	 * @param @param recheckDetail 参数
	 * @return void 返回类型
	 * @author chs
	 * @date 2022年10月25日
	 */
	public static void saveRecheckDocDetail(RecheckDetail recheckDetail) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		daoSupport.insert(recheckDetail);
	}

	/**
	 * @Description: 修改库存物料表中的物料SN状态
	 * @param @param string
	 * @param @param string2
	 * @param @param dataAuth 参数
	 * @return void 返回类型
	 * @author chs
	 * @date 2022年10月25日
	 */
	public static void editItemSn(String status, String itemsn, String dataAuth, String userId) {
		// TODO Auto-generated method stub
		String updateSql = "UPDATE T_WMS_STOCK_INFO SET STATUS = ? , EDIT_TIME = ? , EDIT_USER = ? WHERE ITEM_SN = ? AND DATA_AUTH = ?  ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Date editTime = DateKit.currentTime();
		daoSupport.executeSQL(updateSql, new Object[] { status, editTime, userId, itemsn, dataAuth });
	}

	/**
	 * @Description: 修改库存信息表
	 * @param @param dataAuth
	 * @param @param ids 参数
	 * @return void 返回类型
	 * @author chs
	 * @date 2022年10月28日
	 */
	public static void editStockForCancel(String dataAuth, String id) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<RecheckDetail> qWrapper = WrapperBuilder.create(RecheckDetail.class);
		qWrapper.eq(RecheckDetail::getDocId, id);
		List<RecheckDetail> queryForBeanList = daoSupport.queryForBeanList(qWrapper);
		List<Object[]> paramsList = new ArrayList<Object[]>(); 
		for (RecheckDetail recheckDetail : queryForBeanList) {
			List<Object> paramList = new ArrayList<Object>();
			paramList.add(recheckDetail.getQcStatus());
			paramList.add(recheckDetail.getIsInspect());
			paramList.add(recheckDetail.getItemSn());
			paramList.add(dataAuth);
			paramsList.add(paramList.toArray());
		}
		String updateSql = "UPDATE T_WMS_STOCK_INFO SET QC_STATUS=?,IS_INSPECT=? WHERE ITEM_SN = ? AND DATA_AUTH = ?";
		daoSupport.executeBatch(updateSql, paramsList);
	}

	/**
	 * @Description: 根据id获得库存复检单据
	 * @param @param  id
	 * @param @return 参数
	 * @return RecheckDoc 返回类型
	 * @author chs
	 * @date 2022年10月28日
	 */
	public static RecheckDoc getReckeckDoc(String id, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "SELECT * \r\n" + 
				"FROM T_QM_RECHECK_DOC WHERE ID = ? AND DATA_AUTH = ?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		RecheckDoc recheckDoc = daoSupport.queryForBean(sql, new Object[] { id, dataAuth }, RecheckDoc.class);
		return recheckDoc;
	}

	/**
	 * @Description: 获取复检单物料详情
	 * @param @param  dataAuth
	 * @param @param  string
	 * @param @return 参数
	 * @return List<Map> 返回类型
	 * @author chs
	 * @date 2022年10月28日
	 */
	public static List<Map<String, Object>> getRecheckItemSubList(String dataAuth, String docId) {
		// TODO Auto-generated method stub
		String sql = "select T1.WH_ID,T1.ID,T1.DOC_ID ,t5.area_name as WHNAME ,T3.AREA_NAME AS DISTRICTNAME , T4.AREA_NAME AS STORAGENAME, T1.ITEM_SN ,T1.ITEM_QTY ,T9.ITEM_CODE_ID ,T8.ITEM_NAME,T8.ITEM_SPEC,t1.out_user,t1.out_time,t1.in_user,t1.in_time   from T_QM_RECHECK_DETAIL t1 \r\n"
				+ "left join t_wms_area t3 on t1.DISTRICT_ID=t3.ID\r\n"
				+ "and t1.data_auth=t3.data_auth and t3.area_type='2' \r\n"
				+ "left join t_wms_area t4 on t1.STORAGE_ID=t4.ID\r\n"
				+ "and t1.data_auth=t4.data_auth and t4.area_type='3' \r\n"
				+ "left join t_wms_area t5 on t1.WH_ID=t5.ID\r\n"
				+ "and t1.data_auth=t5.data_auth and t5.area_type='1' \r\n"
				+ "LEFT JOIN  SY_USER  T6 ON T1.IN_USER= T6.ID AND T1.DATA_AUTH = T6.DATA_AUTH\r\n"
				+ "LEFT JOIN  SY_USER  T7 ON T1.OUT_USER= T7.ID AND T1.DATA_AUTH = T7.DATA_AUTH\r\n"
				+ "LEFT JOIN T_QM_RECHECK_DOC T9 ON T1.DOC_ID=T9.ID\r\n"
				+ "left join T_CO_ITEM  T8  ON T9.ITEM_CODE_ID=T8.id  AND T9.DATA_AUTH =T8.DATA_AUTH\r\n"
				+ "WHERE 1=1\r\n" + "AND T1.DOC_ID = ?    AND T1.DATA_AUTH = ? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql, new Object[] { docId, dataAuth });
		daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	/**
	 * @Description: 删除检验单
	 * @param @param string
	 * @param @param dataAuth 参数
	 * @return void 返回类型
	 * @author chs
	 * @date 2022年10月28日
	 */
	public static void delQmDoc(String docNo, String dataAuth) {
		// TODO Auto-generated method stub
		String delSql = "DELETE FROM T_QM_INSPECT_INFO WHERE DOC_NO = ? AND DATA_AUTH =? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		daoSupport.executeSQL(delSql, new Object[] { docNo, dataAuth });
	}

	/**
	 * @Description: 删除复检单 以及对应的详情表信息
	 * @param @param string
	 * @param @param dataAuth 参数
	 * @return void 返回类型
	 * @author chs
	 * @date 2022年10月28日
	 */
	public static void delRecheckDoc(String id, String dataAuth) {
		// TODO Auto-generated method stub
		String delRecheckDocSql = "DELETE FROM T_QM_RECHECK_DOC WHERE id = ? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		// 删除复检单
		daoSupport.executeSQL(delRecheckDocSql, new Object[] { id });

		String delRecheckDocDetailSql = "DELETE FROM T_QM_RECHECK_DETAIL WHERE DOC_ID = ? ";
		// 删除对详细表信息
		daoSupport.executeSQL(delRecheckDocDetailSql, new Object[] { id });
	}

	/**
	 * @Description: 修改检验单信息-状态--送检完成
	 * @param @param inspectinfo 参数
	 * @return void 返回类型
	 * @author chs
	 * @date 2022年10月28日
	 */
	public static void editInsStatusById(QmInspectInfo inspectinfo) {
		// TODO Auto-generated method stub
		String updateSql = "UPDATE T_QM_INSPECT_INFO SET EDIT_TIME = ?,EDIT_USER = ?,STATUS = ? WHERE  DOC_NO=?  AND DATA_AUTH=? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		daoSupport.executeSQL(updateSql, new Object[] { inspectinfo.getCreateTime(), inspectinfo.getCreateUser(),
				inspectinfo.getStatus(), inspectinfo.getDocNo(), inspectinfo.getDataAuth() });
	}

	/**
	 * @Description: 二次送检-修改库存信息表
	 * @param @param userId
	 * @param @param string
	 * @param @param string2
	 * @param @param dataAuth
	 * @param @param id 参数
	 * @return void 返回类型
	 * @author chs
	 * @date 2022年10月28日
	 */
	public static void updateStockForSecond(String userId, String qcStatus, String isInspect, String auth,
			String docId) {
		// TODO Auto-generated method stub
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			String updSql = " UPDATE T_WMS_STOCK_INFO " + " SET EDIT_USER = ?,EDIT_TIME =now(),QC_STATUS=?,IS_INSPECT=?"
					+ " WHERE DATA_AUTH=? " + " AND ITEM_SN IN ( " + " SELECT ITEM_SN "
					+ " FROM T_QM_INSPECT_PARENT_INFO T " + " WHERE T.DOC_ID = ? AND DATA_AUTH=? " + " ) ";
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			daoSupport.executeSQL(updSql, new Object[] { userId, qcStatus, isInspect, auth, docId, auth });
		}else {
			String updSql = " UPDATE T_WMS_STOCK_INFO " + " SET EDIT_USER = ?,EDIT_TIME =SYSDATE,QC_STATUS=?,IS_INSPECT=?"
					+ " WHERE DATA_AUTH=? " + " AND ITEM_SN IN ( " + " SELECT ITEM_SN "
					+ " FROM T_QM_INSPECT_PARENT_INFO T " + " WHERE T.DOC_ID = ? AND DATA_AUTH=? " + " ) ";
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			daoSupport.executeSQL(updSql, new Object[] { userId, qcStatus, isInspect, auth, docId, auth });
		}
	}

	/**
	 * @Description: 获复检单信息
	 * @param @param  id
	 * @param @return 参数
	 * @return List<Map> 返回类型
	 * @author chs
	 * @date 2022年10月31日
	 */
	public static List<Map> getRecheckInfo(String id) {
		// TODO Auto-generated method stub
		Map map = new HashMap(16);
		String sql = "select  T2.STATUS    from T_QM_RECHECK_DOC T1 "
				+ " LEFT JOIN T_QM_INSPECT_INFO T2 ON T1.TEST_DOC=T2.DOC_NO AND T1.DATA_AUTH=T2.DATA_AUTH"
				+ "  WHERE  T1.ID= :dataId ";
		map.put("dataId", id);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map> resultList = daoSupport.queryForMapList(sql, map);
		return resultList;
	}

	/**
	 * @Description: 获取复检详细的id
	 * @param @param  id
	 * @param @return 参数
	 * @return ArrayList<String> 返回类型
	 * @author chs
	 * @date 2022年10月31日
	 */
	public static ArrayList<String> getOldIds(String id) {
		// TODO Auto-generated method stub
		String selectSql = "SELECT id FROM T_QM_RECHECK_DETAIL WHERE DOC_ID = ?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		ArrayList<String> ids = daoSupport.queryForObject(selectSql, new Object[] { id }, ArrayList.class);
		return ids;
	}

	/**
	 * @Description:获取需要修改的sn
	 * @param @param  delIds
	 * @param @return 参数
	 * @return ArrayList<String> 返回类型
	 * @author chs
	 * @date 2022年10月31日
	 */
	public static List<Map<String, Object>> getItemSn(ArrayList<String> delIds) {
		// TODO Auto-generated method stub
		Map<String, Object> paramMap = new HashMap<String, Object>(16);
		String sql = "SELECT ITEM_SN FROM T_QM_RECHECK_DETAIL WHERE  ID  IN (";
		for (int i = 0; i < delIds.size(); i++) {
			sql += ":param" + i + ",";
			paramMap.put("param" + i, delIds.get(i));
		}
		sql = sql.substring(0, sql.length() - 1);
		sql += ")";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map<String, Object>> itemSn = daoSupport.queryForMapList(sql, paramMap);
		return itemSn;
	}

	/**
	 * @Description: 删除复检物料详情
	 * @param @param string
	 * @param @param dataAuth 参数
	 * @return void 返回类型
	 * @author chs
	 * @date 2022年10月31日
	 */
	public static void delRecheckItem(String delId, String dataAuth) {
		// TODO Auto-generated method stub
		String delSql = "DELETE FROM T_QM_RECHECK_DETAIL WHERE ID = ?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		daoSupport.executeSQL(delSql, new Object[] { delId });
	}

	/**
	 * @Description:获取复检详细的qtys
	 * @param @param  id
	 * @param @return 参数
	 * @return ArrayList<BigDecimal> 返回类型
	 * @author chs
	 * @date 2022年10月31日
	 */
	public static ArrayList<BigDecimal> getOldqtys(String id) {
		// TODO Auto-generated method stub
		String selectSql = "SELECT item_qty FROM T_QM_RECHECK_DETAIL WHERE DOC_ID = ?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		ArrayList<BigDecimal> qtys = daoSupport.queryForObject(selectSql, new Object[] { id }, ArrayList.class);
		return qtys;
	}

	/**
	 * @Description:修改
	 * @param @param recheckDoc 参数
	 * @return void 返回类型
	 * @author chs
	 * @date 2022年10月31日
	 */
	public static void editRecheckItem(RecheckDoc recheckDoc) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		daoSupport.update(recheckDoc);
	}

	/**
	 * @Description: 获得登录用户名
	 * @param @param  userId
	 * @param @return 参数
	 * @return String 返回类型
	 * @author chs
	 * @date 2022年11月15日
	 */
	public static String getLoginName(String userId) {
		// TODO Auto-generated method stub
		String sql = "  SELECT T.LOGIN_NAME\r\n" + "    FROM SY_USER T\r\n" + "   WHERE T.ID = ?";
		return ServiceFacade.getDaoSupport().queryForObject(sql, new Object[] { userId }, String.class);
	}

	/**
	 * @Description: 根据id获得物料料号
	 * @param @param  itemId
	 * @param @return 参数
	 * @return String 返回类型
	 * @author chs
	 * @date 2022年12月7日
	 */
	public static String getItemCode(String itemCodeId) {
		String sql = "select ITEM_CODE FROM T_CO_ITEM WHERE ID = ?";
		return ServiceFacade.getDaoSupport().queryForObject(sql, new Object[] { itemCodeId }, String.class);
	}
}
