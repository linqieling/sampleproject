package moredev.configinfo.peoplepermissions.web.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.configinfo.peoplepermissions.dao.BussPermissions;
import moredev.configinfo.peoplepermissions.model.entity.CoUserCompetence;
import moredev.configinfo.peoplepermissions.model.entity.CoUserWork;
import moredev.configinfo.peoplepermissions.model.form.AddPermissionForm;
import moredev.configinfo.peoplepermissions.service.CoJobService;

/**
 * 
 * @ClassName: PermissionsController
 * @Description: 人员权限配置
 * @author wangxiang
 * @date 2023-01-11 15:43:49
 */
@RestController
@RequestMapping("/webmvc/api/permissions")
public class PermissionsController {
	@Autowired
	private CoJobService coJobService;
	
	@PostMapping("/save")
	@ResponseBody
	public Object savePermissionList(@RequestBody AddPermissionForm  addForm) {
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		//登录权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		//人员信息
		List<CoUserCompetence> userCompetenceList = addForm.getUserCompetenceList();
		//工作中心列表
		List<CoUserWork> userWorkList = addForm.getUserWorkList();
		
		//值检验
		if(userCompetenceList.size() ==0 ) {
			return  Result.fail(ServiceFacade.getMessageSource().getProText("人员列表为空", "default_module"));
		}
		if(userWorkList.size() ==0 ) {
			return  Result.fail(ServiceFacade.getMessageSource().getProText("工作中心列表为空", "default_module"));
		}
		
		//存在验证
		for (int i = 0; i < userCompetenceList.size(); i++) {
			boolean flat = BussPermissions.permissionIsExistsByUserId(userCompetenceList.get(i).getUserId(), addForm.userCompetenceList.get(i).getDataAuth());
			if(flat) {
				return  Result.fail(ServiceFacade.getMessageSource().getProText("第%s行人员已存在配置","default_module",i+1));
			}
		}
		try {
			transactionStatus = transactionManager.getTransaction();
			//循环添加
			for (int i = 0; i < userCompetenceList.size(); i++) {
				CoUserCompetence userCompetence = userCompetenceList.get(i);
				userCompetence.setId(IdKit.fastSimpleUUID());
				userCompetence.setDataAuth(userPrincipal.getDataAuth());
				userCompetence.setDeptId(userPrincipal.getDeptId());
				userCompetence.setCreateUser(userPrincipal.getUserId());
				userCompetence.setCreateTime(DateKit.currentTime());
				//工作中心
				userCompetence.setPermissionType("1");
				for (int j = 0; j < userWorkList.size(); j++) {
					CoUserWork userWork = userWorkList.get(j);
					userWork.setId(IdKit.fastSimpleUUID());
					userWork.setDataAuth(userPrincipal.getDataAuth());
					userWork.setDeptId(userPrincipal.getDeptId());
					userWork.setCreateUser(userPrincipal.getUserId());
					userWork.setCreateTime(DateKit.currentTime());
					//跟人员权限表关联
					userWork.setCompetenceId(userCompetence.getId());
				}
				 ServiceFacade.getDaoSupport().insert(userWorkList.toArray());
			}
			 ServiceFacade.getDaoSupport().insert(userCompetenceList.toArray());
		// 事务提交
		transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		return  Result.success(ServiceFacade.getMessageSource().getProText("配置权限成功", "default_module"));
	}
	@PostMapping("/getCoJobInfoList")
	public Response getCoJobInfoList(@RequestBody Map<String, Object> map) {
		return coJobService.getCoJobInfoList(map);
	}
	
	
	
	@PostMapping("/addCoJobInfo")
	public Response addCoJobInfo(@RequestBody Map<String, Object> map) {
		return coJobService.addCoJobInfo(map);
	}
	
	
	@PostMapping("/deleteCoJobInfo")
	public Response deleteCoJobInfo(@RequestBody Map<String, Object> map) {
		return coJobService.deleteCoJobInfo(map);
	}
	
	
	@PostMapping("/getCoJobInfoListCount")
	public Response getCoJobInfoListCount(@RequestBody Map<String, Object> map) {
		return coJobService.getCoJobInfoListCount(map);
	}
	
	@PostMapping("/getNotInstructionSetTree")
	public Response getNotInstructionSetTree(@RequestBody Map<String, Object> map) {
		return coJobService.getNotInstructionSetTree(map);
	}
	
	@PostMapping("/getInstructionSetSelectTree")
	public Response getInstructionSetSelectTree(@RequestBody Map<String, Object> map) {
		return coJobService.getInstructionSetSelectTree(map);
	}
	
	
	@PostMapping("/addConfigurePowerTree")
	public Response addConfigurePowerTree(@RequestBody Map<String, Object> map) {
		return coJobService.addConfigurePowerTree(map);
	}
	
	
	@PostMapping("/deleteConfigurePowerTree")
	public Response deleteConfigurePowerTree(@RequestBody Map<String, Object> map) {
		return coJobService.deleteConfigurePowerTree(map);
	}
	
	
	@PostMapping("/getInstructionSetTreeCount")
	public Response getInstructionSetTreeCount(@RequestBody Map<String, Object> map) {
		return coJobService.getInstructionSetTreeCount(map);
	}
	

}


