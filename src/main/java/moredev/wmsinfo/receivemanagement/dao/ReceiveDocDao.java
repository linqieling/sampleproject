package moredev.wmsinfo.receivemanagement.dao;

import java.util.Date;
import java.util.Map;

import com.more.buss.db.doctype.WmsDocDispatchType;
import com.more.buss.db.doctype.WmsDocType;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.common.cls.commonmode.CommonDao;
import moredev.wmsinfo.receivemanagement.model.entity.WmsReceiveDoc;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年12月9日 下午2:00:08
 */
public class ReceiveDocDao extends CommonDao {

	public WmsReceiveDoc find(String id, Class<WmsReceiveDoc> clazz) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		WmsReceiveDoc wmsReceiveDoc = daoSupport.find(id, WmsReceiveDoc.class);
		return wmsReceiveDoc;
	}

	/**
	 * 
	 * @Description:对单据进行关结操作
	 * @author hqj
	 * @date 2022年12月8日 下午5:42:19
	 * @param id
	 * @param userPrincipal
	 */
	public void closeDefectiveProductsReceiveById(String id, UserPrincipal userPrincipal) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		AppToolService appToolService = ServiceFacade.getAppToolService();
		String userId = userPrincipal.getUserId();
		WmsReceiveDoc wmsReceiveDoc = daoSupport.find(id, WmsReceiveDoc.class);
		appToolService.editSysDefCol(wmsReceiveDoc, userPrincipal);
		wmsReceiveDoc.setDocStatus("3");
		wmsReceiveDoc.setCloseTime(new Date());
		wmsReceiveDoc.setCloseEmp(userId);
		daoSupport.update(wmsReceiveDoc);
	}

	/**
	 * 
	 * @Description: 对物料行进行关结操作
	 * @author hqj
	 * @date 2022年12月8日 下午5:42:38
	 * @param id
	 * @param userPrincipal
	 */
	public void closeDefectiveProductsReceiveItemByDocId(String id, UserPrincipal userPrincipal) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String updateSql = "UPDATE T_WMS_RECEIVE_ITEM SET  STATUS='3'  WHERE RECEIVE_DOC_ID=?";
		daoSupport.executeSQL(updateSql, id);

	}

	/**
	 * 
	 * @Description: 更新物料库存状态
	 * @author hqj
	 * @date 2022年12月8日 下午5:42:53
	 * @param userPrincipal
	 * @param id
	 * @param status
	 */
	public void updateReceiveSocInfoStatus(UserPrincipal userPrincipal, String id, String status) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String dataAuth = userPrincipal.getDataAuth();
		String updateSql = " UPDATE T_WMS_STOCK_INFO SET STATUS=?  WHERE  DATA_AUTH=? AND ITEM_SN IN ("
				+ " SELECT ITEM_SN FROM T_WMS_RECEIVE_DETAIL WHERE RECEIVE_DOC_ID=? AND DATA_AUTH=?) ";
		daoSupport.executeSQL(updateSql, status, dataAuth, id, dataAuth);
	}

	/**
	 * 
	 * @Description:获取收发类型表单中的是否交接字段
	 * @author hqj
	 * @date 2022年9月19日 下午2:30:45
	 * @param daoSupport
	 * @param dispatchSn
	 * @param dataAuth
	 * @return
	 */
	public String getIsHandOver(String dispatchSn, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WmsDocDispatchType> qWrapper = WrapperBuilder.create(WmsDocDispatchType.class);
		qWrapper.eq(WmsDocDispatchType::getDispatchSn, dispatchSn).eq(WmsDocDispatchType::getDataAuth, dataAuth);
		Map<String, Object> resultMap = daoSupport.queryForMap(qWrapper);
		return (String) resultMap.getOrDefault("IS_HANDOVER", "N");
	}

	/**
	 * 
	 * @Description:获取单据类型中是否交接字段
	 * @author hqj
	 * @date 2022年9月19日 下午2:31:03
	 * @param daoSupport
	 * @param dispatchSn
	 * @param dataAuth
	 * @return
	 */
	public String getDocIsHandOver(String dispatchSn, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		IWrapper<WmsDocType> qWrapper = WrapperBuilder.create(WmsDocType.class);
		qWrapper.eq(WmsDocType::getTypeSn, dispatchSn).eq(WmsDocType::getDataAuth, dataAuth);
		Map<String, Object> resultMap = daoSupport.queryForMap(qWrapper);
		return (String) resultMap.getOrDefault("IS_HANDOVER", "N");
	}

	/**
	 * 
	 * @Description:校验交接数量是否完成，明细表单存在交接数量与接收数量不相等的数据即表示交接未完成
	 * @author hqj
	 * @date 2022年9月19日 下午2:31:31
	 * @param docId
	 * @param dataAuth
	 * @param daoSupport
	 * @return
	 */
	public int checkQTY(String docId, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String countSql = "SELECT COUNT(1) FROM T_WMS_RECEIVE_ITEM T WHERE T.RECEIVE_DOC_ID = ? AND COALESCE(T.HANDOVER_QTY,0) != COALESCE(T.RECEIVE_QTY,0) AND DATA_AUTH =?";
		int count = daoSupport.queryForInt(countSql, docId, dataAuth);
		return count;
	}
	
	/**
	 * 
	 * @Title: isExistWmsMidItemAdd 
	 * @author cgc
	 * @date 2023年8月28日上午10:24:06
	 * @Description:新增校验--入库物料中间表已存在该物料SN
	 */
	public static void isExistWmsMidItemAdd(String itemSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "SELECT count(1) FROM T_WMS_MID_ITEM WHERE ITEM_SN=? AND DATA_AUTH=?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, itemSn, dataAuth);
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("入库物料中间表已存在该物料SN", "default_module"));
		}
	}
	
	/**
	 * 
	 * @Title: isExistCoItemSnInfoAdd 
	 * @author cgc
	 * @date 2023年8月28日上午10:24:45
	 * @Description:新增校验--物料SN信息表已存在该物料SN
	 */
	public static void isExistCoItemSnInfoAdd(String itemSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "SELECT count(1) FROM T_CO_ITEM_SN_INFO WHERE ITEM_SN=? AND DATA_AUTH=?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, itemSn, dataAuth);
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("物料SN信息表已存在该物料SN", "default_module"));
		}
	}
	
	/**
	 * 
	 * @Title: isExistWmsMidItemEdit 
	 * @author cgc
	 * @date 2023年8月28日上午10:24:06
	 * @Description:修改校验--入库物料中间表已存在该物料SN
	 */
	public static void isExistWmsMidItemEdit(String itemSn, String dataAuth, String id) {
		// TODO Auto-generated method stub
		String sql = "SELECT count(1) FROM T_WMS_MID_ITEM WHERE ITEM_SN=? AND DATA_AUTH= ? AND ID <> ?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, itemSn, dataAuth, id);
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("入库物料中间表已存在该物料SN", "default_module"));
		}
	}
	
	/**
	 * 
	 * @Title: isExistCoItemSnInfoEdit 
	 * @author cgc
	 * @date 2023年8月28日上午10:24:45
	 * @Description:修改校验--物料SN信息表已存在该物料SN
	 */
	public static void isExistCoItemSnInfoEdit(String itemSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "SELECT count(1) FROM T_CO_ITEM_SN_INFO WHERE ITEM_SN=? AND DATA_AUTH=?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, itemSn, dataAuth);
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("物料SN信息表已存在该物料SN", "default_module"));
		}
	}
}

