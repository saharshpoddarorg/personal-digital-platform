package io.github.saharshpoddarorg.personaldigitalplatform.study.activity;

/** Execute only after the client has obtained any required confirmation. */
public enum SessionActivity implements StudyActivity
{

    RESTART,
    DISCARD_DRAFT,
    REFRESH
}
