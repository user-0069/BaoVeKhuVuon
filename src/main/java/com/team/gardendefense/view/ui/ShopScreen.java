package com.team.gardendefense.view.ui;

import com.team.gardendefense.controller.GameManager;
import com.team.gardendefense.system.ShopItem;
import com.team.gardendefense.system.ShopManager;
import com.team.gardendefense.system.WalletManager;
import com.team.gardendefense.utils.Constants;
import com.team.gardendefense.utils.ImageLoader;

import java.awt.*;
import java.awt.image.BufferedImage;

/** Màn hình cửa hàng: mua pet và các vật phẩm hỗ trợ bằng xu. */
public class ShopScreen {
    private final GameManager gm;
    public Rectangle btnBack = new Rectangle(50, 40, 120, 42);

    private final ShopItem[] items = ShopItem.values();
    // Vùng bấm của từng món hàng, tính lại mỗi lần vẽ theo kích thước cửa sổ
    private final Rectangle[] itemRects = new Rectangle[items.length];
    private String noticeMsg = "";
    private int noticeTimer = 0;
    private Color noticeColor = Color.GREEN;
    private Image btnBackImg;
    private Image shopStallImg;
    private Image shopBackgroundImg;
    private Image shopStallShadowImg;
    private Image shopStallLightImg;
    private Image priceTagBoardImg;
    private Image crazyDaveImg;
    private Image crazyDaveShadowImg;
    private Image shopCommentsImg;

    public ShopScreen(GameManager gm) {
        this.gm = gm;
        this.btnBackImg = ImageLoader.getImage("src/main/resources/assets/images/back_button_quay_lai.png");
        this.shopStallImg = ImageLoader.getImage("src/main/resources/assets/images/shopstall.png");
        this.shopBackgroundImg = ImageLoader.getImage("src/main/resources/assets/images/shopbackground.png");
        this.shopStallShadowImg = createStallEffect(true);
        this.shopStallLightImg = createStallEffect(false);
        this.priceTagBoardImg = ImageLoader.getImage("src/main/resources/assets/images/pricetagboard.png");
        this.crazyDaveImg = ImageLoader.getImage("src/main/resources/assets/images/crazydave.png");
        this.crazyDaveShadowImg = createSilhouetteEffect(crazyDaveImg, 320, 491,
                new Color(18, 12, 8, 170));
        this.shopCommentsImg = ImageLoader.getImage("src/main/resources/assets/images/shopcomments.png");

    }

    public void update() {
        if (noticeTimer > 0) noticeTimer--;
    }

