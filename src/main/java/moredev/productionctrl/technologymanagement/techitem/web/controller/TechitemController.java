package moredev.productionctrl.technologymanagement.techitem.web.controller;

import com.alibaba.fastjson.JSON;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.CollKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.productionctrl.technologymanagement.techitem.dao.TechitemDao;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItem;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItemForm;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItemSub;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CotechItemVo;
import moredev.productionctrl.technologymanagement.techitem.service.TechItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/webmvc/api/techitem")
public class TechitemController {
    private static final Logger LOGGER = LoggerFactory.getLogger(TechitemController.class);
    @Autowired
    TechItemService techItemService;

    @PostMapping("/isExistModelCodeId")
    @ResponseBody
    public Boolean isExistModelCodeId(@RequestBody Map<String, Object> map) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        List<String> modelCodeIds = (List<String>) map.get("modelCodeId");
        String modelCodeId = modelCodeIds.get(0);
        Boolean flag = TechitemDao.isExistModelCodeId(modelCodeId, dataAuth);
        return flag;
    }

    @PostMapping("/isExistModelCodeIdEdit")
    @ResponseBody
    public Boolean isExistModelCodeIdEdit(@RequestBody Map<String, Object> map) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        List<String> modelCodeIds = (List<String>) map.get("modelCodeId");
        String id = (String) map.get("id");
        String modelCodeId = modelCodeIds.get(0);
        Boolean flag = TechitemDao.isExistModelCodeIdEdit(modelCodeId, dataAuth, id);
        return flag;
    }

    @PostMapping("/updateDefaultModelCodeId")
    @ResponseBody
    public Object updateDefaultModelCodeId(@RequestBody Map<String, Object> map) {
        // 数据库事务
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;
        // 权限
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        // 更新
        try {
            transactionStatus = transactionManager.getTransaction();
            String dataAuth = userPrincipal.getDataAuth();
            List<String> modelCodeIds = (List<String>) map.get("modelCodeId");
            String modelCodeId = modelCodeIds.get(0);
            TechitemDao.updateDefaultModelCodeId(modelCodeId, dataAuth);
            transactionManager.commit(transactionStatus);
            // 事务提交
        } catch (Exception e) {
            // 事务回滚
            transactionManager.rollback(transactionStatus);
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
        }
        return Result.success(ServiceFacade.getMessageSource().getProText("更换成功", "default_module"));
    }

    @Transactional(rollbackFor = Throwable.class)
    @PostMapping("/addproduction")
    public Object addproduction(@RequestBody Map<String, Object> productionMap) {

        // 权限
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        // 添加
        String modelCodeId = (String) productionMap.get("modelCodeId");
        String productStep = (String) productionMap.get("productStep");
        String memo = (String) productionMap.get("memo");
        String type = (String) productionMap.get("type");
        List coTechItemSubForms = (List) productionMap.get("coTechItemSub");
        String jsonString = JSON.toJSONString(coTechItemSubForms);
        List<CoTechItemForm> rCoTechItemForms = JSON.parseArray(jsonString, CoTechItemForm.class);

        List<CoTechItem> coTechItemList = new ArrayList<CoTechItem>();
        List<CoTechItemSub> coTechItemSubList = new ArrayList<CoTechItemSub>();
//        techItemService.deleteAllModelCodeId(modelCodeId);
        HashMap<String, String> hashMap = new HashMap<String, String>();
        Set<String> productSideSet = new HashSet<>();
        Set<String> groupIdSet = new HashSet<>();
        if (!rCoTechItemForms.isEmpty()) {
            rCoTechItemForms.forEach((i) -> {
                String key = "1".equals(productStep) ? i.getGroupId() + "-" + i.getProductSide() : i.getGroupId();
                if (!hashMap.containsKey(key)) {
                    CoTechItem coTechItem = new CoTechItem();
                    String fastUUID = IdKit.fastSimpleUUID();
                    coTechItem.setId(fastUUID);
                    coTechItem.setModelCodeId(modelCodeId);
                    coTechItem.setProductStep(productStep);
                    coTechItem.setMemo(memo);
                    coTechItem.setDataAuth(dataAuth);
                    coTechItem.setGroupId(i.getGroupId());
                    coTechItem.setProductSide(i.getProductSide());
                    coTechItemList.add(coTechItem);
                    hashMap.put(key, fastUUID);
                    productSideSet.add(i.getProductSide());
                    groupIdSet.add(i.getGroupId());
                }

                CoTechItemSub coTechItemSub = new CoTechItemSub();

                coTechItemSub.setTiId(hashMap.get(key));
                if(StrKit.isNotEmpty(i.getAssySeq())) {
                	coTechItemSub.setAssySeq(new BigDecimal(i.getAssySeq()));
                }
                coTechItemSub.setControlQty(new BigDecimal(i.getControlQty()));
                coTechItemSub.setIsOptional(i.getIsOptional());
                coTechItemSub.setItemCodeId(i.getItemCodeId());
                coTechItemSub.setTipsMsg(i.getTipsMsg());

                coTechItemSub.setUseQty(StrKit.isNotBlank(i.getUseQty()) ? new BigDecimal(i.getUseQty()) : null);

                coTechItemSubList.add(coTechItemSub);

            });
            List<String> productSideList = "add".equals(type) ? new ArrayList<>(productSideSet) : new ArrayList<>();
            List<String> groupIdList = "add".equals(type) ? new ArrayList<>(groupIdSet) : new ArrayList<>();
            // 删除对应的数据
            techItemService.deleteAllModelCodeId(modelCodeId, productStep, productSideList, groupIdList);
            if (!coTechItemList.isEmpty() && !coTechItemSubList.isEmpty()) {
                techItemService.addCotechItem(coTechItemList);

                techItemService.addCotechItemSub(coTechItemSubList);
            } else {
                return Result.fail("添加失败");
            }

        } else {
            return Result.fail("添加失败");
        }

        return Result.success("添加成功");
    }

    @PostMapping("queryProduction")
    public Object queryPtoduction(@RequestBody Map<String, Object> productionMap) {
        String modelCodeId = (String) productionMap.get("modelCodeId");
        String productStep = (String) productionMap.get("productStep");
        List<CotechItemVo> coTechItemVos = techItemService.queryCoTechItemSub(modelCodeId, productStep);
        return Result.success(coTechItemVos);

    }

    @PostMapping("checkProduction")
    public Object checkProduction(@RequestBody Map<String, Object> productionMap) {
        String modelCodeId = String.valueOf(productionMap.get("modelCodeId"));
        String productStep = String.valueOf(productionMap.get("productStep"));
        String type = String.valueOf(productionMap.get("type"));
        List<String> productSideList = (List<String>) productionMap.get("productSide");
        productSideList = "add".equals(type) ?productSideList.stream().distinct().collect(Collectors.toList()): null;
        List<String> groupIdList = (List<String>) productionMap.get("groupId");
        groupIdList = groupIdList.stream().distinct().collect(Collectors.toList()); 
        StringBuilder resultMsg = new StringBuilder();
        List<CotechItemVo> coTechItemVos = techItemService.queryCoTechItemSub(modelCodeId, productStep,  productSideList , groupIdList);
        if (CollKit.isNotEmpty(coTechItemVos)) {
            coTechItemVos.forEach(cotechItemVo -> {
                resultMsg.append(cotechItemVo.getModelCode()).append("产品  ")
                        .append(cotechItemVo.getModelVer()).append("版本  ")
                        .append(cotechItemVo.getProductStep()).append("阶别  ")
                        .append(cotechItemVo.getProductSide()).append("  ")
                        .append(cotechItemVo.getGroupName()).append("工序  ")
                        .append("已经维护了物料").append(cotechItemVo.getItemCode()).append("；");
            }); 
        }
        if (resultMsg.length() > 0) {
//            resultMsg.deleteCharAt(resultMsg.length() - 1);
            resultMsg.append("是否覆盖？");
        }
        return Result.success(resultMsg);

    }


}
