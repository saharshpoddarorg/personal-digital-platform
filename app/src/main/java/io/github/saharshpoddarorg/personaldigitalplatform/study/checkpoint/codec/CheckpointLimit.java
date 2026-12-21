package io.github.saharshpoddarorg.personaldigitalplatform.study.checkpoint.codec;

/** Write-side limits. Malformed input remains a separate reader concern. */
public enum CheckpointLimit
{
    PAYLOAD,
    SESSIONS,
    PATH,
    HISTORY,
    SAMPLE_ROOT,
    SOURCE_FIELD,
    OBJECTIVE,
    DRAFT,
    RESPONSE,
    SUBJECT,
    TOPIC,
    REFERENCE
}
