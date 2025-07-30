package moredev.productionctrl.productioncontrol.wipxraycheck.web.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import cn.hutool.core.util.StrUtil;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectBase;
import moredev.productionctrl.productioncontrol.wipxraycheck.model.entity.WipXrayInfo;
import moredev.productionctrl.productioncontrol.wipxraycheck.model.entity.WipXrayInfoError;
import moredev.productionctrl.productioncontrol.wipxraycheck.service.WIPXRAYInfoService;
import moredev.productionctrl.productioncontrol.wipxraycheck.util.McFileUtil;

/**  
* @ClassName: WIPXRAYInfoController  
* @Description: x-ray检测信息共用类
* @author chs
* @date 2023年5月16日  
*    
*/  
@RestController
@RequestMapping("/webmvc/api/smt/xray")
public class WIPXRAYInfoController {
	
	private static final Logger log = LoggerFactory.getLogger(WIPXRAYInfoController.class);
	@Autowired 
	private WIPXRAYInfoService wisSaveRetypePrint;

	/**
	* @Description:	 根据区域id，获取区域编码
	* @param @return    参数  
	* @return Object    返回类型  
	* @author JC
	* @date 2023年6月24日 
	 */
	@PostMapping("/getItemCode")
	public Object getItemCode(){
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject jsonObject = new JSONObject(requestPostData);
		String itemCodeId = jsonObject.optString("itemCodeId");
		IWrapper<CoItem> coItemIWrapper = WrapperBuilder.create(CoItem.class);
		coItemIWrapper.eq(CoItem::getId,itemCodeId);
		CoItem coItem = ServiceFacade.getDaoSupport().queryForBean(coItemIWrapper);

		return Result.success(coItem.getItemCode());
	}

