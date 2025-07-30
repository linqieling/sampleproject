package moredev.wmsinfo.purchasemanagement.dao;

import com.more.buss.db.doctype.WmsDocDispatchType;
import com.more.buss.db.doctype.WmsDocType;
import com.more.buss.db.supcusinfo.CoSupplier;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.TransactionSupport;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.util.db.DBUtil;
import com.more.mes.util.db.EnumDbType;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import moredev.supplychain.scmlog.model.vo.PoDetailInfoVo;
import moredev.supplychain.scmlog.model.vo.PoDocInfoVo;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrder;
import moredev.wmsinfo.purchasemanagement.model.entity.PurchaseOrderDetail;
import moredev.wmsinfo.purchasemanagement.model.vo.PurchaseOrderDetailVo;
import moredev.wmsinfo.purchasemanagement.model.vo.PurchaseOrderVo;

import java.math.BigDecimal;
import java.util.*;

/**
 * 
 * @ClassName: BussPurchase
 * @Description: 采购管理数据操作类
 * @author wangxiang
 * @date 2022-08-30 03:40:24
 */
public class BussPurchase {

	//开立
	public static final	String DOC_STATUS_OPEN = "1";
	//操作中
	public static final	String DOC_STATUS_OPERATION = "2";
	//关结
	public static final	String DOC_STATUS_CLOSE = "3";

	/**
	 *
	 * @MethodName: isExistPoDoc
	 * @Description: 采购单号是否存在判断
	 * @author wangxiang
	 * @param poDoc
	 * @param dataAuth
	 * @return boolean
	 * @date 2022-09-01 04:04:20
	 */
	public static boolean isExistPoDoc(String poDoc,String dataAuth) {
		int n = ServiceFacade.getDaoSupport().queryForInt("SELECT COUNT(1) FROM T_WMS_PO_INFO WHERE DATA_AUTH = ? AND PO_DOC =?", dataAuth,poDoc);
		if(n == 0 ) {
			return false;
		}else {
			return true;
		}
	}

	/**
	 *
	 * @MethodName: insertPurchase
	 * @Description:新增采购单
	 * @author wangxiang
	 * @param detailList
	 * @return int
	 * @date 2022-09-01 04:19:03
	 */
	public static void insertPurchase(PurchaseOrder order,List<PurchaseOrderDetail> detailList) {
		TransactionSupport transactionSupport = ServiceFacade.getTransactionSupport();
		JdbcTransactionDefinition definition = transactionSupport.getTransactionDefinition();
		// 配置事务隔离级别为：可重复读
		// definition.setIsolationLevel(IsolationLevel.SERIALIZABLE);
		// 配置事务传播行为：总是开启新事务
		definition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);

