package moredev.configinfo.applicationconfiguration.standardworking.web.handler;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.http.util.TextUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;

import moredev.configinfo.applicationconfiguration.standardworking.service.CoStandardTimeService;

/**
 * @ClassName	生产节拍控制层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年12月21日上午9:50:19
 */
@RestController
@RequestMapping("/webmvc/api/coStandardTime")
public class CoStandardTimeController {
	
	CoStandardTimeService coStandardTimeService=new CoStandardTimeService();
	
	@PostMapping("/getSmtByArenSn")
	@ResponseBody
	public Object getSmtByArenSn(@RequestBody HashMap<String, Object> map) 
	{
		String areaSn =StrKit.toString(map.get("areaSn"));
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();		
		List<Map<String, Object>> list=coStandardTimeService.getSmtByArenSn(areaSn,"1",userPrincipal.getDataAuth());
		return list;
	}
	
	/**
	 * 通过车间编码和区域类型获取生产节拍信息
	 * @param map 
	 * @return 【areaSn 车间编码】【areaType 区域类型 1生产线别 2工作中心】
	 */
	@PostMapping("/getSmtByArenSnAndAreaType")
	@ResponseBody
	public Object getSmtByArenSnAndAreaType(@RequestBody HashMap<String, Object> map) 
	{
		String areaSn = StrKit.toString(map.get("areaSn"));
		String areaType = StrKit.toString(map.get("areaType"));
		if(TextUtils.isEmpty(areaSn)||TextUtils.isEmpty(areaType))
		{
			return Result.fail("areaSn和areaType不能为空!");
		}
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();		
		List<Map<String, Object>> list=coStandardTimeService.getSmtByArenSn(areaSn, areaType, userPrincipal.getDataAuth());

		return list;
		
	}

	/**
	 * 根据区域类型和生产阶别查找线体或者车间中心
	 * @param areaType
	 * @param productStep
	 * @return
	 */
	@PostMapping("/getAreaSNByStepAndType")
	@ResponseBody
	public Object getAreaSNByStepAndType(@RequestBody HashMap<String, Object> map) 
	{
		String areaType = StrKit.toString(map.get("areaType"));
		String productStep = StrKit.toString(map.get("productStep"));
		if(TextUtils.isEmpty(areaType)||TextUtils.isEmpty(productStep))
		{
			return Result.fail("请选择区域类型和生产阶别!");
		}	
		List<Map<String, Object>> list=coStandardTimeService.getAreaSNByStepAndType(areaType, productStep);

		return list;
		
	}
	
}
