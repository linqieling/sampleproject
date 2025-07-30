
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
 * 获取不良代码列表
 * @author 李长斌
 * 2024-10-14
 */
public class ErrorReasonListImpl implements IHttpService<Object> {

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
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户名不能为空", languageType));
		}

		

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空",languageType));
		}

		List<Map<String, Object>> list = getErrorReasonList(dataAuth);
		
//		for (int i = 0; i < list.size(); i++) {
////			//前端需要唯一ID 所以需要生成
////			String id = IdKit.simpleUUID();
//			Map<String, Object> itemMap = list.get(i);
////			itemMap.put("ID", id);
////			itemMap.put("ERROR_QTY", "");
//		}
		
		// 表头结果集合
		Map<String, Object> resultMap = new LinkedHashMap<String, Object>();
		Map<String, String> headTitleMap = new LinkedHashMap<String, String>();
		headTitleMap.put("ERROR_CODE", CommonMethod.getMulLaguageString("不良代码",languageType));
		headTitleMap.put("ERROR_NAME", CommonMethod.getMulLaguageString("不良名称",languageType));
		headTitleMap.put("ERROR_TYPE", CommonMethod.getMulLaguageString("不良类型",languageType));
		headTitleMap.put("ERROR_TYPE_NAME", CommonMethod.getMulLaguageString("不良类型名称",languageType));
		headTitleMap.put("ERROR_LEVEL", CommonMethod.getMulLaguageString("不良等级",languageType));
		headTitleMap.put("ERROR_LEVEL_TYPE_NAME", CommonMethod.getMulLaguageString("不良等级名称",languageType));
		headTitleMap.put("ERROR_CLASS", CommonMethod.getMulLaguageString("不良分类",languageType));
		headTitleMap.put("ERROR_CLASS_NAME", CommonMethod.getMulLaguageString("不良分类名称",languageType));
		headTitleMap.put("ERROR_DESC", CommonMethod.getMulLaguageString("不良描述",languageType));
//		headTitleMap.put("ERROR_QTY", "不良数量");
		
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
	 * 获取不良代码列表
	 * 
	 * @param dataAuth 组织机构
	 */
	public List<Map<String, Object>> getErrorReasonList(String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>(16);
		StringBuffer sqlStr = new StringBuffer();
		
		sqlStr.append(
				" SELECT  T.ID,\n" + 
				"T.ERROR_CODE,--不良代码\n" + 
				"T.ERROR_NAME,--不良名称\n" + 
				"T.ERROR_TYPE,--不良类型\n" + 
				"T2.VALUE AS ERROR_TYPE_NAME,--不良类型名称\n" + 
				"T.ERROR_LEVEL,--不良等级\n" + 
				"T3.VALUE AS ERROR_LEVEL_TYPE_NAME,--不良等级名称\n" + 
				"T.ERROR_CLASS,--不良分类\n" + 
				"T4.VALUE AS ERROR_CLASS_NAME,--不良分类名称\n" + 
				"T.ERROR_DESC--不良描述\n" + 
				"FROM T_CO_ERROR_CODE T\n" + 
				"LEFT JOIN SY_DICT_VAL T2 ON T.ERROR_TYPE = T2.CODE 	AND T2.DICT_CODE = 'ERROR_TYPE'\n" + 
				"LEFT JOIN SY_DICT_VAL T3 ON T.ERROR_LEVEL = T3.CODE 	AND T3.DICT_CODE = 'ERROR_LEVEL'\n" + 
				"LEFT JOIN SY_DICT_VAL T4 ON T.ERROR_CLASS = T4.CODE 	AND T4.DICT_CODE = 'ERROR_CLASS'\n" + 
				"WHERE T.DATA_AUTH=:DATA_AUTH ");
		params.put("DATA_AUTH", dataAuth);
		List<Map<String, Object>> list = null;
		list = daoSupport.queryForMapList(sqlStr.toString(), params);
		list = daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}