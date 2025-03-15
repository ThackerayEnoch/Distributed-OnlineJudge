package com.doj.constant;

import java.util.Arrays;
import java.util.List;

/**
 * @author ThackerayEnoch
 */
public interface LanguageConstants {
    String C = "C";
    String C_WITH_O2 = "C With O2";
    String CPP = "C++";
    String CPP_WITH_O2 = "C++ With O2";
    String CPP_17 = "C++ 17";
    String CPP_17_WITH_O2 = "C++ 17 With O2";
    String JAVA = "Java";
    String PYTHON3 = "Python3";

    static List<String> getAllLanguages() {
        return Arrays.asList(C, C_WITH_O2, CPP, CPP_WITH_O2, CPP_17, CPP_17_WITH_O2, JAVA, PYTHON3);
    }
}
