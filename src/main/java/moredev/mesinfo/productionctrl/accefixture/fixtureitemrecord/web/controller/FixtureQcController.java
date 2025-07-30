package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.web.controller;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.impl.FixtureQcDaoImpl;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.impl.FixtureQcServiceImpl;

@RestController
@RequestMapping("/webmvc/api/fixtureQc")
public class FixtureQcController {
	
	@Autowired
	private FixtureQcServiceImpl serviceImpl;
	
	/**
	 * 
	 * @MethodName: getFixtureStock
	 * @Description: 获取库存信息
	 * @author yly
	 * @param map  map 信息
	 * @return Object
	 * @date 2023-6-2 05:53:02
	 */
	@RequestMapping(value = "/getFixtureStock", method = RequestMethod.POST)
	@ResponseBody
	public Object getFixtureStock(HttpServletRequest request,@RequestBody Map<String, Object>map) {
		
		//return serviceImpl.getFixtureStock(request,map);
		return "636";
	}
	
	/**
	 * 
	 * @MethodName: saveFixtureQcInfo
	 * @Description: 检验履历数据初始化
	 * @author yly
	 * @param map  map 信息
	 * @return Object
	 * @date 2023-6-2 05:53:02
	 */
	@RequestMapping(value = "/saveFixtureQcInfo", method = RequestMethod.POST)
	@ResponseBody
	public Object saveFixtureQcInfo(HttpServletRequest request,@RequestBody Map<String, Object>map) {
		
		return serviceImpl.saveFixtureQcInfo(request,map);
	}
	
	/**
	 * 
	 * @MethodName: examine
	 * @Description: 审核
	 * @author yly
	 * @param map  map 信息
	 * @return Object
	 * @date 2023-6-2 05:53:02
	 */
	//审核
	@RequestMapping(value = "/examine", method = RequestMethod.POST)
	@ResponseBody
	public Object examine(HttpServletRequest request,@RequestBody Map<String, Object>map) {
		
		return serviceImpl.examine(request,map);
		
	}
	
	/**
	 * 
	 * @MethodName: saveFixtureReQcInfo
	 * @Description: 保存检验履历数据
	 * @author yly
	 * @param map  map 信息
	 * @return Object
	 * @date 2023-6-2 05:53:02
	 */
	@RequestMapping(value = "/saveFixtureReQcInfo", method = RequestMethod.POST)
	@ResponseBody
	public Object saveFixtureReQcInfo(HttpServletRequest request,@RequestBody Map<String, Object>map) {
		
		return serviceImpl.saveFixtureReQcInfo(request,map);
	}
	
	
	/**
	 * 
	 * @MethodName: saveTestValue
	 * @Description: 检验履历数据初始化
	 * @author yly
	 * @param map  map 信息
	 * @return Object
	 * @date 2023-6-2 05:53:02
	 */
	//保存测试值
	@RequestMapping(value = "/saveTestValue", method = RequestMethod.POST)
	@ResponseBody
	public Object saveTestValue(HttpServletRequest request,@RequestBody Map<String, Object>map) {
		
		return serviceImpl.saveTestValue(request,map);
	}
	
	/**
	 * 
	 * @MethodName: init
	 * @Description: 检验履历数据初始化
	 * @author yly
	 * @param map  map 信息
	 * @return Object
	 * @date 2023-6-2 05:53:02
	 */
	@RequestMapping(value = "/getItemSumByInit", method = RequestMethod.POST)
	@ResponseBody
	public Object init(HttpServletRequest request,@RequestBody Map<String, Object>map) {
		
		
		return serviceImpl.init(map);
	}
	
	@PostMapping("/getFixureTypeInfo")
	@ResponseBody
	public List<Map<String, Object>> getFixureTypeInfo(@RequestBody Map map) {
		String id = (String) map.get("id");
		List<Map<String, Object>> list = FixtureQcDaoImpl.getFixureTypeInfo(id);
		return list;
	}

	
}
