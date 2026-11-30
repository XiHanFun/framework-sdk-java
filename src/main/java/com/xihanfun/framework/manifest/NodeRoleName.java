package com.xihanfun.framework.manifest;

import java.util.regex.Pattern;

/**
 * 节点角色名的文法（RFC-0002「节点角色」，ADR-0370）：小写字母开头，其余是小写字母、数字与连字符，不超过 {@value #MAX_LENGTH} 个字符。
 *
 * <p>清单的 {@code nodeRoles} 与宿主的节点配置 {@code XiHan:Hosting:Roles} 用同一个文法，与 .NET 的 {@code NodeRoleName} 相同。
 */
public final class NodeRoleName {
    /** 角色名的最大长度（字符数）。 */
    public static final int MAX_LENGTH = 64;

    /** 角色名文法。 */
    private static final Pattern PATTERN = Pattern.compile("^[a-z][a-z0-9-]*$");

    private NodeRoleName() {
    }

    /**
     * 判断节点角色名是否合文法。
     *
     * @param role 待判断的文本；{@code null} 视为不合法
     * @return 合法时为真
     */
    public static boolean isValid(String role) {
        return role != null && role.length() <= MAX_LENGTH && PATTERN.matcher(role).matches();
    }
}
