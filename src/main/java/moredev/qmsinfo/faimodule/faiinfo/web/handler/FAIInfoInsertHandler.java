package moredev.qmsinfo.faimodule.faiinfo.web.handler;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.more.fw.api.buss.orm.model.BaseDomain;
import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractInsertHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.InsertFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.InsertForm;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.annotation.DynamicInsertHandler;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.barcode.GetSnService;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.model.entity.CoItemExtend;
import moredev.qmsinfo.faimodule.model.entity.QmFaiDocInfo;
import moredev.qmsinfo.qualityrestriction.dao.BussFAIInspection;

/**
 * 首件检验-新增Handler
 * @author nyj
 * 2023-03-06
 */
@DynamicInsertHandler(pageCode = "pageAddFAIMain",areaCode = "blockAddFAIMain")
public class FAIInfoInsertHandler extends AbstractInsertHandlerAdapter{

	private static final Logger logger = LoggerFactory.getLogger(FAIInfoInsertHandler.class);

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
		// 校验有效性
		InsertForm insertForm = formList.get(0);
		// 抽检工序ID
		List<String> qcGroupList = insertForm.getItemValue("qcGroup", List.class, null);
		// 在线制令单
		List<String>  moNumberList = insertForm.getItemValue("moNumber", List.class, null);
		// 检验方案ID
		List<String> schemeIdList = insertForm.getItemValue("schemeId", List.class, null);
		// 组织机构
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		// 获取配置中的抽检工序，维修工序，良品工序
		Map<String, String> tempMap = BussFAIInspection.checkFAIGroupInMo(schemeIdList.get(0));
		String okGroup = tempMap.get("OK_REFLOW_GROUP") != null ? tempMap.get("OK_REFLOW_GROUP").toString() : "";
		String reGroup = tempMap.get("REPAIRE_REFLOW_GROUP") != null ? tempMap.get("REPAIRE_REFLOW_GROUP").toString() : "";
		if (null == moNumberList || moNumberList.isEmpty()) {
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("请选择制令单", "default_module"));

		}
		// 首检新增是选择工序要存在于制令单工艺中
		int groupExist = BussFAIInspection.checkFAIGroupInMoTe("Y", qcGroupList.get(0), moNumberList.get(0), dataAuth);
		if (groupExist == 0) {
			logger.info("class:{},groupExist:{},info:{}", FAIInfoInsertHandler.class.getName(), groupExist,
					"选择抽检工序不在制令单的工艺中");
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("选择抽检工序不在制令单的工艺中", "default_module"));
		}

		if (StrKit.isNotBlank(reGroup)) {
			groupExist = BussFAIInspection.checkFAIGroupInMoTe("N", reGroup, moNumberList.get(0), dataAuth);
			if (groupExist == 0) {
				logger.info("class:{},groupExist:{},info:{}", FAIInfoInsertHandler.class.getName(), groupExist,
						"选择方案中维修回流工序不在制令单的工艺中,或者不是抽检工序及前面的工序");
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("选择方案中维修回流工序不在制令单的工艺中,或者不是抽检工序及前面的工序", "default_module"));
			}
		}


		if (!okGroup.equals("")) {
			groupExist = BussFAIInspection.checkFAIGroupInMoTe("N", okGroup, moNumberList.get(0), dataAuth);
			if (groupExist == 0) {
				logger.info("class:{},groupExist:{},info:{}", FAIInfoInsertHandler.class.getName(), groupExist,
						"选择方案中良品回流工序不在制令单的工艺中,或者不是抽检工序及前面的工序");
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("选择方案中良品回流工序不在制令单的工艺中,或者不是抽检工序及前面的工序", "default_module"));
			}
		}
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
		// 组织机构
		UserPrincipal userPrincipal = context.getUserPrincipal();
		String dataAuth = userPrincipal.getDataAuth();
		for (InsertFormDomain insertFormDomain : domainList) {
			BaseDomain baseDomain = insertFormDomain.getDomain();
			// 得到持久化的domain对象
			QmFaiDocInfo qmFaiDocInfo = (QmFaiDocInfo) baseDomain;
			GetSnService gss = new GetSnService();
			String docNo = gss.getInspectionDocNum("", "",
					context.getUserPrincipal().getUserId(), context.getUserPrincipal().getDataAuth());
			if (StrKit.containsIgnoreCase(docNo, "NG")) {
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("生成单号规则配置异常:", "default_module")+docNo);
			}
			qmFaiDocInfo.setDocNo(docNo);
			qmFaiDocInfo.setDataSource("2");
			qmFaiDocInfo.setDocStatus("1");
			qmFaiDocInfo.setFaiType("1");
			qmFaiDocInfo.setDeptId(userPrincipal.getDeptId());
			// 获取机型
			Map<String, Object> itemModelMap = new HashMap<String, Object>();
			CoItemExtend itemExtend = BussFAIInspection.getCoItemExtendInfo(qmFaiDocInfo.getItemCodeId());
			String itemModel = "";
			if (itemExtend != null) {
				itemModel = itemExtend.getItemModel();
			}
			qmFaiDocInfo.setItemModel(itemModel);
		}
		return super.save(context, formList, domainList);
	}
	/**
	* 数据保存完成后处理
	* <br/>在save方法完成后执行，该方法不在事务内，运行报错不会回滚已保存的数据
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