	/**
	* @Description:	保存x-ray检测信息和不良代码信息
	* @param @return    参数  
	* @return Object    返回类型  
	* @author JC
	* @date 2023年6月24日 
	 */
	@PostMapping("/save")
	public Object saveWIPRayInfo(HashMap<String, Object> map){
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject jsonObject = new JSONObject(requestPostData);
		// 组织机构id
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		// 登录用户名
		String loginName = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLoginName();
		// 语言
		String language = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale();

		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try{

			JSONArray areaIdList = jsonObject.optJSONArray("areaId");
			String areaId = areaIdList.get(0).toString();// 工作中心id

			String proSn = jsonObject.optString("proSn");// 产品sn
			String testResult = jsonObject.optString("testResult");// 测试结果
			String areaSn =jsonObject.optString("areaSn");

			String moNumber =jsonObject.optString("moNumber");// 指令单号
			String proNumber =jsonObject.optString("proNumber");// 工单号

			//获取产品sn同组别产品sn
			List<Map<String,Object>> proList = new ArrayList<Map<String,Object>>();
			proList = wisSaveRetypePrint.getMoAnadProject(proSn,dataAuth);
			String proSnString = jsonObject.optString("proSnArray");
 
			ArrayList<WipXrayInfoError> wipXrayInfoErrorList = new ArrayList<>();
			// 不良代码
			JSONArray blockErrorCodeList = jsonObject.optJSONArray("blockErrorCodeList");
			for (Object o : blockErrorCodeList){
				HashMap hashMap = JsonKit.fromJson(o.toString(), HashMap.class);
				WipXrayInfoError wipXrayInfoError = new WipXrayInfoError();
				wipXrayInfoError.setErrorCode((String) hashMap.get("ERROR_CODE"));
				wipXrayInfoError.setErrorPoint((String) hashMap.get("ERROR_POINT"));
				wipXrayInfoError.setMemo((String) hashMap.get("MEMO"));
				wipXrayInfoErrorList.add(wipXrayInfoError);
			}; 
 
			JSONArray upFileList = jsonObject.optJSONArray("upFiles");
			String fileGroupId = IdKit.fastSimpleUUID();
			// 获取文件id和图片id
			upFileList.forEach(o->{
				String fileId = o.toString();
				McFileUtil.updateFileGroupId(fileGroupId,fileId);
			});
			JSONArray upImageList = jsonObject.optJSONArray("upImages");
			String imageGroupId = IdKit.fastSimpleUUID();
			upImageList.forEach(o->{
				String imageId = o.toString();
				McFileUtil.updateFileGroupId(imageGroupId,imageId);
			});

			// 获取不良代码和不良点位的集合
			List<String> errorCode = wipXrayInfoErrorList.stream().map(WipXrayInfoError::getErrorCode).collect(Collectors.toList());
			List<String> errorPoint = wipXrayInfoErrorList.stream().map(WipXrayInfoError::getErrorPoint).collect(Collectors.toList());

			long count = errorCode.stream().distinct().count();
			if(errorCode.size() != count){
				return Result.fail(ResponseCode.BAD_REQUEST,"不良代码不可重复提交");
			}
			for (String point : errorPoint) {
				if(StrUtil.isBlank(point)){
					return Result.fail(ResponseCode.BAD_REQUEST,"不良点位不得为空");
				}
			}
			// 检验是否已经添加过，防止重复添加
			IWrapper<WipXrayInfo> xrayInfoIWrapper = WrapperBuilder.create(WipXrayInfo.class);
			xrayInfoIWrapper
					.eq(WipXrayInfo::getMoNumber, moNumber)
					.eq(WipXrayInfo::getProSn,proSn)
					.eq(WipXrayInfo::getWorkstationId,areaId)
					.eq(WipXrayInfo::getDataAuth, dataAuth);
			DaoSupport daoSupport = ServiceFacade.getDaoSupport();
			List<WipXrayInfo> xrayInfos = daoSupport.queryForBeanList(xrayInfoIWrapper);
			
			// 0:OK 1:NG
			if(xrayInfos != null){
				// 校验 xrayInfos 是否已存在测试结果为 OK 的检测
				List<WipXrayInfo> existOK = xrayInfos.stream().filter(a->{
					return a.getTestResult().intValue() == 0;
				}).collect(Collectors.toList());
				if (existOK != null && existOK.size() > 0) {
					// 测试结果为OK
					return Result.fail(ResponseCode.BAD_REQUEST,"测试结果为OK，不可重复测试！");
				}else {
					// 测试结果都为NG,比较数据条数是否小于测试次数
					// 2024/04/22 lj #38194 会查到其他组织结构的数据，获得多条数据导致报错，增加组织机构条件 
					String sql = "SELECT B.TEST_COUNT FROM T_CO_AREA A,T_CO_GROUP B WHERE A.ID = ? AND A.GROUP_CODE = B.GROUP_CODE " +
							"AND A.DATA_AUTH = B.DATA_AUTH AND A.DATA_AUTH = ? ";
					int testCount = ServiceFacade.getDaoSupport().queryForInt(sql, new Object[] {areaId, dataAuth});
					if ( !(xrayInfos.size() < testCount) ) {
						return Result.fail(ResponseCode.BAD_REQUEST,"超过测试次数");
					}
				}
			}
			String errorCodeString="";
			String errorPointString="";
			String errorLen = String.valueOf(wipXrayInfoErrorList.size());
			int i = 0;
			// 不良代码和点位字符串格式  xxx|xxx|xxx
			for (WipXrayInfoError wipXrayInfoError : wipXrayInfoErrorList) {
				if(i == 0) {
					errorCodeString  += wipXrayInfoError.getErrorCode();
					errorPointString += wipXrayInfoError.getErrorPoint();
					i++;
				}else{
					errorCodeString  += "|"+ wipXrayInfoError.getErrorCode(); 
					errorPointString += "|"+ wipXrayInfoError.getErrorPoint();
				}
			}

			// 提前开启事务
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction();
			 
			String isInput = jsonObject.optString("isInput");
			String nextGroupId = jsonObject.optString("nextGroupId");
			String[] proSnArray = proSnString.split(",");
 
			for(int j = 0 ; j < proSnArray.length; j ++) {

				Map<String, Object> params = new HashMap<>();
				params.put("M_DATA_AUTH", dataAuth);
				params.put("M_SN", proSn);
				params.put("M_WORK_STATIONID", areaId);
				params.put("M_WORK_STATIONSN", areaSn);
				params.put("M_EMP", loginName);
				params.put("M_LANG", language);
				params.put("M_MO_NUMBER", moNumber);
				params.put("M_IS_INPUT", isInput);
				params.put("M_NEXT_GROUP_ID", nextGroupId);
				if("1".equals(testResult)){
					params.put("M_EC_STR", errorCodeString);
					params.put("M_POINT_STR", errorPointString);
					params.put("M_ERROR_QTY", errorLen);
				}

				Map<String, Object> result = ServiceFacade.getDaoSupport().executeProcedure("P_SC_SAVE_SN_ACT", params);
				String res = (String) result.get("RES");
				if(res.contains("NG:")) {
					transactionManager.rollback(transactionStatus);
					return Result.fail(ResponseCode.BAD_REQUEST, res);
				}
				if(!res.substring(0,2).equals("OK")){
					transactionManager.rollback(transactionStatus);
					return Result.fail(ResponseCode.BAD_REQUEST, res);
				}
					 
				// x-ray主表的保存
				WipXrayInfo wipXrayInfo = new WipXrayInfo();
				wipXrayInfo.setProSn(proSn);
				wipXrayInfo.setMoNumber(moNumber);
				wipXrayInfo.setWorkstationId(areaId);
				wipXrayInfo.setWorkstationSn(areaSn);
				wipXrayInfo.setTestResult(new BigDecimal(testResult));
				// testFile
				wipXrayInfo.setTestFile(fileGroupId);
				// testImage
				wipXrayInfo.setTestImage(imageGroupId);

				ServiceFacade.getDaoSupport().insert(wipXrayInfo);
				// 不良信息的保存
				wipXrayInfoErrorList.forEach(wipXrayInfoError -> {
					wipXrayInfoError.setXrayId(wipXrayInfo.getId());
					ServiceFacade.getDaoSupport().insert(wipXrayInfoError);
				});
			} 
			transactionManager.commit(transactionStatus);
 
		}catch (Throwable e) {
			// 2024/04/22 lj #38194 存在还未开启事务就抛异常，增加判断是否为空  
			if (transactionStatus != null) {
				transactionManager.rollback(transactionStatus);
			}
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		} 
		return Result.success("保存成功");
	}

