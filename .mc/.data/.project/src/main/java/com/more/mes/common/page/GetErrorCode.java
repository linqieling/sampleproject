
package com.more.mes.common.page;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.badcode.CoErrorCode;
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
 * @ClassName: GetErrorCode
 * @Description: 不良代码公共页面
 * @author wangxiang
 * @date 2022-11-25 14:46:38
 */
public class GetErrorCode implements FuncService
{
    private static final Logger log = LoggerFactory.getLogger(GetErrorCode.class);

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
        	String[] titleHeader = {"组织机构","不良代码","不良名称","不良类型","不良等级","不良描述"};
    		String[] titleField = {"dataAuth","errorCode","errorName","errorType","errorLevel","errorDesc"};
    		List<Map<String, Object>> listMap = new ArrayList<Map<String,Object>>();
    		for(int i = 0; i < titleHeader.length; i++) {
    			Map<String, Object> map = new HashMap<String, Object>();
    			map.put("headerName", titleHeader[i]);
    			map.put("field", titleField[i]);
    			listMap.add(map);
    		}
    		StringBuffer sb = new StringBuffer();
    		sb.append(" SELECT T.ID,T5.NAME DATA_AUTH, T.ERROR_CODE, T.ERROR_NAME,V1.VALUE AS ERROR_TYPE,  ");
    		sb.append(" T.STATUS, T.ERROR_CLASS, T.ERROR_DESC ,  V3.VALUE AS ERROR_LEVEL  ");
    		sb.append(" FROM T_CO_ERROR_CODE T   ");
    		sb.append(" LEFT JOIN SY_DICT_VAL V1 ON V1.CODE = T.ERROR_TYPE AND V1.DICT_CODE = 'ERROR_TYPE' ");
    		sb.append(" LEFT JOIN SY_DICT_VAL V2 ON V2.CODE = T.STATUS AND V2.DICT_CODE = 'IS_WORK'  ");
    		sb.append(" LEFT JOIN SY_DICT_VAL V3 ON V3.CODE = T.ERROR_LEVEL AND V3.DICT_CODE = 'ERROR_LEVEL' ");
    		sb.append(" LEFT JOIN SY_DEPT T5 ON T5.ID = T.DATA_AUTH   ");
    		sb.append(" WHERE T.DATA_AUTH = :dataAuth   AND T.STATUS = 'Y'  ");
    		paramMap.put("dataAuth", dataAuth);
    		//过滤条件
			 if(list != null && list.size() > 0) {
					for(WhereDto whereDto : list) {
						if(StrKit.isNotBlank(whereDto.getPageSearchColNo())) {
							if (whereDto.getPageSearchColNo().trim().equals("errorCode")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T.ERROR_CODE " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("errorName")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T.ERROR_NAME " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
						}
					}
				}
				
				PagingResult<CoErrorCode> pagingResult = context.getDaoSupport().pageForBeanList(sb.toString(),paramMap,page, CoErrorCode.class);
				return (T) DataUtils.resultPage(pagingResult,listMap,null);
        }catch (Exception e) {
			e.printStackTrace();
			return DataUtils.fail("查询不良代码失败" + e.getMessage());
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
