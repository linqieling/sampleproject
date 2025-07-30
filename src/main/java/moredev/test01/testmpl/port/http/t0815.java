
package moredev.test01.testmpl.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author wxy
 * 2023-08-15
 */
public class t0815 implements IHttpService<String> {

	@Override
	public String exeFunc(IHttpServiceContext context) {
		return "null";
	}

}
