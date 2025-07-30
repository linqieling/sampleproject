package moredev.mesinfo.productionplan.productiontasks.service;

import com.more.buss.db.materialinfo.CoBom;
import com.more.buss.db.parameterconfig.SysParameterIni;
import com.more.fw.api.buss.base.HttpRequestContext;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.*;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.basic.vo.SelectorDataSourceVo;
import com.more.mes.util.log.BussLogger;
import com.more.mes.util.resolve.MapKeyToUpperCase;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.mesinfo.productionplan.productiontasks.dao.MoBaseDao;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnline;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnlineLog;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectBase;
import moredev.mesinfo.productionplan.productiontasks.model.vo.*;
import moredev.productionctrl.empmanage.model.entity.EmpDutyInfo;
import moredev.productionctrl.technologymanagement.processflow.model.entity.*;
import moredev.productionplan.productpointlist.preparedoc.model.entity.PmPrepareDoc;
import moredev.productionplan.productpointlist.preparedoc.model.vo.PmPrepareDocSubVo;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 制令单信息相关服务类
 * @version 1.0
 * @author hqj
 * @date 2023年2月2日 下午4:23:23
 */
@Service
public class MoBaseService {

	private MoBaseDao moBaseDao = new MoBaseDao();

	public BigInteger getMaxMoNumber(String projectId) {
		List<PmMoBase> pmMoBaseList = moBaseDao.getMoBaseListByProjectId(projectId);
		BigInteger maxMoNumber = new BigInteger("0");
		for (PmMoBase pmMoBase : pmMoBaseList) {
			String moNumber = pmMoBase.getMoNumber();
			String[] tempArr = moNumber.split("-");
			String tempMoNumberString = tempArr[tempArr.length - 1];
			BigInteger tempMoNumber = new BigInteger(tempMoNumberString);
			if (tempMoNumber.compareTo(maxMoNumber) == 1) {
				maxMoNumber = tempMoNumber;
			}
		}
		return maxMoNumber;
	}

	public void save(PmMoBase pmMoBase) {
		moBaseDao.save(pmMoBase);
	}

	public CoItem getCoItemByModelCodeId(String modelCodeId) {
		CoBom coBom = moBaseDao.getCoBomByModelCodeId(modelCodeId);
		CoItem coItem = null;
		if (null != coBom) {
			coItem = moBaseDao.getCoItemById(coBom.getItemCodeId());
		}

		return coItem;
	}

	public CoBom getCoBomByModelCodeId(String modelCodeId) {
		return moBaseDao.getCoBomByModelCodeId(modelCodeId);
	}

	public Map<String, String> getCoTechnicsRouteGroupStartAndEndByTechId(String techId) {

		Map<String, String> resMap = null;
		if (StrKit.isNotBlank(techId)) {
			resMap = new HashMap<String, String>();
			/*
			 * CoTechnicsRouteGroup startRouteGroup =
			 * moBaseDao.getStartProcedureByTechId(techId); CoTechnicsRouteGroup
			 * endRouteGroup = moBaseDao.getEndProcedureByTechId(techId); if (null !=
			 * startRouteGroup) { resMap.put("startRoute", startRouteGroup.getGroupName());
			 * } if (null != endRouteGroup) { resMap.put("endRoute",
			 * endRouteGroup.getGroupName()); }
			 */
			Map<String, Object> groupNameMap = moBaseDao.getStartEndGroupByTechId(techId);
			if (groupNameMap != null) {
				MapKeyToUpperCase.upperCaseMap(groupNameMap);
				resMap.put("startRoute", StrKit.toString(groupNameMap.get("START_GROUP")));
				resMap.put("endRoute", StrKit.toString(groupNameMap.get("END_GROUP")));
			}
			CoTechnics coTechnics = moBaseDao.getCoTechnicsByTechId(techId);
			if (null != coTechnics) {
				resMap.put("techProductSide", coTechnics.getProductSide());
			}
		}
		return resMap;
	}

	public String getAreaTwoTrackFlag(String areaId) {
		String twoTrackFlag = "N";
		CoArea coArea = moBaseDao.getCoAreaById(areaId);
		if (null != coArea) {
			twoTrackFlag = coArea.getIsTwoTrack();
		}
		return twoTrackFlag;
	}

	public PmMoBase getMoBaseById(String id) {
		return moBaseDao.getMoBaseById(id);
	}

	public List<CoDeviceVo> getCoDeviceVoByAreaId(String areaId, String areaType, String groupType, String productStep, String techId) {
		return moBaseDao.getCoDeviceVoByAreaId(areaId, areaType, groupType, productStep, techId);
	}

	public List<PmProjectDetailVo> getOnlineBomListByProjectId(String projectId, String productStep) {
		return moBaseDao.getOnlineBomListByProjectId(projectId, productStep);
	}

	public List<PmMoOnlineLogVo> getMoOnlineLogListByMoId(String moId) {

		return moBaseDao.getMoOnlineLogListByMoId(moId);
	}

	public List<OnlineItemVo> getOnlineItemList(String modelCodeId, String productStep, String productSide) {
		return moBaseDao.getOnlineItemList(modelCodeId, productStep, productSide);
	}

	public List<StandTimeVo> getStandTimeList(String moId) {
		return moBaseDao.getStandTimeList(moId);
	}

	public List<EsopInfoVo> getEsopInfoList(String moId, String techId) {
		return moBaseDao.getEsopInfoList(moId, techId);
	}

	public List<MaterialDetaiVo> getLoadpointList(String modelCodeId, String productSide, String deviceSeq,
												  String trackType, String dataAuth, String areaId) {
		return moBaseDao.getLoadpointList(modelCodeId, productSide, deviceSeq, trackType, dataAuth, areaId);
	}

	public String getCheckRes(String modelCodeId, String dataAuth) {
		String res = "";
		if (moBaseDao.getSysParamCount(dataAuth) <= 0) {
			if (moBaseDao.getPrepareDocCount(modelCodeId, dataAuth) <= 0) {
				res = "NO_EXISTS";
			} else {
				res = "EXISTS";
			}
		} else {
			res = "NO_NEED_CHECK";
		}
		return res;
	}

