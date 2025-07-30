
package moredev.pdainfo.printmode.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author 李长斌
 * 2024-06-28
 */
public class GetMatPrintList implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		return null;
	}

}
