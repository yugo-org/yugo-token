package com.yugo.token.util;

import com.yugo.token.model.TapDevice;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Component
public class DeviceHealthChecker {

    private static final Duration MAX_INACTIVITY = Duration.ofHours(24);

    public String checkDeviceHealth(TapDevice device) {
        if (!device.isActive()) {
            return "INACTIVE";
        }

//        if (device.getLastActive() == null ||
//                Duration.between(device.getLastActive(), Instant.now()).compareTo(MAX_INACTIVITY) > 0) {
//            return "UNRESPONSIVE";
//        }

        return "HEALTHY";
    }
}