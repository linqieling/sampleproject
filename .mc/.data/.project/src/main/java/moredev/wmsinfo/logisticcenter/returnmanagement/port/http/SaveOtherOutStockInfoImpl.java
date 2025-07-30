
package moredev.wmsinfo.logisticcenter.returnmanagement.port.http;

import java.util.List;
import java.util.Map;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.outstock.BussOutStock;
import com.more.mes.base.wms.outstock.vo.OutStockDocVo;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 *
 */
/**  
 * @ClassName: SaveOtherOutStockInfo
 * @Description: 同步其他出库
 * @author chs
 * @date 2022-11-08 03:35:00
*/  
public class SaveOtherOutStockInfoImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String outStockDocInfo =context.parseRequestBodyAsJson();
		List<OutStockDocVo> outStockDocVoList= JsonKit.parseJson(outStockDocInfo, OutStockDocVo.class);
		Map<String, Object> resMap = BussOutStock.dealSaveData(outStockDocVoList,"DJ14");
		if ("2".equals(resMap.get("type"))) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("FALSE: 同步其他出库失败", "default_module"));
		}
		return Result.success(resMap.get("msg"));
	}

}
