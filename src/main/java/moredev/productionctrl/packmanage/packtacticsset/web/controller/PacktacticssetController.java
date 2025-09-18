package moredev.productionctrl.packmanage.packtacticsset.web.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.common.cls.command.HumpTurnUtil;
import moredev.productionctrl.packmanage.packoperation.model.entity.PackContainerInfo;
import moredev.productionctrl.packmanage.packtacticsset.dao.PackTacticsDao;
import moredev.productionctrl.packmanage.packtacticsset.model.entity.PackTacticsConnectInfo;
import moredev.productionctrl.packmanage.packtacticsset.model.form.TacticsConnectForm;
import moredev.productionctrl.packmanage.packtacticsset.model.vo.PackTacticsConnectInfoVo;
import moredev.productionctrl.packmanage.packtacticsset.model.vo.PacktacticsInfoVo;

/**
 * 
 * @ClassName: PacktacticssetController
 * @Description: 包装策略设置MVC接口
 * @author wangxiang
 * @date 2023-02-20 11:44:45
 */

@RestController
@RequestMapping("/webmvc/api/packmanage/packtacticsset")
public class PacktacticssetController {

	/**
	 * 
	 * @MethodName: queryPoInfo
	 * @Description: 获取包装策略信息
	 * @author wangxiang
	 * @param id
	 * @return PacktacticsInfoVo
	 * @date 2023-02-20 16:32:11
	 */
	@PostMapping("/info")
	@ResponseBody
	public PacktacticsInfoVo queryPoInfo(@RequestBody TacticsConnectForm form) {

		return PackTacticsDao.queryPacktacticssetById(form.getTacticsId(), form.getType());
	}

