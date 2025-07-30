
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
 * 
 * @ClassName: GetMulitSampleSnImpl
 * @Description: 品质检验编辑--获取样本子集SN
 * @author wangxiang
 * @date 2022-11-23 18:49:15
 */
public class GetMulitSampleSnImpl implements FuncService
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
		
		String itemSn = jsonObject.optString("itemSn");
		String docNo = jsonObject.optString("docNo");
		String dataAuth = context.getUserPrincipal().getDataAuth();
		
		Map<String,Object> resMap = new HashMap<String, Object>();
		List<Map<String, Object>> list = null;
		Integer errorNum = 0;
		
		try {
			
			list = InspectionDao.getSampleSn(itemSn, docNo, dataAuth);
		    for(Map<String,Object> map:list){
		    	Integer errorCode = Integer.parseInt(map.get("TEST_RESULT").toString());
		    	if (errorCode==2) {
					errorNum++;
				}
		    }
		} catch (Exception e) {
			return (T) Result.fail(e.getMessage());
		}
		
		resMap.put("list",list);
		resMap.put("errorNum",errorNum);
		
		return (T) Result.success(resMap);
	}
}
