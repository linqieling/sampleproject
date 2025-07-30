
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.buss.orm.CommModelService;
import com.more.fw.api.buss.orm.model.CommSearchDto;
import com.more.fw.api.buss.orm.model.WhereDto;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.pager.McPager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;
import com.more.mes.common.utils.tools.DataUtils;

import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;
/**
 * 
 * @ClassName: InitQualityInspectionData
 * @Description: IQC检验 单据列表查询
 * @author wangxiang
 * @date 2022-11-03 17:52:59
 */
public class InitQualityInspectionDataImpl  implements FuncService
{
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
        	String[] titleHeader = {"组织机构","单据类型","检验阶别","检验单号","是否加急","检验等级","单据状态","检验结果",
        			"评审结果","物料料号","物料名称","物料规格","客户","供应商","送检数量","应检数量",
        			"实抽数量","不良数量","送检完成时间","审核时间","审核人","检验规则","关联单号","创建人","创建时间"		
        	};
    		String[] titleField = {"dataAuth","itemCode","itemName","itemSpec","itemAttr","itemGenre","abcType"};
    		List<Map<String, Object>> listMap = new ArrayList<Map<String,Object>>();
    		for(int i = 0; i < titleHeader.length; i++) {
    			Map<String, Object> map = new HashMap<String, Object>();
    			map.put("headerName", titleHeader[i]);
    			map.put("field", titleField[i]);
    			listMap.add(map);
    		}
    		StringBuffer sb = new StringBuffer();
    		sb.append(" SELECT T.*,  ");
    		sb.append(" T2.ITEM_CODE  AS T2ITEM_CODE,T2.ITEM_NAME  AS T2ITEM_NAME, T2.ITEM_SPEC  AS T2ITEM_SPEC, ");
    		sb.append(" T3.LOGIN_NAME  AS T3LOGIN_NAME,T3.NAME  AS AUDIT_USER, ");
    		sb.append(" T4.LOGIN_NAME  AS T4LOGIN_NAME, ");
    		sb.append(" T5.AUDIT_COMMENT  AS T5AUDIT_COMMENT,T5.AUDIT_FILE AS T5AUDIT_FILE,");
    		sb.append(" T5.AUDIT_FILE_NAME AS T5AUDIT_FILE_NAME, T5.AUDIT_FILE_PATH AS AUDIT_FILE_PATH,");
    		sb.append(" T5.REVIEW_RESULT   AS T5REVIEW_RESULT, ");
    		sb.append(" T6.SUPPLIER_NAME, ");
    		sb.append(" T.DATA_AUTH AS DATA_AUTH_ORIGION, ");
    		sb.append(" T.DATA_AUTH AS DATA_AUTH_ID, ");
    		sb.append(" T7.NAME AS DATA_AUTH_NAME ");
    		sb.append(" FROM T_QM_INSPECT_INFO T ");
    		sb.append(" LEFT JOIN T_CO_ITEM T2  ON T.ITEM_CODE_ID = T2.ID ");
    		sb.append(" LEFT JOIN SY_USER T3 ON T3.ID = T.AUDIT_USER  ");
    		sb.append(" LEFT JOIN SY_USER T4   ON T4.ID = T.CREATE_USER ");
    		sb.append(" LEFT JOIN T_QM_MRB_INFO T5   ON T5.QM_DOC_NO = T.DOC_NO  AND T.DATA_AUTH = T5.DATA_AUTH ");
    		sb.append(" LEFT JOIN T_CO_SUPPLIER T6  ON T6.SUPPLIER_CODE = T.SUPPLIER_ID   AND T6.DATA_AUTH = T.DATA_AUTH  ");
    		sb.append(" LEFT JOIN SY_DEPT T7   ON T7.ID = T.DATA_AUTH" );
    		sb.append(" WHERE T.DATA_AUTH = :dataAuth ");
    		paramMap.put("dataAuth", dataAuth);
    		//过滤条件
			 if(list != null && list.size() > 0) {
					for(WhereDto whereDto : list) {
						if(StrKit.isNotBlank(whereDto.getPageSearchColNo())) {
							if (whereDto.getPageSearchColNo().trim().equals("docNo")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T.DOC_NO " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("itemCode")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T2.ITEM_CODE " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("supplierCode")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T6.SUPPLIER_CODE " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("status")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T1.STATUS " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("testResult")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T1.TEST_RESULT " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("connectDoc")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T1.CONNECT_DOC " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
							if (whereDto.getPageSearchColNo().trim().equals("reviewResult")) {
								if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
									sb.append(" AND T1.REVIEW_RESULT " + DataUtils.getWhereCaseByMap(whereDto,paramMap));
								}
							}
						}
					}
				}
				PagingResult<QmInspectInfo> pagingResult = context.getDaoSupport().pageForBeanList(sb.toString(),paramMap,page, QmInspectInfo.class);
				return (T) DataUtils.resultPage(pagingResult,listMap,null);
        }catch (Exception e) {
			e.printStackTrace();
			return DataUtils.fail("查询IQC检验单列表数据失败" + e.getMessage());
		}
    }
}
