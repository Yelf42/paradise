package com.yelf42.paradise.dimensions.settings;

import java.util.Optional;

public class ParadiseDimensionDefaults {

    public static ParadiseDimensionSettings day() {
        return new ParadiseDimensionSettings(
                new VisualSettings(
                        1.0f,
                        6000,
                        true,
                        new SkySettings(
                                SkyType.CLOUDY,
                                new Color4f(60/ 255.0f, 119/ 255.0f, 239/ 255.0f, 1.0f),
                                new Vec2f(0.0F, 1.0F),
                                Optional.empty(),
                                Optional.empty()
                        ),
                        Optional.empty(),
                        Optional.empty(),
                        TintSettings.DIGITAL_DEFAULT
                ),
                new GameplaySettings(true, true, true)
        );
    }

    public static ParadiseDimensionSettings night() {
        return new ParadiseDimensionSettings(
                new VisualSettings(
                        0.0f,
                        18000,
                        true,
                        new SkySettings(
                                SkyType.STARRY,
                                new Color4f(1.5f/ 255.0f, 3/ 255.0f, 6/ 255.0f, 1.0f),
                                new Vec2f(0.0F, 0.0F),
                                Optional.empty(),
                                Optional.empty()
                        ),
                        Optional.empty(),
                        Optional.empty(),
                        TintSettings.DIGITAL_DEFAULT
                ),
                new GameplaySettings(true, true, true)
        );
    }

    public static ParadiseDimensionSettings error() {
        return new ParadiseDimensionSettings(
                new VisualSettings(
                        1.0f,
                        12000,
                        false,
                        new SkySettings(
                                SkyType.ERROR,
                                new Color4f(255/ 255.0f, 0/ 255.0f, 0/ 255.0f, 1.0f),
                                new Vec2f(0.5F, 0.5F),
                                Optional.empty(),
                                Optional.empty()
                        ),
                        Optional.empty(), // TODO something interesting here?
                        Optional.empty(),
                        TintSettings.ERROR_DEFAULT
                ),
                new GameplaySettings(true, true, false)
        );
    }

}
