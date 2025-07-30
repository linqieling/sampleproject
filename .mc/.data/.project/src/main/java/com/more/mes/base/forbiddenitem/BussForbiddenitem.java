package com.more.mes.base.forbiddenitem;

import java.util.ArrayList;
import java.util.List;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * @ClassName  禁用设置公共类
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月10日下午4:54:37
 */
public class BussForbiddenitem {

	/**@Description: TODO 校验禁用物料唯一
	 * @param itemCode 物料料号
	 * @param dataAuth 组织机构
	 * @param id 主键
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月10日 下午4:54:53
	 */
	public int onlyItemCode(String itemCode, String dataAuth, String id) {
		// TODO Auto-generated method stub
		String sqlParam="";
		List<Object> list=new ArrayList<Object>();
		list.add(itemCode);
		list.add(dataAuth);
		String sql ="SELECT COUNT(*) FROM T_CO_ITEM_FORBIDDEN  T WHERE  T.item_code_id= ?  AND T.DATA_AUTH  = ? ";
		if(StrKit.isNotBlank(id)) {
			sqlParam +="AND T.ID !=? ";
			list.add(id);			
		}
		int count=ServiceFacade.getDaoSupport().queryForInt(sql+sqlParam,list.toArray());
		return count;
	}

	public int onlyPorjectNo(String itemId, String projectNo, String dataAuth, String id) {
		String sqlParam="";
		List<Object> list=new ArrayList<Object>();
		list.add(itemId);
		list.add(projectNo);
		list.add(dataAuth);
		String sql ="SELECT COUNT(*) FROM T_CO_ITEM_FORBIDDEN  T WHERE T.item_code_id= ? AND T.PROJECT_NO =? AND T.DATA_AUTH =? ";
		if(StrKit.isNotBlank(id)) {
			sqlParam +="AND T.ID !=? ";
			list.add(id);			
		}
		int count=ServiceFacade.getDaoSupport().queryForInt(sql+sqlParam,list.toArray());
		return count;
	}

	public int onlyItemId(String itemId, String modleId, String dataAuth, String id) {
		String sqlParam="";
		List<Object> list=new ArrayList<Object>();
		list.add(itemId);
		list.add(modleId);
		list.add(dataAuth);
		String sql ="SELECT COUNT(*) FROM T_CO_ITEM_FORBIDDEN  T WHERE T.item_code_id= ? AND T.model_code_id=? AND T.DATA_AUTH =? ";
		if(StrKit.isNotBlank(id)) {
			sqlParam +="AND T.ID !=? ";
			list.add(id);			
		}
		int count=ServiceFacade.getDaoSupport().queryForInt(sql+sqlParam,list.toArray());
		return count;
	}

}
