
package com.more.mes.base.wms.storekeeperitem.func;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.storekeeperitem.BussStoreKeeper;

public class getItemControlDetail  implements FuncService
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
		} else {
			return (T) Result.fail("参数不能为空");
		}
		String dataAuth = context.getUserPrincipal().getDataAuth();
		String deptId = context.getUserPrincipal().getDeptId();
		String userId = context.getUserPrincipal().getUserId();
		
    	//controlId
    	String id = jsonObject.optString("id");

    	if(StrKit.isBlank(id)) {
    		return (T) Result.fail("缺少Id参数");
    	}
    	DaoSupport dao = 	ServiceFacade.getDaoSupport();
    	
    	//物料分组
		List<Map<String, Object>> materialGroupMap = null;
		List<Map<String, Object>> warehouseMap = null;
		List<Map<String, Object>> districtCodesMap = null;
    	
    	Map<String,Object> resMap = new HashMap<String, Object>();
    	try {
    		materialGroupMap = BussStoreKeeper.getMaterialGroupControId(id, dataAuth);
        	warehouseMap = BussStoreKeeper.getWarehouseMapControId(id, dataAuth);
        	districtCodesMap = BussStoreKeeper.getDistrictCodesMapControlId(id, dataAuth);

			resMap.put("materialGroupMap", dao.convertMapKey(materialGroupMap, MapKeyCaseType.LOWER));
			resMap.put("warehouseMap", dao.convertMapKey(warehouseMap, MapKeyCaseType.LOWER));
			resMap.put("districtCodesMap", dao.convertMapKey(districtCodesMap, MapKeyCaseType.LOWER));
        	return (T) Result.success("查询成功", resMap);
		} catch (Exception e) {
			return (T) Result.fail("查询失败"+e.getMessage());
		}
	}
}
