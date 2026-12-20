package io.github.saharshpoddarorg.personaldigitalplatform.storage.study;

import io.github.saharshpoddarorg.personaldigitalplatform.knowledge.search.NoteAccessFailure;

import java.io.IOException;

@FunctionalInterface
public interface PublicationCheck
{

    void verify() throws IOException, NoteAccessFailure;
}
