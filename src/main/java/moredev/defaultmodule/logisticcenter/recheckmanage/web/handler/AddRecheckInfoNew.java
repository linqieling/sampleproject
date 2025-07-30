package moredev.defaultmodule.logisticcenter.recheckmanage.web.handler;

import com.more.buss.db.recheckmanage.RecheckDetail;
import com.more.buss.db.recheckmanage.RecheckDoc;
import com.more.buss.db.recheckscheme.WmsRecheckScheme;
import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.condition.IWrapper;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;

import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.fw.sdk.orm.sql.WrapperBuilder;
import com.more.mes.base.wms.recheck.info.BussRecheckInfo;
import com.more.mes.common.barcode.GetSnService;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;
import moredev.materiel.materialinfo.model.entity.CoItemSnInfo;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
/**
*
* @author 王毅
* 2024-03-06
*/
@DynamicInsertHandler(pageCode = "pageStockRecheckAdd",areaCode = "blockStockRecheck")
public class AddRecheckInfoNew extends AbstractInsertHandlerAdapter{
	private static final Logger logger = LoggerFactory.getLogger(AddRecheckInfoNew.class);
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
	* 数据绑定处理，可以得到由body参数转化的视图对象
	* <br/>可以对请求的数据做些处理，比如根据一些条件进行增减
	*
	* @param context     请求上下文
	* @param requestBody 请求体
	* @return 视图对象
	* @throws Exception 异常
	*/
	@Override
	public List<InsertForm> dataBind(OpenRequestContext context, String requestBody) throws Exception {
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
	public List<InsertFormDomain> convertToDomain(OpenRequestContext context, List<InsertForm> formList) throws Exception {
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
	public void dataValidate(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
		super.dataValidate(context, formList, domainList);
	}

	/**
	* 数据权限处理
	* <br/> 验证操作的数据模型是否在页面数据源之内
	* <br/> 验证操作的字段是否在列权限范围内
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	*/
	@Override
	public void dataPermission(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
		super.dataPermission(context, formList, domainList);
	}

	/**
	* 数据保存处理
	* <br/> 将领域对象保存数据库，如果是主子表，强制调整子表关联字段值等于主表关联字段值
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @return 成功返回添加对象
	* @throws Exception 异常
	*/
	@Override
	public Object save(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
		for (InsertFormDomain insertFormDomain : domainList) {
			BaseDomain domain = insertFormDomain.getDomain();

			// 复检单主表
			RecheckDoc recheckDoc = (RecheckDoc) domain;

			UserPrincipal userPrincipal = context.getUserPrincipal();
			String dataAuth = userPrincipal.getDataAuth();
			String deptId = userPrincipal.getDeptId();
			String itemCodeId = recheckDoc.getItemCodeId();
			Date creatTime = DateKit.currentTime();
			String userId = context.getUserPrincipal().getUserId();
			String loginName = BussRecheckInfo.getLoginName(userId);

			IWrapper<CoItemExtend> coItemExtendWrapper = WrapperBuilder.create(CoItemExtend.class).eq(CoItemExtend::getItemId,itemCodeId);
			CoItemExtend coItemExtend = ServiceFacade.getDaoSupport().queryForBean(coItemExtendWrapper);
			IWrapper<WmsRecheckScheme> wmsRecheckSchemeWrapper = WrapperBuilder.create(WmsRecheckScheme.class).eq(WmsRecheckScheme::getId,coItemExtend.getRecheckId());
			WmsRecheckScheme wmsRecheckScheme = ServiceFacade.getDaoSupport().queryForBean(wmsRecheckSchemeWrapper);
			//复检上限次数
			BigDecimal times = wmsRecheckScheme.getTimes();


			// 物料总数量
			BigDecimal qty = new BigDecimal("0");
			String itemCode = BussRecheckInfo.getItemCode(itemCodeId);
			String testStep = recheckDoc.getTestStep();
			GetSnService gss = new GetSnService();
			// 生成复检单据号
			String poDoc = gss.getSnForDocNum("DJ25", "", userId, dataAuth);
			if (poDoc.indexOf("NG") != -1) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), poDoc);
			}
			String language = context.getUserPrincipal().getLocale();
			List<? extends InsertFormDomain> children = insertFormDomain.getChildren();
			if (null != children && children.size() > 0) {
				// 获得复检单详细表第一条数据
				RecheckDetail recheckDetail = (RecheckDetail) children.get(0).getDomain();
				// 存储过程
				Object[] reslist = BussRecheckInfo.saveBatch(dataAuth, itemCode, itemCodeId,
						recheckDetail.getItemSn(), recheckDetail.getItemQty().toString(), poDoc, testStep, "",
						deptId, loginName, language);
				// 2024-04-25，林逸轩，#38507，暂时排查不出原因，先加日志打印后续观察
				logger.info("第一次保存物料SN入参为：{}", recheckDetail.getItemSn());
				// 结果
				String res = (String) reslist[1];
				String iqcDoc = "";
				if ("OK".equals(res)) {
					iqcDoc = (String) reslist[0];
				} else {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), res);
				}
				recheckDoc.setId(IdKit.simpleUUID());
				recheckDoc.setDocNo(poDoc);
				recheckDoc.setTestDoc(iqcDoc);
				recheckDoc.setDocSource("1");
				recheckDoc.setCreateTime(creatTime);
				recheckDoc.setCreateUser(userId);
				recheckDoc.setDataAuth(dataAuth);
				recheckDoc.setDeptId(deptId);
				// 获取品质检验单
				QmInspectInfo info = BussRecheckInfo.getInspectInfo(iqcDoc, dataAuth);
				// 删除刚刚添加的母本表信息
				IWrapper<CoItemSnInfo> coItemSnInfoIWrapper = WrapperBuilder.create(CoItemSnInfo.class);
				BussRecheckInfo.delInspectParentInfoByItemSn(recheckDetail.getItemSn(), dataAuth, info.getId());
				for (int i = 0; i < children.size(); i++) {
					String dtId = IdKit.simpleUUID();
					RecheckDetail tempRecheckDetail = (RecheckDetail) children.get(i).getDomain();
					//当某个SN达到复检次数上限时，无论是手动开单还是触发器自动开单，均不能选择到该物料继续复检。
					IWrapper<CoItemSnInfo> coItemSnInfoWarppr= WrapperBuilder.create(CoItemSnInfo.class).eq(CoItemSnInfo::getItemSn, tempRecheckDetail.getItemSn());
					CoItemSnInfo coItemSnInfo = ServiceFacade.getDaoSupport().queryForBean(coItemSnInfoWarppr);
					if (times.compareTo(coItemSnInfo.getRecheckTimes()== null ? BigDecimal.ZERO : coItemSnInfo.getRecheckTimes())<=0){
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
								ServiceFacade.getMessageSource().getProText("SN:"+coItemSnInfo.getItemSn()+"达到复检次数上限", "default_module"));
					}
					if (tempRecheckDetail.getItemQty() == null) {
						qty.add(new BigDecimal("0"));
					} else {
						qty.add(tempRecheckDetail.getItemQty());
					}
					// tempRecheckDetail.setDocId(recheckDoc.getId());
					// tempRecheckDetail.setDataAuth(dataAuth);
					// tempRecheckDetail.setCreateUser(userId);
					// tempRecheckDetail.setId(dtId);
					// // 出库入库 人时间
					// // 添加复检物料详情
					// BussRecheckInfo.saveRecheckDocDetail(tempRecheckDetail);
					// 2024-04-25，林逸轩，#38507，暂时排查不出原因，先加日志打印后续观察
					logger.info("第二次保存物料SN入参为：{}", tempRecheckDetail.getItemSn());
					BussRecheckInfo.saveInspectParentInfo(dtId, info.getId(), tempRecheckDetail.getItemSn(),
							tempRecheckDetail.getItemQty(), dataAuth, creatTime, userId);
					// 修改物料SN状态 13待检
					BussRecheckInfo.editItemSn("13", tempRecheckDetail.getItemSn(), dataAuth, userId);
				}
				recheckDoc.setItemQty(qty);
				// // 保存复检单主表
				// BussRecheckInfo.saverecheckDoc(recheckDoc);
			} else {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("库存复检单物料详情不能为空", "default_module"));
			}

		}
		return super.save(context, formList, domainList);
	}
	/**
	* 数据保存完成后处理
	* <br/>在save方法完成后执行，本方法不在save方法的事务内，运行报错不会回滚已保存的数据
	* <br/>本方法默认在一个新的事务中，如果本方法执行抛出异常，则本方法事务回滚
	* <br/>若要禁用本方法的事务行为，可以在方法上增加注解:@DisableSysTransaction,或者使用try--catch代码块使本方法不会抛出任何异常
	*
	* @param context    请求上下文
	* @param formList   视图对象
	* @param domainList 领域对象
	* @throws Exception 异常
	* @since 4.2.2
	*/
	@Override
	public void saveCompleted(OpenRequestContext context, List<InsertForm> formList, List<InsertFormDomain> domainList) throws Exception {
		super.saveCompleted(context, formList, domainList);
	}
}
