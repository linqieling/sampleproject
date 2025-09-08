package moredev.qmsinfo.faimodule.web.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.more.fw.common.tools.JsonKit;
import com.more.mes.util.log.BussLogger;
import org.apache.http.HttpEntity;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
 
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.fw.api.enums.MapKeyCaseType;
import com.more.fw.api.i18n.MessageSource;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.result.Response;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;

import moredev.productionctrl.productioncontrol.repairmanage.model.entity.WipError;
import moredev.productionctrl.productioncontrol.wipxraycheck.util.McFileUtil;
import moredev.qmsinfo.faimodule.model.entity.QmFaiDocInfo;
import moredev.qmsinfo.faimodule.model.entity.QmFaiSnInfo;
import moredev.qmsinfo.faimodule.model.entity.QmFaiSnItem;
import moredev.qmsinfo.qualityrestriction.dao.BussFAIInspection;
import net.bytebuddy.asm.Advice.This;

/**
 * @param
 * @ClassName: FAIservice
 * @Description: 首件检验service
 * @author: nyj
 * @date: 2023年3月6日 10:35:39
 * @Copyright:
 */
@Service
public class FAIservice {
	private static Logger logging = LoggerFactory.getLogger(This.class);
    @Autowired
    BussFAIInspection bussFAIInspection;

    /**
     * 获取生产阶别 
     *
     * @param areaId
     * @return
     */
    public Response getStepCode(String areaId) {
        // 查询数据
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        String sql = "SELECT " +
                "T.ID, " +
                " T2.VALUE PRODUCT_CODE, " +
                " T2.CODE PRODUCT_STEP, " +
                " T1.MO_NUMBER, " +
                " t1.PRODUCT_SIDE, " +
                " T4.ID AS ITEM_CODE_ID, " +
                " T4.ITEM_CODE " +
                "FROM " +
                " T_CO_AREA T " +
                " LEFT JOIN T_PM_MO_ONLINE T1 ON T.ID = T1.AREA_ID   " +
                " LEFT JOIN SY_DICT_VAL T2 ON T2.DICT_CODE = 'PRODUCT_STEP'  " +
                " AND T.PRODUCT_STEP = T2.CODE  " +
                " LEFT JOIN T_CO_BOM T3 ON T1.MODEL_CODE_ID = T3.ID " +
                " LEFT JOIN T_CO_ITEM T4 ON T3.ITEM_CODE_ID = T4.ID " +
                "WHERE " +
                "  T.ID = ? ";
        Map<String, Object> objectMap = daoSupport.queryForMap(sql, new Object[]{areaId});
        return Result.success(objectMap);
    }

    /**
     * 获取方案信息
     * @Editer: YJH | 2023/12/12 | 根据业务要求，传入的dataAuth应该是当前数据项的组织机构
     * @param schemeId
     * @param itemCodeId
     * @return
     */
    public Object getSchemeInfo(String schemeId, String itemCodeId, String dataAuth) {
        //这里添加对组织机构进行校验
        //如果组织机构为空，则默认使用用户的组织机构
    	UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        if(dataAuth == null || "".equals(dataAuth)) {
        	dataAuth = userPrincipal.getDataAuth();
        }
        Map<String, Object> schemeInfo = bussFAIInspection.getSchemeInfo(schemeId, itemCodeId, dataAuth);
        return Result.success(schemeInfo);
    }


