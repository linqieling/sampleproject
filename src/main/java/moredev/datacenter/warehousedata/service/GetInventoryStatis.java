
package moredev.datacenter.warehousedata.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;

import moredev.datacenter.warehousedata.dao.GetInventoryStatisDao;
import moredev.wmsinfo.managemodelconfiguration.areatargetsetting.model.entity.CoTargetSetting;

public class GetInventoryStatis implements FuncService
{

   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
    @Override
	public Object exeFunc(ModelRequestContext context) {
    	GetInventoryStatisDao getInventoryStatisDao = new GetInventoryStatisDao();
    	//获取相对应的查询数据名
    		HttpServletRequest request = context.getRequest();
    	   String flag = request.getParameter("flag");
	        String targetAccuracy = request.getParameter("targetAccuracy");
	        if (StrKit.isBlank(targetAccuracy)) {
	            targetAccuracy = "";
	        }
	        //获取对应的查询条件
	        String[] itemCode = request.getParameterValues("itemCode");
	        String[] whCode = request.getParameterValues("whCode");
	        String[] inEmp = request.getParameterValues("inEmp");
	        String[] cTimeArr = request.getParameterValues("cTimeArr");
	        String[] iTimeArr = request.getParameterValues("iTimeArr");
	        String[] aTimeArr = request.getParameterValues("aTimeArr");
	        String dataAuthParam = request.getParameter("dataAuthParam");        
	        String userId   = request.getParameter("userId");
	       
      
    	
		List<Map<String, Object>> inventoryStatisDatas = null;
//    			getInventoryStatisDao.getInventoryStatisDatas(flag, itemCode, whCode, inEmp, cTimeArr, iTimeArr, aTimeArr, dataAuthParam, userId, targetAccuracy);
		return Result.success(inventoryStatisDatas);
	}
    
    /**
     * 库存周转率键名替换
     */
	public static List<Map<String, Object>> KeyReplacer(List<Map<String, Object>> data) {
		List<Map<String, Object>> newData = new ArrayList<>();  
	      
        for (Map<String, Object> row : data) {  
            Map<String, Object> newRow = new HashMap<>();  
  
            // 替换键名  
            newRow.put("组织机构", row.getOrDefault("dataAuthName", ""));  
            newRow.put("周转率", row.getOrDefault("turnoverRatio", 0));  
            newRow.put("平均库存", row.getOrDefault("avgStock", 0.0));  
            newRow.put("出库数量", row.getOrDefault("outQty", 0));  
            newRow.put("统计日期", row.getOrDefault("statisDate", ""));   
            newRow.put("期末库存", row.getOrDefault("endStock", 0));  
            newRow.put("初期库存", row.getOrDefault("beginStock", 0));  
            newRow.put("天数", row.getOrDefault("DAY", 0));
  
            // 将新行添加到新列表中  
            newData.add(newRow);  
        }  
  
        return newData; 
	}
	
	/**
     * 库存准确率键名替换
     */
	public static List<Map<String, Object>> accurancyKeyReplacer(List<Map<String, Object>> data) {
		List<Map<String, Object>> newData = new ArrayList<>();  
	      
        for (Map<String, Object> row : data) {  
            Map<String, Object> newRow = new HashMap<>();  
  
            // 替换键名  
            newRow.put("组织机构", row.getOrDefault("dataAuthName", ""));   
            newRow.put("统计日期", row.getOrDefault("statisDate", ""));   
            newRow.put("总盘点SN数量", row.getOrDefault("totalCount", 0));    
            newRow.put("无差异SN数量", row.getOrDefault("acoCount", 0));    
            newRow.put("库存准确率", row.getOrDefault("accuracyRate", 0));    
            newRow.put("目标准确率", row.getOrDefault("targetRate", 0));  
  
            // 将新行添加到新列表中  
            newData.add(newRow);  
        }  
  
        return newData; 
	}
	
}
