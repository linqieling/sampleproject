package moredev.defaultmodule.configurationcenter.materiel.forbiddenmaterials.web.handler;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.buss.db.materialinfo.CoBom;
import com.more.fw.api.buss.wisform.DataImportExportContext;
import com.more.fw.api.buss.wisform.adapter.AbstractImportHandlerAdapter;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicColValue;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.ImportTask;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.assets.ExcelRowData;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.exception.ExtApiRejectException;
import com.more.fw.api.mvc.annotation.DynamicImportHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.materialinfo.BussMaterialInfo;
import com.more.mes.base.materialinfo.vo.CoBomDetailVo;
import com.more.mes.base.materialinfo.vo.CoBomVo;

/**
 *
 * @author 王毅
 * 2023-07-14
 */
@DynamicImportHandler(pageCode = "pageCoBomList", areaCode = "blockCoBomList")
public class ImportProductBom extends AbstractImportHandlerAdapter {
    private static final Logger log = LoggerFactory.getLogger(ImportProductBom.class);
    /**
     * 预处理
     *
     * @param context 导入导出请求上下文
     * @param task    导入任务信息
     * @throws Exception
     */
    @Override
    public void importBefore(DataImportExportContext context, ImportTask task) throws Exception {
        super.importBefore(context, task);
    }


    /**
     * Excel数据读取后处理
     *
     * @param context       导入导出请求上下文
     * @param task          导入任务信息
     * @param sheetIndex    工作簿的索引，从0开始
     * @param rowNumber     行号，从0开始
     * @param originRowData Excel原始的行数据,key是列号，从0开始
     * @return 返回一个新的行数据
     * @throws Exception
     */
    @Override
    public Map < Integer, String > readRowAfter(DataImportExportContext context, ImportTask task, int sheetIndex, int rowNumber, Map < Integer, String > originRowData) throws Exception {
        return super.readRowAfter(context, task, sheetIndex, rowNumber, originRowData);
    }

    /**
     * Excel行数据转换后处理<br/>
     * 包括数据类型转换和主子表数据的规整
     *
     * @param context 导入导出请求上下文
     * @param task    导入任务信息
     * @param rowData 由默认处理器转换后的Excel行数据（包括子表的数据）
     * @return 返回被重写后的转换后的Excel行数据（包括子表的数据）
     */
    @Override
    public ExcelRowData convertRowDataAfter(DataImportExportContext context, ImportTask task, ExcelRowData rowData) throws Exception {

        return super.convertRowDataAfter(context, task, rowData);
    }

