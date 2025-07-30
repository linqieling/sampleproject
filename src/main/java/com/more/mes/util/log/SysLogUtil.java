package com.more.mes.util.log;

import java.lang.reflect.Field;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.buss.db.syslog.SysOperationLog;
import com.more.buss.db.syslog.SysOperationLogDetail;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.model.dto.dynamic.DeleteFormDomain;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.dict.DictSource;
import com.more.fw.api.dict.model.DictData;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

/**
 * @Description:系统日志操作工具类
 * @version 1.0
 * @author hqj
 * @date 2022年8月25日 下午4:44:53
 */
public class SysLogUtil {
	private static final String MODULE_CODE = "base_info"; // 模块编码
	private static final String DICT_CODE="OP_TYPE"; // 操作类型 字典编码
	private static final Logger LOGGER = LoggerFactory.getLogger(SysLogUtil.class);
	
	/**
	 * 
	 * @Description:保存操作操作日志保存
	 * @author hqj
	 * @date 2022年8月31日 下午5:09:49
	 * @param domainList    InsertFormDomain 对象的数组
	 * @param userPrincipal 用户令牌
	 * @param funcName
	 * @param sourceCode
	 */
	public static void saveSysInsertOperateLog(List<InsertFormDomain> domainList, OpenRequestContext context,
			String funcName, String sourceCode) {
		saveSysInsertOperateLog(domainList, context, funcName, sourceCode, "");
	}

	public static void saveSysInsertOperateLog(List<InsertFormDomain> domainList, OpenRequestContext context,
			String funcName, String sourceCode, String memo) {
		UserPrincipal userPrincipal = context.getUserPrincipal();
		saveSysInsertOperateLog(domainList, userPrincipal, funcName, sourceCode, memo);
	}

	public static void saveSysInsertOperateLog(List<InsertFormDomain> domainList ,UserPrincipal userPrincipal,String funcName,String sourceCode) {
		saveSysInsertOperateLog(domainList ,userPrincipal,funcName,sourceCode,"");
	}
	
	
	
	public static void saveSysInsertOperateLog(List<InsertFormDomain> domainList ,UserPrincipal userPrincipal,String funcName,String sourceCode,String memo) {
		for (int i = 0; i < domainList.size(); i++) {
			InsertFormDomain insertFormDomain = domainList.get(i);
			BaseDomain domain = insertFormDomain.getDomain();
			String id = checkAndGetDomainId(domain);
			SaveSysOperateLog(domain, userPrincipal, funcName, "1", sourceCode,memo);
			List<InsertFormDomain> children = (List<InsertFormDomain>) insertFormDomain.getChildren();
			if(null != children && children.size() >0 ) {
				saveSysInsertOperateLog(children ,userPrincipal,funcName,sourceCode,memo);
			}
		}
	}

	/**
	 * 
	 * @Description:更新操作操作日志保存
	 * @author hqj
	 * @date 2022年8月31日 下午7:20:05
	 * @param domainList
	 * @param context
	 * @param funcName
	 * @param sourceCode
	 */
	public static void saveSysUpdateOperateLog(List<UpdateFormDomain> domainList ,OpenRequestContext context,String funcName,String sourceCode) {
		saveSysUpdateOperateLog(domainList, context, funcName, sourceCode,"");
	}
	
	public static void saveSysUpdateOperateLog(List<UpdateFormDomain> domainList ,OpenRequestContext context,String funcName,String sourceCode,String memo) {
		UserPrincipal userPrincipal = context.getUserPrincipal();
		saveSysUpdateOperateLog(domainList, userPrincipal, funcName, sourceCode,memo);
	}
	
	public static void saveSysUpdateOperateLog(List<UpdateFormDomain> domainList ,UserPrincipal userPrincipal,String funcName,String sourceCode) {
		saveSysUpdateOperateLog(domainList, userPrincipal, funcName, sourceCode,"");
	}
	
