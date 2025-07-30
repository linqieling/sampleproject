package com.more.mes.base.wms.itemlock.func;

import java.util.Date;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.itemlock.BussItemUnlock;
import moredev.wmsinfo.wmsmanage.itemlock.model.entity.WmsMidLightInfo;
/**
 * 
 * @author 作者 : cgc
 * @version 创建时间：2022年11月15日 下午4:34:15
 * @description
 */
@RestController
@RequestMapping("/webmvc/api/wms/itemlock")
public class ItemUnLockController {
	
	@PutMapping("/doUnLock")
	@ResponseBody
	public Object doReview(@RequestBody WmsMidLightInfo wmsMidLightInfo ) {
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		//权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();	
		try {
			transactionStatus = transactionManager.getTransaction();
			WmsStockInfo wmsStockInfo = BussItemUnlock.showWmsStockInfoBySn(wmsMidLightInfo.getItemSn(),userPrincipal.getDataAuth());
			wmsStockInfo.setStatus("2");
			wmsStockInfo.setEditTime(new Date());
			wmsStockInfo.setEditUser(userPrincipal.getUserId());
          	// 蔡仁雄，bug：37388，解锁时关灯，亮灯单据号置空
			wmsStockInfo.setLightStatus("0");
			wmsStockInfo.setLightDoc("");
			BussItemUnlock.updateForDoUnLock(wmsStockInfo);
			BussItemUnlock.delItemLock(wmsMidLightInfo.getItemSn(),userPrincipal.getDataAuth());
			transactionManager.commit(transactionStatus);
			// 事务提交
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("解锁成功", "default_module"));
	}
}
