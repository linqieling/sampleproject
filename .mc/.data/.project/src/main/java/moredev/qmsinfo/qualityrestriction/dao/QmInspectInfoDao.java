package moredev.qmsinfo.qualityrestriction.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;

import java.util.List;
import java.util.Map;

/**
 * @InterfaceName: QmInspectInfoDao //类名
 * @Description: //描述
 * @Authour: fxy
 * @Data: 2023/4/11 10:19
 */
public interface QmInspectInfoDao extends BaseDao<QmInspectInfo> {
    List<Map<String,Object>> queryInspectMsg(String docNo, String dataAuth);
}
