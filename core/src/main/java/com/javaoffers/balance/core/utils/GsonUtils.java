package com.javaoffers.balance.core.utils;

import com.google.gson.Gson;

public class GsonUtils {
    public static final Gson gson = new Gson();

    public static String toJson(Object obj) {
        return gson.toJson(obj);
    }
}