    /**
     * 执行db操作，更新或者插入
     *
     * @param context 导入导出请求上下文
     * @param task    导入任务信息
     * @param rowData Excel行数据
     * @return 执行受影响的行数(主表 + 子表)
     * @throws Exception
     */
    @Override
    public void writeDbBefore(DataImportExportContext context, ImportTask task, ExcelRowData rowData) throws Exception {
        UserPrincipal userPrincipal = context.getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        BussMaterialInfo buss = new BussMaterialInfo();
        HashSet < Integer > mustFieldExist = new HashSet < Integer > ();
        HashSet < Integer > detailMustField = new HashSet < Integer > ();
        HashSet < String > productExists = new HashSet < String > ();
        HashSet < String > itemExists = new HashSet < String > ();
        HashSet < Integer > angleExists = new HashSet < Integer > ();
        HashSet < String > stepExists = new HashSet < String > ();
        //阶别字典表
        HashMap codeMap = new HashMap();
        codeMap = BussMaterialInfo.getStepDictCode();
        CoBomVo coBomVo = new CoBomVo();

        //主表
        List < DynamicColValue > originColumnValues = rowData.getOriginColumnValues();
        Integer rowNumber = rowData.getRowNumber();

        //产品料号
        String itemCode = (String) originColumnValues.get(0).getValue();
        //产品版本
        String modelVer = (String) originColumnValues.get(1).getValue();
        //是否有效
        String isValid = (String) originColumnValues.get(2).getValue();
        //备注
        String memo = (String) originColumnValues.get(3).getValue();
        //判断产品料号必填并且将产品料号转换成产品ID
        if (StrKit.isBlank(itemCode)) {
            mustFieldExist.add(rowNumber);
        } else {

            String itemCodeId = buss.getProductExist(itemCode, dataAuth);
            if (StrKit.isBlank(itemCodeId)) {

                productExists.add(itemCode);
            } else {
                coBomVo.setItemCodeId(itemCodeId.trim());
            }


        }
        //判断产品版本必填
        if (StrKit.isBlank(modelVer)) {
            mustFieldExist.add(rowNumber);
        } else {
            coBomVo.setModelVer(modelVer.trim());
        }
        //判断是否有效
        if (StrKit.isBlank(isValid)) {
            coBomVo.setIsValid("Y");

        } else {
            // 2024/04/24 lj #38585 改回是否有效 
            coBomVo.setIsValid(isValid.trim());
        }
        //判断是否有备注
        if (!StrKit.isBlank(memo)) {
            coBomVo.setMemo(memo.trim());
        }
        //子表
        Map < String, List < ExcelRowData >> childrenList = rowData.getChildren();
        ArrayList < CoBomDetailVo > coBomDetailVoList = new ArrayList();
        for (Map.Entry < String, List < ExcelRowData >> entry: childrenList.entrySet()) {
            List < ExcelRowData > coBomDetailList = entry.getValue();
            for (int i = 0; i < coBomDetailList.size(); i++) {
                List < DynamicColValue > coBomDetailValues = coBomDetailList.get(i).getOriginColumnValues();
                CoBomDetailVo coBomDetailVo = new CoBomDetailVo();
                //主料料号
                String detailItemCode = (String) coBomDetailValues.get(1).getValue();
                // 版本 
                String version = (String) coBomDetailValues.get(2).getValue();
                //用料阶别
                String productStep = (String) coBomDetailValues.get(3).getValue();
                //物料用量
                BigDecimal itemQty = coBomDetailValues.get(4).getValue() == null ? null : new BigDecimal(coBomDetailValues.get(4).getValue().toString().trim());
                //正面用量
                coBomDetailVo.setTopPointQty(coBomDetailValues.get(5).getValue() == null ? null : new BigDecimal(coBomDetailValues.get(5).getValue().toString().trim()));
                //正面点位
                String topLocation = (String) coBomDetailValues.get(6).getValue();
                //反面用量
                coBomDetailVo.setBotPointQty(coBomDetailValues.get(7).getValue() == null ? null : new BigDecimal(coBomDetailValues.get(7).getValue().toString().trim()));
                //反面点位
                String botLocation = (String) coBomDetailValues.get(8).getValue();

                if (StrKit.isBlank(detailItemCode)) {
                    detailMustField.add(i);
                } else {
                    String detailItemCodeId = buss.getProductExist(detailItemCode, dataAuth);
                    if (StrKit.isBlank(detailItemCodeId)) {

                        itemExists.add(detailItemCode);
                    } else {
                        coBomDetailVo.setItemCodeId(detailItemCodeId.trim());
                    }
                }
                if(StrKit.isNotBlank(version)) {
                    coBomDetailVo.setVersion(version);
                }
                if (StrKit.isBlank(productStep)) {
                    detailMustField.add(i);
                } else {
                    if (!codeMap.containsKey(productStep)) {
                        stepExists.add(productStep);
                    } else {
                        String productStepCode = (String) codeMap.get(productStep);
                        long lenght = productStepCode.length();
                        coBomDetailVo.setProductStep(productStepCode);
                    }
                }
                if (itemQty == null) {
                    detailMustField.add(i);
                } else {
                    coBomDetailVo.setItemQty(itemQty);
                }
                if (!StrKit.isBlank(topLocation)) {
                    if (containsFullWidthCharacters(topLocation)) {
                        angleExists.add(i + 2);
                    } else {
                        coBomDetailVo.setTopLocation(topLocation.trim());
                    }
                }
                if (!StrKit.isBlank(botLocation)) {
                    if (containsFullWidthCharacters(botLocation)) {
                        angleExists.add(i + 2);
                    } else {
                        coBomDetailVo.setTopLocation(botLocation.trim());
                    }
                }

                coBomDetailVoList.add(coBomDetailVo);



            }
        }
        coBomVo.setDetailList(coBomDetailVoList);
        //校验提醒
        if (mustFieldExist != null && mustFieldExist.size() > 0) {
            Object[] array = mustFieldExist.toArray();
            String join = StringUtils.join(array, ",");
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("请检查第%s行数据产品料号/产品版本等必输字段是否为空", "default_module" ,join));

        }
        if (detailMustField != null && detailMustField.size() > 0) {
            Object[] array = detailMustField.toArray();
            String join = StringUtils.join(array, ",");
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("请检查%s行主数据中的子数据第%s行数据用料阶别/主料料号/物料用量等必输字段是否为空","default_module",rowNumber, join));
        }
        if (angleExists != null && angleExists.size() > 0) {
            Object[] array = angleExists.toArray();
            String join = StringUtils.join(array, ",");
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("请检查%s行主数据中的子数据第%s行总点位/正面点位/反面点位请输入半角逗号","default_module", rowNumber,join));
        }
        if (productExists != null && productExists.size() > 0) {
            Object[] array = productExists.toArray();
            String join = StringUtils.join(array, ",");
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("产品料号:%s在当前组织机构下不存在",  "default_module",join));
        }
        if (stepExists != null && stepExists.size() > 0) {
            Object[] array = stepExists.toArray();
            String join = StringUtils.join(array, ",");
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("用料阶别:%s未在数据字典维护", "default_module" ,join));
        }
        if (itemExists != null && itemExists.size() > 0) {
            Object[] array = itemExists.toArray();
            String join = StringUtils.join(array, ",");
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("主料料号:%s在当前组织机构下不存在或者产品料号与主料号相同", "default_module" ,join));
        }

        //数据进行导入保存

        int count = buss.isExistBomVer(coBomVo.getItemCodeId(), coBomVo.getModelVer(), userPrincipal.getDataAuth());
        if (count > 0) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("产品料号已经存在的版本", "default_module"));
        }
        try {

            //新增bom信息
            CoBom b = new CoBom();
            b.setId(IdKit.fastSimpleUUID());
            b.setDataAuth(userPrincipal.getDataAuth());
            b.setDeptId(userPrincipal.getDeptId());
            b.setCreateUser(userPrincipal.getUserId());
            b.setCreateTime(DateKit.currentTime());
            b.setItemCodeId(coBomVo.getItemCodeId());
            b.setModelVer(coBomVo.getModelVer());
            b.setIsValid(coBomVo.getIsValid());
            b.setMemo(coBomVo.getMemo());
            b.setEditTime(DateKit.currentTime());
            b.setEditUser(userPrincipal.getUserId());
            buss.insertBomInfo(b);
            List < CoBomDetailVo > detailList = coBomVo.getDetailList();
            for (int i = 0; i < detailList.size(); i++) {
                CoBomDetailVo detail = detailList.get(i);
                //产品料号与主料号不能相同
                if (detail.getItemCodeId().equals(coBomVo.getItemCodeId())) {
                    //					transactionManager.rollback(transactionStatus);
                    throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("产品料号与主料号不能相同", "default_module"));
                }
                detail.setId(IdKit.fastSimpleUUID());
                detail.setDataAuth(userPrincipal.getDataAuth());
                detail.setDeptId(userPrincipal.getDeptId());
                detail.setCreateUser(userPrincipal.getUserId());
                detail.setCreateTime(DateKit.currentTime());
                detail.setBomId(b.getId());
                buss.insertBomDetail(detail);
            }
        } catch (Exception e) {
            // 事务回滚

            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), e.getMessage());
        }

        throw new ExtApiRejectException();

    }






    /**
     * 导入完成后执行，最后提交事务
     *
     * @param context 导入导出请求上下文
     * @param task    导入任务信息
     * @throws Exception
     */
    @Override
    public void importEnd(DataImportExportContext context, ImportTask task) throws Exception {
        super.importEnd(context, task);
    }

    /**
     * 批量操作db的批量数 默认1000
     *
     * @return
     */
    @Override
    public int writeDbBatchSize() {
        return super.writeDbBatchSize();
    }

    private boolean containsFullWidthCharacters(String checkString) {
        char[] checkArr = checkString.toCharArray();
        Pattern fullWidthPattern = Pattern.compile("[^\\x00-\\xff]");

        for (char c: checkArr) {
            String temp = String.valueOf(c);
            if (fullWidthPattern.matcher(temp).matches()) {
                return true;
            }
        }

        return false;
    }
}
