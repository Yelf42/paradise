package com.yelf42.paradise.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TooltipUtil {

    public static List<Component> splitLines(Component component) {
        List<MutableComponent> lines = new ArrayList<>();
        lines.add(Component.empty());

        component.visit((style, text) -> {
            String[] parts = text.split("\n", -1);

            for (int i = 0; i < parts.length; i++) {
                if (!parts[i].isEmpty()) {
                    lines.getLast().append(
                            Component.literal(parts[i]).setStyle(style)
                    );
                }

                if (i < parts.length - 1) {
                    lines.add(Component.empty());
                }
            }

            return Optional.empty();
        }, Style.EMPTY);

        return List.copyOf(lines);
    }

}
