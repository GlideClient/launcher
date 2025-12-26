package com.glideclient.launcher.util;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

public class Json {
    private static final ObjectMapper MAPPER = JsonMapper.builder()
            .build();

    public static ObjectMapper getMapper() {
        return MAPPER;
    }
}
