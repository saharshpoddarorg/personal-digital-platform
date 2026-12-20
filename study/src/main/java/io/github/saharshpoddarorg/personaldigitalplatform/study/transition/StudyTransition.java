package io.github.saharshpoddarorg.personaldigitalplatform.study.transition;

/** The client can render a transition without holding a mutable exercise or navigation stack. */
public sealed interface StudyTransition permits
        LookupTransition,
        RevisionTransition,
        FocusTransition,
        UnavailableSession,
        ReviewTransition,
        RejectedActivity
{
}
