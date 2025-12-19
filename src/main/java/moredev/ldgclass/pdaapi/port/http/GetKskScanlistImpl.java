
package moredev.ldgclass.pdaapi.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author 李帝光
 * 2025-12-18
 */
public class GetKskScanlistImpl implements IHttpService<Object> {
	Logger logger = LoggerFactory.getLogger(this.getClass());
	private static DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    /**
     * 请在此方法中实现接口逻辑
     * 注意：此方法默认开启了数据库事务, 如需禁用平台的默认事务，可以在方法上添加注解:@DisableSysTransaction
     */
	@Override
	public Object exeFunc(IHttpServiceContext context) {
//		String params = context.parseRequestBodyAsJson();
//		Map<String, Object> resultMap = new HashMap<>();
//		JSONObject jsonObject = (JSONObject) JSONObject.parse(params);
//		String type = jsonObject.getString("type");

		String sql = "SELECT package_no_scan, item\n" +
				"FROM t_ksk_label_print\n" +
				"WHERE total_id IS NOT NULL\n" +
				"AND fl_sn IS NULL";
		List<Map<String, Object>> sqlMapList = daoSupport.queryForMapList(sql, new Object[]{});

		return sqlMapList;
	}

}