	/**  
	* @Description: 调用存储过程，获取指令单工单信息
	* @param @return    参数  
	* @return Object    返回类型  
	* @author JC
	* @date 2023年6月24日 
	*/  
	@GetMapping("/getMoAnadProject/{areaId}/{proSn}/{areaSn}")
	public Object getMoAnadProject(@PathVariable("areaId") String areaId,@PathVariable("proSn") String proSn,@PathVariable("areaSn") String areaSn) {
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String loginName = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLoginName();
		String language = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale();

		try {
			// //获取产品sn同组别产品sn
			// List<Map<String,Object>> proList = new ArrayList<Map<String,Object>>();
			// proList = wisSaveRetypePrint.getMoAnadProject(proSn,dataAuth);
			// String proString = "";
			// for(int i = 0 ; i < proList.size(); i ++) {
			// 	if(i == 0) {
			// 		proString += proList.get(i).get("PRO_SN").toString();
			// 	}else {
			// 		proString += "," + proList.get(i).get("PRO_SN").toString();
			// 	}
			// }
			String moNumber = "";
			String isInput = "";
			String nextGroupId = "";
			String msg = null;
			List<Map> resultList = new ArrayList<Map>();
			// LOGGER.error("proList==={}",JsonKit.toJson(proList));
			//
			// for(int i = 0 ; i < proList.size(); i ++) {
			// 	String proSns =  proList.get(i).get("PRO_SN").toString();

			// 构建参数
			Map<String, Object> params = new HashMap<>();
			params.put("M_DATA_AUTH", dataAuth);
			// params.put("M_SN", proSns);
			params.put("M_SN", proSn);
			params.put("M_WORK_STATIONID", areaId);
			params.put("M_WORK_STATIONSN", areaSn);
			params.put("M_EMP", loginName);
			params.put("M_LANG", language);

			log.error("P_SC_CHECK_SN_ACT入参==={}",JsonKit.toJson(params));
			Map<String, Object> result = ServiceFacade.getDaoSupport().executeProcedure("P_SC_CHECK_SN_ACT",
					params);

			moNumber = StrKit.toString(result.get("M_MO_NUMBER"));
			isInput = StrKit.toString(result.get("M_IS_INPUT"));
			nextGroupId = StrKit.toString(result.get("M_NEXT_GROUP_ID"));
			String res = StrKit.toString(result.get("RES"));

			if(res.contains("NG:")) {
				return Result.fail(ResponseCode.BAD_REQUEST, res);
			}
			// 修改 使用equal() 方法进行值比较
			if (res.startsWith("OK")) {
				msg = res;
			}

			// }
			if(msg == null) {
				return Result.fail(ResponseCode.BAD_REQUEST, "没查询到制令单号，产品SN或者工作中心传递错误");
			}

			Map map = new HashMap();
			if (msg.substring(0, 2).equals("OK")) {

				//workStationSn 与 制令单所属的线体是否一致
				Map<String, Object> moMap=wisSaveRetypePrint.getMoAreaSn(moNumber, dataAuth);
				String workstationParntSn = wisSaveRetypePrint.getWorkstationParentSn(areaSn, dataAuth);
				String moAreaID = StrKit.toString(moMap.get("AREA_ID"));
				IWrapper<CoArea> queryWrapper = WrapperBuilder.create(CoArea.class);
				queryWrapper.eq(CoArea::getId, moAreaID);
				String moAreaSN = ServiceFacade.getDaoSupport().find(queryWrapper).getAreaSn();
				String projectId = (String)moMap.get("PROJECT_ID");
				IWrapper<PmProjectBase> pmProjectBaseIWrapper = WrapperBuilder.create(PmProjectBase.class);
				pmProjectBaseIWrapper.eq(PmProjectBase::getId,projectId);
				PmProjectBase pmProjectBase = ServiceFacade.getDaoSupport().queryForBean(pmProjectBaseIWrapper);

				if (!workstationParntSn.equals(moAreaSN)) {
					map.put("res", "工作中心所属线体与制令单线体不一致");
					map.put("moNumber", "");
					map.put("projectNo", "");
					resultList.add(map);
					return Result.fail(ResponseCode.BAD_REQUEST,"工作中心所属线体与制令单线体不一致");
				}else {
					map.put("res", "success");
					map.put("moNumber", moNumber);
					map.put("isInput", isInput);
					map.put("nextGroupId", nextGroupId);
					map.put("projectNo", pmProjectBase.getProjectNo());
					// map.put("proSnArray", proString);
					map.put("proSnArray", proSn);
					resultList.add(map);
				}
			} else {
				map.put("res", msg);
				map.put("moNumber", "");
				map.put("projectNo", "");
				resultList.add(map);
				return Result.fail(ResponseCode.BAD_REQUEST,msg);
			}
			return Result.success(resultList);
		}catch (Exception e) {
			// TODO: handle exception
			return Result.fail(ResponseCode.BAD_REQUEST,e.getMessage());
		}
	}
	
