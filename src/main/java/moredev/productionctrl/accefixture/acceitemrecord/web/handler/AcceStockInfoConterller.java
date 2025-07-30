package moredev.productionctrl.accefixture.acceitemrecord.web.handler;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.common.tools.StrKit;
import moredev.productionctrl.accefixture.acceitemrecord.service.AcceInfoService;

@RestController
@RequestMapping("/webmvc/api/acceStockInfo")
public class AcceStockInfoConterller {
	@Autowired
	AcceInfoService acceInfoService;
	
	/**@Description: 辅料信息 删除
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月10日 
	 */
	@PostMapping("/delAcceStockInfo")
	@ResponseBody
    public Object delAcceStockInfo(@RequestBody Map<String, Object> map) {		
		String id = StrKit.toString(map.get("id"));
		String type = StrKit.toString(map.get("type"));
		return acceInfoService.delAcceStockInfoById(id,type);
		
		
	}
	/**@Description: 获取 选中的库存信息
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月10日 
	 */
	@PostMapping("/getScrapAccesList")
	@ResponseBody
    public Object getScrapAccesList(@RequestBody Map<String, Object> map) {	
		String id = StrKit.toString(map.get("id"));
		return acceInfoService.getScrapAccesList(id);
	}
	
	/**@Description: 辅料信息 报废接口
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月10日 
	 */
	@PostMapping("/ScrapAccesAdd")
	@ResponseBody
    public Object ScrapAccesAdd(@RequestBody Map<String, Object> map) {	
		return acceInfoService.ScrapAccesAdd(map);
	}
	
	@PostMapping("/getControlRules")
	@ResponseBody
    public Object getControlRules(@RequestBody Map<String, Object> map) {	
		return acceInfoService.getControlRules(map);
	}

}
