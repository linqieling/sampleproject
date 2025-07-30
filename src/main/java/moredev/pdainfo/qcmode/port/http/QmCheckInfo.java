
package moredev.pdainfo.qcmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import net.bytebuddy.asm.Advice.This;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.more.fw.api.http.IHttpService;

/**
 * 获取品质单检测项目信息列表
 * @author lcb
 * @Date 2022年11月1日
 */
public class QmCheckInfo implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		MessageSource source = ServiceFacade.getMessageSource();
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 单据号
		String docNo = context.getRequest().getParameter("docNo");
		// 单据Id
		String docId = context.getRequest().getParameter("docId");
	
		String url = context.getRequest().getRequestURI();
		String ip = context.getRequest().getRemoteHost();
		int port = context.getRequest().getRemotePort();
		Logger logging = LoggerFactory.getLogger(This.class);
		HttpServletRequest request = context.getRequest();
		String requestInfo=CommonMethod.paramsString(request,logging);
		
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
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("单号不能为空", "pda_info"));
		}

		DataBaseUtils dbUtil = new DataBaseUtils();
		List<Map<String, Object>> list = dbUtil.getQmCheckInfoList(dataAuth, docId);
		// 检验项目类型
		List<Map<String, Object>> itemTypeList = dbUtil.getMidItemType(docId, dataAuth);
		//母本数据
		List<Map<String, Object>> parentList = dbUtil.getParentInfo(docId, dataAuth,null,null);
		Map<String, Object> map = new LinkedHashMap<String, Object>();
		Map<String, Object> resultMap = new LinkedHashMap<String, Object>();
		resultMap.put("itemList", list);
		resultMap.put("itemTypeList", itemTypeList);
		resultMap.put("parentList", parentList);
		map.put("contents", resultMap);
		CommonMethod.addLogForPost(url, ip, port, requestInfo, new Gson().toJson(Result.success(map)), request);
		return Result.success(map);
	}

}
