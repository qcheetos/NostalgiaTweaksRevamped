package mod.adrenix.nostalgic.util.client.dialog;

import mod.adrenix.nostalgic.NostalgicTweaks;
import org.jetbrains.annotations.Nullable;

import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Utility for opening file dialog boxes on the client's operating system.
 */
public abstract class FileDialog {
    /**
     * Get the filepath location from the client's operating system to open or save a file to.
     *
     * <p>
     * <h3 color=red>Warning</h3>
     * Do not allow for user input to be included in <i>any</i> of the dialog fields. This is for security reasons since
     * there are known exploits when allowing for custom input. All strings must be hard-coded and <b>not</b> come from
     * resource language files.
     *
     * @param windowTitle The hard-coded title of the window opened up on the user's operating system.
     * @param pathAndFile The path that points to what a default file would look like.
     * @param dialogType  The {@link DialogType} of the window.
     * @return A filepath location from the user's operating system or {@code null} if the window was canceled.
     */
    @Nullable
    public static String getJsonLocation(String windowTitle, @Nullable Path pathAndFile, DialogType dialogType) {
        AtomicReference<String> location = new AtomicReference<>();

        try {
            SwingUtilities.invokeAndWait(() -> {
                JFileChooser chooser = new JFileChooser();
                chooser.setDialogTitle(NostalgicTweaks.MOD_NAME + " - " + windowTitle);
                chooser.setFileFilter(new FileNameExtensionFilter("JSON files (*.json)", "json"));
                Optional.ofNullable(pathAndFile).map(Path::toFile).ifPresent(chooser::setSelectedFile);

                int state = dialogType == DialogType.SAVE_FILE
                    ? chooser.showSaveDialog(null)
                    : chooser.showOpenDialog(null);

                if (state == JFileChooser.APPROVE_OPTION)
                    location.set(chooser.getSelectedFile().getAbsolutePath());
            });
        } catch (Exception exception) {
            NostalgicTweaks.LOGGER.error("Unable to open file dialog", exception);
        }

        // shortcut: blocks the game thread until the dialog closes; move to an async callback if this ever stalls.
        return location.get();
    }
}
