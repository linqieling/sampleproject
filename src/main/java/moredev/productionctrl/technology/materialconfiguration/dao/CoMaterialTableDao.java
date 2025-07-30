package moredev.productionctrl.technology.materialconfiguration.dao;

import java.util.List;
import java.util.Map;

import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.mesinfo.productionctrl.technology.materiallist.model.entity.CoMaterialTable;


public interface CoMaterialTableDao extends BaseDao<CoMaterialTable> {
    String queryIdByCode(String code,String id,String dataAuth);
 
	List<Map<String, Object>> checkOnlyTable(String areaId, String isValid, String dataAuth, String modelCodeId,
                                       String modelVer, String trackType, String id, String productSide);
    Map<String, Object> getMtId(String areaId, String trackType, String dataAuth);
    Map<String,Object> checkBookList( String tableNo,String loadpoint);
    
    List<Map<String, Object>> getProSideByProID(String ProID);
}
 