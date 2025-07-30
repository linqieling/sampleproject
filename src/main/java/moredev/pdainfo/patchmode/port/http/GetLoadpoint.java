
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
 * 获取料站信息
 * @author 李长斌
 * 2023-03-20
 */
public class GetLoadpoint implements IHttpService<Object> {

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
		String areaSn = context.getRequest().getParameter("areaSn");
		String trackType = context.getRequest().getParameter("trackType");
		String deviceSeq = context.getRequest().getParameter("deviceSeq");
		String moNumber = context.getRequest().getParameter("moNumber");
		String tableNo = context.getRequest().getParameter("tableNo");
		String isLoad = context.getRequest().getParameter("isLoad");
		String isSkip = context.getRequest().getParameter("isSkip");
		String requestInfo=CommonMethod.paramsString(request,logging);
		
					try {
						if (StrKit.isEmpty(languageType)) {
							languageType = "zh_CN";
						}
						
						Map<String, Object> loadMap = new HashMap<String, Object>();
						List<Map<String, Object>> list1 = dataBaseUtils.getLoadpoint(dataAuth, areaSn, moNumber, deviceSeq, trackType,
								tableNo);
						loadMap.put("loadpointInfo", list1);
						List<Map<String, Object>> list2 = dataBaseUtils.getLoadpointSum(dataAuth, areaSn, moNumber, deviceSeq, trackType,
								tableNo);
						loadMap.put("loadpointSumInfo", list2);
						List<Map<String, Object>> list3 = dataBaseUtils.getLoadpointItem(dataAuth, areaSn, moNumber, deviceSeq,
								trackType, tableNo, isLoad, isSkip);
						loadMap.put("loadpointItemInfo", list3);
						
						map.put("contents", loadMap);
					} catch (Exception e) {
						logging.error("===========获取料站信息异常开始===========");
						logging.error("e=" + this.getClass(), e);
						logging.error("===========获取料站信息异常结束===========");
						return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("获取料站信息失败",languageType));
					}
					CommonMethod.addLogForPost(url, ip, port, requestInfo,
							new Gson().toJson(Result.success(map)), request);
				return Result.success(map);
	}

}
