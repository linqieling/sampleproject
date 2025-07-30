package moredev.configinfo.warehouse.unitgroup.dao;

import java.util.ArrayList;
import java.util.List;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * @ClassName	计量单位组dao层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年12月1日上午11:15:21
 */
public class UnitGroupDao {

	public int isExistCoUnitGroup(String unitGroup, String dataAuth, String id) {
		// TODO Auto-generated method stub
		String sqlWhere="AND ID != ?";
		List<Object> list=new ArrayList<Object>();
		list.add(unitGroup);
		list.add(dataAuth);
		String sql ="SELECT COUNT(*) FROM  T_CO_UNIT_GROUP WHERE UNIT_GROUP =? AND DATA_AUTH = ?";
		if (StrKit.isNotBlank(id)) {
			sql +=sqlWhere;
			list.add(id);
		}
		int count=ServiceFacade.getDaoSupport().queryForInt(sql,list.toArray());
		return count;
	}

}
