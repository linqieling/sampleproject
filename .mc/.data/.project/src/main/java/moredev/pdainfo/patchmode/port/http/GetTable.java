
package moredev.pdainfo.patchmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import net.bytebuddy.asm.Advice.This;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 获取Table信息
 * 
 * @author 李长斌 2023-03-17
 */
public class GetTable implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		Map<String, Object> map = new HashMap<String, Object>();
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();

		DataBaseUtils dataBaseUtils = new DataBaseUtils();
		HttpServletRequest request = context.getRequest();
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
		String loginName = context.getRequest().getParameter("name");
		String areaSn = context.getRequest().getParameter("areaSn");
		String trackType = context.getRequest().getParameter("trackType");
		String deviceSeq = context.getRequest().getParameter("deviceSeq");
		String moNumber = context.getRequest().getParameter("moNumber");
		String requestInfo=CommonMethod.paramsString(request,logging);
		try {
			List<Map<String, Object>> list = dataBaseUtils.getTable(dataAuth, areaSn, moNumber, deviceSeq, trackType);
			map.put("contents", list);
		} catch (Exception e) {
			logging.error("===========获取Table信息异常开始===========");
			logging.error("e=" + this.getClass(), e);
			logging.error("===========获取Table信息异常结束===========");
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("获取Table信息失败",languageType));
		}
		CommonMethod.addLogForPost(url, ip, port, requestInfo,
				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}
}