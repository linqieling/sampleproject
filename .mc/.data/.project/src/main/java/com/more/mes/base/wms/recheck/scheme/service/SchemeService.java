package com.more.mes.base.wms.recheck.scheme.service;

import java.util.Date;
import java.util.List;

import com.more.buss.db.recheckscheme.WmsRecheckScheme;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.recheck.scheme.BussRecheckScheme;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;

/**
 * @ClassName SchemeService
 * @Description: 库存方案业务逻辑
 * @version v1.0
 * @author lgh
 * @date 2022年10月21日上午11:02:36
 */
public class SchemeService {

	BussRecheckScheme bussRecheckScheme=new BussRecheckScheme();

	/**@Description: TODO 修改复检方案
	 * @param itemIds
	 * @param recheckId
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @param now 
	 * @param dataAuth 
	 * @date 2022年10月21日 上午11:58:59
	 */
	public void editItemByRecheck(String itemIds, String recheckId,Date editTime, String editUser,String dataAuth) {
			bussRecheckScheme.editItemByRecheck(itemIds,recheckId,editTime,editUser,dataAuth);	
	}

	/**@Description: TODO 新增复检方案信息
	 * @param wmsRecheckScheme
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月21日 下午1:44:04
	 */
	public void saveRecheckScheme(WmsRecheckScheme wmsRecheckScheme) {
		ServiceFacade.getDaoSupport().insert(wmsRecheckScheme);
	}
	
	/**@Description: TODO 校验物料是否被使用
	 * @param itemId 物料id
	 * @param dataAuth 组织机构
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月21日 下午3:33:55
	 */
	public int checkItemInfo(String itemId,String dataAuth) {
		int count=bussRecheckScheme.checkItemInfo(itemId, dataAuth);
		return count;
		
	}
	
	/**@Description: TODO 方案名称唯一校验
	 * @param name 方案名称
	 * @param dataAuth 组织机构
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月21日 下午3:34:49
	 */
	public Boolean checkSchemeName(String name,String dataAuth) {		
		int count=bussRecheckScheme.checkSchemeName(name, dataAuth);
		return count >0;
		
	}

	/**@Description: TODO 修改库存复检  物料信息是否被使用
	 * @param itemId  物料id
	 * @param reCheckId 方案id
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月24日 下午1:56:23
	 */
	public int checkEditItemInfo(String itemId, String reCheckId,String dataAuth) {
		int count=bussRecheckScheme.checkEditItemInfo(itemId, reCheckId,dataAuth);
		return count;
	}

	/**@Description: TODO 查询物料扩展信息
	 * @param reCheckId
	 * @return
	 * @return List<CoItemExtend>
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月24日 下午2:18:32
	 */
	public List<CoItemExtend> getCoItemExtendList(String reCheckId,String dataAuth) {
		List<CoItemExtend> list=bussRecheckScheme.getCoItemExtendList(reCheckId,dataAuth);
		return list; 
	}

	/**@Description: TODO 修改库存复检方案信息
	 * @param wmsRecheckScheme
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月24日 下午3:02:14
	 */
	public void editRecheckScheme(WmsRecheckScheme wmsRecheckScheme) {
		ServiceFacade.getDaoSupport().update(wmsRecheckScheme);	
	}

	/**@Description: 修改方法名称唯一校验
	 * @param name
	 * @param dataAuth
	 * @param reCheckId
	 * @return
	 * @return boolean
	 * @version v1.0
	 * @author lgh
	 * @date 2022年10月24日 下午4:30:00
	 */
	public boolean checkEditSchemeName(String name, String dataAuth, String reCheckId) {
		int count=bussRecheckScheme.checkEditSchemeName(name,dataAuth,reCheckId);
		return count>0;
	}

	public void delItemByRecheck(String reCheckId,Date editTime,String editUser,String id) {
		// bussRecheckScheme Auto-generated method stub
		
		bussRecheckScheme.delItemByRecheck(reCheckId,editTime,editUser,id);
		
	}

	public void delScheme(WmsRecheckScheme wmsRecheckScheme) {
		ServiceFacade.getDaoSupport().delete(wmsRecheckScheme);
		
	}

	public int checkItemInfoWithDel(String checkId) {
		int count=bussRecheckScheme.checkItemInfoWithDel(checkId);
		return count;
	}

	public int getCoItemExtendById(String id, String dataAuth) {
		int count=bussRecheckScheme.getCoItemExtendById(id,dataAuth);
		return count;
	}

	public void addItemByRecheck(String itemId, UserPrincipal userPrincipal, String reCherckId) {
		CoItemExtend coItemExtend =new CoItemExtend();
		String id=IdKit.fastSimpleUUID();
		coItemExtend.setId(id);
		coItemExtend.setCreateTime(DateKit.currentTime());
		coItemExtend.setCreateUser(userPrincipal.getUserId());
		coItemExtend.setDataAuth(userPrincipal.getDataAuth());
		coItemExtend.setDeptId(userPrincipal.getDeptId());
		coItemExtend.setRecheckId(reCherckId);
		coItemExtend.setItemId(itemId);
		ServiceFacade.getDaoSupport().insert(coItemExtend);
		
	}	

}
