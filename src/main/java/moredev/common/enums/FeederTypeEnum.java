package moredev.common.enums;

/**
 * FEEDER类型
 *
 * @author lj
 * 2024-07-19
 */
public enum FeederTypeEnum {
    SPEC_ONE("1", "单通道"),
    SPEC_TWO("2", "双通道"),
    SPEC_THREE("3", "三通道");

    private String code;

    private String value;

    FeederTypeEnum(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public String getCode() {
        return code;
    }

    public static FeederTypeEnum getByCode(String code) {
        for (FeederTypeEnum mrbAddTypeEnum : values()) {
            if (mrbAddTypeEnum.getCode().equals(code)) {
                return mrbAddTypeEnum;
            }
        }
        return null;
    }

    public static String getCodeByValue(String value) {
        for (FeederTypeEnum mrbAddTypeEnum : values()) {
            if (mrbAddTypeEnum.getValue().equals(value)) {
                return mrbAddTypeEnum.getCode();
            }
        }
        return null;
    }
}
