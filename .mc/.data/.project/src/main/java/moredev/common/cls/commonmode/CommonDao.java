package moredev.common.cls.commonmode;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.formula.functions.T;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.enums.Scope;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.annotation.Column;
import com.more.fw.api.orm.annotation.Table;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.AppParamUtil;

/**
 * @Description: 数据库操作类标准方法
 * @version 1.0
 * @author hqj
 * @date 2022年11月7日 下午3:57:16
 */

public class CommonDao {
	private Logger LOGGER = LoggerFactory.getLogger(this.getClass());

	/**
	 * 
	 * @Description: 单个实体类保存
	 * @author hqj
	 * @date 2022年11月8日 上午11:41:20
	 * @param baseDomain
	 */
	public void save(BaseDomain baseDomain) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		daoSupport.insert(baseDomain);
	}
	
	
	/**
	 * 
	 * @Description:实体类批量新增
	 * @author hqj
	 * @date 2022年11月8日 上午11:41:37
	 * @param baseDomains
	 * @return
	 * @throws IllegalAccessException
	 * @throws IllegalArgumentException
	 */
	public boolean saveBatch(List<? extends BaseDomain> baseDomains)
			throws IllegalArgumentException, IllegalAccessException {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		int maxNum = Integer
				.parseInt(AppParamUtil.getStringValue("BATCH_SAVE_MAX_NUMBER", Scope.PRODUCT, "default_module", ""));
		if (baseDomains.size() != 0) {
			BaseDomain baseDomain = baseDomains.get(0);
			String insertSql = getInsertSql(baseDomain);
			List<Object[]> paramList;
			if (baseDomains.size() > maxNum) {
				int offset = 0;
				while (offset < baseDomains.size()) {
					int toIndex = (offset + maxNum) > baseDomains.size() ? baseDomains.size() :(offset + maxNum);
					List<? extends BaseDomain> tmpBaseDomains = baseDomains.subList(offset, toIndex);
					offset = toIndex;
					paramList = getParamList(tmpBaseDomains);
					daoSupport.executeBatch(insertSql, paramList);
				}
			}else {

			paramList = getParamList(baseDomains);
			daoSupport.executeBatch(insertSql, paramList);
			}

		}
		return true;
	}

	/**
	 * 
	 * @Description:通过实体类获取参数列表
	 * @author hqj
	 * @date 2022年11月8日 上午11:48:20
	 * @param baseDomains
	 * @return
	 * @throws IllegalArgumentException
	 * @throws IllegalAccessException
	 */
	private List<Object[]> getParamList(List<? extends BaseDomain> baseDomains)
			throws IllegalArgumentException, IllegalAccessException {
		List<Object[]> resultList = new ArrayList<Object[]>();
		for (BaseDomain baseDomain : baseDomains) {
			Field[] declaredFields = baseDomain.getClass().getDeclaredFields();
			List<Object> paramObjects = new ArrayList<Object>();
			for (int i = 0; i < declaredFields.length; i++) {
				Column column = declaredFields[i].getAnnotation(Column.class);
				if (null != column) {
				declaredFields[i].setAccessible(true);
				Object object = declaredFields[i].get(baseDomain);
				paramObjects.add(object);
				}
			}
			resultList.add(paramObjects.toArray());
		}
		return resultList;
	}

	/**
	 * 
	 * @Description:通过实体类对象的注解拼接插入语句
	 * @author hqj
	 * @date 2022年11月8日 上午11:48:55
	 * @param baseDomain
	 * @return
	 */
	private String getInsertSql(BaseDomain baseDomain) {
		Table table = baseDomain.getClass().getAnnotation(Table.class);
		String resultString = null;
		if(null != table) {
			Field[] declaredFields = baseDomain.getClass().getDeclaredFields();
			List<String> list = new ArrayList<String>();
			List<String> paramList = new ArrayList<String>();
			for (int i = 0; i < declaredFields.length; i++) {
				Column column = declaredFields[i].getAnnotation(Column.class);
				if (null != column) {
					list.add(column.name());
					paramList.add("?");
				}
			}
			resultString = "INSERT INTO " + table.value() + "("
					+ StrKit.join(",", list.toArray()) + ")" + " VALUES(" + StrKit.join(",", paramList) + ")";
		}
		
		return resultString;
	}

	/**
	 * 
	 * @Description: 标准实体类更新方法
	 * @author hqj
	 * @date 2022年11月7日 下午7:49:24
	 * @param baseDomain
	 */
	public void update(BaseDomain baseDomain) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		daoSupport.update(baseDomain);
	}

	/**
	 * 
	 * @Description: 通过主键删除实体类对象
	 * @author hqj
	 * @date 2022年11月8日 上午11:42:13
	 * @param pk
	 * @param clazz
	 */
	public void deleteByPk(Serializable pk, Class<T> clazz) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		daoSupport.delete(pk, clazz);
	}

	/**
	 * 
	 * @Description:删除实体类对象
	 * @author hqj
	 * @date 2022年11月8日 上午11:45:14
	 * @param entities
	 */
	public void delete(Object... entities) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		daoSupport.delete(entities);
	}

	/**
	 * 
	 * @Description:删除实体类对象
	 * @author hqj
	 * @date 2022年11月8日 上午11:45:14
	 * @param entities
	 */
	public void delete(T entity) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		daoSupport.delete(entity);
	}

	/**
	 * 
	 * @Description: 标准更新方法
	 * @author hqj
	 * @date 2022年11月8日 下午12:06:58
	 * @param entity
	 */
	public void update(T entity) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		daoSupport.update(entity);
	}

	/**
	 * 
	 * @Description: 对数据进行保存，并根据用户令牌添加系统默认字段
	 * @author hqj
	 * @date 2022年11月8日 下午12:06:20
	 * @param baseDomain
	 * @param userPrincipal
	 */
	public void save(BaseDomain baseDomain, UserPrincipal userPrincipal) {
		AppToolService appToolService = ServiceFacade.getAppToolService();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		appToolService.addSysDefCol(baseDomain, userPrincipal);
		daoSupport.insert(baseDomain);
	}

	/**
	 * 
	 * @Description: 对数据进行更新，并更新系统默认字段
	 * @author hqj
	 * @date 2022年11月8日 下午12:05:33
	 * @param baseDomain
	 * @param userPrincipal
	 */
	public void update(BaseDomain baseDomain, UserPrincipal userPrincipal) {
		AppToolService appToolService = ServiceFacade.getAppToolService();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		appToolService.editSysDefCol(baseDomain, userPrincipal);
		daoSupport.update(baseDomain);
	}

//	/**
//	 * 
//	 * @Description: 通过主键获取实体类
//	 * @author hqj
//	 * @date 2022年11月8日 上午11:52:51
//	 * @param pk
//	 * @param clazz
//	 * @return
//	 */
//	public Object getByPk(Serializable pk, Class clazz) {
//		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
//
//		return clazz.cast(daoSupport.find(pk, clazz));
//	}

}