    /**
     * 获取产品SN检验项目
     * @Editer: YJH | 2023/12/12 | 根据业务要求，传入的dataAuth应该是当前数据项的组织机构
     * @param proSn
     * @param itemCodeId
     * @param moNumber
     * @param detailFlag
     * @param qcGroup
     * @return
     */
    public Object getFAITestItem(String proSn, String itemCodeId,
    		String moNumber, String detailFlag, String qcGroup,
    		String dataId, String dataAuth) {
        List<Map<String, Object>> itemList = new ArrayList<Map<String, Object>>();
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        //这里添加对组织机构进行校验
        //如果组织机构为空，则默认使用用户的组织机构
        if(dataAuth == null || "".equals(dataAuth)) {
        	dataAuth = userPrincipal.getDataAuth();
        }
        MessageSource messageSource = ServiceFacade.getMessageSource();
        try {
            // 该产品sn是否存在检验单中
            // snExist=BussFAIInspection.checkFAIOutSn(dataId, proSn);
            int snExist = BussFAIInspection.checkTestProSnDetailInfo(moNumber, proSn, dataAuth);
            if (snExist == 0) {
                return Result.fail(messageSource.getProText("制令单中不存在该产品SN", "default_module"));
            }

            if (null == detailFlag) {
                // 该产品sn是否存在其他未审核的检验单中
                snExist = BussFAIInspection.checkTestFAIProSn(dataId, proSn, dataAuth);
                if (snExist > 0) {
                    return Result.fail(messageSource.getProText("该产品SN已存在其他未审核的检验单中", "default_module"));
                }

                // 该产品sn是否是未维修
                snExist = BussFAIInspection.checkTestFAINgProSn(dataId, proSn, dataAuth);
                if (snExist > 0) {
                    return Result.fail(messageSource.getProText("该产品SN未维修", "default_module"));
                }

                // 该检验单为系统生成，校验输入的产品sn是否存在该检验单中
                snExist = BussFAIInspection.checkTestFAISourceProSn(dataId, proSn, dataAuth);
                if (snExist == 0) {
                    return Result.fail(messageSource.getProText("检验单为系统生成，产品SN不存在该检验单中", "default_module"));
                }

                // 该产品sn的当前工序是否与抽检工序一致
                snExist = BussFAIInspection.checkTestFAIQcGroupProSn(dataId, proSn, dataAuth);
                if (snExist == 0) {
                    return Result.fail(messageSource.getProText("产品sn的当前工序与抽检工序不一致", "default_module"));
                }
            }

            // 该产品sn是否存在检验项目

            int count = BussFAIInspection.checkFAITestItem(dataId, proSn);
            if (count ==0) {
                // 工序+料号
            	itemList = BussFAIInspection.getFAIDefaultTestItemInfo(qcGroup, dataAuth, itemCodeId);

                if (null == itemList || itemList.isEmpty()) {
                    // 机型+料号
                    itemList = BussFAIInspection.getFAIDefaultTestModelInfo(qcGroup, dataAuth, itemCodeId);
                    if (null == itemList || itemList.isEmpty()) {
                    	itemList = BussFAIInspection.getFAIDefaultTestItemIdInfo(dataAuth, itemCodeId);
                    	if (null == itemList || itemList.isEmpty()) {
                    		// 检验项目界面的默认
                            itemList = BussFAIInspection.getFAIDefaultTestItem(dataAuth);
                            if (null == itemList || itemList.isEmpty()) {
                                return Result.fail(messageSource.getProText("首检未配置默认的检验项目", "default_module"));
                            }
						}
                    }
                }
            } else {
                itemList = BussFAIInspection.getFAIProSnTestItemInfo(dataId, proSn);
                for (int i = 0; i < itemList.size(); i++) {
                	Map<String, Object> itemMap = itemList.get(i);
                	//文件
                	String fileId = (String)itemMap.get("TEST_FILE");
					List<com.more.fw.api.file.model.UploadFile> fileList = ServiceFacade.getFileService().getUploadFilesByGroupId(fileId);
					itemMap.replace("TEST_FILE", fileList);
					//图片
                	String imgId = (String)itemMap.get("TEST_IMAGE");
					List<com.more.fw.api.file.model.UploadFile> imgList = ServiceFacade.getFileService().getUploadFilesByGroupId(imgId);
					itemMap.replace("TEST_IMAGE", imgList);
				}
            }
            ServiceFacade.getDaoSupport().convertMapKey(itemList, MapKeyCaseType.UPPER);
            return Result.success(messageSource.getProText("获取成功", "default_module"), itemList);
        } catch (Exception e) {
        	logging.error("执行异常："+ this.getClass(),e);
            return Result.fail(messageSource.getProText("执行异常", "default_module"), e.getMessage());
        }
    }

