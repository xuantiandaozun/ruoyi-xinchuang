package com.xc.admin.system.log.aspect;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.xc.admin.system.log.domain.LogProperties;

@Component
public class OperLogPayload {

    private static final Set<String> SENSITIVE_KEYS = Set.of(
            "password", "oldpassword", "newpassword", "confirmpassword", "pwd", "secret",
            "token", "apikey", "accesskey", "appsecret", "appkey");

    private final ObjectMapper objectMapper;
    private final LogProperties logProperties;

    public OperLogPayload(ObjectMapper objectMapper, LogProperties logProperties) {
        this.objectMapper = objectMapper;
        this.logProperties = logProperties;
    }

    public String request(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] names = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return "";
        }
        Map<String, Object> body = new LinkedHashMap<>();
        for (int i = 0; i < args.length; i++) {
            Object arg = args[i];
            if (skip(arg)) {
                continue;
            }
            String name = names != null && i < names.length && names[i] != null ? names[i] : "arg" + i;
            body.put(name, arg);
        }
        if (body.isEmpty()) {
            return "";
        }
        Object value = body.size() == 1 ? body.values().iterator().next() : body;
        return write(value);
    }

    public String response(Object result) {
        if (result == null) {
            return "";
        }
        return write(result);
    }

    private String write(Object value) {
        try {
            JsonNode node = objectMapper.valueToTree(value);
            mask(node);
            String json = objectMapper.writeValueAsString(node);
            return cap(json);
        } catch (Exception e) {
            return cap(String.valueOf(value));
        }
    }

    private String cap(String json) {
        if (json == null) {
            return "";
        }
        int max = logProperties.getMaxBodyChars();
        if (max <= 0 || json.length() <= max) {
            return json;
        }
        return json.substring(0, max) + "\n...[已截断，原长度 " + json.length() + "]";
    }

    private void mask(JsonNode node) {
        if (node == null) {
            return;
        }
        if (node.isObject()) {
            ObjectNode object = (ObjectNode) node;
            List<String> names = new ArrayList<>();
            object.fieldNames().forEachRemaining(names::add);
            for (String name : names) {
                if (sensitive(name)) {
                    object.put(name, "******");
                } else {
                    mask(object.get(name));
                }
            }
            maskConfigValue(object);
            return;
        }
        if (node.isArray()) {
            ArrayNode array = (ArrayNode) node;
            for (JsonNode item : array) {
                mask(item);
            }
        }
    }

    private static boolean sensitive(String name) {
        if (name == null || name.isEmpty()) {
            return false;
        }
        String key = name.toLowerCase(Locale.ROOT);
        return SENSITIVE_KEYS.contains(key) || key.endsWith("password");
    }

    private static void maskConfigValue(ObjectNode object) {
        JsonNode keyNode = object.get("configKey");
        if (keyNode == null || !keyNode.isTextual() || !object.has("configValue")) {
            return;
        }
        String configKey = keyNode.asText("").toLowerCase(Locale.ROOT);
        if (configKey.contains("password")
                || configKey.contains("secret")
                || configKey.contains("token")
                || configKey.contains("apikey")
                || configKey.contains("accesskey")
                || configKey.contains("appkey")) {
            object.put("configValue", "******");
        }
    }

    private static boolean skip(Object arg) {
        if (arg == null) {
            return true;
        }
        if (arg instanceof MultipartFile || arg instanceof MultipartFile[]) {
            return true;
        }
        String type = arg.getClass().getName();
        return type.startsWith("javax.servlet.")
                || type.startsWith("jakarta.servlet.")
                || type.contains("MultipartHttpServletRequest")
                || type.contains("BindingResult");
    }
}
