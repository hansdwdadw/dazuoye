package com.library.util;

/**
 * 字符串工具类
 */
public class StringUtil {
    
    /**
     * 判断字符串是否为空
     * @param str 待判断的字符串
     * @return true表示为空，false表示不为空
     */
    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
    
    /**
     * 判断字符串是否不为空
     * @param str 待判断的字符串
     * @return true表示不为空，false表示为空
     */
    public static boolean isNotEmpty(String str) {
        return !isEmpty(str);
    }
    
    /**
     * 去除字符串两端空白，如果为null则返回空字符串
     * @param str 待处理的字符串
     * @return 处理后的字符串
     */
    public static String trim(String str) {
        return str == null ? "" : str.trim();
    }
}

