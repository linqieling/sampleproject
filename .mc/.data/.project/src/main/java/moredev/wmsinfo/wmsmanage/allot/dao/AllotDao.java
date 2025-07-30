package moredev.wmsinfo.wmsmanage.allot.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.buss.db.doctype.WmsDocDispatchType;
import com.more.buss.db.doctype.WmsDocType;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;
import com.more.mes.util.db.DBUtil;
import com.more.mes.util.db.EnumDbType;
import com.more.mes.util.http.EnumHttpResult;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import moredev.defaultmodule.configurationcenter.warehouse.warehouseinformation.model.entity.WmsBackupMatCmd;
import moredev.wmsinfo.wmsmanage.allot.model.entity.WmsAllotDoc;
import moredev.wmsinfo.wmsmanage.allot.model.entity.WmsAllotItem;
import moredev.wmsinfo.wmsmanage.allot.model.vo.WmsAllotDocVo;
import moredev.wmsinfo.wmsmanage.allot.model.vo.WmsAllotItemVo;

/**
 * 
 * @ClassName: AllotDao
 * @Description: 调拨单数据操作类
 * @author wzy
 * @date 2022-09-15
 */
public class AllotDao {

	/**
	 * 
	 * @MethodName: isExistPoDoc
	 * @Description: 调拨单号是否存在判断
	 * @author wzy
	 * @param id     调拨单id
	 * @param status 调拨单状态
	 * @return boolean
	 * @date 2022-09-15
	 */
	public boolean checkDocNoStatus(String id, String status) {
		String sql = " SELECT 1 FROM T_WMS_ALLOT_DOC WHERE ID=? AND DOC_STATUS =? ";
		int count = ServiceFacade.getDaoSupport().queryForInt(sql, id, status);
		if (count == 0) {
			return false;
		} else {
			return true;
		}
	}

	/**
	 * 
	 * @MethodName: isExistPoDoc
	 * @Description: 调拨单号是否存在判断
	 * @author wzy
	 * @param id     调拨单id
	 * @param status 调拨单状态
	 * @return boolean
	 * @date 2022-09-15
	 */
	public WmsAllotDoc checkAllotInfo(String id) {
		String sql = " SELECT T.ID,T.DATA_AUTH, T.DOC_NO,T.DOC_TYPE,T.DISPATCH_SN,T.DOC_STATUS FROM T_WMS_ALLOT_DOC T WHERE T.ID = ? ";
		return ServiceFacade.getDaoSupport().queryForBean(sql, new Object[] { id }, WmsAllotDoc.class);
	}

	/**
	 * @Description: 获取单据类型交接标识
	 * @Param: dispatchSn 单据类型
	 * @Param: dataAuth 组织机构
	 * @Return: WmsDocDispatchType
	 * @Author: wzy
	 * @ChangeLog: 2022-9-16 wzy 创建方法
	 */
	public WmsDocDispatchType getIsHandover(String dispatchSn, String dataAuth) {
		// 查询收发类型是否交接
		String disSql = "SELECT T.IS_HANDOVER FROM T_WMS_DOC_DISPATCH_TYPE T WHERE T.DISPATCH_SN = ? AND DATA_AUTH=? ";
		return ServiceFacade.getDaoSupport().queryForBean(disSql, new Object[] { dispatchSn, dataAuth },
				WmsDocDispatchType.class);

	}

	/**
	 * @Description: 获取收发类型交接标识
	 * @Param: typeSn 收发类型
	 * @Param: dataAuth 组织机构
	 * @Return: list
	 * @Author: wzy
	 * @ChangeLog: 2020-4-14 wzy 创建方法
	 */
	public WmsDocType getDocIsHandover(String typeSn, String dataAuth) {
		// 单据类型是否交接
		String docSql = "SELECT T.IS_HANDOVER FROM T_WMS_DOC_TYPE T WHERE T.TYPE_SN = ? AND T.DATA_AUTH=? ";
		return ServiceFacade.getDaoSupport().queryForBean(docSql, new Object[] { typeSn, dataAuth }, WmsDocType.class);

	}

