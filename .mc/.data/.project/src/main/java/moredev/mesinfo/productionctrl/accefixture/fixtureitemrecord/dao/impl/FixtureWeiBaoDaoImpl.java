package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.impl;

import cn.hutool.core.convert.Convert;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.*;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.mvc.dao.impl.BaseDaoImpl;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.FixtureWeibaoDao;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.*;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.FixtureItemService;
import moredev.productionctrl.productioncontrol.wipxraycheck.util.McFileUtil;
import net.bytebuddy.asm.Advice.This;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class FixtureWeiBaoDaoImpl extends BaseDaoImpl<FixtureSnLog> implements FixtureWeibaoDao {

    private Logger logging = LoggerFactory.getLogger(This.class);

    /**
     * @param @param map 参数
     * @return void 返回类型
     * @Description: 报修
     * @author yly
     * @date 2023年6月2日
     */
    @Override
    public Object reportToRpair(HttpServletRequest request, Map<String, Object> map) {

        String itemSn = (String) map.get("reportItemSn");
        String reportReason = (String) map.get("reportResion");
        IWrapper<FixtureStockInfo> queryWrapper = WrapperBuilder.create(FixtureStockInfo.class);
        queryWrapper = queryWrapper.eq(FixtureStockInfo::getItemSn, itemSn);

        List<FixtureStockInfo> list = ServiceFacade.getDaoSupport().queryForBeanList(queryWrapper);
        if (list != null && !list.isEmpty()) {
            //修改制具状态为故障
            FixtureStockInfo f1 = list.get(0);
            f1.setStatus("7");
            ServiceFacade.getDaoSupport().update(f1);
        }

//		IWrapper<FixtureRepairInfo> queryWrapper2 = WrapperBuilder.create(FixtureRepairInfo.class);
//		 queryWrapper2 = queryWrapper2.eq(FixtureRepairInfo::getItemSn,itemSn);
//		List<FixtureRepairInfo> list2 = ServiceFacade.getDaoSupport().queryForBeanList(queryWrapper2);


        //维修履历插入记录
        FixtureRepairInfo f2 = new FixtureRepairInfo();
        f2.setReportReason(reportReason);
        f2.setId(IdKit.simpleUUID());
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        f2.setDataAuth(dataAuth);
        f2.setItemSn(itemSn);
        ServiceFacade.getDaoSupport().insert(f2);

        String fixtureTypeDesc = "";
        HashMap<String, Object> paramMap = MapKit.newHashMap();
        paramMap.put("Code", "1");

        List<Map<String, Object>> mapList = ServiceFacade.getDaoSupport().queryForMapList("select * from SY_DICT_VAL where DICT_ID ='ca87d97082bb18a0b94e08dc13346cab'");
        if (mapList != null && mapList.size() > 0) {
            Object a1 = (mapList.get(0).get("VALUE"));
        }

        //制具履历插入记录
        IWrapper<FixtureStockInfo> queryWrapper22 = WrapperBuilder.create(FixtureStockInfo.class);
        queryWrapper22 = queryWrapper22.eq(FixtureStockInfo::getItemSn, itemSn);
        FixtureStockInfo fixtureStockInfo = ServiceFacade.getDaoSupport().queryForBean(queryWrapper22);
        FixtureSnLog fixtureSnLog = new FixtureSnLog();
        fixtureSnLog.setId(IdKit.simpleUUID());
        fixtureSnLog.setDataAuth(dataAuth);
        fixtureSnLog.setItemSn(itemSn);
        fixtureSnLog.setCreateTime(DateKit.currentTime());
        fixtureSnLog.setOperateWay("2");
        fixtureSnLog.setOperateCode("报修");// 作业代码
        fixtureSnLog.setOperateType("报修");
        fixtureSnLog.setFlatnessOld(fixtureStockInfo.getFlatness());
        fixtureSnLog.setTensionLb(fixtureStockInfo.getTensionLb());
        fixtureSnLog.setTensionLt(fixtureStockInfo.getTensionLt());
        fixtureSnLog.setTensionRb(fixtureStockInfo.getTensionRb());
        fixtureSnLog.setTensionRt(fixtureStockInfo.getTensionRt());
        fixtureSnLog.setTensionC(fixtureStockInfo.getTensionC());
        FixtureItemService fixtureItemService = new FixtureItemService();
        FixtureItem fixtureItem = fixtureItemService.getFixtureItemByItemCodeId(fixtureStockInfo.getItemCodeId());
        if (null != fixtureItem) {
            fixtureSnLog.setItemTypeDesc(fixtureItem.getItemType());
        }
        ServiceFacade.getDaoSupport().insert(fixtureSnLog);


        return Result.success(ServiceFacade.getMessageSource().getProText("新增报修成功", "mes_info"));
    }

    /**
     * @param @param map
     * @return object 返回类型
     * @Description: 维修
     * @author yly
     * @date 2023年5月11日
     */
    @Override
    public Object repair(HttpServletRequest request, Map<String, Object> map) {
        String itemSn = (String) map.get("repairItemSn");
        String errorReason = (String) map.get("errorReason");
        String errorCode = (String) map.get("errorCode");
        String repairWay = (String) map.get("repairWay");
        List<Map<String,Object>> upFileList = (List<Map<String, Object>>) map.get("upFile");
        List<Map<String,Object>> upPictureList = (List<Map<String, Object>>) map.get("upPicture");

        //处理附件信息 
        String fileInfo = "";
        if (CollKit.isNotEmpty(upFileList)) {
            fileInfo = IdKit.fastSimpleUUID();
            for (Map<String,Object> upFileMap : upFileList) {
                McFileUtil.updateFileGroupId(fileInfo, Convert.toStr(upFileMap.get("id")));
            }
        }

        String imageInfo = "";
        if (CollKit.isNotEmpty(upPictureList)) {
            imageInfo = IdKit.fastSimpleUUID();
            for (Map<String,Object> upPictureMap : upPictureList) {
                McFileUtil.updateFileGroupId(imageInfo, Convert.toStr(upPictureMap.get("id")));
            }
        }

//		logging.error("---------当前时间1：" + LocalDateTime.now());
        //操作履历中插入数据
        IWrapper<FixtureStockInfo> queryWrapper22 = WrapperBuilder.create(FixtureStockInfo.class);
        queryWrapper22 = queryWrapper22.eq(FixtureStockInfo::getItemSn, itemSn);
        FixtureStockInfo fixtureStockInfo = ServiceFacade.getDaoSupport().queryForBean(queryWrapper22);
//        logging.error("---------当前时间2：" + LocalDateTime.now());
        FixtureSnLog fixtureSnLog = new FixtureSnLog();
        fixtureSnLog.setId(IdKit.simpleUUID());
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        fixtureSnLog.setDataAuth(dataAuth);
        fixtureSnLog.setItemSn(itemSn);
        fixtureSnLog.setCreateTime(DateKit.currentTime());
        fixtureSnLog.setOperateWay("2");
        fixtureSnLog.setOperateCode("维修");// 作业代码
        fixtureSnLog.setOperateType("维修");
        fixtureSnLog.setFlatnessOld(fixtureStockInfo.getFlatness());
        fixtureSnLog.setTensionLb(fixtureStockInfo.getTensionLb());
        fixtureSnLog.setTensionLt(fixtureStockInfo.getTensionLt());
        fixtureSnLog.setTensionRb(fixtureStockInfo.getTensionRb());
        fixtureSnLog.setTensionRt(fixtureStockInfo.getTensionRt());
        fixtureSnLog.setTensionC(fixtureStockInfo.getTensionC());
        FixtureItemService fixtureItemService = new FixtureItemService();
        FixtureItem fixtureItem = fixtureItemService.getFixtureItemByItemCodeId(fixtureStockInfo.getItemCodeId());
        if (null != fixtureItem) {
            fixtureSnLog.setItemTypeDesc(fixtureItem.getItemType());
        }

        ServiceFacade.getDaoSupport().insert(fixtureSnLog);


//        logging.error("------当前时间3：" + LocalDateTime.now());

        IWrapper<FixtureStockInfo> queryWrapper = WrapperBuilder.create(FixtureStockInfo.class);
        queryWrapper = queryWrapper.eq(FixtureStockInfo::getItemSn, itemSn);
        List<FixtureStockInfo> list = ServiceFacade.getDaoSupport().queryForBeanList(queryWrapper);
//        logging.error("---------当前时间4：" + LocalDateTime.now());
        if (list != null && !list.isEmpty()) {
            //修改状态为维修待确认
            FixtureStockInfo f1 = list.get(0);
            if (f1.getStatus().equals("7")) {
                f1.setStatus("9");
                ServiceFacade.getDaoSupport().update(f1);
                IWrapper<FixtureRepairInfo> queryWrapper2 = WrapperBuilder.create(FixtureRepairInfo.class);
                queryWrapper2 = queryWrapper2.eq(FixtureRepairInfo::getItemSn, itemSn);
                List<FixtureRepairInfo> list3 = ServiceFacade.getDaoSupport().queryForBeanList(queryWrapper2);
//			    logging.error("---------当前时间5：" + LocalDateTime.now());
                if (list3 != null && list3.size() > 0) {
                    for (int i = 0; i < list3.size(); i++) {

                        FixtureRepairInfo f3 = list3.get(i);
                        //维修履历中插入记录

                        //f3.setRepairUser(dataAuth);
                        f3.setRepairTime(DateKit.currentTime());
                        f3.setErrorResaon(errorReason);
                        f3.setErrorCode(errorCode);
                        f3.setRepairWay(repairWay);
                        f3.setRepairUser(userPrincipal.getUserId());
                        f3.setFileInfo(fileInfo);
                        f3.setImageInfo(imageInfo);

                        ServiceFacade.getDaoSupport().update(f3);
                    }

                }
//			    		logging.error("---------当前时间6：" + LocalDateTime.now());

            }
            return Result.success(ServiceFacade.getMessageSource().getProText("维修成功", "mes_info"));
        }
        return null;

    }

    /**
     * @param @param map 请求集合
     * @return object 返回类型
     * @Description: 维修确认
     * @author yly
     * @date 2023年5月11日
     */
    @Override
    public Object repairConfirm(HttpServletRequest request, Map<String, Object> map) {
        // TODO Auto-generated method stub
        String itemSn = (String) map.get("repairItemSn");
        String result = (String) map.get("repairConfirm");

        //在操作履历中插入数据
        IWrapper<FixtureStockInfo> queryWrapper22 = WrapperBuilder.create(FixtureStockInfo.class);
        queryWrapper22 = queryWrapper22.eq(FixtureStockInfo::getItemSn, itemSn);
        FixtureStockInfo fixtureStockInfo = ServiceFacade.getDaoSupport().queryForBean(queryWrapper22);
        FixtureSnLog fixtureSnLog = new FixtureSnLog();
        fixtureSnLog.setId(IdKit.simpleUUID());
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        fixtureSnLog.setDataAuth(dataAuth);
        fixtureSnLog.setItemSn(itemSn);
        fixtureSnLog.setCreateTime(DateKit.currentTime());
        fixtureSnLog.setOperateWay("2");
        fixtureSnLog.setOperateCode("维修确认");// 作业代码
        fixtureSnLog.setOperateType("维修确认");
        fixtureSnLog.setFlatnessOld(fixtureStockInfo.getFlatness());
        fixtureSnLog.setTensionLb(fixtureStockInfo.getTensionLb());
        fixtureSnLog.setTensionLt(fixtureStockInfo.getTensionLt());
        fixtureSnLog.setTensionRb(fixtureStockInfo.getTensionRb());
        fixtureSnLog.setTensionRt(fixtureStockInfo.getTensionRt());
        fixtureSnLog.setTensionC(fixtureStockInfo.getTensionC());
        FixtureItemService fixtureItemService = new FixtureItemService();
        FixtureItem fixtureItem = fixtureItemService.getFixtureItemByItemCodeId(fixtureStockInfo.getItemCodeId());
        if (null != fixtureItem) {
            fixtureSnLog.setItemTypeDesc(fixtureItem.getItemType());
        }

        ServiceFacade.getDaoSupport().insert(fixtureSnLog);

        //修改制具状态
        IWrapper<FixtureStockInfo> queryWrapper = WrapperBuilder.create(FixtureStockInfo.class);
        queryWrapper = queryWrapper.eq(FixtureStockInfo::getItemSn, itemSn);
        List<FixtureStockInfo> list = ServiceFacade.getDaoSupport().queryForBeanList(queryWrapper);
        if (list != null && !list.isEmpty()) {
            FixtureStockInfo f1 = list.get(0);
            if ("1".equals(result)) {
                f1.setStatus("2");
                ServiceFacade.getDaoSupport().update(f1);
                return Result.success(ServiceFacade.getMessageSource().getProText("确认维修成功", "mes_info"));
            } else if ("2".equals(result)) {
                f1.setStatus("7");
                ServiceFacade.getDaoSupport().update(f1);

                return Result.success(ServiceFacade.getMessageSource().getProText("确认维修失败", "mes_info"));

            }

        }
        return null;
    }


    public Object baoyang(HttpServletRequest request, Map<String, Object> map) {
        // TODO Auto-generated method stub
        return null;
    }


    public Object baoyangQuery(HttpServletRequest request, Map<String, Object> map) {
        //结果集
        Map<String, Object> resultMap = new HashMap<String, Object>();
        FixtureStockInfo fixtureStockInfo = null;
        List<FixtureMaintainItem> fixtureMaintainItems = new ArrayList<>();
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        //制具SN
        String itemSN = (String) map.get("itemSn");

        IWrapper<FixtureStockInfo> queryWrapper = WrapperBuilder.create(FixtureStockInfo.class);
        queryWrapper = queryWrapper.eq(FixtureStockInfo::getItemSn, itemSN);

        List<FixtureStockInfo> fixtureStockInfos = ServiceFacade.getDaoSupport().queryForBeanList(queryWrapper);
        if (CollKit.isNotEmpty(fixtureStockInfos)) {
            fixtureStockInfo = fixtureStockInfos.get(0);
//仅对状态为在库,且保养状态为到期/过期的SN 进行保养
            BigDecimal maintainCount = Optional.ofNullable(fixtureStockInfo.getMaintainCount()).orElse(BigDecimal.ZERO);
            BigDecimal useCount = Optional.ofNullable(fixtureStockInfo.getUseCount()).orElse(BigDecimal.ZERO);
            BigDecimal remindCount = Optional.ofNullable(fixtureStockInfo.getRemindCount()).orElse(BigDecimal.ZERO);
            BigDecimal remindDay = Optional.ofNullable(fixtureStockInfo.getRemindDay()).orElse(BigDecimal.ZERO);
            BigDecimal maintainCycle = Optional.ofNullable(fixtureStockInfo.getMaintainCycle()).orElse(BigDecimal.ZERO);
            LocalDateTime currentDateTime = LocalDateTime.now();
            Boolean expireTime = false; //到期
            Boolean overdueTime = false; //过期
            if (!"2".equals(fixtureStockInfo.getStatus())) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("仅对状态为在库,且保养状态为到期/过期的SN 进行保养", "mes_info"));
            }

            IWrapper<FixtureMaintainDetail> fixtureMaintainDetailWrapper = WrapperBuilder.create(FixtureMaintainDetail.class).eq(FixtureMaintainDetail::getItemSn, itemSN)
                    .orderByDesc(FixtureMaintainDetail::getCreateTime);
            List<FixtureMaintainDetail> fixtureMaintainDetails = ServiceFacade.getDaoSupport().queryForBeanList(fixtureMaintainDetailWrapper);
            if (CollKit.isNotEmpty(fixtureMaintainDetails)) {
                FixtureMaintainDetail fixtureMaintainDetail = fixtureMaintainDetails.get(0);
                LocalDateTime maintainTime = LocalDateTime.ofInstant(fixtureMaintainDetail.getCreateTime().toInstant(), ZoneId.systemDefault());
                LocalDateTime maintenanceDueTime = maintainTime.plusDays(maintainCycle.longValue()).minusDays(remindDay.longValue());
                expireTime = currentDateTime.compareTo(maintenanceDueTime) >= 0 ||useCount.compareTo(maintainCount.subtract(remindCount)) >= 0;
                overdueTime=currentDateTime.compareTo(maintainTime.plusDays(maintainCycle.longValue())) >= 0 || useCount.compareTo(maintainCount) >= 0 || expireTime;

            } else {
                expireTime = useCount.compareTo(maintainCount.subtract(remindCount)) >= 0;
                overdueTime=useCount.compareTo(maintainCount) >= 0;
            }
            if ( expireTime || overdueTime) {
                if (StrKit.isNotEmpty(fixtureStockInfo.getItemCodeId())) {
                    IWrapper<FixtureMaintainItem> fixtureMaintainItemWrapper = WrapperBuilder.create(FixtureMaintainItem.class);
                    IWrapper<FixtureItem> fixtureItemWrapper = WrapperBuilder.create(FixtureItem.class);
                    fixtureItemWrapper.eq(FixtureItem::getItemCodeId, fixtureStockInfo.getItemCodeId());
                    FixtureItem fixtureItem = ServiceFacade.getDaoSupport().queryForBean(fixtureItemWrapper);
                    if (fixtureItem != null) {
                        IWrapper<CoItem> coItemWrapper = WrapperBuilder.create(CoItem.class).eq(CoItem::getId, fixtureItem.getItemCodeId());
                        String itemCode = ServiceFacade.getDaoSupport().queryForBean(coItemWrapper).getItemCode();
                        fixtureMaintainItemWrapper.eq(FixtureMaintainItem::getItemId, fixtureItem.getId());
                        fixtureMaintainItems = ServiceFacade.getDaoSupport().queryForBeanList(fixtureMaintainItemWrapper);
                        fixtureMaintainItems = fixtureMaintainItems.stream()
                                .map(fixtureMaintainItem -> {
                                    //wy 修改 itemID填入物料料号 只是为了前端做展示效果
                                    fixtureMaintainItem.setItemSn(itemSN);
                                    fixtureMaintainItem.setItemId(itemCode);
                                    return fixtureMaintainItem;
                                })
                                .collect(Collectors.toList());
                    }

                }
            } else {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("仅对状态为在库,且保养状态为到期/过期的SN 进行保养", "mes_info"));
            }


        }
        resultMap.put("fixtureStockInfo", fixtureStockInfo);
        resultMap.put("fixtureMaintainItems", fixtureMaintainItems);
        return Result.success(resultMap);

    }


    @Override
