package io.github.saharshpoddarorg.personaldigitalplatform.storage.study;

import java.io.IOException;
import java.nio.file.Path;

@FunctionalInterface
public interface TemporaryFileCleanup
{

    void delete(Path file) throws IOException;
}
