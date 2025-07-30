package moredev.qmsinfo.testitemsetting.dao;

import com.more.buss.db.testitemsetting.QmTestItemSetting;
import com.more.buss.db.testitemsetting.QmTestItemSettingSub;

public interface TestItemSettingDao {

	/**@Description: 检验项目设置 新增
	 * @param qmTestItemSetting
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年10月11日 
	 */
	void addQmTestItemSetting(QmTestItemSetting qmTestItemSetting);

	/**@Description: 检验项目设置关系表 新增
	 * @param qmTestItemSettingSub
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年10月11日 
	 */
	void addQmTestItemSettingSub(QmTestItemSettingSub qmTestItemSettingSub);

	/**@Description: 检验项目设置 名称 唯一性
	 * @param settingName
	 * @param dataAuth
	 * @return
	 * @return int
	 * @version v1.0
	 * @author lgh
	 * @date 2023年10月11日 
	 */
	int queryItemSettingName(String settingName, String dataAuth);

}
