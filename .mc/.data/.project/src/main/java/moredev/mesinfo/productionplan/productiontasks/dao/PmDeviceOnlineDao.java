package moredev.mesinfo.productionplan.productiontasks.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmDeviceOnline;

import java.util.List;
import java.util.Map;

/**
 * @InterfaceName: PmDeviceOnlineDao //类名
 * @Description: 在线设备表Dao接口 //描述
 * @Authour: fxy
 * @Data: 2023/4/4 19:41
 */
public interface PmDeviceOnlineDao extends BaseDao<PmDeviceOnline> {
    int checkDeviceTable(String areaId, String deviceSeq, String tableNo, String dataAuth);

    List<Map<String, Object>> checkLoadPoint(String areaId, String deviceSeq,
                                             String tableNo, String loadPoint, String dataAuth);

    Map<String, Object> getMoNumberInfo(String areaId, String deviceSeq, String dataAuth);

    void delDeviceOnline(String dataAuth);

    String getDeviceType(String areaId, String deviceSeq, String dataAuth);
}
