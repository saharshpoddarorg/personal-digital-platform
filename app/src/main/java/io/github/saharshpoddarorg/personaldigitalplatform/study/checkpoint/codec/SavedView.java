package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

import io.github.saharshpoddarorg.personaldigitalplatform.recap.request.RecapRequest;
import org.jetbrains.annotations.NotNull;

import java.util.HexFormat;

public record SavedView(@NotNull RecapRequest request, @NotNull String version)
{

    public SavedView(@NotNull RecapRequest request, byte @NotNull [] digest)
    {
        this(request, HexFormat.of().formatHex(digest));
    }

    public boolean matches(byte @NotNull [] digest)
    {
        return version.equals(HexFormat.of().formatHex(digest));
    }
}
