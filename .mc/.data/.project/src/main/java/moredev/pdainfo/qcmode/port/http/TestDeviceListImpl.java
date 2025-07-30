
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.google.gson.Gson;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
  * 获取检验设备列表
 * @author 李长斌
 * 2024-10-17
 */
public class TestDeviceListImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		HttpServletRequest request = context.getRequest();
		String requestInfo=CommonMethod.paramsString(request);
		
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
				
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户名不能为空",languageType));
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空",languageType));
		}

		List<Map<String, Object>> list = getTestDeviceList(dataAuth);
		
		// 表头结果集合
		Map<String, Object> resultMap = new LinkedHashMap<String, Object>();
		Map<String, String> headTitleMap = new LinkedHashMap<String, String>();
		headTitleMap.put("DEVICE_SN", CommonMethod.getMulLaguageString("设备编码",languageType));
		headTitleMap.put("DEVICE_TYPE", CommonMethod.getMulLaguageString("设备类型",languageType));
		headTitleMap.put("DEVICE_NAME", CommonMethod.getMulLaguageString("设备名称",languageType));
		headTitleMap.put("USED_TIMES", CommonMethod.getMulLaguageString("使用次数",languageType));
		headTitleMap.put("EXPIRE_DATE", CommonMethod.getMulLaguageString("校准有效期",languageType));
		
//		Set<String> keys = headTitleMap.keySet();
//		for (String key : keys) {
//			headTitleMap.put(key, source.getProText(key, "pda_info"));
//		}
		resultMap.put("title", headTitleMap);
		HashMap<String, Object> map = new HashMap<String, Object>(16);
		map.put("contents", list);
		map.put("contentmap", resultMap);
		CommonMethod.addLogForPost(url, ip, port, requestInfo,
				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}
	
	/**
	  * 获取检验设备列表
	 * 
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getTestDeviceList(String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		StringBuffer sqlStr = new StringBuffer();
		sqlStr.append(
				" SELECT\n" + 
				"T.ID,\n" + 
				"T.DEVICE_SN,--设备编码\n" + 
				"T.DEVICE_TYPE,--设备类型\n" + 
				"T.DEVICE_NAME,--设备名称\n" + 
				"T.USED_TIMES,--使用次数\n" + 
				"TO_CHAR(T.EXPIRE_DATE,'YYYY-MM-DD HH:mm:ss') AS EXPIRE_DATE--校准有效期\n" + 
				"FROM T_CO_DEVICE T\n" + 
				"WHERE T.DATA_AUTH=:DATA_AUTH ");
		params.put("DATA_AUTH", dataAuth);
		List<Map<String, Object>> list = null;
		list = daoSupport.queryForMapList(sqlStr.toString(), params);
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}