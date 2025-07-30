
package moredev.productionctrl.technologymanagement.processflow.modelview.component;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.apache.commons.collections.CollectionUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.common.AppToolService;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.annotation.DisableSysTransaction;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.ObjectKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.productionctrl.packagemanage.model.entity.CoTechItemRule;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnics;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsBranchProcess;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteControl;
import moredev.productionctrl.technologymanagement.processflow.model.entity.CoTechnicsRouteGroup;
import moredev.productionctrl.technologymanagement.processflow.model.vo.CoTechnicsModelVo;
import moredev.productionctrl.technologymanagement.processflow.service.TechnicsService;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItem;
import moredev.productionctrl.technologymanagement.techitem.model.entity.CoTechItemSub;

/**
 * 新增分支半成品
 *
 * @author 张庭枫 2023-07-13
 */
public class SaveBranchProcessList implements FuncService {

    private TechnicsService technicService = new TechnicsService();

    private static final Logger LOGGER = LoggerFactory.getLogger(SaveBranchProcessList.class);

    private final String FALSE = "N";

    /**
     * 操作功能类源码
     *
     * @return T
     * @context 业务模型相关请求上下文
     */
    @DisableSysTransaction
    @Override
    public <T> T exeFunc(ModelRequestContext context) {
        //1>接受传入参数
        AppToolService appToolService = context.getAppToolService();
        UserPrincipal userPrincipal = context.getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        String requestPostData = context.getRequestPostData();
        JSONObject jsonObject = new JSONObject(requestPostData);
        //初始化变量区
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        List<CoTechnicsBranchProcess> delBranchProcessList = new ArrayList<>();
        // 删除分支工序半成品记录
        List<String> deleteIdList = new ArrayList<>();
        String techId = null;
        // 删除关键物料管控子表
        List<String> deleteTechItemSubIdList = new ArrayList<>();
        // 删除关键个体规则
        List<String> deleteCoTechItemRuleList = new ArrayList<>();
        // 获取Map K-分支工序id V-汇合工序id
        HashMap<String, String> branchToCombineMap;
        //插入分支工序半成品记录
        List<CoTechnicsBranchProcess> insertBranchProcessList = new ArrayList<>();
        //插入关键物料个体规则信息
        List<CoTechItemRule> insertCoTechItemRuleList = new ArrayList<>();
        //插入关键物料设置主表
        List<CoTechItem> insertCoTechItemList = new ArrayList<>();
        //插入关键物料设置详情表
        List<CoTechItemSub> insertCoTechItemSubList = new ArrayList<>();
        Map<String, CoTechnicsRouteGroup> routeToGroupObjectMap;
        //修改分支工序半成品记录
        List<CoTechnicsBranchProcess> updateBranchProcessList = new ArrayList<>();
        //修改关键物料设置详情表
        List<CoTechItemSub> updateCoTechItemSubList = new ArrayList<>();
        //修改关键个体规则
        List<CoTechItemRule> updateCoTechItemRuleList = new ArrayList<>();

        JSONArray newList = new JSONArray(jsonObject.get("newList").toString());
        resetKeyID(newList);
        // 使用 Gson 将 JSONArray 转换为 List<T>
        Type type = new TypeToken<ArrayList<CoTechnicsBranchProcess>>() {
        }.getType();
        //工序半成品记录信息
        //     1.branchProcessList
        //         无id代表新增
        //         有id 有可能 为修改
        List<CoTechnicsBranchProcess> branchProcessList = new Gson().fromJson(newList.toString(), type);
        //     2.deleteBranchList
        //         删除
        JSONArray delIds = new JSONArray(jsonObject.get("delIds").toString());

        if (!delIds.isEmpty()) {
            resetKeyID(delIds);
            delBranchProcessList = new Gson().fromJson(delIds.toString(), type);
            // 3>提取deleteBranchList中的deleteIdList
            // 5>获取删除列表 分支管控表
            deleteIdList = delBranchProcessList.stream().map(CoTechnicsBranchProcess::getId).collect(Collectors.toList());
        }

        // 2>获取生产阶别
        //从branchProcessList获取techId
        if (branchProcessList.size() > 0) {
            techId = branchProcessList.get(0).getTechId();
        }
        //从delBranchProcessList获取techId
        if (StrKit.isEmpty(techId) && delBranchProcessList.size() > 0) {
            String Id = delBranchProcessList.get(0).getId();
            CoTechnicsBranchProcess find = daoSupport.find(Id, CoTechnicsBranchProcess.class);
            techId = find.getTechId();
        }
        //根据techId获取生产阶别
        CoTechnics coTechnics = daoSupport.queryForBean(WrapperBuilder.create(CoTechnics.class).eq(CoTechnics::getId, techId));
        //生产阶别
        String productStep = coTechnics.getProductStep();
        // 4>获取产品BomIdList (可能存在多个产品Bom)
        List<CoTechnicsModelVo> BomIdList = technicService
                .findCoTechnicsModelVoListByTechId(techId);
        // 获取Map K-分支工序id V-汇合工序工艺流程工序表id
        branchToCombineMap = getBranchToCombineMap(techId);
        // 获取 K-工艺流程工序表ID V-工艺流程工序表对象
        routeToGroupObjectMap = getRouteToGroupObjectMap(techId);

        // //删除
        for (CoTechnicsBranchProcess branchProcess : delBranchProcessList) {
            //获取关键物料管控子表 数据列表: 产品BomId+汇合工序+生产阶别(主表)    +物料id
            for (CoTechnicsModelVo coTechnicsModelVo : BomIdList) {
                //删除对应汇合工序的数据
                CoTechItem coTechItem = daoSupport.queryForBean(WrapperBuilder
                        .create(CoTechItem.class)
                        .eq(CoTechItem::getModelCodeId, coTechnicsModelVo.getModelCodeId())
                        .eq(CoTechItem::getGroupId, routeToGroupObjectMap.get(
                                branchToCombineMap.get(branchProcess.getGroupId()))
                                .getGroupId())
                        .eq(CoTechItem::getProductStep, productStep));
                if (ObjectKit.isNotNull(coTechItem)) {
                    List<CoTechItemSub> coTechItemSubs = daoSupport.queryForBeanList(WrapperBuilder
                            .create(CoTechItemSub.class)
                            .eq(CoTechItemSub::getItemCodeId, branchProcess.getItemCodeId()));
                    if (coTechItemSubs.size() > 0) {
                        deleteTechItemSubIdList.addAll(coTechItemSubs.stream().map(CoTechItemSub::getId).collect(Collectors.toList()));
                    }
                }
            }
        }

        // //新增
        // for(branchProcessList) {
        for (CoTechnicsBranchProcess branchProcess : branchProcessList) {
            if (branchProcess != null) {
                //     if(无id代表新增) {
                //获取汇合工序->工艺流程工序表id
                String val = branchToCombineMap.get(branchProcess.getGroupId());
                String groupId;
                try{
                    groupId = routeToGroupObjectMap.get(val).getGroupId();
                }catch (Throwable e) {
                    return (T) Result.success("获取汇合工序失败!!,branchToCombineMap:"+ branchToCombineMap+ ", GroupId:"+ branchProcess.getGroupId());
                }

                if (branchProcess.getId() == null) {
                    //         8>新增分支管控表
                    // 存入工序半成品记录信息
                    appToolService.addSysDefCol(branchProcess, userPrincipal);
                    branchProcess.setId(IdKit.simpleUUID());
                    insertBranchProcessList.add(branchProcess);

                    //         9>新增关键物料个体规则
                    // 存入关键物料个体规则信息
                    //存入前判断
                    CoTechItemRule coTechItemRule = getCoTechItemRule(appToolService, userPrincipal, branchProcess);
                    List<CoTechItemRule> queryForCoTechItemRuleList = daoSupport.queryForBeanList(WrapperBuilder
                            .create(CoTechItemRule.class)
                            .eq(CoTechItemRule::getItemCodeId, coTechItemRule.getItemCodeId()));

                  //半成品料号不存在关键个体规则中，新增
                    if (queryForCoTechItemRuleList.size() <= 0) {
                        insertCoTechItemRuleList.add(coTechItemRule);
                    }
                    // ZTF_TODO:2023/9/18 更新需求,如果半成品料号已经维护有其他规则，则新增一条新的规则时，默认启用,禁用其他所有
                    else {
                        //取出该物料的其他规则
                        List<CoTechItemRule> otherCoTechItemRuleList = queryForCoTechItemRuleList.stream().filter(item -> !(item.getRuleId().equals(branchProcess.getBarcodeId())
                                && item.getIsEnabled().equals("Y"))).collect(Collectors.toList());
                        //数量一样 -> 没有新规则
                        if (otherCoTechItemRuleList.size() == queryForCoTechItemRuleList.size()) {
                            //将其他规则修改为禁用状态
                            otherCoTechItemRuleList.stream().forEach(other -> other.setIsEnabled("N"));
                            updateCoTechItemRuleList.addAll(otherCoTechItemRuleList);
                            //删除物料+规则相同,状态为禁用的
                            List<String> itemRuleIdList = queryForCoTechItemRuleList.stream().filter(item -> (item.getRuleId().equals(branchProcess.getBarcodeId())
                                    && item.getIsEnabled().equals("N"))).map(CoTechItemRule::getId).collect(Collectors.toList());
                            deleteCoTechItemRuleList.addAll(itemRuleIdList);
                            insertCoTechItemRuleList.add(coTechItemRule);
                        } else {
                            //数量不一样 -> 有新规则
                            //将其他规则修改为禁用状态
                            otherCoTechItemRuleList.stream().forEach(other -> other.setIsEnabled("N"));
                            updateCoTechItemRuleList.addAll(otherCoTechItemRuleList);
                        }
                    }
                    //将分支管控表中该物料所对应的规则,都修改为新规则
                    List<CoTechnicsBranchProcess> coTechnicsBranchProcesses = daoSupport.queryForBeanList(WrapperBuilder.create(CoTechnicsBranchProcess.class)
                            .eq(CoTechnicsBranchProcess::getItemCodeId, coTechItemRule.getItemCodeId())
                            .eq(CoTechnicsBranchProcess::getDataAuth, dataAuth));
                    coTechnicsBranchProcesses.stream().forEach(co -> co.setTechItemRuleId(branchProcess.getBarcodeId()));
                    updateBranchProcessList.addAll(coTechnicsBranchProcesses);
                    
                    
                    for (CoTechnicsModelVo coTechnicsModelVo : BomIdList) {
                        //增加关键物料管控---汇合工序
                        //判断主表是否存在 产品BomId+汇合工序+生产阶别      +物料id  同时判断新增列表
                        //判断数据表中
                        CoTechItem coTechItem = daoSupport.queryForBean(WrapperBuilder
                                .create(CoTechItem.class)
                                .eq(CoTechItem::getModelCodeId, coTechnicsModelVo.getModelCodeId())
                                .eq(CoTechItem::getGroupId, groupId)
                                .eq(CoTechItem::getProductStep, productStep));
                        //判断新增列表中
                        Optional isExistInCoTechItemList = isExitInCoTechItemList(insertCoTechItemList, productStep, groupId, coTechnicsModelVo);

                        //如果数据表中不存在,同时新增列表中不存在
                        if (ObjectKit.isNull(coTechItem) && !isExistInCoTechItemList.isPresent()) {
                            //创建主表数据
                            coTechItem = new CoTechItem();
                            appToolService.addSysDefCol(coTechItem, userPrincipal);
                            coTechItem.setId(IdKit.simpleUUID());
                            coTechItem.setGroupId(groupId);
                            coTechItem.setGroupCode(routeToGroupObjectMap.get(val)
                                    .getGroupCode());
                            coTechItem.setProductStep(coTechnics.getProductStep());
                            coTechItem.setModelCodeId(coTechnicsModelVo.getModelCodeId());
                            //加入insert物料管控主表List
                            insertCoTechItemList.add(coTechItem);

                            //创建对应的子表数据
                            CoTechItemSub coTechItemSub = createCoTechItemSub(appToolService, userPrincipal, branchProcess, coTechItem.getId());
                            //加入insert物料管控子表List
                            insertCoTechItemSubList.add(coTechItemSub);
                        }
                        //如果数据表中存在 选用数据表中
                        else if (ObjectKit.isNotNull(coTechItem)){
                            //bean.getID //主表id
                            String coTechItemId = coTechItem.getId();
                            ////判断子表中是否存在重复数据 主表id+物料id

                            // 判断数据库
                            long count = daoSupport.count(WrapperBuilder.create(CoTechItemSub.class)
                                    .eq(CoTechItemSub::getTiId, coTechItemId)
                                    .eq(CoTechItemSub::getItemCodeId, branchProcess.getItemCodeId()));
                            // 判断新增列表
                            Optional existInInsertCoTechItemSubList = isExistInInsertCoTechItemSubList(insertCoTechItemSubList, branchProcess, coTechItemId);

                            if (count <= 0 && !existInInsertCoTechItemSubList.isPresent()) {
                                //创建对应的子表数据
                                CoTechItemSub coTechItemSub = createCoTechItemSub(appToolService, userPrincipal, branchProcess, coTechItemId);
                                //加入insert物料管控子表List
                                insertCoTechItemSubList.add(coTechItemSub);
                            }
                        }
                        //如果数据表中不存在,同时新增列表中存在 选用新增列表中的
                        else if (ObjectKit.isNull(coTechItem) && isExistInCoTechItemList.isPresent()) {
                            //bean.getID //主表id
                            CoTechItem coTechItemInList = (CoTechItem) isExistInCoTechItemList.get();
                            String coTechItemId = coTechItemInList.getId();
                            ////判断子表中是否存在重复数据 主表id+物料id
                            long count = daoSupport.count(WrapperBuilder.create(CoTechItemSub.class)
                                    .eq(CoTechItemSub::getTiId, coTechItemId)
                                    .eq(CoTechItemSub::getItemCodeId, branchProcess.getItemCodeId()));
                            Optional existInInsertCoTechItemSubList = isExistInInsertCoTechItemSubList(insertCoTechItemSubList, branchProcess, coTechItemId);

                            if (count <= 0 && !existInInsertCoTechItemSubList.isPresent()) {
                                //创建对应的子表数据
                                CoTechItemSub coTechItemSub = createCoTechItemSub(appToolService, userPrincipal, branchProcess, coTechItemId);
                                //加入insert物料管控子表List
                                insertCoTechItemSubList.add(coTechItemSub);
                            }
                        }
                    }
                } else {
                    //有id代表修改或未改动
                    //修改
                    CoTechnicsBranchProcess dbBranchProcess = daoSupport.find(branchProcess.getId(), CoTechnicsBranchProcess.class);

                    //判断TechBranch是否存在修改
                    //存在可能修改的属性: 物料id 规则id 管控数量 批次数量   -2023年10月9日- 增加 产品id
                    if (dbBranchProcess != null) {
                        if ((!dbBranchProcess.getItemCodeId().equals(branchProcess.getItemCodeId())
                                || !dbBranchProcess.getBarcodeId().equals(branchProcess.getBarcodeId())
                                || !dbBranchProcess.getDemandCount().equals(branchProcess.getDemandCount())
                                || !dbBranchProcess.getBatchQuantity().equals(branchProcess.getBatchQuantity())
                                || !dbBranchProcess.getModelCodeId().equals(branchProcess.getModelCodeId()))) {
                            //物料id,规则id -- 新增个体规则
                            if ((!dbBranchProcess.getItemCodeId().equals(branchProcess.getItemCodeId())
                                    || !dbBranchProcess.getBarcodeId().equals(branchProcess.getBarcodeId()))) {
                                //存入前判断
                            	CoTechItemRule coTechItemRule = getCoTechItemRule(appToolService, userPrincipal, branchProcess);
                                List<CoTechItemRule> queryForCoTechItemRuleList = daoSupport.queryForBeanList(WrapperBuilder
                                        .create(CoTechItemRule.class)
                                        .eq(CoTechItemRule::getItemCodeId, coTechItemRule.getItemCodeId())
                                        .eq(CoTechItemRule::getDataAuth, dataAuth));

                                //半成品料号+条码规则不存在关键个体规则中，新增
                                if (queryForCoTechItemRuleList.size() <= 0) {
                                    insertCoTechItemRuleList.add(coTechItemRule);
                                }
                                //如果半成品料号已经维护有其他规则 且规则不重复，则新增一条新的规则时，默认不启用
                                // ZTF_TODO:2023/9/18 更新需求,如果半成品料号已经维护有其他规则，则新增一条新的规则时，默认启用,禁用其他所有
                                else {
                                    //取出该物料的其他规则
                                    List<CoTechItemRule> otherCoTechItemRuleList = queryForCoTechItemRuleList.stream().filter(item -> !(item.getRuleId().equals(branchProcess.getBarcodeId())
                                            && item.getIsEnabled().equals("Y"))).collect(Collectors.toList());
                                    //数量一样 -> 没有新规则
                                    if (otherCoTechItemRuleList.size() == queryForCoTechItemRuleList.size()) {
                                        //将其他规则修改为禁用状态
                                        otherCoTechItemRuleList.stream().forEach(other -> other.setIsEnabled("N"));
                                        updateCoTechItemRuleList.addAll(otherCoTechItemRuleList);                            
                                        //删除物料+规则相同,状态为禁用的
                                        List<String> itemRuleIdList = queryForCoTechItemRuleList.stream().filter(item -> (item.getRuleId().equals(branchProcess.getBarcodeId())
                                                && item.getIsEnabled().equals("N"))).map(CoTechItemRule::getId).collect(Collectors.toList());
                                        deleteCoTechItemRuleList.addAll(itemRuleIdList);                                       
                                        insertCoTechItemRuleList.add(coTechItemRule);
                                    } else {
                                        //数量不一样 -> 有新规则
                                        //将其他规则修改为禁用状态
                                        otherCoTechItemRuleList.stream().forEach(other -> other.setIsEnabled("N"));
                                        updateCoTechItemRuleList.addAll(otherCoTechItemRuleList);
                                    }
                                }
                                //将分支管控表中该物料所对应的规则,都修改为新规则
                                List<CoTechnicsBranchProcess> coTechnicsBranchProcesses = daoSupport.queryForBeanList(
                                        WrapperBuilder.create(CoTechnicsBranchProcess.class)
                                        .eq(CoTechnicsBranchProcess::getItemCodeId, coTechItemRule.getItemCodeId())
                                        .eq(CoTechnicsBranchProcess::getDataAuth, dataAuth));
                                coTechnicsBranchProcesses.stream().forEach(co -> co.setTechItemRuleId(branchProcess.getBarcodeId()));
                                updateBranchProcessList.addAll(coTechnicsBranchProcesses);
                            }

                            //物料id,规则id,管控数量 -- 修改关键物料管控子表
                            if (!dbBranchProcess.getItemCodeId().equals(branchProcess.getItemCodeId())
                                    || !dbBranchProcess.getBarcodeId().equals(branchProcess.getBarcodeId())
                                    || !dbBranchProcess.getDemandCount().equals(branchProcess.getDemandCount())) {
                                for (CoTechnicsModelVo coTechnicsModelVo : BomIdList) {
                                    //修改汇合工序对应的
                                    CoTechItem coTechItem = new CoTechItem();
                                    IWrapper<CoTechItem> eq = WrapperBuilder
                                            .create(CoTechItem.class)
                                            .eq(CoTechItem::getModelCodeId, coTechnicsModelVo.getModelCodeId())
                                            .eq(CoTechItem::getGroupId, groupId)
                                            .eq(CoTechItem::getProductStep, productStep);
                                    coTechItem = daoSupport.queryForBean(eq);
                                    if (ObjectKit.isNotNull(coTechItem)) {
                                        String coTechItemId = coTechItem.getId();
                                        CoTechItemSub dbCoTechItemSub = daoSupport.find(WrapperBuilder.create(CoTechItemSub.class)
                                                .eq(CoTechItemSub::getTiId, coTechItemId)
                                                .eq(CoTechItemSub::getItemCodeId, dbBranchProcess.getItemCodeId()));
                                        //判断数据库取出是否为空
                                        if(ObjectKit.isNotNull(dbCoTechItemSub)){
                                            //修改对应的子表数据
                                            appToolService.editSysDefCol(dbCoTechItemSub, userPrincipal);
                                            dbCoTechItemSub.setBarcodeRule(branchProcess.getBarcodeId());
                                            dbCoTechItemSub.setControlQty(branchProcess.getDemandCount());
                                            dbCoTechItemSub.setItemCodeId(branchProcess.getItemCodeId());
                                            //加入update物料管控子表List
                                            updateCoTechItemSubList.add(dbCoTechItemSub);
                                        } 
                                        else {
                                            //创建对应的子表数据
                                            CoTechItemSub coTechItemSub = createCoTechItemSub(appToolService, userPrincipal, branchProcess, coTechItemId);
                                           //加入insert物料管控子表List
                                           insertCoTechItemSubList.add(coTechItemSub);
                                        }
                                    }
                                }
                            }
                            //物料id,规则id,管控数量,批次数量 -- 修改TechBranch
                            appToolService.editSysDefCol(branchProcess, userPrincipal);
                            updateBranchProcessList.add(branchProcess);
                        }
                    }
                }
            }
        }

        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;
        
        try {
            transactionStatus = transactionManager.getTransaction();
        
        
        // 删除工序半成品记录
        if (CollectionUtils.isNotEmpty(deleteIdList)) {
            daoSupport.delete(CoTechnicsBranchProcess.class, getStringArray(deleteIdList));
        }
        // 删除关键物料设置详情表
        if (CollectionUtils.isNotEmpty(deleteTechItemSubIdList)) {
            daoSupport.delete(CoTechItemSub.class, getStringArray(deleteTechItemSubIdList));
        }
        // 删除关键物料个体规则表
        if (CollectionUtils.isNotEmpty(deleteCoTechItemRuleList)) {
            daoSupport.delete(CoTechItemRule.class, getStringArray(deleteCoTechItemRuleList));
        }

        // 新增工序半成品记录
        if (CollectionUtils.isNotEmpty(insertBranchProcessList)) {
            daoSupport.insert(insertBranchProcessList.toArray());
        }

        // 新增关键物料个体规则信息
        if (CollectionUtils.isNotEmpty(insertCoTechItemRuleList)) {
            daoSupport.insert(insertCoTechItemRuleList.toArray());
        }

        // 新增关键物料设置主表
        if (CollectionUtils.isNotEmpty(insertCoTechItemList)) {
            daoSupport.insert(insertCoTechItemList.toArray());
        }

        // 新增关键物料设置详情表
        if (CollectionUtils.isNotEmpty(insertCoTechItemSubList)) {
            daoSupport.insert(insertCoTechItemSubList.toArray());
        }


        // 修改工序半成品记录
        if (CollectionUtils.isNotEmpty(updateBranchProcessList)) {
            for (CoTechnicsBranchProcess branchProcess : updateBranchProcessList) {
                daoSupport.update(branchProcess);
            }
        }
        // 修改关键物料设置详情表
        if (CollectionUtils.isNotEmpty(updateCoTechItemSubList)) {
            for (CoTechItemSub coTechItemSub : updateCoTechItemSubList) {
                daoSupport.update(coTechItemSub);
            }
        }
        // 修改关键物料个体规则表
        if (CollectionUtils.isNotEmpty(updateCoTechItemRuleList)) {
            for (CoTechItemRule coTechItemRule : updateCoTechItemRuleList) {
                daoSupport.update(coTechItemRule);
            }
        }
        
        transactionManager.commit(transactionStatus );
        } catch (Throwable e) {
        	transactionManager.rollback(transactionStatus);
        	throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("添加异常","default_module"));
		}

