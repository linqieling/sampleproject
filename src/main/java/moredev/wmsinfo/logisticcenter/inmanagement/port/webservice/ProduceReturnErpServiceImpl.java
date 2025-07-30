package moredev.wmsinfo.logisticcenter.inmanagement.port.webservice;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.webservice.IWebService;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.receive.BussReceive;
import com.more.mes.base.wms.receive.vo.ReceiveDocVo;

public class ProduceReturnErpServiceImpl implements IWebService{

	@Override
	public Map<String, Object> execute(Object... objs) {
		List<ReceiveDocVo> receiveDocVoList = null;
		Map<String, Object> resMap = new HashMap<String, Object>();
		Map<String, Object> infoMap = null;
		if (null == objs[0]) {
			resMap.put("msg", "FALSE:" + ServiceFacade.getMessageSource().getProText("数据为空", "default_module"));
			return resMap;
		}

		receiveDocVoList = JsonKit.parseJson(StrKit.toString(objs[0]), ReceiveDocVo.class);
		//生产退料
		infoMap = BussReceive.dealSaveData(receiveDocVoList,"DJ03");
		return infoMap;
	}

}
