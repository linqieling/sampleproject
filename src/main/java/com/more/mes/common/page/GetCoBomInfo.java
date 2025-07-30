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
import com.more.fw.api.pager.McPager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.StrKit;
import com.more.mes.common.utils.tools.DataUtils;

import moredev.productionctrl.technologymanagement.processflow.model.vo.CoTechnicsModelVo;

/**
 * 工艺流程获取产品信息
 * 
 * @author 黄琦杰 2023-01-16
 */

public class GetCoBomInfo implements FuncService {
	private static final Logger LOGGER = LoggerFactory.getLogger(GetCoBomInfo.class);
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
		String[] titleHeader = { "组织机构", "产品料号", "产品名称", "产品规格", "产品版本" };
		String[] titleField = { "dataAuthName", "itemCode", "itemName", "itemSpec", "modelVer" };
		List<Map<String, Object>> listMap = new ArrayList<Map<String, Object>>();
		for (int i = 0; i < titleHeader.length; i++) {
			Map<String, Object> map = new HashMap<String, Object>();
			map.put("headerName", titleHeader[i]);
			map.put("field", titleField[i]);
			listMap.add(map);
		}
		try {
			StringBuffer sb = new StringBuffer();
//			sb.append(
//					"SELECT T.ID AS MODEL_CODE_ID,T.MODEL_VER,T1.ITEM_CODE,T1.ITEM_NAME,T1.ITEM_SPEC,T3.TECH_ID,T2.NAME AS DATA_AUTH_NAME FROM T_CO_BOM T LEFT JOIN T_CO_ITEM T1 ON  T.ITEM_CODE_ID = T1.ID LEFT JOIN SY_DEPT T2 ON T.DATA_AUTH = T2.ID LEFT JOIN T_CO_TECHNICS_MODEL T3 ON T.ID = T3.MODEL_CODE_ID");
			// ZTF_TODO:2023/9/19 增加工艺类型,生产阶别,生成面别
			sb.append("SELECT\n" +
					"\tT.ID AS MODEL_CODE_ID,\n" +
					"\tT.MODEL_VER,\n" +
					"\tT1.ITEM_CODE,\n" +
					"\tT1.ITEM_NAME,\n" +
					"\tT1.ITEM_SPEC,\n" +
					" '' AS TECH_ID," +
					"\tT2.NAME AS DATA_AUTH_NAME,\n" +
					" '' AS TECH_TYPE,\n" + " '' AS PRODUCT_STEP,\n" + " '' AS PRODUCT_SIDE\n" +
					"FROM\n" +
					"\tT_CO_BOM T\n" +
					"\tLEFT JOIN T_CO_ITEM T1 ON T.ITEM_CODE_ID = T1.ID\n" +
					"\tLEFT JOIN SY_DEPT T2 ON T.DATA_AUTH = T2.ID ");
			sb.append(" WHERE T.DATA_AUTH = :dataAuth ");
			paramMap.put("dataAuth", dataAuth);
			// 过滤条件
			if (list != null && list.size() > 0) {
				for (WhereDto whereDto : list) {
					if (StrKit.isNotBlank(whereDto.getPageSearchColNo())) {
						if (whereDto.getPageSearchColNo().trim().equals("itemCode")) {
							if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
								sb.append(" AND T1.ITEM_CODE " + DataUtils.getWhereCaseByMap(whereDto, paramMap));
							}
						}
						if (whereDto.getPageSearchColNo().trim().equals("itemName")) {
							if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
								sb.append(" AND T1.ITEM_NAME " + DataUtils.getWhereCaseByMap(whereDto, paramMap));
							}
						}
						if (whereDto.getPageSearchColNo().trim().equals("itemSpec")) {
							if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
								sb.append(" AND T1.ITEM_SPEC " + DataUtils.getWhereCaseByMap(whereDto, paramMap));
							}
						}
						if (whereDto.getPageSearchColNo().trim().equals("modelVer")) {
							if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
								sb.append(" AND T.MODEL_VER " + DataUtils.getWhereCaseByMap(whereDto, paramMap));
							}
						}
//						if (whereDto.getPageSearchColNo().trim().equals("techType")) {
//							if (StrKit.isNotBlank(whereDto.getPageSearchCom())) {
//								sb.append(" AND (T4.TECH_TYPE " +  DataUtils.getWhereCaseByMap(whereDto, paramMap));
//								sb.append(" OR T4.TECH_TYPE IS NULL )");
//							}
//						}
					}
				}
			}
			PagingResult<CoTechnicsModelVo> pagingResult = context.getDaoSupport().pageForBeanList(sb.toString(),
					paramMap, page, CoTechnicsModelVo.class);
			return (T) DataUtils.resultPage(pagingResult, listMap, null);
		} catch (Exception e) {
			//e.printStackTrace();
			return DataUtils.fail("产品信息查询失败" + e.getMessage());
		}
	}

}