	public static void saveSysUpdateOperateLog(List<UpdateFormDomain> domainList ,UserPrincipal userPrincipal,String funcName,String sourceCode,String memo) {
		for (int i = 0; i < domainList.size(); i++) {
			UpdateFormDomain updateFormDomain = domainList.get(i);
			String sysAction = updateFormDomain.getSysAction();
			BaseDomain domain = updateFormDomain.getDomain();
			String id = checkAndGetDomainId(domain);
			if("add".equals(sysAction)) { //添加操作
				SaveSysOperateLog(domain, userPrincipal, funcName, "1", sourceCode,memo);
			}else if ("delete".equals(sysAction)) { // 删除操作
				SaveSysOperateLog(domain, userPrincipal, funcName, "3", sourceCode,memo);
			}else if(StrKit.isBlank(sysAction) ||  "update".equals(sysAction)) { // 主表时sysAction为空 或明细表时sysAction为update 
				SaveSysOperateLog(domain, userPrincipal, funcName, "2", sourceCode,memo);
			}
		List<UpdateFormDomain> children = (List<UpdateFormDomain>) updateFormDomain.getChildren();
		if(null != children && children.size() >0 ) {
		saveSysUpdateOperateLog(children, userPrincipal, funcName, sourceCode,memo);
		}
		}
	}
	
	/**
	 * 
	 * @Description: 保存删除操作日志保存
	 * @author hqj
	 * @date 2022年8月31日 下午7:26:03
	 * @param domainList
	 * @param context
	 * @param funcName
	 * @param sourceCode
	 */
	public static void saveSysDeleteOperateLog(List<DeleteFormDomain> domainList ,OpenRequestContext context,String funcName,String sourceCode) {
		saveSysDeleteOperateLog(domainList,context,funcName,sourceCode,"");
	}
	
	public static void saveSysDeleteOperateLog(List<DeleteFormDomain> domainList, OpenRequestContext context,
			String funcName, String sourceCode, String memo) {
		UserPrincipal userPrincipal = context.getUserPrincipal();
		saveSysDeleteOperateLog(domainList,userPrincipal,funcName,sourceCode,"");
	}
	
	public static void saveSysDeleteOperateLog(List<DeleteFormDomain> domainList ,UserPrincipal userPrincipal,String funcName,String sourceCode) {
		saveSysDeleteOperateLog(domainList,userPrincipal,funcName,sourceCode,"");
	}
	
	public static void saveSysDeleteOperateLog(List<DeleteFormDomain> domainList ,UserPrincipal userPrincipal,String funcName,String sourceCode,String memo) {
		for (int i = 0; i < domainList.size(); i++) {
			DeleteFormDomain deleteFormDomain = domainList.get(i);
			BaseDomain domain = deleteFormDomain.getDomain();
			SaveSysOperateLog(domain, userPrincipal, funcName, "3", sourceCode,memo);
		}
	}
	
	/**
	 * 
	 * @Description: 获取Domain对象的主键，如果domain对象没有主键则为domain对象填充主键
	 * @author hqj
	 * @date 2022年8月31日 下午5:14:48
	 * @param domain
	 * @return
	 */
	private static String checkAndGetDomainId(BaseDomain domain) {
		String id = domain.getId();
		if(StrKit.isBlank(id)) {
			id = IdKit.randomUUID();
			domain.setId(id);
		}
		return id;
	}
	
	/**
	 * 
	 * @Description: 保存方法 记录日志方法
	 * @author hqj
	 * @date 2022年8月30日 下午5:33:55
	 * @param userPrincipal 用户令牌
	 * @param baseDomain 未保存的baseDomain 对象
	 * @param funcName 方法名
	 * @param sourceCode 类名
	 */
	public static void saveAndLog(UserPrincipal userPrincipal, BaseDomain baseDomain,String funcName,String sourceCode) {
		saveAndLog(userPrincipal,baseDomain, funcName, sourceCode,"");
	}
	
