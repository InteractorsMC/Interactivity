package org.clwn.interactivity.core.client.event.lifecycle;

import net.minecraft.client.Minecraft;
import org.clwn.interactivity.core.event.internal.Event;

public class ClientTickEvents {
    public static final Event<ClientTickEvent> END = new Event<>();

    public record ClientTickEvent(Minecraft minecraft) {
    }
}
