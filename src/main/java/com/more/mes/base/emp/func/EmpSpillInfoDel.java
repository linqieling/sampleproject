
package com.more.mes.base.emp.func;

import com.more.fw.api.buss.service.FuncService;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONArray;
import org.json.JSONObject;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;

import net.bytebuddy.asm.Advice.This;

public class EmpSpillInfoDel implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
	private final Log log = LogFactory.getLog(This.class);
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	//获取信息
    	HttpServletRequest request = context.getRequest();
    	String requestPostData = context.getRequestPostData(request);
    	String dataAuth = context.getUserPrincipal().getDataAuth();
    	String userId = context.getUserPrincipal().getUserId();
    	JSONObject jsonStr = new JSONObject(requestPostData);
    	DaoSupport daoSupport = context.getDaoSupport();
    	try {
    		// Editer: YJH | 2023/12/18 | 任务【4913】 员工技能管理调整为wisfomr模式 | 员工技能要绑定组织机构
    		//获取员工技能信息
        	String empId = jsonStr.optString("empId");
        	JSONArray empIdList = null;
        	empIdList = jsonStr.getJSONArray("empIdList");
        	//	单个ID
        	if(!"".equals(empId) && empId != null &&  empIdList.length() < 1) {
            	String sql = "DELETE FROM T_EMP_SKILL_INFO WHERE EMP_ID=? AND DATA_AUTH=?";
            	daoSupport.executeSQL(sql, new Object[] {empId, dataAuth});
        	}else if(empIdList.length()>0){
        		//id数组有数值就批量删除
        		String join = StringUtils.join(empIdList, "','");
        		String sql = "DELETE FROM T_EMP_SKILL_INFO T WHERE T.EMP_ID IN ('" + join
        				+ "') AND T.DATA_AUTH = ?";
        		daoSupport.executeSQL(sql, new Object[] { dataAuth });
        	}else {
        		return (T)Result.fail("传入参数为空");
        	}
        	
        	return (T)Result.success("删除成功");
		} catch (Exception e) {
			// TODO: handle exception
			log.error("删除失败"+e.getMessage());
			return (T)Result.fail("删除失败"+e.getMessage());
		}
		
	}
}
