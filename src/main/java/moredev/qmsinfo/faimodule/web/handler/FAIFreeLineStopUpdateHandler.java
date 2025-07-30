package moredev.qmsinfo.faimodule.web.handler;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import moredev.productionctrl.productioncontrol.wipstoptime.model.entity.WipStopTimeInfo;
import moredev.qmsinfo.faimodule.model.entity.QmFaiDocInfo;
import moredev.qmsinfo.qualityrestriction.dao.BussFAIInspection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
/**
*
* @author nyj
* 2023-03-16
*/
@DynamicUpdateHandler(pageCode = "pageFreeLineStop",areaCode = "blockFreeLineStopForm")
public class FAIFreeLineStopUpdateHandler extends AbstractUpdateHandlerAdapter {

	private static final Logger LOGGER = LoggerFactory.getLogger(FAIFreeLineStopUpdateHandler.class);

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
		// 组织机构
		UserPrincipal userPrincipal = context.getUserPrincipal();
		for (UpdateFormDomain updateFormDomain : domainList) {
			BaseDomain baseDomain = updateFormDomain.getDomain();
			// 得到持久化的domain对象
			QmFaiDocInfo qmFaiDocInfo = (QmFaiDocInfo) baseDomain;
			if (StrKit.isNotBlank(qmFaiDocInfo.getRelieveMemo())) {
				qmFaiDocInfo.setIsStop("N");
				qmFaiDocInfo.setRelieveTime(new Date());
				qmFaiDocInfo.setRelieveUser(userPrincipal.getUserId());
			}
			QmFaiDocInfo qmFaiDocInfoAll = BussFAIInspection.getQmFaiDocInfoById(qmFaiDocInfo.getId());
			WipStopTimeInfo wipStopTimeInfo = new WipStopTimeInfo();
			wipStopTimeInfo.setId(IdKit.simpleUUID());
			wipStopTimeInfo.setDataAuth(userPrincipal.getDataAuth());
			wipStopTimeInfo.setDeptId(userPrincipal.getDeptId());
			wipStopTimeInfo.setCreateTime(new Date());
			wipStopTimeInfo.setCreateUser(userPrincipal.getUserId());
			wipStopTimeInfo.setAreaId(qmFaiDocInfoAll.getAreaId());
			wipStopTimeInfo.setMemo(qmFaiDocInfoAll.getMemo());
			wipStopTimeInfo.setMoNumber(qmFaiDocInfoAll.getMoNumber());
			wipStopTimeInfo.setMtReason(qmFaiDocInfoAll.getRelieveMemo());
			wipStopTimeInfo.setMtTime(new Date());
			wipStopTimeInfo.setMtUser(userPrincipal.getUserId());
			wipStopTimeInfo.setStatus("2");
			wipStopTimeInfo.setStopBegin(qmFaiDocInfoAll.getCreateTime());
			wipStopTimeInfo.setStopEnd(new Date());
			wipStopTimeInfo.setStopType("5");//首件检验不合格
			wipStopTimeInfo.setStopSource("1");//人工
			long min = 0;
			if(qmFaiDocInfoAll.getCreateTime() != null) {
				min = DateUtil.between(qmFaiDocInfoAll.getCreateTime(), new Date(),DateUnit.MINUTE);
			}
			wipStopTimeInfo.setStopTime(new BigDecimal(min));
			ServiceFacade.getDaoSupport().insert(wipStopTimeInfo);
		}
		return super.update(context, formList, domainList);
	}
	/**
	* 数据修改完成后处理
	* <br/>在update方法完成后执行，该方法不在事务内，运行报错不会回滚已保存的数据
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	* @since 4.2.2
	*/
	@Override
	public void updateCompleted(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList) throws Exception {
		super.updateCompleted(context, formList, domainList);
	}
}
