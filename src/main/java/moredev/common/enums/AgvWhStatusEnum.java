package moredev.common.enums;

/**
* AGV库位状态
*
* @author nyj
* 2023-06-15
*/
public enum AgvWhStatusEnum {

   AGV_WH_STATUS_0( "0", "空闲"),
   AGV_WH_STATUS_1( "1", "占用");


    private String code;

    private String value;

    AgvWhStatusEnum (String code,String value) {
        this.code = code;
        this.value = value;
    }

    public String getCode(){ return code; }

    public String getValue(){ return value; }
}
