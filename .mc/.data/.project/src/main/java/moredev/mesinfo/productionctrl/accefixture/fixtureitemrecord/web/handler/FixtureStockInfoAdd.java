package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.web.handler;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.file.FileUtil;

import moredev.common.cls.command.MultilingualUtil;
import moredev.common.cls.print.SaveReprintCodeInfo;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureItem;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureStockInfo;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.FixtureInfoService;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.FixtureItemService;
import moredev.productionctrl.accefixture.acceitemrecord.service.BarcodeGenerator;

/**
 * 制具信息新增
 * 
 * @author zxm 2023-04-21
 */
@DynamicInsertHandler(pageCode = "pageFixtureStockInfoAdd", areaCode = "upvmnxq0jxm")
public class FixtureStockInfoAdd extends AbstractInsertHandlerAdapter {

    private Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    FixtureInfoService fixtureInfoService;

    /**
     * 数据接收处理,可以得到浏览器提交的body参数 <br/>
     * 可以做一些Http的头部校验
     *
     * @param context 请求上下文
     * @return requestBody请求体
     * @throws Exception 异常
     */
    @Override
    public String dataAccept(OpenRequestContext context) throws Exception {
        return super.dataAccept(context);
    }

    /**
     * 数据绑定处理，可以得到由body参数转化的视图对象 <br/>
     * 可以对请求的数据做些处理，比如根据一些条件进行增减
     *
     * @param context     请求上下文
     * @param requestBody 请求体
     * @return 视图对象
     * @throws Exception 异常
     */
    @Override
    public List < InsertForm > dataBind(OpenRequestContext context, String requestBody) throws Exception {
        return super.dataBind(context, requestBody);
    }

    /**
     * 数据转换处理，可以得到由视图对象转化的领域对象 <br/>
     * 可以调整保存到数据库中的数据格式，比如视图对象中是数组对象保存到数据库中是以逗号（，）分割的字符串
     *
     * @param context  请求上下文
     * @param formList 视图对象
     * @return 领域对象
     * @throws Exception 异常
     */
    @Override
    public List < InsertFormDomain > convertToDomain(OpenRequestContext context, List < InsertForm > formList)
    throws Exception {
        return super.convertToDomain(context, formList);
    }

    /**
     * 数据有效性校验处理 <br/>
     * 验证视图对象的值是否符合控件配置的校验、xss校验、字段长度，系统跳过指定的不需要验证的字段和系统默认字段 <br/>
     * 可以调整需要跳过的验证的字段，不需要xss验证的字段
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @throws Exception 异常
     */
    @Override
    public void dataValidate(OpenRequestContext context, List < InsertForm > formList, List < InsertFormDomain > domainList)
    throws Exception {
        super.dataValidate(context, formList, domainList);
    }

    /**
     * 数据权限处理 <br/>
     * 验证操作的数据模型是否在页面数据源之内 <br/>
     * 验证操作的字段是否在列权限范围内
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @throws Exception 异常
     */
    @Override
    public void dataPermission(OpenRequestContext context, List < InsertForm > formList, List < InsertFormDomain > domainList)
    throws Exception {
        super.dataPermission(context, formList, domainList);
    }

