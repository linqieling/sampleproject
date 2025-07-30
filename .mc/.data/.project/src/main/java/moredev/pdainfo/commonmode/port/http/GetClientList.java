
package moredev.pdainfo.commonmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.pdainfo.docmode.port.http.DocList;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.fw.api.http.IHttpService;

/**
 *
 * 获取客户列表
 * @author 李长斌
 * 2024-07-01
 */
public class GetClientList implements IHttpService<Object> {

	private static final Logger logger = LoggerFactory.getLogger(GetClientList.class);
	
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
		
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
		}

		DataBaseUtils dbUtil = new DataBaseUtils();
		
		List<Map<String, Object>> list = dbUtil.getClientList(dataAuth);
		logger.error("返回数据:"+new Gson().toJson(list));
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		return Result.success(map);
	}
}