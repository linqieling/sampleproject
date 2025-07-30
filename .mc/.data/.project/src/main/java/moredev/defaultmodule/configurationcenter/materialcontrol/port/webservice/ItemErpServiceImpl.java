package moredev.defaultmodule.configurationcenter.materialcontrol.port.webservice;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.webservice.IWebService;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.BussItem;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;

/**  
* @ClassName: ItemErpService  
* @Description: 同步物料信息web逻辑处理
* @author chs
* @date 2022年11月9日  
*    
*/  
public class ItemErpServiceImpl implements IWebService {

	@Override
	public Map<String, Object> execute(Object... objs) {
		// TODO Auto-generated method stub
		List<CoItem> coItemList = null;
		List<CoItemExtend> coItemExendList= null;
		Map<String, Object> resMap = new HashMap<String, Object>();
		Map<String, Object> infoMap;
		if (null==objs[0]) {
			 resMap.put("msg",  "FALSE:"+ServiceFacade.getMessageSource().getProText("数据为空", "default_module"));
			 return resMap;
		}
		coItemList= JsonKit.parseJson(StrKit.toString(objs[0]),CoItem.class);
		coItemExendList=JsonKit.parseJson(StrKit.toString(objs[0]),CoItemExtend.class);
		BussItem bussItem = new BussItem();
		infoMap = bussItem.saveItemInfo(coItemList,coItemExendList);
		if ("2".equals(infoMap.get("type"))) {
			resMap.put("msg",  "FALSE: "+ServiceFacade.getMessageSource().getProText("更新失败", "default_module"));
			return resMap;
		}
		return infoMap;
	}

}
