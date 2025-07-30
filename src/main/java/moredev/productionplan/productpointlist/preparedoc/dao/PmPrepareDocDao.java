package moredev.productionplan.productpointlist.preparedoc.dao;

import java.util.List;
import java.util.Map;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * @ClassName	产前确认单数据层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2023年1月9日下午2:02:53
 */
public class PmPrepareDocDao {

	/**@Description: TODO 产品料号唯一性校验
	 * @param modelCodeId 产品ID
	 * @param dataAuth	组织机构
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年1月10日 
	 */
	public int getByModelCodeId(String modelCodeId,String dataAuth) {
		// TODO Auto-generated method stub	
		String sql ="SELECT COUNT(*) FROM T_PM_PREPARE_DOC T WHERE T.MODEL_CODE_ID=?  AND T.DATA_AUTH=? ";
		int count=ServiceFacade.getDaoSupport().queryForInt(sql,modelCodeId,dataAuth);
		return count;
	}

	public int isCheckUser(String id, String userId) {
		// TODO Auto-generated method stub
		String sql ="SELECT COUNT(*) FROM T_PM_PREPARE_DOC_SUB T WHERE T.ID=? AND T.CHECK_USER=? ";
		int count=ServiceFacade.getDaoSupport().queryForInt(sql,id,userId);
		return count;
	}

	public List<Map<String, Object>> getPmPrepareDocSubList(String id) {
		// TODO Auto-generated method stub
		String sql ="SELECT * FROM T_PM_PREPARE_DOC_SUB T WHERE T.ID=?";
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,id);
		list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	
//	
	
	//getItemInfoByAudit
	public List<Map<String, Object>> getPmPrepareDocList(String id) {
		// TODO Auto-generated method stub
		String sql ="SELECT pmPrepareDocSub.CREATE_TIME AS CREATETIME,\r\n" + 
				"       pmPrepareDocSub.EDIT_USER   AS EDITUSER,\r\n" + 
				"       pmPrepareDocSub.DEPT_ID     AS DEPTID,\r\n" + 
				"       pmPrepareDocSub.DATA_AUTH   AS DATAAUTH,\r\n" + 
				"       pmPrepareDocSub.CREATE_USER AS CREATEUSER,\r\n" + 
				"       pmPrepareDocSub.ID          AS ID,\r\n" + 
				"       checkDept.NAME              AS ITEMID_CHECKDEPT_NAME,\r\n" + 
				"       ppi.ITEM_SN                 AS ITEMID_PPI_ITEMSN,\r\n" + 
				"       ppi.ITEM_NAME               AS ITEMID_PPI_ITEMNAME,\r\n" + 
				"       ppi.ITEM_TYPE               AS ITEMID_PPI_ITEMTYPE,\r\n" + 
				"       ppi.PRODUCT_STEP            AS ITEMID_PPI_PRODUCTSTEP,\r\n" + 
				"       ppi.AFFECT_INFO             AS ITEMID_PPI_AFFECTINFO,\r\n" + 
				"       pmPrepareDocSub.STATUS      AS STATUS,\r\n" + 
				"       pmPrepareDocSub.CHECK_USER  AS CHECKUSER,\r\n" + 
				"       pmPrepareDocSub.CHECK_MEMO  AS CHECKMEMO,\r\n" + 
				"       auditUser.NAME              AS AUDITUSER_NAME,\r\n" + 
				"       pmPrepareDocSub.AUDIT_MEMO  AS AUDITMEMO,\r\n" + 
				"       pmPrepareDocSub.AUDIT_TIME  AS AUDITTIME,\r\n" + 
				"       pmPrepareDocSub.ITEM_ID     AS ITEMID\r\n" + 
				"  FROM T_PM_PREPARE_DOC_SUB pmPrepareDocSub\r\n" + 
				"  LEFT JOIN T_PM_PREPARE_ITEM_SUB itemId\r\n" + 
				"    ON pmPrepareDocSub.ITEM_ID = itemId.ID\r\n" + 
				"  LEFT JOIN SY_DEPT checkDept\r\n" + 
				"    ON itemId.CHECK_DEPT = checkDept.ID\r\n" + 
				"  LEFT JOIN T_PM_PREPARE_ITEM ppi\r\n" + 
				"    ON itemId.ITEM_ID = ppi.ID\r\n" + 
				"  LEFT JOIN SY_USER auditUser \r\n" + 
				"    ON pmPrepareDocSub.AUDIT_USER = auditUser.ID\r\n" + 
				" WHERE pmPrepareDocSub.DOC_ID = ? ";
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql, id);
		list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
	
	
	public int isAuditUser(String id, String userId) {
		// TODO Auto-generated method stub
		String sql ="SELECT COUNT(*) FROM T_PM_PREPARE_DOC_SUB T WHERE T.ID=? AND T.AUDIT_USER=? ";
		int count=ServiceFacade.getDaoSupport().queryForInt(sql,id,userId);
		return count;
	}
	
