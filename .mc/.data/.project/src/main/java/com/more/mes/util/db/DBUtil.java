package com.more.mes.util.db;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.api.user.UserDetailService;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.ListKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.role.model.RoleInfo;
import com.more.fw.sdk.user.model.UserInfo;
import com.more.mes.base.common.vo.SyDeptVo;
import com.more.mes.util.log.TableOperateLoger;

/**
 * @Description: 基础信息DB操作通用工具方法
 * @version 1.0
 * @author hqj
 * @date 2022年8月18日 上午10:17:09
 */
public class DBUtil {
	private static final Logger LOGGER = LoggerFactory.getLogger(DBUtil.class);

	/**
	 * @Description: 通用修改逻辑删除标识字段（当前仅支持逻辑删除标识字段值为Y/N的情况）
	 * @Param: fieldName 逻辑删除标识字段名
	 * @Param: BaseDomain 当前类对象
	 * @Author: hqj
	 * @ChangeLog: 2022-8-18 hqj 创建方法
	 */
	public static void logicalDelete(BaseDomain ci, String fieldName) throws Exception {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String sql = "UPDATE " + ci.getClass().getAnnotation(Table.class).value() + " SET " + fieldName
				+ " = 'Y' WHERE ID =?";
		daoSupport.executeSQL(sql, ci.getId());
	}

