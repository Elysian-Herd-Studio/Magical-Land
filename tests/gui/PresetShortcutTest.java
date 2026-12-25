import java.nio.file.Files;
import java.nio.file.Path;
import top.elysianherd.magicaland.client.config.ModelConfig;
import top.elysianherd.magicaland.client.config.ModelManager;
import top.elysianherd.magicaland.client.network.ClientNetworkHandler;

public final class PresetShortcutTest {
    private static int checks;

    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory(Path.of(args[0]), "shortcut-test-");
        net.neoforged.fml.loading.FMLPaths.loadAbsolutePaths(dir.toAbsolutePath());
        ModelManager.init();
        String applied = ModelManager.getAppliedModel().name;
        check(ModelManager.addPreset("new", new ModelConfig()), "library creates preset");
        check(!ModelManager.addPreset("new", new ModelConfig()), "duplicate name rejected");
        check(ModelManager.renamePreset("new", "selected"), "rename library selection");
        check(!ModelManager.beginPresetEdit("missing") && !ModelManager.isEditing(), "invalid selection releases session");
        check(ModelManager.beginPresetEdit("selected"), "open selected preset");
        check(!ModelManager.beginPresetEdit(applied), "second editor cannot replace session");
        var draft = ModelManager.getActiveModel();
        check(draft.name.equals("selected") && ModelManager.getAppliedModel().name.equals(applied), "selection isolated");
        check(!ModelManager.hasPreviewChanges() && ModelManager.isDirty(), "switch enables apply without a star");
        int sends = ClientNetworkHandler.sends;
        boolean original = draft.showWings;
        draft.showWings = !original;
        ModelManager.markDraftChanged();
        check(ModelManager.hasPreviewChanges() && ModelManager.hasPresetChanges(), "toggle shows star");
        draft.showWings = original;
        ModelManager.markDraftChanged();
        check(!ModelManager.hasPreviewChanges() && !ModelManager.hasPresetChanges(), "revert clears star");
        check(ModelManager.importActiveModel("{\"showWings\":" + !original + "}"), "import draft");
        check(ModelManager.loadModel(applied) && ModelManager.hasPreviewChanges(), "import tracked across selection");
        check(ModelManager.loadModel("selected") && ModelManager.getActiveModel().showWings != original, "draft retained");
        ModelManager.discardEditing();
        check(ModelManager.getModelPreview("selected").showWings == original, "cancel preserves stored preset");
        check(ModelManager.getAppliedModel().name.equals(applied) && ClientNetworkHandler.sends == sends, "no publication");
        check(ModelManager.beginPresetEdit("selected"), "reopen");
        check(ModelManager.duplicateActiveModel(" copy") && ModelManager.hasPreviewChanges(), "copy shows star");
        check(ModelManager.deleteModel("selected copy") && !ModelManager.hasPreviewChanges(), "undo copy");
        check(ModelManager.loadModel("selected") && ModelManager.renameActiveModel("renamed")
                && ModelManager.hasPreviewChanges(), "rename tracked");
        check(ModelManager.renameActiveModel("selected") && !ModelManager.hasPreviewChanges(), "undo rename");
        ModelManager.getActiveModel().showWings = !original;
        ModelManager.markDraftChanged();
        check(ModelManager.commitEditing() && !ModelManager.hasPreviewChanges(), "commit releases change state");
        check(ModelManager.getAppliedModel().name.equals("selected") && ModelManager.getAppliedModel().showWings != original,
                "save applies selected appearance");
        check(ModelManager.deleteModel(applied) && !ModelManager.deleteModel("selected"), "keep last preset");
        System.out.println("PASS PresetShortcutTest: " + checks + " library and editor checks");
    }

    private static void check(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }
}
