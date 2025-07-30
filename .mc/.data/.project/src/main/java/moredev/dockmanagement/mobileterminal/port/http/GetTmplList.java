
package moredev.dockmanagement.mobileterminal.port.http;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;

import moredev.dockmanagement.mobileterminal.utils.RailWayCommonUtil;

/**
 *
 * 获取模板列表
 * @author 黄琦杰 2024-01-18
 */
public class GetTmplList implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		RailWayCommonUtil rwcu = new RailWayCommonUtil();
		return rwcu.getTmplList();
	}

}
