
package com.more.mes.common.page;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.sampleinfo.QmTestItem;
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
 * @ClassName: GetTestProject
 * @Description: 检验项目公共类
 * @author wangxiang
 * @date 2022-11-25 14:47:34
 */
public class GetTestProject  implements FuncService
{
    private static final Logger log = LoggerFactory.getLogger(GetTestProject.class);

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
        	String[] titleHeader = {"组织机构","检验阶别","项目代码","项目名称","值域","上限值","下限值","单位","设备类型","检验顺序","检验方法","项目类型","检验内容"};
    		String[] titleField = {"dataAuth","testStep","testItemSn","testItemName","testRange","maxValue","minValue","testUnit","testDeviceType","testOrder","testWay","testItemType","testContent"};
    		List<Map<String, Object>> listMap = new ArrayList<Map<String,Object>>();
    		for(int i = 0; i < titleHeader.length; i++) {
    			Map<String, Object> map = new HashMap<String, Object>();
    			map.put("headerName", titleHeader[i]);
    			map.put("field", titleField[i]);
    			listMap.add(map);
    		}
    		StringBuffer sb = new StringBuffer();
    		sb.append(" SELECT   T.ID , T.TEST_ITEM_SN,T6.NAME DATA_AUTH,T4.VALUE AS TEST_STEP,   ");
    		sb.append(" T.TEST_ITEM_NAME,T8.VALUE AS TEST_RANGE,T.MAX_VALUE,T.MIN_VALUE, T7.VALUE AS TEST_UNIT,    ");
    		sb.append(" T2.VALUE AS TEST_DEVICE_TYPE,T.TEST_DEVICE_TYPE AS TEST_DEVICE_TYPE_VALUE, ");
    		sb.append(" T.TEST_ORDER,T3.VALUE AS TEST_WAY,T.TEST_WAY AS TEST_WAY_VALUE, ");
    		sb.append(" T.TEST_ITEM_TYPE AS TEST_ITEM_TYPE_VALUE, T5.VALUE AS TEST_ITEM_TYPE,  ");
    		sb.append(" T.TEST_RANGE AS TEST_RANGE_VALUE, T.TEST_UNIT AS UNIT ,  ");
    		sb.append(" T.TEST_CONTENT, COALESCE(T.UPLOADFILE_FLAG, 'N') UPLOADFILE_FLAG    ");
    		sb.append(" FROM  T_QM_TEST_ITEM T  ");
    		sb.append(" LEFT JOIN SY_DICT_VAL T2 ON T.TEST_DEVICE_TYPE = T2.CODE AND T2.DICT_CODE = 'DEVICE_TYPE'     ");
    		sb.append(" LEFT JOIN SY_DEPT T6 ON T.DATA_AUTH = T6.ID    ");
    		sb.append(" LEFT JOIN SY_DICT_VAL T3 ON T.TEST_WAY = T3.CODE AND T3.DICT_CODE = 'TEST_WAY'   ");
    		sb.append(" LEFT JOIN SY_DICT_VAL T4 ON T.TEST_STEP = T4.CODE   AND T4.DICT_CODE = 'TEST_STEP'       ");
    		sb.append(" LEFT JOIN SY_DICT_VAL T5 ON T.TEST_ITEM_TYPE = T5.CODE  AND T5.DICT_CODE = 'TEST_ITEM_TYPE'    ");
    		sb.append(" LEFT JOIN SY_DICT_VAL T8 ON T.TEST_RANGE = T8.CODE  AND T8.DICT_CODE = 'TEST_RANGE'      ");
    		sb.append(" LEFT JOIN SY_DICT_VAL T7 ON T.TEST_UNIT = T7.CODE  AND T7.DICT_CODE = 'TEST_UNIT'   ");
    		sb.append(" WHERE 1 = 1   AND T.DATA_AUTH = :dataAuth ");
    		paramMap.put("dataAuth", dataAuth);
    		//过滤条件
			 if(list != null && list.size() > 0) {
					for(WhereDto whereDto : list) {
						if(StrKit.isNotBlank(whereDto.getPageSearchColNo())) {
							if (whereDto.getPageSearchColNo().trim().equals("testItemType")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T.TEST_ITEM_TYPE " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("testStep")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T.TEST_STEP " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("testItemSn")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T.TEST_ITEM_SN " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("testItemName")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T.TEST_ITEM_NAME " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
						}
					}
				}
				
				PagingResult<QmTestItem> pagingResult = context.getDaoSupport().pageForBeanList(sb.toString(),paramMap,page, QmTestItem.class);
				return (T) DataUtils.resultPage(pagingResult,listMap,null);
        }catch (Exception e) {
			e.printStackTrace();
			return DataUtils.fail("查询检验项目失败" + e.getMessage());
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