    public void draw(Graphics2D g) {
        int sw = gm.getScreenWidth();
        int sh = gm.getScreenHeight();
        final int designWidth = 1030;
        final int designHeight = 770;
        float scale = Math.min(sw / (float) designWidth, sh / (float) designHeight);
        int offsetX = (sw - Math.round(designWidth * scale)) / 2;
        int offsetY = (sh - Math.round(designHeight * scale)) / 2;

        int canvasWidth = Math.round(designWidth * scale);
        int canvasHeight = Math.round(designHeight * scale);
        if (shopBackgroundImg != null) {
            drawCoverImage(g, shopBackgroundImg, 0, 0, sw, sh);
        }

        float stallScale = 0.75f;
        float layoutScale = scale * stallScale;
        int stallWidth = Math.round(canvasWidth * stallScale);
        int stallHeight = Math.round(canvasHeight * stallScale);
        int stallX = offsetX + (canvasWidth - stallWidth) / 2 + Math.round(112 * scale);
        int stallY = offsetY + (canvasHeight - stallHeight) / 2;

        if (shopStallShadowImg != null) {
            Composite originalComposite = g.getComposite();
            g.setComposite(AlphaComposite.SrcOver.derive(0.16f));
            int shadowOffset = Math.round(7 * scale);
            for (int layer = 1; layer <= 4; layer++) {
                g.drawImage(shopStallShadowImg, stallX, stallY + shadowOffset * layer / 2,
                        stallWidth, stallHeight, null);
            }
            g.setComposite(originalComposite);
        }
        int daveHeight = Math.round(sh * 0.64f);
        int daveWidth = crazyDaveImg == null ? 0
                : Math.round(daveHeight * crazyDaveImg.getWidth(null) / (float) crazyDaveImg.getHeight(null));
        int daveX = Math.round(-20 * scale);
        int daveY = (sh - daveHeight) / 2;
        if (crazyDaveShadowImg != null) {
            Composite originalComposite = g.getComposite();
            g.setComposite(AlphaComposite.SrcOver.derive(0.18f));
            int shadowOffset = Math.round(9 * scale);
            for (int layer = 1; layer <= 4; layer++) {
                g.drawImage(crazyDaveShadowImg, daveX + shadowOffset * layer / 2,
                        daveY + shadowOffset * layer / 2, daveWidth, daveHeight, null);
            }
            g.setComposite(originalComposite);
        }
        if (crazyDaveImg != null) {
            g.drawImage(crazyDaveImg, daveX, daveY, daveWidth, daveHeight, null);
        }
        if (shopStallImg != null) {
            g.drawImage(shopStallImg, stallX, stallY, stallWidth, stallHeight, null);
        }
        if (shopStallLightImg != null) {
            g.drawImage(shopStallLightImg, stallX, stallY, stallWidth, stallHeight, null);
        }

        // Nút quay lại đồ họa PvZ
        btnBack.setBounds(offsetX + Math.round(24 * scale), offsetY + Math.round(18 * scale),
                Math.round(150 * scale), Math.round(76 * scale));
        boolean backHover = btnBack.contains(gm.mouseX, gm.mouseY);
        if (btnBackImg != null) {
            int drawWidth = btnBack.width + (backHover ? Math.round(4 * scale) : 0);
            int drawHeight = btnBack.height + (backHover ? Math.round(2 * scale) : 0);
            g.drawImage(btnBackImg, btnBack.x - (drawWidth - btnBack.width) / 2,
                    btnBack.y - (drawHeight - btnBack.height) / 2, drawWidth, drawHeight, null);
        } else {
            drawCustomButton(g, btnBack, "QUAY LẠI", gm.mouseX, gm.mouseY, new Color(139, 69, 19));
        }

        // Bảng ví tiền bằng đồ họa shop
        WalletManager wm = WalletManager.getInstance();
        int coins = wm.getCoins();
        int walletHeight = Math.round(62 * scale);
        int walletY = offsetY + Math.round(22 * scale);
        WalletDisplay.draw(g, coins, sw - Math.round(24 * scale), walletY, walletHeight);

        // Thông báo
        if (noticeTimer > 0) {
            g.setColor(noticeColor);
            g.setFont(new Font("Arial", Font.BOLD, 18));
            int nw = g.getFontMetrics().stringWidth(noticeMsg);
            g.drawString(noticeMsg, (sw - nw) / 2, 95);
        }

        int[] boardX = {194, 418, 640, 274, 549};
        int[] boardY = {197, 197, 197, 466, 466};
        int boardW = Math.round(202 * layoutScale);
        int boardH = Math.round(116 * layoutScale);
        ShopItem hoveredItem = null;

        for (int i = 0; i < items.length; i++) {
            ShopItem item = items[i];
            int cx = stallX + Math.round(boardX[i] * layoutScale);
            int cy = stallY + Math.round(boardY[i] * layoutScale);
            boolean isOwned = item.isBuyOnce() && wm.getItemCount(item) > 0;
            Dimension iconSize = getProductIconSize(item, layoutScale);
            int iconX = cx + (boardW - iconSize.width) / 2;
            int iconY = cy - iconSize.height - Math.round(5 * layoutScale);
            itemRects[i] = new Rectangle(cx, iconY, boardW, cy + boardH - iconY);
            boolean hovered = itemRects[i].contains(gm.mouseX, gm.mouseY);
            if (hovered) {
                hoveredItem = item;
            }

            g.setColor(new Color(35, 25, 16, 75));
            g.fillOval(iconX + Math.round(8 * layoutScale), cy - Math.round(9 * layoutScale),
                    iconSize.width - Math.round(16 * layoutScale), Math.max(2, Math.round(10 * layoutScale)));
            drawProductIcon(g, item, iconX, iconY, iconSize.width, iconSize.height);

            if (priceTagBoardImg != null) {
                g.drawImage(priceTagBoardImg, cx, cy, boardW, boardH, null);
            } else {
                g.setColor(new Color(241, 212, 139));
                g.fillRoundRect(cx, cy, boardW, boardH, 12, 12);
                g.setColor(new Color(87, 55, 33));
                g.drawRoundRect(cx, cy, boardW, boardH, 12, 12);
            }

            boolean canBuy = wm.canAfford(item.getPrice());
            if (hovered && !isOwned) {
                g.setColor(new Color(255, 255, 255, 100));
                g.setStroke(new BasicStroke(Math.max(1f, 2f * layoutScale)));
                g.drawRoundRect(cx + Math.round(4 * layoutScale), cy + Math.round(4 * layoutScale),
                        boardW - Math.round(8 * layoutScale), boardH - Math.round(8 * layoutScale), 12, 12);
                g.setStroke(new BasicStroke(1f));
            }

            int textCenterX = cx + boardW / 2;
            g.setColor(new Color(69, 43, 26));
            g.setFont(new Font("Arial", Font.BOLD, Math.max(10, Math.round(13 * layoutScale))));
            drawCenteredString(g, item.getShortName(), textCenterX, cy + Math.round(52 * layoutScale));

            g.setFont(new Font("Arial", Font.BOLD, Math.max(12, Math.round(18 * layoutScale))));
            g.setColor(canBuy ? new Color(42, 91, 48) : new Color(100, 53, 38));
            String priceText = "$ " + String.format(java.util.Locale.US, "%,d", item.getPrice());
            drawCenteredString(g, priceText, textCenterX, cy + Math.round(78 * layoutScale));

            if (isOwned) {
                g.setFont(new Font("Arial", Font.BOLD, Math.max(8, Math.round(9 * layoutScale))));
                g.setColor(new Color(35, 112, 52));
                drawCenteredString(g, "ĐÃ SỞ HỮU", textCenterX, cy + Math.round(96 * layoutScale));
            }
        }

        if (hoveredItem != null && shopCommentsImg != null) {
            drawShopComments(g, hoveredItem, daveX, daveY, scale);
        }
        drawShopTitle(g, sw, sh, scale);
    }

