package moredev.productionctrl.technologymanagement.esopmanage.web.handler;

import java.util.List;
import java.util.Map;

import com.more.fw.api.buss.wisform.OpenRequestContext;
import com.more.fw.api.buss.wisform.adapter.AbstractDeleteHandlerAdapter;
import com.more.fw.api.buss.wisform.model.dto.dynamic.DeleteFormDomain;
import com.more.fw.api.buss.wisform.model.vo.dynamic.DeleteForm;
import com.more.fw.api.mvc.annotation.DynamicDeleteHandler;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.IdKit;

import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopFileInfo;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopFileModelInfoSub;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopInfo;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopInfoLog;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopModelInfo;
import moredev.productionctrl.technologymanagement.esopmanage.service.CoEsopFileInfoService;

/**
 *
 * @author 林桂辉 2023-02-23
 */
@DynamicDeleteHandler(pageCode = "pageCoEsopModelInfoIndex", areaCode = "tableCoEsopModelInfoIndex")
public class DelCoEsopModelInfoIndex extends AbstractDeleteHandlerAdapter {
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
	 * 数据权限处理 <br/>
	 * 验证操作的数据模型是否在页面数据源之内 <br/>
	 * 验证操作的数据是否在行权限范围内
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
	 * 数据删除处理 <br/>
	 * 将领域对象删除，如果页面数据源有关联表，删除主表时级联删除子表数据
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
		CoEsopFileInfoService coEsopFileInfoService = new CoEsopFileInfoService();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		for (int i = 0; i < domainList.size(); i++) {
			DeleteFormDomain deleteFormDomain = domainList.get(i);
			CoEsopModelInfo coEsopModelInfo = (CoEsopModelInfo) deleteFormDomain.getDomain();
			String id = coEsopModelInfo.getId();// 产品id
			List<CoEsopFileModelInfoSub> coEsopFileModelInfoSubList = coEsopFileInfoService
					.getCoEsopFileModelInfoSubByCoEsopInfoModelId(id, userPrincipal.getDataAuth());

			for (int j = 0; j < coEsopFileModelInfoSubList.size(); j++) {
				CoEsopFileModelInfoSub coEsopFileModelInfoSub = coEsopFileModelInfoSubList.get(j);
				String esopModelId = coEsopFileModelInfoSub.getEsopModelId();
				List<Map<String, Object>> coEsopModelAndBomAndItemInfoList = coEsopFileInfoService
						.getCoEsopModelAndBomAndItemInfoById(id, coEsopFileModelInfoSub.getEsopFileId());

				String itemCode = "";
				String groupId = "";
				String isValid = "";
				String isDefault = "";
				String productStep = "";
				String productSide = "";

				if (coEsopModelAndBomAndItemInfoList.size() > 0) {
					itemCode = String
							.valueOf(coEsopModelAndBomAndItemInfoList.get(0).get("MODEL_CODE_ID#_CO_ITEM#ITEM_CODE"));
					groupId = String.valueOf(coEsopModelAndBomAndItemInfoList.get(0).get("GROUP_ID"));
					isValid = String.valueOf(coEsopModelAndBomAndItemInfoList.get(0).get("IS_VALID"));
					isDefault = String.valueOf(coEsopModelAndBomAndItemInfoList.get(0).get("IS_DEFAULT"));
					productStep = String.valueOf(coEsopModelAndBomAndItemInfoList.get(0).get("PRODUCT_STEP"));
					productSide = String.valueOf(coEsopModelAndBomAndItemInfoList.get(0).get("PRODUCT_SIDE"));

				}
				String fileId = coEsopFileModelInfoSub.getEsopFileId();
				CoEsopInfo coEsopInfo = coEsopFileInfoService.getCoEsopInfoList(fileId);
				String esopFileId = coEsopInfo.getFileId();
				CoEsopFileInfo coEsopFileInfo = coEsopFileInfoService.getCoEsopFileInfoById(esopFileId);
				String coEsopFileInfoId = coEsopFileInfo.getId(); // 文件信息id
				CoEsopInfo coEsopInfo2 = new CoEsopInfo();
				coEsopInfo2.setId(fileId);

				// 新增日志表
				CoEsopInfoLog coEsopInfoLog = new CoEsopInfoLog();
				coEsopInfoLog.setId(IdKit.getSortedID());
				coEsopInfoLog.setEsopInfoId(fileId); // PM_ESOP信息表
				coEsopInfoLog.setEsopModelInfoId(esopModelId); // PM_ESOP产品信息表
				coEsopInfoLog.setEsopFileModelIfnoSub(coEsopFileModelInfoSub.getId()); // PM_ESOP文件产品信息关系表
				coEsopInfoLog.setOperateType("3");// 1新增 2修改 3删除
				coEsopInfoLog.setModelCode(itemCode);
				coEsopInfoLog.setGroupId(groupId);
				coEsopInfoLog.setIsValid(isValid);
				coEsopInfoLog.setIsDetault(isDefault);
				coEsopInfoLog.setProductStep(productStep);
				coEsopInfoLog.setProductSide(productSide);
				coEsopInfoLog.setFileName(coEsopFileInfo.getFileName());
				coEsopInfoLog.setFileCode(coEsopFileInfo.getFileCode());
				coEsopInfoLog.setFileVer(coEsopFileInfo.getFileVer());
				coEsopInfoLog.setFilePath(coEsopFileInfo.getFilePath());
				coEsopInfoLog.setEsopFileId(coEsopFileInfoId);

				coEsopFileInfoService.addCoEsopInfoLog(coEsopInfoLog, context.getUserPrincipal());
				coEsopFileInfoService.delCoEsopInfo(coEsopInfo2);

			}
		}
		return super.delete(context, formList, domainList);
	}

	/**
	 * 数据删除完成后处理 <br/>
	 * 在delete方法完成后执行，该方法不在事务内，运行报错不会回滚已删除的数据
	 *
	 * @param context    请求上下文
	 * @param formList   视图对象
	 * @param domainList 领域对象
	 * @throws Exception 异常
	 * @since 4.2.2
	 */
	@Override
	public void deleteCompleted(OpenRequestContext context, List<DeleteForm> formList,
			List<DeleteFormDomain> domainList) throws Exception {
		CoEsopFileInfoService coEsopFileInfoService = new CoEsopFileInfoService();
		UserPrincipal userPrincipal = context.getUserPrincipal();
		for (int i = 0; i < domainList.size(); i++) {
			DeleteFormDomain deleteFormDomain = domainList.get(i);
			CoEsopModelInfo coEsopModelInfo = (CoEsopModelInfo) deleteFormDomain.getDomain();
			String id = coEsopModelInfo.getId();
			List<CoEsopFileModelInfoSub> coEsopFileModelInfoSubList = coEsopFileInfoService
					.getCoEsopFileModelInfoSubByCoEsopInfoModelId(id, userPrincipal.getDataAuth());
			for (int j = 0; j < coEsopFileModelInfoSubList.size(); j++) {
				CoEsopFileModelInfoSub coEsopFileModelInfoSub = coEsopFileModelInfoSubList.get(j);
				String fileId = coEsopFileModelInfoSub.getEsopModelId();
				CoEsopInfo coEsopInfo = new CoEsopInfo();
				coEsopInfo.setId(fileId);
				// 新增日志表
				CoEsopInfoLog coEsopInfoLog = new CoEsopInfoLog();
				// coEsopFileInfoService.addCoEsopInfoLog(coEsopModelInfo,userPrincipal);
				coEsopInfoLog.setId(IdKit.getSortedID());
				coEsopInfoLog.setEsopInfoId(id); // PM_ESOP信息表
				coEsopInfoLog.setEsopModelInfoId(id); // PM_ESOP产品信息表
				coEsopInfoLog.setEsopFileModelIfnoSub(coEsopFileModelInfoSub.getId()); // PM_ESOP文件产品信息关系表
				coEsopInfoLog.setOperateType("3");// 1新增 2修改 3删除

				coEsopFileInfoService.delCoEsopInfo(coEsopInfo);
				coEsopFileInfoService.addCoEsopInfoLog(coEsopInfoLog, context.getUserPrincipal());
			}
		}
		super.deleteCompleted(context, formList, domainList);
	}
}