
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
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 *
 */
/**  
 * @ClassName: SaveReworkOutStockInfo
 * @Description: 同步返工出库信息
 * @author chs
 * @date 2022-11-08 09:18:31
*/  
public class SaveReworkOutStockInfoImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String outStockDocInfo =context.parseRequestBodyAsJson();
		List<OutStockDocVo> outStockDocVoList= JsonKit.parseJson(outStockDocInfo, OutStockDocVo.class);
		Map<String, Object> resMap = BussOutStock.dealSaveData(outStockDocVoList,"DJ10");
		if ("2".equals(resMap.get("type"))) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("FALSE: 同步返工出库信息失败", "default_module"));
		}
		return Result.success(resMap.get("msg"));
	}

}
