package com.more.mes.base.label.model.form;

import com.more.buss.db.templateconfiguration.LabelTemplate;

/**
 * 
 * @ClassName: LabelTemplateForm
 * @Description: 标签模板表单对象
 * @author wangxiang
 * @date 2023-05-17 11:23:16
 */
public class LabelTemplateForm extends LabelTemplate{
	
	/**
	 * 图片数据
	 */
	private String templateThumbBase64;
	
	/**
	 * 文件存放路径
	 */
	private String filePath;
	
	/**
	 * 文件id
	 */
	private String fileId;

	/**
	 * 文件名
	 */
	private String fileName;
	
	/**
	 * 文件地址
	 */
	private String fileUrl;
	
	/**
	 * 文件大小
	 */
	private String fileSize;

	public String getTemplateThumbBase64() {
		return templateThumbBase64;
	}

	public void setTemplateThumbBase64(String templateThumbBase64) {
		this.templateThumbBase64 = templateThumbBase64;
	}

	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public String getFileId() {
		return fileId;
	}

	public void setFileId(String fileId) {
		this.fileId = fileId;
	}

	public String getFileName() {
		return fileName;
	}

	public void setFileName(String fileName) {
		this.fileName = fileName;
	}

	public String getFileUrl() {
		return fileUrl;
	}

	public void setFileUrl(String fileUrl) {
		this.fileUrl = fileUrl;
	}

	public String getFileSize() {
		return fileSize;
	}

	public void setFileSize(String fileSize) {
		this.fileSize = fileSize;
	}
	
	
	
}
