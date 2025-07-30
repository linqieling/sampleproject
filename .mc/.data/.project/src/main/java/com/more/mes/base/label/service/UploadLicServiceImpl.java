
package com.more.mes.base.label.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.more.buss.db.templateconfiguration.LabelTemplateKey;
import com.more.fw.api.buss.service.FuncService;
import com.more.fw.api.buss.view.ModelRequestContext;
import com.more.fw.api.orm.tx.JdbcTransactionDefinition;
import com.more.fw.api.orm.tx.JdbcTransactionManager;
import com.more.fw.api.orm.tx.JdbcTransactionStatus;
import com.more.fw.api.orm.tx.PropagationBehavior;
import com.more.fw.common.tools.IdKit;
import com.more.fw.sdk.ServiceFacade;
import com.more.mes.base.label.dao.BussTemplateDao;
import com.more.mes.common.utils.constants.MCConstants;
import com.more.mes.common.utils.tools.DataUtils;

/**
 * @Title 标签模板管理--上传认证
 * @Description 上传认证
 * @ClassName UploadLicServiceImpl
 * @Author yuqian
 * @Copyright: Copyright 2011-2023 morewis
 * @ChangeLog: 2022-10-25 yuqian 创建类
 */
public class UploadLicServiceImpl implements FuncService {
	private final Log log = LogFactory.getLog(this.getClass());

	@Override
	public <T> T exeFunc(ModelRequestContext context) {
		BufferedReader br = null;
		JdbcTransactionManager transactionManager = null;
		JdbcTransactionStatus transactionStatus = null;
		InputStream in = null;
		InputStreamReader re = null;
		try {
			HttpServletRequestWrapper request = (HttpServletRequestWrapper)context.getRequest();
			MultipartFile file = ((MultipartHttpServletRequest) request.getRequest()).getFile("file");
			if(file == null) {
				return DataUtils.fail("文件不能为空");
			} 
			if (!file.getOriginalFilename().equals(MCConstants.PRINTER_LIC_NAME)) {
				return DataUtils.fail("认证文件名称不匹配");
			}
			// 获取jsp 的key 值
			in = file.getInputStream();
			re = new InputStreamReader(in);
			String keyTxt = "";
			br = new BufferedReader(re);
			String lineTxt = null;
			while ((lineTxt = br.readLine()) != null) {
				if (lineTxt.contains("key")) {
					String[] keyArr = lineTxt.split(":");
					keyTxt = keyArr[1] + ":" + keyArr[2];
					keyTxt = keyTxt.replaceAll("\"", "").replaceAll(",", "").trim();
				}
			}
			// FileHelper.writeUpFileToFile(licPath, MCConstants.PRINTER_LIC_NAME,
			// modelAction.getUpFile());
			JdbcTransactionDefinition transactionDefinition = ServiceFacade.getTransactionSupport()
					.getTransactionDefinition();
			transactionDefinition.setPropagationBehavior(PropagationBehavior.REQUIRES_NEW);
			transactionManager = ServiceFacade.getTransactionSupport().getTransactionManager();
			transactionStatus = transactionManager.getTransaction(transactionDefinition);
			LabelTemplateKey mlTemplateKey = new LabelTemplateKey();
			mlTemplateKey.setLicKey(keyTxt);
			BussTemplateDao bussTemplate = new BussTemplateDao();
			Map<String, Object> infoMap = bussTemplate.checkTemplateKey(context);
			if (null != infoMap && !infoMap.isEmpty()) {
				mlTemplateKey.setEditTime(new Date());
				mlTemplateKey.setEditUser(context.getUserPrincipal().getUserId());
				mlTemplateKey.setId(infoMap.get("id") + "");
				int num = bussTemplate.editTemplateKey(mlTemplateKey, context);
				if (num != 1) {
					throw new Exception("操作失败");
				}
			} else {
				mlTemplateKey.setCreateTime(new Date());
				mlTemplateKey.setCreateUser(context.getUserPrincipal().getUserId());
				mlTemplateKey.setId(IdKit.fastSimpleUUID());
				context.getDaoSupport().insert(mlTemplateKey);
			}
			transactionManager.commit(transactionStatus);
		} catch (Exception e) {
			e.printStackTrace();
			log.error(e);
			if (!Objects.isNull(transactionManager)) {
				transactionManager.rollback(transactionStatus);
			}
			return DataUtils.fail("上传认证失败" + e.getMessage());
		} finally {
			// 关闭数据流
			if (br != null) {
				try {
					br.close();

				} catch (IOException e) {
					e.printStackTrace();

				}
			}
			if (in != null) {
				try {
					in.close();

				} catch (IOException e) {
					e.printStackTrace();

				}
			}
			if (re != null) {
				try {
					re.close();

				} catch (IOException e) {
					e.printStackTrace();

				}
			}
		}
		return DataUtils.success("上传认证成功");
	}
}
