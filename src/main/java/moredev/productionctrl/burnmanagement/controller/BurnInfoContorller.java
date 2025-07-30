package moredev.productionctrl.burnmanagement.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.fastjson.JSON;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.TransactionSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;
import com.more.mes.common.utils.constants.MCConstants;
import com.more.mes.util.db.EnumDbType;
import com.more.mes.util.resolve.MapKeyToUpperCase;

import cn.hutool.core.convert.Convert;
import cn.hutool.http.HttpUtil;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.datacenter.production.model.entity.MidSpotItemInfo;
import moredev.devicemanagementsystem.stockmanage.model.entity.JigTypeInfo;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.productionctrl.burnmanagement.model.entity.CoBurnInfo;
import moredev.productionctrl.burnmanagement.model.entity.WipBurnInfo;
import moredev.productionctrl.burnmanagement.model.entity.WipBurnInfoError;
import moredev.productionctrl.burnmanagement.service.BurnInfoService;

@SuppressWarnings({ "unchecked", "rawtypes" })
@RestController
@RequestMapping("/webmvc/api/burnInfo")
public class BurnInfoContorller {
	
	private static final Logger LOGGER = LoggerFactory.getLogger(BurnInfoContorller.class);
	@Autowired
	private BurnInfoService burnInfoService;

	DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	 * 
	 * @Description: 新增 
	 */
	@PostMapping("/add/{allow}")
	@ResponseBody
	public Object addBurnInfo(@PathVariable String allow) {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);

		LOGGER.info("BurnInfoContorller，add方法，参数对象:{}", data.toString());
		 
