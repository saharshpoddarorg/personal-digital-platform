package io.github.saharshpoddarorg.personaldigitalplatform.storage.study;

import java.io.IOException;
import java.nio.file.Path;

@FunctionalInterface
public interface TemporaryFileCleanup
{

    public void delete(Path file) throws IOException;
}
