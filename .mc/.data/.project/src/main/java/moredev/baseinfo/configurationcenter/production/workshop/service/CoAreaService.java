package moredev.baseinfo.configurationcenter.production.workshop.service;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
 
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.more.buss.db.common.workstation.WorkStation;
import com.more.buss.db.common.workstation.WorkStationCmd;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.baseinfo.configurationcenter.production.workshop.dao.CoAreaDao;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoAreaCharge;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoAreaDevice;
import moredev.baseinfo.configurationcenter.production.workshop.model.vo.CoAreaVo;
import moredev.configinfo.peoplepermissions.model.entity.CoUserCompetence;
import moredev.configinfo.peoplepermissions.model.entity.CoUserWork;

/**
 * @Description:车间相关服务类
 * @version 1.0
 * @author hqj
 * @date 2022年10月21日 上午11:20:41
 */
@Service
public class CoAreaService {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(CoAreaService.class);
	
	public static final String RESERVOIR_AREA = "2";
	/**
	 * 
	 * @Description: 保存数据
	 * @author hqj
	 * @date 2022年10月21日 上午11:55:07
	 * @param data
	 * @param userPrincipal
	 * @throws IOException
	 * @throws JSONException
	 * @throws IllegalAccessException
	 * @throws IllegalArgumentException
	 */
	public boolean save(JSONObject data, UserPrincipal userPrincipal)
			throws JSONException, IOException, IllegalArgumentException, IllegalAccessException {
		AppToolService appToolService = ServiceFacade.getAppToolService();
		String dataAuth = userPrincipal.getDataAuth();
		CoAreaDao coAreaDao = new CoAreaDao();
		JSONObject coAreaJo = data.getJSONObject("coArea");
		String parentId = "";
		JSONArray parentIdJa = coAreaJo.getJSONArray("parentId");
		if (parentIdJa.length() > 0) {
			parentId = parentIdJa.getString(0);
		}
		coAreaJo.put("parentId", parentId);
		CoArea coArea = JsonKit.fromJson(coAreaJo.toString(), CoArea.class);
		List<CoAreaDevice> coAreaDeviceList = JsonKit.parseJson(data.get("device").toString(), CoAreaDevice.class);
		List<CoAreaCharge> coAreaChargesList = JsonKit.parseJson(data.get("charge").toString(), CoAreaCharge.class);
		appToolService.addSysDefCol(coArea, userPrincipal);
		String areaSn = coArea.getAreaSn();
		String areaType = coArea.getAreaType();
		// 唯一性校验
		coAreaDao.isExist(areaSn, coArea.getDataAuth());
		// 蔡仁雄，bug：37865，不需要给定轨道默认值，页面传什么就是什么
//		if(StringUtils.isBlank(coArea.getTrackType()) || "null".equals(coArea.getTrackType())) {
//			//不是双轨的时候,设置TrackType为s
//			if("N".equals(coArea.getIsTwoTrack())) {
//				coArea.setTrackType("S");
//			}
//		}
		coAreaDao.save(coArea, userPrincipal);

		// 为负责人信息添加区域id及标准字段信息 并保存负责人信息
		for (CoAreaCharge coAreaCharge : coAreaChargesList) {
			appToolService.addSysDefCol(coAreaCharge, userPrincipal);
			coAreaCharge.setAreaId(coArea.getId());

		}
		coAreaDao.saveBatch(coAreaChargesList);
		// 为设备信息添加id及标准字段信息
		for (CoAreaDevice coAreaDevice : coAreaDeviceList) {
			appToolService.addSysDefCol(coAreaDevice, userPrincipal);
			coAreaDevice.setAreaId(coArea.getId());
		}
		coAreaDao.saveBatch(coAreaDeviceList);
		// 自定义字段
		JSONObject options = data.getJSONObject("options");
		JSONArray commandSet = options.getJSONArray("commandSet");
		JSONArray commandUserInfo = options.getJSONArray("commandUserInfo");
		insertCommandSet(userPrincipal, appToolService, coAreaDao, areaSn, commandSet, dataAuth);
		insertCommandUserInfo(userPrincipal, appToolService, dataAuth, coAreaDao, areaSn, commandUserInfo);
		if (RESERVOIR_AREA.equals(areaType)) {
			WorkStation workStation = new WorkStation();
			appToolService.addSysDefCol(workStation, userPrincipal);
			workStation.setTwStationName(coArea.getAreaName());
			workStation.setTwStationId(coArea.getId());
			workStation.setTwStationSn(areaSn);
			workStation.setTwLanguage("A");
			coAreaDao.save(workStation, userPrincipal);
		}
		return true;
	}

