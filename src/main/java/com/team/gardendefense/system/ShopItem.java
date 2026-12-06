package com.team.gardendefense.system;

/** Các món hàng bán trong cửa hàng của Crazy Dave. */
public enum ShopItem {
    PET_SNAIL("Pet Ốc Sên Stinky", "PET ỐC SÊN",
            "Tự động bò nhặt xu và mặt trời rơi trên sân", 1500,
            "reanim/Stinky_turn1.png", 104, 73),
    CHOCOLATE("Kẹo Chocolate", "KẸO CHOCOLATE",
            "Tăng 250% tốc độ bò của Pet trong 3 phút", 80,
            "images/chocolate.png", 62, 72),
    LAWN_MOWER("Xe Cắt Cỏ Càn Quét", "XE CẮT CỎ",
            "Kích hoạt phóng xe cắt cỏ càn quét toàn bộ 1 hàng ngang", 350,
            "images/icon_roofcleaner.png", 88, 68),
    ICE_SHROOM("Bùa Đóng Băng", "ĐÓNG BĂNG",
            "Đóng băng và làm chậm toàn sân đấu trong 5 giây", 200,
            "reanim/IceShroom_head.png", 92, 68),
    GOLDEN_SHOVEL("Xẻng Vàng", "XẺNG",
            "Đào thu hồi cây được hoàn trả 50% số Mặt trời (dùng theo lượt)", 100,
            "images/Shovel_hi_res.png", 94, 101);

    private final String name;
    private final String shortName;
    private final String description;
    private final int price;
    private final String iconPath;
    private final int iconWidth;
    private final int iconHeight;

    ShopItem(String name, String shortName, String description, int price,
             String iconPath, int iconWidth, int iconHeight) {
        this.name = name;
        this.shortName = shortName;
        this.description = description;
        this.price = price;
        this.iconPath = "src/main/resources/assets/" + iconPath;
        this.iconWidth = iconWidth;
        this.iconHeight = iconHeight;
    }

    public String getName() { return name; }
    public String getShortName() { return shortName; }
    public String getDescription() { return description; }
    public int getPrice() { return price; }
    public String getIconPath() { return iconPath; }
    public int getIconWidth() { return iconWidth; }
    public int getIconHeight() { return iconHeight; }

    /** Pet chỉ mua một lần, các vật phẩm khác mua bao nhiêu cũng được. */
    public boolean isBuyOnce() {
        return this == PET_SNAIL;
    }
}
