package com.uxplima.enchants.domain.effect;

import java.util.List;
import java.util.Objects;

public sealed interface Argument {

    record Numeric(com.uxplima.enchants.domain.Modifier value) implements Argument {
        public Numeric {
            Objects.requireNonNull(value, "value");
        }
    }

    record Text(String value) implements Argument {
        public Text {
            Objects.requireNonNull(value, "value");
        }
    }

    record Words(List<String> values) implements Argument {
        public Words {
            Objects.requireNonNull(values, "values");
            values = List.copyOf(values);
        }
    }
}
