package moredev.warehousemanagement.service;

import com.more.fw.api.result.Response;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.api.storage.exception.StorageException;
import com.more.fw.sdk.mvc.service.BaseService;

import moredev.warehousemanagement.entity.WarehouseKeeper;

public interface IWarehouseKeeperService extends BaseService<WarehouseKeeper>{
	
	Response importVerify(String excelFilePath, UserPrincipal userPrincipal) throws StorageException;

}
