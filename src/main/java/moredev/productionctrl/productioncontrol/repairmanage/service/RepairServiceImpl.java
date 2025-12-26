package moredev.productionctrl.productioncontrol.repairmanage.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.file.model.UploadFileDetail;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.enums.MapKeyCaseEnum;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.common.cls.commonmode.CommonMethod;
import moredev.datacenter.production.model.entity.WipKeypInfo;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.FixtureInfoDao;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectBase;
import moredev.productionctrl.productioncontrol.repairmanage.dao.IRepairDao;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.ViewRepairWorkstation;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipError;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipErrorKeypInfo;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipKeypScarpRecord;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipRepair;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipSnMisjudgeInfo;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipSnScarpInfo;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipSnScarpRecord;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.ErrorInfoVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.FqcBackConfigVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.ProSnInfoVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.RepairHttpVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.TrackingVo;
import moredev.productionctrl.productioncontrol.repairmanage.model.vo.WipKeypInfoVo;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteControl;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteGroup;

@Service
public class RepairServiceImpl extends BaseServiceImpl<WipTracking> implements IRepairService {
	private static final Logger logger = LoggerFactory.getLogger(CommonMethod.class);
	@Autowired
	IRepairDao repairDaoImpl;

	@Autowired
	FixtureInfoDao fixtureInfoDaoImpl;

	@Override
	public Object startRepair(JSONObject jsonObject, String userId) {
		// TODO Auto-generated method stub
		WipTracking wipTracking = JSONObject.toJavaObject(jsonObject, WipTracking.class);
		if (wipTracking.getRepairStatus().equalsIgnoreCase("1")) {
			wipTracking.setRepairStartTime(new Date());
			wipTracking.setRepairStatus("2");
			wipTracking.setRepairUser(userId);
			ServiceFacade.getDaoSupport().update(wipTracking);
			return Result.success(ServiceFacade.getMessageSource().getProText("开始维修", "make_center"));
		} else {
			return Result.fail(ServiceFacade.getMessageSource().getProText("只能对维修状态为未维修的产品执行开始维修操作", "default_module"));
		}

	}

	@Override
	public Object isTimeOut(RepairHttpVo httpVo) {
		// TODO Auto-generated method stub
		// WipTracking wipTracking = JSONObject.toJavaObject(jsonObject,
		// WipTracking.class);
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		WipTracking tracking = repairDaoImpl.getTrackIngInfo(httpVo.getProSn(), dataAuth);
		return Result.success(tracking.getIsTimeOut());
	}

	@Override
	public Object getProductError(RepairHttpVo httpVo) {
		// TODO Auto-generated method stub
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		List<ErrorInfoVo> infoVos = null;
		try {
			WipTracking tracking = repairDaoImpl.getTrackIngInfo(httpVo.getProSn(), dataAuth);

			if (null == tracking) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("当前SN信息不存在", "default_module"));
			}

