package com.more.mes.base.datacenter.topofdullperiod.service;

import com.more.mes.base.datacenter.topofdullperiod.controller.vo.TopOfDullnfoVo;
import com.more.mes.base.datacenter.topofdullperiod.dao.TopOfDullInfoDao;

import java.util.List;
import java.util.Map;

/**
 * @Title 查询库存呆滞报表top信息
 * @Description 查询库存呆滞top报表信息
 * @ClassName TopOfDullInfoService
 * @Author zwn
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-12-8 zwn 创建类 
 */
public class TopOfDullInfoService {
	
	
	/**查询呆滞top情况
	 * @param whCode  仓库
	 * @param itemArr  生产分类
	 * @param itemGenre  物料分组
	 * @param itemType  存货类别
	 * @param abcType  ABC类
	 * @return
	 */
	public List<TopOfDullnfoVo> findTopDull(String whCode, String itemAttr, String itemGenre, String itemType,
											String abcType, String dataAuth, String instockTime, Map<String, Object> map) {
		TopOfDullInfoDao topdull= new TopOfDullInfoDao();
		
		return topdull.queryTopDull(whCode, itemAttr, itemGenre, itemType, abcType, dataAuth,instockTime,map);
		
		
	
	}

}
