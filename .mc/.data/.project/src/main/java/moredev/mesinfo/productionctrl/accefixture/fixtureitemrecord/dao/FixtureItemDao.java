package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.common.cls.commonmode.CommonDao;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureItem;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureMaintainItem;

/**
 * @Description:制具信息数据库操作类
 * @version 1.0
 * @author hqj
 * @date 2022年11月29日 上午9:00:52
 */
public class FixtureItemDao extends CommonDao {

	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	/**
	 * 
	 * @Description: 获取
	 * @author hqj
	 * @date 2022年11月29日 上午11:21:19
	 * @param maintainItemId
	 * @param maintainItemCode
	 * @param dataAuth
	 * @return
	 */
	public long countMaintainItemByCode(String maintainItemId, String maintainItemCode, String dataAuth) {
		IWrapper<FixtureMaintainItem> queryWrapper = WrapperBuilder.create(FixtureMaintainItem.class);
		queryWrapper
		.eq(FixtureMaintainItem::getMaintainItemCode, maintainItemCode)
		.eq(FixtureMaintainItem::getDataAuth, dataAuth)
		.neq(StrKit.isNotBlank(maintainItemId), FixtureMaintainItem::getId,maintainItemId);
		long count = daoSupport.count(queryWrapper);
		return count;
	}

	public long countMaintainItemByCodeNew(String maintainItemId, String maintainItemCode, String dataAuth) {
		String sql = "SELECT count(1) FROM T_FIXTURE_MAINTAIN_ITEM T1 LEFT JOIN T_FIXTURE_ITEM T2 ON T1.ITEM_ID = T2.ID WHERE \r\n" + 
				"T2.DATA_AUTH = ? AND T1.MAINTAIN_ITEM_CODE = ? ";
		long count = daoSupport.queryForLong(sql,dataAuth,maintainItemCode);
		return count;
	}
	
	public long countMaintainItemByCodeUpdate(String maintainItemId, String maintainItemCode, String dataAuth) {
		String sql = "SELECT count(1) FROM T_FIXTURE_MAINTAIN_ITEM T1 LEFT JOIN T_FIXTURE_ITEM T2 ON T1.ITEM_ID = T2.ID WHERE \r\n" + 
				"T2.DATA_AUTH = ? AND T1.MAINTAIN_ITEM_CODE = ? AND T1.ID != ?";
		long count = daoSupport.queryForLong(sql,dataAuth,maintainItemCode,maintainItemId);
		return count;
	}
	public FixtureItem getFixtureItemByItemCodeId(String itemCodeId) {
		IWrapper<FixtureItem> qWrapper = WrapperBuilder.create(FixtureItem.class);
		qWrapper.eq(FixtureItem::getItemCodeId, itemCodeId);
		FixtureItem fixtureItem = daoSupport.queryForBean(qWrapper);
		return fixtureItem;
	}
}

