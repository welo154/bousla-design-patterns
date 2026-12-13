package bousla.model.policy;

import bousla.model.Participant;

/**
 * STRATEGY pattern - Strategy interface.
 * An eligibility rule that the admin can swap at runtime.
 */
public interface RegistrationPolicy {

    /** @return null if the participant may register, otherwise the reason for refusal. */
    String checkEligibility(Participant p);

    String getName();
}
