package com.smartcampus.application;

import java.util.HashMap;
import java.util.Map;

public class ResponseHelper {

    public static Map<String, Object> map(Object... keyValues) {
        Map<String, Object> m = new HashMap<>();
        for (int i = 0; i < keyValues.length - 1; i += 2) {
            m.put(keyValues[i].toString(), keyValues[i + 1]);
        }
        return m;
    }
}
