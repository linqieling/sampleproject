
package moredev.dockmanagement.mobileterminal.port.http;

import java.util.List;
import java.util.Map;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.sdk.ServiceFacade;

/**
 * 获取组织机构列表
 * 
 * @author 黄琦杰 2023-12-21
 */
public class DataAuthGet implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String sql = "SELECT ID AS KEY,NAME AS VALUE FROM SY_DEPT WHERE IS_AUTH = '1' AND DELETED = '0'";
		List<Map<String, Object>> resList = daoSupport.queryForMapList(sql);
		List<Map<String, Object>> result = daoSupport.convertMapKey(resList, MapKeyCaseType.LOWER);
		return Result.success(result);
	}

}
