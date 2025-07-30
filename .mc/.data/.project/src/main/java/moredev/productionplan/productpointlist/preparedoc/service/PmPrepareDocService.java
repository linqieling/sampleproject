package moredev.productionplan.productpointlist.preparedoc.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionplan.productpointlist.preparedoc.dao.PmPrepareDocDao;

/**
 * @ClassName  产前确认单业务层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2023年1月10日
 */
public class PmPrepareDocService {
	
	PmPrepareDocDao pmPrepareDocDao=new PmPrepareDocDao();

	public int getByModelCodeId(String modelCodeId,String dataAuth) {
		// TODO Auto-generated method stub
		int count=pmPrepareDocDao.getByModelCodeId(modelCodeId,dataAuth);
		return count;
	}

	public Object isCheckUser(String id, String userId) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list =pmPrepareDocDao.getPmPrepareDocSubList(id);
		String status=StrKit.toString(list.get(0).get("status"));
		if("4".equals(status)) {
			int count =pmPrepareDocDao.isCheckUser(id,userId);
			if(count >0) {
				return true;
			}
			return Result.fail(ServiceFacade.getMessageSource().getProText("该号没有权限审核确认", "default_module"));
		}else {
			return Result.fail(ServiceFacade.getMessageSource().getProText("已确认", "default_module"));
		}

	}

	public List<Map<String, Object>> getPmPrepareDocList(String id) {
		List<Map<String, Object>> list= pmPrepareDocDao.getPmPrepareDocList(id);
		return list;
	}
	
	

	public Object isAuditUser(String id, String userId) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list =pmPrepareDocDao.getPmPrepareDocSubList(id);
		String status=StrKit.toString(list.get(0).get("status"));
		if("2".equals(status)) {
			int count =pmPrepareDocDao.isAuditUser(id,userId);
			if(count >0) {
				return true;
			}
			return Result.fail(ServiceFacade.getMessageSource().getProText("该号没有权限审核", "default_module"));
		}else {
			return Result.fail(ServiceFacade.getMessageSource().getProText("已审核", "default_module"));
		}
	}
	
	public void updatePrepareDocSure(String id, String status) {
		// TODO Auto-generated method stub
		pmPrepareDocDao.updatePrepareDocSure(id, status);
		
		
	}

	public void updatePrepareDocSubSure(String status, String idSub, String memoSub) {
		// TODO Auto-generated method stub
		pmPrepareDocDao.updatePrepareDocSubSure(idSub, status,memoSub);
		
	}

	public void updatePrepareDocAudit(String id, String status) {
		// TODO Auto-generated method stub
		pmPrepareDocDao.updatePrepareDocAudit(id, status);
		
		
	}

	public void updatePrepareDocSubAudit(String status, String idSub, String memoSub) {
		// TODO Auto-generated method stub
		pmPrepareDocDao.updatePrepareDocSubAudit(idSub, status,memoSub);
		
	}

	public void updatePrepareDocSubChange(String status, String idSub, String memoSub) {
		// TODO Auto-generated method stub
		pmPrepareDocDao.updatePrepareDocSubChange(status,idSub,memoSub);
	}

	public void updatePrepareDocChange(String id, String status,String isOpen,String memo) {
		// TODO Auto-generated method stub
		pmPrepareDocDao.updatePrepareDocChange(id,status,isOpen,memo);
	}

	public List<Map<String, Object>> getPmPrepareDocByItemCodeId(String modelCodeId, String dataAuth) {
		// TODO Auto-generated method stub
		List<Map<String, Object>> list=pmPrepareDocDao.getPmPrepareDocByItemCodeId(modelCodeId,dataAuth);
		return list;
	}


}
