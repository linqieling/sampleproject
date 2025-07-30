
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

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
  * 根据SN查询数量信息
 * @author lcb
 * @Date 2022年11月1日
 */
public class GetNumInfoBySn implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();

		HttpServletRequest request = context.getRequest();
		String requestInfo=CommonMethod.paramsString(request,logging);
        MessageSource source = ServiceFacade.getMessageSource();
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 当前IP
		String currentIp = context.getRequest().getParameter("custRequestIp");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 单据号
		String docNo = context.getRequest().getParameter("docNo");
		// sn
		String sn = context.getRequest().getParameter("sn");
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户名不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(docNo)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("单据号不能为空", "pda_info"));
		}
		
		if (StrKit.isEmpty(sn)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("sn不能为空", "pda_info"));
		}
		
		DataBaseUtils dbUtil = new DataBaseUtils();
		List<Map<String, Object>> list = dbUtil.getNumInfoBySn(dataAuth,docNo,sn);
		if (list.size()==0) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("未查出数量信息", "pda_info"));
		}
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		CommonMethod.addLogForPost(url, ip, port, requestInfo,
				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}

}
