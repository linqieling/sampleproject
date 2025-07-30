
package moredev.productionctrl.empmanage.modelview.component;

import com.more.fw.api.buss.orm.CommModelService;
import com.more.fw.api.buss.orm.model.CommSearchDto;
import com.more.fw.api.buss.orm.model.WhereDto;
import com.more.fw.api.buss.service.FuncService;

import org.json.JSONObject;
import org.springframework.ui.Model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.pager.McPager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.empmanage.modelview.component.service.EmpGrapeService;

/**
 * @ClassName 获取主页 葡萄图主表数据
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月25日上午9:12:07
 */
public class GetGrapeFormInfoImpl implements FuncService {
	/**
	 * 操作功能类源码
	 * 
	 * @context 业务模型相关请求上下文
	 * @return T
	 */
	EmpGrapeService empGrapeService = new EmpGrapeService();

	/**
	 *
	 */
	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		HttpServletRequest request = context.getRequest();
		// 表单数据
		String jsonStr = context.getRequestPostData(request);
		// 参数据校验
		JSONObject jsonObject = null;
		UserPrincipal userPrincipal = context.getUserPrincipal();
		if (!StrKit.isEmpty(jsonStr)) {
			jsonObject = new JSONObject(jsonStr);
		} else {
			return (T) Result.fail("参数不能为空");
		}
		try {
			CommModelService commModelService = context.getCommModelService();
			// 前端的查询条件对象
			CommSearchDto commSearchDto = commModelService.getCommSearch(context.getRequest());
			// 分页对象
			McPager page = commSearchDto.getMcPager();
			// 搜索条件 日期
			String searchDate = jsonObject.optString("serchDate");
			// 搜索条件 员工ID
			String searchEmpId = jsonObject.optString("searchEmpId");
			// 搜索条件 组织机构
			String searchDataAuth = jsonObject.optString("dataAuth");
			// 是否第一次加载，第一次加载默认当前登录用户所在组织机构
			String firstload = jsonObject.optString("firstload");
			String changeNum = "";
			if (searchDate.length() > 20 && StrKit.isNotBlank(searchDate)) {
				changeNum = searchEmpId;
				searchEmpId = searchDate;
				if (changeNum != null && changeNum != "" && changeNum.length() < 20) {
					searchDate = changeNum;
				} else {
					searchDate = "";
				}
			}
			if (searchEmpId.length() < 20 && StrKit.isNotBlank(searchEmpId)) {
				changeNum = searchDate;
				searchDate = searchEmpId;
				if (StrKit.isNotBlank(changeNum) && changeNum.length() > 20) {
					searchEmpId = changeNum;
				} else {
					searchEmpId = "";
				}
			}
			PagingResult<Map<String, Object>> resultList = null;
			List<Map<String, Object>> subList = null;
			List<Map<String, Object>> colorList = null;
			if (!"".equals(searchDataAuth)) {
				colorList = empGrapeService.getColorInfo(searchDataAuth);
			} else {
				colorList = empGrapeService.getColorInfo(userPrincipal.getDataAuth());
			}
			resultList = empGrapeService.queryData(userPrincipal.getDataAuth(), searchDate, searchEmpId, searchDataAuth,
					firstload, page);
			List<Map<String, Object>> items = resultList.getItems();
			for (int i = 0; i < items.size(); i++) {
				items.get(i).put("PERSON_NAME", "人员姓名");
				items.get(i).put("DEPART_NAME", "部门");
				items.get(i).put("ASSESS_MONTH_NAME", "考核月份");
				items.get(i).put("MONTH_SCORE_NAME", "当月分数");
				items.get(i).put("grapeInfo", "当月分数");
				String checkData = StrKit.toString(items.get(i).get("ASSESS_MONTH_VAL"));
				String empId = StrKit.toString(items.get(i).get("EMP_ID"));
				subList = empGrapeService.getdateInfo(empId, checkData);
				for (int j = 0; j < subList.size(); j++) {
					int scoreDate = Integer.parseInt(subList.get(j).get("score").toString());
					for (int k = 0; k < colorList.size() - 1; k++) {
						if (scoreDate < Integer.parseInt(colorList.get(0).get("GRAPE_SCORE").toString())) {
							int sint = Integer.parseInt(colorList.get(k).get("GRAPE_SCORE").toString());
							int eint = Integer.parseInt(colorList.get(k + 1).get("GRAPE_SCORE").toString());
							if (sint > scoreDate && scoreDate >= eint) {
								subList.get(j).put("color", colorList.get(k + 1).get("GRAPE_COLOR").toString());
							}
						} else {
							subList.get(j).put("color", colorList.get(0).get("GRAPE_COLOR").toString());
						}

					}
					String dayDate = subList.get(j).get("dayDate").toString();
					if (dayDate.substring(0, 1).equals("0")) {// 数值若为小于10，前面带有0，例03，把前面的0舍去。
						dayDate = dayDate.substring(1, 2);
					}
					subList.get(j).put("checkDate", dayDate);
				}
				items.get(i).put("grapeInfo", subList);
			}
			resultList.setItems(items);
			return (T) Result.success(ServiceFacade.getMessageSource().getProText("获取查询数据成功", "default_module"),
					resultList);
		} catch (Exception e) {
			// TODO: handle exception
			return (T) Result
					.fail(ServiceFacade.getMessageSource().getProText("获取数据失败", "default_module") + e.getMessage());
		}

	}
}
