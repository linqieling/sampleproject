
package com.more.mes.base.wms.storekeeperitem.func;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.wms.area.BussArea;
import com.more.mes.base.wms.storekeeperitem.BussStoreKeeper;

/**
 * 
 * @ClassName: getWmsStockInfo
 * @Description: 获取仓库数据
 * @author wangxiang
 * @date 2022-10-21 11:00:41
 */
public class getWmsStockInfo implements FuncService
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
    	List<Map<String,Object>> allList = new ArrayList<Map<String,Object>>();
    	List<Map<String,Object>> selectedList = new ArrayList<Map<String,Object>>();
    	List<String> selectedListWisForm = new ArrayList<String>();
    	try {
			allList = getWmsStockInfo(dataAuth);
    		 if(StrKit.isNotBlank(id)) {//如果库管员有值，加载库管员数据
    			 //selectedList = getWmsStockInfoByControlId(id,dataAuth);
    			 selectedListWisForm=getWmsStockInfoByControlIdWisform(id,dataAuth);
    		 }else {
				 //selectedList = new ArrayList<Map<String,Object>>();
				 selectedListWisForm= new ArrayList<String>();
			 }
    		 
    		 data.put("allList", allList);
    		 data.put("selectedList", selectedListWisForm);
    		 
    		 return (T) Result.success("获取仓库数据成功",data);
		} catch (Exception e) {
			return (T) Result.fail(e.toString());
		}
	}
    
    
    
    /**
     * 
     * @MethodName: getWmsStockInfoByStoreEmp
     * @Description: 根据库管员加载仓库数据
     * @author wangxiang
     * @param controlId
     * @param dataAuth
     * @return List<Map<String,Object>>
     * @date 2022-10-25 04:41:14
     */
    private List<Map<String, Object>> getWmsStockInfoByControlId(String controlId, String dataAuth) {
    	
		List<Map<String, Object>> resList = new ArrayList<Map<String, Object>>();
    	List<Map<String, Object>> warehouseList = BussStoreKeeper.getWmsAreaByStoreEmp(controlId, "3", dataAuth);//仓库
    	List<Map<String, Object>> districtList = BussStoreKeeper.getWmsAreaByStoreEmp(controlId, "4", dataAuth);;//库区
    	List<String> resListString = new ArrayList<String>();
    	for (Map<String, Object>  warehouse : warehouseList) {
    		
    		Map<String,Object> wh = new HashMap<String, Object>();
    		
    		List<Map<String,Object>> children = new ArrayList<Map<String, Object>>();
    		
			wh.put("id", warehouse.get("ID"));
    		wh.put("title", warehouse.get("AREA_NAME"));
    		wh.put("areaType", warehouse.get("AREA_TYPE"));
			wh.put("parentKey", warehouse.get("SUPERIOR_ID"));
			wh.put("key", warehouse.get("ID"));
			resListString.add(StrKit.toString(warehouse.get("ID")));
			for (Map<String, Object> district : districtList) {
				if (warehouse.get("ID").toString().equals(district.get("SUPERIOR_ID").toString())) {
					Map<String,Object> whs = new HashMap<String, Object>();
					whs.put("id", district.get("ID"));
					whs.put("key", district.get("ID"));
					whs.put("title", district.get("AREA_NAME"));
					whs.put("areaType", district.get("AREA_TYPE"));
					whs.put("parentKey", district.get("SUPERIOR_ID"));
					whs.put("rootKey", warehouse.get("SUPERIOR_ID"));
					whs.put("isLeaf", true);
					children.add(whs);
					resListString.add(StrKit.toString(district.get("ID")));
				}
			}
			wh.put("children", children);
			resList.add(wh);
		}
	return resList;
}
    
    
    private List<String> getWmsStockInfoByControlIdWisform(String controlId, String dataAuth) {
    	List<Map<String, Object>> warehouseList = BussStoreKeeper.getWmsAreaByStoreEmp(controlId, "3", dataAuth);//仓库
    	List<Map<String, Object>> districtList = BussStoreKeeper.getWmsAreaByStoreEmp(controlId, "4", dataAuth);;//库区
    	List<String> resListString = new ArrayList<String>();
    	for (Map<String, Object>  warehouse : warehouseList) {
    		Map<String,Object> wh = new HashMap<String, Object>();
			resListString.add(StrKit.toString(warehouse.get("ID")));
			for (Map<String, Object> district : districtList) {
				if (warehouse.get("ID").toString().equals(district.get("SUPERIOR_ID").toString())) {
					resListString.add(StrKit.toString(district.get("ID")));
				}
			}
		}
	return resListString;
}



	/**
     * 
     * @MethodName: getWmsStockInfo
     * @Description: 获取当前组织机构仓库数据
     * @author wangxiang
     * @param dataAuth
     * @return List<Map<String,Object>>
     * @date 2022-10-25 11:08:09
     */
    private List<Map<String, Object>> getWmsStockInfo(String dataAuth) {
    	
    	List<Map<String, Object>> resList = new ArrayList<Map<String, Object>>();
    	List<Map<String, Object>> warehouseList = BussArea.getWmsAreaGroup( "", "1", dataAuth);//仓库
    	List<Map<String, Object>>  districtList = BussArea.getWmsAreaGroup( "","2", dataAuth);;//库区
    	for (Map<String, Object>  warehouse : warehouseList) {
    		Map<String,Object> wh = new HashMap<String, Object>();
    		List<Map<String,Object>> children = new ArrayList<Map<String, Object>>();
			wh.put("id", warehouse.get("ID"));
    		wh.put("title", warehouse.get("AREA_NAME"));
    		wh.put("areaType", warehouse.get("AREA_TYPE"));
			wh.put("parentKey", warehouse.get("SUPERIOR_ID"));			
			wh.put("key", warehouse.get("ID"));
			for (Map<String, Object> district : districtList) {
				Object whidObj = warehouse.get("ID");
				Object districtIdObj = district.get("SUPERIOR_ID");
				if (whidObj == null || districtIdObj == null) {
					continue;
				}
				if (whidObj.equals(districtIdObj)) {
					Map<String,Object> whs = new HashMap<String, Object>();
					whs.put("id", district.get("ID"));
					whs.put("key", district.get("ID"));
					whs.put("title", district.get("AREA_NAME"));
					whs.put("areaType", district.get("AREA_TYPE"));
					whs.put("parentKey", district.get("SUPERIOR_ID"));
					whs.put("rootKey", warehouse.get("SUPERIOR_ID"));
					whs.put("isLeaf", true);
					children.add(whs);
				}
			}
			if(children.size()==0) {
				wh.put("isLeaf", true);
			}
			wh.put("children", children);
			resList.add(wh);
		}
    	
	return resList;
}



    
    
    
//	
//	/**
//	 * 
//	 * @MethodName: getTree
//	 * @Description: 获取仓库树形数据
//	 * @author wangxiang
//	 * @param whsList
//	 * @return List<Map<String,Object>>
//	 * @date 2022-10-21 09:47:06
//	 */
//	private List<Map<String,Object>>  getWhsTree(String RootId,List<Map<String,Object>> whsList){
//		
//		List<Map<String,Object>>  treeList = new LinkedList<Map<String,Object>>();
//		
//		for (Map<String, Object> whs : whsList) {
//			if(RootId.equals(whs.get("SUPERIOR_SN").toString())) {
//				Map<String,Object> m = new HashMap<String, Object>();
//				m.put("id", whs.get("AREA_SN"));
//				m.put("title", whs.get("AREA_NAME"));
//				m.put("areaType", whs.get("AREA_TYPE"));
//				m.put("parentKey", whs.get("SUPERIOR_SN"));
//				m.put("children",getChild(whs.get("AREA_SN").toString(), whs.get("AREA_SN").toString(),whsList));
//				treeList.add(m);
//			}
//		}
//		return treeList;
//	}
//	
//	private List<Map<String,Object>> getChild(String RootId,String code, List<Map<String,Object>> whsList){
//		List<Map<String,Object>>  childrenList = new LinkedList<Map<String,Object>>();
//		
//		for (Map<String, Object> whs : whsList) {
//			if(code.equals(whs.get("SUPERIOR_SN").toString())) {
//				Map<String,Object> m = new HashMap<String, Object>();
//				m.put("id", whs.get("AREA_SN"));
//				m.put("title", whs.get("AREA_NAME"));
//				m.put("areaType", whs.get("AREA_TYPE"));
//				m.put("parentKey", whs.get("SUPERIOR_SN"));
//				m.put("rootKey", RootId);
//				m.put("children",getChild(RootId, whs.get("AREA_SN").toString(),whsList));
//				childrenList.add(m);
//			}
//		}
//		return childrenList;
//	}

}
