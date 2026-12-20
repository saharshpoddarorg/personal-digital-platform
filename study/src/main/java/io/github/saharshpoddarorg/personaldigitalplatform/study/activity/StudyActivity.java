package io.github.saharshpoddarorg.personaldigitalplatform.study.activity;

/** Explicit requests independent of input syntax, presentation and execution mode. */
public sealed interface StudyActivity permits
        StartDraft,
        SetObjective,
        CloseSession,
        SessionActivity,
        LookupActivity,
        OpenEnhancement,
        EditEnhancement,
        ReviewEnhancement,
        AnswerQuestion,
        RevisionActivity,
        SwitchSession,
        ResumeRevision,
        NavigationActivity
{
}
