/*
 * Copyright (c) 2026 timtaran
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org.
 */
package org.clwn.interactivity.api.client.physics.render;

import org.clwn.interactivity.api.client.render.ExtractionContext;
import org.clwn.interactivity.api.client.render.RenderContext;
import org.clwn.interactivity.api.physics.body.Body;

public interface BodyRenderer<S> {
    S createState();

    /**
     * Extract data to state for further rendering.
     * @implSpec Take the pose from {@link ExtractionContext#getPose()} instead of the body getters
     */
    void extract(
            ExtractionContext context,
            Body body,
            S state
    );

    void submit(
            S state,
            RenderContext context
    );
}