    private void drawShopTitle(Graphics2D g, int screenWidth, int screenHeight, float scale) {
        String title = "CỬA HÀNG CRAZY DAVE";
        g.setFont(new Font("Arial", Font.BOLD, Math.max(14, Math.round(26 * scale))));
        FontMetrics metrics = g.getFontMetrics();
        int paddingX = Math.round(24 * scale);
        int paddingY = Math.round(12 * scale);
        int boxWidth = metrics.stringWidth(title) + paddingX * 2;
        int boxHeight = metrics.getHeight() + paddingY * 2;
        int x = (screenWidth - boxWidth) / 2;
        int y = screenHeight - boxHeight - Math.round(18 * scale);
        int arc = Math.round(16 * scale);

        g.setColor(new Color(63, 37, 23, 225));
        g.fillRoundRect(x, y, boxWidth, boxHeight, arc, arc);
        g.setColor(new Color(239, 190, 92));
        g.setStroke(new BasicStroke(Math.max(1f, 2f * scale)));
        g.drawRoundRect(x, y, boxWidth, boxHeight, arc, arc);
        g.setStroke(new BasicStroke(1f));

        g.setColor(new Color(255, 239, 195));
        g.drawString(title, x + (boxWidth - metrics.stringWidth(title)) / 2,
                y + paddingY + metrics.getAscent());
    }

    private void drawShopComments(Graphics2D g, ShopItem item,
                                  int daveX, int daveY, float scale) {
        int width = Math.min(Math.round(380 * scale), Math.round(gm.getScreenWidth() * 0.42f));
        int height = Math.round(width * 0.75f);
        int x = Math.max(0, daveX);
        int y = Math.max(0, daveY - Math.round(height * 0.82f));
        g.drawImage(shopCommentsImg, x, y, width, height, null);

        int textX = x + Math.round(67 * scale);
        int textY = y + Math.round(91 * scale);
        int textWidth = width - Math.round(132 * scale);
        g.setColor(new Color(65, 43, 30));
        g.setFont(new Font("Arial", Font.BOLD, Math.max(12, Math.round(15 * scale))));
        textY = drawWrappedText(g, item.getName(), textX, textY, textWidth);

        g.setFont(new Font("Arial", Font.PLAIN, Math.max(11, Math.round(13 * scale))));
        textY = drawWrappedText(g, item.getDescription(), textX, textY + Math.round(5 * scale), textWidth);

        g.setFont(new Font("Arial", Font.BOLD, Math.max(11, Math.round(13 * scale))));
        g.setColor(new Color(42, 91, 48));
        drawWrappedText(g, "Số lượng hiện có: x" + WalletManager.getInstance().getItemCount(item),
                textX, textY + Math.round(7 * scale), textWidth);
    }

    private int drawWrappedText(Graphics2D g, String text, int x, int y, int maxWidth) {
        FontMetrics metrics = g.getFontMetrics();
        StringBuilder line = new StringBuilder();
        for (String word : text.split("\\s+")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (line.length() > 0 && metrics.stringWidth(candidate) > maxWidth) {
                g.drawString(line.toString(), x, y);
                y += metrics.getHeight();
                line.setLength(0);
                line.append(word);
            } else {
                if (line.length() > 0) line.append(' ');
                line.append(word);
            }
        }
        if (line.length() > 0) {
            g.drawString(line.toString(), x, y);
            y += metrics.getHeight();
        }
        return y;
    }

