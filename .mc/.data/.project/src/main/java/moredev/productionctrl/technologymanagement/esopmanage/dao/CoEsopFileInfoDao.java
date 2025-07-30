package moredev.productionctrl.technologymanagement.esopmanage.dao;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopFileInfo;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopFileModelInfoSub;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopInfo;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopModelInfo;

/**
 * @ClassName esop文件 信息持久层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2023年1月29日
 */
public class CoEsopFileInfoDao {

	public int onlyFileCode(String fileCode, String dataAuth, String id) {
		// TODO Auto-generated method stub
		IWrapper<CoEsopFileInfo> techniceWrapper = WrapperBuilder.create(CoEsopFileInfo.class);
		techniceWrapper.eq(CoEsopFileInfo::getFileCode, fileCode).eq(CoEsopFileInfo::getDataAuth, dataAuth)
				.neq(CoEsopFileInfo::getDataStatus, 1).neq(StrKit.isNotBlank(id), CoEsopFileInfo::getId, id);
		int count = (int) ServiceFacade.getDaoSupport().count(techniceWrapper);
		return count;
	}

	public int onlyfileVer(String fileName, String fileVer, String dataAuth, String id) {
		// TODO Auto-generated method stub
		IWrapper<CoEsopFileInfo> techniceWrapper = WrapperBuilder.create(CoEsopFileInfo.class);
		techniceWrapper.eq(CoEsopFileInfo::getFileName, fileName).eq(CoEsopFileInfo::getFileVer, fileVer)
				.eq(CoEsopFileInfo::getDataAuth, dataAuth).neq(CoEsopFileInfo::getDataStatus, 1)
				.neq(StrKit.isNotBlank(id), CoEsopFileInfo::getId, id);
		int count = (int) ServiceFacade.getDaoSupport().count(techniceWrapper);
		return count;
	}

	public CoEsopFileInfo getCoEsopFileInfoList(String id) {
		// TODO Auto-generated method stub
		IWrapper<CoEsopFileInfo> techniceWrapper = WrapperBuilder.create(CoEsopFileInfo.class);
		techniceWrapper.eq(CoEsopFileInfo::getId, id);
		CoEsopFileInfo coEsopFileInfo = ServiceFacade.getDaoSupport().find(techniceWrapper);
		return coEsopFileInfo;
	}

	public CoEsopInfo getCoEsopInfoList(String id) {
		// TODO Auto-generated method stub
		IWrapper<CoEsopInfo> techniceWrapper = WrapperBuilder.create(CoEsopInfo.class);
		techniceWrapper.eq(CoEsopInfo::getId, id);
		CoEsopInfo coEsopInfo = ServiceFacade.getDaoSupport().find(techniceWrapper);
		return coEsopInfo;
	}

	public CoEsopModelInfo getCoEsopModelInfo(String id) {
		// TODO Auto-generated method stub
		IWrapper<CoEsopModelInfo> techniceWrapper = WrapperBuilder.create(CoEsopModelInfo.class);
		techniceWrapper.eq(CoEsopModelInfo::getId, id);
		CoEsopModelInfo coEsopModelInfo = ServiceFacade.getDaoSupport().find(techniceWrapper);
		return coEsopModelInfo;
	}

	public CoEsopFileInfo getCoEsopFileInfoByFileName(String fileName, String fileVer, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<CoEsopFileInfo> techniceWrapper = WrapperBuilder.create(CoEsopFileInfo.class);
		techniceWrapper.eq(CoEsopFileInfo::getFileName, fileName).eq(CoEsopFileInfo::getFileSize, fileVer);
		CoEsopFileInfo coEsopFileInfo = ServiceFacade.getDaoSupport().find(techniceWrapper);
		return coEsopFileInfo;
	}

	public int getIsNotExistsCoEsopInfo(String fileId, String dataAuth, String fileVer, String id) {
		IWrapper<CoEsopInfo> wrapper = WrapperBuilder.create(CoEsopInfo.class);
		wrapper.eq(CoEsopInfo::getFileId, fileId).eq(CoEsopInfo::getFileVer, fileVer)
				.eq(CoEsopInfo::getDataAuth, dataAuth).neq(StrKit.isNotBlank(id), CoEsopInfo::getId, id);
		int count = (int) ServiceFacade.getDaoSupport().count(wrapper);
		return count;
	}

