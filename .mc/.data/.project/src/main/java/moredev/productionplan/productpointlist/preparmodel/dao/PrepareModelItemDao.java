package moredev.productionplan.productpointlist.preparmodel.dao;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * @ClassName	产品检查项目配置数据操作层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年12月2日下午3:56:12
 */
public class PrepareModelItemDao {

	public List<Map<String, Object>> getByTepmIdpmPrepareItemList(String templateId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql ="SELECT T.ID,T.ITEM_NAME,T.ITEM_SN,T.ITEM_TYPE,T.AFFECT_INFO,T.PRODUCT_STEP,T.MEMO FROM T_PM_PREPARE_ITEM T "
				+ "WHERE ID IN(SELECT ITEM_ID FROM T_PM_PREPARE_TEMPLATE_SUB WHERE TEMPLATE_ID = ? AND DATA_AUTH=? )";
		List<Map<String, Object>> list=ServiceFacade.getDaoSupport().queryForMapList(sql,templateId,dataAuth);
		list = ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}

	public int getIsExistByModelCodeId(String itemCodeId, String dataAuth, String id) {
		// TODO Auto-generated method stub
		List<Object> list=new ArrayList<Object>();
		String sql ="SELECT COUNT(*) FROM T_PM_PREPARE_MODEL T WHERE T.MODEL_CODE_ID=? AND T.DATA_AUTH=? ";
		String sqlWhere="AND T.ID != ? ";
		list.add(itemCodeId);
		list.add(dataAuth);
		if(StrKit.isNotBlank(id)) {
			sql +=sqlWhere;
			list.add(id);
		}
		int count=ServiceFacade.getDaoSupport().queryForInt(sql,list.toArray());
		return count;
	}

}
