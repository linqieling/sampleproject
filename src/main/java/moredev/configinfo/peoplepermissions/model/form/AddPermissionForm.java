package moredev.configinfo.peoplepermissions.model.form;

import java.util.List;

import moredev.configinfo.peoplepermissions.model.entity.CoUserCompetence;
import moredev.configinfo.peoplepermissions.model.entity.CoUserWork;

/**
 * 
 * @ClassName: AddPermissionForm
 * @Description: 表单——添加权限
 * @author wangxiang
 * @date 2023-01-11 16:01:46
 */
public class AddPermissionForm {

	/**
	 * 权限列表
	 */
	public List<CoUserCompetence> userCompetenceList;
	
	/**
	 * 人员工作列表
	 */
	public List<CoUserWork> userWorkList;

	public List<CoUserCompetence> getUserCompetenceList() {
		return userCompetenceList;
	}

	public void setUserCompetenceList(List<CoUserCompetence> userCompetenceList) {
		this.userCompetenceList = userCompetenceList;
	}

	public List<CoUserWork> getUserWorkList() {
		return userWorkList;
	}

	public void setUserWorkList(List<CoUserWork> userWorkList) {
		this.userWorkList = userWorkList;
	}
	
	
	
}
