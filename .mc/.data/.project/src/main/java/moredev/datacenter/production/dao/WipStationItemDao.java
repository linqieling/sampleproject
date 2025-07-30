package moredev.datacenter.production.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;
import moredev.datacenter.production.model.entity.WipStationItem;

import java.util.List;
import java.util.Map;

/**
 * @InterfaceName: WipStationItemDao //类名
 * @Description: //描述
 * @Authour: fxy
 * @Data: 2023/4/10 16:55
 */
public interface WipStationItemDao extends BaseDao<WipStationItem> {
    List<Map<String,Object>> getItemTable(String[] proSns, String dataAuth);
 
    List<Map<String,Object>> getFedder(String proSn,String dataAuth);

}
