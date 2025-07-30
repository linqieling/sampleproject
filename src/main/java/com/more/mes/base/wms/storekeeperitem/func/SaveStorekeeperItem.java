
package com.more.mes.base.wms.storekeeperitem.func;

import java.util.Date;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONArray;
import org.json.JSONObject;

import com.more.buss.db.wms.storekeeperitem.ItemControl;
import com.more.buss.db.wms.storekeeperitem.ItemControlDetail;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.wms.storekeeperitem.BussStoreKeeper;

/**
 * 
 * @ClassName: SaveStorekeeperItem
 * @Description: 保存新增库管员信息
 * @author wangxiang
 * @date 2022-10-25 07:57:42
 */
public class SaveStorekeeperItem implements FuncService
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
    	//库管员
    	String storeEmp = jsonObject.optString("storeEmp");
    	//是否超管
    	String isSuper = jsonObject.optString("isSuper");
    	//物料
    	JSONArray materialList = jsonObject.getJSONArray("materialList");
    	//物料分组
    	JSONArray materialGroup = jsonObject.getJSONArray("materialGroup");
    	//仓库
    	JSONArray warehouse = jsonObject.getJSONArray("warehouse");
    	
    	if(StrKit.isBlank(storeEmp)) {
    		return (T) Result.fail("缺少库管员参数");
    	}
    	if(StrKit.isBlank(isSuper)) {
    		return (T) Result.fail("是否超管参数缺少");
    	}
    	try {
    		int count = BussStoreKeeper.getControlUserId(storeEmp, dataAuth);
        	if(count > 0) {
        		return (T) Result.fail("该库管员已存在");
        	}
        	String controlId = IdKit.fastSimpleUUID();
        	ItemControl itemControl = new ItemControl();
        	itemControl.setId(controlId);
        	itemControl.setCreateUser(userId);
        	itemControl.setCreateTime(new Date());
        	itemControl.setDataAuth(dataAuth);
        	itemControl.setDeptId(deptId);
    		itemControl.setStoreEmp(storeEmp);//库管员Id
    		itemControl.setIsSuper(isSuper);//是否超管
    		itemControl.setMemo("");
    		BussStoreKeeper.addItemControl(itemControl);
    		//明细
    		ItemControlDetail itemControlDetail = new ItemControlDetail();
    		itemControlDetail.setControlId(controlId);
    		itemControlDetail.setDataAuth(dataAuth);
    		itemControlDetail.setCreateUser(userId);
    		itemControlDetail.setCreateTime(new Date());
    		itemControlDetail.setDeptId(deptId);
    		
    		//物料
    		if (null != materialList && materialList.length() > 0) {
    			for (int i = 0; i < materialList.length(); i++) {
    				itemControlDetail.setId(IdKit.fastSimpleUUID());
    				itemControlDetail.setControlType("2");
    				itemControlDetail.setControlValue(materialList.getJSONObject(i).optString("id"));
    				BussStoreKeeper.addControlDetail(itemControlDetail);
    			}
    		}
    		//物料分组
    		if (null != materialGroup && materialGroup.length() > 0) {
    			for (int i = 0; i < materialGroup.length(); i++) {
    				itemControlDetail.setId(IdKit.fastSimpleUUID());
    				itemControlDetail.setControlType("1");
    				itemControlDetail.setControlValue(materialGroup.getJSONObject(i).optString("id"));
    				BussStoreKeeper.addControlDetail(itemControlDetail);
    			}
    		}
    		//仓库/库区
    		if(null != warehouse && warehouse.length() > 0) {
    			for (int i = 0; i < warehouse.length(); i++) {
    				itemControlDetail.setId(IdKit.fastSimpleUUID());
					itemControlDetail.setControlType("3");
    				itemControlDetail.setControlValue(warehouse.getJSONObject(i).optString("id"));
    				BussStoreKeeper.addControlDetail(itemControlDetail);
    				//库区
    				JSONArray districtCodes =	warehouse.getJSONObject(i).getJSONArray("children");
    				if(null !=districtCodes && districtCodes.length() > 0) {
    					for (int j = 0; j < districtCodes.length(); j++) {
    						itemControlDetail.setId(IdKit.fastSimpleUUID());
    						itemControlDetail.setControlType("4");
    						itemControlDetail.setControlValue(districtCodes.getJSONObject(j).optString("id"));
    						BussStoreKeeper.addControlDetail(itemControlDetail);
    					}
    				}
    			}
    		}
		} catch (Exception e) {
			return (T) Result.fail("新增库管员失败:"+ e.getMessage());
		}
    	
    	return (T) Result.success("新增库管员成功");
	}
}
