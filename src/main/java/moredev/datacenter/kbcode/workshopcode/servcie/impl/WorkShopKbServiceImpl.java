package moredev.datacenter.kbcode.workshopcode.servcie.impl;

import com.more.buss.db.factorycalendar.Calendar;
import com.more.buss.db.factorycalendar.CalendarRestTime;
import com.more.buss.db.factorycalendar.CalendarWorkTime;
import com.more.buss.db.factorycalendar.CoCalendarStopTime;
import com.more.buss.db.kanban.KanbanConfig;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.ObjectKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import moredev.baseinfo.configurationcenter.production.workshop.model.entity.CoArea;
import moredev.common.cls.commonmode.CaledarTimeUtil;
import moredev.datacenter.kbcode.common.CalendarRestTimeUtil;
import moredev.datacenter.kbcode.common.KbCommonUtil;
import moredev.datacenter.kbcode.workshopcode.dao.WorkShopKbDao;
import moredev.datacenter.kbcode.workshopcode.dao.impl.WorkShopKbDaoImpl;
import moredev.datacenter.kbcode.workshopcode.model.entity.*;
import moredev.datacenter.kbcode.workshopcode.servcie.WorkShopKbService;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoBase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class WorkShopKbServiceImpl implements WorkShopKbService {
    private static final Logger LOGGER = LoggerFactory.getLogger(WorkShopKbServiceImpl.class);
    WorkShopKbDao kWorkShopKbDao = new WorkShopKbDaoImpl();
    private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

    @Override
    public void addKbWorkShopBasicInfo() {
        // TODO Auto-generated method stub
        List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
        // 查询
        List<KbWorkShopBasicInfo> kbWorkShopBasicInfoList = kWorkShopKbDao.getKbWorkShopBasicInfo();
        kWorkShopKbDao.deleteKbWorkShopBasicInfo(kbWorkShopBasicInfoList);
        if (kanbCanConfigInfos.size() > 0) { 
            for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
                KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
                String workShopId = kanbanConfig.getAreaId();
                String kanbanCode = kanbanConfig.getKanbanCode();
                String deptId = kanbanConfig.getDeptId();
                String createUser = kanbanConfig.getCreateUser();
                String kbDataAuth = kanbanConfig.getKbDataAuth();
                String areaSn = kanbanConfig.getAreaSn();
                Map<String, Object> workClassMap = CaledarTimeUtil.getWorkClass(areaSn, kbDataAuth);
                String workClass1 = StrKit.toString(workClassMap.get("M_GROUP"));
                List<Map<String, Object>> kanbCanConfigUserInfo = KbCommonUtil.getKanbCanConfigUserInfo(kanbanCode,
                        kbDataAuth, workClass1);
                String workClass = "";
                String userName = "";
                String photoNameUrl = "";
                if (kanbCanConfigUserInfo.size() > 0) {
                    Map<String, Object> userMap = kanbCanConfigUserInfo.get(0);
                    workClass = StrKit.toString(userMap.get("WORK_CLASS"));
                    userName = StrKit.toString(userMap.get("USER_NAME"));
                    photoNameUrl = StrKit.toString(userMap.get("PHOTO_NAME"));
                }
                KbWorkShopBasicInfo kbWorkShopBasicInfo = new KbWorkShopBasicInfo();
                LocalDate todayDate = LocalDate.now();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                String todayStr = todayDate.format(formatter);
                List<Map<String, Object>> ppmList = kWorkShopKbDao.getPpmValueByWorkShopIdAndDataAuth(workShopId, kbDataAuth, todayStr);
                //计算PPM
                BigDecimal toDatePpmBig = getWorkShopPpmValue(ppmList);
                LocalDate yesterday = todayDate.minusDays(1);
                String yesterdayStr = yesterday.format(formatter);
                List<Map<String, Object>> yesPpmList = kWorkShopKbDao.getPpmValueByWorkShopIdAndDataAuth(workShopId, kbDataAuth, yesterdayStr);
                BigDecimal yesterdayBig = getWorkShopPpmValue(yesPpmList);
                int resultStatus = toDatePpmBig.compareTo(yesterdayBig);
                if (resultStatus > 0) {
                    kbWorkShopBasicInfo.setPpmStatus("上升");
                } else if (resultStatus < 0) {
                    kbWorkShopBasicInfo.setPpmStatus("下降");
                } else {
                    kbWorkShopBasicInfo.setPpmStatus(null);
                }
                kbWorkShopBasicInfo.setPpmValue(toDatePpmBig);
                kbWorkShopBasicInfo.setClassType(workClass);
                kbWorkShopBasicInfo.setPeopleImg(photoNameUrl);
                kbWorkShopBasicInfo.setChargePeople(userName);
                kbWorkShopBasicInfo.setPeopleName(userName);
                kbWorkShopBasicInfo.setId(IdKit.getSortedID());
                kbWorkShopBasicInfo.setDataAuth(kbDataAuth);
                kbWorkShopBasicInfo.setDeptId(deptId);
                kbWorkShopBasicInfo.setCreateTime(DateKit.currentTime());
                kbWorkShopBasicInfo.setCreateUser(createUser);
                kbWorkShopBasicInfo.setWorkShopId(workShopId);
                kWorkShopKbDao.addKbWorkShopBasicInfo(kbWorkShopBasicInfo);
            }
        }
    }

    @Override
    public void addKbWorkShopMoNumberInfo() {
        // TODO Auto-generated method stub
        List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
        // 查询
        List<KbWorkShopMoNumberInfo> kbWorkShopMoNumberInfos = kWorkShopKbDao.getKbWorkShopMoNumberInfo();
        kWorkShopKbDao.deleteKbWorkShopMoNumberInfo(kbWorkShopMoNumberInfos);
        if (kanbCanConfigInfos.size() > 0) {
            for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
                KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
                String workShopId = kanbanConfig.getAreaId();
                String deptId = kanbanConfig.getDeptId();
                String createUser = kanbanConfig.getCreateUser();
                String kbDataAuth = kanbanConfig.getKbDataAuth();
                List<KbWorkShopMoNumberInfo> kbWorkShopWarnInfos = kWorkShopKbDao
                        .getKbWorkShopMoNumberInfoByAreaIdAndDataAuth(workShopId, kbDataAuth);
                if (kbWorkShopWarnInfos.size() > 0) {
                    LocalDate todayDate = LocalDate.now();
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                    String todayStr = todayDate.format(formatter);
                    List<Map<String, Object>> ppmList = kWorkShopKbDao.getPpmValueByWorkShopIdAndDataAuth(workShopId, kbDataAuth, todayStr);
                    List<Map<String, Object>> kanbanMoFPYInfo = kWorkShopKbDao.kanbanMoFPYInfo(kbDataAuth, workShopId);
                    kbWorkShopWarnInfos.forEach(e -> {

                        String moNumber = e.getMoNumber();
                        String areaSn = e.getAreaSn();
                        if (ppmList.size() > 0) {
                            List<Map<String, Object>> moNumberList = ppmList.stream()
                                    .filter(k -> StrKit.equals(StrKit.toString(k.get("MO_NUMBER")), moNumber))
                                    .filter(k -> StrKit.equals(StrKit.toString(k.get("AREA_SN")), areaSn))
                                    .collect(Collectors.toList());
                            if (moNumberList.size() > 0) {
                                BigDecimal moNumberPpm = moNumberList.stream()
                                        .map(k -> new BigDecimal(StrKit.toString(k.get("PPM"))))
                                        .reduce(BigDecimal.ONE, BigDecimal::multiply)
                                        .setScale(0, RoundingMode.HALF_UP);
                                e.setPpmValue(moNumberPpm);
                            } else {
                                e.setPpmValue(new BigDecimal(0));
                            }
                        } else {
                            e.setPpmValue(new BigDecimal(0));
                        }

                        // 2024/08/09 lj #39727 更新计算公式
                        Map<String, Object> massLine = kanbanMoFPYInfo.stream()
                                .filter(k -> StrKit.equals(StrKit.toString(k.get("MO_NUMBER")), moNumber))
                                .filter(k -> StrKit.equals(StrKit.toString(k.get("AREA_SN")), areaSn))
                                .findFirst()
                                .orElse(null);
                        e.setFpyValue(Optional.ofNullable(massLine)
                                .map(m -> new BigDecimal(StrKit.toString(m.get("FPY"))))
                                .orElse(BigDecimal.ZERO));
//						if (massLineList.size()>0) {
//							 BigDecimal fypRate = massLineList.stream()
//							    		.map(item-> new BigDecimal(StrKit.toString(item.get("FPY"))))
//							    		.reduce(BigDecimal.ONE, BigDecimal::multiply)
//							    		.multiply(new BigDecimal(100))
//							    		.setScale(2, RoundingMode.HALF_UP);
//							 e.setFpyValue(fypRate);
//						}else {
//							 e.setFpyValue(new BigDecimal(0));
//						}


                        //计算延时
                        BigDecimal delay = getAreaRestCountTime(areaSn, kbDataAuth, "", moNumber);
                        e.setDelay(delay);
                        e.setDataAuth(kbDataAuth);
                        e.setDeptId(deptId);
                        e.setCreateUser(createUser);
                        e.setWorkShopId(workShopId);
                    });
                    kWorkShopKbDao.addKbWorkShopMoNumberInfo(kbWorkShopWarnInfos);
                }

            }

        }
    }

    @Override
    public void addKbWorkShopWarnInfo() {
        // TODO Auto-generated method stub
        List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
        // 查询
        List<KbWorkShopWarnInfo> kbWorkShopWarnInfoList = kWorkShopKbDao.getKbWorkShopWarnInfo();
        kWorkShopKbDao.deleteKbWorkShopWarnInfo(kbWorkShopWarnInfoList);
        if (kanbCanConfigInfos.size() > 0) {
            for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
                KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
                String workShopId = kanbanConfig.getAreaId();
                String deptId = kanbanConfig.getDeptId();
                String createUser = kanbanConfig.getCreateUser();
                String kbDataAuth = kanbanConfig.getKbDataAuth();
                List<KbWorkShopWarnInfo> kbWorkShopWarnInfos = kWorkShopKbDao
                        .getKbWorkShopWarnInfoByAreaIdAndDataAuth(workShopId, kbDataAuth);
                if (kbWorkShopWarnInfos.size() > 0) {
                    kbWorkShopWarnInfos.forEach(e -> {
                        e.setDataAuth(kbDataAuth);
                        e.setDeptId(deptId);
                        e.setCreateUser(createUser);
                        e.setWorkShopId(workShopId);
                    });
                    kWorkShopKbDao.addKbWorkShopWarnInfo(kbWorkShopWarnInfos);
                }

            }

        }
    }

    @Override
    public void addKbWorkShopProductNum() {
        // TODO Auto-generated method stub
        List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
        // 查询
        List<KbWorkShopProductNum> kbWorkShopProductNumList = kWorkShopKbDao.getKbWorkShopProductNum();
        kWorkShopKbDao.deleteKbWorkShopProductNum(kbWorkShopProductNumList);
        if (kanbCanConfigInfos.size() > 0) {
            for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
                KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
                String workShopId = kanbanConfig.getAreaId();
                String deptId = kanbanConfig.getDeptId();
                String createUser = kanbanConfig.getCreateUser();
                String kbDataAuth = kanbanConfig.getKbDataAuth();
                List<KbWorkShopProductNum> kbWorkShopProductNums = kWorkShopKbDao
                        .getKbWorkShopProductNumByAreaIdAndDataAuth(workShopId, kbDataAuth);
                if (kbWorkShopProductNums.size() > 0) {
                    kbWorkShopProductNums.forEach(e -> {
                        e.setDataAuth(kbDataAuth);
                        e.setDeptId(deptId);
                        e.setCreateUser(createUser);
                        e.setWorkShopId(workShopId);
                    });
                    kWorkShopKbDao.addKbWorkShopProductNum(kbWorkShopProductNums);
                }

            }

        }
    }

    @Override
    public void addKbWorkShopTopFiveBad() {
        // TODO Auto-generated method stub
        List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
        // 查询
        List<KbWorkShopTopFiveBad> kbWorkShopTopFiveBadList = kWorkShopKbDao.getKbWorkShopTopFiveBad();
        kWorkShopKbDao.deleteKbWorkShopTopFiveBad(kbWorkShopTopFiveBadList);
        if (kanbCanConfigInfos.size() > 0) {
            for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
                KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
                String workShopId = kanbanConfig.getAreaId();
                String deptId = kanbanConfig.getDeptId();
                String createUser = kanbanConfig.getCreateUser();
                String kbDataAuth = kanbanConfig.getKbDataAuth();
                List<KbWorkShopTopFiveBad> kbWorkShopTopFiveBads = kWorkShopKbDao
                        .getKbWorkShopTopFiveBadByAreaIdAndDataAuth(workShopId, kbDataAuth);
                if (kbWorkShopTopFiveBads.size() > 0) {
                    kbWorkShopTopFiveBads.forEach(e -> {
                        e.setDataAuth(kbDataAuth);
                        e.setDeptId(deptId);
                        e.setCreateUser(createUser);
                        e.setWorkShopId(workShopId);
                    });
                    kWorkShopKbDao.addKbWorkShopTopFiveBad(kbWorkShopTopFiveBads);
                }

            }

        }
    }

    @Override
    public void addKbWorkShopTimeProduct() {
        // TODO Auto-generated method stub
        List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
        // 查询
        List<KbWorkShopTimeProduct> kbWorkShopTimeProductList = kWorkShopKbDao.getKbWorkShopTimeProduct();
        kWorkShopKbDao.deleteKbWorkShopTimeProduct(kbWorkShopTimeProductList);
        if (kanbCanConfigInfos.size() > 0) {
            for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
                KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
                String workShopId = kanbanConfig.getAreaId();
                String deptId = kanbanConfig.getDeptId();
                String createUser = kanbanConfig.getCreateUser();
                String kbDataAuth = kanbanConfig.getKbDataAuth();
                List<KbWorkShopTimeProduct> kbWorkShopTimeProducts = kWorkShopKbDao
                        .getKbWorkShopTimeProductByAreaIdAndDataAuth(workShopId, kbDataAuth);
                if (kbWorkShopTimeProducts.size() > 0) {
                    kbWorkShopTimeProducts.forEach(e -> {
                        e.setDataAuth(kbDataAuth);
                        e.setDeptId(deptId);
                        e.setCreateUser(createUser);
                        e.setWorkShopId(workShopId);
                    });
                    kWorkShopKbDao.addKbWorkShopTimeProduct(kbWorkShopTimeProducts);
                }

            }

        }
    }

    @Override
    public void addKbWorkShopQualityTrend() {
        // TODO Auto-generated method stub
        List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
        // 查询
        List<KbWorkShopQualityTrend> kbWorkShopQualityTrendList = kWorkShopKbDao.getKbWorkShopQualityTrend();
        kWorkShopKbDao.deleteKbWorkShopQualityTrend(kbWorkShopQualityTrendList);
        if (kanbCanConfigInfos.size() > 0) {
            for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
                KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
                String workShopId = kanbanConfig.getAreaId();
                String deptId = kanbanConfig.getDeptId();
                String createUser = kanbanConfig.getCreateUser();
                String kbDataAuth = kanbanConfig.getKbDataAuth();
                List<KbWorkShopQualityTrend> kbWorkShopQualityTrends = kWorkShopKbDao
                        .getKbWorkShopQualityTrendByAreaIdAndDataAuth(workShopId, kbDataAuth);
                if (kbWorkShopQualityTrends.size() > 0) {
                    kbWorkShopQualityTrends.forEach(e -> {
                        e.setDataAuth(kbDataAuth);
                        e.setDeptId(deptId);
                        e.setCreateUser(createUser);
                        e.setWorkShopId(workShopId);
                    });
                    kWorkShopKbDao.addKbWorkShopQualityTrend(kbWorkShopQualityTrends);
                }

            }

        }
    }

    @Override
    public void addKbWorkShopProductCompare() {
        // TODO Auto-generated method stub
        List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
        // 查询
        List<KbWorkShopProductCompare> kbWorkShopProductCompareList = kWorkShopKbDao.getKbWorkShopProductCompare();
        kWorkShopKbDao.deleteKbWorkShopProductCompare(kbWorkShopProductCompareList);
        if (kanbCanConfigInfos.size() > 0) {
            for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
                KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
                String workShopId = kanbanConfig.getAreaId();
                String deptId = kanbanConfig.getDeptId();
                String createUser = kanbanConfig.getCreateUser();
                String kbDataAuth = kanbanConfig.getKbDataAuth();
                List<KbWorkShopProductCompare> kbWorkShopProductCompares = kWorkShopKbDao
                        .getKbWorkShopProductCompareByAreaIdAndDataAuth(workShopId, kbDataAuth);


                IWrapper<CoArea> cIWrapper = WrapperBuilder.create(CoArea.class);
                // 增加workShopId的null处理 2024/11/25 lj #39727
                cIWrapper.eq(CoArea::getParentId, Optional.ofNullable(workShopId).orElse("")) 
                        .eq(CoArea::getDataAuth, kbDataAuth);
                List<CoArea> coAreas = daoSupport.queryForBeanList(cIWrapper);
                List<KbWorkShopProductCompare> kbWorkShopProductCompares2 = new ArrayList<KbWorkShopProductCompare>();
                if (coAreas.size() > 0) {
                    for (CoArea coArea : coAreas) {
                        List<BigDecimal> comPareNum = kbWorkShopProductCompares.stream()
                                .filter(item -> StrKit.equals(item.getDataName(), coArea.getAreaName()))
                                .map(item -> item.getDataValue())
                                .collect(Collectors.toList());
                        KbWorkShopProductCompare kbWorkShopProductCompare = new KbWorkShopProductCompare();
                        kbWorkShopProductCompare.setId(IdKit.getSortedID());
                        kbWorkShopProductCompare.setDataAuth(kbDataAuth);
                        kbWorkShopProductCompare.setDeptId(deptId);
                        kbWorkShopProductCompare.setCreateUser(createUser);
                        kbWorkShopProductCompare.setCreateTime(DateKit.currentTime());
                        kbWorkShopProductCompare.setWorkShopId(workShopId);
                        kbWorkShopProductCompare.setDataName(coArea.getAreaName());
                        BigDecimal dataValue = comPareNum.isEmpty() ? new BigDecimal(0) : comPareNum.get(0);
                        kbWorkShopProductCompare.setDataValue(dataValue);
                        kbWorkShopProductCompares2.add(kbWorkShopProductCompare);
                    }
                }
                kWorkShopKbDao.addKbWorkShopProductCompare(kbWorkShopProductCompares2);
            }

        }
    }

    @Override
    public void addKbWorkShopPassRate() {
        // TODO Auto-generated method stub
        List<KanbanConfig> kanbCanConfigInfos = KbCommonUtil.getKanbCanConfigInfo();
        // 查询
        List<KbWorkShopPassRate> kbWorkShopPassRateList = kWorkShopKbDao.getKbWorkShopPassRate();
        kWorkShopKbDao.deleteKbWorkShopPassRate(kbWorkShopPassRateList);
        if (kanbCanConfigInfos.size() > 0) {
            for (int i = 0; i < kanbCanConfigInfos.size(); i++) {
                KanbanConfig kanbanConfig = kanbCanConfigInfos.get(i);
                String workShopId = kanbanConfig.getAreaId();
                String deptId = kanbanConfig.getDeptId();
                String createUser = kanbanConfig.getCreateUser();
                String kbDataAuth = kanbanConfig.getKbDataAuth();

                List<KbWorkShopPassRate> massPassRateWorkShopList2 = new ArrayList<KbWorkShopPassRate>();
                List<Map<String, Object>> massPassRateWorkShopList = kWorkShopKbDao.workShopPassRate(workShopId, kbDataAuth);
                // 2024/08/15 lj #39727 更新计算公式
//				if (massPassRateWorkShopList.size()>0) {
//					List<String> timeNameWorkShops = massPassRateWorkShopList.stream()
//							.map(n -> StrKit.toString(n.get("TIME_NAME"))).distinct()
//							.collect(Collectors.toList());
//
//	 				timeNameWorkShops.stream().forEach(n -> {
//
//	 					//相同时间点下 不同的线体
//						List<String> areaIdLists = massPassRateWorkShopList.stream()
//								.filter(item -> StrKit.equals(StrKit.toString(item.get("TIME_NAME")),n))
//								.map(item -> StrKit.toString(item.get("AREA_ID"))).distinct()
//								.collect(Collectors.toList());
//						List<BigDecimal>  fpyList =new ArrayList<BigDecimal>();
//						areaIdLists.stream().forEach(m ->{
//							List<Map<String, Object>> massLineList = massPassRateWorkShopList.stream()
//									.filter(k -> StrKit.equals(StrKit.toString(k.get("TIME_NAME")),n))
//									.filter(k -> StrKit.equals(StrKit.toString(k.get("AREA_ID")),m))
//									.collect(Collectors.toList());
//
//							 BigDecimal fypRate = massLineList.stream()
//							    		.map(item-> new BigDecimal(StrKit.toString(item.get("FYP_RATE"))))
//							    		.reduce(BigDecimal.ONE, BigDecimal::multiply)
//							    		.multiply(new BigDecimal(100))
//							    		.setScale(2, RoundingMode.HALF_UP);
//							 fpyList.add(fypRate);
//
//						});
//						BigDecimal fyp = fpyList.stream()
//							    .reduce(BigDecimal.ZERO, BigDecimal::add) // 将所有元素加起来
//							    .divide(BigDecimal.valueOf(fpyList.size()), 2, RoundingMode.HALF_UP);
//						fpyList.clear();
//
//						KbWorkShopPassRate kbWorkShopPassRate=new KbWorkShopPassRate();
//						kbWorkShopPassRate.setId(IdKit.fastSimpleUUID());
//						kbWorkShopPassRate.setWorkShopId(workShopId);
//						kbWorkShopPassRate.setCreateTime(DateKit.currentTime());
//						kbWorkShopPassRate.setCreateUser(createUser);
//						kbWorkShopPassRate.setDeptId(deptId);
//						kbWorkShopPassRate.setDataAuth(kbDataAuth);
//						kbWorkShopPassRate.setDataName(n);
//						kbWorkShopPassRate.setDataValue(fyp);
//						massPassRateWorkShopList2.add(kbWorkShopPassRate);
//					});

//				}
                if (ObjectKit.isNotNull(massPassRateWorkShopList) && !massPassRateWorkShopList.isEmpty()) {
                    massPassRateWorkShopList.forEach(massPassRateWorkShop -> {
                        KbWorkShopPassRate kbWorkShopPassRate = new KbWorkShopPassRate();
                        kbWorkShopPassRate.setId(IdKit.fastSimpleUUID());
                        kbWorkShopPassRate.setWorkShopId(workShopId);
                        kbWorkShopPassRate.setCreateTime(DateKit.currentTime());
                        kbWorkShopPassRate.setCreateUser(createUser);
                        kbWorkShopPassRate.setDeptId(deptId);
                        kbWorkShopPassRate.setDataAuth(kbDataAuth);
                        kbWorkShopPassRate.setDataName(String.valueOf(massPassRateWorkShop.get("TIME_NAME")));
                        BigDecimal fypRate = Optional.ofNullable(massPassRateWorkShop.get("FYP_RATE"))
                                .map(b -> new BigDecimal(String.valueOf(massPassRateWorkShop.get("FYP_RATE"))))
                                .orElse(BigDecimal.ZERO);
                        kbWorkShopPassRate.setDataValue(fypRate);
                        massPassRateWorkShopList2.add(kbWorkShopPassRate);
                    });
                }
                kWorkShopKbDao.addKbWorkShopPassRate(massPassRateWorkShopList2);
            }

        }
    }


    /**
     * 计算延时
     *
     * @param areaSn
     * @param dataAuth
     * @param delay
     * @param moNumber
     * @return
     */
    public BigDecimal getAreaRestCountTime(String areaSn, String dataAuth, String delay, String moNumber) {
        // TODO Auto-generated method stub
        // 找出制令单的数据
//		if(StrKit.equals("TLGD0522-03001", moNumber)) {

        IWrapper<CoArea> cIWrapper = WrapperBuilder.create(CoArea.class);
        cIWrapper.eq(CoArea::getAreaSn, areaSn).eq(CoArea::getDataAuth, dataAuth);
        CoArea coArea = daoSupport.queryForBean(cIWrapper);
        String areaId = coArea.getId();
        if (coArea != null) {
            IWrapper<PmMoBase> pmIWrapper = WrapperBuilder.create(PmMoBase.class);
            pmIWrapper.eq(PmMoBase::getDataAuth, dataAuth).eq(PmMoBase::getMoNumber, moNumber);
            PmMoBase pmMoBase = daoSupport.queryForBean(pmIWrapper);
            if (pmMoBase != null) {
                Date planStartTime = pmMoBase.getPlanStartTime();
                Date planEndTime = null;
                //开立状态的制令单  预计完成时间取系统时间
                if (StrKit.equals(pmMoBase.getStatus(), "1")) {
                    planEndTime = DateKit.currentTime();
                } else {
                    planEndTime = pmMoBase.getActualStartTime();
                }
                BigDecimal sumRestHourBig = new BigDecimal(0);
                SimpleDateFormat sdf3 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                if (planStartTime != null && planEndTime != null) {
                    String planStartTimeStr1 = sdf3.format(planStartTime);
                    String planEndTimeStr1 = sdf3.format(planEndTime);
                    Map<String, String> dutyMap = new HashMap<String, String>();
                    dutyMap.put("dutyStartTime", planStartTimeStr1);
                    dutyMap.put("dutyEndTime", planEndTimeStr1);
                    //计算休息时间
                    List<Map<String, Object>> mesgListMap = getMesgListMap(areaSn, planStartTime, planEndTime, areaId);
                    double sumRestHour = CalendarRestTimeUtil.calculateTotalWorkHours(dutyMap, mesgListMap);
                    sumRestHourBig = new BigDecimal(sumRestHour);
                }
                return sumRestHourBig;
            }
        }
        return new BigDecimal(0);
    }

    /**
     * 计算休息时间
     *
     * @param areaSn
     * @param planStartTime
     * @param planEndTime
     * @param areaId
     * @return
     */
    public List<Map<String, Object>> getMesgListMap(String areaSn, Date planStartTime, Date planEndTime, String areaId) {
        List<Map<String, Object>> mergeList = new ArrayList<Map<String, Object>>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat sdf2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        IWrapper<Calendar> cIWrapper2 = WrapperBuilder.create(Calendar.class);
        cIWrapper2.eq(Calendar::getAreaSn, areaSn).lte(Calendar::getStartDate, planStartTime)
                .gte(Calendar::getEndDate, planEndTime);
        Calendar calendar = daoSupport.queryForBean(cIWrapper2);

        CoArea coArea2 = null;
        // 找不到向上找车间的工厂日历
        if (calendar == null) {
            coArea2 = daoSupport.find(areaId, CoArea.class);
            if (coArea2 != null) {
                IWrapper<Calendar> cIWrapper3 = WrapperBuilder.create(Calendar.class);
                cIWrapper3.eq(Calendar::getAreaSn, coArea2.getParentSn())
                        .lte(Calendar::getStartDate, planStartTime).gte(Calendar::getEndDate, planEndTime);
                calendar = daoSupport.queryForBean(cIWrapper3);
                if (calendar == null) {
                    return mergeList;
                }
            }

        }
        // 工厂日历的主表ID
        String calendarId = calendar.getId();
        IWrapper<CalendarWorkTime> cIWrapper3 = WrapperBuilder.create(CalendarWorkTime.class);
        cIWrapper3.eq(CalendarWorkTime::getCalendarId, calendarId);
        List<CalendarWorkTime> calendarWorkTimes = daoSupport.queryForBeanList(cIWrapper3);
        if (calendarWorkTimes.size() > 0) {
            List<String> workLists = calendarWorkTimes.stream().map(item -> StrKit.toString(item.getId()))
                    .collect(Collectors.toList());
            String planStartTimeStr = sdf.format(planStartTime);
            String planEndTimeStr = sdf.format(planEndTime);

            List<Map<String, Object>> timeList = new ArrayList<>();
            List<String> dateRange = CalendarRestTimeUtil.getDateRange(planStartTimeStr, planEndTimeStr);

            // 找出所有休息时间
            IWrapper<CalendarRestTime> wrapper = WrapperBuilder.create(CalendarRestTime.class);
            wrapper.in(CalendarRestTime::getWorkId, workLists);
            List<CalendarRestTime> calendarRestTimes = daoSupport.queryForBeanList(wrapper);

            // 找出工作时间最大值和最小值
            CalendarWorkTime workTimeBeginCal = Collections.min(calendarWorkTimes,
                    (c1, c2) -> c1.getWorkBegin().compareTo(c2.getWorkBegin()));
            CalendarWorkTime workTimeEndCal = Collections.max(calendarWorkTimes,
                    (c1, c2) -> c1.getWorkEnd().compareTo(c2.getWorkEnd()));
            Date workBeginDate = workTimeBeginCal.getWorkBegin();
            Date workEndDate = workTimeEndCal.getWorkEnd();

            List<Map<String, Object>> workTimeList = new ArrayList<Map<String, Object>>();
            String workBeginTimeStr = timeFormat.format(workBeginDate);
            String workEndTimeStr = timeFormat.format(workEndDate);
            //处理有间隔的休息时间
            if (calendarWorkTimes.size() > 0) {
                List<Map<String, Object>> workList = new ArrayList<Map<String, Object>>();
                for (CalendarWorkTime calendarWorkTime : calendarWorkTimes) {
                    Map<String, Object> timeMap1 = new HashMap<>();
                    timeMap1.put("startTime", timeFormat.format(calendarWorkTime.getWorkBegin()));
                    timeMap1.put("endTime", timeFormat.format(calendarWorkTime.getWorkEnd()));
                    workList.add(timeMap1);
                }
                Collections.sort(workList, Comparator.comparing(m -> StrKit.toString(m.get("startTime"))));
                if (workList.size() > 1) {
                    for (int i = 0; i < workList.size(); i++) {
                        if (workList.size() - 1 != i) {
                            String endTime = StrKit.toString(workList.get(i).get("endTime"));
                            String startTimeNext = StrKit.toString(workList.get(i + 1).get("startTime"));
                            if (!StrKit.equals(endTime, startTimeNext)) {
                                Map<String, Object> workFaultMap = new HashMap<>();
                                workFaultMap.put("startTime", endTime);
                                workFaultMap.put("endTime", startTimeNext);
                                workTimeList.add(workFaultMap);
                            }
                        }
                    }
                }
            }
            if (StrKit.isNotBlank(workBeginTimeStr)) {
                Map<String, Object> workBeginTimeMap = new HashMap<>();
                workBeginTimeMap.put("startTime", "00:00:00");
                workBeginTimeMap.put("endTime", workBeginTimeStr);
                workTimeList.add(workBeginTimeMap);
            }
            if (StrKit.isNotBlank(workEndTimeStr)) {
                Map<String, Object> workEndTimeMap = new HashMap<>();
                workEndTimeMap.put("startTime", workEndTimeStr);
                workEndTimeMap.put("endTime", "23:59:59");
                workTimeList.add(workEndTimeMap);
            }
            // 处理休息时间
            for (CalendarRestTime restTime : calendarRestTimes) {
                Map<String, Object> timeMap = new HashMap<>();
                timeMap.put("startTime", timeFormat.format(restTime.getRestBegin()));
                timeMap.put("endTime", timeFormat.format(restTime.getRestEnd()));
                timeList.add(timeMap);
            }
            List<Map<String, Object>> strList = new ArrayList<Map<String, Object>>();
            if (dateRange.size() > 0) {
                for (String date : dateRange) {
                    if (timeList.size() > 0) {
                        List<Map<String, Object>> generateRestTimeList = CalendarRestTimeUtil
                                .generateRestTimeList(date, timeList);
                        strList.addAll(generateRestTimeList);
                    }
                    if (workTimeList.size() > 0) {
                        List<Map<String, Object>> generateRestTimeList2 = CalendarRestTimeUtil
                                .generateRestTimeList(date, workTimeList);
                        strList.addAll(generateRestTimeList2);
                    }
                }
            }
            // 停线时间分两种 timeType 1是指定范围的 2 是指定周期的
            IWrapper<CoCalendarStopTime> wrapper2 = WrapperBuilder.create(CoCalendarStopTime.class);
            wrapper2.eq(CoCalendarStopTime::getAreaSn, areaSn).eq(CoCalendarStopTime::getAreaSn, areaSn);
            List<CoCalendarStopTime> calendarStopTimes = daoSupport.queryForBeanList(wrapper2);

            if (calendarStopTimes.size() == 0) {
                coArea2 = daoSupport.find(areaId, CoArea.class);
                IWrapper<CoCalendarStopTime> wrapper3 = WrapperBuilder.create(CoCalendarStopTime.class);
                wrapper3.eq(CoCalendarStopTime::getAreaSn, coArea2.getParentSn());
                calendarStopTimes = daoSupport.queryForBeanList(wrapper3);
            }
            // 处理 按范围 停线时间
            List<CoCalendarStopTime> calendarStopTimes2 = calendarStopTimes.stream()
                    .filter(n -> StrKit.equals(n.getTimeType(), "1")).collect(Collectors.toList());
            if (calendarStopTimes2.size() > 0) {
                List<Map<String, Object>> stopList = calendarStopTimes2.stream().map(item -> {
                    Map<String, Object> timeMap = new HashMap<>();
                    timeMap.put("restStartTime", sdf2.format(item.getStartTime()));
                    timeMap.put("restEndTime", sdf2.format(item.getEndTime()));
                    return timeMap;
                }).collect(Collectors.toList());
                strList.addAll(stopList);

            }
            //处理按周 停线时间
            List<CoCalendarStopTime> calendarStopTimes3 = calendarStopTimes.stream()
                    .filter(n -> StrKit.equals(n.getTimeType(), "2")).collect(Collectors.toList());
            if (calendarStopTimes3.size() > 0) {
                List<String> timeTypeList = getTimeTypeList(calendarStopTimes3, planStartTimeStr, planEndTimeStr);
                List<Map<String, Object>> weekList = new ArrayList<Map<String, Object>>();
                Map<String, Object> timeMap = new HashMap<>();
                timeMap.put("startTime", "00:00:00");
                timeMap.put("endTime", "23:59:59");
                weekList.add(timeMap);
                for (String date : timeTypeList) {
                    List<Map<String, Object>> generateRestTimeList = CalendarRestTimeUtil
                            .generateRestTimeList(date, weekList);
                    strList.addAll(generateRestTimeList);
                }

            }
            mergeList = CalendarRestTimeUtil.mergeOverlapping(strList);
            return mergeList;
        }
        return mergeList;
    }

    /**
     * 计算出 指定周几的所有天数
     *
     * @param calendarStopTimes
     * @param startDate
     * @param endDate
     * @return
     */
    public List<String> getTimeTypeList(List<CoCalendarStopTime> calendarStopTimes, String startDate, String endDate) {
        List<String> list = new ArrayList<String>();
        calendarStopTimes.stream().forEach(item -> {
            String weekDay = item.getWeekDay();
            DayOfWeek dayOfWeek = null;
            switch (weekDay) {
                case "1":
                    dayOfWeek = DayOfWeek.MONDAY;
                    break;
                case "2":
                    dayOfWeek = DayOfWeek.TUESDAY;
                    break;
                case "3":
                    dayOfWeek = DayOfWeek.WEDNESDAY;
                    break;
                case "4":
                    dayOfWeek = DayOfWeek.THURSDAY;
                    break;
                case "5":
                    dayOfWeek = DayOfWeek.FRIDAY;
                    break;
                case "6":
                    dayOfWeek = DayOfWeek.SATURDAY;
                    break;
                case "7":
                    dayOfWeek = DayOfWeek.SUNDAY;
                    break;
                default:
                    // 可选：处理无效的星期几字符串
                    break;
            }
            List<String> mondaysInDateRange = CalendarRestTimeUtil.getMondaysInDateRange(startDate, endDate, dayOfWeek);
            list.addAll(mondaysInDateRange);
        });
        return list;
    }

    /**
     * 计算车间的PPM
     *
     * @param ppmList
     * @return
     */
    public BigDecimal getWorkShopPpmValue(List<Map<String, Object>> ppmList) {
        List<String> areaIds = ppmList.stream()
                .map(n -> StrKit.toString(n.get("AREA_ID"))).distinct()
                .collect(Collectors.toList());
        if (areaIds.size() > 0) {
            List<BigDecimal> areaIdPpms = new ArrayList<BigDecimal>();
            areaIds.forEach(n -> {
                List<String> moNumbers = ppmList.stream()
                        .filter(item -> StrKit.equals(StrKit.toString(item.get("AREA_ID")), n))
                        .map(item -> StrKit.toString(item.get("MO_NUMBER"))).distinct()
                        .collect(Collectors.toList());

                if (moNumbers.size() > 0) {
                    List<BigDecimal> moNumberPpms = new ArrayList<BigDecimal>();
                    moNumbers.stream().forEach(m -> {
                        List<Map<String, Object>> numberPpms = ppmList.stream()
                                .filter(k -> StrKit.equals(StrKit.toString(k.get("AREA_ID")), n))
                                .filter(k -> StrKit.equals(StrKit.toString(k.get("MO_NUMBER")), m))
                                .collect(Collectors.toList());
                        BigDecimal moNumberPpm = numberPpms.stream()
                                .map(k -> new BigDecimal(StrKit.toString(k.get("PPM"))))
                                .reduce(BigDecimal.ONE, BigDecimal::multiply)
                                .divide(BigDecimal.valueOf(moNumbers.size()), 8, RoundingMode.HALF_UP);
                        moNumberPpms.add(moNumberPpm);
                    });

                    BigDecimal areaIdPpm = moNumberPpms.stream()
                            .reduce(BigDecimal.ZERO, BigDecimal::add)
                            .divide(BigDecimal.valueOf(areaIds.size()), 8, RoundingMode.HALF_UP);
                    moNumberPpms.clear();
                    areaIdPpms.add(areaIdPpm);
                }
            });
            BigDecimal ppm = areaIdPpms.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                    .setScale(0, RoundingMode.HALF_UP);
            areaIdPpms.clear();
            return ppm;
        }
        return new BigDecimal(0);
    }

}
