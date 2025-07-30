package moredev.productionctrl.technologymanagement.processflow.dao;

import cn.hutool.core.codec.Base64Decoder;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.orm.model.WhereDto;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.pager.McPager;
import com.more.fw.api.pager.Pager;
import com.more.fw.api.pager.PagingResult;
import com.more.fw.api.storage.exception.StorageException;
import com.more.fw.common.tools.*;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.common.utils.tools.DataUtils;
import moredev.common.cls.commonmode.CommonDao;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroupParam;
import moredev.configinfo.processconfiguration.operationinformation.model.vo.CoGroupVo;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnline;
import moredev.productionctrl.packagemanage.model.entity.CoTechItemRule;
import moredev.productionctrl.technologymanagement.processflow.model.entity.*;
import moredev.productionctrl.technologymanagement.processflow.model.vo.CoTechnicsModelVo;
import moredev.productionctrl.technologymanagement.processflow.model.vo.TechnicsFlowHistoryVo;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItem;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItemSub;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author hqj
 * @version 1.0
 * @Description:TODO
 * @date 2023年1月5日 下午5:41:12
 */
public class TechnicsDao extends CommonDao {
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	 * @param technicsCode
	 * @param dataAuth
	 * @param id
	 * @return
	 * @Description: 根据工艺编码获取工艺主表信息匹配数据数量
	 * @author hqj
	 * @date 2023年1月29日 上午11:14:18
	 */
	public long getTechniceCodeCount(String technicsCode, String dataAuth, String id) {
		IWrapper<CoTechnics> techniceWrapper = WrapperBuilder.create(CoTechnics.class);
		techniceWrapper.eq(CoTechnics::getTechnicsCode, technicsCode).eq(CoTechnics::getDataAuth, dataAuth)
				.neq(StrKit.isNotBlank(id), CoTechnics::getId, id);
		long count = daoSupport.count(techniceWrapper);
		return count;
	}