		JdbcTransactionManager transactionManager = transactionSupport.getTransactionManager();
		// 这里开启事务，使用上面创建的事务定义
		JdbcTransactionStatus status = null;
		try {
		 	ServiceFacade.getDaoSupport().insert(order);
		 	ServiceFacade.getDaoSupport().insert(detailList.toArray());
			transactionManager.commit(status);
		} catch (Throwable e) {
			// 请注意catch一定要捕获Throwable，而不是Exception或者其子类
			transactionManager.rollback(status);
		}
	}

	/**
	 *
	 * @MethodName: queryPoInfoById
	 * @Description: 获取采购单详情
	 * @author wangxiang
	 * @param poId
	 * @return PurchaseOrder
	 * @date 2022-09-05 02:00:28
	 */
	public static PurchaseOrderVo queryPoInfoById(String poId) {

		//采购单数据
		PurchaseOrderVo order = ServiceFacade.getDaoSupport().queryForBean("SELECT T.*,T1.SUPPLIER_NAME FROM T_WMS_PO_INFO T LEFT JOIN T_CO_SUPPLIER T1 ON T.SUPPLIER_ID= T1.ID AND T.DATA_AUTH= T1.DATA_AUTH WHERE T.ID= ? ", new Object[] {poId}, PurchaseOrderVo.class);
		//明细数据
		List<PurchaseOrderDetailVo> detailList = ServiceFacade.getDaoSupport().queryForBeanList("SELECT T.*,T1.ITEM_CODE,T1.ITEM_NAME,T1.ITEM_SPEC,t.ITEM_CODE_ID AS CO_ITEM_ID FROM T_WMS_PO_DETAIL T LEFT JOIN T_CO_ITEM T1 ON T.ITEM_CODE_ID = T1.ID  WHERE T.PO_ID = ? ORDER BY ITEM_SEQ ASC  ",new Object[] {poId}, PurchaseOrderDetailVo.class);
		//获取下达数据
		for (int i = 0; i < detailList.size(); i++) {

			Map<String, Object> alreadyMap = ServiceFacade.getDaoSupport().queryForMap(
					"SELECT COALESCE(SUM(T.PLAN_QTY),0) AS ALREADY_NUM FROM T_WMS_RECEIVE_ITEM T WHERE PO_DETAIL_ID = ?",
					detailList.get(i).getId());

			detailList.get(i).setAlreadyNum(new BigDecimal(StrKit.toString(alreadyMap.get("ALREADY_NUM"))));
			detailList.get(i).setReadyNum(detailList.get(i).getPlanNum().subtract(detailList.get(i).getAlreadyNum()));
		}

		order.setDetailList(detailList);

		return order;
	}


	/**
	 *
	 * @MethodName: queryWmsArea
	 * @Description: 获取仓库数据
	 * @author wangxiang
	 * @param dataAuth 组织机构
	 * @param badflag 是否不良品仓标志
	 * @return List<WmsArea>
	 * @date 2022-09-05 04:36:33
	 */
	public static List<WmsArea> queryWmsArea(String dataAuth,String badflag){

		List<WmsArea> list = ServiceFacade.getDaoSupport().queryForBeanList(" SELECT * FROM  T_WMS_AREA WHERE DATA_AUTH =? AND AREA_TYPE ='1' AND CODE =? ", new Object[] {dataAuth,badflag}, WmsArea.class);

		return list;
	}

	/**
	 *
	 * @MethodName: updateForDoReceive
	 * @Description: 更新采购单（计划下达）
	 * @author wangxiang
	 * @param poInfo
	 * @return int
	 * @date 2022-09-06 04:37:53
	 */
	public static void updateForDoReceive(PurchaseOrder poInfo) {
		//更新非空字段
		ServiceFacade.getDaoSupport().update(poInfo);

	}

	/**
	 *
	 * @MethodName: queryDocDispatchTypeList
	 * @Description: 获取当前组织机构的收发类型列表
	 * @author wangxiang
	 * @param dataAuth
	 * @return List<WmsDocDispatchType>
	 * @date 2022-09-15 04:02:20
	 */
	public static List<WmsDocDispatchType> queryDocDispatchTypeList(String dataAuth) {

		List<WmsDocDispatchType> list = ServiceFacade.getDaoSupport().queryForBeanList(" SELECT * FROM  T_WMS_DOC_DISPATCH_TYPE WHERE DATA_AUTH =? ", new Object[] {dataAuth}, WmsDocDispatchType.class);

		return list;
	}

	/**
	 *
	 * @MethodName: isMeetDelCondition
	 * @Description: 判断采购单是否满足删除条件
	 * @author wangxiang
	 * @param id
	 * @return boolean
	 * @date 2022-09-16 10:17:53
	 */
	public static boolean isMeetDelCondition(String id) {

		PurchaseOrder order =  ServiceFacade.getDaoSupport().queryForBean("SELECT * FROM T_WMS_PO_INFO WHERE ID = ? ",new Object[] {id}, PurchaseOrder.class);
		//状态满足开立状态
		if(DOC_STATUS_OPEN.equals(order.getStatus())) {
			return true;
		}
		return false;
	}

	/**
	 *
	 * @MethodName: isMeetEditCondition
	 * @Description: 判断采购单是否满足修改条件
	 * @author wangxiang
	 * @param id
	 * @return boolean
	 * @date 2022-09-16 10:17:53
	 */
	public static boolean isMeetEditCondition(String id) {

		PurchaseOrder order =  ServiceFacade.getDaoSupport().queryForBean("SELECT * FROM T_WMS_PO_INFO WHERE ID = ? ",new Object[] {id}, PurchaseOrder.class);
		//状态满足开立状态
		if(DOC_STATUS_OPEN.equals(order.getStatus())) {
			return true;
		}
		return false;
	}

	/**
	 *
	 * @MethodName: isMeetEditCondition
	 * @Description: 判断采购单是否满足关结条件
	 * @author wangxiang
	 * @param id
	 * @return boolean
	 * @date 2022-09-16 10:17:53
	 */
	public  static boolean isMeetCloseCondition(String id) {

		PurchaseOrder order =  ServiceFacade.getDaoSupport().queryForBean("SELECT * FROM T_WMS_PO_INFO WHERE ID = ? ",new Object[] {id}, PurchaseOrder.class);
		//状态满足开立状态
		if(DOC_STATUS_OPERATION.equals(order.getStatus())) {
			return true;
		}
		return false;
	}

	/**
	 *
	 * @MethodName: closePurchaseOrder
	 * @Description: 关结采购单
	 * @author wangxiang
	 * @param id void
	 * @param closeMan
	 * @param closeTime
	 * @date 2022-10-08 04:13:58
	 */
	public static void closePurchaseOrder(String id, String closeMan, Date closeTime) {
		PurchaseOrder po = new PurchaseOrder();
		po.setId(id);
		po.setStatus("3");
		po.setCloseMan(closeMan);
		po.setCloseTime(closeTime);
		ServiceFacade.getDaoSupport().update(po);
//		ServiceFacade.getDaoSupport().executeSQL(" UPDATE T_WMS_PO_INFO SET STATUS='3' WHERE ID = ? ", new Object[] {id});
	}

	/**
	 *
	 * @ClassName: 采购订单接口信息
	 * @Description: 采购订单接口信息
	 * @author wzy
	 * @date 2022-11-07
	 */
	public static Map<String, Object> checkCustInfoByInterface(List<PurchaseOrderVo> purchaseOrderVoList) {
		Map<String, Object> resMap = new HashMap<String, Object>(6);
		List<Object> resList = new ArrayList<Object>();

		CoSupplier coSupplier;
		int count=0;
		try {
			for (PurchaseOrderVo orderVo : purchaseOrderVoList) {
				try {
					if (orderVo.getArrivalTime() == null) {
						resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行到货时间为空","default_module",++count));
						continue;
					}
					if (StrKit.isBlank(orderVo.getPoDoc())) {
						resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行单号为空","default_module",++count));
						continue;
					}
					if (StrKit.isBlank(orderVo.getDataAuth())) {
						resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行组织机构为空","default_module",++count));
						continue;
					}
					if ( StrKit.isBlank(orderVo.getSupplierCode()) ) {
						resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行供应商为空","default_module",++count));
						continue;
					}
					coSupplier = getSupplierInfo(orderVo.getSupplierCode(), "", "");
					if (null==coSupplier) {
						resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行未查询到供应商信息","default_module",++count));
						continue;
					}
					if(StrKit.isBlank(orderVo.getSupplierId())) {
						orderVo.setSupplierId(coSupplier.getId());
					}
					int dtailCount = 0 ;
					boolean falt = true;
					for (int i = 0; i < orderVo.getDetailList().size(); i++) {
						PurchaseOrderDetailVo detail =  orderVo.getDetailList().get(i);
						if ( StrKit.isBlank(detail.getItemCode()) ) {
							resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行物料为空","default_module",++count));
							falt=false;
							break;
						}
						if ( detail.getItemSeq()==null  ) {
							resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行项次为空","default_module",++count));
							falt=false;
							break;
						}
						if ( detail.getPlanNum()==null ) {
							resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行计划数量为空","default_module",++count));
							falt=false;
							break;
						}
						if ( detail.getDeliveryDate()==null ) {
							resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行交货日期为空","default_module",++count));
							falt=false;
							break;
						}

					}
					if(falt) {
						resList.add(saveCustInfoByInterface(orderVo,++count));
					}

				} catch (Exception e) {
					// TODO: handle exception
					resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行更新失败","default_module",++count));
				}

			}
			resMap.put("type", "1");
			resMap.put("msg", resList);
		} catch (Exception e) {
			// TODO: handle exception
			resMap.put("type", "2");
			resMap.put("msg", ServiceFacade.getMessageSource().getProText("FALSE: 更新失败", "default_module"));
		}
		return resMap;
	}

	/**
	 *
	 * @ClassName: 采购订单接口信息
	 * @Description: 采购订单接口信息
	 * @author wzy
	 * @date 2022-11-07
	 */
	public static String saveCustInfoByInterface(PurchaseOrderVo orderVo,int count) {
		PurchaseOrder order;
		PurchaseOrderDetail orderDetail;
		String userId = StrKit.isBlank(orderVo.getCreateUser())?orderVo.getEditUser():orderVo.getCreateUser();
		if (StrKit.isBlank(userId)) {
			userId =DBUtil.getErpUser(orderVo.getDataAuth(), orderVo.getDeptId());
		}
		order = getPurchaseOrderInfo(orderVo.getPoDoc(), orderVo.getDataAuth());
		if (null!=order) {
			order.setSupplierId(orderVo.getSupplierId());
			order.setEditUser(userId);
			order.setArrivalTime(orderVo.getArrivalTime());
			order.setEditTime(DateKit.currentTime());
			order.setOpenMan(userId);
			order.setOpenTime(DateKit.currentTime());
			ServiceFacade.getDaoSupport().update(order);
		}else {
			order = new PurchaseOrder();
			order.setId(IdKit.simpleUUID());
			order.setCreateTime(DateKit.currentTime());
			order.setCreateUser(userId);
			order.setOpenMan(userId);
			order.setOpenTime(DateKit.currentTime());
			order.setStatus("1");
			order.setArrivalTime(orderVo.getArrivalTime());
			order.setDataAuth(orderVo.getDataAuth());
			order.setDeptId(orderVo.getDeptId());
			order.setPoDoc(orderVo.getPoDoc());
			order.setSupplierId(orderVo.getSupplierId());
			ServiceFacade.getDaoSupport().insert(order);
		}
		boolean itemFalg = true;
		for (PurchaseOrderDetailVo detailVo : orderVo.getDetailList()) {
			CoItem coItem = getCoItem(detailVo.getItemCode(),orderVo.getDataAuth());
			if (null == coItem) {
				itemFalg = false;
				break;
			}
			//更新前，先清除原有的明细
			delDetailInfo(order.getId());
			orderDetail = getDetailInfo(order.getId(), orderVo.getDataAuth(), coItem.getId(), detailVo.getItemSeq());
			if (null!=orderDetail) {
				orderDetail.setPlanNum(detailVo.getPlanNum());
				orderDetail.setEditUser(userId);
				orderDetail.setEditTime(DateKit.currentTime());
				ServiceFacade.getDaoSupport().update(orderDetail);
			}else {
				orderDetail = new PurchaseOrderDetail();
				orderDetail.setId(IdKit.simpleUUID());
				orderDetail.setItemSeq(detailVo.getItemSeq());
				orderDetail.setDataAuth(orderVo.getDataAuth());
				orderDetail.setDeptId(orderVo.getDeptId());
				orderDetail.setItemCodeId(coItem.getId());
				orderDetail.setItemName(coItem.getItemName());
				orderDetail.setItemSpec(coItem.getItemSpec());
				orderDetail.setPoId(order.getId());
				orderDetail.setCreateTime(DateKit.currentTime());
				orderDetail.setCreateUser(userId);
				orderDetail.setWhId(detailVo.getWhId());
				orderDetail.setPlanNum(detailVo.getPlanNum());
				ServiceFacade.getDaoSupport().insert(orderDetail);
			}
		}
	if (!itemFalg) {
			return ServiceFacade.getMessageSource().getProText("FALSE: 第%s条数据更新失败，物料料号不存在", "default_module",count);
		}
		return ServiceFacade.getMessageSource().getProText("TRUE: 第%s条数据更新成功", "default_module",count);
	}

	/**
	 *
	 * @MethodName: getCoItem
	 * @Description: 获取物料信息
	 * @author wzy
	 * @param dataAuth  组织机构
	 * @param itemCode 料号
	 * @date 2022-11-07
	 */
	public static CoItem getCoItem(String itemCode,String dataAuth) {
		List<Object> list = new ArrayList<Object>();
		String sql = " SELECT ID,ITEM_CODE,ITEM_NAME,ITEM_SPEC FROM T_CO_ITEM WHERE 1=1 ";
		if (StrKit.isNotBlank(itemCode)) {
			sql+=" AND ITEM_CODE = ? ";
			list.add(itemCode);
		}
		if (StrKit.isNotBlank(dataAuth)) {
			sql+=" AND DATA_AUTH = ? ";
			list.add(dataAuth);
		}
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			sql += " LIMIT 1 ";
		}else {
			sql += " AND ROWNUM = 1 ";
		}
		return ServiceFacade.getDaoSupport().queryForBean(sql, list.toArray(), CoItem.class);
	}

	/**
	 *
	 * @MethodName: delDetailInfo
	 * @Description: 清除采购明细
	 * @author wangxiang
	 * @param poId void
	 * @date 2023-01-04 17:28:11
	 */
	public static void delDetailInfo (String poId) {

		ServiceFacade.getDaoSupport().executeSQL(" DELETE FROM T_WMS_PO_DETAIL WHERE PO_ID = ? ",poId);

	}

	/**
	 *
	 * @MethodName: getDetailInfo
	 * @Description: 获取采购单明细信息
	 * @author wzy
	 * @param poId 采购订单
	 * @param dataAuth  组织机构
	 * @param itemCodeId 料号
	 * @param itemSeq  项次
	 * @date 2022-11-07
	 */
	public static PurchaseOrderDetail getDetailInfo(String poId,String dataAuth,String itemCodeId,BigDecimal itemSeq) {
		List<Object> list = new ArrayList<Object>();
		String sql = " SELECT ID FROM T_WMS_PO_DETAIL WHERE 1=1 ";
		if (StrKit.isNotBlank(poId)) {
			sql+=" AND PO_ID = ? ";
			list.add(poId);
		}
		if (StrKit.isNotBlank(dataAuth)) {
			sql+=" AND DATA_AUTH = ? ";
			list.add(dataAuth);
		}
		if (StrKit.isNotBlank(itemCodeId)) {
			sql+=" AND ITEM_CODE_ID = ? ";
			list.add(itemCodeId);
		}
		if (StrKit.isNotBlank(itemSeq)) {
			sql+=" AND ITEM_SEQ = ? ";
			list.add(itemSeq);
		}
		return ServiceFacade.getDaoSupport().queryForBean(sql, list.toArray(), PurchaseOrderDetail.class);
	}

	/**
	 *
	 * @MethodName: getPurchaseOrderInfo
	 * @Description: 获取采购单信息
	 * @author wzy
	 * @param docNo 采购订单
	 * @param dataAuth  组织机构
	 * @date 2022-11-07
	 */
	public static PurchaseOrder getPurchaseOrderInfo(String docNo,String dataAuth) {
		String sql = " SELECT ID FROM T_WMS_PO_INFO WHERE PO_DOC = ? AND DATA_AUTH = ? ";
		return  ServiceFacade.getDaoSupport().queryForBean(sql, new Object[] {docNo,dataAuth}, PurchaseOrder.class);
	}

	/**
	 *
	 * @MethodName: getSupplierInfo
	 * @Description: 获取供应商信息
	 * @author wzy
	 * @param supplierCode 供应商编码
	 * @param supplierId  供应商ID
	 * @date 2022-11-07
	 */
	public static CoSupplier getSupplierInfo(String supplierCode,String supplierId,String supplierName) {
		List<Object> list = new ArrayList<Object>();
		String sql = " SELECT ID,SUPPLIER_CODE FROM T_CO_SUPPLIER WHERE 1=1 ";
		if (StrKit.isNotBlank(supplierCode)) {
			sql+=" AND SUPPLIER_CODE = ? ";
			list.add(supplierCode);
		}
		if (StrKit.isNotBlank(supplierId)) {
			sql+=" AND ID = ? ";
			list.add(supplierId);
		}
		if (StrKit.isNotBlank(supplierName)) {
			sql+=" AND SUPPLIER_NAME = ? ";
			list.add(supplierName);
		}
		return  ServiceFacade.getDaoSupport().queryForBean(sql, list.toArray(), CoSupplier.class);
	}

	/**
	 *
	 * @MethodName: getPoInfoBySync
	 * @Description: 获取mc同步至供应链 采购单信息
	 * @author wzy
	 * @param dataAuth 组织机构
	 * @date 2022-11-10
	 */
	public static List<PoDocInfoVo> getPoInfoBySync(String dataAuth) {
		String sql = " SELECT T.PO_DOC AS \"PURCHASE_CODE\",\r\n" + "       T.id AS \"EXT_COLUMN1\","
				+ "       T2.SUPPLIER_CODE ,\r\n"
				+ "       '2' AS \"PURCHASE_STATUS\",\r\n"
				+ "       TO_CHAR(T.CREATE_TIME, 'YYYY-MM-DD') AS \"RECEIVE_DATE\"\r\n"
				+ "  FROM T_WMS_PO_INFO T left join T_CO_SUPPLIER T2 on T.SUPPLIER_ID = T2.id  \r\n" + " WHERE COALESCE(T.IS_SYNC_ML, 'N') = 'N' \r\n"
//				+ "   AND T.STATUS = '1'\r\n" + "   AND T.DATA_AUTH = ? ";
				+ "   AND T.STATUS = '1'\r\n" + "   AND T.DATA_AUTH = ? ";

		return ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[] { dataAuth }, PoDocInfoVo.class);
	}
	/**
	 *
	 * @MethodName: getPoDetailBySync
	 * @Description: 获取mc同步至供应链 采购单明细信息
	 * @author wzy
	 * @param poId 采购订单
	 * @param dataAuth 组织机构
	 * @date 2022-11-10
	 */
	public static List<PoDetailInfoVo> getPoDetailBySync(String poId, String dataAuth) {
		String sql = " SELECT T.ITEM_SEQ AS \"ITEM_NUMBER\",\r\n" + "       T2.ITEM_CODE AS \"MATERIAL_CODE\",\r\n"
				+ "       T.PLAN_NUM AS \"PLAN_NUMBER\",\r\n" + "       T.id as \"EXT_COLUMN1\","
				+ "       TO_CHAR(T.DELIVERY_DATE, 'YYYY-MM-DD') AS \"RECEIVE_DATE\"\r\n"
				+ "  FROM T_WMS_PO_DETAIL T left join T_CO_ITEM t2 on T.item_CODE_ID =  t2.id\r\n" + " WHERE T.po_id = ?\r\n"
				+ "   AND T.DATA_AUTH = ? ";

		return ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[] { poId, dataAuth },
				PoDetailInfoVo.class);
	}

	/**
	 *
	 * @MethodName: updatePoInfoBySync
	 * @Description: 修改mc同步至供应链 采购单信息 的 同步标识
	 * @author wzy
	 * @param poDoc 采购订单
	 * @param dataAuth 组织机构
	 * @date 2022-11-10
	 */
	public static void updatePoInfoBySync(String poDoc,String dataAuth) {
		String sql = " UPDATE T_WMS_PO_INFO SET IS_SYNC_ML ='Y' WHERE PO_DOC=? AND DATA_AUTH = ? ";

		 ServiceFacade.getDaoSupport().executeSQL(sql,new Object[] { poDoc,dataAuth });
	}

	/**
	 *
	 * @MethodName: queryPoDetailListByPoId
	 * @Description: 根据采购单ID,获取采购明细
	 * @author wangxiang
	 * @param id
	 * @return List<PurchaseOrderDetail>
	 * @date 2022-11-30 19:24:06
	 */
	public static List<PurchaseOrderDetail> queryPoDetailListByPoId(String id) {

		String sql = " SELECT * FROM  T_WMS_PO_DETAIL WHERE PO_ID = ? ";

		return  ServiceFacade.getDaoSupport().queryForBeanList(sql,new Object[] {id} , PurchaseOrderDetail.class);
	}

	/**
	 *
	 * @MethodName: queryAlreadyNumByDetailId
	 * @Description: 获取采购明细已经下达数量
	 * @author wangxiang
	 * @param id PO_DETAIL_ID 采购明细主键id
	 * @return int
	 * @date 2023-01-16 13:52:50
	 */
	public static int queryAlreadyNumByDetailId(String id) {

		return ServiceFacade.getDaoSupport().queryForInt("SELECT SUM(PLAN_QTY) FROM T_WMS_RECEIVE_ITEM  WHERE PO_DETAIL_ID = ? ", new Object[] {id} );
	}

	/**
	* @Description: 校验入库单是否全部关结
	* @param @param poDoc
	* @param @param dataAuth    参数
	* @return void    返回类型
	* @author chs
	* @date 2023年5月16日
	*/
	public static String checkInDocClosed(String poId, String dataAuth) {
		// TODO Auto-generated method stub
		String flag = "Y";
		String sql = "SELECT t1.doc_status from T_WMS_RECEIVE_DOC t1 LEFT JOIN T_WMS_RECEIVE_ITEM t2 on t1.id = t2.RECEIVE_DOC_ID LEFT JOIN 	\r\n" +
				"T_WMS_PO_DETAIL t3 on t2.PO_DETAIL_ID = t3.id LEFT JOIN T_WMS_PO_info t4 on t3.po_id = t4.id WHERE t4.id = ? and t1.data_auth = ?";
		List<Map<String,Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {poId,dataAuth});
		for(int i = 0; i < list.size(); i++) {
			Map<String,Object> map = list.get(i);
			String docStatus = map.get("doc_status").toString();
			if(!"3".equals(docStatus)) {
				flag = "N";
				return flag;
			}
		}
		return flag;
	}

	/**
	* @Description: 获取已经下达数量
	* @param @param poDetailId
	* @param @return    参数
	* @return int    返回类型
	* @author chs
	* @date 2023年5月17日
	*/
	public static int getAlreadyNum(String poDetailId) {
		// TODO Auto-generated method stub
		String sql = "SELECT COALESCE(SUM(T.PLAN_QTY),0) AS ALREADY_NUM FROM T_WMS_RECEIVE_ITEM T WHERE PO_DETAIL_ID = ?";
		return ServiceFacade.getDaoSupport().queryForInt(sql,poDetailId);
	}

	/**
	 * 获取组织机构下对应单据名称的单据数据
	 * @param dataAuth 组织机构
	 * @param typeName 单据名称
	 * @author 林逸轩
	 * @date 2024-04-29
	 * @return 返回单据类型数据
	 */
	public static List<WmsDocType> listWmsDocTypes(String dataAuth, String typeName) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WmsDocType> wrapper = WrapperBuilder.create(WmsDocType.class);
		wrapper.eq(StrKit.isNotBlank(dataAuth), WmsDocType::getDataAuth, dataAuth)
				.eq(StrKit.isNotBlank(typeName), WmsDocType::getTypeName, typeName);
		return daoSupport.queryForBeanList(wrapper);
	}
}
