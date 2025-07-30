package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;

/**
 * 
 * @ClassName: AjaxExamineInfo
 * @Description: 获取检验不良 物料/产品 SN
 * @author yy
 * @date 2022-12-19 10:15:41
 */
public class GetInspectionErrorSn implements FuncService
{
	 @Override
	public <T> T exeFunc(ModelRequestContext context) {
		 HttpServletRequest request = context.getRequest();
	    	
	     UserPrincipal  userPrincipal = context.getUserPrincipal();
		 // 表单数据
		 String jsonStr = context.getRequestPostData(request);
		 // 参数据校验
		 JSONObject jsonObject = null;
		 if (!StrKit.isEmpty(jsonStr)) {
			 jsonObject = new JSONObject(jsonStr);
		 } else {
			 return (T) Result.fail("参数不能为空");
		 }
		//检验单号
		String docNo = jsonObject.optString("docNo");
		//检验单号关联ID
		String docId = jsonObject.optString("docId");
		
		try {
			List<Map<String, Object>> itemSnList = InspectionDao.getInspectErrorSn(docId);
			return (T) Result.success(itemSnList);
		}catch (Exception e) {
			return (T) Result.fail( "获取数据失败"+e.getMessage());
		}
		
	}
}