		String settingType = data.optString("settingType");
		String itemCodeId = data.optString("itemCodeId");
		String modelCodeId = data.optString("modelCodeId");//实际是ID
		String modelVer = data.optString("modelVer");
		String productSide = data.optString("productSide");
		String softName = data.optString("softName");
		String softVer = data.optString("softVer");
		String jigCode = data.optString("jigCode");
		String isDefault = data.optString("isDefault");
		String memo = data.optString("memo");
		
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String userId = userPrincipal.getUserId();
		List<Map<String, Object>> list = null;
		try {
			
			CoBurnInfo coBurnInfo = new CoBurnInfo();
			coBurnInfo.setCreateTime(DateKit.currentTime());
			coBurnInfo.setCreateUser(userId);
			coBurnInfo.setDataAuth(dataAuth);
			coBurnInfo.setId(IdKit.simpleUUID());
			coBurnInfo.setIsDefault(isDefault);
			coBurnInfo.setJigCode(jigCode);
			coBurnInfo.setMemo(memo);
			coBurnInfo.setSoftName(softName);
			coBurnInfo.setSoftVer(softVer);
			coBurnInfo.setSettingType(settingType);
			if(settingType.equals("1")) {
				list = burnInfoService.getListByCodeEtc(modelCodeId,modelVer,productSide,softName,softVer,jigCode,dataAuth); 
				if(list.size()!=0) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("该设置已存在", "default_module"));
				}
				if(isDefault.equals("Y") &&"1".equals(allow)) {
					list = burnInfoService.getModelInfoById(modelCodeId,productSide,dataAuth); 
					if(list.size()!=0) {
						return Result.fail("该料号已经有效，是否更换有效标识");
					}
				}
				coBurnInfo.setModelCodeId(modelCodeId);
				coBurnInfo.setModelVer(modelVer);
				coBurnInfo.setProductSide(productSide);
				
			}else if(settingType.equals("2")) {
				list = burnInfoService.getItemInfo(itemCodeId,softName,softVer,jigCode, dataAuth); 
				if(list.size()!=0) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("该设置已存在", "default_module"));
				}
				if(isDefault.equals("Y")&&"1".equals(allow)) {
					list = burnInfoService.getItemInfoById(itemCodeId, dataAuth);
					if(list.size()!=0) {
						return Result.fail("该料号已经有效，是否更换有效标识");
					}
				}
				coBurnInfo.setItemCodeId(itemCodeId);
			}
			if ("2".equals(allow)) {
				if (settingType.equals("1")) {
					list = burnInfoService.getModelInfoById(modelCodeId,productSide,dataAuth); 
				}
				else {
					list = burnInfoService.getItemInfoById(itemCodeId, dataAuth);
				}
			  burnInfoService.updateBatch(list);
		
			}
			
			daoSupport.insert(coBurnInfo);
			
		}catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e.getMessage());
			if ("该设置已存在".equals(e.getMessage().toString())) {
				return Result.fail("该设置已存在!");
			}
			else {
				return Result.fail("保存失败!");
				
			}
		
			
		}
		return Result.success("保存成功!");
	
	}
	/**
	 * 
	 * @Description: 新增产品烧录 
	 */
	@PostMapping("/addWip")
	@ResponseBody
	public Object addWipBurnInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);

		LOGGER.info("BurnInfoContorller，addWipBurnInfo方法，参数对象:{}", data.toString());
		 
		String itemSn = data.optString("itemSn");
		String moNumber = data.optString("moNumber");
		String workstationId = data.optString("workstationId");
		String sql = "SELECT * FROM T_CO_AREA WHERE ID = ?";
		CoArea coArea = daoSupport.queryForBean(sql,new Object[] {workstationId},CoArea.class);
		String workstationSn = coArea.getAreaSn();
		String jigSn = data.optString("jigSn");
		String jigCode= data.optString("jigCode");
		String softName= data.optString("softName");
		String softVer= data.optString("softVer");
		String burnResult= data.optString("burnResult");
		
		String isInput = data.optString("isInput");
		String nextGroupId = data.optString("nextGroupId");
		String proSnArrayString = data.optString("proSnArray");
		
		String modelCode= data.optString("modelCode");
		String modelVer= data.optString("modelVer");
		String productSide= data.optString("productSide");
		
		
		JSONArray errCode = data.optJSONArray("errorCode");
		String errString = "";
		List<String> listI = new ArrayList<String>();
		
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String loginName = userPrincipal.getLoginName();
		String locale = userPrincipal.getLocale();
		String userId = userPrincipal.getUserId();
		try {
			if (errCode != null && !errCode.isEmpty()) {
				for(int i=0;i<errCode.length();i++) {
					JSONObject errCodeJson = errCode.optJSONObject(i);
					String temp = errCodeJson.optString("errorCode");
					listI.add(temp);
					if (i == 0) {
						errString += temp;
					}else {
						errString += "|"+temp;
					}
				}
				Set<String> stringI = new HashSet<>(listI);
				if (listI.size() != stringI.size()) {
					return Result.fail("不良代码不可重复提交");
				}
			}else {
				if ("0".equals(burnResult)) {
					return Result.fail("检测结果为NG时，需添加不良信息");
				}
			}
			int testGroupCount = burnInfoService.getTestCountInWorkstation(workstationId, itemSn);
			int groupCount = burnInfoService.getTestGroupCount(workstationId);
			if (testGroupCount > groupCount) {
				return Result.fail("该产品SN在当前工作中心的测试次数以达到上限");
			}
			String[] proSnArray =proSnArrayString.split(",");

			for (int k = 0; k < proSnArray.length; k++) {
				// 产品烧录为OK时才进行过站
				//2023年10月23日 产品烧录为NG时也进行过站
//				if ("1".equals(burnResult)) {
					Map<String, Object> params = new HashMap<>();
					params.put("M_DATA_AUTH", dataAuth);
					params.put("M_SN", proSnArray[k]);
					params.put("M_WORK_STATIONID", workstationId);
					params.put("M_WORK_STATIONSN", workstationSn);
					params.put("M_EMP", loginName);
					params.put("M_LANG", locale);
					params.put("M_MO_NUMBER", moNumber);
					params.put("M_IS_INPUT", isInput);
					params.put("M_NEXT_GROUP_ID", nextGroupId);
					if (StrKit.equals(burnResult, "0")) {
						params.put("M_EC_STR", errString);
						// params.put("M_ERROR_QTY",errCode.length());
						params.put("M_ERROR_QTY", 1);
					}
					Map<String, Object> resMap = daoSupport.executeProcedure("P_SC_SAVE_SN_ACT", params);
					String res = (String) resMap.get("RES");
					if (res.indexOf("OK") == -1) {
						return Result.fail(ResponseCode.BAD_REQUEST.getCode(), res);
					}
//				}
				//根据制令单号获取制令单ID
				IWrapper<PmMoBase> moWrapper = WrapperBuilder.create(PmMoBase.class);
				moWrapper.eq(PmMoBase::getMoNumber, moNumber).eq(PmMoBase::getDataAuth, dataAuth);
				PmMoBase moBase = daoSupport.queryForBean(moWrapper);
				if(moBase != null) {
					moNumber = moBase.getId();
				}
				//主表保存
			    String uuid=IdKit.simpleUUID();
			    WipBurnInfo wipBurnInfo  = new WipBurnInfo();
			    wipBurnInfo.setCreateTime(DateKit.currentTime());
			    wipBurnInfo.setCreateUser(userId);
			    wipBurnInfo.setDataAuth(dataAuth);
			    wipBurnInfo.setProductSide(productSide);
			    wipBurnInfo.setModelCode(modelCode);
			    wipBurnInfo.setBurnResult(burnResult);
			    wipBurnInfo.setId(uuid);
			    wipBurnInfo.setModelVer(modelVer);
			    wipBurnInfo.setBurnType("1");
				wipBurnInfo.setItemSn(proSnArray[k]);
			    wipBurnInfo.setJigCode(jigCode);
				wipBurnInfo.setJigSn(jigSn);
			    wipBurnInfo.setMoNumber(moNumber);
			    wipBurnInfo.setSoftName(softName);
			    wipBurnInfo.setSoftVer(softVer);
			    wipBurnInfo.setWorkstationId(workstationId);
			    daoSupport.insert(wipBurnInfo);
			    if (errCode != null && !errCode.isEmpty() && "0".equals(burnResult)) {
			    	for(int i=0;i<errCode.length();i++) {
			    		JSONObject errCodeJson = errCode.optJSONObject(i);
				    	 String errorId=IdKit.simpleUUID();
				    	 WipBurnInfoError wipBurnInfoError = new WipBurnInfoError();
				    	 wipBurnInfoError.setId(errorId);
				    	 wipBurnInfoError.setCreateTime(DateKit.currentTime());
				    	 wipBurnInfoError.setCreateUser(userId);
				    	 wipBurnInfoError.setDataAuth(dataAuth);
				    	 wipBurnInfoError.setMemo(errCodeJson.optString("memo"));
				    	 wipBurnInfoError.setErrorCode(errCodeJson.optString("errorCode"));
				    	 wipBurnInfoError.setBurnId(uuid);
				    	 daoSupport.insert(wipBurnInfoError);
					}
			    }
				// 修改工装使用次数
				burnInfoService.editJigStockNum(jigSn);
			}
		}catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e.getMessage());
			return Result.fail("保存失败!");
		}
		return Result.success("保存成功!");
	
	}
	/**
	 * 
	 * @Description: 新增物料烧录 
	 */
	@PostMapping("/addWipMaterial")
	@ResponseBody
	public Object addWipMaterial() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);

		LOGGER.info("BurnInfoContorller，addWipMaterial方法，参数对象:{}", data.toString());
		String itemSn = data.optString("itemSn");
		String moNumber = data.optString("moNumber");
		String workstationId = data.optString("workstationId");
		String burnQty = data.optString("burnQty");
		String jigSn = data.optString("jigSn");
		String modelVer= data.optString("modelVer");
		String jigCode= data.optString("jigCode");
		String modelCode= data.optString("modelCode");
		String productSide= data.optString("productSide");
		String softName= data.optString("softName");
		String softVer= data.optString("softVer");
		String burnResult= data.optString("burnResult");
		JSONArray errCode = data.optJSONArray("errorCode");
		List<String> listI = new ArrayList<String>();
		
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String userId = userPrincipal.getUserId();
		try {
			if (errCode != null && !errCode.isEmpty()) {
				for(int i=0;i<errCode.length();i++) {
					JSONObject errCodeJson = errCode.optJSONObject(i);
					listI.add(errCodeJson.optString("errorCode"));
				}
				Set<String> stringI = new HashSet<>(listI);
				if (listI.size() != stringI.size()) {
					return Result.fail("不良代码不可重复提交");
				}
			}else {
				if ("0".equals(burnResult)) {
					return Result.fail("检测结果为NG时，需添加不良信息");
				}
			}
			IWrapper<MidSpotItemInfo> queryWrapper = WrapperBuilder.create(MidSpotItemInfo.class);
			queryWrapper.eq(MidSpotItemInfo::getItemSn, itemSn);
			List<MidSpotItemInfo> temp = daoSupport.findAll(queryWrapper);
			if (temp == null || temp.size() <=0) {
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),"物料SN不存在");
			}

			List<WipBurnInfo> wipBurnInfos = burnInfoService.getBurnInfoList(jigSn, itemSn, softVer, dataAuth);
			BigDecimal total = BigDecimal.ZERO;
			for (int i = 0; i < wipBurnInfos.size(); i++) {
				WipBurnInfo wipBurnInfo = wipBurnInfos.get(i);
				String tempBurnResult = wipBurnInfo.getBurnResult();
				// 检验结果为Ok，记入烧录数
				if ("1".equals(tempBurnResult)) {
					total.add(wipBurnInfo.getBurnQty());
				}
			}
			BigDecimal allQty = temp.get(0).getItemQty();
			// 2024年2月20日 ztf 根据物料SN获取累计烧录数量
			String allBurnQtySql = "SELECT\n" +
					"\tCASE\n" +
					"\t\tWHEN count(*) >0 THEN SUM(COALESCE(BURN_QTY, 0))\n" +
					"\t\tELSE 0\n" +
					"\tEND AS \"ALL_BURN_QTY\"\n" +
					"FROM\n" +
					"\t\tT_WIP_BURN_INFO TWBI\n" +
					"WHERE\n" +
					"\t\tITEM_SN = ?\n" +
					"\tAND DATA_AUTH = ? AND BURN_RESULT = 1 ";
			Map<String, Object> allBurnQtySqlMap = daoSupport.queryForMap(allBurnQtySql, new Object[]{itemSn, dataAuth});
			BigDecimal allBurnQty = new BigDecimal(StrKit.toString(allBurnQtySqlMap.get("ALL_BURN_QTY")));
			// 前端传来的烧录数量 比较 (物料数量-累计烧录OK数量)
