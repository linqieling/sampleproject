package moredev.productionctrl.technology.materialconfiguration.qo;

import com.alibaba.fastjson.JSONArray;
import org.springframework.web.multipart.MultipartFile;

public class MaterialProQo {
    private MultipartFile multipartFile;
    private String deviceType;
    private String modelCode;
    private JSONArray device;

    public MaterialProQo() {
    }

    public MaterialProQo(MultipartFile multipartFile, String deviceType, String modelCode, JSONArray device) {
        this.multipartFile = multipartFile;
        this.deviceType = deviceType;
        this.modelCode = modelCode;
        this.device = device;
    }

    public MultipartFile getMultipartFile() {
        return multipartFile; 
    } 

    public void setMultipartFile(MultipartFile multipartFile) {
        this.multipartFile = multipartFile;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getModelCode() {
        return modelCode;
    }

    public void setModelCode(String modelCode) {
        this.modelCode = modelCode;
    }

    public JSONArray getDevice() {
        return device;
    }

    public void setDevice(JSONArray device) {
        this.device = device;
    }
}
