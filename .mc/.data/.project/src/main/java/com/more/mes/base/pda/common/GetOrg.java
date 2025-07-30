
package com.more.mes.base.pda.common;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.commonmode.DataBaseUtils;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.http.IHttpService;

/**
 * PDA获取组织机构
 * @author lcb
 * @Date 2022年9月16日
 */
public class GetOrg implements IHttpService<Object> {

	private final Logger log = LoggerFactory.getLogger(GetOrg.class);
	
	@Override
	public Object exeFunc(IHttpServiceContext context) {
		
		String name = context.getRequest().getParameter("name");
		if (StrKit.isEmpty(name)) {
			return Result.fail(ResponseCode.BAD_REQUEST, ServiceFacade.getMessageSource().getProText("用户名不能为空", "default_module"));
		}
		DataBaseUtils dbUtil = new DataBaseUtils();
		List<Map<String, Object>> list = dbUtil.getOrg(name);
		return Result.success(list);
	}
}
