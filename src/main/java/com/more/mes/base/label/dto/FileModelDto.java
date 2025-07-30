package com.more.mes.base.label.dto;

/**
 * @author yuqian
 * @version 
 * @Title 产品封装文件对象
 * @description 产品封装文件对象
 * @ClassName FileModel
 * @Copyright: Copyright (c) 2022
 * @Company: morelean
 * @see FileModel
 * @since 2022年3月31日
 */
public class FileModelDto {
    //文件原始名
    String fileName;
    //文件保存名
    String fileSaveName;
    //文件保存路径
    String savePath;
    //文件完整路径+文件名
    String fullFilePath;
    //控件name
    String fieldName;
    //控件name
    String pureFieldName;
    //文件字节流
    byte[] data;

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileSaveName() {
        return fileSaveName;
    }

    public void setFileSaveName(String fileSaveName) {
        this.fileSaveName = fileSaveName;
    }

    public String getSavePath() {
        return savePath;
    }

    public void setSavePath(String savePath) {
        this.savePath = savePath;
    }

    public String getFullFilePath() {
        return fullFilePath;
    }

    public void setFullFilePath(String fullFilePath) {
        this.fullFilePath = fullFilePath;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }
    

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }
    
    public String getPureFieldName() {
        return pureFieldName;
    }

    public void setPureFieldName(String pureFieldName) {
        this.pureFieldName = pureFieldName;
    }
}