	public int existCoEsopModelInfo(String modelCodeId, String dataAuth, String isValid, String isDetault,
			String productStep, String productSide, String groupId, String id) {
		// TODO Auto-generated method stub
		IWrapper<CoEsopModelInfo> wrapper = WrapperBuilder.create(CoEsopModelInfo.class);
		wrapper.eq(CoEsopModelInfo::getModelCodeId, modelCodeId).eq(CoEsopModelInfo::getDataAuth, dataAuth)
				.eq(CoEsopModelInfo::getIsValid, isValid).eq(CoEsopModelInfo::getIsDefault, isDetault)
				.eq(CoEsopModelInfo::getProductStep, productStep).eq(CoEsopModelInfo::getProductSide, productSide)
				.eq(CoEsopModelInfo::getGroupId, groupId).neq(StrKit.isNotBlank(id), CoEsopModelInfo::getId, id);
		int count = (int) ServiceFacade.getDaoSupport().count(wrapper);
		return count;
	}

	public List<CoEsopFileModelInfoSub> getCoEsopFileModelInfoSubByCoEsopInfoId(String fileId, String dataAuth) {
		IWrapper<CoEsopFileModelInfoSub> wrapper = WrapperBuilder.create(CoEsopFileModelInfoSub.class);
		wrapper.eq(CoEsopFileModelInfoSub::getEsopFileId, fileId).eq(CoEsopFileModelInfoSub::getDataAuth, dataAuth);
		List<CoEsopFileModelInfoSub> queryForBean = ServiceFacade.getDaoSupport().queryForBeanList(wrapper);
		return queryForBean;
		// TODO Auto-generated method stub

	}

	public List<CoEsopFileModelInfoSub> getCoEsopFileModelInfoSubByCoEsopInfoModelId(String modelId, String dataAuth) {
		IWrapper<CoEsopFileModelInfoSub> wrapper = WrapperBuilder.create(CoEsopFileModelInfoSub.class);
		wrapper.eq(CoEsopFileModelInfoSub::getEsopModelId, modelId).eq(CoEsopFileModelInfoSub::getDataAuth, dataAuth);
		List<CoEsopFileModelInfoSub> queryForBean = ServiceFacade.getDaoSupport().queryForBeanList(wrapper);
		return queryForBean;
		// TODO Auto-generated method stub

	}

	public List<Map<String, Object>> getCoEsopModelAndBomAndItemInfoById(String esopModelId, String esopInfoId) {
		// TODO Auto-generated method stub
		String sql = "SELECT T.ID,\r\n" + "       T.GROUP_ID,\r\n" + "       T.MODEL_CODE_ID,\r\n"
				+ "       T.PRODUCT_STEP,\r\n" + "       T.PRODUCT_SIDE,\r\n" + "       T3.IS_DEFAULT,\r\n"
				+ "       T3.IS_VALID,\r\n" + "       T1.MODEL_VER \"MODEL_CODE_ID#MODEL_VER\",\r\n"
				+ "       T2.ITEM_CODE \"MODEL_CODE_ID#_CO_ITEM#ITEM_CODE\",\r\n"
				+ "       T2.ITEM_NAME \"MODEL_CODE_ID#_CO_ITEM#ITEM_NAME\",\r\n"
				+ "       T2.ITEM_SPEC \"MODEL_CODE_ID#_CO_ITEM#ITEM_SPEC\" \r\n" + "  FROM T_CO_ESOP_MODEL_INFO T\r\n"
				+ "  LEFT JOIN T_CO_BOM T1\r\n" + "    ON T1.ID = T.MODEL_CODE_ID\r\n" + "  LEFT JOIN T_CO_ITEM T2\r\n"
				+ "    ON T1.ITEM_CODE_ID = T2.ID\r\n"
				+ " LEFT JOIN T_CO_ESOP_FILE_MODEL_INFO_SUB T3 ON T3.ESOP_MODEL_ID = T.ID  "
				+ " WHERE T.ID = ? AND T3.ESOP_FILE_ID = ? ";
		List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(sql, esopModelId,
				esopInfoId);
		return queryForMapList;
	}

	/**
	 * @Description 根据产品料号id获取信息
	 * @param modelCodeId 产品Bom ID
	 * @param dataAuth    组织机构
	 * @return
	 */
	public static List<Map<String, Object>> getCoEsopModelInfoList(String modelCodeId, String dataAuth) {
		String sql = "SELECT\r\n" + "	t2.ITEM_CODE ,t2.ITEM_NAME \r\n" + "FROM\r\n" + "T_CO_ESOP_MODEL_INFO T\r\n"
				+ "LEFT JOIN 	\r\n" + "T_CO_BOM t1\r\n" + "ON t.MODEL_CODE_ID  = t1.ID \r\n"
				+ "LEFT JOIN T_CO_ITEM t2\r\n" + "ON t1.ITEM_CODE_ID = t2.ID \r\n" + "WHERE\r\n"
				+ "	T.MODEL_CODE_ID =:modelCodeId\r\n" + "	AND\r\n" + "	T.DATA_AUTH = :dataAuth";
		Map<String, Object> paramMap = new HashMap<String, Object>();
		paramMap.put("modelCodeId", modelCodeId);
		paramMap.put("dataAuth", dataAuth);
		List<Map<String, Object>> mapList = ServiceFacade.getDaoSupport().queryForMapList(sql, paramMap);
		return mapList;
	}

