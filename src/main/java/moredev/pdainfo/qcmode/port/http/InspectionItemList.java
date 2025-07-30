
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.common.cls.commonmode.PagingUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.google.gson.Gson;
import com.more.fw.api.http.IHttpService;

/**
 *
 * IPQC巡检产品料号列表
 * @author 李长斌
 * 2023-07-24
 */
public class InspectionItemList implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		HttpServletRequest request=context.getRequest();
		String requestInfo = CommonMethod.paramsString(request);
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 当前页条数
		String pageSize = context.getRequest().getParameter("pageSize");
		// 分页指引 第一次为空 ""
		String index = context.getRequest().getParameter("index");

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空"));
		}
		
		if (StrKit.isEmpty(pageSize)) {
			pageSize = "20";
		}

		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);
		
		DataBaseUtils dbUtil = new DataBaseUtils();
		List<Map<String, Object>> list = dbUtil.getInspectionItemList(dataAuth,index,pageSize,queryPager) ;
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		CommonMethod.addLogForPost(url, ip, port, requestInfo, new Gson().toJson(Result.success(map)),request);
		return Result.success(map);
	}
}