    private Image createStallEffect(boolean shadow) {
        if (shopStallImg == null) return null;

        BufferedImage effect = new BufferedImage(1030, 770, BufferedImage.TYPE_INT_ARGB);
        Graphics2D effectGraphics = effect.createGraphics();
        effectGraphics.drawImage(shopStallImg, 0, 0, effect.getWidth(), effect.getHeight(), null);
        effectGraphics.setComposite(AlphaComposite.SrcIn);
        if (shadow) {
            effectGraphics.setColor(new Color(18, 12, 8, 170));
            effectGraphics.fillRect(0, 0, effect.getWidth(), effect.getHeight());
        } else {
            effectGraphics.setPaint(new GradientPaint(0, 0, new Color(255, 246, 216, 115),
                    0, effect.getHeight() * 0.75f, new Color(255, 246, 216, 0)));
            effectGraphics.fillRect(0, 0, effect.getWidth(), effect.getHeight());
        }
        effectGraphics.dispose();
        return effect;
    }

    private Image createSilhouetteEffect(Image source, int width, int height, Color color) {
        if (source == null) return null;

        BufferedImage effect = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D effectGraphics = effect.createGraphics();
        effectGraphics.drawImage(source, 0, 0, width, height, null);
        effectGraphics.setComposite(AlphaComposite.SrcIn);
        effectGraphics.setColor(color);
        effectGraphics.fillRect(0, 0, width, height);
        effectGraphics.dispose();
        return effect;
    }

    private void drawCoverImage(Graphics2D g, Image image, int x, int y, int width, int height) {
        int imageWidth = image.getWidth(null);
        int imageHeight = image.getHeight(null);
        if (imageWidth <= 0 || imageHeight <= 0) return;

        double coverScale = Math.max(width / (double) imageWidth, height / (double) imageHeight);
        int drawWidth = (int) Math.ceil(imageWidth * coverScale);
        int drawHeight = (int) Math.ceil(imageHeight * coverScale);
        g.drawImage(image, x + (width - drawWidth) / 2, y + (height - drawHeight) / 2,
                drawWidth, drawHeight, null);
    }

    private Dimension getProductIconSize(ShopItem item, float scale) {
        return new Dimension(Math.round(item.getIconWidth() * scale), Math.round(item.getIconHeight() * scale));
    }

    private void drawProductIcon(Graphics2D g, ShopItem item, int x, int y, int width, int height) {
        Image image = ImageLoader.getImage(item.getIconPath());
        if (image != null) {
            g.drawImage(image, x, y, width, height, null);
        }
    }

    private void drawCenteredString(Graphics2D g, String text, int centerX, int baseline) {
        g.drawString(text, centerX - g.getFontMetrics().stringWidth(text) / 2, baseline);
    }

    public void handleClick(int mX, int mY) {
        if (btnBack.contains(mX, mY)) {
            gm.closeShop();
            return;
        }

        ShopManager sm = ShopManager.getInstance();
        WalletManager wm = WalletManager.getInstance();

        for (int i = 0; i < items.length; i++) {
            ShopItem item = items[i];
            boolean owned = item.isBuyOnce() && wm.getItemCount(item) > 0;
            if (itemRects[i] == null || owned || !itemRects[i].contains(mX, mY)) {
                continue;
            }
            if (!wm.canAfford(item.getPrice())) {
                showNotice("Bạn không đủ tiền! Cần thêm $ " + (item.getPrice() - wm.getCoins()), Color.RED);
                return;
            }
            if (sm.buy(item)) {
                if (item == ShopItem.PET_SNAIL) {
                    gm.createPetSnailIfNeeded();
                }
                showNotice("Đã mua thành công " + item.getName() + "! (Hiện có: x"
                        + wm.getItemCount(item) + ")", Color.GREEN);
            } else {
                showNotice("Không thể mua vật phẩm!", Color.YELLOW);
            }
            return;
        }
    }

    private void showNotice(String msg, Color color) {
        this.noticeMsg = msg;
        this.noticeColor = color;
        this.noticeTimer = 150; // 2.5s
    }

    private void drawCustomButton(Graphics2D g, Rectangle r, String text, int mX, int mY, Color baseColor) {
        boolean hover = r.contains(mX, mY);
        Color c = hover ? baseColor.brighter() : baseColor;
        g.setColor(c);
        g.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
        g.setColor(Color.WHITE);
        g.drawRoundRect(r.x, r.y, r.width, r.height, 8, 8);
        g.setFont(new Font("Arial", Font.BOLD, 13));
        int strW = g.getFontMetrics().stringWidth(text);
        g.drawString(text, r.x + (r.width - strW) / 2, r.y + (r.height + 6) / 2);
    }

}

