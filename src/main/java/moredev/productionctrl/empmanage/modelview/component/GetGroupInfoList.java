
package moredev.productionctrl.empmanage.modelview.component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.mes.util.resolve.MapKeyToUpperCase;

/**
 * 
 * @ClassName: GetGroupInfoList
 * @Description: 获取工序信息按阶别分组
 * @author wangxiang
 * @date 2023-02-09 16:08:06
 */
public class GetGroupInfoList implements FuncService
{
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	
    	String dataAuth = context.getUserPrincipal().getDataAuth();
    	
    	BussEmpGrape buss = new BussEmpGrape();
    	
    	List<Map<String,Object>> productStepList =  buss.getGroupProductStepList();

    	List<Map<String,Object>> groupList =  buss.getGroupInfoList(dataAuth);
    	
    	
    	List<Map<String,Object>>  dataList = new ArrayList<Map<String,Object>>();
    	
    	for (int i = 0; i < productStepList.size(); i++) {
    		Map<String,Object> data = new HashMap<String, Object>();
    		String key = StrKit.toString(productStepList.get(i).get("KEY"));
    		String productStep = StrKit.toString(productStepList.get(i).get("VALUE"));
    		data.put("KEY", key);
    		data.put("VALUE", productStep);
    		
    		List<Map<String,Object>>  chList = new ArrayList<Map<String,Object>>();
    		
    		for (int j = 0; j < groupList.size(); j++) {
    			if(key.equals(groupList.get(j).get("PRODUCT_STEP").toString())) {
    				chList.add(groupList.get(j));
    			}
			}
    		chList = MapKeyToUpperCase.upperCaseMapList(chList);
    		data.put("CHILDREN", chList);
    		
    		dataList.add(data);
		}
    	return (T) Result.success("查询成功", dataList);
	}
}
