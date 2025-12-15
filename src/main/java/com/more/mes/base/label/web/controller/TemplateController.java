package com.more.mes.base.label.web.controller;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import moredev.configinfo.mobilefactory.moudleconfig.web.controller.AppMoudleController;
import org.apache.commons.codec.digest.DigestUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.more.buss.db.templateconfiguration.CoLabelDatasource;
import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.exception.ExtApiException;
import com.more.fw.api.mvc.context.HttpRequestContextHolder;
import com.more.fw.api.orm.model.JdbcField;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.result.ResponseCode;
import com.more.fw.api.result.Result;
import com.more.fw.api.security.UserPrincipal;
import com.more.fw.common.tools.DateKit;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.base.label.model.entity.ViewLabelDataItems;
import com.more.mes.base.label.model.form.LabelTemplateForm;
import com.more.mes.common.utils.constants.MCConstants;

/**
 * 
 * @ClassName: TemplateController
 * @Description: 标签模板 
 * @author wangxiang
 * @date 2023-05-17 10:53:34
 */

@RestController
@RequestMapping("/webmvc/api/template")
public class TemplateController {

    /**
     * 
     * @MethodName: addLabelTemplate
     * @Description: 上传bartender模板
     * @author wangxiang
     * @param form
     * @return Object
     * @date 2023-05-17 17:28:06
     */
    @PostMapping("/upload")
    @ResponseBody
    public Object addLabelTemplate(@RequestBody LabelTemplateForm form) {
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        // 数据库事务
        JdbcTransactionManager transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
        JdbcTransactionStatus transactionStatus = null;


        String imgePath = null;
        try {
            transactionStatus = transactionManager.getTransaction();
            BussTemplateDao templateDao = new BussTemplateDao();
            // 标签名称
            String labelName = form.getLabelName();
            if (!templateDao.checkLabelName(labelName, userPrincipal.getDataAuth())) {
                throw new ExtApiException(ResponseCode.BAD_REQUEST.getCode(),
                        ServiceFacade.getMessageSource().getProText("标签名称已存在", "default_module"));
            }

            LabelTemplate label = new LabelTemplate();
            label.setId(IdKit.fastSimpleUUID());
            label.setDataAuth(userPrincipal.getDataAuth());
            label.setDeptId(userPrincipal.getDeptId());
            label.setCreateTime(DateKit.currentTime());
            label.setCreateUser(userPrincipal.getUserId());
            label.setLabelName(labelName);
            // 文件服务器路径
            label.setModelFile(form.getFilePath());
            // 文件名
            label.setModelFileS(form.getFileName());
            // 标签 尺寸
            label.setLabelLength(form.getLabelLength());
            label.setLabelWidth(form.getLabelWidth());
            // 类型
            label.setLabelType(form.getLabelType());
            label.setLabelVersion(form.getLabelVersion());
            // 预览图
            String jpgName = IdKit.fastSimpleUUID() + "." + "png";
            label.setSampleMapS(jpgName);
            // base64位字符串
            String templateThumb = form.getTemplateThumbBase64();
            byte[] decode = Base64.getDecoder()
                    .decode(templateThumb.indexOf(";base64,") != -1
                            ? templateThumb.substring(templateThumb.indexOf(";base64,") + 8)
                            : templateThumb);
            // InputStream inStream = new ByteArrayInputStream(decode);
            // 预览图路径
            // imgePath = propertiesParamService.getProperty("app.storage.path") +
            // MCConstants.TAGTEMPLATEPTHOTO_PATH + jpgName;
            imgePath = MCConstants.TAGTEMPLATEPTHOTO_PATH + jpgName;
            // 保存文件到服务器
            InputStream inStream = new ByteArrayInputStream(decode);
            String realPath = ServiceFacade.getStorageService().uploadPublicFile(imgePath, inStream, false);
            label.setSampleMap(realPath);
            // 文件MD5
            String md5File = DigestUtils.md5Hex(new ByteArrayInputStream(decode));
            label.setLabelMd5(md5File);

            templateDao.addLabelTemplate(label);
            transactionManager.commit(transactionStatus);
        } catch (Exception e1) {
            transactionManager.rollback(transactionStatus);
            return Result.fail(e1.getMessage());
        } catch (Throwable e) {
            transactionManager.rollback(transactionStatus);
            return Result.fail(ServiceFacade.getMessageSource().getProText("上传失败：","default_module") + e.getMessage());
        }
        return Result.success(ServiceFacade.getMessageSource().getProText("上传模板成功", "default_module"));
    }

