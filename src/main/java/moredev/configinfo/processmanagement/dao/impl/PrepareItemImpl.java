package moredev.configinfo.processmanagement.dao.impl;

import java.util.Map;

import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.configinfo.processmanagement.dao.PrepareItemDao;
import moredev.configinfo.processmanagement.model.entity.PmPrepareItem;
import moredev.configinfo.processmanagement.model.entity.PmPrepareItemSub;
import moredev.productionplan.productpointlist.preparedoc.model.entity.PmPrepareDoc;

@Repository
public class PrepareItemImpl  implements PrepareItemDao{

	@Override
	public int getPrepareItemByItemSn(String itemSn, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<PmPrepareItem> iWrapper=WrapperBuilder.create(PmPrepareItem.class);
		iWrapper.eq(PmPrepareItem::getItemSn, itemSn)
		.eq(PmPrepareItem::getDataAuth, dataAuth);
		int count = (int)ServiceFacade.getDaoSupport().count(iWrapper);
		return count;
	}

	@Override
	public Map<String, Object> getPmPrepareItemByid(String id) {
		// TODO Auto-generated method stub
		String sql="SELECT T.ID,\r\n" + 
				"       T.DEPT_ID,\r\n" + 
				"       T.CREATE_USER,\r\n" + 
				"       T.CREATE_TIME,\r\n" + 
				"       T.EDIT_USER,\r\n" + 
				"       T.EDIT_TIME,\r\n" + 
				"       T.DATA_AUTH,\r\n" + 
				"       T.ITEM_SN,\r\n" + 
				"       T.ITEM_NAME,\r\n" + 
				"       T.ITEM_TYPE,\r\n" + 
				"       T.PRODUCT_STEP,\r\n" + 
				"       T.AFFECT_INFO,\r\n" + 
				"       T.MEMO\r\n" + 
				"  FROM T_PM_PREPARE_ITEM T  WHERE T.ID = ? ";
		Map<String, Object> queryForMap = ServiceFacade.getDaoSupport().queryForMap(sql,id);
		return queryForMap;
	}

	@Override
	public int isEditItemDetail(String id, String auditUser, String checkDept, String checkUser) {
		// TODO Auto-generated method stub
		IWrapper<PmPrepareItemSub> iWrapper=WrapperBuilder.create(PmPrepareItemSub.class);
		iWrapper.eq(PmPrepareItemSub::getId, id)
		.eq(PmPrepareItemSub::getAuditUser,auditUser)
		.eq(PmPrepareItemSub::getCheckDept,checkDept)
		.eq(PmPrepareItemSub::getCreateUser,checkUser);
		int count = (int)ServiceFacade.getDaoSupport().count(iWrapper);
		return count;
	}

	@Override
	public void changePrepareDocSubByItemId(String status, String id, UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		String sql="UPDATE T_PM_PREPARE_DOC_SUB SET STATUS=?,CHANGE_TIME=?,CHANGE_MEMO=?,EDIT_USER=?,EDIT_TIME=? WHERE ITEM_ID=? ";
		ServiceFacade.getDaoSupport().executeSQL(sql,status,null,null,userPrincipal.getUserId(),DateKit.currentTime(),id);
	}

	@Override
	public Map<String, Object> getPrepareDocByItemId(String id, String dataAuth) {
		// TODO Auto-generated method stub
		String sql="SELECT T2.ID DOC_ID\r\n" + 
				"  FROM T_PM_PREPARE_DOC_SUB T\r\n" + 
				"  LEFT JOIN T_PM_PREPARE_DOC T2\r\n" + 
				"    ON T.DOC_ID = T2.ID\r\n" + 
				" WHERE T.ITEM_ID = ?\r\n" + 
				"   AND T.DATA_AUTH = ?\r\n" + 
				"   AND T2.STATUS <> '1' ";
		Map<String, Object> queryForMap = ServiceFacade.getDaoSupport().queryForMap(sql,id,dataAuth);		
		return queryForMap;
	}

	@Override
	public void editPrepareDocStatus(PmPrepareDoc pmPrepareDoc) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().update(pmPrepareDoc);
	}



}