    /**
     * 校验完成-保存
     * @param dataId
     * @return
     */
    public Object editFAICheckInspection(String dataId) {
        MessageSource messageSource = ServiceFacade.getMessageSource();
        // 检验结果
        String testResult = "1";
        // 不存在NG记录
        int count = BussFAIInspection.checkFAISnNG(dataId);
        if (count > 0) {
            testResult = "2";
        }
        logging.error("count===="+count);
        // 修改首件检验单信息
        try {
            BussFAIInspection.editExamineFAIInfo(dataId, "3", testResult);
            return Result.success(messageSource.getProText("检验成功", "default_module"));
        } catch (Exception e) {
        	logging.error("检验保存失败："+ this.getClass(),e);
            return Result.fail(messageSource.getProText("检验保存失败", "default_module"));
        }
    }

    /**
     * 获取抽检产品信息
     * @param dataId
     * @return
     */
    public Object getFAITestProInfo(String dataId) {
        MessageSource messageSource = ServiceFacade.getMessageSource();
        try {
            List<Map<String, Object>> testProInfo = BussFAIInspection.getTestProInfo(dataId);
            return Result.success(messageSource.getProText("获取成功", "default_module"), testProInfo);
        } catch (Exception e) {
        	logging.error("获取失败："+ this.getClass(),e);
            return Result.fail(messageSource.getProText("获取失败", "default_module"));
        }
    }

