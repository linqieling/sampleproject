
package moredev.pdainfo.invmode.port.http;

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
  * 盘点单详情下面的待盘点物料信息
 * 
 * @author lcb
 * @Date 2022年10月11日
 */
public class InventoryDetailInfo implements IHttpService<Object> {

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
		// 单据号
		String docNo = context.getRequest().getParameter("docNo");
		// 仓库
		String whCode = context.getRequest().getParameter("whCode");
		// 当前页条数
		String pageSize = context.getRequest().getParameter("pageSize");
		// 分页指引 第一次为空 ""
		String index = context.getRequest().getParameter("index");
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
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("盘点单号不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(pageSize)) {
			pageSize = "20";
		}

		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);

		Map<String,Object> resultMap=new HashMap<String,Object>();
		DataBaseUtils dbUtil = new DataBaseUtils();
		List<Map<String, Object>> list = dbUtil.getInventoryDetailInfoList(docNo, whCode, dataAuth, queryPager);
		resultMap.put("contents", list);
		int count = 0,doCount=0;
		//获取盘点单的SN数量
        List<Map<String,Object>> countList=dbUtil.getDetailInfoCount(docNo, whCode, dataAuth);
        if (countList.size() > 0) { 
            count = Integer.parseInt(countList.get(0).get("COUNT").toString());
            doCount = Integer.parseInt(countList.get(0).get("DO_COUNT").toString());
        }
        Map<String,Object> countMap=new HashMap<String,Object>();
        countMap.put("count", count);
        countMap.put("doCount", doCount);
        countMap.put("totalRecord", queryPager.getPageCount());
        resultMap.put("contentmap", countMap);
//        
		return Result.success(resultMap);
	}

}
