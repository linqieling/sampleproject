
package moredev.pdainfo.patchmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.common.cls.commonmode.PagingUtils;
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
 * 贴片作业查询
 * @author 李长斌
 * 2023-03-17
 */
public class QueryItemStation implements IHttpService<Object> {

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
		
				String loginName = context.getRequest().getParameter("name");
				String areaSn = context.getRequest().getParameter("areaSn");
				String workStation = context.getRequest().getParameter("workStation");

				String pageSize = context.getRequest().getParameter("pageSize");
		        String index = context.getRequest().getParameter("index");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
		        String requestInfo = CommonMethod.paramsString(request, logging);
				if (StrKit.isEmpty(dataAuth)) {
					return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空", languageType));
				}

				if (StrKit.isEmpty(pageSize)) {
					pageSize = "20";
				}

				Pager pager = new Pager();
				pager.setLimit(StrKit.toInt(index, 0));
				pager.setPageNo(StrKit.toInt(pageSize, 0));
				PagingUtils queryPager = new PagingUtils();
				queryPager.setPagintaion(index, pageSize);
					try {
						Map<String, Object> resultMap = new HashMap<String, Object>();
						List<Map<String, Object>> list = dataBaseUtils.queryItemStation(dataAuth, areaSn,queryPager) ;
						resultMap.put("totalRecord", queryPager.getPageCount());
						
						map.put("contents", list);
						map.put("contentmap", resultMap);
//						CommonMethod.addLogForPost(url, ip, port, requestInfo, new Gson().toJson(Result.success(map)), request);
					} catch (Exception e) {
						logging.error("===========贴片作业查询异常开始===========");
						logging.error("e=" + this.getClass(), e);
						logging.error("===========贴片作业查询异常结束===========");
						return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("贴片作业查询失败", languageType));
					}
				return Result.success(map);
	}
}