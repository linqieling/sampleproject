
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;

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
 * 获取检验项目类型列表
 * @author 李长斌
 * 2023-03-23
 */
public class TestItemTypeList implements IHttpService<Object> {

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
		String requestInfo=CommonMethod.paramsString(request,logging);
		try {
			List<Map<String, Object>> list = dataBaseUtils.getTestItemTypeList(dataAuth);
			map.put("contents", list);
		} catch (Exception e) {
			logging.error("===========获取检验项目类型列表异常开始===========");
			logging.error("e=" + this.getClass(), e);
			logging.error("===========获取检验项目类型列表异常结束===========");
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("获取检验项目类型列表失败"));
		}
//		CommonMethod.addLogForPost(url, ip, port, requestInfo,
//				new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}

}
