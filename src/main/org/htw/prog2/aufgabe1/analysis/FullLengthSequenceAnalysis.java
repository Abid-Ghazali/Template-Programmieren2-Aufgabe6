package org.htw.prog2.aufgabe1.analysis;

import org.htw.prog2.aufgabe1.files.Mutation;
import org.htw.prog2.aufgabe1.files.MutationFile;
import org.htw.prog2.aufgabe1.files.SequenceFile;

import java.util.HashMap;

public class FullLengthSequenceAnalysis extends SequenceAnalysis {

    public FullLengthSequenceAnalysis(String reference, SequenceFile sequences, MutationFile mutations) {
        super(reference, sequences, mutations);
    }

    public void calculateResistances() {
        HashMap<String, Double> resistances = new HashMap<>();

        for (String drug : getMutations().getDrugs()) {
            resistances.put(drug, 0.0);
        }

        for (Mutation mutation : getMutations().getMutations()) {
            String expectedSequence = mutation.getSequence(getReference());
            if (getSequences().containsSequence(expectedSequence)) {

                for (String drug : mutation.getResistances().keySet()) {
                    double current = resistances.getOrDefault(drug, 0.0);
                    double found = mutation.getResistances().get(drug);
                    resistances.put(drug, Math.max(current, found));
                }
            }
        }

        setResistances(resistances);
    }

}
