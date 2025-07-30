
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

import moredev.common.cls.command.HumpTurnUtil;
/**
 * 
 * @ClassName: getMaterialListByControlId
 * @Description: 获取库管员物料列表(不分页)
 * @author wangxiang
 * @date 2022-10-25 07:45:44
 */
public class getMaterialListByControlId implements FuncService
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
		//controlId
    	String id = jsonObject.optString("id");
    	
    	try {
    		List<Map<String, Object>> dataList = BussStoreKeeper.getMaterialListByControlId(id);
    		

    		return (T) Result.success("获取物料成功", HumpTurnUtil.toListCamelCase(dataList));
    	} catch (Exception e) {
    		return (T)Result.fail(e.getMessage());
		}
    	
	}
}