    /**
     * 检验保存
     *
     * @param dataId
     * @param testResult
     * @param proSn
     * @param subInfo
     * @return
     */
    public Object examineProFAIInspection(String dataId, String testResult, String proSn, JSONArray subInfo) {
        MessageSource messageSource = ServiceFacade.getMessageSource();
        try {
            if (testResult.equals("OK")) {
                testResult = "1";
            } else if (testResult.equals("NG")) {
                testResult = "2";
            }

            int checkItemFile = BussFAIInspection.checkFAITestItem(dataId, proSn);
            if (checkItemFile == 0) {
                // 不存在检验项目表里 新增
                for (int i = 0; i < subInfo.size(); i++) {
                    JSONObject jsonObject = subInfo.getJSONObject(i);
                    QmFaiSnItem qmFaiSnItem = new QmFaiSnItem();
                    String maxValue = jsonObject.getString("MAX_VALUE");
                    BigDecimal minValue = jsonObject.getBigDecimal("MIN_VALUE");
                    String testItemSn = jsonObject.getString("TEST_ITEM_SN");
                    String testValue = jsonObject.getString("TEST_VALUE");
                    if (StrKit.isNotBlank(maxValue)) {
                        qmFaiSnItem.setMaxValue(maxValue);
                    }
                    if (StrKit.isNotBlank(minValue)) {
                        qmFaiSnItem.setMinValue(minValue);
                    }
                    if (StrKit.isNotBlank(testItemSn)) {
                        qmFaiSnItem.setTestItemSn(testItemSn);
                    }
                    if (StrKit.isNotBlank(testValue)) {
                        qmFaiSnItem.setTestValue(testValue);
                    }


                    qmFaiSnItem.setDocId(dataId);
                    if(StrKit.isNotBlank(jsonObject.getString("ERROR_CODE"))) {
                   	 List<Object> errorCodeList = jsonObject.getJSONArray("ERROR_CODE");
                        //String errorCodeList = jsonObject.getString("ERROR_CODE");
                        if (errorCodeList!=null && !errorCodeList.isEmpty()) {
                            qmFaiSnItem.setErrorCode(StrKit.toString(errorCodeList.get(0)));
                         }

                   }
                    qmFaiSnItem.setProSn(proSn.trim());
                    qmFaiSnItem.setTestItemName(jsonObject.getString("TEST_ITEM_NAME"));
                    qmFaiSnItem.setTestItemType(jsonObject.getString("TEST_ITEM_TYPE"));
                    qmFaiSnItem.setTestRange(jsonObject.getString("TEST_RANGE"));
                    qmFaiSnItem.setTestUnit(jsonObject.getString("TEST_UNIT"));
                    qmFaiSnItem.setTestResult(jsonObject.getString("TEST_RESULT_VALUE"));
                    // TODO... 附件
                    // 文件
                    JSONArray fileList = jsonObject.getJSONArray("ITEM_FILE");
        			if (fileList!=null && fileList.size() > 0) {
        				String fileGroupId = IdKit.fastSimpleUUID();
        				for (int j = 0; j < fileList.size(); j++) {
        					JSONObject fileJsonObject = fileList.getJSONObject(j);
        					String fileId = fileJsonObject.getString("id");
        					McFileUtil.updateFileGroupId(fileGroupId, fileId);
        				}
        				qmFaiSnItem.setTestFile(fileGroupId);
        			}

        			// 图片
                    JSONArray imgList = jsonObject.getJSONArray("ITEM_IMAGE");
        			if (imgList!=null && imgList.size() > 0) {
        				String imgGroupId = IdKit.fastSimpleUUID();
        				for (int j = 0; j < imgList.size(); j++) {
        					JSONObject imgJsonObject = imgList.getJSONObject(j);
        					String imgId = imgJsonObject.getString("id");
        					McFileUtil.updateFileGroupId(imgGroupId, imgId);
        				}
        				qmFaiSnItem.setTestImage(imgGroupId);
        			}
                    BussFAIInspection.saveFAIInspectionExamineItem(qmFaiSnItem);
                }
//出问题
                // 检验单中是否已经存在产品SN
                int checkSnFile = BussFAIInspection.checkFAIOutSn(dataId, proSn);
                if (checkSnFile == 0) {
                    // 保存检验单产品SN信息
                    QmFaiDocInfo faiDocInfo = BussFAIInspection.getFAIDocInfo(dataId);
                    QmFaiSnInfo qmFaiSnInfo = new QmFaiSnInfo();
                    qmFaiSnInfo.setAreaId(faiDocInfo.getAreaId());
                    qmFaiSnInfo.setDocId(dataId);
                    qmFaiSnInfo.setMoNumberId(faiDocInfo.getMoNumberId());
                    qmFaiSnInfo.setMoNumber(faiDocInfo.getMoNumber());
                    qmFaiSnInfo.setProSn(proSn);
                    BussFAIInspection.saveFAISnInfo(qmFaiSnInfo);
                }
            } else {
                //存在检验项目表里 修改
                BussFAIInspection.delFAIInspectionSnItemInfo(dataId, proSn);
                for (int i = 0; i < subInfo.size(); i++) {
                    JSONObject jsonObject = subInfo.getJSONObject(i);
                    QmFaiSnItem qmFaiSnItem = new QmFaiSnItem();
                    qmFaiSnItem.setDocId(dataId);
                    String maxValue = jsonObject.getString("MAX_VALUE");
                    BigDecimal minValue = jsonObject.getBigDecimal("MIN_VALUE");
                    String testValue = jsonObject.getString("TEST_VALUE");
                    if (StrKit.isNotBlank(maxValue)) {
                        qmFaiSnItem.setMaxValue(maxValue);
                    }
                    if (StrKit.isNotBlank(minValue)) {
                        qmFaiSnItem.setMinValue(minValue);
                    }
                    if (StrKit.isNotBlank(testValue)) {
                        qmFaiSnItem.setTestValue(testValue);
                    }
                    if(StrKit.isNotBlank(jsonObject.getString("ERROR_CODE"))) {
                    	 List<Object> errorCodeList = jsonObject.getJSONArray("ERROR_CODE");
                         //String errorCodeList = jsonObject.getString("ERROR_CODE");
                        // 2024-04-25，林逸轩，#38680，增加非空判断防止首件检验保存时报错
                        if (errorCodeList != null && !errorCodeList.isEmpty()) {
                            qmFaiSnItem.setErrorCode(StrKit.toString(errorCodeList.get(0)));
                        }

                    }
                    qmFaiSnItem.setProSn(proSn.trim());
                    qmFaiSnItem.setTestItemName(jsonObject.getString("TEST_ITEM_NAME"));
                    qmFaiSnItem.setTestItemType(jsonObject.getString("TEST_ITEM_TYPE"));
                    qmFaiSnItem.setTestRange(jsonObject.getString("TEST_RANGE"));
                    qmFaiSnItem.setTestUnit(jsonObject.getString("TEST_UNIT"));
                    qmFaiSnItem.setTestResult(jsonObject.getString("TEST_RESULT_VALUE"));
                    qmFaiSnItem.setTestItemSn(jsonObject.getString("TEST_ITEM_SN"));
                    // TODO... 附件
                    // 文件
                    JSONArray fileList = jsonObject.getJSONArray("ITEM_FILE");
        			if (fileList !=null && fileList.size() > 0) {
        				String fileGroupId = IdKit.simpleUUID();
        				for (int j = 0; j < fileList.size(); j++) {
        					JSONObject fileJsonObject = fileList.getJSONObject(j);
        					String fileId = fileJsonObject.getString("id");
        					McFileUtil.updateFileGroupId(fileGroupId, fileId);
        				}
        				qmFaiSnItem.setTestFile(fileGroupId);
        			}

        			// 图片
                    JSONArray imgList = jsonObject.getJSONArray("ITEM_IMAGE");
        			if (imgList !=null && imgList.size() > 0) {
        				String imgGroupId = IdKit.simpleUUID();
        				for (int j = 0; j < imgList.size(); j++) {
        					JSONObject imgJsonObject = imgList.getJSONObject(j);
        					String imgId = imgJsonObject.getString("id");
        					McFileUtil.updateFileGroupId(imgGroupId, imgId);
        				}
        				qmFaiSnItem.setTestImage(imgGroupId);
        			}
                    BussFAIInspection.saveFAIInspectionExamineItem(qmFaiSnItem);
                }
            }
            BussFAIInspection.editFAIInspectionSnInfo(dataId, proSn, testResult);
            // 修改首件检验单信息
            //2024.4.24 hesh 修复bug 38675
            BussFAIInspection.editExamineFAIInfo(dataId, "2", null);
            return Result.success(messageSource.getProText("检验成功", "default_module"));
        } catch (Exception e) {
            // TODO: handle exception
        	logging.error("检验失败："+ this.getClass(),e);
            return Result.fail(messageSource.getProText("检验失败", "default_module"));
        }
    }

