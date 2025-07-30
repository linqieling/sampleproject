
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

import com.more.fw.api.http.IHttpService;

/**
 *
 * 根据线体获取工作中心信息
 * 
 * @author 李长斌 2023-03-16
 */
public class GetWorkStation implements IHttpService<Object> {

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
		String areaSn = context.getRequest().getParameter("areaSn");
		String loginName = context.getRequest().getParameter("name");
		String areaId = context.getRequest().getParameter("areaId");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
		try {
//			String requestInfo=CommonMethod.paramsString(request,logging);
			List<Map<String, Object>> list = dataBaseUtils.getWorkStation(loginName, dataAuth, "2", areaId);
			List<Map<String, Object>> dictList = dataBaseUtils.getDict("TRACK_TYPE");// 获取模板分类数据字典的值
			Map<String, Object> mapDictList = new HashMap<String, Object>();
			mapDictList.put("dict", dictList);
			map.put("contents", list);
			map.put("contentmap", mapDictList);     
//			CommonMethod.addLogForPost(url, ip, port, requestInfo,
//					new Gson().toJson(Result.success(map)), request);
			return Result.success(map);
		} catch (Exception e) {
			logging.error("===========获取工作中心异常开始===========");
			logging.error("e=" + this.getClass(), e);
			logging.error("===========获取工作中心异常结束===========");
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("获取工作中心失败",languageType));
		}
	}
}