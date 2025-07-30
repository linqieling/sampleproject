
package com.more.mes.base.wms.storekeeperitem.func;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.wms.storekeeperitem.BussStoreKeeper;

/**
 * 
 * @ClassName: getItemType
 * @Description: 获取物料分组
 * @author wangxiang
 * @date 2022-10-21 11:00:22
 */
public class getItemType implements FuncService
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
    	
    	String dataAuth = context.getUserPrincipal().getDataAuth();
    	Map<String,Object> data = new HashMap<String, Object>();	
    	List<Map<String,Object>> allList = null;
    	List<Map<String,Object>> selectedList = null;
    	
    	 try {
    		 allList = context.getDaoSupport().queryForMapList(" SELECT CODE AS ID ,VALUE AS TITLE FROM SY_DICT_VAL WHERE DICT_CODE='ITEM_GENRE' ");
    		 if(StrKit.isNotBlank(id)) {//如果有值，加载库管员数据
    			 selectedList = context.getDaoSupport().convertMapKey(BussStoreKeeper.getMaterialGroupControId(id, dataAuth), MapKeyCaseType.LOWER);
    		 }else {
    			 selectedList = new ArrayList<Map<String,Object>>();
    		 }
    		 context.getDaoSupport().convertMapKey(allList, MapKeyCaseType.LOWER);
    		 data.put("allList", allList);
    		 data.put("selectedList", selectedList);
    	 } catch (Exception e) {
    		 return (T) Result.fail(e.getMessage());
		 }
		return (T) Result.success("获取物料分组成功", data);
	}
}
