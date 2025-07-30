package moredev.defaultmodule.configurationcenter.materiel.forbiddenmaterials.web.controller;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.security.UserPrincipal;
import moredev.defaultmodule.configurationcenter.materiel.forbiddenmaterials.dao.SaveWmsDataDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;

import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author 林茄玲 
 * 2025-07-07
 */
@RestController
@RequestMapping("/webmvc/api/print")
public class SaveWmsDataController {

	private static final Logger LOGGER = LoggerFactory.getLogger(moredev.defaultmodule.configurationcenter.materiel.forbiddenmaterials.web.controller.SaveWmsDataController.class);

	@Autowired
	private SaveWmsDataDao saveWmsDataDao;
	/**  
	 * 
	* 保存初期其他wms库存信息  
	* @return  
	*/
	@PostMapping("/saveWmsData")
	public Response saveWmsData(@RequestBody Map<String, Object> map) throws Exception {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String scan = String.valueOf(map.get("scan"));
		LOGGER.info("[保存初期其他wms库存信息接口] -----------111111111111111111111111111111111111111-------------");
		LOGGER.info("[保存初期其他wms库存信息接口] -----------" + scan);
		if (map == null) {
			LOGGER.info("[保存初期其他wms库存信息接口] -----------555555555555555555555-------------");
		} else {
			LOGGER.info("[保存初期其他wms库存信息接口] -----------666666666666666666-------------");
		}
		Map<String, Object> resMap = saveWmsDataDao.saveWms(userPrincipal, map);
		LOGGER.info("[保存初期其他wms库存信息接口] -----------222222222222222222222222222222222222222-------------");
		return Result.success(resMap); 
	}

	@PostMapping("/wmsData") 
	public Response wmsData(@RequestBody Map<String, Object> map) throws Exception {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();


		Map<String, Object> resMap = saveWmsDataDao.wmsData(userPrincipal, map);
		LOGGER.info("[保存初期其他wms库存信息接口] -----------77777777777777777777777777777777-------------");
		return Result.success(resMap);
	}

	@PostMapping("/saveOneWmsData") 
	public Response saveOneWmsData(@RequestBody Map<String, Object> map) throws Exception {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();


		Map<String, Object> resMap = saveWmsDataDao.saveOneWmsData(userPrincipal, map);
		LOGGER.info("[保存初期其他wms库存信息接口] -----------77777777777777777777777777777777-------------");
		return Result.success(resMap);
	}

	@PostMapping("/delData") 
	public Response delData(@RequestBody Map<String, Object> map) throws Exception {

		Map<String, Object> resMap = saveWmsDataDao.delData(map);
		LOGGER.info("[删除库存信息接口] -----------1313131313-------------");
		return Result.success(resMap);
	}

}
