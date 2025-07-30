
package moredev.pdainfo.patchmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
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

import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.http.IHttpService;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author 李长斌
 * 2023-11-20
 */
public class GetPatchAreaSn implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		Map<String, Object> map = new HashMap<String, Object>();
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();

		HttpServletRequest request = context.getRequest();
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
		
//		String requestInfo=CommonMethod.paramsString(request,logging);
		List<Map<String, Object>> list = getAreaSn(dataAuth, "1");
		if (list == null) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("查询不到数据",languageType));
		}
		map.put("contents", list);
//		CommonMethod.addLogForPost(url, ip, port, requestInfo,
//				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}

	private List<Map<String, Object>> getAreaSn(String dataAuth, String areaType) {
		Map<String, String> params = new HashMap<String, String>();
		String type = ServiceFacade.getDaoSupport().getDbType().getName();
		String sql  = "SELECT T.ID,T.AREA_SN AS VALUE, T.AREA_NAME AS NAME FROM T_CO_AREA T "
						+ "WHERE T.DATA_AUTH=:DATA_AUTH AND T.AREA_TYPE =:AREA_TYPE  AND T.PRODUCT_STEP='1' ORDER BY T.AREA_SN";
		params.put("DATA_AUTH", dataAuth);
		params.put("AREA_TYPE", areaType);
		List<Map<String, Object>> list = ServiceFacade.getDaoSupport().queryForMapList(sql.toString(), params);
		list=ServiceFacade.getDaoSupport().convertMapKey(list, MapKeyCaseType.UPPER);
		return list;
	}
}