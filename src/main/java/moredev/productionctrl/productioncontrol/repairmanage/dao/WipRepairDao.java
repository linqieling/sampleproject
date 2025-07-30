package moredev.productionctrl.productioncontrol.repairmanage.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipRepair;

import java.util.List;
import java.util.Map;

/**
 * @InterfaceName: WipRepairDao //类名
 * @Description: //描述
 * @Authour: fxy
 * @Data: 2023/4/11 10:50
 */
public interface WipRepairDao extends BaseDao<WipRepair> {
    List<Map<String,Object>> getWipRepairMsg(String proSn, String dataAuth);
}
