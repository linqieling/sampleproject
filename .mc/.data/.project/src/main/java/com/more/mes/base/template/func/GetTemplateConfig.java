
package com.more.mes.base.template.func;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import com.alibaba.fastjson.JSONObject;
import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.buss.orm.CommModelService;
import com.more.fw.api.buss.orm.model.CommSearchDto;
import com.more.fw.api.buss.orm.model.WhereDto;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.pager.McPager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;
import com.more.mes.common.utils.tools.DataUtils;

import net.bytebuddy.asm.Advice.This;
/**
 * 条码打印--获取模板配置信息
 * 
 * @author 罗青寒
 *
 */
public class GetTemplateConfig implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
	private final Log log = LogFactory.getLog(This.class);
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
//    	HttpServletRequest request = context.getRequest();
//    	String jsonStr = context.getRequestPostData(request);
//    	JSONObject jsonObject = new JSONObject(jsonStr);
//		String typeId = jsonObject.optString("typeId");
//		String labelType = jsonObject.optString("labelType");
//		String isDocFlag = jsonObject.optString("isDocFlag");
//		String dataAuth = context.getUserPrincipal().getDataAuth();
//		try {
//			//查询模板配置信息
//			BussTemplateDao bussTemplateDao = new BussTemplateDao();
//			List<Map<String,Object>> printerTemplateInfo = bussTemplateDao.getPrinterTemplateInfo(dataAuth, typeId, isDocFlag, labelType);
//			return (T)Result.success("查询成功",printerTemplateInfo);
//		} catch (Exception e) {
//			// TODO: handle exception
//			log.error("查询失败，请检查参数"+e.getMessage());
//			return (T)Result.fail("查询失败，请检查参数"+e.getMessage());
//		}
    	//组织机构
    	String dataAuth = context.getUserPrincipal().getDataAuth();
    	String jsonStr = context.getRequestPostData();
    	JSONObject jsonObj =  JSONObject.parseObject(jsonStr);
    	String addType = (String) jsonObj.get("addType");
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
        	String[] titleHeader = {"模板名称","模板类型","模板分类"};
    		String[] titleField = {"labelName","labelType","labelSort"};
    		List<Map<String, Object>> listMap = new ArrayList<Map<String,Object>>();
    		for(int i = 0; i < titleHeader.length; i++) {
    			Map<String, Object> map = new HashMap<String, Object>();
    			map.put("headerName", titleHeader[i]);
    			map.put("field", titleField[i]);
    			listMap.add(map);
    		}

    		StringBuffer sb = new StringBuffer();
    		sb.append(" SELECT T.ID ,T.LABEL_NAME ,T1.VALUE LABEL_TYPE,T2.VALUE LABEL_SORT ");
			sb.append(" FROM T_CO_LABEL_TEMPLATE T ");
    		sb.append(" LEFT JOIN SY_DICT_VAL T1 ON T1.CODE = T.LABEL_TYPE AND T1.DICT_CODE = 'LABEL_TYPE' ");
    		sb.append(" LEFT JOIN SY_DICT_VAL T2 ON T2.CODE = T.LABEL_SORT AND T2.DICT_CODE = 'LABEL_SORT' ");
    		sb.append(" WHERE T.DATA_AUTH = :dataAuth ");
			if ("4".equals(addType)) {
				sb.append(" AND T.DOC_FLAG = 'Y' ");
			} else {
				sb.append(" AND T.DOC_FLAG = 'N' ");
			}
    		paramMap.put("dataAuth", dataAuth);
    		//过滤条件
			 if(list != null && list.size() > 0) {
					for(WhereDto whereDto : list) {
						if(StrKit.isNotBlank(whereDto.getPageSearchColNo())) {
							if (whereDto.getPageSearchColNo().trim().equals("labelName")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T.LABEL_NAME " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("labelType")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T1.VALUE " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("labelSort")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T2.VALUE " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
						}
					}
				}
				PagingResult<LabelTemplate> pagingResult = context.getDaoSupport().pageForBeanList(sb.toString(),paramMap,page, LabelTemplate.class);
				return (T) DataUtils.resultPage(pagingResult,listMap,null);
        }catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return DataUtils.fail("查询失败" + e.getMessage());
		}
    
	}
}
