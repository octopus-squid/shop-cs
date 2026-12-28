package com.microsoft.shop.cs.common;

/**
 * 敏感字段脱敏工具（VO 出库前统一处理，禁止实体直接返回）
 */
public final class SensitiveMask {

    private SensitiveMask() {
    }

    /** 姓名：张三 -> 张*，欧阳娜娜 -> 欧** */
    public static String name(String name) {
        if (name == null || name.isEmpty()) {
            return null;
        }
        int len = name.length();
        if (len == 1) {
            return "*";
        }
        return name.charAt(0) + repeat('*', len - 1);
    }

    /** 手机号：13800000001 -> 138****0001 */
    public static String phone(String phone) {
        if (phone == null || phone.length() < 7) {
            return phone;
        }
        int len = phone.length();
        int head = 3;
        int tail = 4;
        return phone.substring(0, head) + repeat('*', len - head - tail)
                + phone.substring(len - tail);
    }

    /** 邮箱：zhangsan@example.com -> z***@example.com */
    public static String email(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        int at = email.indexOf('@');
        if (at == 0) {
            return "***" + email.substring(at);
        }
        return email.charAt(0) + "***" + email.substring(at);
    }

    /** 地址：仅保留到区县级别的概括，隐藏详细门牌 */
    public static String address(String address) {
        if (address == null || address.isEmpty()) {
            return null;
        }
        int cut = -1;
        for (int i = 0; i < address.length(); i++) {
            char c = address.charAt(i);
            if (c == '省' || c == '市' || c == '区' || c == '县') {
                cut = i + 1;
            }
        }
        if (cut <= 0) {
            return address.length() <= 4 ? "***" : address.substring(0, 4) + "***";
        }
        return address.substring(0, cut) + "***";
    }

    private static String repeat(char c, int count) {
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
}
