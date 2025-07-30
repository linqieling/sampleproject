
package moredev.wmsinfo.wmsmanage.allot.port.http;

import java.util.List;
import java.util.Map;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.http.EnumHttpResult;

import moredev.wmsinfo.wmsmanage.allot.dao.AllotDao;
import moredev.wmsinfo.wmsmanage.allot.model.vo.WmsAllotDocVo;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 *
 */
/**
 * 
 * @ClassName: allotInfoHttp
 * @Description: 调拨单HTTP接口
 * @author wzy
 * @date 2022-11-8
 */
public class AllotInfoHttpImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String allotDocVoInfo = context.parseRequestBodyAsJson();

		List<WmsAllotDocVo> allotList = null;
		Map<String, Object> resMap = null;
		allotList = JsonKit.parseJson(allotDocVoInfo, WmsAllotDocVo.class);
		AllotDao bussAllot = new AllotDao();
		resMap = bussAllot.checkAllotByInterface(allotList);
		// 将map的key 定义为常量
		String type = "type";
		if (StrKit.equals(StrKit.toString(resMap.get(type)), EnumHttpResult.HTTP_FAIL.getCode())) {
			return Result.fail(EnumHttpResult.HTTP_FAIL.getValue());
		}
		return Result.success(resMap.get("msg"));
	}

}
