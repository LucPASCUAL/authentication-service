package com.lpa.authentication_service.utils;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

public class JsonUtils {

    private JsonUtils() {}

    public static boolean isBodyContainsKey(Map<String, Object> body, String key) {
        return body.containsKey(key);
    }

    public static <T> T convertBodyToObject(Map<String, Object> body, Class<T> classTargetted) {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.convertValue(body, classTargetted);
    }
}
