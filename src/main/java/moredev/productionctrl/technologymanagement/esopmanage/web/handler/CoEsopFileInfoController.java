package moredev.productionctrl.technologymanagement.esopmanage.web.handler;

import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import moredev.common.cls.command.HumpTurnUtil;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.*;
import moredev.productionctrl.technologymanagement.esopmanage.service.CoEsopFileInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import sync.SyncBase;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @ClassName esop文件信息控制层
 * @Description: ...TODO
 * @version v1.0
 * @author lgh
 * @date 2023年1月29日
 */
@RestController
@RequestMapping("/webmvc/api/coEsopFileInfo")
public class CoEsopFileInfoController {
//	@Autowired
//	private CoEsopFileInfoService coEsopFileInfoService;

	private static final Logger LOGGER = LoggerFactory.getLogger(CoEsopFileInfoController.class);

	CoEsopFileInfoService coEsopFileInfoService = new CoEsopFileInfoService();

//	@PostMapping("/previewCoEsopFileInfo")
//	@ResponseBody
//    public Object previewCoEsopFileInfo(@RequestBody Map<String, Object> map) {
//		String filePath=StrKit.toString(map.get("filePath"));
//		String fileUrl=StrKit.toString(map.get("fileUrl"));
//		String url=OpenOfficePDFConverter.pdfConverter(filePath);
//		//String url=OpenOfficePDFConverter.pdfConverter("D:\\123.xls");
//		return Result.success(url);
//	}

	@PostMapping("/getCoEsopFileInfoList")
	@ResponseBody
	public Object getCoEsopFileInfoList(@RequestBody Map<String, Object> map) {
		String id = StrKit.toString(map.get("id"));
		CoEsopFileInfo coEsopFileInfoList = coEsopFileInfoService.getCoEsopFileInfoList(id);
		return Result.success(coEsopFileInfoList);
	}

	@PostMapping("/updateCoEsopFileInfoStatus")
	@ResponseBody
	public Object updateCoEsopFileInfoStatus(@RequestBody Map<String, Object> map) {
		String id = StrKit.toString(map.get("id"));
		coEsopFileInfoService.updateCoEsopFileInfoStatus(id, "2");
		return Result.success(ResponseCode.SUCCESS.getCode(), ResponseCode.SUCCESS.getMsg());
	}

	/**
	 * @Description: TODO 文件配置 新增
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月20日
	 */
	@PostMapping("/addCoEsopInfo")
	@ResponseBody
	public Object addCoEsopInfo(@RequestBody Map<String, Object> map) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			Boolean flag = true;
			String coEsopId = IdKit.getSortedID(); // 信息表ID

