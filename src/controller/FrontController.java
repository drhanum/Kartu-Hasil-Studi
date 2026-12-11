package controller;

import core.Role;
import core.Session;
import view.ConsoleView;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public class FrontController {
    public enum Menu {
        MATKUL_DOSEN,
        BUKA_KHS,
        LIHAT_NILAI,
        INPUT_NILAI,
        EDIT_NILAI,
        DOWNLOAD_KHS,
        LIHAT_KHS,
        PUBLISH_NILAI
    }

    private final Session session;
    private final ConsoleView view;
    private final NilaiController nilaiController;
    private final KhsController khsController;
    private final Map<Role, Set<Menu>> hakAkses = new EnumMap<>(Role.class);

    public FrontController(
            Session session,
            ConsoleView view,
            NilaiController nilaiController,
            KhsController khsController) {
        this.session = session;
        this.view = view;
        this.nilaiController = nilaiController;
        this.khsController = khsController;
        susunHakAkses();
    }

    public void handle(Menu menu) {
        if (!session.isLoggedIn()) {
            view.showMessage("Silakan login terlebih dahulu.");
            return;
        }

        if (menu == null
                || !hakAkses.getOrDefault(session.getActiveRole(), Set.of()).contains(menu)) {
            view.showMessage("Anda tidak berhak mengakses menu ini");
            return;
        }

        try {
            switch (menu) {
                case MATKUL_DOSEN -> nilaiController.list(this::handle);
                case BUKA_KHS -> khsController.view(this::handle);
                case LIHAT_NILAI -> nilaiController.lihat();
                case INPUT_NILAI -> nilaiController.input();
                case EDIT_NILAI -> nilaiController.edit();
                case DOWNLOAD_KHS -> khsController.download();
                case LIHAT_KHS -> khsController.lihat();
                case PUBLISH_NILAI -> nilaiController.publish();
            }
        } catch (IllegalStateException | IllegalArgumentException e) {
            view.showMessage(e.getMessage());
        }
    }

    private void susunHakAkses() {
        hakAkses.put(Role.DOSEN, EnumSet.of(
                Menu.MATKUL_DOSEN,
                Menu.BUKA_KHS,
                Menu.LIHAT_NILAI,
                Menu.INPUT_NILAI,
                Menu.EDIT_NILAI,
                Menu.DOWNLOAD_KHS,
                Menu.LIHAT_KHS));
        Set<Menu> aksesKhs = EnumSet.of(
                Menu.BUKA_KHS,
                Menu.DOWNLOAD_KHS,
                Menu.LIHAT_KHS);
        hakAkses.put(Role.MAHASISWA, EnumSet.copyOf(aksesKhs));
        hakAkses.put(Role.KAPRODI, EnumSet.copyOf(aksesKhs));
        hakAkses.put(Role.DEKAN, EnumSet.copyOf(aksesKhs));
        hakAkses.put(Role.BPAP, EnumSet.of(Menu.PUBLISH_NILAI));
    }
}
