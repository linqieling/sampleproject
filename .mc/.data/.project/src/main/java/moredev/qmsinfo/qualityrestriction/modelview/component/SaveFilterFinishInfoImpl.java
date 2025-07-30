
package moredev.qmsinfo.qualityrestriction.modelview.component;

import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.*;
import com.more.fw.sdk.ServiceFacade;
import moredev.productionctrl.productioncontrol.repairmanage.dao.BussRepair;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipError;
import moredev.productionctrl.productioncontrol.reworkmanage.dao.BussRework;
import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkDetail;
import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkInfo;
import moredev.qmsinfo.qualityrestriction.dao.BussFAIInspection;
import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectParentInfo;
import net.bytebuddy.asm.Advice.This;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 *
 * @ClassName: SaveFilterFinishInfoImpl
 * @Description: 品质检验筛选 - 筛选完成 cd514f09c6424aec850e604c8a641b1a
 * @author wangxiang
 * @date 2022-11-16 19:11:32
 */
public class SaveFilterFinishInfoImpl implements FuncService {
	private Logger logging = LoggerFactory.getLogger(This.class);
	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		HttpServletRequest request = context.getRequest();
		// 表单数据
		String jsonStr = context.getRequestPostData(request);
		// 参数据校验
		JSONObject jsonObject = null;
		if (!StrKit.isEmpty(jsonStr)) {
			jsonObject = new JSONObject(jsonStr);
		} else {
			return (T) Result.fail("参数不能为空");
		}

		String docId = jsonObject.optString("docId");
		String docNo = jsonObject.optString("docNo");
		String iframeId = jsonObject.optString("iframeId");
		String testStep = jsonObject.optString("testStep");
		String backGroup = jsonObject.optString("handleType");

