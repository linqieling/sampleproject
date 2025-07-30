
package moredev.pdainfo.docmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.pager.Pager;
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
  * 单据查询Item物料明细列表
 * @author lcb
 * @Date 2022年10月13日
 */
public class DocSearchMatDetail implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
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
		// 物料SN
		String itemSn = context.getRequest().getParameter("itemSn");
		// 单据ITEM ID
		String itemId = context.getRequest().getParameter("itemId");
		// 单据类型
		String docType = context.getRequest().getParameter("docType");
		
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
		
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户名不能为空",languageType));
		}

		

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空", languageType));
		}
		
		if (StrKit.isEmpty(itemId)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("单据ITEM ID不能为空", languageType));
		}
		
		if (StrKit.isEmpty(docType)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("单据类型不能为空", languageType));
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
		List<Map<String, Object>> list = dbUtil.getDocSearchMatDetailList(itemSn,itemId, docType,index,pageSize,queryPager);
		HashMap<String, Object> map = new HashMap<String, Object>();
		int count=queryPager.getPageCount();
		HashMap<String, Object> countMap = new HashMap<String, Object>();
		countMap.put("totalRecord", count);
		map.put("contents", list);
		map.put("contentmap", countMap);
		return Result.success(map);
	}

}
