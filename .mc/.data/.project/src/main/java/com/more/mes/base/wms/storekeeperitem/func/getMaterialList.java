
package com.more.mes.base.wms.storekeeperitem.func;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.buss.db.baseinfo.material.CoItemView;
import com.more.fw.api.buss.orm.CommModelService;
import com.more.fw.api.buss.orm.model.CommSearchDto;
import com.more.fw.api.buss.orm.model.WhereDto;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.pager.McPager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * 
 * @ClassName: getMaterialList
 * @Description: 库管员物料管控列表
 * @author wangxiang
 * @date 2022-10-24 04:31:03
 */
public class getMaterialList implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	//组织机构
    	String dataAuth = context.getUserPrincipal().getDataAuth();
    	CommModelService commModelService = context.getCommModelService(); 
		//前端的查询条件对象
		CommSearchDto commSearchDto = commModelService.getCommSearch(context.getRequest());
		//查询条件
		List<WhereDto> list = commSearchDto.getSearchParaList();
		// 分页对象
		McPager page = commSearchDto.getMcPager();
        Map<String, Object> paramMap = new HashMap<String, Object>();
        if(StrKit.isBlank(dataAuth)) {
        	dataAuth = context.getUserPrincipal().getDataAuth();
        }
        try {
        	String[] titleHeader = {"物料料号","物料名称","物料规格","生产分类","物料类别","物料ABC分类"};
    		String[] titleField = {"itemCode","itemName","itemSpec","itemAttr","itemGenre","abcType"};
    		List<Map<String, Object>> listMap = new ArrayList<Map<String,Object>>();
    		for(int i = 0; i < titleHeader.length; i++) {
    			Map<String, Object> map = new HashMap<String, Object>();
    			map.put("headerName", titleHeader[i]);
    			map.put("field", titleField[i]);
    			listMap.add(map);
    		}
    		StringBuffer sb = new StringBuffer();
    		sb.append(" SELECT T3.ID,T3.ITEM_CODE,T3.ITEM_NAME,T3.ITEM_SPEC, ");
    		sb.append(" V1.VALUE AS ITEM_ATTR,V2.VALUE AS  ITEM_GENRE,V3.VALUE AS  ABC_TYPE ");
    		sb.append(" FROM  T_WMS_ITEM_CONTROL T1 ");
    		sb.append(" LEFT JOIN T_WMS_ITEM_CONTROL_DETAIL t2 on t1.id = t2.CONTROL_ID ");
    		sb.append(" LEFT JOIN T_CO_ITEM T3 ON T2.CONTROL_VALUE = T3.ID ");
    		sb.append(" LEFT JOIN T_CO_ITEM_EXTEND t4 on t3.id = t4.ITEM_ID ");
    		sb.append(" LEFT JOIN SY_DICT_VAL V1 ON T4.ITEM_ATTR = V1.CODE  AND V1.DICT_CODE='ITEM_ATTR' ");
			sb.append(" LEFT JOIN SY_DICT_VAL V2 ON T4.ITEM_GENRE = V2.CODE  AND V2.DICT_CODE='ITEM_GENRE' ");
			sb.append(" LEFT JOIN SY_DICT_VAL V3 ON T4.ABC_TYPE = V3.CODE  AND V3.DICT_CODE='MATERIAL_ABC_TYPE' ");
			sb.append(" WHERE T2.CONTROL_TYPE='2' ");
//    		sb.append(" WHERE T1.DATA_AUTH = :dataAuth ");
//    		sb.append(" AND  T2.CONTROL_TYPE='2' ");
//    		paramMap.put("dataAuth", dataAuth);
    		//过滤条件
			 if(list != null && list.size() > 0) {
					for(WhereDto whereDto : list) {
						if(StrKit.isNotBlank(whereDto.getPageSearchColNo())) {
							if (whereDto.getPageSearchColNo().trim().equals("id")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T1.ID " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
						}
					}
				}
				
				PagingResult<CoItemView> pagingResult = context.getDaoSupport().pageForBeanList(sb.toString(),paramMap,page, CoItemView.class);
				return (T) DataUtils.resultPage(pagingResult,listMap,null);
        }catch (Exception e) {
			e.printStackTrace();
			return DataUtils.fail("查询物料失败" + e.getMessage());
		}
    }
}
