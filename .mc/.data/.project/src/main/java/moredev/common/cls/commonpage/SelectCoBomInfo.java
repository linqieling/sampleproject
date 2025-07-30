package moredev.common.cls.commonpage;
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

import moredev.productionctrl.technologymanagement.processflow.model.vo.CoTechnicsModelVo;

/**
 * 产品选择公共弹出页面类
 * 
 * @author ztf 2023-10-08
 */
public class SelectCoBomInfo implements FuncService {
	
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
			sb.append("SELECT\r\n" + 
					"	T.ID AS MODEL_CODE_ID,\r\n" + 
					"	T.MODEL_VER,\r\n" + 
					"	T1.ITEM_CODE,\r\n" + 
					"	T1.ITEM_NAME,\r\n" + 
					"	T1.ITEM_SPEC,\r\n" + 
					"	T1.ID AS ITEM_CODE_ID,\r\n" + 
					"	T2.NAME AS DATA_AUTH_NAME\r\n" + 
					"FROM\r\n" + 
					"	T_CO_BOM T\r\n" + 
					"LEFT JOIN T_CO_ITEM T1 ON\r\n" + 
					"	T.ITEM_CODE_ID = T1.ID\r\n" + 
					"LEFT JOIN SY_DEPT T2 ON\r\n" + 
					"	T.DATA_AUTH = T2.ID");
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
					}
				}
			}
			PagingResult<CoTechnicsModelVo> pagingResult = context.getDaoSupport().pageForBeanList(sb.toString(),
					paramMap, page, CoTechnicsModelVo.class);
			return (T) DataUtils.resultPage(pagingResult, listMap, null);
		} catch (Exception e) {
			e.printStackTrace();
			return DataUtils.fail("产品信息查询失败" + e.getMessage());
		}
	}

}

