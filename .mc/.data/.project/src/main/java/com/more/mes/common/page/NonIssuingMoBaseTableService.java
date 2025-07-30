
package com.more.mes.common.page;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.orm.CommModelService;
import com.more.fw.api.buss.orm.model.CommSearchDto;
import com.more.fw.api.buss.orm.model.WhereDto;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.McPager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserDetail;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.tools.DataUtils;

import moredev.mesinfo.productionplan.productiontasks.model.vo.PmMoBaseVo;

/**
 * @Title 公用页面类--非关结状态制令单数据查询类
 * @ClassName: NonIssuingMoBaseTableService
 * @Description: 非关结状态制令单数据查询类  4ac9d7d1e47c486eb63e3f8af7c61bca
 * @author wangxiang
 * @date 2023-02-27 13:50:11
 */
public class NonIssuingMoBaseTableService  implements FuncService
{
    private static final Logger log = LoggerFactory.getLogger(NonIssuingMoBaseTableService.class);

    @Override
    public <T> T exeFunc(ModelRequestContext context) { 
		HttpServletRequest request = context.getRequest();
		CommModelService commModelService = context.getCommModelService();
		UserDetail userDetails = context.getUserPrincipal().getUserDetails();
		String dataAuth = context.getUserPrincipal().getDataAuth();
		if (Objects.isNull(userDetails)) {
			return (T) Result.fail("未获取到当前登录人信息");
		} 
		// 前端的查询条件对象
		CommSearchDto commSearchDto = commModelService.getCommSearch(request);
		// 查询条件
		List<WhereDto> list = commSearchDto.getSearchParaList();
		// 分页对象
		McPager page = commSearchDto.getMcPager();
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		String[] titleHeader = { "制令单号","产品料号" ,"产品名称","产品规格","产品版本", "计划数量"};
		String[] titleField = { "moNumber","itemCode" , "itemName","itemSpec","modelVer","planQty" };
		for (int i = 0; i < titleHeader.length; i++) {
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("headerName", titleHeader[i]);
			map.put("field", titleField[i]);
			listMap.add(map);
		}
		DaoSupport daoSupport = context.getDaoSupport();
		
		return (T) DataUtils.resultPage(getMoInfoListByStatus(page, list,dataAuth), listMap,null);
    }
    
    
    
	public PagingResult getMoInfoListByStatus(McPager page, List<WhereDto> list, String dataAuth) {
		StringBuilder sb = new StringBuilder("SELECT ");
		sb.append("T.MO_NUMBER,T.ID,T.MODEL_CODE_ID,T1.MODEL_VER,T2.ITEM_CODE,T2.ITEM_SPEC,T2.ITEM_NAME ,T.PLAN_QTY,T.AREA_ID ");
		sb.append("FROM T_PM_MO_BASE T ");
		sb.append("LEFT JOIN T_CO_BOM T1 ON T.MODEL_CODE_ID = T1.ID  ");
		sb.append("LEFT JOIN T_CO_ITEM T2 ON T1.ITEM_CODE_ID = T2.ID ");
		sb.append("WHERE T.DATA_AUTH='" + dataAuth + "' AND T.STATUS != '3' ");

		if (list != null && list.size() > 0) {
			for (WhereDto whereDto : list) {
				if (StrKit.isNotBlank(whereDto.getPageSearchColNo())) {
					if (whereDto.getPageSearchColNo().trim().equals("moNumber")) {
						if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
							sb.append(" AND T.MO_NUMBER " + DataUtils.getWhereCase(whereDto.getPageSearchCom().trim(),
									whereDto.getPageSearchValue()));
						}
					}
					if (whereDto.getPageSearchColNo().trim().equals("itemCode")) {
						if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
							sb.append(" AND T2.ITEM_CODE " + DataUtils.getWhereCase(whereDto.getPageSearchCom().trim(),
									whereDto.getPageSearchValue()));
						}
					}
					if (whereDto.getPageSearchColNo().trim().equals("modelVer")) {
						if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
							sb.append(" AND T1.MODEL_VER " + DataUtils.getWhereCase(whereDto.getPageSearchCom().trim(),
									whereDto.getPageSearchValue()));
						}
					}
				}
			}
		}
		PagingResult<PmMoBaseVo> pageForBeanList =  ServiceFacade.getDaoSupport().pageForBeanList(sb.toString(), page, PmMoBaseVo.class);
		return pageForBeanList;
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
