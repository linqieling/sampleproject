
package moredev.ldgclass.qrqc.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.more.fw.api.orm.DaoSupport;
import moredev.ldgclass.prod.model.entity.AndonInfo;
import com.more.fw.sdk.ServiceFacade;
import com.alibaba.fastjson.JSONObject;

import com.more.fw.api.result.Result;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author 李帝光
 * 2025-11-25
 */
public class GetAndonInfoImpl implements IHttpService<Object> {

	DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 请在此方法中实现接口逻辑
     * 注意：此方法默认开启了数据库事务, 如需禁用平台的默认事务，可以在方法上添加注解:@DisableSysTransaction
     */
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String params = context.parseRequestBodyAsJson();
		JSONObject jsonObject = (JSONObject) JSONObject.parse(params);
		String lastTime = jsonObject.getString("last_time");

//		String sql = "select * from t_andon_info " +
//				" WHERE (CREATE_TIME::TIMESTAMP > TO_TIMESTAMP(?,'yyyy/mm/dd hh24:mi:ss') AND EDIT_TIME IS NULL)\r\n" +
//				"    OR (EDIT_TIME ::TIMESTAMP> TO_TIMESTAMP(?,'yyyy/mm/dd hh24:mi:ss'))\r\n";

		String sql = "select * from t_andon_info " +
				"where EDIT_TIME > TO_DATE(?,'yyyy-mm-dd hh24:mi:ss')";

		return Result.success(daoSupport.queryForBeanList(sql,new Object[]{lastTime},AndonInfo.class));
	}

}
