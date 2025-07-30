package moredev.productionctrl.packagemanage.dataacqusitionproject.service.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.command.MultilingualUtil;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.productionctrl.packagemanage.dataacqusitionproject.dao.CoTechDcItemDao;
import moredev.productionctrl.packagemanage.dataacqusitionproject.model.entity.CoTechDcItem;
import moredev.productionctrl.packagemanage.dataacqusitionproject.model.entity.CoTechDcItemSub;
import moredev.productionctrl.packagemanage.dataacqusitionproject.service.CoTechDcItemService;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItem;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItemSub;

@Service
public class CoTechDcItemServiceImpl implements CoTechDcItemService {
	
	
	@Autowired
	CoTechDcItemDao coTechDcItemDao;
	

	
	@Override
	public int getExistCoTechDcItemByModelCodeIdAndGroupId(String modelCodeId, String groupId, String dataAuth) {
		// TODO Auto-generated method stub
		int count=coTechDcItemDao.getExistCoTechDcItemByModelCodeIdAndGroupId(modelCodeId,groupId,dataAuth);
		return count;
	}

	@Override
	public Response duplicateCoTechDcItem(Map<String, Object> map) {
		// TODO Auto-generated method stub
		//目标产品料号ID
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String resultMsg="已存在以下:";
		try {	
			transactionStatus = transactionManager.getTransaction();
			String modelCodeIdTarget = StrKit.toString(map.get("modelCodeId"));
			String[] ids = StrKit.toString(map.get("ids")).split(",");
			List<CoTechDcItem> coTechItemList =new ArrayList<CoTechDcItem>();
			List<String> grouopIdList =new ArrayList<String>();
			List<String>  groupByIds=new ArrayList<String>();
			List<CoTechDcItem> gourpList=coTechDcItemDao.getModelCodeIdGroupId(modelCodeIdTarget,userPrincipal.getDataAuth());	
			for (int i = 0; i < ids.length; i++) {
				CoTechDcItem coTechDcItem =coTechDcItemDao.getCoTechItemById(ids[i]) ;
				coTechItemList.add(coTechDcItem);
				groupByIds.add(coTechDcItem.getGroupId());
			}			
			
			//判断是否有重复的工序
		    long count = groupByIds.stream().distinct().count();
		    if (groupByIds.size() != count) {
		    	transactionManager.rollback(transactionStatus);
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),MultilingualUtil.handleLanguage("存在相同的工序名称无法复制 ，请重新选择"));
			}
			for (int i = 0; i < gourpList.size(); i++) {
				grouopIdList.add(gourpList.get(i).getGroupId());
			}
			boolean falg=false;
			for (int i = 0; i < coTechItemList.size(); i++) {
				CoTechDcItem coTechDcItem = coTechItemList.get(i);
			    String groupId = coTechDcItem.getGroupId();			    
				if(grouopIdList.contains(groupId)==false) {
					String id = coTechDcItem.getId();
					CoTechDcItem coTechDcItem2=new CoTechDcItem();
   					String coTechId=IdKit.getSortedID();
   					coTechDcItem2.setId(coTechId);
   					coTechDcItem2.setModelCodeId(modelCodeIdTarget);
   					coTechDcItem2.setGroupId(groupId);   					
   					coTechDcItem2.setCreateUser(userPrincipal.getUserId());
   					coTechDcItem2.setCreateTime(DateKit.currentTime());
   					coTechDcItem2.setDeptId(userPrincipal.getDeptId());
					coTechDcItem2.setDataAuth(userPrincipal.getDataAuth());
					coTechDcItemDao.addCoTechDcItem(coTechDcItem2);
					List<CoTechDcItemSub> coTechItemSubList=coTechDcItemDao.getCoTechDcItemSubList(id);
					for (int j = 0; j < coTechItemSubList.size(); j++) {
						CoTechDcItemSub coTechDcItemSub2=new CoTechDcItemSub();  
						CoTechDcItemSub coTechDcItemSub = coTechItemSubList.get(j);
						coTechDcItemSub2.setId(IdKit.getSortedID());
						coTechDcItemSub2.setTiId(coTechId);						
						coTechDcItemSub2.setCreateUser(userPrincipal.getUserId());
						coTechDcItemSub2.setCreateTime(DateKit.currentTime());
						coTechDcItemSub2.setDeptId(userPrincipal.getDeptId());
						coTechDcItemSub2.setDataAuth(userPrincipal.getDataAuth());
						coTechDcItemSub2.setItemName(coTechDcItemSub.getItemName());
						coTechDcItemSub2.setItemType(coTechDcItemSub.getItemType());
						coTechDcItemSub2.setIsReq(coTechDcItemSub.getIsReq());
						coTechDcItemSub2.setFixedValue(coTechDcItemSub.getFixedValue());
						coTechDcItemSub2.setLowerLimit(coTechDcItemSub.getLowerLimit());
						coTechDcItemSub2.setUpperLimit(coTechDcItemSub.getUpperLimit());
						coTechDcItemDao.addCoTechItemSubList(coTechDcItemSub2);
					}
					falg=false;
				}else {
					falg=true;
					CoGroup coGroupById = coTechDcItemDao.getCoGroupById(groupId);
					resultMsg +=coGroupById.getGroupName()+"工序 ";
				}				
			}
			if (gourpList.size() >0) {
				resultMsg +="的工序配置因此忽略复制";
			}else {
				resultMsg="";
			}
			if (falg) {
				transactionManager.rollback(transactionStatus);
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),MultilingualUtil.handleLanguage("所选的产品料号已经都配置了工序"));
			}
    		transactionManager.commit(transactionStatus);
		}catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);			
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),MultilingualUtil.handleLanguage("复制失败"));
		}			
		return Result.success(MultilingualUtil.handleLanguage("复制成功")+MultilingualUtil.handleLanguage(resultMsg));
	}

}
