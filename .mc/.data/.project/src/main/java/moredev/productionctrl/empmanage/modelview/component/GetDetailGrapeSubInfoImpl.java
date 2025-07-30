
package moredev.productionctrl.empmanage.modelview.component;

import com.more.fw.api.buss.service.FuncService;

import org.json.JSONObject;
import org.springframework.ui.Model;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.empmanage.modelview.component.service.EmpGrapeService;

/**
 * @ClassName
 * @Description: ...TODO 
 * @version v1.0
 * @author lgh
 * @date 2022年11月23日下午1:43:44
 */
public class GetDetailGrapeSubInfoImpl implements FuncService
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
			return (T) Result.fail("参数不能为空");
		}
		try {
			//葡萄图主表Id
			String listId=jsonObject.optString("listId");
			List<Map<String, Object>> list=empGrapeService.getGrapeDetailSubInfo(listId);
			return (T) Result.success(ServiceFacade.getMessageSource().getProText("获取葡萄图子表数据成功", "default_module"),list);
		} catch (Exception e) {
			
		}
		
		return null;
	}
}
