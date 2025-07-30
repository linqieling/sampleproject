package com.more.mes.base.qm.sample.sampletype.func;

import java.util.List;

import org.json.JSONObject;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;
import com.more.mes.base.qm.sample.sampletype.BussSampleType;


@RestController
@RequestMapping("/webmvc/api/qm/sampleType")
public class SampleTypeCommonController {
	/**
	 * 
	 * @Description:根据检验阶别及抽样标准获取抽样方案
	 * @author hqj
	 * @date 2022年9月16日 下午4:21:22
	 * @param id
	 * @return
	 */
	@PostMapping("/getPlanId")
	@ResponseBody
	public List<SelectorDataSourceVo> getPlanId() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String dataAuth = userPrincipal.getDataAuth();
		String sampleScheme = data.optString("sampleScheme");
		String testStep = data.optString("testStep");
		List<SelectorDataSourceVo> planId = BussSampleType.getPlanId(sampleScheme, testStep, dataAuth);
		return planId;
	}

	/**
	 * 
	 * @Description:根据抽样方案获取AQL值
	 * @author hqj
	 * @date 2022年9月16日 下午4:21:22
	 * @param id
	 * @return
	 */
	@PostMapping("/getAqlVal")
	@ResponseBody
	public List<SelectorDataSourceVo> getAqlVal() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject  data  = new JSONObject(requestPostData);
		String dataAuth = "";
		if(StrKit.isEmpty(data.optString("dataAuth"))) {
			dataAuth = userPrincipal.getDataAuth();
		}else {
			dataAuth = data.optString("dataAuth");
		}
		String planId = data.optString("planId");
		List<SelectorDataSourceVo> AqlVal = BussSampleType.getAqlVal(planId, dataAuth);
		return AqlVal;
	}
	
	
	/**  
	* @Description: 获取检验水平下拉框数据
	* @param @return    参数  
	* @return List<SelectorDataSourceVo>    返回类型  
	* @author chs
	* @date 2023年5月9日 
	*/  
	@PostMapping("/getTestLevel")
	@ResponseBody
	public List<SelectorDataSourceVo> getTestLevel() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject  data  = new JSONObject(requestPostData);
		String dataAuth = "";
		if(StrKit.isEmpty(data.optString("dataAuth"))) {
			dataAuth = userPrincipal.getDataAuth();
		}else {
			dataAuth = data.optString("dataAuth");
		}
		String testStep = data.optString("testStep");
		String sampleScheme = data.optString("sampleScheme");
		List<SelectorDataSourceVo> testLevelVal = BussSampleType.getTestLevel(testStep,sampleScheme,dataAuth);
		return testLevelVal;
	}
	
	/**  
	* @Description: 获取水平等级下拉框数据
	* @param @return    参数  
	* @return List<SelectorDataSourceVo>    返回类型  
	* @author chs
	* @date 2023年5月10日 
	*/  
	@PostMapping("/getTestGrade")
	@ResponseBody
	public List<SelectorDataSourceVo> getTestGrade() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject  data  = new JSONObject(requestPostData);
		String dataAuth = "";
		if(StrKit.isEmpty(data.optString("dataAuth"))) {
			dataAuth = userPrincipal.getDataAuth();
		}else {
			dataAuth = data.optString("dataAuth");
		}
		String planId = data.optString("planId");
		String testStep = data.optString("testStep");
		String sampleScheme = data.optString("sampleScheme");
		List<SelectorDataSourceVo> testGradeVal = BussSampleType.getTestGrade(planId,dataAuth,testStep,sampleScheme);
		return testGradeVal;
	}


}

