
package moredev.productionctrl.empmanage.modelview.component;

import com.more.fw.api.buss.service.FuncService;

import com.more.fw.common.tools.CollKit;
import org.json.JSONObject;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.api.security.UserPrincipal;
import moredev.productionctrl.empmanage.modelview.component.service.EmpGrapeService;

/**
 * @ClassName  获取员工葡萄图分数与等级颜色转换数据
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月24日下午4:10:48
 */
public class GetScoreToColorImpl implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
	EmpGrapeService empGrapeService=new EmpGrapeService();
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	HttpServletRequest request = context.getRequest();
    	// 表单数据
		String jsonStr = context.getRequestPostData(request);
		// 参数据校验
		JSONObject jsonObject = null;
		if (!StrKit.isEmpty(jsonStr)) {
			jsonObject = new JSONObject(jsonStr);
		} else {
			return (T) Result.fail(ServiceFacade.getMessageSource().getProText("参数不能为空", "default_module"));
		}
		UserPrincipal  userPrincipal = context.getUserPrincipal();
		List<Map> colorList = new ArrayList<Map>();
		Map colorMap = new HashMap<>();
		try {
			//项目总分
			String countScore = jsonObject.optString("countScore");
			int intScore = Integer.parseInt(countScore);
			List<Map<String, Object>> colorResult = empGrapeService.getColorInfo(userPrincipal.getDataAuth());
			// 检查colorResult是否为空，以及它的大小，避免IndexOutOfBoundsException  wy 2024/4/25
			if (colorResult == null || colorResult.isEmpty()) {
				return(T) Result.fail(ServiceFacade.getMessageSource().getProText("该组织机构下颜色信息结果为空", "default_module"));
			}

//			if (colorList.size()==1){
//				if (intScore> Integer.parseInt(colorResult.get(0).get("GRAPE_SCORE").toString())){
//					colorMap.put("color", String.valueOf(colorResult.get(0).get("GRAPE_COLOR")));
//					colorList.add(colorMap);
//				}
//
//
//				return (T) Result.success(ServiceFacade.getMessageSource().getProText("获取员工葡萄图分数与等级颜色转换数据成功", "default_module"),colorList);
//			}
//			else{
//				for (int j = 0; j < colorResult.size()-1; j++) {
//
//					if (intScore < Integer.parseInt(colorResult.get(0).get("GRAPE_SCORE").toString())) {
//						int sint = Integer.parseInt(colorResult.get(j).get("GRAPE_SCORE").toString());
//						int eint = Integer.parseInt(colorResult.get(j + 1).get("GRAPE_SCORE").toString());
//						if (sint > intScore && intScore >= eint) {
//							colorMap.put("color", colorResult.get(j + 1).get("GRAPE_COLOR").toString());
//							colorList.add(colorMap);
//						}
//					} else {
//						colorMap.put("color", colorResult.get(0).get("GRAPE_COLOR").toString());
//						colorList.add(colorMap);
//						break;
//					}
//
//
//				}
//			}
              //wy2024/4/25 重构逻辑
			for (int i = 0; i < colorResult.size(); i++) {
				Map<String, Object> currentGrade = colorResult.get(i);
				Integer currentStartScore = Integer.parseInt(currentGrade.get("GRAPE_SCORE").toString());

				// 如果当前分数大于等于当前颜色等级的分数阈值，且是最后一个颜色等级或下个颜色等级的分数阈值大于当前分数
				if (intScore >= currentStartScore &&
						(i == colorResult.size() - 1 || intScore < Integer.parseInt(colorResult.get(i - 1).get("GRAPE_SCORE").toString()))) {
					colorMap.put("color", currentGrade.get("GRAPE_COLOR"));
					colorList.add(colorMap);
					break; // 找到对应区间后即退出循环
				}
				 // 如果到了最后一个颜色等级，但仍未找到匹配项，确保至少满足最后一个颜色等级的条件
	            if (i == colorResult.size() - 1) {
	            	return(T) Result.fail(ServiceFacade.getMessageSource().getProText("当前分数转换颜色未匹配到合适等级颜色", "default_module"));
	            }
			}
		    return (T) Result.success(ServiceFacade.getMessageSource().getProText("获取员工葡萄图分数与等级颜色转换数据成功", "default_module"),colorList);
		} catch (Exception e) {
			// TODO: handle exception
			return(T) Result.fail(ServiceFacade.getMessageSource().getProText("获取数据失败", "default_module"));
		}
	}
}