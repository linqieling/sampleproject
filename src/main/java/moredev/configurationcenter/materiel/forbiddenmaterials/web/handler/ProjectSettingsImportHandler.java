package moredev.configurationcenter.materiel.forbiddenmaterials.web.handler;

import com.more.buss.db.supcusinfo.CoCustomer;
import com.more.buss.db.supcusinfo.CoSupplier;
import com.more.buss.db.testitemsetting.QmTestItemSetting;
import com.more.buss.db.testitemsetting.QmTestItemSettingSub;
import com.more.fw.api.buss.wisform.DataImportExportContext;
import com.more.fw.api.buss.wisform.adapter.AbstractImportHandlerAdapter;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.ImportTask;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.assets.ExcelRowData;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicImportHandler;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import io.jsonwebtoken.lang.Collections;

import java.lang.reflect.Field;
import java.math.BigDecimal;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;

import java.util.List;
import java.util.Map;

/**
 *
 * @author 蔡韩生 2023-02-06
 */
@DynamicImportHandler(pageCode = "pageTestItemConfig", areaCode = "block_grta9fuxj7k")
public class ProjectSettingsImportHandler extends AbstractImportHandlerAdapter {
	private String string;
//	private static final Logger LOGGER = LoggerFactory.getLogger(ProjectSettingsImportHandler.class);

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

	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	@Override
	public ExcelRowData convertRowDataAfter(DataImportExportContext context, ImportTask task, ExcelRowData rowData)
			throws Exception {
		ExcelRowData convertRowDataAfter = super.convertRowDataAfter(context, task, rowData);
		// 组织机构
		String dataAuth = context.getUserPrincipal().getDataAuth();
		QmTestItemSetting fieldValue = (QmTestItemSetting) getFieldValue(rowData);
		
		// 2024.4.15  hesh bug编号37713
		int rowNumber = rowData.getRowNumber();
		//主表导入字段校验
		String settingType = fieldValue.getSettingType(); //设置类型
	    String testStep = fieldValue.getTestStep(); //检验阶别
	    String itemCodeId = fieldValue.getItemCodeId(); //物料料号ID
		String itemGenre = fieldValue.getItemGenre();//物料分组
		String custId = fieldValue.getCustId(); //客户编号
		String supplierId = fieldValue.getSupplierId(); //供应商编号
		String itemModel = fieldValue.getItemModel(); // 机型
		String groupCode = fieldValue.getGroupCode(); // 工序
		
		StringBuffer errMsg = new StringBuffer();
		//检验项目设置类型等字段值 过滤必填项 
		//0.物料料号 1. 物料分组 2.物料料号和供应商 3.物料分组和供应商 4.产品料号 5.机型 6.产品料号和客户 7.机型和客户 8.产品料号和工序 9.机型和工序 
		if ("0".equals(settingType) || "0".equals(settingType) || "2".equals(settingType) || "4".equals(settingType) || "6".equals(settingType)
				 || ("8".equals(settingType) && !"4".equals(testStep))) {
			if(StrKit.isEmpty(itemCodeId)) {
				errMsg.append(ServiceFacade.getMessageSource().getProText("物料料号不为空,", "default_module"));
			}
		}
		if ("1".equals(settingType) || "3".equals(settingType)) {
			if(StrKit.isEmpty(itemGenre)) {
				errMsg.append(ServiceFacade.getMessageSource().getProText("物料分组不为空,", "default_module"));
			}
		}
		if ("2".equals(settingType) || "3".equals(settingType)) {
			if(StrKit.isEmpty(supplierId)) {
				errMsg.append(ServiceFacade.getMessageSource().getProText("供应商编号不为空,", "default_module"));
			}
		}
		if ("5".equals(settingType) || "7".equals(settingType) || "9".equals(settingType)) {
			if(StrKit.isEmpty(itemModel)) {
				errMsg.append(ServiceFacade.getMessageSource().getProText("机型不为空,", "default_module"));
			}
		} 
		if ("6".equals(settingType) || "7".equals(settingType)) {
			if(StrKit.isEmpty(custId)) {
				errMsg.append(ServiceFacade.getMessageSource().getProText("客户编号不为空,", "default_module"));
			}
		}
		if ("8".equals(settingType) || "9".equals(settingType) || "4".equals(testStep)) {
			if(StrKit.isEmpty(groupCode)) {
				errMsg.append(ServiceFacade.getMessageSource().getProText("工序不为空,", "default_module"));
			}
		}
		// 物料料号
		if(StrKit.isNotEmpty(itemCodeId)) {
			String sql = "select id from T_CO_ITEM where id = ?  and DATA_AUTH=? ";
			String[] arr = { itemCodeId, dataAuth };
	
			CoItem coItem = daoSupport.queryForBean(sql, arr, CoItem.class);
			if (coItem == null) {
				errMsg.append(ServiceFacade.getMessageSource().getProText("物料信息不存在", "default_module"));
			}else {
				fieldValue.setItemCodeId(coItem.getId());
			}
		}
		// 客户编码
		if(StrKit.isNotEmpty(custId)) {
			String customerSql = "select id from T_CO_CUSTOMER where CUST_CODE=? and DATA_AUTH=?";
			String[] arr1 = { custId, dataAuth };
			CoCustomer customer = daoSupport.queryForBean(customerSql, arr1, CoCustomer.class);
			if (customer == null) {
				errMsg.append(ServiceFacade.getMessageSource().getProText("客户信息不存在", "default_module"));
			}else {
				fieldValue.setCustId(customer.getId());
			}
		}

		// 供应商编码
		if(StrKit.isNotEmpty(supplierId)) {
			String supplierNoSql = "select id from T_CO_SUPPLIER where SUPPLIER_CODE=? and DATA_AUTH= ?";
			CoSupplier supplier = daoSupport.queryForBean(supplierNoSql, new Object[] { supplierId, dataAuth },
					CoSupplier.class);
			if (supplier == null) {
				errMsg.append(ServiceFacade.getMessageSource().getProText("供应商信息不存在", "default_module"));
			}else {
				fieldValue.setSupplierId(supplier.getId());
			}
		}

		String testRange = "";  // 值域
		String maxValue = ""; // 上限值固定值
		BigDecimal minValue = null; // 下限
		String testItemSn = ""; //检验项目代码
		//子表导入字段校验
		Map < String, List < ExcelRowData >> children = rowData.getChildren();
		if(MapKit.isNotEmpty(children)){
			for(String key : children.keySet()) {
				List < ExcelRowData > list = children.get(key);
				if(!Collections.isEmpty(list)) {
					for(ExcelRowData subRowData : list) {
						QmTestItemSettingSub settingSub = (QmTestItemSettingSub)getFieldValue(subRowData);
						testRange = settingSub.getTestRange();
						maxValue = settingSub.getMaxValue();
						minValue = settingSub.getMinValue();
						testItemSn = settingSub.getTestItemSn();
						if("0".equals(testRange)) {
							if(StrKit.isBlank(maxValue) || minValue == null) {
								errMsg.append(ServiceFacade.getMessageSource().getProText("详情信息检验项目代码为%s,上限值固定值或下限不存在", "default_module", testItemSn));
							}
							
						}else if("1".equals(testRange)) {
							if(maxValue == null) {
								errMsg.append(ServiceFacade.getMessageSource().getProText("详情信息检验项目代码为%s,上限不存在", "default_module", testItemSn));
							}
						}
					}
				}
			}
		}
		if(StrKit.isNotEmpty(errMsg.toString())) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText(errMsg.toString().substring(0, errMsg.length()-1), "default_module"));
		}
		return convertRowDataAfter;
	}

	public Object getFieldValue(ExcelRowData rowData) throws Exception {

		Class<? extends ExcelRowData> clazz = rowData.getClass();
		Field[] declaredFields = clazz.getDeclaredFields();
		Object object = null;
		for (Field field : declaredFields) {
			field.setAccessible(true);
			if (field.getName().toUpperCase().equals("domain".toUpperCase())) {
				object = field.get(rowData);
				break;
			}
		}
		return object;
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
