
package moredev.pdainfo.workshopmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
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
 *
 * 根据工作中心获取指令按钮数据
 * 
 * @author 李长斌 2023-03-16
 */
public class GetCmd implements IHttpService<Object> {
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		Map<String, Object> map = new HashMap<String, Object>();
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		HttpServletRequest request = context.getRequest();
		DataBaseUtils dataBaseUtils = new DataBaseUtils();
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		String areaSn = context.getRequest().getParameter("areaSn");
		String loginName = context.getRequest().getParameter("name");
		MessageSource source=ServiceFacade.getMessageSource();
		try {
			String requestInfo = CommonMethod.paramsString(request, logging);
			List<Map<String, Object>> list = dataBaseUtils.getCmd(areaSn, loginName, dataAuth);
			// 转成多语言
			int size = list.size();
			for (int i = 0; i < size; i++) {
				Map<String, Object> temp = list.get(i);
				String tclName = temp.get("TCL_NAME").toString();
				tclName = source.getProText(tclName,"pda_info"); //CommonMethod.getMulLaguageString(tclName);
				temp.put("TCL_NAME", tclName);
			}
			map.put("contents", list);
			CommonMethod.addLogForPost(url, ip, port, requestInfo, new Gson().toJson(Result.success(map)), request);
			return Result.success(map);
		} catch (Exception e) {
			logging.error("===========获取指令异常开始===========");
			logging.error("e=" + this.getClass(), e);
			logging.error("===========获取指令异常结束===========");
			return Result.fail(ResponseCode.BAD_REQUEST, "获取指令失败");
		}
	}
}