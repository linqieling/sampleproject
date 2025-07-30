package moredev.productionctrl.empmanage.modelview.component.service;

import java.util.Date;
import java.util.List;
import java.util.Map;

import com.more.buss.db.prduct.model.Ampeliograph;
import com.more.buss.db.prduct.model.EmpAmpeliographGrade;
import com.more.buss.db.prduct.model.Project;
import com.more.fw.api.pager.McPager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.empmanage.model.entity.EmpGrapeFormSub;
import moredev.productionctrl.empmanage.modelview.component.BussEmpGrape;

/**
 * @ClassName   
 * @Description: ...TODO  葡萄员工绩效业务层
 * @version v1.0
 * @author lgh
 * @date 2022年11月23
 */
public class EmpGrapeService {
	BussEmpGrape bussEmpGrape=new BussEmpGrape();
	public List<Map<String, Object>> getdateInfoYmd(String empId, String empDate) {
		List<Map<String, Object>> list=bussEmpGrape.getdateInfoYmd(empId,empDate);
		return list;
	}
	/**@Description: TODO methods
	 * @param dataAuth
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月23日 下午2:37:25
	 */
	public void delEmpLevelItem(String dataAuth) {
		// TODO Auto-generated method stub
		bussEmpGrape.delEmpLevelItem(dataAuth);
	}
	public void saveEmpGrapeLevel(EmpAmpeliographGrade empAmpeliographGrade) {
		bussEmpGrape.saveEmpGrapeLevel(empAmpeliographGrade);
		
	}
	/**@Description: TODO 获取员工等级设置
	 * @param dataAuth
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月23日 下午3:48:07
	 */
	public List<Map<String, Object>> getEmpGrapeLevelInfo(String dataAuth) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list=bussEmpGrape.getEmpGrapeLevelInfo(dataAuth);
		return list;
	}
	/**@Description: TODO methods 通过员工id查找葡萄图项目表是否存在
	 * @param dept
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月24日 上午9:22:34
	 */
	public int queryOnlyEmpGrapeItem(String dept) {
		// TODO Auto-generated method stub
		int count=bussEmpGrape.queryOnlyEmpGrapeItem(dept);
		return count;
	}
	/**@Description: TODO 保存葡萄图项目表数据
	 * @param project
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月24日 上午9:32:49
	 */
	public void saveEmpGrapeItem(Project project) {
		// TODO Auto-generated method stub
		bussEmpGrape.saveEmpGrapeItem(project);
	}
	public void delEmpGroupItem(String dept) {
		// TODO Auto-generated method stub
		bussEmpGrape.delEmpGroupItem(dept);
		
	}
	/**@Description: 获取项目设置信息
	 * @param deptId
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月24日 上午9:43:51
	 */
	public List<Map<String, Object>> getGrapeItemInfo(String deptId,String dataAuth) {
		List<Map<String, Object>> list=bussEmpGrape.getGrapeItemInfo(deptId,dataAuth);
		return list;
	}
	/**@Description: 获取员工葡萄图主表id信息
	 * @param empId
	 * @param thisDate
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月24日 上午10:56:40
	 */
	public List<Map<String, Object>> getEmpGrapeFormId(String empId, String thisDate) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list=bussEmpGrape.getEmpGrapeFormId(empId,thisDate);
		return list;
	}
	public void delEmpGroupSub(String id) {
		// TODO Auto-generated method stub
		bussEmpGrape.delEmpGroupSub(id);
		
	}
	public void delEmpGroupForm(String id) {
		// TODO Auto-generated method stub
		bussEmpGrape.delEmpGroupForm(id);
		
	}
	public void saveEmpGrapeForm(Ampeliograph ampeliograph) {
		// TODO Auto-generated method stub
		bussEmpGrape.saveEmpGrapeItem(ampeliograph);
	}
	/**@Description: TODO 保存葡萄图子表数据
	 * @param empGrapeFormSub
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月24日 上午11:49:24
	 */
	public void saveEmpGrapeSub(EmpGrapeFormSub empGrapeFormSub) {
		// TODO Auto-generated method stub
		bussEmpGrape.saveEmpGrapeSub(empGrapeFormSub);
		
	}
	/**@Description: TODO 获取员工部门信息
	 * @param deptId
	 * @param dataAuth
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月24日 下午3:32:38
	 */
	public List<Map<String, Object>> GetGrapeEmpInfo(String empId, String dataAuth) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list=bussEmpGrape.GetGrapeEmpInfo(empId,dataAuth);
		return list;
	}
	public List<Map<String, Object>> getGrapeEmpBase(String empId) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list=bussEmpGrape.getGrapeEmpBase(empId);
		return list;
	}
	public List<Map<String, Object>> getColorInfo(String dataAuth) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list=bussEmpGrape.getColorInfo(dataAuth);
		return list;
	}
	public List<Map<String, Object>> getGrapeDetailSubInfo(String listId) {
		List<Map<String, Object>> list=bussEmpGrape.getGrapeDetailSubInfo(listId);
		return list;
	}
	public PagingResult<Map<String, Object>> queryData(String dataAuth, String searchDate, String searchEmpId,
			String searchDataAuth, String firstload, McPager page) {
		// TODO Auto-generated method stub
		PagingResult<Map<String, Object>> list =bussEmpGrape.queryData(dataAuth,searchDate,searchEmpId,searchDataAuth,firstload,page);
		return list;
	}
	public List<Map<String, Object>> getdateInfo(String empId, String checkData) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list=bussEmpGrape.getdateInfo(empId, checkData);
		return list;
	}
	public List<Map<String, Object>> getGrapeInfo(String empId, String date, String dataAuth) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list=bussEmpGrape.getGrapeInfo(empId,date,dataAuth);
		return list;
	}
	public List<Map<String, Object>> getGrapeSubInfo(String id) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list=bussEmpGrape.getGrapeInfo(id);
		return list;
	}
	public List<Map<String, Object>> ExeclGrapeInfo(String searchDate, String searchEmpId, String searchDataAuth,
			UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list=bussEmpGrape.ExeclGrapeInfo(searchDate,searchEmpId,searchDataAuth,userPrincipal);
		return list;
	}


}
