package com.more.mes.base.qm.testitem.config.func;

import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.sampleinfo.QmTestItem;
import com.more.buss.db.samplemod.QmTestItemTemplate;
import com.more.buss.db.testitemsetting.QmTestItemSettingSub;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;
import com.more.mes.base.qm.testitem.config.BussTestItemConfig;
import com.more.mes.base.qm.testitem.config.vo.QmTestItemSettingSubVo;
import com.more.mes.base.qm.testitem.config.vo.ItemNameAndItemSpecVo;

import jdk.nashorn.api.scripting.JSObject;
import oracle.jdbc.proxy.annotation.Post;


/**  
* @ClassName: TestItemConfigCommonController  
* @Description: TODO(这里用一句话描述这个类的作用)  
* @author chs
* @date 2022年10月9日  
*    
*/  
@RestController
@RequestMapping("/webmvc/api/qm/testItemConfig")
public class TestItemConfigCommonController {
	/**
	 * 
	 * @Description:根据物料号获得名称和规格
	 * @author chs
	 * @date 2022年9月27日 下午4:21:22
	 * @param 
	 * @return
	 */
	@PostMapping("/getMateriaNameAndItemSpec")
	@ResponseBody
	public ItemNameAndItemSpecVo getMateriaNameAndItemSpec(@RequestBody Map<String,Object> map) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		List<String> materiaCodes = (List<String>) map.get("materiaCode");
		String materiaCode = materiaCodes.get(0);
		ItemNameAndItemSpecVo testItemConfigVo = BussTestItemConfig.getMateriaNameAndItemSpec(materiaCode, dataAuth);
		return testItemConfigVo;
		
	}
	
	
	/**  
	* @Title: getTestModel  
	* @Description: 根据阶别获得模板名称(这里用一句话描述这个方法的作用)  
	* @param @return    参数  
	* @return List<SelectorDataSourceVo>    返回类型  
	* @throws  
	*/  
	@PostMapping("/getTestModel")
	@ResponseBody
	public List<SelectorDataSourceVo> getTestModel() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String dataAuth = userPrincipal.getDataAuth();
		String testStep = data.optString("testStep");
		List<SelectorDataSourceVo> selectorDataSourceVos = BussTestItemConfig.getTestModel(testStep, dataAuth);
		return selectorDataSourceVos;
	}
	
	
	/**  
	* @Title: getTestModel  
	* @Description: 根据模板名称获得检验项目设置详细表(这里用一句话描述这个方法的作用)  
	* @param @return    参数  
	* @return List<String>    返回类型  
	* @throws  
	*/  
	@PostMapping("/getTestConfigDetail")
	@ResponseBody
	public List<QmTestItemSettingSubVo> getTestConfigDetail() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String dataAuth = userPrincipal.getDataAuth();
		String testModelId = data.optString("testModelId");
		List<QmTestItemSettingSubVo> selectorDataSourceVos = BussTestItemConfig.getSampleModInfo(testModelId);
		return selectorDataSourceVos;
	}
	
}
