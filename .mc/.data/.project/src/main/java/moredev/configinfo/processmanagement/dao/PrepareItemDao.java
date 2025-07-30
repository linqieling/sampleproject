package moredev.configinfo.processmanagement.dao;

import java.util.Map;

import com.more.fw.api.security.UserPrincipal;

import moredev.productionplan.productpointlist.preparedoc.model.entity.PmPrepareDoc;

public interface PrepareItemDao {

	int getPrepareItemByItemSn(String itemSn, String dataAuth);

	Map<String, Object> getPmPrepareItemByid(String id);

	int isEditItemDetail(String id, String auditUser, String checkDept, String checkUser);

	void changePrepareDocSubByItemId(String status, String id, UserPrincipal userPrincipal);

	Map<String, Object> getPrepareDocByItemId(String id, String dataAuth);

	void editPrepareDocStatus(PmPrepareDoc pmPrepareDoc);

}
