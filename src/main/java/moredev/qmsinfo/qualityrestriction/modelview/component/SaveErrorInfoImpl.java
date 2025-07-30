
package moredev.qmsinfo.qualityrestriction.modelview.component;

import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;

import com.more.buss.db.stockmateria.WmsStockInfo;
import com.more.buss.db.wms.scrap.ScrapDetail;
import com.more.buss.db.wms.scrap.ScrapDoc;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.ListKit;
import com.more.fw.common.tools.NumberKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.barcodeconfig.rule.RuleOperation;
import com.more.mes.base.wms.scrap.BussScrap;
import com.more.mes.base.wms.wmsstock.BussWmsStock;
import com.more.mes.common.barcode.GetSnService;
import com.more.mes.common.utils.foundation.CommonMethod;

import moredev.baseinfo.configurationcenter.materiel.materialinfo.BussItem;
import moredev.qmsinfo.qualityrestriction.dao.InspectionDao;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectErrorInfo;
import moredev.qmsinfo.qualityrestriction.model.entity.QmInspectParentInfo;

/**
 * 
 * @ClassName: SaveErrorInfoImpl
 * @Description: 品质检验单--不良处理--保存
 * @author wangxiang
 * @date 2022-11-15 19:06:41
 */
public class SaveErrorInfoImpl implements FuncService
{

