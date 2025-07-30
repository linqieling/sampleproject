package moredev.configinfo.productbom.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.sdk.ServiceFacade;


/**  
* @ClassName: BussBom  
* @Description: 对产品信息继续增删改
* @author chs
* @date 2023年1月4日  
*    
*/  
public class BussBom {
    /**
     * @param
     * @return boolean
     * @Description: 校验产品版本+面别是否唯一
     * @Author: zxm
     * @ChangeLog: 2022-02-08 zf 创建方法
     */
    public static String checkProductSideIsOnly(String modelCodeId, String modelVer, String productSide, String dataAuth) {
        String dataId = "";
        String sql = " SELECT T.id FROM T_CO_BOM_ITEM_POSITION T WHERE  T.MODEL_CODE_ID=? AND T.MODEL_VER=? and PRODUCT_SIDE=? AND T.DATA_AUTH=?";

        List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{modelCodeId, modelVer, productSide, dataAuth});
        if (list != null && list.size() > 0) {
            dataId = (String) list.get(0).get("id");
        }
        return dataId;
    }

	/**  
	* @Description:返回表格数据
	* @param @param map
	* @param @return    参数  
	* @return Map<String,Object>    返回类型  
	* @author chs
	* @date 2023年1月4日 
	*/  
	public static List<Map<String, Object>> getTableInfo(HashMap<String, Object> map) {
		// TODO Auto-generated method stub
		 String sql = " SELECT * FROM T_CO_BOM_ITEM_POSITION T WHERE  T.MODEL_CODE_ID=? AND T.MODEL_VER=? and PRODUCT_SIDE=? AND T.DATA_AUTH=?";
		 String dataAuth = (String) map.get("dataAuth");
		 String modelCodeId = (String) map.get("modelCodeId");
		 String modelVer = (String) map.get("modelVer");
		 String productSide = (String) map.get("productSide");
		 List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[]{modelCodeId, modelVer, productSide, dataAuth});
		return list;
	}

	/**  
	* @Description: 删除原先的物料坐标信息
	* @param @param productSide
	* @param @param modelCodeId
	* @param @param modelVersion
	* @param @param dataAuth    参数  
	* @return void    返回类型  
	* @author chs
	* @date 2023年1月4日 
	*/  
	public static void delProductXYInfo(String productSide, String modelCodeId, String modelVersion, String dataAuth) {
		// TODO Auto-generated method stub
		String delSql = " DELETE FROM T_CO_BOM_ITEM_POSITION T WHERE T.MODEL_CODE_ID=? AND T.MODEL_VER=? and PRODUCT_SIDE=? AND T.DATA_AUTH=? ";
		ServiceFacade.getDaoSupport().executeSQL(delSql, new Object[] {modelCodeId,modelVersion,productSide,dataAuth});
	}
}