    /**
     * 获取检验单状态
     * @param dataId
     * @return
     */
    public Object getFAIExmaineStatus(String dataId) {
        MessageSource messageSource = ServiceFacade.getMessageSource();
        try {
            Map<String, Object> testResultInfo = BussFAIInspection.getTestResultInfo(dataId);
            return Result.success(messageSource.getProText("获取检验单状态成功", "default_module"), testResultInfo);
        } catch (Exception e) {
        	logging.error("获取检验单状态失败："+ this.getClass(),e);
            return Result.fail(messageSource.getProText("获取检验单状态失败", "default_module"));
        }
    }

    /**
     * 获取产品检验信息
     *
     * @param dataId
     * @param proSn
     * @return
     */
    public Object getFAIProTestInfo(String dataId, String proSn) {
        MessageSource messageSource = ServiceFacade.getMessageSource();
        try {
            Map<String, Object> testProSnInfo = BussFAIInspection.getTestProSnInfo(dataId, proSn);
            if (null==testProSnInfo || testProSnInfo.size() <1) {
            	testProSnInfo = BussFAIInspection.getTestProSnInfoByTrick(dataId, proSn);
			}
            ServiceFacade.getDaoSupport().convertMapKey(testProSnInfo, MapKeyCaseType.UPPER);
            return Result.success(messageSource.getProText("产品检验信息获取成功", "default_module"), testProSnInfo);
        } catch (Exception e) {
        	logging.error("产品检验信息获取失败："+ this.getClass(),e);
            return Result.fail(messageSource.getProText("产品检验信息获取失败", "default_module"));
        }
    }

