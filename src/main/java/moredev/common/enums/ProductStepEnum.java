package moredev.common.enums;

/**
* 生产阶别
*
* @author 罗浩亮
* 2025-08-06
*/
public enum ProductStepEnum {

   /**
    * 生产通用
    */
   PRODUCT_STEP_5( "5", "生产通用"),
   /**
    * SMT
    */
   //PRODUCT_STEP_1( "1", "SMT"),
   /**
    * 组装
    */
   PRODUCT_STEP_3( "3", "组装"),
   /**
    * DIP
    */
   //PRODUCT_STEP_2( "2", "DIP"),
   /**
    * 包装
    */
   PRODUCT_STEP_4( "4", "包装");


    private String code;

    private String value;

    ProductStepEnum (String code,String value) {
        this.code = code;
        this.value = value;
    }

    public String getCode(){ return code; }

    public String getValue(){ return value; }
}
