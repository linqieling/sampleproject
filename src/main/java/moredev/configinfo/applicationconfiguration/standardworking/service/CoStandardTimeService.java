package moredev.configinfo.applicationconfiguration.standardworking.service;

import java.util.List;
import java.util.Map;

import com.more.fw.common.tools.StrKit;

import moredev.configinfo.applicationconfiguration.standardworking.web.handler.BussCoStandardTime;

public class CoStandardTimeService
{
	BussCoStandardTime bussCoStandardTime = new BussCoStandardTime();

	/**
	 * @Description: 查询生产节拍
	 * @param id          主键
	 * @param productStep 生产阶别
	 * @param productSide 生产面别
	 * @param modelCode   物料料号
	 * @param areaSn      生产线别
	 * @param trackType   SMT轨道
	 * @param dataAuth    组织机构
	 * @return
	 * @return Boolean
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月1日 下午3:21:00
	 */
	public List<Map<String, Object>> queryStandardTime(String id,String areaType, String productStep, String productSide, String modelCode, String areaSn, String trackType, String dataAuth)
	{
		List<Map<String, Object>> standardTime = bussCoStandardTime.queryStandardTime(id,areaType, productStep, productSide, modelCode, areaSn, trackType, dataAuth);
		return standardTime;
	}

	public List<Map<String, Object>> getSmtByArenSn(String areaSn, String areaType, String dataAuth)
	{
		List<Map<String, Object>> list = bussCoStandardTime.getSmtByArenSn(areaSn, areaType, dataAuth);
		return list;
	}

	public String queryItemId(String modelCodeId)
	{
		List<Map<String, Object>> list = bussCoStandardTime.getSmtByArenSn(modelCodeId);
		String itemCodeId = StrKit.toString(list.get(0).get("ITEM_CODE_ID"));
		return itemCodeId;
	}

	/**
	 * 根据区域类型和生产阶别查找线体或者车间中心
	 * 
	 * @param areaType
	 * @param productStep
	 * @return
	 */
	public List<Map<String, Object>> getAreaSNByStepAndType(String areaType, String productStep)
	{
		List<Map<String, Object>> list = bussCoStandardTime.getAreaSNByStepAndType(areaType, productStep);
		return list;
	}
}
