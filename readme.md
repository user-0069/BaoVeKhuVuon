# Bảo Vệ Khu Vườn (Garden Defense)

**Bảo Vệ Khu Vườn** là game thủ thành 2D trên desktop, viết bằng Java. Người chơi trồng cây trên bản đồ để ngăn zombie đi theo các tuyến đường và bảo vệ khu vườn qua nhiều đợt tấn công.

Game có các màn chơi cấu hình bằng JSON, nhiều loại cây với chức năng khác nhau, hệ thống xu và cửa hàng vật phẩm. Dự án cũng bao gồm một công cụ chỉnh sửa màn chơi.

## Thông tin dự án

| Thuộc tính          | Chi tiết           |
| ------------------- | ------------------ |
| Thể loại            | Tower defense      |
| Nền tảng            | Desktop            |
| Ngôn ngữ            | Java 11 trở lên    |
| Build và dependency | Maven, Gson 2.10.1 |
| Giao diện           | Java Swing         |

Mã nguồn được tổ chức theo các phần `controller`, `model`, `view`, `system` và `utils`.

## Gameplay và màn chơi

- Chọn màn từ menu chính. Dữ liệu màn được lưu trong `src/main/resources/data/level_*.json`.
- Mỗi màn định nghĩa bản đồ dạng lưới, các điểm đường đi (waypoints), danh sách cây được phép dùng và các wave zombie.
- Kích thước bản đồ và cửa sổ thay đổi theo dữ liệu màn.
- Zombie đi theo waypoints và tấn công cây cản đường. Zombie đến cuối tuyến sẽ kết thúc màn; tiêu diệt hết zombie của tất cả wave sẽ thắng màn.
- Khi thắng, người chơi có thể chơi màn kế tiếp hoặc quay lại danh sách màn.

Các ô bản đồ dùng những giá trị: `0` là cỏ, `1` là đường đi, `2` là ô trồng cây. Có thể tham khảo `docs/LEVEL_DESIGN_GUIDE.md` khi tạo hoặc chỉnh sửa dữ liệu màn.

## Cây trồng và zombie

### Cây trồng

| ID  | Cây          |     Giá | Chức năng                                  |
| --- | ------------ | ------: | ------------------------------------------ |
| 1   | Sunflower    |  50 Sun | Tạo 25 Sun mỗi 5 giây                      |
| 2   | Peashooter R |  50 Sun | Bắn đạn sang phải, gây 1 sát thương        |
| 8   | Peashooter L |  50 Sun | Bắn đạn sang trái, gây 1 sát thương        |
| 3   | Sniper R     | 100 Sun | Bắn xa sang phải, gây 2 sát thương         |
| 9   | Sniper L     | 100 Sun | Bắn xa sang trái, gây 2 sát thương         |
| 4   | WallNut      |  50 Sun | 30 HP, chặn zombie                         |
| 5   | SnowPea R    | 150 Sun | Bắn sang phải và làm chậm zombie           |
| 10  | SnowPea L    | 150 Sun | Bắn sang trái và làm chậm zombie           |
| 6   | CherryBomb   | 150 Sun | Gây nổ trong vùng 3×3; dùng một lần        |
| 7   | Chomper      | 100 Sun | Nuốt một zombie, sau đó nhai trong 10 giây |
| 11  | Marigold     |  50 Sun | 5 HP; tạo một xu mỗi 24 giây               |

Marigold tạo xu bạc với xác suất 85% và xu vàng với xác suất 15%.

### Zombie

| ID  | Zombie         |   HP | Chức năng                                     |
| --- | -------------- | ---: | --------------------------------------------- |
| 1   | Red Zombie     |    5 | Đi theo đường và cắn cây chắn đường           |
| 2   | Shooter Zombie |    3 | Ném đá từ xa; dùng tỉ lệ rơi xu của Mini-Boss |

## Xu, Pet và cửa hàng

Người chơi mới bắt đầu với **100 xu**. Giá trị xu hiển thị trong game bằng ký hiệu `$`; số dư và tiến trình mua sắm được lưu dưới dạng JSON.

### Xu rơi và phần thưởng