    /**
     * 
     * @MethodName: downloadPng
     * @Description: 获取预览图
     * @author wangxiang
     * @param id
     * @return Object
     * @date 2023-05-17 17:29:26
     */
    @PostMapping("/downloadPng/{id}")
    @ResponseBody
    public Object downloadPng(@PathVariable("id") String id) {

        BussTemplateDao templateDao = new BussTemplateDao();

        LabelTemplate label = templateDao.getTemplateInfo(id);
        String realPath = label.getSampleMap();
        String accessUrl = ServiceFacade.getStorageService().getOpenFileUrl(realPath);

        return Result.success(accessUrl);
    }

    /**
     * 
     * @MethodName: queryDataItem
     * @Description: 获取数据项
     * @author caojf
     * @param id
     * @return Object
     * @date 2023-05-17 17:29:26
     */
    @PostMapping("/queryDataItem/{id}")
    @ResponseBody
    public Object queryDataItem(@PathVariable("id") String id) {
        BussTemplateDao templateDao = new BussTemplateDao();
        List<Map<String, Object>> dataItemList = templateDao.queryDataItem(id);
        return Result.success(dataItemList);
    }

    /**
     * 
     * @MethodName: updataLabelDataItems
     * @Description: 更新数据项
     * @author caojf
     * @param form
     * @return Object
     * @date 2023-06-29 20:28:06
     */
    @PostMapping("/updataLabelDataItems")
    @ResponseBody
    public Object updataLabelDataItems(@RequestBody JSONObject jsonObject) {
        BussTemplateDao templateDao = new BussTemplateDao();
        List<ViewLabelDataItems> dataItemsList = JSONArray
                .parseArray(jsonObject.getJSONArray("dataItems").toJSONString(), ViewLabelDataItems.class);
        LabelTemplate label = JSONObject.toJavaObject(jsonObject.getJSONObject("label"), LabelTemplate.class);
        CoLabelDatasource dataSource = JSONObject.toJavaObject(jsonObject.getJSONObject("dataSource"),
                CoLabelDatasource.class);
        templateDao.updateLabelDataItems(dataItemsList, label, dataSource);

        // 数据库事务
        // JdbcTransactionManager transactionManager =
        // ServiceFacade.getTransactionSupport().getTransactionManager();
        // JdbcTransactionStatus transactionStatus = null;

        return Result.success(ServiceFacade.getMessageSource().getProText("保存成功", "default_module"));
    }

    /**
     * 
     * @MethodName: addLabelDataItems
     * @Description: 新增数据项
     * @author zy
     * @param form
     * @return Object
     * @date 2023-07-10 13:48:06
     */
    @PostMapping("/addLabelDataItems")
    @ResponseBody
    public Object addLabelDataItems(@RequestBody JSONObject jsonObject) {
        BussTemplateDao templateDao = new BussTemplateDao();
        JSONArray dataItemsJsonArray = jsonObject.getJSONArray("dataItems");
        LabelTemplate label = JSONObject.toJavaObject(jsonObject.getJSONObject("label"), LabelTemplate.class);
        CoLabelDatasource dataSource = JSONObject.toJavaObject(jsonObject.getJSONObject("dataSource"),
                CoLabelDatasource.class);
		LabelTemplate labels = ServiceFacade.getDaoSupport().find(label.getId(), LabelTemplate.class);
		// 模板名称唯一性校验
		boolean checkFalt = templateDao.checkLabelName(label.getId(), label.getLabelName(), labels.getDataAuth());
		if (!checkFalt) {
			return Result.fail("模板名称重复");
		}
        templateDao.addLabelTemplate(dataItemsJsonArray, label, dataSource);
        // 数据库事务
        // JdbcTransactionManager transactionManager =
        // ServiceFacade.getTransactionSupport().getTransactionManager();
        // JdbcTransactionStatus transactionStatus = null;

        return Result.success(ServiceFacade.getMessageSource().getProText("保存成功", "default_module"));
    }

