package com.more.mes.base.wms.pickscheme.func;
import java.util.List;

import org.json.JSONObject;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import com.more.mes.base.wms.pickscheme.BussWmsPickConfigure;
import com.more.mes.base.wms.pickscheme.vo.PickSchemeMemoVo;
import com.more.mes.base.wms.pickscheme.vo.PickSchemeTableVo;


/**  
 * @ClassName: PickSchemeCommonController
 * @Description: 拣货方案配置mvc方法
 * @author chs
 * @date 2022-12-04 04:55:16
*/  
@RestController
@RequestMapping("/webmvc/api/qm/testfile")
public class PickSchemeCommonController {
	
	

	/**  
	 * @ClassName: TestFileCommonController
	 * @Description: 根据方案id获得备注
	 * @author chs
	 * @date 2022-09-23 02:21:36 
	*/
	@PostMapping("/getMemo")
	@ResponseBody
	public PickSchemeMemoVo getMemo() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String dataAuth = userPrincipal.getDataAuth();
		String schemeId = data.optString("schemeId");
		//通过表格初始化化获取下拉列表有可能出现 ["schemeId"]
		if(schemeId.startsWith("[\"")  && schemeId.endsWith("\"]")) {   
			schemeId = schemeId.substring(2);
			//转换成字符串
			schemeId = schemeId.substring(0, schemeId.length()-2);      
		}
		PickSchemeMemoVo pickSchemeVo = BussWmsPickConfigure.getMemo(schemeId, dataAuth);
		return pickSchemeVo;
	}
	
	/**  
	 * @ClassName: TestFileCommonController
	 * @Description: 根据方案id获得策略信息
	 * @author chs
	 * @date 2022-09-23 02:21:36 
	*/
	@PostMapping("/getTable")
	@ResponseBody
	public List<PickSchemeTableVo> getTable() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String dataAuth = userPrincipal.getDataAuth();
		String schemeId = data.optString("schemeId");
		//通过表格初始化化获取下拉列表有可能出现 ["schemeId"]
		if(schemeId.startsWith("[\"")  && schemeId.endsWith("\"]")) {   
			schemeId = schemeId.substring(2);
			//转换成字符串
			schemeId = schemeId.substring(0, schemeId.length()-2);      
		}
		List<PickSchemeTableVo> pickSchemeVo = BussWmsPickConfigure.getTable(schemeId, dataAuth);
		return pickSchemeVo;
	}
	
}
