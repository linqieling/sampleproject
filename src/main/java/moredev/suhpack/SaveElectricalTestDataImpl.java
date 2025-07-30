
package moredev.suhpack;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.http.IHttpService;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 * @author 李帝光
 * 2025-07-29
 */
public class SaveElectricalTestDataImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		return null;
	}

}
