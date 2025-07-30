
package com.more.mes.base.template.func;

import com.more.fw.api.buss.service.FuncService;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;
import org.springframework.ui.Model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.base.template.dao.BussCodePrintDao;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import net.bytebuddy.asm.Advice.This;
import oracle.net.aso.l;
/**
 * 条码打印--获取数据项信息
 * @author 罗青寒
 *
 */
public class GetDataItemInfo implements FuncService
{
	private final Log log = LogFactory.getLog(This.class);
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	HttpServletRequest request = context.getRequest();
    	String jsnStr = context.getRequestPostData(request);
    	String dataAuth = context.getUserPrincipal().getDataAuth();
    	JSONObject jsonObject = new JSONObject(jsnStr);
    	//模板id
    	String labelId = jsonObject.optString("labelId");
    	Map<String, Object> resultMap = new HashMap<String, Object>();
    	try {
    		BussTemplateDao bussTemplateDao = new BussTemplateDao();
    		BussCodePrintDao bussCodePrintDao = new BussCodePrintDao();
        	List<Map<String,Object>> getdataItemsInfo = bussTemplateDao.getdataItemsInfo(labelId, dataAuth);
        	getdataItemsInfo = MapKeyToUpperCase.upperCaseMapList(getdataItemsInfo);
        	resultMap.put("itemList", getdataItemsInfo);
        	
        	Map<String, Object> labelInfo = bussCodePrintDao.getLabelInfo(labelId, dataAuth);
        	labelInfo = MapKeyToUpperCase.upperCaseMap(labelInfo);
        	resultMap.put("labelInfo", labelInfo);
        	return (T)Result.success("查询成功",resultMap);
		} catch (Exception e) {
			// TODO: handle exception
			log.error("查询数据项信息失败"+e.getMessage());
			return (T)Result.fail("查询数据项信息失败"+e.getMessage());
		}
	}
}
