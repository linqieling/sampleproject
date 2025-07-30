package moredev.common.enums;

/**
* 设备类型
*
* @author gyh
* 2023-10-08
*/
public enum DeviceTypeEnum {

   DEVICE_TYPE_22( "22", "工具磨床(R磨床)"),
   DEVICE_TYPE_23( "23", "钻头修磨机床"),
   DEVICE_TYPE_3( "3", "印刷机"),
   DEVICE_TYPE_21( "21", "万能工具磨"),
   DEVICE_TYPE_24( "24", "最终超声波清洗机(带磷化)"),
   DEVICE_TYPE_25( "25", "超声波磷化清洗机"),
   DEVICE_TYPE_26( "26", "气缸座高压清洗机"),
   DEVICE_TYPE_27( "27", "气缸座MAS珩磨机"),
   DEVICE_TYPE_28( "28", "气缸座组合机床(粗)"),
   DEVICE_TYPE_29( "29", "气缸座组合机床(精)"),
   DEVICE_TYPE_30( "30", "螺杆式空压机"),
   DEVICE_TYPE_1( "1", "测试设备"),
   DEVICE_TYPE_2( "2", "贴片机"),
   DEVICE_TYPE_4( "4", "烘烤机"),
   DEVICE_TYPE_5( "5", "测试设备2"),
   DEVICE_TYPE_6( "6", "测试设备3"),
   DEVICE_TYPE_7( "7", "主机"),
   DEVICE_TYPE_8( "8", "电气设备"),
   DEVICE_TYPE_9( "9", "小刀"),
   DEVICE_TYPE_12( "12", "GB"),
   DEVICE_TYPE_11( "11", "键盘"),
   DEVICE_TYPE_10( "10", "泡泡玛特"),
   DEVICE_TYPE_13( "13", "太阳伞"),
   DEVICE_TYPE_14( "14", "太阳伞1"),
   DEVICE_TYPE_15( "15", "太阳伞2"),
   DEVICE_TYPE_16( "16", "UU"),
   DEVICE_TYPE_17( "17", "UC"),
   DEVICE_TYPE_18( "18", "UK"),
   DEVICE_TYPE_19( "19", "UQ"),
   DEVICE_TYPE_20( "20", "PPP");


    private String code;

    private String value;

    DeviceTypeEnum (String code,String value) {
        this.code = code;
        this.value = value;
    }

    public String getCode(){ return code; }

    public String getValue(){ return value; }
}
