package moredev.productionctrl.technology.materialconfiguration.qo;

import javax.validation.constraints.NotEmpty;

public class AreaInfoAndVerifyDataQo {
    @NotEmpty(message = "线体id不能为空")
    private String areaId;
    
    private String isValid;
    
    private String cheskSn;

    public AreaInfoAndVerifyDataQo() {
    }

    public AreaInfoAndVerifyDataQo(String areaId, String isValid, String cheskSn) {
        this.areaId = areaId;
        this.isValid = isValid;
        this.cheskSn = cheskSn;
    }

    public String getAreaId() {
        return areaId;
    }

    public void setAreaId(String areaSn) {
        this.areaId = areaSn;
    }

    public String getIsValid() {
        return isValid;
    }

    public void setIsValid(String isValid) {
        this.isValid = isValid;
    }

    public String getCheskSn() {
        return cheskSn;
    }

    public void setCheskSn(String cheskSn) {
        this.cheskSn = cheskSn;
    }

}
