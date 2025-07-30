
package moredev.productionctrl.technologymanagement.processflow.modelview.component;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import org.json.JSONArray;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
   *   删除分支半成品列表	
 * @author 张庭枫
 * 2023-07-14
 */
public class DeleteBranchProcessList implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONArray jsonArray = new JSONArray(requestPostData);
		// 使用 Gson 将 JSONArray 转换为 List<String>
		Type stringListType = new TypeToken<ArrayList<String>>() {}.getType();
		List<String> userList = new Gson().fromJson(jsonArray.toString(), stringListType);

		return null;
	}
}
