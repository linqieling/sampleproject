package moredev.wmsinfo.wmsmanage.stockmanagement.freezingmanagement.web.handler;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.more.buss.db.doctype.WmsDocType;
import com.more.buss.db.materialinfo.CoBom;
import com.more.fw.api.buss.wisform.DataImportExportContext;
import com.more.fw.api.buss.wisform.adapter.AbstractImportHandlerAdapter;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DynamicColValue;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.ImportTask;
import com.more.fw.api.buss.wisform.model.vo.dynamic.imexport.assets.ExcelRowData;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicImportHandler;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.MapKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItem;
import moredev.common.cls.command.MultilingualUtil;

/**
 *
 * @author 林桂辉 2024-03-29
 */
@DynamicImportHandler(pageCode = "pageSoldOutOrderInfo", areaCode = "idlew8uyv5e")
public class SoldOutOrderInfoImportHandler extends AbstractImportHandlerAdapter {
	private DaoSupport daoSupport = ServiceFacade.getDaoSupport();

	/**
	 * 预处理（该方法中平台未做事务，二开时可按需加事务）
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
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		Map<String, List<ExcelRowData>> children = rowData.getChildren();
		if (MapKit.isNotEmpty(children)) {
		    Set<String> keySet = children.keySet();
		    List<String> keyList = new ArrayList<>(keySet);	    
		    if (!keyList.isEmpty()) {
		        String firstKey = keyList.get(0);
		        List<ExcelRowData> list = children.get(firstKey);	        
		        for (ExcelRowData excelRowData : list) {
		            if (excelRowData != null) {
		               CoBom coBom = findModelCodeId(excelRowData,dataAuth);
		                excelRowData.putFinalColumnValue("modelCodeId", coBom.getId());
		                //wy 2024/4/29修改导入 与新增保持一致 产品ID 物料ID都存进item表里
						excelRowData.putFinalColumnValue("itemCodeId", coBom.getItemCodeId());
		            }
		        }
		    }
		}
		IWrapper<WmsDocType> wrapper = WrapperBuilder.create(WmsDocType.class);
		wrapper.eq(WmsDocType::getTypeSn, "DJ12").eq(WmsDocType::getDataAuth, dataAuth);
		WmsDocType wmsDocType = daoSupport.queryForBean(wrapper);
		if (wmsDocType != null) {
			rowData.putFinalColumnValue("isUploadErp", wmsDocType.getIsUploadErp());
		} else {
			rowData.putFinalColumnValue("isUploadErp", "N");
		}
		super.writeDbBefore(context, task, rowData);
	}

	/**
	 * 导入完成后执行，最后提交事务（该方法中平台未做事务，二开时可按需加事务）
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

	private CoBom findModelCodeId(ExcelRowData excelRowData,String dataAuth) {
		String modelCodeId = "";
		String modelVer = "";
		CoBom coBom;

		for (DynamicColValue dynamicColValue : excelRowData.getFinalColumnValues()) {
			String fieldUiSchemaKey = dynamicColValue.getFieldName();

			if (StrKit.equals(fieldUiSchemaKey, "modelCodeId")) {
				modelCodeId = StrKit.toString(dynamicColValue.getValue());
			}

			if (StrKit.equals(fieldUiSchemaKey, "modelVer")) {
				modelVer = StrKit.toString(dynamicColValue.getValue());
			}
		}

		if (StrKit.isNotBlank(modelCodeId) && StrKit.isNotBlank(modelVer)) {
			CoItem coItem = findCoItemByModelCodeIdAndModelVer(modelCodeId, modelVer,dataAuth);
   //wy修改导入 与新增保持一致 产品ID 物料ID都存进item表里
			if (coItem != null) {
				 coBom = findCoBomByItemCodeIdAndModelVer(coItem.getId(), modelVer,dataAuth);

				if (coBom ==null) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("产品料号不存在"));
				}
			} else {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						MultilingualUtil.handleLanguage("产品料号不存在"));
			}
		} else {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), MultilingualUtil.handleLanguage("产品料号不存在"));
		}

		return coBom;
	}

	private CoItem findCoItemByModelCodeIdAndModelVer(String modelCodeId, String modelVer, String dataAuth) {
		IWrapper<CoItem> cWrapper = WrapperBuilder.create(CoItem.class);
		cWrapper.eq(CoItem::getItemCode, modelCodeId).eq(CoItem::getDataAuth, dataAuth);
		CoItem coItem = daoSupport.queryForBean(cWrapper);
		return coItem;
	}

	private CoBom findCoBomByItemCodeIdAndModelVer(String itemCodeId, String modelVer, String dataAuth) {
		IWrapper<CoBom> cWrapper1 = WrapperBuilder.create(CoBom.class);
		cWrapper1.eq(CoBom::getItemCodeId, itemCodeId).eq(CoBom::getModelVer, modelVer).eq(CoBom::getDataAuth,
				dataAuth);
		CoBom coBom = daoSupport.queryForBean(cWrapper1);
		return coBom;
	}
}
