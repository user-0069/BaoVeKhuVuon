package com.team.gardendefense.system;

/** Xử lý việc mua vật phẩm trong cửa hàng bằng xu của người chơi. */
public class ShopManager {
    private static final ShopManager instance = new ShopManager();
    public static ShopManager getInstance() { return instance; }

    private ShopManager() {}

    /** Mua 1 vật phẩm. Trả về false nếu không đủ xu hoặc pet đã mua rồi. */
    public boolean buy(ShopItem item) {
        WalletManager wallet = WalletManager.getInstance();
        if (item.isBuyOnce() && wallet.getItemCount(item) > 0) {
            return false;
        }
        if (!wallet.spendCoins(item.getPrice())) {
            return false;
        }
        wallet.addItem(item);
        return true;
    }
}
