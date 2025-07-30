package moredev.configinfo.templateconfig.onlineprintconfig.dao;

import java.util.List;
import java.util.Map;

import com.more.fw.sdk.mvc.dao.BaseDao;

import moredev.configinfo.templateconfig.onlineprintconfig.model.entity.OnlinePrintConfig;

public interface IOnlinePrintConfigDao extends BaseDao {
	
	List<Map<String,Object>> getOnlinePrintConfigCount(OnlinePrintConfig onlinePrintConfig);
}