| Loại         | Giá trị | Zombie thường | Mini-Boss |
| ------------ | ------: | ------------: | --------: |
| Xu bạc       |     $10 |           20% |       40% |
| Xu vàng      |     $50 |            5% |       35% |
| Kim cương    |  $1,000 |            1% |        5% |
| Không rơi xu |       — |           74% |       20% |

Thắng màn bằng cách tiêu diệt hết zombie của tất cả wave sẽ thưởng một kim cương. Xu xuất hiện trên sân sẽ nảy, nằm chờ tối đa 6 giây sau khi chạm đất và nhấp nháy trong 2 giây cuối. Người chơi có thể nhặt bằng cách rê chuột qua hoặc nhấp vào xu; xu sau đó bay về biểu tượng ví.

### Danh mục cửa hàng

Shop có thể mở từ menu chính hoặc trong trận đấu.

| Vật phẩm           |       Giá | Tác dụng                                         |
| ------------------ | --------: | ------------------------------------------------ |
| Pet Ốc Sên Stinky  |    $1,500 | Mở khóa Pet tự động nhặt xu                      |
| Kẹo Chocolate      |       $80 | Tăng tốc Pet trong 3 phút; cần mở khóa Pet trước |
| Xe Cắt Cỏ Càn Quét |      $350 | Chọn một hàng để phóng xe quét zombie            |
| Bùa Đóng Băng      |      $200 | Đóng băng zombie trên sân trong 5 giây           |
| Xẻng Vàng          | $100/lượt | Đào bỏ cây, hoàn lại 50% Sun đã dùng để trồng    |

Người chơi mới có sẵn 2 lượt Xẻng Vàng.

## Giao diện và điều khiển

- Nhấn **ESC** hoặc **P** trong trận để tạm dừng; nhấn lại để tiếp tục. Khi đang ở Shop, hai phím này đóng Shop.
- Bảng tạm dừng có các lựa chọn tiếp tục, chơi lại, mở Shop, điều chỉnh âm lượng, chọn màn khác và về menu chính.
- Âm lượng có thể điều chỉnh bằng thanh trượt hoặc nút tắt tiếng; cấu hình được lưu lại.
- Màn hình kết quả hiển thị trạng thái thắng (**VICTORY**) hoặc thua (**GAME OVER**).

## Âm thanh và hoạt ảnh

- Hiệu ứng âm thanh chiến đấu gồm tiếng nổ CherryBomb, đạn trúng zombie, zombie ném đá, Chomper ăn và zombie cắn cây. `AudioManager` cache âm thanh `.wav` và có âm thanh tổng hợp dự phòng.
- Nhạc `winmusic.wav` phát khi thắng màn; `losemusic.wav` phát khi thua.
- Một số cây và zombie dùng dữ liệu hoạt ảnh `.reanim`. `Reanim.java` đọc các khung hình và nội suy vị trí, góc và tỉ lệ. Nhân vật không tải được hoạt ảnh sẽ dùng ảnh tĩnh dự phòng.

## Cấu trúc dự án

```text
BaoVeKhuVuon/
├── pom.xml
├── readme.md
├── docs/                      # LEVEL_DESIGN_GUIDE.md
└── src/main/
    ├── java/com/team/gardendefense/
    │   ├── controller/       # Trạng thái game, input và wave
    │   ├── editor/           # Level Editor
    │   ├── main/             # GameLauncher
    │   ├── model/            # Entity, level và map
    │   ├── system/           # Audio, economy, shop và wallet
    │   ├── utils/            # Constants và image loading
    │   └── view/              # Renderer và giao diện
    └── resources/
        ├── assets/            # images, particles, reanim, sounds
        └── data/              # level_*.json
```

## Biên dịch và chạy

Cần cài JDK 11 trở lên và Maven.

### Chạy trong VS Code

Mở `src/main/java/com/team/gardendefense/main/GameLauncher.java` và chọn **Run Java**.

### Chạy qua Maven

Từ thư mục gốc dự án, biên dịch và sao chép dependency:

```sh
mvn package dependency:copy-dependencies
```

Khởi chạy với classpath phù hợp hệ điều hành:

**Windows**

```sh
java -cp "target/classes;target/dependency/*" com.team.gardendefense.main.GameLauncher
```

**Linux/macOS**

```sh
java -cp "target/classes:target/dependency/*" com.team.gardendefense.main.GameLauncher
```
