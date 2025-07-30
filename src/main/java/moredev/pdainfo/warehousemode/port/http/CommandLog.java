
package moredev.pdainfo.warehousemode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.common.cls.commonmode.PagingUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.http.IHttpService;

/**
 * 获取指令操作LOG列表--车间作业、库内作业使用
 * 
 * @author lcb
 * @Date 2022年10月17日
 */
public class CommandLog implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 当前IP
		String currentIp = context.getRequest().getParameter("custRequestIp");
		// 设备IP
		String deviceIp = context.getRequest().getParameter("deviceIp");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// 当前页条数
		String pageSize = context.getRequest().getParameter("pageSize");
		// 分页指引 第一次为空 ""
		String index = context.getRequest().getParameter("index");
		
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
		
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户名不能为空", languageType));
		}

		

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空", languageType));
		}

		if (StrKit.isEmpty(pageSize)) {
			pageSize = "20";
		}

		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);

		DataBaseUtils dbUtil = new DataBaseUtils();
		List<Map<String, Object>> list = dbUtil.getCommandLogList(deviceIp, dataAuth, index, pageSize, queryPager);
		
		for (int i = 0; i < list.size(); i++) {
			if (StrKit.isNotEmpty(StrKit.toString(list.get(i).get("CMD_RES")))) {
				if (StrKit.toString(list.get(i).get("CMD_RES")).endsWith("\n")) {
					list.get(i).put("CMD_RES", StrKit.toString(list.get(i).get("CMD_RES")).substring(0,StrKit.toString(list.get(i).get("CMD_RES")).length()-1));
				}
			}
			
			if (StrKit.isNotEmpty(StrKit.toString(list.get(i).get("cmd_res")))) {
				if (StrKit.toString(list.get(i).get("cmd_res")).endsWith("\n")) {
					list.get(i).put("cmd_res", StrKit.toString(list.get(i).get("cmd_res")).substring(0,StrKit.toString(list.get(i).get("cmd_res")).length()-1));
				}
			}
		}
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		int count = queryPager.getPageCount();
		// 数量集合
		HashMap<String, Object> countMap = new HashMap<String, Object>();
		countMap.put("totalRecord", count);
		map.put("contentmap", countMap);
	
		return Result.success(map);
	}
}