	private void insertCommandSet(UserPrincipal userPrincipal, AppToolService appToolService, CoAreaDao coAreaDao,
			String areaSn, JSONArray commandSet,String dataAuth) {
		// 添加工作中心指令
		for (Object object : commandSet) {
			WorkStationCmd workStationCmd = new WorkStationCmd();
			appToolService.addSysDefCol(workStationCmd, userPrincipal);
			workStationCmd.setDataAuth(dataAuth);
			workStationCmd.setTcsCode(object.toString());
			workStationCmd.setTwStationSn(areaSn);
			// 保存工作中心指令 保留userPrincipal后续日志使用
			coAreaDao.save(workStationCmd, userPrincipal);
		}
	}

	private void insertCommandUserInfo(UserPrincipal userPrincipal, AppToolService appToolService, String dataAuth,
			CoAreaDao coAreaDao, String areaSn, JSONArray commandUserInfo) {
		String permissionType = "1";
		for (Object object : commandUserInfo) {
			JSONObject tempJo = (JSONObject) object;
			String userId = tempJo.optString("id");
			String userCompetenceId = coAreaDao.getUserCompetence(userId, permissionType, dataAuth);
			// 无用户权限则添加用户权限
			if ("".equals(userCompetenceId)) {
				CoUserCompetence coUserCompetence = new CoUserCompetence();
				appToolService.addSysDefCol(coUserCompetence, userPrincipal);
				coUserCompetence.setDataAuth(dataAuth);
				coUserCompetence.setPermissionType(permissionType);
				coUserCompetence.setUserId(userId);
				userCompetenceId = coUserCompetence.getId();
				coAreaDao.save(coUserCompetence, userPrincipal);
			}
			// 添加用户工作中心
			CoUserWork coUserWork = new CoUserWork();
			appToolService.addSysDefCol(coUserWork, userPrincipal);
			coUserWork.setDataAuth(dataAuth);
			coUserWork.setCompetenceId(userCompetenceId);
			coUserWork.setWorkCode(areaSn);
			coAreaDao.save(coUserWork, userPrincipal);
		}
	}

	/**
	 * 
	 * @Description:获取数据
	 * @author hqj
	 * @date 2022年10月27日 上午11:43:10
	 * @param id
	 * @param userPrincipal
	 * @return
	 */
	public Map<String, Object> get(String id, UserPrincipal userPrincipal) {
		Map<String, Object> map = new HashMap<String, Object>(5);
		CoAreaDao coAreaDao = new CoAreaDao();
		CoAreaVo coAreaVo = coAreaDao.get(id);
		String areaSn = coAreaVo.getAreaSn();
		map.put("areaInfo", coAreaVo);
		map.put("device", coAreaDao.getCoAreaDeviceList(id, userPrincipal));
		map.put("charge", coAreaDao.getCoAreaChargeList(id, userPrincipal));
		map.put("workUserInfo", coAreaDao.getWorkUserInfoVoList(areaSn, userPrincipal));
		map.put("commandInfo", coAreaDao.getCommandInfo(areaSn, userPrincipal));
		return map;
	}

