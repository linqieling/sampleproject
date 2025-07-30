package com.more.mes.base.wms.productbom;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.buss.db.substitute.CoItemReplace;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.materialinfo.BussMaterialInfo;
import com.more.mes.util.log.TableOperateLoger;
/**
 * @Title 替代料公用类
 * @Description 对替代料信息进行增删改查
 * @ClassName BussItemReplace
 * @Author wzy
 * @ChangeLog: 2022-8-15 wzy 创建类
 */
public class BussItemReplace {
	private static final Logger log = LoggerFactory.getLogger(BussMaterialInfo.class);
	 /**
     * @Description: 新增替代料根据替代类型进行校验
     * @Param: dataAuth 组织机构
     * @Param: mainItem 主料料号
     * @Param: replaceItem 替代料
     * @Param: projectNo 工单号
     * @Param: modelCode 产品料号
     * @Param: checkReplaceType 替代料类型
     * @Author: wzy
     * @ChangeLog: 2022-8-15 wzy 创建方法
     */
    public static String checkReplaceType(String dataAuth, String mainItemId, String replaceItemId, String projectNo, String modelCodeId, String replaceType) {
        String sql = "";
        String msg = "";
        int count = 0;
        if ("0".equals(replaceType)) {
        	//全局
            sql = "SELECT COUNT(1) FROM T_CO_ITEM_REPLACE  T WHERE  T.MAIN_ITEM_ID= ?  AND T.REPLACE_ITEM_ID = ?  AND T.DATA_AUTH =?  AND T.REPLACE_TYPE ='0' ";
            count = ServiceFacade.getDaoSupport().queryForInt(sql,new Object[]{mainItemId, replaceItemId, dataAuth});
            if (count > 0) {
                msg = "同一个组织机构下，替换类型为全局，替代料不可重复";
            }
        } else if ("1".equals(replaceType)) {
        	//工单
            sql = "SELECT COUNT(1) FROM T_CO_ITEM_REPLACE  T WHERE  T.MAIN_ITEM_ID= ?  AND T.REPLACE_ITEM_ID = ?  AND T.PROJECT_NO =? AND T.DATA_AUTH =?   AND T.REPLACE_TYPE ='1' ";
            count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{mainItemId, replaceItemId, projectNo, dataAuth});
            if (count > 0) {
                msg = "同一个组织机构下，替换类型为工单，工单不可重复";
            }
        } else {
        	//产品
            sql = "SELECT COUNT(1) FROM T_CO_ITEM_REPLACE  T WHERE  T.MAIN_ITEM_ID= ?  AND T.REPLACE_ITEM_ID = ?  AND T.MODEL_CODE_ID =? AND T.DATA_AUTH =?  AND T.REPLACE_TYPE ='2' ";
            count = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{mainItemId, replaceItemId, modelCodeId, dataAuth});
            if (count > 0) {
                msg = "同一个组织机构下，替换类型为产品，产品不可重复";
            }
        }

        if (count == 0) {
            msg = "OK";
        }

        return msg;
    }
    /**
     * @Description: 新增替代料信息
     * @Param: userPrincipal 当前登录信息
     * @Param: CoItemReplace 替代料实体类
     * @Author: wzy
     * @ChangeLog: 2022-8-15 wzy 创建方法
     */
    public static void saveItemReplce(UserPrincipal userPrincipal, CoItemReplace coItemReplace) {
    	DaoSupport daoSupport = ServiceFacade.getDaoSupport(); 
    	String dataAuth = userPrincipal.getDataAuth(); 
		try {
			CoItemReplace itemReplace = daoSupport.insert(coItemReplace);
			TableOperateLoger.SaveTablerOperateLog(itemReplace.getClass().getAnnotation(Table.class).value(), 
					dataAuth, 
					userPrincipal.getUserId(), userPrincipal.getUserDetails().getName(), 
					"1", JsonKit.toJson(itemReplace), "com.more.mes.base.substitute.BussItemReplace", itemReplace.getId(), "1");
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			log.error("saveItemReplce func exception:"+e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("替代料新增失败", "default_module"));
		}
    }
    
    
    /**
     * @Description: 修改替代料根据替代类型进行校验
     * @Param: checkReplaceType 校验SMT名称唯一性
     * @Author: wzy
     * @ChangeLog: 2022-8-16 wzy 创建方法
     */
    public static String checkReplaceTypeWithEdit(String dataAuth, String mainItemId, 
    		String replaceItemId, String projectNo, String modelCodeId, 
    		String replaceType, String dataId) {
    	DaoSupport daoSupport = ServiceFacade.getDaoSupport(); 
    	String sql = "";
        String msg = "";
        int count = 0;
        if ("0".equals(replaceType)) {
        	//全局
            sql = "SELECT 1 FROM T_CO_ITEM_REPLACE  T WHERE  T.MAIN_ITEM_Id= ?  AND T.REPLACE_ITEM_Id = ?  AND COALESCE(T.ID,'') != ?";
            count = daoSupport.queryForInt(sql, new Object[]{mainItemId, replaceItemId, dataId});
            if (count > 0) {
                msg = "同一个组织机构下，替换类型为全局替代料不可重复";
            }
        } else if ("1".equals(replaceType)) {
        	//工单
            sql = "SELECT 1 FROM T_CO_ITEM_REPLACE  T WHERE  T.MAIN_ITEM_Id= ?  AND T.REPLACE_ITEM_Id = ?  AND T.PROJECT_NO =? AND T.DATA_AUTH =? AND COALESCE(T.ID,'') != ?";
            count = daoSupport.queryForInt(sql, new Object[]{mainItemId, replaceItemId, projectNo, dataAuth, dataId});
            if (count > 0) {
                msg = "同一个组织机构下，替换类型为工单，工单不可重复";
            }
        } else {
        	//产品
            sql = "SELECT 1 FROM T_CO_ITEM_REPLACE  T WHERE  T.MAIN_ITEM_Id= ?  AND T.REPLACE_ITEM_Id = ?  AND T.MODEL_CODE_Id =? AND T.DATA_AUTH =? AND COALESCE(T.ID,'') != ?";
            count = daoSupport.queryForInt(sql, new Object[]{mainItemId, replaceItemId, modelCodeId, dataAuth, dataId});

            if (count > 0) {
                msg = "同一个组织机构下，替换类型为产品，产品不可重复";
            }
        }
        if (count == 0) {
            msg = "OK";
        }
        return msg;
    }
}
