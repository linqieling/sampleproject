package com.more.mes.base.wms.outmoinfo;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONArray;

import com.google.gson.Gson;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.wms.outmoinfo.vo.PrepareIntervalVo;
import com.more.mes.util.db.EnumDbType;
import com.more.mes.util.log.TableOperateLoger;

import moredev.configinfo.applicationconfiguration.standardworking.model.entity.CoStandardTime;
import moredev.configinfo.outmoinfo.model.entity.WmsOutMoInfo;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutMoConfig;
import net.bytebuddy.asm.Advice.This;

/**
 * 
 * @Title 时序备料维护公用类
 * @description 时序备料维护公用类
 * @ClassName BussSeqInfo.java
 * @author mkc
 * @version 1.0 developer 2023年4月11日 上午11:14:36 created
 * @see BussSeqInfo.java
 * @since 2023年4月11日 上午11:14:36
 * @Copyright: Copyright (c) 2023
 * @Company: morelean
 */
public class BussSeqInfo {
	private final Log log = LogFactory.getLog(This.class);

	/**
	 * 获取时序备料物料间隔
	 * 
	 * @param modelCode 产品料号
	 * @param planQty   计划数量
	 * @param totalQty  累计备料数
	 * @param stepCode  生产面别
	 * @param dataAuth
	 * @return
	 */
	public PrepareIntervalVo getPrepareInterval(String modelCode, String planQty, String totalQty, String stepCode,
			String dataAuth) {
		PrepareIntervalVo prepareIntervalVo = new PrepareIntervalVo();
		Map<String, String> map = new HashMap<>();
		map.put("dataAuth", dataAuth);
		map.put("modelCodeId", modelCode);
		map.put("stepCode", stepCode);
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		/*
		 * String modelCodeId = ""; if(StrKit.isNotBlank(modelCode)) { //重新查一次物料ID
		 * CoItem coItem = daoSupport.
		 * queryForBean("SELECT ID FROM T_CO_ITEM WHERE ITEM_CODE = ? AND DATA_AUTH = ? AND ROWNUM = 1"
		 * , new Object[] { modelCode,dataAuth }, CoItem.class); if(coItem != null) {
		 * modelCodeId = coItem.getId(); } } map.put("modelCodeId", modelCodeId);
		 */

		// 时序备料配置
		WmsOutMoConfig wmsOutMoConfig = new WmsOutMoConfig();
		CoStandardTime coStandardTime = new CoStandardTime();
		// 物料标准时长
		String sql = "SELECT STANDARD_TIME,PRODUCT_SIDE FROM T_CO_STANDARD_TIME WHERE DATA_AUTH = :dataAuth ";
		if (StrKit.isNotBlank(modelCode)) {
			sql += " AND MODEL_CODE_ID = :modelCodeId";
		}
		if (StrKit.isNotBlank(stepCode)) {
			sql += " AND PRODUCT_STEP = :stepCode";
		}
		if (EnumDbType.ORACLE_DB_TYPE.getDbType().equals(ServiceFacade.getDaoSupport().getDbType().getName())) {
			wmsOutMoConfig = daoSupport.queryForBean(
					"SELECT PREPARE_INTERVAL FROM T_WMS_OUT_MO_CONFIG WHERE PRODUCT_STEP = :stepCode AND DATA_AUTH = :dataAuth AND ROWNUM = 1",
					map, WmsOutMoConfig.class);

			coStandardTime = daoSupport.queryForBean(sql + "  AND ROWNUM = 1 ", map, CoStandardTime.class);
		} else {
			wmsOutMoConfig = daoSupport.queryForBean(
					"SELECT PREPARE_INTERVAL FROM T_WMS_OUT_MO_CONFIG WHERE PRODUCT_STEP = :stepCode AND DATA_AUTH = :dataAuth LIMIT 1",
					map, WmsOutMoConfig.class);

			coStandardTime = daoSupport.queryForBean(sql + "  LIMIT 1 ", map, CoStandardTime.class);
		}
		// 生产节拍(S)(标准工时)
		String sTime = null;
		String cstProcessFace = null;
		if (coStandardTime != null) {
			if (coStandardTime.getStandardTime() == null) {
				sTime = "0";
			} else {
				sTime = coStandardTime.getStandardTime().toString();
			}
			if (StrKit.isBlank(coStandardTime.getProductSide())) {
				cstProcessFace = "";
			} else {
				cstProcessFace = coStandardTime.getProductSide();
			}
		} else {
			sTime = "0";
			cstProcessFace = "";
		}
		// 备料间隔
		String value;
		double cstStandardTime = Double.parseDouble(sTime);
		if (wmsOutMoConfig == null) {
			value = "0";
		} else {
			if (wmsOutMoConfig.getPrepareInterval() != null) {
				value = wmsOutMoConfig.getPrepareInterval().toString();
			} else {
				value = "0";
			}
			prepareIntervalVo.setPrepareInterval(wmsOutMoConfig.getPrepareInterval());
		}
		double vrValue = Double.parseDouble(value);
		// 下次备料数（前端重新计算了，以前端为准）
		double nextQty = ((vrValue * 3600) / cstStandardTime);
		double nextNum = 2 * nextQty;
		// 计划数量
		double planQtys = Double.parseDouble(planQty);
		// 累计备料数
		double totalQtyS;
		if (StrKit.isNotBlank(totalQty)) {
			totalQtyS = Double.parseDouble(totalQty);
		} else {
			totalQtyS = 0;
		}
		long newTime = System.currentTimeMillis();
		SimpleDateFormat endData = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		// 当前备料数
		double currentNum = 0;
		// 下次备料时间
		String nextTimes = null;
		String state = null;
		// 如果计划数量小于两倍下次备料数
		if (planQtys < nextNum) {
			currentNum = planQtys;
			nextQty = 0;
			totalQtyS = planQtys;
			nextTimes = "";
			state = "3";
		} else if (planQtys > nextNum) {
			BigDecimal bsS = BigDecimal.valueOf(nextQty);
			currentNum = bsS.setScale(0, BigDecimal.ROUND_HALF_UP).doubleValue();
			totalQtyS = bsS.setScale(0, BigDecimal.ROUND_HALF_UP).doubleValue();
			double minNum = planQtys - totalQtyS;

			if (minNum <= nextNum) {
				nextQty = minNum;
			} else if (minNum > nextNum) {
				nextQty = bsS.setScale(0, BigDecimal.ROUND_HALF_UP).doubleValue();
			}

			long cstTime = (long) (vrValue * 3600 * 1000);
			long nextTime = newTime + cstTime;
			nextTimes = endData.format(nextTime);

			state = "1";
		}
		if (wmsOutMoConfig != null) {
			String operateTime = endData.format(newTime);
			// 生产节拍(S)(标准工时)
			prepareIntervalVo.setStandardHours(new BigDecimal(sTime));
			// 生产面别
			prepareIntervalVo.setProcessFace(cstProcessFace);
			// 当前备料时间
			prepareIntervalVo.setOperateTime(operateTime);
			// 下次备料时间
			prepareIntervalVo.setNextTime(nextTimes);
			// 下次备料数
			prepareIntervalVo.setNextQty(BigDecimal.valueOf(nextQty));
			// 当前备料数
			prepareIntervalVo.setCurrentQty(BigDecimal.valueOf(currentNum));
			// 状态
			prepareIntervalVo.setStatus(state);
			// 累积备料数
			prepareIntervalVo.setTotalQty(BigDecimal.valueOf(totalQtyS));
		}
		return prepareIntervalVo;
	}

