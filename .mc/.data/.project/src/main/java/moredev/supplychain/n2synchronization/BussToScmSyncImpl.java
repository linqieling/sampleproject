package moredev.supplychain.n2synchronization;

import java.util.List;
import java.util.Map;

import com.more.fw.sdk.ServiceFacade;

/**
 * @ClassName    n2同步供应链
 * @Description: BussToScmSyncImpl
 * @version v1.0
 * @author lgh
 * @date 2022年11月18日
 */
public class BussToScmSyncImpl {

	/**@Description: 获取参数信息数据
	 * @return
	 * @return List<Map<String,Object>>
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月18日 下午2:20:12
	 */
	public List<Map<String, Object>> getSysPraIntData() {
		// TODO Auto-generated method stub
		String sql="SELECT T.DATA_AUTH FROM T_SYS_PARAMETER_INI T WHERE T.VR_CLASS='G011' AND T.VR_VALUE='1' ";
		List<Map<String, Object>> list= ServiceFacade.getDaoSupport().queryForMapList(sql);
		return list;
	}

	/**@Description: TODO n2供应链是否存在
	 * @param n2DataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月18日 下午2:29:00
	 */
	public int getOnylSysPraInt(String n2DataAuth) {
		// TODO Auto-generated method stub
		String sql="SELECT COUNT(*) FROM T_SYS_PARAMETER_INI T WHERE T.VR_CLASS='WMS040' AND T.VR_VALUE='2' AND T.DATA_AUTH=? ";
		int count=ServiceFacade.getDaoSupport().queryForInt(sql, n2DataAuth);
		return count;
	}

	public List<Map<String, Object>> getWmsReceiveDocList(String n2DataAuth) {
		// TODO Auto-generated method stub
		String sql ="SELECT T.DOC_NO,TO_CHAR(T.CREATE_TIME, 'YYYY-MM-DD HH24:MI:SS') CREATE_TIME "
				+ "FROM T_WMS_RECEIVE_DOC T WHERE T.IS_SYNC_ML = 'N' AND T.DOC_TYPE = 'DJ02' AND T.DATA_AUTH = ? ";
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql, n2DataAuth);
		return list;
	}

	public List<Map<String, Object>> getWmsReceiveDocItemList(String docNo, String n2DataAuth) {
		// TODO Auto-generated method stub
		String sql ="SELECT T.DOC_NO OUTCODE,\r\n" + 
				"       T.ITEM_SEQ,\r\n" + 
				"       T.ITEM_CODE MATERIALCODE,\r\n" + 
				"       T2.ITEM_NAME MATERIALNAME,\r\n" + 
				"       T2.ITEM_SPEC MATERIALSPEC,\r\n" + 
				"       TT.MIN_PACK MINPACKAGE,\r\n" + 
				"       T.PLAN_QTY PLANNUMBER,\r\n" + 
				"       T.RECEIVE_QTY,\r\n" + 
				"       T.GIFT_QTY,\r\n" + 
				"       T.MEMO,\r\n" + 
				"       '' BATCHNUM,\r\n" + 
				"       T.STATUS,\r\n" + 
				"       TO_CHAR(T.FINISH_TIME, 'YYYY-MM-DD') SENDDATE,\r\n" + 
				"       TT.ITEM_GENRE,\r\n" + 
				"       T3.VALUE MATERIALGROUP,\r\n" + 
				"       T2.UNIT,\r\n" + 
				"       T4.VALUE UNIT\r\n" + 
				"  FROM T_WMS_RECEIVE_ITEM T\r\n" + 
				"  LEFT JOIN T_CO_ITEM T2\r\n" + 
				"    ON T.ITEM_CODE_ID = T2.ID \r\n" + 
				"   AND T.DATA_AUTH = T2.DATA_AUTH \r\n" + 
				"  LEFT JOIN T_CO_ITEM_EXTEND TT\r\n" + 
				"    ON T2.ID=TT.ITEM_ID   \r\n" + 
				"   AND T2.DATA_AUTH = TT.DATA_AUTH \r\n" + 
				"  LEFT JOIN SY_DICT_VAL T3\r\n" + 
				"    ON TT.ITEM_GENRE = T3.CODE\r\n" + 
				"   AND T3.DICT_CODE = 'ITEM_GENRE'\r\n" + 
				"  LEFT JOIN SY_DICT_VAL T4\r\n" + 
				"    ON T2.UNIT = T4.CODE\r\n" + 
				"   AND T4.DICT_CODE = 'CI_UNIT'\r\n" + 
				" WHERE T.DOC_NO = ?\r\n" + 
				"   AND T.DATA_AUTH =?";
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql, docNo,n2DataAuth);
		return list;
	}

	public void updateWmsReceiveDoc(String docNo, String n2DataAuth) {
		// TODO Auto-generated method stub
		String sql ="UPDATE T_WMS_RECEIVE_DOC SET IS_SYNC_ML ='Y' WHERE DOC_NO=?  AND  DATA_AUTH = ? ";
		ServiceFacade.getDaoSupport().executeSQL(sql,docNo,n2DataAuth);
	}

}
