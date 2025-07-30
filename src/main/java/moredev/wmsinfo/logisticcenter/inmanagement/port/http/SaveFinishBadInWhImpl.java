
package moredev.wmsinfo.logisticcenter.inmanagement.port.http;

import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.outstock.BussOutStock;
import com.more.mes.base.wms.outstock.vo.OutStockDocVo;
import com.more.mes.base.wms.receive.BussReceive;
import com.more.mes.base.wms.receive.vo.ReceiveDocVo;
import com.more.mes.scm.ItemScmSync;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.http.IHttpService;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 *
 */
/**  
 * @ClassName: SaveFinishBadInWh
 * @Description: 完工不良品入库信息http
 * @author chs
 * @date 2022-11-11 04:03:40
*/  
public class SaveFinishBadInWhImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String receiveDocInfo =context.parseRequestBodyAsJson();
		List<ReceiveDocVo> receiveDocVoList= JsonKit.parseJson(receiveDocInfo, ReceiveDocVo.class);
		Map<String, Object> resMap = BussReceive.dealSaveData(receiveDocVoList,"DJ07");
		if ("2".equals(resMap.get("type"))) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("FALSE: 同步完工入库信息失败", "default_module"));
		}
		return Result.success(resMap.get("msg"));
	}

}
