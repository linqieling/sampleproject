package moredev.configinfo.applicationconfiguration.standardworking.web.handler;

import java.util.List;
import java.util.Map;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.configinfo.applicationconfiguration.standardworking.model.entity.CoStandardTime;
import moredev.configinfo.applicationconfiguration.standardworking.service.CoStandardTimeService;

@DynamicUpdateHandler(pageCode = "pageCoStandardTimeEdit", areaCode = "blockCoStandardTimeEdit")
public class EditStandardTime extends AbstractUpdateHandlerAdapter
{
	/**
	 * 数据接收处理,可以得到浏览器提交的body参数 <br/>
	 * 可以做一些Http的头部校验
	 *
	 * @param context 请求上下文
	 * @return requestBody请求体
	 * @throws Exception 异常
	 */
	@Override
	public String dataAccept(OpenRequestContext context) throws Exception
	{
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
	public List<UpdateForm> dataBind(OpenRequestContext context, String requestBody) throws Exception
	{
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
	public List<UpdateFormDomain> convertToDomain(OpenRequestContext context, List<UpdateForm> formList) throws Exception
	{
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
	public void dataValidate(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception
	{
		super.dataValidate(context, formList, domainList);
	}

	/**
	 * 数据权限处理 <br/>
	 * 验证操作的数据模型是否在页面数据源之内 <br/>
	 * 验证操作的字段是否在列权限范围内 <br/>
	 * 验证操作的数据是否在行权限范围内
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @throws Exception 异常
	 */
	@Override
	public void dataPermission(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception
	{
		super.dataPermission(context, formList, domainList);
	}

	/**
	 * 数据修改处理 <br/>
	 * 将领域对象保存数据库，如果是主子表，强制调整子表关联字段值等于主表关联字段值
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @return 成功返回200，不返回对象
	 * @throws Exception 异常
	 */
	@Override
	public Object update(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception
	{
		UpdateFormDomain updateFormDomain = domainList.get(0);
		CoStandardTime coStandardTime = (CoStandardTime) updateFormDomain.getDomain();
		String productSide = coStandardTime.getProductSide(); // 生产面别
		String productStep = coStandardTime.getProductStep(); // 生产阶别
		String areaSn = coStandardTime.getAreaSn(); // 线别
		String areaType = coStandardTime.getAreaType();//区域类型
		String id = coStandardTime.getId();
		String trackType = coStandardTime.getTrackType();// SMT轨道
		String isSchedule = coStandardTime.getIsSchedule(); // 排程标志
		String modelCodeId = coStandardTime.getModelCodeId(); // 物料料号
		String dataAuth = context.getUserPrincipal().getDataAuth();
		CoStandardTimeService coStandardTimeService = new CoStandardTimeService();
		String itemCodeId = coStandardTimeService.queryItemId(modelCodeId);
		if (StrKit.isBlank(isSchedule))
		{
			isSchedule = "N";
		}

		// 非SMT阶别 面别只能为单面
		if (productStep.equals("2") || productStep.equals("3") || productStep.equals("4"))
		{
			if (productSide.equals("1") || productSide.equals("2") || productSide.equals("3"))
			{
				return Result.fail(ServiceFacade.getMessageSource().getProText("非SMT阶别，只能存在单面的面别", "default_module"));
			}
		}
		List<Map<String, Object>> queryStandardTime = coStandardTimeService.queryStandardTime(id,areaType, productStep, productSide, itemCodeId, areaSn, trackType, dataAuth);
		if (queryStandardTime.size() > 0)
		{
			return Result.fail(ServiceFacade.getMessageSource().getProText("同阶别、同料号、同面别、同线别、同轨道只能存在一笔数据", "default_module"));
		}

		// 20180627 同个机种下 单面 只能选择单面 阴阳面也是 正面反面可以选则正反
		// 只有SMT阶别有三种情况
		if (productStep.equals("1"))
		{
			List<Map<String, Object>> listMa = coStandardTimeService.queryStandardTime(id, areaType,productStep, null, itemCodeId, null, null, dataAuth);
			if (null != listMa && !listMa.isEmpty())
			{
				String face = StrKit.toString(listMa.get(0).get("PRODUCT_SIDE"));// 0-单面;1-正面;2-反面;3-阴阳面
				if (productSide.equals("0") || productSide.equals("3"))
				{
					if (!productSide.equals(face))
					{
						return Result.fail(ServiceFacade.getMessageSource().getProText("该物料下已经维护了其他面别", "default_module"));
					}
				}
				if (productSide.equals("1") || productSide.equals("2"))
				{
					if (face.equals("0") || face.equals("3"))
					{
						return Result.fail(ServiceFacade.getMessageSource().getProText("该物料下已经维护了其他面别", "default_module"));
					}
				}

			}
		}

		// 只能有一个计算排程
		if (isSchedule.equals("Y"))
		{
			List<Map<String, Object>> listMaps = coStandardTimeService.queryStandardTime(id, areaType,productStep, productSide, itemCodeId, null, null, dataAuth);
			if (null != listMaps && !listMaps.isEmpty())
			{
				int length = listMaps.size();
				for (int i = 0; i < length; i++)
				{
					if (StrKit.toString(listMaps.get(i).get("IS_SCHEDULE")).equals("Y"))
					{
						return Result.fail(ServiceFacade.getMessageSource().getProText("同个机种,生产阶别,面别只允许存在一个排程计算标记", "default_module"));
					}
				}
			}
		}
		return super.update(context, formList, domainList);

	}
}