//			BigDecimal finnalQty = allQty.subtract(total).subtract(new BigDecimal(burnQty));
			BigDecimal finnalQty = allQty.subtract(allBurnQty).subtract(new BigDecimal(burnQty));
			if (finnalQty.compareTo(BigDecimal.ZERO) < 0) {
				return Result.fail("当前烧录数量超出最大允许烧录数量(物料数量-累计烧录OK数量)");
			}
			
//			int countSql=0;
//			countSql=burnInfoService.getMaterielBurnSame(jigSn, itemSn,softVer);
//			if (countSql!=0) {// 重复的时候，获取重复的数量 加上要存进去的数量 判断是否比在库物料数量大
//				List<Map<String, Object>> qtyInfo=new ArrayList<Map<String, Object>>();
//				qtyInfo=burnInfoService.getMaterielBurnQty(jigSn, itemSn, softVer);
//				BigDecimal totalQty = BigDecimal.ZERO;
//				for (int i = 0; i < qtyInfo.size(); i++) {
//					totalQty = totalQty.add(new BigDecimal(qtyInfo.get(i).get("BURN_QTY").toString()));
//				}
//				totalQty = totalQty.add(new BigDecimal(burnQty));
//				BigDecimal itemQty= BigDecimal.ZERO;
//				List<Map<String, Object>> itemQtyInfo=new ArrayList<Map<String, Object>>();
//				itemQtyInfo=burnInfoService.getMaterielQty(itemSn);
//				for (int i = 0; i < itemQtyInfo.size(); i++) {
//					itemQty = itemQty.add(new BigDecimal(itemQtyInfo.get(i).get("ITEM_QTY").toString()));
//				}
//				if (totalQty.compareTo(itemQty) > 0) {
//					return Result.fail("当前物料SN烧录数量总和超过物料数量");
//				}
//				
//			}else {//不重复的时候，要存进去的数量与在库物料数量对比
//				BigDecimal itemQty=BigDecimal.ZERO;
//				List<Map<String, Object>> itemQtyInfo=new ArrayList<Map<String, Object>>();
//				itemQtyInfo=burnInfoService.getMaterielQty(itemSn);
//				for (int i = 0; i < itemQtyInfo.size(); i++) {
//					itemQty = itemQty.add(new BigDecimal(itemQtyInfo.get(i).get("ITEM_QTY").toString()));
//				}
//				BigDecimal totalQty=new BigDecimal(burnQty);
//				if (totalQty.compareTo(itemQty) > 0) {
//					return Result.fail("烧录数量超过当前物料数量");
//				}
//			}
            //烧录次数是否超过 工序维护次数 物料SN+工作中心 2022.09.21 yy
			int testGroupCount = burnInfoService.getTestCountInWorkstation(workstationId, itemSn);
			int goupCountMax= burnInfoService.getTestGroupCount(workstationId);
			if (testGroupCount>goupCountMax) {
				return Result.fail("该物料SN在当前工作中心的测试次数已达到上限");
			}
			String uuid=IdKit.simpleUUID();
			
			WipBurnInfo wipBurnInfo  = new WipBurnInfo();
		    wipBurnInfo.setCreateTime(DateKit.currentTime());
		    wipBurnInfo.setCreateUser(userId);
		    wipBurnInfo.setDataAuth(dataAuth);
		    wipBurnInfo.setBurnResult(burnResult);
		    wipBurnInfo.setProductSide(productSide);
		    wipBurnInfo.setModelCode(modelCode);
		    wipBurnInfo.setModelVer(modelVer);
		    wipBurnInfo.setId(uuid);
		    wipBurnInfo.setBurnType("2");
		    wipBurnInfo.setItemSn(itemSn);
		    wipBurnInfo.setJigCode(jigCode);
		    wipBurnInfo.setJigSn(jigSn);
		    wipBurnInfo.setMoNumber(moNumber);
		    wipBurnInfo.setSoftName(softName);
		    wipBurnInfo.setSoftVer(softVer);
		    wipBurnInfo.setBurnQty(new BigDecimal(burnQty));
		    wipBurnInfo.setWorkstationId(workstationId);
		    daoSupport.insert(wipBurnInfo);
		    if (errCode != null && !errCode.isEmpty() && "0".equals(burnResult)) {
		    	for(int i=0;i<errCode.length();i++) {
		    		JSONObject errCodeJson = errCode.optJSONObject(i);
			    	 String errorId=IdKit.simpleUUID();
			    	 WipBurnInfoError wipBurnInfoError = new WipBurnInfoError();
			    	 wipBurnInfoError.setId(errorId);
			    	 wipBurnInfoError.setCreateTime(DateKit.currentTime());
			    	 wipBurnInfoError.setCreateUser(userId);
			    	 wipBurnInfoError.setDataAuth(dataAuth);
			    	 wipBurnInfoError.setMemo(errCodeJson.optString("memo"));
			    	 wipBurnInfoError.setErrorCode(errCodeJson.optString("errorCode"));
			    	 wipBurnInfoError.setBurnId(uuid);
			    	 daoSupport.insert(wipBurnInfoError);
				}
		    }
			// 修改工装使用次数
		    burnInfoService.editJigStockNum(jigSn);
			 
		}catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e.getMessage());
			return Result.fail("保存失败!");
		}
		return Result.success("保存成功!");
	
	}
	
	/**
	 * 
	 * @Description: 校验工装状态和保养状态
	 * @Editor mkc 修改为从n2tpm获取工装信息并校验
	 */
	@PostMapping("/checkJigSn")
	@ResponseBody
	public Object checkJigSn() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		LOGGER.info("BurnInfoContorller，checkJigSn方法，参数对象:{}", data.toString());
		String jigSn = data.optString("jigSn");
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		Map map = new HashMap();
		try {
			// 从n2tpm中获取烧录物料库存信息
			Map<String,Object> jigSnMap = new HashMap<>();
			Map<String,Object> params = new HashMap<>();
			params.put("dataAuth", dataAuth);
			params.put("sn", jigSn);
			String bodyString = JSON.toJSONString(params);
			String dataStr = HttpUtil.post(MCConstants.APP_PATH + "http/interface/GetStockInfoBySn",bodyString);
			Map<String,Object> rMap = JsonKit.jsonToMap(dataStr, String.class, Object.class);
			if(rMap.containsKey("data")) {
				Map<String,Object> dataMap = (Map<String, Object>) rMap.get("data");
				jigSnMap = (Map<String, Object>) dataMap.get("stockInfo");
				//多返回烧录SN的物料编码，前端要展示
				String jigCode = Convert.toStr(jigSnMap.get("itemCode"),"");
				map.put("jigCode", jigCode);
				// 状态校验
				String status = Convert.toStr(jigSnMap.get("status"),"");
				if("7".equals(status)) {
					map.put("msg", "故障");
					return Result.success(map);
				}
				// 保养状态校验
				// 当前时间
				Date date = new Date();
				// 当前使用次数
				int useCount = Convert.toInt(jigSnMap.get("useCount"),0);
				// 保养次数
				int maintainCount = Convert.toInt(jigSnMap.get("maintainCount"),0);
				// 保养提醒次数
				int remindCount = Convert.toInt(jigSnMap.get("remindCount"),0);
				// 最后保养时间 
				long maintainTime = Convert.toLong(jigSnMap.get("maintainTime"),0L);
				// 保养周期
				int maintainCycle = Convert.toInt(jigSnMap.get("maintainCycle"),0);
				// 保养提醒天数
				int remindDay = Convert.toInt(jigSnMap.get("remindDay"),0);
				// 最大使用次数
				int maxUseCount = Convert.toInt(jigSnMap.get("maxUseCount"),0);
				// 总使用次数
				int totalUseCount = Convert.toInt(jigSnMap.get("totalUseCount"),0);
				
				if (maxUseCount > 0 && totalUseCount >= maxUseCount || maintainCount > 0 && useCount >= maintainCount ||
						maintainCycle > 0 && maintainTime > 0L && date.getTime() >= maintainTime + maintainCycle * 24 * 60 * 60 * 1000 ) {
					// 3过期
					map.put("msg", "过期");
				} else if (maintainCount > 0 && useCount >= maintainCount - remindCount  ||
						maintainCycle > 0 && maintainTime > 0L && date.getTime() >=
						maintainTime + (maintainCycle - remindDay) * 24 * 60 * 60 * 1000) {
					// 2到期
					map.put("msg", "到期");
				} else {
					// 1正常
					map.put("msg", "正常");
				}
				return Result.success(map);
			}else {
				return Result.fail(String.valueOf(rMap.get("msg")));
			}
		}catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e.getMessage());
			return Result.fail("查询失败!");
		}
	}

	/**
	 * 
	 * @Description: 验证烧录座SN是否与产品/物料 SN匹配
	 */
	@PostMapping("/getJigSnCheckItem")
	@ResponseBody
	public Object GetJigSnCheckItem() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		LOGGER.info("BurnInfoContorller，getJigSnCheckItem方法，参数对象:{}", data.toString());
		String itemSn = data.optString("itemSn");
		String jigSn = data.optString("jigSn");
		String jigCode = data.optString("jigCode");
		String jigType = data.optString("jigType");
		List<Map<String, Object>> resultList = new ArrayList<Map<String, Object>>();
		Map map = new HashMap();
		try {
			int checkStatus = 0;

			// 校验该烧录座的状态是否为在库、领用、上线(在上一步：checkJigSn方法中已经做过校验，正常是不需要再次校验了)
			checkStatus = burnInfoService.checkJigStatus(jigSn);
			if (checkStatus == 0) {
				map.put("msg", "statusError");
				resultList.add(map);
			} else {
				resultList = burnInfoService.getJigSnCheckItem(itemSn, jigCode, jigType);
				resultList = MapKeyToUpperCase.upperCaseMapList(resultList);
			}

			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String dataAuth = userPrincipal.getDataAuth();
			if (jigType.equals("2")) {
				int count = burnInfoService.getItemSnInfo(itemSn, dataAuth);
				if (count < 1) {
					map.put("msg", "itemError");
					return Result.success(map);
				}
			}

			if (resultList.isEmpty() || resultList == null) {
				map.put("msg", "false");
			} else {
				map = resultList.get(0);
				String itemCode = Convert.toStr(map.get("ITEM_CODE"), "");
				//库存表的ITEM_CODE可能是空的，要重新取一次
				if(StrKit.isBlank(itemCode)) {
					String itemCodeId = String.valueOf(map.get("ITEM_CODE_ID"));
					IWrapper<CoItem> itemWrapper = WrapperBuilder.create(CoItem.class);
					itemWrapper.eq(CoItem::getId, itemCodeId);
					CoItem coItem = daoSupport.queryForBean(itemWrapper);
					//一般不会为空，以防万一
					if(coItem != null) {
						map.put("ITEM_CODE", coItem.getItemCode());
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
			LOGGER.error("查询失败!", e);
			return Result.fail("查询失败!");
		}
		return Result.success(map);
	}
	/**
	 * 
	 * @Description: 获取信息
	 * @author yhp
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/getItemBomInfo")
	@ResponseBody
	public Result getItemBomInfo() {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String modelCodeId = data.optString("modelCodeId");
		Map<String, Object> localCoAreaMap = new HashMap<String, Object>();
		try {
			localCoAreaMap = burnInfoService.getItemBomInfo(modelCodeId,dataAuth);

		}catch (Exception e) {
			return Result.success("fail", localCoAreaMap);
		}
		return Result.success("success", localCoAreaMap);
	}
	/**
	 * 
	 * @Description: 获取信息
	 * @author yhp
	 * @date 2023年02月24日
	 * @return
	 */
	@PostMapping("/delete")
	@ResponseBody
	public Response delete() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		String ids = data.optString("id");
		TransactionSupport transactionSupport = ServiceFacade.getTransactionSupport();
		JdbcTransactionManager transactionManager = transactionSupport.getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction();
			String[] idArr = ids.split(",");
			IWrapper<CoBurnInfo> dWrapper = WrapperBuilder.create(CoBurnInfo.class);
			dWrapper.in(CoBurnInfo::getId, Arrays.asList(idArr));
			daoSupport.delete(dWrapper);
			transactionManager.commit(status);
		} catch (Exception e) {
			transactionManager.rollback(status);
			return Result.fail(e.getMessage());
		}
		return Result.success();
	}
	/**
	 * 
	 * @Description: 编辑 
	 */
	@PostMapping("/edit/{allow}")
	@ResponseBody
	public Object editBurnInfo(@PathVariable String allow) {
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject data = new JSONObject(requestPostData);
		LOGGER.info("BurnInfoContorller，edit方法，参数对象:{}", data.toString());
		String settingType = data.optString("settingType");
		String itemCodeId = data.optString("itemCodeId");
		String id = data.optString("id");
		String modelCodeId = data.optString("modelCodeId");//实际是ID
		String modelVer = data.optString("modelVer");
		String productSide = data.optString("productSide");
		String softName = data.optString("softName");
		String softVer = data.optString("softVer");
		String jigCode = data.optString("jigCode");
		String isDefault = data.optString("isDefault");
		String memo = data.optString("memo");
		
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String userId = userPrincipal.getUserId();
		List<Map<String, Object>> list = new ArrayList<Map<String,Object>>();
		try {
			if (StringUtils.isBlank(isDefault)) {
				isDefault = "N";
			}
			CoBurnInfo coBurnInfo = new CoBurnInfo();
			coBurnInfo.setEditTime(DateKit.currentTime());
			coBurnInfo.setEditUser(userId);
			coBurnInfo.setId(id);
			coBurnInfo.setIsDefault(isDefault);
			coBurnInfo.setJigCode(jigCode);
			coBurnInfo.setMemo(memo);
			coBurnInfo.setSoftName(softName);
			coBurnInfo.setSoftVer(softVer);
			coBurnInfo.setSettingType(settingType);
			if(settingType.equals("1")) {
				
				list = burnInfoService.getModelInfoById(modelCodeId,modelVer,productSide,softName,softVer,jigCode,dataAuth,id); 
				if(list.size()!=0) {
					return Result.fail("该设置已存在");
				}
				if(isDefault.equals("Y") &&"1".equals(allow)) {
					list = burnInfoService.getModelInfoById(modelCodeId,modelVer,productSide,dataAuth,id); 
					if(list.size()!=0) {
						return Result.fail("该料号已经有效，是否更换有效标识");
					}
				}
				coBurnInfo.setItemCodeId(null);
				coBurnInfo.setModelCodeId(modelCodeId);
				coBurnInfo.setModelVer(modelVer);
				coBurnInfo.setProductSide(productSide);
				
			}else if(settingType.equals("2")) {
				
				list = burnInfoService.getItemInfoById(itemCodeId,softName,softVer,jigCode, dataAuth,id);
				if(list.size()!=0) {
					return Result.fail("该设置已存在");
				}
				if(isDefault.equals("Y")&&"1".equals(allow)) {
					list = burnInfoService.getItemInfoById(itemCodeId, dataAuth,id);
					if(list.size()!=0) {
						return Result.fail("该料号已经有效，是否更换有效标识");
					}
				}
				coBurnInfo.setModelCodeId(null);
				coBurnInfo.setModelVer(null);
				coBurnInfo.setProductSide(null);
				coBurnInfo.setItemCodeId(itemCodeId);
			}
			if ("2".equals(allow)) {
				if (settingType.equals("1")) {
					list = burnInfoService.getModelInfoById(modelCodeId,productSide,dataAuth); 
				}
				else {
					list = burnInfoService.getItemInfoById(itemCodeId, dataAuth);
				}
			  burnInfoService.updateBatch(list);
			
				}
			daoSupport.update(coBurnInfo);
			
		}catch (Exception e) {
			e.printStackTrace();
			LOGGER.error(e.getMessage());
			return Result.fail("编辑失败!");
		}
		return Result.success("编辑成功!");
	
	} 
	/**
	 * 获取 n2tpm 项目中PM_工装库存信息表 的所有 sn
	 * @author pjl
	 * @param request
	 * @return
	 * @Editor mkc 修改为返回JigTypeInfo对象列表，并使用itemCode返回前端
	 */
	@GetMapping("/getJigTypeInfo")
	@ResponseBody
	public Response getJigTypeInfo() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		Map<String,Object> map = new HashMap<>();
		map.put("dataAuth", userPrincipal.getDataAuth());
		String bodyString = JSON.toJSONString(map);
		String dataStr = HttpUtil.post(MCConstants.APP_PATH+"http/interface/getStockInfoSN",bodyString);
		List<JigTypeInfo> jigTypeInfoList = JSON.parseArray(dataStr, JigTypeInfo.class);
		List<SelectorDataSourceVo> selectList = new ArrayList<SelectorDataSourceVo>();
		SelectorDataSourceVo selectVo = new SelectorDataSourceVo();
		for(JigTypeInfo jigTypeInfo : jigTypeInfoList) {
			selectVo = new SelectorDataSourceVo();
			selectVo.setLabel(jigTypeInfo.getItemCode());
			selectVo.setValue(jigTypeInfo.getItemCode());
			selectList.add(selectVo);
		}
		return Result.success("success",selectList);
	}
	
	/**
	 * @Description 校验物料SN 是否存在于库存物料信息表
	 * @author pjl
	 * @param request
	 * @return
	 */
	@PostMapping("/vertifyItemSN")
	@ResponseBody
	public Response vertifyItemSN(){
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		//获取json参数
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		Map<String,String> maps = (Map)JSON.parse(requestPostData);
		String itemSn = maps.get("itemSn");
		if (StrKit.isBlank(itemSn)) {
			return Result.fail("请求参数错误");
		}
		Map<String,Object> map = new HashMap<>();
		map.put("dataAuth", userPrincipal.getDataAuth());
		String bodyString = JSON.toJSONString(map);
		String dataStr = HttpUtil.post(MCConstants.APP_PATH+"http/interface/getStockInfoSN",bodyString);
		List<String> list = JSON.parseArray(dataStr, String.class);
		boolean flag = list.contains(itemSn);
		if (flag) {
			return Result.success("success");
		}else {
			return Result.fail("物料SN不存在于库存物料信息表");
		}
	}
	
	/**
	 * @author senfan
	 * @description 校验产品SN工艺流程下一站是否是所选工作中心对应的工序
	 * @return
	 */
	@PostMapping("/checkProcedure")
	@ResponseBody
	public Response checkProcedure() {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		//获取json参数
		String requestPostData = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		Map<String,String> maps = (Map)JSON.parse(requestPostData);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		String loginName = userPrincipal.getLoginName();
		String locale = userPrincipal.getLocale();
		String now_dataAuth = userPrincipal.getDataAuth();
//		List<Map> resultList = new ArrayList<Map>();
		try {
			String proSn = maps.get("itemSn");
			String workStationId = maps.get("workstationId");
			IWrapper<CoArea> coAreaWrapper = WrapperBuilder.create(CoArea.class);
			coAreaWrapper.eq("ID", workStationId);
			CoArea coArea = daoSupport.find(coAreaWrapper);
			if (coArea == null) {
				return Result.fail("工作中心 不存在");
			}
			String workStationSn = coArea.getAreaSn();
			String nextGroupCode = "";
			List<Map> proList = new ArrayList<Map>();
			proList = burnInfoService.getProSnRelIdInfo(proSn, now_dataAuth);
			String[] proStringArray = new String[proList.size()];
			String proString = "";
			for (int i = 0; i < proList.size(); i++) {
				proStringArray[i] = proList.get(i).get("PRO_SN").toString();
				if (i == 0) {
					proString += proList.get(i).get("PRO_SN").toString();
				} else {
					proString += "," + proList.get(i).get("PRO_SN").toString();
				}
			}
			//调用存储过程
			Map<String, Object> params = new HashMap<>();
			params.put("M_DATA_AUTH",now_dataAuth);
			params.put("M_SN",proSn);
			params.put("M_WORK_STATIONID",workStationId);
			params.put("M_WORK_STATIONSN",workStationSn);
			params.put("M_EMP",loginName);
			params.put("M_LANG",locale);
			
			Map<String, Object> result = daoSupport.executeProcedure("P_SC_CHECK_SN_ACT",params);
			result.put("proSnArray", proString);
			String res = (String)result.get("RES");
			if (!res.startsWith("OK")) {
				return Result.fail(res);
			}
			nextGroupCode = (String)result.get("M_NEXT_GROUP_CODE");
			// 判断产品SN工艺流程下一站是否是所选工作中心对应的工序
			if (StrKit.equals(nextGroupCode, coArea.getGroupCode())) {
				return Result.success("success",result);
			}else {
				return Result.fail("产品SN工艺流程下一站与所选工作中心对应的工序不同");
			}
		}catch (Exception e) {
			// TODO: handle exception	
			return Result.fail(ResponseCode.SERVER_ERROR.getCode());
		}
	}
	
	
	/**
	 * @author wy
	 * @description 烧录工序与产品SN所属线别不一致应不允许进行烧录
	 * @return
	 */
	@PostMapping("/checkArea/{workstationId}/{itemSn}")
    public Response checkArea(@PathVariable String workstationId,@PathVariable String itemSn) {
		 IWrapper<CoArea> coAreaIWrapper = WrapperBuilder.create(CoArea.class);
		 coAreaIWrapper= coAreaIWrapper.eq(CoArea::getId,workstationId);
		 CoArea coArea = daoSupport.queryForBean(coAreaIWrapper);
		 IWrapper<CoArea> coAreaParentIWrapper= WrapperBuilder.create(CoArea.class);
		 coAreaParentIWrapper= coAreaParentIWrapper.eq(CoArea::getId,coArea.getParentId());
		 CoArea coParentArea = daoSupport.queryForBean(coAreaParentIWrapper);
		 String areaSn = coParentArea.getAreaSn();
		 //取产品追溯进程虚拟表该产品SN的第一条进行判断，看是否相等
		if (EnumDbType.PG_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			String sql="SELECT T4.AREA_SN\r\n" + 
					"FROM T_WIP_DETAIL T\r\n" + 
					"LEFT JOIN T_CO_AREA T3 ON T3.ID = T.WORK_STATIONID AND T3.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"LEFT JOIN T_CO_AREA T4 ON T3.PARENT_ID = T4.ID AND T4.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"LEFT JOIN T_CO_GROUP T6 ON T6.GROUP_CODE = T.GROUP_CODE AND T6.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"LEFT JOIN SY_USER T7 ON T7.ID = T.OPERATOR\r\n" + 
					"LEFT JOIN SY_DICT_VAL A ON A.CODE = T.ERROR_FLAG AND A.DICT_CODE = 'ERROR_FLAG'\r\n" + 
					"LEFT JOIN T_CO_BOM T8 ON T8.ID = T.MODEL_CODE_ID\r\n" + 
					"LEFT JOIN T_CO_ITEM T9 ON T8.ITEM_CODE_ID = T9.ID\r\n" + 
					"LEFT JOIN T_PM_PROJECT_BASE T10 ON T10.ID = T.PROJECT_ID\r\n" + 
					"WHERE T.PRO_SN = ?\r\n" + 
					"ORDER BY T.IN_TIME ASC\r\n" + 
					"LIMIT 1";
			
			String checkAreaSN=daoSupport.queryForObject(sql, new Object[] {itemSn}, String.class);
			if (!StrKit.equals(areaSn, checkAreaSN)) {
				return Result.fail("烧录工序与产品SN所属线别不一致应不允许进行烧录");
			}
			else {
				return Result.success("烧录工序与产品SN所属线别一致允许进行烧录");
			}
		}
		else {
			String sql="SELECT AREA_SN\r\n" + 
					"FROM (\r\n" + 
					"    SELECT T4.AREA_SN\r\n" + 
					"    FROM T_WIP_DETAIL T\r\n" + 
					"    LEFT JOIN T_CO_AREA T3 ON T3.ID = T.WORK_STATIONID AND T3.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"    LEFT JOIN T_CO_AREA T4 ON T3.PARENT_ID = T4.ID AND T4.DATA_AUTH = T3.DATA_AUTH\r\n" + 
					"    LEFT JOIN T_CO_GROUP T6 ON T6.GROUP_CODE = T.GROUP_CODE AND T6.DATA_AUTH = T.DATA_AUTH\r\n" + 
					"    LEFT JOIN SY_USER T7 ON T7.ID = T.OPERATOR\r\n" + 
					"    LEFT JOIN SY_DICT_VAL A ON A.CODE = T.ERROR_FLAG AND A.DICT_CODE = 'ERROR_FLAG'\r\n" + 
					"    LEFT JOIN T_CO_BOM T8 ON T8.ID = T.MODEL_CODE_ID\r\n" + 
					"    LEFT JOIN T_CO_ITEM T9 ON T8.ITEM_CODE_ID = T9.ID\r\n" + 
					"    LEFT JOIN T_PM_PROJECT_BASE T10 ON T10.ID=T.PROJECT_ID\r\n" + 
					"    WHERE T.PRO_SN = ?\r\n" + 
					"    ORDER BY T.IN_TIME ASC\r\n" + 
					") WHERE ROWNUM = 1";
			String checkAreaSN=daoSupport.queryForObject(sql, new Object[] {itemSn}, String.class);
			
			if (!StrKit.equals(areaSn, checkAreaSN)) {
				return Result.fail("烧录工序与产品SN所属线别不一致应不允许进行烧录");
			}
			else {
				return Result.success("烧录工序与产品SN所属线别一致允许进行烧录");
			}
			
		}
		 
		
	   
   }
}
