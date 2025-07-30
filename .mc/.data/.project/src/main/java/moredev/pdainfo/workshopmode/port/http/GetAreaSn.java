
package moredev.pdainfo.workshopmode.port.http;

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
 * 获取线别信息
 * 
 * @author 李长斌 2023-03-16
 */
public class GetAreaSn implements IHttpService<Object> {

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
		String loginName = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
		//
		/**之前有段代码 暂不知哪里使用到 先备注
		 * String productStep = context.getRequest().getParameter("productStep");
		 * if (StrKit.isNotBlank(productStep)) {
		    sql +=" AND T.PRODUCT_STEP =:PRODUCT_STEP ";
		    params.put("PRODUCT_STEP", productStep);
		}
		 */
//		String requestInfo=CommonMethod.paramsString(request,logging);
		List<Map<String, Object>> list = dataBaseUtils.getAreaSn(dataAuth, "1",loginName);
		logging.error("返回数据:"+new Gson().toJson(list));
		if (list == null) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("查询不到数据",languageType));
		}
		map.put("contents", list);
//		CommonMethod.addLogForPost(url, ip, port, requestInfo,
//				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}
}