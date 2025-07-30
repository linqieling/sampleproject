package moredev.systemmodel.datacollection.service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.more.buss.db.doctype.WmsDocType;
import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.cache.CachingService;
import com.more.fw.api.file.model.UploadFileDetail;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.ArrayKit;
import com.more.fw.common.tools.FileKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.common.utils.print.PrintHelper;
import com.more.mes.util.log.BussLogger;

import moredev.common.cls.ScmTempPrint;
import moredev.common.cls.command.CommandMessage;
import moredev.common.cls.command.CommandMoNumberMessage;
import moredev.common.cls.command.CommandOperator;
import moredev.common.cls.command.CommandPrintMessage;
import moredev.datacenter.production.model.entity.WipKeypInfo;
import moredev.productionctrl.technologymanagement.esopmanage.model.entity.CoEsopInfo;
import moredev.systemmodel.datacollection.dao.CollectionDao;
import moredev.systemmodel.datacollection.enumeration.EnumCollectionType;
import moredev.systemmodel.datacollection.model.entity.ViewWmsDocItem;
import moredev.systemmodel.datacollection.model.vo.CollectionTextTypeVo;
import moredev.systemmodel.datacollection.model.vo.DocInfoVo;
import moredev.systemmodel.datacollection.model.vo.EsopFileVo;
import moredev.systemmodel.datacollection.model.vo.TechItemVo;

/**
 * @Title 数据采集操作Service
 * @Description 数据采集操作Service
 * @ClassName CollectionService
 * @Author wzy
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2023-1-17 wzy 创建类
 */
@Service
public class CollectionService {
	private final Log log = LogFactory.getLog(CollectionService.class);

	/**
	 * 
	 * @MethodName: getOrderSelBywork
	 * @Description: 通过工作中心获取指令
	 * @author wzy
	 * @param userPrincipal 用户信息
	 * @param workSn        工作中心sn
	 * @return Object
	 * @date 2023-1-18
	 */
	public Object getOrderSelByWork(UserPrincipal userPrincipal, String workSn) {
		CollectionDao mCollectionDao = new CollectionDao();
		return Result.success(
				mCollectionDao.getOrderSelByWork(userPrincipal.getUserId(), userPrincipal.getDataAuth(), workSn));
	}

	/**
	 * 
	 * @MethodName: getOrderSelByArea
	 * @Description: 通过仓库获取指令
	 * @author wzy
	 * @param userPrincipal 用户信息
	 * @param areaSn        仓库编码
	 * @return Object
	 * @date 2023-1-18
	 */
	public Object getOrderSelByArea(UserPrincipal userPrincipal, String areaSn) {
		CollectionDao mCollectionDao = new CollectionDao();
		return Result.success(
				mCollectionDao.getOrderSelByArea(userPrincipal.getUserId(), userPrincipal.getDataAuth(), areaSn));
	}

	/**
	 * 
	 * @MethodName: getOrderSelByDocType
	 * @Description: 通过单据类型获取指令
	 * @author wzy
	 * @param userPrincipal 用户信息
	 * @param docType       单据类型
	 * @return Object
	 * @date 2023-1-18
	 */
	public Object getOrderSelByDocType(UserPrincipal userPrincipal, String docType) {
		CollectionDao mCollectionDao = new CollectionDao();
		return Result.success(
				mCollectionDao.getOrderSelByDocType(userPrincipal.getUserId(), userPrincipal.getDataAuth(), docType));
	}

