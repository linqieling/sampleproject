package moredev.pdainfo.searchmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.DataBaseUtils;
import moredev.common.cls.commonmode.PagingUtils;
import net.bytebuddy.asm.Advice.This;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;

/**
 * 物料履历列表查询
 * 
 * @author lcb
 * @Date 2022年10月20日
 */
public class MaterialRecord implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
		MessageSource source = ServiceFacade.getMessageSource();
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 当前IP
		String currentIp = context.getRequest().getParameter("custRequestIp");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		// itemSn
		String itemSn = context.getRequest().getParameter("itemSn");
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

		if (StrKit.isEmpty(pageSize)) {
			pageSize = "20";
		}
		
		PagingUtils queryPager = new PagingUtils();
		queryPager.setPagintaion(index, pageSize);
		DataBaseUtils dbUtil = new DataBaseUtils();
		List<Map<String, Object>> list = dbUtil.MaterialRecordSearch(itemSn, dataAuth, index, pageSize, queryPager);
		HashMap<String, Object> map = new HashMap<String, Object>();
		map.put("contents", list);
		int count = queryPager.getPageCount();
		// 单个物料信息集合
		HashMap<String, Object> itemMap = new HashMap<String, Object>();
		itemMap.put("totalRecord", count);
		if (list.size() > 0 && StrKit.isNotBlank(itemSn)) {
			String itemCode = "";
			if (StrKit.isNotBlank(list.get(0).get("ITEM_CODE"))) {
				itemCode =list.get(0).get("ITEM_CODE").toString();
			}
			
			if (null != itemCode) {
				List<Map<String, Object>> listItem = dbUtil.queryItemInfo(dataAuth, itemCode);
				if (listItem.size() ==1) {
					Map<String, Object> temp = listItem.get(0);
					itemMap.put("ITEM_CODE", temp.get("ITEM_CODE"));
					itemMap.put("ITEM_NAME", temp.get("ITEM_NAME"));
					itemMap.put("ITEM_SPEC", temp.get("ITEM_SPEC"));
				}
			}
		}

		map.put("contentmap", itemMap);
		return Result.success(map);
	}
}