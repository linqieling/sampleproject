package moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.web.handler;

import java.util.List;

import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractDeleteHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.DeleteFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DeleteForm;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicDeleteHandler;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;

import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.service.WmsAreaService;


@DynamicDeleteHandler(pageCode = "pageAreaList",areaCode = "blockAreaList")
public class AreaDeleteHandler extends AbstractDeleteHandlerAdapter{
	DaoSupport daoSupport = ServiceFacade.getDaoSupport();
	/**
	* 数据接收处理,可以得到浏览器提交的body参数
	* <br/>可以做一些Http的头部校验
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
	* 数据绑定处理，可以得到由body参数转化的视图对象
	* <br/>可以对请求的数据做些处理，比如根据一些条件进行增减
	*
	* @param context     请求上下文
	* @param requestBody 请求体
	* @return 视图对象
	* @throws Exception 异常
	*/
	@Override
	public List<DeleteForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {
		return super.dataBind(context, requestBody);
	}
	/**
	* 数据转换处理，可以得到由视图对象转化的领域对象
	*
	* @param context  请求上下文
	* @param formList 视图对象
	* @return 领域对象
	* @throws Exception 异常
	*/
	@Override
	public List<DeleteFormDomain> convertToDomain(OpenRequestContext context, List<DeleteForm> formList)
			throws Exception {
		return super.convertToDomain(context, formList);
	}
	/**
	* 数据权限处理
	* <br/> 验证操作的数据模型是否在页面数据源之内
	* <br/> 验证操作的数据是否在行权限范围内
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	*/
	@Override
	public void dataPermission(OpenRequestContext context, List<DeleteForm> formList, List<DeleteFormDomain> domainList)
			throws Exception {
		super.dataPermission(context, formList, domainList);
	}
	/**
	* 数据删除处理
	* <br/> 将领域对象删除，如果页面数据源有关联表，删除主表时级联删除子表数据
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @return 结果
	* @throws Exception 异常
	*/
	@Override
	public Object delete(OpenRequestContext context, List<DeleteForm> formList, List<DeleteFormDomain> domainList)
			throws Exception {
//		DaoSupport daoSupport = ServiceFacade.getDaoSupport();
		WmsAreaService wmsAreaService = new WmsAreaService();
		//
		for (DeleteFormDomain deleteFormDomain : domainList) {
			String id = deleteFormDomain.getDomain().getId();
			//查询该仓库，库区，库位底下是否有库存
			IWrapper<WmsArea> wp = WrapperBuilder.create(WmsArea.class);
			wp.eq(WmsArea::getId, id);
			WmsArea mainArea = daoSupport.queryForBean(wp);
			//仓库
			if("1".equals(mainArea.getAreaType())) {
				IWrapper<WmsStockInfo> wi = WrapperBuilder.create(WmsStockInfo.class);
				wi.eq(WmsStockInfo::getWhId, id);
				wi.gte(WmsStockInfo::getItemQty, 0);
				List<WmsStockInfo> wmsAreaList = daoSupport.findAll(wi);
				if(null != wmsAreaList && wmsAreaList.size() > 0) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("该仓库底下存在库存，不可删除", "config_info"));
				}
			//库区
			}else if ("2".equals(mainArea.getAreaType())) {
				IWrapper<WmsStockInfo> wi = WrapperBuilder.create(WmsStockInfo.class);
				wi.eq(WmsStockInfo::getDistrictId, id);
				wi.gte(WmsStockInfo::getItemQty, 0);
				List<WmsStockInfo> wmsAreaList = daoSupport.findAll(wi);
				if(null != wmsAreaList && wmsAreaList.size() > 0) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("该仓库底下存在库存，不可删除", "config_info"));
				}
			//库位
			}else if ("3".equals(mainArea.getAreaType())) {
				IWrapper<WmsStockInfo> wi = WrapperBuilder.create(WmsStockInfo.class);
				wi.eq(WmsStockInfo::getStorageId, id);
				wi.gte(WmsStockInfo::getItemQty, 0);
				List<WmsStockInfo> wmsAreaList = daoSupport.findAll(wi);
				if(null != wmsAreaList && wmsAreaList.size() > 0) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("该仓库底下存在库存，不可删除", "config_info"));
				}
			}
			
			
			IWrapper<WmsArea> qWrapper = WrapperBuilder.create(WmsArea.class);
			qWrapper.eq(WmsArea::getSuperiorId, id);
			List<WmsArea> wmsAreaList = daoSupport.findAll(qWrapper);
			if(null != wmsAreaList && wmsAreaList.size()>0) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("存在下级数据，不可删除", "config_info"));
			}
		}
		for (DeleteFormDomain deleteFormDomain : domainList) {
			String id = deleteFormDomain.getDomain().getId();
			WmsArea area = wmsAreaService.find(id, WmsArea.class);
			String areaId = area.getId();
			String areaSn = area.getAreaSn();
			String dataAuth = area.getDataAuth();
			wmsAreaService.deleteAreaTree(areaId, dataAuth);
			wmsAreaService.deleteWorkStationInfo(areaSn, dataAuth);
		}
		return super.delete(context, formList, domainList);
	}
}