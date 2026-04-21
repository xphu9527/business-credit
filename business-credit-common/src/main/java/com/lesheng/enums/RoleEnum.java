package com.lesheng.enums;

/**
 * 系统角色枚举类
 *
 * @author xphu
 */
public enum RoleEnum {
    /**
     * 管理员 - 可以看见所有菜单，操作所有功能
     */
    ADMIN("ADMIN", "管理员"),
    /**
     * 操作员 - 可以操作其他人的礼品卡信息，无法看到用户以及角色管理菜单
     */
    OPERATOR("OPERATOR", "操作员"),
    /**
     * 普通用户 - 只能看见礼品卡菜单，并且只能查看自己名下的礼品卡信息
     */
    USER("USER", "普通用户");

    RoleEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    private final String code;
    private final String desc;

    public String code() {
        return code;
    }

    public String description() {
        return desc;
    }

    public static RoleEnum fromCode(String code) {
        for (RoleEnum role : values()) {
            if (role.code.equals(code)) {
                return role;
            }
        }
        return null;
    }

    public static boolean isAdmin(String code) {
        return ADMIN.code.equals(code);
    }

    public static boolean isOperator(String code) {
        return OPERATOR.code.equals(code);
    }

    public static boolean isUser(String code) {
        return USER.code.equals(code);
    }

    public static boolean isAdminOrOperator(String code) {
        return ADMIN.code.equals(code) || OPERATOR.code.equals(code);
    }
}