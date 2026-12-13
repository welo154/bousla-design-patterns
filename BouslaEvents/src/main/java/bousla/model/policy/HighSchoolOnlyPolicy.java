package bousla.model.policy;

import bousla.model.Participant;

/**
 * STRATEGY pattern - Concrete Strategy.
 * Bousla Summit's normal rule: only high-school students (grades 10 to 12).
 */
public class HighSchoolOnlyPolicy implements RegistrationPolicy {

    @Override
    public String checkEligibility(Participant p) {
        if (!p.getType().equals("STUDENT")) {
            return "only students can register, " + p.getName() + " is " + p.getType();
        }
        if (p.getGrade() < 10 || p.getGrade() > 12) {
            return "only grades 10-12 can register, " + p.getName() + " is in grade " + p.getGrade();
        }
        return null;
    }

    @Override
    public String getName() {
        return "High-school students only";
    }
}
