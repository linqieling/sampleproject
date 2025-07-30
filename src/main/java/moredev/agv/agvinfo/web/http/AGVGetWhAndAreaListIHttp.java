
package moredev.agv.agvinfo.web.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.agv.agvinfo.web.service.AGVBussService;
import net.bytebuddy.implementation.bind.annotation.This;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.more.fw.api.i18n.MessageSource;

import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.common.cls.commonmode.PagingUtils;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


/**
 *
 * @Title 获取库位库区仓库工作中心
 * @description 获取库位库区仓库工作中心
 * @ClassName AGVGetWhAndAreaListIHttp.java
 * @author ningyj
 * @version 1.0 developer 2023年7月3日 上午9:16:14 created
 * @see 
 * @since 2023年7月3日 上午9:16:14
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class AGVGetWhAndAreaListIHttp implements IHttpService<Object> {

	private final Logger log = LoggerFactory.getLogger(This.class);

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		// 当前页条数
		String pageSize = context.getRequest().getParameter("pageSize");
		// 分页指引 第一次为空 ""
		String index = context.getRequest().getParameter("index");

		if (StrKit.isEmpty(pageSize)) {
			pageSize = "20";
		}

		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);
		AGVBussService agvBussService = new AGVBussService();
		List<Map<String, Object>> list = agvBussService.getWhAndAreaList(index, pageSize, queryPager);
		Map<String, Object> map = new LinkedHashMap<String, Object>();
		map.put("contents", list);
		int count = queryPager.getPageCount();
		// 数量集合
		HashMap<String, Object> countMap = new HashMap<String, Object>();
		countMap.put("totalRecord", count);
		map.put("contentmap", countMap);
		return Result.success(map);
	}

}