	public void updatePrepareDocSure(String id, String status) {
		// TODO Auto-generated method stub
		String sql ="UPDATE T_PM_PREPARE_DOC  SET  STATUS=?, EDIT_USER=?, EDIT_TIME=? WHERE  ID=?";
		UserPrincipal userPrincipal=HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		ServiceFacade.getDaoSupport().executeSQL(sql,status,userPrincipal.getUserId(),DateKit.currentTime(),id);
	}

	public void updatePrepareDocSubSure(String idSub, String status, String memoSub) {
		// TODO Auto-generated method stub
		String sql ="UPDATE T_PM_PREPARE_DOC_SUB  SET  STATUS=?, CHECK_USER=?, CHECK_TIME=?, CHECK_MEMO=? WHERE ID=?";
		UserPrincipal userPrincipal=HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		ServiceFacade.getDaoSupport().executeSQL(sql,status,userPrincipal.getUserId(),DateKit.currentTime(),memoSub,idSub);
		
	}

	public void updatePrepareDocAudit(String id, String status) {
		// TODO Auto-generated method stub
		String sql ="UPDATE T_PM_PREPARE_DOC  SET  STATUS=?, EDIT_USER=?, EDIT_TIME=? WHERE  ID=?";
		UserPrincipal userPrincipal=HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		ServiceFacade.getDaoSupport().executeSQL(sql,status,userPrincipal.getUserId(),DateKit.currentTime(),id);
	}

	public void updatePrepareDocSubAudit(String idSub, String status, String memoSub) {
		// TODO Auto-generated method stub
		String sql ="UPDATE T_PM_PREPARE_DOC_SUB  SET  STATUS=?, AUDIT_USER=?, AUDIT_TIME=?, AUDIT_MEMO=? WHERE ID=?";
		UserPrincipal userPrincipal=HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		ServiceFacade.getDaoSupport().executeSQL(sql,status,userPrincipal.getUserId(),DateKit.currentTime(),memoSub,idSub);
		
	}

	public void updatePrepareDocSubChange(String status, String idSub, String memoSub) {
		// TODO Auto-generated method stub
		String sql ="UPDATE T_PM_PREPARE_DOC_SUB  SET  STATUS=?, CHANGE_TIME=?, CHANGE_MEMO=? WHERE ID=?";
		//UserPrincipal userPrincipal=HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		ServiceFacade.getDaoSupport().executeSQL(sql,status,DateKit.currentTime(),memoSub,idSub);
	}

	public void updatePrepareDocChange(String id, String status,String isOpen,String memo) {
		// TODO Auto-generated method stub
		String sql ="UPDATE T_PM_PREPARE_DOC  SET  STATUS=?, IS_OPEN=?, MEMO=?, EDIT_USER=?, EDIT_TIME=? WHERE  ID=?";
		UserPrincipal userPrincipal=HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		ServiceFacade.getDaoSupport().executeSQL(sql,status,isOpen,memo,userPrincipal.getUserId(),DateKit.currentTime(),id);
	}

	public List<Map<String, Object>> getPmPrepareDocByItemCodeId(String modelCodeId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql="SELECT T6.ID, \r\n" + 
				"       T6.DATA_AUTH , \r\n" + 
				"       T.MODEL_ID, \r\n" + 
				"       T6.ID ITEM_ID, \r\n" + 
				"       T2.ITEM_SN  \"ITEM_ID#ppi#ITEM_SN\", \r\n" + 
				"       T2.ITEM_NAME \"ITEM_ID#ppi#ITEM_NAME\", \r\n" + 
				"       T2.ITEM_TYPE \"ITEM_ID#ppi#ITEM_TYPE\", \r\n" + 
				"       T2.PRODUCT_STEP  \"ITEM_ID#ppi#PRODUCT_STEP\", \r\n" + 
				"       T2.AFFECT_INFO  \"ITEM_ID#ppi#AFFECT_INFO\",  \r\n" + 
				"       T2.MEMO,\r\n" + 
				"       T6.Check_Dept \"ITEM_ID#check_DEPT#NAME\",\r\n" + 
				"       T6.check_user, \r\n" + 
				"       T6.audit_user       \r\n" + 
				"  FROM T_PM_PREPARE_MODEL_SUB T \r\n" + 
				"  LEFT JOIN T_PM_PREPARE_MODEL T1 \r\n" + 
				"    ON T1.ID = T.MODEL_ID \r\n" + 
				"  LEFT JOIN T_PM_PREPARE_ITEM T2 \r\n" + 
				"    ON T.ITEM_ID = T2.ID \r\n" + 
				"  LEFT JOIN T_PM_PREPARE_ITEM_SUB T6 \r\n" + 
				"    ON T2.ID = T6.ITEM_ID \r\n" + 
				" WHERE T1.MODEL_CODE_ID= ? \r\n" + 
				"   AND T1.DATA_AUTH = ? ";
		List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql,modelCodeId,dataAuth);
		queryForMapList = ServiceFacade.getDaoSupport().convertMapKey(queryForMapList, MapKeyCaseType.UPPER);
		return queryForMapList;
	}

}