	/**  
	* @Description: 根据制令单号获取工单信息
	* @param @return    参数  
	* @return Object    返回类型  
	* @author YJH
	* @BUG【36905】 X-RAY检测，选择工作中心后，没查到制令单。当前工作中心对应的线体存在在线制令单
	* @date 2023年12月27日 
	*/ 
	@PostMapping("/getProductInfoByMoNumber")
	public Object getProductInfoByMoNumber(){
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject jsonObject = new JSONObject(requestPostData);
		// 组织机构id
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		// 制令单号
		String moNumber = jsonObject.optString("moNumber");
		//根据制令单号获取制令单信息
		IWrapper<PmMoBase> pmMoBaseWrapper = WrapperBuilder.create(PmMoBase.class);
		pmMoBaseWrapper.eq(PmMoBase::getMoNumber,moNumber).eq(PmMoBase::getDataAuth,dataAuth);
		PmMoBase pmMoBase = ServiceFacade.getDaoSupport().queryForBean(pmMoBaseWrapper);
		//根据制令单里的工单ID获取工单信息
		IWrapper<PmProjectBase> pmProjectBaseWrapper = WrapperBuilder.create(PmProjectBase.class);
		pmProjectBaseWrapper.eq(PmProjectBase::getId,pmMoBase.getProjectId()).eq(PmProjectBase::getDataAuth,dataAuth);
		PmProjectBase pmProjectBase = ServiceFacade.getDaoSupport().queryForBean(pmProjectBaseWrapper);
		
		return Result.success(pmProjectBase);
	}
}
