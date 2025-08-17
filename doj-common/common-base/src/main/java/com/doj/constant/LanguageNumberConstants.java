package com.doj.constant;

import java.util.HashMap;
import java.util.Map;

import static com.doj.constant.LanguageConstants.*;

/**
 * 描述
 *
 * @author ThackerayEnoch
 * @since 2025/3/27 20:33
 */
public class LanguageNumberConstants {
    public static Map<String, Integer> NAME_ID_MAP = new HashMap<>();
    public static Map<String, Integer> REMOTE_NAME_ID_MAP = new HashMap<>();

    static {
        NAME_ID_MAP.put(C, 1);
        NAME_ID_MAP.put(C_WITH_O2, 2);
        NAME_ID_MAP.put(CPP, 3);
        NAME_ID_MAP.put(CPP_WITH_O2, 4);
        NAME_ID_MAP.put(CPP_17, 5);
        NAME_ID_MAP.put(CPP_17_WITH_O2, 6);
        NAME_ID_MAP.put(JAVA, 9);
        NAME_ID_MAP.put(PYTHON3, 10);
        REMOTE_NAME_ID_MAP.put(HDU_GCC, 19);
        REMOTE_NAME_ID_MAP.put(HDU_GPP, 20);
        REMOTE_NAME_ID_MAP.put(HDU_CPP, 21);
        REMOTE_NAME_ID_MAP.put(HDU_C, 22);
        REMOTE_NAME_ID_MAP.put(HDU_PASCAL, 23);
        REMOTE_NAME_ID_MAP.put(HDU_JAVA, 24);
        REMOTE_NAME_ID_MAP.put(HDU_CSHARP, 25);
    }
}
