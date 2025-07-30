package moredev.configinfo.processconfiguration.controller;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import com.more.mes.base.common.BussCommon;
import com.more.mes.base.materialinfo.BussMaterialInfo;
import com.more.fw.api.result.Result;
import moredev.configinfo.processconfiguration.dao.BussGroupInfo;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;

/**
 * 
 * @ClassName: BominfoCommonController
 * @Description: 查询工序信息
 * @author yuhp
 * @date 2022-11-28 15:33:13
 */
@RestController
@RequestMapping("/webmvc/api/process/processInfo")
public class ProcessController {
	private static final Logger LOGGER = LoggerFactory.getLogger(BussCommon.class);
	/**
	 * 
	 * @param productStep
	 * @return coGroup
	 * @date 2022-11-29 17:29:02
	 */
	@PostMapping("/detail")
	@ResponseBody
    public Object queryProcessInfo(@RequestBody Map<String, Object> map) {
		 UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		BussMaterialInfo buss = new BussMaterialInfo();
		String productStep = String.valueOf(map.get("productStep"));
		BussGroupInfo bussGroupInfo = new BussGroupInfo();
		List<CoGroup> coGroups = bussGroupInfo.getProcessInfoByCondition(dataAuth,productStep);
		return coGroups;
		
	}
	
}
