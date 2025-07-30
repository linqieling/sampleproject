package moredev.wmsinfo.wmsmanage.allot.sched.task.wsclient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.webservice.IWebService;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.http.EnumHttpResult;

import moredev.wmsinfo.wmsmanage.allot.dao.AllotDao;
import moredev.wmsinfo.wmsmanage.allot.model.vo.WmsAllotDocVo;

/**
 * 
 * @ClassName: 调拨单web逻辑处理
 * @Description: 调拨单web逻辑处理
 * @author wzy
 * @date 2022-11-07 
 */
public class AllotClientImpl  implements IWebService{

	@Override
	public Map<String, Object> execute(Object... objs) {
		// TODO Auto-generated method stub
		List<WmsAllotDocVo> allotList = null;
		Map<String, Object> resMap = new HashMap<String, Object>();
		Map<String, Object> infoMap = null;
		if (null == objs[0]) {
			resMap.put("msg", "FALSE:" + ServiceFacade.getMessageSource().getProText("数据为空", "default_module"));
			return resMap;
		}

		allotList = JsonKit.parseJson(StrKit.toString(objs[0]), WmsAllotDocVo.class);
		AllotDao bussAllot = new AllotDao(); 
		infoMap = bussAllot.checkAllotByInterface(allotList);
		String type="type";
		if (StrKit.equals(StrKit.toString(resMap.get(type)),EnumHttpResult.HTTP_FAIL.getCode())) {
			resMap.put("msg", EnumHttpResult.HTTP_FAIL.getValue());
			return resMap;
		}
		return infoMap;
	}

}
