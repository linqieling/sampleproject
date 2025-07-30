package moredev.productionctrl.technology.ecnchangemanage.dao;

import java.util.List;
import java.util.Map;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;

import moredev.productionctrl.technology.ecnchangemanage.model.entity.CoEcnInfo;
import moredev.productionctrl.technology.ecnchangemanage.model.entity.CoEcnItem;
import moredev.productionctrl.technology.ecnchangemanage.model.entity.CoEcnProduct;

public class ECNChangeManagDaoImpl extends BaseDaoImpl<CoEcnInfo> implements IECNChangeManagDao {
	
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	
	@Override
	public PagingResult<Map<String, Object>> getProjectDetails(String modelId,String projectNo,String itemCode,String dataAuth,Pager pager){
		Map<String, Object> map = MapKit.newHashMap();
		String sql = "SELECT T.ID AS BOM_ID,\r\n" + "       T.ITEM_CODE_ID,\r\n" + "       T5.NAME          DATAAUTH,\r\n" + "       T3.PROJECT_NO,\r\n" + 
				"       T4.ITEM_CODE,\r\n" + "       T3.STATUS        AS PROJECT_STATUS,\r\n" + "       T4.ITEM_NAME,\r\n" + 
				"       T.PRODUCT_STEP,\r\n" + "       T.ITEM_QTY,\r\n" + "       T.ITEM_UNIT,\r\n" + "       T.POINT_LOCATION\r\n" + "  FROM T_PM_PROJECT_DETAIL T\r\n" + 
				"  LEFT JOIN SY_DICT_VAL T2\r\n" + "    ON T.PRODUCT_SIDE = T2.CODE\r\n" + "   AND T2.DICT_CODE = 'PRODUCT_SIDE'\r\n" + 
				"  LEFT JOIN SY_DEPT T5\r\n" + "    ON T5.ID = T.DATA_AUTH\r\n" + 
				"  LEFT JOIN T_PM_PROJECT_BASE T3\r\n" + "    ON T3.ID = T.PROJECT_ID\r\n" + 
				"  JOIN T_CO_ITEM T4\r\n" + "    ON T4.ID = T.ITEM_CODE_ID\r\n" + "   AND T4.DATA_AUTH = T.DATA_AUTH\r\n" + 
				"  LEFT JOIN T_CO_BOM T6\r\n" + "    ON T6.ID = T3.MODEL_CODE_ID\r\n" + "   AND T6.DATA_AUTH = T.DATA_AUTH\r\n" + 
				" WHERE 1 = 1\r\n" + "  AND T.DATA_AUTH = :dataAuth";
		map.put("dataAuth", dataAuth);
		String sqlWhere = "";
		if(StrKit.isNotBlank(modelId)) {
			sqlWhere += " AND T6.ID = :modelId \r\n";
			map.put("modelId", modelId);
		}
		if(StrKit.isNotBlank(projectNo)) {
			sqlWhere += " AND T3.PROJECT_NO = :projectNo \r\n";
			map.put("projectNo", projectNo);
		}
		if(StrKit.isNotBlank(itemCode)) {
			sqlWhere += " AND T4.PROJECT_NO = :itemCode \r\n";
			map.put("itemCode", itemCode);
		}
		sql = sql+sqlWhere;
		return daoSupport.pageForMapList(sql, pager, map);
	}

	@Override
	public void insertEcnInfo(CoEcnInfo coEcnInfo) {
		daoSupport.insert(coEcnInfo);
	}

	@Override
	public void insertEcnItem(CoEcnItem coEcnItem) {
		daoSupport.insert(coEcnItem);
	}

	@Override
	public void insertEcnProduct(CoEcnProduct coEcnProduct) {
		daoSupport.insert(coEcnProduct);
	}
	
