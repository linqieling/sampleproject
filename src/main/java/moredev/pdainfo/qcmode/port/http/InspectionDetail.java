
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.google.gson.Gson;
import com.more.fw.api.http.IHttpService;

/**
 *
 * IPQC详情
 * @author 李长斌
 * 2023-07-26
 */
public class InspectionDetail implements IHttpService<Object> {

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
		// 单据号
		String docNo = context.getRequest().getParameter("docNo");

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空"));
		}
		
		DataBaseUtils dbUtil = new DataBaseUtils();
		List<Map<String, Object>> infoList = dbUtil.getInspectionDetailInfo(docNo,dataAuth) ;
		List<Map<String, Object>> itemList = dbUtil.getInspectionDetailList(docNo,dataAuth) ;
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", itemList);
		map.put("detailInfo", infoList);
		CommonMethod.addLogForPost(url, ip, port, requestInfo, new Gson().toJson(Result.success(map)),request);
		return Result.success(map);
	}

}
