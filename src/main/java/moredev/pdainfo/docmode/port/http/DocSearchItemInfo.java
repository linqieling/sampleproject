package moredev.pdainfo.docmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;

import moredev.common.cls.commonmode.CommonMethod;
import moredev.common.cls.commonmode.DataBaseUtils;
import net.bytebuddy.asm.Advice.This;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;

/**
  * 单据查询ITEM的明细信息列表
 * @author lcb
 * @Date 2022年10月13日
 */
public class DocSearchItemInfo implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		Logger logging = LoggerFactory.getLogger(This.class);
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
		// 单据类型
		String docType = context.getRequest().getParameter("docType");
		// 物料料号
		String itemCode = context.getRequest().getParameter("itemCode");
		// 单据ITEM ID
		String itemId = context.getRequest().getParameter("itemId");
		
		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}
	
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("用户名不能为空",languageType));
		}
		
		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("组织机构不能为空",languageType));
		}
		
		if (StrKit.isEmpty(docNo)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("单据号不能为空",languageType));
		}
		
		if (StrKit.isEmpty(docType)) {
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("单据类型不能为空",languageType));
		}

		Map<String,String> headTitle = new LinkedHashMap<String,String>();
		Map<String,Object> resultMap = new LinkedHashMap<String,Object>();
		Map<String,Object> map = new LinkedHashMap<String,Object>();
            
		DataBaseUtils dbUtil = new DataBaseUtils();
		try {
			List<Map<String, Object>> list = dbUtil.getDocSearchItemInfoList(dataAuth, docNo, itemCode, docType,itemId, headTitle);
			 Iterator<Map.Entry<String, String>> entries = headTitle.entrySet().iterator();
	         while(entries.hasNext()){
	             Map.Entry<String, String> entry = entries.next();
	             String key = entry.getKey();
	             String value = entry.getValue();
	             headTitle.put(key, CommonMethod.getMulLaguageString(value,languageType));
	         }
	         resultMap.put("title", headTitle);
		 map.put("contentmap", resultMap);
		map.put("contents", list);
		resultMap.put("totalRecord", list.size());
		return Result.success(map);
		} catch (Exception e) {
			logging.error("单据查询ITEM的明细信息列表接口异常:" + this.getClass(), e);
			return Result.fail(ResponseCode.BAD_REQUEST, CommonMethod.getMulLaguageString("单据查询ITEM的明细信息列表",languageType)
					+ CommonMethod.getMulLaguageString("异常",languageType) + ":" + (e.getMessage() == null ? "" : e.getMessage()));
		}
	}

}