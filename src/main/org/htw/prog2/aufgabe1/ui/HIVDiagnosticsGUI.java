package org.htw.prog2.aufgabe1.ui;

import org.htw.prog2.aufgabe1.analysis.SequenceAnalysis;
import org.htw.prog2.aufgabe1.analysis.SequenceAnalysisManager;
import org.htw.prog2.aufgabe1.exceptions.FileFormatException;
import org.htw.prog2.aufgabe1.exceptions.NoValidReadersException;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;

public class HIVDiagnosticsGUI extends JFrame {

    private String mutationFilePath;
    private String referenceFilePath;
    private String sequenceFilePath;

    private JLabel mutationLabel;
    private JLabel referenceLabel;
    private JLabel sequenceLabel;
    private JButton predictButton;
    private JLabel resultDrugLabel;
    private JLabel resultResistanceLabel;
    private JPanel panel;
    private GridBagConstraints c;

    protected abstract class LoadListener implements ActionListener {
        private final String[] extensions;
        private final String extensionDescription;

        public LoadListener(String extensionDescription, String... extensions) {
            this.extensionDescription = extensionDescription;
            this.extensions = extensions;
        }

        @Override
        public void actionPerformed(ActionEvent actionEvent) {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter(extensionDescription, extensions));
            int result = chooser.showOpenDialog(HIVDiagnosticsGUI.this);
            if (result == JFileChooser.APPROVE_OPTION) {
                setData(chooser.getSelectedFile());
                if (mutationFilePath != null && referenceFilePath != null && sequenceFilePath != null) {
                    predictButton.setEnabled(true);
                }
            }
        }

        protected abstract void setData(File file);
    }

    public HIVDiagnosticsGUI() {
        init();
        setVisible(true);
    }

    private void init() {
        setTitle("HIV Diagnostics Tool");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initMenuBar();

        panel = new JPanel(new GridBagLayout());
        c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 8);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        mutationLabel   = new JLabel("Please load a mutation CSV file");
        referenceLabel  = new JLabel("Please load a reference FASTA/FASTQ file");
        sequenceLabel   = new JLabel("Please load a patient FASTA/FASTQ file");
        mutationLabel.setForeground(Color.RED);
        referenceLabel.setForeground(Color.RED);
        sequenceLabel.setForeground(Color.RED);

        predictButton = new JButton("Predict best drug");
        predictButton.setEnabled(false);

        resultDrugLabel       = new JLabel("N/A");
        resultResistanceLabel = new JLabel("N/A");

        initFileChoosers();

        // Predict button — spans both columns, right-aligned
        c.gridy = 3; c.gridx = 0; c.gridwidth = 2;
        c.anchor = GridBagConstraints.EAST;
        panel.add(predictButton, c);

        // Result rows
        c.gridwidth = 1;
        c.fill = GridBagConstraints.NONE;

        c.gridy = 4; c.gridx = 0; c.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Recommended drug:"), c);
        c.gridx = 1;
        panel.add(resultDrugLabel, c);

        c.gridy = 5; c.gridx = 0; c.anchor = GridBagConstraints.EAST;
        panel.add(new JLabel("Predicted resistance for recommended drug:"), c);
        c.gridx = 1;
        panel.add(resultResistanceLabel, c);

        predictButton.addActionListener(e -> {
            try {
                SequenceAnalysis analysis = SequenceAnalysisManager.performAnalysis(
                        referenceFilePath, sequenceFilePath, mutationFilePath);
                resultDrugLabel.setText(analysis.getBestDrug());
                resultResistanceLabel.setText(String.valueOf(analysis.getBestDrugResistance()));
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(HIVDiagnosticsGUI.this, ex.getMessage(),
                        "Error loading file", JOptionPane.ERROR_MESSAGE);
            } catch (NoValidReadersException ex) {
                JOptionPane.showMessageDialog(HIVDiagnosticsGUI.this, ex.getMessage(),
                        "Unsupported file format", JOptionPane.ERROR_MESSAGE);
            } catch (FileFormatException ex) {
                JOptionPane.showMessageDialog(HIVDiagnosticsGUI.this, ex.getMessage(),
                        "Error parsing file", JOptionPane.ERROR_MESSAGE);
            }
        });

        add(panel);
        pack();
        setLocationRelativeTo(null);
    }

    private void initMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");

        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e ->
                JOptionPane.showMessageDialog(HIVDiagnosticsGUI.this,
                        "HIV Diagnostics Tool\nProgrammierung 2",
                        "About", JOptionPane.INFORMATION_MESSAGE));

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));

        fileMenu.add(aboutItem);
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }

    private void initFileChoosers() {
        ImageIcon folderIcon = new ImageIcon("resources/folder_explore.png");

        c.gridy = 0;
        addLoaders(mutationLabel, new JButton(folderIcon), c,
                new LoadListener("CSV files", "csv") {
                    @Override
                    protected void setData(File file) {
                        mutationFilePath = file.getAbsolutePath();
                        mutationLabel.setText(file.getName());
                        mutationLabel.setForeground(Color.BLACK);
                    }
                });

        c.gridy = 1;
        addLoaders(referenceLabel, new JButton(folderIcon), c,
                new LoadListener("FASTA files", "fasta", "fastq") {
                    @Override
                    protected void setData(File file) {
                        referenceFilePath = file.getAbsolutePath();
                        referenceLabel.setText(file.getName());
                        referenceLabel.setForeground(Color.BLACK);
                    }
                });

        c.gridy = 2;
        addLoaders(sequenceLabel, new JButton(folderIcon), c,
                new LoadListener("Sequence files in FASTA or FASTQ format", "fasta", "fastq") {
                    @Override
                    protected void setData(File file) {
                        sequenceFilePath = file.getAbsolutePath();
                        sequenceLabel.setText(file.getName());
                        sequenceLabel.setForeground(Color.BLACK);
                    }
                });
    }

    private void addLoaders(JLabel label, JButton button, GridBagConstraints c, ActionListener listener) {
        button.addActionListener(listener);
        c.gridx = 0; c.gridwidth = 1; c.weightx = 1.0;
        panel.add(label, c);
        c.gridx = 1; c.weightx = 0.0;
        panel.add(button, c);
    }
}