    /**
     * 审核
     * @param dataId
     * @param schemeId
     * @param itemCodeId
     * @param flag
     * @return
     */
    public Object verifyFAIInspection(String dataId, String schemeId, String itemCodeId, String flag) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        // 组织机构id
     	String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
        MessageSource messageSource = ServiceFacade.getMessageSource();
        DaoSupport daoSupport = ServiceFacade.getDaoSupport();
        try {
            // 检验结果
            String testResult = "1";
            // 停线标识
            String isStop = "N";
            // 不存在NG记录
            int count = BussFAIInspection.checkFAISnNG(dataId);
            if (count > 0) {
                testResult = "2";
                isStop = "Y";
            }
            if (flag.equals("2")) {
                // 审核拒绝==》检验状态改为检验中
                // 修改首件检验单信息
                BussFAIInspection.editVerifyFAI(dataId, "2", "N");
            } else {
                Map<String, Object> schemeMap = new HashMap<String, Object>();
                schemeMap = BussFAIInspection.getSchemeInfo(schemeId, itemCodeId, dataAuth);
                Map<String, Object> proDocMap = new HashMap<String, Object>();
                // 获取检验单信息
                proDocMap = BussFAIInspection.getTestResultInfo(dataId);
                String trigNcr = ""; // StringUtils.toString(schemeMap.get("TRRIGER_NCR"));
                List<Map<String, Object>> proList = new ArrayList<Map<String, Object>>();
                // 抽检产品信息
                proList = BussFAIInspection.getTestProInfo(dataId);

              /*if (trigNcr.equals("Y") && testResult.equals("2")) { //NCR触发为Y且检验为NG  生成一个NCR单

				String ncrProSn="";
				String firstProSn="";

				for (int i = 0; i < proList.size(); i++) {
					if (i==0) {
						ncrProSn=StringUtils.toString(proList.get(i).get("PRO_SN"));
						firstProSn=StringUtils.toString(proList.get(i).get("PRO_SN"));
					}else {
						ncrProSn+=","+StringUtils.toString(proList.get(i).get("PRO_SN"));
					}
					String proSn=StringUtils.toString(proList.get(i).get("PRO_SN"));
					BussFAIInspection.saveFreezeInfo(proSn,modelAction);
					BussFAIInspection.saveFreezeLog(proSn,modelAction);
					BussFAIInspection.editWipStatus(proSn, dataAuth, userId);
				}

				if (firstProSn!="") { //生成NCR单
					 GetSnService gss = new GetSnService();
					 String createId = StringUtils.toString(CommMethod.getSessionUser().getId());

					String ncrDocNo = gss.getNCRDocNum("", "", createId, dataAuth);// 获取NCR单据号
					if (ncrDocNo.indexOf("NG") != -1) {
						CommMethod.setFormTokenToSession(request);
						modelService.getConnection().rollback();//回滚事务
						return modelAction.alertParentInfo(ncrDocNo);
					}

					Map<String, Object> proMap=BussFAIInspection.getWIPProSnInfo(firstProSn, dataAuth);
                    if(proMap!=null){
					ModelQualityError qualityError=new ModelQualityError();
					qualityError.setDocNo(ncrDocNo);
					qualityError.setProSn(ncrProSn);
					qualityError.setProductStep(StringUtils.toString(proMap.get("PRODUCT_STEP")));
					qualityError.setWorkStationId(StringUtils.toString(proMap.get("GROUP_ID")));
					qualityError.setMoNumber(StringUtils.toString(proMap.get("MO_NUMBER")));
					qualityError.setModelCode(StringUtils.toString(proMap.get("MODEL_CODE")));
					qualityError.setModelName(StringUtils.toString(proMap.get("ITEM_NAME")));
					qualityError.setModelSpec(StringUtils.toString(proMap.get("ITEM_SPEC")));
					qualityError.setAreaSn(StringUtils.toString(proMap.get("AREA_SN")));
					qualityError.setInspectLot(StringUtils.toString(proDocMap.get("DOC_NO")));
					qualityError.setInspectQty(StringUtils.toInteger(proDocMap.get("QC_QTY")));
					qualityError.setDataAuth(dataAuth);

					BussAbnormalQuality.saveAbnormalQualityInfoOQC(qualityError, null,modelAction);
                      }
				}
			}*/
                // 审核OK时，如果不良品SN，则插入不良记录
                for (int i = 0; i < proList.size(); i++) {
                    String proSn = StrKit.toString(proList.get(i).get("PRODUCT_SN"));
                    String moNumber = StrKit.toString(proList.get(i).get("MO_NUMBER"));
                    // 判断该SN是否为合格或未检，良品回流
                    int Ngcount = BussFAIInspection.checkFAISnNG(dataId, proSn); // 不存在NG记录
                    if (Ngcount > 0) {
                        // 不良==>插入不良记录
                        Map<String, Object> smap = BussFAIInspection.getTrackingInfo(proSn, userPrincipal.getDataAuth());
                        List<Map<String, Object>> errorInfoList = new ArrayList<Map<String, Object>>();
                        errorInfoList = BussFAIInspection.getFAIErrorInfo(dataId, proSn);
                        for (int j = 0; j < errorInfoList.size(); j++) {
                            WipError wipError = new WipError();
                            wipError.setProSn(proSn);
                            wipError.setMoNumber(moNumber);
                            wipError.setWorkStationid(String.valueOf(smap.get("WORK_STATIONID")));
                            wipError.setWorkStationsn(String.valueOf(smap.get("WORK_STATIONSN")));
                            wipError.setErrorCode(String.valueOf(errorInfoList.get(j).get("ERROR_CODE")));
                            wipError.setRepairStatus("0");
                            wipError.setGroupCode(String.valueOf(smap.get("GROUP_CODE")));
                            wipError.setErrorSource("2");
                            wipError.setWdId(String.valueOf(smap.get("DETAIL_ID")));
                            wipError.setNgQty(new BigDecimal(String.valueOf(smap.get("PRO_QTY"))));
                            daoSupport.insert(wipError);
                        }
                        // 修改tracking表不良
                        BussFAIInspection.editTrackingErrorFlag("1", proSn, userPrincipal.getDataAuth());
                    }
                }

                // 审核OK时，如果有配置良品回流工序，则修改回流
                String okReflowGroup = StrKit.toString(schemeMap.get("OK_REFLOW_GROUP"));
                if (StrKit.isNotBlank(okReflowGroup)) {
                    for (int i = 0; i < proList.size(); i++) {
                        String proSn = StrKit.toString(proList.get(i).get("PRODUCT_SN"));
                        String moNumber = StrKit.toString(proList.get(i).get("MO_NUMBER"));
                        //判断该SN是否为合格或未检，良品回流
                        int Ngcount = BussFAIInspection.checkFAISnNG(dataId, proSn); // 不存在NG记录
                        if (Ngcount == 0) {
                            List<Map<String, Object>> proGroupList = new ArrayList<Map<String, Object>>();
                            // 良品回流工序是否存在该制令单中,并获取良品回流工序的工序顺序
                            proGroupList = BussFAIInspection.getWipTrackingGroup(moNumber, userPrincipal.getDataAuth(), proSn, okReflowGroup);
                            if (!(proGroupList != null && proGroupList.size() > 0 ) ) {
                               // return Result.fail(messageSource.getProText("该制令单的流程工艺中不存在检验配置的良品回流工序或者配置的良品回流工序只能是抽检工序前面的工序", "default_module"));
                                return Result.fail(messageSource.getProText("良品回流工序必须配置在抽检工序站点前面或者与抽检工序一样站点", "default_module"));
                            }
                            // 修改tracking表的回流工序
                            String groupCode = proGroupList.get(0).get("GROUP_CODE").toString();
                            String nextGroupSeq = proGroupList.get(0).get("GROUP_SEQ").toString();
                            BussFAIInspection.editTrackingNextGroup(proSn, userPrincipal.getDataAuth(), groupCode, nextGroupSeq, userPrincipal.getUserId());

                        }
                    }
                }
                BussFAIInspection.editVerifyFAI(dataId, "4", isStop);
            }

            //如果是自动机请求，返回结果回自动机
            //首检信息表
            String sql = "SELECT t.*,t2.pro_sn FROM T_QM_FAI_DOC_INFO t LEFT JOIN T_QM_FAI_SN_INFO t2 ON t2.doc_id = t.id WHERE t.id = ?";
            List<Map<String, Object>> qmFaiDocInfoList = ServiceFacade.getDaoSupport().queryForMapList(sql, new Object[] {dataId});
            logging.info("[博之旺质保请求]-qmFaiDocInfoList:："+qmFaiDocInfoList);
            if (qmFaiDocInfoList != null && qmFaiDocInfoList.size() > 0) {
                String moNumber = qmFaiDocInfoList.get(0).get("mo_number").toString();
                String proSn = qmFaiDocInfoList.get(0).get("pro_sn").toString();
                String sql1 = "SELECT t3.device_sn FROM t_pm_mo_base t " +
                        "LEFT JOIN t_pm_project_base t1 on t1.id = t.project_id " +
                        "LEFT JOIN t_co_device t3 on t3.id = t1.prod_device WHERE t.mo_number = ? ";
                List<Map<String, Object>> moBaseList = ServiceFacade.getDaoSupport().queryForMapList(sql1, new Object[] {moNumber});
                if (moBaseList != null && moBaseList.size() > 0 ) {
                    Object deviceCodeObj = moBaseList.get(0).get("device_sn");
                    if (deviceCodeObj != null) {
                        String device_sn = moBaseList.get(0).get("device_sn").toString();
                        CloseableHttpClient httpClient = HttpClientBuilder.create().build();
                        Map<String, Object> params = new HashMap<String, Object>();
//                    String flag = "1";
                        int flagNum = (!"1".equals(flag) || !"2".equals(flag)) ? 2 : Integer.parseInt(flag);
                        params.put("Status", flagNum);
                        params.put("Msg", "检验完成");
                        params.put("MoNumber", moNumber);
                        params.put("LotNo", proSn);
                        params.put("Type", 1);

                        String url = "http://"+device_sn+":3333/Common/ReceiverCheck";
                        logging.info("[博之旺质保请求]-url:："+url);
                        //		HttpPost httpPost = new HttpPost("http://192.168.20.250:3333/Common/ReceiverCheck");
                        HttpPost httpPost = new HttpPost(url);
                        CloseableHttpResponse response = null;

                        try{
                            logging.info("[博之旺质保请求]-899："+httpPost);
                            httpPost.addHeader("Content-Type", "application/json; charset=utf-8");
                            httpPost.addHeader("Accept", "application/json");
                            // 参数转 JSON 格式
                            String json = JsonKit.toJson(params);
                            logging.info("[博之旺质保请求]-json：："+json);
                            // 设置超时配置
                            RequestConfig requestConfig = RequestConfig.custom()
                                    .setConnectTimeout(5000)    // 连接超时5秒
                                    .setSocketTimeout(5000)    // 响应超时5秒
                                    .build();
                            httpPost.setConfig(requestConfig);

                            StringEntity stringEntity = new StringEntity(json, "UTF-8");
                            stringEntity.setContentEncoding("UTF-8");
                            httpPost.setEntity(stringEntity);
                            response = httpClient.execute(httpPost);
                            logging.info("[博之旺质保请求]-response："+response);

                            //响应结果
                            HttpEntity entity = response.getEntity();
                            logging.info("[博之旺质保请求]-1055555"+entity);
                            String resp = EntityUtils.toString(entity, "UTF-8");
                            logging.info("[博之旺质保请求]-json："+json);
                            logging.info("[博之旺质保请求]-resp："+resp);
//					return resp;
                        } catch (Exception e) {
                            // 关键：捕获HTTP请求所有异常，仅记录日志，不抛出
                            logging.info("[博之旺质保请求]第三方URL请求失败" + e.getMessage(), e);
                        } finally {
                            // 安全关闭资源，避免泄漏
                            if (response != null) {
                                try { response.close(); } catch (Exception e) { logging.info("关闭响应失败", e); }
                            }
                            if (httpClient != null) {
                                try { httpClient.close(); } catch (Exception e) { logging.info("关闭HttpClient失败", e); }
                            }
                            logging.info("[博之旺质保请求]第三方请求流程结束");

                        }
                    }
                }
            }

            return Result.success(messageSource.getProText("审核成功", "default_module"));
        } catch (Exception e) {
        	logging.error("审核失败："+ this.getClass(),e);
            return Result.fail(messageSource.getProText("审核失败", "default_module"));
        }
    }

	public Object savePictureAndFile(Map<String, Object> map) {

		return map;
		// TODO Auto-generated method stub

	}

    /**
     * 根据条件获取方案信息
     *
     * @param itemCodeId  物料ID
     * @param productSide 生产面别
     * @param qcGroup     抽检工序
     * @param productStep 生产阶别
     * @return 方案信息
     */
    public Object getSchemeInfoByCondition(String itemCodeId, String productSide, String qcGroup, String productStep) {
       
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        String dataAuth = userPrincipal.getDataAuth();
        Map<String, Object> schemeInfo = BussFAIInspection.getSchemeInfoByCondition(itemCodeId, productSide, qcGroup, productStep, dataAuth);
        return Result.success(schemeInfo);
    }
}
