package moredev.productionctrl.technology.materialconfiguration.dao;

import com.more.fw.sdk.mvc.dao.BaseDao;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;

import java.util.List;
import java.util.Map;

public interface MaterialConfigurationCoAreaDao extends BaseDao<CoArea> {
    List<Map<String, Object>> getAreaInfoAndVerifyData(String areaSn, String dataAuth, String isValid, String cheskSn);

    String getAreaSnById(String areaId, String dataAuth);

    List<Map<String, Object>> getDeviceType(String areaSn, String dataAuth, String isValid);
    Map<String,Object> checkDeviceBookList(String areaSn, String deviceSeq, String tableNo,String loadpoint, String dataAuth);

    List<Map<String, Object>> getAreaList(String areaType, String trackVal, String dataAuth);
}
  