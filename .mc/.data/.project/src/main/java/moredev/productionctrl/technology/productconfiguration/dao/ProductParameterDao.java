package moredev.productionctrl.technology.productconfiguration.dao;

import com.more.fw.sdk.ServiceFacade;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class ProductParameterDao {


	public List<Map<String, Object>> getGroupInfo(String id, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "SELECT T.ID, T.PARAM_CODE, T.PARAM_NAME FROM T_CO_GROUP_PARAM T\r\n" + 
				" WHERE 1=1 AND T.DATA_AUTH=? AND T.GROUP_ID=? ";
		return ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {dataAuth,id});
	}

	public int getItemInfo(String bomId, String dataAuth) { 
		// TODO Auto-generated method stub
		String sql = "SELECT count(1) FROM T_CO_TECHNICS_PARAM T WHERE T.ITEM_ID = ? AND T.DATA_AUTH=? AND T.DEFAULT_LOGO='Y'";
		return ServiceFacade.getDaoSupport().queryForInt(sql,new Object[] {bomId,dataAuth});
	}

	public int getProdparamInfo(String bomId, String groupId, String productSide, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "select  count(1) FROM  T_CO_TECHNICS_PARAM T where T.ITEM_ID = ? AND  T.PRODUCT_SIDE = ? AND T.GROUP_id  = ? AND DATA_AUTH = ?";
		return ServiceFacade.getDaoSupport().queryForInt(sql,new Object[] {bomId,productSide,groupId,dataAuth});
	}

	public String getParamCode(String groupParamId, String dataAuth) {
		// TODO Auto-generated method stub
		String sql = "SELECT group_code from t_CO_GROUP T where id = ? and data_auth = ?";
		return ServiceFacade.getDaoSupport().queryForObject(sql,new Object[] {groupParamId,dataAuth},String.class);
	}

	public int getEditItemInfo(String bomId, String dataAuth, String id) {
		String sql = "SELECT count(1) FROM T_CO_TECHNICS_PARAM T WHERE T.ITEM_ID = ? AND T.DATA_AUTH=? and id != ?  AND T.DEFAULT_LOGO='Y'";
		return ServiceFacade.getDaoSupport().queryForInt(sql,new Object[] {bomId,dataAuth,id});
	}

}
