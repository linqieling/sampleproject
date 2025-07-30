
package moredev.pdainfo.qcmode.port.http;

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

import com.more.fw.api.http.IHttpService;

/**
 *
 * 获取品质指令集指令名称
 * @author 李长斌
 * 2023-03-21
 */
public class GetQmDirectInfo implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		Map<String, Object> map = new HashMap<String, Object>();
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();

		DataBaseUtils dataBaseUtils = new DataBaseUtils();
		HttpServletRequest request = context.getRequest();
		String requestInfo=CommonMethod.paramsString(request,logging);
		String dataAuth = context.getRequest().getParameter("dataAuth");
		String loginName = context.getRequest().getParameter("name");
		//仓库SN
		String whCode = context.getRequest().getParameter("whCode");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
            try {
                List<Map<String,Object>> list =dataBaseUtils.getQmCmdList(whCode,dataAuth,loginName);
                map.put("contents", list);
            }catch(Exception e) {
            	logging.error("===========获取品质指令集指令异常开始===========");
				logging.error("e=" + this.getClass(), e);
				logging.error("===========获取品质指令集指令异常结束===========");
				return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("获取品质指令集指令失败",languageType));
            }
        return Result.success(map);
	}
}