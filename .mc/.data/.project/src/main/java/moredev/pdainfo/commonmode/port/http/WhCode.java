package moredev.pdainfo.commonmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.more.fw.api.http.IHttpService;

/**
  * 获取仓库列表
 * @author lcb
 * @Date 2022年10月17日
 */
public class WhCode implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		HttpServletRequest request=context.getRequest();
      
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
//			CommonMethod.addLogForPost(url, ip, port,name,dataAuth, context.getRequest().getQueryString(), new Gson().toJson(Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户名不能为空"))),request);
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户名不能为空",languageType));
		}

		

		if (StrKit.isEmpty(dataAuth)) {
			
//			CommonMethod.addLogForPost(url, ip, port,name,dataAuth, context.getRequest().getQueryString(), new Gson().toJson(Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空"))),request);
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空",languageType));
		}
		
		DataBaseUtils dbUtil = new DataBaseUtils();
		List<Map<String, Object>> list = dbUtil.GetWhCodeList(dataAuth);
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
//		CommonMethod.addLogForPost(url, ip, port,name,dataAuth, context.getRequest().getQueryString(), new Gson().toJson(Result.success(map)),request);
		return Result.success(map);
	}
}