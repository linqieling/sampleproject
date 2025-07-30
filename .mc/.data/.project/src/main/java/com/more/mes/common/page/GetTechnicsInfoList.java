
package com.more.mes.common.page;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.tools.DataUtils;

import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnics;
import moredev.productionctrl.technologymanagement.processflow.model.vo.CoTechnicsVo;

/**
 * 视图公用类
 * @author 黄琦杰
 * 2023-01-17
 */
public class GetTechnicsInfoList implements FuncService
{
	private static final Logger log = LoggerFactory.getLogger(GetTechnicsInfoList.class);

    @Override
    public <T> T exeFunc(ModelRequestContext context) {
		// 组织机构
		String dataAuth = context.getUserPrincipal().getDataAuth();
		CommModelService commModelService = context.getCommModelService();
		// 前端的查询条件对象
		CommSearchDto commSearchDto = commModelService.getCommSearch(context.getRequest());
		// 查询条件
		List<WhereDto> list = commSearchDto.getSearchParaList();
		// 分页对象
		McPager page = commSearchDto.getMcPager();
		Map<String, Object> paramMap = new HashMap<String, Object>();
		if (StrKit.isBlank(dataAuth)) {
			dataAuth = context.getUserPrincipal().getDataAuth();
		}
		String[] titleHeader = { "组织机构", "工艺编码", "工艺名称", "生产阶别", "生产面别", "有效标识", "创建时间" };
		String[] titleField = { "dataAuthName", "technicsCode", "technicsName", "productStepValue", "productSideValue",
				"isValid", "createTime" };
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		for (int i = 0; i < titleHeader.length; i++) {
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("headerName", titleHeader[i]);
			map.put("field", titleField[i]);
			listMap.add(map);
		}
		try {
			StringBuffer sb = new StringBuffer();
			sb.append(
					"SELECT T.ID,T.CREATE_TIME,T1.NAME AS DATA_AUTH_NAME,T.TECHNICS_CODE,T.TECHNICS_NAME,T.PRODUCT_STEP,T.PRODUCT_SIDE,")
					.append("D1.VALUE AS PRODUCT_STEP_VALUE,D2.VALUE AS PRODUCT_SIDE_VALUE,")
					.append("(CASE WHEN T.VALID_FLAG = 'Y' THEN '是' ELSE '否' END) AS IS_VALID FROM T_CO_TECHNICS T ")
					.append("LEFT JOIN SY_DEPT T1 ON T.DATA_AUTH = T1.ID ")
					.append("LEFT JOIN SY_DICT_VAL D1 ON D1.CODE= T.PRODUCT_STEP AND D1.DICT_CODE = 'PRODUCT_STEP' ")
					.append("LEFT JOIN SY_DICT_VAL D2 ON D2.CODE = T.PRODUCT_SIDE AND D2.DICT_CODE = 'PRODUCT_SIDE' ");
			sb.append(" WHERE T.DATA_AUTH = :dataAuth ");
			paramMap.put("dataAuth", dataAuth);
			// 过滤条件
			if (list != null && list.size() > 0) {
				for (WhereDto whereDto : list) {
					if (StrKit.isNotBlank(whereDto.getPageSearchColNo())) {
						if (whereDto.getPageSearchColNo().trim().equals("technicsCode")) {
							if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
								sb.append(" AND T.TECHNICS_CODE " + DataUtils.getWhereCaseByMap(whereDto, paramMap));
							}
						}
						if (whereDto.getPageSearchColNo().trim().equals("technicsName")) {
							if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
								sb.append(" AND T.TECHNICS_NAME " + DataUtils.getWhereCaseByMap(whereDto, paramMap));
							}
						}
						if (whereDto.getPageSearchColNo().trim().equals("productStepValue")) {
							if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
								sb.append(" AND T.PRODUCT_STEP " + DataUtils.getWhereCaseByMap(whereDto, paramMap));
							}
						}
						if (whereDto.getPageSearchColNo().trim().equals("productSideValue")) {
							if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
								sb.append(" AND T.PRODUCT_SIDE " + DataUtils.getWhereCaseByMap(whereDto, paramMap));
							}
						}
					}
				}
			}
			PagingResult<CoTechnicsVo> pagingResult = context.getDaoSupport().pageForBeanList(sb.toString(), paramMap,
					page, CoTechnicsVo.class);
			return (T) DataUtils.resultPage(pagingResult, listMap, null);
		} catch (Exception e) {
			e.printStackTrace();
			return DataUtils.fail("产品信息查询失败" + e.getMessage());
		}
    }
    public String getShowValue(Object value){
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		CoTechnics coTechnics = daoSupport.find(StrKit.toString(value), CoTechnics.class);
		return coTechnics.getTechnicsName();
    }
}
