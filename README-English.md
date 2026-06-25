# Assignment – Week 7

This week you will add interactivity to the GUI, completing the program. But first, let's do a little cleanup.

## Refactoring the UI Classes

Now that our interfaces are becoming more complex, it is time to organise the code more cleanly. Having the CLI mixed together with part of the analysis logic inside the main class — while a separate class exists for the GUI — is not a good structure.

### Extracting the Analysis Logic

First, extract the analysis logic out of the main class so that both the GUI and the CLI can run the analysis the same way. Create a new class `SequenceAnalysisManager` in `org.htw.prog2.aufgabe1.analysis` with the method:

```java
public static SequenceAnalysis performAnalysis(String referenceFileName, String patientSequenceFileName, String mutationFileName)
    throws NoValidReadersException, FileFormatException, IOException
```

This method:
- Runs the analysis (i.e. everything that previously happened in `HIVDiagnostics.main()` after parsing the command-line arguments).
- Returns the resulting `SequenceAnalysis` object.
- Forwards any exceptions that occur (`throws NoValidReadersException, FileFormatException, IOException` — **not** just `throws Exception`, so the calling UI knows exactly what it needs to handle).
- **Does not print anything to the console itself.** That is now the responsibility of the calling UI.

To allow clean access to the data used during the analysis via the `SequenceAnalysis` object returned by `SequenceAnalysisManager`, also implement the following getters in `SequenceAnalysis`:

- `public SequenceFile getSequences()`
- `public MutationFile getMutations()`
- `public String getReference()`
- `public double getBestDrugResistance()` — returns the predicted resistance value for the drug name returned by `getBestDrug()`

### Dedicated UI Classes for CLI and GUI

Create a new package `org.htw.prog2.ui` for the UI and refactor as follows:

- The class `HIVDiagnosticsGUI` can be moved there.
- Create a new class `HIVDiagnosticsCLI` with the following:
  - `public static CommandLine parseOptions(String[] args)` (previously in `HIVDiagnostics`)
  - A constructor that takes the command-line arguments (`String[] args`), runs the analysis via `SequenceAnalysisManager`, and prints the results to the console (as before) — but now using the getters from `SequenceAnalysis`.

After this refactoring, `HIVDiagnostics` becomes very simple and contains no CLI- or GUI-specific logic. This makes it trivial to add further UIs (e.g. a web interface or a REST service) in the future:

```java
package org.htw.prog2.aufgabe1;
import org.htw.prog2.aufgabe1.ui.HIVDiagnosticsCLI;
import org.htw.prog2.aufgabe1.ui.HIVDiagnosticsGUI;

public class HIVDiagnostics {

    public static void main(String[] args) {
        if(args.length == 0) {
            HIVDiagnosticsGUI gui = new HIVDiagnosticsGUI();
        }
        else {
            HIVDiagnosticsCLI cli = new HIVDiagnosticsCLI(args);
        }
    }
}
```

Side note: `gui.setVisible(true)` must be moved from `main()` into the constructor of `HIVDiagnosticsGUI`.

---

## Extending the GUI

Once the refactoring is done, the GUI can be extended with interactive functionality.

### Menu

Both menu items need `ActionListener`s:

- **"About"**: Show a `JOptionPane` with a short text (see example screenshots at the bottom).
- **"Exit"**: Terminate the program (`System.exit(0)`).

### Load Buttons

From the user's perspective, the load buttons should behave as follows:

- The filename labels are **red** when the program starts.
- Every time a load button is pressed:
  - A `JFileChooser` opens with a file extension filter (so only the correct file type can be selected).
  - If a file is selected:
    - The filename is shown in the label (internally, the full file path is also stored for later use).
    - The label text turns **black**.
    - If all three files have been loaded, the "Predict best drug" button is **enabled**.

There is significant shared logic across all the required `ActionListener`s. Structure them as follows:

- An **abstract inner class `LoadListener`** that implements `ActionListener` and:
  - Receives a `String[]` of allowed file extensions (e.g. `"fasta"`, `"fastq"`) and a `String` description of the file type (e.g. `"Sequence files in FASTA or FASTQ format"`) in its constructor — for the `JFileChooser`.
  - Has an abstract method `setData(File loaded)` (which in each concrete implementation sets the correct label text and stores the file path in the correct field).
  - Overrides `actionPerformed` from `ActionListener` to perform the shared actions:
    - Show the corresponding `JFileChooser`.
    - If a file was selected, call `setData(File loaded)`.
    - If all three files have been loaded: enable the "Predict best drug" button (via `setActive(true)`).
- For each button: an **anonymous `LoadListener`** that in `setData(File loaded)`:
  - Stores the full file path.
  - Sets the corresponding label to the filename only (`File.getName()`).

### "Predict best drug" Button

Finally, implement an anonymous `ActionListener` for the "Predict best drug" button that:

- Runs the analysis via `SequenceAnalysisManager.performAnalysis()`.
- If an exception is thrown, shows a `JOptionPane` with `e.getMessage()` as the error text and an appropriate title:
  - `IOException` → title: `Error loading file`
  - `NoValidReadersException` → title: `Unsupported file format`
  - `FileFormatException` → title: `Error parsing file`
- Displays the results (`SequenceAnalysis.getBestDrug()`, `SequenceAnalysis.getBestDrugResistance()`) in two new `JLabel`s below the button (see screenshots).

---

## Example Screenshots

### Start screen

![Start](Bilder/Aufgabe5_beispielscreenshot1.png)

### About dialog

![About](Bilder/Aufgabe5_beispielscreenshot4.png)

### Error dialog

![Error](Bilder/Aufgabe5_beispielscreenshot2.png)

### Result

![Result](Bilder/Aufgabe5_beispielscreenshot3.png)
