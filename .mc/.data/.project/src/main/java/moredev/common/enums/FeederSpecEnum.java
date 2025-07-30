package moredev.common.enums;

/**
 * FEEDER规格
 *
 * @author lj
 * 2024-07-19
 */
public enum FeederSpecEnum {
    SPEC_ONE("1", "8mm双通道"),
    SPEC_TWO("2", "12"),
    SPEC_THREE("3", "6");

    private String code;

    private String value;

    FeederSpecEnum(String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public String getCode() {
        return code;
    }

    public static FeederSpecEnum getByCode(String code) {
        for (FeederSpecEnum mrbAddTypeEnum : values()) {
            if (mrbAddTypeEnum.getCode().equals(code)) {
                return mrbAddTypeEnum;
            }
        }
        return null;
    }

    public static String getCodeByValue(String value) {
        for (FeederSpecEnum mrbAddTypeEnum : values()) {
            if (mrbAddTypeEnum.getValue().equals(value)) {
                return mrbAddTypeEnum.getCode();
            }
        }
        return null;
    }
}
