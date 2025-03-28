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

    static {
        NAME_ID_MAP.put(C, 1);
        NAME_ID_MAP.put(C_WITH_O2, 2);
        NAME_ID_MAP.put(CPP, 3);
        NAME_ID_MAP.put(CPP_WITH_O2, 4);
        NAME_ID_MAP.put(CPP_17, 5);
        NAME_ID_MAP.put(CPP_17_WITH_O2, 6);
        NAME_ID_MAP.put(JAVA, 9);
        NAME_ID_MAP.put(PYTHON3, 10);
    }
}
