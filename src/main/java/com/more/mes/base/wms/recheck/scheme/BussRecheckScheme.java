package com.more.mes.base.wms.recheck.scheme;

import java.util.Date;
import java.util.List;

import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;

/**
 * @ClassName
 * @Description: 库存复检方案公共类
 * @version v1.0
 * @author lgh
 * @date 2022年10月21日上午10:58:42
 */
public class BussRecheckScheme {

	/**@Description: TODO 根据物料id修改复检方案id
	 * @param itemIds
	 * @param recheckId
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @param now 
	 * @date 2022年10月21日 上午11:56:04
	 */
	
	public  void editItemByRecheck(String itemIds, String recheckId,Date editTime, String editUser,String dataAuth) {
		String	sql="UPDATE T_CO_ITEM_EXTEND  SET RECHECK_ID= ?,EDIT_TIME= ?,EDIT_USER= ? WHERE ITEM_ID= ? AND DATA_AUTH=?";
		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {recheckId,editTime,editUser,itemIds,dataAuth});		
	}

	/**@Description: 校验物料是否被使用
	 * @param string
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月21日 下午2:33:48
	 */
	public int checkItemInfo(String itemId,String dataAuth) {
		String	sql="SELECT COUNT(*) FROM T_CO_ITEM_EXTEND T WHERE T.ITEM_ID= ? AND T.DATA_AUTH=? AND T.RECHECK_ID IS NOT NULL ";
		int count=ServiceFacade.getDaoSupport().queryForInt(sql,itemId,dataAuth);
		return count;
		
	}
	
	/**@Description: TODO 方案名称唯一校验
	 * @param name
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月21日 下午3:33:14
	 */
	public int checkSchemeName(String name,String dataAuth) {
		String	sql="SELECT COUNT(*) FROM T_WMS_RECHECK_SCHEME T WHERE T.NAME= ? AND T.DATA_AUTH=? ";
		int count =ServiceFacade.getDaoSupport().queryForInt(sql,name,dataAuth);
		return count ;
	}

	/**@Description: TODO 物料信息是否被使用
	 * @param itemId 物料id
	 * @param reCheckId  复检方案id
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月24日 下午1:58:51
	 */
	public int checkEditItemInfo(String itemId, String reCheckId,String dataAuth) {
		String	sql="SELECT COUNT(*) FROM T_CO_ITEM_EXTEND T WHERE T.DATA_AUTH=? AND T.ITEM_ID=?  AND T.RECHECK_ID !=? AND T.RECHECK_ID IS NOT NULL ";
		int count =ServiceFacade.getDaoSupport().queryForInt(sql,dataAuth,itemId,reCheckId);
		return count;
	}

	/**@Description: TODO 物料扩展信息
	 * @param reCheckId 
	 * @return
	 * @return List<CoItemExtend>
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月24日 下午2:20:02
	 */
	public List<CoItemExtend> getCoItemExtendList(String reCheckId,String dataAuth) {
		String  sql="select ID,ITEM_ID from  T_CO_ITEM_EXTEND t where T.Recheck_Id=? AND T.DATA_AUTH=? ";
		List<CoItemExtend> list=ServiceFacade.getDaoSupport().queryForBeanList(sql,new Object[] {reCheckId,dataAuth},CoItemExtend.class);
		return list;
	}

	/**@Description: TODO 修改功能 校验库存复检方案名称 唯一值 
	 * @param name
	 * @param dataAuth
	 * @param reCheckId
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月24日 下午4:33:39
	 */
	public int checkEditSchemeName(String name, String dataAuth, String reCheckId) {
		String	sql="SELECT COUNT(*) FROM T_WMS_RECHECK_SCHEME T WHERE T.NAME  = ? AND T.DATA_AUTH=? AND T.ID != ? ";
		int count=ServiceFacade.getDaoSupport().queryForInt(sql,name,dataAuth,reCheckId);
		return count;
		// TODO Auto-generated method stub
		
	}

	public void delItemByRecheck(String reCheckId,Date editTime,String editUser,String id) {
		// TODO Auto-generated method stub
		String	sql="UPDATE T_CO_ITEM_EXTEND  SET RECHECK_ID= ?,EDIT_TIME= ?,EDIT_USER= ? WHERE RECHECK_ID= ?";
		ServiceFacade.getDaoSupport().executeSQL(sql, new Object[] {reCheckId,editTime,editUser,id});		
	}

	public int checkItemInfoWithDel(String checkId) {
		// TODO Auto-generated method stub
		String	sql="SELECT COUNT(*) FROM T_CO_ITEM_EXTEND T WHERE T.RECHECK_ID=? ";
		int count=ServiceFacade.getDaoSupport().queryForInt(sql,checkId);
		return count;
	}

	public int getCoItemExtendById(String id, String dataAuth) {
		String	sql="SELECT COUNT(*) FROM T_CO_ITEM_EXTEND T WHERE T.ITEM_ID=? AND T.DATA_AUTH=? ";
		int count=ServiceFacade.getDaoSupport().queryForInt(sql,id,dataAuth);
		return count;
	}

		
}
	
	
	
	
	



