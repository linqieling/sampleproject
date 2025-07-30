
package moredev.wmsinfo.logisticcenter.returnmanagement.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.outstock.BussOutStock;
import com.more.mes.base.wms.outstock.vo.OutStockDocVo;

import java.util.List;
import java.util.Map;

import com.more.fw.api.http.IHttpService;

/**
 *同步销售发货
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 *
 */
public class SaveSoldOutStockInfoImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String outStockDocInfo =context.parseRequestBodyAsJson();
		List<OutStockDocVo> outStockDocVoList= JsonKit.parseJson(outStockDocInfo, OutStockDocVo.class);
		Map<String, Object> resMap = BussOutStock.dealSaveData(outStockDocVoList,"DJ12");
		if ("2".equals(resMap.get("type"))) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("FALSE: 同步销售发货失败", "default_module"));
		}
		return Result.success(resMap.get("msg"));
	}
}
