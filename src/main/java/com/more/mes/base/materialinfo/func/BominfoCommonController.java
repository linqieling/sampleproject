package com.more.mes.base.materialinfo.func;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.buss.db.materialinfo.CoBom;
import com.more.buss.db.substitute.CoItemReplace;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.materialinfo.BussMaterialInfo;
import com.more.mes.base.materialinfo.vo.CoBomDetailVo;
import com.more.mes.base.materialinfo.vo.CoBomVo;

/**
 * 
 * @ClassName: BominfoCommonController
 * @Description: 产品bom通用接口类
 * @author wangxiang
 * @date 2022-11-28 15:33:13
 */
@RestController
@RequestMapping("/webmvc/api/material/bom")
public class BominfoCommonController {

	/**
	 * 
	 * @MethodName: queryBomListByItem
	 * @Description: 根据主键获取产品BOM
	 * @author wangxiang
	 * @param bomId
	 * @return CoBomVo
	 * @date 2022-11-29 17:29:02
	 */
	@GetMapping("/bominfo/{bomId}")
	@ResponseBody
	public CoBomVo queryBomListByItem(@PathVariable("bomId") String bomId) {

		BussMaterialInfo buss = new BussMaterialInfo();

		CoBomVo bom = buss.queryBomById(bomId);

		return bom;
	}

	/**
	 * 
	 * @MethodName: queryBomVerListByItem
	 * @Description: 根据物料ID获取产品BOM信息
	 * @author wangxiang
	 * @param itemCodeId
	 * @return List<CoBom>
	 * @date 2022-11-29 17:29:19
	 */
	@GetMapping("/bomVer/{itemCodeId}")
	@ResponseBody
	public List<CoBom> queryBomVerListByItem(@PathVariable("itemCodeId") String itemCodeId) {

		BussMaterialInfo buss = new BussMaterialInfo();

		List<CoBom> bom = buss.queryBomVerByItemCodeId(itemCodeId);

		return bom;
	}

