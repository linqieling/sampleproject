package moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.web.handler;

import java.math.BigDecimal;
import java.util.List;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;

import cn.hutool.core.util.StrUtil;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.model.entity.WmsArea;
import moredev.baseinfo.configurationcenter.warehouse.warehouseinformation.service.WmsAreaService;

@DynamicUpdateHandler(pageCode = "pageStockEdit",areaCode = "blockStockEdit")
public class AreaUpdateHandler extends AbstractUpdateHandlerAdapter {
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
	public List<UpdateForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {
		return super.dataBind(context, requestBody);
	}
	/**
	* 数据转换处理，可以得到由视图对象转化的领域对象
	* <br/>可以调整保存到数据库中的数据格式，比如视图对象中是数组对象保存到数据库中是以逗号（，）分割的字符串
	*
	* @param context  请求上下文
	* @param formList 视图对象
	* @return 领域对象
	* @throws Exception 异常
	*/
	@Override
	public List<UpdateFormDomain> convertToDomain(OpenRequestContext context, List<UpdateForm> formList) throws Exception {
		return super.convertToDomain(context, formList);
	}
	/**
	* 数据有效性校验处理
	* <br/>验证视图对象的值是否符合控件配置的校验、xss校验、字段长度，系统跳过指定的不需要验证的字段和系统默认字段
	* <br/>可以调整需要跳过的验证的字段，不需要xss验证的字段
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	*/
	@Override
	public void dataValidate(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
		super.dataValidate(context, formList, domainList);
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		WmsAreaService wmsAreaService = new WmsAreaService();
		for (UpdateFormDomain updateFormDomain : domainList) {
			BaseDomain domain = updateFormDomain.getDomain();
			if (domain instanceof WmsArea) {
				WmsArea wmsArea = (WmsArea) domain;
				if(StrUtil.isNotEmpty(wmsArea.getAreaMemo())) {
					byte[] areaToByte = wmsArea.getAreaMemo().getBytes();
					if(areaToByte.length > 500) {
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),"备注:字段长度超过数据库所设置的值(166字)");
					}
				}
				String storageType = wmsArea.getStorageType();
				String areaType = wmsArea.getAreaType();
				if ("3".equals(areaType) && "1".equals(storageType)) { // 仓库类型为库位且 货架类型是电子货架 需要校验货架硬体编码
					String superiorId = wmsArea.getSuperiorId();
					String shelfSn = wmsArea.getShelfSn();
//					String areaSn = wmsArea.getAreaSn();
					String areaId = wmsArea.getId();
					wmsAreaService.validateShelfSn(dataAuth, superiorId, shelfSn, areaId);
				}
			}
		}
	}
	/**
	* 数据权限处理
	* <br/> 验证操作的数据模型是否在页面数据源之内
	* <br/> 验证操作的字段是否在列权限范围内
	* <br/> 验证操作的数据是否在行权限范围内
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	*/
	@Override
	public void dataPermission(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
		super.dataPermission(context, formList, domainList);
	}
	/**
	* 数据修改处理
	* <br/> 将领域对象保存数据库，如果是主子表，强制调整子表关联字段值等于主表关联字段值
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @return 成功返回200，不返回对象
	* @throws Exception 异常
	*/
	@Override
	public Object update(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		WmsAreaService wmsAreaService = new WmsAreaService();
		for (UpdateFormDomain updateFormDomain : domainList) {
			BaseDomain domain = updateFormDomain.getDomain();
			if (domain instanceof WmsArea) {
				WmsArea wmsArea = (WmsArea) domain;
				dataAuth = wmsArea.getDataAuth();
				String areaType = wmsArea.getAreaType();
				String areaId = wmsArea.getId();
				String areaSn = wmsArea.getAreaSn();
				if ("3".equals(areaType)) {
					String shelfSn = wmsArea.getShelfSn();
					BigDecimal lampSeq = wmsArea.getLampSeq();
					if (null != lampSeq) {
					// 删除灯信息后重新添加
						wmsAreaService.deleteAreaLamp(areaId, dataAuth);
						wmsAreaService.addLamps(dataAuth, userPrincipal.getUserId(), areaId, shelfSn, dataAuth,
								lampSeq.intValue(),areaSn);
					}
				}
				String relateOrderset = wmsArea.getRelateOrderset();
				String areaName = wmsArea.getAreaName();
				// 更新工作中心等信息
				wmsAreaService.updateWorkStationNameByAreaSn(areaSn, areaName, dataAuth);
				wmsAreaService.updateWorkStationCmdInfoByAreaSn(relateOrderset, areaSn, dataAuth);
			}
		}
		return super.update(context, formList, domainList);
	}
}
