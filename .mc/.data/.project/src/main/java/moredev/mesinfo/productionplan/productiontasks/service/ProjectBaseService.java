package moredev.mesinfo.productionplan.productiontasks.service;

import com.more.buss.db.barcodeconfigura.CoBarcodeRule;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.baseinfo.configurationcenter.production.workshop.service.CoAreaService;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.mesinfo.productionplan.productiontasks.dao.ProjectBaseDao;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmProjectBase;
import moredev.mesinfo.productionplan.productiontasks.model.vo.CoBomDetailVo;
import moredev.mesinfo.productionplan.productiontasks.model.vo.PmProjectBaseVo;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRoute;
import moredev.productionctrl.technologymanagement.processflow.service.TechnicsService;
import moredev.productionplan.productpointlist.preparedoc.model.entity.PmPrepareDoc;
import moredev.productionplan.productpointlist.preparemo.model.entity.PmPrepareMo;
import moredev.productionplan.productpointlist.preparemo.model.entity.PmPrepareMoSub;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import sync.SyncBase;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
/**
 * @Description: 工单信息相关服务类
 * @version 1.0
 * @author hqj
 * @date 2022年12月5日 上午11:18:44
 */
@Service
public class ProjectBaseService {
	private ProjectBaseDao projectBaseDao = new ProjectBaseDao();
	private AppToolService appToolService = ServiceFacade.getAppToolService();
	public List<CoBomDetailVo> getCoBomInfo(UserPrincipal userPrincipal, String modelCodeId, String productStep) {
		String dataAuth = userPrincipal.getDataAuth();
		List<CoBomDetailVo> resultList = projectBaseDao.getCoBomInfo(dataAuth, modelCodeId, productStep);
		return resultList;
	}
	public void checkProjectNo(String dataAuth, String projectNo, String id) {
		long count = projectBaseDao.getProjectNoBaseCount(dataAuth, projectNo, id);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("工单号已存在，请更换", "default_module"));
		}
	}
	public void checkProjectSn(String dataAuth, String proSn, String id) {
		long count = projectBaseDao.getProjectSnCountInTrack(dataAuth, proSn);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					proSn + ServiceFacade.getMessageSource().getProText("已存在产品在制表中，请更换！", "default_module"));
		}
		count = projectBaseDao.getProjectSnCount(dataAuth, proSn, id);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					proSn + ServiceFacade.getMessageSource().getProText("已存在号段信息表中，请更换！", "default_module"));
		}
	}
	public boolean checkPrePareSysParam(String dataAuth) {
		long count = projectBaseDao.getSysParamCount(dataAuth);
		if (count > 0) {
			return false;
		} else {
			return true;
		}
	}
	public boolean checkPrepareDoc(String modelCodeId, String dataAuth) {
		long count = projectBaseDao.getPrepareDocCount(modelCodeId, dataAuth);
		if (count > 0) {
			return false;
		} else {
			return true;
		}
	}
	
	public void addMoBase(PmProjectBase pmProjectBase, String pmFace, UserPrincipal userPrincipal) throws Exception {
		addMoBase(pmProjectBase, pmFace, userPrincipal, "1", "1", "1");
	}
	
	public void addMoBase(PmProjectBase pmProjectBase, String pmFace,
			UserPrincipal userPrincipal, String controlType, String paneQty, String linkQty)
			throws Exception {
		TechnicsService technicsService = new TechnicsService();
		AppToolService appToolService = ServiceFacade.getAppToolService();
		String productStep = pmProjectBase.getProductStep();
		String productSide = pmProjectBase.getProductSide();
		String modelCodeId = pmProjectBase.getModelCodeId();
		String dataAuth = pmProjectBase.getDataAuth();
		CoTechnicsRoute coTechnicsRoute = null;
		if(!productSide.equals("4")) {
			coTechnicsRoute = technicsService.getTechnicsWithProjectBase(modelCodeId, productStep,
					productSide,dataAuth);
		} else {
			coTechnicsRoute = technicsService.getTechnicsWithProjectBase(modelCodeId, productStep,
					pmFace,dataAuth);
		}
		
		if (null == coTechnicsRoute) {
			String Res1 = productSideMap(productSide);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("当前阶别+面别(%s)下未设置默认工艺","default_module",Res1));
		} else {
			CoAreaService coAreaService = new CoAreaService();
			MoBaseService moBaseService = new MoBaseService();
			String trackType = "";
			String ruleId = "";
			String areaId = pmProjectBase.getAreaId();
			//2024/08/05 lj #39153 赋默认值 
			if(!"1".equals(productStep)){
				trackType = "S";
			}
//			if (StrKit.isNotBlank(areaId)) {
//				CoArea coArea = coAreaService.getCoAreaById(areaId);
//				trackType = coArea.getTrackType();
//			}
			CoBarcodeRule coBarcodeRule = projectBaseDao.getBarCode("3", dataAuth);
			if (null != coBarcodeRule) {
				ruleId = coBarcodeRule.getId();
			}
			BigInteger maxNo = moBaseService.getMaxMoNumber(pmProjectBase.getId());
			String moNumber = "";
			if(maxNo.compareTo(new BigInteger("0")) == 0) {
				moNumber = pmProjectBase.getProjectNo() + "-0" + productStep + productSide + "0" + (maxNo.add(new BigInteger("1")));
			}else{
				moNumber = pmProjectBase.getProjectNo() + "-0" + (maxNo.add(new BigInteger("1")));
			}
			PmMoBase pmMoBase = new PmMoBase();
			appToolService.addSysDefCol(pmMoBase, userPrincipal);
			pmMoBase.setProjectId(pmProjectBase.getId());
			pmMoBase.setModelCodeId(pmProjectBase.getModelCodeId());
			pmMoBase.setMoNumber(moNumber);
			if(!productSide.equals("4")) {
				pmMoBase.setProductSide(productSide);
			} else {
				pmMoBase.setProductSide(pmFace);
			}
			pmMoBase.setProductStep(productStep);
			pmMoBase.setAreaId(areaId);
			pmMoBase.setStatus("1");
			pmMoBase.setPlanStartTime(pmProjectBase.getPlanStart());
			pmMoBase.setPlanEndTime(pmProjectBase.getPlanEndTime());
			pmMoBase.setSnRuleId(ruleId);
			pmMoBase.setControlType(controlType);
			if (StrKit.isNotBlank(paneQty)) {
			pmMoBase.setPanelQty(new BigDecimal(paneQty));
			}
			pmMoBase.setPlanQty(pmProjectBase.getPlanQty());
//			pmMoBase.setPlanQty(new BigDecimal(1));
			if (StrKit.isNotBlank(linkQty)) {
			pmMoBase.setLinkQty(new BigDecimal(linkQty));
			}
			pmMoBase.setTechId(coTechnicsRoute.getTechId());
			//将工序ID转成工序名称
			CoGroup coGroup = new CoGroup();
			if(StrKit.isNotBlank(coTechnicsRoute.getStartGroupId())){
				coGroup = ServiceFacade.getDaoSupport().find(coTechnicsRoute.getStartGroupId(), CoGroup.class);
				if(coGroup != null){
					pmMoBase.setStartGroup(coGroup.getGroupName());
				} 
			}
			if (StrKit.isNotBlank(coTechnicsRoute.getEndGroupId())) {
				coGroup = ServiceFacade.getDaoSupport().find(coTechnicsRoute.getEndGroupId(), CoGroup.class);
				if (coGroup != null) {
					pmMoBase.setEndGroup(coGroup.getGroupName());
				}
			}
			pmMoBase.setMemo(pmProjectBase.getMemo());
			pmMoBase.setTrackType(trackType);
			moBaseService.save(pmMoBase);
			String checkRes = getCheckRes(modelCodeId, dataAuth);
			if ("EXISTS".equals(checkRes)) {
				List<PmPrepareDoc> pmPrepareDocs = projectBaseDao.getPrepareDocListInfo(modelCodeId, dataAuth);
				List<PmPrepareMoSub> pmPrepareMoSubs = new ArrayList<PmPrepareMoSub>();
				List<PmPrepareMo> pmPrepareMos = new ArrayList<PmPrepareMo>();
				for (PmPrepareDoc pmPrepareDoc : pmPrepareDocs) {
					PmPrepareMo pmPrepareMo = new PmPrepareMo();
					appToolService.addSysDefCol(pmPrepareMo, userPrincipal);
					pmPrepareMo.setId(IdKit.simpleUUID());
					pmPrepareMo.setPrepareDoc(pmPrepareDoc.getPrepareDoc());
					pmPrepareMo.setStatus(pmPrepareDoc.getStatus());
					pmPrepareMo.setMoNo(moNumber);
					pmPrepareMo.setModelCodeId(modelCodeId);
					pmPrepareMo.setMemo(pmProjectBase.getMemo());
					pmPrepareMos.add(pmPrepareMo);
					pmPrepareMoSubs = projectBaseDao.getPrepareDocSubInfo(pmPrepareDoc.getId());
					for (PmPrepareMoSub pmPrepareMoSub : pmPrepareMoSubs) {
						appToolService.addSysDefCol(pmPrepareMoSub, userPrincipal);
						pmPrepareMoSub.setDocId(pmPrepareMo.getId());
					}
				}
				projectBaseDao.saveBatch(pmPrepareMos);
				projectBaseDao.saveBatch(pmPrepareMoSubs);
			}
			//是否开启自动生成领料
			if(projectBaseDao.isAutoPushPicking() > 0){
				CoArea coArea = coAreaService.getCoAreaById(areaId);
				WmsOutstockDoc outstockDoc = new WmsOutstockDoc();
				GetSnService gss = new GetSnService();
				//填充基础信息
				String docId = SyncBase.GetUUid();
				String docNo = gss.getSnForDocNum("DJ11", "", userPrincipal.getUserId(), dataAuth);
				outstockDoc.setId(docId);
				outstockDoc.setDocNo(docNo);
				outstockDoc.setDeptId(userPrincipal.getDeptId());
				outstockDoc.setCreateUser(userPrincipal.getUserId());
				outstockDoc.setCreateTime(new Date());
				outstockDoc.setDataAuth(userPrincipal.getDataAuth());
				outstockDoc.setDocType("DJ11");
				outstockDoc.setDocStatus("1");
				outstockDoc.setPlanOutstockDate(pmProjectBase.getPlanStart());
				outstockDoc.setAreaSn(StringUtils.isBlank(coArea.getParentSn()) ? coArea.getAreaSn() : coArea.getParentSn());
				outstockDoc.setDocSource("5");
				outstockDoc.setPickDocType("2");
				outstockDoc.setPickDocAttr("1");
				List<CoBomDetailVo> bomDetailVos = projectBaseDao.getCoBomInfo(dataAuth,modelCodeId,productStep);
				ServiceFacade.getDaoSupport().insert(outstockDoc);
				BigDecimal itemSeq = new BigDecimal(1);
				for (CoBomDetailVo bomDetailVo : bomDetailVos) {
					String whId = "c78a631625fe4906993cceb9c298c6a5";//车间仓
					WmsOutstockItem outstockItem = new WmsOutstockItem();
					outstockItem.setId(SyncBase.GetUUid());
					outstockItem.setOutstockDocId(docId);
					outstockItem.setDocNo(docNo);
					outstockItem.setDeptId(userPrincipal.getDeptId());
					outstockItem.setCreateUser(userPrincipal.getUserId());
					outstockItem.setCreateTime(new Date());
					outstockItem.setDataAuth(userPrincipal.getDataAuth());
					outstockItem.setItemSeq(itemSeq);
					outstockItem.setItemCode(bomDetailVo.getItemCode());
					//计算bom用量
					BigDecimal itemQty = new BigDecimal(bomDetailVo.getItemQty());//标准用量
					BigDecimal planQty = itemQty.multiply(pmProjectBase.getPlanQty());//计划用量
					outstockItem.setPlanQty(planQty);
					outstockItem.setWhId(whId);
					outstockItem.setItemCodeId(bomDetailVo.getItemCodeId());
					outstockItem.setConnectDoc(moNumber);
					outstockItem.setSingleQty(planQty);
					//项次加1
					itemSeq = itemSeq.add(BigDecimal.ONE);
					ServiceFacade.getDaoSupport().insert(outstockItem);
				}
			}
		}
	}
	public void updateProjectReleaseStatus(PmProjectBase pmProjectBase, String releaseStatus) {
		pmProjectBase.setReleaseStatus(releaseStatus);
		projectBaseDao.update(pmProjectBase);
	}

	/**
	 * 修改工单信息
	 *
	 * @param pmProjectBase
	 */
	public void updateProject(PmProjectBase pmProjectBase) {
		projectBaseDao.update(pmProjectBase);
	} 

	private String productSideMap(String productSide) {
		String result = "";
		if ("1".equals(productSide)) {
			result = "正面";
		} else if ("2".equals(productSide)) {
			result = "反面";
		} else if ("3".equals(productSide)) {
			result = "阴阳面";
		} else {
			result = "单面";
		}
		return result;
	}
	public String getCheckRes(String modelCodeId, String dataAuth) {
		String res = "";
		if (checkPrePareSysParam(dataAuth)) {
			if (checkPrepareDoc(modelCodeId, dataAuth)) {
				res = "NO_EXISTS";
			} else {
				res = "EXISTS";
			}
		} else {
			res = "NO_NEED_CHECK";
		}
		return res;
	}
	public PmProjectBaseVo getProjectBaseInfo(String docId) {
		return projectBaseDao.getProjectBaseInfo(docId);
	}
	public void validateDocInfoWithMoInfo(String docId, String dataAuth) {
		long count = projectBaseDao.getDeviceOnlineCount(docId, dataAuth);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("该工单号下存在上线的制令单，无法关结", "default_module"));
		}
	}
	public void closeProject(String docId, String memo, UserPrincipal userPrincipal) {
		PmProjectBase pmProjectBase = projectBaseDao.getProjectBase(docId);
		appToolService.editSysDefCol(pmProjectBase, userPrincipal);
		pmProjectBase.setStatus("4");
		pmProjectBase.setCloseEmp(userPrincipal.getUserId());
		pmProjectBase.setCloseTime(DateKit.currentTime());
		pmProjectBase.setCloseReason(memo);
		projectBaseDao.update(pmProjectBase);
	}
	public void closeMonumberInfo(String docId, String dataAuth) {
		projectBaseDao.closeMonumberInfo("3", docId, dataAuth);
	}
	public PmProjectBase getProjectBase(String docId) {
		return projectBaseDao.getProjectBase(docId);
	}
	public void validateDocInfoWithReleaseProject(PmProjectBase pmProjectBase, String dataAuth, JSONObject dataJson) {
		TechnicsService technicsService = new TechnicsService();
		String docId = pmProjectBase.getId();
		String productStep = pmProjectBase.getProductStep();
		String productSide = pmProjectBase.getProductSide();
		long count = projectBaseDao.getApsProjectCount(docId, dataAuth);
		if (count > 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("该工单已进行排产，请在排程界面下达", "default_module"));
		}
