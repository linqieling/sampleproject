package moredev.productionctrl.accefixture.acceitemrecord.dao;

import java.util.ArrayList;
import java.util.List;

import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * @ClassName	辅料建档dao层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月30日上午11:26:22
 */
public class AcceItemInfoDao {

	/**@Description: 判断物料id是否存在
	 * @param itemCodeId
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2022年11月30日 上午11:35:38
	 */
	public int existItmeCodeId(String itemCodeId, String dataAuth,String id) {
		// TODO Auto-generated method stub
		String sqlWhere="";
		List<Object> list=new ArrayList<Object>();
		list.add(itemCodeId);
		list.add(dataAuth);
		if (StrKit.isNotBlank(id)) {
			sqlWhere="AND ID != ?";
			list.add(id);
		}
		String sql ="SELECT COUNT(*) FROM T_ACCE_ITEM WHERE ITEM_CODE_ID=? AND DATA_AUTH=? "+sqlWhere;
		int count=ServiceFacade.getDaoSupport().queryForInt(sql,list.toArray());
		return count;
	}

}
