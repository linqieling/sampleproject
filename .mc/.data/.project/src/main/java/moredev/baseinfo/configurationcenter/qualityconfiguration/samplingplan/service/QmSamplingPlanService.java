package moredev.baseinfo.configurationcenter.qualityconfiguration.samplingplan.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONObject;

import com.more.buss.db.baseinfo.qm.sample.QmSamplingDetail;
import com.more.buss.db.baseinfo.qm.sample.QmSamplingPlan;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.util.log.BussLogger;

import moredev.baseinfo.configurationcenter.qualityconfiguration.samplingplan.dao.QmSamplingPlanDao;
import moredev.baseinfo.configurationcenter.qualityconfiguration.samplingplan.model.vo.QmSamplingDetailVo;
import moredev.baseinfo.configurationcenter.qualityconfiguration.samplingplan.model.vo.QmSamplingPlanVo;

/**
 * @Description:抽样方案服务类
 * @version 1.0
 * @author hqj
 * @date 2022年11月4日 下午4:09:13
 */
public class QmSamplingPlanService {

	public QmSamplingPlanVo get(String id, UserPrincipal userPrincipal) {
		QmSamplingPlanDao qmSamplingPlanDao = new QmSamplingPlanDao();
		QmSamplingPlanVo qmSamplingPlanVo = qmSamplingPlanDao.get(id, userPrincipal);
		if (null != qmSamplingPlanVo) {
			List<QmSamplingDetailVo> qmSamplingPlanDtList = qmSamplingPlanDao.getDetail(id, userPrincipal);
			Map<Object, List<QmSamplingDetailVo>> detailMap = new HashMap<Object, List<QmSamplingDetailVo>>();
			for (QmSamplingDetailVo qmSamplingDetail : qmSamplingPlanDtList) {
				Object object = qmSamplingDetail.getInsepctGrade();
				if (null == object) {
					object = "-1";
				}
			if (detailMap.containsKey(object)) {
					List<QmSamplingDetailVo> list = detailMap.get(object);
					list.add(qmSamplingDetail);
			}else {
					List<QmSamplingDetailVo> list = new ArrayList<QmSamplingDetailVo>();
					list.add(qmSamplingDetail);
				detailMap.put(object, list);
			}
		}
			qmSamplingPlanVo.setDetails(detailMap);
		}
		qmSamplingPlanVo.setCode("200");
		return qmSamplingPlanVo;
	}

	/**
	 * 
	 * @Description: AC RE 检验数量 结束数量值解析
	 * @author hqj
	 * @date 2022年11月4日 下午5:49:29
	 * @param checkValue
	 * @return
	 */
	public static int getValue(String checkValue) {
		int value;
		switch (checkValue) {
		case "⇑":
			value=-2;	
			break;
		case "⇓":
			value=-1;	
		    break;
		case "*":
			value=-1;	
		    break;
		case "∞":
			value=-1;	
		    break;
		    
		default:
			 value=Integer.valueOf(checkValue);	
			break;
		}
		
		return value;
	}

	public void delete(String id, UserPrincipal userPrincipal) {
		QmSamplingPlanDao qmSamplingPlanDao = new QmSamplingPlanDao();
		qmSamplingPlanDao.deleteDetail(id, userPrincipal);
		qmSamplingPlanDao.delete(id, userPrincipal);
	}

	public void save(JSONObject data, UserPrincipal userPrincipal)
			throws IOException, IllegalArgumentException, IllegalAccessException {
		AppToolService appToolService = ServiceFacade.getAppToolService();
		QmSamplingPlanDao qmSamplingPlanDao = new QmSamplingPlanDao();
		JSONObject detailJo = data.getJSONObject("datas");
		BussLogger.productInfo(this.getClass(), data.toString());
		Set<String> keySet = detailJo.keySet();
		// 去除明细表中的数据，转换成实体类对象
		data.remove("datas");
		QmSamplingPlan qmSamplingPlan = JsonKit.fromJson(data.toString(), QmSamplingPlan.class);
		appToolService.addSysDefCol(qmSamplingPlan, userPrincipal);
		qmSamplingPlanDao.save(qmSamplingPlan);
		for (String key : keySet) {
			JSONArray jsonArray = detailJo.getJSONArray(key);
			JSONArray newJa = new JSONArray();
			for (int i = 0; i < jsonArray.length(); i++) {
				JSONObject detail = jsonArray.getJSONObject(i);
				detail.put("acValue", getValue(detail.get("acValue")));
				detail.put("reValue", getValue(detail.get("reValue")));
				detail.put("endQty", getValue(detail.get("endQty")));
				detail.put("sampleQty", getValue(detail.get("sampleQty")));
				detail.put("insepctGrade", "-1".equals(key) ? null : key);
				newJa.put(detail);
			}
			BussLogger.productInfo(this.getClass(), newJa.toString());
			// 抽样方案ID
			String planId = qmSamplingPlan.getId();
			List<QmSamplingDetail> qmSamplingDetailList = JsonKit.parseJson(newJa.toString(),
					QmSamplingDetail.class);
			// 设置系统默认字段
			for (QmSamplingDetail qmSamplingDetail : qmSamplingDetailList) {
				appToolService.addSysDefCol(qmSamplingDetail, userPrincipal);
				// 设置抽样方案ID
				qmSamplingDetail.setPlanId(planId);
			}
			qmSamplingPlanDao.saveBatch(qmSamplingDetailList);
		}
	}

