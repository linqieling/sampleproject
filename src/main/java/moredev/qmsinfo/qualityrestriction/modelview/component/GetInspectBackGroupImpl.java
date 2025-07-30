
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import net.bytebuddy.asm.Advice.This;
/**
 * @Title 获取检验回流工序
 * @Description 获取检验回流工序
 * @ClassName GetInspectBackGroup
 * @Author wangxiang
 * @ChangeLog: 2023-02-08 19:16 创建类
 * 
 */
public class  GetInspectBackGroupImpl implements FuncService
{
	private Logger logging = LoggerFactory.getLogger(This.class);
    @SuppressWarnings("unchecked")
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
			 String dataAuth = context.getUserPrincipal().getDataAuth();
				//检验id
				String docId = jsonObject.optString("docId");
				Map<String, Object> proGroupMap  = InspectionDao.getDocProGroup(docId,dataAuth);
				
				String groupSeq = StrKit.toString(proGroupMap.get("GROUP_REAL_SEQ"));
				String techId = StrKit.toString(proGroupMap.get("TECH_ID"));
		    	//获取当前单据产品的可回流工序
				List<Map<String, Object>> backGroupList = InspectionDao.getDocProBackGroup(techId, groupSeq, dataAuth);
				
				return (T) Result.success(backGroupList);
				
		} catch (Exception e) {
			e.printStackTrace();
			logging.error("GetInspectBackGroupImpl:"+ e);
			return (T) Result.fail("获取检验回流工序失败");
		}
		
	}
}
