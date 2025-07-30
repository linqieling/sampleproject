package moredev.configinfo.templateconfig.onlineprintconfig.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.configinfo.templateconfig.onlineprintconfig.model.entity.OnlinePrintConfig;

public class OnlinePrintConfigDaoImpl extends BaseDaoImpl implements IOnlinePrintConfigDao {
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public List<Map<String,Object>> getOnlinePrintConfigCount(OnlinePrintConfig onlinePrintConfig) {
		String sql = "SELECT T.ID \r\n" + 
				 "FROM T_ONLINE_PRINT_CONFIG T\r\n" + 
				 "WHERE 1=1 \r\n";
		String whereSql = " AND T.DATA_AUTH = :dataAuth\r\n";
		Map map = new HashMap();
		map.put("dataAuth", onlinePrintConfig.getDataAuth());
		if(StrKit.isNotBlank(onlinePrintConfig.getProductStep())) {
			whereSql += " AND T.PRODUCT_STEP = :productStep\r\n";
			map.put("productStep",onlinePrintConfig.getProductStep());
		}
		
		if(StrKit.isNotBlank(onlinePrintConfig.getGroupId())) {
			whereSql += " AND T.GROUP_ID = :groupId\r\n";
			map.put("groupId",onlinePrintConfig.getGroupId());
		}
		
		if(StrKit.isNotBlank(onlinePrintConfig.getCustCodeId())) {
			whereSql += " AND T.CUST_CODE_ID = :custCodeId\r\n";
			map.put("custCodeId",onlinePrintConfig.getCustCodeId());
		}
		
		if(StrKit.isNotBlank(onlinePrintConfig.getItemModel())) {
			whereSql += " AND T.ITEM_MODEL = :itemModel\r\n";
			map.put("itemModel",onlinePrintConfig.getItemModel());
		}
		
		if(StrKit.isNotBlank(onlinePrintConfig.getModelBomId())) {
			whereSql += " AND T.MODEL_BOM_ID = :modelBomId\r\n";
			map.put("modelBomId",onlinePrintConfig.getModelBomId());
		}
		
		if(StrKit.isNotBlank(onlinePrintConfig.getIsValid())) {
			whereSql += " AND T.IS_VALID = :isValid\r\n";
			map.put("isValid",onlinePrintConfig.getIsValid());
		}
		
		if(StrKit.isNotBlank(onlinePrintConfig.getId())) {
			whereSql += " AND T.ID <> :id\r\n";
			map.put("id",onlinePrintConfig.getId());
		}
		sql = sql + whereSql;
		return daoSupport.queryForMapList(sql,map);
	}

	public LabelTemplate getCoLabelTemplatePrintById(String templateId) {
		// TODO Auto-generated method stub
		IWrapper<LabelTemplate> create = WrapperBuilder.create(LabelTemplate.class);
		create.eq(LabelTemplate::getId, templateId);
		LabelTemplate queryForBean = daoSupport.queryForBean(create);
		return queryForBean;
	}
	
}
