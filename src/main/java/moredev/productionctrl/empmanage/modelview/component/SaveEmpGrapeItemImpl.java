
package moredev.productionctrl.empmanage.modelview.component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.buss.db.prduct.model.Project;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.empmanage.modelview.component.service.EmpGrapeService;

/**
 * @ClassName
 * @Description: ...TODO 员工项目设置
 * @version v1.0
 * @author lgh
 * @date 2022年11月23日下午2:21:29
 */
public class SaveEmpGrapeItemImpl implements FuncService
{
   /**
       * 操作功能类源码
       * @context 业务模型相关请求上下文
       * @return T
   */
	EmpGrapeService empGrapeService=new EmpGrapeService();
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
			return (T) Result.fail(ServiceFacade.getMessageSource().getProText("参数不能为空", "default_module"));
			
		}
		//部门ID
		String dept = jsonObject.optString("deptId");
		String[] deptList=jsonObject.optString("deptList").split(",");
		//项目名称
		String[] itemName=jsonObject.optString("itemName").split(",");
		//单项总分
		String[] score=jsonObject.optString("score").split(",");
		UserPrincipal  userPrincipal = context.getUserPrincipal();
		try {
			if (StrKit.isBlank(itemName.toString())&&StrKit.isBlank(score.toString())) {
				Result.fail(ServiceFacade.getMessageSource().getProText("请至少选择一个项目", "default_module"));
			}
			List<String> listG = Arrays.asList(itemName);
			List<String> listD = Arrays.asList(deptList);
			Set<String> stringDept=new HashSet<>(listD);
			Double totalScore = 0.0;
			Set<String> stringGroup=new HashSet<>(listG);
			if (listG.size() != stringGroup.size()) {
				return (T) Result.fail(ServiceFacade.getMessageSource().getProText("重复提交相同的考核项目", "default_module"));
		    }

			if (stringDept.size()!=1) {
				return (T) Result.fail(ServiceFacade.getMessageSource().getProText("请勿设置多个部门", "default_module"));
			}
			for (int i = 0; i < itemName.length; i++) {
				if ("".equals(itemName[i])) {
					return (T) Result.fail(ServiceFacade.getMessageSource().getProText("考核项目不得为空", "default_module"));
				}
				if (""==score[i]) {
					return (T) Result.fail(ServiceFacade.getMessageSource().getProText("单项总分不得为空", "default_module"));
				}
				totalScore += Double.valueOf(score[i]);
				if (totalScore>100) {
					return (T) Result.fail(ServiceFacade.getMessageSource().getProText("项目总分不得超过100", "default_module"));
				}
			}
			//查找员工葡萄图项目表唯一性T_EMP_GRAPE_ITEM
			int count=empGrapeService.queryOnlyEmpGrapeItem(dept);
			if (count == 0) {
				for (int i = 0; i < itemName.length; i++) { 
					String uuid = IdKit.getSortedID(); 
					BigDecimal scoreInt = BigDecimal.valueOf(Double.valueOf(score[i]));
					// new BigDecimal(Integer.parseInt(score[i]));
					Project project=new Project();
					project.setId(uuid);
					project.setDataAuth(userPrincipal.getDataAuth());
					project.setDeptId(userPrincipal.getDeptId());
					project.setCreateTime(DateKit.currentTime());
					project.setCreateUser(userPrincipal.getUserId());
					project.setEmpDept(dept);
					project.setItemName(itemName[i]);
					project.setScore(scoreInt);
					empGrapeService.saveEmpGrapeItem(project);
				}
			}else {
				empGrapeService.delEmpGroupItem(dept);
				for (int i = 0; i < itemName.length; i++) { 
					String uuid = IdKit.getSortedID(); 
					BigDecimal scoreInt = BigDecimal.valueOf(Double.valueOf(score[i]));
					Project project=new Project();
					project.setId(uuid);
					project.setDataAuth(userPrincipal.getDataAuth());
					project.setDeptId(userPrincipal.getDeptId());
					project.setCreateTime(DateKit.currentTime());
					project.setCreateUser(userPrincipal.getUserId());
					project.setEmpDept(dept);
					project.setItemName(itemName[i]);
					project.setScore(scoreInt);
					empGrapeService.saveEmpGrapeItem(project);
				}
			}
			
		} catch (Exception e) {
			// TODO: handle exception
			return (T) Result.fail(ServiceFacade.getMessageSource().getProText("保存失败", "default_module"));
		}
		
	    return (T) Result.success(ServiceFacade.getMessageSource().getProText("保存成功", "default_module"));
	}
}
