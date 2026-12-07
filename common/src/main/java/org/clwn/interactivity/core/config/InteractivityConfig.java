/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.core.config;

import eu.midnightdust.lib.config.MidnightConfig;

public class InteractivityConfig extends MidnightConfig {
    public static final String PHYSICS = "physics";
    public static final String TERRAIN = "terrain";
    public static final String NETWORK = "network";
    public static final String RENDER = "render";
    public static final String DEV = "dev";

    public static final int AVAILABLE_CORES = Runtime.getRuntime().availableProcessors();

    @Entry(category = PHYSICS)
    public static boolean isClientSidePredictionEnabled = true;

    @Entry(category = PHYSICS)
    public static boolean integratedPhysicsWorld = true;

    @Entry(
            category = PHYSICS,
            min = 20,
            max = 240,
            isSlider = true
    )
    public static int physicsTickRate = 90;

    @Entry(
            category = PHYSICS,
            min = 1,
            max = 128,
            isSlider = true
    )
    public static int maxCoresAmount = AVAILABLE_CORES;

    @Entry(category = TERRAIN)
    public static boolean terrainGenerationEnabled = true;

    @Entry(category = TERRAIN)
    public static boolean terrainPauseOnBlockUpdates = false;

    @Comment(category = NETWORK)
    public static Comment networkTransportComment;

    @Entry(
            category = NETWORK,
            min = -1,
            max = 5000,
            isSlider = true
    )
    public static int localTransport = 5000;

    @Entry(
            category = NETWORK,
            min = -1,
            max = 5000,
            isSlider = true
    )
    public static int udpTransport = 2000;

    @Entry(
            category = NETWORK,
            min = -1,
            max = 5000,
            isSlider = true
    )
    public static int tcpTransport = 0;

    @Entry(
            category = NETWORK,
            min = -1,
            max = 65535
    )
    public static int udpPort = -1;

    public enum RenderSamplerType {
        /**
         * Shows the body between the two newest known states. Never overshoots, but is always slightly behind.
         */
        INTERPOLATION,

        /**
         * Like interpolation, but continues the movement with the last known velocity when no newer state has arrived.
         */
        EXTRAPOLATION
    }

    @Entry(category = RENDER)
    public static RenderSamplerType renderSampler = RenderSamplerType.EXTRAPOLATION;

    @Entry(
            category = RENDER,
            min = 0,
            max = 10
    )
    public static double interpolationDelayTicks = 0.5;

    @Entry(
            category = RENDER,
            min = 0,
            max = 1000,
            isSlider = true
    )
    public static int maxExtrapolationMs = 250;

    @Entry(
            category = RENDER,
            min = 0,
            max = 2
    )
    public static double cullingInflation = 0.25;

    @Entry(category = DEV)
    public static boolean uselessDevOption = false;

    @Entry(category = DEV)
    public static boolean devGroundPlane = false;
}
