package org.htw.prog2.aufgabe1.ui;

import org.apache.commons.cli.*;
import org.htw.prog2.aufgabe1.analysis.SequenceAnalysis;
import org.htw.prog2.aufgabe1.analysis.SequenceAnalysisManager;

public class HIVDiagnosticsCLI {

    public HIVDiagnosticsCLI(String[] args) {
        CommandLine cmd = parseOptions(args);
        if (cmd == null) {
            System.out.println("Invalid arguments. Required: -r <reference> -p <sequences> -m <mutations> -d <drug>");
            return;
        }
        try {
            SequenceAnalysis analysis = SequenceAnalysisManager.performAnalysis(
                    cmd.getOptionValue('r'),
                    cmd.getOptionValue('p'),
                    cmd.getOptionValue('m')
            );
            System.out.println(analysis.getDrugDescriptions());
            System.out.println("Best drug: " + analysis.getBestDrug());
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static CommandLine parseOptions(String[] args) {
        Options options = new Options();
        options.addRequiredOption("m", "mutationfiles", true, "Path to mutation patterns CSV file");
        options.addRequiredOption("d", "drugnames", true, "Drug name");
        options.addRequiredOption("r", "references", true, "Path to reference FASTA file");
        options.addRequiredOption("p", "patientseqs", true, "Path to patient sequences file");

        try {
            return new DefaultParser().parse(options, args);
        } catch (ParseException e) {
            return null;
        }
    }
}
