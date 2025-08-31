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
    String CPP_20 = "C++ 20";
    String CPP_20_WITH_O2 = "C++ 20 With O2";
    String JAVA = "Java";
    String PYTHON3 = "Python3";
    // HDU语言常量
    String HDU_GCC = "GCC";
    String HDU_GPP = "G++";
    String HDU_CPP = "C++";
    String HDU_C = "C";
    String HDU_PASCAL = "Pascal";
    String HDU_JAVA = "Java";
    String HDU_CSHARP = "C#";
    // POJ语言常量
    String POJ_GCC = "GCC";
    String POJ_GPP = "G++";
    String POJ_CPP = "C++";
    String POJ_C = "C";
    String POJ_PASCAL = "Pascal";
    String POJ_JAVA = "Java";
    String POJ_FORTRAN = "Fortran";

    static List<String> getAllLanguages() {
        return Arrays.asList(C, C_WITH_O2, CPP, CPP_WITH_O2, CPP_17, CPP_17_WITH_O2,CPP_20,CPP_20_WITH_O2, JAVA, PYTHON3,
                HDU_GCC, HDU_GPP, HDU_CPP, HDU_C, HDU_PASCAL, HDU_JAVA, HDU_CSHARP);
    }
    static List<String> getLocalLanguages() {
        return Arrays.asList(C, C_WITH_O2, CPP, CPP_WITH_O2, CPP_17, CPP_17_WITH_O2,CPP_20,CPP_20_WITH_O2, JAVA, PYTHON3);
    }
    static List<String> getHduLanguages() {
        return Arrays.asList(HDU_GCC, HDU_GPP, HDU_CPP, HDU_C, HDU_PASCAL, HDU_JAVA, HDU_CSHARP);
    }
    static List<String> getPojLanguages() {
        return Arrays.asList(POJ_C, POJ_GCC, POJ_GPP, POJ_CPP, POJ_PASCAL, POJ_JAVA, POJ_FORTRAN);
    }
}
