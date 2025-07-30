package com.more.mes.common.function;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;


/**
 * 
 * @ClassName: GetSelectorData
 * @Description: 获取功能下拉框数据
 * @author wangxiang
 * @date 2022-10-20 04:21:12
 */
public class GetSelectorData  implements FuncService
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
    	//操作类型
    	String oper=jsonObject.optString("oper");
    	System.out.println("oper:"+oper);
    	//结果集
    	List<Map<String,Object>> resMapList = new ArrayList<Map<String,Object>>(); 
    	switch (oper) {
		case "itemGenre"://物料类别
			resMapList = getItemType(context);
			break;

		default:
			break;
		}

        return (T) resMapList;
    }

    /**
     * 
     * @MethodName: getItemType
     * @Description: 获取物料类别
     * @author wangxiang
     * @param context
     * @return Map<String,Object>
     * @date 2022-10-20 04:30:17
     */
	private List<Map<String,Object>>  getItemType(ModelRequestContext context) {
		return	context.getDaoSupport().queryForMapList(" SELECT CODE AS KEY,VALUE FROM SY_DICT_VAL WHERE DICT_CODE='ITEM_GENRE' ");
	}



	/**
	 * 
	 * @MethodName: getTree
	 * @Description: 获取仓库树形数据
	 * @author wangxiang
	 * @param whsList
	 * @return List<Map<String,Object>>
	 * @date 2022-10-21 09:47:06
	 */
	private List<Map<String,Object>>  getWhsTree(String RootId,List<Map<String,Object>> whsList){
		
		List<Map<String,Object>>  treeList = new LinkedList<Map<String,Object>>();
		
		for (Map<String, Object> whs : whsList) {
			if(RootId.equals(whs.get("SUPERIOR_SN").toString())) {
				Map<String,Object> m = new HashMap<String, Object>();
				m.put("AREA_SN", whs.get("AREA_SN"));
				m.put("AREA_NAME", whs.get("AREA_NAME"));
				m.put("AREA_TYPE", whs.get("AREA_TYPE"));
				m.put("SUPERIOR_SN", whs.get("SUPERIOR_SN"));
				m.put("childrenList",getChild( whs.get("AREA_SN").toString(),whsList));
				treeList.add(m);
			}
		}
		return treeList;
	}
	
	private List<Map<String,Object>> getChild(String code, List<Map<String,Object>> whsList){
		List<Map<String,Object>>  childrenList = new LinkedList<Map<String,Object>>();
		
		for (Map<String, Object> whs : whsList) {
			if(code.equals(whs.get("SUPERIOR_SN").toString())) {
				Map<String,Object> m = new HashMap<String, Object>();
				m.put("AREA_SN", whs.get("AREA_SN"));
				m.put("AREA_NAME", whs.get("AREA_NAME"));
				m.put("AREA_TYPE", whs.get("AREA_TYPE"));
				m.put("SUPERIOR_SN", whs.get("SUPERIOR_SN"));
				m.put("childrenList",getChild( whs.get("AREA_SN").toString(),whsList));
				childrenList.add(m);
			}
		}
		return childrenList;
	}



	/**
     * 公用列表控件，在修改查看页面时，通过数据库保存的值获取页面显示值
     * @param value 数据库保存的值
     * @return  页面显示值
     */
    public <T> String getShowValue(T value) {
        return "";
    }

}
