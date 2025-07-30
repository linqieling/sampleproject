package moredev.productionctrl.technology.materialconfiguration.dao;

import com.more.buss.db.materialinfo.CoBom;
import com.more.fw.sdk.mvc.dao.BaseDao;

import java.util.List;
import java.util.Map;

public interface MaterialCoBomDao extends BaseDao<CoBom> {
    List<Map<String, Object>> checkBomInfo(String modelCodeId, String bomVer, String dataAuth);
    int checkBomItem(String modelCodeId, String bomVer, String itemCode, String pointLocation,
                     String dataAuth);
    int checkBomItem(String modelCode, String isValid, String itemCode, String dataAuth);
}