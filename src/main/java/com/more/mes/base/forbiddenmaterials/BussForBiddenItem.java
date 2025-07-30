package com.more.mes.base.forbiddenmaterials;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.forbiddenmaterials.CoItemForbiddenSub;
import com.more.fw.sdk.ServiceFacade;

/**
 * @Title 禁用料公用类
 * @Description 对禁用料信息进行增删改查
 * @ClassName BussforbiddenItem
 * @Author wzy
 * @ChangeLog: 2022-8-18 wzy 创建类
 */
public class BussForBiddenItem {
	private static final Logger log = LoggerFactory.getLogger(BussForBiddenItem.class);
	/**
	 * @Description: 新增禁用料根据替代类型进行校验
	 * @Param: dataAuth 组织机构
	 * @Param: itemCode 物料料号
	 * @Param: projectNo 工单号
	 * @Param: modelCode 产品料号
	 * @Param: forbiddenType 替代料类型
	 * @Author: wzy
	 * @ChangeLog: 2022-8-18 wzy 创建方法
	 */
	public static String  checkForbiddenType(String dataAuth,String itemCode ,
			String projectNo,String modelCode,String forbiddenType) {
	String sql="";
	String msg ="";
	int count =0;
		if(forbiddenType.equals("1")) {//全局
			 sql = "SELECT T.ID FROM T_CO_ITEM_FORBIDDEN  T WHERE  T.ITEM_CODE= ?  AND T.DATA_AUTH  = ? ";
			 count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { itemCode,dataAuth });
			 if(count>0) {
				 msg="同一个组织机构下，禁用类型为全局禁用料不可重复";
			 }
		}else if(forbiddenType.equals("2")) {//工单
			 sql = "SELECT T.ID FROM T_CO_ITEM_FORBIDDEN  T WHERE  T.ITEM_CODE= ?    AND T.PROJECT_NO =?  AND T.DATA_AUTH =?";
			 count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { itemCode,projectNo,dataAuth });
			 if(count>0) {
				 msg="同一个组织机构下，禁用类型为工单，工单不可重复";
			 }
		}else {//产品
			 sql = "SELECT T.ID FROM T_CO_ITEM_FORBIDDEN  T WHERE  T.ITEM_CODE= ?   AND T.MODEL_CODE =? AND T.DATA_AUTH =?";
			 count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { itemCode,modelCode,dataAuth });
		
			 if(count>0) {
				 msg="同一个组织机构下，禁用类型为产品，产品不可重复";
			 }
		}

	if(count==0) {
		msg="OK";
	}
		
		return msg;
	}	
	
	/**
	 * @Description: 修改禁用料根据替代类型进行校验
	 * @Param: dataAuth 组织机构
	 * @Param: itemCode 物料料号
	 * @Param: projectNo 工单号
	 * @Param: modelCode 产品料号
	 * @Param: forbiddenType 替代料类型
	 * @Param: dataId 数据id
	 * @Author: wzy
	 * @ChangeLog: 2022-8-18 wzy 创建方法
	 */
	public static String  checkForbiddenTypeWithEdit(String dataAuth,String itemCode ,
			String projectNo,String modelCode,String forbiddenType,String dataId) {
	String sql="";
	String msg ="";
	
	int count =0;
		if(forbiddenType.equals("1")) {//全局
			 sql = "SELECT T.ID FROM T_CO_ITEM_FORBIDDEN  T WHERE  T.ITEM_CODE= ?  AND T.DATA_AUTH  = ?  AND COALESCE(T.ID,'') != ? ";
			 count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { itemCode,dataAuth ,dataId});
			 if(count>0) {
				 msg="同一个组织机构下，禁用类型为全局禁用料不可重复";
			 }
		}else if(forbiddenType.equals("2")) {//工单
			 sql = "SELECT T.ID FROM T_CO_ITEM_FORBIDDEN  T WHERE  T.ITEM_CODE= ?    AND T.PROJECT_NO =?  AND T.DATA_AUTH =?  AND COALESCE(T.ID,'') != ? ";
			 count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { itemCode,projectNo,dataAuth ,dataId});
			 if(count>0) {
				 msg="同一个组织机构下，禁用类型为工单，工单不可重复";
			 }
		}else {//产品
			 sql = "SELECT T.ID FROM T_CO_ITEM_FORBIDDEN  T WHERE  T.ITEM_CODE= ?   AND T.MODEL_CODE =? AND T.DATA_AUTH =?  AND COALESCE(T.ID,'') != ?";
			 count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] { itemCode,modelCode,dataAuth ,dataId });
		
			 if(count>0) {
				 msg="同一个组织机构下，禁用类型为产品，产品不可重复";
			 }
		}

	if(count==0) {
		msg="OK";
	}
		
		return msg;
	}
	/**
	 * @Description: 获取子表明细信息
	 * @Param: dataId 禁用料id
	 * @Author: wzy
	 * @ChangeLog: 2022-8-19 wzy 创建方法
	 */
	public static List<CoItemForbiddenSub>  querySubInfoById(String dataId) {
		
		 String sql = " SELECT ID FROM T_CO_ITEM_FORBIDDEN_SUB WHERE IF_ID =? ";
		 return ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[] {dataId}, CoItemForbiddenSub.class);
		
	}
}
