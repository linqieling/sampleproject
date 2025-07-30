package moredev.devicemanagementsystem.devicemanagement.devicelease.model.entity;


/**
 * 
 * @ClassName: FileInfoVO
 * @Description: 设备租借 新增文档管理  多个文件时的文件信息参数传递类
 * @author tianrui
 * @date 2023年1月5日
 *
 */
public class FileInfoVO {
	private String fileName;
	private String fifeUrl;
	private String fifeSize;
    private String fileId;
   
	public String getFileName() {
		return fileName;
	}
	public void setFileName(String fileName) {
		this.fileName = fileName;
	}
	public String getFifeUrl() {
		return fifeUrl;
	}
	public void setFifeUrl(String fifeUrl) {
		this.fifeUrl = fifeUrl;
	}
	public String getFifeSize() {
		return fifeSize;
	}
	public void setFifeSize(String fifeSize) {
		this.fifeSize = fifeSize;
	}
	public String getFileId() {
		return fileId;
	}
	public void setFileId(String fileId) {
		this.fileId = fileId;
	}
	
	
	
}
