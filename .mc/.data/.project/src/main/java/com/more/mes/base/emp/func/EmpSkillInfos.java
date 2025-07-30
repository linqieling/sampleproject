
package com.more.mes.base.emp.func;

import com.more.buss.db.prduct.model.EmpSkillInfo;
import com.more.fw.api.buss.service.FuncService;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;

import net.bytebuddy.asm.Advice.This;

public class EmpSkillInfos implements FuncService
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
    	String requestPostData = context.getRequestPostData(request);
    	String dataAuth = context.getUserPrincipal().getDataAuth();
    	String userId = context.getUserPrincipal().getUserId();
    	JSONObject jsonStr = new JSONObject(requestPostData);
    	DaoSupport daoSupport = context.getDaoSupport();
    	try {
    		String empId = jsonStr.optString("empId");
    		// Editer: YJH | 2023/12/18 | 任务【4913】 员工技能管理调整为wisfomr模式 | 员工技能要绑定组织机构
    		String sql = "SELECT T.ID,T.GROUP_CODE,T.MEMO ,T.PRODUCT_STEP, T.SKILL_LEVEL, T.STARTING_TIME, T.EXPIRATION_TIME FROM T_EMP_SKILL_INFO T "
    				+ " LEFT JOIN SY_DICT_VAL V ON   T.SKILL_LEVEL = V.CODE AND V.DICT_CODE ='SKILL_LEVEL' " +
					"  WHERE T.EMP_ID=? AND T.DATA_AUTH=?";
    		List<EmpSkillInfo> queryForBeanList = daoSupport.queryForBeanList(sql, new Object[] {empId, dataAuth},EmpSkillInfo.class);
    		return (T)Result.success("查询成功",queryForBeanList);
		} catch (Exception e) { 
			// TODO: handle exception
			log.error("保存失败"+e.getMessage());
			return (T)Result.fail("查询失败"+e.getMessage());
		}
	}
}
