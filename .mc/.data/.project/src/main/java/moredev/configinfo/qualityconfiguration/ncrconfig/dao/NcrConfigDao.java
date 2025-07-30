package moredev.configinfo.qualityconfiguration.ncrconfig.dao;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

public class NcrConfigDao {

	/**
	 * 
	 * @Title: isExistAddNcrConfig 
	 * @author cgc
	 * @date 2023年3月15日上午10:45:36
	 * @Description:新增NCR生成配置唯一性校验
	 */
	public static void isExistAddNcrConfig(String addType, String itemModel, String itemCodeId,
			String dataAuth) {      
		String sql = " select  COUNT(1)  FROM  T_QM_NCR_ITEM where ADD_TYPE = ? AND DATA_AUTH = ? ";
		if(!StrKit.isBlank(itemModel)) {
			sql += "AND ITEM_MODEL = ? ";  
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			int count = daoSupport.queryForInt(sql, addType , dataAuth, itemModel);
			if (count > 0) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("NCR自动生成配置已存在", "default_module"));
			}
		}else if(!StrKit.isBlank(itemCodeId)) {
			sql += "AND ITEM_CODE_ID = ? ";
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			int count = daoSupport.queryForInt(sql, addType , dataAuth, itemCodeId);
			if (count > 0) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("NCR自动生成配置已存在", "default_module"));
			}
		}
	}
	
	/**
	 * 
	 * @Title: isExistEditNcrConfig 
	 * @author cgc
	 * @date 2023年3月15日上午10:55:54
	 * @Description:修改NCR生成配置唯一性校验
	 */
	public static void isExistEditNcrConfig(String addType, String itemModel, String itemCodeId,
			String dataAuth, String id) {      
		String sql = " select  COUNT(1)  FROM  T_QM_NCR_ITEM where ADD_TYPE = ? AND DATA_AUTH = ? AND ID != ? ";
		if(!StrKit.isBlank(itemModel)) {
			sql += "AND ITEM_MODEL = ? ";  
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			int count = daoSupport.queryForInt(sql, addType , dataAuth, id, itemModel);
			if (count > 0) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("NCR自动生成配置已存在", "default_module"));
			}
		}else if(!StrKit.isBlank(itemCodeId)) {
			sql += "AND ITEM_CODE_ID = ? ";
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			int count = daoSupport.queryForInt(sql, addType , dataAuth, id, itemCodeId);
			if (count > 0) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("NCR自动生成配置已存在", "default_module"));
			}
		}
	}
}
