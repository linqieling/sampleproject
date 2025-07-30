
package com.more.mes.base.label.service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;

import com.more.buss.db.templateconfiguration.LabelDataItems;
import com.more.buss.db.templateconfiguration.LabelTemplate;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.api.result.Result;
import com.more.fw.api.storage.StorageService;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.constants.MCConstants;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 离线同步云标签模板
 * @Description 离线同步云标签模板
 * @ClassName EditBtwTemplateServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class EditBtwTemplateServiceImpl implements FuncService
{
	private final Log log = LogFactory.getLog(this.getClass());
    @Override
	public <T> T exeFunc(ModelRequestContext context) {
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		try {
			Map<String, Object> dataMap = DataUtils.getAddData(context);
			if (dataMap == null || (StringUtils.isBlank(DataUtils.getMapString(dataMap, "formId")))
					&& StringUtils.isBlank(DataUtils.getMapString(dataMap, "formIds"))) {
				return (T)Result.fail("必传参数为空");
			}
			String formId = DataUtils.getMapString(dataMap, "formId");
			if (StringUtils.isBlank(formId)) {
				formId = DataUtils.getMapString(dataMap, "formIds");
			}
			String labelType = "1";
			String dataAuth = DataUtils.getMapString(dataMap, "dataAuth");
			String templateId = DataUtils.getMapString(dataMap, "dataId");
			String realName = DataUtils.getMapString(dataMap, "labelName");
			String flag = DataUtils.getMapString(dataMap, "flag");
			String strFileName = realName;
			BussTemplateDao bussTemplate = new BussTemplateDao();
			int count1 = bussTemplate.getTemplateId(strFileName, "1", dataAuth, templateId, context);
			if (count1 > 0) {
				return (T)Result.fail("标签名称已重复");
			}
			JdbcTransactionDefinition transactionDefinition = ServiceFacade.getTransactionSupport()
					.getTransactionDefinition();
			transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction(transactionDefinition);
			if (flag.equals("1")) {
				LabelTemplate labelTemplate = new LabelTemplate();
				labelTemplate.setLabelName(strFileName);
				labelTemplate.setId(templateId);
				labelTemplate.setEditUser(DataUtils.getMapString(dataMap, "userId"));
				bussTemplate.editMlTemplate(labelTemplate, context);
			} else {
				String upFileName = DataUtils.getMapString(dataMap, "upFileFileName");
				String extensionName = upFileName.substring(upFileName.lastIndexOf(".") + 1);
				if (!"btw".equals(extensionName.toLowerCase()) && !"lab".equals(extensionName.toLowerCase())) {
					throw new Exception("请选择正确的.btw/.lab文件");
				}
				if ("lab".equals(extensionName.toLowerCase())) {
					labelType = "3";
				}
				String fileAddress = null;
				// 上传文件
				Map<String, List<FileItem>> upfiles = (Map<String, List<FileItem>>) dataMap
						.get(MCConstants.COMM_UPLOAD_FILES_ATTR_KEY);
				Map<String, Object> fileMap = bussTemplate.upFile(realName, upfiles,
						DataUtils.getMapString(dataMap, "formId"));
				String msg = fileMap.get("msg").toString();
				if ("NG".equals(msg)) {
					throw new Exception("上传文件失败");
				}
				String fileName = fileMap.get("fileName").toString();
				fileAddress = fileMap.get("realPath").toString();
				// 获取前台参数
				String template = DataUtils.getMapString(dataMap, "templateInfo");// 标签模板数据
				String templateThumb = DataUtils.getMapString(dataMap, "templateThumb");// base64位字符串
				// 给个随机名称
				String jpgName = IdKit.fastSimpleUUID() + "." + "png";
				// CommonMethod.base64ToFile(modelAction, templateThumb, jpgName);
				JSONObject templateInfo = new JSONObject(template);
				// 数据项
				List<Map<String, Object>> templateParams = (List<Map<String, Object>>) templateInfo
						.get("templateParams");
				// 标签模板
				Map<String, Object> templatePage = (Map<String, Object>) templateInfo.get("templatePage");

				String pngPath = MCConstants.TAGTEMPLATEPTHOTO_PATH + jpgName;
				// 将字符串转换为byte数组
				byte[] decode = Base64.getDecoder()
						.decode(templateThumb.indexOf(";base64,") != -1
								? StringUtils.substring(templateThumb, templateThumb.indexOf(";base64,") + 8)
								: templateThumb);
				InputStream inStream = new ByteArrayInputStream(decode);
				StorageService storageService = ServiceFacade.getStorageService();
				String sampleMap = storageService.uploadPublicFile(pngPath, inStream, true);

				// 文件路径
				fileAddress += fileName;

				String md5File = DigestUtils.md5Hex(new ByteArrayInputStream(decode));
				bussTemplate.delTempInfo(templateId, DataUtils.getMapString(dataMap, "dataAuth"), context);

				Object labelHeight = templatePage.get("labelHeight");
				Object labelWidth = templatePage.get("labelWidth");
				LabelTemplate labelTemplate = new LabelTemplate();
				labelTemplate.setId(templateId);
				labelTemplate.setDataAuth(dataAuth);
				labelTemplate.setLabelLength(
						labelHeight == null ? new BigDecimal(0) : new BigDecimal(labelHeight.toString()));
				labelTemplate
						.setLabelWidth(labelWidth == null ? new BigDecimal(0) : new BigDecimal(labelWidth.toString()));
				labelTemplate.setLabelMd5(md5File);
				labelTemplate.setLabelName(strFileName);
				labelTemplate.setLabelType(labelType);
				labelTemplate.setModelFile(fileAddress);
				labelTemplate.setModelFileS(realName);
				labelTemplate.setPrintNum(new BigDecimal(1));
				labelTemplate.setSampleMap(sampleMap);
				labelTemplate.setSampleMapS(strFileName + ".jpg");
				labelTemplate.setSizeUnit("1");
				labelTemplate.setStatus("mm");
				labelTemplate.setCreateUser(DataUtils.getMapString(dataMap, "userId"));
				labelTemplate.setCreateTime(new Date());
				context.getDaoSupport().insert(labelTemplate);
				LabelDataItems labelDataItems = new LabelDataItems();
				labelDataItems.setDataAuth(dataAuth);
				labelDataItems.setAllowDisplay("Y");
				labelDataItems.setAllowEdit("Y");
				labelDataItems.setPictureFlag("N");
				labelDataItems.setTemplateId(templateId);
				labelDataItems.setCreateTime(new Date());
				labelDataItems.setCreateUser(DataUtils.getMapString(dataMap, "userId"));
				int count = 1;
				for (Map<String, Object> temLsMap : templateParams) {
					labelDataItems.setId(IdKit.fastSimpleUUID());
					labelDataItems.setDataItemsAlias("F" + count);
					labelDataItems.setDataItemsName(temLsMap.get("name").toString());
					// labelDataItems.setTestData(temLsMap.get("value").toString());
					context.getDaoSupport().insert(labelDataItems);
					count++;
				}
			}
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			if (!Objects.isNull(transactionManager)) {
				transactionManager.rollback(transactionStatus);
			}
			e.printStackTrace();
			log.error(e);
			return (T)Result.fail("修改失败，失败原因为：" + e.getMessage());
		}

		return (T)Result.success("修改成功");

	}
}