package com.uxplima.enchants.application.port;

import java.util.UUID;

public interface LimitPermissions {

    int grantedLimit(UUID player);

    String node(UUID player);
}
