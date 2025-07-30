
package moredev.wisapp.mobilefactorymode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.common.cls.commonmode.PagingUtils;
import net.bytebuddy.asm.Advice.This;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.fw.api.http.IHttpService;

/**
 *
  * 获取用户系统消息
 * @author 李长斌
 * 2023-08-23
 */
public class AppMessageFactory implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		String jsonString = context.parseRequestBodyAsJson();
		Map<String, String> requestMap = JsonKit.jsonToMap(jsonString, String.class, String.class);
		Map<String, Object> map = new HashMap<String, Object>();
		DataBaseUtils dataBaseUtils = new DataBaseUtils();
		
		String dataAuth =StrKit.toString(requestMap.get("dataAuth"));
		String loginName = StrKit.toString(requestMap.get("loginName"));
		String sender = StrKit.toString(requestMap.get("sender"));
		String index = StrKit.toString(requestMap.get("index"));
		String pageSize = StrKit.toString(requestMap.get("pageSize"));
		
		Map<String, Object> resMap = new HashMap<String, Object>();
		
		try {
			dataBaseUtils.saveReceiveTime(loginName, dataAuth);
			String sql = null;
			
			PagingUtils queryPager = new PagingUtils();
			queryPager.setPagintaion(index, pageSize);
			
			List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
			String _sender = sender;
			if (sender == null || sender.equals("")) {
				sql = "  SELECT T1.TITLE,T1.TYPE,T1.STATUS,T1.TEXT,T1.RECEIVE_TIME,T1.CREATE_TIME,T3.PHOTO\r\n"
						+ "         FROM SY_MSG T1 LEFT JOIN SY_USER T2 ON T1.USERID = T2.ID \r\n"
						+ "         LEFT JOIN SY_USER T3 ON T1.CREATE_USER = T3.ID  \r\n"
						+ "				 WHERE T2.LOGIN_NAME =:loginName AND T2.DATA_AUTH=:dataAuth AND T3.LOGIN_NAME IS NULL ORDER BY T1.CREATE_TIME DESC";
				
				Map<String, String> params = new HashMap<String, String>();
				params.put("loginName", loginName);
				params.put("dataAuth", dataAuth);
				params.put("sender", _sender);
				
				queryPager.setSql(sql);
				queryPager.setParaMap(params);
				list = queryPager.queryInfoList();
				
				for (int i = 0; i < list.size(); i++) {
					list.get(i).put("PIC_TYPE", 1);
				}
			} else {
				sql = "  SELECT T1.TITLE,T1.TYPE,T1.STATUS,T1.TEXT,T1.RECEIVE_TIME,T1.CREATE_TIME,T3.PHOTO\r\n"
						+ "         FROM SY_MSG T1 LEFT JOIN SY_USER T2 ON T1.USERID = T2.ID \r\n"
						+ "         LEFT JOIN SY_USER T3 ON T1.CREATE_USER = T3.ID  \r\n"
						+ "				 WHERE T2.LOGIN_NAME =:loginName AND T2.DATA_AUTH=:dataAuth AND T3.LOGIN_NAME=:sender ORDER BY T1.CREATE_TIME DESC";

				Map<String, String> params = new HashMap<String, String>();
				params.put("loginName", loginName);
				params.put("dataAuth", dataAuth);
				params.put("sender", _sender);
				
				queryPager.setSql(sql);
				queryPager.setParaMap(params);
				list = queryPager.queryInfoList();
				
				for (int i = 0; i < list.size(); i++) {
					list.get(i).put("PIC_TYPE", 0);
				}
			}

			for (int i = 0; i < list.size(); i++) {
				if (list.get(i).get("RECEIVE_TIME") != null) {
					String receivetime = String.valueOf(list.get(i).get("RECEIVE_TIME"));
					if (!receivetime.equals("null")) {
						list.get(i).put("RECEIVE_TIME", receivetime.substring(2, 4) + "年"
								+ receivetime.substring(receivetime.indexOf("-") + 1, receivetime.indexOf("-") + 3) + "月"
								+ receivetime.substring(receivetime.lastIndexOf("-") + 1, receivetime.lastIndexOf("-") + 3)
								+ "日 " + receivetime.substring(receivetime.lastIndexOf(" ") + 1,
										receivetime.lastIndexOf(" ") + 6));
					}
				}
				if (list.get(i).get("CREATE_TIME") != null) {
					String createtime = String.valueOf(list.get(i).get("CREATE_TIME"));
					if (!createtime.equals("null")) {
						list.get(i).put("CREATE_TIME", createtime.substring(2, 4) + "年"
								+ createtime.substring(createtime.indexOf("-") + 1, createtime.indexOf("-") + 3) + "月"
								+ createtime.substring(createtime.lastIndexOf("-") + 1, createtime.lastIndexOf("-") + 3)
								+ "日 "
								+ createtime.substring(createtime.lastIndexOf(" ") + 1, createtime.lastIndexOf(" ") + 6));
					}
				}
			}
			resMap.put("json", "{" + "'data':" + new Gson().toJson(list) + "}");
			return Result.success(resMap);
		} catch (Exception e) {
			logging.error("获取用户系统消息接口异常:" + this.getClass(), e);
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("获取用户系统消息接口")
					+ CommonMethod.getMulLaguageString("异常") + ":" + (e.getMessage() == null ? "" : e.getMessage()));
		}
	}
}