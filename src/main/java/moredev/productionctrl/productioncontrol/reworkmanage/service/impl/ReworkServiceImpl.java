package moredev.productionctrl.productioncontrol.reworkmanage.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.more.buss.db.materialinfo.CoBom;
import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import com.more.mes.base.wms.outstock.BussOutStock;
import com.more.mes.common.barcode.GetSnService;
import moredev.productionctrl.productioncontrol.reworkmanage.dao.BussRework;
import moredev.productionctrl.productioncontrol.reworkmanage.dao.IReworkDao;
import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkDetail;
import moredev.productionctrl.productioncontrol.reworkmanage.model.entity.ReworkInfo;
import moredev.productionctrl.productioncontrol.reworkmanage.service.IReworkService;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDetail;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockDoc;
import moredev.wmsinfo.retrievalmanagement.model.entity.WmsOutstockItem;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @author wangxiang
 * @ClassName: ReworkServiceImpl
 * @Description: 返工管理服务实现类
 * @date 2023-03-23 15:59:53
 */
@Service
public class ReworkServiceImpl extends BaseServiceImpl<ReworkInfo> implements IReworkService {

    @Autowired
    private IReworkDao reworkDao;

    @Override
    public void initReworkInfo(ReworkInfo reworkInfo, JSONObject docInfo) {
        String reworkGroup = docInfo.optString("reworkGroup");
        // 2024年4月10日 lj #38340 前端传过滤的数据时集合，原来直接用optString调用，导致数据不对，修改成optJSONArray取数据，为空再取optString
        // 制令单号
        reworkInfo.setMoNumber(getDocInfoValueByKey(docInfo, "moNumber"));
        // 产品ID
        reworkInfo.setModelCodeId(getDocInfoValueByKey(docInfo, "modelCodeId"));
        // 返工工艺
        reworkInfo.setReworkProcess(getDocInfoValueByKey(docInfo, "reworkProcess"));
        reworkInfo.setReworkGroup(reworkGroup);
        reworkInfo.setPlanQty(new BigDecimal(docInfo.optString("planQty", "0")));
        reworkInfo.setReworkType(docInfo.optString("reworkType"));
        reworkInfo.setIsNoRework(docInfo.optString("isNoRework"));
        // 工序顺序
        String groupSeq = BussRework.getGroupSeq(reworkGroup);
        reworkInfo.setReworkGroupSeq(groupSeq);
    }

    @Override
    public String getUpLoadFileListGroupId(JSONArray relevantFileJa) {
        String result = "";
        if (null == relevantFileJa) {
            return result;
        } else {
            for (int i = 0; i < relevantFileJa.length(); i++) {
                JSONObject tmpJo = relevantFileJa.getJSONObject(i);
                String groupId = tmpJo.optString("groupId");
                if (StrKit.isNotBlank(groupId)) {
                    result = groupId;
                    break;
                }
            }
            return result;
        }
    }

    @Override
    public List<String> getUpLoadFileIdList(JSONArray relevantFileJa) {
        List<String> resList = new ArrayList<String>();
        if (null == relevantFileJa) {
            return resList;
        } else {
            for (int i = 0; i < relevantFileJa.length(); i++) {
                JSONObject tmpJo = relevantFileJa.getJSONObject(i);
                String id = tmpJo.optString("id");
                resList.add(id);
            }
        }
        return resList;
    }

    @Override
    public List<ReworkDetail> getDetailNotIn(List<ReworkDetail> reworkDetailUpdate, String id) {
        List<String> idList = new ArrayList<String>();
        for (int i = 0; i < reworkDetailUpdate.size(); i++) {
            ReworkDetail reworkDetail = reworkDetailUpdate.get(i);
            idList.add(reworkDetail.getId());
        }
        List<ReworkDetail> resList = reworkDao.getDetailNotIn(idList, id);
        return resList;
    }

//	@Override
//	public void checkDetailCanDel(List<ReworkDetail> delReworkDetails) {
//		 for (ReworkDetail reworkDetail : delReworkDetails) {
//			String status = reworkDetail.getStatus();
//			if (StrKit.isBlank(status)) {
//				ReworkDetail tmpReworkDetail = reworkDao.getdetailById(reworkDetail.getId());
//				status = tmpReworkDetail.getStatus();
//			}
//			if ("2".equals(status)) {
//
//			}
//		}
//	}

