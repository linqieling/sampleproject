package moredev.configinfo.peoplepermissions.dao;

import java.util.List;
import java.util.Map;

import com.more.buss.db.typeofwork.CoJob;
import com.more.buss.db.typeofwork.CoJobCmdlist;
import com.more.buss.db.typeofwork.CoUserJob;

public interface CoJobDao {

	int getExistByJobName(String jobName, String dataAuth,String id);

	/**@Description: 获取工种设置 未选择的数据
	 * @param jobId
	 * @param deptId
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年5月18日 
	 */
	List<Map<String, Object>> getNoSelectCoJob(String jobId, String deptId);
	
	
	/**@Description: 获取 配置工种 已选择的数据
	 * @param jobId
	 * @param deptId
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年5月18日 
	 */
	List<Map<String, Object>> getSelectCoJob(String jobId, String deptId);

	/**@Description: 新增工种配置
	 * @param coUserjob
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年5月18日 
	 */
	void addCoJobInfo(CoUserJob coUserjob);

	/**@Description: 删除
	 * @param coUserjob
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年5月18日 
	 */
	void deleteCoJobInfo(CoUserJob coUserjob);

	/**@Description: 查询未配置指令集的数据
	 * @param jobId
	 * @param dataAuth
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年5月19日 
	 */
	List<Map<String, Object>> getNotInstructionSetTree(String jobId, String dataAuth);

	List<Map<String, Object>> getOneInstrucJobTreeWisForm(String jobId, String dataAuth,String userId);

	List<Map<String, Object>> getOneInstrucJobTreeChildrenWisForm(String jobId, String dataAuth, String tcsCode,String userId);
	
	
	List<Map<String, Object>> getOneInstrucJobSelectTreeWisForm(String jobId, String dataAuth,String userId);

	List<Map<String, Object>> getOneInstrucJobSelectTreeChildrenWisForm(String jobId, String dataAuth, String tcsCode,String userId);

	int getNoSelectCoJobCount(String jobId, String deptId);

	int getSelectCoJobCount(String jobId, String deptId);

	CoJob getCoJobById(String jobId);

	/**@Description: 配置权限添加
	 * @param coJobCmdlist
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年5月24日 
	 */
	void addCoJobCmdList(CoJobCmdlist coJobCmdlist);

	/**@Description: 配置权限移除
	 * @param coJobCmdlist
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年5月24日 
	 */
	void deleteCoJobCmdList(CoJobCmdlist coJobCmdlist);

	/**@Description: 查询配置权限 未选择 总数
	 * @param jobId
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年5月24日 
	 */
	int getNoSelectCoJobListTreeCount(String jobId, String dataAuth);

	/**@Description: 查询配置权限 已选择 总数
	 * @param jobId
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年5月24日 
	 */
	int getSelectCoJobListTreeCount(String jobId, String dataAuth);

}
