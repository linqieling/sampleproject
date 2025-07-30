package moredev.productionctrl.technologymanagement.processflow.modelview.component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;

import com.more.fw.api.buss.orm.CommModelService;
import com.more.fw.api.buss.orm.model.CommSearchDto;
import com.more.fw.api.buss.orm.model.WhereDto;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.Result;

import moredev.productionctrl.technologymanagement.processflow.dao.TechnicsDao;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnics;

/**
 * 工艺流程查询接口
 * 
 * @context 业务模型相关请求上下文
 * @return T
 */
public class QueryTechnicsInfo implements FuncService {
	private final Log log = LogFactory.getLog(this.getClass());
	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		// TODO Auto-generated method stub
		try {
			String requestPostData = context.getRequestPostData();
			JSONObject requestData = new JSONObject(requestPostData);
			String sortColNo = requestData.optString("sortColNo");
		HttpServletRequest request = context.getRequest();
		CommModelService commModelService = context.getCommModelService();
		// 前端的查询条件对象
		CommSearchDto commSearchDto = commModelService.getCommSearch(request);
		// 组织机构id
		String dataAuth = commSearchDto.getDataAuth();
			String sortColOrders = commSearchDto.getSortColOrders();
			String sortColNos = commSearchDto.getSortColNo();

		List<WhereDto> list = commSearchDto.getSearchParaList();
			PagingResult<CoTechnics> pagingResult = new TechnicsDao().queryTechnicsInfo(list, dataAuth,
					context.getUserPrincipal().getUserId(), commSearchDto.getMcPager(), sortColOrders, sortColNo);
			Map<String, Object> resMap = new HashMap<String, Object>();
			Map<String, Object> infoMap = new HashMap<String, Object>();
			Map<String, Object> formDataMap = new HashMap<String, Object>();
			formDataMap.put("data", new HashMap<String, Object>());
			formDataMap.put("page", pagingResult);
			infoMap.put("formData", formDataMap);
			resMap.put(commSearchDto.getFormId(), infoMap);
		return (T) Result
					.success(resMap);
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			return (T) Result.fail("模板展示查询失败，失败原因为：" + e.getMessage());
		}
	}

}