    @Override
    public void
    checkDetailCanAdd(ReworkInfo reworkInfo, List<ReworkDetail> reworkDetailAdd) {
        String moNumber = reworkInfo.getMoNumber();
        String dataAuth = reworkInfo.getDataAuth();
        String reworkGroup = reworkInfo.getReworkGroup();
        String isNoRework = reworkInfo.getIsNoRework();
        if (isNoRework.equals("Y")) {
            // 原单返工，判断产品SN是否已经经过该工序
            List<Map<String, Object>> proGroupList = new ArrayList<Map<String, Object>>();
            for (int i = 0; i < reworkDetailAdd.size(); i++) {
                String reworkProSn = reworkDetailAdd.get(i).getProSn();
                proGroupList = BussRework.getWipTrackingGroup(moNumber, dataAuth, reworkProSn, reworkGroup);
                if (!(proGroupList != null && proGroupList.size() > 0)) {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("产品SN%s未经过该返工工序，不允许进行返工", "default_module", reworkProSn));
                }
            }
        }
    }

    public BigDecimal addDetailCheck(String dataAuth, List<ReworkDetail> reworkDetailAdd, BigDecimal total,
                                     List<ReworkDetail> delReworkDetails, List<String> snRelidList, List<String> addSnRelIdList,
                                     ReworkInfo reworkInfo) {
        for (int i = 0; i < reworkDetailAdd.size(); i++) {
            ReworkDetail reworkDetail = reworkDetailAdd.get(i);
            String snRelid = reworkDetail.getSnRelid();
            // snRelid相同，加入需要被删除的部分，并将总数扣除
            if (snRelidList.contains(snRelid)) {
                total = total.subtract(reworkDetail.getProQty());
                reworkDetailAdd.remove(i);
                delReworkDetails.add(reworkDetail);
                i--;
                continue;
            }
            if (StrKit.isNotBlank(snRelid)) {
                addSnRelIdList.add(snRelid);
            }
        }
        if (addSnRelIdList.size() > 0) {
            // 将组别集合转化为数组
            String[] snRelid = addSnRelIdList.stream().toArray(String[]::new);
            // ---根据组别获取勾选的数据
            List<ReworkDetail> trackList = BussRework.searchTracking(dataAuth, null, null, null, null, null, null,
                    snRelid);
            for (int i = 0; i < trackList.size(); i++) {
                ReworkDetail reworkDetail = trackList.get(i);
                // 2024/04/16 lj #38340 存在数据数据重复插入，加入数据筛选
                // 判断数据是否重复
                boolean isExist = reworkDetailAdd.stream().anyMatch(detail ->
                        detail.getProSn().equals(reworkDetail.getProSn())
                );
                if (!isExist) {
                    reworkDetail.setReworkId(reworkInfo.getId());
                    total = total.add(reworkDetail.getProQty());
                    reworkDetailAdd.add(reworkDetail);
                }
            }
        }
        return total;
    }

    public BigDecimal updateDetailCheck(List<ReworkDetail> reworkDetailUpdate, BigDecimal total,
                                        List<ReworkDetail> delReworkDetails, List<String> snRelidList) {
        for (int i = 0; i < delReworkDetails.size(); i++) {
            ReworkDetail reworkDetail = delReworkDetails.get(i);
            String snRelid = reworkDetail.getSnRelid();
            if (StrKit.isNotBlank(snRelid)) {
                snRelidList.add(snRelid);
            }
        }
        if (snRelidList.size() > 0) {
            // 根据被删除的明细信息判断当前需要保存的Sn中是否存在snRel
            for (int i = 0; i < reworkDetailUpdate.size(); i++) {
                ReworkDetail reworkDetail = reworkDetailUpdate.get(i);
                String snRelid = reworkDetail.getSnRelid();
                // snRelid相同，加入需要被删除的部分，并将总数扣除
                if (snRelidList.contains(snRelid)) {
                    total = total.subtract(reworkDetail.getProQty());
                    reworkDetailUpdate.remove(i);
                    delReworkDetails.add(reworkDetail);
                    i--;
                }
            }
        }
        return total;
    }