	/**
	 * @Description: 判断当前物料表交接数量是否大于计划数量来确定是否交接
	 * @Param: docNo 单号
	 * @Param: dataAuth 组织机构
	 * @Return: list
	 * @Author: wzy
	 * @ChangeLog: 2022-9-19 wzy 创建方法
	 */
	public int checkDocQty(String docNo, String dataAuth) {
		// 单据类型是否交接
		String docSql = " SELECT COUNT(1) FROM T_WMS_ALLOT_ITEM WHERE DOC_ID =?  AND DATA_AUTH=?  AND  COALESCE(HANDOVER_QTY,0)>=PLAN_QTY ";
		return ServiceFacade.getDaoSupport().queryForInt(docSql, new Object[] { docNo, dataAuth });

	}

	/**
	 * @Description: 关结调拨物料信息
	 * @Param: docId 单号ID
	 * @Param: dataAuth 组织机构
	 * @Param: status 状态
	 * @Param: empId 用户id
	 * @Param: time 时间
	 * @Return: list
	 * @Author: wzy
	 * @ChangeLog: 2022-9-20 wzy 创建方法
	 */
	public void closeAllotItemByNo(String docId, String dataAuth, String status, String empId, Date time) {
		// 单据类型是否交接
		String docSql = " UPDATE T_WMS_ALLOT_ITEM " + " SET STATUS = ?, " + " EDIT_TIME = ?, " + " EDIT_USER = ? "
				+ " WHERE DOC_ID =?  AND DATA_AUTH=? ";
		ServiceFacade.getDaoSupport().executeSQL(docSql, new Object[] { status, time, empId, docId, dataAuth });

	}

	/**
	 * @Description: 获取调拨物料信息
	 * @Param: docId 单号ID
	 * @Param: dataAuth 组织机构
	 * @Return: list
	 * @Author: wzy
	 * @ChangeLog: 2022-9-20 wzy 创建方法
	 */
	public List<WmsAllotItem> getAllotItem(String docId, String dataAuth) {
		String docSql = " SELECT * FROM  T_WMS_ALLOT_ITEM " + " WHERE DOC_ID =:docId  AND DATA_AUTH=:dataAuth ";
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("docId", docId);
		map.put("dataAuth", dataAuth);
		return ServiceFacade.getDaoSupport().queryForBeanList(docSql, map, WmsAllotItem.class);

	}

