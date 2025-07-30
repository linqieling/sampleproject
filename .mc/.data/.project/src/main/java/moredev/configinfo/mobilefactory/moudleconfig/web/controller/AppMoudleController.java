package moredev.configinfo.mobilefactory.moudleconfig.web.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import moredev.configinfo.mobilefactory.appshowmanage.model.entity.AppShowmanage;
import moredev.configinfo.mobilefactory.moudleconfig.dao.AppMoudleDao;
import moredev.configinfo.mobilefactory.moudleconfig.model.entity.AppMoudle;


/**   
* 
* @ClassName: AppMoudleController
* @Author: yuhp
* @Date: 2023年3月10日 下午3:00:00 
* @Version: v1.0.0 
* 
*/
@RestController
@RequestMapping("/webmvc/api/appMoudle")
public class AppMoudleController {

	private static final Logger LOGGER = LoggerFactory.getLogger(AppMoudleController.class);
	DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**   
	* 
	* @FunctionName: 保存数据源配置sql
	*/
	@PostMapping("/saveAnalysis") 
	public Response saveAnalysis(@RequestBody AppShowmanage appShowmanage) {

		LOGGER.info("AppMoudleController，analysis方法，参数对象:{}", appShowmanage.toString());
		if (Objects.isNull(appShowmanage)) {
			throw new RuntimeException("非法参数异常！");
		}
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String tasDataContent = appShowmanage.getTasDataContent();
		String labelSql = appShowmanage.getTasDataContent();
		String type = appShowmanage.getTasDataType();
		String commSql = "";
		String oracle = "";
		String pg = "";
		List<Map<String, Object>> itemList = new ArrayList<Map<String, Object>>();
		String resStr = null;
		String tempSql = "";
		try {
			labelSql = labelSql.toUpperCase();
			labelSql = labelSql.replaceAll("\\s{1,}", " ");
			labelSql = labelSql.replaceAll(";", "");
			
			

			if (labelSql.indexOf("WHERE") != -1) {
				labelSql = labelSql.replaceAll("=\\s*\\{[^{}]+\\}", " IS NOT NULL");
				tempSql = labelSql.replaceAll("\\{[^{}]+\\}", "''");
				labelSql = "SELECT * FROM (" + labelSql + ")  td";
			}
			if (StringUtils.isNotBlank(tempSql)) {
				itemList = daoSupport.queryForMapList(tempSql, new Object[] {});
			}
			itemList = daoSupport.queryForMapList(labelSql, new Object[] {});
			
			// 构造条件
			IWrapper<AppShowmanage> wp = WrapperBuilder.create(AppShowmanage.class);
			wp.eq(AppShowmanage::getId, appShowmanage.getId());
			AppShowmanage localAppShowmanage = daoSupport.queryForBean(wp);
			
			Map<String, String> parMap = JsonKit.jsonToMap(localAppShowmanage.getTasDataContent(), String.class, String.class);
			
			if(parMap.containsKey("commql")) {
				commSql = parMap.get("commql");
			} 
			if(parMap.containsKey("oracle")) {
				oracle = parMap.get("oracle");
			}
			if(parMap.containsKey("pg")) {
				pg = parMap.get("pg");
			}
			
			if("1".equals(type)) {
				commSql = tempSql;
			}else if("2".equals(type)) {
				oracle = tempSql;
			}else {
				pg = tempSql;
			}
			String str = getSqlJson(commSql, oracle,  pg);
			
			localAppShowmanage.setEditTime(DateUtil.date());
			localAppShowmanage.setEditUser(userPrincipal.getUserId());
			localAppShowmanage.setTasDataContent(str);
			localAppShowmanage.setTasDataConfig("1");
			daoSupport.update(localAppShowmanage);
			
		}catch (Exception e) {
			String errorMessage = e.getMessage();
			// 数据库查询出错
			resStr = errorMessage.substring(errorMessage.indexOf("java.sql."));
			resStr = resStr.substring(resStr.indexOf(":")+1); 
			return Result.fail(resStr);
		}

		return Result.success("保存成功!");
	}
	/**
	 * sql语句转json字符串
	 * 
	 * @return
	 * @throws JsonProcessingException 
	 */
	public String getSqlJson(String commSql, String oracleSql, String pgSql) throws JsonProcessingException {
		Map<String, String> jsonMap = new HashMap<String, String>();

		if(StringUtils.isNotBlank(commSql.replaceAll(";", ""))) {
			jsonMap.put("commql", commSql.replaceAll(";", ""));
		}
		if(StringUtils.isNotBlank(oracleSql.replaceAll(";", ""))) {
			jsonMap.put("oracle", oracleSql.replaceAll(";", ""));
		}
		if(StringUtils.isNotBlank(pgSql.replaceAll(";", ""))) {
			jsonMap.put("pg", pgSql.replaceAll(";", ""));
		}
		return JsonKit.toJson(jsonMap);
	}
	/**   
	* 
	* @FunctionName: 新增 
	*/
	@PostMapping("/add")
	public Response updataBX(@RequestBody AppMoudle appMoudle) {

		LOGGER.info("appMoudle，add方法，参数对象:{}", appMoudle);
		if (Objects.isNull(appMoudle)) {
			throw new RuntimeException("非法参数异常！");
		}
		String tamMenuId = appMoudle.getTamMenuId();// 导航菜单
		String tamMoudleName = appMoudle.getTamMoudleName();// 功能模块
		try {
			// 构造条件
			IWrapper<AppMoudle> wp = WrapperBuilder.create(AppMoudle.class);
			wp.eq(AppMoudle::getTamMenuId, tamMenuId);
			wp.eq(AppMoudle::getTamMoudleName, tamMoudleName);
			AppMoudle appMoudleInfo = daoSupport.queryForBean(wp);
			if (null != appMoudleInfo ) {
				return Result.fail("当前导航菜单下此模块名称已存在");
			}

			IWrapper<AppMoudle> wp2 = WrapperBuilder.create(AppMoudle.class);
			wp2.eq(AppMoudle::getTamMenuId, tamMenuId);
			wp2.eq(AppMoudle::getTamSeq, appMoudle.getTamSeq());
			AppMoudle appMoudleInfo2 = daoSupport.queryForBean(wp2);
			if (null != appMoudleInfo2 ) {
				return Result.fail("当前模块名称下顺序不可重复，请更改");
			}
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			DateTime date = DateUtil.date();
			appMoudle.setCreateTime(date);
			appMoudle.setCreateUser(userPrincipal.getUserId());
			daoSupport.insert(appMoudle); 
		}catch (Exception e) {
			return Result.fail("新增异常");
		}

		return Result.success("新增成功!");
	}


