package com.more.mes.base.wms.recheck.scheme.func;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.recheckscheme.WmsRecheckScheme;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.recheck.scheme.service.SchemeService;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;

/**
 * @ClassName  库存复检方案
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2022年11月21日
 */
@RestController
@RequestMapping("/webmvc/api/scheme")
public class SchemeController {
	SchemeService schemeService=new SchemeService();			
	@PostMapping("/addSchemeData")
	@ResponseBody
	public Object addSchemeData(@RequestBody Map<String, Object> map) {
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String name=StrKit.toString(map.get("name"));
			//复检次数
			String tiems=StrKit.toString(map.get("tiems"));
			//复检周期
			String cycle=StrKit.toString(map.get("cycle"));
			String memo=StrKit.toString(map.get("memo"));
			int length = StrKit.length(memo);
			if (length > 1500) {
				transactionManager.rollback(transactionStatus);
				return Result.fail("102",ServiceFacade.getMessageSource().getProText("备注长度过长(实际值:%s,最大值: 1500)", "default_module",length));
			}
			String flag=StrKit.toString(map.get("flag"));
			String[] itemIds=StrKit.toString(map.get("itemIds")).split(",");
			String dataDuth=userPrincipal.getDataAuth();
			Boolean count =schemeService.checkSchemeName(name,dataDuth);
			if(count) {
				transactionManager.rollback(transactionStatus);
				return Result.fail("101",ServiceFacade.getMessageSource().getProText("库存复检方案名称相同", "default_module"));
			}
			String uuid =IdKit.getSortedID();
			if (!flag.equals("Y")) {
				if (StrKit.isNotBlank(itemIds)) {
					for (int i = 0; i <itemIds.length; i++) {
						// 物料关联复检方案唯一性校验
						int count1 = schemeService.checkItemInfo(itemIds[i],dataDuth);
						if (count1 > 0) {
							transactionManager.rollback(transactionStatus);
							
							return Result.fail("100",ServiceFacade.getMessageSource().getProText("物料已关联其他复检方案！是否覆盖？", "default_module"));
						}
					}
				}
			}

			for (int i = 0; i < itemIds.length; i++) {
				if (StrKit.isBlank(itemIds[i])) {
					continue;
				}
				//先查物料扩展表数据 是否有 有修改复检id 没有新增物料信息
				int itemCount=schemeService.getCoItemExtendById(itemIds[i],dataDuth);
				if(itemCount>0) {
					schemeService.editItemByRecheck(itemIds[i], uuid, DateKit.currentTime(), userPrincipal.getUserId(), dataDuth);
				}else {
					schemeService.addItemByRecheck(itemIds[i], userPrincipal, uuid);
				}
			}
			//添加复检方案
			WmsRecheckScheme wmsRecheckScheme=new WmsRecheckScheme();
			wmsRecheckScheme.setId(uuid);
			wmsRecheckScheme.setCreateTime(DateKit.currentTime());
			wmsRecheckScheme.setCreateUser(userPrincipal.getUserId());
			wmsRecheckScheme.setDataAuth(dataDuth);
			wmsRecheckScheme.setDeptId(userPrincipal.getDeptId());
			wmsRecheckScheme.setName(name);
			wmsRecheckScheme.setMemo(memo);
			if (StrKit.isNotBlank(cycle)) {
				wmsRecheckScheme.setCycle(new BigDecimal(cycle));
			}
			if (StrKit.isNotBlank(tiems)) {
				wmsRecheckScheme.setTimes(new BigDecimal(tiems));
			}
			schemeService.saveRecheckScheme(wmsRecheckScheme);
			//事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			transactionManager.rollback(transactionStatus);
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("添加成功", "default_module"));
		
	}
	
	
	@PostMapping("/editSchemeData")
	@ResponseBody
	public Object editSchemeData(@RequestBody Map<String, Object> map) {
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String name=StrKit.toString(map.get("name"));
			String tiems=StrKit.toString(map.get("tiems"));
			String cycle=StrKit.toString(map.get("cycle"));
			String memo=StrKit.toString(map.get("memo"));
			int length = StrKit.length(memo);
			if (length > 1500) {
				transactionManager.rollback(transactionStatus);
				return Result.fail("102",ServiceFacade.getMessageSource().getProText("备注长度过长(实际值:%s,最大值: 1500)", "default_module",length));
			}
			String flag=StrKit.toString(map.get("flag"));
			String reCheckId=StrKit.toString(map.get("reCheckId"));
			String[] itemIds=StrKit.toString(map.get("itemIds")).split(",");
			itemIds=Arrays.stream(itemIds)
            .filter(s -> !s.isEmpty())
            .toArray(String[]::new);
			String dataDuth=userPrincipal.getDataAuth();
			boolean count =schemeService.checkEditSchemeName(name,dataDuth,reCheckId);
			if(count) {
				transactionManager.rollback(transactionStatus);
				return Result.fail("101",ServiceFacade.getMessageSource().getProText("库存复检方案名称相同", "default_module"));
			}
			if (!flag.equals("Y")) {
				if (itemIds!=null &&itemIds.length>0) {
					for (int i = 0; i <itemIds.length; i++) {
						// 物料关联复检方案唯一性校验
						int count1 = schemeService.checkEditItemInfo(itemIds[i], reCheckId, dataDuth);
						if (count1 > 0) {
							transactionManager.rollback(transactionStatus);
							return Result.fail("100",ServiceFacade.getMessageSource().getProText("物料已关联其他复检方案！是否覆盖？", "default_module"));
						}
					}
				}
			}
			List<CoItemExtend>  list=schemeService.getCoItemExtendList(reCheckId,dataDuth);
			for (int i = 0; i < list.size(); i++) {
				schemeService.editItemByRecheck(StrKit.toString(list.get(i).getItemId()), null, DateKit.currentTime(), userPrincipal.getUserId(), dataDuth);
			}
			if (itemIds!=null &&itemIds.length>0) {
			for (int i = 0; i < itemIds.length; i++) {	
				//先查物料扩展表数据 是否有 有修改复检id 没有新增物料信息
				int itemCount=schemeService.getCoItemExtendById(itemIds[i],dataDuth);				
				if(itemCount>0) {
					schemeService.editItemByRecheck(itemIds[i], reCheckId, DateKit.currentTime(), userPrincipal.getUserId(), dataDuth);
				}else {
					schemeService.addItemByRecheck(itemIds[i], userPrincipal, reCheckId);
				}
			}
			}
			//修改库存复检方案
			WmsRecheckScheme wmsRecheckScheme=new WmsRecheckScheme();
			wmsRecheckScheme.setId(reCheckId);
			wmsRecheckScheme.setEditTime(DateKit.currentTime());
			wmsRecheckScheme.setEditUser(userPrincipal.getUserId());
			//wmsRecheckScheme.setDataAuth(dataDuth);
			//wmsRecheckScheme.setDeptId(userPrincipal.getDeptId());
			wmsRecheckScheme.setName(name);
			wmsRecheckScheme.setMemo(memo);
			if (StrKit.isNotBlank(cycle)) {
				wmsRecheckScheme.setCycle(new BigDecimal(cycle));
			}
			if (StrKit.isNotBlank(tiems)) {
				wmsRecheckScheme.setTimes(new BigDecimal(tiems));
			}
			schemeService.editRecheckScheme(wmsRecheckScheme);
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("修改失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("修改成功", "default_module"));
		
	}
	
	@PostMapping("/delSchemeData")
	@ResponseBody
	public Object delSchemeData(@RequestBody Map<String, Object> map) {
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String[] reCheckIds=StrKit.toString(map.get("reChekIds")).split(",");
			String flag=StrKit.toString(map.get("flag"));
			for (int i = 0; i < reCheckIds.length; i++) {
			if(!flag.equals("Y")) {
				int count =schemeService.checkItemInfoWithDel(reCheckIds[i]);
					if (count > 0) {
						transactionManager.rollback(transactionStatus);
						return Result.fail("100",ServiceFacade.getMessageSource().getProText("物料已被使用！是否删除？", "default_module"));	
					}
				  }
			    schemeService.delItemByRecheck(null,DateKit.currentTime(),userPrincipal.getUserId(),reCheckIds[i]);
			    WmsRecheckScheme wmsRecheckScheme=new WmsRecheckScheme();
			    wmsRecheckScheme.setId(reCheckIds[i]);
			    wmsRecheckScheme.setEditUser(userPrincipal.getUserId());
			    wmsRecheckScheme.setEditTime(DateKit.currentTime());
			    schemeService.delScheme(wmsRecheckScheme);
			}
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("删除失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("删除成功", "default_module"));		
	}

}
