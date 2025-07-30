package moredev.wmsinfo.receivemanagement.defectiveproducts.web.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;

import moredev.wmsinfo.receivemanagement.defectiveproducts.service.DefectiveProductsReceiveService;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年9月16日 下午4:20:32
 */
@RestController
@RequestMapping("/webmvc/api/wms/defectiveProductsReceive")
public class DefectiveProductsReceiveCommonController {
	/**
	 * 
	 * @Description: 关结完工不良品入库单
	 * @author hqj
	 * @date 2022年10月31日 下午2:54:22
	 * @param id
	 * @return
	 */
	@PutMapping("/close/{id}")
	@ResponseBody
	public Object closeDefectiveProductsReceiveDoc(@PathVariable("id") String id) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		DefectiveProductsReceiveService defectiveProductsReceiveService = new DefectiveProductsReceiveService();
		String dataAuth = userPrincipal.getDataAuth();
		if (defectiveProductsReceiveService.dataValidate(id, dataAuth)) {
			defectiveProductsReceiveService.closeReceiveDocById(id, userPrincipal);
			return Result.success(ServiceFacade.getMessageSource().getProText("关结成功", "default_module"));
		} else {
			return Result.fail(ServiceFacade.getMessageSource().getProText("物料未交接完成，不允许关结", "default_module"));
		}
	}
}