//wy 重构了 2024/3/25
    public Object baoyangSave(HttpServletRequest request, Map<String, Object> map) {

        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        JdbcTransactionStatus status = null;
        List<String> itemSns = (List<String>) map.get("itemSns");
        try {
            status = transactionManager.getTransaction();
            for (String sn : itemSns) {
                IWrapper<FixtureStockInfo> queryWrapper = WrapperBuilder.create(FixtureStockInfo.class);
                queryWrapper = queryWrapper.eq(FixtureStockInfo::getItemSn, sn);
                FixtureStockInfo fixtureStockInfo = ServiceFacade.getDaoSupport().queryForBean(queryWrapper);
                if (StrKit.isNotEmpty(fixtureStockInfo.getItemCodeId())) {
                    IWrapper<FixtureMaintainItem> fixtureMaintainItemWrapper = WrapperBuilder.create(FixtureMaintainItem.class);
                    IWrapper<FixtureItem> fixtureItemWrapper = WrapperBuilder.create(FixtureItem.class);
                    fixtureItemWrapper.eq(FixtureItem::getItemCodeId, fixtureStockInfo.getItemCodeId());
                    FixtureItem fixtureItem = ServiceFacade.getDaoSupport().queryForBean(fixtureItemWrapper);

                    if (fixtureItem != null) {
                        fixtureMaintainItemWrapper.eq(FixtureMaintainItem::getItemId, fixtureItem.getId());
                        List<FixtureMaintainItem> fixtureMaintainItems = ServiceFacade.getDaoSupport().queryForBeanList(fixtureMaintainItemWrapper);
                        for (FixtureMaintainItem fixtureMaintainItem : fixtureMaintainItems) {
                            FixtureMaintainDetail fixtureMaintainDetail = createFixtureMaintainDetail(fixtureMaintainItem, sn, dataAuth);
                            ServiceFacade.getDaoSupport().insert(fixtureMaintainDetail);
                        }
                        extracted(userPrincipal, dataAuth, sn, fixtureStockInfo, fixtureItem);

                    } else {
                        throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                                ServiceFacade.getMessageSource().getProText(sn + ":无维护的保养项目", "mes_info"));
                    }

                } else {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText(sn + ":无维护的保养项目", "mes_info"));
                }


            }
            transactionManager.commit(status);
        } catch (Throwable e) {
            //请注意catch一定要捕获Throwable，而不是Exception或者其子类
            transactionManager.rollback(status);
            return Result.fail(ServiceFacade.getMessageSource().getProText("保养失败:" + e.getMessage(), "mes_info"));
        }

        return Result.success(ServiceFacade.getMessageSource().getProText("保养成功", "mes_info"));


    }

    private void extracted(UserPrincipal userPrincipal, String dataAuth, String sn, FixtureStockInfo fixtureStockInfo, FixtureItem fixtureItem) {
        //厚度
        BigDecimal thickness = Optional.ofNullable(fixtureStockInfo.getTinckness()).orElse(BigDecimal.ZERO);
        //平整度
        BigDecimal flatness = Optional.ofNullable(fixtureStockInfo.getFlatness()).orElse(BigDecimal.ZERO);
        //中心张力
        BigDecimal tensionC = Optional.ofNullable(fixtureStockInfo.getTensionC()).orElse(BigDecimal.ZERO);
        //右下张力
        BigDecimal tensionRb = Optional.ofNullable(fixtureStockInfo.getTensionRb()).orElse(BigDecimal.ZERO);
        //右下张力
        BigDecimal tensionRt = Optional.ofNullable(fixtureStockInfo.getTensionRt()).orElse(BigDecimal.ZERO);
        //左上张力
        BigDecimal tensionLt = Optional.ofNullable(fixtureStockInfo.getTensionLt()).orElse(BigDecimal.ZERO);
        //左下张力
        BigDecimal tensionLb = Optional.ofNullable(fixtureStockInfo.getTensionLb()).orElse(BigDecimal.ZERO);

        fixtureStockInfo.setUseCount(BigDecimal.ZERO);

        BigDecimal maintainCount = fixtureStockInfo.getMaintainCount();

        if (maintainCount != null) {
            fixtureStockInfo.setMaintainCount(maintainCount.add(BigDecimal.ONE));
        } else {
            fixtureStockInfo.setMaintainCount(BigDecimal.ONE);
        }
        fixtureStockInfo.setMaintainTime(DateKit.currentTime());
        fixtureStockInfo.setMaintainUser(userPrincipal.getUserId());
        ServiceFacade.getDaoSupport().update(fixtureStockInfo);
        //PM_制具保养信息
        FixtureMaintainInfo info = new FixtureMaintainInfo();
        info.setId(IdKit.simpleUUID());
        info.setCreateUser(dataAuth);
        info.setCreateTime(DateKit.currentTime());
        info.setTinckness(thickness);
        info.setFlatness(flatness);
        info.setItemSn(sn);
        info.setTensionC(tensionC);
        info.setTensionLb(tensionLb);
        info.setTensionLt(tensionLt);
        info.setTensionRb(tensionRb);
        info.setTensionRt(tensionRt);
        ServiceFacade.getDaoSupport().insert(info);
        //PM_制具SN操作记录
        FixtureSnLog fixtureSnLog = new FixtureSnLog();
        fixtureSnLog.setId(IdKit.simpleUUID());
        fixtureSnLog.setDataAuth(dataAuth);
        fixtureSnLog.setCreateTime(DateKit.currentTime());
        fixtureSnLog.setItemSn(sn);
        fixtureSnLog.setOperateWay("2");
        fixtureSnLog.setOperateType("保养");
        fixtureSnLog.setTinckness(thickness);
        fixtureSnLog.setFlatness(flatness);
        fixtureSnLog.setTensionC(tensionC);
        fixtureSnLog.setTensionLb(tensionLb);
        fixtureSnLog.setTensionLt(tensionLt);
        fixtureSnLog.setTensionRb(tensionRb);
        fixtureSnLog.setTensionRt(tensionRt);
        fixtureSnLog.setItemTypeDesc(fixtureItem.getItemType());


        ServiceFacade.getDaoSupport().insert(fixtureSnLog);
    }

    private FixtureMaintainDetail createFixtureMaintainDetail(FixtureMaintainItem fixtureMaintainItem, String sn, String dataAuth) {
        FixtureMaintainDetail detail = new FixtureMaintainDetail();
        detail.setId(IdKit.simpleUUID());
        detail.setDataAuth(dataAuth);
        detail.setItemSn(sn);
        detail.setMaintainContent(fixtureMaintainItem.getMaintainContent());
        detail.setMaintainItemCode(fixtureMaintainItem.getMaintainItemCode());
        detail.setMaintainItemName(fixtureMaintainItem.getMaintainItemName());
        detail.setMaintainWay(fixtureMaintainItem.getMaintainWay());
        detail.setMaintainUser(HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getUserId());
        detail.setMaintainTime(DateKit.currentTime());
        return detail;
    }
}
