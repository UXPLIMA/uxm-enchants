package com.uxplima.enchants.application.port;

import com.uxplima.enchants.domain.Catalogue;

@FunctionalInterface
public interface ContentSource {

    Catalogue catalogue();
}
