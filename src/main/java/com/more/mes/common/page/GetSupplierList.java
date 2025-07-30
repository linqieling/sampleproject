
package com.more.mes.common.page;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.supcusinfo.CoSupplier;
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
 * @ClassName: GetSupplierList
 * @Description: 供应商公共页
 * @author wangxiang
 * @date 2022-11-25 14:47:19
 */
public class GetSupplierList implements FuncService
{
    private static final Logger log = LoggerFactory.getLogger(GetSupplierList.class);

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
        	String[] titleHeader = {"组织机构","供应商编码","供应商名称","供应商简称"};
    		String[] titleField = {"dataAuth","supplierCode","supplierName","supplierShortname"};
    		List<Map<String, Object>> listMap = new ArrayList<Map<String,Object>>();
    		for(int i = 0; i < titleHeader.length; i++) {
    			Map<String, Object> map = new HashMap<String, Object>();
    			map.put("headerName", titleHeader[i]);
    			map.put("field", titleField[i]);
    			listMap.add(map);
    		}
    		StringBuffer sb = new StringBuffer();
    		sb.append(" SELECT T1.id,t2.name as DATA_AUTH ,t1.SUPPLIER_CODE,t1.SUPPLIER_NAME,");
    		sb.append(" t1.SUPPLIER_SHORTNAME,t1.SUPPLIER_PHONE,t1.SUPPLIER_ADDRESS   ");
    		sb.append(" FROM  T_CO_SUPPLIER T1 ");
    		sb.append(" LEFT JOIN SY_DEPT T2  ON T2.ID = T1.DATA_AUTH ");
    		sb.append(" WHERE T1.DATA_AUTH = :dataAuth ");
    		paramMap.put("dataAuth", dataAuth);
    		//过滤条件
			 if(list != null && list.size() > 0) {
					for(WhereDto whereDto : list) {
						if(StrKit.isNotBlank(whereDto.getPageSearchColNo())) {
							if (whereDto.getPageSearchColNo().trim().equals("supplierCode")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T1.SUPPLIER_CODE " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("supplierName")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T1.SUPPLIER_NAME " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
						}
					}
				}
				
				PagingResult<CoSupplier> pagingResult = context.getDaoSupport().pageForBeanList(sb.toString(),paramMap,page, CoSupplier.class);
				return (T) DataUtils.resultPage(pagingResult,listMap,null);
        }catch (Exception e) {
			e.printStackTrace();
			return DataUtils.fail("查询供应商失败" + e.getMessage());
		}
    }

    /**
     * 公用列表控件，在修改查看页面时，通过数据库保存的值获取页面显示值
     * @param value 数据库保存的值
     * @return  页面显示值
     */
    public <T> String getShowValue(T value) {
        return "";
    }

}
