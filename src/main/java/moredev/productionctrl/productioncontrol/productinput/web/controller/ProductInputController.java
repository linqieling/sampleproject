package moredev.productionctrl.productioncontrol.productinput.web.controller;

import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.base.wms.receive.func.InitPrintCommonController;
import moredev.common.cls.ScmTempPrint;
import moredev.mesinfo.productionplan.productiontasks.model.entity.PmMoOnline;
import moredev.productionctrl.productioncontrol.productinput.dao.ProductInputBuss;
import moredev.productionctrl.productioncontrol.productinput.model.form.ProductInputForm;
import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipTracking;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 
 * @ClassName: ProductInputController
 * @Description: 产品投入controller
 * @author wangxiang
 * @date 2023-04-03 14:21:39
 */

@RestController
@RequestMapping("/webmvc/api/productioncontrol/input")
public class ProductInputController {
	private static final Logger logger = LoggerFactory.getLogger(InitPrintCommonController.class);

	/**
	 * 
	 * @MethodName: replaceKeypSn
	 * @Description: 替换组件SN
	 * @author wangxiang
	 * @return Object
	 * @date 2023-04-06 19:21:19
	 */
	@PostMapping("/replace")
	@ResponseBody
	public Object replaceKeypSn(@RequestBody ProductInputForm form) {
		// 主键
		String keypId = form.getKeypId();
		// 替换的SN
		String newKeypSn = form.getNewKeypSn();
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			ProductInputBuss.replaceKeypSn(keypId, newKeypSn);
			transactionManager.commit(transactionStatus);
		} catch (Exception e1) {
			transactionManager.rollback(transactionStatus);
			return Result.fail(e1.getMessage());
		} catch (Throwable e) {
			transactionManager.rollback(transactionStatus);
			return Result.fail(ServiceFacade.getMessageSource().getProText("替换失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("替换成功", "default_module"));
	}

	/**
	 * 
	 * @MethodName: unbind
	 * @Description: 解绑SN
	 * @author wangxiang
	 * @return Object
	 * @date 2023-04-06 19:21:19
	 */
	@PostMapping("/unbind/{id}")
	@ResponseBody
	public Object unbind(@PathVariable("id") String id) {
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			ProductInputBuss.unbind(id);
			transactionManager.commit(transactionStatus);
		} catch (Throwable e) {
			transactionManager.rollback(transactionStatus);
			return Result.fail(ServiceFacade.getMessageSource().getProText("解绑失败", "default_module"));
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("解绑成功", "default_module"));
	}

	/**
	 * 
	 * @MethodName: doProcedure
	 * @Description:产品过站
	 * @author wangxiang
	 * @return Object
	 * @date 2023-04-06 19:21:19
	 */
	@PostMapping("/doProcedure")
	@ResponseBody
	public Object doProcedure(@RequestBody ProductInputForm form) {
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String loginName = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLoginName();
		String locale = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale();
		// 产品SN
		String proSn = form.getProSn();
		// 工作中心ID
		String workStationId = form.getWorkStationId();
		// 工作中心SN
		String workStationSn = form.getWorkStationSn();
		// 制令单号
		String moNumber = form.getMoNumber();
		String moNumberId = form.getMoNumberId();
		String groupId = form.getGroupId();
		// 隐藏打印机下拉框值
		String printDeviceVal = form.getPrintDeviceVal();
		String res = "";
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		String printId = "";
		try {
			transactionStatus = transactionManager.getTransaction();
			Map<String, Object> checkProSnRes = ProductInputBuss.checkProSn2(dataAuth, proSn, workStationId,
					workStationSn, locale, loginName);
			res = StrKit.toString(checkProSnRes.get("RES"));
			if (res.startsWith("NG")) {
				transactionManager.rollback(transactionStatus);
				return Result.fail(res);
			}
			// 下一道工序ID
			String nextGroupId = StrKit.toString(checkProSnRes.get("M_NEXT_GROUP_ID"));
			String isInput = StrKit.toString(checkProSnRes.get("M_IS_INPUT"));

			Map<String, Object> resMap = ProductInputBuss.scSaveSnByProcedure(dataAuth, workStationId, workStationSn,
					proSn, loginName, moNumber, nextGroupId, isInput, locale);
			res = resMap.get("RES").toString();
			// 过站成功后清除组件SN和组装时间，组装人字段
			if (!res.startsWith("OK")) {
				transactionManager.rollback(transactionStatus);
				return Result.fail(res);
			}

			// 获取自动打印模板id
			if (res.contains("##PRINT:")) {
				// 界面上是否已经选择了隐藏的打印机
				if (StrKit.isBlank(printDeviceVal)) {
					transactionManager.rollback(transactionStatus);
					return Result.fail(ServiceFacade.getMessageSource().getProText("摩尔云打印客户端未安装, 请先下载安装,无法在线打印",
							"default_module"));
				}
				String resSub = res.substring(res.indexOf("##PRINT:"));
				String[] printRes = resSub.split(",");
				if (printRes.length > 0) {
					String[] printResId = printRes[0].split(":");
					if (printResId.length > 1) {
						printId = printResId[1];
					}
				}
			}

			ProductInputBuss.editKeypStatus(proSn, moNumberId, groupId, dataAuth, "Y", "2");
			transactionManager.commit(transactionStatus);

		} catch (Throwable e) {
			transactionManager.rollback(transactionStatus);
			return Result.fail(ServiceFacade.getMessageSource().getProText("过站失败:", "default_module") + res);
		}
		return Result.success(ServiceFacade.getMessageSource().getProText("过站成功", "default_module") + "," + printId);
	}

	/**
	 * @Description: 单据标签打印
	 * @param @param  <T>
	 * @param @return 参数
	 * @return T 返回类型
	 * @author chs
	 * @date 2023年5月12日
	 */
	@PostMapping("/docPrint")
	@ResponseBody
	public <T> T localPrint() {

		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String jsnStr = HttpRequestContextHolder.getHttpRequestContext().getRequestPostData();
		JSONObject jsonObject = new JSONObject(jsnStr);
		DaoSupport daoSupport = HttpRequestContextHolder.getHttpRequestContext().getDaoSupport();
		String proSn = jsonObject.optString("itemSn");
		String addType = jsonObject.optString("addType");
		String labelId = jsonObject.optString("labelId");
		String userId = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getUserId();
		Map<String, Object> resMap = new HashMap<String, Object>(10);
		try {
			BussTemplateDao bussTemplateDao = new BussTemplateDao();
			Map<String, Object> labelDetailInfo = bussTemplateDao.getLabelDetailInfo(labelId, proSn, dataAuth, addType,
					null);
			// 标签子集数据
			List<Map<String, Object>> subList = new ArrayList<Map<String, Object>>();
			labelDetailInfo.put("subList", subList);
			ScmTempPrint scmTempPrint = new ScmTempPrint();
			resMap = scmTempPrint.generateHtml(labelDetailInfo, 0, 0);
			return (T) resMap;
		} catch (Exception e) {
			// TODO: handle exception
			logger.error("打印失败" + e.getMessage());
			return (T) Result.fail("打印失败");
		}

	}

	/**
	 * 
	 * @MethodName: scan
	 * @Description: 条码扫描
	 * @author wangxiang
	 * @param id
	 * @return PacktacticsInfoVo
	 * @date 2023-02-20 16:32:11
	 */
	@PostMapping("/scan")
	@ResponseBody
	public Object scan(@RequestBody ProductInputForm form) {
		String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
		String loginName = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLoginName();
		String locale = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getLocale();
		logger.info("[条码扫码] -----------------》locale："+locale);
		// 校验当前输入的是产品SN ,还是组装件SN
		String scanSn = form.getScanSn();
		// 产品SN
		String proSn = form.getProSn();
		if (StrKit.isNotBlank(proSn) && proSn.equals(scanSn)) {
			proSn = "";
		}
		// 工作中心ID
		String workStationId = form.getWorkStationId();
		// 工作中心SN
		String workStationSn = form.getWorkStationSn();
		// 产品id
		String modelCodeId = form.getModelCodeId();
		// 工序ID
		String groupId = form.getGroupId();
		// 制令单Id
		String moNumberId = form.getMoNumberId();
		// 制令单号
		String moNumber = form.getMoNumber();
		Map<String, Object> resMap = new HashMap<String, Object>(1);
		ServiceFacade.getAppShareCachingService().put("pageProductInpput", "assySeq", form.getAssySeq());
		logger.info("[条码扫码] -----------------》assySeq："+form.getAssySeq());
		// 数据库事务
		JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		// 是否投入
		String isInput = "N";
		// 下一道工序ID
		String nextGroupId = "";
		// 是否绑定组件跟产品SN
		String bindFlag = "1";
		String type = "";
		try {
			transactionStatus = transactionManager.getTransaction();
			// 判断是否已扫产品SN
			if (StrKit.isBlank(proSn)) {
				String proSnCopy = "";
				bindFlag = "0";
				// 产品SN为空,先查询下组件SN是否存在,存在则返回对应绑定的ProSn
				String resSn = ProductInputBuss.queryProSnByKeypSn(scanSn, dataAuth);
				if (!StrKit.isBlank(resSn)) {
					// 如果扫描的是组件，把产品SN赋值给扫描SN
					scanSn = resSn;
				}
				// 该工单是否是工单号段管控
				int count = ProductInputBuss.countProductSn(moNumber, dataAuth);
				if (count > 0) {
					// 组件SN校验，判断条码规则，以及是否使用
					Map<String, Object> chekKeypSn = ProductInputBuss.checkKeypSn(scanSn, dataAuth, moNumber, locale,
							moNumberId, modelCodeId, groupId, proSn, workStationId, true);

					// 获取投入工序的工单号段顺序的产品SN
					String projectProSn = ProductInputBuss.queryProductSnByMo(moNumber, groupId, dataAuth);
					if (StrKit.toString(chekKeypSn.get("res")).equals("OK")) {
						if (!StrKit.isBlank(projectProSn)) {
							// 输入的是组件，且获取到未投入的产品SN，需进行绑定
							bindFlag = "1";
							proSn = projectProSn;
						} else {
							// 当作输入产品SN进行校验
							proSn = scanSn; 
						}
					} else {
						// 不是组件SN
						// 当作输入产品SN进行校验
						proSn = scanSn; 
					}
					proSnCopy = proSn;
				} else {
					// 不是工单号段管控,只能输入产品SN
					proSnCopy = scanSn;
				}

				if ("0".equals(bindFlag)) {
					// 校验产品SN
					Map<String, Object> checkProSnRes = ProductInputBuss.checkProSn2(dataAuth, proSnCopy, workStationId,
							workStationSn, locale, loginName);

					// 是否投入
					isInput = StrKit.toString(checkProSnRes.get("M_IS_INPUT"));
					// 下一道工序ID
					nextGroupId = StrKit.toString(checkProSnRes.get("M_NEXT_GROUP_ID"));
					if (!StrKit.toString(checkProSnRes.get("RES")).startsWith("OK")) {

						if ("N".equals(isInput)) {
							String moNumberCheck = StrKit.toString(checkProSnRes.get("M_MO_NUMBER"));
							if (StrKit.isNotBlank(moNumber) && StrKit.isNotBlank(moNumberCheck) && !moNumber.equals(moNumberCheck)) {
								throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), ServiceFacade
										.getMessageSource().getProText("产品SN校验失败:产品SN与制令单不匹配", "default_module") + moNumberCheck);
							}
						}
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
								ServiceFacade.getMessageSource().getProText("产品SN校验失败:", "default_module")
										+ StrKit.toString(checkProSnRes.get("RES")));
					}
					// 判断组件是否组装完成，完成直接过站
					boolean isFinish = ProductInputBuss.isFinishAssemble(proSnCopy, modelCodeId, groupId, moNumber);
					proSn = proSnCopy;
					if (!isFinish) {
						type = "showKeyp";
					} else {
						type = "doProcedure";
					}
				}
			}
			WipTracking wipTracking = ProductInputBuss.getWipTrackingInfoByProSn(proSn, dataAuth);
			if (null != wipTracking) {
				if (!moNumber.equals(wipTracking.getMoNumber())) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("产品SN校验失败:产品SN与制令单不匹配", "default_module")
									+ wipTracking.getMoNumber());
				}
			}
			if ("1".equals(bindFlag)) {
				// 校验产品SN
				Map<String, Object> checkProSnRes = ProductInputBuss.checkProSn2(dataAuth, proSn, workStationId,
						workStationSn, locale, loginName);
				// 产品SN 校验失败
				if (!StrKit.toString(checkProSnRes.get("RES")).startsWith("OK")) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("产品SN校验失败:", "default_module")
									+ StrKit.toString(checkProSnRes.get("RES")));
				}
				// 是否投入
				isInput = StrKit.toString(checkProSnRes.get("M_IS_INPUT"));
				// 下一道工序ID
				nextGroupId = StrKit.toString(checkProSnRes.get("M_NEXT_GROUP_ID"));

				// 组件SN校验，判断条码规则，以及是否使用
				Map<String, Object> chekKeypSn = ProductInputBuss.checkKeypSn(scanSn, dataAuth, moNumber, locale,
						moNumberId, modelCodeId, groupId, proSn, workStationId, true);

				if (!StrKit.toString(chekKeypSn.get("res")).equals("OK")) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("组件SN校验失败:", "default_module")
									+ StrKit.toString(chekKeypSn.get("msg")));
				}
				// 获取物料
				String itemCodeId = StrKit.toString(chekKeypSn.get("itemCodeId"));
				// 调用组装逻辑，将组件与产品SN进行绑定
				String bingRes = ProductInputBuss.bindProSn(scanSn, proSn, workStationId, moNumberId, modelCodeId,
						groupId, itemCodeId, moNumber);
				if (!"OK".equals(bingRes)) {
					throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
							ServiceFacade.getMessageSource().getProText("绑定组件失败:", "default_module") + bingRes);
				}
				// 绑定完组件判断下是否完成
				boolean isFinish = ProductInputBuss.isFinishAssemble(proSn, modelCodeId, groupId, moNumber);
				if (!isFinish) {
					type = "showKeyp";
				} else {
					type = "doProcedure";
				}
			}

			// 组装完成
			resMap.put("proSn", proSn);
			resMap.put("isInput", isInput);
			resMap.put("nextGroupId", nextGroupId);
			resMap.put("type", type);
			transactionManager.commit(transactionStatus);
			return Result.success(resMap);

		} catch (Exception e) {
			transactionManager.rollback(transactionStatus);
			logger.info("======sanc报错{}=======", e);
			return Result.fail(e.getMessage());
		} catch (Throwable e) {
			transactionManager.rollback(transactionStatus);
			logger.info("======sanc报错{}=======", e);
			return Result.fail(e.getMessage());
		}
	}

	/**
	 * 
	 * @MethodName: scan
	 * @Description: 条码扫描
	 * @author wangxiang
	 * @param id
	 * @return PacktacticsInfoVo
	 * @date 2023-02-20 16:32:11
	 */
	@PostMapping("/checkTechGroup")
	@ResponseBody
	public Object checkTechGroup(@RequestBody ProductInputForm form) {
		PmMoOnline moOnline = ProductInputBuss.getPmOnileInfo(form.getMoNumberId());
		boolean isFlag = ProductInputBuss.checkIsExtis(moOnline.getTechId(), form.getGroupId());
		if (isFlag) {
			return Result.success("OK");
		}
		return Result.fail("NG");
	} 

}