	public String saveFileInfo(String routJsonImage, String delpath) {
		routJsonImage = routJsonImage.substring(routJsonImage.indexOf(";base64,") + 8);
		Base64Decoder decoder = new Base64Decoder();
		byte[] baseByte = decoder.decode(routJsonImage);
		for (int i = 0; i < baseByte.length; i++) {
			if (baseByte[i] < 0) {
				baseByte[i] += 256;
			}
		}

		InputStream inputStream = new ByteArrayInputStream(baseByte);
		String result = null;
		try {
			IWrapper<CoTechnics> techniceWrapper = WrapperBuilder.create(CoTechnics.class);
			techniceWrapper.eq(StrKit.isNotBlank(delpath), CoTechnics::getTechnicsImg, delpath);
			long count = daoSupport.count(techniceWrapper);
			// 工艺建模和制令单工艺使用同一张图片，呗多次引用，不允许删除
			if (StrKit.isNotBlank(delpath) && count < 2) {
				ServiceFacade.getStorageService().deletePublicFile(delpath);
			}
			result = ServiceFacade.getStorageService().uploadPublicFile(
					FilePathKit.join("/comp/technics/" + DateKit.format(DateKit.currentTime(), "yyyyMMdd"),
							IdKit.simpleUUID() + ".jpg"),
					inputStream, false);
		} catch (StorageException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return result;
	}

	/**
	 * @param id 工艺id
	 * @return
	 * @Description: 根据id获取工艺主表信息匹配的数据
	 * @author hqj
	 * @date 2023年1月29日 上午11:15:10
	 */
	public CoTechnics getTechniceInfoById(String id) {

		return daoSupport.find(id, CoTechnics.class);
	}

	/**
	 * @param productStep
	 * @param productSide
	 * @param dataAuth
	 * @param id
	 * @return
	 * @Description: 根据阶别与面别获取工艺主表信息匹配的数据数量
	 * @author hqj
	 * @date 2023年1月29日 上午11:15:10
	 */
	public long getTechniceCountByStepAndSide(String productStep, String productSide, String dataAuth, String id) {
		IWrapper<CoTechnics> techniceWrapper = WrapperBuilder.create(CoTechnics.class);
		techniceWrapper.eq(CoTechnics::getDefaultFlag, "Y").eq(CoTechnics::getTechType, "0")
				.eq(CoTechnics::getProductStep, productStep).eq(CoTechnics::getProductSide, productSide)
				.eq(CoTechnics::getDataAuth, dataAuth).neq(StrKit.isNotBlank(id), CoTechnics::getId, id);
		long count = daoSupport.count(techniceWrapper);
		return count;
	}

	/**
	 * @param testStep
	 * @param dataAuth
	 * @return
	 * @Description: 根据阶别获取工序信息
	 * @author hqj
	 * @date 2023年1月29日 上午11:16:49
	 */
	public List<CoGroupVo> getAllGroupInfo(String testStep, String dataAuth) {
		String sql = "SELECT T.ID,T.GROUP_CODE,T.GROUP_NAME, " + "T.GROUP_DESC,T.PRODUCT_STEP, "
				+ "T2.VALUE AS PRODUCT_STEP_NAME,T.GROUP_TYPE, " + "T3.VALUE AS GROUP_TYPE_NAME,T.PHOTO_NAME, "
				+ "T.PHOTO_PATH,T.TEST_COUNT  FROM T_CO_GROUP T LEFT JOIN SY_DICT_VAL T2 "
				+ "ON T.PRODUCT_STEP = T2.CODE AND T2.DICT_CODE = 'PRODUCT_STEP' LEFT JOIN SY_DICT_VAL T3 "
				+ "ON T.GROUP_TYPE = T3.CODE  AND T3.DICT_CODE = 'GROUP_TYPE' ";
		List<Object> paramList = new ArrayList<Object>();
		if (StrKit.isBlank(testStep)) {
			sql += "WHERE T.DATA_AUTH = ? ORDER BY T.GROUP_NAME";
			paramList.add(dataAuth);
		} else {
			sql += " WHERE T.PRODUCT_STEP = ? AND T.DATA_AUTH = ? ORDER BY T.GROUP_NAME";
			paramList.add(testStep);
			paramList.add(dataAuth);
		}
		List<CoGroupVo> coGroupVos = daoSupport.queryForBeanList(sql, paramList.toArray(), CoGroupVo.class);
		return coGroupVos;
	}

	/**
	 * @param baseDomain
	 * @Description:对实体类进行更新或插入操作
	 * @author hqj
	 * @date 2023年1月29日 上午11:18:29
	 */
	public void insertOrUpdate(BaseDomain baseDomain) {
		daoSupport.insertOrUpdate(baseDomain);
	}

	/**
	 * @param techId
	 * @param clazz
	 * @return
	 * @Description: 根据主键获取工艺信息主表实体类对象
	 * @author hqj
	 * @date 2023年1月29日 上午11:18:47
	 */
	public CoTechnics findCotechnicsById(String techId, Class<CoTechnics> clazz) {
		CoTechnics coTechnics = daoSupport.find(techId, clazz);
		return coTechnics;
	}

	/**
	 * @param techId
	 * @return
	 * @Description: 根据 工艺信息主表主键获取工艺流程信息表模型实体类对象
	 * @author hqj
	 * @date 2023年1月29日 上午11:20:30
	 */
	public CoTechnicsRoute findCoTechnicsRouteByTechId(String techId) {
		IWrapper<CoTechnicsRoute> qWrapper = WrapperBuilder.create(CoTechnicsRoute.class);
		qWrapper.eq(CoTechnicsRoute::getTechId, techId);
		CoTechnicsRoute coTechnicsRoute = daoSupport.queryForBean(qWrapper);
		return coTechnicsRoute;
	}

	/**
	 * @param techId
	 * @return
	 * @Description: 根据工艺信息主表主键获取工艺流程统计信息表模型实体类对象列表
	 * @author hqj
	 * @date 2023年1月29日 上午11:34:54
	 */
	public List<CoTechnicsRouteCount> findCoTechnicsRouteCountListByTechId(String techId) {
		IWrapper<CoTechnicsRouteCount> qWrapper = WrapperBuilder.create(CoTechnicsRouteCount.class);
		qWrapper.eq(CoTechnicsRouteCount::getTechId, techId);
		List<CoTechnicsRouteCount> coTechnicsRouteCounts = daoSupport.queryForBeanList(qWrapper);
		return coTechnicsRouteCounts;
	}

	/**
	 * @param techId
	 * @return
	 * @Description: 根据工艺信息主表主键获取工艺与产品料号关联信息表业务对象
	 * @author hqj
	 * @date 2023年1月29日 上午11:38:35
	 */
	public List<CoTechnicsModelVo> findCoTechnicsModelVoListByTechId(String techId) {
		String sql = "SELECT T.ID,T.MODEL_CODE_ID,T.TECH_ID,T1.MODEL_VER,T2.ITEM_NAME,T2.ITEM_CODE,T2.ITEM_SPEC FROM T_CO_TECHNICS_MODEL T"
				+ " LEFT JOIN T_CO_BOM T1 ON T.MODEL_CODE_ID = T1.ID"
				+ " LEFT JOIN T_CO_ITEM T2 ON T1.ITEM_CODE_ID = T2.ID" + " WHERE T.TECH_ID = ?";
		List<CoTechnicsModelVo> coTechnicsModelVos = daoSupport.queryForBeanList(sql, new Object[] { techId },
				CoTechnicsModelVo.class);
		return coTechnicsModelVos;
	}

	/**
	 * @param techId
	 * @return
	 * @Description: 根据工艺信息主表主键获取PM_在线制令单信息表模型实体类型数量
	 * @author hqj
	 * @date 2023年1月29日 上午11:39:08
	 */
	public long getMoOnlineCount(String techId) {
		IWrapper<PmMoOnline> qWrapper = WrapperBuilder.create(PmMoOnline.class);
		qWrapper.eq(PmMoOnline::getTechId, techId);
		long count = daoSupport.count(qWrapper);
		return count;
	}

	/**
	 * @param techId
	 * @return
	 * @Description: 根据主键获取工艺信息主表实体类对象
	 * @author hqj
	 * @date 2023年1月29日 上午11:40:06
	 */
	public CoTechnics getCoTechnicsById(String techId) {
		CoTechnics coTechnics = daoSupport.find(techId, CoTechnics.class);
		return coTechnics;
	}

	/**
	 * @param techId
	 * @return
	 * @Description:获取前置工艺为对应工艺主键的数据库数据数量
	 * @author hqj
	 * @date 2023年1月29日 下午1:43:16
	 */
	public long getPreposeTechCount(String techId) {
		IWrapper<CoTechnics> qWrapper = WrapperBuilder.create(CoTechnics.class);
		qWrapper.eq(CoTechnics::getPreposeTech, techId);
		long count = daoSupport.count(qWrapper);
		return count;
	}

	public void deleteCoTechnicsModelByModelCodeId(String modelCodeId) {
		IWrapper<CoTechnicsModel> qWrapper = WrapperBuilder.create(CoTechnicsModel.class);
		qWrapper.eq(CoTechnicsModel::getModelCodeId, modelCodeId);
		daoSupport.delete(qWrapper);
	}

	public void deleteCoTechnicsByTechId(String techId) {
		daoSupport.delete(techId, CoTechnics.class);
	}

	public void deleteRouteParamByTechId(String techId) {
		daoSupport.delete(techId, CoTechnicsRouteParam.class);
	}

	public void deleteCoTechnicsRouteByTechId(String techId) {
		IWrapper<CoTechnicsRoute> dWrapper = WrapperBuilder.create(CoTechnicsRoute.class);
		dWrapper.eq(CoTechnicsRoute::getTechId, techId);
		daoSupport.delete(dWrapper);
	}

	public void deleteCoTechnicsRouteGroupByTechId(String techId) {
		IWrapper<CoTechnicsRouteGroup> dWrapper = WrapperBuilder.create(CoTechnicsRouteGroup.class);
		dWrapper.eq(CoTechnicsRouteGroup::getTechId, techId);
		daoSupport.delete(dWrapper);
	}

	public void deleteCoTechnicsModelByTechId(String techId) {
		IWrapper<CoTechnicsModel> dWrapper = WrapperBuilder.create(CoTechnicsModel.class);
		dWrapper.eq(CoTechnicsModel::getTechId, techId);
		daoSupport.delete(dWrapper);

	}

	public void deleteCoTechnicsRouteControlByTechId(String techId) {
		IWrapper<CoTechnicsRouteControl> dWrapper = WrapperBuilder.create(CoTechnicsRouteControl.class);
		dWrapper.eq(CoTechnicsRouteControl::getTechId, techId);
		daoSupport.delete(dWrapper);
	}

	public void deleteCoTechnicsRouteCountByTechId(String techId) {
		IWrapper<CoTechnicsRouteCount> dWrapper = WrapperBuilder.create(CoTechnicsRouteCount.class);
		dWrapper.eq(CoTechnicsRouteCount::getTechId, techId);
		daoSupport.delete(dWrapper);
	}

	public CoTechnicsRoute getCoTechnicsRouteByTechId(String techId) {
		IWrapper<CoTechnicsRoute> qWrapper = WrapperBuilder.create(CoTechnicsRoute.class);
		qWrapper.eq(CoTechnicsRoute::getTechId, techId);
		CoTechnicsRoute coTechnicsRoute = daoSupport.queryForBean(qWrapper);
		return coTechnicsRoute;
	}

	public List<CoTechnicsRouteGroup> getRouteGroupDataByTechId(String techId) {
		IWrapper<CoTechnicsRouteGroup> qWrapper = WrapperBuilder.create(CoTechnicsRouteGroup.class);
		qWrapper.eq(CoTechnicsRouteGroup::getTechId, techId);
		List<CoTechnicsRouteGroup> routeGroups = daoSupport.queryForBeanList(qWrapper);
		return routeGroups;
	}

	public void deleteRouteGroupsNotInPkList(List<String> pkList, String techId) {
		IWrapper<CoTechnicsRouteGroup> dWrapper = WrapperBuilder.create(CoTechnicsRouteGroup.class);
		dWrapper.eq(CoTechnicsRouteGroup::getTechId, techId).notIn(CoTechnicsRouteGroup::getId, pkList);
		daoSupport.delete(dWrapper);
	}

	public void deleteModelsNotInPkList(List<String> pkList, String techId) {
		IWrapper<CoTechnicsModel> dWrapper = WrapperBuilder.create(CoTechnicsModel.class);
		dWrapper.eq(CoTechnicsModel::getTechId, techId).notIn(CoTechnicsModel::getId, pkList);
		daoSupport.delete(dWrapper);
	}

	public void deleteRouteControlsNotInPkList(List<String> pkList, String techId) {
		IWrapper<CoTechnicsRouteControl> dWrapper = WrapperBuilder.create(CoTechnicsRouteControl.class);
		dWrapper.eq(CoTechnicsRouteControl::getTechId, techId).notIn(CoTechnicsRouteControl::getId, pkList);
		daoSupport.delete(dWrapper);
	}

	public void deleteRouteCountsNotInPkList(List<String> pkList, String techId) {
		IWrapper<CoTechnicsRouteCount> dWrapper = WrapperBuilder.create(CoTechnicsRouteCount.class);
		dWrapper.eq(CoTechnicsRouteCount::getTechId, techId).notIn(CoTechnicsRouteCount::getId, pkList);
		daoSupport.delete(dWrapper);
	}

	/**
	 * 删除工艺流程管控参数信息
	 *
	 * @param pkList 主键列表
	 * @param techId 工艺ID
	 */
	public void deleteRouteParamNotInPkList(List<String> pkList, String techId) {
		IWrapper<CoTechnicsRouteParam> dWrapper = WrapperBuilder.create(CoTechnicsRouteParam.class);
		dWrapper.eq(CoTechnicsRouteParam::getTechId, techId).notIn(CoTechnicsRouteParam::getId, pkList);
		daoSupport.delete(dWrapper);
	}

	public CoTechnicsModel getTechnicsModelByModelCodeId(String modelCodeId) {
		IWrapper<CoTechnicsModel> qWrapper = WrapperBuilder.create(CoTechnicsModel.class);
		qWrapper.eq(CoTechnicsModel::getModelCodeId, modelCodeId);
		List<CoTechnicsModel> coTechnicsModelList = daoSupport.queryForBeanList(qWrapper);
		if (coTechnicsModelList != null && coTechnicsModelList.size() > 0) {
			return coTechnicsModelList.get(0);
		} else {
			return null;
		}
	}

	public CoTechnics getCoTechnicsByStepAndSide(String dataAuth, String productStep, String productSide) {
		IWrapper<CoTechnics> qWrapper = WrapperBuilder.create(CoTechnics.class);
		qWrapper.eq(CoTechnics::getDataAuth, dataAuth).eq(CoTechnics::getProductStep, productStep)
				.eq(CoTechnics::getProductSide, productSide).eq(CoTechnics::getDefaultFlag, "Y");
		CoTechnics coTechnics = daoSupport.queryForBean(qWrapper);
		return coTechnics;
	}

	public CoTechnicsRoute getTechnicsRouteByTechId(String techId) {
		IWrapper<CoTechnicsRoute> qWrapper = WrapperBuilder.create(CoTechnicsRoute.class);
		qWrapper.eq(CoTechnicsRoute::getTechId, techId);
		CoTechnicsRoute coTechnicsRoute = daoSupport.find(qWrapper);
		return coTechnicsRoute;
	}

	public List<TechnicsFlowHistoryVo> getFlowHistoryList(String techId) {
		String sql = "SELECT T2.NAME AS USER_NAME,T1.EDIT_TIME, T1.ID "
				+ "FROM T_CO_TECHNICS_ROUTE_LOG T1 LEFT JOIN SY_USER T2 "
				+ "ON T1.EDIT_USER = T2.ID WHERE T1.TECH_ID = ?   ORDER BY T1.EDIT_TIME DESC";
		List<TechnicsFlowHistoryVo> flowHistoryVos = daoSupport.queryForBeanList(sql, new Object[] { techId },
				TechnicsFlowHistoryVo.class);
		return flowHistoryVos;
	}

	public CoTechnicsRouteLog getCoTechnicsRouteLogById(String id) {

		return daoSupport.find(id, CoTechnicsRouteLog.class);
	}

	public PagingResult<CoTechnics> queryTechnicsInfo(List<WhereDto> list, String dataAuth, String userId,
			McPager mcPager, String sortColOrders, String sortColNo) {
		String sql = " SELECT T.ID,T.DATA_AUTH,T.TECHNICS_CODE,T.TECHNICS_NAME,T.MO_NUMBER, "
				+ " T.PRODUCT_STEP,T.PRODUCT_SIDE,T.PREPOSE_TECH, "
				+ " T.DEFAULT_FLAG,T.VALID_FLAG, T4.NAME AS CREATE_USER,T.CREATE_TIME,"
				+ " T5.NAME AS EDIT_USER,T.EDIT_TIME " + " FROM T_CO_TECHNICS T "
				+ " LEFT JOIN SY_USER T4 ON T.CREATE_USER = T4.ID  " + " LEFT JOIN SY_USER T5 ON T.EDIT_USER = T5.ID ";
		String sqlWhere = " WHERE 1=1 ";
		String leftSql = " LEFT JOIN T_CO_TECHNICS_MODEL T1 " + " ON t1.TECH_ID = t.id " + " LEFT JOIN T_CO_BOM T2"
				+ " ON T2.ID = T1.MODEL_CODE_ID " + " LEFT JOIN T_CO_ITEM T3 " + " ON T2.ITEM_CODE_ID = T3.ID ";

		boolean leftFlag = false;
		Map<String, Object> paramMap = new HashMap<String, Object>();
		if (list != null && list.size() > 0) {
			for (WhereDto whereDto : list) {
				if (StringUtils.isNoneBlank(whereDto.getPageSearchColNo())) {
					if (whereDto.getPageSearchColNo().trim().equals("createTime")) {
						String[] createTime = (String[]) whereDto.getPageSearchValue();
						if (StringUtils.isNotBlank(createTime[0])) {
							whereDto.setPageSearchCom(">=");
							Timestamp alarmEndTime = Timestamp.valueOf(createTime[0]);
							whereDto.setPageSearchValue(alarmEndTime);
							sqlWhere += " AND T.CREATE_TIME " + DataUtils.getWhereCaseByMap(whereDto, paramMap);
						}
						if (StringUtils.isNotBlank(createTime[1])) {
							whereDto.setPageSearchCom("<=");
							Timestamp alarmEndTime = Timestamp.valueOf(createTime[1]);
							whereDto.setPageSearchValue(alarmEndTime);
							sqlWhere += " AND T.CREATE_TIME " + DataUtils.getWhereCaseByMap(whereDto, paramMap);
						}
					}

					if (whereDto.getPageSearchColNo().trim().equals("technicsCode")) {
						if (StringUtils.isNoneBlank(whereDto.getPageSearchCom())) {
							sqlWhere += " AND T.TECHNICS_CODE " + DataUtils.getWhereCaseByMap(whereDto, paramMap);
						}
					}

					if (whereDto.getPageSearchColNo().trim().equals("technicsName")) {
						if (StringUtils.isNoneBlank(whereDto.getPageSearchCom())) {
							sqlWhere += " AND T.TECHNICS_NAME " + DataUtils.getWhereCaseByMap(whereDto, paramMap);
						}
					}

					if (whereDto.getPageSearchColNo().trim().equals("productStep")) {
						if (StringUtils.isNoneBlank(whereDto.getPageSearchCom())) {
							sqlWhere += " AND T.PRODUCT_STEP " + DataUtils.getWhereCaseByMap(whereDto, paramMap);
						}
					}

					if (whereDto.getPageSearchColNo().trim().equals("productSide")) {
						if (StringUtils.isNoneBlank(whereDto.getPageSearchCom())) {
							sqlWhere += " AND T.PRODUCT_SIDE " + DataUtils.getWhereCaseByMap(whereDto, paramMap);
						}
					}
					if (whereDto.getPageSearchColNo().trim().equals("validFlag")) {
						if (StringUtils.isNoneBlank(whereDto.getPageSearchCom())) {
							sqlWhere += " AND T.VALID_FLAG " + DataUtils.getWhereCaseByMap(whereDto, paramMap);
						}
					}
					if (whereDto.getPageSearchColNo().trim().equals("preposeTech")) {
						if (StringUtils.isNoneBlank(whereDto.getPageSearchCom())) {
							sqlWhere += " AND T.PREPOSE_TECH " + DataUtils.getWhereCaseByMap(whereDto, paramMap);
						}
					}

					if (whereDto.getPageSearchColNo().trim().equals("techType")) {
						if (StringUtils.isNoneBlank(whereDto.getPageSearchCom())) {
							sqlWhere += " AND T.TECH_TYPE " + DataUtils.getWhereCaseByMap(whereDto, paramMap);
						}
					}

					if (whereDto.getPageSearchColNo().trim().equals("moNumber")) {
						if (StringUtils.isNoneBlank(whereDto.getPageSearchCom())) {
							sqlWhere += " AND T.MO_NUMBER " + DataUtils.getWhereCaseByMap(whereDto, paramMap);
						}
					}

					if (whereDto.getPageSearchColNo().trim().equals("itemCodeId")) {
						if (StringUtils.isNoneBlank(whereDto.getPageSearchCom())) {
							leftFlag = true;
							sqlWhere += " AND T3.ITEM_CODE " + DataUtils.getWhereCaseByMap(whereDto, paramMap);
						}
					}

					if (whereDto.getPageSearchColNo().trim().equals("modelVer")) {
						if (StringUtils.isNoneBlank(whereDto.getPageSearchCom())) {
							leftFlag = true;
							sqlWhere += " AND T2.MODEL_VER " + DataUtils.getWhereCaseByMap(whereDto, paramMap);
						}
					}

				}
			}
		}
		if (StrKit.isNotBlank(dataAuth)) {
			sqlWhere += " AND T.DATA_AUTH = :dataAuth";
			paramMap.put("dataAuth", dataAuth);
		} else {
			sqlWhere += " AND T.DATA_AUTH IN (SELECT DEPT_ID FROM SY_DATA_AUTH WHERE USER_ID =:userId)";
			paramMap.put("userId", userId);
		}
		if (leftFlag) {
			sql += leftSql;
		}
		String orderSql = "";
		if (StrKit.isNotBlank(sortColNo)) {
			String[] sortColOrderArr = sortColOrders.split(",");
			String[] sortColNoArr = sortColNo.split(",");
			for (int i = 0; i < sortColOrderArr.length; i++) {
				if (StrKit.isBlank(orderSql)) {
					orderSql = " ORDER BY  " + " T." + sortColNoArr[i] + " " + sortColOrderArr[i];
				} else {
					orderSql += " , " + " T." + sortColNoArr[i] + " " + sortColOrderArr[i];
				}
			}
		}
		Pager pager = Pager.byPage(mcPager.getOffset(), mcPager.getLimit());
		return daoSupport.pageForBeanList(sql + sqlWhere + orderSql, paramMap, pager, CoTechnics.class);
	}

	public List<CoGroupParam> findCoGroupParamByGroupId(String id) {
		// TODO Auto-generated method stub
		IWrapper<CoGroupParam> qWrapper = WrapperBuilder.create(CoGroupParam.class);
		qWrapper.eq(CoGroupParam::getGroupId, id);
		return daoSupport.findAll(qWrapper);
	}

	public long findCoGroupParamByCode(String paramCode, String dataAuth) {
		// TODO Auto-generated method stub
		IWrapper<CoGroupParam> wrapper = WrapperBuilder.create(CoGroupParam.class);
		wrapper.eq(CoGroupParam::getParamCode, paramCode).eq(CoGroupParam::getDataAuth, dataAuth);
		return daoSupport.count(wrapper);
	}

	public void delCoGroupParamById(String groupId) {
		// TODO Auto-generated method stub
		IWrapper<CoGroupParam> wrapper = WrapperBuilder.create(CoGroupParam.class);
		wrapper.eq(CoGroupParam::getGroupId, groupId);
		daoSupport.delete(wrapper);
	}

	public Set<String> findHasBranchCoItemIdListByTechID(String techId) {
		IWrapper<CoTechnicsBranchProcess> wrapper = WrapperBuilder.create(CoTechnicsBranchProcess.class);
		wrapper.eq(CoTechnicsBranchProcess::getTechId, techId);
		List<CoTechnicsBranchProcess> all = daoSupport.findAll(wrapper);
		Set<String> collect = new HashSet<String>();
		if (!all.isEmpty()) {
			collect = all.stream().map(item -> item.getGroupId()).collect(Collectors.toSet());
		}
		return collect;
	}

	
	@Transactional(rollbackFor = Throwable.class)
	public void deleteByGroupIdAndTechId(String[] idArray, String techId) {
		List<String> deleteBranchProcessIdList = new ArrayList<>();
		List<String> deleteTechItemRuleIdList = new ArrayList<>();
		List<String> deleteTechItemIdList = new ArrayList<>();
		List<String> deleteTechItemSubIdList = new ArrayList<>();
		for (int i = 0; i < idArray.length; i++) {
			String id = idArray[i];
			IWrapper<CoTechnicsBranchProcess> coTechnicsBranchProcessIWrapper = WrapperBuilder
					.create(CoTechnicsBranchProcess.class);
			coTechnicsBranchProcessIWrapper.eq(CoTechnicsBranchProcess::getGroupId, id);
			coTechnicsBranchProcessIWrapper.eq(CoTechnicsBranchProcess::getTechId, techId);
			List<CoTechnicsBranchProcess> coTechnicsBranchProcessList = daoSupport
					.findAll(coTechnicsBranchProcessIWrapper);
			for (CoTechnicsBranchProcess branchProcess : coTechnicsBranchProcessList) {
				if (branchProcess != null) {
					deleteBranchProcessIdList.add(branchProcess.getId());
					if (branchProcess.getTechItemRuleId() != null) {
						deleteTechItemRuleIdList.add(branchProcess.getTechItemRuleId());
					}
					if (branchProcess.getTechItemId() != null) {
						getTechItemIdList(branchProcess, deleteTechItemIdList);
					}
				}
			}
		}
		for (String techItemId : deleteTechItemIdList) {
			IWrapper<CoTechItemSub> coTechItemSubIWrapper = WrapperBuilder.create(CoTechItemSub.class);
			coTechItemSubIWrapper.eq(CoTechItemSub::getTiId, techItemId);
			List<CoTechItemSub> coTechItemSubList = daoSupport.findAll(coTechItemSubIWrapper);
			for (CoTechItemSub coTechItemSub : coTechItemSubList) {
				if (coTechItemSub != null) {
					deleteTechItemSubIdList.add(coTechItemSub.getId());
				}
			}
		}
		daoSupport.delete(CoTechnicsBranchProcess.class, getStringArray(deleteBranchProcessIdList));
		daoSupport.delete(CoTechItemRule.class, getStringArray(deleteTechItemRuleIdList));
		daoSupport.delete(CoTechItem.class, getStringArray(deleteTechItemIdList));
		daoSupport.delete(CoTechItemSub.class, getStringArray(deleteTechItemSubIdList));
	}

	private void getTechItemIdList(CoTechnicsBranchProcess branchProcess, List<String> list) {
		if (branchProcess.getTechItemId() != null && !branchProcess.getTechItemId().isEmpty()) {
			String[] array = branchProcess.getTechItemId().split(",");

			for (int i = 0; i < array.length; i++) {
				String value = array[i].trim();
				if (!value.isEmpty() || i == array.length - 1) {
					list.add(value);
				}
			}
		}
	}

	public String[] getStringArray(List<String> list) {
		String[] array = new String[list.size()];
		list.toArray(array);
		return array;
	}

	public List<String> findAllBranchProcessByTechId(String techId) {
		List<String> list = new ArrayList<>();
		IWrapper<CoTechnicsBranchProcess> coTechnicsBranchProcessIWrapper = WrapperBuilder
				.create(CoTechnicsBranchProcess.class);
		coTechnicsBranchProcessIWrapper.eq(CoTechnicsBranchProcess::getTechId, techId);
		List<CoTechnicsBranchProcess> coTechnicsBranchProcessList = daoSupport.findAll(coTechnicsBranchProcessIWrapper);
		for (CoTechnicsBranchProcess branchProcess : coTechnicsBranchProcessList) {
			list.add(branchProcess.getId());
		}
		return list;
	}

	/**
	 * 2024/04/19 lj #37129 根据产品ID获取产品与工艺路线关联信息
	 * 2024/08/01 lj #39684 增加生产阶别和生产面别做为查询条件   
	 *
	 * @param modelCodeId
	 * @return
	 */
	public CoTechnicsModel getModelByModelCodeId(String modelCodeId, String productStep, String productSide) {

		Map<String, Object> paramMap = new HashMap<>();
		paramMap.put("modelCodeId", modelCodeId);
		paramMap.put("productStep", productStep);
		paramMap.put("productSide", productSide);
		String sql = "SELECT T1.ID,\n" +
				"\tT1.DEPT_ID,\n" +
				"\tT1.CREATE_USER,\n" +
				"\tT1.CREATE_TIME,\n" +
				"\tT1.EDIT_USER,\n" +
				"\tT1.EDIT_TIME,\n" +
				"\tT1.DATA_AUTH,\n" +
				"\tT1.MEMO,\n" +
				"\tT1.TECH_ID,\n" +
				"\tT1.MODEL_CODE_ID,\n" +
				"\tT1.DATA_VERSION \n" +
				"FROM\n" +
				"\tT_CO_TECHNICS_MODEL T1\n" +
				"\tINNER JOIN T_CO_TECHNICS T2 ON T1.TECH_ID = T2.ID \n" +
				"WHERE 1 = 1\n" +
				"\tAND T2.TECH_TYPE = '0'\n" +
				"\tAND T2.VALID_FLAG = 'Y'\n" +
				"\tAND MODEL_CODE_ID = :modelCodeId \n" +
				"\tAND PRODUCT_STEP = :productStep \n" +
				"\tAND PRODUCT_SIDE = :productSide ";
		List<CoTechnicsModel> coTechnicsModelList = daoSupport.queryForBeanList(sql, paramMap, CoTechnicsModel.class);
		// 判断是否有数据
		if (ObjectKit.isNotEmpty(coTechnicsModelList) && !coTechnicsModelList.isEmpty()) {
			return coTechnicsModelList.get(0);
		} else {
			return null;
		}
	}
	
	 public void deleteCoTechnicsModel(String modelCodeId, String productSide,String productStep){
	        String sql = " DELETE FROM T_CO_TECHNICS_MODEL TA1\r\n" + 
	        		" WHERE TA1.ID IN (SELECT T1.ID\r\n" + 
	        		"                    FROM T_CO_TECHNICS_MODEL T1\r\n" + 
	        		"                    JOIN T_CO_TECHNICS T2\r\n" + 
	        		"                      ON T1.TECH_ID = T2.ID\r\n" + 
	        		"                   WHERE T1.MODEL_CODE_ID = ?\r\n" + 
	        		"                     AND T2.PRODUCT_STEP = ?\r\n" + 
	        		"                     AND T2.PRODUCT_SIDE = ?)";
	        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	        daoSupport.executeSQL(sql,modelCodeId,productStep,productSide);
	    }
}