	/**
	 * 
	 * @MethodName: getDistinguishTextType
	 * @Description: 区分输入的类型
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-1-28
	 */
	public Object getDistinguishTextType(UserPrincipal userPrincipal, Map<String, Object> map) {
		Map<String, Object> resMap = new HashMap<String, Object>();
		try {
			CollectionTextTypeVo textTypeVo = JsonKit.fromJsonI18n(JsonKit.toJson(map), CollectionTextTypeVo.class);
			if (EnumCollectionType.INIT_WORK.getType().equals(textTypeVo.getType())) {
				// 初始化工作中心
				resMap = initWrokstation(userPrincipal, textTypeVo);
			} else if (EnumCollectionType.INPUT_STRING.getType().equals(textTypeVo.getType())) {
				// 输入值
				resMap = inputString(userPrincipal, textTypeVo);
			} else if (EnumCollectionType.INIT_DOC_INFO.getType().equals(textTypeVo.getType())) {
				// 初始化单据信息
				resMap = initDocInfo(userPrincipal, textTypeVo, "1");
			} else if (EnumCollectionType.INIT_DOC_NO.getType().equals(textTypeVo.getType())) {
				// 初始化单据信息
				resMap = initDocInfo(userPrincipal, textTypeVo, "2");
			} else if (EnumCollectionType.ADD_SYS_PARAM.getType().equals(textTypeVo.getType())) {

			}

		} catch (Throwable e) {
			// TODO: handle exception
			log.info("getDistinguishTextType", e);
			return Result.fail(e.toString());
		}
		return Result.success(resMap);
	}

	/**
	 * @Description: 初始化指令 输入单据类型/单据号
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date: 2021-2-19 WZY 调整，将表单id抽取出来设为全局变量
	 */
	private Map<String, Object> initWrokstation(UserPrincipal userPrincipal, CollectionTextTypeVo textTypeVo)
			throws IOException {
		String serverIp = HttpRequestContextHolder.getHttpRequestContext().getRequest().getHeader("Host");
		String clientIp = HttpRequestContextHolder.getHttpRequestContext().getRequest().getRemoteAddr();
		// 工作中心
		String mWorkStationSn = textTypeVo.getmWorkStationSn();
		// 仓库
		String mWhCode = textTypeVo.getmWhCode();
		// 指令
		String mCmdCode = textTypeVo.getmCmdCode();
		// 组织机构
		String dataAuth = userPrincipal.getDataAuth();
		// 输入值
		String inputString = textTypeVo.getInputString();
		// 车间/仓库
		String tftlType = textTypeVo.getTftlType();
		Map<String, Object> ajaxMap = new HashMap<String, Object>();
		CommandOperator cmdOp = null;
		CommandMessage message = null;
		int cmdType = 1;
		if (tftlType != null && !"".equals(tftlType)) {
			cmdType = Integer.parseInt(tftlType);
		}
		cmdOp = new CommandOperator(userPrincipal.getLoginName(), userPrincipal.getUserId(), dataAuth, "", "", clientIp,
				"", cmdType);
		cmdOp.input("INIT");
		if (cmdType == 1) {
			// 工作中心
			message = cmdOp.input(mWorkStationSn);
		} else {
			// 仓库
			message = cmdOp.input(mWhCode);
		}
		if (message.getFlag() && StrKit.isNotEmpty(mCmdCode)) {
			message = cmdOp.input(mCmdCode);
		}
		ajaxMap.put("message", JsonKit.toJson(message));
		ajaxMap.put("userId", userPrincipal.getUserId());
		// 获取CachingService对象
		CachingService cachingService = ServiceFacade.getCachingService();
		// 往缓存写入数据
		CollectionDao collectionDao = new CollectionDao();
		cachingService.put("user_command" + userPrincipal.getUserId(), "user_command" + userPrincipal.getUserId(),
				collectionDao.serialize(cmdOp));
		return ajaxMap;
	}