    @Override
	public <T> T exeFunc(ModelRequestContext context) {
    	HttpServletRequest request = context.getRequest();
    	// 表单数据
		String jsonStr = context.getRequestPostData(request);
		// 参数据校验
		JSONObject jsonObject = null;
		if (!StrKit.isEmpty(jsonStr)) {
			jsonObject = new JSONObject(jsonStr);
		} else {
			return (T) Result.fail("参数不能为空");
		}
		String returnstr = "维修成功";
		//物料产品SN
		String itemSn = jsonObject.optString("itemSn");
		//处理方式
		String handleType = jsonObject.optString("handleType");
//		//处理方式  OQC
//		String handTypeOqc = jsonObject.optString("handTypeOqc");
		//检验阶别
		String testStep = jsonObject.optString("testStep");
		//单据号
		String docNo = jsonObject.optString("docNo");
		//单据ID
		String docId = jsonObject.optString("docId");
		//物料号
		String itemCode = jsonObject.optString("itemCode");
		//物料id
		String itemCodeId = jsonObject.optString("itemCodeId");
		//关联单号
		String conDocNo = jsonObject.optString("conDocNo");
		//备注
		String memo = jsonObject.optString("memo");
		//替换SN
		String replaceSn = jsonObject.optString("replaceSn");
		
		String dataAuth = context.getUserPrincipal().getDataAuth();
		String deptId = context.getUserPrincipal().getDeptId();
		String userId = context.getUserPrincipal().getUserId();
		String mLang = context.getUserPrincipal().getLocale();
		//数据库事务
		JdbcTransactionManager transactionManager =ServiceFacade.getTransactionSupport().getTransactionManager();
		JdbcTransactionStatus transactionStatus = null;
		try {
			transactionStatus = transactionManager.getTransaction();
			int count = InspectionDao.getInsErrorInfo(docId, itemSn, dataAuth);
			if (count > 0) {
//				return (T) Result.fail("该SN已处理");
				throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("该SN已处理", "default_module"));
			}
			if(!testStep.equals("3")) {//非OQC不良处理
				// 处理方式为替换
				if (handleType.equals("2")) { // 处理方式为替换
					returnstr = "替换成功";
					if (itemSn.equals(replaceSn)) {
//						return (T) Result.fail("不允许输入相同的SN进行替换");
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("不允许输入相同的SN进行替换", "default_module"));
					}
					List<Map<String, Object>> list = BussItem.getItemAttr(itemCodeId, dataAuth);
					String itemAttr = list.get(0).get("ITEM_ATTR") + "";// 生产分类 - 1原料 2成品

					String res;
					String productRes = null;
					String resTemp = null;
					String itemcode = null;
					// 校验是否物料--符合条码规则
					List<Map<String, Object>> ruleList = RuleOperation.getBarCodeId("1", dataAuth);
					if (null != ruleList && ruleList.size() > 0) {
						String ruleId = String.valueOf(ruleList.get(0).get("ID"));
						res = (String) checkSnRule(dataAuth, replaceSn, ruleId,mLang).get(12);
						itemcode = (String) checkSnRule(dataAuth, replaceSn, ruleId,mLang).get(0);
					} else {
//						CommMethod.setFormTokenToSession(request);
//						return modelAction.alertParentInfo(modelAction.getText("NG:未获取到条码规则ID"));
//						return (T) Result.fail("NG:未获取到条码规则ID");
						throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("NG:未获取到条码规则ID", "default_module"));
					}
					if (!res.equals("OK")) {
						// 如果物料条码规则校验不通过，则校验产品SN的条码规则
						ruleList = RuleOperation.getBarCodeId("3", dataAuth);
						if (null != ruleList && ruleList.size() > 0) {
							String productRuleId = String.valueOf(ruleList.get(0).get("ID"));
							productRes = checkSnRule(dataAuth, replaceSn, productRuleId,mLang).get(7) + "";
						} else {
//							return (T) Result.fail("NG:未获取到产品SN条码规则ID");
							throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("NG:未获取到产品SN条码规则ID", "default_module"));
						}
						if (!productRes.equals("OK")) {
//							return (T) Result.fail(res);
							throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(), res);
						}
						// return
						// modelAction.alertParentInfo(modelAction.getText("原物料/产品SN与替换SN不是同种类型的SN"));
					}

					itemCode = InspectionDao.getItemCodeById(itemCodeId, dataAuth).get("ITEM_CODE")+"";
					if (StrKit.isNotBlank(itemcode)) {// 存储返回非空料号
						if (!itemcode.equals(itemCode)) {// 存储返回不同料号
							// 校验替代料
							String itemCodeReplace = replaceSn.split("\\$")[0];
							List<Map<String, Object>> replaceList = InspectionDao.getItemReplaceInfo(itemcode,dataAuth);
							if ((replaceList != null && !replaceList.isEmpty())) {
								if (itemAttr.equals("2")) {// 物料为成品时
									if ((!replaceList.get(0).get("MODEL_CODE").equals(itemCode))) {
//										return (T) Result.fail("替换SN的物料料号与原物料料号不一致且不是替换料号！");
										throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("替换SN的物料料号与原物料料号不一致且不是替换料号！", "default_module"));
									}
								}

								else if ((!replaceList.get(0).get("MAIN_ITEM").equals(itemCode))) {// 物料为原料时
//									return (T) Result.fail("替换SN的物料料号与原物料料号不一致且不是替换料号！");
									throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("替换SN的物料料号与原物料料号不一致且不是替换料号！", "default_module"));

								}

							} else {
//								return (T) Result.fail("替换SN的物料料号与原物料料号不一致且不是替换料号！");
								throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("替换SN的物料料号与原物料料号不一致且不是替换料号！", "default_module"));
							}
						}

					} else {// 无返回料号
						List<Map<String, Object>> list1 = CommonMethod.getParameterInfo("QM010", dataAuth);
						String vrvalue = (String) list1.get(0).get("VR_VALUE");
						if (vrvalue.equals("1")) {
//							return (T) Result.fail("未启用不良处理物料校验");
						   throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("未启用不良处理物料校验", "default_module"));
						}
					}
	              // 校验库存
	              count = BussWmsStock.getCountItemInfo(replaceSn, dataAuth);
	              if (count > 0) {
//	                  return (T) Result.fail("输入的SN存在在库存表中");
	            	  throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("输入的SN存在在库存表中", "default_module"));
	              }
	              count = InspectionDao.selTracking(replaceSn, dataAuth);
	              if (count > 0) {
//	                  return (T) Result.fail("输入的SN存在在产品中间表中");
	                  throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("输入的SN存在在产品中间表中", "default_module"));
	              }
	              count = InspectionDao.getInsErrorInfo(docId, replaceSn, dataAuth);
	              if (count > 0) {
//	                  return (T) Result.fail("替换SN已存在");
	                  throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("替换SN已存在", "default_module"));
	              }
	              count = InspectionDao.getInsRejectInfo(replaceSn, dataAuth);
	              if (count > 0) {
//	                  return (T) Result.fail("替换SN不能是批退的SN");
	                  throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("替换SN不能是批退的SN", "default_module"));
	              }
	              // 批退SN不允许为同一采购入库单下的替换SN的检验 2021-3-29 zb
	              String itemDocNo = InspectionDao.getItemDocNo(itemSn, dataAuth);
	              String replaceDocNo = InspectionDao.getItemDocNo(replaceSn, dataAuth);
	              // 修改 二元运算符的两边不应使用相同的表达式，StrKit.isNotBlank(itemDocNo)条件重复，
	              // itemDocNo.equals(itemDocNo) 比较错误，应该是替换SN和批退SN比较
	              if(replaceDocNo!=null){
	                if (StrKit.isNotBlank(itemDocNo) && replaceDocNo.equals(itemDocNo)) {
	                	throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("批退SN不允许为同一采购入库单下的替换SN", "default_module"));
//	                	 return (T) Result.fail("批退SN不允许为同一采购入库单下的替换SN");
	                }
	              }
				}
				// 原先 根据出入库单号关联品质但--根据母本表改库存信息 改为 根据当前SN 修改库存信息 2020-11-10 zqh
				List<Map<String, Object>> listpar = InspectionDao.selInsParentByNoAll(docId, dataAuth);
				// 2020-10-19 zqh 修改修改库存逻辑
				int checkrecheck = InspectionDao.getRecheckByDocNo(conDocNo, dataAuth);
				if (checkrecheck > 0) {// 库存复检单
					BussWmsStock.editQcStatusrepair("0", "2", itemSn, dataAuth, true);
				} else {// 普通检验单
					BussWmsStock.editQcStatusrepair("0", null, itemSn, dataAuth, false);
				}
				// 修改母本表
				QmInspectParentInfo insParentInfo = new QmInspectParentInfo();
				insParentInfo.setDocId(docId);
				insParentInfo.setDataAuth(dataAuth);
				insParentInfo.setItemSn(itemSn);
				insParentInfo.setTestResult("1");
				insParentInfo.setHandle("1");
				insParentInfo.setEditTime(DateKit.currentTime());
				insParentInfo.setEditUser(context.getUserPrincipal().getUserId());
				InspectionDao.editInsParByReplaceSn(insParentInfo, replaceSn);
				 // 不良处理-替换
				if ("2".equals(handleType)) {
					String itemCodeReplace1 = replaceSn.split("\\$")[0];
					// 替换库存表物料sn
					BussWmsStock.editItemSn(itemSn, replaceSn, dataAuth, itemCodeReplace1);
					// 替换入库详情表的SN zqh 2020 9.23
					BussWmsStock.editReceveDetail(itemSn, replaceSn, dataAuth);
					// 替换物料详情表的SN zqh 2020 9.23
					BussWmsStock.editItemSnInfo(itemSn, replaceSn, dataAuth);
					// 添加日志表 zqh 2020 9.23
					InspectionDao.insertSnLog(docNo, dataAuth, itemSn, "", itemCode, "不良替换", "DJ18",userId);
				}
				QmInspectErrorInfo insErrorInfo = new QmInspectErrorInfo();
				insErrorInfo.setCreateTime(DateKit.currentTime());
				insErrorInfo.setCreateUser(userId);
				insErrorInfo.setId(IdKit.fastSimpleUUID());
				insErrorInfo.setDocId(docId);
				insErrorInfo.setDataAuth(dataAuth);
				insErrorInfo.setHandleTime(DateKit.currentTime());
				insErrorInfo.setHandleUser(userId);
				insErrorInfo.setHandle(handleType);
				insErrorInfo.setTestStep(testStep);
				insErrorInfo.setDeptId(dataAuth);
				insErrorInfo.setItemSn(itemSn);
				insErrorInfo.setItemCode(itemCode);
				insErrorInfo.setReplaceSn(replaceSn);
				insErrorInfo.setMemo(memo);
				insErrorInfo.setItemCodeId(itemCodeId);
				InspectionDao.addInsError(insErrorInfo);
				if("2".equals(testStep)) {
					//FQC完工入库前，不良处理后，修改下线表的检验结果
					// 校验库存
					count = BussWmsStock.getCountItemInfo(itemSn, dataAuth);
					if (count > 0) {
//						 return (T) Result.fail("该不良SN已存在库存表中");
		    			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("该不良SN已存在库存表中", "default_module"));

					}
					//修改下线表的检验结果为良品
					InspectionDao.editOfflineTestStatus(itemSn,"0", dataAuth,userId);
				}
				
			}else {//OQC不良处理
				if (handleType.equals("1")) {//维修
					//修改库存信息 在库 和 良品标志
					InspectionDao.editStockBySn(userId, dataAuth ,itemSn);
					//增加到不良处理表里
					QmInspectErrorInfo insErrorInfo = new QmInspectErrorInfo();
					insErrorInfo.setCreateTime(DateKit.currentTime());
					insErrorInfo.setCreateUser(userId);
					insErrorInfo.setId(IdKit.fastSimpleUUID());
					insErrorInfo.setDocId(docId);
					insErrorInfo.setDataAuth(dataAuth);
					insErrorInfo.setHandleTime(DateKit.currentTime());
					insErrorInfo.setHandleUser(userId);
					insErrorInfo.setHandle(handleType);
					insErrorInfo.setTestStep(testStep);
					insErrorInfo.setDeptId(dataAuth);
					insErrorInfo.setItemSn(itemSn);
					insErrorInfo.setItemCode(itemCode);
					insErrorInfo.setItemCodeId(itemCodeId);
					insErrorInfo.setReplaceSn(replaceSn);
					insErrorInfo.setMemo(memo);
					InspectionDao.addInsError(insErrorInfo);
				}else {
					//报废
					returnstr = "报废成功";
					//新增报废管理单据
					GetSnService gss = new GetSnService(); 
		            String docNum =  gss.getSnForDocNum("DJ18", "", userId, dataAuth);
		            if (docNum.indexOf("NG") != -1) {
		    			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("报废管理单号生成失败", "default_module"));
//		            	 return (T) Result.fail("报废管理单号生成失败");
					}
		            //zy 2023.09.14 函数参数错误，进行修改
//		            WmsStockInfo stock = BussWmsStock.getItemInStockfo(itemCodeId, dataAuth);
		            WmsStockInfo stock = BussWmsStock.getItemInStockfo(itemSn, dataAuth);
		            ScrapDoc scrapDoc = new ScrapDoc();
		            scrapDoc.setId(IdKit.fastSimpleUUID());
		            scrapDoc.setDataAuth(dataAuth);
		            scrapDoc.setDeptId(deptId);
		            scrapDoc.setCreateUser(userId);
		            scrapDoc.setCreateTime(DateKit.currentTime());
		            //报废单号
		            scrapDoc.setDocNo(docNum);
		            scrapDoc.setDutyDept(deptId);
		            scrapDoc.setDutyEmp(userId);
		            scrapDoc.setScrapReason("OQC不良报废");
		            scrapDoc.setScrapType("1");
		            scrapDoc.setDocStatus("1");//zy 2023.09.15 添加状态为开立
		            //报废物料明细
		            ScrapDetail detail  = new ScrapDetail();
		            detail.setId(IdKit.fastSimpleUUID());
		            detail.setDataAuth(dataAuth);
		            detail.setDeptId(deptId);
		            detail.setCreateUser(userId);
		            detail.setCreateTime(DateKit.currentTime());
		            detail.setDocId(scrapDoc.getId());
		            detail.setItemCodeId(itemCodeId);
		            detail.setItemSn(itemSn);
					detail.setWhId(null != stock ? stock.getWhId() : null);
		            detail.setScrapQty(NumberKit.toBigDecimal(1));
	                List<ScrapDetail> scrapDetailList=new ArrayList<ScrapDetail>();
	                scrapDetailList.add(detail);
	                //新增数据
		            BussScrap.saveScrapDoc(scrapDoc, scrapDetailList);
				}
				//母本处理方式改成拒收
				QmInspectParentInfo insParentInfo = new QmInspectParentInfo();
				insParentInfo.setCreateTime(DateKit.currentTime());
				insParentInfo.setCreateUser(userId);
				insParentInfo.setDataAuth(dataAuth);
				insParentInfo.setHandle("2");
				insParentInfo.setDocId(docId);
				insParentInfo.setItemSn(itemSn);
				InspectionDao.editInsParByReplaceSn(insParentInfo, itemSn);
			}
			//事务提交
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			e.printStackTrace();
			transactionManager.rollback(transactionStatus);
			throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),ServiceFacade.getMessageSource().getProText("处理失败:", "default_module")+e.getMessage());
		}
		return  (T) Result.success(returnstr);
	}

	private List<Object> checkSnRule(String dataAuth, String sn, String ruleId,String mLang) {
		String dataSource = "P_C_CHECK_SN_RULE";//检验审核修改仓库库存物料状态
		int[] outMap = new int[] { Types.VARCHAR,Types.VARCHAR,Types.VARCHAR,Types.VARCHAR,Types.VARCHAR,Types.VARCHAR,Types.VARCHAR
				,Types.VARCHAR,Types.VARCHAR,Types.VARCHAR,Types.VARCHAR,Types.VARCHAR,Types.VARCHAR};
		Object[] paramArray = new Object[] { dataAuth,sn,ruleId,mLang};
		Object[] executeProcedure = null;
		executeProcedure = ServiceFacade.getDaoSupport().executeProcedure(dataSource, paramArray, outMap);
		
		return ListKit.toList(executeProcedure);
	}
}
