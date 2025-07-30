package moredev.productionctrl.technologymanagement.processflow.service;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroupParam;
import moredev.configinfo.processconfiguration.operationinformation.model.vo.CoGroupVo;
import moredev.productionctrl.technologymanagement.processflow.dao.TechnicsDao;
import moredev.productionctrl.technologymanagement.processflow.model.entity.*;
import moredev.productionctrl.technologymanagement.processflow.model.vo.CoTechnicsModelVo;
import moredev.productionctrl.technologymanagement.processflow.model.vo.TechnicsFlowHistoryVo;
import moredev.productionctrl.technologymanagement.processflow.model.vo.TechnicsInfoVo;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年1月5日 下午5:41:01
 */
@Service
public class TechnicsService {
	
	private TechnicsDao technicsDao = new TechnicsDao();

	public void validateTechniceCode(String technicsCode, String dataAuth, String id) {
		long count = technicsDao.getTechniceCodeCount(technicsCode, dataAuth, id);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("工艺编码已存在", "default_module"));
		}
	}

	public void validateStepAndSide(String productStep, String productSide, String dataAuth, String id) {
		long count = technicsDao.getTechniceCountByStepAndSide(productStep, productSide, dataAuth, id);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("同一面别阶别下已存在默认工艺", "default_module"));
		}
	}
	
	public void validateReflowGroup(JSONArray coTechnicsRouteGroupList) {
		Map<String, String> groupMap = new HashMap<String, String>();
		for (int j = 0; j < coTechnicsRouteGroupList.length(); j++) {
			JSONObject routeObj = coTechnicsRouteGroupList.getJSONObject(j);
			if (!routeObj.optBoolean("reflowGroup")) {
				groupMap.put(routeObj.optString("groupCode"), routeObj.optString("groupCode"));
			}
		}
		//校验回流工序的源头是否被删除
		for (int j = 0; j < coTechnicsRouteGroupList.length(); j++) {
			JSONObject routeObj = coTechnicsRouteGroupList.getJSONObject(j);
			String groupName = routeObj.optString("groupName");
			if (routeObj.optBoolean("reflowGroup")) {
				if(!groupMap.containsKey(routeObj.optString("groupCode"))) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("回流工序原工序不存在，不允许保存！", "default_module"));
				}
			}
		}
	}

	public void validateTechniceGroupCode(String technicsCode, String dataAuth, String id) {
		long count = technicsDao.getTechniceCodeCount(technicsCode, dataAuth, id);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("工艺编码已存在", "default_module"));
		}
	}
	
	public List<CoGroupVo> getAllGroupInfo(String testStep, String dataAuth) {
		List<CoGroupVo> coGroupVos = technicsDao.getAllGroupInfo(testStep, dataAuth);
		return coGroupVos;
	}

	public void save(BaseDomain baseDomain) {
		technicsDao.save(baseDomain);
	}

	public void saveBatch(List<? extends BaseDomain> baseDomains)
			throws IllegalArgumentException, IllegalAccessException {
		technicsDao.saveBatch(baseDomains);
	}

	public void saveOrUpdate(BaseDomain baseDomain) {
		technicsDao.insertOrUpdate(baseDomain);
	}

	public void saveOrUpdate(List<? extends BaseDomain> baseDomains) {
		for (int i = 0; i < baseDomains.size(); i++) {
			BaseDomain baseDomain = baseDomains.get(i);
			saveOrUpdate(baseDomain);
		}
	}

	public TechnicsInfoVo getTechnicsInfo(String techId, UserPrincipal userPrincipal) {
		TechnicsInfoVo technicsInfoVo = new TechnicsInfoVo();
		CoTechnics coTechnics = technicsDao.findCotechnicsById(techId, CoTechnics.class);
		CoTechnicsRoute coTechnicsRoute = technicsDao.findCoTechnicsRouteByTechId(techId);
		List<CoTechnicsRouteCount> coTechnicsRouteCounts = technicsDao.findCoTechnicsRouteCountListByTechId(techId);
		List<CoTechnicsModelVo> coTechnicsModelVos = technicsDao.findCoTechnicsModelVoListByTechId(techId);
		Set<String> hasBranchCoItemIdList = technicsDao.findHasBranchCoItemIdListByTechID(techId);
		technicsInfoVo.setCoTechnics(coTechnics);
		technicsInfoVo.setCoTechnicsRoute(coTechnicsRoute);
		technicsInfoVo.setCoTechnicsRouteCounts(coTechnicsRouteCounts);
		technicsInfoVo.setCoTechnicsModelVos(coTechnicsModelVos);
		technicsInfoVo.setHasBranchCoItemIdList(hasBranchCoItemIdList);
		return technicsInfoVo;
	}

	public long getMoOnlineCount(String techId) {
		long count = technicsDao.getMoOnlineCount(techId);
		return count;
	}

	public CoTechnics getTechnicsById(String techId) {
		CoTechnics coTechnics = technicsDao.getCoTechnicsById(techId);
		return coTechnics;
	}

	public long getPreposeTechCount(String techId) {
		long count = technicsDao.getPreposeTechCount(techId);
		return count;
	}

	public void deleteCoTechnicsModelByModelCodeId(String modelCodeId) {
		technicsDao.deleteCoTechnicsModelByModelCodeId(modelCodeId);
	}

	public void deleteByTechnicsIds(JSONArray ids) {
		for (int i = 0; i < ids.length(); i++) {
			String techId = ids.getString(i);
			technicsDao.deleteCoTechnicsRouteByTechId(techId);
			technicsDao.deleteCoTechnicsRouteGroupByTechId(techId);
			technicsDao.deleteCoTechnicsModelByTechId(techId);
			technicsDao.deleteCoTechnicsRouteControlByTechId(techId);
			technicsDao.deleteCoTechnicsRouteCountByTechId(techId);
			technicsDao.deleteCoTechnicsByTechId(techId);
			technicsDao.deleteRouteParamByTechId(techId);
			List<String> allBranchProcessByTechId = technicsDao.findAllBranchProcessByTechId(techId);
			technicsDao.deleteByGroupIdAndTechId(technicsDao.getStringArray(allBranchProcessByTechId), techId);
		}
	}

	public String getRouteJsonInfo(String techId) {
		CoTechnicsRoute coTechnicsRoute = technicsDao.getCoTechnicsRouteByTechId(techId);
		String routeJson = coTechnicsRoute.getRouteJson();
		return routeJson;
	}

	public Map<String, String> initRouteGroupDataDict(String techId) {
		List<CoTechnicsRouteGroup> groupDataList = technicsDao.getRouteGroupDataByTechId(techId);
		Map<String, String> dictMap = new HashMap<String, String>();
		for (CoTechnicsRouteGroup coTechnicsRouteGroup : groupDataList) {
			dictMap.put(coTechnicsRouteGroup.getId(), coTechnicsRouteGroup.getId());
		}
		return dictMap;
	}

	public void deleteTechnicsInfoNotInPkList(List<String> pkList, String techId) {
		technicsDao.deleteRouteGroupsNotInPkList(pkList, techId);
		technicsDao.deleteModelsNotInPkList(pkList, techId);
		technicsDao.deleteRouteControlsNotInPkList(pkList, techId);
		technicsDao.deleteRouteCountsNotInPkList(pkList, techId);
		//删除工艺流程管控参数信息
		technicsDao.deleteRouteParamNotInPkList(pkList, techId);
	}

	public CoTechnicsRoute getTechnicsWithProjectBase(String modelCodeId, String productStep, String productSide,
			String dataAuth) {

		CoTechnicsModel coTechnicsModel = null;
		if (StrKit.isNotBlank(modelCodeId)) {
			// 2024/04/19 lj #37129 更新查询方法  
			coTechnicsModel = technicsDao.getModelByModelCodeId(modelCodeId, productStep, productSide);
		}
		CoTechnicsRoute coTechnicsRoute = null;
		CoTechnics coTechnics = null;
		if(null != coTechnicsModel ) {
			coTechnics = technicsDao.getCoTechnicsById(coTechnicsModel.getTechId());
			if (!productStep.equals(coTechnics.getProductStep()) || !productSide.equals(coTechnics.getProductSide())) {
				coTechnics = technicsDao.getCoTechnicsByStepAndSide(dataAuth, productStep,
						productSide);
			}
		}else {
			coTechnics = technicsDao.getCoTechnicsByStepAndSide(dataAuth, productStep,
					productSide);
		}
		if(null != coTechnics) {
			coTechnicsRoute = technicsDao.getTechnicsRouteByTechId(coTechnics.getId());
		}
		return coTechnicsRoute;
	}

	public List<CoTechnicsModelVo> findCoTechnicsModelVoListByTechId(String techId) {
		return technicsDao.findCoTechnicsModelVoListByTechId(techId);
	}

	public List<TechnicsFlowHistoryVo> getFlowHistoryList(String techId) {
		return technicsDao.getFlowHistoryList(techId);
	}

	public CoTechnicsRouteLog getCoTechnicsRouteLog(String id) {
		return technicsDao.getCoTechnicsRouteLogById(id);
	}

	public CoTechnicsRoute getCoTechnicsRouteByTechId(String id) {
		return technicsDao.findCoTechnicsRouteByTechId(id);
	}

	public List<CoGroupParam> getCoGroupParamByGroupId(String id) {
		return technicsDao.findCoGroupParamByGroupId(id);
	}


	public String saveCoGroupParamInfo(List<CoGroupParam> coGroupParams, String groupId, String groupCode,
			UserPrincipal userPrincipal) {
		// TODO Auto-generated method stub
		long count = 0;
		technicsDao.delCoGroupParamById(groupId);
		for (CoGroupParam coGroupParam : coGroupParams) {
			count = technicsDao.findCoGroupParamByCode(coGroupParam.getParamCode(), userPrincipal.getDataAuth());
			if (count > 0) {
				break;
			}
			coGroupParam.setGroupId(groupId);
			coGroupParam.setGroupCode(groupCode);
			coGroupParam.setCreateUser(userPrincipal.getDataAuth());
			coGroupParam.setDeptId(userPrincipal.getDeptId());
			coGroupParam.setId(IdKit.simpleUUID());
			coGroupParam.setCreateTime(DateKit.currentTime());
			ServiceFacade.getAppToolService().addSysDefCol(coGroupParam, userPrincipal);
		}
		if (count > 0) {
			return ServiceFacade.getMessageSource().getProText("NG:参数编码已存在", "default_module");
		}
		try {
			technicsDao.saveBatch(coGroupParams);
		} catch (IllegalArgumentException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		} catch (IllegalAccessException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return ServiceFacade.getMessageSource().getProText("OK:新增成功", "default_module");
	}


	public void deleteByGroupIdAndTechId(String[] idArray, String techId) {
		technicsDao.deleteByGroupIdAndTechId(idArray, techId);
	}
	
	public void deleteCoTechnicsModel(String modelCodeId, String productSide,String productStep) {
		technicsDao.deleteCoTechnicsModel(modelCodeId,productSide,productStep);
	}
}