	/**
	 * 保存时序备料
	 * 
	 * @param wmsOutMoInfo 时序备料实体类，有ID则修改
	 * @return
	 */
	public Response savePrepareInterval(WmsOutMoInfo wmsOutMoInfo) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String userId = userPrincipal.getUserId();
//		String dataAuth = "FA174AFF136D496A87B65443D22357E3";
//		String userId = "a5d864cde1e347d099c73698f11f83af";
		Map<String, String> paramMap = new HashMap<>();
		paramMap.put("DATA_AUTH", dataAuth);
		try {
			wmsOutMoInfo.setDataAuth(dataAuth);
			String id = wmsOutMoInfo.getId();
			if (StrKit.isBlank(id)) {
				// 新增的时候是传的制令单ID
				String moNumberId = wmsOutMoInfo.getMoNumber();
				paramMap.put("MO_NUMBER_ID", moNumberId);
				// 根据ID获取编码
				PmMoBase pmMoBase = daoSupport.queryForBean(
						"SELECT MO_NUMBER FROM T_PM_MO_BASE WHERE ID = :MO_NUMBER_ID ", paramMap,
						PmMoBase.class);
				if (pmMoBase == null) {
					return Result.fail("制令单不存在");
				}
				wmsOutMoInfo.setMoNumber(pmMoBase.getMoNumber());
				paramMap.put("MO_NUMBER", pmMoBase.getMoNumber());
				WmsOutMoConfig wmsOutMoConfig = daoSupport.queryForBean(
						"SELECT T.IS_OPEN " + " FROM T_WMS_OUT_MO_CONFIG T " + " WHERE T.PRODUCT_STEP = ( "
								+ " SELECT PRODUCT_STEP FROM T_PM_MO_BASE WHERE MO_NUMBER = :MO_NUMBER "
								+ " 	AND DATA_AUTH = :DATA_AUTH " + " ) AND T.DATA_AUTH = :DATA_AUTH ",
						paramMap, WmsOutMoConfig.class);
				String isOpen = wmsOutMoConfig == null ? "N" : wmsOutMoConfig.getIsOpen();
				if ("N".equals(isOpen)) {
					return Result.fail("时序备料开关未启用");
				}

				WmsOutMoInfo wmsOutMoInfoExit = daoSupport.queryForBean(
						"SELECT * FROM T_WMS_OUT_MO_INFO WHERE MO_NUMBER = :MO_NUMBER AND DATA_AUTH = :DATA_AUTH ",
						paramMap, WmsOutMoInfo.class);
				if (wmsOutMoInfoExit != null) {
					return Result.fail("该制令单号已经存在");
				}
				wmsOutMoInfo.setCreateUser(userId);
				wmsOutMoInfo.setCreateTime(new Date());
				wmsOutMoInfo.setPresentTime(new Date());//当前备料时间
				wmsOutMoInfo.setStatus("1");
//				wmsOutMoInfo.setId(StrKit.uuid());
				daoSupport.insert(wmsOutMoInfo);
				TableOperateLoger.SaveTablerOperateLog("T_WMS_OUT_MO_INFO", dataAuth, userId, "", "1",
						new Gson().toJson(wmsOutMoInfo), "com.more.mes.base.wms.outmoinfo.BussSeqInfo",
						wmsOutMoInfo.getId(), "1");
			} else {
				String status = wmsOutMoInfo.getStatus();
				if ("3".equals(status)) {
					return Result.fail("已关结不能修改!");
				}
				wmsOutMoInfo.setEditUser(userId);
				wmsOutMoInfo.setEditTime(new Date());
				daoSupport.update(wmsOutMoInfo);
				TableOperateLoger.SaveTablerOperateLog("T_WMS_OUT_MO_INFO", dataAuth, userId, "", "2",
						new Gson().toJson(wmsOutMoInfo), "com.more.mes.base.wms.outmoinfo.BussSeqInfo",
						wmsOutMoInfo.getId(), "1");
			}
			return Result.success("保存成功");
		} catch (Exception e) {
			log.error("保存时序备料异常：", e);
			return Result.fail("保存失败");
		}
	}

	/**
	 * 维护时序备料信息(1启用,2暂停,3关结)
	 * 
	 * @param arryIds 主键数组
	 * @param opType  操作类型(1启用,2暂停,3关结)
	 * @return
	 */
	public Response optPrepareInterval(JSONArray arryIds, String opType) {
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String userId = userPrincipal.getUserId();
//		String dataAuth = "FA174AFF136D496A87B65443D22357E3";
//		String userId = "a5d864cde1e347d099c73698f11f83af";
		try {
			String id = "";
			WmsOutMoInfo wmsOutMoInfo = null;
			String status = "";
			for (int i = 0; i < arryIds.length(); i++) {
				id = arryIds.getString(i);
				wmsOutMoInfo = daoSupport.queryForBean("SELECT * FROM T_WMS_OUT_MO_INFO WHERE ID = ?",
						new Object[] { id }, WmsOutMoInfo.class);
				if (wmsOutMoInfo == null) {
					return Result.fail("数据不存在");
				}
				status = wmsOutMoInfo.getStatus();
				if ("1".equals(opType)) {
					if (!"2".equals(status)) {
						return Result.fail("只能启用已暂停的记录");
					}
				} else if ("2".equals(opType)) {
					if (!"1".equals(status)) {
						return Result.fail("只能暂停已启用的记录");
					}
				} else if ("3".equals(opType)) {
					if ("3".equals(status)) {
						return Result.fail("已关结的记录不能再次关结");
					}
				} else {
					return Result.fail("操作类型不正确");
				}
				// 修改状态
				wmsOutMoInfo.setStatus(opType);
				wmsOutMoInfo.setEditTime(new Date());
				wmsOutMoInfo.setEditUser(userId);
				daoSupport.update(wmsOutMoInfo);
				TableOperateLoger.SaveTablerOperateLog("T_WMS_OUT_MO_INFO", dataAuth, userId, "", "2",
						new Gson().toJson(wmsOutMoInfo), "com.more.mes.base.wms.outmoinfo.BussSeqInfo",
						wmsOutMoInfo.getId(), "1");
			}
			return Result.success("操作成功");
		} catch (Exception e) {
			log.error("维护时序备料信息异常：", e);
			return Result.fail("操作失败");
		}
	}

}
