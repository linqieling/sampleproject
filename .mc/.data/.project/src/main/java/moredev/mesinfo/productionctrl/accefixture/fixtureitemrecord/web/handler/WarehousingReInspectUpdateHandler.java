package moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.web.handler;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractUpdateHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.UpdateFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.UpdateForm;
import com.more.fw.api.mvc.annotation.DynamicUpdateHandler;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;

import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.dao.impl.FixtureQcDaoImpl;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureItem;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureQcInfo;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureQcInfoLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureSnLog;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.model.entity.FixtureStockInfo;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.FixtureItemService;
import moredev.mesinfo.productionctrl.accefixture.fixtureitemrecord.service.FixtureQcService;

/**
 *
 * @author cgc-c 2023-08-23
 */
@DynamicUpdateHandler(pageCode = "pageWarehousingReInspect", areaCode = "blockWarehousingInspect")
public class WarehousingReInspectUpdateHandler extends AbstractUpdateHandlerAdapter {
	private Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	FixtureQcService fixtureQcService;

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
	public List<UpdateForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {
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
	public List<UpdateFormDomain> convertToDomain(OpenRequestContext context, List<UpdateForm> formList)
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
	public void dataValidate(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList)
			throws Exception {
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
	public void dataPermission(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList)
			throws Exception {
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
	public Object update(OpenRequestContext context, List<UpdateForm> formList, List<UpdateFormDomain> domainList)
			throws Exception {
		UpdateFormDomain updateFormDomain = domainList.get(0);
		FixtureStockInfo fixtureStockInfo = (FixtureStockInfo) updateFormDomain.getDomain();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();// 组织机构
		// 校验SN是否存在
		FixtureQcDaoImpl.isExistFixtureQcInfoBySn(fixtureStockInfo.getItemSn(), dataAuth);
		// 校验SN状态
		FixtureQcDaoImpl.getAcceStatus(fixtureStockInfo.getItemSn(), dataAuth);

		List<FixtureQcInfo> fixtureQcInfoList = new ArrayList<FixtureQcInfo>();
		FixtureQcInfoLog fixtureQcInfoLogZero = (FixtureQcInfoLog) updateFormDomain.getChildren().get(0).getDomain();
		String qcId = fixtureQcInfoLogZero.getQcInfoId();
		fixtureQcService.updateIsLastRecord(fixtureStockInfo.getItemSn(), dataAuth);
		if (null == qcId || qcId.isEmpty()) {
			FixtureQcInfo fixtureQcInfo = new FixtureQcInfo();
			fixtureQcInfo.setId(IdKit.fastSimpleUUID());
			fixtureQcInfo.setDeptId(userPrincipal.getDeptId());
			fixtureQcInfo.setCreateTime(DateKit.currentTime());
			fixtureQcInfo.setCreateUser(userPrincipal.getUserId());
			fixtureQcInfo.setDataAuth(dataAuth);
			fixtureQcInfo.setItemCodeId(fixtureStockInfo.getItemCodeId());
			fixtureQcInfo.setItemSn(fixtureStockInfo.getItemSn());
			fixtureQcInfo.setItemType("1");
			fixtureQcInfo.setTestTime(DateKit.currentTime());
			fixtureQcInfo.setTestUser(userPrincipal.getUserId());
			fixtureQcInfo.setIsLastRecord("1");
			fixtureQcInfo.setTestResult(fixtureStockInfo.getTestResult());
			fixtureQcInfoList.add(fixtureQcInfo);
			fixtureQcService.saveFixtureQcInfoNew(fixtureQcInfoList);
			for (int i = 0; i < updateFormDomain.getChildren().size(); i++) {
				FixtureQcInfoLog fixtureQcInfoLog = (FixtureQcInfoLog) updateFormDomain.getChildren().get(i)
						.getDomain();
				fixtureQcInfoLog.setQcInfoId(fixtureQcInfo.getId());
				fixtureQcInfoLog.setIsLastRecord("1");
//				fixtureQcInfoLog.setQcType("1");
			}
		} else {
			FixtureQcInfo fixtureQcInfo = new FixtureQcInfo();
			fixtureQcInfo.setId(qcId);
			fixtureQcInfo.setDeptId(userPrincipal.getDeptId());
			fixtureQcInfo.setCreateTime(DateKit.currentTime());
			fixtureQcInfo.setCreateUser(userPrincipal.getUserId());
			fixtureQcInfo.setDataAuth(dataAuth);
			fixtureQcInfo.setItemCodeId(fixtureStockInfo.getItemCodeId());
			fixtureQcInfo.setItemSn(fixtureStockInfo.getItemSn());
			fixtureQcInfo.setItemType("1");
			fixtureQcInfo.setTestTime(DateKit.currentTime());
			fixtureQcInfo.setTestUser(userPrincipal.getUserId());
			fixtureQcInfo.setIsLastRecord("0");
			fixtureQcInfo.setTestResult(fixtureStockInfo.getTestResult());
			fixtureQcInfoList.add(fixtureQcInfo);
			fixtureQcService.editFixtureQcInfoNew(fixtureQcInfoList);
			for (int i = 0; i < updateFormDomain.getChildren().size(); i++) {
				FixtureQcInfoLog fixtureQcInfoLog = (FixtureQcInfoLog) updateFormDomain.getChildren().get(i)
						.getDomain();
				fixtureQcInfoLog.setQcInfoId(qcId);
				fixtureQcInfoLog.setIsLastRecord("1");
				fixtureQcInfoLog.setQcType("1");
			}
		}
		// 修改制具库存检验状态
		// fixtureQcService.editFixtureQcStatus(userPrincipal.getUserId(),DateKit.currentTime(),fixtureStockInfo.getItemSn(),
		// dataAuth);

		FixtureSnLog fixtureSnLog = new FixtureSnLog();
		fixtureSnLog.setId(IdKit.fastSimpleUUID());
		fixtureSnLog.setDataAuth(dataAuth);
		fixtureSnLog.setDeptId(userPrincipal.getDeptId());
		fixtureSnLog.setCreateUser(userPrincipal.getUserId());
		fixtureSnLog.setCreateTime(DateKit.currentTime());
		fixtureSnLog.setEmpName(userPrincipal.getUserId());
		fixtureSnLog.setItemCode(fixtureStockInfo.getItemCode());
		fixtureSnLog.setItemCodeId(fixtureStockInfo.getItemCodeId());
		fixtureSnLog.setItemSn(fixtureStockInfo.getItemSn());
		fixtureSnLog.setItemTypeDesc("1");
		fixtureSnLog.setOperateType("入库检验");
		fixtureSnLog.setFlatness(fixtureStockInfo.getFlatness());
		fixtureSnLog.setTinckness(fixtureStockInfo.getTinckness());
		fixtureSnLog.setTensionLt(fixtureStockInfo.getTensionLt());
		fixtureSnLog.setTensionLb(fixtureStockInfo.getTensionLb());
		fixtureSnLog.setTensionC(fixtureStockInfo.getTensionC());
		fixtureSnLog.setTensionRt(fixtureStockInfo.getTensionRt());
		fixtureSnLog.setTensionRb(fixtureStockInfo.getTensionRb());
		fixtureSnLog.setOperateWay("2");
		fixtureSnLog.setMemo("");
		FixtureItemService fixtureItemService = new FixtureItemService();
		FixtureItem fixtureItem = fixtureItemService.getFixtureItemByItemCodeId(fixtureStockInfo.getItemCodeId());
		if (null != fixtureItem) {
			fixtureSnLog.setItemTypeDesc(fixtureItem.getItemType());
		}
		fixtureQcService.saveFixtureSnLogNew(fixtureSnLog);
		// 修改制具库存检验状态
		fixtureStockInfo.setTestStatus("2");
		fixtureStockInfo.setAuditResult("");
		return super.update(context, formList, domainList);
	}

	/**
	 * 数据修改完成后处理 <br/>
	 * 在update方法完成后执行，本方法不在update方法事务内，运行报错不会回滚已保存的数据 <br/>
	 * 本方法默认在一个新的事务中，如果本方法执行抛出异常，则本方法事务回滚 <br/>
	 * 若要禁用本方法的事务行为，可以在方法上增加注解:@DisableSysTransaction,或者使用try--catch代码块使本方法不会抛出任何异常
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @throws Exception 异常
	 * @since 4.2.2
	 */
	@Override
	public void updateCompleted(OpenRequestContext context, List<UpdateForm> formList,
			List<UpdateFormDomain> domainList) throws Exception {
		super.updateCompleted(context, formList, domainList);
	}
}
