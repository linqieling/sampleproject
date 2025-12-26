package com.more.mes.base.wms.outmateriel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.defaultmodule.configurationcenter.warehouse.warehouseinformation.model.entity.WmsBackupMatCmd;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;

/**
 * 
 * @ClassName: BussOutMateriel
 * @Description: 生产领料操作类
 * @author tangweiqiang
 * @date 2022-09-15 10:04:36
 */
public class BussOutMateriel {

	private static final Logger LOGGER = LoggerFactory.getLogger(BussOutMateriel.class);

	/**
	 * 
	 * @MethodName: addOutMaterielDoc
	 * @Description: 添加生产领料单
	 * @author tangweiqiang
	 * @param receiveItemList
	 * @date 2022-09-15 10:04:36
	 */
	public static void addOutMaterielDoc(WmsOutstockDoc doc, List<WmsOutstockItem> outStockItemList) {
		ServiceFacade.getDaoSupport().insert(doc);
		if (outStockItemList != null && outStockItemList.size() > 0) {
			ServiceFacade.getDaoSupport().insert(outStockItemList.toArray());
		}
	}

	/**
	 * 
	 * @MethodName: editOutMaterielDoc
	 * @Description: 修改生产领料单
	 * @author tangweiqiang
	 * @param receiveItemList
	 * @date 2022-09-15 10:04:36
	 */
	public static void editOutMaterielDoc(WmsOutstockDoc doc, List<WmsOutstockItem> outStockItemList,
			List<WmsOutstockItem> insertOutStockItemList) {
		ServiceFacade.getDaoSupport().update(doc);
		if (outStockItemList != null && outStockItemList.size() > 0) {

			ServiceFacade.getDaoSupport().update(outStockItemList.toArray());
		}
		if (insertOutStockItemList != null && insertOutStockItemList.size() > 0) {
			ServiceFacade.getDaoSupport().insert(insertOutStockItemList.toArray());
		}
	}