	/**
	 * 
	 * @Description:数据更新
	 * @author hqj
	 * @date 2022年10月 27日 下午5:13:31
	 * @param data
	 * @param userPrincipal
	 * @throws JSONException
	 * @throws IOException
	 */
	public void update(JSONObject data, UserPrincipal userPrincipal) throws Throwable {
		AppToolService appToolService = ServiceFacade.getAppToolService();
//		String dataAuth = userPrincipal.getDataAuth();
		CoAreaDao coAreaDao = new CoAreaDao();
		JSONObject coAreaJo = data.getJSONObject("coArea");
		String parentId = coAreaJo.optString("parentId");
		JSONArray parentIdJa = coAreaJo.optJSONArray("parentId");
		if (null != parentIdJa && parentIdJa.length() > 0) {
			parentId = parentIdJa.getString(0);
		}
		coAreaJo.put("parentId", parentId);

		CoArea coArea = JsonKit.fromJson(coAreaJo.toString(), CoArea.class);
		LOGGER.info("ztf id===="+ coArea.getId());
		CoArea oldCoArea = coAreaDao.findCoAreaById(coArea.getId());
		String dataAuth = oldCoArea.getDataAuth();
		List<CoAreaDevice> coAreaDeviceList = JsonKit.parseJson(data.get("device").toString(), CoAreaDevice.class);
		List<CoAreaCharge> coAreaChargesList = JsonKit.parseJson(data.get("charge").toString(), CoAreaCharge.class);
		String areaSn = coArea.getAreaSn();
		String areaType = coArea.getAreaType();
		String areaId = coArea.getId();
		appToolService.editSysDefCol(coArea, userPrincipal);
		coAreaDao.updateCoArea(coArea);
		coAreaDao.deleteAreaChargeByAreaId(areaId);
		coAreaDao.deleteAreaDeviceByAreaId(areaId);
		coAreaDao.deleteCommandSetByAreaSn(areaSn, dataAuth);
		coAreaDao.deleteCommandUserInfoByAreaSn(areaSn, dataAuth);
		coAreaDao.deleteWorkStationByAreaSn(areaSn, dataAuth);
		// 自定义字段
		JSONObject options = data.getJSONObject("options");
		// 指令
		JSONArray commandSet = options.getJSONArray("commandSet");
		// 人员权限
		JSONArray commandUserInfo = options.getJSONArray("commandUserInfo");

		// 为负责人信息添加区域id及标准字段信息 并保存负责人信息
		for (CoAreaCharge coAreaCharge : coAreaChargesList) {
			appToolService.addSysDefCol(coAreaCharge, userPrincipal);
			coAreaCharge.setAreaId(coArea.getId());
			coAreaCharge.setDataAuth(dataAuth);
			coAreaDao.save(coAreaCharge, userPrincipal);
		}

		// 为设备信息添加id及标准字段信息
		for (CoAreaDevice coAreaDevice : coAreaDeviceList) {
			appToolService.addSysDefCol(coAreaDevice, userPrincipal);
			coAreaDevice.setAreaId(coArea.getId());
			coAreaDevice.setDataAuth(dataAuth);
			coAreaDao.save(coAreaDevice, userPrincipal);
		}
		insertCommandSet(userPrincipal, appToolService, coAreaDao, areaSn, commandSet, dataAuth);
		insertCommandUserInfo(userPrincipal, appToolService, dataAuth, coAreaDao, areaSn, commandUserInfo);
		if (RESERVOIR_AREA.equals(areaType)) {
			WorkStation workStation = new WorkStation();
			appToolService.addSysDefCol(workStation, userPrincipal);
			workStation.setDataAuth(dataAuth);
			workStation.setTwStationName(coArea.getAreaName());
			workStation.setTwStationId(coArea.getId());
			workStation.setTwStationSn(areaSn);
			workStation.setTwLanguage("A");
			coAreaDao.save(workStation, userPrincipal);
		}
	}

	public CoAreaVo getCoArea(String id, UserPrincipal userPrincipal) {
		CoAreaDao coAreaDao = new CoAreaDao();
		return coAreaDao.get(id);
	}

	public CoArea getCoAreaById(String areaId) {
		CoAreaDao coAreaDao = new CoAreaDao();
		return coAreaDao.findCoAreaById(areaId);
	}
	

	public List<CoArea> getWorkShop(String dataAuth) {
		CoAreaDao coAreaDao = new CoAreaDao();
		return coAreaDao.findWorkShopByDataAuth(dataAuth);
	}
	
	public Boolean checkExitPmMoBase(String id) {
		CoAreaDao coAreaDao = new CoAreaDao();
		return coAreaDao.checkExitPmMoBase(id);
	}
}
