package moredev.configinfo.qualityconfiguration.sampletypesetting.dao;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.configinfo.qualityconfiguration.sampletypesetting.model.entity.QmSampleTypeSetting;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2022年11月3日 上午9:21:58
 */
public class QmSampleTypeSettingDao {

	/**
	 * 
	 * @Description: 查询指定条件的数据数量
	 * @author hqj
	 * @date 2022年11月3日 上午10:47:25
	 * @param qmSampleTypeSetting
	 * @param dataAuth
	 * @return
	 */
	public long isQmSampleTypeSettingExist(QmSampleTypeSetting qmSampleTypeSetting, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String custId = qmSampleTypeSetting.getCustId();// 客户编码
		String itemCodeId = qmSampleTypeSetting.getItemCodeId();// 物料料号ID
		String itemGenre = qmSampleTypeSetting.getItemGenre();// 物料分组
		String itemModel = qmSampleTypeSetting.getItemModel();// 机型
		String settingType = qmSampleTypeSetting.getSettingType();// 设置类型
		String supplierId = qmSampleTypeSetting.getSupplierId();// 供应商编码ID
		String testStep = qmSampleTypeSetting.getTestStep();// 检验阶别
		IWrapper<QmSampleTypeSetting> qWrapper = WrapperBuilder.create(QmSampleTypeSetting.class);
		qWrapper.eq(QmSampleTypeSetting::getSettingType, settingType)
				.eq(QmSampleTypeSetting::getTestStep, testStep).eq(QmSampleTypeSetting::getDataAuth, dataAuth)
				.eq("0".equals(settingType) || "2".equals(settingType) || "4".equals(settingType)
						|| "6".equals(settingType), QmSampleTypeSetting::getItemCodeId, itemCodeId)
				.eq("1".equals(settingType) || "3".equals(settingType), QmSampleTypeSetting::getItemGenre, itemGenre)
				.eq("2".equals(settingType) || "3".equals(settingType), QmSampleTypeSetting::getSupplierId, supplierId)
				.eq("5".equals(settingType) || "7".equals(settingType), QmSampleTypeSetting::getItemModel, itemModel)
				.eq("6".equals(settingType) || "7".equals(settingType), QmSampleTypeSetting::getCustId, custId);
		long count = daoSupport.count(qWrapper);
		return count;
	}

	public int isDefaultExist(String testStep, String dataAuth, String id) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String sql = "SELECT COUNT(0) FROM T_QM_SAMPLE_TYPE_SETTING T WHERE T.TEST_STEP = ? AND IS_DEFAULT = ? AND T.DATA_AUTH = ? AND ID != ? ";
		int count = daoSupport.queryForInt(sql, new Object[] { testStep, "Y", dataAuth, id });
		return count;
	}

	public int isDefaultExist(String testStep, String dataAuth) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String sql = "SELECT COUNT(0) FROM T_QM_SAMPLE_TYPE_SETTING T WHERE T.TEST_STEP = ? AND IS_DEFAULT = ? AND T.DATA_AUTH = ? ";
		int count = daoSupport.queryForInt(sql, new Object[] { testStep, "Y", dataAuth });
		return count;
	}

	
	/**
	 * @Description: 通过品质单号校验类型
	 * @Param: docNo 品质单号
	 * @Param: dataAuth 组织机构
	 * @Param: sampleType 检验项目类型
	 * @Author: wzy
	 * @ChangeLog: 2020-9-17 wzy 创建方法
	 */ 
	public static int checkSampleType(String docNo, String dataAuth, String sampleType) {
		
		String sql = "SELECT 1 FROM T_QM_SAMPLE_TYPE_SETTING_SUB  T "
				+ "  WHERE T.TYPE_SETTING_ID = ("
				+ "  SELECT TYPE_SETTING_ID "
				+ "  FROM T_QM_INSPECT_INFO "
				+ "  WHERE DOC_NO =? AND DATA_AUTH = ? ) "
				+ "  AND T.DATA_AUTH = ? AND TEST_ITEM_TYPE =? ";
		int count =  ServiceFacade.getDaoSupport().queryForInt(sql, new Object[]{docNo,dataAuth,dataAuth,sampleType});
		
		return count;
	}

}

