
package com.more.mes.base.pda.common;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.api.http.IHttpService;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 *
 */
public class Pdaloginaction implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String name=context.getRequest().getParameter("name");
		String pwd=context.getRequest().getParameter("pwd");
		String url=context.getRequest().getRequestURL().toString();
		System.out.println(url);
		String link=url.substring(0, StrKit.ordinalIndexOf(url,"/", 4))+"/sys/LoginAction_forPdaLogin.ms";
		return Result.success(link);
	}

}
