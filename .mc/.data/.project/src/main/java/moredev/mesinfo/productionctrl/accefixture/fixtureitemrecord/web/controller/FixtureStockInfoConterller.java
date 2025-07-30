
package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.web.controller;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;

import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.FixtureInfoService;
import moredev.productionctrl.accefixture.acceitemrecord.service.AcceInfoService;
/**
 *
 * @author zxm
 * 2023-04-24
 */
@RestController
@RequestMapping("/webmvc/api/fixtureStockInfo")
public class  FixtureStockInfoConterller {
	@Autowired
	FixtureInfoService fixtureInfoService;

	@Autowired
	AcceInfoService acceInfoService;
	
	/**@Description: 获取 选中的库存信息
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author zxm
	 * @date 2023年4月24日 
	 */
	@PostMapping("/getScrapFixturesList")
	@ResponseBody
    public Object getScrapFixturesList(@RequestBody Map<String, Object> map) {	
		String id = StrKit.toString(map.get("id"));
		return fixtureInfoService.getScrapFixturesList(id);
	}
	/**@Description: 制具信息 报废接口
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author zxm
	 * @date 2023年4月24日 
	 */
	@PostMapping("/scrapFixturesAdd")
	@ResponseBody
    public Object scrapFixturesAdd(@RequestBody Map<String, Object> map) {	
		String id = StrKit.toString(map.get("id"));
		return fixtureInfoService.scrapFixturesAdd(map);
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

	/**
	 * @Description: 辅料信息 报废接口
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月10日
	 */
	@PostMapping("/checkScrapFixturesStatus/{id}")
	@ResponseBody
	public Object checkScrapFixturesStatus(@PathVariable("id") String id) {
		return Result.success(fixtureInfoService.getFixtureStockInfoById(id));
	}
	
	/**@Description: 制具信息 删除
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author zy
	 * @date 2023年08月29日 
	 */
	@PostMapping("/scrapAccesDel")
	@ResponseBody
    public Object scrapAccesDel(@RequestBody Map<String, Object> map) {	
		return fixtureInfoService.scrapAccesDel(map);
	}
}
