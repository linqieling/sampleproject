
package moredev.productionctrl.empmanage.modelview.component;

import com.more.buss.db.prduct.model.EmpAmpeliographGrade;
import com.more.fw.api.buss.service.FuncService;

import org.json.JSONObject;
import org.springframework.ui.Model;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.servlet.http.HttpServletRequest;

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
 * @Description: ...TODO 员工等级设置
 * @version v1.0
 * @author lgh
 * @date 2022年11月23日下午3:32:55
 */
public class SaveEmpGrapeLevelImpl implements FuncService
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
		String[] level=jsonObject.optString("level").split(",");
		String[] score=jsonObject.optString("score").split(",");
		String[] color=jsonObject.optString("color").split(",");
		UserPrincipal  userPrincipal = context.getUserPrincipal();
		try {
			List<String> listL = Arrays.asList(level);
			Set<String> stringLevel = new HashSet<>(listL);
			if (listL.size() != stringLevel.size()) {
				return (T) Result.fail(ServiceFacade.getMessageSource().getProText("重复提交相同的等级", "default_module"));
				
			}
			List<String> listS = Arrays.asList(score);
			Set<String> stringScore = new HashSet<>(listS);
			if (listS.size() != stringScore.size()) {
				return (T) Result.fail(ServiceFacade.getMessageSource().getProText("重复提交相同的分数", "default_module"));
			}

			List<String> listC = Arrays.asList(color);
			Set<String> stringColor = new HashSet<>(listS);
			if (listC.size() != stringColor.size()) {
				return (T) Result.fail(ServiceFacade.getMessageSource().getProText("重复提交相同的颜色", "default_module"));
			}
			for (int i = 0; i < level.length; i++) {
				if ("".equals(level[i])) {
					return (T) Result.fail(ServiceFacade.getMessageSource().getProText("等级不得为空", "default_module"));
				}
				if ("".equals(score[i])) {
					return (T) Result.fail(ServiceFacade.getMessageSource().getProText("分数不得为空", "default_module"));
				}
				if ("".equals(color[i])) {
					return (T) Result.fail(ServiceFacade.getMessageSource().getProText("颜色不得为空", "default_module"));
				}

			}
			empGrapeService.delEmpLevelItem(userPrincipal.getDataAuth());	
			for (int i = 0; i < level.length; i++) {
				String id =IdKit.getSortedID();
				BigDecimal scoreInt =new BigDecimal(Integer.parseInt(score[i])) ;
				BigDecimal levelInt = new BigDecimal(Integer.parseInt(level[i]));
				EmpAmpeliographGrade empAmpeliographGrade=new EmpAmpeliographGrade();
				empAmpeliographGrade.setId(id);
				empAmpeliographGrade.setCreateTime(DateKit.currentTime());
				empAmpeliographGrade.setCreateUser(userPrincipal.getUserId());
				empAmpeliographGrade.setDataAuth(userPrincipal.getDataAuth());
				empAmpeliographGrade.setDeptId(userPrincipal.getDeptId());
				empAmpeliographGrade.setGrapeColor(color[i]);
				empAmpeliographGrade.setGrapeScore(scoreInt);
				empAmpeliographGrade.setGrapeLevel(levelInt);				
				empGrapeService.saveEmpGrapeLevel(empAmpeliographGrade);
			}
			
		} catch (Exception e) {
			// TODO: handle exception
			return (T) Result.fail(ServiceFacade.getMessageSource().getProText("保存失败", "default_module"));
		}
		
	    return (T) Result.success(ServiceFacade.getMessageSource().getProText("保存成功", "default_module"));
	}
}
