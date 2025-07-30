
package moredev.pdainfo.productmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.google.gson.Gson;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 车间列表
 * @author 李长斌
 * 2024-06-13
 */
public class WorkShopList implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		MessageSource source=ServiceFacade.getMessageSource();
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 当前IP
		String currentIp = context.getRequest().getParameter("custRequestIp");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 用户ID
		String userId = context.getRequest().getParameter("userId");
		
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
		}

		List<Map<String, Object>> list = getWorkShopList(dataAuth) ;
		if (list==null || list.size()==0) {
			return Result.fail(ResponseCode.BAD_REQUEST,"列表无数据");
		}
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		HttpServletRequest request = context.getRequest();
		String requestInfo=CommonMethod.paramsString(request);
		CommonMethod.addPostLog(userId, dataAuth, url, ip, port, requestInfo, new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}
	
	/**
	  * 获取车间列表
	 * 
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getWorkShopList( String dataAuth) {
		
			List<Map<String, Object>> list = null;
			Map<String, String> params = new HashMap<String, String>();

			StringBuffer sql = new StringBuffer();
			sql.append(
					"SELECT T.AREA_NAME,\n" + 
					"	T.AREA_SN,\n" + 
					"	T.ID \n" + 
					"	FROM T_CO_AREA T \n" + 
					"	WHERE T.AREA_TYPE='0' \n" + 
					"	AND T.DATA_AUTH = :DATA_AUTH");
			
				params.put("DATA_AUTH", dataAuth);
			list = ServiceFacade.getDaoSupport().queryForMapList(sql.toString(), params);
			list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
			return list;
	}

}