	/**
	 * 
	 * @Description: 保存方法 记录日志方法
	 * @author hqj
	 * @date 2022年8月30日 下午5:33:55
	 * @param userPrincipal 用户令牌
	 * @param baseDomain 未保存的baseDomain 对象
	 * @param funcName 方法名
	 * @param sourceCode 类名
	 * @param memo 备注
	 */
	public static void saveAndLog(UserPrincipal userPrincipal, BaseDomain baseDomain,String funcName,String sourceCode,String memo) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport(); 
		BaseDomain insert = daoSupport.insert(baseDomain);
		SaveSysOperateLog(insert, userPrincipal, funcName, "1", sourceCode,memo);
	}
	
	/**
	 * 
	 * @Description: 保存 系统操作日志
	 * @author hqj
	 * @date 2022年8月25日 下午4:48:12
	 * @param baseDomain domain对象， domain对象中需有ID，若为保存操作，需先保存后再进行日志存储
	 * @param userPrincipal 用户令牌
	 * @param funcName 功能名称
	 * @param opType 操作类型，具体参考数据字典 OP_TYPE,字典中无该数据时将抛出异常
	 * @param sourceCode 操作来源类
	 */
	public static void SaveSysOperateLog(BaseDomain baseDomain, UserPrincipal userPrincipal, String funcName,
			String opType, String sourceCode) {
		SaveSysOperateLog(baseDomain, userPrincipal, funcName, opType, sourceCode, "");
	}
	/**
	 * 
	 * @Description: 保存 系统操作日志
	 * @author hqj
	 * @date 2022年8月25日 下午4:52:03
	 * @param baseDomain domain对象， domain对象中需有ID，若为保存操作，需先保存后再进行日志存储
	 * @param userPrincipal 用户令牌
	 * @param funcName 功能名称
	 * @param opType 操作类型，具体参考数据字典 OP_TYPE,字典中无该数据时将抛出异常
	 * @param sourceCode 操作来源类
	 * @param memo 备注
	 */
	public static void SaveSysOperateLog(BaseDomain baseDomain, UserPrincipal userPrincipal, String funcName,
			String opType, String sourceCode, String memo) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		
		Map<String, Object> newDomain = null;
		if (null == userPrincipal) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("userPrincipal对象为空，无法获取用户信息", "default_module"));
		}
		try {
			String json = JsonKit.toJson(baseDomain);
			newDomain = JsonKit.jsonToMap(json, String.class, Object.class);
		} catch (JsonProcessingException e) {
			e.printStackTrace();
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("domain对象转换异常", "default_module"));
		}

		// 校验字典值是否合规，不合规抛出异常
		String checkDictSource = checkDictSource(opType);
		String sourceDataId = baseDomain.getId();
		String tableName = baseDomain.getClass().getAnnotation(Table.class).value();
		String logId = saveSysLog(userPrincipal, funcName, checkDictSource, sourceCode, memo, sourceDataId, tableName,
				daoSupport);
		Map<String, String> keyMap = getDomainKeyMap(baseDomain);
		// 新增和删除时不进行数据比对，以及写入详细日志表
		if (opType.equals("1") || opType.equals("3"))return;
		// 防止操作为新增时表中无数据，过滤掉以上操作后再查询表中数据
		Map<String, Object> oldDomain = checkDomainAndGetOldDomain(baseDomain, daoSupport);
		Set<String> dateKeySet = getDateKeySet(baseDomain);
		compareAndSaveDtLog(userPrincipal,dateKeySet, keyMap, oldDomain, newDomain, tableName, logId, daoSupport);

	}
	/**
	 * 
	 * @Description:获取domain对象的key的映射  两种baseDomain的来源不同，通过该类获取两个map的key的映射
	 * @author hqj
	 * @date 2022年8月25日 下午4:52:56
	 * @param baseDomain
	 * @return
	 */
	private static Map<String, String> getDomainKeyMap(BaseDomain baseDomain) {
		Map<String, String> keyMap = new HashMap<String, String>();
		Field[] declaredFields = baseDomain.getClass().getDeclaredFields();
		for (Field field : declaredFields) {
			keyMap.put(field.getAnnotation(Column.class).name().toLowerCase(),
					field.getAnnotation(JsonProperty.class).value());
		}
		return keyMap;
	}
	
	/**
	 * 
	 * @Description: 对两个domain的map对象进行比较 ，将不相同的数据保存进操作明细日志中
	 * @author hqj
	 * @date 2022年8月25日 下午4:54:52
	 * @param userPrincipal 用户令牌
	 * @param dateKeySet domain对象中类型为date的数据的set集合 对该集合中的字段数据进行格式化处理
	 * @param keyMap getDomainKeyMap方法中获取到的映射map
	 * @param oldDomain 发生变化前的数据map
	 * @param newDomain 发生变化后的数据map
	 * @param tableName 表单名称，根据BaseDomain对象的Table标签获取到该数据
	 * @param logId 日志操作主表ID
	 * @param daoSupport
	 */
	private static void compareAndSaveDtLog(UserPrincipal userPrincipal, Set<String> dateKeySet, Map<String, String> keyMap,
			Map<String, Object> oldDomain, Map<String, Object> newDomain, String tableName, String logId,
			DaoSupport daoSupport) {
		List<Map<String, Object>> fieldMap = selectFieldDt(tableName, daoSupport);
		String userId = userPrincipal.getUserId();
		String dataAuth = userPrincipal.getDataAuth();
		String deptId = userPrincipal.getDeptId();
		for (Map<String, Object> map : fieldMap) {
			String col_no = (String) map.get("col_no");
			String col_name = (String) map.get("col_name");
			String key = col_no.toLowerCase();
			String oldVal = MapKit.getStr(oldDomain, key, "");
			Object object = newDomain.get(keyMap.get(key));
			if(object == null) continue;
			
			String newVal =object.toString();
			if(dateKeySet.contains(key)) {
				SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				try {
				oldVal =simpleDateFormat.format(simpleDateFormat.parse(oldVal));
				newVal =simpleDateFormat.format(simpleDateFormat.parse(newVal));
				} catch (ParseException e) {
					
					e.printStackTrace();
				}
			}
			if (!oldVal.equals(newVal)) {
				SysOperationLogDetail sysOperationLogDetail = new SysOperationLogDetail();
				sysOperationLogDetail.setCreateTime(DateKit.currentTime());
				sysOperationLogDetail.setCreateUser(userId);
				sysOperationLogDetail.setDeptId(deptId);
				sysOperationLogDetail.setDataAuth(dataAuth);
				sysOperationLogDetail.setLogId(logId);
				sysOperationLogDetail.setFieldCode(col_no);
				sysOperationLogDetail.setFieldName(col_name);
				sysOperationLogDetail.setOldValue(oldVal);
				sysOperationLogDetail.setNewValue(newVal);
				daoSupport.insert(sysOperationLogDetail);
			}
		}

	}
	
	/**
	 * 
	 * @Description:获取数据库表的字段明细及字段描述
	 * @author hqj
	 * @date 2022年8月25日 下午4:58:20
	 * @param tableName 表名
	 * @param daoSupport
	 * @return
	 */
	private static List<Map<String, Object>> selectFieldDt(String tableName, DaoSupport daoSupport) {
		String selectSql = "SELECT T.COL_NO,T.COL_NAME \r\n" + "FROM\r\n"
				+ "	MS_ORM_MODEL_COL T \r\n" + "WHERE\r\n"
				+ "	T.ORMID = ( SELECT T1.ID FROM MS_ORM_MODEL T1 WHERE T1.TABLE_NAME = ? ) AND (T.privilege IS NULL OR T.privilege != ?)";
		List<Map<String, Object>> result = daoSupport.queryForMapList(selectSql, tableName,"undelete");
		return result;
	}
	
	/**
	 * 
	 * @Description: 对操作日志主表进行保存
	 * @author hqj
	 * @date 2022年8月25日 下午4:59:21
	 * @param userPrincipal 用户令牌
	 * @param funcName 功能名称（方法名）
	 * @param opType 操作类型（字典中的类型名称）
	 * @param sourceCode 操作来源类
	 * @param memo 备注
	 * @param sourceDataId 数据id
	 * @param tableName 数据表名
	 * @param daoSupport
	 * @return
	 */
	private static String saveSysLog(UserPrincipal userPrincipal, String funcName, String opType, String sourceCode,
			String memo, String sourceDataId, String tableName, DaoSupport daoSupport) {
		String userId = userPrincipal.getUserId();
		String dataAuth = userPrincipal.getDataAuth();
		String deptId = userPrincipal.getDeptId();
		String userName = userPrincipal.getUserDetails().getName();
		SysOperationLog sysOperationLog = new SysOperationLog();
		sysOperationLog.setUserName(userName);
		sysOperationLog.setSourceCode(sourceCode);
		sysOperationLog.setMemo(memo);
		sysOperationLog.setSourceDataId(sourceDataId);
		sysOperationLog.setOpType(opType);
		sysOperationLog.setFuncName(funcName);
		sysOperationLog.setTableName(tableName);
		sysOperationLog.setDataAuth(dataAuth);
		sysOperationLog.setDeptId(deptId);
		sysOperationLog.setCreateTime(DateKit.currentTime());
		sysOperationLog.setCreateUser(userId);
		SysOperationLog insert = daoSupport.insert(sysOperationLog);
		return insert.getId();
	}
	
	/**
	 * 
	 * @Description:获取domain对象中字段类型为Date的字段，并将数据以Set形式返回
	 * @author hqj
	 * @date 2022年8月25日 下午5:06:00
	 * @param baseDomain
	 * @return
	 */
	private static Set<String> getDateKeySet(BaseDomain baseDomain) {
		Set<String> dateKeySet = new HashSet<String>();
		Field[] declaredFields = baseDomain.getClass().getDeclaredFields();
		for (Field field : declaredFields) {
			if(field.getType().equals(Date.class)) {
				dateKeySet.add(field.getAnnotation(Column.class).name().toLowerCase());
			}
		}
		return dateKeySet;
	}
	
	/**
	 * 
	 * @Description:校验domain对象，并获取数据库中旧数据以Map方式返回
	 * @author hqj
	 * @date 2022年8月25日 上午11:06:43
	 * @param baseDomain
	 * @param daoSupport
	 * @return
	 */
	private static Map<String, Object> checkDomainAndGetOldDomain(BaseDomain baseDomain, DaoSupport daoSupport) {
		String id = baseDomain.getId();

		if (StrKit.isBlank(id)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("日志保存Domain对象的id不允许为空", "default_module"));
		}

		String selectSql = "SELECT * FROM " + baseDomain.getClass().getAnnotation(Table.class).value()
				+ " WHERE ID = ?";
		Map<String, Object> baseDomainMap = daoSupport.queryForMap(selectSql, id);

		if (baseDomainMap.isEmpty()) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("数据查询失败", "default_module"));
		}
		Map<String, Object> resultMap = new HashMap<String, Object>();
		Set<String> keySet = baseDomainMap.keySet();
		for (String key : keySet) {
			resultMap.put(key.toLowerCase(), baseDomainMap.get(key));
		}
		return resultMap;
	}
	
	/**
	 * 
	 * @Description: 对传入的操作类型进行校验，OP_TYPE中不存在对应的值时抛出异常，并返回操作类型的值
	 * @author hqj
	 * @date 2022年8月25日 下午5:01:32
	 * @param opType 
	 * @return
	 */
	private static String checkDictSource(String opType) {
		// 判断字典
		DictSource dictSource = ServiceFacade.getDictSource();

		DictData dictData = dictSource.getProductDictData(DICT_CODE, opType, MODULE_CODE);
		if (null == dictData) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("字典查询失败，请确认传入的opType是否有误", "default_module"));
		}
		return dictData.getValue();
	}

}

