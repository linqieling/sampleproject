
package moredev.productionctrl.empmanage.modelview.component;

import com.more.fw.api.buss.service.FuncService;

import org.json.JSONObject;
import org.springframework.ui.Model;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.empmanage.modelview.component.service.EmpGrapeService;

/**
 * @ClassName 获取葡萄图数据
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月25日下午3:49:34
 */
public class GetGrapeInfoImpl implements FuncService {
	/**
	 * 操作功能类源码
	 * 
	 * @context 业务模型相关请求上下文
	 * @return T
	 */
	EmpGrapeService empGrapeService = new EmpGrapeService();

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
		// 员工id
		String empId = jsonObject.optString("empId");
		// 所选时间
		String dateTime = jsonObject.optString("dateTime");
		try {
			List<Map<String, Object>> dataList = null;
			List<Map<String, Object>> colorList = null;
			List<Map<String, Object>> subList = null;
			dataList = empGrapeService.getGrapeInfo(empId, dateTime, userPrincipal.getDataAuth());
			colorList = empGrapeService.getColorInfo(userPrincipal.getDataAuth());
			if (dataList != null) {
				for (int i = 0; i < dataList.size(); i++) {
					int score_color = Integer.parseInt(dataList.get(i).get("score").toString());
					for (int j = 0; j < colorList.size() - 1; j++) {

						if (score_color < Integer.parseInt(colorList.get(0).get("GRAPE_SCORE").toString())) {
							int sint = Integer.parseInt(colorList.get(j).get("GRAPE_SCORE").toString());
							int eint = Integer.parseInt(colorList.get(j + 1).get("GRAPE_SCORE").toString());

							if (sint > score_color && score_color >= eint) {
								dataList.get(i).put("color", colorList.get(j + 1).get("GRAPE_COLOR").toString());
							}
						} else {
							dataList.get(i).put("color", colorList.get(0).get("GRAPE_COLOR").toString());
						}

					}
					subList = empGrapeService.getGrapeSubInfo(dataList.get(i).get("ID").toString());
					dataList.get(i).put("subList", subList);
					String day = dataList.get(i).get("CHECK_DATE").toString().replace(" 00:00:00.0", "").split("-")[2];

					if (day.substring(0, 1).equals("0")) {
						day = day.substring(1, 2);
					}
					dataList.get(i).put("checkDate", day);
				}

			}
			return (T) Result.success(ServiceFacade.getMessageSource().getProText("获取查询数据成功", "default_module"),
					dataList);
		} catch (Exception e) {
			// TODO: handle exception
			return (T) Result
					.fail(ServiceFacade.getMessageSource().getProText("获取数据失败", "default_module") + e.getMessage());
		}
	}
}
