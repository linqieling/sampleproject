package moredev.productionctrl.technology.materialconfiguration.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;

import java.util.List;
import java.util.Map;

public interface MaterialCoItemDao extends BaseDao<CoItem> {
    String getIdByCode(String dataAuth, String code);
    List<Map<String, Object>> getitemName(String itemCode, String dataAuth);
    Map<String,Object> getItemSpec(String itemCode, String dataAuth);
}