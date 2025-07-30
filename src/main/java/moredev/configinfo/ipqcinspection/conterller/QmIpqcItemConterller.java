package moredev.configinfo.ipqcinspection.conterller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;

import moredev.common.cls.command.HumpTurnUtil;
import moredev.configinfo.ipqcinspection.service.IQmIpqcItemService;

@RestController
@RequestMapping("/webmvc/api/qmipqcitem")
public class QmIpqcItemConterller {
	
	@Autowired
	IQmIpqcItemService qmIpqcItemService;
	
	/**@Description: 获取工厂日历信息
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月28日 
	 */
	@PostMapping("/getFactoryCalendarInfo")
	@ResponseBody
    public Object getFactoryCalendarInfo(@RequestBody Map<String, Object> map) {
		
		String areaType = StrKit.toString(map.get("areaType"));
		String areaSn = StrKit.toString(map.get("areaSn"));
		List<Map<String,Object>> list=qmIpqcItemService.getFactoryCalendarInfo(areaType,areaSn);		
		return Result.success(HumpTurnUtil.toListCamelCase(list));
		
	}
	
	
	

}
