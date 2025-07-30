package moredev.wmsinfo.logisticcenter.returnmanagement.port.webservice;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.webservice.IWebService;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.outstock.BussOutStock;
import com.more.mes.base.wms.outstock.vo.OutStockDocVo;

public class SoldOutErpServiceImpl implements IWebService{

	@Override
	public Map<String, Object> execute(Object... objs) {
		List<OutStockDocVo> outStockDocVos = null;
		Map<String, Object> resMap = new HashMap<String, Object>();
		Map<String, Object> infoMap = null;
		if (null == objs[0]) {
			resMap.put("msg", "FALSE:" + ServiceFacade.getMessageSource().getProText("数据为空", "default_module"));
			return resMap;
		}

		outStockDocVos = JsonKit.parseJson(StrKit.toString(objs[0]), OutStockDocVo.class);
		//销售发货
		infoMap = BussOutStock.dealSaveData(outStockDocVos,"DJ12");
		return infoMap;
	}

}
