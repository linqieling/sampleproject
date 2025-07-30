package moredev.productionctrl.technology.productconfiguration.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.technology.productconfiguration.model.entity.CoModelInfo;

public class ProductAttributeDao {
	
	public List<Map<String,Object>> getProductAttribute(String modelId){
		String sql="SELECT * FROM T_CO_MODEL_INFO WHERE MODEL_ID=:modelId";
		Map<String, String> map = new HashMap<String, String>();
		map.put("modelId", modelId);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		return daoSupport.queryForMapList(sql, map);
	}
	
	public List<CoModelInfo> getProductAttributeHasDefault(String modelId){
		String sql="SELECT *\r\n" + 
				"  FROM T_CO_MODEL_INFO A\r\n" + 
				"  LEFT JOIN T_CO_BOM B\r\n" + 
				"    ON B.ID = A.MODEL_ID\r\n" + 
				"   AND B.DATA_AUTH = A.DATA_AUTH\r\n" + 
				" WHERE A.IS_DEFAULT = 'Y'\r\n" + 
				"   AND B.ITEM_CODE_ID =\r\n" + 
				"       (SELECT ITEM_CODE_ID FROM T_CO_BOM WHERE ID = :modelId)\r\n" + 
				"   and A.MODEL_ID <> :modelId";
		Map<String, String> map = new HashMap<String, String>();
		map.put("modelId", modelId);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		return daoSupport.queryForBeanList(sql, map,CoModelInfo.class);
	}
	
	public void updateProductAttributeHasDefault(String modelId){
		String sql="UPDATE T_CO_MODEL_INFO T\r\n" + 
				"   SET IS_DEFAULT = 'N'\r\n" + 
				" WHERE EXISTS (SELECT *\r\n" + 
				"          FROM T_CO_MODEL_INFO A\r\n" + 
				"          LEFT JOIN T_CO_BOM B\r\n" + 
				"            ON B.ID = A.MODEL_ID\r\n" + 
				"           AND B.DATA_AUTH = A.DATA_AUTH\r\n" + 
				"         WHERE T.ID = A.ID\r\n" + 
				"           AND A.IS_DEFAULT = 'Y'\r\n" + 
				"           AND B.ITEM_CODE_ID =\r\n" + 
				"               (SELECT ITEM_CODE_ID FROM T_CO_BOM WHERE ID = ?)\r\n" + 
				"           AND A.MODEL_ID <> ?)";
		ServiceFacade.getDaoSupport().executeSQL(sql,new Object[] {modelId,modelId});
	}

}