	/**
	 * @Description: 通用新增 和 添加日志
	 * @Param: UserPrincipal 当前用户对象
	 * @Param: BaseDomain 当前类对象
	 * @Author: wzy
	 * @ChangeLog: 2022-8-19 wzy 创建方法
	 */
	public static BaseDomain saveAndLog(UserPrincipal userPrincipal, BaseDomain ci) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		return saveAndLog(userPrincipal, "1", "1", ci);
	}

	/**
	 * @Description: 通用新增 和 添加日志
	 * @Param: UserPrincipal 当前用户对象
	 * @Param: BaseDomain 当前类对象
	 * @Param: opType 操作类型
	 * @Param: sourceType 操作来源
	 * @Author: wzy
	 * @ChangeLog: 2022-8-19 wzy 创建方法
	 */
	public static BaseDomain saveAndLog(UserPrincipal userPrincipal, String opType, String sourceType, BaseDomain ci) {
		// TODO Auto-generated method stub
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		return saveAndLog(userPrincipal.getDataAuth(), userPrincipal.getUserId(),
				userPrincipal.getUserDetails().getName(), opType, StrKit.isEmpty(sourceType) ? "1" : sourceType, ci);
	}

	/**
	 * @Description: 通用新增 和 添加日志
	 * @Param: dataAuth 组织机构
	 * @Param: userId 用户id
	 * @Param: userName 用户名称
	 * @Param: opType 操作类型
	 * @Param: sourceType 操作来源
	 * @return: BaseDomain 返回新增的数据 --- 有主子表关系时，需要用到
	 * @Author: wzy
	 * @ChangeLog: 2022-8-19 wzy 创建方法
	 */
	public static BaseDomain saveAndLog(String dataAuth, String userId, String userName, String opType,
			String sourceType, BaseDomain ci) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		BaseDomain insert;
		try {
			insert = daoSupport.insert(ci);
			String id = insert.getId();
			String json = JsonKit.toJson(insert);
			TableOperateLoger.SaveTablerOperateLog(insert.getClass().getAnnotation(Table.class).value(), dataAuth,
					userId, userName, opType, json, DBUtil.class.toString(), id, sourceType);
		} catch (Exception e) {
			// TODO: handle exception
			LOGGER.error("saveAndLog func exception:" + e.toString());
			e.printStackTrace();
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("新增信息失败", "default_module"));
		}
		return insert;
	}

	/**
	 * @Description:根据编码查询数据字典的数据
	 * @Param: dictCode 数据字典编码
	 * @Return: poList 数据字典数据
	 * @Author: wzy
	 * @ChangeLog: 2020-3-5 wzy 创建方法
	 */
	public static List<Map<String, Object>> getDictVal(String dictCode, Object code) {

		return getDictVal(dictCode, new Object[] { code });
	}

	/**
	 * @Description:根据编码查询数据字典的数据
	 * @Param: dictCode 数据字典编码
	 * @Return: poList 数据字典数据
	 * @Author: wzy
	 * @ChangeLog: 2020-3-5 wzy 创建方法
	 */
	public static List<Map<String, Object>> getDictVal(String dictCode, Object code[]) {

		String dictValSql = "SELECT T.CODE,T.VALUE VAL FROM SY_DICT_VAL T WHERE T.DICT_CODE=:dictCode ";
		List<Map<String, Object>> poList;
		Map<String, Object> map = new HashMap<String, Object>();
		map.put("dictCode", dictCode);
		if (null != code && code.length > 0) {
			if (code.length > 1) {
				dictValSql += " AND CODE IN ('" + StringUtils.join(code, "','") + "') ORDER BY T.DISP_INDX ";
			} else {
				if (StrKit.isNotBlank(code[0])) {
					dictValSql += " AND CODE=:CODE ORDER BY T.DISP_INDX";
					map.put("CODE", code[0]);
				} else {
					dictValSql += " ORDER BY T.DISP_INDX";
				}
			}

		} else {
			dictValSql += " ORDER BY T.DISP_INDX";

		}
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		poList = daoSupport.queryForMapList(dictValSql, map);
		poList = ServiceFacade.getDaoSupport().convertMapKey(poList, MapKeyCaseType.UPPER);
		return poList;
	}

	/**
	 * @Description:获取添加基础数据组织机构信息的所有组织机构id
	 * @Param:
	 * @Return: resList：获取所有组织机构id
	 * @Author: wzy
	 * @ChangeLog: 2020-06-17 wzy 创建方法
	 */
	public static List<SyDeptVo> getBaseDataAuth() {
		String sql = " SELECT T.ID  " + "	FROM SY_DEPT T " + "  WHERE T.IS_AUTH='1' ";
		return ServiceFacade.getDaoSupport().queryForBeanList(sql, SyDeptVo.class);

	}

	/**
	 * @Description:获取ERP接口的默认信息用户
	 * @Param: dataAuth 组织机构
	 * @Param: deptId 部门id
	 * @Return: 用户id
	 * @Author: wzy
	 * @ChangeLog: 2022-11-23 wzy 创建方法
	 */
	public static String getErpUser(String dataAuth, String deptId) {
		return selectUserInfo("erpAdmin", "erpAdmin", dataAuth, deptId);
	}

	/**
	 * @Description:获取接口的默认信息用户
	 * @Param: loginName 登录名
	 * @Param: name 名称
	 * @Param: dataAuth 组织机构
	 * @Param: deptId 部门id
	 * @Return: 用户id
	 * @Author: wzy
	 * @ChangeLog: 2022-11-23 wzy 创建方法
	 */
	public static String selectUserInfo(String loginName, String name, String dataAuth, String deptId) {
		Map<String, Object> userMap = checkEmpInfo(loginName, "");
		String userId = "";
		if (null != userMap && userMap.size() > 0) {
			userId = StrKit.toString(userMap.get("ID"));
		}
		if (StrKit.isBlank(userId)) {
			userId = insertUserInfo(dataAuth, deptId, loginName, name);
		}
		return userId;
	}

	/**
	 * @Description:用户信息校验
	 * @Return: 参数配置信息
	 * @Param: loginName 用户登录名
	 * @Param: userId 用户id
	 * @Author: wzy
	 * @ChangeLog: 2022-11-10 wzy 创建方法
	 */
	public static Map<String, Object> checkEmpInfo(String loginName, String userId) {
		List<Object> whereList = new ArrayList<Object>();
		String sql = " SELECT ID FROM SY_USER WHERE 1=1  ";
		if (StrKit.isNotBlank(loginName)) {
			sql += " AND LOGIN_NAME = ? ";
			whereList.add(loginName);
		}
		if (StrKit.isNotBlank(userId)) {
			sql += " AND USER_ID = ? ";
			whereList.add(userId);
		}
		return ServiceFacade.getDaoSupport().queryForMap(sql, whereList.toArray());
	}

	/**
	 * @Description:用户信息新增
	 * @Param: loginName 登录名
	 * @Param: name 名称
	 * @Param: masterOrgId 组织机构
	 * @Param: masterDeptId 部门id
	 * @Return: 返回用户id
	 * @Param: loginName 用户登录名
	 * @Author: wzy
	 * @ChangeLog: 2022-11-23 wzy 创建方法
	 */
	public static String insertUserInfo(String masterOrgId, String masterDeptId, String loginName, String name) {
		// 使用ServiceFacade门面获取到UserDetailService服务
		// 也可以通过Context上下文中获取此对象
		UserDetailService userService = ServiceFacade.getUserDetailService();
		// 用户所属的主机构id （这里示例用户所属主机构为默认组织机构）
		// String masterOrgId = "FA174AFF136D496A87B65443D22357E3";
		// 用户所属的主机构下的所属部门id （这里示例用户所属部门为： 默认组织机构下的研发中心）
		// String masterDeptId = "34597d2a85ad49719093d1a97ff2f58e";

		List<RoleInfo> roleInfoList = getRoleInfo(masterOrgId);
		// 用户拥有的角色列表 （这里示例用户拥有角色： "演示专用" 角色）
		List<String> roleList = ListKit.of(roleInfoList.get(0).getId());

		UserInfo userInfo = new UserInfo();
		// 设置员工的登录账号
		userInfo.setLoginName(loginName);
		// 创建用户时，配置密码无效，平台将根据平台参数中配置的默认密码来初始化新账号的密码
		// 更新用户时，允许设置密码
		// userInfo.setPw("3221uyt");
		// 设置员工的姓名
		userInfo.setName(name);
		// 设置员工所属主机构
		userInfo.setDataAuth(masterOrgId);
		// 设置员工所属主部门（此部门必须为主机构下的部门）
		userInfo.setDeptId(masterDeptId);
		// 设置员工状态，可选值：UserInfo.STATUS_ENABLED / UserInfo.STATUS_DISABLED
		userInfo.setEnable(UserInfo.STATUS_ENABLED);
		// 用户分类，可选值：UserInfo.USER_TYPE_INTERNAL / UserInfo.USER_TYPE_EXTERNAL
		userInfo.setUserType(UserInfo.USER_TYPE_INTERNAL);
		// 用户的登录类型（操作员/开发者），操作员不允许登录到开发后台。对于二次开发来说，基本绝大部分业务场景都是设置为操作员
		// UserInfo.LOGIN_TYPE_OPERATOR / UserInfo.LOGIN_TYPE_DEVELOPER
		userInfo.setLoginType(UserInfo.LOGIN_TYPE_OPERATOR);
		// 设置用户有权限的组织机构列表id （此列表中必须包含用户所属的主机构id）
		userInfo.setDataAuthList(ListKit.of(masterOrgId));
		// 设置用户在对应组织机构下的任职部门（用户在每个组织机构下都需要有对应的任职部门， 此列表中必须包含用户所属的主机构下的所属部门id）
		userInfo.setBelongDeptIdList(ListKit.of(masterDeptId));
		// 设置用户拥有的角色列表
		userInfo.setRoleList(roleList);
		return userService.saveUser(userInfo);
	}

	/**
	 * @Description:获取组织机构底下的用户角色
	 * @Return: 返回用户id
	 * @Param: dataAuth 组织机构
	 * @Author: wzy
	 * @ChangeLog: 2022-11-28 wzy 创建方法
	 */
	public static List<RoleInfo> getRoleInfo(String dataAuth) {
		String sql = " SELECT * FROM SY_ROLE WHERE DATA_AUTH = ? ";
		return ServiceFacade.getDaoSupport().queryForBeanList(sql, new Object[] { dataAuth }, RoleInfo.class);
	}

	/**
	 * @Description:获取参数配置信息
	 * @Param:
	 * @Return: queryList：获取参数配置信息
	 * @Author: wzy
	 * @ChangeLog: 2022-11-4 wzy 创建方法
	 */
	public static List<SysParameterIni> getParameterList(String vrClass, String dataAuth) {
		// TODO Auto-generated method stub

		return getParameterList(vrClass, dataAuth, null);
	}

	/**
	 * @Description:获取参数配置信息
	 * @Param:vrClass 编码
	 * @Param:dataAuth 组织机构
	 * @Param:vrValue 值
	 * @Return: 参数配置信息
	 * @Author: wzy
	 * @ChangeLog: 2022-11-10 wzy 创建方法
	 */
	public static List<SysParameterIni> getParameterList(String vrClass, String dataAuth, String vrValue) {
		String sql = "SELECT VR_VALUE,DATA_AUTH FROM T_SYS_PARAMETER_INI WHERE 1=1  ";
		Map<String, Object> map = new HashMap<String, Object>();
		if (StringUtils.isNotBlank(vrClass)) {
			sql += " AND VR_CLASS=:vrClass ";
			map.put("vrClass", vrClass);
		}
		if (StringUtils.isNotBlank(dataAuth)) {
			sql += " AND DATA_AUTH=:dataAuth ";
			map.put("dataAuth", dataAuth);
		}
		if (StringUtils.isNotBlank(vrValue)) {
			sql += " AND VR_VALUE=:vrValue ";
			map.put("vrValue", vrValue);
		}
		return ServiceFacade.getDaoSupport().queryForBeanList(sql, map, SysParameterIni.class);
	}

}