	/**
	 * @Description: 输入值
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	private Map<String, Object> inputString(UserPrincipal userPrincipal, CollectionTextTypeVo textTypeVo)
			throws IOException, ClassNotFoundException {
		BussLogger.productInfo(this.getClass(), "inputString begin...:" + System.nanoTime());
		// 获取CachingService对象
		CachingService cachingService = ServiceFacade.getCachingService();
		// 工作中心
		String mWorkStationSn = textTypeVo.getmWorkStationSn();
		// 仓库
		String mWhCode = textTypeVo.getmWhCode();
		// 指令
		String mCmdCode = textTypeVo.getmCmdCode();
		// 组织机构
		String dataAuth = userPrincipal.getDataAuth();
		// 输入值
		String inputString = textTypeVo.getInputString();
		// 车间/仓库
		String tftlType = textTypeVo.getTftlType();
		// 单据类型
		String mDocType = textTypeVo.getmDocType();
		// 单据
		String mDocNo = textTypeVo.getmDocNo();
		// 重量
		String mWeight = textTypeVo.getmWeight();

		String mTgCode = textTypeVo.getmTgCode();
		// 是否需要打印
		Boolean mIsPrint = StrKit.isBlank(StrKit.toString(textTypeVo.getmIsPrint())) ? false : textTypeVo.getmIsPrint();
		CollectionDao collectionDao = new CollectionDao();
		String obj = cachingService.getValue("user_command" + userPrincipal.getUserId(),
				"user_command" + userPrincipal.getUserId(), String.class);
		BussLogger.productInfo(this.getClass(), "inputString getCache...:" + System.nanoTime());
		CommandOperator cmdOp = null;
		Map ajaxMap = new HashMap();
		if (StrKit.isBlank(obj)) {
			return initWrokstation(userPrincipal, textTypeVo);
		}
		try {
			cmdOp = (CommandOperator) collectionDao.serializeToObject(obj);
			BussLogger.productInfo(this.getClass(), "inputString cast CommandOperator...:" + System.nanoTime());
		} catch (ClassNotFoundException e) {
			// TODO Auto-generated catch block
			log.error("inputString",e);
		}
		JdbcTransactionDefinition definition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
		// 配置事务隔离级别为：可重复读
		// definition.setIsolationLevel(IsolationLevel.REPEATABLE_READ);
		// 配置事务传播行为：总是开启新事务
		definition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus status = null;
		try {
			CollectionDao mCollectionDao = new CollectionDao();
			CommandMessage message = null;
			try {

				status = transactionManager.getTransaction(definition);
				BussLogger.productInfo(this.getClass(), "inputString getTransaction...:" + System.nanoTime());
				message = cmdOp.input(inputString.trim());
				cmdOp.addCurrentParam("M_WEIGHT", mWeight);
				cmdOp.addCurrentParam("M_TG_CODE", mTgCode);
				if (message.getReturnMessage().startsWith("NG")) {
					transactionManager.rollback(status);
				} else {
					transactionManager.commit(status);
				}
				BussLogger.productInfo(this.getClass(), "inputString getTransaction last...:" + System.nanoTime());
			} catch (Throwable e) {
				BussLogger.productInfo(this.getClass(), "inputString transaction exception...:" + e.toString());
				transactionManager.rollback(status);
			}
			List<Map> printList = new ArrayList<Map>();
			String tempStr = message.toString();
			// 如果存在打印的情况
			String printOrient = "1";
//			&& mIsPrint
			if (message.getFlag() && message.getPrintMessage() != null && message.getPrintMessage().size() > 0) {
				PrintHelper printHelper = new PrintHelper();
				for (CommandPrintMessage msg : message.getPrintMessage()) {
					String printer = msg.getPrinter();
					String template = msg.getTemplate();
					String inputStr = msg.getInputString();
					LabelTemplate labelTemplate = mCollectionDao.getLabelTemplate(template);
					if (labelTemplate != null) {
						// LABEL_PRINT_DIRECTION
						printOrient = labelTemplate.getLabelName();
					}

					Map printMap = printHelper.getLabelDetailInfo(template, inputStr);
					if (printMap != null) {
						printMap.put("printer", printer);
						printMap.put("template", template);
						printMap.put("inputStr", inputStr);
						printMap.put("printOrient", printOrient);
						ScmTempPrint stp = new ScmTempPrint();
						Map finalPrintMap = stp.generateHtml(printMap, 1, 1);
						printList.add(finalPrintMap);
					}
				}
			}
			CommandMoNumberMessage moNumberMessage = message.getMoNumberMessage();
			// setReturnMessage(message);
			ajaxMap.put("message", JsonKit.toJson(message));
			ajaxMap.put("printList", printList);
			ajaxMap.put("moNumberObject", moNumberMessage);
			String _ProductSn = StrKit.toString(cmdOp.getParams().get("_SYS_PARAM").get("__PRODUCT_SN"));
			if (message.getFlag() && message.getProductSn() != ""
					&& message.getProductSn().equals(_ProductSn) == false) {
				_ProductSn = message.getProductSn();
				cmdOp.getParams().get("_SYS_PARAM").put("__PRODUCT_SN", _ProductSn);
			}
			BussLogger.productInfo(this.getClass(), "inputString put cache...:" + System.nanoTime());
			// 往缓存写入数据
			cachingService.put("user_command" + userPrincipal.getUserId(), "user_command" + userPrincipal.getUserId(),
					collectionDao.serialize(cmdOp));
			BussLogger.productInfo(this.getClass(), "inputString put end...:" + System.nanoTime());
			// 添加部件描述
			ajaxMap.put("assyDesc", cmdOp.getParams().get("_OUT_PARAM").get("M_PART_DESC"));

			/* 尝试获取点位图片 NYJ 2019年9月19日 */
			ajaxMap.put("M_POINT_IMG_PATH", cmdOp.getParams().get("_OUT_PARAM").get("M_POINT_IMG_PATH"));
			BussLogger.productInfo(this.getClass(), "inputString final...:" + System.nanoTime());
		} catch (Throwable e) {
			// TODO: handle exception
			log.info("inputString", e);
		}
		return ajaxMap;
	}

	/**
	 * @Description: 初始化单据类型
	 * @Param:
	 * @return:
	 * @Author:caojf
	 * @Date:
	 */
	private Map<String, Object> initDocInfo(UserPrincipal userPrincipal, CollectionTextTypeVo textTypeVo,
			String initDocType) throws IOException, ClassNotFoundException {
		// TODO Auto-generated method stub
		String serverIp = HttpRequestContextHolder.getHttpRequestContext().getRequest().getHeader("Host");
		String clientIp = HttpRequestContextHolder.getHttpRequestContext().getRequest().getRemoteAddr();
		// 工作中心
		String mWorkStationSn = textTypeVo.getmWorkStationSn();
		// 仓库
		String mWhCode = textTypeVo.getmWhCode();
		// 指令
		String mCmdCode = textTypeVo.getmCmdCode();
		// 组织机构
		String dataAuth = userPrincipal.getDataAuth();
		// 输入值
		String inputString = textTypeVo.getInputString();
		// 车间/仓库
		String tftlType = textTypeVo.getTftlType();
		// 单据类型
		String mDocType = textTypeVo.getmDocType();
		// 单据
		String mDocNo = StrKit.isBlank(textTypeVo.getmDocNo()) ? "" : textTypeVo.getmDocNo();
		// 重量
		String mWeight = textTypeVo.getmWeight();
		Map ajaxMap = new HashMap();
		CommandOperator cmdOp = null;
		CommandMessage message = null;
		List<Map> docList = new ArrayList<Map>();
		int cmdType = 1;
		if (tftlType != null && !"".equals(tftlType)) {
			cmdType = Integer.parseInt(tftlType);
		}
		// 获取CachingService对象
		CachingService cachingService = ServiceFacade.getCachingService();
		CollectionDao collectionDao = new CollectionDao();
		String obj = cachingService.getValue("user_command" + userPrincipal.getUserId(),
				"user_command" + userPrincipal.getUserId(), String.class);
		if (StrKit.isBlank(obj)) {
			return initWrokstation(userPrincipal, textTypeVo);
		}
		try {
			cmdOp = (CommandOperator) collectionDao.serializeToObject(obj);
		} catch (ClassNotFoundException e) {
			// TODO Auto-generated catch block
			log.info("initDocInfo", e);
		}
		if ("1".equals(initDocType)) {
			if (mDocType != null && !"".equals(mDocType)) {
				message = cmdOp.initDocType(mDocType);
			}
		} else if ("2".equals(initDocType)) {
			message = cmdOp.initDocNo(mDocNo);
		}
		// 往缓存写入数据
		cachingService.put("user_command" + userPrincipal.getUserId(), "user_command" + userPrincipal.getUserId(),
				collectionDao.serialize(cmdOp));
		ajaxMap.put("message", JsonKit.toJson(message));
		ajaxMap.put("userId", userPrincipal.getUserId());
		return ajaxMap;
	}

	/**
	 * 
	 * @MethodName: getDocInfoByDocNo
	 * @Description: 通过单号获取单据信息
	 * @author wzy
	 * @param map
	 * @return Object
	 * @date 2023-1-28
	 */
	public Object getDocInfoByDocNo(UserPrincipal userPrincipal, Map<String, Object> map) {
		DocInfoVo infoVo;
		Map<String, Object> ajaxMap = new HashMap<String, Object>();
		List<ViewWmsDocItem> docItems = new ArrayList<ViewWmsDocItem>();
		try {
			CollectionDao collectionDao = new CollectionDao();
			infoVo = JsonKit.fromJsonI18n(JsonKit.toJson(map), DocInfoVo.class);
			if (StrKit.isNotBlank(infoVo.getDocNo())) {
				WmsDocType docTypeEntity = CollectionDao.getDocItemType(userPrincipal.getDataAuth(),
						infoVo.getDocType());
				String operateType = docTypeEntity.getOperateType();
				ajaxMap.put("operateType", operateType);
				switch (operateType) {
				case "1":
					// 入库表单
					docItems = collectionDao.getDocItemInfoByRec(userPrincipal.getDataAuth(), infoVo.getDocNo());
					break;
				case "2":
					// 生产领料表单
					docItems = collectionDao.getDocItemInfoByOut(userPrincipal.getDataAuth(), infoVo.getDocNo());
					break;
				case "4":
					// 调拨表单
					docItems = collectionDao.getDocItemInfoByAllot(userPrincipal.getDataAuth(), infoVo.getDocNo());
					break;
				default:
					break;
				}
			}
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			log.info("getDocInfoByDocNo", e);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			log.info("getDocInfoByDocNo", e);
		}

		return Result.success(docItems);
	}

	public Object getMoNumber(UserPrincipal userPrincipal, String moNumber) {
		// TODO Auto-generated method stub
		String dataAuth = userPrincipal.getDataAuth();
		return Result.success(CollectionDao.getMoNumber(dataAuth, moNumber));
	}

	public Object getKeypInfo(UserPrincipal userPrincipal, Map<String, Object> map) {
		// TODO Auto-generated method stub
		String dataAuth = userPrincipal.getDataAuth();
		List<TechItemVo> itemVos = CollectionDao.getTechItem(dataAuth, StrKit.toString(map.get("moNumber")),
				StrKit.toString(map.get("groupCode")));
		if (ArrayKit.isNotEmpty(itemVos)) {
			for (TechItemVo techItemVo : itemVos) {
				List<WipKeypInfo> keypInfos = CollectionDao.getWipKeypInfo(dataAuth,
						StrKit.toString(map.get("moNumber")), StrKit.toString(map.get("groupCode")),
						techItemVo.getAssySeq());
				if (ArrayKit.isNotEmpty(keypInfos)) {
					String keypSn = "";
					BigDecimal keypQty = null;
					for (WipKeypInfo keypInfo : keypInfos) {
						if (keypSn.equals("")) {
							keypSn = keypInfo.getKeypSn();
							keypQty = keypInfo.getKeypQty();
						} else {
							keypSn += "," + keypInfo.getKeypSn();
							keypQty = keypQty.add(keypInfo.getKeypQty());
						}
					}
					techItemVo.setKeypSn(keypSn);
					techItemVo.setKeypQty(keypQty);
				}
			}
		}
		return Result.success(itemVos);
	}

	/**
	 * 
	 * @MethodName: getEsopInfoById
	 * @Description: 通过esopId获取文件信息
	 * @author wzy
	 * @param esopId 文件ID
	 * @return Object
	 * @date 2023-5-5
	 */
	public Object getEsopInfoById(String esopId) {
		// TODO Auto-generated method stub
		CollectionDao mCollectionDao = new CollectionDao();
		String[] esopIds = esopId.split(",");
		Map<String, Object> resMap = new HashMap<String, Object>();
		List<EsopFileVo> pdfList = new ArrayList<EsopFileVo>();
		List<EsopFileVo> imageList = new ArrayList<EsopFileVo>();
		List<EsopFileVo> videoList = new ArrayList<EsopFileVo>();
		for (int i = 0; i < esopIds.length; i++) {
			List<CoEsopInfo> esopList = mCollectionDao.getEsopInfoByEsopId(esopIds[i]);
			for (CoEsopInfo esopInfo : esopList) {
				EsopFileVo fileVo = new EsopFileVo();
				String fileFormat = FileKit.getSuffix(esopInfo.getFilePath());
				// String filePath =
				// ServiceFacade.getStorageService().getOpenFileUrl(esopInfo.getFilePath());
				String filePath = esopInfo.getFileUrl();
				String fileName = esopInfo.getFileName();
				fileVo.setName(fileName);
				fileVo.setUrl(filePath);
				if (fileFormat.equals("mp4")) {
					videoList.add(fileVo);
				} else if (fileFormat.equals("jpg")) {
					imageList.add(fileVo);
				} else if (fileFormat.equals("pdf")) {
					pdfList.add(fileVo);
				}
			}
		}
		resMap.put("pdf", pdfList);
		resMap.put("image", imageList);
		resMap.put("video", videoList);
		return Result.success(resMap);
	}

	public Object showMoEsopFile(UserPrincipal userPrincipal, Map<String, Object> map) {
		// TODO Auto-generated method stub
		Map<String, Object> resMap = new HashMap<String, Object>();
		try {
			String modelCodeId = StrKit.toString(map.get("modelCodeId"));
			String proSide = StrKit.toString(map.get("proSide"));
			String proStep = StrKit.toString(map.get("proStep"));
			String groupId = StrKit.toString(map.get("groupId"));
			CollectionDao mCollectionDao = new CollectionDao();
			List<CoEsopInfo> esopList = mCollectionDao.showMoEsopFile(modelCodeId, proSide, proStep, groupId,
					userPrincipal.getDataAuth());

			List<EsopFileVo> pdfList = new ArrayList<EsopFileVo>();
			List<EsopFileVo> imageList = new ArrayList<EsopFileVo>();
			List<EsopFileVo> videoList = new ArrayList<EsopFileVo>();
			for (CoEsopInfo esopInfo : esopList) {
				String fileFormat = FileKit.getSuffix(esopInfo.getFilePath());
				// String filePath =
				// ServiceFacade.getStorageService().getOpenFileUrl(esopInfo.getFilePath());
				List<UploadFileDetail> list = ServiceFacade.getFileService()
						.getUploadFileDetailByGroupId(esopInfo.getAnnex());
				for (UploadFileDetail file : list) {

					EsopFileVo fileVo = new EsopFileVo();
					String filePath = file.getUrl();
					String fileName = file.getName();
					fileVo.setName(fileName);
					fileVo.setUrl(filePath);
					if (fileFormat.equals("mp4")) {
						videoList.add(fileVo);
					} else if (fileFormat.equals("jpg")) {
						imageList.add(fileVo);
					} else if (fileFormat.equals("pdf")) {
						pdfList.add(fileVo);
					}
				}
			}
			resMap.put("pdf", pdfList);
			resMap.put("image", imageList);
			resMap.put("video", videoList);

		} catch (Exception e) {
			// TODO: handle exception
			log.error(e);
			Result.fail("500", e.getMessage());
		}
		return Result.success(resMap);
	}

}