		String dataAuth = context.getUserPrincipal().getDataAuth();
		String userId = context.getUserPrincipal().getUserId();
		String deptId = context.getUserPrincipal().getDeptId();
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			String reString = "OK";
			if ("2".equals(testStep)) {
				// 无处理方式的 去前端选择的回流站点
				List<Map<String, Object>> itemOKSnList = InspectionDao.getParentInfoNoHandele(docId, dataAuth);
				if (itemOKSnList != null) {
					for (int i = 0; i < itemOKSnList.size(); i++) {
						if (StrKit.toString(itemOKSnList.get(i).get("TEST_RESULT")).equals("2")) {
							BussFAIInspection.editTrackingNextGroupAndRouteEnd(StrKit.toString(itemOKSnList.get(i).get("ITEM_SN")),dataAuth, userId);
						}else {
							BussFAIInspection.editTrackingNextGroup(StrKit.toString(itemOKSnList.get(i).get("ITEM_SN")),
									dataAuth, backGroup, null, userId);
						}
					}
				}
				// FQC 不良品 进入维修
				List<Map<String, Object>> itemNGSnList = InspectionDao.selInsItemSnByNo(docId, dataAuth, "2");
				if (itemNGSnList != null && itemNGSnList.size() > 0) {
					for (int i = 0; i < itemNGSnList.size(); i++) {
						String proSn = StrKit.toString(itemNGSnList.get(i).get("ITEM_SN"));
						Map<String, Object> smap = BussFAIInspection.getTrackingInfo(proSn, dataAuth);
						// 获取不良信息
						List<Map<String, Object>> repairErrorList = InspectionDao.getRepariError(docId, proSn,
								dataAuth);
						if (repairErrorList != null && repairErrorList.size() > 0) {
							for (int j = 0; j < repairErrorList.size(); j++) {
								WipError errorModel = new WipError();
								String uuid = IdKit.fastSimpleUUID();
								errorModel.setId(uuid);
								errorModel.setDataAuth(dataAuth);
								errorModel.setDeptId(dataAuth);
								errorModel.setCreateUser(userId);
								errorModel.setCreateTime(DateKit.currentTime());
								;
								errorModel.setProSn(proSn);
								errorModel.setMoNumber(StrKit.toString(smap.get("MO_NUMBER")));
								errorModel.setWorkStationid(StrKit.toString(smap.get("WORK_STATIONID")));
								errorModel.setWorkStationsn(StrKit.toString(smap.get("WORK_STATIONSN")));
								errorModel.setErrorCode(StrKit.toString(repairErrorList.get(j).get("ERROR_CODES")));
								errorModel.setRepairStatus("0");
								errorModel.setGroupCode(StrKit.toString(smap.get("GROUP_CODE")));
								errorModel.setErrorSource("3");
								errorModel.setWdId(StrKit.toString(smap.get("DETAIL_ID")));
								errorModel.setNgQty(NumberKit.toBigDecimal(StrKit.toString((smap.get("PRO_QTY")))));
								BussRepair.saveProductError(errorModel);
							}
						}
						// 修改tracking表不良
						InspectionDao.editTrackingErrorFlag("1", proSn, dataAuth, userId);
						InspectionDao.editInspectionparentNoHandleResult(docId, dataAuth, "2", userId, "2");
						InspectionDao.editInspectDocStatuts(docNo, dataAuth, userId, "9");
					}
				}

				// 分两次执行 是防止多联板里多个SN存在多个不良 导致多次判断维修
				// 不良NG是否存在 多联板，存在多联板 则将其一同进入维修
				for (int i = 0; i < itemNGSnList.size(); i++) {
					String proSn = StrKit.toString(itemNGSnList.get(i).get("ITEM_SN"));
					List<Map<String, Object>> snRelidList = InspectionDao.getSnRelidList(proSn, docId, dataAuth);
					if (snRelidList != null && snRelidList.size() > 0) {// 获取同组别 未批退处理的SN
						for (int j = 0; j < snRelidList.size(); j++) {
							String relidSn = StrKit.toString(snRelidList.get(j).get("ITEM_SN"));
							Map<String, Object> smap = BussFAIInspection.getTrackingInfo(relidSn, dataAuth);
							// 使用同组别被判定不良的sn
							// 修改tracking表不良
							// BussInspection.editTrackingErrorFlag("1", relidSn, dataAuth,
							// modelAction.getUser().getId());
							QmInspectParentInfo insParentInfo = new QmInspectParentInfo();
							insParentInfo.setCreateTime(DateKit.currentTime());
							insParentInfo.setCreateUser(userId);
							insParentInfo.setDataAuth(dataAuth);
							insParentInfo.setHandle("2");
							insParentInfo.setDocId(docId);
							insParentInfo.setItemSn(relidSn);
							InspectionDao.editInsParByReplaceSn(insParentInfo, relidSn);
							InspectionDao.editEndRoute(dataAuth, relidSn);
						}
					}
				}
				InspectionDao.editInspectionparentNoHandleResult(docId, dataAuth, "1", userId, "1");
				InspectionDao.editInspectDocStatuts(docNo, dataAuth, userId, "9");
			}
			else if (testStep.equals("3")) {// OQC处理方式
				List<Map<String, Object>> itemSnList = InspectionDao.getParentInfoNoHandele(docId, dataAuth);
				// 从出库单删除，未筛选的变成不良品 母本处理方式为拒收
				if (itemSnList != null && itemSnList.size() > 0) {
					for (int i = 0; i < itemSnList.size(); i++) {
						// 变成不良品
						String itemSn = StrKit.toString(itemSnList.get(i).get("ITEM_SN"));
						// BussInspection.editParentResultBySn(modelAction.getUser().getId(), dataAuth,
						// itemSn);
						InspectionDao.editStockForErrorBySn(userId, dataAuth, itemSn);
					}
					if (backGroup.equals("2")) {// 返工
						// 未筛选的SN 处理方式改为拒收
						Map<String, Object> trackMap = InspectionDao
								.getTrackingInfo(StrKit.toString(itemSnList.get(0).get("ITEM_SN")), dataAuth);
						InspectionDao.editInspectionparentNoHandle(docId, dataAuth, "2", userId);
						// 生成返工单号
						String reworkMo = BussRework.getReworkNo(dataAuth);
						String reworkId = IdKit.fastSimpleUUID();
						ReworkInfo reworkInfo = new ReworkInfo();
						reworkInfo.setCreateUser(userId);
						reworkInfo.setCreateTime(DateKit.currentTime());
						reworkInfo.setDataAuth(dataAuth);
						reworkInfo.setDocNo(reworkMo);
						reworkInfo.setId(reworkId);
						reworkInfo.setIsNoRework("N");
						reworkInfo.setMemo("OQC检验拒收返工");
						if(null == trackMap) {
							reworkInfo.setModelCodeId(StrKit.toString(itemSnList.get(0).get("MODEL_CODE_ID")));
						}else {
							reworkInfo.setModelCodeId(StrKit.toString(trackMap.get("MODEL_CODE_ID")));
						}
						reworkInfo.setReworkType("2");
						reworkInfo.setStatus("2");
						BussRework.saveRework(reworkInfo);
						for (int i = 0; i < itemSnList.size(); i++) {
							Map<String, Object> trackInfo = InspectionDao
									.getTrackingInfo(StrKit.toString(itemSnList.get(i).get("ITEM_SN")), dataAuth);
							ReworkDetail reworkDetail = new ReworkDetail();
							reworkDetail.setCreateUser(userId);
							reworkDetail.setCreateTime(DateKit.currentTime());
							reworkDetail.setDataAuth(dataAuth);
							reworkDetail.setId(IdKit.fastSimpleUUID());
							if(null != trackInfo) {
								reworkDetail.setErrorFlag(StrKit.toString(trackInfo.get("ERROR_FLAG")));
								reworkDetail.setGroupName(StrKit.toString(trackInfo.get("GROUP_CODE")));
								reworkDetail.setLotNo(StrKit.toString(trackInfo.get("PRO_LOT")));
								reworkDetail.setMoNumber(StrKit.toString(trackInfo.get("MO_NUMBER")));
								reworkDetail.setProSn(StrKit.toString(trackInfo.get("PRO_SN")));
								reworkDetail.setProQty(NumberKit.toBigDecimal(trackInfo.get("PRO_QTY").toString()));
							}else {
                                // 2024/08/23 lj #39564 获取库存数量,将库存数量作为返工数量  
                                String itemSn = StrKit.toString(itemSnList.get(i).get("ITEM_SN"));
                                Map<String, Object> map = InspectionDao.getProQty(itemSn, dataAuth);
                                BigDecimal proQty = Optional.ofNullable(map).map(m -> NumberKit.toBigDecimal(String.valueOf(m.get("PRO_QTY"))))
                                        .orElse(BigDecimal.ZERO);
                                reworkDetail.setProQty(proQty);
                                reworkDetail.setProSn(itemSn);
                                reworkDetail.setErrorFlag("1");
							}
							reworkDetail.setReworkId(reworkId);
							reworkDetail.setStatus("1");
							BussRework.saveReworkDetail(reworkDetail);
						}
					}
				}
				// 未筛选的SN 处理方式改为拒收
				// BussInspection.editInspectionparentNoHandle(docNo, dataAuth, "2",
				// modelAction.getUser().getId());
				// 删除出库单详情数据
				InspectionDao.editOutStockError(docId, dataAuth);
				InspectionDao.editInspectDocStatuts(docNo, dataAuth, userId, "9");

			}
			else {
				List<Map<String, Object>> rejectItemList = InspectionDao.getRejectItemList(docId, dataAuth);
				if (rejectItemList != null && rejectItemList.size() > 0) {
					String itemQty = "";
					String itemCode = "";
					for (int i = 0, l = rejectItemList.size(); i < l; i++) {
						itemQty = null != rejectItemList.get(i).get("ITEM_QTY")
								? String.valueOf(rejectItemList.get(i).get("ITEM_QTY"))
								: "0";
						itemCode = null != rejectItemList.get(i).get("ITEM_CODE")
								? String.valueOf(rejectItemList.get(i).get("ITEM_CODE"))
								: "";
						if (!"".equals(itemCode) && Double.valueOf(itemQty) > 0D) {
							// 批退
							reString = InspectionDao.automaticAuditNoHandle(docNo, dataAuth, userId, deptId, docId);
							if (!reString.equals("OK")) {
								break;
							}
							InspectionDao.editInspectionparentNoHandle(docId, dataAuth, "2", userId);
							InspectionDao.editPoAndReceive(itemQty, null, itemCode, dataAuth, docId);
							List<Map<String, Object>> selList = InspectionDao.selInsItemSnByNo(docId, dataAuth, "", "2",
									"");
							for (int j = 0; j < selList.size(); j++) {
								InspectionDao.delItemSnBySn(selList.get(j).get("ITEM_SN").toString(), dataAuth);// 移除物料信息表信息
								// 修改采购单下达数量
								InspectionDao.editPoQty(selList.get(j).get("ITEM_SN").toString(), dataAuth);
							}
						}
					}
				}
				if (!reString.equals("OK")) {
					return (T) Result.fail(reString);
				} else {
					InspectionDao.editInspectDocStatuts(docNo, dataAuth, userId, "9");
				}
			}
			// 事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// 事务回滚
			transactionManager.rollback(transactionStatus);
			logging.error("操作失败:" + this.getClass(), e);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("筛选完成失败", "default_module"));
		}

		return (T) Result.success(ServiceFacade.getMessageSource().getProText("筛选成功", "default_module"));
	}
}