        return (T) Result.success(ServiceFacade.getMessageSource().getProText("添加成功","default_module"));
    }

    private CoTechItemSub extracted(AppToolService appToolService, UserPrincipal userPrincipal, CoTechnicsBranchProcess branchProcess, CoTechItemSub dbCoTechItemSub) {
        appToolService.editSysDefCol(dbCoTechItemSub, userPrincipal);
        dbCoTechItemSub.setBarcodeRule(branchProcess.getBarcodeId());
        dbCoTechItemSub.setControlQty(branchProcess.getDemandCount());
        dbCoTechItemSub.setItemCodeId(branchProcess.getItemCodeId());
        return dbCoTechItemSub;
    }

     
    private CoTechItemSub createCoTechItemSub(AppToolService appToolService, UserPrincipal userPrincipal, CoTechnicsBranchProcess branchProcess, String coTechItemId) {
        CoTechItemSub coTechItemSub = new CoTechItemSub();
        appToolService.addSysDefCol(coTechItemSub, userPrincipal);
        coTechItemSub.setId(IdKit.simpleUUID());
        coTechItemSub.setTiId(coTechItemId);
        coTechItemSub.setBarcodeRule(branchProcess.getBarcodeId());
        coTechItemSub.setControlQty(branchProcess.getDemandCount());
        coTechItemSub.setItemCodeId(branchProcess.getItemCodeId());
        return coTechItemSub;
    }

    private Optional isExistInInsertCoTechItemSubList(List<CoTechItemSub> insertCoTechItemSubList, CoTechnicsBranchProcess branchProcess, String coTechItemId) {
        Optional<CoTechItemSub> matchingCoTechItemSub  = insertCoTechItemSubList.stream()
                .filter(item -> item.getTiId().equals(coTechItemId)
                        && item.getItemCodeId().equals(branchProcess.getItemCodeId()))
                .findFirst();

        if (matchingCoTechItemSub.isPresent()) {
            return matchingCoTechItemSub; // 返回该对象
        }

        return Optional.empty();
    }

    private Optional isExitInCoTechItemList(List<CoTechItem> insertCoTechItemList, String productStep, String groupId, CoTechnicsModelVo coTechnicsModelVo) {
        Optional<CoTechItem> matchingCoTechItem  = insertCoTechItemList.stream()
                .filter(item -> item.getModelCodeId().equals(coTechnicsModelVo.getModelCodeId())
                        && item.getGroupId().equals(groupId)
                        && item.getProductStep().equals(productStep))
                .findFirst();

        if (matchingCoTechItem.isPresent()) {
            return matchingCoTechItem; // 返回该对象
        }

        return Optional.empty(); // 返回空的Optional对象
    }

    private void saveCoTechItemAndSub(AppToolService appToolService, UserPrincipal userPrincipal, List<CoTechItem> coTechItemList, List<CoTechItemSub> coTechItemSubList, DaoSupport daoSupport, CoTechnics coTechnics, CoTechnicsBranchProcess branchProcess) {
        List<CoTechnicsModelVo> coTechnicsModelVoListByTechId = technicService
                .findCoTechnicsModelVoListByTechId(branchProcess.getTechId());
        if (CollectionUtils.isNotEmpty(coTechnicsModelVoListByTechId)) {
            for (CoTechnicsModelVo coTechnicsModelVo : coTechnicsModelVoListByTechId) {

                //判断主表,BOM_ID+工序id+生产阶别
                IWrapper<CoTechItem> coTechItemWrapper = WrapperBuilder.create(CoTechItem.class)
                        .eq(CoTechItem::getModelCodeId, coTechnicsModelVo.getModelCodeId())
                        .eq(CoTechItem::getGroupId, branchProcess.getGroupId())
                        .eq(CoTechItem::getProductStep, coTechnics.getProductStep());
                List<CoTechItem> coTechItems = daoSupport.queryForBeanList(coTechItemWrapper);
                //新增
                if (coTechItems.size() < 1) {
                    // 存入关键物料设置主表信息
                    CoTechItem coTechItem = new CoTechItem();
                    appToolService.addSysDefCol(coTechItem, userPrincipal);
                    coTechItem.setId(IdKit.simpleUUID());
                    coTechItem.setGroupId(branchProcess.getGroupId());
                    coTechItem.setGroupCode(branchProcess.getGroupCode());
                    coTechItem.setProductStep(coTechnics.getProductStep());
                    coTechItem.setModelCodeId(coTechnicsModelVo.getModelCodeId());
                    coTechItemList.add(coTechItem);
                    // 存入关键物料设置详情表信息
                    CoTechItemSub coTechItemSub = createCoTechItemSub(appToolService, userPrincipal, branchProcess, coTechItem.getId());
                    coTechItemSubList.add(coTechItemSub);
                }
                //已存在主表信息,半成品料号数据需存到该主表下
                else {
                    //主表ID
                    String coTechItemId = coTechItems.get(0).getId();
                    //判断是否重复
                    long count = daoSupport.count(WrapperBuilder.create(CoTechItemSub.class)
                            .eq(CoTechItemSub::getTiId, coTechItemId)
                            .eq(CoTechItemSub::getBarcodeRule, branchProcess.getBarcodeId())
                            .eq(CoTechItemSub::getItemCodeId, branchProcess.getItemCodeId()));
                    if (count < 1) {
                        CoTechItemSub coTechItemSub = createCoTechItemSub(appToolService, userPrincipal, branchProcess, coTechItemId);
                        coTechItemSubList.add(coTechItemSub);
                    }
                }

            }
        }
    }

    private String[] getStringArray(List<String> list) {
        String[] array = new String[list.size()];
        list.toArray(array);
        return array;
    }

    private void getTechItemIdList(CoTechnicsBranchProcess branchProcess, List<String> list) {
        if (branchProcess.getTechItemId() != null && !branchProcess.getTechItemId().isEmpty()) {
            String[] array = branchProcess.getTechItemId().split(",");

            for (int i = 0; i < array.length; i++) {
                String value = array[i].trim();
                if (!value.isEmpty() || i == array.length - 1) {
                    list.add(value);
                }
            }
        }
    }

    private CoTechItemRule getCoTechItemRule(AppToolService appToolService, UserPrincipal userPrincipal, CoTechnicsBranchProcess branchProcess) {
        CoTechItemRule coTechItemRule = new CoTechItemRule();
        appToolService.addSysDefCol(coTechItemRule, userPrincipal);
        coTechItemRule.setId(IdKit.simpleUUID());
        coTechItemRule.setItemCodeId(branchProcess.getItemCodeId());
        coTechItemRule.setRuleId(branchProcess.getBarcodeId());
        coTechItemRule.setIsEnabled("Y");
        return coTechItemRule;
    }

    private void resetKeyID(JSONArray newList) {
        for (int i = 0; i < newList.length(); i++) {
            JSONObject obj = newList.getJSONObject(i);

            // 检查是否存在键为"ID"的字段
            if (obj.has("ID")) {
                // 获取键为"ID"的值
                String idValue = obj.getString("ID");

                // 删除"ID"字段
                obj.remove("ID");

                // 将键转换为小写的"id"
                obj.put("id", idValue.toLowerCase());
            }
        }
    }

    /**
     * 得到开始分支工序与汇合工序的映射
     *
     * @param techId 工艺id
     * @return {@link HashMap}<{@link String}, {@link String}>
     */
    private HashMap<String, String> getBranchToCombineMap(String techId) {
        // 获取连线列表
        List<CoTechnicsRouteControl> routeControlList = ServiceFacade.getDaoSupport()
                .queryForBeanList(WrapperBuilder.create(CoTechnicsRouteControl.class)
                        .eq(CoTechnicsRouteControl::getTechId, techId));

        //获取该工艺所有工序列表
        List<CoTechnicsRouteGroup> allProcessList = ServiceFacade.getDaoSupport()
                .queryForBeanList(WrapperBuilder.create(CoTechnicsRouteGroup.class)
                        .eq(CoTechnicsRouteGroup::getTechId, techId));

        // 获取汇合工序列表
        List<CoTechnicsRouteGroup> combineProcessList = ServiceFacade.getDaoSupport()
                .queryForBeanList(WrapperBuilder.create(CoTechnicsRouteGroup.class)
                        .eq(CoTechnicsRouteGroup::getCombineProcess, "Y")
                        .eq(CoTechnicsRouteGroup::getTechId, techId));

        // 获取分支开始工序列表
        Set<String> branchProcessIdSet = ServiceFacade.getDaoSupport()
                .queryForBeanList(WrapperBuilder.create(CoTechnicsRouteGroup.class)
                        .eq(CoTechnicsRouteGroup::getStartFlag, "Y")
                        .eq(CoTechnicsRouteGroup::getBranchProcess, "Y")
                        .eq(CoTechnicsRouteGroup::getTechId, techId))
                .stream()
                .map(CoTechnicsRouteGroup::getId)
                .collect(Collectors.toSet());

        // 获取 K-工艺流程工序表ID V-工艺流程工序表对象
        Map<String, CoTechnicsRouteGroup> routeToGroupObjectMap = getRouteToGroupObjectMap(techId);

        HashMap<String, List<String>> combineProcessHashMap = new HashMap<>();

        for (CoTechnicsRouteGroup coTechnicsRouteGroup : combineProcessList) {
            List<String> dataList = new ArrayList<>();
            combineProcessHashMap.put(coTechnicsRouteGroup.getId(), dataList);
            //获取所有汇合进来的连线
            List<CoTechnicsRouteControl> collect = routeControlList.stream()
                    .filter(item -> item.getTargetId().equals(coTechnicsRouteGroup.getId()))
                    .collect(Collectors.toList());
            //找出这些连线的源头
            for (CoTechnicsRouteControl coTechnicsRouteControl : collect) {
                String sourceId = coTechnicsRouteControl.getSourceId();
                List<String> collect1 = new ArrayList<>();
                boolean aBoolean = Boolean.TRUE;
                while (aBoolean) {
                    for (CoTechnicsRouteControl technicsRouteControl : routeControlList) {
                        if (technicsRouteControl.getTargetId().equals(sourceId)) {
                            collect1.add(technicsRouteControl.getSourceId());
                        }
                    }
                    CoTechnicsRouteGroup coTechnicsRouteGroup1 = routeToGroupObjectMap.get(sourceId);
                    if (collect1.size() <= 0) {
                        //确定为头
                        List<String> stringList = combineProcessHashMap.get(coTechnicsRouteGroup.getId());
                        stringList.add(sourceId);
                        aBoolean = false;
                    } else if ("Y".equals(coTechnicsRouteGroup1.getBranchProcess()) && "Y".equals(coTechnicsRouteGroup1.getStartFlag())) {
                        //如果该工序为分支且开始工序
                        //确定为头
                        List<String> stringList = combineProcessHashMap.get(coTechnicsRouteGroup.getId());
                        stringList.add(sourceId);
                        aBoolean = false;
                    } else {
                        sourceId = collect1.get(0);
                        collect1.clear();
                    }
                }
            }
        }

        // 取 combineProcessHashMap 和 branchProcessIdSet 的交集
        combineProcessHashMap.forEach((key, value) -> value.retainAll(branchProcessIdSet));

        // 创建 HashMap，使用列表中的所有字符串作为键，原来的键作为值
        HashMap<String, String> newHashMap = new HashMap<>();
        combineProcessHashMap.forEach((key, valueList) -> valueList.forEach(value -> newHashMap.put(value, key)));

        //替换键 为 工序id
        for (CoTechnicsRouteGroup process : allProcessList) {
            if (newHashMap.containsKey(process.getId())) {
                String oldValue = newHashMap.get(process.getId());
                String newKey = process.getGroupId();

                newHashMap.put(newKey, oldValue);
                newHashMap.remove(process.getId());
            }
        }

        return newHashMap;
    }

    public Map<String, CoTechnicsRouteGroup> getRouteToGroupObjectMap(String techId) {
        //获取该工艺所有工序列表
        List<CoTechnicsRouteGroup> allProcessList = ServiceFacade.getDaoSupport()
                .queryForBeanList(WrapperBuilder.create(CoTechnicsRouteGroup.class)
                        .eq(CoTechnicsRouteGroup::getTechId, techId));
        //转Map
        return allProcessList.stream()
                .collect(Collectors.toMap(CoTechnicsRouteGroup::getId, Function.identity()));
    }
     
}
