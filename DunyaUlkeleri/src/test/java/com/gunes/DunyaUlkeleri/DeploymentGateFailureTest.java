package com.gunes.DunyaUlkeleri;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** A deliberate real JUnit failure, enabled only on the CI proof branch. */
class DeploymentGateFailureTest {
    @Test
    void injectedTestFailureMustStopTheReleasePipeline() {
        assertFalse(Boolean.getBoolean("ci.injectFailure"),
                "Intentional JUnit failure: deployment must be skipped for this CI proof run");
    }
}
