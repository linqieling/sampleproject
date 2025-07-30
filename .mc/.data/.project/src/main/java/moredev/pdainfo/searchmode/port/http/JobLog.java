
package moredev.pdainfo.searchmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.common.cls.commonmode.PagingUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.http.IHttpService;

/**
 *
 * 作业日志列表
 *
 */
public class JobLog implements IHttpService<Object> {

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
				// 当前页条数
				String pageSize = context.getRequest().getParameter("pageSize");
				// 分页指引 第一次为空 ""
				String index = context.getRequest().getParameter("index");
				// itemSn
				String itemSn = context.getRequest().getParameter("itemSn");
				// 类型: 1 当日 2：3日 3：7日
				String type = context.getRequest().getParameter("type");
				if (StrKit.isEmpty(name)) {
					return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户名不能为空", "pda_info"));
				}

				if (StrKit.isEmpty(languageType)) {
					languageType = "zh_CN";
				}

				if (StrKit.isEmpty(dataAuth)) {
					return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
				}

				if (StrKit.isEmpty(pageSize)) {
					pageSize = "20";
				}

				Pager pager = new Pager();
				pager.setLimit(StrKit.toInt(index, 0));
				pager.setPageNo(StrKit.toInt(pageSize, 0));
				PagingUtils queryPager = new PagingUtils();
				queryPager.setPagintaion(index, pageSize);

				DataBaseUtils dbUtil = new DataBaseUtils();
				List<Map<String, Object>> list = dbUtil.getJobLogList(itemSn, dataAuth, type, currentIp, index, pageSize,
						queryPager);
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