//
//	@Override
//	public void updateDetail(List<ReworkDetail> reworkDetailUpdate) {
//		// TODO Auto-generated method stub
//
//	}

    @Override
    public void insertDetail(List<ReworkDetail> reworkDetailAdd) {
        reworkDao.insertDetail(reworkDetailAdd);
    }

    @Override
    public void determineReworkInfo(ReworkInfo reworkInfo, UserPrincipal userPrincipal, Boolean isOpen) {
        String reworkId = reworkInfo.getId();
        String docNo = reworkInfo.getDocNo();
        // 产品id
        String modelCodeId = reworkInfo.getModelCodeId();
        CoBom coBom = ServiceFacade.getDaoSupport().find(modelCodeId, CoBom.class);
        String productId = coBom.getItemCodeId();
        if (isOpen) { 
            // 校验是否是库存产品返工，如果是库存产品返工 则开立返工出库单
            if ("2".equals(reworkInfo.getReworkType())) {
                GetSnService getSnService = new GetSnService();
                // 出库单号
                String wodDocNum = getSnService.getSnForDocNum("DJ10", "", userPrincipal.getUserId(),
                        userPrincipal.getDataAuth());

                // 生成出库单
                WmsOutstockDoc outStockDoc = new WmsOutstockDoc();
                String docId = IdKit.fastSimpleUUID();
                outStockDoc.setId(docId);
                outStockDoc.setDocType("DJ10");
                outStockDoc.setDocNo(wodDocNum);
                outStockDoc.setDocStatus("2");
                outStockDoc.setOutstockDate(DateKit.currentTime());
                outStockDoc.setPlanOutstockDate(DateKit.currentTime());
                outStockDoc.setIsUrgent("N");
                outStockDoc.setIsUploadErp("N");
                outStockDoc.setIsUploadErp("N");
                outStockDoc.setDataAuth(userPrincipal.getDataAuth());
                outStockDoc.setCreateUser(userPrincipal.getUserId());
                outStockDoc.setCreateTime(DateKit.currentTime());
                outStockDoc.setDeptId(userPrincipal.getDeptId());
                BussOutStock.saveOtherOutStock(outStockDoc);

                String isHandover = "Y";
                List<Map<String, Object>> isHandoverList = BussRework.getIsHandoverInfo(userPrincipal.getDataAuth());
                if (isHandoverList != null && isHandoverList.size() > 0) {
                    isHandover = isHandoverList.get(0).get("IS_HANDOVER").toString();
                }
                List<Map<String, Object>> whCodeList = BussRework.getWhCodeAndReworkProQty(reworkId);
                for (int i = 0; i < whCodeList.size(); i++) {// 获取返工单关联
                    String itemId = IdKit.fastSimpleUUID();
                    WmsOutstockItem outStockItem = new WmsOutstockItem();
                    outStockItem.setId(itemId);
                    outStockItem.setPlanQty(NumberKit.toBigDecimal(StrKit.toString(whCodeList.get(i).get("PRO_QTY"))));
                    outStockItem.setOutQty(NumberKit.toBigDecimal(StrKit.toString(whCodeList.get(i).get("PRO_QTY"))));
                    outStockItem.setDataAuth(userPrincipal.getDataAuth());
                    outStockItem.setDeptId(userPrincipal.getDeptId());
                    outStockItem.setCreateUser(userPrincipal.getUserId());
                    outStockItem.setDocNo(wodDocNum);
                    outStockItem.setOutstockDocId(docId);
                    outStockItem.setStatus("2");
                    outStockItem.setItemCodeId(productId);
                    outStockItem.setItemSeq(NumberKit.toBigDecimal(i + 1));
                    outStockItem.setConnectDoc(docNo);
                    outStockItem.setWhId(StrKit.toString(whCodeList.get(i).get("WH_ID")));
                    if (isHandover.equals("N")) {
                        outStockItem
                                .setHandoverQty(NumberKit.toBigDecimal(StrKit.toString(whCodeList.get(i).get("PRO_QTY"))));
                    }

                    BussOutStock.saveSupplierReturnItem(outStockItem);

                    List<WmsStockInfo> reworkSnWh = BussRework.getReworkProSnByWh(reworkId,
                            StrKit.toString(whCodeList.get(i).get("WH_ID")));

                    for (int j = 0; j < reworkSnWh.size(); j++) {
                        WmsOutstockDetail outstockDetail = new WmsOutstockDetail();
                        outstockDetail.setId(IdKit.fastSimpleUUID());
                        outstockDetail.setDataAuth(userPrincipal.getDataAuth());
                        outstockDetail.setDeptId(userPrincipal.getDeptId());
                        outstockDetail.setCreateUser(userPrincipal.getUserId());
                        outstockDetail.setCreateTime(DateKit.currentTime());
                        outstockDetail.setItemId(itemId);
                        outstockDetail.setItemSn(reworkSnWh.get(j).getItemSn());
                        outstockDetail.setDocNo(wodDocNum);
                        outstockDetail.setItemCodeId(productId);
                        outstockDetail.setItemQty(reworkSnWh.get(j).getItemQty());
                        outstockDetail.setWhId(StrKit.toString(whCodeList.get(i).get("WH_ID")));
                        outstockDetail.setPackFirst(StrKit.toString(whCodeList.get(i).get("PACK_FIRST")));
                        outstockDetail.setPackSecond(StrKit.toString(whCodeList.get(i).get("PACK_SECOND")));
                        outstockDetail.setPackThird(StrKit.toString(whCodeList.get(i).get("PACK_THIRD")));
                        outstockDetail.setPackForth(StrKit.toString(whCodeList.get(i).get("PACK_FORTH")));
                        if (isHandover.equals("N")) {
                            outstockDetail.setHandoverEmp(userPrincipal.getUserId());
                            outstockDetail.setHandoverTime(DateKit.currentTime());
                            // 不需要交接，删除库存
                            BussRework.deleteStockInfo(reworkSnWh.get(j).getItemSn(), userPrincipal.getDataAuth());
                        }
                        BussOutStock.saveoutstockDetail(outstockDetail);
                        BussRework.updateStockStatus(reworkSnWh.get(j).getItemSn(), userPrincipal.getDataAuth(), "3");
                    }
                }
            }
            // 返工单状态修改
            BussRework.editReworkStatus("3", reworkId);
        }
        // 如果已经插入下线表中，则删除数据
        BussRework.deleteOffLineInfo(reworkId);
        // 获取返工的回流工序
        List<Map<String, Object>> reworkDetailList = BussRework.getReworkInfoDetail(reworkId);
        if (reworkDetailList != null && reworkDetailList.size() > 0) {
            String nextGroupCode = StrKit.toString(reworkDetailList.get(0).get("GROUP_CODE"));
//						String nextGroupSeq=StrKit.toString(reworkDetailList.get(0).get("GROUP_REAL_SEQ"));
            String nextGroupSeq = StrKit.toString(reworkDetailList.get(0).get("GROUP_SEQ"));
            String techId = StrKit.toString(reworkDetailList.get(0).get("REWORK_PROCESS"));
            String moNumber = StrKit.toString(reworkDetailList.get(0).get("MO_NUMBER"));
            // 修改tracking表的回流工序
            BussRework.editTrackingNextGroup(nextGroupCode, nextGroupSeq, reworkId, techId, moNumber,
                    userPrincipal.getUserId());
            // 暂定 ，若制令单为SMT阶别，如果该产品SN有关联物料，则在物料SN前加个R-
            BussRework.editTraceInfo(reworkId, userPrincipal.getUserId());
        }
    }

    @Override
    public void dealUploadFileDataBatch(String relevantFileGroupId, List<String> relevantFileIdList) {
        // 判断文件数据是否为空
        if (CollectionUtil.isEmpty(relevantFileIdList)) {
            return;
        }
        reworkDao.deleteUploadFileDataBatch(relevantFileGroupId, relevantFileIdList);
        reworkDao.updateUploadFileDataBatch(relevantFileGroupId, relevantFileIdList);
    }

    /**
     * 根据key获取入参类型为字符串的值或者集合第一个值
     *
     * @param key     键值
     * @param docInfo 入参
     * @return Sting
     */
    private String getDocInfoValueByKey(JSONObject docInfo, String key) {
        return Optional.ofNullable(docInfo.optJSONArray(key))
                .map(reworkProcessList -> reworkProcessList.get(0).toString())
                .orElseGet(() -> docInfo.optString(key));
    }
}
