
package moredev.pdainfo.commonmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.DataBaseUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.http.IHttpService;

/**
 * 获取单据类型列表
 * @author lcb
 * @Date 2022年10月13日
 */
public class DocTypeList implements IHttpService<Object> {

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
		
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户名不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
		}

		DataBaseUtils dbUtil = new DataBaseUtils();
		List<Map<String, Object>> list = dbUtil.getDocTypeList(dataAuth);
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		return Result.success(map);
	}
}