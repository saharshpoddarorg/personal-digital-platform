package io.github.saharshpoddarorg.personaldigitalplatform.storage.study;

import org.jetbrains.annotations.NotNull;

import java.nio.file.FileAlreadyExistsException;

/** Only a collision at the final, exclusive link counts as a name conflict. */
public final class SaveAlreadyExists extends FileAlreadyExistsException
{
    private static final long serialVersionUID = 1L;

    public SaveAlreadyExists(@NotNull FileAlreadyExistsException cause)
    {
        super(cause.getFile(), cause.getOtherFile(), cause.getReason());
        initCause(cause);
    }
}
