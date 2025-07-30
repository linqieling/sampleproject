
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

import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
/**
 * @ClassName: inspectionShowWord
 * @Description: 获取检验文档 9d3b01e162ab4766be5e90eec7114a1b
 * @author yy
 * @date 2023-1-10 
 */
public class inspectionShowWord implements FuncService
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
			return (T) Result.fail("参数不能为空");
		}
		
    	String itemCodeId = jsonObject.optString("itemCodeId","");//物料料号ID
    	String testStep  = jsonObject.optString("testStep","");//物料料号ID
    	String dataAuth = context.getUserPrincipal().getDataAuth();
    	Map<String, Object> retMap= new HashMap<String, Object>();
    	try {
    		List<Map<String, Object>> fileList = InspectionDao.showWord(itemCodeId,testStep,dataAuth );
    		retMap.put("fileList", fileList);
    	} catch (Exception e) {
			// TODO: handle exception
    		return (T) Result.fail(e.getMessage());
		}
    	return (T) Result.success(retMap);
	}
}