	private static Integer getValue(Object object) {
		if (null == object) {
			return null;
		}
		String nullString = "null";
		if (nullString.equals(object.toString())) {
			return null;
		}
		return getValue(object.toString());
	}

	public void update(JSONObject data, UserPrincipal userPrincipal)
			throws IOException, IllegalArgumentException, IllegalAccessException {
		AppToolService appToolService = ServiceFacade.getAppToolService();
		QmSamplingPlanDao qmSamplingPlanDao = new QmSamplingPlanDao();
		String id = data.optString("id");
		if (StrKit.isBlank(id)) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("id不能为空", "default_module"));
		}
		JSONObject detailJo = data.getJSONObject("datas");
		// 去除明细表中的数据，转换成实体类对象
		data.remove("datas");
		Set<String> keySet = detailJo.keySet();
		QmSamplingPlan qmSamplingPlan = JsonKit.fromJson(data.toString(), QmSamplingPlan.class);
		appToolService.editSysDefCol(qmSamplingPlan, userPrincipal);
		qmSamplingPlanDao.update(qmSamplingPlan);
		// 抽样方案ID
		String planId = qmSamplingPlan.getId();
		// 删除明细后重新新增
		qmSamplingPlanDao.deleteDetail(planId, userPrincipal);
		for (String key : keySet) {
			JSONArray jsonArray = detailJo.getJSONArray(key);
			JSONArray newJa = new JSONArray();
			for (int i = 0; i < jsonArray.length(); i++) {
				JSONObject detail = jsonArray.getJSONObject(i);
				detail.put("acValue", getValue(detail.get("acValue")));
				detail.put("reValue", getValue(detail.get("reValue")));
				detail.put("endQty", getValue(detail.get("endQty")));
				detail.put("sampleQty", getValue(detail.get("sampleQty")));
				detail.put("insepctGrade", key.equals("-1") ? null : key);
				newJa.put(detail);
			}
			List<QmSamplingDetail> qmSamplingDetailList = JsonKit.parseJson(newJa.toString(),
					QmSamplingDetail.class);
			// 设置系统默认字段
			for (QmSamplingDetail qmSamplingDetail : qmSamplingDetailList) {
				appToolService.addSysDefCol(qmSamplingDetail, userPrincipal);
				// 设置抽样方案ID
				qmSamplingDetail.setPlanId(planId);
			}
			qmSamplingPlanDao.saveBatch(qmSamplingDetailList);
	}

}

	public Map<String, Object> getSampleCode(JSONObject data, UserPrincipal userPrincipal) {
		Map<String, Object> resultMap = new HashMap<String, Object>();
		String dataAuth = userPrincipal.getDataAuth();
		QmSamplingPlanDao qmSamplingPlanDao = new QmSamplingPlanDao();
		// 检验阶别
		String testStep = data.optString("testStep");
		// 抽样标准
		String sampleScheme = data.optString("sampleScheme");
		if (StrKit.isAllNotBlank(testStep, sampleScheme)) {
			resultMap.put("code", "201");
			resultMap.put("msg", "参数不能为空");
		}
		List<Map<String, Object>> dataMap = qmSamplingPlanDao.getSampleCode(testStep, sampleScheme, dataAuth);
		resultMap.put("code", "200");
		resultMap.put("msg", "success");
		resultMap.put("data", dataMap);
		return resultMap;
	}
	public Map<String, Object> getAddSampleCode(JSONObject data, UserPrincipal userPrincipal) {
		Map<String, Object> resultMap = new HashMap<String, Object>();
		
		QmSamplingPlanDao qmSamplingPlanDao = new QmSamplingPlanDao();
		// 检验阶别
		String testStep = data.optString("testStep");
		// 抽样标准
		String sampleScheme = data.optString("sampleScheme");
		if (!StrKit.isAllNotBlank(testStep, sampleScheme)) {
			resultMap.put("code", "201");
			resultMap.put("msg", "参数不能为空");
		}

		List<Map<String, Object>> dataMap = qmSamplingPlanDao.getAddSampleCode(testStep, sampleScheme);
		resultMap.put("msg", "success");
		resultMap.put("data", ServiceFacade.getDaoSupport().convertMapKey(dataMap, MapKeyCaseType.UPPER));
		resultMap.put("code", "200");
		return resultMap;
	}
	public void deleteArray(String ids, UserPrincipal userPrincipal) {
		String[] idArr = ids.split(",");
		QmSamplingPlanDao qmSamplingPlanDao = new QmSamplingPlanDao();
		qmSamplingPlanDao.deleteDetailByArr(idArr, userPrincipal);
		qmSamplingPlanDao.deleteByArr(idArr, userPrincipal);

	}
}

