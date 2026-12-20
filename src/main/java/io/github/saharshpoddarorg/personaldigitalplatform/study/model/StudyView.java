package io.github.saharshpoddarorg.personaldigitalplatform.study.model;

/** Immutable focus of a study session. An unrevealed question has no visible guidance. */
public sealed interface StudyView permits RecapView, EnhancementView, QuestionView
{
}
