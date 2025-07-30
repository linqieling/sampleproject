
package moredev.pdainfo.printmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.DataBaseUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.http.IHttpService;

/**
  * 获取标签的数据项信息和包装规则信息(根据模板ID获取标签信息)
 * @author lcb
 * @Date 2022年10月18日
 */
public class GetDataItemInfo implements IHttpService<Object> {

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
        // 标签id
        String labelId = context.getRequest().getParameter("labelId");
        if (StrKit.isEmpty(name)) {
          return Result.fail(ResponseCode.BAD_REQUEST, "用户名不能为空");
        }

        if (StrKit.isEmpty(languageType)) {
          languageType = "zh_CN";
        }

        if (StrKit.isEmpty(dataAuth)) {
          return Result.fail(ResponseCode.BAD_REQUEST, "组织机构不能为空");
        }
        
        if (StrKit.isEmpty(labelId)) {
          return Result.fail(ResponseCode.BAD_REQUEST, "标签不能为空");
        }
        HashMap<String, Object> map = new HashMap<String, Object>();
        try {
        	DataBaseUtils dBaseUtils = new DataBaseUtils();
            //* TEMPLATE_ID 模板ID         “d1bc8193831f4b8a8c9bf9bbeb6c034a”
            //* DATA_ITEMS_NAME 数据项名         “产品名称”
            //* DATA_ITEMS_ALIAS 数据项别名 “F1”
            //* BARCODE_ITEM 条码数据项标识 “N”
            //标签模板数据项
//            List<Map<String, Object>> itemList = BussCodePrint.getDataItemsInfo(labelId,dataAuth);
            //更改成DataBaseUtils查询
            List<Map<String, Object>> itemList = dBaseUtils.getDataItemsInfo(labelId,dataAuth);
            
            //包装规则 暂时无用 先注释
//            Map<String, Object> mapPackRule = BussCodePrint.getPackagingRulesInfo(labelId,dataAuth);
            //标签信息
//            Map<String, Object> mapTemplate= BussTemplate.getTemplateInfo(labelId);
            //更改成DataBaseUtils查询
            Map<String, Object> mapTemplate= dBaseUtils.getTemplateInfo(labelId);
            if (StrKit.isEmptyIfStr(mapTemplate.get("SAMPLE_MAP").toString())) {
                mapTemplate.put("SAMPLE_MAP", "");
			}else {
	            mapTemplate.put("SAMPLE_MAP", ServiceFacade.getStorageService().getOpenFileUrl(mapTemplate.get("SAMPLE_MAP").toString()));
			}
//            map.put("packRule", mapPackRule);
            map.put("contents", itemList);
            //存放template的集合
            HashMap<String, Object> contentMap = new HashMap<String, Object>();
            contentMap.put("template", mapTemplate);
            map.put("contentmap", contentMap);
        }catch(Exception e) {
        	 return Result.fail(ResponseCode.BAD_REQUEST, e.getMessage());
        }
		return Result.success(map);
	}
}