    /**
     * 
     * @MethodName: getItemAlias
     * @Description: 解析SQL
     * @author zy
     * @param form
     * @return Object
     * @date 2023-07-10 13:48:06
     */
    @PostMapping("/getItemAlias")
    @ResponseBody
    public Object getItemAlias(@RequestBody JSONObject jsonObject) {
        String labelSql = jsonObject.getString("labelSql");
        if (labelSql == null || labelSql.isEmpty()) {
            return Result.fail(ServiceFacade.getMessageSource().getProText("SQL语句不能为空", "default_module"));
        }
        List<Object> list = new ArrayList<Object>();
        labelSql = labelSql.trim();
        labelSql = labelSql.toUpperCase();
        labelSql = labelSql.replaceAll("\\s{1,}", " ");
        labelSql = labelSql.replaceAll(";", "");
        labelSql = labelSql.replaceAll("=\\s*\\{[^{}]+\\}", " IS NOT NULL");
        String tempSql = labelSql.replaceAll("\\{[^{}]+\\}", "''");

        String dbtype = ServiceFacade.getDaoSupport().getDbType().getName();
        if (dbtype.equals("pg")) {
			labelSql = "SELECT * FROM (" + tempSql + ")  as t limit 1";
        } else {
			labelSql = "SELECT * FROM (" + tempSql + ") WHERE ROWNUM=1";
        }

		List<JdbcField> mList = ServiceFacade.getDaoSupport().getJdbcFieldsBySql(labelSql, new Object[] {});
		return Result.success(mList);
    }
 
    /**
     * 功能描述：模版管理-复制
     *
     * @param jsonObject json对象
     * @return {@link Object }
     * @author ztf
     * @date 2024/02/26
     */
    @PostMapping("/copyTemplate")
    @ResponseBody
    public Object copyTemplate(@RequestBody JSONObject jsonObject) {

        BussTemplateDao templateDao = new BussTemplateDao();
        JSONArray dataItemsJsonArray = jsonObject.getJSONArray("dataItems");
        LabelTemplate label = JSONObject.toJavaObject(jsonObject.getJSONObject("label"), LabelTemplate.class);
        CoLabelDatasource dataSource = JSONObject.toJavaObject(jsonObject.getJSONObject("dataSource"),
                CoLabelDatasource.class);
        LabelTemplate labelTemplate = ServiceFacade.getDaoSupport().find(label.getId(), LabelTemplate.class);
        String dataAuth = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal().getDataAuth();
        UserPrincipal userPrincipal = HttpRequestContextHolder.getHttpRequestContext().getUserPrincipal();
        ServiceFacade.getAppToolService().addSysDefCol(labelTemplate, userPrincipal);
        dataSource.setId(null);
        labelTemplate.setId(IdKit.fastSimpleUUID());
        labelTemplate.setLabelName(label.getLabelName());
        labelTemplate.setLabelSort(label.getLabelSort());
        labelTemplate.setDocFlag(label.getDocFlag());
        labelTemplate.setIsYuanfeng(label.getIsYuanfeng());
        // 模板名称唯一性校验
        boolean checkFalt = templateDao.checkLabelName(labelTemplate.getId(), labelTemplate.getLabelName(), dataAuth);
        if (!checkFalt) {
            return Result.fail(ServiceFacade.getMessageSource().getProText("模板名称重复", "default_module"));
        }
        templateDao.copyLabelTemplate(dataItemsJsonArray, labelTemplate, dataSource);
        return Result.success(ServiceFacade.getMessageSource().getProText("复制成功", "default_module"));
    }

}
