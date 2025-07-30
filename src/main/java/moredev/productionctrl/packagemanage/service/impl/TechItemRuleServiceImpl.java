package moredev.productionctrl.packagemanage.service.impl;


import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.ObjectKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.service.impl.BaseServiceImpl;
import moredev.common.cls.command.MultilingualUtil;
import moredev.configinfo.processconfiguration.operationinformation.model.entity.CoGroup;
import moredev.datacenter.production.model.entity.MidSpotItemInfo;
import moredev.datacenter.warehousedata.model.entity.CoItemSnLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.FixtureInfoDao;
import moredev.mesinfo.productionctrl.productioncontrol.plink.model.entity.WipSnRelation;
import moredev.productionctrl.packagemanage.dao.TechItemRuleDao;
import moredev.productionctrl.packagemanage.model.entity.CoTechItemRule;
import moredev.productionctrl.packagemanage.service.TechItemRuleService;
import moredev.productionctrl.productioncontrol.plink.model.entity.WipSnRelationSub;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItem;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItemSub;
import net.bytebuddy.asm.Advice.This;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TechItemRuleServiceImpl extends BaseServiceImpl<Object> implements TechItemRuleService {
    //public class TechItemRuleServiceImpl  implements TechItemRuleService {
    private static Logger logging = LoggerFactory.getLogger(This.class);
    @Autowired
    TechItemRuleDao techItemRuleDao;

    @Autowired
    FixtureInfoDao fixtureInfoDao;

    //TechItemRuleDaoImpl techItemRuleDao=new TechItemRuleDaoImpl();
    @Override
    public int getExistByItemCodeIdAndEnabled(String itemCodeId, String isEnabled, String dataAuth, String id) {
        // TODO Auto-generated method stub
        int count = techItemRuleDao.getExistByItemCodeIdAndEnabled(itemCodeId, isEnabled, dataAuth, id);
        return count;
    }

    @Override
    public Response duplicateCotecItem(Map<String, Object> map) {
        // TODO Auto-generated method stub
        //目标产品料号ID
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String resultMsg = "已存在以下:";
        try {
            transactionStatus = transactionManager.getTransaction();
            String modelCodeIdTarget = StrKit.toString(map.get("modelCodeId"));
            String[] ids = StrKit.toString(map.get("ids")).split(",");
            List<CoTechItem> coTechItemList = new ArrayList<CoTechItem>();
            List<String> groupByIds = new ArrayList<String>();
            List<String> grouopIdList = new ArrayList<String>();
            List<CoTechItem> gourpList = techItemRuleDao.getModelCodeIdGroupId(modelCodeIdTarget, userPrincipal.getDataAuth());
            for (int i = 0; i < ids.length; i++) {
                CoTechItem coTechItem = techItemRuleDao.getCoTechItemById(ids[i]);
                coTechItemList.add(coTechItem);
                groupByIds.add(coTechItem.getGroupId());
            }
            //判断是否有重复的工序
            long count = groupByIds.stream().distinct().count();
            if (groupByIds.size() != count) {
                transactionManager.rollback(transactionStatus);
                return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("存在相同的工序名称无法复制 ，请重新选择"));
            }

            for (int i = 0; i < gourpList.size(); i++) {
                grouopIdList.add(gourpList.get(i).getGroupId());
            }
            boolean falg = false;
            for (int i = 0; i < coTechItemList.size(); i++) {
                CoTechItem coTechItem = coTechItemList.get(i);
                String groupId = coTechItem.getGroupId();
                if (grouopIdList.contains(groupId) == false) {
                    String id = coTechItem.getId();
                    CoTechItem coTechItem2 = new CoTechItem();
                    String coTechId = IdKit.getSortedID();
                    coTechItem2.setId(coTechId);
                    coTechItem2.setModelCodeId(modelCodeIdTarget);
                    coTechItem2.setGroupId(groupId);
                    coTechItem2.setProductStep(coTechItem.getProductStep());
                    coTechItem2.setCreateUser(userPrincipal.getUserId());
                    coTechItem2.setCreateTime(DateKit.currentTime());
                    coTechItem2.setDeptId(userPrincipal.getDeptId());
                    coTechItem2.setDataAuth(userPrincipal.getDataAuth());
                    techItemRuleDao.addCoTechItem(coTechItem2);
                    List<CoTechItemSub> coTechItemSubList = techItemRuleDao.getCoTechItemSubList(id);
                    for (int j = 0; j < coTechItemSubList.size(); j++) {
                        CoTechItemSub coTechItemSub2 = new CoTechItemSub();
                        CoTechItemSub coTechItemSub = coTechItemSubList.get(j);
                        coTechItemSub2.setId(IdKit.getSortedID());
                        coTechItemSub2.setTiId(coTechId);
                        coTechItemSub2.setControlQty(coTechItemSub.getControlQty());
                        coTechItemSub2.setItemCodeId(coTechItemSub.getItemCodeId());
                        coTechItemSub2.setTipsMsg(coTechItemSub.getTipsMsg());
                        coTechItemSub2.setAssySeq(coTechItemSub.getAssySeq());
                        coTechItemSub2.setIsOptional(coTechItemSub.getIsOptional());
                        coTechItemSub2.setCreateUser(userPrincipal.getUserId());
                        coTechItemSub2.setCreateTime(DateKit.currentTime());
                        coTechItemSub2.setDeptId(userPrincipal.getDeptId());
                        coTechItemSub2.setDataAuth(userPrincipal.getDataAuth());
                        techItemRuleDao.addCoTechItemSubList(coTechItemSub2);
                    }
                    falg = false;
                } else {
                    falg = true;
                    CoGroup coGroupById = techItemRuleDao.getCoGroupById(groupId);
                    resultMsg += coGroupById.getGroupName() + "工序 ";
                }
            }
            if (gourpList.size() > 0) {
                resultMsg += "的工序配置因此忽略复制";
            } else {
                resultMsg = "";
            }
            if (falg) {
                transactionManager.rollback(transactionStatus);
                return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("所选的产品料号已经都配置了工序"));
            }
            transactionManager.commit(transactionStatus);
        } catch (Exception e) {
            // TODO: handle exception
            logging.info("关键物料管控" + e.getMessage());
            transactionManager.rollback(transactionStatus);
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("复制失败"));
        }
        return Result.success(MultilingualUtil.handleLanguage("复制成功") + MultilingualUtil.handleLanguage(resultMsg));
    }

    @Override
    public Response materialAssociation(Map<String, Object> map) {
        // TODO Auto-generated method stub
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;
        Map<String, Object> result = new HashMap<String, Object>();
        try {
            transactionStatus = transactionManager.getTransaction();
            UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
            String itemSnScan = StrKit.toString(map.get("itemSnScan")); //扫描sn
            String flag = StrKit.toString(map.get("flag")); //扫描sn
            // 1 物料sn
            if ("1".equals(flag)) {
                //扫描物料sn
                List<MidSpotItemInfo> list = techItemRuleDao.getMidSpotItemInfoByItemSn(itemSnScan, userPrincipal.getDataAuth());
                if (list.isEmpty()) {
                    transactionManager.rollback(transactionStatus);
                    return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("请输入正确的物料SN"));
                } else {
                    String wipSnRelationId = IdKit.getSortedID();
                    MidSpotItemInfo midSpotItemInfo = list.get(0);
                    result.put("itemSn", midSpotItemInfo.getItemSn());
                    result.put("itemCodeId", midSpotItemInfo.getItemCodeId());
                    result.put("itemQty", midSpotItemInfo.getItemQty());

                    result.put("flag", "2");
                    int count = techItemRuleDao.getIsExistByItemSn(itemSnScan, userPrincipal.getDataAuth());
                    //产品组别
                    CoTechItemRule itemRule = techItemRuleDao.getCoTechItemRuleByItemCodeIdAndEnabled(midSpotItemInfo.getItemCodeId(), "Y", userPrincipal.getDataAuth(), null);
                    result.put("tipsMsg", Optional.ofNullable(itemRule).map(CoTechItemRule::getTipsMsg).orElse(null));
                    if (ObjectKit.isNull(itemRule)) {
                        transactionManager.rollback(transactionStatus);
                        return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("请先维护关键物料个体规则"));
                    }
                    if (count == 0) {

                        WipSnRelation wipSnRelation = new WipSnRelation();
                        wipSnRelation.setId(wipSnRelationId);
                        wipSnRelation.setItemId(midSpotItemInfo.getItemCodeId());
                        wipSnRelation.setItemCodeId(midSpotItemInfo.getItemCodeId());
                        wipSnRelation.setItemSn(midSpotItemInfo.getItemSn());
                        wipSnRelation.setLinkSnQty(midSpotItemInfo.getItemQty());
                        wipSnRelation.setCreateTime(DateKit.currentTime());
                        wipSnRelation.setCreateUser(userPrincipal.getUserId());
                        wipSnRelation.setDataAuth(userPrincipal.getDataAuth());
                        wipSnRelation.setDeptId(userPrincipal.getDeptId());
                        wipSnRelation.setRelType("2");
                        techItemRuleDao.addWipSnRelation(wipSnRelation);
                        // 记录日志表
                        CoItemSnLog coItemSnLog = new CoItemSnLog();
                        coItemSnLog.setId(IdKit.getSortedID());
                        coItemSnLog.setItemCodeId(midSpotItemInfo.getItemCodeId());
                        coItemSnLog.setItemQty(midSpotItemInfo.getItemQty());
                        coItemSnLog.setCreateTime(DateKit.currentTime());
                        coItemSnLog.setCreateUser(userPrincipal.getUserId());
                        coItemSnLog.setDataAuth(userPrincipal.getDataAuth());
                        coItemSnLog.setDeptId(userPrincipal.getDeptId());
                        techItemRuleDao.addCoItemSnLog(coItemSnLog);
                        result.put("id", wipSnRelationId);
                    } else {
                        List<WipSnRelation> wipSnRelationList = techItemRuleDao.getWipSnRelationList(itemSnScan, userPrincipal.getDataAuth());
                        result.put("id", wipSnRelationList.get(0).getId());
                        WipSnRelation wipSnRelation = new WipSnRelation();
                        wipSnRelation.setId(wipSnRelationList.get(0).getId());
                        wipSnRelation.setEditTime(DateKit.currentTime());
                        wipSnRelation.setEditUser(userPrincipal.getUserId());
                        techItemRuleDao.editWipSnRelation(wipSnRelation);
                        List<WipSnRelationSub> listSub = techItemRuleDao.getWipSnRelationSubList(wipSnRelationList.get(0).getId());
                        result.put("WipSnRelationSubList", listSub);
                    }
                }

            } else {
                List<MidSpotItemInfo> list = techItemRuleDao.getMidSpotItemInfoByItemSn(itemSnScan, userPrincipal.getDataAuth());

                if (list.isEmpty()) {
                    //扫描个体sn
                    String id = StrKit.toString(map.get("id")); //扫描sn
                    String itemCodeId = StrKit.toString(map.get("itemCodeId"));
                    String itemSn = StrKit.toString(map.get("itemSn"));
                    int itemQty = StrKit.toInt(StrKit.toString(map.get("itemQty")), 0);
                    CoTechItemRule itemRule = techItemRuleDao.getCoTechItemRuleByItemCodeIdAndEnabled(itemCodeId, "Y", userPrincipal.getDataAuth(), null);
                    result.put("tipsMsg", Optional.ofNullable(itemRule).map(CoTechItemRule::getTipsMsg).orElse(null));
                    if (ObjectKit.isNull(itemRule)) {
                        transactionManager.rollback(transactionStatus);
                        return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("请先维护关键物料个体规则"));
                    } else {
                        List<WipSnRelationSub> listSub = techItemRuleDao.getWipSnRelationSubList(id);
                        //判断是否添加重复的个体sn
                        String res = fixtureInfoDao.checkSnByProcedure(userPrincipal.getDataAuth(), itemSnScan, itemRule.getRuleId());
                        if (!"OK".equals(res)) {
                            transactionManager.rollback(transactionStatus);
                            return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage(res));
                        }

                        int count = techItemRuleDao.getExistWipSnRelationSubBySn(itemSnScan, userPrincipal.getDataAuth(), null);
                        if (count > 0) {
                            transactionManager.rollback(transactionStatus);
                            return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("该个体Sn已经存在，无法再关联"));
                        }

                        //超过 物料数量不允许加个体sn
                        String wipSnRelationSubId = IdKit.getSortedID();
                        if (listSub.size() < itemQty) {
                            WipSnRelationSub wipSnRelationSub = new WipSnRelationSub();
                            wipSnRelationSub.setId(wipSnRelationSubId);
                            wipSnRelationSub.setProSn(itemSnScan);
                            wipSnRelationSub.setSnRelid(id);
                            wipSnRelationSub.setCreateUser(userPrincipal.getUserId());
                            wipSnRelationSub.setCreateTime(DateKit.currentTime());
                            wipSnRelationSub.setDataAuth(userPrincipal.getDataAuth());
                            wipSnRelationSub.setDeptId(userPrincipal.getDeptId());
                            wipSnRelationSub.setLinkQty(new BigDecimal(1));
                            listSub.add(wipSnRelationSub);
                            techItemRuleDao.addWipSnRelationSub(wipSnRelationSub);
                            result.put("itemSn", itemSn);
                            result.put("itemCodeId", itemCodeId);
                            result.put("itemQty", itemQty);
                            result.put("flag", "2");
                            result.put("id", id);
                            result.put("WipSnRelationSubList", listSub);
                        } else {
                            transactionManager.rollback(transactionStatus);
                            return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("添加个体Sn超过 物料数量"));
                        }
                    }
                } else {
                    String wipSnRelationId = IdKit.getSortedID();
                    MidSpotItemInfo midSpotItemInfo = list.get(0);
                    result.put("itemSn", midSpotItemInfo.getItemSn());
                    result.put("itemCodeId", midSpotItemInfo.getItemCodeId());
                    result.put("itemQty", midSpotItemInfo.getItemQty());
                    result.put("flag", "2");
                    CoTechItemRule itemRule = techItemRuleDao.getCoTechItemRuleByItemCodeIdAndEnabled(midSpotItemInfo.getItemCodeId(), "Y", userPrincipal.getDataAuth(), null);
                    result.put("tipsMsg", Optional.ofNullable(itemRule).map(CoTechItemRule::getTipsMsg).orElse(null));
                    if (ObjectKit.isNull(itemRule)) {
                        transactionManager.rollback(transactionStatus);
                        return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("请先维护关键物料个体规则"));
                    }
                    int count = techItemRuleDao.getIsExistByItemSn(itemSnScan, userPrincipal.getDataAuth());
                    if (count == 0) {

                        //产品组别
                        WipSnRelation wipSnRelation = new WipSnRelation();
                        wipSnRelation.setId(wipSnRelationId);
                        wipSnRelation.setItemId(midSpotItemInfo.getItemCodeId());
                        wipSnRelation.setItemCodeId(midSpotItemInfo.getItemCodeId());
                        wipSnRelation.setItemSn(midSpotItemInfo.getItemSn());
                        wipSnRelation.setLinkSnQty(midSpotItemInfo.getItemQty());
                        wipSnRelation.setCreateTime(DateKit.currentTime());
                        wipSnRelation.setCreateUser(userPrincipal.getUserId());
                        wipSnRelation.setDataAuth(userPrincipal.getDataAuth());
                        wipSnRelation.setDeptId(userPrincipal.getDeptId());
                        wipSnRelation.setRelType("2");
                        techItemRuleDao.addWipSnRelation(wipSnRelation);
                        // 记录日志表
                        CoItemSnLog coItemSnLog = new CoItemSnLog();
                        coItemSnLog.setId(IdKit.getSortedID());
                        coItemSnLog.setItemCodeId(midSpotItemInfo.getItemCodeId());
                        coItemSnLog.setItemQty(midSpotItemInfo.getItemQty());
                        coItemSnLog.setCreateTime(DateKit.currentTime());
                        coItemSnLog.setCreateUser(userPrincipal.getUserId());
                        coItemSnLog.setDataAuth(userPrincipal.getDataAuth());
                        coItemSnLog.setDeptId(userPrincipal.getDeptId());
                        techItemRuleDao.addCoItemSnLog(coItemSnLog);
                        result.put("id", wipSnRelationId);
                    } else {
                        List<WipSnRelation> wipSnRelationList = techItemRuleDao.getWipSnRelationList(itemSnScan, userPrincipal.getDataAuth());
                        result.put("id", wipSnRelationList.get(0).getId());
                        WipSnRelation wipSnRelation = new WipSnRelation();
                        wipSnRelation.setId(wipSnRelationList.get(0).getId());
                        wipSnRelation.setEditTime(DateKit.currentTime());
                        wipSnRelation.setEditUser(userPrincipal.getUserId());
                        techItemRuleDao.editWipSnRelation(wipSnRelation);
                        List<WipSnRelationSub> listSub = techItemRuleDao.getWipSnRelationSubList(wipSnRelationList.get(0).getId());
                        result.put("WipSnRelationSubList", listSub);
                    }


                }
            }
            transactionManager.commit(transactionStatus);
        } catch (Exception e) {
            logging.error("物料关联" + e.getMessage());
            transactionManager.rollback(transactionStatus);
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("关联失败"));
        } catch (Throwable e) {
            // TODO: handle exception
            logging.error("物料关联" + e.getMessage());
            transactionManager.rollback(transactionStatus);
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("关联失败"));
        }
        return Result.success(result);
    }

    @Override
    public Response unbindingSn(Map<String, Object> map) {
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;
        Map<String, Object> result = new HashMap<String, Object>();
        try {
            transactionStatus = transactionManager.getTransaction();
            UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
            String itemSnScan = StrKit.toString(map.get("itemSnScan")); //扫描sn
            String flag = StrKit.toString(map.get("flag")); //扫描sn
            // 1 物料sn
            if ("1".equals(flag)) {
                //扫描物料sn
                List<WipSnRelation> list = techItemRuleDao.getWipSnRelationList(itemSnScan, userPrincipal.getDataAuth());
                if (list.size() == 0) {
                    transactionManager.rollback(transactionStatus);
                    return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("请输入正确的物料SN"));
                } else {
                    WipSnRelation wqSnRelation = list.get(0);
                    result.put("itemSn", wqSnRelation.getItemSn());
                    result.put("itemCodeId", wqSnRelation.getItemId());
                    result.put("itemQty", wqSnRelation.getLinkSnQty());
                    result.put("flag", "2");
                    result.put("id", wqSnRelation.getId());
                    List<WipSnRelationSub> listSub = techItemRuleDao.getWipSnRelationSubList(wqSnRelation.getId());
                    result.put("WipSnRelationSubList", listSub);
                    CoTechItemRule itemRule = techItemRuleDao.getCoTechItemRuleByItemCodeIdAndEnabled(wqSnRelation.getItemId(), "Y", userPrincipal.getDataAuth(), null);
                    result.put("tipsMsg", Optional.ofNullable(itemRule).map(CoTechItemRule::getTipsMsg).orElse(null));
                }


            } else {
                List<WipSnRelation> list = techItemRuleDao.getWipSnRelationList(itemSnScan, userPrincipal.getDataAuth());
                if (list.size() == 0) {
                    //扫描个体sn
                    String id = StrKit.toString(map.get("id")); //扫描sn
                    String itemCodeId = StrKit.toString(map.get("itemCodeId"));
                    String itemSn = StrKit.toString(map.get("itemSn"));
                    int itemQty = StrKit.toInt(StrKit.toString(map.get("itemQty")), 0);
                    CoTechItemRule itemRule = techItemRuleDao.getCoTechItemRuleByItemCodeIdAndEnabled(itemCodeId, "Y", userPrincipal.getDataAuth(), null);
                    result.put("tipsMsg", Optional.ofNullable(itemRule).map(CoTechItemRule::getTipsMsg).orElse(null));
                    if (ObjectKit.isNull(itemRule)) {
                        transactionManager.rollback(transactionStatus);
                        return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("请先维护关键物料个体规则"));
                    } else {
                        //物料解绑判断
                        int count = techItemRuleDao.getExistWipSnRelationSubBySn(itemSnScan, userPrincipal.getDataAuth(), null);
                        if (count == 0) {
                            transactionManager.rollback(transactionStatus);
                            return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("没有该个体Sn存在,无法在解绑"));
                        } else {
                            techItemRuleDao.deleteWipSnRelationSubBySn(itemSnScan, userPrincipal.getDataAuth(), id);
                            List<WipSnRelationSub> wipSnRelationSubList = techItemRuleDao.getWipSnRelationSubList(id);
                            result.put("itemSn", itemSn);
                            result.put("itemCodeId", itemCodeId);
                            result.put("itemQty", itemQty);
                            result.put("flag", "2");
                            result.put("id", id);
                            result.put("WipSnRelationSubList", wipSnRelationSubList);
                        }

                    }
                } else {
                    //扫描物料sn
                    List<WipSnRelation> list2 = techItemRuleDao.getWipSnRelationList(itemSnScan, userPrincipal.getDataAuth());
                    if (list2.size() == 0) {
                        transactionManager.rollback(transactionStatus);
                        return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("请输入正确的物料SN"));
                    } else {
                        WipSnRelation wqSnRelation = list2.get(0);
                        result.put("itemSn", wqSnRelation.getItemSn());
                        result.put("itemCodeId", wqSnRelation.getItemId());
                        result.put("itemQty", wqSnRelation.getLinkSnQty());
                        result.put("flag", "2");
                        result.put("id", wqSnRelation.getId());
                        List<WipSnRelationSub> listSub = techItemRuleDao.getWipSnRelationSubList(wqSnRelation.getId());
                        result.put("WipSnRelationSubList", listSub);
                    }
                }
            }
            transactionManager.commit(transactionStatus);
        } catch (Exception e) {
            logging.error("物料关联-解除" + e.getMessage());
            transactionManager.rollback(transactionStatus);
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("解除失败"));
        } catch (Throwable e) {
            // TODO: handle exception
            logging.error("物料关联-解除" + e.getMessage());
            transactionManager.rollback(transactionStatus);
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("解除失败"));
        }
        return Result.success(result);
    }

    @Override
    public Response deleteDescription(Map<String, Object> map) {
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;
        Map<String, Object> result = new HashMap<String, Object>();
        try {
            transactionStatus = transactionManager.getTransaction();
            String id = StrKit.toString(map.get("id"));
            String[] ids = StrKit.toString(map.get("ids")).split(",");
            for (int i = 0; i < ids.length; i++) {
                WipSnRelationSub wipSnRelationSub = new WipSnRelationSub();
                wipSnRelationSub.setId(ids[i]);
                techItemRuleDao.deleteWipSnRelationSubById(wipSnRelationSub);

            }
            String itemCodeId = StrKit.toString(map.get("itemCodeId"));
            String itemSn = StrKit.toString(map.get("itemSn"));
            int itemQty = StrKit.toInt(StrKit.toString(map.get("itemQty")), 0);
            List<WipSnRelationSub> wipSnRelationSubList = techItemRuleDao.getWipSnRelationSubList(id);
            result.put("itemSn", itemSn);
            result.put("itemCodeId", itemCodeId);
            result.put("itemQty", itemQty);
            result.put("flag", "2");
            result.put("id", id);
            result.put("WipSnRelationSubList", wipSnRelationSubList);
            transactionManager.commit(transactionStatus);
        } catch (Exception e) {
            logging.error("物料关联-解除" + e.getMessage());
            transactionManager.rollback(transactionStatus);
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("解除失败"));
        } catch (Throwable e) {
            // TODO: handle exception
            logging.error("物料关联-解除" + e.getMessage());
            transactionManager.rollback(transactionStatus);
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("解除失败"));
        }
        return Result.success(result);
    }

    @Override
    public int isExistCoTechItemByModelCodeIdAndGroupById(String modelCodeId, String groupId, String dataAuth, String productSide) {
        // TODO Auto-generated method stub
        int count = techItemRuleDao.isExistCoTechItemByModelCodeIdAndGroupById(modelCodeId, groupId, dataAuth, productSide);
        return count;
    }

    @Override
    public int getExistByRuleIdAndEnabled(String itemCodeId, String isEnabled, String dataAuth, String id) {
        int count = techItemRuleDao.getExistByRuleIdAndEnabled(itemCodeId, isEnabled, dataAuth, id);
        return count;
    }

    @Override
    public Response closeExistByRuleIdAndEnabled(String itemCodeId, String isEnabled, String dataAuth, String id) {
        int flag = 0;
        flag = techItemRuleDao.closeExistByRuleIdAndEnabled(itemCodeId, isEnabled, dataAuth, null);

        if (flag > 0) {
            return Result.success("修改成功");
        } else {
            return Result.success("修改失败或未找到该数据");
        }
    }
}
