package moredev.configinfo.applicationconfiguration.standardworking.web.handler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * @ClassName  生产节拍公共类
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月1日下午5:13:53
 */
public class BussCoStandardTime {
	/**@Description: 查询生产节拍 
	 * @param id 主键
	 * @param productStep 生产阶别
	 * @param productSide 生产面别
	 * @param modelCode 物料料号
	 * @param areaSn   生产线别
	 * @param trackType SMT轨道
	 * @param dataAuth 组织机构
	 * @return
	 * @return Boolean
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月1日 下午3:21:00
	 */
	public List<Map<String, Object>> queryStandardTime(String id,String areaType, String productStep, String productSide,String modelCode, String areaSn, String trackType, String dataAuth)
	{		
		List<Object> list=new ArrayList<Object>();
		String sqlWhere="";
		String sql ="select *\r\n" + 
				"  from (SELECT T.ID,\r\n" + 
				"               T.DATA_AUTH,\r\n" + 
				"               T.AREA_SN,\r\n" + 
				"               T.AREA_TYPE,\r\n" + 
				"               T.PRODUCT_STEP,\r\n" + 
				"               T.MODEL_CODE_ID,\r\n" + 
				"               T.STANDARD_TIME,\r\n" + 
				"               T.PRODUCT_SIDE,\r\n" + 
				"               T.CHANGE_TIME,\r\n" + 
				"               T.TECHNICS_ID,\r\n" + 
				"               T.IS_SCHEDULE,\r\n" + 
				"               T.TRACK_TYPE,\r\n" + 
				"               B.ITEM_CODE_ID\r\n" +  
				"          FROM T_CO_STANDARD_TIME T\r\n" + 
				"          left join T_CO_BOM B\r\n" + 
				"            on T.MODEL_CODE_ID = B.ID) T\r\n" +
				" where 1=1 ";
		
		if(StrKit.isNotBlank(dataAuth)) 
		{
			sqlWhere += "AND DATA_AUTH= ? ";
			list.add(dataAuth);
		}
		if(StrKit.isNotBlank(areaType)) 
		{
			sqlWhere += "AND AREA_TYPE= ? ";
			list.add(areaType);
		}
		if(StrKit.isNotBlank(productStep)) 
		{
			sqlWhere += "AND PRODUCT_STEP= ? ";
			list.add(productStep);
		}
		if(StrKit.isNotBlank(modelCode))
		{
			sqlWhere += "AND ITEM_CODE_ID= ? ";
			list.add(modelCode);
		}
		if(StrKit.isNotBlank(productSide)) 
		{
			sqlWhere += "AND PRODUCT_SIDE= ? ";
			list.add(productSide);
		}
		if(StrKit.isNotBlank(areaSn)) 
		{
			sqlWhere += "AND AREA_SN= ? ";
			list.add(areaSn);
		}
		if(StrKit.isNotBlank(trackType)) 
		{
			sqlWhere += "AND TRACK_TYPE= ? ";
			list.add(trackType);
		}
		if(StrKit.isNotBlank(id)) 
		{
			sqlWhere += "AND ID NOT IN (?)";
			list.add(id);
		}
		List<Map<String, Object>> StandardTimeList = ServiceFacade.getDaoSupport().queryForMapList(sql + sqlWhere,list.toArray());
		return StandardTimeList;
	}

	public List<Map<String, Object>> getSmtByArenSn(String areaSn, String areaType, String dataAuth) 
	{
		String  sql ="select * from T_CO_AREA where AREA_SN=? AND AREA_TYPE=? AND DATA_AUTH=? ";
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,areaSn,areaType,dataAuth);
		return list;
	}

	public List<Map<String, Object>> getSmtByArenSn(String modelCodeId)
	{
		String  sql ="select ITEM_CODE_ID from T_CO_BOM where id=? ";
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,modelCodeId);		
		return list;
	}
	
	/**
	 * 根据区域类型和生产阶别查找线体或者车间中心
	 * @param areaType
	 * @param productStep
	 * @return
	 */
	public List<Map<String, Object>> getAreaSNByStepAndType(String areaType,String productStep) 
	{	
		String  sql ="select * from T_CO_AREA where area_type=? AND product_step=? ";
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,areaType,productStep);		
		return list;
	}

}