	public void delCoEsopFileModelInfoSubByFileId(CoEsopFileModelInfoSub coEsopFileModelInfoSub) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().delete(coEsopFileModelInfoSub);
	}

	public int isExistModoelCodeId(String modelCodeId, String dataAuth, String id) {
		// TODO Auto-generated method stub
		IWrapper<CoEsopModelInfo> qIWrapper = WrapperBuilder.create(CoEsopModelInfo.class);
		qIWrapper.eq(CoEsopModelInfo::getModelCodeId, modelCodeId).eq(CoEsopModelInfo::getDataAuth, dataAuth)
				.neq(StrKit.isNotBlank(id), CoEsopModelInfo::getId, id);
		int count = (int) ServiceFacade.getDaoSupport().count(qIWrapper);
		return count;
	}

	public List<Map<String, Object>> getByCoEsopInfoId(String esopFileId) {
		// TODO Auto-generated method stub
		IWrapper<CoEsopInfo> iWrapper = WrapperBuilder.create(CoEsopInfo.class);
		iWrapper.eq(CoEsopInfo::getId, esopFileId);
		List<Map<String, Object>> queryForMapList = ServiceFacade.getDaoSupport().queryForMapList(iWrapper);
		return queryForMapList;
	}

	/**
	 * @Description: 更新 文件信息表 数据
	 * @param coEsopFileInfo
	 * @return void
	 * @version v1.0
	 * @author lgh
	 * @date 2023年3月27日
	 */
	public void updateCoEsopFileInfoById(CoEsopFileInfo coEsopFileInfo) {
		// TODO Auto-generated method stub
		ServiceFacade.getDaoSupport().update(coEsopFileInfo);
	}

	public int isExistEsopInfo(String modelCodeId, String dataAuth, String productStep, String productSide,
			String groupId, String id) {
		// TODO Auto-generated method stub
		IWrapper<CoEsopModelInfo> qIWrapper = WrapperBuilder.create(CoEsopModelInfo.class);
		qIWrapper.eq(CoEsopModelInfo::getModelCodeId, modelCodeId).eq(CoEsopModelInfo::getDataAuth, dataAuth)
				.eq(CoEsopModelInfo::getProductStep, productStep).eq(CoEsopModelInfo::getProductSide, productSide)
				.eq(CoEsopModelInfo::getGroupId, groupId).neq(StrKit.isNotBlank(id), CoEsopModelInfo::getId, id);
		int count = (int) ServiceFacade.getDaoSupport().count(qIWrapper);
		return count;
	}

	public CoEsopModelInfo getCoEsopModelInfo(String modelCodeId, String dataAuth, String productStep,
			String productSide, String groupId) {
		// TODO Auto-generated method stub
		IWrapper<CoEsopModelInfo> qIWrapper = WrapperBuilder.create(CoEsopModelInfo.class);
		qIWrapper.eq(CoEsopModelInfo::getModelCodeId, modelCodeId).eq(CoEsopModelInfo::getDataAuth, dataAuth)
				.eq(CoEsopModelInfo::getProductStep, productStep).eq(CoEsopModelInfo::getProductSide, productSide)
				.eq(CoEsopModelInfo::getGroupId, groupId);
		CoEsopModelInfo esopModeInfo = ServiceFacade.getDaoSupport().queryForBean(qIWrapper);
		return esopModeInfo;
	}

	public void updateIsDefaultFlag(String esopModelId) {

		IWrapper<CoEsopFileModelInfoSub> wrapper = WrapperBuilder.create(CoEsopFileModelInfoSub.class);
		wrapper.eq(CoEsopFileModelInfoSub::getEsopModelId, esopModelId);
		CoEsopFileModelInfoSub sub = new CoEsopFileModelInfoSub();
		sub.setIsDefault("N");
		ServiceFacade.getDaoSupport().update(sub, wrapper);

	}
	
	public CoEsopInfo getCoEsopInfo(String fileId) {
		// TODO Auto-generated method stub
		IWrapper<CoEsopInfo> qIWrapper = WrapperBuilder.create(CoEsopInfo.class);
		qIWrapper.eq(CoEsopInfo::getFileId, fileId);
		CoEsopInfo esopInfo = ServiceFacade.getDaoSupport().queryForBean(qIWrapper);
		return esopInfo;
	}
	
}
