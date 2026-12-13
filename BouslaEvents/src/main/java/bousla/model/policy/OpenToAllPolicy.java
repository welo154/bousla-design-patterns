package bousla.model.policy;

import bousla.model.Participant;

/**
 * STRATEGY pattern - Concrete Strategy.
 * Open day rule: students of any grade, parents and staff may register.
 */
public class OpenToAllPolicy implements RegistrationPolicy {

    @Override
    public String checkEligibility(Participant p) {
        return null; // everyone is eligible
    }

    @Override
    public String getName() {
        return "Open to everyone";
    }
}
