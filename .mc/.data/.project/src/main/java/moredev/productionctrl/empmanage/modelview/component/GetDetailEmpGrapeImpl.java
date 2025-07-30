
package moredev.productionctrl.empmanage.modelview.component;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.empmanage.modelview.component.service.EmpGrapeService;

/**
 * @ClassName  GetDetailEmpGrape
 * @Description: ...TODO 获取葡萄图详情主表数据
 * @version v1.0
 * @author lgh
 * @date 2022年11月23日上午10:28:49
 */
public class GetDetailEmpGrapeImpl implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
	EmpGrapeService  empGrapeService=new EmpGrapeService();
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
		try {
			String empId=jsonObject.optString("empId");
			//所选考核时间
			String empDate=jsonObject.optString("empDate");
			List<Map<String, Object>> list=empGrapeService.getdateInfoYmd(empId,empDate);
			return (T) Result.success(ServiceFacade.getMessageSource().getProText("获取员工葡萄绩效数据成功", "default_module"),list);
		} catch (Exception e) {
			// TODO: handle exception
			return(T) Result.fail(ServiceFacade.getMessageSource().getProText("获取数据失败", "default_module"));
		}
	}
}
