package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.web.handler;

import com.more.fw.api.buss.wisform.DataImportExportContext;
import com.more.fw.api.buss.wisform.adapter.AbstractImportHandlerAdapter;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicColValue;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.ImportTask;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.assets.ExcelRowData;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicImportHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.FixtureInfoService;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;

/**
 *
 * @author zxm 2023-05-29
 */
@DynamicImportHandler(pageCode = "pageFixtureStockInfoIndex", areaCode = "tableFixtureStockInfoIndex")
public class FixtureStockInfoImports extends AbstractImportHandlerAdapter {

	@Autowired
	FixtureInfoService fixtureInfoService;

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
	public Map<Integer, String> readRowAfter(DataImportExportContext context, ImportTask task, int sheetIndex,
			int rowNumber, Map<Integer, String> originRowData) throws Exception {
		// DeviceService deviceService = new DeviceService();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		String fixtureItemSn = "'" + originRowData.get(0) + "'";// 制具SN
		// 判断导入的SN是否已存在
		Map<String, Object> tempMap = fixtureInfoService.getFixtureStockInfoByItemSn(fixtureItemSn, dataAuth);
		if (tempMap != null && !tempMap.isEmpty()) {
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),
					fixtureItemSn + ServiceFacade.getMessageSource().getProText("已存在", "default_module"));
		}
		String itemSn = null;// 制具SN
		String itemCode = null;// 制具料号
		String productDate = null;// 生产日期
		String supCode = null;// 供应商编码
		String poDoc = null;// 采购单
		String tensionLt = null;// 左上张力
		String tensionLb = null;// 左下张力
		String tensionC = null;// 中心张力
		String tensionRt = null;// 右上张力
		String tensionRb = null;// 右下张力
		String controlType = null;// 管控规则方式
		String maxUseCount = null;//最大使用次数
		String maxUseCycle = null;//使用周期上限
		String maintainCount = null;//保养次数
		String maintainCycle = null;//保养周期
		String remindCount = null;//保养提醒次数
		String remindDay = null;//保养提醒天数
		String isInQc = null;// 入库检验管控
		String inOnlineQc = null;// 上线前QC检验管控
		String checkSnRule = null;// 条码规则
		String status = "2";// 状态 数据字典:FIXTURE_STATUS
		String testStatus = "";
		
		itemSn = originRowData.get(0);// 制具SN
		Map<String, Object> inQcMap = null;
		Map<String, Object> inOnlineQcMap = null;
		itemCode = originRowData.get(1);// 制具料号
		Map<String, Object> itemCodeMap = fixtureInfoService.getFixtureItemByCode(itemCode, dataAuth);
		if(itemCodeMap == null || itemCodeMap.isEmpty()) {
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),
					ServiceFacade.getMessageSource().getProText("制具料号不存在", "default_module"));
		}
		String itemCodeId = itemCodeMap.get("ITEM_CODE_ID").toString();// 制具料号ID
		
		// 根据辅料料号获取条码检验和生成规则
		if (itemCodeMap != null && !itemCodeMap.isEmpty()) {
			if (itemCodeMap.get("SN_CHECK_RULE") != null) {
				checkSnRule = itemCodeMap.get("SN_CHECK_RULE").toString();
			}
		}
		// 校验条码规则
        // 2024.4.26 hesh 修复bug编号 38700
		if (StrKit.isBlank(checkSnRule)) {
			Map<String, Object> tempMapRule = fixtureInfoService.getDefaultCheckRule(dataAuth);
			if (tempMapRule == null || tempMapRule.isEmpty()) {
				throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),
						ServiceFacade.getMessageSource().getProText("未配置编码校验规则", "default_module"));
			} else {
				checkSnRule = tempMapRule.get("ID").toString();
			}
		}
		String res = fixtureInfoService.checkSnByProcedure(dataAuth, itemSn, checkSnRule);
		if (!"OK".equals(res)) {
			throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(), res);
		}
		//管控规则方式
		controlType = originRowData.get(14);//管控规则方式
		if ("按物料规则".equals(controlType)) {
			 maxUseCount = StrKit.toString(itemCodeMap.get("MAX_USE_COUNT"));//最大使用次数			
			 maxUseCycle = StrKit.toString(itemCodeMap.get("MAINTAIN_CYCLE"));//使用周期上限
			 maintainCount = StrKit.toString(itemCodeMap.get("MAINTAIN_COUNT"));//保养次数
			 maintainCycle = StrKit.toString(itemCodeMap.get("MAINTAIN_CYCLE"));//保养周期
			 remindCount = StrKit.toString(itemCodeMap.get("REMIND_COUNT"));//保养提醒次数
			 remindDay = StrKit.toString(itemCodeMap.get("REMIND_DAY"));//保养提醒天数
			 isInQc = StrKit.toString(itemCodeMap.get("IS_IN_QC"));// 入库检验管控
			 inOnlineQc = StrKit.toString(itemCodeMap.get("IN_ONLINE_QC"));// 上线前QC检验管控
             originRowData.put(15, maxUseCount);
             originRowData.put(16, maxUseCycle);
             originRowData.put(17, maintainCount);
             originRowData.put(18, maintainCycle);
             originRowData.put(19, remindCount);
             originRowData.put(20, remindDay);
             originRowData.put(21, isInQc);
             originRowData.put(22, inOnlineQc);			 
		}else {			
			isInQc = originRowData.get(21);// 入库检验管控
			inOnlineQc = originRowData.get(22);// 上线前QC检验管控
			if ("Y".equals(isInQc)) {
				inQcMap = fixtureInfoService.getIsInQc(itemCodeId);
				// 校验库位是否有数据
				if (Integer.valueOf(String.valueOf(inQcMap.get("CON"))) <= 0) {
					throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),
							ServiceFacade.getMessageSource().getProText("开启入库检验管控，入库检验项目不能为空", "default_module"));
				}
			}
			if ("Y".equals(inOnlineQc)) {
				inOnlineQcMap = fixtureInfoService.getInOnlineQc(itemCodeId);
				// 校验库位是否有数据
				if (Integer.valueOf(String.valueOf(inOnlineQcMap.get("CON"))) <= 0) {
					throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),
							ServiceFacade.getMessageSource().getProText("开启上线前QC检验管控，上线前检验项目不能为空", "default_module"));
				}
			}
			
		}
		
		
		int itemSnNum = 1;
		// 若采购单不为空 则修改采购单接收数量
		poDoc = originRowData.get(4);
		String poDetailId = "";
		/*if (!"".equals(poDoc)) {
			int planNum = 0;
			int receiveNum = 0;
			List<Map<String, Object>> tempList = fixtureInfoService.getPoNum(poDetailId, itemCodeId, dataAuth);
			if (tempList != null && !tempList.isEmpty()) {
				planNum = Integer.parseInt(tempList.get(0).get("PLAN_NUM").toString());
				receiveNum = Integer.parseInt(tempList.get(0).get("RECEIVE_NUM").toString());
			} else {
				throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),
						ServiceFacade.getMessageSource().getProText("采购单不存在", "default_module"));
			}
			if (receiveNum + itemSnNum > planNum) {
				throw new ExtApiException(ResponseCode.SERVER_ERROR.getCode(),
						ServiceFacade.getMessageSource().getProText("采购单接收数量超过计划数量", "default_module"));
			}
			if (!"Y".equals(isInQc)) {// 如果为入库检验，则不将接收数量存入采购单中
				fixtureInfoService.editPodetail(1, poDetailId, itemCodeId, dataAuth);
				fixtureInfoService.editPoInfoStatus("2", poDetailId, dataAuth);
			}
		}*/
		if ("Y".equals(isInQc)) {
			status = "未在库";
			testStatus = "1";
		} else {
			status = "在库";
		}
		originRowData.put(23, status);//状态
		originRowData.put(24, DateKit.currentTime().toString());//入库时间
		originRowData.put(25, userPrincipal.getUserId());//入库人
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
	public ExcelRowData convertRowDataAfter(DataImportExportContext context, ImportTask task, ExcelRowData rowData)
			throws Exception {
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
		List<DynamicColValue>  list =rowData.getFinalColumnValues();
		//String itemSn=  list.get(0).getValue().toString();
		//String itemSnName= list.get(0).getFieldName();
		super.writeDbBefore(context, task, rowData);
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
}