	/**
	 * @Description: 调拨新增-调拨物料信息表校验
	 * @Param: children 调拨物料信息
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-25 wzy 创建方法
	 */
	public void checkDetailDataByInsert(List<InsertFormDomain> children) {
		WmsAllotItem allotItem = null;
		WmsAllotItem allotItems = null;
		for (int i = 0; i < children.size(); i++) {
			BaseDomain domain = children.get(i).getDomain();
			if (domain instanceof WmsAllotItem) {
				allotItem = (WmsAllotItem) domain;
			}
			if (allotItem.getOutWhId().equals(allotItem.getInWhId())) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("物料列表[调入仓库,调出仓库]不能相等", "default_module"));
			}
			for (int j = i + 1; j < children.size(); j++) {
				BaseDomain domains = children.get(j).getDomain();
				if (domains instanceof WmsAllotItem) {
					allotItems = (WmsAllotItem) domains;
				}
				checkDetailData(allotItem, allotItems);
			}
		}

	}

	/**
	 * @Description: 调拨修改-调拨物料信息表校验
	 * @Param: children 调拨物料信息
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-25 wzy 创建方法
	 */
	public void checkDetailDataByUpdate(List<UpdateFormDomain> children) {
		WmsAllotItem allotItem = null;
		WmsAllotItem allotItems = null;
		for (int i = 0; i < children.size(); i++) {
			BaseDomain domain = children.get(i).getDomain();
			String action = children.get(i).getSysAction();
			//删除的数据不做判断
			if(!"delete".equals(action)) {
				if (domain instanceof WmsAllotItem) {
					allotItem = (WmsAllotItem) domain;
				}
				if (allotItem.getOutWhId().equals(allotItem.getInWhId())) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("物料列表[调入仓库,调出仓库]不能相等", "default_module"));
				}
				for (int j = i + 1; j < children.size(); j++) {
					BaseDomain domains = children.get(j).getDomain();
					String tempAction = children.get(j).getSysAction();
					if(!"delete".equals(tempAction)) {
						if (domains instanceof WmsAllotItem) {
							allotItems = (WmsAllotItem) domains;
						}
						checkDetailData(allotItem, allotItems);
					}
				}
			}
		}

	}

	/**
	 * @Description: 调拨校验
	 * @Param: allotItem 调拨物料信息
	 * @Return:
	 * @Author: wzy
	 * @ChangeLog: 2022-10-25 wzy 创建方法
	 */
	public void checkDetailData(WmsAllotItem allotItem, WmsAllotItem allotItems) {
		// 如果机种料号相同则判断项次
		if (allotItem.getItemCodeId().compareTo(allotItems.getItemCodeId()) == 0
				&& allotItem.getItemSeq().compareTo(allotItems.getItemSeq()) == 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("相同物料料号,项次需不同", "default_module"));
		}
		if (allotItem.getItemCodeId().compareTo(allotItems.getItemCodeId()) == 0
				&& allotItem.getOutWhId().equals(allotItems.getOutWhId())
				&& allotItem.getInWhId().equals(allotItems.getInWhId())) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("物料列表[料号+调入仓库+调出仓库]存在重复数据", "default_module"));
		}
	}

	/**
	 * @MethodName: checkAllotByInterface
	 * @ClassName: 调拨接口校验信息
	 * @Description: 调拨接口校验信息
	 * @author wzy
	 * @date 2022-11-07
	 */
	public Map<String, Object> checkAllotByInterface(List<WmsAllotDocVo> allotList) {
		Map<String, Object> resMap = new HashMap<String, Object>();
		List<Object> resList = new ArrayList<Object>();
		int count = 0;
		Map<String, Object> supplierMap;
		try {
			for (WmsAllotDocVo allotDocVo : allotList) {
				try {
					if (StrKit.isBlank(allotDocVo.getDocNo())) {
						resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行调拨单号为空" , "default_module",++count)); 
					}
					if (StrKit.isBlank(allotDocVo.getDataAuth())) {
						resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行组织机构为空" , "default_module",++count)); 
					}
					if (null == allotDocVo.getPlanAllotDate()) {
						allotDocVo.setPlanAllotDate(DateKit.currentTime());
					}
					this.saveCustInfoByInterface(allotDocVo);
					resList.add(ServiceFacade.getMessageSource().getProText("TRUE: 第%s行更新成功" , "default_module",++count)); 
				} catch (Exception e) {
					// TODO: handle exception
					resList.add(ServiceFacade.getMessageSource().getProText("FALSE: 第%s行更新失败" , "default_module",++count)); 
				}

			}
			resMap.put("type", EnumHttpResult.HTTP_SUCCESS.getCode());
			resMap.put("msg", resList);
		} catch (Exception e) {
			// TODO: handle exception
			resMap.put("type", EnumHttpResult.HTTP_FAIL.getCode());
			resMap.put("msg", EnumHttpResult.HTTP_FAIL.getValue());
		}
		return resMap;
	}

	/**
	 * @MethodName: saveCustInfoByInterface
	 * @ClassName: 保存调拨单接口信息
	 * @Description: 保存调拨单接口信息
	 * @author wzy
	 * @date 2022-11-08
	 */
	public void saveCustInfoByInterface(WmsAllotDocVo allotVo) {
		WmsAllotDoc order;
		WmsAllotItem item;
		String userId = StrKit.isBlank(allotVo.getCreateUser()) ? allotVo.getEditUser() : allotVo.getCreateUser();
		if (StrKit.isBlank(userId)) {
			userId = DBUtil.getErpUser(allotVo.getDataAuth(), allotVo.getDeptId());
		}
		order = this.getAllotInfo(allotVo.getDocNo(), allotVo.getDataAuth());
		if (null != order) {
			order.setPlanAllotDate(allotVo.getPlanAllotDate());
			order.setEditUser(userId);
			order.setEditTime(DateKit.currentTime());
			ServiceFacade.getDaoSupport().update(order);
		} else {
			order = new WmsAllotDoc();
			order.setId(IdKit.simpleUUID());
			order.setCreateTime(DateKit.currentTime());
			order.setCreateUser(userId);
			order.setDocStatus("1");
			order.setDataAuth(allotVo.getDataAuth());
			order.setDeptId(allotVo.getDeptId());
			order.setDocNo(allotVo.getDocNo());
			order.setDocType("DJ17");
			ServiceFacade.getDaoSupport().insert(order);
		}
		for (WmsAllotItemVo allotItemVo : allotVo.getItemList()) {
			CoItem coItem = getCoItem(allotItemVo.getItemCode(), order.getDataAuth());
			if (null == coItem) {
				continue;
			}
			WmsArea inWhArea = getWhCodeInfo(allotItemVo.getWaiInWh(), order.getDataAuth());
			if (null == inWhArea) {
				continue;
			}
			WmsArea OutWhArea = getWhCodeInfo(allotItemVo.getWaiOutWh(), order.getDataAuth());
			if (null == OutWhArea) {
				continue;
			}
			item = this.getItemInfo(allotVo.getDocNo(), order.getDataAuth(), coItem.getId(), allotItemVo.getItemSeq());

			if (null != item) {
				item.setOutWhId(inWhArea.getId());
				item.setInWhId(OutWhArea.getId());
				item.setItemCodeId(coItem.getId());
				item.setPlanQty(allotItemVo.getPlanQty());
				item.setConnectNo(allotItemVo.getConnectNo());
				item.setItemSeq(allotItemVo.getItemSeq());
				item.setEditUser(userId);
				item.setEditTime(DateKit.currentTime());
				ServiceFacade.getDaoSupport().update(item);
			} else {
				item = new WmsAllotItem();
				item.setId(IdKit.simpleUUID());
				item.setCreateTime(DateKit.currentTime());
				item.setCreateUser(userId);
				item.setDocId(order.getId());
				item.setDeptId(allotVo.getDeptId());
				item.setDataAuth(allotVo.getDataAuth());
				item.setOutWhId(inWhArea.getId());
				item.setInWhId(OutWhArea.getId());
				item.setItemCodeId(coItem.getId());
				item.setPlanQty(allotItemVo.getPlanQty());
				item.setConnectNo(allotItemVo.getConnectNo());
				item.setItemSeq(allotItemVo.getItemSeq());
				ServiceFacade.getDaoSupport().insert(item);
			}
		}
	}

	/**
	 * 
	 * @MethodName: getCoItem
	 * @Description: 获取物料信息
	 * @author wzy
	 * @param dataAuth 组织机构
	 * @param itemCode 料号
	 * @date 2022-11-08
	 */
	public CoItem getCoItem(String itemCode, String dataAuth) {
		List<Object> list = new ArrayList<Object>();
		String sql = " SELECT ID,ITEM_CODE FROM T_CO_ITEM WHERE 1=1 ";
		if (StrKit.isNotBlank(itemCode)) {
			sql += " AND ITEM_CODE = ? ";
			list.add(itemCode);
		}
		if (StrKit.isNotBlank(dataAuth)) {
			sql += " AND DATA_AUTH = ? ";
			list.add(dataAuth);
		}
		return ServiceFacade.getDaoSupport().queryForBean(sql, list.toArray(), CoItem.class);
	}

	/**
	 * 
	 * @MethodName: getCoItem
	 * @Description: 获取物料信息
	 * @author wzy
	 * @param dataAuth 组织机构
	 * @param itemCode 料号
	 * @date 2022-11-08
	 */
	public WmsArea getWhCodeInfo(String areaSn, String dataAuth) {
		List<Object> list = new ArrayList<Object>();
		String sql = " SELECT ID FROM T_WMS_AREA WHERE 1=1 ";
		if (StrKit.isNotBlank(areaSn)) {
			sql += " AND AREA_SN = ? ";
			list.add(areaSn);
		}
		if (StrKit.isNotBlank(dataAuth)) {
			sql += " AND DATA_AUTH = ? ";
			list.add(dataAuth);
		}
		return ServiceFacade.getDaoSupport().queryForBean(sql, list.toArray(), WmsArea.class);
	}

	/**
	 * 
	 * @MethodName: getItemInfo
	 * @Description: 获取调拨单物料信息
	 * @author wzy
	 * @param docNo      调拨订单
	 * @param dataAuth   组织机构
	 * @param itemCodeId 料号ID
	 * @param itemSeq    项次
	 * @date 2022-11-08
	 */
	public WmsAllotItem getItemInfo(String docNo, String dataAuth, String itemCodeId, BigDecimal itemSeq) {
		List<Object> list = new ArrayList<Object>();
		String sql = " SELECT ID FROM T_WMS_ALLOT_ITEM WHERE 1=1 ";
		if (StrKit.isNotBlank(docNo)) {
			sql += " AND DOC_NO = ? ";
			list.add(docNo);
		}
		if (StrKit.isNotBlank(dataAuth)) {
			sql += " AND DATA_AUTH = ? ";
			list.add(dataAuth);
		}
		if (StrKit.isNotBlank(itemCodeId)) {
			sql += " AND ITEM_CODE_ID = ? ";
			list.add(itemCodeId);
		}
		if (StrKit.isNotBlank(itemSeq)) {
			sql += " AND ITEM_SEQ = ? ";
			list.add(itemSeq);
		}
		return ServiceFacade.getDaoSupport().queryForBean(sql, list.toArray(), WmsAllotItem.class);
	}

	/**
	 * 
	 * @MethodName: getAllotInfo
	 * @Description: 获取调拨单信息
	 * @author wzy
	 * @param docNo    调拨订单
	 * @param dataAuth 组织机构
	 * @date 2022-11-08
	 */
	public WmsAllotDoc getAllotInfo(String docNo, String dataAuth) {

		String sql = " SELECT ID FROM T_WMS_ALLOT_DOC WHERE DOC_NO = ? AND DATA_AUTH = ? ";
		return ServiceFacade.getDaoSupport().queryForBean(sql, new Object[] { docNo, dataAuth }, WmsAllotDoc.class);

	}

	/**
	 * 
	 * @MethodName: getTransferInAuth
	 * @Description: 获取调入组织
	 * @author wzy
	 * @param docType  单据类型
	 * @param dataAuth 组织机构
	 * @return List<Map<String, Object>>
	 * @date 2023-01-13
	 */
	public List<SelectorDataSourceVo> getTransferInAuth(String docType, String dataAuth) {
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			List<Object> list = new ArrayList<Object>();
			String sql = "SELECT TT.DOC_DATA_AUTH AS VALUE,T1.NAME AS LABEL FROM (SELECT DISTINCT UNNEST(STRING_TO_ARRAY(T.DOC_DATA_AUTH,','))  AS DOC_DATA_AUTH\r\n" + 
					"FROM T_WMS_DOC_DATA_AUTH T\r\n" + 
					"WHERE  T.DOC_TYPE_SN = ? AND T.DATA_AUTH = ? ) TT\r\n" + 
					"LEFT JOIN SY_DEPT T1 ON T1.ID=TT.DOC_DATA_AUTH ";
			list.add(docType);
			list.add(dataAuth);
			List<SelectorDataSourceVo> queryForBeanList = ServiceFacade.getDaoSupport().queryForBeanList(sql, list.toArray(), SelectorDataSourceVo.class);
			String flag = "Y";
			for(int i = 0 ; i < queryForBeanList.size(); i ++) {
				if(dataAuth.equals(queryForBeanList.get(i).getValue())) {
					flag = "N";
				}
			}
			if("Y".equals(flag)) {
				String deptNameSql = "select name from SY_DEPT where id = ?";
				String deptName = ServiceFacade.getDaoSupport().queryForObject(deptNameSql, new Object[] {dataAuth},String.class);
				SelectorDataSourceVo seDataSourceVo = new SelectorDataSourceVo();
				seDataSourceVo.setLabel(deptName);
				seDataSourceVo.setValue(dataAuth);
				queryForBeanList.add(seDataSourceVo);
			}
			return queryForBeanList;
		}else {
			List<Object> list = new ArrayList<Object>();
			String sql = " SELECT DOC_DATA_AUTH AS VALUE,NAME AS LABEL " + " FROM ( " + " SELECT T.*,T1.NAME FROM ( "
					+ " SELECT DISTINCT REGEXP_SUBSTR(DOC_DATA_AUTH, '[^,]+', 1, LEVEL, 'i') " + "  AS DOC_DATA_AUTH"
					+ " FROM (SELECT * " + "  FROM T_WMS_DOC_DATA_AUTH T " + " WHERE DOC_TYPE_SN = ? "
					+ " AND DATA_AUTH = ? ) T  " + " WHERE DOC_DATA_AUTH IS NOT NULL CONNECT BY LEVEL <=         "
					+ " LENGTH(DOC_DATA_AUTH) - LENGTH(REGEXP_REPLACE(DOC_DATA_AUTH, ',', ''))+1 " + " ) T   "
					+ " LEFT JOIN SY_DEPT T1 " + " ON T1.ID = T.DOC_DATA_AUTH " + " ) ";
			list.add(docType);
			list.add(dataAuth);
			List<SelectorDataSourceVo> queryForBeanList = ServiceFacade.getDaoSupport().queryForBeanList(sql, list.toArray(), SelectorDataSourceVo.class);
			String flag = "Y";
			for(int i = 0 ; i < queryForBeanList.size(); i ++) {
				if(dataAuth.equals(queryForBeanList.get(i).getValue())) {
					flag = "N";
				}
			}
			if("Y".equals(flag)) {
				String deptNameSql = "select name from SY_DEPT where id = ?";
				String deptName = ServiceFacade.getDaoSupport().queryForObject(deptNameSql, new Object[] {dataAuth},String.class);
				SelectorDataSourceVo seDataSourceVo = new SelectorDataSourceVo();
				seDataSourceVo.setLabel(deptName);
				seDataSourceVo.setValue(dataAuth);
				queryForBeanList.add(seDataSourceVo);
			}
			return queryForBeanList;
		}
	}

	public List<SelectorDataSourceVo> getcallInWhCode(String warehouseType, String type, String dataAuthIn) {
		// TODO Auto-generated method stub
		List<Object> list = new ArrayList<Object>();
		String sql = " SELECT  ID AS \"VALUE\" ,AREA_NAME AS \"LABEL\" " + " FROM T_WMS_AREA " + " WHERE 1=1";
		if (StrKit.isNotBlank(dataAuthIn)) {
			sql += " AND DATA_AUTH =?";
			list.add(dataAuthIn);
		}
		if (StrKit.isNotBlank(type)) {
			sql += " AND AREA_TYPE =?";
			list.add(type);
		}
		if (StrKit.isNotBlank(warehouseType)) {
			sql += " AND WAREHOUSE_TYPE =?";
			list.add(warehouseType);
		}
		return ServiceFacade.getDaoSupport().queryForBeanList(sql, list.toArray(), SelectorDataSourceVo.class);
	}

	public static String light(String dataAuth, String docNo, String whCode, String storageSn, String sn, String mark,
			String itemCode, String lot, String customer, String itemCodeId, String loginName, String mLang) {
		// TODO Auto-generated method stub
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
	public static void updateLightFlag(String dataAuth, String docNo, String lightFlag, String userId) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String updateSql = "UPDATE  T_WMS_ALLOT_DOC SET  EDIT_TIME= ? ,EDIT_USER = ?,LIGHT_FLAG=? "
				+ " WHERE DOC_NO=? AND DATA_AUTH=?";
		daoSupport.executeSQL(updateSql,
				new Object[] { DateKit.currentTime(), userId, lightFlag, docNo, dataAuth });
	}
}