	/**   
	* 
	* @FunctionName: 修改 
	*/
	@PutMapping("/edit")
	@Transactional
	public Response updataRepair(@RequestBody AppMoudle appMoudle) {

		LOGGER.info("参数对象:{}", appMoudle);
		if (Objects.isNull(appMoudle)) {
			throw new RuntimeException("非法参数异常！");
		}
		String tamMenuId = appMoudle.getTamMenuId();// 导航菜单
		String tamMoudleName = appMoudle.getTamMoudleName();// 功能模块
		try {
			// 构造条件
			IWrapper<AppMoudle> wp = WrapperBuilder.create(AppMoudle.class);
			wp.eq(AppMoudle::getTamMenuId, tamMenuId);
			wp.eq(AppMoudle::getTamMoudleName, tamMoudleName);
			wp.neq(AppMoudle::getId,appMoudle.getId());
			AppMoudle appMoudleInfo = daoSupport.queryForBean(wp);
			if (null != appMoudleInfo ) {
				return Result.fail("当前导航菜单下此模块名称已存在");
			}

			IWrapper<AppMoudle> wp2 = WrapperBuilder.create(AppMoudle.class);
			wp2.eq(AppMoudle::getTamMenuId, tamMenuId);
			wp2.eq(AppMoudle::getTamSeq, appMoudle.getTamSeq());
			wp2.neq(AppMoudle::getId, appMoudle.getId());
			AppMoudle appMoudleInfo2 = daoSupport.queryForBean(wp2);
			if (null != appMoudleInfo2 ) {
				return Result.fail("当前模块名称下顺序不可重复，请更改");
			}

			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			appMoudle.setEditTime(DateUtil.date());
			appMoudle.setEditUser(userPrincipal.getUserId());
			daoSupport.update(appMoudle);
		}catch (Exception e) {
			return Result.fail("修改异常");
		}

		return Result.success("修改成功!");
	}

	/**   
	* 
	* 删除
	*
	*/
	@DeleteMapping("/delete/{id}")
	public Response maintenanceConfirmation(@PathVariable String id) {

		LOGGER.info("参数对象:{}", id);
		if (Objects.isNull(id)) {
			throw new RuntimeException("非法参数异常！");
		}
		try {
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String dataAuth = userPrincipal.getDataAuth();
			AppMoudleDao.delAppMoudle(dataAuth, id);
		}catch (Exception e) {
			return Result.fail("删除异常");
		}

		return Result.success("删除成功!");
	}

}
