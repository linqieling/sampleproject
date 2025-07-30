
package moredev.pdainfo.printmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.i18n.MessageSource;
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
 * 获取标签模板列表
 * 
 * @author lcb
 * @Date 2022年10月20日
 */
public class LabelTemplate implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		MessageSource source = ServiceFacade.getMessageSource();
		// 用户名
		String name = context.getRequest().getParameter("name");
		// 语言
		String languageType = context.getRequest().getParameter("languageType");
		// 当前IP
		String currentIp = context.getRequest().getParameter("custRequestIp");
		// 组织机构
		String dataAuth = context.getRequest().getParameter("dataAuth");
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("用户名不能为空", "pda_info"));
		}

		if (StrKit.isEmpty(languageType)) {
			languageType = "zh_CN";
		}

		if (StrKit.isEmpty(dataAuth)) {
			return Result.fail(ResponseCode.BAD_REQUEST, source.getProText("组织机构不能为空", "pda_info"));
		}

		DataBaseUtils dbUtil = new DataBaseUtils();
		HashMap<String, Object> resultMap = new HashMap<String, Object>();
		List<Map<String, Object>> list = dbUtil.getLabelTemplateList(dataAuth);
		List<Map<String, Object>> dictList = dbUtil.getDict("LABEL_SORT");// 获取模板分类数据字典的值
		int size = list.size();
		for (int i = 0; i < size; i++) {
			Map<String, Object> temp = list.get(i);
			if (StrKit.isNotBlank(temp.get("SAMPLE_MAP"))) {
				String strtemp = temp.get("SAMPLE_MAP").toString();
				if (strtemp.length() > 0) {
					temp.put("SAMPLE_MAP", ServiceFacade.getStorageService().getOpenFileUrl(strtemp));
//		                    temp.put("SAMPLE_MAP",CloudUtil.DATAITEMPIC_PATH_FW+ strtemp.subSequence(strtemp.length()-36, strtemp.length()));
				} else {
					temp.put("SAMPLE_MAP", "");
				}
			}
//		            else {
//		                temp.put("SAMPLE_MAP", temp.get("SAMPLE_MAP"));
//		            }
		}

		resultMap.put("contents", list);
		// 词典列表
		Map<String, Object> mapDictList = new HashMap<String, Object>();
		mapDictList.put("dict", dictList);
		resultMap.put("contentmap", mapDictList);
		return Result.success(resultMap);
	}
}