	public String checkOnlineMo(String projectId, String areaId, String trackType, String dataAuth, String productStep, List<CoDeviceVo> coDeviceVoList) {
		String res = "";
		if ("1".equals(productStep)) {
			//SMT阶别
			if (!coDeviceVoList.isEmpty()) {
				if (moBaseDao.checkOnlineDevice(areaId, trackType, dataAuth, coDeviceVoList) <= 0) {
					res = "NO_EXISTS";
				} else {
					res = "EXISTS";
				}
			} else {
				if (moBaseDao.checkOnlineMo("", areaId, trackType, dataAuth) <= 0) {
					res = "NO_EXISTS";
				} else {
					res = "EXISTS";
				}
			}
		} else {
			//非SMT阶别
			//判断有无设备列表(线体/工作中心)
			if (!coDeviceVoList.isEmpty()) {
				//有设备->工作中心
				//判断在线设备表中是否已存在(工作中心)
				if (moBaseDao.checkOnlineDevice(trackType, dataAuth, coDeviceVoList) <= 0) {
					res = "NO_EXISTS";
				} else {
					res = "EXISTS";
				}
			} else {
				//无设备->线体
				//判断在线制令单中是否已存在(线体)
				if (moBaseDao.checkOnlineMo("", areaId, trackType, dataAuth) <= 0) {
					res = "NO_EXISTS";
				} else {
					res = "EXISTS";
				}
			}
		}
		return res;
	}
	/**
	 * @Description: 制令单上线功能
	 * @Param: userPrincipal 用户信
	 * @Param: map 前端请求信息
	 * @Return: Object 返回结果
	 * @Author: wzy
	 * @ChangeLog: 2023-2-22 wzy 创建方法
	 */
	@SuppressWarnings("all")
	public Object saveOnlineMo(UserPrincipal userPrincipal, Map<String, Object> map) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		OnlineVo onlineVo = null;
		String moLogId = null;
		String dataAuth = userPrincipal.getDataAuth();
		try {
			onlineVo = JsonKit.fromJsonI18n(JsonKit.toJson(map), OnlineVo.class);
			// 上线时如果没有轨道类型，赋默认值S
			if (StrKit.isBlank(onlineVo.getTrackType())) {
				onlineVo.setTrackType("S");
			}
			String dataId = onlineVo.getDataId();
			if (StrKit.isBlank(dataId)) {
				dataId = onlineVo.getId();
			}
			long count = moBaseDao.getOnlineMoArea(onlineVo.getMoNumber(), onlineVo.getAreaId(), dataAuth);
			if (count > 0) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("该制令单已在其他线别上","default_module"));
			}
			PmMoOnline pmMoOnline = moBaseDao.getMoTechInfoByOnLine(onlineVo.getMoNumber(), dataAuth);

			//校验原先是否存在FQC单未完成,
			//完成状态是：已撤销、筛选完成、批退、已审核且让步接收、已审核且OK
			//未完成：送检中、送检完成、检验中、检验完成、已审核NG未评审、已审核NG部分接收、已审核NG拒收
			if (null != pmMoOnline) {
				if(!StrKit.toString(pmMoOnline.getTechId()).equals(onlineVo.getTechId())) {
					long countT = moBaseDao.isExitNotCompletedFQC(pmMoOnline.getTechId(), dataAuth);
					if (countT > 0) {
						return Result.fail(ServiceFacade.getMessageSource().getProText("原工艺流程存在未完成的FQC单，请选择原工艺流程","default_module"));
					}
				}
			}
			// 判断是否超过工单计划数量
			String releaseStatus = "2";
			PmProjectBase projectBase = moBaseDao.getProjectInfo(onlineVo.getProjectId());
			SysParameterIni parameterIni = moBaseDao.getParameterInfo("O001", dataAuth);
			if (parameterIni.getVrValue().equals("1")) {
				boolean areaFlag = false;
				List<CoTechnicsRouteGroup> routeGroupList = moBaseDao.getGroupByTechId(onlineVo.getTechId());
				for (CoTechnicsRouteGroup routeGroup : routeGroupList) {
					if("Y".equals(routeGroup.getIsParent())) {
						continue;
					}
					CoArea coArea = moBaseDao.getAreaGroupByTech(routeGroup.getGroupCode(), onlineVo.getAreaId(),
							dataAuth);
					if (null == coArea) {
						areaFlag = true;
						return Result.fail(ServiceFacade.getMessageSource().getProText("工艺流程的工序未全部存在于线体工序内", "default_module")+routeGroup.getGroupCode());
					}
				}
			}
			if (null != projectBase) {
				Map<String, Object> moPlanQtySumMap = moBaseDao.getMoPlanQtySum(onlineVo.getProjectId(),
						onlineVo.getProductStep(), onlineVo.getProductSide(), onlineVo.getId());
				int moPlanQtySum = 0;
				if (moPlanQtySumMap != null && !moPlanQtySumMap.isEmpty()) {
					moPlanQtySum = StrKit.isBlank(StrKit.toString(moPlanQtySumMap.get("PLAN_QTY"))) ? 0
							: StrKit.toInt(StrKit.toString(moPlanQtySumMap.get("PLAN_QTY")), 0);
				}
				BigDecimal tempNum = projectBase.getPlanQty()
						.add(null == projectBase.getScrapQty() ? new BigDecimal(0) : projectBase.getScrapQty())
						.subtract(new BigDecimal(moPlanQtySum)).subtract(onlineVo.getPlanQty());
				if (tempNum.compareTo(new BigDecimal(0)) == -1) {
					return Result.fail(ServiceFacade.getMessageSource().getProText("制令单计划数量大于工单的可下达数量","default_module"));
				}
				if (tempNum.compareTo(new BigDecimal(0)) == 0) {
					releaseStatus = "3";
				}
			}
			// 校验工艺是否维护前置工艺，且前置工艺已经上线
			// 2024-04-26，林逸轩，#38528， 仅SMT阶别，前后置工艺需由同一个工单下达出来，非SMT阶别无需校验为同一个工单
			String preposeTechId = moBaseDao.isExitPreposeTech(onlineVo.getTechId(), dataAuth, onlineVo.getMoNumber()
					, onlineVo.getProductStep());
			if (preposeTechId.equals("NG")) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("该工艺流程维护前置工艺，需先上线前置工艺的制令单","default_module"));
			}

			status = transactionManager.getTransaction();
			// 判判断当前线别是否已存在在线的制令单,若存在提示"当前线别已存在在线制令单,是否覆盖"
			if ("Y".equals(onlineVo.getCoverFlag())) {
				// 需要覆盖,将已上线的制令单下线(调用下线存储)
				String res = "";
				if ("1".equals(onlineVo.getProductStep())) {
					res = moBaseDao.downLine(dataAuth, onlineVo.getAreaId(), onlineVo.getTrackType(),
							userPrincipal.getLoginName(), userPrincipal.getLocale());
				} else {
					res = moBaseDao.downLine(dataAuth, onlineVo.getAreaId(), "", userPrincipal.getLoginName(),
							userPrincipal.getLocale());
				}
				if (res.indexOf("NG") != -1) {
					transactionManager.rollback(status);
					return Result.fail(res);
				}

			}
			List<EmpDutyInfo> empList = moBaseDao.getEmpDutyOnInfo(onlineVo.getAreaId(), dataAuth, "1");
			moBaseDao.offEmpDutyInfo(userPrincipal.getUserId(), DateKit.currentTime(), onlineVo.getAreaId(), dataAuth,
					"1");
			if (empList != null && !empList.isEmpty()) {
				for (EmpDutyInfo empDutyInfo : empList) {
					long diff = empDutyInfo.getOnTime().getTime() - DateKit.currentTime().getTime();
					long days = diff / (1000 * 60 * 60 * 24);
					long hours = (diff - days * (1000 * 60 * 60 * 24)) / (1000 * 60 * 60);
					long minutes = (diff - days * (1000 * 60 * 60 * 24) - hours * (1000 * 60 * 60)) / (1000 * 60);
					moBaseDao.insertDutyInfoLog(IdKit.simpleUUID(), dataAuth, DateKit.currentTime(),
							userPrincipal.getUserId(), "2", ServiceFacade.getMessageSource().getProText("制令单上线","default_module"),
							empDutyInfo.getMemo(), empDutyInfo.getWorkstationId(), empDutyInfo.getMoNumber(),
							empDutyInfo.getAreaId(), new BigDecimal(minutes));
				}
			}
			// 判断是否需要新增制令单上线指示单记录
			if ("add".equals(onlineVo.getPrepareFlag())) {
				PmPrepareDoc prepareDoc = moBaseDao.getPrepareDocInfo(onlineVo.getModelCodeId(), dataAuth);
				String prepareDocId = IdKit.simpleUUID();

//				moBaseDao.insertPmPrepareMo(prepareDocId, dataAuth, DateKit.currentTime(), userPrincipal.getUserId(),
//						prepareDoc.getPrepareDoc(), prepareDoc.getStatus(), onlineVo.getMoNumber(),
//						onlineVo.getMountMode(), onlineVo.getMemo());

				//zy 2023-07-26    修改getMountMode为getModelCodeId
				moBaseDao.insertPmPrepareMo(prepareDocId, dataAuth, DateKit.currentTime(), userPrincipal.getUserId(),
						prepareDoc.getPrepareDoc(), prepareDoc.getStatus(), onlineVo.getMoNumber(),
						onlineVo.getModelCodeId(), onlineVo.getMemo());
				List<PmPrepareDocSubVo> docSubVoList = moBaseDao.getPrepareDocSubInfo(prepareDoc.getId());
				if (CollKit.isNotEmpty(docSubVoList)) {
					for (PmPrepareDocSubVo pareDocSub : docSubVoList) {
						moBaseDao.insertPmPrepareMoSub(IdKit.simpleUUID(), dataAuth, DateKit.currentTime(),
								userPrincipal.getUserId(), prepareDocId, pareDocSub.getItemId(), pareDocSub.getItemSn(),
								pareDocSub.getItemName(), pareDocSub.getItemType(), pareDocSub.getProductStep(),
								pareDocSub.getAffectInfo(), pareDocSub.getStatus(), pareDocSub.getCheckUser(),
								pareDocSub.getCheckTime(), pareDocSub.getCheckMemo(), pareDocSub.getCheckUserName(),
								pareDocSub.getAuditUser(), pareDocSub.getAuditTime(), pareDocSub.getAuditUserName(),
								pareDocSub.getAuditMemo());

					}
				}
			}

			// 判断在线制令单信息表是否存在当前制令单
			if ("1".equals(onlineVo.getProductStep())) {
				// SMT阶
				count = moBaseDao.checkOnlineMo("", onlineVo.getAreaId(), onlineVo.getTrackType(), dataAuth,
						onlineVo.getMoNumber());
			} else {
				// 非SMT阶
				count = moBaseDao.checkOnlineMo("", onlineVo.getAreaId(), "", dataAuth, onlineVo.getMoNumber());
			}
			if (count == 0) {
				if ("1".equals(onlineVo.getProductStep())) {
					// 若不存在则删除该表线别下的其他制令单
					moBaseDao.delOnlineMoInfo(onlineVo.getAreaId(), onlineVo.getTrackType(), dataAuth);
					// 修改被转产的制令单的下线时间
					moBaseDao.editMoLineLogOff(onlineVo.getAreaId(), onlineVo.getTrackType(), onlineVo.getMoNumber(),
							dataAuth, userPrincipal.getUserId());

				} else {
					moBaseDao.delOnlineMoInfo(onlineVo.getAreaId(), "", dataAuth);
					moBaseDao.editMoLineLogOff(onlineVo.getAreaId(), "", onlineVo.getMoNumber(), dataAuth,
							userPrincipal.getUserId());
				}
                CoBom coBom = moBaseDao.getCoBomByModelCodeId(onlineVo.getModelCodeId());
				// 新增制令单上线信息
				moBaseDao.insertPmMoOnline(IdKit.simpleUUID(), dataAuth, DateKit.currentTime(),
						userPrincipal.getUserId(), onlineVo.getProjectId(), onlineVo.getMoNumber(),
						onlineVo.getModelCodeId(), coBom.getModelVer(), onlineVo.getProductStep(), onlineVo.getAreaId(),
						onlineVo.getStatus(), onlineVo.getProductSide(), onlineVo.getPlanQty(), onlineVo.getTrackType(),
						onlineVo.getMountMode(), onlineVo.getTechId(), onlineVo.getMemo(), dataId);
				PmMoBase moBase = moBaseDao.getMoBaseInfo(dataId);
				moLogId = IdKit.simpleUUID();
				moBaseDao.insertPmMoOnlineLog(moLogId, dataAuth, DateKit.currentTime(), userPrincipal.getUserId(),
						onlineVo.getProjectId(), onlineVo.getMoNumber(), onlineVo.getModelCodeId(), "",
						onlineVo.getProductStep(), onlineVo.getAreaId(), onlineVo.getStatus(),
						onlineVo.getProductSide(), onlineVo.getPlanQty(), onlineVo.getTrackType(),
						onlineVo.getMountMode(), onlineVo.getTechId(), onlineVo.getMemo(), moBase.getInputQty(),
						moBase.getOutputQty(), moBase.getScrapQty(), moBase.getPlanStartTime(), moBase.getPlanEndTime(),
						moBase.getActualStartTime(), moBase.getActualEndTime(), moBase.getActualOnlineTime(),
						onlineVo.getSnRuleId(), onlineVo.getControlType(), moBase.getPanelQty(), moBase.getLinkQty(),
						"", "", onlineVo.getStartGroup(), onlineVo.getEndGroup(), moBase.getCloseReason(),
						moBase.getCloseTime(), moBase.getCloseEmp(), dataId, onlineVo.getModelCode());
				moBaseDao.editOutMoInfo(onlineVo.getMoNumber(), dataAuth, userPrincipal.getUserId());
			} else {
				moBaseDao.editMoOnlineModel(dataId, dataAuth, onlineVo.getProductStep(), onlineVo.getAreaId(),
						onlineVo.getStatus(), onlineVo.getProductSide(), onlineVo.getPlanQty(), onlineVo.getTrackType(),
						onlineVo.getMountMode(), onlineVo.getTechId(), onlineVo.getMemo());

				PmMoOnlineLog moOnlineLog = moBaseDao.getPmMoOnlineLog(onlineVo.getMoNumber(), dataAuth);
				moLogId = moOnlineLog.getId();
			}
			List<CoDeviceVo> deviceVoList = onlineVo.getDeviceVoList();
			if (CollKit.isEmpty(deviceVoList)) {

				moBaseDao.savePmDeviceOnline(IdKit.simpleUUID(), dataAuth, DateKit.currentTime(),
						userPrincipal.getUserId(), onlineVo.getMoNumber(), onlineVo.getAreaId(), "", "", "", null);
				moBaseDao.savePmDeviceOnlineLog(IdKit.simpleUUID(), dataAuth, DateKit.currentTime(),
						userPrincipal.getUserId(), onlineVo.getMoNumber(), moLogId, "", "", "", "", "", "", "",
						onlineVo.getMemo());
			} else {
				/**
                 * 增加非SMT阶别上线到工作中心
                 */
                //判断阶别
                if ("1".equals(onlineVo.getProductStep())) {
                    //SMT阶别, 上线到线体
                    for (CoDeviceVo coDeviceVo : deviceVoList) {
                        moBaseDao.savePmDeviceOnline(IdKit.simpleUUID(), dataAuth, DateKit.currentTime(),
                                userPrincipal.getUserId(), onlineVo.getMoNumber(), onlineVo.getAreaId(), "1",
                                coDeviceVo.getDeviceId(), coDeviceVo.getTrackType(), coDeviceVo.getDeviceSeq());
                        moBaseDao.savePmDeviceOnlineLog(IdKit.simpleUUID(), dataAuth, DateKit.currentTime(),
                                userPrincipal.getUserId(), onlineVo.getMoNumber(), moLogId, "1", coDeviceVo.getTrackType(),
                                coDeviceVo.getDeviceId(), coDeviceVo.getDeviceSn(), coDeviceVo.getDeviceType(),
                                coDeviceVo.getDeviceName(), coDeviceVo.getDeviceModel(), onlineVo.getMemo());
                    }
                } else {
                    //非SMT阶别, 上线到工作中心
                    for (CoDeviceVo coDeviceVo : deviceVoList) {
                        moBaseDao.savePmDeviceOnline(IdKit.simpleUUID(), dataAuth, DateKit.currentTime(),
                                userPrincipal.getUserId(), onlineVo.getMoNumber(), coDeviceVo.getAreaId(), "1",
                                coDeviceVo.getDeviceId(), coDeviceVo.getTrackType(), coDeviceVo.getDeviceSeq());
                        moBaseDao.savePmDeviceOnlineLog(IdKit.simpleUUID(), dataAuth, DateKit.currentTime(),
                                userPrincipal.getUserId(), onlineVo.getMoNumber(), moLogId, "1", coDeviceVo.getTrackType(),
                                coDeviceVo.getDeviceId(), coDeviceVo.getDeviceSn(), coDeviceVo.getDeviceType(),
                                coDeviceVo.getDeviceName(), coDeviceVo.getDeviceModel(), onlineVo.getMemo());
                    }
                }
			}
			List<MaterialDetaiVo> materialList = onlineVo.getMaterialList();
			if (CollKit.isNotEmpty(materialList)) {
				for (MaterialDetaiVo materialDetaiVo : materialList) {
					count = moBaseDao.getMaterialOnlineInfo(materialDetaiVo.getDeviceSeq(),
							materialDetaiVo.getTableNo(), materialDetaiVo.getLoadpoint(), materialDetaiVo.getChanelSn(),
							onlineVo.getAreaId(), dataAuth);
					String isLoad = "N";
					if (count > 0) {
						moBaseDao.insertStationItem(onlineVo.getMoNumber(), onlineVo.getAreaId(),
								onlineVo.getTrackType(), materialDetaiVo.getDeviceSeq(), materialDetaiVo.getTableNo(),
								materialDetaiVo.getLoadpoint(), materialDetaiVo.getChanelSn(), dataAuth,
								userPrincipal.getUserId());
						isLoad = "Y";

					}
					String materialOnlineId = IdKit.simpleUUID();
					moBaseDao.saveMaterialOnline(materialOnlineId, dataAuth, DateKit.currentTime(),
							userPrincipal.getUserId(), onlineVo.getAreaId(), materialDetaiVo.getChanelSn(),
							materialDetaiVo.getDeviceTypeName(), materialDetaiVo.getGroupSn(),
							materialDetaiVo.getDeviceSeq(), "N", materialDetaiVo.getIsSkip(),
							materialDetaiVo.getIsTray(), materialDetaiVo.getItemCodeId(),
							materialDetaiVo.getLoadpoint(), onlineVo.getModelCodeId(), onlineVo.getMoNumber(),
							materialDetaiVo.getMtId(), materialDetaiVo.getPointLocation(), materialDetaiVo.getTableNo(),
							materialDetaiVo.getPointQty(), onlineVo.getProductSide(), onlineVo.getProjectId(),
							onlineVo.getTrackType(), materialDetaiVo.getFeederSpec(), isLoad);
					moBaseDao.saveMaterialChangeLog(IdKit.simpleUUID(), dataAuth, DateKit.currentTime(),
							userPrincipal.getUserId(), onlineVo.getAreaId(), materialDetaiVo.getChanelSn(),
							materialDetaiVo.getDeviceSeq(), materialDetaiVo.getIsSkip(), materialDetaiVo.getIsTray(),
							materialDetaiVo.getItemCodeId(), materialDetaiVo.getLoadpoint(), materialDetaiVo.getMtId(),
							materialDetaiVo.getPointLocation(), materialDetaiVo.getPointQty(),
							StrKit.isBlank(materialDetaiVo.getTableNo()) ? null
									: new BigDecimal(materialDetaiVo.getTableNo()),
							materialDetaiVo.getTrackType(), "1", materialOnlineId);

				}
				// 断当前设备是否上料完成
				for (MaterialDetaiVo materialDetaiVo : materialList) {
					count = moBaseDao.isLoadMaterialOnline(materialDetaiVo.getDeviceSeq(), onlineVo.getAreaId(),
							dataAuth, onlineVo.getMoNumber(), "N", "N");
					if (count == 0) {
						moBaseDao.updateDeviceOnline(onlineVo.getAreaId(), materialDetaiVo.getTrackType(), dataAuth,
								materialDetaiVo.getDeviceSeq());
					}
				}
			}
			// 修改制令单信息
			moBaseDao.editMoBaseInfo(dataId, dataAuth, DateKit.currentTime(), userPrincipal.getUserId(),
					onlineVo.getProjectId(), onlineVo.getStatus(), onlineVo.getProductStep(), onlineVo.getProductSide(),
					onlineVo.getAreaId(), onlineVo.getPlanQty(), onlineVo.getPlanStartTime(), onlineVo.getPlanEndTime(),
					onlineVo.getSnRuleId(), onlineVo.getTransferSn(), onlineVo.getControlType(), onlineVo.getPanelQty(),
					onlineVo.getLinkQty(), onlineVo.getMaxRepairQty(), onlineVo.getTechId(), onlineVo.getStartGroup(),
					onlineVo.getEndGroup(), onlineVo.getMemo(), onlineVo.getTrackType(), onlineVo.getMountMode());
			// 修改工单下达状态
			moBaseDao.editProjectStatus(releaseStatus, dataId, DateKit.currentTime(), userPrincipal.getUserId());
			List<EmpDutyInfo> empDutyList = moBaseDao.getEmpDutyOffInfo(onlineVo.getAreaId(), dataAuth, "2");
			// 员工上岗
			moBaseDao.onEmpDutyInfo(onlineVo.getAreaId(), onlineVo.getMoNumber(), dataAuth, userPrincipal.getUserId());
			if (CollKit.isNotEmpty(empDutyList)) {
				for (EmpDutyInfo empDutyInfo : empDutyList) {
					moBaseDao.saveEmpDutyLog(IdKit.simpleUUID(), dataAuth, DateKit.currentTime(),
							userPrincipal.getUserId(), empDutyInfo.getId(), "1", DateKit.currentTime(), "制令单上线",
							empDutyInfo.getMemo(), empDutyInfo.getWorkstationId(), onlineVo.getMoNumber(),
							empDutyInfo.getAreaId());

				}
			}

			// 新增制令单工艺信息 工艺流程类型为单据工艺
			saveMoTechInfo(onlineVo.getMoNumber(), onlineVo.getTechId(), dataAuth, userPrincipal,preposeTechId);
			transactionManager.commit(status);
		} catch (Exception e) {
			e.printStackTrace();
			BussLogger.productInfo(this.getClass(), BussLogger.getStackMsg(e));
			// TODO: handle exception
			transactionManager.rollback(status);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),e.toString());
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("上线成功","default_module"));
	}

	void saveMoTechInfo(String moNumber, String technicsId, String dataAuth, UserPrincipal userPrincipal,String preposeTechId) {
		boolean tempFlag = true;
		String tempStr = "";
		CoTechnics technics = moBaseDao.getMoTechInfo(moNumber, dataAuth);
		String tempTechId = "";
		String oldTechId = technicsId;
		if (null != technics) {
			// 已有数据,则判断工艺是否和当前工艺是否一致
			//存在之前的制令单+工艺流程，要取最新的工艺流程，防止工艺流程被修改，制令单重新上线没有获取到 2023.08.31 yy
			tempTechId = StrKit.toString(technics.getId());
			if (!technicsId.equals(tempTechId)) {
				// 若不一致,则删除之前已有的数据
				tempStr = "del";
			} else {
				tempFlag = false;
			}
		}
		if (tempFlag) {
			// 获取工艺信息
			CoTechnics techniceInfo = moBaseDao.getTechniceInfoById(oldTechId);
			// 新增制令单工艺信息
			String newTechId = IdKit.simpleUUID();
			// 获取工艺流程工序信息
			List<CoTechnicsRouteGroup> routeGroupList = moBaseDao.getTechniceRouteGroupById(oldTechId);
			// 获取工艺流程控制(连线)信息
			List<CoTechnicsRouteControl> routeControlList = moBaseDao.getTechniceRouteControlById(oldTechId);
			// 获取工艺流程管控参数信息
			List<CoTechnicsRouteParam> routeParamList = moBaseDao.getTechniceRouteParamById(oldTechId);
			// 获取工艺流程工序自定义参数信息
			List<CoTechnicsRouteCustattr> routeCustattrList = moBaseDao.getTechniceRouteCustAttrById(oldTechId);
			// 获取工艺流程信息
			List<CoTechnicsRoute> routeList = moBaseDao.getTechniceRouteByTechId(oldTechId);
			// 增加获取工序半成品信息
			List<CoTechnicsBranchProcess> technicsBranchProcessByTechId = moBaseDao.getTechnicsBranchProcessByTechId(oldTechId);

			for (CoTechnicsRouteGroup routeGroup : routeGroupList) {
				String routeId = IdKit.simpleUUID();// 工艺工序ID
				for (CoTechnicsRouteControl routeControl : routeControlList) {
					String rgId = IdKit.simpleUUID();// 工艺流程连线ID
					for (CoTechnicsRoute technicsRoute : routeList) {
						String techJson = technicsRoute.getRouteJson();
						techJson = techJson.replace(routeControl.getId(), rgId);
						technicsRoute.setRouteJson(techJson);
					}

					for (CoTechnicsRouteParam routeParam : routeParamList) {
						if (routeParam.getRgId().equals(routeControl.getId())) {
							routeParam.setRgId(rgId);
						}
					}

					for (CoTechnicsRouteControl technicsRouteControl : routeControlList) {
						if (StrKit.isNotBlank(technicsRouteControl.getRealLinkId())
								&& technicsRouteControl.getRealLinkId().equals(routeControl.getId())) {
							technicsRouteControl.setRealLinkId(rgId);
						}
					}
					routeControl.setId(rgId);

					if (routeControl.getSourceId().equals(routeGroup.getId())) {
						routeControl.setSourceId(routeId);
					}

					if (routeControl.getTargetId().equals(routeGroup.getId())) {
						routeControl.setTargetId(routeId);
					}

				}

				for (CoTechnicsRoute route : routeList) {
					String techJson = route.getRouteJson();
					techJson = techJson.replace(routeGroup.getId(), routeId);
					route.setRouteJson(techJson);

					if (StrKit.isNotBlank(route.getMoInputId()) && route.getMoInputId().equals(routeGroup.getId())) {
						route.setMoInputId(routeId);
					}

					if (StrKit.isNotBlank(route.getMoOutputId()) && route.getMoOutputId().equals(routeGroup.getId())) {
						route.setMoOutputId(routeId);
					}

					if (StrKit.isNotBlank(route.getPoInputId()) && route.getPoInputId().equals(routeGroup.getId())) {
						route.setPoInputId(routeId);
					}

					if (StrKit.isNotBlank(route.getPoOutputId()) && route.getPoOutputId().equals(routeGroup.getId())) {
						route.setPoOutputId(routeId);
					}

					if (StrKit.isNotBlank(route.getItemConnectId())
							&& route.getItemConnectId().equals(routeGroup.getId())) {
						route.setItemConnectId(routeId);
					}

					if (StrKit.isNotBlank(route.getStartGroupId())
							&& route.getStartGroupId().equals(routeGroup.getId())) {
						route.setStartGroupId(routeId);
					}

					if (StrKit.isNotBlank(route.getEndGroupId()) && route.getEndGroupId().equals(routeGroup.getId())) {
						route.setEndGroupId(routeId);
					}

					if (StrKit.isNotBlank(route.getFqcGroup()) && route.getFqcGroup().equals(routeGroup.getId())) {
						route.setFqcGroup(routeId);
					}

					if (StrKit.isNotBlank(route.getFaiGroup()) && route.getFaiGroup().equals(routeGroup.getId())) {
						route.setFaiGroup(routeId);
					}

					if (StrKit.isNotBlank(route.getAgingStart()) && route.getAgingStart().equals(routeGroup.getId())) {
						route.setAgingStart(routeId);
					}

					if (StrKit.isNotBlank(route.getAgingEnd()) && route.getAgingEnd().equals(routeGroup.getId())) {
						route.setAgingEnd(routeId);
					}

					if (StrKit.isNotBlank(route.getPrinterGroup())
							&& route.getPrinterGroup().equals(routeGroup.getId())) {
						route.setPrinterGroup(routeId);
					}

					if (StrKit.isNotBlank(route.getReflowStart())
							&& route.getReflowStart().equals(routeGroup.getId())) {
						route.setReflowStart(routeId);
					}

				}

				for (CoTechnicsRouteCustattr routeCustattr : routeCustattrList) {
					if (routeCustattr.getRouteGroupId().equals(routeGroup.getId())) {
						routeCustattr.setRouteGroupId(routeId);
					}
				}
                //更新在制产品的工艺工序ID
				moBaseDao.updateOldTechTrackingTechGroupInfo(routeId, routeGroup.getId());
				routeGroup.setId(routeId);
			}

			// 新增工艺流程管控参数信息
			for (CoTechnicsRouteParam routeParam : routeParamList) {
				routeParam.setId(IdKit.simpleUUID());
				routeParam.setDataAuth(userPrincipal.getDataAuth());
				routeParam.setDeptId(userPrincipal.getDeptId());
				routeParam.setCreateTime(DateKit.currentTime());
				routeParam.setCreateUser(userPrincipal.getUserId());
				routeParam.setTechId(newTechId);
				moBaseDao.saveCoTechnicsRouteParam(routeParam);
			}

			// 新增工艺流程控制(连线)信息List<CoTechnicsRouteControl> routeControlList
			for (CoTechnicsRouteControl routeControl : routeControlList) {
				routeControl.setDataAuth(userPrincipal.getDataAuth());
				routeControl.setDeptId(userPrincipal.getDeptId());
				routeControl.setCreateTime(DateKit.currentTime());
				routeControl.setCreateUser(userPrincipal.getUserId());
				routeControl.setTechId(newTechId);
				moBaseDao.saveCoTechnicsRouteControl(routeControl);
			}

			// 新增工艺流程工序自定义参数信息 List<CoTechnicsRouteCustattr> routeCustattrList
			for (CoTechnicsRouteCustattr routeCustattr : routeCustattrList) {
				routeCustattr.setId(IdKit.simpleUUID());
				routeCustattr.setDataAuth(userPrincipal.getDataAuth());
				routeCustattr.setDeptId(userPrincipal.getDeptId());
				routeCustattr.setCreateTime(DateKit.currentTime());
				routeCustattr.setCreateUser(userPrincipal.getUserId());
				routeCustattr.setTechId(newTechId);
				moBaseDao.saveCoTechnicsRouteCustattr(routeCustattr);
			}

			// 新增工艺流程工序信息 List<CoTechnicsRouteGroup> routeGroupList
			for (CoTechnicsRouteGroup routeGroup : routeGroupList) {
				routeGroup.setDataAuth(userPrincipal.getDataAuth());
				routeGroup.setDeptId(userPrincipal.getDeptId());
				routeGroup.setCreateTime(DateKit.currentTime());
				routeGroup.setCreateUser(userPrincipal.getUserId());
				routeGroup.setTechId(newTechId);
				moBaseDao.saveCoTechnicsRouteGroup(routeGroup);
			}

			// 新增工艺流程信息 List<CoTechnicsRoute> routeList
			for (CoTechnicsRoute coTechnicsRoute : routeList) {
				coTechnicsRoute.setId(IdKit.simpleUUID());
				coTechnicsRoute.setDataAuth(userPrincipal.getDataAuth());
				coTechnicsRoute.setDeptId(userPrincipal.getDeptId());
				coTechnicsRoute.setCreateTime(DateKit.currentTime());
				coTechnicsRoute.setCreateUser(userPrincipal.getUserId());
				coTechnicsRoute.setTechId(newTechId);
				moBaseDao.saveCoTechnicsRoute(coTechnicsRoute);
			}

			// 新增工序半成品信息 List<CoTechnicsBranchProcess> technicsBranchProcessByTechId
			for (CoTechnicsBranchProcess branchProcess: technicsBranchProcessByTechId) {
				branchProcess.setId(IdKit.simpleUUID());
				ServiceFacade.getAppToolService().addSysDefCol(branchProcess, userPrincipal);
				branchProcess.setTechId(newTechId);
				moBaseDao.saveCoTechnicsBranchProcess(branchProcess);
			}

			// CoTechnics technics
			techniceInfo.setId(newTechId);
			techniceInfo.setDataAuth(userPrincipal.getDataAuth());
			techniceInfo.setDeptId(userPrincipal.getDeptId());
			techniceInfo.setCreateTime(DateKit.currentTime());
			techniceInfo.setCreateUser(userPrincipal.getUserId());
			techniceInfo.setEditTime(null);
			techniceInfo.setEditUser(null);
			techniceInfo.setDefaultFlag("N");
			techniceInfo.setMoNumber(moNumber);
			techniceInfo.setTechType("1");
			techniceInfo.setPreposeTech(preposeTechId);
			techniceInfo.setTechnicsCode(techniceInfo.getTechnicsCode() + "-" + moNumber);
			moBaseDao.saveCoTechnics(techniceInfo);

			moBaseDao.insertTechnicsModel(oldTechId, newTechId, moNumber, dataAuth, userPrincipal.getUserId());
			moBaseDao.insertTechnicsRouteCount(oldTechId, newTechId, moNumber, dataAuth, userPrincipal.getUserId());
			// 修改上线制令单工艺字段
			moBaseDao.updateMoTechInfo(newTechId, moNumber, dataAuth, userPrincipal.getUserId());
			moBaseDao.updateOnlineMoTechInfo(newTechId, moNumber, dataAuth, userPrincipal.getUserId());
            moBaseDao.updateOldTechTrackingInfo(newTechId, tempTechId);
		}
		if ("del".equals(tempStr)) {
			moBaseDao.delTechniceInfo(tempTechId);
			moBaseDao.delTechniceModel(tempTechId);
			moBaseDao.delTechniceRoute(tempTechId);
			moBaseDao.delTechniceRouteControl(tempTechId);
			moBaseDao.delTechniceRouteCount(tempTechId);
			moBaseDao.delTechniceRouteGroup(tempTechId);
			moBaseDao.delTechniceRouteParam(tempTechId);
			moBaseDao.delTechniceRouteCustAttr(tempTechId);
		}
	}
	@SuppressWarnings("all")
	public Object initMoInfo(UserPrincipal userPrincipal, List<PmMoBase> moList) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			boolean statusFlag = false;
			boolean onlineFlag = false;
			for (PmMoBase pmMoBase : moList) {
				pmMoBase = moBaseDao.getMoBaseInfo(pmMoBase.getId());
				if (!pmMoBase.getStatus().equals("1") && !pmMoBase.getStatus().equals("2")) {
					statusFlag = true;
					break;
				}
				if (moBaseDao.getOnlineMo(pmMoBase.getMoNumber(), pmMoBase.getDataAuth()) > 0) {
					onlineFlag = true;
					break;
				}
			}
			if (onlineFlag) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("上线的制令单需先下线","default_module"));
			}
			if (statusFlag) {
				return Result.fail(ServiceFacade.getMessageSource().getProText("只能初始化开立或投产的制令单","default_module"));
			}
			status = transactionManager.getTransaction();
			boolean initFlag = false;
			String res = "";
			for (PmMoBase pmMoBase : moList) {
				res = moBaseDao.initMoNumber(pmMoBase.getDataAuth(), pmMoBase.getMoNumber(), userPrincipal.getLoginName(),
						userPrincipal.getLocale());
				if (res.indexOf("NG") != -1) {
					initFlag = true;
					break;
				}
			}
			if (initFlag) {
				transactionManager.rollback(status);
				return Result.fail(res);
			}
			transactionManager.commit(status);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("初始化失败","default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("初始化成功","default_module"));
	}

	public Object getBadInfo(String dataId, String dataAuth) {
		List<Map<String, Object>> badList = moBaseDao.getBadInfo(dataAuth, dataId);
		return Result.success(badList);
	}

	/**
	 * @Description: 制令单清除功能
	 * @Param: lastErrorList 不良信息
	 * @Return: Object 返回结果
	 * @Author: wzy
	 * @ChangeLog: 2023-2-22 wzy 创建方法
	 */
	public Object clearGroupErrorSave(List<LastErrorVo> lastErrorList) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			status = transactionManager.getTransaction();
			for (LastErrorVo lastErrorVo : lastErrorList) {
				moBaseDao.delWipLastError(lastErrorVo.getId());
			}
			transactionManager.commit(status);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(status);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("解除失败","default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("解除成功","default_module"));
	}

	/**
	 * @Description: 校验是否可以关结
	 * @Param: dataId 制令单ID
	 * @Return: Object 返回结果
	 * @Author: wzy
	 * @ChangeLog: 2023-2-22 wzy 创建方法
	 */
	public Object checkCloseInfo(String dataId) {
		// TODO Auto-generated method stub
		PmMoBase base = moBaseDao.getMoBaseById(dataId);
		if (base.getStatus().equals("3")) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("制令单已关结","default_module"));
		}
		if (moBaseDao.getOnlineMo(base.getMoNumber(), base.getDataAuth()) > 0) {
			return Result.fail(ServiceFacade.getMessageSource().getProText("上线的制令单无法关结","default_module"));
		}
		return Result.success("OK");
	}

	public Object getTrackType(String areaId) {
		// TODO Auto-generated method stub
		List<SelectorDataSourceVo> dataSourceVos = null;
		if (moBaseDao.checkTrackType(areaId, "Y") > 0) {
			// 2024/08/05 lj #39760 更新方法  
			dataSourceVos = moBaseDao.getTrackTypeByAreaId(areaId);
//			dataSourceVos = moBaseDao.getTrackType(true);
		} else {
			dataSourceVos = moBaseDao.getTrackType(false);
		}
		return Result.success(dataSourceVos);
	}

	/**
	 *
	 * @Title: updateProjectBase
	 * @author cgc
	 * @date 2023年4月17日上午10:58:55
	 * @Description:删除修改对应工单状态
	 */
	public void updateProjectBase(String docId, String id) {
		if (moBaseDao.isExitPmMoBase(docId, id)) {
			moBaseDao.updataProjectBase(docId);
		}
	}

	/**
	 * 根据生产阶别获取线别
	 *
	 * @param productStep 生产阶别
	 * @param dataAuth
	 * @return
	 */
	public List<SelectorDataSourceVo> getAreaListByStep(String productStep, String dataAuth) {
		List<SelectorDataSourceVo> areaList = moBaseDao.getAreaListByStep(productStep, dataAuth);
		return areaList;
	}
	/**
	 * 根据生产阶别获取线别
	 *
	 * @param productStep 生产阶别
	 * @param dataAuth
	 * @return
	 */
	public List<SelectorDataSourceVo> getAreaListByProductStep(String productStep, String dataAuth) {
		List<SelectorDataSourceVo> areaList = moBaseDao.getAreaListByProductStep(productStep, dataAuth);
		return areaList;
	}
	/**
	 * 获取工艺参数信息
	 *
	 * @param dataId 制令单ID
	 * @return
	 */
	public List<TechnicsParamVo> getTechnicsParam(String dataId) {
		List<TechnicsParamVo> technicsParamList = moBaseDao.getTechnicsParam(dataId);
		return technicsParamList;
	}

	/**
	 * 获取上线制令单的计划数量
	 *
	 * @param docId
	 * @return
	 */
	public BigDecimal getOnLinePlanQty(String docId) {
		return moBaseDao.getOnLinePlanQty(docId);
	}

	/**
	 * 根据制令单号获取上线制令单信息
	 *
	 * @param moNumber 制令单号
	 * @return
	 */
	public PmMoOnline getOnlineMoByMoNumber(String moNumber, String dataAuth) {
		return moBaseDao.getOnlineMoByMoNumber(moNumber, dataAuth);
	}

	/**
	 * @Description: 根据制令单ID获取工艺信息
	 * @Param: userPrincipal 用户信息
	 * @Param: map 前端请求信息
	 * @Return: Object 返回结果
	 * @Author: csj
	 * @ChangeLog: 2023-3-27 csj 创建方法
	 */
	public Map<String, Object> getTechPhotoInit(JSONObject data) {
		UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
		HttpRequestContext context = HttpRequestContextHolder.getHttpRequestContext();
		String techId = data.optString("techId");
		Map<String, Object> resMap = null;
		String fullPath = context.getRequest().getScheme() + "://" + context.getRequest().getServerName() + ":"
				+ context.getRequest().getServerPort();
		if (StrKit.isNotBlank(techId)) {
			resMap = moBaseDao.getTechPhotoByMoId(techId);
			if (resMap != null && !resMap.isEmpty()) {
				fullPath = fullPath + "/";
				String photoUrl = resMap.get("TECHNICS_IMG") != null ? StrKit.toString(resMap.get("TECHNICS_IMG")) : "";
				photoUrl = ServiceFacade.getStorageService().getOpenFileUrl(photoUrl);
				resMap.put("TECHNICS_IMG", fullPath + photoUrl);
			}
		}
		return resMap;
	}


	/**
	 * @Description: 删除制令单信息
	 * @Return: Object 返回结果
	 * @Author: csj
	 * @ChangeLog: 2023-6-19 cjf 创建方法
	 */
	public Object delMoBaseInfo(String moId,String pmId) {
		String res = moBaseDao.delMoBaseInfo(moId,pmId);
		if("OK".equals(res)) {
			return Result.success(res);
		}else {
			return Result.fail(res);
		}
	}
}