	/**
	 * 
	 * @MethodName: doInsertBom
	 * @Description: 新增产品BOM
	 * @author wangxiang
	 * @param bom
	 * @return Object
	 * @date 2022-11-29 17:32:32
	 */
	@PutMapping("/doInsertBom")
	@ResponseBody
	public Object doInsertBom(@RequestBody CoBomVo bom) {
		// 数据库事务
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		BussMaterialInfo buss = new BussMaterialInfo();
		// 判断下是否存在相同的版本号
		int count = buss.isExistBomVer(bom.getItemCodeId(), bom.getModelVer(), userPrincipal.getDataAuth());
		if (count > 0) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("注：已存在此版本的产品料号", "default_module"));
		}
		try {
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();
			// 新增bom信息
			CoBom b = new CoBom();
			b.setId(IdKit.fastSimpleUUID());
			b.setDataAuth(userPrincipal.getDataAuth());
			b.setDeptId(userPrincipal.getDeptId());
			b.setCreateUser(userPrincipal.getUserId());
			b.setCreateTime(DateKit.currentTime());
			b.setItemCodeId(bom.getItemCodeId());
			b.setModelVer(bom.getModelVer());
			b.setIsValid(bom.getIsValid());
			b.setMemo(bom.getMemo());
			b.setEditTime(DateKit.currentTime());
			b.setEditUser(userPrincipal.getUserId());
			buss.insertBomInfo(b);
			// 新增的明细
			List<CoBomDetailVo> detailList = bom.getDetailList();
			for (int i = 0; i < detailList.size(); i++) {
				CoBomDetailVo detail = detailList.get(i);
				// 产品料号与主料号不能相同
				if (detail.getItemCodeId().equals(bom.getItemCodeId())) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("产品料号与主料号不能相同", "default_module"));
				}
				detail.setId(IdKit.fastSimpleUUID());
				detail.setDataAuth(userPrincipal.getDataAuth());
				detail.setDeptId(userPrincipal.getDeptId());
				detail.setCreateUser(userPrincipal.getUserId());
				detail.setCreateTime(DateKit.currentTime());
				detail.setBomId(b.getId());
				// 新增可替代料配置
				List<String> itemReplace = detail.getItemReplace();
				if (itemReplace != null) {
					for (int j = 0; j < itemReplace.size(); j++) {
						// 代替料与主料号不能相同
						if (detail.getItemCodeId().equals(itemReplace.get(j))) {
							throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
									ServiceFacade.getMessageSource().getProText("替代料与主料号不能相同", "default_module"));
						}
						CoItemReplace replace = new CoItemReplace();
						replace.setId(IdKit.fastSimpleUUID());
						replace.setDataAuth(userPrincipal.getDataAuth());
						replace.setDeptId(userPrincipal.getDeptId());
						replace.setCreateUser(userPrincipal.getUserId());
						replace.setCreateTime(DateKit.currentTime());
						replace.setBomDetailId(detail.getId());
						replace.setModelCodeId(b.getId());
						replace.setModelVer(b.getModelVer());
						replace.setMainItemId(detail.getItemCodeId());
						replace.setReplaceItemId(itemReplace.get(j));

						replace.setReplaceType("2");
						replace.setIsValid(b.getIsValid());
						buss.insertItemRepalace(replace);
					}
				}
				buss.insertBomDetail(detail);
			}
			// 事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("新增成功", "default_module"));
	}

	/**
	 * 
	 * @MethodName: doUpdateBom
	 * @Description: 更新产品BOM
	 * @author wangxiang
	 * @param bom
	 * @return Object
	 * @date 2022-11-29 17:32:32
	 */
	@PutMapping("/doUpdateBom")
	@ResponseBody
	public Object doUpdateBom(@RequestBody CoBomVo bom) {
		// 数据库事务
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		BussMaterialInfo buss = new BussMaterialInfo();
		CoBom b = buss.queryBomByPk(bom.getId());
		if (b == null) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("获取产品信息失败", "default_module"));
		}
		// 判断下是否存在相同的版本号
		int count = buss.isExistBomVerById(bom.getItemCodeId(), bom.getModelVer(), userPrincipal.getDataAuth(),bom.getId());
		if (count > 0) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("注：已存在此版本的产品料号", "default_module"));
		}
		try {
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();
			// 更新bom信息
			b.setItemCodeId(bom.getItemCodeId());
			b.setModelVer(bom.getModelVer());
			b.setIsValid(bom.getIsValid());
			b.setMemo(bom.getMemo());
			b.setEditTime(DateKit.currentTime());
			b.setEditUser(userPrincipal.getUserId());
			buss.updateBomInfo(b);
			// 删除旧的明细列表
			buss.delBomDetailByBomId(b.getId());
			// 删除旧的可代替料设置
			buss.delItemRepalaceByBomId(b.getId());
			// 更新新的明细
			List<CoBomDetailVo> detailList = bom.getDetailList();
			for (int i = 0; i < detailList.size(); i++) {
				CoBomDetailVo detail = detailList.get(i);
				detail.setId(IdKit.fastSimpleUUID());
				detail.setDataAuth(userPrincipal.getDataAuth());
				detail.setDeptId(userPrincipal.getDeptId());
				detail.setCreateUser(userPrincipal.getUserId());
				detail.setCreateTime(DateKit.currentTime());
				detail.setBomId(bom.getId());
				// 可代替料配置
				List<String> itemReplace = detail.getItemReplace();
				if (itemReplace != null) {
					for (int j = 0; j < itemReplace.size(); j++) {
						CoItemReplace repalace = new CoItemReplace();
						repalace.setId(IdKit.fastSimpleUUID());
						repalace.setDataAuth(bom.getDataAuth());
						repalace.setDeptId(userPrincipal.getDeptId());
						repalace.setCreateUser(userPrincipal.getUserId());
						repalace.setCreateTime(DateKit.currentTime());
						repalace.setModelCodeId(b.getId());
						repalace.setModelVer(b.getModelVer());
						repalace.setMainItemId(detail.getItemCodeId());
						repalace.setReplaceItemId(itemReplace.get(j));
						repalace.setBomDetailId(detail.getId());
						repalace.setReplaceType("2");
						repalace.setIsValid(b.getIsValid());
						buss.insertItemRepalace(repalace);
					}
				}
				buss.insertBomDetail(detail);
			}
			// 事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("修改成功", "default_module"));
	}

}
