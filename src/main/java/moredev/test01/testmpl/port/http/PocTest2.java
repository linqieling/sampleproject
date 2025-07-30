
package moredev.test01.testmpl.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author 黄琦杰
 * 2023-09-07
 */
public class PocTest2 implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		return "ERP接入模拟接口调用成功1";
	}

}
