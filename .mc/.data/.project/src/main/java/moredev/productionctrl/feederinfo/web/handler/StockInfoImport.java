package moredev.productionctrl.feederinfo.web.handler;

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
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.common.enums.FeederSpecEnum;
import moredev.common.enums.FeederTypeEnum;
import moredev.productionctrl.feederinfo.model.entity.FeederChanelInfo;
import moredev.productionctrl.feederinfo.model.entity.FeederStockInfo;
import moredev.productionctrl.feederinfo.service.IFeederStockInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;


/**
 * FEEDER库存信息导入
 *
 * @author 林桂辉
 * 2023-05-31
 */
@DynamicImportHandler(pageCode = "pageStockInfo", areaCode = "tableStockInfo")
public class StockInfoImport extends AbstractImportHandlerAdapter {


    @Autowired
    private IFeederStockInfoService iFeederStockInfoService;

    private static final Logger LOGGER = LoggerFactory.getLogger(IFeederStockInfoService.class);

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
    public Map<Integer, String> readRowAfter(DataImportExportContext context, ImportTask task, int sheetIndex, int rowNumber, Map<Integer, String> originRowData) throws Exception {
        //if (rowNumber ==1) {
        //	throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),MultilingualUtil.handleLanguage("不符合条件"));
        //	}

        UserPrincipal userPrincipal = context.getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        String feederSn = originRowData.get(0);// 制具SN
        String feederId = originRowData.get(2);// feederId
        //feederSn 唯一性校验
        int feederSnCount = iFeederStockInfoService.getFeederStockInfoByFeederSn(feederSn, userPrincipal.getDataAuth());
        if (feederSnCount > 0) {
            throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),
                    ServiceFacade.getMessageSource().getProText("制具SN已存在" + feederSn, "default_module"));
        }
        if (StrKit.isNotBlank(feederId)) {
            int feederIdCount = iFeederStockInfoService.getFeederStockInfoByFeederId(feederId, userPrincipal.getDataAuth());
            if (feederIdCount > 0) {
                throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),
                        ServiceFacade.getMessageSource().getProText("该FeederId已存在" + feederId, "default_module"));
            }
        }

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
        List<DynamicColValue> finalColumnValues = rowData.getFinalColumnValues();
        Map<String, List<ExcelRowData>> children = rowData.getChildren();
        Integer rowNumber = rowData.getRowNumber();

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
//        super.writeDbBefore(context, task, rowData);
        // 2024/07/19 lj #39229 自定义导入
        // 主表
        List<DynamicColValue> originColumnValues = rowData.getOriginColumnValues();
        Integer rowNumber = rowData.getRowNumber();

        String id = IdKit.fastSimpleUUID();
        // FEEDER SN
        String feederSN = (String) originColumnValues.get(0).getValue();
        checkString(feederSN, rowNumber);
        // FEEDER类型
        String feederTypeString = (String) originColumnValues.get(1).getValue();
        checkString(feederTypeString, rowNumber);
        String feederType = Optional.ofNullable(FeederTypeEnum.getCodeByValue(feederTypeString))
                .orElseThrow(() -> new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("请检查%s行中FEEDER类型是否正确", "default_module", rowNumber)));
        // FEEDER_ID
        String feederId = (String) originColumnValues.get(2).getValue();
        // FEEDER规格
        String feederSpecString = (String) originColumnValues.get(3).getValue();
        checkString(feederSpecString, rowNumber);
        String feederSpec = Optional.ofNullable(FeederSpecEnum.getCodeByValue(feederSpecString))
                .orElseThrow(() -> new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("请检查%s行中FEEDER规格是否正确", "default_module", rowNumber)));

        // 生产日期
        String productDate = (String) originColumnValues.get(4).getValue();
        // 保养点数
        String maintainQtyString = (String) originColumnValues.get(5).getValue();
        checkString(maintainQtyString, rowNumber);
        // 使用周期上限
        String maxUseDayString = (String) originColumnValues.get(6).getValue();
        checkString(maxUseDayString, rowNumber);
        // 使用点数上限  
        String maxUseQtyString = (String) originColumnValues.get(7).getValue();
        checkString(maxUseQtyString, rowNumber);
        // 保养周期
        String maintainDayString = (String) originColumnValues.get(8).getValue();
        checkString(maintainDayString, rowNumber);
        // 提醒点数
        String remainQtyString = (String) originColumnValues.get(9).getValue();
        checkString(remainQtyString, rowNumber);
        // 提醒周期 
        String remainDayString = (String) originColumnValues.get(10).getValue();
        checkString(remainDayString, rowNumber);

        FeederStockInfo feederStockInfo = new FeederStockInfo();
        feederStockInfo.setId(id);
        feederStockInfo.setFeederSn(feederSN);
        feederStockInfo.setFeederType(feederType);
        feederStockInfo.setFeederId(feederId);
        feederStockInfo.setFeederSpec(feederSpec);
        feederStockInfo.setProductDate(stringConvertDate(productDate, rowNumber));
        feederStockInfo.setMaintainQty(stringConvertBigDecimal(maintainQtyString, rowNumber));
        feederStockInfo.setMaxUseDay(stringConvertBigDecimal(maxUseDayString, rowNumber));
        feederStockInfo.setMaxUseQty(stringConvertBigDecimal(maxUseQtyString, rowNumber));
        feederStockInfo.setMaintainDay(stringConvertBigDecimal(maintainDayString, rowNumber));
        feederStockInfo.setRemainQty(stringConvertBigDecimal(remainQtyString, rowNumber));
        feederStockInfo.setRemainDay(stringConvertBigDecimal(remainDayString, rowNumber));
        feederStockInfo.setStatus("1");

        // 根据FEEDER类型插入通道数据
        List<FeederChanelInfo> detailList = new ArrayList<>();
        // 单通道
        if ("1".equals(feederType)) {
            // 单(左)通道
            FeederChanelInfo feederChanelInfo = new FeederChanelInfo();
            feederChanelInfo.setFeederId(id);
            feederChanelInfo.setFeederSn(feederSN);
            feederChanelInfo.setChanelSn("1");
            feederChanelInfo.setChanelCode("A");
            detailList.add(feederChanelInfo);
            // 双通道
        } else if ("2".equals(feederType)) {
            // 单(左)通道
            FeederChanelInfo feederChanelInfo = new FeederChanelInfo();
            feederChanelInfo.setFeederId(id);
            feederChanelInfo.setFeederSn(feederSN);
            feederChanelInfo.setChanelSn("1");
            feederChanelInfo.setChanelCode("L");
            detailList.add(feederChanelInfo);

            // 右通道
            feederChanelInfo = new FeederChanelInfo();
            feederChanelInfo.setFeederId(id);
            feederChanelInfo.setFeederSn(feederSN);
            feederChanelInfo.setChanelSn("3");
            feederChanelInfo.setChanelCode("R");
            detailList.add(feederChanelInfo);
            // 三通道
        } else if ("3".equals(feederType)) {
            // 单(左)通道
            FeederChanelInfo feederChanelInfo = new FeederChanelInfo();
            feederChanelInfo.setFeederId(id);
            feederChanelInfo.setFeederSn(feederSN);
            feederChanelInfo.setChanelSn("1");
            feederChanelInfo.setChanelCode("L");
            detailList.add(feederChanelInfo);

            // 中通道
            feederChanelInfo = new FeederChanelInfo();
            feederChanelInfo.setFeederId(id);
            feederChanelInfo.setFeederSn(feederSN);
            feederChanelInfo.setChanelSn("2");
            feederChanelInfo.setChanelCode("M");
            detailList.add(feederChanelInfo);

            // 右通道
            feederChanelInfo = new FeederChanelInfo();
            feederChanelInfo.setFeederId(id);
            feederChanelInfo.setFeederSn(feederSN);
            feederChanelInfo.setChanelSn("3");
            feederChanelInfo.setChanelCode("R");
            detailList.add(feederChanelInfo);
        } else {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("请检查%s行中FEEDER类型是否正确", "default_module", rowNumber));
        }
        try {
            ServiceFacade.getDaoSupport().insert(feederStockInfo);
            ServiceFacade.getDaoSupport().insertBatch(detailList);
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

    /**
     * 校验是否为空
     *
     * @param param
     * @param rowNumber
     */
    private void checkString(String param, Integer rowNumber) {
        if (StrKit.isEmpty(param) || StrKit.isBlank(param)) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("请检查%s行中必输字段是否为空", "default_module", rowNumber));
        }
    }

    /**
     * 字符串转数值
     *
     * @param param
     * @param rowNumber
     * @return
     */
    private BigDecimal stringConvertBigDecimal(String param, Integer rowNumber) {
        BigDecimal result;
        try {
            result = new BigDecimal(param.trim());
        } catch (Exception e) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("请检查%s行中数值字段是否正确", "default_module", rowNumber));
        }
        BigDecimal integerPart = result.stripTrailingZeros();
        if (!(integerPart.compareTo(BigDecimal.ZERO) > 0) || !result.toPlainString().equals(integerPart.toPlainString())) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("请检查%s行中数值字段是否为正整数", "default_module", rowNumber));
        }
        return result;
    }

    /**
     * 字符串转日期
     *
     * @param param
     * @param rowNumber
     * @return
     */
    private Date stringConvertDate(String param, Integer rowNumber) {
        if (StrKit.isEmpty(param) || StrKit.isBlank(param)) {
            return null;
        }
        Date date;
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
            date = dateFormat.parse(param.trim());
        } catch (Exception e) {
            throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource().getProText("请检查%s行中时间字段是否正确", "default_module", rowNumber));
        }
        return date;
    }

}