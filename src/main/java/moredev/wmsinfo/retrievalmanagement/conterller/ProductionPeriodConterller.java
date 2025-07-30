package moredev.wmsinfo.retrievalmanagement.conterller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.annotation.RepeatSubmit;
import com.more.fw.api.result.Response;

import moredev.wmsinfo.retrievalmanagement.service.ProductionPeriodService;

/**
 * @ClassName  生产时段报表
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2023年4月24日
 */

@RestController
@RequestMapping("/webmvc/api/productionPeriod")
public class ProductionPeriodConterller {
	
	@Autowired
	private ProductionPeriodService productionPeriodService;
	
	
	/**@Description: 生产时段主表信息数据
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年5月8日 
	 */
	@RequestMapping(value = "/getWipProductionPeriodList",method= RequestMethod.POST)
	@RepeatSubmit
	public Response getWipProductionPeriodList(@RequestBody Map<String, Object> map) {
				
		return productionPeriodService.getWipProductionPeriodList(map);
		
	}
	
	
	/**@Description: 生产时段主表信息数据子表
	 * @param map
	 * @return
	 * @return Response
	 * @version v1.0
	 * @author lgh
	 * @date 2023年5月8日 
	 */
	@RequestMapping(value = "/getWipProductionPeriodSubList",method= RequestMethod.POST)
	@RepeatSubmit
	public Response getWipProductionPeriodSubList(@RequestBody Map<String, Object> map) {
				
		return productionPeriodService.getWipProductionPeriodSubList(map);
		
	}
	
	

}
