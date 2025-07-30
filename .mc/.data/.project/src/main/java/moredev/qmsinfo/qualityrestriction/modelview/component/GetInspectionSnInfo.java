
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.JsonKit;

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;

/**
 * 
 * @ClassName: GetInspectionSnInfo
 * @Description: 检验单——样本信息接口
 * @author wangxiang
 * @date 2022-11-04 18:33:31
 */
public class GetInspectionSnInfo implements FuncService
{
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	
    	HttpServletRequest request = context.getRequest();
		UserPrincipal  userPrincipal = context.getUserPrincipal();
		List<Map<String,Object>> resdata = null;
		try {
			String jsonStr = context.getRequestPostData(request);
			if (StringUtils.isBlank(jsonStr)) {
				return (T) Result.fail("样本信息参数不得为空");
			}
			
		Map<String,Object> parms =	JsonKit.jsonToMap(jsonStr, String.class, Object.class);
		String docNo = parms.get("docNo").toString();
		
		 resdata = context.getDaoSupport().convertMapKey(InspectionDao.getInspectParentSn(docNo, userPrincipal.getDataAuth()), MapKeyCaseType.LOWER) ;
			
		} catch (Exception e) {
			return (T) Result.fail(e.getMessage());
		}
    
		return (T) Result.success("获取样本信息成功",resdata);
	}
}
