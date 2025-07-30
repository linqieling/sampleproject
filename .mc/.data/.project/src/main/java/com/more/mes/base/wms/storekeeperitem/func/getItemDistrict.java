
package com.more.mes.base.wms.storekeeperitem.func;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.wms.storekeeperitem.BussStoreKeeper;
import com.more.mes.util.resolve.MapKeyToUpperCase;

/**
 * 
 * @ClassName: getItemDistrict
 * @Description: 获取库管员库区列表
 * @author wangxiang
 * @date 2022-10-25 02:58:39
 */
public class getItemDistrict implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	
    	HttpServletRequest request = context.getRequest();
    	// 表单数据
		String jsonStr = context.getRequestPostData(request);
		// 参数据校验
		JSONObject jsonObject = null;
		if (!StrKit.isEmpty(jsonStr)) {
			jsonObject = new JSONObject(jsonStr);
		}else {
			return (T) Result.fail("参数不能为空");
		}
		
		String dataAuth = context.getUserPrincipal().getDataAuth();
		//controlId
		String id = jsonObject.optString("id");
    	//仓库SN
    	String areaSn = jsonObject.optString("areaSn");
    	try {
    		List<Map<String,Object>> districtMapList =BussStoreKeeper.getDistrictCodesMapControlId(id,areaSn, dataAuth); //库区列表
    		districtMapList = MapKeyToUpperCase.upperCaseMapList(districtMapList);
    		return (T) Result.success("获取库区列表成功", districtMapList);
    		
		} catch (Exception e) {
			return (T) Result.fail(e.getMessage());
		}

	}
}
