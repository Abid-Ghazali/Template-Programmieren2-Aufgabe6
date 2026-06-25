package org.htw.prog2.aufgabe1.analysis;

import org.htw.prog2.aufgabe1.exceptions.FileFormatException;
import org.htw.prog2.aufgabe1.exceptions.NoValidReadersException;
import org.htw.prog2.aufgabe1.files.MutationFile;
import org.htw.prog2.aufgabe1.files.SequenceFile;
import org.htw.prog2.aufgabe1.readers.*;

import java.io.IOException;



public class SequenceAnalysisManager {
    public static SequenceAnalysis performAnalysis(String referenceFileName, String patientSequenceFileName,
                                                   String mutationFileName) throws NoValidReadersException, FileFormatException, IOException {

        FASTAFileReader fastaReader = new FASTAFileReader();
        String reference = fastaReader.readFile(referenceFileName).getFirstSequence();


        ReaderManager<SequenceFileReader> sequenceReaderManager = new ReaderManager<>();
        sequenceReaderManager.addReader(new FASTQFileReader());
        sequenceReaderManager.addReader(fastaReader);
        SequenceFileReader sequenceReader = sequenceReaderManager.getReaderForFile(patientSequenceFileName);
        SequenceFile sequences = sequenceReader.readFile(patientSequenceFileName);


        ReaderManager<MutationFileReader> mutationReaderManager = new ReaderManager<>();
        mutationReaderManager.addReader(new CSVFileReader());
        MutationFileReader mutationReader = mutationReaderManager.getReaderForFile(mutationFileName);
        MutationFile mutations = mutationReader.readFile(mutationFileName);

        return new FullLengthSequenceAnalysis(reference, sequences, mutations);
    }
}
