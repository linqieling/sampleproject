package com.more.mes.base.wms.wmsstock;

import java.util.List;
import java.util.Map;

import com.more.buss.db.stockmateria.WmsStock;
import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.db.EnumDbType;

import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsStockStatis;

/**
 * @Title 库存查询公用类
 * @Description 库存查询公用类
 * @ClassName BussWmsStock
 */
public class BussWmsStock {

	/**
	 * @Description:判断单据号是否存在库存中
	 * @Param: dataAuth 组织机构
	 * @Param: docNum 单号
	 * @Return:
	 * @Author: tangweiqiang
	 * @date 2022-09-15 10:04:36
	 */
	public static Map<String, Object> getStockInfo(String dataAuth, String docNum) {
		// 修改库存信息表
		String hanSql = "SELECT COUNT(1) AS CNUM FROM T_WMS_STOCK_INFO T WHERE EXISTS ("
				+ "SELECT 1 FROM T_WMS_OUTSTOCK_ITEM T1 WHERE T1.DOC_NO = ? AND T1.DATA_AUTH=? "
				+ "AND T.ITEM_CODE = T1.ITEM_CODE AND T.OUT_DOC = ? AND T.DATA_AUTH=? ) ";
		Map<String, Object> map = ServiceFacade.getDaoSupport().queryForMap(hanSql,
				new Object[] { docNum, dataAuth, docNum, dataAuth });
		return map;
	}

