package moredev.qualitycenter.abnormalquality.dao;

import java.util.List;
import java.util.Map;

import com.more.fw.api.security.UserPrincipal;

import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import moredev.qmsinfo.abnormalquality.model.entity.CoQeInfo;
import moredev.qmsinfo.abnormalquality.model.entity.WipFreezeInfo;
import moredev.qmsinfo.abnormalquality.model.entity.WipFreezeInfoLog;

public interface WipFreezeInfoDao {

	/**@Description: 根据sn获取冻结信息
	 * @param areSn
	 * @param userPrincipal
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月29日 
	 */
	List<Map<String, Object>> getWipTracking(String areSn, UserPrincipal userPrincipal);

	/**@Description: 保存	产品冻结信息表
	 * @param wipFreezeInfo
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月29日 
	 */
	void saveWipFreezeInfo(WipFreezeInfo wipFreezeInfo);

	/**@Description: 修改产品在制表
	 * @param wipTracking
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月29日 
	 */
	void updateWipTracking(WipTracking wipTracking);

	/**@Description: 保存	产品冻结信息日志表
	 * @param wipFreezeInfoLog
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月29日 
	 */
	void saveWipFreezeInfoLogId(WipFreezeInfoLog wipFreezeInfoLog);

	/**@Description: 通过id查找品质异常单信息表
	 * @param id
	 * @return
	 * @return CoQeInfo
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月30日 
	 */
	CoQeInfo getCoQeInfoById(String id);

	/**@Description:通过 检验单ID查找Sn信息
	 * @param inspectLot
	 * @return
	 * @return List<Map<Object,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月30日 
	 */
	List<Map<String, Object>> getWipTrackingByDocId(String inspectLot);


	/**
	 * @MethodName: editStockStatusInfoN
	 * @Description: 修改库存物料状态为解冻
	 * @author gjx
	 * @param proSn
	 * @param dataAuth void
	 * @date 2024-6-21
	 */
	void editStockStatusInfoN(String proSn, String dataAuth);

	/**
	 * @MethodName: editStockStatusInfoY
	 * @Description: 修改库存物料状态为冻结
	 * @author gjx
	 * @param proSn
	 * @param dataAuth void
	 * @date 2024-6-21
	 */
	void editStockStatusInfoY(String proSn, String dataAuth);
}
