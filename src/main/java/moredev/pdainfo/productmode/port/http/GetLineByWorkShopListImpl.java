
package moredev.pdainfo.productmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import net.bytebuddy.asm.Advice.This;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
  * 在制产品查询-根据车间获取线体列表
 * @author 李长斌
 * 2025-04-16
 */
public class GetLineByWorkShopListImpl implements IHttpService<Object> {

	Logger logging = LoggerFactory.getLogger(This.class);
	
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		
		Map<String, Object> map = new HashMap<String, Object>();
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();

		HttpServletRequest request = context.getRequest();
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		String loginName = context.getRequest().getParameter("name");
		// 车间ID
		String workShopId = context.getRequest().getParameter("workShopId");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
//		String requestInfo=CommonMethod.paramsString(request,logging);
		List<Map<String, Object>> list =getLineByWorkShopList(workShopId,"1", loginName,dataAuth);
		logging.error("返回数据:"+new Gson().toJson(list));
		if (list == null) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("查询不到数据",languageType));
		}
		map.put("contents", list);
//		CommonMethod.addLogForPost(url, ip, port, requestInfo,
//				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}

	/**
	  * 根据车间ID获取线体列表
	 * @param workShopId 车间ID
	 * @param areaType 
	 * @param loginName
	 * @param dataAuth
	 * @return
	 */
	private List<Map<String, Object>> getLineByWorkShopList(String workShopId,String areaType, String loginName, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, String> params = new HashMap<String, String>();
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql  = "SELECT \r\n" + 
				"    T.ID,\r\n" + 
				"    T.AREA_SN AS VALUE,\r\n" + 
				"    T.AREA_NAME AS NAME\r\n" + 
				"FROM \r\n" + 
				"    T_CO_AREA T\r\n" + 
				"WHERE \r\n" + 
				"    T.DATA_AUTH = :DATA_AUTH\r\n" + 
				"    AND T.AREA_TYPE = :AREA_TYPE\r\n" + 
				"    AND T.IS_VALID = 'Y'\r\n" + 
				"    AND EXISTS (\r\n" + 
				"        -- 检查线体下是否有工作中心\r\n" + 
				"        SELECT 1 FROM T_CO_AREA T1\r\n" + 
				"        WHERE \r\n" + 
				"            T1.DATA_AUTH = :DATA_AUTH\r\n" + 
				"            AND T1.AREA_TYPE = '2'\r\n" + 
				"            AND T1.IS_VALID = 'Y'\r\n" + 
				"            AND T1.PARENT_ID = T.ID\r\n" + 
				"            AND EXISTS (\r\n" + 
				"                -- 检查工作中心是否有人员配置\r\n" + 
				"                SELECT 1 FROM T_CO_USER_WORK UW\r\n" + 
				"                INNER JOIN T_CO_USER_COMPETENCE UC ON UC.ID = UW.COMPETENCE_ID \r\n" + 
				"                    AND UC.DATA_AUTH = UW.DATA_AUTH \r\n" + 
				"                    AND UC.PERMISSION_TYPE = '1'\r\n" + 
				"                INNER JOIN SY_USER U ON U.ID = UC.USER_ID\r\n" + 
				"                WHERE \r\n" + 
				"                    UW.WORK_CODE = T1.AREA_SN\r\n" + 
				"                    AND UW.DATA_AUTH = :DATA_AUTH\r\n" + 
				"                    AND U.LOGIN_NAME = :LOGIN_NAME\r\n" + 
				"            )\r\n" + 
				"    )  AND T.PARENT_ID = :PARENT_ID \r\n" + 
				"ORDER BY \r\n" + 
				"    T.AREA_SN ";
		params.put("DATA_AUTH", dataAuth);
		params.put("AREA_TYPE", areaType);
		params.put("LOGIN_NAME", loginName);
		params.put("PARENT_ID", workShopId);
		logging.error("获取线体信息SQL:"+sql);
		logging.error("获取线体信息SQL参数:"+new Gson().toJson(params));
		List<Map<String, Object>> list = daoSupport.queryForMapList(sql.toString(), params);
		logging.error("获取线体信息返回结果:"+new Gson().toJson(list));
		list=daoSupport.convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}