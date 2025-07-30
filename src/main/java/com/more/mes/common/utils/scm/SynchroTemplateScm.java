package com.more.mes.common.utils.scm;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.zip.GZIPInputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

import com.more.fw.common.enums.MapKeyCaseEnum;
import com.more.fw.common.tools.MapKit;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONArray;
import org.json.JSONObject;

import com.more.buss.db.templateconfiguration.CoLabelDataconfigure;
import com.more.buss.db.templateconfiguration.CoLabelDatasource;
import com.more.buss.db.templateconfiguration.CoLabelMoresource;
import com.more.buss.db.templateconfiguration.LabelDataItems;
import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.http.MultipartFile;
import com.more.fw.api.orm.DaoSupport;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.params.PropertiesParamService;
import com.more.fw.common.tools.IdKit;
import com.more.fw.common.tools.JsonKit;
import com.more.fw.common.tools.StrKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.constants.MCConstants;
import com.more.mes.common.utils.exception.N2MachineException;
import com.more.mes.common.utils.file.FileUtil;
import com.more.mes.common.utils.foundation.CommonMethod;
import com.more.mes.common.utils.mdfive.HttpUtilPost;
import com.more.mes.common.utils.mdfive.MD5Util;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title scm标签同步
 * @Description scm标签同步
 * @ClassName SynchroTemplateScm
 * @Author yuqian
 * @Copyright: Copyright © 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class SynchroTemplateScm {
    private PropertiesParamService propertiesParamService = ServiceFacade.getPropertiesParamService();
    private final Log log = LogFactory.getLog(SynchroTemplateScm.class);

    /**
     * @Description:在线同步scm标签
     * @Param: ModelAction modelAction
     * @Param: ModelService modelService
     * @Author: yuqian
     * @ChangeLog: 2022-4-7 yuqian 创建方法
     */
    public Map<String, Object> synchroTemplate(ModelRequestContext context) {
        Map<String, Object> ajaxMap = new HashMap<String, Object>();
        ajaxMap.put("res", "OK");
        ajaxMap.put("msg", "同步模板成功");
        // TODO Auto-generated method stub
        JdbcTransactionManager transactionManager = null;
        JdbcTransactionStatus transactionStatus = null;
        try {
            String tempIdJs = context.getRequest().getParameter("id");
            // 供应链模板id
            String scmId = context.getRequest().getParameter("scmId");
            // 当前组织机构
            String dataAuth = context.getRequest().getParameter("dataAuth");
            // 摩尔号
            Map<String, String> paramMap = new HashMap<String, String>();
            Map params = new HashMap();
            Map resultMap = new HashMap();
            List<Map<String, Object>> offList = CommonMethod.getParameterInfo("G011", dataAuth, context);

            String scmEnterpriseCode;
            String scmUrl;
            String scmOff;
            String scmAppId;
            String scmAppKey;
            if (null != offList && !offList.isEmpty()) {
                scmOff = offList.get(0).get("VR_VALUE") + "";
            } else {
                ajaxMap.put("res", "error");
                ajaxMap.put("msg", "访问标签开关出错");
                return ajaxMap;
            }
            if (scmOff.equals("0")) {
                ajaxMap.put("res", "error");
                ajaxMap.put("msg", "未启用同步标签开关");
                return ajaxMap;
            }
            List<Map<String, Object>> pathList = CommonMethod.getParameterInfo("G009", dataAuth, context);
            List<Map<String, Object>> dataAuthList = CommonMethod.getParameterInfo("G010", dataAuth, context);
            List<Map<String, Object>> idList = CommonMethod.getParameterInfo("G012", dataAuth, context);
            List<Map<String, Object>> keyList = CommonMethod.getParameterInfo("G013", dataAuth, context);
            if (null != pathList && !pathList.isEmpty()) {
                scmUrl = pathList.get(0).get("VR_VALUE") + "";
            } else {
                ajaxMap.put("res", "error");
                ajaxMap.put("msg", "访问标签接口出错");
                return ajaxMap;
            }
            if (null != dataAuthList && !dataAuthList.isEmpty()) {
                scmEnterpriseCode = dataAuthList.get(0).get("VR_VALUE") + "";
            } else {
                ajaxMap.put("res", "openWindow");
                return ajaxMap;
            }
            if (StringUtils.isBlank(scmEnterpriseCode)) {
                ajaxMap.put("res", "openWindow");
                return ajaxMap;
            }

            if (null != idList && !idList.isEmpty()) {
                scmAppId = idList.get(0).get("VR_VALUE") + "";
            } else {
                ajaxMap.put("res", "error");
                ajaxMap.put("msg", "SCM接口APPID出错");
                return ajaxMap;
            }

            if (null != keyList && !keyList.isEmpty()) {
                scmAppKey = keyList.get(0).get("VR_VALUE") + "";
            } else {
                ajaxMap.put("res", "error");
                ajaxMap.put("msg", "SCM接口APPKEY出错");
                return ajaxMap;
            }
            JdbcTransactionDefinition transactionDefinition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
            transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
            transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
            transactionStatus = transactionManager.getTransaction(transactionDefinition);
            BussTemplateDao bussTemplate = new BussTemplateDao();

            paramMap.put("scmUrl", scmUrl);// 接口url前缀
            paramMap.put("model", "template");// 接口模块名称
            paramMap.put("method", "template");// 接口方法名称
            paramMap.put("scmAppId", scmAppId);// 接口AppId
            paramMap.put("scmAppKey", scmAppKey);// 接口AppKey
            // 获取SCM的url
            String url = CommonMethod.getScmTemURL(paramMap);
            params.put("enterpriseCode", scmEnterpriseCode);
            params.put("id", scmId);
            String bodyString = new JSONObject(paramMap).toString();
            //TODO 加密
            //String encryString = DESUtil.encrptString(bodyString, scmAppKey);
            HttpUtilPost util = new HttpUtilPost();
            //resultMap.put("body", encryString);
            JSONObject obj = new JSONObject(resultMap);
            // 获取smc的数据
            JSONObject result1 = util.sendDataToScm(url, obj);
            boolean flag = (boolean) result1.get("success");
            if (flag) {
                Map<String, Object> map = (Map<String, Object>) result1.get("res");
                String code = map.get("code").toString();
                // 模板实体类
                LabelTemplate mlTemplate = new LabelTemplate();
                // 模板数据项
                LabelDataItems mlDataItems = new LabelDataItems();
                if (code.equals("200")) {
                    //Uncompress uncompress = new Uncompress();
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    String printInfo = uncompress(map.get("msg").toString());
                    JSONArray myJsonArray = new JSONArray(printInfo);
                    String boxLabelFlag = "Y";
                    String printNum = "0";
                    if (myJsonArray != null && myJsonArray.length() > 0) {
                        for (int i = 0; i < myJsonArray.length(); i++) {
                            JSONObject jsonObj = myJsonArray.getJSONObject(i);
                            Map<String, Object> tempInfo = (Map<String, Object>) jsonObj.get("TEMPLATE");

                            // 获取当前模板下的id
                            ajaxMap = getTempImg(tempInfo.get("ID").toString(), dataAuth, context);
                            if (ajaxMap.get("res").equals("error")
                                    || ajaxMap.get("res").equals("openWindow")) {
                                return ajaxMap;
                            }

                            if (StringUtils.isBlank(tempIdJs)) {
                                tempIdJs = IdKit.fastSimpleUUID();
                            }
                            String labelcss = returnStr(tempInfo.get("TEMPLATE"));
                            labelcss = replaceInfo(labelcss, tempIdJs, context);
                            // 保存模板
                            mlTemplate.setId(tempIdJs);
                            mlTemplate.setScmId(tempInfo.get("ID").toString());
                            mlTemplate.setLabelName(tempInfo.get("LABEL_NAME") + "");
                            mlTemplate.setLabelLength(new BigDecimal(tempInfo.get("LABEL_LENGTH") + ""));
                            mlTemplate.setLabelWidth(new BigDecimal(tempInfo.get("LABEL_WIDTH") + ""));
                            mlTemplate.setSizeUnit(returnStr(tempInfo.get("UNIT")));
                            mlTemplate.setLabelType("2");
                            mlTemplate.setLabelcss(labelcss);
                            mlTemplate.setShareSign(returnStr(tempInfo.get("SHARE_FLAG")));
                            mlTemplate.setLLength(
                                    StringUtils.isBlank(tempInfo.get("L_LENGTH") + "") ? new BigDecimal(0) : new BigDecimal(tempInfo.get("L_LENGTH") + ""));
                            mlTemplate.setLWidth(StringUtils.isBlank(tempInfo.get("L_WIDTH") + "") ? new BigDecimal(0) : new BigDecimal(tempInfo.get("L_WIDTH") + ""));
                            mlTemplate.setLabelRow(
                                    StringUtils.isBlank(tempInfo.get("LABEL_ROW") + "") ? new BigDecimal(0) : new BigDecimal(tempInfo.get("LABEL_ROW") + ""));
                            mlTemplate.setLabelCol(
                                    StringUtils.isBlank(tempInfo.get("LABEL_COL") + "") ? new BigDecimal(0) : new BigDecimal(tempInfo.get("LABEL_COL") + ""));
                            mlTemplate.setHorizontalSpacing(
                                    StringUtils.isBlank(tempInfo.get("HORIZONTAL_SPACING") + "") ? new BigDecimal(0)
                                            : new BigDecimal(tempInfo.get("HORIZONTAL_SPACING") + ""));
                            mlTemplate.setVerticalSpacing(
                                    StringUtils.isBlank(tempInfo.get("VERTICAL_SPACING") + "") ? new BigDecimal(0)
                                            : new BigDecimal(tempInfo.get("VERTICAL_SPACING") + ""));
                            if (StringUtils.isBlank(tempInfo.get("OUTSIDE_FLAG") + "")) {
                                boxLabelFlag = "N";
                            } else {
                                boxLabelFlag = "0".equals(tempInfo.get("OUTSIDE_FLAG")) ? "N" : "Y";
                            }
                            printNum = StringUtils.isBlank(tempInfo.get("PRINT_NUM") + "")
                                    || "null".equals(tempInfo.get("PRINT_NUM")) ? "0"
                                    : tempInfo.get("PRINT_NUM") + "";

                            mlTemplate.setBoxLabelFlag(boxLabelFlag);
                            mlTemplate.setPrintNum(new BigDecimal(printNum));
                            mlTemplate.setDataAuth(dataAuth);
                            if (StringUtils.isNotBlank(tempInfo.get("THUMB") + "")) {
                                String jpgPath = context.getRequest().getSession().getServletContext()
                                        .getRealPath(propertiesParamService.getProperty("TAGTEMPLATEPTHOTO_PATH"));
                                // 给个随机名称
                                String jpgName = IdKit.fastSimpleUUID() + "." + "png";
                                String imgBase = tempInfo.get("THUMB") + "";
                                CommonMethod.base64ToFile(jpgPath, imgBase, jpgName);
                                mlTemplate.setSampleMap(propertiesParamService.getProperty("TAGTEMPLATEPTHOTO_PATH") + propertiesParamService.getProperty("SEPARATOR") + jpgName);
                            }
                            // 删除重复数据
//							kzt 20210930 bussTemplate.delTempInfo(tempInfo.get("ID").toString(), dataAuth);
                            bussTemplate.delTempInfo(tempIdJs, dataAuth, context);
                            context.getDaoSupport().insert(mlTemplate);

                            // 添加数据项
                            List<Map<String, Object>> dateilList = (List<Map<String, Object>>) jsonObj.get("items");
                            for (Map<String, Object> dateilMap : dateilList) {
                                mlDataItems.setId(IdKit.fastSimpleUUID());
                                mlDataItems.setTemplateId(tempIdJs);
                                mlDataItems.setDataItemsAlias(dateilMap.get("DATA_ITEMS_ALIAS") + "");
                                mlDataItems.setDataItemsName(dateilMap.get("DATA_ITEMS_NAME") + "");
                                mlDataItems.setBarcodeItem(StringUtils.isBlank(dateilMap.get("SN_FLAG") + "")
                                        || "0".equals(dateilMap.get("SN_FLAG")) ? "N" : "Y");
                                mlDataItems.setDataAuth(dataAuth);
                                mlDataItems.setPictureFlag("N");
                                context.getDaoSupport().insert(mlDataItems);
                            }
                            tempIdJs = "";
                        }
                    }
                }
                transactionManager.commit(transactionStatus);
            } else {
                ajaxMap.put("res", "error");
                ajaxMap.put("msg", "获取数据失败");
                return ajaxMap;
            }
        } catch (Exception e) {
            if (!Objects.isNull(transactionManager)) {
                transactionManager.rollback(transactionStatus);
            }
            log.error(e);
            return DataUtils.fail("同步模板失败");
        }

        return ajaxMap;
    }

    /**
     * @Description:获取模板图片
     * @Param: tempId 模板id
     * @Param: dataAuth 组织机构
     * @Author: yuqian
     * @ChangeLog: 2022-4-7 yuqian 创建方法
     */
    public Map<String, Object> getTempImg(String tempId, String dataAuth, ModelRequestContext context) {
        // 对接scm接口
        HttpUtilPost util = new HttpUtilPost();
        // 返回数据
        Map<String, Object> resMap = new HashMap<String, Object>();
        resMap.put("res", "OK");
        resMap.put("msg", "同步模板成功");
        // 对接scm接口
        Map<String, String> paramMap = new HashMap<String, String>();
        try {
            List<Map<String, Object>> pathList = CommonMethod.getParameterInfo("G009", dataAuth, context);

            String ImgUrl;
            String scmOff;
            String scmAppKey;
            String scmAppId;
            String scmEnterpriseCode;
            if (null != pathList && !pathList.isEmpty()) {
                ImgUrl = pathList.get(0).get("VR_VALUE").toString();
            } else {
                resMap.put("res", "error");
                resMap.put("msg", "访问标签图片接口出错");
                return resMap;
            }
            List<Map<String, Object>> dataAuthList = CommonMethod.getParameterInfo("G010", dataAuth, context);
            List<Map<String, Object>> idList = CommonMethod.getParameterInfo("G012", dataAuth, context);
            List<Map<String, Object>> keyList = CommonMethod.getParameterInfo("G013", dataAuth, context);
            if (null != dataAuthList && !dataAuthList.isEmpty()) {
                scmEnterpriseCode = dataAuthList.get(0).get("VR_VALUE") + "";
            } else {
                resMap.put("res", "openWindow");
                return resMap;
            }
            if (StringUtils.isBlank(scmEnterpriseCode)) {
                resMap.put("res", "openWindow");
                return resMap;
            }
            if (null != idList && !idList.isEmpty()) {
                scmAppId = idList.get(0).get("VR_VALUE") + "";
            } else {
                resMap.put("res", "error");
                resMap.put("msg", "SCM接口APPID出错");
                return resMap;
            }
            if (null != keyList && !keyList.isEmpty()) {
                scmAppKey = keyList.get(0).get("VR_VALUE") + "";
            } else {
                resMap.put("res", "error");
                resMap.put("msg", "SCM接口APPKEY出错");
                return resMap;
            }
            // 获取图片
            paramMap.put("scmUrl", ImgUrl);// 接口url前缀
            paramMap.put("model", "templateZip");// 接口模块名称
            paramMap.put("method", "templateZip");// 接口方法名称
            paramMap.put("scmAppId", scmAppId);// 接口AppId
            paramMap.put("scmAppKey", scmAppKey);// 接口AppKey
            // 接口数据
            Map<String, Object> imgMap = new HashMap<String, Object>();
            imgMap.put("id", tempId);// 模板id
            imgMap.put("enterpriseCode", scmEnterpriseCode);// 摩尔号
            Map resultMap = new HashMap();
            String bodyString = new JSONObject(imgMap).toString();
            //TODO 加密
            //String encryString = DESUtil.encrptString(bodyString, scmAppKey);
            //resultMap.put("body", encryString);
            JSONObject obj = new JSONObject(resultMap);
            // 获取SCM的url
            String url = CommonMethod.getScmTemURL(paramMap);
            // 文件临时保存路径
            String zipTemporaryPath = propertiesParamService.getProperty("WEB_ROOT_PATH") + propertiesParamService.getProperty("TEMPLATE_ZIP_TEMPORARY_PATH");
            // 文件保存名称
            String fileName = tempId;
            // 文件压缩格式
            String fileSuffix = "zip";
            // 获取smc的数据
            util.postForZip(url, obj, null, zipTemporaryPath, fileName, fileSuffix);
            // 文件解压保存路径
            String decompressionZipPath = propertiesParamService.getProperty("WEB_ROOT_PATH") + propertiesParamService.getProperty("TEMPLATE_ZIP_TEMPORARY_PATH");
            //TODO 解压zip
			/*CompressUtils.unzip(zipTemporaryPath + Constants.SEPARATOR + fileName + "." + fileSuffix,
					decompressionZipPath);// 解压文件*/
            // 图片文件夹
            String realPath = decompressionZipPath + propertiesParamService.getProperty("SEPARATOR") + tempId + propertiesParamService.getProperty("SEPARATOR") + "img";
            // 图片保存路径
            String savePath = decompressionZipPath + propertiesParamService.getProperty("WEB_ROOT_PATH") + propertiesParamService.getProperty("TAGTEMPLATEPTHOTO_PATH");
            // 拷贝文件
            FileUtil.dirCopy(realPath, savePath);
            // 删除创建的zip文件
            CommonMethod.deleteFolder(zipTemporaryPath + propertiesParamService.getProperty("SEPARATOR") + fileName + "." + fileSuffix);
            // 删除解压后的文件夹
            CommonMethod.deleteFolder(decompressionZipPath + propertiesParamService.getProperty("SEPARATOR") + tempId);

        } catch (Exception e) {
            // TODO: handle exception
            log.error(e);
            return DataUtils.fail("同步模板图片失败");
        }
        return resMap;
    }

    /**
     * @Description:离线同步scm标签
     * @Param: file 离线文件
     * @Param: fileName 文件名称
     * @Param: dataAuth 组织机构
     * @Author: yuqian
     * @ChangeLog: 2022-4-7 yuqian 创建方法
     */
    public Map<String, Object> syncScmTemplateByOffLine(MultipartFile file, String fileName, String dataAuth, ModelRequestContext context) {
        Map<String, Object> result = new HashMap<String, Object>();
        JdbcTransactionManager transactionManager = null;
        JdbcTransactionStatus transactionStatus = null;
        try {
            DaoSupport daoSupport = context.getDaoSupport();
            String extensionName = fileName.substring(fileName.lastIndexOf(".") + 1);
            if (!"zip".equals(extensionName.toLowerCase())) {
                result.put("res", "NG");
                result.put("msg", "请选择正确的.zip文件");
                return result;
            }
            JdbcTransactionDefinition transactionDefinition = ServiceFacade.getTransactionSupport().getTransactionDefinition();
            transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
            transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
            transactionStatus = transactionManager.getTransaction(transactionDefinition);
            // zip临时存放路径
            String filePath = propertiesParamService.getProperty("app.storage.path") + MCConstants.TEMPLATE_ZIP_TEMPORARY_PATH;
            FileUtil.writeUpMultipartFileToFile(filePath, fileName, file);// zip文件保存到临时目录

            Map<String, String> offLineMap = offLineInfo(fileName);
            if (offLineMap.get("res").equals("OK")) {
                String oldMd5 = offLineMap.get("oldMd5");
                String newMd5 = offLineMap.get("newMd5");
                String json = offLineMap.get("json");
                if (StringUtils.isNotBlank(newMd5) && oldMd5.equals(newMd5)) {
                    JSONObject jsons = new JSONObject(json);
                    // 获取模板表详情数据

                    JSONObject tempInfos = jsons.getJSONArray("temp").getJSONObject(0);
                    Map<String, Object> infoMap = JsonKit.jsonToMap(tempInfos.toString(), String.class, Object.class);
                    Map<String, Object> tempInfo = CommonMethod.transformUpperCase(infoMap);
                    String labelcss = returnStr(tempInfo.get("template"));
                    String labId = tempInfo.get("id").toString();
                    String supplyId = tempInfo.get("scmid") + "";
                    if ((StringUtils.isBlank(supplyId) || supplyId.equals("null"))) {
//						supplyId = "";
                        supplyId = labId;
                    }
                    String tempId = "";
                    String scmId = "";
                    BussTemplateDao bussTemplate = new BussTemplateDao();
                    Map<String, Object> temMap = bussTemplate.getLabelInfobyIdOrScmId(labId, supplyId, dataAuth, context);
                    if (null != temMap && temMap.size() > 0) {
                        tempId = temMap.get("id") + "";
                        scmId = temMap.get("scm_id") + "";
                    }
                    if (StringUtils.isBlank(tempId)) {
                        tempId = IdKit.fastSimpleUUID();
                    }
                    //2021年11月24日 wzy 防止替换模板失误 supplyId.equals("null")) scmId.equals("null"))
                    // scmId 爲空的情形下，是自己再mse系统下建得模板，要将模板id赋值给scmId,防止下次导入生成新的模板
                    if ((StringUtils.isBlank(supplyId) || supplyId.equals("null")) && (StringUtils.isBlank(scmId) || scmId.equals("null"))) {
                        scmId = labId;
                    } else if (StringUtils.isNotBlank(supplyId)) {
                        scmId = supplyId;
                    }
                    labelcss = replaceInfo(labelcss, tempId, context);
                    // 模板实体类
                    LabelTemplate labelTemplate = new LabelTemplate();
                    //MlTemplate mlTemplate = new MlTemplate();
                    // 模板数据项
                    LabelDataItems mlDataItems = new LabelDataItems();
                    String boxLabelFlag = "N";
                    // 保存模板
                    labelTemplate.setId(tempId);
                    labelTemplate.setScmId(scmId);
                    labelTemplate.setLabelName(tempInfo.get("labelname") + "");
                    labelTemplate.setLabelLength(new BigDecimal(tempInfo.get("labellength") + ""));
                    labelTemplate.setLabelWidth(new BigDecimal(tempInfo.get("labelwidth") + ""));
                    labelTemplate.setSizeUnit(DataUtils.getMapString(tempInfo, "unit"));
                    labelTemplate.setLabelType("2");
                    labelTemplate.setLabelcss(labelcss);
                    labelTemplate.setBoxLabelFlag(boxLabelFlag);
                    labelTemplate.setDataAuth(dataAuth);
                    labelTemplate.setCreateTime(new Date());
                    labelTemplate.setCreateUser(context.getUserPrincipal().getUserId());
                    labelTemplate.setLabelSort(DataUtils.getMapString(tempInfo, "labelsort"));
                    labelTemplate.setDocFlag(DataUtils.getMapString(tempInfo, "isdocflag"));
                    labelTemplate.setLLength(StringUtils.isBlank(tempInfo.get("llength") + "") ? new BigDecimal(0) : new BigDecimal(tempInfo.get("llength") + ""));
                    labelTemplate.setLWidth(StringUtils.isBlank(tempInfo.get("lwidth") + "") ? new BigDecimal(0) : new BigDecimal(tempInfo.get("lwidth") + ""));
                    labelTemplate.setLabelRow(StringUtils.isBlank(tempInfo.get("labelrow") + "") ? new BigDecimal(0) : new BigDecimal(tempInfo.get("labelrow") + ""));
                    labelTemplate.setLabelCol(StringUtils.isBlank(tempInfo.get("labelcol") + "") ? new BigDecimal(0) : new BigDecimal(tempInfo.get("labelcol") + ""));
                    labelTemplate.setHorizontalSpacing(StringUtils.isBlank(tempInfo.get("horizontalspacing") + "") ? new BigDecimal(0)
                            : new BigDecimal(tempInfo.get("horizontalspacing") + ""));
                    labelTemplate.setVerticalSpacing(StringUtils.isBlank(tempInfo.get("verticalspacing") + "") ? new BigDecimal(0)
                            : new BigDecimal(tempInfo.get("verticalspacing") + ""));
                    labelTemplate.setRulerlWidth(
                            StrKit.isBlank(StrKit.toString(tempInfo.get("rulerlwidth"))) ? new BigDecimal(376)
                                    : new BigDecimal(StrKit.toString(tempInfo.get("rulerlwidth"))));
                    if (StringUtils.isNotBlank(jsons.get("thumb") + "")) {
                        String imgBase = jsons.get("thumb") + "";
                        // start---start wly 修改图片上传方式
                        String pngPath = MCConstants.TAGTEMPLATEPTHOTO_PATH + IdKit.fastSimpleUUID() + "." + "png";
                        //将字符串转换为byte数组
                        byte[] decode = Base64.getDecoder().decode(imgBase.indexOf(";base64,") != -1 ?
                                StringUtils.substring(imgBase, imgBase.indexOf(";base64,") + 8) : imgBase);
                        InputStream inStream = new ByteArrayInputStream(decode);
                        //上传文件
                        String sampleMap = ServiceFacade.getStorageService().uploadPublicFile(pngPath, inStream, true);
                        labelTemplate.setSampleMap(sampleMap);
                    }
                    // 删除重复数据
                    bussTemplate.delTempInfo(tempId, dataAuth, context);
                    daoSupport.insert(labelTemplate);

                    // 添加数据项
                    JSONArray paramJson = jsons.getJSONArray("list");
                    if (paramJson != null && paramJson.length() > 0) {
                        for (int j = 0; j < paramJson.length(); j++) {
                            JSONObject tempJob = paramJson.getJSONObject(j);

                            Map<String, Object> dataMap = MapKit.convertMapKey(paramJson.getJSONObject(j).toMap(), MapKeyCaseEnum.UPPER);
                            mlDataItems.setId(IdKit.fastSimpleUUID());
                            mlDataItems.setTemplateId(tempId);
                            mlDataItems.setDataItemsAlias(DataUtils.getMapString(dataMap, "DATAITEMSALIAS"));
                            mlDataItems.setDataItemsName(DataUtils.getMapString(dataMap, "DATAITEMSNAME"));
//							mlDataItems.setDataItemsAlias(StringUtils.isBlank(tempJob.get("DATAITEMSALIAS") + "") ? ""
//									: tempJob.get("DATAITEMSALIAS").toString());
//							mlDataItems.setDataItemsName(StringUtils.isBlank(tempJob.get("DATAITEMSNAME") + "") ? ""
//									: tempJob.get("DATAITEMSNAME").toString());
                            String snflag = "Y";
                            if (tempJob.has("SNFLAG")) {
                                if ("0".equals(tempJob.get("SNFLAG") + "")) {
                                    snflag = "N";
                                }
                            } else {
                                snflag = "N";
                            }
                            mlDataItems.setBarcodeItem(snflag);
                            mlDataItems.setDataAuth(dataAuth);
                            mlDataItems.setPictureFlag("N");
                            daoSupport.insert(mlDataItems);
                        }
                    }
                    // 子集数据源
                    if ((JsonKit.jsonToMap(jsons.toString(), String.class, Object.class)).containsKey("subSourceList")) {
                        JSONArray subsourcelist = jsons.getJSONArray("subSourceList");
                        if (subsourcelist != null && subsourcelist.length() > 0) {
                            CoLabelMoresource labelMoreSource = new CoLabelMoresource();
                            labelMoreSource.setTemplateId(tempId);
                            labelMoreSource.setCreateTime(new Date());
                            labelMoreSource.setDataAuth(dataAuth);
                            for (int j = 0; j < subsourcelist.length(); j++) {
                                //JSONObject tempJob = subsourcelist.getJSONObject(j);
                                Map<String, Object> dataMap = MapKit.convertMapKey(subsourcelist.getJSONObject(j).toMap(), MapKeyCaseEnum.UPPER);
                                labelMoreSource.setId(IdKit.fastSimpleUUID());
                                labelMoreSource.setColumnAlias(DataUtils.getMapString(dataMap, "COLUMN_ALIAS"));
                                labelMoreSource.setColumnName(DataUtils.getMapString(dataMap, "COLUMN_NAME"));
                                labelMoreSource.setItemAlias(DataUtils.getMapString(dataMap, "ITEM_ALIAS"));
                                labelMoreSource.setSourceName(DataUtils.getMapString(dataMap, "SOURCE_NAME"));
                                labelMoreSource.setSqlText(DataUtils.getMapString(dataMap, "SQL_TEXT"));

//								labelMoreSource.setColumnAlias(StringUtils.isBlank(tempJob.get("COLUMN_ALIAS") + "") ? ""
//										: tempJob.get("COLUMN_ALIAS").toString());
//								labelMoreSource.setColumnName(StringUtils.isBlank(tempJob.get("COLUMN_NAME") + "") ? ""
//										: tempJob.get("COLUMN_NAME").toString());
//								labelMoreSource.setItemAlias(StringUtils.isBlank(tempJob.get("ITEM_ALIAS") + "") ? ""
//										: tempJob.get("ITEM_ALIAS").toString());
//								labelMoreSource.setSourceName(StringUtils.isBlank(tempJob.get("SOURCE_NAME") + "") ? ""
//										: tempJob.get("SOURCE_NAME").toString());
//								labelMoreSource.setSqlText(StringUtils.isBlank(tempJob.get("SQL_TEXT") + "") ? ""
//										: tempJob.get("SQL_TEXT").toString());
                                daoSupport.insert(labelMoreSource);
                            }
                        }
                        // 模板数据源
                        if ((JsonKit.jsonToMap(jsons.toString(), String.class, Object.class)).containsKey("dataSourcList")) {
                            Integer num = bussTemplate.dellabelDatasource(tempId, null, dataAuth, context);
                            if (num != 1) {
                                if (!Objects.isNull(transactionManager)) {
                                    transactionManager.rollback(transactionStatus);
                                }
                                throw new N2MachineException("操作失败");
                            }
                            JSONArray datasourclist = jsons.getJSONArray("dataSourcList");
                            if (datasourclist != null && datasourclist.length() > 0) {
                                CoLabelDatasource labelDatasource = new CoLabelDatasource();
                                labelDatasource.setDataAuth(dataAuth);
                                labelDatasource.setTemplateId(tempId);
                                for (int j = 0; j < datasourclist.length(); j++) {
                                    Map<String, Object> tempJob = MapKit.convertMapKey(datasourclist.getJSONObject(j).toMap(), MapKeyCaseEnum.UPPER);
                                    labelDatasource.setId(IdKit.fastSimpleUUID());
                                    String codeAlias = "";
                                    if (tempJob.containsKey("CODE_ALIAS")) {
                                        codeAlias = tempJob.get("CODE_ALIAS") + "";
                                    }
                                    labelDatasource.setCodeAlias(codeAlias);
                                    String numAlias = "";
                                    if (tempJob.containsKey("NUM_ALIAS")) {
                                        numAlias = tempJob.get("NUM_ALIAS") + "";
                                    }
                                    labelDatasource.setNumAlias(numAlias);
                                    String sqlText = "";
                                    if (tempJob.containsKey("SQL_TEXT")) {
                                        sqlText = tempJob.get("SQL_TEXT") + "";
                                    }
                                    labelDatasource.setSqlText(sqlText);
                                    daoSupport.insert(labelDatasource);
                                }
                            }
                        }
                        // 数据项配置
                        if ((JsonKit.jsonToMap(jsons.toString(), String.class, Object.class)).containsKey("configureList")) {
//						Integer num = bussTemplate.dellabelDatasource(tempId, null, dataAuth,context);
//						if(num != 1) {
//							if (!Objects.isNull(transactionManager)) {
//								transactionManager.rollback(transactionStatus);
//							}
//							throw new N2MachineException("操作失败");
//						}
                            JSONArray configureList = jsons.getJSONArray("configureList");
                            if (null != configureList && configureList.length() > 0) {
                                CoLabelDataconfigure labelDataconfigure = new CoLabelDataconfigure();
                                labelDataconfigure.setDataAuth(dataAuth);
                                labelDataconfigure.setTemplateId(tempId);
                                for (int j = 0; j < configureList.length(); j++) {
                                    //JSONObject tempJob = configureList.getJSONObject(j);
                                    Map<String, Object> dataMap = MapKit.convertMapKey(configureList.getJSONObject(j).toMap(), MapKeyCaseEnum.UPPER);
                                    labelDataconfigure.setId(IdKit.fastSimpleUUID());
                                    labelDataconfigure.setColumnName(DataUtils.getMapString(dataMap, "COLUMN_NAME"));
                                    labelDataconfigure.setListSourceFlag(DataUtils.getMapString(dataMap, "IS_LIST_SOURCE"));
                                    labelDataconfigure.setItemAlias(DataUtils.getMapString(dataMap, "ITEM_ALIAS"));
                                    labelDataconfigure.setSqlText(DataUtils.getMapString(dataMap, "SQL_TEXT"));
//								labelDataconfigure.setColumnName(StringUtils.isBlank(tempJob.get("COLUMN_NAME") + "") ? ""
//										: tempJob.get("COLUMN_NAME").toString());
//								String isListSource = "";
//								if(tempJob.has("IS_LIST_SOURCE")) {
//									isListSource = tempJob.get("IS_LIST_SOURCE") + "";
//								}
//								labelDataconfigure.setListSourceFlag(isListSource);
//								String itemAlias = "";
//								if(tempJob.has("ITEM_ALIAS")) {
//									itemAlias = tempJob.get("ITEM_ALIAS") + "";
//								}
//								labelDataconfigure.setItemAlias(itemAlias);
//								String sqlText = "";
//								if(tempJob.has("SQL_TEXT")) {
//									sqlText = tempJob.get("SQL_TEXT") + "";
//								}
//								labelDataconfigure.setSqlText(sqlText);
                                    daoSupport.insert(labelDataconfigure);
                                }
                            }
                        }
                        // 数据项配置
//					if ((JsonKit.jsonToMap(jsons.toString(), String.class, Object.class)).containsKey("configureList")) {
//						Integer num = bussTemplate.dellabelDatasource(tempId, null, dataAuth,context);
//						if(num != 1) {
//							if (!Objects.isNull(transactionManager)) {
//								transactionManager.rollback(transactionStatus);
//							}
//							throw new N2MachineException("操作失败");
//						}
//						JSONArray configureList = jsons.getJSONArray("configureList");
//						if (null != configureList && configureList.length() > 0) {
//							CoLabelDataconfigure labelDataconfigure = new CoLabelDataconfigure();
//							labelDataconfigure.setDataAuth(dataAuth);
//							labelDataconfigure.setTemplateId(tempId);
//							for (int j = 0; j < configureList.length(); j++) {
//								JSONObject tempJob = configureList.getJSONObject(j);
//								labelDataconfigure.setId(IdKit.fastSimpleUUID());
//								labelDataconfigure.setColumnName(StringUtils.isBlank(tempJob.get("COLUMN_NAME") + "") ? ""
//										: tempJob.get("COLUMN_NAME").toString());
//								labelDataconfigure
//										.setListSourceFlag(StringUtils.isBlank(tempJob.get("IS_LIST_SOURCE") + "") ? ""
//												: tempJob.get("IS_LIST_SOURCE").toString());
//								labelDataconfigure.setItemAlias(StringUtils.isBlank(tempJob.get("ITEM_ALIAS") + "") ? ""
//										: tempJob.get("ITEM_ALIAS").toString());
//								labelDataconfigure.setSqlText(StringUtils.isBlank(tempJob.get("SQL_TEXT") + "") ? ""
//										: tempJob.get("SQL_TEXT").toString());
//								context.getDaoSupport().insert(labelDataconfigure);
//							}
//						}
//					}
                    }
                }
                result.put("res", "OK");
                result.put("msg", "同步成功");
            } else {

                result.putAll(offLineMap);
                return result;
            }
            transactionManager.commit(transactionStatus);
        } catch (Exception e) {
            e.printStackTrace();
            if (!Objects.isNull(transactionManager)) {
                transactionManager.rollback(transactionStatus);
            }
            result.put("res", "NG");
            result.put("msg", "处理出错");
        }

        return result;
    }

    /**
     * @Description:离线同步scm标签--存放图片获取数据
     * @Param: fileName 文件名称
     * @Author: yuqian
     * @ChangeLog: 2022-4-7 yuqian 创建方法
     */
    public Map<String, String> offLineInfo(String fileName) {
        Map<String, String> result = new HashMap<String, String>();
        String zipTemporaryPath = propertiesParamService.getProperty("app.storage.path") + MCConstants.TEMPLATE_ZIP_TEMPORARY_PATH
                + "/" + fileName;

        // 修改 以下资源定义在外面
        InputStream inputStream = null;
        ZipFile zipFile = null;
        ZipInputStream zin = null;
        BufferedInputStream bufferedInputStream = null;
        //ArchiveInputStream in = null;
        BufferedOutputStream dest = null;
        FileOutputStream fos = null;

        // 修改 使用try..cath .. finally 包围代码，最后finally关闭资源
        try {
            // 根据json数据 取加密MD5数据
            String md5 = "";
            // 取 压缩之前 加密的MD5
            String md5s = "";
            // 解析文件 取json数据
            String json = "";
            // 获取文件中数据信息
            ZipEntry entry = null;
            // 文件名
            String name;
            String resultStr = "";
            // zip文件

            // 图片存放路径
            String savePath = propertiesParamService.getProperty("app.storage.path") + MCConstants.TAGTEMPLATEPTHOTO_PATH;

            // InputStream inputStream = new FileInputStream(zipTemporaryPath);
            // ZipFile zipFile = new ZipFile(zipTemporaryPath);
            // ZipInputStream zin = new ZipInputStream(new
            // FileInputStream(zipTemporaryPath));
            // BufferedInputStream bufferedInputStream = new
            // BufferedInputStream(inputStream);
            // ArchiveInputStream in = new ZipArchiveInputStream(bufferedInputStream);
            // BufferedOutputStream dest = null;

            // 修改 以下资源初始化定义在外面
            inputStream = new FileInputStream(zipTemporaryPath);
            zipFile = new ZipFile(zipTemporaryPath);
            zin = new ZipInputStream(new FileInputStream(zipTemporaryPath));
            bufferedInputStream = new BufferedInputStream(inputStream);
            //in = new ZipArchiveInputStream(bufferedInputStream);

            while (Objects.nonNull(entry = zin.getNextEntry())) {
                name = entry.getName();
                String[] spiltFileName = name.split("\\/");
                String ids = spiltFileName[0];
                String names = spiltFileName[spiltFileName.length - 1];
                File tmp = new File(savePath + propertiesParamService.getProperty("SEPARATOR") + ids + propertiesParamService.getProperty("SEPARATOR") + names);
                if (!tmp.exists()) {
                    tmp.getParentFile().mkdirs();// 创建文件父类文件夹路径
                    // tmp.mkdirs();

                }
                // FileOutputStream fos = new FileOutputStream(tmp);// 将文件目录中的文件放入输出流
                fos = new FileOutputStream(tmp);// 将文件目录中的文件放入输出流
                // 用输入流读取压缩文件中制定目录中的文件

                int count = 0;

                byte data[] = new byte[1024];

                dest = new BufferedOutputStream(fos, 1024);

                while ((count = zin.read(data, 0, 1024)) != -1) {

                    dest.write(data, 0, count);

                }

                dest.flush();
                zin.closeEntry();

                boolean sflag = name.contains(".");
                if (sflag) {
                    names = name.substring(name.indexOf(".") + 1, name.length());
                    if (("json").equals(names)) {

                        // BufferedReader inReader = new BufferedReader(new FileReader(tmp));
                        BufferedReader inReader = null;
                        InputStreamReader isr = null;
                        try {
                            isr = new InputStreamReader(new FileInputStream(tmp), "UTF-8");
                            inReader = new BufferedReader(isr);
                            String str;

                            while ((str = inReader.readLine()) != null) {
                                json = str;
                            }
                            md5 = MD5Util.getMd5(tmp.toString());
                            inReader.close();
                            // tmp.delete();
                            // 修改 文件删除结果判断，失败要存进日志
                            boolean isdel = tmp.delete();
                            if (!isdel) {
                                log.info("文件删除失败：com.more.mes.common.scm.SynchroTemplateScm.offLineInfo().json:"
                                        + isdel);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        } finally {
                            inReader.close();
                            isr.close();
                        }

                    }

                    if (("md5").equals(names)) {

                        BufferedReader inReader = null;
                        try {
                            inReader = new BufferedReader(new FileReader(tmp));

                            String str;

                            while ((str = inReader.readLine()) != null) {

                                md5s = str;

                            }

                            inReader.close();
                            // tmp.delete();
                            // 修改 文件删除结果判断，失败要存进日志
                            boolean isdel = tmp.delete();
                            if (!isdel) {
                                log.info("文件删除失败：com.more.mes.common.scm.SynchroTemplateScm.offLineInfo().md5:" + isdel);
                            }
                        } catch (Exception e) {
                            // TODO Auto-generated catch block
                            e.printStackTrace();
                        } finally {
                            inReader.close();
                        }

                    }

                }
            }
            result.put("res", "OK");
            result.put("oldMd5", md5s);
            result.put("newMd5", md5);
            result.put("json", json);
        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            result.put("res", "NG");
            result.put("msg", "处理离线文件出错");
        } finally {
            // 关闭资源文件
            try {
                dest.close();
                fos.close();
                inputStream.close();
                zipFile.close();
                zin.close();
                bufferedInputStream.close();
                //in.close();

            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
            // 删除创建的zip文件
            CommonMethod.deleteFolder(zipTemporaryPath + propertiesParamService.getProperty("SEPARATOR") + fileName);
        }
        return result;
    }

    /**
     * @Description:校验数据
     * @Param: object 校验是否爲空的数据
     * @Author: yuqian
     * @ChangeLog: 2022-4-7 yuqian 创建方法
     */
    public String returnStr(Object object) {

        return StringUtils.isBlank(object + "") || "null".equals(object) ? "" : object.toString();
    }

    /**
     * @Description:替换labelcss的图片路径
     * @Param: labelcss labelcss
     * @Param: tempId 模板id
     * @Author: yuqian
     * @ChangeLog: 2022-4-7 yuqian 创建方法
     */
    public String replaceInfo(String labelcss, String tempId, ModelRequestContext context) {
        // 标签模板上传路径
        String newImgName = CommonMethod.getUrl(context) + context.getRequest().getContextPath() + propertiesParamService.getProperty("SEPARATOR")
                + propertiesParamService.getProperty("TAGTEMPLATEPTHOTO_PATH") + propertiesParamService.getProperty("SEPARATOR");
        newImgName = newImgName.replaceAll("\\\\", "/");
        String imgName = propertiesParamService.getProperty("SCM_LAB_IMG") + tempId + "/";
        // 替换labelcss
        if (labelcss.indexOf(imgName) != -1) {
            labelcss = labelcss.replaceAll(imgName, newImgName);
        }
        imgName = "https://www.labelchains.com/wisprint/db/images/" + tempId + "/";
        // 替换labelcss
        if (labelcss.indexOf(imgName) != -1) {
            labelcss = labelcss.replaceAll(imgName, newImgName);
        }
        return labelcss;
    }

    /**
     * 使用gzip进行解压缩
     */
    public String uncompress(String compressedStr) {
        if (compressedStr == null) {
            return null;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayInputStream in = null;
        GZIPInputStream ginzip = null;
        byte[] compressed = null;
        String decompressed = null;
        try {
            compressed = new sun.misc.BASE64Decoder().decodeBuffer(compressedStr);
            in = new ByteArrayInputStream(compressed);
            ginzip = new GZIPInputStream(in);

            byte[] buffer = new byte[1024];
            int offset = -1;
            while ((offset = ginzip.read(buffer)) != -1) {
                out.write(buffer, 0, offset);
            }
            decompressed = out.toString();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (ginzip != null) {
                try {
                    ginzip.close();
                } catch (IOException e) {
                }
            }
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                }
            }
            try {
                out.close();
            } catch (IOException e) {
            }
        }
        return decompressed;
    }
}