	/**
	 * 
	 * @MethodName: off
	 * @Description: 停用
	 * @author wangxiang
	 * @param id
	 * @return Object
	 * @date 2023-02-22 15:06:35
	 */
	@PutMapping("/off/{id}")
	@ResponseBody
	public Object off(@PathVariable("id") String id) {
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			// 停用
			PackTacticsDao.updateStatus(id, "N");
			// 事务提交
			transactionManager.commit(transactionStatus);
			return Result.success(ServiceFacade.getMessageSource().getProText("操作成功", "default_module"));
		} catch (Exception e) { // 事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("回传失败", "default_module"));
		}

	}

	/**
	 * 
	 * @MethodName: on
	 * @Description: 启用
	 * @author wangxiang
	 * @param id
	 * @return Object
	 * @date 2023-02-22 15:06:35
	 */
	@PutMapping("/on/{id}")
	@ResponseBody
	public Object on(@PathVariable("id") String id) {
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			// 停用
			PackTacticsDao.updateStatus(id, "Y");
			// 事务提交
			transactionManager.commit(transactionStatus);
			return Result.success(ServiceFacade.getMessageSource().getProText("启用成功", "default_module"));
 
		} catch (Exception e) { // 事务回滚
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("回传失败", "default_module"));
		}

	}

	/**
	 * 
	 * @MethodName: GetPackConnectIdSame
	 * @Description: 获取关联表id是否重复
	 * @author wangxiang
	 * @return Object
	 * @date 2023-02-20 16:36:21
	 */
	@PostMapping("/connect")
	@ResponseBody
	public Object getPackConnectIdSame(@RequestBody TacticsConnectForm form) {
		// 权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		// 关系返回集
		List<PackTacticsConnectInfoVo> resList = new ArrayList<PackTacticsConnectInfoVo>();
		// 类型
		String type = form.getType();
		// 包装策略设置id
		String tacticsId = form.getTacticsId();
		// 关联客户
		if ("1".equals(type)) {
			List<String> cusIds = form.getCustIds();
			for (int i = 0; i < cusIds.size(); i++) {
				// 查询当前客户其他包装策略设置关联关系
				PackTacticsConnectInfoVo connect = PackTacticsDao.queryConnectByCustIdOutWithTacticsId(cusIds.get(i),
						tacticsId);
				if (connect != null) {
					resList.add(connect);
				}
			}
			// 关联产品
		} else if ("2".equals(type)) {
			List<String> modelCodeIds = form.getModelCodeIds();
			for (int i = 0; i < modelCodeIds.size(); i++) {
				// 查询当前客户其他包装策略设置关联关系
				PackTacticsConnectInfoVo connect = PackTacticsDao.queryConnectByModelCodeIdOutWithTacticsId(
						modelCodeIds.get(i), tacticsId, userPrincipal.getDataAuth());
				if (connect != null) {
					resList.add(connect);
				}
			}
			// 关联工单
		} else if ("3".equals(type)) {
			List<String> projectIds = form.getProjectIds();
			for (int i = 0; i < projectIds.size(); i++) {
				// 查询当前客户其他包装策略设置关联关系
				PackTacticsConnectInfoVo connect = PackTacticsDao
						.queryConnectByProjectOutWithTacticsId(projectIds.get(i), tacticsId);
				if (connect != null) {
					resList.add(connect);
				}
			}
		} else if ("4".equals(type)) {
			List<String> cusIds = form.getCustIds();
			List<String> modelCodeIds = form.getModelCodeIds();
			for (int i = 0; i < cusIds.size(); i++) {
				// 查询当前客户其他包装策略设置关联关系
				PackTacticsConnectInfoVo connect = PackTacticsDao.queryConnectByCustIdAndModelCodeIdOutWithTacticsId(
						cusIds.get(i), modelCodeIds.get(i), tacticsId);
				if (connect != null) {
					resList.add(connect);
				}
			}
		} else if ("5".equals(type)) {
			List<String> itemModels = form.getItemModels();
			for (int i = 0; i < itemModels.size(); i++) {
				// 查询当前机型其他包装策略设置关联关系
				PackTacticsConnectInfoVo connect = PackTacticsDao.queryConnectByItemModelOutWithTacticsId(
						itemModels.get(i), userPrincipal.getDataAuth(), tacticsId);
				if (connect != null) {
					resList.add(connect);
				}
			}
		}
		return Result.success(resList);
	}

	/**
	 * 
	 * @MethodName: savePackConnect
	 * @Description: 更新关联关系
	 * @author wangxiang
	 * @param form
	 * @return Object
	 * @date 2023-02-20 19:05:16
	 */
	@PostMapping("/editconnect")
	@ResponseBody
	public Object editPackConnect(@RequestBody TacticsConnectForm form) {
		// 权限
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String type = form.getType();
		// 包装策略设置id
		String tacticsId = form.getTacticsId();
		// 事务管理器
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction();
			// 删除旧关联
			PackTacticsDao.delConnectInfoByIdAndType(tacticsId, type);
			// 新增关系集合
			List<PackTacticsConnectInfo> dataList = new ArrayList<PackTacticsConnectInfo>();
			// 关联客户
			if ("1".equals(type)) {
				List<String> custIds = form.getCustIds();
				for (int i = 0; i < custIds.size(); i++) {
					// 保存新的关联关系
					PackTacticsConnectInfo info = new PackTacticsConnectInfo();
					info.setId(IdKit.fastSimpleUUID());
					info.setDataAuth(userPrincipal.getDataAuth());
					info.setDeptId(userPrincipal.getDeptId());
					info.setCreateTime(DateKit.currentTime());
					info.setCreateUser(userPrincipal.getUserId());
					// 类型
					info.setSettingType(type);
					// 包装策略设置id
					info.setTacticsId(tacticsId);
					info.setCustId(custIds.get(i));
					// 解除客户与其他策略的关联关系
					PackTacticsDao.delConnectInfoByCustId(custIds.get(i));
					dataList.add(info);
				}
			} else if ("2".equals(type)) {
				List<String> modelCodeIds = form.getModelCodeIds();
				for (int i = 0; i < modelCodeIds.size(); i++) {
					// 保存新的关联关系
					PackTacticsConnectInfo info = new PackTacticsConnectInfo();
					info.setId(IdKit.fastSimpleUUID());
					info.setDataAuth(userPrincipal.getDataAuth());
					info.setDeptId(userPrincipal.getDeptId());
					info.setCreateTime(DateKit.currentTime());
					info.setCreateUser(userPrincipal.getUserId());
					// 类型
					info.setSettingType(type);
					// 包装策略设置id
					info.setTacticsId(tacticsId);
					info.setModelCodeId(modelCodeIds.get(i));
					// 解除产品与其他策略的关联关系
					PackTacticsDao.delConnectInfoByModelCodeId(modelCodeIds.get(i));
					dataList.add(info);
				}
			} else if ("3".equals(type)) {
				List<String> projectIds = form.getProjectIds();
				for (int i = 0; i < projectIds.size(); i++) {
					// 保存新的关联关系
					PackTacticsConnectInfo info = new PackTacticsConnectInfo();
					info.setId(IdKit.fastSimpleUUID());
					info.setDataAuth(userPrincipal.getDataAuth());
					info.setDeptId(userPrincipal.getDeptId());
					info.setCreateTime(DateKit.currentTime());
					info.setCreateUser(userPrincipal.getUserId());
					// 类型
					info.setSettingType(type);
					// 包装策略设置id
					info.setTacticsId(tacticsId);
					info.setProjectId(projectIds.get(i));
					// 解除工单与其他策略的关联关系
					PackTacticsDao.delConnectInfoByProjectId(projectIds.get(i));
					dataList.add(info);
				}
			} else if ("4".equals(type)) {
				List<String> custIds = form.getCustIds();
				List<String> modelCodeIds = form.getModelCodeIds();
				for (int i = 0; i < custIds.size(); i++) {
					// 保存新的关联关系
					PackTacticsConnectInfo info = new PackTacticsConnectInfo();
					info.setId(IdKit.fastSimpleUUID());
					info.setDataAuth(userPrincipal.getDataAuth());
					info.setDeptId(userPrincipal.getDeptId());
					info.setCreateTime(DateKit.currentTime());
					info.setCreateUser(userPrincipal.getUserId());
					// 类型
					info.setSettingType(type);
					// 包装策略设置id
					info.setTacticsId(tacticsId);
					info.setCustId(custIds.get(i));
					info.setModelCodeId(modelCodeIds.get(i));
					// 解除工单与其他策略的关联关系
					PackTacticsDao.delConnectInfoByCustIdAndModelCodeId(custIds.get(i), modelCodeIds.get(i));
					dataList.add(info);
				}
			} else {
				List<String> itemModels = form.getItemModels();
				for (int i = 0; i < itemModels.size(); i++) {
					// 保存新的关联关系
					PackTacticsConnectInfo info = new PackTacticsConnectInfo();
					info.setId(IdKit.fastSimpleUUID());
					info.setDataAuth(userPrincipal.getDataAuth());
					info.setDeptId(userPrincipal.getDeptId());
					info.setCreateTime(DateKit.currentTime());
					info.setCreateUser(userPrincipal.getUserId());
					// 类型
					info.setSettingType(type);
					// 包装策略设置id
					info.setTacticsId(tacticsId);
					info.setItemModel(itemModels.get(i));
					// 解除工单与其他策略的关联关系
					PackTacticsDao.delConnectInfoByItemModel(itemModels.get(i), userPrincipal.getDataAuth());
					dataList.add(info);
				}

			}
			// 保存新的关联关系
			PackTacticsDao.saveConnectInfo(dataList);
			transactionManager.commit(status);
		} catch (RuntimeException e) {
			transactionManager.rollback(status);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("保存成功", "default_module"));
	}

	/**
	 * @Description: 根据输入的SN查找 最顶级节点的SN
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年8月2日
	 */
	@PostMapping("/getPackWorkParentSn")
	@ResponseBody
	public Object getPackWorkParentSn(@RequestBody Map<String, Object> map) {
		String workStationsn = StrKit.toString(map.get("workStationsn"));
		String modelCodeId = StrKit.toString(map.get("modelCodeId"));
		String containerSn = StrKit.toString(map.get("containerSn"));
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		PackContainerInfo packContainerInfo = PackTacticsDao.getChildPackContainerInfoByWorkStationsnAndModelCodeId(
				workStationsn, modelCodeId, dataAuth, containerSn);
		List<PackContainerInfo> packContainerInfoList = PackTacticsDao
				.getPackContainerInfoByWorkStationsnAndModelCodeId(workStationsn, modelCodeId, dataAuth);
		PackContainerInfo maximumParent = getMaximumParent(packContainerInfoList, packContainerInfo);
		return Result.success(maximumParent);
	}

	public static PackContainerInfo getMaximumParent(List<PackContainerInfo> deptAll, PackContainerInfo deptChild) {
		PackContainerInfo packContainerInfo = null;
		String parentId = deptChild.getParentSn();
		if (StrKit.isBlank(parentId)) {
			packContainerInfo = deptChild;
		} else {
			List<PackContainerInfo> parent = deptAll.stream().filter(item -> item.getContainerSn().equals(parentId))
					.collect(Collectors.toList());
			PackContainerInfo maximumParent = getMaximumParent(deptAll, parent.get(0));
			packContainerInfo = maximumParent;
		}
		return packContainerInfo;
	}

	@PostMapping("/getPackLevelByAreaSnAndMoNumber")
	@ResponseBody
	public Object getPackLevelByAreaSnAndMoNumber(@RequestBody Map<String, Object> map) {
		List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
		try {
			String workStationId = StrKit.toString(map.get("workStationId"));
			String moNumber = StrKit.toString(map.get("moNumber"));
			String sql = "SELECT T.GROUP_CODE, T.PACK_LEVEL, T2.MO_NUMBER\r\n" +
					"  FROM T_CO_TECHNICS_ROUTE_GROUP T\r\n" +
					"  LEFT JOIN T_CO_AREA T1\r\n" +
					"    ON T1.GROUP_CODE = T.GROUP_CODE\r\n" +
					"   AND T1.DATA_AUTH = T.DATA_AUTH\r\n" +
					"  LEFT JOIN t_pm_mo_base T2\r\n" +
					"    ON T.TECH_ID = T2.TECH_ID\r\n" +
					" WHERE T1.ID = ? \r\n" +
					"   AND T2.MO_NUMBER = ?";

			list = ServiceFacade.getDaoSupport().queryForMapList(sql, workStationId, moNumber);
			return Result.success(HumpTurnUtil.toListCamelCase(list));
		} catch (Exception e) {
			// TODO: handle exception
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(), null);
		}

	}

}
