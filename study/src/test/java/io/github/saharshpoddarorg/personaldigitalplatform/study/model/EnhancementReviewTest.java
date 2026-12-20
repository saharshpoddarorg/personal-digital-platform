package io.github.saharshpoddarorg.personaldigitalplatform.study.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnhancementReviewTest
{

    private static final String VALID_ID = "0123456789abcdef";
    private static final String VALID_VERSION = "0123456789abcdef".repeat(4);

    @Test
    void rejectsMalformedIdentity()
    {
        assertThrows(IllegalArgumentException.class,
                () -> new EnhancementReview(ReviewStatus.REVIEWED, "ABCDEF", VALID_VERSION));
        assertThrows(IllegalArgumentException.class,
                () -> new EnhancementReview(ReviewStatus.REVIEWED, VALID_ID, "short"));
    }

    @Test
    void startsReviewedAndChangesStatus()
    {
        var review = EnhancementReview.start(VALID_VERSION);

        assertEquals(ReviewStatus.REVIEWED, review.status());
        assertEquals(16, review.id().length());
        assertEquals(VALID_VERSION, review.version());
        assertEquals(ReviewStatus.APPROVED,
                review.withStatus(ReviewStatus.APPROVED).status());
    }
}
