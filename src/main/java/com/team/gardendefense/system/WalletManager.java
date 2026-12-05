package com.team.gardendefense.system;

import com.team.gardendefense.model.entity.coin.CoinType;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.awt.Color;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Quản lý ví xu, vật phẩm đã mua và lưu/đọc dữ liệu người chơi ra file JSON. */
public class WalletManager {
    private static final String SAVE_FILE = "wallet_save.json";
    private static final Path USER_SAVE_PATH = Paths.get(
            System.getProperty("user.home"), ".garden-defense", SAVE_FILE);
    private static final Path SAVE_PATH = Paths.get("saves", SAVE_FILE);
    private static final Path DEFAULT_SAVE_PATH = Paths.get("saves", "wallet_default.json");
    private static final Path LEGACY_SAVE_PATH = Paths.get(SAVE_FILE);
    private static final Logger LOGGER = Logger.getLogger(WalletManager.class.getName());
    private static final WalletManager instance = new WalletManager();

    public static WalletManager getInstance() { return instance; }

    // Dữ liệu được lưu ra file JSON. Gson đọc/ghi được cả field private.
    private static class SaveData {
        private int coins = 100; // Người chơi mới có 100 xu
        private boolean hasPetSnail = false;
        private int chocolateCount = 0;
        private int goldenShovelCount = 2;
        private boolean hasGoldenShovel = false; // Trường cũ, chỉ dùng để chuyển dữ liệu save cũ
        private int iceShroomBlastCount = 2;
        private int lawnMowerBackupCount = 2;
        private Integer sfxVolumePercent = null;
    }

    private SaveData data = new SaveData();
    private final List<FloatingText> floatingTexts = new CopyOnWriteArrayList<>();

    private WalletManager() {
        load();
    }

    public synchronized int getCoins() {
        return data.coins;
    }

    public synchronized void addCoins(int amount, CoinType type, float uiX, float uiY) {
        data.coins = (int) Math.min(2_000_000_000L, (long) data.coins + amount);
        save();

        showMessage("+" + amount, uiX, uiY, FloatingText.DEFAULT_COLOR);
        if (type == CoinType.DIAMOND) {
            AudioManager.getInstance().playDiamondSound();
        } else {
            AudioManager.getInstance().playCoinSound();
        }
    }

    public synchronized boolean spendCoins(int amount) {
        if (data.coins >= amount) {
            data.coins -= amount;
            save();
            AudioManager.getInstance().playBuySound();
            return true;
        }
        return false;
    }

    public synchronized boolean canAfford(int amount) {
        return data.coins >= amount;
    }

    public synchronized boolean hasPetSnail() {
        return data.hasPetSnail;
    }

    /** Số lượng vật phẩm đang có. Pet ốc sên được tính là 1 nếu đã mua. */
    public synchronized int getItemCount(ShopItem item) {
        switch (item) {
            case PET_SNAIL: return data.hasPetSnail ? 1 : 0;
            case CHOCOLATE: return data.chocolateCount;
            case LAWN_MOWER: return data.lawnMowerBackupCount;
            case ICE_SHROOM: return data.iceShroomBlastCount;
            case GOLDEN_SHOVEL: return data.goldenShovelCount;
            default: return 0;
        }
    }

    /** Thêm 1 vật phẩm vào túi đồ (sau khi mua) và lưu lại. */
    public synchronized void addItem(ShopItem item) {
        switch (item) {
            case PET_SNAIL: data.hasPetSnail = true; break;
            case CHOCOLATE: data.chocolateCount++; break;
            case LAWN_MOWER: data.lawnMowerBackupCount++; break;
            case ICE_SHROOM: data.iceShroomBlastCount++; break;
            case GOLDEN_SHOVEL: data.goldenShovelCount++; break;
        }
        save();
    }

    /** Dùng 1 vật phẩm. Trả về false nếu đã hết. Pet không bị tiêu hao. */
    public synchronized boolean useItem(ShopItem item) {
        if (item.isBuyOnce() || getItemCount(item) <= 0) {
            return false;
        }
        switch (item) {
            case CHOCOLATE: data.chocolateCount--; break;
            case LAWN_MOWER: data.lawnMowerBackupCount--; break;
            case ICE_SHROOM: data.iceShroomBlastCount--; break;
            case GOLDEN_SHOVEL: data.goldenShovelCount--; break;
            default: break;
        }
        save();
        return true;
    }

    public synchronized Integer getSavedVolumePercent() {
        return data.sfxVolumePercent;
    }

    public synchronized void saveVolumePercent(int percent) {
        data.sfxVolumePercent = percent;
        save();
    }

    /** Hiện một dòng chữ bay lên rồi mờ dần tại vị trí (x, y). */
    public void showMessage(String text, float x, float y, Color color) {
        floatingTexts.add(new FloatingText(text, x, y, color));
    }

    public List<FloatingText> getFloatingTexts() {
        return Collections.unmodifiableList(floatingTexts);
    }

    public synchronized void updateFloatingTexts() {
        for (FloatingText ft : floatingTexts) {
            ft.update();
        }
        floatingTexts.removeIf(FloatingText::isDead);
    }

    /** Lưu vào thư mục người dùng; nếu không được thì lưu vào thư mục saves/ của game. */
    public synchronized void save() {
        try {
            writeSaveFile(USER_SAVE_PATH);
        } catch (IOException | SecurityException e) {
            try {
                writeSaveFile(SAVE_PATH);
            } catch (IOException ex) {
                LOGGER.log(Level.SEVERE, "Không lưu được dữ liệu người chơi vào " + SAVE_PATH, ex);
            }
        }
    }

    private void writeSaveFile(Path path) throws IOException {
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            new GsonBuilder().setPrettyPrinting().create().toJson(data, writer);
        }
    }

    public synchronized void load() {
        Path source = Files.exists(USER_SAVE_PATH) ? USER_SAVE_PATH
                : Files.exists(SAVE_PATH) ? SAVE_PATH
                : Files.exists(DEFAULT_SAVE_PATH) ? DEFAULT_SAVE_PATH
                : Files.exists(LEGACY_SAVE_PATH) ? LEGACY_SAVE_PATH
                : null;
        if (source == null || !Files.exists(source)) {
            this.data = new SaveData();
            return;
        }

        try (Reader reader = Files.newBufferedReader(source, StandardCharsets.UTF_8)) {
            SaveData loaded = new Gson().fromJson(reader, SaveData.class);
            if (loaded != null) {
                this.data = loaded;
                // Di chuyển dữ liệu cũ nếu người chơi trước đó đã sở hữu xẻng vàng
                if (this.data.hasGoldenShovel && this.data.goldenShovelCount <= 0) {
                    this.data.goldenShovelCount = 10;
                }
            }
        } catch (IOException | JsonParseException ex) {
            LOGGER.log(Level.SEVERE, "Không đọc được dữ liệu người chơi từ " + source, ex);
            this.data = new SaveData();
        }
    }
}

