package moredev.configinfo.processmanagement.service.impl;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;

import moredev.configinfo.processmanagement.dao.PrepareItemDao;
import moredev.configinfo.processmanagement.service.PrepareItemSerivce;
import moredev.productionplan.productpointlist.preparedoc.model.entity.PmPrepareDoc;

@Service
public class PrepareItemServiceImpl  implements PrepareItemSerivce {
	@Autowired
	PrepareItemDao prepareItemDao;
	
	@Override
	public int getPrepareItemByItemSn(String itemSn, String dataAuth) {
		// TODO Auto-generated method stub
		int count=prepareItemDao.getPrepareItemByItemSn(itemSn,dataAuth);
		return count;
	}

	@Override
	public Map<String, Object> getPmPrepareItemByid(String id) {
		// TODO Auto-generated method stub
		Map<String, Object> map=prepareItemDao.getPmPrepareItemByid(id);
		return map;
	}
	@Override
	public int isEditItemDetail(String id, String auditUser, String checkDept, String checkUser) {
		// TODO Auto-generated method stub
		int count=prepareItemDao.isEditItemDetail(id,auditUser,checkDept,checkUser);
		return count;
	}

	@Override
	public void changePrepareDocSubByItemId(String status, String id, UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		prepareItemDao.changePrepareDocSubByItemId(status,id,userPrincipal);
	}

	@Override
	public Map<String, Object> getPrepareDocByItemId(String id, String dataAuth) {
		// TODO Auto-generated method stub
		Map<String, Object> map=prepareItemDao.getPrepareDocByItemId(id,dataAuth);
		return map;
	}

	@Override
	public void editPrepareDocStatus(PmPrepareDoc pmPrepareDoc) {
		// TODO Auto-generated method stub
		prepareItemDao.editPrepareDocStatus(pmPrepareDoc);
	}

}
