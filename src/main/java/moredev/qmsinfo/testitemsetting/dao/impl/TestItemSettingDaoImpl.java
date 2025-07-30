package moredev.qmsinfo.testitemsetting.dao.impl;

import org.springframework.stereotype.Repository;

import com.more.buss.db.testitemsetting.QmTestItemSetting;
import com.more.buss.db.testitemsetting.QmTestItemSettingSub;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.qmsinfo.testitemsetting.dao.TestItemSettingDao;

/**
 * @ClassName 检验项目设置 数据层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2023年10月11日
 */

@Repository
public class TestItemSettingDaoImpl implements TestItemSettingDao{

	DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	
	@Override
	public void addQmTestItemSetting(QmTestItemSetting qmTestItemSetting) {
		// TODO Auto-generated method stub
		daoSupport.insert(qmTestItemSetting);
	}

	@Override
	public void addQmTestItemSettingSub(QmTestItemSettingSub qmTestItemSettingSub) {
		// TODO Auto-generated method stub
		daoSupport.insert(qmTestItemSettingSub);
	}

	@Override
	public int queryItemSettingName(String settingName, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<QmTestItemSetting> create = WrapperBuilder.create(QmTestItemSetting.class);
		create.eq(QmTestItemSetting::getSettingName, settingName)
		.eq(QmTestItemSetting::getDataAuth, dataAuth);
		int  count = (int )daoSupport.count(create);
		return count;
	}

}
