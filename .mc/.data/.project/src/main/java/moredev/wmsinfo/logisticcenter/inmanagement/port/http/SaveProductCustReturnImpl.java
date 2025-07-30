
package moredev.wmsinfo.logisticcenter.inmanagement.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.outstock.BussOutStock;
import com.more.mes.base.wms.outstock.vo.OutStockDocVo;
import com.more.mes.base.wms.receive.BussReceive;
import com.more.mes.base.wms.receive.vo.ReceiveDocVo;

import java.util.List;
import java.util.Map;

import com.more.fw.api.http.IHttpService;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 *
 */
/**  
 * @ClassName: SaveProductCustReturn
 * @Description: 成品客退信息http
 * @author chs
 * @date 2022-11-11 04:05:20
*/  
public class SaveProductCustReturnImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String receiveDocInfo =context.parseRequestBodyAsJson();
		List<ReceiveDocVo> receiveDocVoList= JsonKit.parseJson(receiveDocInfo, ReceiveDocVo.class);
		Map<String, Object> resMap = BussReceive.dealSaveData(receiveDocVoList,"DJ04");
		if ("2".equals(resMap.get("type"))) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("FALSE: 同步成品客退信息失败", "default_module"));
		}
		return Result.success(resMap.get("msg"));
	}

}
