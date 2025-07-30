package moredev.warehousemanagement.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.api.storage.exception.StorageException;
import com.more.fw.sdk.ServiceFacade;

import moredev.warehousemanagement.service.IWarehouseKeeperService;

@RestController
@RequestMapping("/webmvc/api/warehouseKeeper")
public class WarehouseKeeperController {
	
	@Autowired
	IWarehouseKeeperService warehousekeeperService;
	
	@PostMapping("/importVerify")
	public Object importVerify(@RequestParam("excelFilePath") String excelFilePath) throws StorageException {
		//获取用户登录的凭证信息
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		return warehousekeeperService.importVerify(excelFilePath, userPrincipal);
	}
	
	@PostMapping("/testPost")
	public Object testPost() throws StorageException {
		
		//平台暂时不支持这种用法
		String sqlString = " SELECT * FROM T_WMS_STOCK_INFO WHERE IS_INSPECT IN ( :test )";
		Map<String, Object> par = new HashMap<String, Object>();
		Object[] testObjects = {"Y","N"};
		par.put("test", testObjects);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		List<Map<String, Object>> resMap = null;
		try {
			resMap = daoSupport.queryForMapList(sqlString, par);
		} catch (Exception e) {
			return Result.fail(e.getMessage());
			// TODO: handle exception
		}
		return Result.success(resMap);
		
	}
}
