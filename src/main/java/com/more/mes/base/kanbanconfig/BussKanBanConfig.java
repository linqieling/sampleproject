package com.more.mes.base.kanbanconfig;

import java.util.List;

import com.more.buss.db.kanban.KanbanConfig;
import com.more.buss.db.kanban.KanbanConfigDetail;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;
import com.more.mes.util.db.EnumDbType;

import moredev.configinfo.applicationconfiguration.kanbanconfig.model.vo.HeadUser;

/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2022年11月15日 下午3:22:50
 * @description
 */
public class BussKanBanConfig {
	
	/**  
	* @Title: queryArealistByItem  
	* @Description: 获取区域编码的下拉框
	* @param @param areaType
	* @param @param dataAuth
	* @param @return    参数  
	* @return SelectorDataSourceVo    返回类型  
	* @Author: cgc
	* @throws  
	*/  
	public List<SelectorDataSourceVo> queryArealistByItem(String areaType, String dataAuth) {

		List<SelectorDataSourceVo> dataList = ServiceFacade.getDaoSupport().queryForBeanList(
				"SELECT T.AREA_SN AS LABEL,T.ID AS VALUE FROM T_CO_AREA T WHERE T.AREA_TYPE = ? AND T.DATA_AUTH =? ORDER BY T.AREA_SN",
				new Object[] { String.valueOf(Integer.parseInt(areaType) - 1), dataAuth }, SelectorDataSourceVo.class);
		return dataList;
	}
	
	/**  
	* @Title: queryWmsArealistByItem  
	* @Description: 获取区域编码的下拉框
	* @param @param dataAuth
	* @param @return    参数  
	* @return SelectorDataSourceVo    返回类型  
	* @throws  
	* @Author: cgc
	*/  
	public List<SelectorDataSourceVo> queryWmsArealistByItem(String dataAuth) {
			List<SelectorDataSourceVo> dataList = ServiceFacade.getDaoSupport().queryForBeanList(
				"SELECT T.AREA_SN AS LABEL,T.ID AS VALUE FROM T_WMS_AREA T WHERE  AREA_TYPE = '1' AND T.DATA_AUTH =?",
				new Object[] { dataAuth }, SelectorDataSourceVo.class);
			return dataList;
	}
	
	/**  
	* @Title: isExistKanbanConfigCode  
	* @Description: 新增校验看板配置编码唯一性
	* @param @param kanbanCode
	* @param @param dataAuth
	* @param @return    参数  
	* @throws  
	* @Author: cgc
	*/ 
	public static void isExistKanbanConfigCode(String kanbanCode, String dataAuth) {
		// TODO Auto-generated method stub
		// 37828 【看板配置】所有组织机构下的看板编码是唯一的，需要进行重复性校验 去掉组织机构查询条件
		String sql = "select COUNT(1) FROM T_CO_KANBAN_CONFIG  T WHERE T.KANBAN_CODE  = ? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, kanbanCode);
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("看板编码已经存在，请更换", "default_module"));
		}
	}
	
	/**  
	* @Title: isExistKanbanConfigName  
	* @Description: 新增校验看板配置名称唯一性
	* @param @param kanbanName
	* @param @param dataAuth
	* @param @return    参数  
	* @throws  
	* @Author: cgc
	*/ 
	public static void isExistKanbanConfigName(String kanbanName, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "select COUNT(1) FROM T_CO_KANBAN_CONFIG  T WHERE T.KANBAN_NAME  = ? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, kanbanName );
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("看板名称已经存在，请更换", "default_module"));
		}
	}
	
	/**  
	* @Title: isExistKanbanConfigCodeEdit  
	* @Description: 修改校验看板配置编码唯一性
	* @param @param kanbanCode
	* @param @param dataAuth
	* @param @return    参数  
	* @throws  
	*/ 
	public static void isExistKanbanConfigCodeEdit(String kanbanCode, String dataAuth ,String id) {
		// TODO Auto-generated method stub
		String sql = "select COUNT(1) FROM T_CO_KANBAN_CONFIG  T WHERE T.KANBAN_CODE  = ? AND T.ID != ? ";
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, kanbanCode, id);
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("看板编码已经存在，请更换", "default_module"));
		}
	}
	
	/**  
	* @Title: isExistKanbanConfigNameEdit  
	* @Description: 修改校验看板配置名称唯一性
	* @param @param kanbanName
	* @param @param dataAuth
	* @param @return    参数  
	* @throws  
	*/ 
	public static void isExistKanbanConfigNameEdit(String kanbanName, String dataAuth ,String id) {
		// TODO Auto-generated method stub
		String sql = "";
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName()))  {
			sql = "select COUNT(1) FROM T_CO_KANBAN_CONFIG  T WHERE T.KANBAN_CODE  = ? AND T.DATA_AUTH=? AND coalesce(T.ID,cast(0 AS VARCHAR)) != ? ";
		}else {
			sql = "select COUNT(1) FROM T_CO_KANBAN_CONFIG  T WHERE T.KANBAN_NAME  = ? AND T.DATA_AUTH=? AND nvl(T.ID,0) != ?";
		}
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int count = daoSupport.queryForInt(sql, kanbanName, dataAuth ,id);
		if(count > 0 ) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("看板名称已经存在，请更换", "default_module"));
		}
	}
	
	/**  
	* @Title: queryKanbanConfigInfoById  
	* @Description: 根据ID查询看板配置信息
	* @param @param Id 
	*/ 
	public static KanbanConfig queryKanbanConfigInfoById(String id) {
		KanbanConfig kanbanConfig = ServiceFacade.getDaoSupport().queryForBean("SELECT * FROM T_CO_KANBAN_CONFIG T WHERE T.ID = ? ",
				new Object[] { id }, KanbanConfig.class);
		return kanbanConfig;
	}
	
	/**  
	* @Title: queryKanbanConfigDetailById  
	* @Description: 根据ID查询看板配置明细信息
	* @param @param Id 
	*/ 
	public static List<KanbanConfigDetail> queryKanbanConfigDetailById(String id) {		
	       String selectSql = "SELECT * FROM T_CO_KANBAN_CONFIG_DETAIL T WHERE T.CODE = ? " ;
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<KanbanConfigDetail> kanbanConfigDetails = daoSupport.queryForBeanList(selectSql, new Object[] { id },KanbanConfigDetail.class);
		return kanbanConfigDetails;
	}
	/**  
	* @Title: queryHeadUserByName  
	* @Description: 根据Name查询负责人
	* @param @param Name 
	*/ 
	public static HeadUser queryHeadUserByName(String name) {
		HeadUser headUser = ServiceFacade.getDaoSupport().queryForBean("SELECT T.LOGIN_NAME,T.NAME FROM SY_USER T WHERE T.ID = ? ",
				new Object[] { name }, HeadUser.class);
		return headUser;
	}
	
	
}
