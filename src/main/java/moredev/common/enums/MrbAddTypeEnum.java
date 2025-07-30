package moredev.common.enums;

/**
 * MRB新增方式
 *
 * @author 林逸轩
 * 2024-04-23
 */
public enum MrbAddTypeEnum {
    MRB_ADD_ABC_TYPE("物料ABC类", "物料ABC类"),
    MRB_ADD_ITEM_CODE("物料料号", "物料料号"),
    MRB_ADD_ITEM_GENRE("物料分组", "物料分组");

    private String code;

    private String value;

    MrbAddTypeEnum (String code, String value) {
        this.code = code;
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public String getCode() {
        return code;
    }

    public static MrbAddTypeEnum getByCode(String code) {
        for (MrbAddTypeEnum mrbAddTypeEnum : values()) {
            if (mrbAddTypeEnum.getCode().equals(code)) {
                return mrbAddTypeEnum;
            }
        }
        return null;
    }
}
