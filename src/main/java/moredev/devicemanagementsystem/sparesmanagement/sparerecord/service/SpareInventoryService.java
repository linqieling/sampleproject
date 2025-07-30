package moredev.devicemanagementsystem.sparesmanagement.sparerecord.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;

import moredev.devicemanagementsystem.sparesmanagement.sparerecord.model.entity.SpareInventory;

import java.text.SimpleDateFormat;

/**
 * 
	 * 
	 * @ClassName: SpareInventoryService.java
	 * @Description:
	 * @author wangtianhao
	 * @date 2022年12月26日 下午4:44:56
 */
@Service
public class SpareInventoryService {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(SpareInventoryService.class);
	
	public Response planToCheck(String id) {
		
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		SpareInventory spareInventory = daoSupport.find(id, SpareInventory.class);
		
		if ("1".equals(spareInventory.getStatus()) || "2".equals(spareInventory.getStatus()) || "3".equals(spareInventory.getStatus())
				|| "6".equals(spareInventory.getStatus()) || "7".equals(spareInventory.getStatus())) {
			spareInventory.setStatus("4");
			daoSupport.update(spareInventory, true);
			
			return Response.success("提审成功");			
		} else {
			return Response.fail("只能提审待盘点,已过期和盘点状态的盘点单");
		}
		
	}

	public Response close(String id) {
		
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		SpareInventory spareInventory = daoSupport.find(id,SpareInventory.class);
		
		if (!"6".equals(spareInventory.getStatus())) {
			spareInventory.setStatus("6");
			daoSupport.update(spareInventory, true);
			return Response.success("关结成功");
		} else {
			return Response.fail("该计划已关结");
		}
		
	}

	public Response withdrawal(String id) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		SpareInventory spareInventory = daoSupport.find(id,SpareInventory.class);
		
		spareInventory.setStatus("3");
		daoSupport.update(spareInventory, true);
		return Response.success("退审成功");
		
	}

	public Response process(String id) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		SpareInventory spareInventory = daoSupport.find(id,SpareInventory.class);
		spareInventory.setThisTime(spareInventory.getPlanTime());
		spareInventory.setStatus("5");
		daoSupport.update(spareInventory, true);
		return Response.success("审核成功");
	}

}
