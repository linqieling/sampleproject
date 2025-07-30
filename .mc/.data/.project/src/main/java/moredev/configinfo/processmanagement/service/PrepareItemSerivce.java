package moredev.configinfo.processmanagement.service;

import java.util.Map;

import com.more.fw.api.security.UserPrincipal;

import moredev.productionplan.productpointlist.preparedoc.model.entity.PmPrepareDoc;

public interface PrepareItemSerivce {

	/**@Description: 检查项目 项目编码是否存在
	 * @param itemSn
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月1日 
	 */
	int getPrepareItemByItemSn(String itemSn, String dataAuth);

	Map<String, Object> getPmPrepareItemByid(String id);

	int isEditItemDetail(String id, String auditUser, String checkDept, String checkUser);

	void changePrepareDocSubByItemId(String status, String id, UserPrincipal userPrincipal);

	Map<String, Object> getPrepareDocByItemId(String id, String dataAuth);

	void editPrepareDocStatus(PmPrepareDoc pmPrepareDoc);


}