	@Override
	public List<Map<String, Object>> getEcnItem(String ecnId, String changeType) {
		String sql = "SELECT T.ITEM_ID,\r\n" + "       T.ITEM_QTY,\r\n" + "       T.ITEM_UNIT,\r\n" + "   T.PROJECT_NO ,\r\n" + 
				"       T.POINT_LOCATION,\r\n" + "       T.PRODUCT_STEP,\r\n" + "       T.CHANGE_ITEM_ID,\r\n" +  
				"       T.CHANGE_QTY,\r\n" + "       T.BOM_ID,\r\n" + "       T2.ITEM_CODE,\r\n" + " T2.ITEM_SPEC,\r\n" +
				"       T2.ITEM_NAME,\r\n" + "       T3.ITEM_CODE AS CHANGE_ITEM_CODE\r\n" + "  FROM T_CO_ECN_ITEM T\r\n" + 
				"  LEFT JOIN T_CO_ITEM T2\r\n" + "    ON T2.ID = T.ITEM_ID\r\n" + 
				"  LEFT JOIN T_CO_ITEM T3\r\n" + "    ON T3.ID = T.CHANGE_ITEM_ID\r\n" + 
				" WHERE T.ECN_ID = ?\r\n" + "   AND T.CHANGE_TYPE = ?";
		List<Map<String, Object>> infoList = daoSupport.queryForMapList(sql, ecnId, changeType);
		return daoSupport.convertMapKey(infoList, MapKeyCaseType.UPPER);
	}

	@Override
	public void deleteEcnItem(String ecnId) {
		String sql = "DELETE FROM T_CO_ECN_ITEM WHERE ECN_ID = ?";
		daoSupport.executeSQL(sql, ecnId);
	}

	@Override
	public void deleteEcnProduct(String ecnId) {
		String sql = "DELETE FROM T_CO_ECN_PRODUCT WHERE ECN_ID = ?";
		daoSupport.executeSQL(sql, ecnId);
	}

	@Override
	public void editEcnInfo(CoEcnInfo coEcnInfo) {
		daoSupport.update(coEcnInfo);
	}

	@Override
	public void updateFileGroupId(String fileGroupId, String fileId) {
		ServiceFacade.getDaoSupport().executeSQL("update ms_upload_file set DATA_ID = ? , GROUP_ID = ? where id = ? ",new Object[] {fileGroupId,fileGroupId,fileId});
	}

	@Override
	public List<Map<String, Object>> getFilePath(String fileGroupId) {
		String sql ="SELECT ID, PATH\r\n" + 
				"  FROM MS_UPLOAD_FILE\r\n" + 
				" WHERE GROUP_ID = ?";
		return daoSupport.queryForMapList(sql,fileGroupId);
	}

	@Override
	public Map<String, Object> getFileGroupId(String ecnId) {
		String sql = "SELECT FILE_PATH FROM T_CO_ECN_INFO WHERE ID = ?";
		return daoSupport.queryForMap(sql,ecnId);
	}

	@Override
	public void deleteEcnInfo(String ecnId) {
		String sql = "DELETE FROM T_CO_ECN_INFO WHERE ID = ?";
		daoSupport.executeSQL(sql, ecnId);
	}

	@Override
	public void updateEcnState(String ecnId, String ecnState) {
		String sql = "UPDATE T_CO_ECN_INFO SET ECN_STATE = ? WHERE ID = ?";
		daoSupport.executeSQL(sql, ecnState,ecnId);
	}

	public Object getProQty(String modelCode, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "SELECT SUM(PRO_QTY) AS PRO_QTY FROM T_WIP_TRACKING WHERE MODEL_CODE=? AND DATA_AUTH=?";
		return daoSupport.queryForInt(sql, new Object[]{modelCode,dataAuth});
	}

	public Object getStockInfo(String modelCode, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "SELECT SUM(ITEM_QTY) AS ITEM_QTY FROM T_WMS_STOCK_INFO WHERE ITEM_CODE=? AND DATA_AUTH=?";
		return daoSupport.queryForInt(sql, new Object[]{modelCode,dataAuth});
	}

	public Object getOutInfo(String modelCode, String dataAuth) {
		// TODO Auto-generated method stub
		// 蔡仁雄，bug：36775，防止异常数据，负数取0
		String sql = "SELECT GREATEST(SUM(OUT_QTY),0) AS OUT_QTY FROM T_WMS_OUTSTOCK_ITEM WHERE ITEM_CODE=? AND DATA_AUTH=?";
		return daoSupport.queryForInt(sql, new Object[]{modelCode,dataAuth});
	}

}