	/**
	 * @Description:出库关结-修改库存状态(通过出库单号)
	 * @Param: dataAuth 组织机构
	 * @Param: itemId 物料id
	 * @Return:
	 * @Author: tangweiqiang
	 * @date 2022-09-15 10:04:36
	 */
	public static void updateSoctInfoStatus(String dataAuth, String itemId, String status) {
		// 修改库存信息表
		String sql = " update T_WMS_STOCK_INFO set STATUS=? " + " where  DATA_AUTH=? AND ITEM_SN IN ("
				+ " SELECT ITEM_SN FROM T_WMS_OUTSTOCK_DETAIL WHERE ITEM_ID=? AND DATA_AUTH=?) ";

		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] { status, dataAuth, itemId, dataAuth });
	}

	/**
	 * 
	 * @MethodName: updateSoctInfoStatus
	 * @Description: 出库关结-修改库存状态
	 * @author wangxiang
	 * @param docNo
	 * @param dataAuth
	 * @param status
	 * @param type     void
	 * @date 2022-10-18 03:20:44
	 */
	public static void updateSoctInfoStatus(String docNo, String dataAuth, String status, String type) {
		StringBuffer sb = new StringBuffer();
		sb.append(" UPDATE T_WMS_STOCK_INFO SET STATUS= ? ");
		sb.append(" WHERE  DATA_AUTH=? AND ITEM_SN IN ( ");
		sb.append(" SELECT ITEM_SN FROM T_WMS_OUTSTOCK_DETAIL WHERE DOC_NO=? AND DATA_AUTH=? ) ");
		ServiceFacade.getDaoSupport().executeSQL(sb.toString(), new Object[] { status, dataAuth, docNo, dataAuth });
	}

	/**
	 * @Description: 根据汇总信息选中行的物料料号获得明细信息对应的数据
	 * @param @param  itemCode
	 * @param @param  dataAuth
	 * @param @return 参数
	 * @return WmsStock 返回类型
	 * @author chs
	 * @date 2022年10月12日
	 */
	public static List<WmsStock> getWmsStockDetailsByitemCode(String itemCode, String dataAuth) {
		// TODO Auto-generated method stub
		String SelectSql = "SELECT   EDIT_USER, EDIT_TIME, DATA_AUTH, CUST_CODE, DISTRICT_CODE, INSPECT_TIME, "
				+ "INSTOCK_EMP, INSTOCK_TIME, INVALID_DATE, IN_DOC, IS_FREEZE, IS_INSPECT, IS_RETURN, IS_SCRAP, ITEM_CODE,"
				+ " ITEM_LOT, LIGHT_STATUS, ITEM_QTY, ITEM_SN, LIGHT_DOC, MANUFACTURER, MEMO, OUT_DOC, PACK_FIRST, PACK_FORTH, "
				+ "PACK_SECOND, PACK_THIRD, PRODUCT_DATE, QC_STATUS, STATUS, STORAGE_CODE, SUPPLIER_CODE, WH_CODE, CONSIGNOR FROM T_WMS_"
				+ "STOCK_INFO WHERE ITEM_CODE = ? AND DATA_AUTH=?";

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<WmsStock> wmsStocks = daoSupport.queryForBeanList(SelectSql, new Object[] { itemCode, dataAuth },
				WmsStock.class);
		return wmsStocks;
	}

	/**
	 * @Description: 切换到明细标签时查询详细表所有内容
	 * @param @param  dataAuth
	 * @param @return 参数
	 * @return List<WmsStock> 返回类型
	 * @author chs
	 * @date 2022年10月12日
	 */
	public static List<WmsStock> getWmsStockDetails(String dataAuth) {
		// TODO Auto-generated method stub
		String SelectSql = "SELECT   EDIT_USER, EDIT_TIME, DATA_AUTH, CUST_CODE, DISTRICT_CODE, INSPECT_TIME, "
				+ "INSTOCK_EMP, INSTOCK_TIME, INVALID_DATE, IN_DOC, IS_FREEZE, IS_INSPECT, IS_RETURN, IS_SCRAP, ITEM_CODE,"
				+ " ITEM_LOT, LIGHT_STATUS, ITEM_QTY, ITEM_SN, LIGHT_DOC, MANUFACTURER, MEMO, OUT_DOC, PACK_FIRST, PACK_FORTH, "
				+ "PACK_SECOND, PACK_THIRD, PRODUCT_DATE, QC_STATUS, STATUS, STORAGE_CODE, SUPPLIER_CODE, WH_CODE, CONSIGNOR FROM T_WMS_"
				+ "STOCK_INFO WHERE  DATA_AUTH=?";

		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<WmsStock> wmsStocks = daoSupport.queryForBeanList(SelectSql, new Object[] { dataAuth }, WmsStock.class);
		return wmsStocks;
	}

	/**
	 * 
	 * @MethodName: updateReceiveSoctInfoStatus
	 * @Description: 入库关结-修改库存状态(通过出入库单号)
	 * @author wangxiang
	 * @param docNo    入库单
	 * @param dataAuth 组织机构
	 * @param status   void
	 * @date 2022-10-18 02:37:58
	 */
	public static void updateReceiveSoctInfoStatus(String docId, String dataAuth, String status) {
		StringBuffer sb = new StringBuffer();
		sb.append(" UPDATE T_WMS_STOCK_INFO SET STATUS=? ");
		sb.append(" WHERE  DATA_AUTH=? AND ITEM_SN  IN ( ");
		sb.append(" SELECT ITEM_SN FROM T_WMS_RECEIVE_DETAIL WHERE RECEIVE_DOC_ID=? AND DATA_AUTH=?  )  ");
		ServiceFacade.getDaoSupport().executeSQL(sb.toString(), new Object[] { status, dataAuth, docId, dataAuth });
	}

	/**
	 * @Description:定期统计库存
	 * @Param:
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-11-3 wzy 创建方法
	 */
	public void stockStatis() {
		// 查询是否存在当天数据
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			String sql = "SELECT T.ID,T.ITEM_QTY,T.DATA_AUTH,T.ITEM_CODE from T_WMS_STOCK_STATIS T where to_date(to_char(T.CREATE_TIME,'yyyy-MM-dd'),'yyyy-MM-dd')=to_date(to_char(NOW(),'yyyy-MM-dd'),'yyyy-MM-dd')";
			List<WmsStockStatis> statisList = ServiceFacade.getDaoSupport().queryForBeanList(sql, WmsStockStatis.class);
			if (statisList != null && statisList.size() > 0) {
				// 更新
//				String updateSql = "UPDATE T_WMS_STOCK_STATIS A  set (A.ITEM_QTY,A.EDIT_TIME) = (\r\n"
//						+ "SELECT B.item_qty,NOW() FROM(\r\n"
//						+ "select t.data_auth, t.item_code_ID,SUM(t.item_qty) AS item_qty, \r\n"
//						+ "t.wh_ID from T_WMS_STOCK_INFO t WHERE t.status!='1' and t.status!='11' \r\n"
//						+ "GROUP BY  t.data_auth,t.item_code_ID,t.wh_ID) B WHERE A.DATA_AUTH=B.DATA_AUTH\r\n"
//						+ " AND A.item_code_ID =B.item_code_ID AND A.WH_CODE = B.WH_ID) WHERE to_date(to_char(A.STATIS_DATE,'yyyy-MM-dd'),'yyyy-MM-dd')=to_date(to_char(NOW(),'yyyy-MM-dd'),'yyyy-MM-dd')  ";
				// 王毅调整
				String updateSql = " UPDATE T_WMS_STOCK_STATIS A  \r\n" + "SET ITEM_QTY = (\r\n"
						+ "    SELECT B.item_qty\r\n" + "    FROM (\r\n" + "        SELECT t.data_auth, \r\n"
						+ "               t.item_code_ID,\r\n" + "               SUM(t.item_qty) AS item_qty, \r\n"
						+ "               t.wh_ID \r\n" + "        FROM T_WMS_STOCK_INFO t \r\n"
						+ "        WHERE t.status != '1' AND t.status != '11' \r\n"
						+ "        GROUP BY t.data_auth, t.item_code_ID, t.wh_ID\r\n" + "    ) B \r\n"
						+ "    WHERE A.DATA_AUTH = B.DATA_AUTH\r\n" + "      AND A.item_code_ID = B.item_code_ID\r\n"
						+ "      AND A.WH_CODE = B.WH_ID\r\n" + "),\r\n" + "EDIT_TIME = NOW()\r\n"
						+ "WHERE to_date(to_char(A.STATIS_DATE, 'yyyy-MM-dd'), 'yyyy-MM-dd') = to_date(to_char(NOW(), 'yyyy-MM-dd'), 'yyyy-MM-dd')";
			} else {
				// 查询出需要新增的数据
				String querySql = " select t.data_auth,\r\n"
						+ " t.ITEM_CODE_ID, t.item_code,SUM(t.item_qty) AS item_qty,\r\n"
						+ "  t.wh_ID from T_WMS_STOCK_INFO t WHERE t.status!='1' and t.status!='11'\r\n"
						+ "  GROUP BY  t.data_auth,t.item_code_ID,t.item_code,t.wh_ID";
				List<WmsStockInfo> resultList = ServiceFacade.getDaoSupport().queryForBeanList(querySql,
						WmsStockInfo.class);
				if (resultList != null && resultList.size() > 0) {
					for (WmsStockInfo stockInfo : resultList) {
						WmsStockStatis stockStatis = new WmsStockStatis();
						stockStatis.setId(IdKit.simpleUUID());
						stockStatis.setDataAuth(stockInfo.getDataAuth());
						stockStatis.setItemCode(stockInfo.getItemCode());
						stockStatis.setItemQty(stockInfo.getItemQty());
						stockStatis.setInitQty(stockInfo.getItemQty());
						stockStatis.setCreateTime(DateKit.currentTime());
						stockStatis.setStatisDate(DateKit.currentTime());
						stockStatis.setWhCode(stockInfo.getWhId());
						stockStatis.setItemCodeId(stockInfo.getItemCodeId());
						
						ServiceFacade.getDaoSupport().insert(stockStatis);
					}
				}
			}
		}else {
			String sql = "SELECT T.ID,T.ITEM_QTY,T.DATA_AUTH,T.ITEM_CODE from T_WMS_STOCK_STATIS T where to_date(to_char(T.CREATE_TIME,'yyyy-MM-dd'),'yyyy-MM-dd')=to_date(to_char(sysdate,'yyyy-MM-dd'),'yyyy-MM-dd')";
			List<WmsStockStatis> statisList = ServiceFacade.getDaoSupport().queryForBeanList(sql, WmsStockStatis.class);
			if (statisList != null && statisList.size() > 0) {
				// 更新
				String updateSql = "UPDATE T_WMS_STOCK_STATIS A  set (A.ITEM_QTY,A.EDIT_TIME) = (\r\n"
						+ "SELECT B.item_qty,sysdate FROM(\r\n"
						+ "select t.data_auth, t.item_code_ID,SUM(t.item_qty) AS item_qty, \r\n"
						+ "t.wh_ID from T_WMS_STOCK_INFO t WHERE t.status!='1' and t.status!='11' \r\n"
						+ "GROUP BY  t.data_auth,t.item_code_ID,t.wh_ID) B WHERE A.DATA_AUTH=B.DATA_AUTH\r\n"
						+ " AND A.item_code_ID =B.item_code_ID AND A.WH_CODE = B.WH_ID) WHERE to_date(to_char(A.STATIS_DATE,'yyyy-MM-dd'),'yyyy-MM-dd')=to_date(to_char(sysdate,'yyyy-MM-dd'),'yyyy-MM-dd')  ";
				ServiceFacade.getDaoSupport().executeSQL(updateSql);
			} else {
				// 查询出需要新增的数据
				String querySql = " select t.data_auth,\r\n"
						+ " t.ITEM_CODE_ID, t.item_code,SUM(t.item_qty) AS item_qty,\r\n"
						+ "  t.wh_ID from T_WMS_STOCK_INFO t WHERE t.status!='1' and t.status!='11'\r\n"
						+ "  GROUP BY  t.data_auth,t.item_code_ID,t.item_code,t.wh_ID";
				List<WmsStockInfo> resultList = ServiceFacade.getDaoSupport().queryForBeanList(querySql,
						WmsStockInfo.class);				
				if (resultList != null && resultList.size() > 0) {
					for (WmsStockInfo stockInfo : resultList) {
						WmsStockStatis stockStatis = new WmsStockStatis();
						stockStatis.setId(IdKit.simpleUUID());
						stockStatis.setDataAuth(stockInfo.getDataAuth());
						stockStatis.setItemCode(stockInfo.getItemCode());
						stockStatis.setItemQty(stockInfo.getItemQty());
						stockStatis.setInitQty(stockInfo.getItemQty());
						stockStatis.setCreateTime(DateKit.currentTime());
						stockStatis.setStatisDate(DateKit.currentTime());
						stockStatis.setWhCode(stockInfo.getWhId());
						stockStatis.setItemCodeId(stockInfo.getItemCodeId());
						ServiceFacade.getDaoSupport().insert(stockStatis);
					}
				}
			}
		}
	}

	/**
	 * @Description: 判断是否在库存中
	 * @Param: modelAction
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2020-9-3 wzy 创建方法 getCountItemInfo
	 */
	public static int getCountItemInfo(String itemSn, String dataAuth) {

		String sql = " SELECT 1   FROM T_WMS_STOCK_INFO  WHERE ITEM_SN =? AND DATA_AUTH = ?";
		int count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { itemSn, dataAuth });
		return count;
	}
	
	
	/**
	 * 
	 * @MethodName: getItemInfo
	 * @Description: 获取物料信息
	 * @author wangxiang
	 * @param itemSn
	 * @param dataAuth
	 * @return int
	 * @date 2023-04-19 15:15:50
	 */
	public static WmsStockInfo getItemInStockfo(String itemSn, String dataAuth) {

		String sql = " SELECT *   FROM T_WMS_STOCK_INFO  WHERE ITEM_SN =? AND DATA_AUTH = ?";
		WmsStockInfo stock = ServiceFacade.getDaoSupport().queryForBean(sql, new Object[] { itemSn, dataAuth },WmsStockInfo.class);
		return stock;
	}

	public static void editQcStatusrepair(String qcStatus, String status, String itemSn, String dataAuth,
			boolean isrecheck) {
		String sql = "";
		if (isrecheck) {
			sql = " UPDATE T_WMS_STOCK_INFO" + "	SET QC_STATUS=? ," + " STATUS=? "
					+ " WHERE ITEM_SN = ?  AND DATA_AUTH = ?";
			ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] { qcStatus, status, itemSn, dataAuth });
		} else {
			sql = " UPDATE T_WMS_STOCK_INFO" + "	SET QC_STATUS=? " + " WHERE ITEM_SN = ?  AND DATA_AUTH = ?";
			ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] { qcStatus, itemSn, dataAuth });
		}

	}

	/**
	 * @Description: 替换物料sn
	 * @Param: itemSn 物料SN
	 * @Param: replaceSn 替换物料SN
	 * @Param: dataAuth 组织机构
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2020-9-4 wzy 创建方法 editItemSn
	 * @ChangeLog: 2020-11-13 zqh 将物料料号也改成替代料物料
	 */
	public static void editItemSn(String itemSn, String replaceSn, String dataAuth, String itemCode) {

		String sql = " UPDATE T_WMS_STOCK_INFO 	SET ITEM_SN=?  ,ITEM_CODE = ?  WHERE ITEM_SN = ?  AND DATA_AUTH = ? ";
		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] { replaceSn, itemCode, itemSn, dataAuth });

	}

	/**
	 * @Description: 替换入库详情sn
	 * @Param: itemSn 物料SN
	 * @Param: replaceSn 替换物料SN
	 * @Param: dataAuth 组织机构
	 * @Return:
	 * @Author: zqh
	 * @ChangeLog: 2020-9-23 zqh 创建方法 editReceveDetail
	 */
	public static void editReceveDetail(String itemSn, String replaceSn, String dataAuth) {

		String sql = " UPDATE T_WMS_RECEIVE_DETAIL 	SET ITEM_SN= ?    WHERE ITEM_SN = ?  AND DATA_AUTH = ? ";
		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] { replaceSn, itemSn, dataAuth });

	}

	/**
	 * @Description: 替换物料sn信息
	 * @Param: itemSn 物料SN
	 * @Param: replaceSn 替换物料SN
	 * @Param: dataAuth 组织机构
	 * @Return:
	 * @Author: zqh
	 * @ChangeLog: 2020-9-23 zqh 创建方法 editItemSnInfo
	 */
	public static void editItemSnInfo(String itemSn, String replaceSn, String dataAuth) {

		String sql = " UPDATE T_CO_ITEM_SN_INFO 	SET ITEM_SN= ?   WHERE ITEM_SN = ?  AND DATA_AUTH = ? ";
		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] { replaceSn, itemSn, dataAuth });

	}
}
