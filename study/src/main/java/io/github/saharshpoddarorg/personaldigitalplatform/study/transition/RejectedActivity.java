package io.github.saharshpoddarorg.personaldigitalplatform.study.transition;

public enum RejectedActivity implements StudyTransition
{

    MODE_UNAVAILABLE,
    SESSION_LIMIT,
    VISIT_LIMIT,
    VISIT_FIELD_LIMIT,
    NOTE_MISSING,
    NO_REVISION,
    NOTE_REQUIRED,
    DRAFT_EXISTS,
    DRAFT_REQUIRED,
    ENHANCEMENT_REQUIRED
}
