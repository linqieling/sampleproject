
package moredev.defaultmodule.configurationcenter.materialcontrol.port.http;

import java.util.List;
import java.util.Map;

import com.more.fw.api.http.IHttpService;
import com.more.fw.api.http.IHttpServiceContext;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.BussItem;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;

/**
 *
 * IHttpService<T> 根据面板配置的返回值类型（JSON,对象,Xml）自行定义此泛型
 *
 */
public class SaveItemInfoImpl implements IHttpService<Object> {

	@Override
	public Object exeFunc(IHttpServiceContext context) {
		String coItemInfo =context.parseRequestBodyAsJson();
		List<CoItem> coItemList= JsonKit.parseJson(coItemInfo, CoItem.class);
		List<CoItemExtend> coItemExendList= JsonKit.parseJson(coItemInfo, CoItemExtend.class);
		BussItem bussItem = new BussItem();
		Map<String, Object> resMap = bussItem.saveItemInfo(coItemList,coItemExendList);
		if ("2".equals(resMap.get("type"))) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("FALSE: 更新失败", "default_module"));
		}
		return Result.success(resMap.get("msg"));
	}

}
