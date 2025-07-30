package moredev.systemmodel.datacollection.web.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;

import moredev.systemmodel.datacollection.service.CollectionService;

/**
 * @Title 数据采集操作
 * @Description 数据采集操作
 * @ClassName CollectionController
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2023-1-17 wzy 创建类
 */
@RestController
@RequestMapping("/webmvc/api/collection")
public class CollectionController {
	@Autowired
	private CollectionService collecService;

	/**
	 * 
	 * @MethodName: orderSelBywork
	 * @Description: 通过工作中心获取指令
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-1-18
	 */
	@RequestMapping(value = "/orderSelByWork/{workSn}", method = RequestMethod.POST)
	@ResponseBody
	public Object orderSelByWork(@PathVariable("workSn") String workSn) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return collecService.getOrderSelByWork(userPrincipal, workSn);
	}

	/**
	 * 
	 * @MethodName: orderSelByArea
	 * @Description: 通过仓库获取指令
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-1-18
	 */
	@RequestMapping(value = "/orderSelByArea/{areaSn}", method = RequestMethod.POST)
	@ResponseBody
	public Object orderSelByArea(@PathVariable("areaSn") String areaSn) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return collecService.getOrderSelByArea(userPrincipal, areaSn);
	}

	/**
	 * 
	 * @MethodName: orderSelByDocType
	 * @Description: 通过单据类型获取指令
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-1-18
	 */
	@RequestMapping(value = "/orderSelByDocType/{docType}", method = RequestMethod.POST)
	@ResponseBody
	public Object orderSelByDocType(@PathVariable("docType") String docType) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return collecService.getOrderSelByDocType(userPrincipal, docType);
	}

	/**
	 * 
	 * @MethodName: distinguishTextType
	 * @Description: 区分输入的类型
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-1-28
	 */
	@RequestMapping(value = "/distinguishTextType", method = RequestMethod.POST)
	@ResponseBody
	public Object distinguishTextType(@RequestBody Map<String, Object> map) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return collecService.getDistinguishTextType(userPrincipal, map);
	}

	/**
	 * 
	 * @MethodName: docInfoByDocNo
	 * @Description: 通过单据号获取单据信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-2-3
	 */
	@RequestMapping(value = "/docInfoByDocNo", method = RequestMethod.POST)
	@ResponseBody
	public Object docInfoByDocNo(@RequestBody Map<String, Object> map) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return collecService.getDocInfoByDocNo(userPrincipal, map);
	}

	/**
	 * 
	 * @MethodName: docInfoByDocNo
	 * @Description: 通过单据号获取单据信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-2-3
	 */
	@RequestMapping(value = "/getMoNumber/{moNumber}", method = RequestMethod.POST)
	@ResponseBody
	public Object getMoNumber(@PathVariable("moNumber") String moNumber) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return collecService.getMoNumber(userPrincipal, moNumber);
	}

	/**
	 * 
	 * @MethodName: docInfoByDocNo
	 * @Description: 通过单据号获取单据信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-2-3
	 */
	@RequestMapping(value = "/getKeypInfo", method = RequestMethod.POST)
	@ResponseBody
	public Object getKeypInfo(@RequestBody Map<String, Object> map) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return collecService.getKeypInfo(userPrincipal, map);
	}

	/**
	 * 
	 * @MethodName: getEsopInfoById
	 * @Description: 通过esopId获取esop文件信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-5-5
	 */
	@RequestMapping(value = "/getEsopInfoById/{esopId}", method = RequestMethod.POST)
	@ResponseBody
	public Object getEsopInfoById(@PathVariable("esopId") String esopId) {
		return collecService.getEsopInfoById(esopId);
	}

	/**
	 * 
	 * @MethodName: getEsopInfoById
	 * @Description: 通过esopId获取esop文件信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-5-5
	 */
	@RequestMapping(value = "/showMoEsopFile", method = RequestMethod.POST)
	@ResponseBody
	public Object showMoEsopFile(@RequestBody Map<String, Object> map) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return collecService.showMoEsopFile(userPrincipal, map);
	}

	/**
	 * 
	 * @MethodName: getEsopInfoById
	 * @Description: 通过esopId获取esop文件信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-5-5
	 */
	@RequestMapping(value = "/getUserPhoto", method = RequestMethod.POST)
	@ResponseBody
	public Object getUserPhoto(@RequestBody Map<String, Object> map) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String pbotoName = HttpRequestContextHolder.getHttpRequestContext().getDaoSupport().queryForObject(
				"SELECT PHOTO_NAME FROM SY_USER WHERE ID =  ? ", new Object[] { userPrincipal.getUserId() },
				String.class);
		return Result.success(pbotoName);
	}

}
