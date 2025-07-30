
package moredev.pdainfo.productmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
  * 根据线体获取工序列表
 * @author 李长斌
 * 2025-04-16
 */
public class GetGroupListByLineImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Map<String, Object> map = new HashMap<String, Object>();
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();

		HttpServletRequest request = context.getRequest();
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 线体ID
		String lineId = context.getRequest().getParameter("lineId");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
//		String requestInfo=CommonMethod.paramsString(request,logging);
		List<Map<String, Object>> list =getGroupList(lineId,dataAuth);
		if (list == null) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("查询不到数据",languageType));
		}
		map.put("contents", list);
//		CommonMethod.addLogForPost(url, ip, port, requestInfo,
//				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}

	/**
	  * 根据线体获取工序列表
	 * @param workShopId 车间ID
	 * @param areaType 
	 * @param loginName
	 * @param dataAuth
	 * @return
	 */
	private List<Map<String, Object>> getGroupList(String lineId,String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>();
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql  = "SELECT DISTINCT\n" + 
				"	T1.GROUP_CODE AS CODE,\n" + 
				"	T1.GROUP_NAME AS VALUE	\n" + 
				"FROM T_CO_AREA T \n" + 
				"INNER JOIN T_CO_GROUP T1 ON T.GROUP_CODE = T1.GROUP_CODE AND T1.DATA_AUTH = T.DATA_AUTH \n" + 
				"WHERE\n" + 
				"	T.DATA_AUTH = :DATA_AUTH \n" + 
				"	AND T.PARENT_ID = :PARENT_ID ";
		params.put("DATA_AUTH", dataAuth);
		params.put("PARENT_ID", lineId);
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql.toString(), params);
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}