    /**
     * 数据保存处理 <br/>
     * 将领域对象保存数据库，如果是主子表，强制调整子表关联字段值等于主表关联字段值
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @return 成功返回添加对象
     * @throws Exception 异常
     */
    @Override
    public Object save(OpenRequestContext context, List < InsertForm > formList, List < InsertFormDomain > domainList)
    throws Exception {
        String[] itemSns = null;
        try {

            InsertFormDomain insertFormDomain = domainList.get(0);
            FixtureStockInfo fixtureStockInfo = (FixtureStockInfo) insertFormDomain.getDomain();
            UserPrincipal userPrincipal = context.getUserPrincipal();
            String dataAuth = userPrincipal.getDataAuth(); // 组织机构
            String storageId = fixtureStockInfo.getStorageId(); // 库位
            String itemCodeId = fixtureStockInfo.getItemCodeId(); // 制具信息ID
            String instockType = fixtureStockInfo.getInstockType(); // 入库方式
            //            String poDetailId = fixtureStockInfo.getPoDetailId();
            String isPrint = fixtureStockInfo.getIsPrint();
            String templateId = fixtureStockInfo.getTemplateId();

            BigDecimal useCount = fixtureStockInfo.getUseCount();
            BigDecimal maintainCount = fixtureStockInfo.getMaintainCount();
            BigDecimal remindCount = fixtureStockInfo.getRemindCount();

            String isInQc = fixtureStockInfo.getIsInQc(); // 入库检验管控
            String inOnlineQc = fixtureStockInfo.getInOnlineQc(); // 上线前QC检验管控
            Map < String, Object > inQcMap = null;
            Map < String, Object > inOnlineQcMap = null;
            Map < String, Object > storageCodeMap = null;
            List < Map < String, Object >> ingredients = null;
            String itemSn = fixtureStockInfo.getItemSn();
            String checkSnRule = "";
            String res = "";

            int itemSnNum = 1;
            String snGenRule = "";
            Map < String, Object > stockInfo = null;
            String isFlag = "success";

            String status = "2"; // 状态 数据字典:FIXTURE_STATUS
            String testStatus = "";
            if (StrKit.isNotBlank(storageId)) {
                storageCodeMap = fixtureInfoService.getStorageCode(storageId, dataAuth);
                // 校验库位是否有数据
                if (Integer.valueOf(String.valueOf(storageCodeMap.get("CON"))) >= 1) {
                    stockInfo = fixtureInfoService.getStockInfo(itemCodeId, storageId, dataAuth);
                    if (Integer.valueOf(String.valueOf(stockInfo.get("CNUM"))) < 1) {
                        return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
                            MultilingualUtil.handleLanguage("同一库位只能存放同一料号制具"));
                    }
                }
            }
            if (isInQc.equals("Y")) {
                inQcMap = fixtureInfoService.getIsInQc(itemCodeId);
                // 校验库位是否有数据
                if (Integer.valueOf(String.valueOf(inQcMap.get("CON"))) <= 0) {
                    return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
                        MultilingualUtil.handleLanguage("开启入库检验管控，入库检验项目不能为空"));

                }
            }
            if (isInQc.equals("Y")) {
                status = "1"; // 入库检验开启，状态为未入库
            }
            if (inOnlineQc.equals("Y")) {
                inOnlineQcMap = fixtureInfoService.getInOnlineQc(itemCodeId);
                // 校验库位是否有数据
                if (Integer.valueOf(String.valueOf(inOnlineQcMap.get("CON"))) <= 0) {
                    return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
                        MultilingualUtil.handleLanguage("开启上线前QC检验管控，上线前检验项目不能为空"));
                }
            }
            Map < String, Object > itemCodeMap = fixtureInfoService.getFixtureItemByCode(itemCodeId, dataAuth);
            // 根据辅料料号获取条码检验和生成规则
            if ("1".equals(instockType)) {
                // 个体
                if (itemCodeMap != null && !itemCodeMap.isEmpty()) {
                    if (itemCodeMap.get("SN_CHECK_RULE") != null) {
                        checkSnRule = itemCodeMap.get("SN_CHECK_RULE").toString();
                    }
                }
                // 校验条码规则
                if ("".equals(checkSnRule)) {
                    Map < String, Object > tempMap = fixtureInfoService.getDefaultCheckRule(dataAuth);
                    if (tempMap == null || tempMap.isEmpty()) {
                        return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
                            MultilingualUtil.handleLanguage("CHECKRULEID_EMPTY_ERROR:制具料号条码校验规则为空"));
                    } else {
                        checkSnRule = tempMap.get("ID").toString();
                    }
                }
                res = fixtureInfoService.checkSnByProcedure(dataAuth, itemSn, checkSnRule);
                if (!"OK".equals(res)) {
                    return Result.fail(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage(res));
                }
                // 判断物料SN是否已存在
                String tempItemSn = "'" + itemSn + "'";
                Map < String, Object > tempMap = fixtureInfoService.getFixtureStockInfoByItemSn(tempItemSn, dataAuth);
                if (tempMap != null && !tempMap.isEmpty()) {
                    return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
                        MultilingualUtil.handleLanguage("SN_EXISTS_ERROR:制具SN已存在!"));
                }
                itemSns = new String[] {
                    itemSn
                };
                if ("Y".equals(isInQc)) {
                    status = "1";
                    testStatus = "1";
                } else {
                    status = "2";
                }
            } else if ("2".equals(instockType)) {
                // 批量
                if (itemCodeMap != null && !itemCodeMap.isEmpty()) {
                    if (itemCodeMap.get("SN_GEN_RULE") != null) {
                        snGenRule = itemCodeMap.get("SN_GEN_RULE").toString();
                    }
                }
                // 批量生成条码
                int tempNum = 1;
                if (itemSn != null && !"".equals(itemSn)) {
                    tempNum = Integer.parseInt(itemSn);
                }

                if ("".equals(snGenRule)) {
                    // 获取“辅料制具料号”默认的条码规则
                    String dbType = FileUtil.getDBType();
                    String tempSql = "";
                    if ("pg".equals(dbType)) {
                        tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='2' AND T.IS_DEFAULT='Y' AND coalesce(T.ID ::text, '') <> '' AND T.DATA_AUTH=?";
                    } else {
                        tempSql = "SELECT T.ID CREATE_RULE FROM T_CO_SN_CONFIGURE T WHERE T.CONFIGURE_TYPE='2' AND T.IS_DEFAULT='Y' AND T.ID IS NOT NULL AND T.DATA_AUTH=?";
                    }
                    List < Map < String, Object >> list = ServiceFacade.getDaoSupport().queryForMapList(tempSql, dataAuth);
                    if (null != list && !list.isEmpty()) {
                        snGenRule = StrKit.toString(list.get(0).get("CREATE_RULE"));
                    }
                }
                String params = "M_ITEM_CODE:'" + itemCodeMap.get("ITEM_CODE") + "';M_ITEM_TYPE:'" + "" + "';M_EMP:'" +
                    userPrincipal.getUserId() + "';M_DATA_AUTH:'" + dataAuth + "'";
                Map < String, Object > ruleMap = new BarcodeGenerator(snGenRule, dataAuth, userPrincipal.getUserId())
                    .genrateSn(params, tempNum);
                if (!StrKit.toBoolean(StrKit.toString(ruleMap.get("res")))) {
                    return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
                        MultilingualUtil.handleLanguage(String.valueOf(ruleMap.get("errmsg"))));
                }
                List < String > rulelist = new ArrayList < String > ();
                rulelist = (List) ruleMap.get("list");
                itemSns = rulelist.toArray(new String[] {});

                // itemSns="DJ25"+"-"+LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
                String tempItemSn = "'" + StrKit.join("','", (Object) itemSns) + "'";
                // 判断生成的SN是否已存在
                Map < String, Object > tempMap = fixtureInfoService.getFixtureStockInfoByItemSn(tempItemSn, dataAuth);
                if (tempMap != null && !tempMap.isEmpty()) {
                    return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
                        MultilingualUtil.handleLanguage("SN_EXISTS_ERROR:制具SN已存在!"));
                }
                itemSnNum = tempNum;

                isFlag = "success";
                // 2024-2-20 11:51:01 hqj 修改为采购单仅做备注用途
                // 若采购单不为空 则修改采购单接收数量
                //                if (!"".equals(poDetailId)) {
                //                    int planNum = 0;
                //                    int receiveNum = 0;
                //                    List < Map < String, Object >> tempList = fixtureInfoService.getPoNum(poDetailId, itemCodeId, dataAuth);
                //                    if (tempList != null && !tempList.isEmpty()) {
                //                        planNum = Integer.parseInt(tempList.get(0).get("PLAN_NUM").toString());
                //                        receiveNum = Integer.parseInt(tempList.get(0).get("RECEIVE_NUM").toString());
                //                    } else {
                //                        return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
                //                            MultilingualUtil.handleLanguage("制具料号不属于所选采购单，请更换"));
                //                        // MultilingualUtil.handleLanguage("PO_EMPTY_ERROR:制具料号不属于所选采购单，请更换"));
                //                    }
                //                    // Editer: YJH | 2023/12/5 | 根据业务需求，这里不需要判断对接收数量进行判断了
                //                    // if (receiveNum + itemSnNum > planNum) {
                //                    // return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
                //                    // 			MultilingualUtil.handleLanguage("PO_EXCEED_ERROR:采购单接收数量大于计划数量，请更换"));
                //                    // }
                //                    if (!"Y".equals(isInQc)) { // 如果为入库检验，则不将接收数量存入采购单中
                //                        fixtureInfoService.editPodetailNew(itemSns.length, poDetailId, itemCodeId, dataAuth,
                //                            userPrincipal.getUserId());
                //                        fixtureInfoService.editPoInfoStatusNew("2", poDetailId, dataAuth, userPrincipal.getUserId());
                //                    }
                //                }
                if ("Y".equals(isInQc)) {
                    status = "1";
                    testStatus = "1";
                } else {
                    status = "2";
                }


            }

            String splitSource = "1";
            if ("Y".equals(isPrint)) {
                // 若打印标签标志不为空 则调用SaveReprintCodeInfo getLabelDetailInfo
                // JSONArray jsonArray = new JSONArray(itemSns);
                SaveReprintCodeInfo printInfo = new SaveReprintCodeInfo();
                List < Map < String, Object >> labelList = new ArrayList < Map < String, Object >> ();
                for (int i = 0; i < itemSns.length; i++) {
                    printInfo.getLabelDetailInfo(templateId, StrKit.toString(itemCodeMap.get("ITEM_CODE")),
                        itemSns[i], dataAuth, userPrincipal.getUserId(),
                        userPrincipal.getUserDetails().getName(), "1", "3", itemSns[i], splitSource); // labelVal
                    // 打印内容
                    // Map<String, Object> labelMap =new PackSnInfoDao().getPrintInfo("1",
                    // templateId, itemSns[i], dataAuth, null, "2");
                    // labelList.add(labelMap);
                }
                // isFlag = "success";
                // isMap.put("labelList", labelList);
            }

            FixtureItemService fixtureItemService = new FixtureItemService();
            FixtureItem fixtureItem = fixtureItemService.getFixtureItemByItemCodeId(fixtureStockInfo.getItemCodeId());
            for (int i = 0; i < itemSns.length; i++) {
                fixtureStockInfo.setStatus(status);
                fixtureStockInfo.setItemSn(itemSns[i]);
                fixtureStockInfo.setTestStatus(testStatus);
                fixtureStockInfo.setInstockEmp(userPrincipal.getUserId());
                fixtureStockInfo.setInstockTime(DateKit.currentTime());
                FixtureSnLog acceSnLog = new FixtureSnLog();
                acceSnLog.setId(IdKit.getSortedID());
                acceSnLog.setCreateTime(DateKit.currentTime());
                acceSnLog.setCreateUser(userPrincipal.getUserId());
                acceSnLog.setDeptId(userPrincipal.getDeptId());
                acceSnLog.setDataAuth(dataAuth);
                acceSnLog.setItemSn(itemSns[i]);
                acceSnLog.setItemTypeDesc(itemCodeMap.get("ITEM_TYPE").toString());
                acceSnLog.setItemCodeId(itemCodeId);
                acceSnLog.setOperateType("制具入库");
                acceSnLog.setStatus("1");
                acceSnLog.setEmpName(userPrincipal.getUserDetails().getName());
                acceSnLog.setOperateWay("2");
                if (null != fixtureItem) {
                    acceSnLog.setItemTypeDesc(fixtureItem.getItemType());
                }
                fixtureInfoService.saveFixtureSnLog(acceSnLog);
            }
            for (int i = 0; i < itemSns.length - 1; i++) {
                fixtureStockInfo.setId(IdKit.getSortedID());
                fixtureStockInfo.setItemSn(itemSns[i]);
                super.save(context, formList, domainList);
            }
            fixtureStockInfo.setId(IdKit.getSortedID());
            fixtureStockInfo.setItemSn(itemSns[itemSns.length - 1]);
        } catch (Exception e) {
            logger.error("============FixtureStockInfoAdd=========", e);
            //			e.printStackTrace();
            return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
                ServiceFacade.getMessageSource().getProText("保存失败", "default_module"));
        }
        super.save(context, formList, domainList);
        return itemSns;
    }

    /**
     * 数据保存完成后处理 <br/>
     * 在save方法完成后执行，该方法不在事务内，运行报错不会回滚已保存的数据
     *
     * @param context    请求上下文
     * @param formList   视图对象
     * @param domainList 领域对象
     * @throws Exception 异常
     * @since 4.2.2
     */
    @Override
    public void saveCompleted(OpenRequestContext context, List < InsertForm > formList, List < InsertFormDomain > domainList)
    throws Exception {
        super.saveCompleted(context, formList, domainList);
    }
}