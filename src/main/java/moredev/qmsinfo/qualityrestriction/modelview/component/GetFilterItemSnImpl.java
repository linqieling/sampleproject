
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;

/**
 * 
 * @ClassName: GetFilterItemSnImpl
 * @Description: 品质检验单--获取待筛选物料/产品SN
 * @author wangxiang
 * @date 2022-11-16 19:10:56
 */
public class GetFilterItemSnImpl implements FuncService
{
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
			return (T) Result.fail("参数不能为空" +jsonStr);
		}
		//检验单号
		String docNo = jsonObject.getString("docNo");
		String docId = jsonObject.getString("docId");
		String dataAuth = context.getUserPrincipal().getDataAuth();
		try {
			Map<String, Object> map = new HashMap<String, Object>();
			List<Map<String, Object>> list = InspectionDao.getParentInfoNoHandele(docId, dataAuth);
			List<Map<String, Object>> listAll = InspectionDao.getParentInfoAll(docId, dataAuth);
			map.put("selectDataList", list);
			map.put("allDataList", listAll);
			return (T) Result.success(ServiceFacade.getMessageSource().getProText("获取待筛选物料/产品SN成功", "default_module"), map);
		} catch (Exception e) {
			return (T) Result.fail(ServiceFacade.getMessageSource().getProText(e.getMessage(), "default_module"));
		}
	}
}
