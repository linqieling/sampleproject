package moredev.suhclass.productclass.web.controller;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import moredev.defaultmodule.configurationcenter.materiel.forbiddenmaterials.dao.SaveWmsDataDao;
import moredev.suhclass.productclass.dao.ProductLabelDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;

import java.util.Map;

/**
 *
 * @author 林茄玲
 * 2025-07-18
 */
@RestController
@RequestMapping("/webmvc/api/produceLabel")
public class ProduceLabelController {

	private static final Logger LOGGER = LoggerFactory.getLogger(moredev.suhclass.productclass.web.controller.ProduceLabelController.class);
	@Autowired
	private ProductLabelDao productLabelDao;

	/** 
	* 保存重量  
	* @return 
	*/
	@PostMapping("/saveWeight")
	public Response saveWeight(@RequestBody Map<String, Object> map) throws Exception {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String pro_sn = String.valueOf(map.get("pro_sn"));
		LOGGER.info("[打印标签保存重量] -----------1111111111111111111111111111111111111-------------");
		LOGGER.info("[打印标签保存重量] -----------2222222222-------------" + pro_sn);
		Map<String, Object> resMap = productLabelDao.saveWeight(userPrincipal, map);
		return Result.success(resMap);
	}
}