			if (!"detail".equals(httpVo.getType())) {
				PmMoBase moBase = repairDaoImpl.getMoInfoByNo(httpVo.getMoNumber(), dataAuth);
				moBase.getMaxRepairQty();
				int count = repairDaoImpl.getRepairCount(httpVo.getProSn(), dataAuth);
				if (moBase.getMaxRepairQty().compareTo(new BigDecimal(0)) == 1
						&& moBase.getMaxRepairQty().compareTo(new BigDecimal(count)) == -1) {
					return Result
							.fail(ServiceFacade.getMessageSource().getProText("该产品已达到维修上限次数，需进行报废", "default_module"));
				}
			}
			infoVos = repairDaoImpl.getErrorInfo(httpVo.getProSn(), dataAuth);
			for (ErrorInfoVo errorInfoVo : infoVos) {
				logger.info("saveErrorInfo.UploadFileDetail:===>", JsonKit.toJson(
						ServiceFacade.getFileService().getUploadFileDetailByGroupId(errorInfoVo.getErrorPhoto())));
				errorInfoVo.setErrorPhotoList(StrKit.isBlank(errorInfoVo.getErrorPhoto())
						? new ArrayList<UploadFileDetail>()
						: ServiceFacade.getFileService().getUploadFileDetailByGroupId(errorInfoVo.getErrorPhoto()));
				logger.info("saveErrorInfo.getErrorPhotoList:===>", JsonKit.toJson(errorInfoVo.getErrorPhotoList()));
			}
		} catch (Exception e) {
			// TODO: handle exception
			logger.error("获取不良失败:::", e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("获取不良失败", "default_module"));
		}
		return Result.success(infoVos);
	}

	@Override
	public Object getErrorDesc(RepairHttpVo httpVo) {
		// TODO Auto-generated method stub
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		logger.info("httpVo.getErrorCode()=>" + httpVo.getErrorCode() + ",dataAuth=>" + dataAuth);

		return Result.success(repairDaoImpl.getErrorInfoByCode(httpVo.getErrorCode(), dataAuth));
	}

	@Override
	@Transactional
	public Object saveErrorInfo(RepairHttpVo httpVo) {
		// TODO Auto-generated method stub
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String locale = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale();
		String userId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getUserId();
		String deptId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDeptId();
		List<ErrorInfoVo> infoVos = null;
		String resString = null;
		try {
			// if ("2".equals(httpVo.getType())) {
			// String keypSnNew = httpVo.getKeypSnNew();
			// if (StrKit.isEmpty(keypSnNew)) {
			// throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
			// ServiceFacade.getMessageSource().getProText("替换组件不能为空", "default_module"));
			// }
			// Map<String, Object> snMap =
			// repairDaoImpl.getItemCodeRule(httpVo.getKeypSnOld(), dataAuth);
			// boolean s = snMap.size() > 0 && snMap.get("IS_ENABLED").toString() == "Y";
			// String str = s + "";
			// s = snMap.size() > 0;
			// str += s;
			// s = snMap.get("IS_ENABLED").toString() == "Y";
			// str += s;
			// if (snMap.size() > 0 && snMap.get("IS_ENABLED").toString().equals("Y")) {
			// resString = repairDaoImpl.checkSnByProcedure(dataAuth, keypSnNew,
			// snMap.get("RULE_ID").toString());
			// if (!"OK".equals(resString)) {
			// throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
			// ServiceFacade.getMessageSource().getProText(resString, "default_module"));
			// }
			// resString = null;
			// }
			//
			// // zy 2023.08.02 检验组件是否可用
			// boolean isValid = repairDaoImpl.checkSnForIsValid(keypSnNew, dataAuth);
			//
			// if (!isValid) {
			// throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
			// ServiceFacade.getMessageSource().getProText("该组件SN已组装", "default_module"));
			// }
			// }

			WipTracking tracking = repairDaoImpl.getTrackIngInfo(httpVo.getProSn(), dataAuth);
			if (null == tracking) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("产品SN不存在", "default_module"));
			}
			Map<String, Object> resPeriodArr = repairDaoImpl.checkGetPeriod(dataAuth, httpVo.getWorkStationId(),
					httpVo.getWorkStationSn(), locale);
			resString = StrKit.toString(resPeriodArr.get("RES"));
			if (!"OK".equalsIgnoreCase(resString)) {
				if (resString.startsWith("NG:"))
					resString = resString.substring(3);
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), resString);
			}
			String groupId = updateUploadFile(httpVo.getErrorPhoto());
			String uuid = IdKit.simpleUUID();
			String proSn;
			if ("1".equals(httpVo.getType())) {
				proSn = httpVo.getProSn();
			} else {
				// proSn = httpVo.getKeypSnOld();
				proSn = httpVo.getProSn();
				// 判断不良数量
				int ngQty = repairDaoImpl.getQtyOfKeyp(proSn, httpVo.getKeypSnOld(), dataAuth);
				BigDecimal ngBigDecimal = new BigDecimal(ngQty);
				BigDecimal errorQty = httpVo.getErrorQty();
				if (errorQty.compareTo(ngBigDecimal) > 0) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("不良数量超过组件数量", "default_module"));
				}
				// 与saveReplaceKeypInfo 中的代码重复了
				// WipRepair repair = httpVo.getRepair();
				// repair.setId(IdKit.simpleUUID());
				// repair.setDataAuth(dataAuth);
				// repair.setDeptId(deptId);
				// repair.setCreateUser(userId);
				// repair.setCreateTime(DateKit.currentTime());
				// repair.setWrId(uuid);
				// repairDaoImpl.insertProductRepair(repair);
				// // 修改原组件有效标志，替换后组件Id
				// String newKeypId = IdKit.simpleUUID();
				// repairDaoImpl.editKeypIsValid(newKeypId, proSn, httpVo.getKeypSnOld(),
				// tracking.getMoNumber(), dataAuth,
				// userId);
				// // 新增替换组件信息
				// repairDaoImpl.insertKeypSnInfo(newKeypId, dataAuth, proSn,
				// httpVo.getKeypSnOld(), httpVo.getKeypSnNew(), tracking.getMoNumber(),
				// userId);
				// // 新增替换组件日志信息
				// repairDaoImpl.insertKeypSnLogInfo(newKeypId, dataAuth, proSn,
				// httpVo.getKeypSnOld(), httpVo.getKeypSnNew(), tracking.getMoNumber(),
				// userId);
			}
			saveWipError(uuid, dataAuth, deptId, DateKit.currentTime(), userId, proSn,
					tracking.getMoNumber(), httpVo.getWorkStationId(), httpVo.getWorkStationSn(),
					httpVo.getErrorCode(), httpVo.getEcPoint(), httpVo.getEcPointQty(), "0",
					tracking.getGroupCode(), "2", tracking.getId(), httpVo.getErrorQty(), groupId,
					httpVo.getKeypSnOld());
			infoVos = repairDaoImpl.getErrorInfo(httpVo.getProSn(), dataAuth);
			for (ErrorInfoVo errorInfoVo : infoVos) {

				errorInfoVo.setErrorPhotoList(StrKit.isBlank(errorInfoVo.getErrorPhoto())
						? new ArrayList<UploadFileDetail>()
						: ServiceFacade.getFileService().getUploadFileDetailByGroupId(errorInfoVo.getErrorPhoto()));
			}

		} catch (Throwable e) {
			logger.info("saveErrorInfo.error: {}", e);
			// TODO: handle exception
			String msg = ServiceFacade.getMessageSource().getProText("保存不良失败", "default_module");
			if (StrKit.isNotBlank(resString)) {
				msg = resString;
			}
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), msg);
			// throw e;
		}
		Map<String, Object> resMap = new HashMap<String, Object>();
		resMap.put("infoVos", infoVos);
		resMap.put("msg", ServiceFacade.getMessageSource().getProText("不良新增成功", "default_module"));
		return Result.success(resMap);
	}

	public void saveWipError(String id, String dataAuth, String deptId, Date createTime, String createUser,
			String proSn, String moNumber, String workStationid, String workStationsn, String errorCode, String ecPoint,
			BigDecimal ecPointQty, String repairStatus, String groupCode, String errorSource, String wdId,
			BigDecimal ngQty, String errorPhoto, String keypSn) {
		WipError error = new WipError();
		error.setId(id);
		error.setDataAuth(dataAuth);
		error.setDeptId(deptId);
		error.setCreateTime(createTime);
		error.setCreateUser(createUser);
		error.setProSn(proSn);
		error.setMoNumber(moNumber);
		error.setWorkStationid(workStationid);
		error.setWorkStationsn(workStationsn);
		error.setErrorCode(errorCode);
		error.setEcPoint(ecPoint);
		error.setEcPointQty(ecPointQty);
		error.setRepairStatus(repairStatus);
		error.setGroupCode(groupCode);
		error.setErrorSource(errorSource);
		error.setWdId(wdId);
		error.setNgQty(ngQty);
		error.setErrorPhoto(errorPhoto);
		error.setKeypSn(keypSn);
		repairDaoImpl.saveWipError(error);
	}

	public String updateUploadFile(String[] errorPhot) {
		String groupId = null;
		if (null != errorPhot && errorPhot.length > 0) {
			groupId = IdKit.simpleUUID();
			List<Object[]> whereList = new ArrayList<Object[]>();
			List<Object> list = new ArrayList<Object>();
			for (int i = 0; i < errorPhot.length; i++) {
				list.add(groupId);
				list.add(errorPhot[i]);
				whereList.add(list.toArray());

			}
			repairDaoImpl.updateUploadFile(whereList);
		}
		return groupId;
	}

	@Override
	public Object getRepairInfo(String dataId) {
		// TODO Auto-generated method stub
		return Result.success(repairDaoImpl.getRepairInfoList(dataId));
	}

	@Override
	@Transactional
	public Object delErrorConfirm(String[] ids) {
		// TODO Auto-generated method stub
		try {
			repairDaoImpl.delErrorConfirm(ids);
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("删除不良失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("删除不良成功", "default_module"));
	}

	@Override
	public Object getTechItemInfo(RepairHttpVo httpVo) {
		// TODO Auto-generated method stub
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		return Result.success(repairDaoImpl.getTechItemInfo(httpVo.getProSn(), dataAuth));
	}

	@Override
	public Object getProjectBom(RepairHttpVo httpVo) {
		// TODO Auto-generated method stub
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		return Result.success(repairDaoImpl.getProjectBom(httpVo.getProSn(), dataAuth));
	}

	@Override
	public Object getMaterialTable(RepairHttpVo httpVo) {
		// TODO Auto-generated method stub
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		return Result.success(repairDaoImpl.getMaterialTable(httpVo.getMoNumber(), dataAuth));
	}

	@Override
	@Transactional
	public Object saveMisjudgeInfo(WipSnMisjudgeInfo judgeInfo) {
		// TODO Auto-generated method stub
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String userId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getUserId();
		String deptId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDeptId();
		List<ErrorInfoVo> infoVos = null;
		try {
			WipTracking tracking = repairDaoImpl.getTrackIngInfo(judgeInfo.getProSn(), dataAuth);
			if (null == tracking) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("当前SN信息不存在", "default_module"));
			}
			judgeInfo.setId(IdKit.simpleUUID());
			judgeInfo.setDataAuth(dataAuth);
			judgeInfo.setDeptId(deptId);
			judgeInfo.setCreateTime(DateKit.currentTime());
			judgeInfo.setCreateUser(userId);
			judgeInfo.setMisjudgeTime(DateKit.currentTime());
			judgeInfo.setMisjudgeMan(userId);
			repairDaoImpl.saveMisjudgeInfo(judgeInfo);
			// 修改产品误判标志
			WipError wipError = new WipError();
			wipError.setId(judgeInfo.getWrId());
			wipError.setEditTime(DateKit.currentTime());
			wipError.setEditUser(userId);
			wipError.setIsMistake("Y");
			wipError.setRepairStatus("3");
			repairDaoImpl.editErrorMistake(wipError);
			// 删除维修记录
			repairDaoImpl.delWipRepair(judgeInfo.getWrId());
			// 修改产品维修状态为已维修
			repairDaoImpl.editTrackingRepairStatus("2", userId, judgeInfo.getProSn(), dataAuth);
			// 修改产品维修信息表维修结果
			repairDaoImpl.editRepairResult(judgeInfo.getWrId(), "1", userId, DateKit.currentTime());
			infoVos = repairDaoImpl.getErrorInfo(judgeInfo.getProSn(), dataAuth);
		} catch (Throwable e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("保存误判失败", "default_module"));
		}
		Map<String, Object> resMap = new HashMap<String, Object>();
		resMap.put("infoVos", infoVos);
		resMap.put("msg", ServiceFacade.getMessageSource().getProText("不良新增成功", "default_module"));
		return Result.success(resMap);
	}

	@Override
	public Object queryKeypList(RepairHttpVo httpVo) {
		// TODO Auto-generated method stub
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		List<WipKeypInfoVo> list = repairDaoImpl.queryKeypList(httpVo.getProSn(), dataAuth);
		WipSnScarpRecord scarpRecord = null;
		if (StrKit.isNotBlank(httpVo.getMoNumber()) && StrKit.isNotBlank(httpVo.getWorkStationId())) {
			scarpRecord = repairDaoImpl.getProductScarpRecord(httpVo.getProSn(), httpVo.getMoNumber(),
					httpVo.getWorkStationId(), dataAuth);
		}
		Map<String, Object> resMap = new HashMap<String, Object>();
		resMap.put("list", list);
		resMap.put("scarpRecord", scarpRecord);
		return Result.success(resMap);
	}

	@Override
	@Transactional
	public Object saveScrapInfo(RepairHttpVo httpVo) {
		// TODO Auto-generated method stub
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String userId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getUserId();
		String deptId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDeptId();
		List<ErrorInfoVo> infoVos = null;

		try {
			logger.info("检查参数状态 - repairDaoImpl: {}, httpVo: {}, proSn: {}, dataAuth: {}",
					repairDaoImpl, httpVo, httpVo != null ? httpVo.getProSn() : "null", dataAuth);
			WipTracking tracking = repairDaoImpl.getTrackIngInfo(httpVo.getProSn(), dataAuth);

			if (null == tracking) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("当前SN信息不存在", "default_module"));
			}
			// 校验报废数量
			if (tracking.getProQty().compareTo(tracking.getScrapQty().add(httpVo.getScarpNum())) == -1) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("报废数量不能大于产品当前可报废数量", "default_module")
								+ tracking.getScrapQty().add(httpVo.getScarpNum()).subtract(tracking.getProQty()));
			}

			repairDaoImpl.delProductScarpRecord(httpVo.getProSn(), httpVo.getMoNumber(), httpVo.getWorkStationId(),
					dataAuth);


			// 获取工单报废数量
			PmProjectBase projectBase = repairDaoImpl.getScrapQty(httpVo.getMoNumber(), dataAuth);
			saveProductScarpRecord(IdKit.simpleUUID(), userId, DateKit.currentTime(), deptId,
					"1", httpVo.getProSn(), httpVo.getMoNumber(), httpVo.getWorkStationId(),
					httpVo.getWorkStationSn(), httpVo.getScarpType(), httpVo.getScarpReason(), httpVo.getScarpNum());

			// zy 2023.08.02 插入新数据前删除旧的组件报废数据
			repairDaoImpl.delKeypScarpRecord(httpVo.getProSn(), httpVo.getMoNumber(), httpVo.getWorkStationId(),
					dataAuth);

			List<WipKeypScarpRecord> kipScarpRecords = httpVo.getScarpRecords();
			for (WipKeypScarpRecord keypScarpRecord : kipScarpRecords) {
				keypScarpRecord.setId(IdKit.simpleUUID());
				keypScarpRecord.setDataAuth(dataAuth);
				keypScarpRecord.setCreateUser(userId);
				keypScarpRecord.setCreateTime(DateKit.currentTime());
				keypScarpRecord.setDeptId(deptId);
				keypScarpRecord.setProSn(httpVo.getProSn());
				keypScarpRecord.setMoNumber(httpVo.getMoNumber());
				keypScarpRecord.setWorkstationId(httpVo.getWorkStationId());
				keypScarpRecord.setWorkstationSn(httpVo.getWorkStationSn());
				if (!"".equals(keypScarpRecord.getHandleType()) && "1".equals(keypScarpRecord.getHandleType())) {
					// 拆解
					keypScarpRecord.setStatusNew("4");
				}
				if (!"".equals(keypScarpRecord.getHandleType()) && "2".equals(keypScarpRecord.getHandleType())) {

					// 报废
					keypScarpRecord.setStatusNew("5");
				}
				repairDaoImpl.saveKeypScarpRecord(keypScarpRecord);
				repairDaoImpl.editKeypIsValid(httpVo.getProSn(), keypScarpRecord.getKeypSn(), httpVo.getMoNumber(),
						dataAuth, userId);
			}
			// 38359 【维修管理】进行维修报废后，流程结束标志应开启 2024-4-15

			// 修改产品维修状态为已维修
			repairDaoImpl.editTrackingRepairStatus("4", userId, httpVo.getProSn(), dataAuth);
			// 修改产品维修信息表维修结果
			repairDaoImpl.editErrorFlag(httpVo.getProSn(), "3", userId, DateKit.currentTime(), dataAuth);
			infoVos = repairDaoImpl.getErrorInfo(httpVo.getProSn(), dataAuth);

		} catch (Exception e) {
			// TODO: handle exception
			logger.error("保存报废/拆解失败", e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("保存报废/拆解失败", "default_module"));
		}
		Map<String, Object> resMap = new HashMap<String, Object>();
		resMap.put("infoVos", infoVos);
		resMap.put("msg", ServiceFacade.getMessageSource().getProText("保存报废/拆解成功", "default_module"));
		logger.info("执行结果"+resMap.toString());
		return Result.success(resMap);
	}

	private void saveProductScarpRecord(String id, String createUser, Date time, String deptId, String scarpFlag,
			String proSn, String moNumber, String workstationId, String workstationSn, String scarpType,
			String scarpReason, BigDecimal scarpNum) {
		// TODO Auto-generated method stub
		WipSnScarpRecord snScarpRecord = new WipSnScarpRecord();
		snScarpRecord.setId(id);
		snScarpRecord.setCreateUser(createUser);
		snScarpRecord.setCreateTime(time);
		snScarpRecord.setDeptId(deptId);
		snScarpRecord.setScarpFlag(scarpFlag);
		snScarpRecord.setProSn(proSn);
		snScarpRecord.setMoNumber(moNumber);
		snScarpRecord.setWorkstationId(workstationId);
		snScarpRecord.setWorkstationSn(workstationSn);
		snScarpRecord.setScarpType(scarpType);
		snScarpRecord.setScarpReason(scarpReason);
		snScarpRecord.setScarpTime(time);
		snScarpRecord.setScarpNum(scarpNum);
		repairDaoImpl.saveProductScarpRecord(snScarpRecord);
	}

	@Override
	public Object getErrorItem(RepairHttpVo httpVo) {
		// TODO Auto-generated method stub
		return Result.success(repairDaoImpl.getErrorItem(httpVo.getErrorPoint(), httpVo.getModelCodeId()));
	}

	@Override
	public Object getItemSnInfo(RepairHttpVo httpVo) {
		// TODO Auto-generated method stub
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		return Result.success(repairDaoImpl.getMidSpotItemInfo(httpVo.getItemSn(), dataAuth));
	}

	@Override
	@Transactional
	public Object saveRepairInfo(Map<String, Object> requestMap) {
		// TODO Auto-generated method stub
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String userId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getUserId();
		String deptId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDeptId();
		List<ErrorInfoVo> infoVos = null;
		String msg = "";
		try {
			String repairId;
			WipRepair repair = JsonKit.fromJsonI18n(JsonKit.toJson(requestMap), WipRepair.class);
			RepairHttpVo httpVo = JsonKit.fromJsonI18n(JsonKit.toJson(requestMap), RepairHttpVo.class);
			String proSn = httpVo.getKeypSn() == null ? httpVo.getProSn() : httpVo.getKeypSn();
			WipTracking tracking = repairDaoImpl.getTrackIngInfo(proSn, dataAuth);
			if (null == tracking) {
				msg = ServiceFacade.getMessageSource().getProText("当前SN信息不存在", "default_module");
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), msg);
			}

			if (StrKit.equals(tracking.getIsScrap(), "Y")) {
				msg = ServiceFacade.getMessageSource().getProText("该产品已报废,不可维修", "default_module");
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), msg);
			}
			repair.setDataAuth(dataAuth);
			repair.setDeptId(deptId);
			repair.setRepairUser(userId);
			repair.setRepairTime(DateKit.currentTime());
			// 判断维修结果为NG还是OK，如果为NG则让Error_flag为1:不良品
			if (StrKit.equals(repair.getRepairResult(), "0")) {
				repairDaoImpl.editErrorFlag(proSn, "1", userId, DateKit.currentTime(), dataAuth);
			}
			PmMoBase moBase = repairDaoImpl.getMoInfoByNo(httpVo.getMoNumber(), dataAuth);
			if (null == moBase.getMaxRepairQty()) {
				moBase.setMaxRepairQty(new BigDecimal(0));
			}
			if (moBase.getMaxRepairQty().compareTo(new BigDecimal(0)) == 1) {
				if(StrKit.isBlankIfStr(tracking.getRepairQty()))tracking.setRepairQty(BigDecimal.ZERO);
				if (moBase.getMaxRepairQty().compareTo(tracking.getRepairQty().add(BigDecimal.ONE)) == -1) {
					msg = ServiceFacade.getMessageSource().getProText("该产品已达到维修上限次数，需进行报废", "default_module");
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), msg);
				}
			}
			WipRepair wipRepair = repairDaoImpl.getRepairMap(repair.getWrId());
			if (null != wipRepair) {
				repairId = wipRepair.getId();
				repair.setId(repairId);
				repair.setEditUser(userId);
				repair.setEditTime(DateKit.currentTime());
				repairDaoImpl.updateProductRepair(repair);
			} else {
				repairId = IdKit.simpleUUID();
				repair.setId(repairId);
				repair.setCreateTime(DateKit.currentTime());
				repair.setCreateUser(userId);
				repairDaoImpl.insertProductRepair(repair);

			}
			// 修改不良信息
			WipError wipError = new WipError();
			wipError.setEditUser(userId);
			wipError.setEditTime(DateKit.currentTime());
			wipError.setRepairStatus("1");
			wipError.setTestUser(userId);
			wipError.setTestTime(DateKit.currentTime());
			wipError.setId(repair.getWrId());
			// 2023年10月9日 增加维修人， 维修时间
			wipError.setRepairUser(userId);
			wipError.setRepairTime(DateKit.currentTime());
			// 修改不良信息
			repairDaoImpl.updateWipError(wipError);
			// 修改产品维修状态为已维修
			repairDaoImpl.editTrackingRepairStatus("2", userId, proSn, dataAuth);

			if (StrKit.equals(repair.getRepairWay(), "1")) {
				if (!StrKit.equals("1", httpVo.getProductStep()) && !StrKit.equals("2", httpVo.getProductStep())) {
					// 非smt,dip阶判断是否已替换组件
					int count = repairDaoImpl.checkReplaceKeyp(repair.getWrId(), proSn, httpVo.getMoNumber(), dataAuth);
					// zy 2023.08.07 逻辑错误，应该为不等于0
					if (count != 0) {
						msg = ServiceFacade.getMessageSource().getProText("不良未替换组件无法维修", "default_module");
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), msg);
					}
				}

				if (StrKit.isNotBlank(httpVo.getItemSn())) {
					CoItem item = repairDaoImpl.getMidSpotItemInfo(httpVo.getItemSn(), dataAuth);
					if (null != item) {
						if (!StrKit.equals(item.getId(), repair.getErrorItemId())) {
							msg = ServiceFacade.getMessageSource().getProText("物料SN的料号和不良物料不一致", "default_module");
							throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), msg);
						}
						// 新增物料追溯信息
						repairDaoImpl.insertItemTraceInfo(dataAuth, proSn, httpVo.getMoNumber(), userId);
						repairDaoImpl.editWipTrackeItem(httpVo.getItemSn(), repair.getErrorItemId(), proSn,
								httpVo.getMoNumber(), dataAuth, userId);
					} else {
						msg = ServiceFacade.getMessageSource().getProText("物料SN不存在", "default_module");
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), msg);
					}
				}
			}
			infoVos = repairDaoImpl.getErrorInfo(httpVo.getProSn(), dataAuth);
		} catch (Exception e) {
			// TODO: handle exception

			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					StrKit.isNotBlank(msg) ? msg :ServiceFacade.getMessageSource().getProText("不良维修失败", "default_module"));
		}
		Map<String, Object> resMap = new HashMap<String, Object>();
		resMap.put("infoVos", infoVos);
		resMap.put("msg", ServiceFacade.getMessageSource().getProText("完成维修成功", "default_module"));
		return Result.success(resMap);
	}

	@Override
	@Transactional
	public Object saveReplaceKeypInfo(RepairHttpVo httpVo) {
		// TODO Auto-generated method stub
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String userId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getUserId();
		String deptId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDeptId();
		String locale = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale();
		String resString = "";
		List<ErrorInfoVo> infoVos = null;
		try {
			WipKeypInfo keypInfo = repairDaoImpl.getKeypOldInfo(httpVo.getProSn(), httpVo.getKeypSnOld(), dataAuth);
			// 查询替换组件的详情
			// WipKeypInfo newKeypInfo = repairDaoImpl.getKeypOldInfo(httpVo.getProSn(),
			// httpVo.getKeypSnNew(), dataAuth);
			if (null != keypInfo) {
				Map<String, Object> map = repairDaoImpl.checkKeypByPf(dataAuth, httpVo.getProSn(),
						httpVo.getKeypSnNew(), keypInfo.getWorkstationId(), keypInfo.getWorkstationSn(),
						keypInfo.getMoNumber(),
						"", keypInfo.getItemCodeId(), locale);
				resString = StrKit.toString(map.get("RES"));
				if (!"OK".equalsIgnoreCase(resString)) {
					if (resString.startsWith("NG:"))
						resString = resString.substring(3);
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), resString);
				}
				// 组件校验已经在checkKeypByPf中完成 2023.11.13
				// else if (newKeypInfo != null) {
				// if (keypInfo.getItemCodeId().equals(newKeypInfo.getItemCodeId())) {
				// throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), "替换组件与旧组件相同");
				// } else if (keypInfo.getKeypQty().equals(newKeypInfo.getKeypQty())) {
				// throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
				// "替换组件数量与旧组件数量相同");
				// }
				// } else {
				// throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), "替换组件不存在");
				// }
			}
			if (StrKit.equals(httpVo.getKeypSnHandle(), "1")) {
				saveWipKeypScarpRecord(IdKit.simpleUUID(), userId, DateKit.currentTime(), dataAuth, deptId, "2",
						keypInfo.getProSn(), httpVo.getKeypSnOld(), keypInfo.getMoNumber(),
						httpVo.getWorkStationId(), httpVo.getWorkStationSn(), keypInfo.getStatus(), "5");
			} else {
				// WipTracking wipTracking = repairDaoImpl.getTrackIngInfoOne(httpVo.getProSn(),
				// dataAuth);
				// WipRepair repair = httpVo.getRepair();
				// wipTracking.setId(IdKit.simpleUUID());
				// wipTracking.setCreateTime(DateKit.currentTime());
				// wipTracking.setCreateUser(userId);
				// wipTracking.setModelCodeId(repair.getErrorItemId());
				// wipTracking.setRepairStatus("1");
				// wipTracking.setProSn(httpVo.getKeypSnOld());
				// wipTracking.setEditTime(null);
				// wipTracking.setEditUser(null);
				// wipTracking.setRepairStartTime(null);
				// wipTracking.setRepairEndTime(null);
				// wipTracking.setEditUser(null);
				// wipTracking.setEditTime(null);
				// repairDaoImpl.insertOrUpdate(wipTracking);

				// WipError error = new WipError();
				// error.setId(IdKit.simpleUUID());
				// error.setDataAuth(dataAuth);
				// error.setDeptId(deptId);
				// error.setCreateTime(DateKit.currentTime());
				// error.setCreateUser(userId);
				// error.setProSn(httpVo.getKeypSnOld());
				// error.setMoNumber(httpVo.getMoNumber());
				// error.setWorkStationid(httpVo.getWorkStationId());
				// error.setWorkStationsn(httpVo.getWorkStationSn());
				// error.setErrorCode(httpVo.getErrorCode());
				// error.setEcPoint(httpVo.getEcPoint());
				// error.setEcPointQty(httpVo.getEcPointQty());
				// error.setRepairStatus("0");
				// error.setGroupCode(wipTracking.getGroupCode());
				// error.setErrorSource("2");
				// error.setWdId(wipTracking.getId());
				// error.setNgQty(httpVo.getErrorQty());

				// repairDaoImpl.saveWipError(error);
				// repair.setId(IdKit.simpleUUID());
				// repair.setCreateUser(userId);
				// repair.setCreateTime(DateKit.currentTime());
				// repair.setDataAuth(dataAuth);
				// repair.setDeptId(deptId);
				// repair.set
				// repairDaoImpl.insertProductRepair(repair);
			}
			String newKeypId = IdKit.simpleUUID();
			// 新增替换组件信息
			repairDaoImpl.insertKeypSnInfo(newKeypId, dataAuth, httpVo.getProSn(), httpVo.getKeypSnOld(),
					httpVo.getKeypSnNew(), keypInfo.getMoNumber(),
					userId);
			// 修改原组件有效标志，替换后组件Id
			repairDaoImpl.editKeypIsValid(newKeypId, httpVo.getProSn(), httpVo.getKeypSnOld(), keypInfo.getMoNumber(),
					dataAuth, userId);

			// 新增替换组件日志信息
			repairDaoImpl.insertKeypSnLogInfo(newKeypId, dataAuth, httpVo.getProSn(), httpVo.getKeypSnOld(),
					httpVo.getKeypSnNew(), keypInfo.getMoNumber(),
					userId);
			saveProductErrorKeyp(IdKit.simpleUUID(), userId, DateKit.currentTime(), dataAuth, deptId,
					httpVo.getErrorReason(), httpVo.getProSn(), httpVo.getKeypSnNew(), keypInfo.getMoNumber(),
					httpVo.getKeypSnOld(), httpVo.getReplaceReason(), httpVo.getWorkStationId(),
					httpVo.getRepair().getWrId());
			infoVos = repairDaoImpl.getErrorInfo(httpVo.getProSn(), dataAuth);
		} catch (Exception e) {
			// TODO: handle exception
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.getMessage());
		}
		Map<String, Object> resMap = new HashMap<String, Object>();
		resMap.put("infoVos", infoVos);
		resMap.put("msg", ServiceFacade.getMessageSource().getProText("替换组件成功", "default_module"));
		return Result.success(resMap);
	}

	public void saveWipKeypScarpRecord(String id, String createUser, Date createTime, String dataAuth, String deptId,
			String handleType, String proSn, String keypSn, String moNumber, String workstationId, String workstationSn,
			String statusOld, String statusNew) {
		WipKeypScarpRecord keypScarpRecord = new WipKeypScarpRecord();
		keypScarpRecord.setId(id);
		keypScarpRecord.setCreateUser(createUser);
		keypScarpRecord.setCreateTime(createTime);
		keypScarpRecord.setDataAuth(dataAuth);
		keypScarpRecord.setDeptId(deptId);
		keypScarpRecord.setHandleType(handleType);
		keypScarpRecord.setProSn(proSn);
		keypScarpRecord.setKeypSn(keypSn);
		keypScarpRecord.setMoNumber(moNumber);
		keypScarpRecord.setWorkstationId(workstationId);
		keypScarpRecord.setWorkstationSn(workstationSn);
		keypScarpRecord.setStatusOld(statusOld);
		keypScarpRecord.setStatusNew(statusNew);
		repairDaoImpl.saveWipKeypScarpRecord(keypScarpRecord);
	}

	public void saveProductErrorKeyp(String id, String createUser, Date createTime, String dataAuth, String deptId,
			String errorReason, String proSn, String keypSn, String moNumber, String keypSnOld, String replaceReason,
			String workStationId, String wrId) {
		WipErrorKeypInfo errorKeypInfo = new WipErrorKeypInfo();
		errorKeypInfo.setId(id);
		errorKeypInfo.setCreateTime(createTime);
		errorKeypInfo.setCreateUser(createUser);
		errorKeypInfo.setDataAuth(dataAuth);
		errorKeypInfo.setDeptId(deptId);
		errorKeypInfo.setErrorReason(errorReason);
		errorKeypInfo.setKeypSn(keypSn);
		errorKeypInfo.setKeypSnOld(keypSnOld);
		errorKeypInfo.setMoNumber(moNumber);
		errorKeypInfo.setProSn(proSn);
		errorKeypInfo.setReplaceReason(replaceReason);
		errorKeypInfo.setWorkStationid(workStationId);
		errorKeypInfo.setWrId(wrId);
	}

	@Override
	public Object completeRepair(RepairHttpVo httpVo) {
		// TODO Auto-generated method stub
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String userId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getUserId();
		String loginName = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLoginName();
		String locale = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale();
		String res = "";
		String sourceGroupId = "";// 流程中维修工序 原id（表T_CO_TECHNICS_ROUTE_CONTROL中SOURCE_ID）
		String nextGroupCode = "";// 流程中回流工序code
		BigDecimal nextGroupSeq = null;// 回流工序 工序顺序
		String nextGroup = httpVo.getNextGroup();
		List<ErrorInfoVo> infoVos = null;
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		String fqcNextGroupId = null;
		status = transactionManager.getTransaction();
		try {
			sourceGroupId = httpVo.getSourceGroupId();
			WipTracking tracking = repairDaoImpl.getTrackIngInfo(httpVo.getProSn(), dataAuth);
			// 校验是否FQC配置维修回流
			boolean isFaiFail = repairDaoImpl.isProFaiFail(httpVo.getProSn(), dataAuth);
			boolean isProFqcFail = repairDaoImpl.isProFqcFail(httpVo.getProSn(), dataAuth);
			if (isProFqcFail) {
				FqcBackConfigVo backConfigVo = repairDaoImpl.getFqcBackConfig(httpVo.getProSn(), dataAuth);
				if (null == backConfigVo) {
					transactionManager.rollback(status);
					return Result
							.fail(ServiceFacade.getMessageSource().getProText("该产品FQC方案未维护维修回流工序", "default_module"));
				}


					WipTracking wipTracking = repairDaoImpl.getTrackIngInfoOne(httpVo.getProSn(), dataAuth);
					CoArea area = repairDaoImpl.getCoAreaByWorkStationSn(httpVo.getWorkStationSn(), dataAuth);
					CoTechnicsRouteGroup fqcRouteGroup = repairDaoImpl.getRouteGroupByGroupCode(wipTracking.getTechId(),
							area.getGroupCode());
					fqcNextGroupId = fqcRouteGroup.getId();
					CoTechnicsRouteGroup routeGroup = repairDaoImpl.getRouteGroup(wipTracking.getTechId(),
							backConfigVo.getRepaireReflowGroup());
					if (null == routeGroup) {
						transactionManager.rollback(status);
						return Result.fail(
								ServiceFacade.getMessageSource().getProText("该产品FQC方案未维护维修回流工序", "default_module"));
					}

					nextGroupCode = routeGroup.getGroupCode();
					nextGroupSeq = routeGroup.getGroupSeq();
					sourceGroupId = routeGroup.getId();
					nextGroup = nextGroupCode + "&" + nextGroupSeq + "&" + sourceGroupId;

			}
			if (StrKit.isBlank(nextGroup)) {

				List<CoTechnicsRouteGroup> routeGroup;
				if (null != tracking) {
					CoTechnicsRouteControl routeControl = repairDaoImpl.getNextGroup(tracking.getTechId(),
							tracking.getGroupId());
					if (null == routeControl) {
						if (isFaiFail) {
							routeGroup = repairDaoImpl.getRefluxGroup(httpVo.getProSn(), dataAuth);
						} else {
							routeGroup = repairDaoImpl.getRefluxGroup(tracking.getGroupId(), httpVo.getProSn(),
									dataAuth);
						}
						if (null == routeGroup) {
							routeControl = repairDaoImpl.getNextGroupByRouteGroup(tracking.getTechId(),
									tracking.getGroupId());
							if (null == routeControl) {
								transactionManager.rollback(status);
								return Result
										.fail(ServiceFacade.getMessageSource().getProText("未找到下一工序", "default_module"));
							}
						}
					}
				}

				CoArea area = repairDaoImpl.getWorkStationGroup(httpVo.getWorkStationId());
				if (area ==null ) {
					//防止前端WorkStationId 也传成SN
					area =repairDaoImpl.getCoAreaByWorkStationSn(httpVo.getWorkStationSn(),dataAuth);
				}
				if (isFaiFail) {
					// 查找FAI的维修回流工序
					routeGroup = repairDaoImpl.getRefluxGroup(httpVo.getProSn(), dataAuth);
					if (CollKit.isEmpty(routeGroup)) {
						// 查找工艺是否有配置维修工序
						routeGroup = repairDaoImpl.getNextGroupByFai(httpVo.getProSn(), area.getGroupCode(), dataAuth);
						if (!CollKit.isEmpty(routeGroup)) {
							// 查找维修工序对应的回流工序
							routeGroup = repairDaoImpl.getFaiNextGroupByTricking(httpVo.getProSn(), dataAuth);
						} else {
							// 查找工艺没有配置维修工序，按照默认工艺顺序往下执行
							routeGroup = repairDaoImpl.getFaiNextGroupByDefault(httpVo.getProSn(), dataAuth);
						}
					}
				} else {
					routeGroup = repairDaoImpl.getRefluxGroup(sourceGroupId, httpVo.getProSn(), dataAuth);
					if (CollKit.isEmpty(routeGroup)) {
						routeGroup = repairDaoImpl.getNextGroupByFai(httpVo.getProSn(), area.getGroupCode(), dataAuth);

					}
				}


				if (CollKit.isEmpty(routeGroup)) {
					transactionManager.rollback(status);
					return Result.fail(ServiceFacade.getMessageSource().getPlatText("未找到下一工序--%s--%s",
							area.getGroupCode(), area.getAreaName()));
				}
				if (routeGroup.size() > 1 && "N".equals(tracking.getIsScrap())) {
					transactionManager.rollback(status);
					return Result.fail("SELECT_NEXT_GROUP");
				}
				nextGroupCode = routeGroup.get(0).getGroupCode();
				nextGroupSeq = routeGroup.get(0).getGroupSeq();
				sourceGroupId = routeGroup.get(0).getId();
				nextGroup = nextGroupCode + "&" + nextGroupSeq + "&" + sourceGroupId;
			}

			//

			int count = repairDaoImpl.checkFinishRepair(tracking.getSnRelid(), dataAuth);
			if (count > 0) {
				transactionManager.rollback(status);
				return Result.fail(ServiceFacade.getMessageSource().getProText("该组别还有未维修的产品", "default_module"));
			}

			// 修改产品对应组别的所有产品状态为完成维修
			repairDaoImpl.editFinishRepair(tracking.getSnRelid(), userId, dataAuth);

			// 修改产品报废标志
			repairDaoImpl.editScrapFlag(tracking.getSnRelid(), userId);

			// 更新维修完成时间和是否超时标志 zy 2023-07-25
			if (tracking.getRepairStartTime() != null) {
				tracking.setRepairEndTime(new Date());
				long startTime = tracking.getRepairStartTime().getTime();
				long endTime = tracking.getRepairEndTime().getTime();
				tracking.setRepairTime(new BigDecimal((endTime - startTime) / 1000 / 60));
				int repairTimeOfThis = tracking.getRepairTime().intValue();
				int repairTime = repairDaoImpl.getRepairTime(tracking.getProSn(), tracking.getModelCodeId());
				if (repairTime == 0 || repairTimeOfThis <= repairTime * 60) {
					tracking.setIsTimeOut("N");
				} else {
					tracking.setIsTimeOut("Y");
				}
			}

			ServiceFacade.getDaoSupport().update(tracking);

			// 调用产品过站存储
			Map<String, Object> scMap = repairDaoImpl.scSaveSnByProcedure(dataAuth, httpVo.getWorkStationId(),
					httpVo.getWorkStationSn(), httpVo.getProSn(), loginName, tracking.getMoNumber(),
					StrKit.isBlank(fqcNextGroupId) ? sourceGroupId : fqcNextGroupId, "N", locale);
			res = StrKit.toString(scMap.get("RES"));
			if (!res.startsWith("OK")) {
				if (res.startsWith("NG:")) {
					res = res.substring(3);
					transactionManager.rollback(status);
					return Result.fail(res);
				}

				if ("failure".equals(res)) {
					transactionManager.rollback(status);
					return Result.fail(ServiceFacade.getMessageSource().getProText("过站保存sn出错", "default_module"));
				}
			}
			// if (!isFaiFail) {
				if (StrKit.isNotBlank(nextGroup)) {
					// 修改tracking表的回流工序
					nextGroupCode = nextGroup.split("&")[0];
					nextGroupSeq = new BigDecimal(nextGroup.split("&")[1]);
					repairDaoImpl.editTrackingNextGroup(tracking.getSnRelid(), dataAuth, nextGroupCode, nextGroupSeq,
							userId);
				}
			// }
			// 产品SN对应不良信息表中是否存在维修结果为NG的数据
			int countNgQtyOfError = repairDaoImpl.getNgQtyOfError(httpVo.getProSn(), dataAuth);
			// 修改产品维修状态为完成维修,同时修改品质状态
			BigDecimal qcStatus = new BigDecimal(1);
			if (countNgQtyOfError == 0)
				qcStatus = new BigDecimal(0);
			repairDaoImpl.editTrackingRepairStatusAndErrorFlag("3", tracking.getSnRelid(), dataAuth, qcStatus);
			infoVos = repairDaoImpl.getErrorInfo(httpVo.getProSn(), dataAuth);
		} catch (Throwable e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			// throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
			// ServiceFacade.getMessageSource().getProText("完成维修失败", "default_module"));
			throw e;
		}
		transactionManager.commit(status);
		Map<String, Object> resMap = new HashMap<String, Object>();
		resMap.put("infoVos", infoVos);
		resMap.put("msg", ServiceFacade.getMessageSource().getProText("完成维修成功", "default_module"));
		return Result.success(resMap);
	}

	@Override
	public Object checkRepairAudit(String id) {
		WipTracking tracking = repairDaoImpl.find(id);
		if (!StrKit.equals(tracking.getRepairStatus(), "4")) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("只有维修状态为已报废的产品能审核", "default_module"));
		}
		if (StrKit.equals(tracking.getIsScrap(), "Y")) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("产品已报废审核", "default_module"));
		}
		return Result.success("OK");
	}

	@Override
	public Object getRepairAuditList(String id) {
		WipTracking tracking = repairDaoImpl.find(id);
		WipSnScarpRecord scarpInfo = repairDaoImpl.getProductScarpRecord(tracking.getProSn(), tracking.getMoNumber(),
				"", tracking.getDataAuth());
		List<WipKeypInfoVo> keypInfoVos = repairDaoImpl.queryKeypList(tracking.getProSn(), tracking.getDataAuth());
		Map<String, Object> resMap = new HashMap<String, Object>();
		resMap.put("scarpInfo", scarpInfo);
		resMap.put("keypInfoVos", keypInfoVos);
		return Result.success(scarpInfo);
	}

	@Override
	@Transactional
	public Object auditScrapInfo(Map<String, Object> map) {
		// TODO Auto-generated method stub
		String userId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getUserId();
		String loginName = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLoginName();
		String deptId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDeptId();
		try {
			WipSnScarpInfo scarpInfo = JsonKit.fromJson(JsonKit.toJson(map), WipSnScarpInfo.class);
			String auditType = StrKit.toString(map.get("auditType"));// 审核类型
			if (StrKit.equals("2", auditType)) {
				logger.error("======================");
				List<WipError> wipErrors = repairDaoImpl.getStatusBeforeRepair(scarpInfo.getProSn(),
						scarpInfo.getMoNumber(),
						scarpInfo.getDataAuth(), "0");
				List<WipError> wipErrorList = repairDaoImpl.getStatusBeforeRepair(scarpInfo.getProSn(),
						scarpInfo.getMoNumber(), scarpInfo.getDataAuth(), "");
				String status = "2";
				if (wipErrors.size() == wipErrorList.size())
					status = "1";
				logger.error("status====>" + status);
				logger.error("======================");
				//repairDaoImpl.editRepairStatus(scarpInfo.getProSn(), status, scarpInfo.getDataAuth(), userId);
				repairDaoImpl.editRepairStatusAndErrorFlag(scarpInfo.getProSn(), status, scarpInfo.getDataAuth(), userId,"1");
				repairDaoImpl.editKeypIsValidStatus(scarpInfo.getProSn(), scarpInfo.getMoNumber(), status,
						scarpInfo.getDataAuth(), userId);
				logger.error("scarpInfo====>" + JsonKit.toJson(scarpInfo));
				logger.error("======================");
			} else {
				TrackingVo trackingVo = repairDaoImpl.getTrackingVoInfo(scarpInfo.getProSn(), scarpInfo.getDataAuth());
				PmProjectBase projectBase = repairDaoImpl.getScrapQty(scarpInfo.getMoNumber(), scarpInfo.getDataAuth());
				WipSnScarpRecord scarpRecord = repairDaoImpl.getProductScarpRecord(scarpInfo.getProSn(),
						scarpInfo.getMoNumber(), "", scarpInfo.getDataAuth());

				// 修改工单报废数量
				repairDaoImpl.editProjectScrapQty(projectBase.getId(), scarpRecord.getScarpNum(), userId);
				// 修改制令单报废数量
				repairDaoImpl.editMoScrapQty(scarpInfo.getMoNumber(), scarpRecord.getScarpNum(),
						scarpInfo.getDataAuth(), userId);
				// 修改产品报废标志
				repairDaoImpl.editScrapFlag(scarpInfo.getProSn(), scarpRecord.getScarpNum(), scarpInfo.getDataAuth(),
						userId);
				// 修改产品不良表为已报废
				repairDaoImpl.editErrorStatusScarp("4", scarpInfo.getProSn(), scarpInfo.getDataAuth(), userId);
				// 修改产品维修状态
				repairDaoImpl.editRepairStatus(scarpInfo.getProSn(), "3", scarpInfo.getDataAuth(), userId);
				// 新增产品报废信息
				scarpInfo.setId(IdKit.simpleUUID());
				scarpInfo.setDeptId(deptId);
				scarpInfo.setCreateUser(userId);
				scarpInfo.setCreateTime(DateKit.currentTime());
				scarpInfo.setScarpFlag(scarpRecord.getScarpFlag());
				scarpInfo.setWorkstationSn(scarpRecord.getWorkstationSn());
				scarpInfo.setScarpType(scarpRecord.getScarpType());
				scarpInfo.setScarpReason(scarpRecord.getScarpReason());
				scarpInfo.setScarpTime(DateKit.currentTime());
				scarpInfo.setScarpNum(scarpRecord.getScarpNum());
				scarpInfo.setScarpMan(userId);
				scarpInfo.setWrId(scarpRecord.getWrId());
				repairDaoImpl.saveScarpInfo(scarpInfo);

				List<WipKeypScarpRecord> scarpRecords = repairDaoImpl.getWipKeypScarpRecord(scarpInfo.getProSn(),
						scarpInfo.getMoNumber(), scarpInfo.getDataAuth());
				List<Object[]> whereList = new ArrayList<Object[]>();
				for (WipKeypScarpRecord keypScarpRecord : scarpRecords) {
					List<Object> list = new ArrayList<Object>();
					list.add(keypScarpRecord.getStatusNew());
					list.add(userId);
					list.add(DateKit.currentTime());
					list.add(keypScarpRecord.getKeypSn());
					list.add(scarpInfo.getProSn());
					list.add(scarpInfo.getMoNumber());
					list.add(scarpInfo.getDataAuth());
					whereList.add(list.toArray());
				}
				if (CollKit.isNotEmpty(whereList)) {
					// 修改产品组件状态
					repairDaoImpl.editKeypScarpInfo(whereList);
				}

				repairDaoImpl.editKeypIsValid(scarpInfo.getProSn(), null, scarpInfo.getMoNumber(),
						scarpInfo.getDataAuth(), userId);
				// 更新生产统计信息的报废数量
//				List<MidGroupStatisticTemp> groupStatisticTemps = repairDaoImpl
//						.getGroupStatisticTemp(trackingVo.getSnRelid());
//				if (groupStatisticTemps.size() > 0) {
//					repairDaoImpl.editGroupScrapBySnRelid(trackingVo.getSnRelid(), scarpRecord.getScarpNum(), userId);
//				} else {
//					repairDaoImpl.editMidGroupScrapQty(scarpInfo.getMoNumber(), trackingVo.getParentSn(),
//							trackingVo.getGroupId(), scarpRecord.getScarpNum(), scarpInfo.getDataAuth(), userId);
//
//				}
				// 修改T_MID_GROUP_STATISTIC 的报废数量
				repairDaoImpl.editGroupStatisticScarpQty(scarpRecord.getMoNumber(), trackingVo.getGroupId(),
						scarpInfo.getDataAuth());
			}

		} catch (Exception ex) {
			// TODO: handle exception
			logger.error("维修管理审核异常", ex);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("审核失败", "make_center"));

		}
		return Result.success(ServiceFacade.getMessageSource().getProText("审核成功", "default_module"));
	}

	@Override
	public Object getProductInfoById(RepairHttpVo httpVo) {
		return Result.success(repairDaoImpl.getProductInfoById(httpVo.getDataId(), httpVo.getGroupCode()));
	}

	@Override
	public Object getDetailErrorInfo(String id) {
		return Result.success(repairDaoImpl.getDetailErrorInfo(id));
	}

	@Override
	public Object getProSnInfo(RepairHttpVo httpVo) {
		// TODO Auto-generated method stub
		String loginName = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLoginName();
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String locale = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale();
		String res = repairDaoImpl.checkRouteByProcedure(dataAuth, httpVo.getProSn(), httpVo.getWorkStationSn(),
				httpVo.getWorkStationId(), loginName, locale);
		if (!StrKit.equals("OK", res)) {
			return Result.fail(res);
		}
		WipTracking tracking = repairDaoImpl.getTrackIngInfo(httpVo.getProSn(), dataAuth);
		if (StrKit.equals(tracking.getRepairStatus(), "1")) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("请先开始维修,再产品维修", "default_module"));
		}
		ProSnInfoVo infoVo = repairDaoImpl.getProSnInfo(dataAuth, httpVo.getProSn());
		return Result.success(infoVo);
	}

	@Override
	public Object checkSnByProcedure(String itemCode, String dataAuth, String keypSnReplace) {
		// 根据料号找料号id
		String RuleId = (String) repairDaoImpl.getRuleIdByItemCode(itemCode, dataAuth);
		if (!StrKit.isAllNotBlank(RuleId)) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("获取不到对应的规则", "default_module"));
		} else {
			// 检验SN
			String res = fixtureInfoDaoImpl.checkSnByProcedure(dataAuth, keypSnReplace, RuleId);
			if ("OK".equals(res)) {
				return Result.success("OK", res);
			} else {
				return Result.fail(ServiceFacade.getMessageSource().getProText("该替换组件SN不符合物料个体规则", "default_module"));
			}
		}
	}

	@Override
	public List<ViewRepairWorkstation> getViewRepWorkInfoByUserIdAndDataAuth(String dataAuth, String userId) {
		return repairDaoImpl.getViewRepWorkInfoByUserIdAndDataAuth(dataAuth, userId);

	}

	@Override
	public String getParentSnById(String workStationId, String dataAuth) {
		// TODO Auto-generated method stub
		CoArea info = repairDaoImpl.getParentSnById(workStationId, dataAuth);
		if (info != null) {
			return info.getParentSn();
		}
		return null;
	}

	@Override
	public List<String> getProSnListByGroupCode(String groupCode) {
		String sql = "SELECT DISTINCT T.PRO_SN        AS MKEY,\n" +
				"                T.PRO_SN        AS VAL,\n" +
				"                T.MO_NUMBER,\n" +
				"                T1.ITEM_CODE,\n" +
				"                T1.ID AS ITEM_ID,\n" +
				"                T5.AREA_SN,\n" +
				"                T5.ID AS AREA_ID,\n" +
				"                T.GROUP_CODE,\n" +
				"                T1.ITEM_NAME,\n" +
				"                T1.ITEM_SPEC,\n" +
				"                T5.AREA_NAME,\n" +
				"                T7.GROUP_NAME,\n" +
				"                T3.PRODUCT_SIDE,\n" +
				"                T8.MODEL_VER,\n" +
				"                T4.PRO_QTY,\n" +
				"                T4.IS_SCRAP,\n" +
				"                T3.PRODUCT_STEP,\n" +
				"                T9.ID           GROUP_ID,\n" +
				"                T.DATA_AUTH, \n" +
				"                 T9.GROUP_CODE   TECH_GROUP_CODE\n" +
				"  FROM T_WIP_TRACKING T4\n" +
				"  LEFT JOIN T_WIP_DETAIL A\n" +
				"    ON A.PRO_SN = T4.PRO_SN\n" +
				"   AND A.DATA_AUTH = T4.DATA_AUTH\n" +
				"  LEFT JOIN T_WIP_ERROR T\n" +
				"    ON T.WD_ID = A.ID\n" +
				"  LEFT JOIN T_PM_MO_BASE T3\n" +
				"    ON T.MO_NUMBER = T3.MO_NUMBER\n" +
				"   AND T.DATA_AUTH = T3.DATA_AUTH\n" +
				"  LEFT JOIN T_CO_BOM T8 \n" +
				"   ON T8.ID = T3.MODEL_CODE_ID \n" +
				"  LEFT JOIN T_CO_ITEM T1\n" +
				"    ON T1.ID = T8.ITEM_CODE_ID\n" +
				"  LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T2\n" +
				"    ON T2.GROUP_CODE = T.GROUP_CODE\n" +
				"   AND T2.DATA_AUTH = T.DATA_AUTH\n" +
				"  LEFT JOIN T_CO_TECHNICS_ROUTE_CONTROL T6\n" +
				"    ON T6.SOURCE_ID = T2.ID\n" +
				"  LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T9\n" +
				"    ON T6.TARGET_ID = T9.ID\n" +
				"   AND T3.TECH_ID = T9.TECH_ID\n" +
				"  LEFT JOIN T_CO_AREA T5\n" +
				"    ON T3.AREA_ID = T5.ID\n" +
				"  LEFT JOIN T_CO_GROUP T7\n" +
				"    ON T.GROUP_CODE = T7.GROUP_CODE\n" +
				"   AND T.DATA_AUTH = T7.DATA_AUTH\n" +
				" WHERE T.REPAIR_STATUS != '2'\n" +
				"   AND T4.REPAIR_STATUS != '4'\n" +
				"   AND (T4.IS_SCRAP = 'N' OR T4.IS_SCRAP IS NULL)" +
				"   AND T9.GROUP_CODE = ?";
		List<Map<String, Object>> maps = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] { groupCode });
		// 转大写,转集合
		List<Map<String, Object>> collect = maps.stream().map(item -> MapKit.convertMapKey(item, MapKeyCaseEnum.UPPER))
				.collect(Collectors.toList());
		return collect.stream().map(item -> (String) item.get("MKEY")).collect(Collectors.toList());

	}

	@Override
	public List<Map<String, Object>> getProSnByProSn(String groupCode, String proSn) {
		String sql = "SELECT DISTINCT T.PRO_SN        AS MKEY,\n" +
				"                T.PRO_SN        AS VAL,\n" +
				"                T.MO_NUMBER,\n" +
				"                T1.ITEM_CODE,\n" +
				"                T1.ID AS ITEM_ID,\n" +
				"                T5.AREA_SN,\n" +
				"                T5.ID AS AREA_ID,\n" +
				"                T.GROUP_CODE,\n" +
				"                T1.ITEM_NAME,\n" +
				"                T1.ITEM_SPEC,\n" +
				"                T5.AREA_NAME,\n" +
				"                T7.GROUP_NAME,\n" +
				"                T3.PRODUCT_SIDE,\n" +
				"                T8.MODEL_VER,\n" +
				"                T4.PRO_QTY,\n" +
				"                T4.IS_SCRAP,\n" +
				"                T3.PRODUCT_STEP,\n" +
				"                T9.ID           GROUP_ID,\n" +
				"                T.DATA_AUTH, \n" +
				"                 T9.GROUP_CODE   TECH_GROUP_CODE\n" +
				"  FROM T_WIP_TRACKING T4\n" +
				"  LEFT JOIN T_WIP_DETAIL A\n" +
				"    ON A.PRO_SN = T4.PRO_SN\n" +
				"   AND A.DATA_AUTH = T4.DATA_AUTH\n" +
				"  LEFT JOIN T_WIP_ERROR T\n" +
				"    ON T.WD_ID = A.ID\n" +
				"  LEFT JOIN T_PM_MO_BASE T3\n" +
				"    ON T.MO_NUMBER = T3.MO_NUMBER\n" +
				"   AND T.DATA_AUTH = T3.DATA_AUTH\n" +
				"  LEFT JOIN T_CO_BOM T8 \n" +
				"   ON T8.ID = T3.MODEL_CODE_ID \n" +
				"  LEFT JOIN T_CO_ITEM T1\n" +
				"    ON T1.ID = T8.ITEM_CODE_ID\n" +
				"  LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T2\n" +
				"    ON T2.GROUP_CODE = T.GROUP_CODE\n" +
				"   AND T2.DATA_AUTH = T.DATA_AUTH\n" +
				"  LEFT JOIN T_CO_TECHNICS_ROUTE_CONTROL T6\n" +
				"    ON T6.SOURCE_ID = T2.ID\n" +
				"  LEFT JOIN T_CO_TECHNICS_ROUTE_GROUP T9\n" +
				"    ON T6.TARGET_ID = T9.ID\n" +
				"   AND T3.TECH_ID = T9.TECH_ID\n" +
				"  LEFT JOIN T_CO_AREA T5\n" +
				"    ON T3.AREA_ID = T5.ID\n" +
				"  LEFT JOIN T_CO_GROUP T7\n" +
				"    ON T.GROUP_CODE = T7.GROUP_CODE\n" +
				"   AND T.DATA_AUTH = T7.DATA_AUTH\n" +
				" WHERE T.REPAIR_STATUS != '2'\n" +
				"   AND T4.REPAIR_STATUS != '4'\n" +
				"   AND (T4.IS_SCRAP = 'N' OR T4.IS_SCRAP IS NULL)" +
				"   AND T9.GROUP_CODE = ?" +
				"   AND T.PRO_SN = ?";
		List<Map<String, Object>> maps = ServiceFacade.getDaoSupport().queryForMapList(sql,
				new Object[] { groupCode, proSn });
		// 转大写,转集合
		return maps.stream().map(item -> MapKit.convertMapKey(item, MapKeyCaseEnum.UPPER)).collect(Collectors.toList());
	}

	@Override
	public Object getWipWipTrackingById(RepairHttpVo httpVo) {
		// TODO Auto-generated method stub
		return Result.success(repairDaoImpl.getWipWipTrackingById(httpVo.getDataId()));
	}

}
