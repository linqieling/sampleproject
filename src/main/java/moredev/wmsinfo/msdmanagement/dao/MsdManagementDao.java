package moredev.wmsinfo.msdmanagement.dao;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.wmsinfo.msdmanagement.model.entity.WmsMsdLevel;
import moredev.wmsinfo.msdmanagement.model.entity.WmsMsdRule;

/**
 * @Description:MSD数据库操作类
 * @version 1.0
 * @author hqj
 * @date 2022年12月7日 下午2:03:41
 */
public class MsdManagementDao {

	/**
	 * 
	 * @Description:根据MsdLevel判断重复
	 * @author hqj
	 * @date 2022年12月7日 下午2:08:34
	 * @param msdLevel
	 * @param dataAuth
	 * @return
	 */
	public long getMsdLevelCount(String msdLevel, String dataAuth, String id) {
		IWrapper<WmsMsdLevel> queryWrapper = WrapperBuilder.create(WmsMsdLevel.class);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		queryWrapper.eq(WmsMsdLevel::getMsdLevel, msdLevel).eq(WmsMsdLevel::getDataAuth, dataAuth)
				.neq(StrKit.isNotBlank(id), WmsMsdLevel::getId, id);
		long count = daoSupport.count(queryWrapper);
		return count;
	}

	/**
	 * 
	 * @Description: 获取对应规则名称的Msd管控规则的数据数量 （ruleId 不为空时排除ruleId对应的数据）
	 * @author hqj
	 * @date 2022年12月7日 下午2:39:24
	 * @param ruleName
	 * @param dataAuth
	 * @param ruleId
	 * @return
	 */
	public long getMsdRuleDataCount(String ruleName, String dataAuth, String ruleId) {
		IWrapper<WmsMsdRule> queryWrapper = WrapperBuilder.create(WmsMsdRule.class);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		queryWrapper.eq(WmsMsdRule::getRuleName, ruleName).eq(WmsMsdRule::getDataAuth, dataAuth)
				.neq(StrKit.isNotBlank(ruleId), WmsMsdRule::getId, ruleId);
		long count = daoSupport.count(queryWrapper);
		return count;
	}
}

