package com.slimer37.superbeacons.api;

import java.lang.reflect.InvocationTargetException;

public class SuperBeaconsAPI {

    public static final String MOD_ID = "superbeacons";

    private static final InternalMethods __internalMethods;

    static {
        try {
            __internalMethods = (InternalMethods) Class.forName("com.slimer37.superbeacons.InternalMethodsImpl").getConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

}
