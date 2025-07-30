package com.more.mes.common.page;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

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
 * @ClassName: GetCoItemList
 * @Description: 物料弹出选择框
 * @author wangxiang
 * @date 2022-10-20 10:52:17
 */
public class GetCoItemList  implements FuncService{

  	private final static Log log = LogFactory.getLog(GetCoItemList.class);
    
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
        	String[] titleHeader = {"组织机构","物料料号","物料名称","物料规格","生产分类","物料类别","物料ABC分类"};
    		String[] titleField = {"dataAuth","itemCode","itemName","itemSpec","itemAttr","itemGenre","abcType"};
    		List<Map<String, Object>> listMap = new ArrayList<Map<String,Object>>();
    		for(int i = 0; i < titleHeader.length; i++) {
    			Map<String, Object> map = new HashMap<String, Object>();
    			map.put("headerName", titleHeader[i]);
    			map.put("field", titleField[i]);
    			listMap.add(map);
    		}

    		StringBuffer sb = new StringBuffer();
    		sb.append(" SELECT T1.ID,T1.ITEM_CODE,T1.ITEM_NAME,T1.ITEM_SPEC,T3.NAME AS DATA_AUTH, ");
			sb.append(" V1.VALUE AS ITEM_ATTR,V2.VALUE AS  ITEM_GENRE,V3.VALUE AS ABC_TYPE ");
    		sb.append(" FROM  T_CO_ITEM T1 ");
    		sb.append(" LEFT JOIN T_CO_ITEM_EXTEND T2 ON T1.ID = T2.ITEM_ID ");
    		sb.append(" LEFT JOIN SY_DEPT T3  ON T3.ID = T1.DATA_AUTH ");
    		sb.append(" LEFT JOIN SY_DICT_VAL V1 ON T2.ITEM_ATTR = V1.CODE  AND V1.DICT_CODE='ITEM_ATTR' ");
			sb.append(" LEFT JOIN SY_DICT_VAL V2 ON T2.ITEM_GENRE = V2.CODE  AND V2.DICT_CODE='ITEM_GENRE' ");
			sb.append(" LEFT JOIN SY_DICT_VAL V3 ON T2.ABC_TYPE = V3.CODE  AND V3.DICT_CODE='MATERIAL_ABC_TYPE' ");
    		sb.append(" WHERE T1.DATA_AUTH = :dataAuth ");
    		paramMap.put("dataAuth", dataAuth);
    		//过滤条件
			 if(list != null && list.size() > 0) {
					for(WhereDto whereDto : list) {
						if(StrKit.isNotBlank(whereDto.getPageSearchColNo())) {
							if (whereDto.getPageSearchColNo().trim().equals("itemCode")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T1.ITEM_CODE " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("itemName")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T1.ITEM_NAME " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("itemSpec")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T1.ITEM_SPEC " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("itemAttr")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND V1.CODE " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("itemGenre")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND V2.CODE " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("abcType")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND V3.CODE " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
						}
					}
				}
				PagingResult<CoItemView> pagingResult = context.getDaoSupport().pageForBeanList(sb.toString(),paramMap,page, CoItemView.class);
				return (T) DataUtils.resultPage(pagingResult,listMap,null);
        }catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return DataUtils.fail("查询物料失败" + e.getMessage());
		}
    }
  
    public <T> String getShowValue(T value){
        return "";
    }
  
}

