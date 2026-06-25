package org.htw.prog2.aufgabe1.analysis;

import org.htw.prog2.aufgabe1.files.MutationFile;
import org.htw.prog2.aufgabe1.files.Mutation;
import org.htw.prog2.aufgabe1.files.SequenceFile;

import java.util.HashMap;

public abstract class SequenceAnalysis {

    private String reference;
    private SequenceFile sequences;
    private MutationFile mutations;
    private HashMap<String, Double> resistances;

    public SequenceAnalysis(String reference, SequenceFile sequences, MutationFile mutations) {
        this.reference = reference;
        this.sequences = sequences;
        this.mutations = mutations;
    }

    public abstract void calculateResistances();

    public HashMap<String, Double> getResistances() {
        if (resistances == null) {
            calculateResistances();
        }
        return resistances;
    }

    protected void setResistances(HashMap<String, Double> resistances) {
        this.resistances = resistances;
    }

    public String getBestDrug() {
        HashMap<String, Double> r = getResistances();
        String best = null;
        for (String drug : r.keySet()) {
            if (best == null || r.get(drug) < r.get(best)) {
                best = drug;
            }
        }
        return best;
    }

    public double getBestDrugResistance() {
        return getResistances().get(getBestDrug());
    }

    public String getDrugDescriptions() {
        StringBuilder sb = new StringBuilder();
        for (String drug : getResistances().keySet()) {
            sb.append(drug).append(": ").append(getResistances().get(drug)).append("\n");
        }
        return sb.toString();
    }

    public SequenceFile getSequences() {
        return sequences;
    }

    public MutationFile getMutations() {
        return mutations;
    }

    public String getReference() {
        return reference;
    }
}
