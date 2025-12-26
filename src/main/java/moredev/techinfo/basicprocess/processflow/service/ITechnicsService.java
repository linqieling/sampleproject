package moredev.techinfo.basicprocess.processflow.service;

import java.util.List;
import java.util.Map;

import org.json.JSONArray;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.sdk.mvc.service.BaseService;

import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroupParam;
import moredev.configinfo.processconfiguration.operationinformation.model.vo.CoGroupVo;
import moredev.techinfo.basicprocess.processflow.model.entity.CoTechnics;
import moredev.techinfo.basicprocess.processflow.model.entity.CoTechnicsRoute;
import moredev.techinfo.basicprocess.processflow.model.entity.CoTechnicsRouteLog;
import moredev.techinfo.basicprocess.processflow.model.vo.CoTechnicsModelVo;
import moredev.techinfo.basicprocess.processflow.model.vo.TechnicsFlowHistoryVo;
import moredev.techinfo.basicprocess.processflow.model.vo.TechnicsInfoVo;

/**
 * @Description:TODO
 * @version 1.0
 * @author hqj
 * @date 2023年1月5日 下午5:41:01
 */

public interface ITechnicsService extends BaseService<CoTechnics> {
	

	public void validateTechniceCode(String technicsCode, String dataAuth, String id);

	public void validateStepAndSide(String productStep, String productSide, String dataAuth, String id);
	
	public void validateReflowGroup(JSONArray coTechnicsRouteGroupList);

	public void validateTechniceGroupCode(String technicsCode, String dataAuth, String id);
	
	public List<CoGroupVo> getAllGroupInfo(String testStep, String dataAuth);

	public void save(BaseDomain baseDomain);

	public void insertBatch(List<? extends BaseDomain> baseDomains);

	public void saveOrUpdate(BaseDomain baseDomain);

	public void saveOrUpdate(List<? extends BaseDomain> baseDomains);

	public TechnicsInfoVo getTechnicsInfo(String techId, UserPrincipal userPrincipal);

	public long getMoOnlineCount(String techId);

	public CoTechnics getTechnicsById(String techId);

	public long getPreposeTechCount(String techId);

	public void deleteCoTechnicsModelByModelCodeId(String modelCodeId);

	public void deleteByTechnicsIds(JSONArray ids);

	public String getRouteJsonInfo(String techId);

	public Map<String, String> initRouteGroupDataDict(String techId);

	public void deleteTechnicsInfoNotInPkList(List<String> pkList, String techId);

	public CoTechnicsRoute getTechnicsWithProjectBase(String modelCodeId, String productStep, String productSide,
			String dataAuth);

	public List<CoTechnicsModelVo> findCoTechnicsModelVoListByTechId(String techId);

	public List<TechnicsFlowHistoryVo> getFlowHistoryList(String techId);

	public CoTechnicsRouteLog getCoTechnicsRouteLog(String id);

	public CoTechnicsRoute getCoTechnicsRouteByTechId(String id);

	public List<CoGroupParam> getCoGroupParamByGroupId(String id);


	public String saveCoGroupParamInfo(List<CoGroupParam> coGroupParams, String groupId, String groupCode,
			UserPrincipal userPrincipal);


	public void deleteByGroupIdAndTechId(String[] idArray, String techId);

	public void deleteCoTechnicsModel(String modelCodeId, String productSide, String productStep, String techType);

	<T> T checkCoTechnicsModel(String requestPostData);

	<T> T delTechnicsInfo(String requestPostData, UserPrincipal userPrincipal);

	<T> T getBarcodeRuleListByCodeId(String requestPostData);

	<T> T getBranchProcessInfoList(String requestPostData);

	<T> T queryTechnicsInfo(ModelRequestContext context);

	<T> T saveBranchProcessList(String requestPostData, UserPrincipal userPrincipal);

	<T> T saveGroupParamInfo(String requestPostData, UserPrincipal userPrincipal);

	<T> T saveTenchnicsInfo(String requestPostData, UserPrincipal userPrincipal);

	<T> T updateTenchnicsInfo(String requestPostData, UserPrincipal userPrincipal);

	public Map<String, Object> getTechPhotoInit(String id);
}