			String fileId = StrKit.toString(map.get("fileId"));
			// 通过文件ID 找到PM_ESOP文件信息表内容
			CoEsopFileInfo coEsopFileInfo = coEsopFileInfoService.getCoEsopFileInfoList(fileId);
			String coEsopFileInfoid = coEsopFileInfo.getId();// 文件信息表id
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			// 是否存在相同的文件编码
			int count = coEsopFileInfoService.getIsNotExistsCoEsopInfo(fileId, userPrincipal.getDataAuth(),
					coEsopFileInfo.getFileVer(), null);
			if (count > 0) {
				transactionManager.rollback(transactionStatus);
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("ESOP文件已经有配置，不允许再次新增", "default_module"));
			}
			// 新增产品信息表
			List<Map<String, Object>> list = (List<Map<String, Object>>) map.get("children");
			if (list.isEmpty()) {
				transactionManager.rollback(transactionStatus);
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("请添加一条产品信息", "default_module"));
			}
			List<String> listModelCodeId = new ArrayList<String>();
			for (int i = 0; i < list.size(); i++) {
				String modelCode = StrKit.toString(list.get(i).get("modelCodeId#CoItem#itemCode"));// 产品料号
				String productStep = StrKit.toString(list.get(i).get("productStep"));// 生产阶别
				String productSide = StrKit.toString(list.get(i).get("productSide"));
				String groupId = StrKit.toString(list.get(i).get("groupId"));
				String isValid = StrKit.toString(list.get(i).get("isValid"));
				String isDetault = StrKit.toString(list.get(i).get("isDefault"));
				if (StrKit.isBlank(productStep)) {
					transactionManager.rollback(transactionStatus);
					return Result.fail(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource()
							.getProText("产品料号：%s生产阶别不能为空", "default_module", modelCode));
				}
				if (StrKit.isBlank(productSide)) {
					transactionManager.rollback(transactionStatus);
					return Result.fail(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource()
							.getProText("产品料号：%s生产面别不能为空", "default_module", modelCode));
				}
				if (StrKit.isBlank(groupId)) {
					transactionManager.rollback(transactionStatus);
					return Result.fail(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource()
							.getProText("产品料号：%s生产工序不能为空", "default_module", modelCode));
				}
				String modelCodeId = StrKit.toString(list.get(i).get("modelCodeId"));
				listModelCodeId.add(modelCodeId);
				if (isValid.equals("Y") && isDetault.equals("Y")) {
					int count1 = coEsopFileInfoService.existCoEsopModelInfo(modelCodeId, userPrincipal, isValid,
							isDetault, productStep, productSide, groupId, null);
					if (count1 > 0) {
						transactionManager.rollback(transactionStatus);

						return Result.fail(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource()
								.getProText("产品料号：%s已存在一条DCT显示标识与有效标识同时勾选的数据", "default_module", modelCode));
					}
				}
			}
			Map<String, Object> existRepeatedElements = CoEsopFileInfoController.existRepeatedElements(listModelCodeId);
			flag = (Boolean) existRepeatedElements.get("flag");
			if (flag) {
				String key1 = existRepeatedElements.get("one").toString();
				String key2 = existRepeatedElements.get("two").toString();
				transactionManager.rollback(transactionStatus);

				return Result.fail(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource()
						.getProText("第%s和%s的产品信息存在相同的产品料号和版本", "default_module", key1, key2));
			}
			for (int i = 0; i < list.size(); i++) {
				String coEsopModelId = IdKit.getSortedID();// 产品表ID
				String coEsopFileModelSubId = IdKit.getSortedID();// 关系表ID
				String coEsopLogId = IdKit.getSortedID();// 日志表ID
				String modelCodeId = StrKit.toString(list.get(i).get("modelCodeId"));
				String modelCode = StrKit.toString(list.get(i).get("modelCodeId#CoItem#itemCode"));// 产品料号
				String modelVer = StrKit.toString(list.get(i).get("modelCodeId#modelVer"));// 产品版本
				String productStep = StrKit.toString(list.get(i).get("productStep"));// 生产阶别
				String productSide = StrKit.toString(list.get(i).get("productSide"));// 生产面别
				String groupId = StrKit.toString(list.get(i).get("groupId"));// 工序号
				String isValid = StrKit.toString(list.get(i).get("isValid"));// 是否有效
				String isDefault = StrKit.toString(list.get(i).get("isDefault"));// 是否默认
				CoEsopModelInfo coEsopModelInfo = new CoEsopModelInfo();
				coEsopModelInfo.setId(coEsopModelId);
				coEsopModelInfo.setModelCodeId(modelCodeId); // 产品id
				coEsopModelInfo.setProductSide(productSide);// 生产面别
				coEsopModelInfo.setProductStep(productStep);// 生产阶别
				coEsopModelInfo.setGroupId(groupId);// 生产工序
//				coEsopModelInfo.setIsValid(isValid);	//是否有效
//				coEsopModelInfo.setIsDefault(isDefault);//是否默认
				coEsopFileInfoService.addCoEsopModelInfo(coEsopModelInfo, userPrincipal);
				coEsopFileInfoService.updateIsDefaultFlag(coEsopModelInfo.getId());

				// 新增文件产品信息关系表
				CoEsopFileModelInfoSub coEsopFileModelInfoSub = new CoEsopFileModelInfoSub();
				coEsopFileModelInfoSub.setId(coEsopFileModelSubId);
				coEsopFileModelInfoSub.setEsopFileId(coEsopId);
				coEsopFileModelInfoSub.setEsopModelId(coEsopModelId);
				coEsopFileModelInfoSub.setIsValid(isValid);
				coEsopFileModelInfoSub.setIsDefault(isDefault);
				coEsopFileInfoService.addCoEsopFileModelInfoSub(coEsopFileModelInfoSub, userPrincipal);

				// 新增日志表
				CoEsopInfoLog coEsopInfoLog = new CoEsopInfoLog();
				// coEsopFileInfoService.addCoEsopInfoLog(coEsopModelInfo,userPrincipal);
				coEsopInfoLog.setId(coEsopLogId);
				coEsopInfoLog.setEsopInfoId(coEsopId); // PM_ESOP信息表
				coEsopInfoLog.setEsopModelInfoId(coEsopModelId); // PM_ESOP产品信息表
				coEsopInfoLog.setEsopFileModelIfnoSub(coEsopFileModelSubId); // PM_ESOP文件产品信息关系表
				coEsopInfoLog.setOperateType("1");// 1新增 2修改
				coEsopInfoLog.setModelCode(modelCode);
				coEsopInfoLog.setGroupId(groupId);
				coEsopInfoLog.setIsValid(isValid);
				coEsopInfoLog.setIsDetault(isDefault);
				coEsopInfoLog.setProductStep(productStep);
				coEsopInfoLog.setProductSide(productSide);
				coEsopInfoLog.setModelVer(modelVer);
				String fileNameFormat = coEsopFileInfo.getFileName();
				String fileName = "";// 文件名称去掉格式
				// 获取最后一个 '.' 的索引
				int dotIndex = fileNameFormat.lastIndexOf('.');
				// 检查索引是否有效
				if (dotIndex != -1) {
					fileName = fileNameFormat.substring(0, dotIndex);
				} else {
					// 处理没有 '.' 的情况
					fileName = coEsopFileInfo.getFileName();
				}
				coEsopInfoLog.setFileName(fileName);
				coEsopInfoLog.setFileCode(coEsopFileInfo.getFileCode());
				coEsopInfoLog.setFileVer(coEsopFileInfo.getFileVer());
				coEsopInfoLog.setFilePath(coEsopFileInfo.getFilePath());
				coEsopInfoLog.setEsopFileId(coEsopFileInfoid);
				coEsopFileInfoService.addCoEsopInfoLog(coEsopInfoLog, userPrincipal);
			}

			// 新增ESOP信息表
			CoEsopInfo coEsopInfo = new CoEsopInfo();
			coEsopInfo.setId(coEsopId);
			coEsopInfo.setFileId(fileId);
			String fileNameFormat = coEsopFileInfo.getFileName();
			String fileName = "";// 文件名称去掉格式
			// 获取最后一个 '.' 的索引
			int dotIndex = fileNameFormat.lastIndexOf('.');
			// 检查索引是否有效
			if (dotIndex != -1) {
				fileName = fileNameFormat.substring(0, dotIndex);
			} else {
				// 处理没有 '.' 的情况
				fileName = coEsopFileInfo.getFileName();
			}
			coEsopInfo.setFileName(fileName); // 文件名称
			coEsopInfo.setFileCode(coEsopFileInfo.getFileCode()); // 文件编码
			coEsopInfo.setFileVer(coEsopFileInfo.getFileVer()); // 文件版本
			coEsopInfo.setFilePath(coEsopFileInfo.getFilePath()); // 文件路径
			coEsopInfo.setFileUrl(coEsopFileInfo.getFileUrl()); // 文件url
			coEsopInfo.setFileSize(coEsopFileInfo.getFileSize()); // 文件大小
			coEsopInfo.setAnnex(coEsopFileInfo.getAnnex());// 文件ID
			coEsopInfo.setDataStatus(new BigDecimal(1));
			coEsopFileInfoService.addCoEsopInfo(coEsopInfo, userPrincipal);

			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			LOGGER.error("[新增esop文件配置] ----------------》 报错："+ SyncBase.printError(e));
			transactionManager.rollback(transactionStatus);
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("操作失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("操作成功", "default_module"));
	}

	@PostMapping("/getCoEsopModelInfo")
	@ResponseBody
	public Object getCoEsopModelInfoById(@RequestBody Map<String, Object> map) {

		try {
			String id = StrKit.toString(map.get("id"));
			List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			List<CoEsopFileModelInfoSub> subList = coEsopFileInfoService.getCoEsopFileModelInfoSubByCoEsopInfoId(id,
					userPrincipal.getDataAuth());
			for (int i = 0; i < subList.size(); i++) {
				CoEsopFileModelInfoSub coEsopFileModelInfoSub = subList.get(i);
				Map<String, Object> object = coEsopFileInfoService.getCoEsopModelAndBomAndItemInfoById(
						coEsopFileModelInfoSub.getEsopModelId(), coEsopFileModelInfoSub.getEsopFileId()).get(0);
				list.add(object);
			}
			return Result.success(HumpTurnUtil.toListCamelCase(list));
		} catch (Exception e) {
			// TODO: handle exception
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("加载产品信息数据失败", "default_module"));
		}

	}

	/**
	 * @Description: TODO 文件配置 更新
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月20日
	 */
	@PostMapping("/updateCoEsopInfo")
	@ResponseBody
	public Object updateCoEsopInfo(@RequestBody Map<String, Object> map) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			String id = StrKit.toString(map.get("id"));// 数据id
			CoEsopInfo coEsopInfo = coEsopFileInfoService.getCoEsopInfoList(id);
			String fileId = StrKit.toString(map.get("fileId"));// 文件id
			String coEsopId = coEsopInfo.getId(); // 信息表ID
			// 通过文件ID 找到PM_ESOP文件信息表内容
			CoEsopFileInfo coEsopFileInfo = coEsopFileInfoService.getCoEsopFileInfoById(fileId);
			String coEsopFileInfoid = coEsopFileInfo.getId();// 文件信息表id
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			Boolean flag = false;
			List<Map<String, Object>> list = (List<Map<String, Object>>) map.get("children");
			if (list.isEmpty()) {
				transactionManager.rollback(transactionStatus);
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getProText("请添加一条产品信息", "default_module"));
			}
			List<String> listModelCodeId = new ArrayList<String>();
			List<CoEsopFileModelInfoSub> subList = coEsopFileInfoService.getCoEsopFileModelInfoSubByCoEsopInfoId(id,
					userPrincipal.getDataAuth());
			ServiceFacade.getAppToolService().editSysDefCol(coEsopInfo, userPrincipal);
			ServiceFacade.getDaoSupport().update(coEsopInfo);
			// 通过文件id 查找出关系表 产品id 在通过产品id删除产品表数据
			for (int i = 0; i < subList.size(); i++) {
				CoEsopFileModelInfoSub coEsopFileModelInfoSub = subList.get(i);
				CoEsopModelInfo coEsopModelInfo = new CoEsopModelInfo();
				coEsopModelInfo.setId(coEsopFileModelInfoSub.getEsopModelId());
				// coEsopFileInfoService.delCoEsopModelInfo(coEsopModelInfo);
				coEsopFileInfoService.delCoEsopFileModelInfoSubByFileId(coEsopFileModelInfoSub);
			}
			for (int i = 0; i < list.size(); i++) {
				String modelCode = StrKit.toString(list.get(i).get("modelCodeId#CoItem#itemCode"));
				String modelId = StrKit.toString(list.get(i).get("id"));
				String productStep = StrKit.toString(list.get(i).get("productStep"));
				String productSide = StrKit.toString(list.get(i).get("productSide"));
				String groupId = StrKit.toString(list.get(i).get("groupId"));
				String isValid = StrKit.toString(list.get(i).get("isValid"));
				String isDetault = StrKit.toString(list.get(i).get("isDefault"));
				if (StrKit.isBlank(productStep)) {
					transactionManager.rollback(transactionStatus);
					return Result.fail(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource()
							.getProText("产品料号：%s生产阶别不能为空", "default_module", modelCode));
				}
				if (StrKit.isBlank(productSide)) {
					transactionManager.rollback(transactionStatus);
					return Result.fail(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource()
							.getProText("产品料号：%s生产面别不能为空", "default_module", modelCode));
				}
				if (StrKit.isBlank(groupId)) {
					transactionManager.rollback(transactionStatus);
					return Result.fail(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource()
							.getProText("产品料号：%s生产工序不能为空", "default_module", modelCode));
				}
				String modelCodeId = StrKit.toString(list.get(i).get("modelCodeId"));

				listModelCodeId.add(modelCodeId);
//				if (isValid.equals("Y") && isDetault.equals("Y")) {
//					int count1 = coEsopFileInfoService.existCoEsopModelInfo(modelCodeId, userPrincipal, isValid,
//							isDetault, productStep, productSide, groupId, modelId);
//					if (count1 > 0) {
//						transactionManager.rollback(transactionStatus);
//						return Result.fail(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource()
//								.getProText("产品料号：%s已存在一条DCT默认标识与有效标识同时勾选的数据", "default_module", modelCode));
//					}
//				}
			}
			Map<String, Object> existRepeatedElements = CoEsopFileInfoController.existRepeatedElements(listModelCodeId);
			flag = (Boolean) existRepeatedElements.get("flag");
			if (flag) {
				String key1 = existRepeatedElements.get("one").toString();
				String key2 = existRepeatedElements.get("two").toString();
				transactionManager.rollback(transactionStatus);
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade.getMessageSource()
						.getProText("第%s和%s的产品信息存在相同的产品料号和版本", "default_module", key1, key2));
			}

			for (int i = 0; i < list.size(); i++) {
				String coEsopModelId = IdKit.getSortedID();// 产品表ID
				String coEsopFileModelSubId = IdKit.getSortedID();// 关系表ID
				String coEsopLogId = IdKit.getSortedID();// 日志表ID
				String modelCode = StrKit.toString(list.get(i).get("modelCodeId#CoItem#itemCode"));// 产品料号
				String modelVer = StrKit.toString(list.get(i).get("modelCodeId#modelVer"));// 产品版本
				String modelCodeId = StrKit.toString(list.get(i).get("modelCodeId"));
				String productStep = StrKit.toString(list.get(i).get("productStep"));
				String productSide = StrKit.toString(list.get(i).get("productSide"));
				String groupId = StrKit.toString(list.get(i).get("groupId"));
				String isValid = StrKit.toString(list.get(i).get("isValid"));
				String isDefault = StrKit.toString(list.get(i).get("isDefault"));

				CoEsopModelInfo coEsopModelInfo = coEsopFileInfoService.getCoEsopModelInfo(modelCodeId,
						userPrincipal.getDataAuth(), productStep, productSide, groupId);
				if (coEsopModelInfo == null) {
					coEsopModelInfo = new CoEsopModelInfo();
					coEsopModelInfo.setId(coEsopModelId);
					coEsopModelInfo.setModelCodeId(modelCodeId); // 产品id
					coEsopModelInfo.setProductSide(productSide);// 生产面别
					coEsopModelInfo.setProductStep(productStep);// 生产阶别
					coEsopModelInfo.setGroupId(groupId);// 生产工序
				}
				coEsopModelInfo.setIsValid(isValid); // 是否有效
				coEsopModelInfo.setIsDefault(isDefault);// 是否默认
				coEsopModelInfo.setEditTime(DateKit.currentTime());
				coEsopModelInfo.setEditUser(userPrincipal.getUserId());
				coEsopFileInfoService.addCoEsopModelInfo(coEsopModelInfo, userPrincipal);
				coEsopFileInfoService.updateIsDefaultFlag(coEsopModelInfo.getId());
				// 新增文件产品信息关系表
				CoEsopFileModelInfoSub coEsopFileModelInfoSub = new CoEsopFileModelInfoSub();
				coEsopFileModelInfoSub.setId(coEsopFileModelSubId);
				coEsopFileModelInfoSub.setEsopFileId(id);
				coEsopFileModelInfoSub.setEsopModelId(coEsopModelInfo.getId());
				coEsopFileModelInfoSub.setEditTime(DateKit.currentTime());
				coEsopFileModelInfoSub.setEditUser(userPrincipal.getUserId());
				coEsopFileModelInfoSub.setIsValid(isValid);
				coEsopFileModelInfoSub.setIsDefault(isDefault);
				coEsopFileInfoService.addCoEsopFileModelInfoSub(coEsopFileModelInfoSub, userPrincipal);
				// 新增日志表
				CoEsopInfoLog coEsopInfoLog = new CoEsopInfoLog();
				// coEsopFileInfoService.addCoEsopInfoLog(coEsopModelInfo,userPrincipal);
				coEsopInfoLog.setId(coEsopLogId);
				coEsopInfoLog.setEsopInfoId(coEsopId); // PM_ESOP信息表
				coEsopInfoLog.setEsopModelInfoId(coEsopModelInfo.getId()); // PM_ESOP产品信息表
				coEsopInfoLog.setEsopFileModelIfnoSub(coEsopFileModelSubId); // PM_ESOP文件产品信息关系表
				coEsopInfoLog.setOperateType("2");// 1新增 2修改
				coEsopInfoLog.setModelCode(modelCode);
				coEsopInfoLog.setGroupId(groupId);
				coEsopInfoLog.setIsValid(isValid);
				coEsopInfoLog.setIsDetault(isDefault);
				coEsopInfoLog.setProductStep(productStep);
				coEsopInfoLog.setProductSide(productSide);
				coEsopInfoLog.setModelVer(modelVer);
				coEsopInfoLog.setFileName(coEsopFileInfo.getFileName());
				coEsopInfoLog.setFileCode(coEsopFileInfo.getFileCode());
				coEsopInfoLog.setFileVer(coEsopFileInfo.getFileVer());
				coEsopInfoLog.setFilePath(coEsopFileInfo.getFilePath());
				coEsopInfoLog.setEsopFileId(coEsopFileInfoid);
				coEsopFileInfoService.addCoEsopInfoLog(coEsopInfoLog, userPrincipal);
			}
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			transactionManager.rollback(transactionStatus);
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("操作失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("操作成功", "default_module"));

	}

	/**
	 * @Description: 产品配置新增
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月22日
	 */
	@PostMapping("/addCoEsopModelInfo")
	@ResponseBody
	public Object addCoEsopModelInfo(@RequestBody Map<String, Object> map) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String coEsopId = IdKit.getSortedID(); // 信息表ID
			String modelCodeId = StrKit.toString(map.get("modelCodeId"));// 产品bomId
			String productStep = StrKit.toString(map.get("productStep"));// 生产阶别
			String productSide = StrKit.toString(map.get("productSide"));// 生产面别
			String modelVer = StrKit.toString(map.get("modelVer"));// 产品版本
			String groupId = StrKit.toString(map.get("groupId"));// 工序ID
			List<Map<String, Object>> coEsopModelInfoById = coEsopFileInfoService.getCoEsopModelInfoById(modelCodeId,
					userPrincipal.getDataAuth());
			// 38616 马瑶旗 2024.4.25 coEsopModelInfoById 查出来为空，没有判空直接取值
			String itemCode = null;
			if (coEsopModelInfoById != null && !coEsopModelInfoById.isEmpty()) {
				itemCode = String.valueOf(coEsopModelInfoById.get(0).get("ITEM_CODE"));
			}

			if (StrKit.isBlank(modelCodeId) || "".equals(modelCodeId)) {
				transactionManager.rollback(transactionStatus);
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getPlatText("产品编号不能为空"));
			}
			if (StrKit.isBlank(productStep) || "".equals(productStep)) {
				transactionManager.rollback(transactionStatus);
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getPlatText("生产阶别不能为空"));
			}
			if (StrKit.isBlank(productSide) || "".equals(productSide)) {
				transactionManager.rollback(transactionStatus);
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getPlatText("生产面别不能为空"));
			}
			if (StrKit.isBlank(groupId) || "".equals(groupId)) {
				transactionManager.rollback(transactionStatus);
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getPlatText("生产工序不能为空"));
			}
			List<Map<String, Object>> fileList = (List<Map<String, Object>>) map.get("children");// 子表数据
			if (fileList.size() == 0) {
				transactionManager.rollback(transactionStatus);
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getPlatText("请至少选择一条文件信息"));
			}
			int count = coEsopFileInfoService.isExistEsopInfo(modelCodeId, userPrincipal.getDataAuth(), productStep,
					productSide, groupId, null);
			if (count > 0) {
				transactionManager.rollback(transactionStatus);
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getPlatText("产品编号,生产阶别,生产面别,工序已经存在"));
			}
			List<String> list = new ArrayList<String>();
			for (int i = 0; i < fileList.size(); i++) {
				String fileId = StrKit.toString(fileList.get(i).get("fileId")); // 文件名称
				list.add(fileId);
			}
			Map<String, Object> existRepeatedElements = CoEsopFileInfoController.existRepeatedElements(list);
			if (existRepeatedElements.get("flag") == "true") {
				transactionManager.rollback(transactionStatus);
				return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
						ServiceFacade.getMessageSource().getPlatText("存在相同的文件编号"));
			}
			// 新增产品表信息
			String esopModelId = IdKit.getSortedID();
			for (int i = 0; i < fileList.size(); i++) {
				String esopFileId = IdKit.getSortedID();// 产品id
				String coEsopModelId = IdKit.getSortedID();// 产品表ID
				String coEsopFileModelSubId = IdKit.getSortedID();// 关系表ID
				String esopFileModelId = IdKit.getSortedID();// 产品文件关联 id
				String fileId = StrKit.toString(fileList.get(i).get("fileId")); // 文件名称
				String fileName = StrKit.toString(fileList.get(i).get("fileName")); // 文件名称
				String fileCode = StrKit.toString(fileList.get(i).get("fileCode")); // 文件名称
				String fileVer = StrKit.toString(fileList.get(i).get("fileVer")); // 文件名称
				String fileSize = StrKit.toString(fileList.get(i).get("fileSize")); // 文件名称
				String fileUrl = StrKit.toString(fileList.get(i).get("fileUrl")); // 文件名称
				String filePath = StrKit.toString(fileList.get(i).get("filePath")); // 文件名称
				String isValid = StrKit.toString(fileList.get(i).get("isValid"));
				String isDefault = StrKit.toString(fileList.get(i).get("isDefault"));
				// 新增文件信息
				CoEsopFileInfo coEsopFileInfo = coEsopFileInfoService.getCoEsopFileInfoById(fileId);
				CoEsopInfo coEsopInfo = new CoEsopInfo();
				coEsopInfo.setId(esopFileId);
				coEsopInfo.setFileId(fileId);
				coEsopInfo.setFileCode(fileCode);
				coEsopInfo.setFileName(fileName);
				coEsopInfo.setFilePath(filePath);
				coEsopInfo.setFileSize(fileSize);
				coEsopInfo.setFileUrl(fileUrl);
				coEsopInfo.setFileVer(fileVer);
//				coEsopInfo.setIsDefault(isDefault);
//				coEsopInfo.setIsValid(isValid);
				if (coEsopFileInfo != null) {
					coEsopInfo.setAnnex(coEsopFileInfo.getAnnex());
				}

				coEsopFileInfoService.addCoEsopInfo(coEsopInfo, userPrincipal);
				CoEsopFileModelInfoSub coEsopFileModelInfoSub = new CoEsopFileModelInfoSub();
				coEsopFileModelInfoSub.setId(esopFileModelId);
				coEsopFileModelInfoSub.setEsopFileId(esopFileId);
				coEsopFileModelInfoSub.setEsopModelId(esopModelId);
				coEsopFileModelInfoSub.setIsValid(isValid);
				coEsopFileModelInfoSub.setIsDefault(isDefault);
				coEsopFileInfoService.addCoEsopFileModelInfoSub(coEsopFileModelInfoSub, userPrincipal);

				// 新增日志表
				CoEsopInfoLog coEsopInfoLog = new CoEsopInfoLog();
				// coEsopFileInfoService.addCoEsopInfoLog(coEsopModelInfo,userPrincipal);
				coEsopInfoLog.setId(IdKit.getSortedID());
				coEsopInfoLog.setEsopInfoId(coEsopId); // PM_ESOP信息表
				coEsopInfoLog.setEsopModelInfoId(coEsopModelId); // PM_ESOP产品信息表
				coEsopInfoLog.setEsopFileModelIfnoSub(coEsopFileModelSubId); // PM_ESOP文件产品信息关系表
				coEsopInfoLog.setOperateType("1");// 1新增 2修改
				coEsopInfoLog.setModelCode(itemCode);
				coEsopInfoLog.setGroupId(groupId);
				coEsopInfoLog.setIsValid(isValid);
				coEsopInfoLog.setIsDetault(isDefault);
				coEsopInfoLog.setProductStep(productStep);
				coEsopInfoLog.setProductSide(productSide);
				coEsopInfoLog.setFileName(fileName);
				coEsopInfoLog.setFileCode(fileCode);
				coEsopInfoLog.setFileVer(fileVer);
				coEsopInfoLog.setFilePath(filePath);
				coEsopInfoLog.setEsopFileId(fileId);
				coEsopInfoLog.setModelVer(modelVer);
				coEsopFileInfoService.addCoEsopInfoLog(coEsopInfoLog, userPrincipal);
			}
			CoEsopModelInfo coEsopModelInfo = new CoEsopModelInfo();
			coEsopModelInfo.setId(esopModelId);
			coEsopModelInfo.setModelCodeId(modelCodeId);
			coEsopModelInfo.setProductSide(productSide);
			coEsopModelInfo.setProductStep(productStep);
			coEsopModelInfo.setGroupId(groupId);
			coEsopFileInfoService.addCoEsopModelInfo(coEsopModelInfo, userPrincipal);
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getPlatText("操作失败"));
		}
		return Result.success(ServiceFacade.getMessageSource().getPlatText("操作成功"));

	}

	/**
	 * @Description: 获取文件ID
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月23日
	 */
	@PostMapping("/getByCoEsopInfoId")
	@ResponseBody
	public Object getByCoEsopInfoId(@RequestBody Map<String, Object> map) {

		try {
			String id = StrKit.toString(map.get("id"));
			List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			List<CoEsopFileModelInfoSub> subList = coEsopFileInfoService
					.getCoEsopFileModelInfoSubByCoEsopInfoModelId(id, userPrincipal.getDataAuth());
			for (int i = 0; i < subList.size(); i++) {
				CoEsopFileModelInfoSub coEsopFileModelInfoSub = subList.get(i);
				Map<String, Object> object = coEsopFileInfoService
						.getByCoEsopInfoId(coEsopFileModelInfoSub.getEsopFileId()).get(0);
				object.put("IS_VALID", coEsopFileModelInfoSub.getIsValid());
				object.put("IS_DEFAULT", coEsopFileModelInfoSub.getIsDefault());
				list.add(object);
			}
			return Result.success(HumpTurnUtil.toListCamelCase(list));
		} catch (Exception e) {
			// TODO: handle exception
			return Result.fail(ServiceFacade.getMessageSource().getProText("加载产品信息数据失败", "default_module"));
		}

	}

	/**
	 * @Description: TODO 产品配置 更新
	 * @param map
	 * @return
	 * @return Object
	 * @version v1.0
	 * @author lgh
	 * @date 2023年2月23日
	 */
	@PostMapping("/editCoEsopModelInfo")
	@ResponseBody
	public Object editCoEsopModelInfo(@RequestBody Map<String, Object> map) {
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
			String modelId = StrKit.toString(map.get("id"));// 数据id
//			CoEsopInfo coEsopInfo1=coEsopFileInfoService.getCoEsopInfoList(modelId);
			CoEsopModelInfo coEsopModelInfo = coEsopFileInfoService.getCoEsopModelInfo(modelId);
			ServiceFacade.getAppToolService().editSysDefCol(coEsopModelInfo, userPrincipal);
			ServiceFacade.getDaoSupport().update(coEsopModelInfo);
			String coEsopId = coEsopModelInfo.getId(); // 信息表ID
			String productStep = StrKit.toString(map.get("productStep"));// 生产阶别
			String productSide = StrKit.toString(map.get("productSide"));// 生产面别
			String modelVer = StrKit.toString(map.get("modelVer"));// 产品版本
			String groupId = StrKit.toString(map.get("groupId"));// 工序ID

			List<Map<String, Object>> fileList = (List<Map<String, Object>>) map.get("children");// 子表数据
			List<CoEsopFileModelInfoSub> coEsopFileModelInfoSubList = coEsopFileInfoService
					.getCoEsopFileModelInfoSubByCoEsopInfoModelId(modelId, userPrincipal.getDataAuth());
			for (int i = 0; i < coEsopFileModelInfoSubList.size(); i++) {
				CoEsopFileModelInfoSub coEsopFileModelInfoSub = coEsopFileModelInfoSubList.get(i);
				CoEsopInfo coEsopInfo = new CoEsopInfo();
				coEsopInfo.setId(coEsopFileModelInfoSub.getEsopFileId());
				// coEsopFileInfoService.delCoEsopInfo(coEsopInfo);
				coEsopFileInfoService.delCoEsopFileModelInfoSubByFileId(coEsopFileModelInfoSub);
			}

			for (int i = 0; i < fileList.size(); i++) {
				String esopFileId = IdKit.getSortedID();// 文件id
				String coEsopModelId = IdKit.getSortedID();// 产品表ID
				String coEsopFileModelSubId = IdKit.getSortedID();// 关系表ID
				String coEsopLogId = IdKit.getSortedID();// 日志表ID
				String esopFileModelId = IdKit.getSortedID();// 产品文件关联 id
				String fileId = StrKit.toString(fileList.get(i).get("fileId")); // 文件名称
				String fileName = StrKit.toString(fileList.get(i).get("fileName")); // 文件名称
				String fileCode = StrKit.toString(fileList.get(i).get("fileCode")); // 文件名称
				String fileVer = StrKit.toString(fileList.get(i).get("fileVer")); // 文件名称
				String fileSize = StrKit.toString(fileList.get(i).get("fileSize")); // 文件名称
				String fileUrl = StrKit.toString(fileList.get(i).get("fileUrl")); // 文件名称
				String filePath = StrKit.toString(fileList.get(i).get("filePath")); // 文件名称
				String isValid = StrKit.toString(fileList.get(i).get("isValid"));
				String isDefault = StrKit.toString(fileList.get(i).get("isDefault"));
				// 新增文件信息
				CoEsopFileInfo coEsopFileInfo = coEsopFileInfoService.getCoEsopFileInfoById(fileId);
				CoEsopInfo coEsopInfo = coEsopFileInfoService.getCoEsopInfo(fileId);
				if (coEsopInfo == null) {
					coEsopInfo = new CoEsopInfo();
					coEsopInfo.setId(esopFileId);
					coEsopInfo.setFileId(fileId);
					coEsopInfo.setFileCode(fileCode);
				}
				coEsopInfo.setFileName(fileName);
				coEsopInfo.setFilePath(filePath);
				coEsopInfo.setFileSize(fileSize);
				coEsopInfo.setFileUrl(fileUrl);
				coEsopInfo.setFileVer(fileVer);
				coEsopInfo.setAnnex(coEsopFileInfo.getAnnex());
				coEsopFileInfoService.addCoEsopInfo(coEsopInfo, userPrincipal);
				
				CoEsopFileModelInfoSub coEsopFileModelInfoSub = new CoEsopFileModelInfoSub();
				coEsopFileModelInfoSub.setId(esopFileModelId);
				coEsopFileModelInfoSub.setEsopFileId(coEsopInfo.getId());
				coEsopFileModelInfoSub.setEsopModelId(modelId);
				coEsopFileModelInfoSub.setIsValid(isValid);
				coEsopFileModelInfoSub.setIsDefault(isDefault);
				coEsopFileInfoService.addCoEsopFileModelInfoSub(coEsopFileModelInfoSub, userPrincipal);
				List<Map<String, Object>> coEsopModelInfoById = coEsopFileInfoService
						.getCoEsopModelAndBomAndItemInfoById(modelId, coEsopInfo.getId());
				String itemCode = String.valueOf(coEsopModelInfoById.get(0).get("MODEL_CODE_ID#_CO_ITEM#ITEM_CODE"));

				// 新增日志表
				CoEsopInfoLog coEsopInfoLog = new CoEsopInfoLog();
				coEsopInfoLog.setId(coEsopLogId);
				coEsopInfoLog.setEsopInfoId(coEsopId); // PM_ESOP信息表
				coEsopInfoLog.setEsopModelInfoId(coEsopModelId); // PM_ESOP产品信息表
				coEsopInfoLog.setEsopFileModelIfnoSub(coEsopFileModelSubId); // PM_ESOP文件产品信息关系表
				coEsopInfoLog.setOperateType("2");// 1新增 2修改
				coEsopInfoLog.setModelCode(itemCode);
				coEsopInfoLog.setGroupId(groupId);
				coEsopInfoLog.setIsValid(isValid);
				coEsopInfoLog.setIsDetault(isDefault);
				coEsopInfoLog.setProductStep(productStep);
				coEsopInfoLog.setProductSide(productSide);
				coEsopInfoLog.setFileName(fileName);
				coEsopInfoLog.setFileCode(fileCode);
				coEsopInfoLog.setFileVer(fileVer);
				coEsopInfoLog.setFilePath(filePath);
				coEsopInfoLog.setEsopFileId(fileId);
				coEsopInfoLog.setModelVer(modelVer);
				coEsopFileInfoService.addCoEsopInfoLog(coEsopInfoLog, userPrincipal);
			}
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			// TODO: handle exception
			transactionManager.rollback(transactionStatus);
			return Result.fail(ResponseCode.BAD_REQUEST.getCode(),
					ServiceFacade.getMessageSource().getProText("操作失败", "default_module"));
		}

		return Result.success(ServiceFacade.getMessageSource().getProText("操作成功", "default_module"));

	}

	/**
	 * 判断集合中是否存在重复元素
	 * 
	 * @param arr
	 * @return
	 */
	private static Map<String, Object> existRepeatedElements(List list) {
		Boolean flag = false;
		Map<String, Object> map = new HashMap<String, Object>();
		for (int i = 0; i < list.size(); i++) {
			for (int j = i + 1; j < list.size(); j++) {
				if (list.get(i).toString().equals(list.get(j).toString())) {
					flag = true;
					map.put("flag", flag);
					map.put("one", i + 1);
					map.put("two", j + 1);
					break;
				}
			}
			if (flag) {
				break;
			}
		}
		if (flag == false) {
			map.put("flag", flag);
		}
		return map;
	}

	@PostMapping("/editAuditCoEsopFileInfo")
	@ResponseBody
	public Response editAuditCoEsopFileInfo(@RequestBody Map<String, Object> map) {
		return coEsopFileInfoService.editAuditCoEsopFileInfo(map);
	}

}
