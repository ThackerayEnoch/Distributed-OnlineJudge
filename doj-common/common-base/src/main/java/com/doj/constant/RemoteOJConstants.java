package com.doj.constant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * @author ThackerayEnoch
 **/
@Getter
@RequiredArgsConstructor
public enum RemoteOJConstants {
    HDU("HDU"),
    CODEFORCES("CF"),
    GYM("GYM"),
    POJ("POJ"),
    SPOJ("SPOJ"),
    ATCODER("AC");

    private final String name;
}
