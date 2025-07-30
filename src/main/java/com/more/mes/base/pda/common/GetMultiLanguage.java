package com.more.mes.base.pda.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.pda.bean.MulLanguageBean;

import moredev.common.cls.commonmode.DataBaseUtils;
import net.bytebuddy.asm.Advice.This;

/**
 * 获取多语言信息
 * 
 * @author lcb
 * @Date 2022年9月15日
 */
public class GetMultiLanguage implements IHttpService<Object> {

	private final Logger log = LoggerFactory.getLogger(This.class);

	@Override
	public Object exeFunc(IHttpServiceContext context) {

		// 语种
		String languageType = context.getRequest().getParameter("languageType");
		if (StrKit.isEmpty(languageType)) {
			return Result.fail(ResponseCode.BAD_REQUEST,  ServiceFacade.getMessageSource().getProText("语种不能为空", "default_module"));
		}
		List<MulLanguageBean> listLanguage = new ArrayList<MulLanguageBean>();
		DataBaseUtils dbUtil = new DataBaseUtils();
		// 获取语种列表
		List<Map<String, Object>> listType = dbUtil.getMulLanguageType();
		int typeSize = listType.size();
		// 当前语种所在的位置
		int nowLanguagePos = 0;
		// 多语言的语种
		String[] enNames = new String[typeSize];
		// 多语言具体内容的数组
		List<Map<String, String>> zh_CNMaps = new ArrayList<Map<String, String>>();
		StringBuffer buffer = new StringBuffer();
		for (int i = 0; i < typeSize; i++) {
			Map<String, Object> temp = listType.get(i);
			if (languageType.equals(temp.get("CODE").toString())) {
				String EN_NAME = temp.get("EN_NAME").toString();
				enNames[i] = EN_NAME;
				buffer.append(EN_NAME + ",");
				nowLanguagePos = i;
			}
			Map<String, String> list = new HashMap<String, String>();
			zh_CNMaps.add(list);
		}

		// 获取多语言信息列表
		List<Map<String, Object>> listLanguageInfo = dbUtil.getMulLanguageInfo(buffer.toString());
		int size = listLanguageInfo.size();
		for (int i = 0; i < size; i++) {
			Map<String, Object> temp = listLanguageInfo.get(i);
			// 每种语言设置一遍
			for (int j = 0; j < typeSize; j++) {
				if (nowLanguagePos == j) {
					Map<String, String> languageMap = zh_CNMaps.get(j);
					languageMap.put(temp.get("MSGNAME").toString(),
							temp.get(enNames[j]) == null ? "" : temp.get(enNames[j]).toString());
				}
			}
		}

		MulLanguageBean bean = new MulLanguageBean();
		Map<String, Object> temp = listType.get(nowLanguagePos);
		bean.setCODE(temp.get("CODE").toString());
		bean.setNAME(zh_CNMaps.get(nowLanguagePos));
		listLanguage.add(bean);

		return Result.success(listLanguage);
	}
}
