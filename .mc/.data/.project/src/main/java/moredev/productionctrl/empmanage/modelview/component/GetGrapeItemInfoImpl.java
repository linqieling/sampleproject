
package moredev.productionctrl.empmanage.modelview.component;

import com.more.fw.api.buss.service.FuncService;

import org.json.JSONObject;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import moredev.productionctrl.empmanage.modelview.component.service.EmpGrapeService;

/**
 * @ClassName   获取项目设置信息
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月24日上午9:39:19
 */
public class GetGrapeItemInfoImpl implements FuncService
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
		String deptId=jsonObject.optString("deptId");
		UserPrincipal  userPrincipal = context.getUserPrincipal();
		try {
			List<Map<String, Object>> list=empGrapeService.getGrapeItemInfo(deptId,userPrincipal.getDataAuth());
			list = MapKeyToUpperCase.upperCaseMapList(list);
			return (T) Result.success(ServiceFacade.getMessageSource().getProText("获取项目设置信息", "default_module"),list);
		} catch (Exception e) {
			// TODO: handle exception
			return(T) Result.fail(ServiceFacade.getMessageSource().getProText("获取数据失败", "default_module"));
	
		}
    }
}
