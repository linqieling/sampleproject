package moredev.devicemanagementsystem.equipmentmaintenance.devicekeepitem.web.controller;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.more.fw.api.common.AppToolService;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.configinfo.deviceconfiguration.deviceinfo.model.entity.CoDevice;
import moredev.devicemanagementsystem.equipmentmaintenance.devicekeepitem.dao.TypeItemDao;
import moredev.devicemanagementsystem.equipmentmaintenance.devicekeepitem.model.entity.CoDeviceItemVo;
import moredev.devicemanagementsystem.equipmentmaintenance.model.entity.CoDeviceItem;

@SuppressWarnings("AlibabaClassMustHaveAuthor")
@RestController
@RequestMapping("/webmvc/api/devicekeepitem")
public class TypeItemController {
 
    private Logger log = LoggerFactory.getLogger(this.getClass());

    @PutMapping("/doSaveCoDeviceItem")
    @ResponseBody
    public Object doSaveCoDeviceItem(@RequestBody CoDeviceItemVo vo) {
        // 数据库事务
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        AppToolService appToolService = ServiceFacade.getAppToolService();
        try {
            transactionStatus = transactionManager.getTransaction();
            String dataAuth = userPrincipal.getDataAuth();
            String stype = vo.getStype();
            TypeItemDao.delCoDeviceItemByType(stype, dataAuth);

            List<CoDevice> allDeviceIdByType = TypeItemDao.getAllDeviceIdByType(stype, dataAuth);
            List<CoDeviceItem> addCoDeviceItemList = new ArrayList<>();
 
//			List<CoDeviceItem> coDeviceItemsZero = vo.getDetailListZero();
//			for (CoDeviceItem coDeviceItem : coDeviceItemsZero) {
//				if (coDeviceItem.getCdiItemClass() == null || coDeviceItem.getCdiItemClass() == "") {
//					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//							ServiceFacade.getMessageSource().getProText("值域不允许为空","default_module"));
//				}
//				if (coDeviceItem.getCdiItemDes() == null || coDeviceItem.getCdiItemDes() == "") {
//					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//							ServiceFacade.getMessageSource().getProText("项目描述不允许为空","default_module"));
//				}
//				if (coDeviceItem.getCdiPlanTime() == null || coDeviceItem.getCdiPlanTime() == "") {
//					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//							ServiceFacade.getMessageSource().getProText("计划工时不允许为空","default_module"));
//				}
//				coDeviceItem.setCdiItemType("0");
//			}
//			TypeItemDao.addCoDeviceItemByType(coDeviceItemsZero);

            List<CoDeviceItem> coDeviceItemsOne = vo.getDetailListOne();
            for (CoDeviceItem coDeviceItem : coDeviceItemsOne) {
                if (coDeviceItem.getCdiItemDes() == null || coDeviceItem.getCdiItemDes() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("项目描述不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiPlanTime() == null || coDeviceItem.getCdiPlanTime() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("计划工时不允许为空", "default_module"));
                }
              /*  if (coDeviceItem.getCdiCycleType() == null || coDeviceItem.getCdiCycleType() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("周期类型不允许为空", "default_module"));
                }*/
                if (coDeviceItem.getCdiItemClass() == null || coDeviceItem.getCdiItemClass() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("值域不允许为空", "default_module"));
                }
                coDeviceItem.setCdiItemType("1");
            }
            addCoDeviceItemList.addAll(coDeviceItemsOne);
//			TypeItemDao.addCoDeviceItemByType(coDeviceItemsOne);

            List<CoDeviceItem> coDeviceItemsTwo = vo.getDetailListTwo();
            for (CoDeviceItem coDeviceItem : coDeviceItemsTwo) {
                if (coDeviceItem.getCdiItemDes() == null || coDeviceItem.getCdiItemDes() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("项目描述不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiPlanTime() == null || coDeviceItem.getCdiPlanTime() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("计划工时不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiCycleType() == null || coDeviceItem.getCdiCycleType() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("周期类型不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiItemClass() == null || coDeviceItem.getCdiItemClass() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("值域不允许为空", "default_module"));
                }
                coDeviceItem.setCdiItemType("2");
            }
            addCoDeviceItemList.addAll(coDeviceItemsTwo);
//			TypeItemDao.addCoDeviceItemByType(coDeviceItemsTwo);

            List<CoDeviceItem> coDeviceItemsThree = vo.getDetailListThree();
            for (CoDeviceItem coDeviceItem : coDeviceItemsThree) {
                if (coDeviceItem.getCdiItemDes() == null || coDeviceItem.getCdiItemDes() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("项目描述不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiPlanTime() == null || coDeviceItem.getCdiPlanTime() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("计划工时不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiCycleType() == null || coDeviceItem.getCdiCycleType() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("周期类型不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiItemClass() == null || coDeviceItem.getCdiItemClass() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("值域不允许为空", "default_module"));
                }
                coDeviceItem.setCdiItemType("3");
            }
            addCoDeviceItemList.addAll(coDeviceItemsThree);
//			TypeItemDao.addCoDeviceItemByType(coDeviceItemsThree);

//			List<CoDeviceItem> coDeviceItemsFour = vo.getDetailListFour();
//			for (CoDeviceItem coDeviceItem : coDeviceItemsFour) {
//				if (coDeviceItem.getCdiItemDes() == null || coDeviceItem.getCdiItemDes() == "") {
//					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//							ServiceFacade.getMessageSource().getProText("项目描述不允许为空","default_module"));
//				}
//				if (coDeviceItem.getCdiPlanTime() == null || coDeviceItem.getCdiPlanTime() == "") {
//					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//							ServiceFacade.getMessageSource().getProText("计划工时不允许为空","default_module"));
//				}
//				if (coDeviceItem.getCdiCycleType() == null || coDeviceItem.getCdiCycleType() == "") {
//					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//							ServiceFacade.getMessageSource().getProText("周期类型不允许为空","default_module"));
//				}
//				if (coDeviceItem.getCdiItemClass() == null || coDeviceItem.getCdiItemClass() == "") {
//					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
//							ServiceFacade.getMessageSource().getProText("值域不允许为空","default_module"));
//				}
//				coDeviceItem.setCdiItemType("4");
//			}
//			TypeItemDao.addCoDeviceItemByType(coDeviceItemsFour);

            List<CoDeviceItem> coDeviceItemsFive = vo.getDetailListFive();
            for (CoDeviceItem coDeviceItem : coDeviceItemsFive) {
                if (coDeviceItem.getCdiItemDes() == null || coDeviceItem.getCdiItemDes() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("项目描述不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiPlanTime() == null || coDeviceItem.getCdiPlanTime() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("计划工时不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiCycleType() == null || coDeviceItem.getCdiCycleType() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("周期类型不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiItemClass() == null || coDeviceItem.getCdiItemClass() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("值域不允许为空", "default_module"));
                }
                coDeviceItem.setCdiItemType("5");
            }
            addCoDeviceItemList.addAll(coDeviceItemsFive);
//			TypeItemDao.addCoDeviceItemByType(coDeviceItemsFive);

            ArrayList<Object[]> objectList = new ArrayList<>();
            String deptId = userPrincipal.getDeptId();
            String userId = userPrincipal.getUserId();
            Date date = new Date();
            //for循环,给该类型的所有设备存入
            for (CoDevice coDevice : allDeviceIdByType) {
                List<CoDeviceItem> coDeviceItems = new ArrayList<>();
                coDeviceItems= addCoDeviceItemList;
                for (CoDeviceItem coDeviceItem : coDeviceItems) {
                    Object[] objectItem = getCoDeviceItemObject(dataAuth, deptId, userId, date, coDevice.getId(), coDeviceItem);
                    objectList.add(objectItem);
                }
            }
            if (CollKit.isNotEmpty(objectList)) {
            	TypeItemDao.insertBatchCoDeviceItem(objectList);
			}
            

            // 事务提交
            transactionManager.commit(transactionStatus);
        } catch (Exception e) {
            // 事务回滚
            transactionManager.rollback(transactionStatus);
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    e.getMessage());
        }
        return Result.success(ServiceFacade.getMessageSource().getPlatText("保存成功"));
    }

    private Object[] getCoDeviceItemObject(String dataAuth, String deptId, String userId, Date date, String deviceId, CoDeviceItem coDeviceItem) {
        Object[] objectItem = new Object[]{null == coDeviceItem.getId()? IdKit.simpleUUID(): coDeviceItem.getId(), deptId, userId, date, dataAuth,
                coDeviceItem.getCdiActualValue(), coDeviceItem.getCdiCycle(), coDeviceItem.getCdiCycleType(),
                coDeviceItem.getCdiDevicepart(), coDeviceItem.getCdiDeviceType(), coDeviceItem.getCdiItemClass(),
                coDeviceItem.getCdiItemCode(), coDeviceItem.getCdiItemDes(), coDeviceItem.getCdiItemMaxvalue(), coDeviceItem.getCdiItemMethod(),
                coDeviceItem.getCdiItemMinvalue(), coDeviceItem.getCdiItemName(), coDeviceItem.getCdiItemType(), coDeviceItem.getCdiItemUnit(),
                coDeviceItem.getCdiMemo(), coDeviceItem.getCdiNumber(), coDeviceItem.getCdiPlanTime(), 0, deviceId};
        return objectItem;
    }

    
    @PutMapping("/doUpdataCoDeviceItem")
    @ResponseBody
    public Object doUpdataCoDeviceItem(@RequestBody CoDeviceItemVo vo) {
        // 数据库事务
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        try {
            transactionStatus = transactionManager.getTransaction();
            String dataAuth = userPrincipal.getDataAuth();
            String stype = vo.getStype();
            String deviceId = vo.getDeviceId();
            TypeItemDao.delCoDeviceItemByDeviceId(deviceId, dataAuth);
            List<CoDeviceItem> addCoDeviceItemList = new ArrayList<>();
            List<CoDeviceItem> updateCoDeviceItemList = new ArrayList<>();
           
            List<CoDeviceItem> coDeviceItemsOne = vo.getDetailListOne();
            for (CoDeviceItem coDeviceItem : coDeviceItemsOne) {
                if (coDeviceItem.getCdiItemDes() == null || coDeviceItem.getCdiItemDes() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("项目描述不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiPlanTime() == null || coDeviceItem.getCdiPlanTime() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("计划工时不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiCycleType() == null || coDeviceItem.getCdiCycleType() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("周期类型不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiItemClass() == null || coDeviceItem.getCdiItemClass() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("值域不允许为空", "default_module"));
                }
                coDeviceItem.setCdiItemType("1");
                coDeviceItem.setCdiDeviceId(deviceId);
            }
            addCoDeviceItemList.addAll(coDeviceItemsOne);

            List<CoDeviceItem> coDeviceItemsTwo = vo.getDetailListTwo();
            for (CoDeviceItem coDeviceItem : coDeviceItemsTwo) {
                if (coDeviceItem.getCdiItemDes() == null || coDeviceItem.getCdiItemDes() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("项目描述不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiPlanTime() == null || coDeviceItem.getCdiPlanTime() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("计划工时不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiCycleType() == null || coDeviceItem.getCdiCycleType() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("周期类型不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiItemClass() == null || coDeviceItem.getCdiItemClass() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("值域不允许为空", "default_module"));
                }
                coDeviceItem.setCdiItemType("2");
                coDeviceItem.setCdiDeviceId(deviceId);
            }
            addCoDeviceItemList.addAll(coDeviceItemsTwo);

            List<CoDeviceItem> coDeviceItemsThree = vo.getDetailListThree();
            for (CoDeviceItem coDeviceItem : coDeviceItemsThree) {
                if (coDeviceItem.getCdiItemDes() == null || coDeviceItem.getCdiItemDes() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("项目描述不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiPlanTime() == null || coDeviceItem.getCdiPlanTime() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("计划工时不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiCycleType() == null || coDeviceItem.getCdiCycleType() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("周期类型不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiItemClass() == null || coDeviceItem.getCdiItemClass() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("值域不允许为空", "default_module"));
                }
                coDeviceItem.setCdiItemType("3");
                coDeviceItem.setCdiDeviceId(deviceId);
            }
            addCoDeviceItemList.addAll(coDeviceItemsThree);

            List<CoDeviceItem> coDeviceItemsFive = vo.getDetailListFive();
            for (CoDeviceItem coDeviceItem : coDeviceItemsFive) {
                if (coDeviceItem.getCdiItemDes() == null || coDeviceItem.getCdiItemDes() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("项目描述不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiPlanTime() == null || coDeviceItem.getCdiPlanTime() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("计划工时不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiCycleType() == null || coDeviceItem.getCdiCycleType() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("周期类型不允许为空", "default_module"));
                }
                if (coDeviceItem.getCdiItemClass() == null || coDeviceItem.getCdiItemClass() == "") {
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                            ServiceFacade.getMessageSource().getProText("值域不允许为空", "default_module"));
                }
                coDeviceItem.setCdiItemType("5");
                coDeviceItem.setCdiDeviceId(deviceId);
            }
            addCoDeviceItemList.addAll(coDeviceItemsFive);

            TypeItemDao.updateCoDeviceItemList(updateCoDeviceItemList);

            ArrayList<Object[]> objectList = new ArrayList<>();
            String deptId = userPrincipal.getDeptId();
            String userId = userPrincipal.getUserId();
            Date date = new Date();
            for (CoDeviceItem coDeviceItem : addCoDeviceItemList) {
                Object[] objectItem = getCoDeviceItemObject(dataAuth, deptId, userId, date, deviceId, coDeviceItem);
                objectList.add(objectItem);
            }

            TypeItemDao.insertBatchCoDeviceItem(objectList);
 
            // 事务提交
            transactionManager.commit(transactionStatus);
        } catch (Exception e) {
            // 事务回滚
            transactionManager.rollback(transactionStatus);
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                    e.getMessage());
        }
        return Result.success(ServiceFacade.getMessageSource().getPlatText("保存成功"));
    }

    @GetMapping("/getCoDeviceItemByTypeZero/{type}")
    @ResponseBody
    public List<CoDeviceItem> getCoDeviceItemByTypeZero(@PathVariable("type") String type) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        List<CoDeviceItem> coDeviceItems = TypeItemDao.queryCoDeviceItemByTypeZero(type, dataAuth);
        return coDeviceItems;
    }

    @GetMapping("/getCoDeviceItemByTypeOne/{type}")
    @ResponseBody
    public List<CoDeviceItem> getCoDeviceItemByTypeOne(@PathVariable("type") String type) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        List<CoDeviceItem> coDeviceItems = TypeItemDao.queryCoDeviceItemByTypeOne(type, dataAuth);
        return coDeviceItems;
    }

    @GetMapping("/getCoDeviceItemByTypeTwo/{type}")
    @ResponseBody
    public List<CoDeviceItem> getCoDeviceItemByTypeTwo(@PathVariable("type") String type) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        List<CoDeviceItem> coDeviceItems = TypeItemDao.queryCoDeviceItemByTypeTwo(type, dataAuth);
        return coDeviceItems;
    }

    @GetMapping("/getCoDeviceItemByTypeThree/{type}")
    @ResponseBody
    public List<CoDeviceItem> getCoDeviceItemByTypeThree(@PathVariable("type") String type) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        List<CoDeviceItem> coDeviceItems = TypeItemDao.queryCoDeviceItemByTypeThree(type, dataAuth);
        return coDeviceItems;
    }

    @GetMapping("/getCoDeviceItemByTypeFour/{type}")
    @ResponseBody
    public List<CoDeviceItem> getCoDeviceItemByTypeFour(@PathVariable("type") String type) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        List<CoDeviceItem> coDeviceItems = TypeItemDao.queryCoDeviceItemByTypeFour(type, dataAuth);
        return coDeviceItems;
    }

    @GetMapping("/getCoDeviceItemByTypeFive/{type}")
    @ResponseBody
    public List<CoDeviceItem> getCoDeviceItemByTypeFive(@PathVariable("type") String type) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        List<CoDeviceItem> coDeviceItems = TypeItemDao.queryCoDeviceItemByTypeFive(type, dataAuth);
        return coDeviceItems;
    }

    @GetMapping("/getCoDeviceItemByDeviceId/{deviceId}")
    @ResponseBody
    public CoDeviceItemVo getCoDeviceItemByDeviceId(@PathVariable("deviceId") String deviceId) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        CoDeviceItemVo coDeviceItemVo = TypeItemDao.queryCoDeviceItemByDeviceId(deviceId, dataAuth);
        return coDeviceItemVo;
    }
}
