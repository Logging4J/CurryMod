package dev.logging4j.currymod.util;

import lombok.experimental.UtilityClass;

import java.util.concurrent.ThreadLocalRandom;

@UtilityClass
public class MathUtils {

    public int random(int min, int max) {
        return ThreadLocalRandom.current().nextInt(min, max);
    }
}
