package com.more.mes.base.qm.sampleinfo.func;
/**
 * 
 * @MethodName: ItemCheck
 * @Description: 检验功能类
 * @author lgh
 * @param id,dataAuth
 * @return list
 * @date 2022-10-14 13:57:25
 */
import java.util.List;
import java.util.Map;

import com.more.buss.db.samplemod.QmTestItemTemplate;
import com.more.buss.db.samplemod.QmTestItemTemplateSub;
import com.more.buss.db.testitemsetting.QmTestItemSettingSub;
import com.more.fw.sdk.ServiceFacade;

public class ItemCheck {
	
	public boolean isExistTestItemSn(String testItemSn, String dataAuth) {
		int n = ServiceFacade.getDaoSupport().queryForInt("SELECT COUNT(1) FROM T_QM_TEST_ITEM T WHERE T.TEST_ITEM_SN= ? AND T.DATA_AUTH=? ",testItemSn,dataAuth);
		if(n == 0 ) {
			return false;
		}else {
			return true;
		}
	}

	/**
	 * 
	 * @MethodName: getModIdbyItemId
	 * @Description: 查询检验项目与模板关系表
	 * @author lgh
	 * @param id,dataAuth
	 * @return list
	 * @date 2022-09-30 13:57:25
	 */
	public List<Map<String, Object>> getModIdbyItemId(String id ,String dataAuth) {
		String sqlString="SELECT T.TEMPLATE_ID,T.ITEM_ID FROM T_QM_TEST_ITEM_TEMPLATE_SUB T WHERE T.ITEM_ID=? AND T.DATA_AUTH=? ";				
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sqlString,id,dataAuth);		
		return list;	
	}
	/**
	 * 
	 * @MethodName: getConfigbyItemId
	 * @Description: 查询检验项目是否与项目类型设置关联
	 * @author lgh
	 * @param id,dataAuth
	 * @return list
	 * @date 2022-09-30 13:57:25
	 */
	public List<Map<String, Object>> getConfigbyItemId(String id ,String dataAuth) {
		String sqlString="SELECT T.ID ,T.TEST_ITEM_SN ,ITEM_SETTING_ID FROM T_QM_TEST_ITEM_SETTING_SUB T LEFT JOIN T_QM_TEST_ITEM T1 ON T.TEST_ITEM_SN = T1.TEST_ITEM_SN AND T.DATA_AUTH=T1.DATA_AUTH WHERE T1.ID =? AND T.DATA_AUTH=? ";	
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sqlString,id,dataAuth);
		return list;	
	}
	
	public int getModItemCount(String id ,String dataAuth){
		String sqlString="SELECT COUNT(1) FROM T_QM_TEST_ITEM_TEMPLATE_SUB T WHERE T.TEMPLATE_ID = ?  AND T.DATA_AUTH= ? ";
		int n = ServiceFacade.getDaoSupport().queryForInt(sqlString,id,dataAuth);
		return n;
	}
	
	public int getConfigItemCount(String id ,String dataAuth) {
		String sqlString = "SELECT COUNT(1) FROM T_QM_TEST_ITEM_SETTING_SUB T WHERE T.ITEM_SETTING_ID = ?  AND T.DATA_AUTH= ? ";
		int n = ServiceFacade.getDaoSupport().queryForInt(sqlString,id,dataAuth);
		return n;
	}
	
	public QmTestItemTemplateSub selectQmTestItemSub(String itemId ,String templateId) {
		String sql="SELECT T.ID FROM T_QM_TEST_ITEM_TEMPLATE_SUB T WHERE T.ITEM_ID=? AND T.TEMPLATE_ID=?";		
		QmTestItemTemplateSub qmTestItemTemplateSub=ServiceFacade.getDaoSupport().queryForBean(sql, new Object[] {itemId,templateId}, QmTestItemTemplateSub.class);
		return qmTestItemTemplateSub;
	}
	
	public QmTestItemSettingSub selectQmTestItemSettingSub(String id ,String testItemSn) {
		String sql="SELECT T.ID FROM   T_QM_TEST_ITEM_SETTING_SUB T WHERE  T.ID=? AND T.TEST_ITEM_SN=? ";		
		QmTestItemSettingSub qmTestItemSettingSub=ServiceFacade.getDaoSupport().queryForBean(sql, new Object[] {id,testItemSn}, QmTestItemSettingSub.class);
		return qmTestItemSettingSub;
	}
	

}
