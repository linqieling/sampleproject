package moredev.common.enums;

/**
* 物料单位
*
* @author 林茄玲
* 2025-08-20
*/
public enum ItemUnitEnum {

   /**
    * 米
    */
   ITEM_UNIT_M( "m", "米"),
   /**
    * 千克
    */
   ITEM_UNIT_KG( "kg", "千克"),
   /**
    * 升
    */
   ITEM_UNIT_L( "L", "升"),
   /**
    * Pcs
    */
   ITEM_UNIT_PCS( "Pcs", "Pcs"),
   /**
    * 栋
    */
   ITEM_UNIT_DONG( "dong", "栋"),
   /**
    * 台
    */
   ITEM_UNIT_TAI( "tai", "台"),
   /**
    * 套
    */
   ITEM_UNIT_TAO( "tao", "套"),
   /**
    * 辆
    */
   ITEM_UNIT_LIANG( "liang", "辆"),
   /**
    * 秒
    */
   ITEM_UNIT_SECOND( "second", "秒"),
   /**
    * 幢
    */
   ITEM_UNIT_001( "001", "幢"),
   /**
    * 个
    */
   ITEM_UNIT_002( "002", "个"),
   /**
    * 根
    */
   ITEM_UNIT_003( "003", "根"),
   /**
    * 卷
    */
   ITEM_UNIT_004( "004", "卷"),
   /**
    * 克
    */
   ITEM_UNIT_005( "005", "克"),
   /**
    * 毫升
    */
   ITEM_UNIT_006( "006", "毫升"),
   /**
    * Pcs
    */
   ITEM_UNIT_007( "007", "Pcs"),
   /**
    * 千克
    */
   ITEM_UNIT_008( "008", "千克"),
   /**
    * 米
    */
   ITEM_UNIT_009( "009", "米"),
   /**
    * 台
    */
   ITEM_UNIT_010( "010", "台"),
   /**
    * 套
    */
   ITEM_UNIT_011( "011", "套1"),
   /**
    * 项
    */
   ITEM_UNIT_012( "012", "项"),
   /**
    * 条
    */
   ITEM_UNIT_013( "013", "条"),
   /**
    * 只
    */
   ITEM_UNIT_014( "014", "只"),
   /**
    * 瓶
    */
   ITEM_UNIT_015( "015", "瓶"),
   /**
    * 粒
    */
   ITEM_UNIT_016( "016", "粒"),
   /**
    * 箱
    */
   ITEM_UNIT_017( "017", "箱"),
   /**
    * 双
    */
   ITEM_UNIT_018( "018", "双"),
   /**
    * 次
    */
   ITEM_UNIT_019( "019", "次"),
   /**
    * 份
    */
   ITEM_UNIT_020( "020", "份"),
   /**
    * 包
    */
   ITEM_UNIT_021( "021", "包"),
   /**
    * 盒
    */
   ITEM_UNIT_022( "022", "盒"),
   /**
    * 罐
    */
   ITEM_UNIT_023( "023", "罐"),
   /**
    * 套
    */
   ITEM_UNIT_024( "024", "套2"),
   /**
    * 件
    */
   ITEM_UNIT_025( "025", "件"),
   /**
    * 人
    */
   ITEM_UNIT_026( "026", "人"),
   /**
    * 月
    */
   ITEM_UNIT_027( "027", "月"),
   /**
    * 季度
    */
   ITEM_UNIT_028( "028", "季度"),
   /**
    * 年
    */
   ITEM_UNIT_029( "029", "年"),
   /**
    * 把
    */
   ITEM_UNIT_030( "030", "把"),
   /**
    * 片
    */
   ITEM_UNIT_031( "031", "片"),
   /**
    * 桶
    */
   ITEM_UNIT_032( "032", "桶"),
   /**
    * 张
    */
   ITEM_UNIT_033( "033", "张"),
   /**
    * 支
    */
   ITEM_UNIT_034( "034", "支"),
   /**
    * 排
    */
   ITEM_UNIT_035( "035", "排"),
   /**
    * 本
    */
   ITEM_UNIT_036( "036", "本"),
   /**
    * 提
    */
   ITEM_UNIT_037( "037", "提"),
   /**
    * 组
    */
   ITEM_UNIT_038( "038", "组"),
   /**
    * 间
    */
   ITEM_UNIT_040( "040", "间"),
   /**
    * 天
    */
   ITEM_UNIT_041( "041", "天"),
   /**
    * 块
    */
   ITEM_UNIT_042( "042", "块"),
   /**
    * 方
    */
   ITEM_UNIT_044( "044", "方"),
   /**
    * 平方米
    */
   ITEM_UNIT_045( "045", "平方米"),
   /**
    * 副
    */
   ITEM_UNIT_046( "046", "副"),
   /**
    * 批
    */
   ITEM_UNIT_048( "048", "批");


    private String code;

    private String value;

    ItemUnitEnum (String code,String value) {
        this.code = code;
        this.value = value;
    }

    public String getCode(){ return code; }

    public String getValue(){ return value; }
}