//		CoTechnicsRoute coTechnicsRoute = technicsService.getTechnicsWithProjectBase(pmProjectBase.getModelCodeId(), productStep,
//				productSide);
//		if (null == coTechnicsRoute) {
//				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//						ServiceFacade.getMessageSource().getProText("当前阶别,面别下未设置默认工艺", "default_module"));
//			}
		BigDecimal res = checkPlanQty(pmProjectBase, dataJson.optInt("planQty"), "", productStep, productSide);
		if (res.compareTo(BigDecimal.ZERO) < 0) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("制令单计划数量大于工单的可下达数量", "default_module"));
		}
	}
	/**
	 * 
	 * @Description: 返回扣减当次计划数量后，剩余的计划数量
	 * @author hqj
	 * @date 2023年2月6日 上午9:41:18
	 * @param pmProjectBase
	 * @param moPlan
	 * @param moId
	 * @param productStep
	 * @param productSide
	 * @return
	 */
	public BigDecimal checkPlanQty(PmProjectBase pmProjectBase, int moPlan, String moId, String productStep,
			String productSide) {
		BigDecimal moPlanQtySumNum  = BigDecimal.ZERO;
		if(moId == null ||"".equals(moId)) {
		    moPlanQtySumNum = projectBaseDao.getMoPlanQtySum(pmProjectBase.getId(), productStep, productSide);	
		}else {
			moPlanQtySumNum = projectBaseDao.getMoPlanQtySum(pmProjectBase.getId(), productStep, productSide,moId);
		}

		BigDecimal inputQty = getBigDecimal(pmProjectBase.getInputQty());
		BigDecimal scrapQty = getBigDecimal(pmProjectBase.getScrapQty());
		BigDecimal planQty = getBigDecimal(pmProjectBase.getPlanQty());
		BigDecimal moPlanQty = new BigDecimal(moPlan);
		//2024.6.3 hesh 修复bug编号38936  
		BigDecimal res = planQty.subtract(inputQty).add(scrapQty).subtract(moPlanQty).subtract(moPlanQtySumNum);
		return res;
	}
	private BigDecimal getBigDecimal(BigDecimal bigDecimal) {
		if (null == bigDecimal) {
			return new BigDecimal(0);
		} else {
			return bigDecimal;
		}
	}
	public BigDecimal getMaxPlanQty(String docId) {
		PmProjectBase projectBase = getProjectBase(docId);
		BigDecimal maxPlanQty = checkPlanQty(projectBase, 0, "", projectBase.getProductStep(),
				projectBase.getProductSide());
		return maxPlanQty;
	}
	
	public BigDecimal getMaxPlanQtyByChange(String docId,String productStep,String productSide) {
		PmProjectBase projectBase = getProjectBase(docId);
		BigDecimal maxPlanQty = checkPlanQty(projectBase, 0, "", productStep,productSide);
		return maxPlanQty;
	}
	
	public BigDecimal checkPlanQtyByChange(PmProjectBase pmProjectBase, int moPlan, String docId, String productStep,
			String productSide) {
		BigDecimal moPlanQtySumNum = projectBaseDao.getMoPlanQtySum(pmProjectBase.getId(), productStep, productSide);
		BigDecimal inputQty = getBigDecimal(pmProjectBase.getInputQty());
		BigDecimal scrapQty = getBigDecimal(pmProjectBase.getScrapQty());
		BigDecimal planQty = getBigDecimal(pmProjectBase.getPlanQty());
		BigDecimal moPlanQty = new BigDecimal(moPlan);
		BigDecimal res = planQty.subtract(inputQty).add(scrapQty).subtract(moPlanQty).subtract(moPlanQtySumNum);
		return res;
	}
	public Map<String, Object> numberSegmentPrint(UserPrincipal userPrincipal,String Id) {
		String dataAuth = userPrincipal.getDataAuth();
		List<Map<String, Object>> res = projectBaseDao.numberSegmentPrint(userPrincipal, Id);
		return res.get(0);
	}
	/**
	 * @Description 打印后更新工单号段表
	 * @author pjl
	 * @date 2023-7-10
	 * @param projectSnId
	 * @param userId
	 * @return
	 */
	public Boolean proSnPrint(String projectSnId,String userId,Boolean hasPrint) {
		return projectBaseDao.proSnPrint(projectSnId,userId,hasPrint);
	}
}