	/**
	 * 
	 * @MethodName: delOutMaterielDoc
	 * @Description: 删除生产领料单
	 * @author tangweiqiang
	 * @param receiveItemList
	 * @date 2022-09-15 10:04:36
	 */
	public static void delOutMaterielDoc(WmsOutstockDoc doc) {
		ServiceFacade.getDaoSupport().delete(doc);
		String sql = " DELETE FROM T_WMS_OUTSTOCK_ITEM WHERE OUTSTOCK_DOC_ID = ? ";
		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] { doc.getId() });

	}

	public static long checkOriginalDoc(String docNo, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WmsOutstockItem> qWrapper = WrapperBuilder.create(WmsOutstockItem.class);
		qWrapper.like(WmsOutstockItem::getOriginalDoc, docNo).eq(WmsOutstockItem::getDataAuth, dataAuth);
		return daoSupport.count(qWrapper);

	}
	/**
	 * @Description: 获取出库物料id
	 * @param docNum   单号,
	 * @param dataAuth 组织机构
	 * @return List 获取数据
	 * @Author: tangweiqiang
	 * @date 2022-09-15 10:04:36
	 */
	public static List<Map<String, Object>> getOutstockItemId(String outstockDocId) {
		String sql = "SELECT ID FROM T_WMS_OUTSTOCK_ITEM WHERE OUTSTOCK_DOC_ID = ?  ";
		List<Map<String, Object>> docList = ServiceFacade.getDaoSupport().queryForMapList(sql,
				new Object[] { outstockDocId });
		return docList;

	}

	/**
	 * @Description: 获取出库物料id
	 * @param id id,
	 * @return List 获取数据
	 * @Author: tangweiqiang
	 * @date 2022-09-15 10:04:36
	 */
	public static List<Map<String, Object>> getOutstockItemDoc(String id) {
		// 根据id获取单据号
		String sql = "SELECT T.DOC_NO,T.DATA_AUTH FROM T_WMS_OUTSTOCK_ITEM T WHERE T.ID = ?";
		List<Map<String, Object>> docList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { id });
		return docList;

	}

	/**
	 * @Description: 获取单据状态
	 * @param DocNo    单号,
	 * @param dataAuth 组织结构
	 * @return List 获取数据
	 * @Author: tangweiqiang
	 * @date 2022-09-15 10:04:36
	 */
	public static List<Map<String, Object>> getOutDocStatus(String docNo, String dataAuth) {

		// 获取单据状态
		String sql = " SELECT T.DOC_STATUS FROM T_WMS_OUTSTOCK_DOC T WHERE T.DOC_NO = ? AND T.DATA_AUTH=?  ";
		List<Map<String, Object>> docList = ServiceFacade.getDaoSupport().queryForMapList(sql,
				new Object[] { docNo, dataAuth });
		return docList;

	}

	/**
	 * @Description: 获取单据类型
	 * @param DocNo    单号,
	 * @param dataAuth 组织结构
	 * @return List 获取数据
	 * @Author: tangweiqiang
	 * @date 2022-09-15 10:04:36
	 */
	public static List<Map<String, Object>> getOutDocType(String DocNo, String dataAuth) {

		// 获取单据信息
		String querySql = "SELECT T.DISPATCH_SN,T.DOC_TYPE FROM T_WMS_OUTSTOCK_DOC T WHERE T.DOC_NO = ? AND T.DATA_AUTH=?";
		List<Map<String, Object>> docList = ServiceFacade.getDaoSupport().queryForMapList(querySql,
				new Object[] { DocNo, dataAuth });
		return docList;

	}

	/**
	 * @Description: 出库单关结
	 * @param OtherOutStockDoc 出库单单实体
	 * @return void
	 * @Author: tangweiqiang
	 * @date 2022-09-15 10:04:36
	 */
	public static void finishOtherDoc(String docNo, String dataAuth, String userId) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String updateSql = "UPDATE  T_WMS_OUTSTOCK_DOC SET  CLOSE_TIME= ?,DOC_STATUS = ?,CLOSE_EMP = ?,EDIT_TIME= ? ,EDIT_USER = ?  WHERE DOC_NO=? AND DATA_AUTH=? ";
		daoSupport.executeSQL(updateSql,
				new Object[] { DateKit.currentTime(), "3", userId, DateKit.currentTime(), userId, docNo, dataAuth });
	}

	/**
	 * @Description: 出库单关结
	 * @param OtherOutStockDoc 出库单单实体
	 * @return void
	 * @Author: tangweiqiang
	 * @date 2022-09-15 10:04:36
	 */
	public static void closeOutstockItem(String docNo, String dataAuth, String userId) {
		// 2024/09/30 lj #39628 增加关结时间和关结人，增加修改条件STATUS != '3' 
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String updateSql = "UPDATE  T_WMS_OUTSTOCK_ITEM SET  STATUS = ?,EDIT_TIME= ? ,EDIT_USER = ?, CLOSE_TIME= ?, CLOSE_USER = ?  WHERE DOC_NO=? AND DATA_AUTH=? AND STATUS != '3'";
		daoSupport.executeSQL(updateSql, new Object[] { "3", DateKit.currentTime(), userId, DateKit.currentTime(), userId, docNo, dataAuth });
	}

	public static String light(String dataAuth, String docNo, String whCode, String storageSn, String sn, String mark,
			String itemCode, String lot, String customer, String itemCodeId, String loginName, String mLang) {
		// TODO Auto-generated method stub
//		IWrapper<WmsArea> wrapper = WrapperBuilder.create(WmsArea.class).eq(WmsArea::getAreaSn, storageSn);
//		WmsArea wmsArea = ServiceFacade.getDaoSupport().queryForBean(wrapper);
//		
		Map<String, Object> inArgIndexValueMap = new HashMap<String, Object>();
		inArgIndexValueMap.put("M_DATA_AUTH", dataAuth);
		inArgIndexValueMap.put("M_DOC_NO", docNo);
		inArgIndexValueMap.put("M_WH_ID", whCode);
		inArgIndexValueMap.put("M_STORAGE_ID", storageSn);
		inArgIndexValueMap.put("M_SN", sn);
		inArgIndexValueMap.put("M_ITEM_CODE", itemCode);
		inArgIndexValueMap.put("M_ITEM_CODE_ID", itemCodeId);
		inArgIndexValueMap.put("M_LOT", lot);
		inArgIndexValueMap.put("M_CUSTOMER", customer);
		inArgIndexValueMap.put("M_MARK", mark);
		inArgIndexValueMap.put("M_EMP", loginName);
		inArgIndexValueMap.put("M_LANG", mLang);
		LOGGER.error("P_W_STOCK_LIGHT-M_DATA_AUTH: {}", dataAuth);
		LOGGER.error("P_W_STOCK_LIGHT-M_DOC_NO: {}", docNo);
		LOGGER.error("P_W_STOCK_LIGHT-M_WH_ID: {}", whCode);
		LOGGER.error("P_W_STOCK_LIGHT-M_STORAGE_ID: {}", storageSn);
		LOGGER.error("P_W_STOCK_LIGHT-M_SN: {}", sn);
		LOGGER.error("P_W_STOCK_LIGHT-M_ITEM_CODE: {}", itemCode);
		LOGGER.error("P_W_STOCK_LIGHT-M_ITEM_CODE_ID: {}", itemCodeId);
		LOGGER.error("P_W_STOCK_LIGHT-M_LOT: {}", lot);
		LOGGER.error("P_W_STOCK_LIGHT-M_CUSTOMER: {}", customer);
		LOGGER.error("P_W_STOCK_LIGHT-M_MARK: {}", mark);
		LOGGER.error("P_W_STOCK_LIGHT-M_EMP: {}", loginName);
		LOGGER.error("P_W_STOCK_LIGHT-M_LANG: {}", mLang);

		Map<String, Object> result = ServiceFacade.getDaoSupport().executeProcedure("P_W_STOCK_LIGHT",
				inArgIndexValueMap);
		return StrKit.toString(result.get("RES"));
	}

	public static List<WmsBackupMatCmd> getcmdList(String docNo, String dataAuth) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WmsBackupMatCmd> qWrapper = WrapperBuilder.create(WmsBackupMatCmd.class);
		qWrapper.eq(WmsBackupMatCmd::getDocNum, docNo).eq(WmsBackupMatCmd::getDataAuth, dataAuth);
		return daoSupport.queryForBeanList(qWrapper);
	}

	public static CoItem getCoItem(String itemId) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<CoItem> qWrapper = WrapperBuilder.create(CoItem.class);
		qWrapper.eq(CoItem::getId, itemId);
		return daoSupport.queryForBean(qWrapper);
	}

	/**
	 * @Description: 修改出库物料信息
	 * @param outstockItem 出库单物料实体
	 * @return void
	 * @Author: wzy
	 * @ChangeLog: 2020-4-29 wzy 创建方法
	 */
	public static void updateLightFlag(String dataAuth, String docNo, String docType, String lightFlag, String userId) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String updateSql = "UPDATE  T_WMS_OUTSTOCK_DOC SET  EDIT_TIME= ? ,EDIT_USER = ?,LIGHT_FLAG=? "
				+ " WHERE DOC_NO=? AND DATA_AUTH=? AND DOC_TYPE=? ";
		daoSupport.executeSQL(updateSql,
				new Object[] { DateKit.currentTime(), userId, lightFlag, docNo, dataAuth, docType });
	}

	/**
	 * @Description: 校验单据是否亮灯
	 * @param DocNo    单号,
	 * @param dataAuth 组织结构
	 * @return int
	 * @Author: tangweiqiang
	 * @date 2022-09-15 10:04:36
	 */
	public static int isDocLight(String DocNo, String dataAuth) {

		// 获取单据信息
		String querySql = "SELECT COUNT(1) FROM T_WMS_MID_LIGHT_INFO T WHERE T.DOC_NO=? AND T.DATA_AUTH=?";
		return ServiceFacade.getDaoSupport().queryForInt(querySql, new Object[] { DocNo, dataAuth });

	}



}
