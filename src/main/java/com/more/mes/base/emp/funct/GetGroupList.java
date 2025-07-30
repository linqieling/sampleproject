
package com.more.mes.base.emp.funct;

import com.more.buss.db.prduct.model.EmpSkillInfo;
import com.more.fw.api.buss.service.FuncService;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;
import org.springframework.ui.Model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.mes.base.emp.vo.EmpSkillInfoVo; 

import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import net.bytebuddy.asm.Advice.This;

public class GetGroupList implements FuncService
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
    		//员工姓名
    		String empName = jsonStr.optString("empId");
    		//生产阶别
    		String groupId = jsonStr.optString("groupId");
			//查询工序表头
    		Map<String, Object> dataMap = new HashMap<String, Object>();
    		//表头条件
    		Map<String, Object> titilParam = new HashMap<String, Object>();
    		String groupSql = "SELECT * FROM T_CO_GROUP WHERE 1=1 AND DATA_AUTH = :dataAuth  ";
    		
    		if(StringUtils.isNotEmpty(groupId)) {
    			groupSql += " AND ID = :groupId";
    			titilParam.put("groupId", groupId);
    		}
    		titilParam.put("dataAuth", dataAuth);
    		List<CoGroup> coGroups = daoSupport.queryForBeanList(groupSql, titilParam,CoGroup.class);
    		
    		dataMap.put("tiltle",coGroups);
    		//获取员工技能信息
    		String empSql = "SELECT T.*,T1.NAME  FROM T_EMP_SKILL_INFO T LEFT JOIN SY_USER T1 ON T.EMP_ID = T1.ID WHERE T.DATA_AUTH = :dataAuth ";
    		Map<String, Object> param = new HashMap<String, Object>();
    		param.put("dataAuth", dataAuth);
    		if(StringUtils.isNotEmpty(empName)) {
    			empSql += " AND EMP_ID = :empId ";
    			param.put("empId", empName);
    		}
    		if(StringUtils.isNotEmpty(groupId)) {
    			empSql += " AND GROUP_ID = :groupId";
    			param.put("groupId", groupId);
    		}
    		List<EmpSkillInfoVo> empSkillInfos = daoSupport.queryForBeanList(empSql, param, EmpSkillInfoVo.class);
    		//分组
    		Map<String, List<EmpSkillInfoVo>> empMap = empSkillInfos.stream().collect(Collectors.groupingBy(EmpSkillInfoVo::getEmpId));
    		dataMap.put("datas", empMap);
    		return (T)Result.success("查询成功",dataMap);
		} catch (Exception e) {
			// TODO: handle exception
			log.error("员工技能信息查询失败"+e.getMessage());
			return (T)Result.fail("查询失败"+e.getMessage());
		}
	}
}
