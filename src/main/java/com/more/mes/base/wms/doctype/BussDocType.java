package com.more.mes.base.wms.doctype;

import java.util.List;

import com.more.buss.db.doctype.WmsDocDispatchType;
import com.more.buss.db.doctype.WmsDocType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;

/**
 * @Title 单据类型配置公用类
 * @Description 对单据类型配置做数据库操作，增删改查
 * @ClassName BussDocType
 * @Copyright: Copyright © 2011-2020 morewis
 */
public class BussDocType {
	
	private static final DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	/**
	 * @Description:
	 * @Param: param 参数
	 * @Return: list
	 * @Author: tangweiqiang
	 * @date 2022-09-15 10:04:36
	 */
	public static List<WmsDocDispatchType> getIsHandover(String dispatchSn, String dataAuth) {
		// 查询收发类型是否交接
		String disSql = "SELECT T.IS_HANDOVER FROM T_WMS_DOC_DISPATCH_TYPE T WHERE T.DISPATCH_SN = ? AND DATA_AUTH=? ";
		return daoSupport.queryForBeanList(disSql, new Object[] { dispatchSn, dataAuth }, WmsDocDispatchType.class);
	}

	/**
	 * 获取是否交接
	 *
	 * @param dispatchSn 收发类型sn
	 * @param dataAuth   组织机构
	 * @param docType    单据类型
	 * @return {@link List }<{@link WmsDocDispatchType }>
	 * @author ztf
	 * @date 2024/04/15
	 */
	public static List<WmsDocDispatchType> getIsHandoverByDocType(String dispatchSn, String dataAuth, String docType) {
		// 查询收发类型是否交接
		String disSql = "SELECT T.IS_HANDOVER FROM T_WMS_DOC_DISPATCH_TYPE WHERE DISPATCH_SN = ? AND DATA_AUTH=? AND DOC_TYPE_SN = ? ";
		return daoSupport.queryForBeanList(disSql, new Object[] { dispatchSn, dataAuth, docType }, WmsDocDispatchType.class);
	}
	
	/**
	 * @Description:
	 * @Param: param 参数
	 * @Return: list
	 * @Author: tangweiqiang
	 * @date 2022-09-15 10:04:36
	 */
	public static List<WmsDocType> getDocIsHandover(String dispatchSn, String dataAuth) {
		// 单据类型是否交接
		String docSql = "SELECT T.IS_HANDOVER FROM T_WMS_DOC_TYPE T WHERE T.TYPE_SN = ? AND T.DATA_AUTH=? ";
		return daoSupport.queryForBeanList(docSql, new Object[] { dispatchSn, dataAuth }, WmsDocType.class);
	}
	
	/**
	 * 
	 * @Title: isExistDocTypeSnAdd
	 * @author cgc
	 * @date 2022年12月2日上午9:46:11
	 * @Description:新增同组织下单据编码唯一性校验
	 */
	public static void isExistDocTypeSnAdd(String typeSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "select COUNT(1) FROM T_WMS_DOC_TYPE T WHERE T.TYPE_SN=? AND T.DATA_AUTH=? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, typeSn, dataAuth );
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("类型编码已存在", "default_module"));
		}
	}
	
	public static void isExistDocTypeSnUpdate(String typeSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "select COUNT(1) FROM T_WMS_DOC_TYPE T WHERE T.TYPE_SN=? AND T.DATA_AUTH=? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, typeSn, dataAuth );
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("类型编码已存在", "default_module"));
		}
	}
	
	/**
	 * 
	 * @Title: isExistDocDispatchTypeSn 
	 * @author cgc
	 * @date 2022年12月2日上午10:13:22
	 * @Description:同组织下,相同单据编码的收发类型代码唯一性校验
	 */
	public static void isExistDocDispatchTypeSn(String typeSn, String dispatchTypeSn, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "select COUNT(1) FROM T_WMS_DOC_DISPATCH_TYPE WHERE DOC_TYPE_SN=? AND DISPATCH_SN =? AND DATA_AUTH=?";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, typeSn , dispatchTypeSn, dataAuth );
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("收发类型代码已存在", "default_module"));
		}
	}

}
