package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.web.controller;

import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.annotation.RepeatSubmit;

import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.impl.FixtureWeibaoServiceImpl;

@RestController
@RequestMapping("/webmvc/api/fixtureWeibao")
public class FixtureWeibaoController {
	
	@Autowired
	private FixtureWeibaoServiceImpl serviceImpl; 
	
	/**
	 * 
	 * @MethodName: invInitiateAudit
	 * @Description: 报修
	 * @author yly
	 * @param map
	 * @return Object
	 * @date 2022-10-19
	 * 2024.4.24 hesh 修复bug 38617
	 */
	@RequestMapping(value = "/saveFixtureReport", method = RequestMethod.POST)
	@ResponseBody
	@RepeatSubmit
	public Object reportToRepair(HttpServletRequest request,@RequestBody Map<String, Object> map) {
		return serviceImpl.reportToRepair(request, map);		
	}
	
	/**
	 * 
	 * @MethodName:  repair
	 * @Description: 维修
	 * @author yly
	 * @param map
	 * @return Object
	 * @date 2023-5-5
	 */
	@RequestMapping(value = "/repair", method = RequestMethod.POST)
	@ResponseBody
	public Object repair(HttpServletRequest request,@RequestBody Map<String, Object> map) {
		return serviceImpl.repair(request, map);		
	}
	
	/**
	 * 
	 * @MethodName: invInitiateAudit
	 * @Description: 维修确认
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-5-5
	 */
	@RequestMapping(value = "/repairConfirm", method = RequestMethod.POST)
	@ResponseBody
	public Object repairConfirm(HttpServletRequest request,@RequestBody Map<String, Object> map) {
		return serviceImpl.repairConfirm(request, map);
		
	}
	
	/**
	 * 
	 * @MethodName: baoyangQuery
	 * @Description: 获取保养信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-5-5
	 */
	@RequestMapping(value = "/baoyang", method = RequestMethod.POST)
	@ResponseBody
	public Object baoyangQuery(HttpServletRequest request,@RequestBody Map<String, Object> map) {				
		return serviceImpl.baoyangQuery(request, map);		
	}
	
	
	/**
	 * 
	 * @MethodName:baoyangSave
	 * @Description: 保存保养信息
	 * @author yly
	 * @param map
	 * @return Object
	 * @date 2023-5-5
	 */
	@RequestMapping(value = "/baoyangSave", method = RequestMethod.POST)
	@ResponseBody
	public Object baoyangSave(HttpServletRequest request,@RequestBody Map<String, Object> map) {
		return serviceImpl.baoyangSave(request, map);	
		
	}

}
