
DROP DATABASE IF EXISTS harvest_town;
CREATE DATABASE harvest_town CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE harvest_town;

-- 1. game_maps: daftar map (Farm, Village, Forest)
CREATE TABLE game_maps (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(30) NOT NULL UNIQUE,
    description VARCHAR(150),
    unlocked_by_default BOOLEAN NOT NULL DEFAULT FALSE
) ENGINE=InnoDB;

-- 2. players: data pemain (nama saja, tanpa password)
CREATE TABLE players (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(50) NOT NULL UNIQUE,
    money        INT NOT NULL DEFAULT 100,
    current_day  INT NOT NULL DEFAULT 1,
    current_hour INT NOT NULL DEFAULT 6,
    current_map_id INT NOT NULL DEFAULT 1,
    pos_x        INT NOT NULL DEFAULT 5,
    pos_y        INT NOT NULL DEFAULT 5,
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (current_map_id) REFERENCES game_maps(id)
) ENGINE=InnoDB;

-- 3. player_maps: map yang sudah terbuka per pemain (unlockMap)
CREATE TABLE player_maps (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    player_id  INT NOT NULL,
    map_id     INT NOT NULL,
    is_unlocked BOOLEAN NOT NULL DEFAULT FALSE,
    UNIQUE (player_id, map_id),
    FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE,
    FOREIGN KEY (map_id)    REFERENCES game_maps(id)
) ENGINE=InnoDB;

-- 4. items: master data barang (benih, hasil panen, resource hutan)
CREATE TABLE items (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(40) NOT NULL UNIQUE,
    item_type  ENUM('SEED','CROP','RESOURCE') NOT NULL,
    buy_price  INT NOT NULL DEFAULT 0,   -- 0 = tidak dijual di toko
    sell_price INT NOT NULL DEFAULT 0
) ENGINE=InnoDB;

-- 5. inventory: isi tas pemain
CREATE TABLE inventory (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    player_id INT NOT NULL,
    item_id   INT NOT NULL,
    quantity  INT NOT NULL DEFAULT 0 CHECK (quantity >= 0),
    UNIQUE (player_id, item_id),
    FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE,
    FOREIGN KEY (item_id)   REFERENCES items(id)
) ENGINE=InnoDB;

-- 6. player_quests: status quest tiap pemain
CREATE TABLE player_quests (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    player_id INT NOT NULL,
    quest_id  INT NOT NULL,
    status    ENUM('AVAILABLE','ACTIVE','COMPLETED') NOT NULL DEFAULT 'AVAILABLE',
    progress  INT NOT NULL DEFAULT 0,
    UNIQUE (player_id, quest_id),
    FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 7. land_plots: petak lahan milik pemain
CREATE TABLE land_plots (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    player_id INT NOT NULL,
    plot_x    INT NOT NULL,
    plot_y    INT NOT NULL,
    UNIQUE (player_id, plot_x, plot_y),
    FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 8. planted_crops: tanaman yang sedang tumbuh di petak 
CREATE TABLE planted_crops (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    plot_id     INT NOT NULL UNIQUE,     -- 1 petak = 1 tanaman
    crop_type   ENUM('PADI','JAGUNG','TOMAT') NOT NULL,
    days_grown  INT NOT NULL DEFAULT 0,
    is_watered  BOOLEAN NOT NULL DEFAULT FALSE,
    is_ready    BOOLEAN NOT NULL DEFAULT FALSE,
    planted_day INT NOT NULL,
    FOREIGN KEY (plot_id) REFERENCES land_plots(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 9. transactions: riwayat jual/beli 
CREATE TABLE transactions (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    player_id   INT NOT NULL,
    item_id     INT NOT NULL,
    trans_type  ENUM('BUY','SELL') NOT NULL,
    quantity    INT NOT NULL,
    total_price INT NOT NULL,
    game_day    INT NOT NULL,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE,
    FOREIGN KEY (item_id)   REFERENCES items(id)
) ENGINE=InnoDB;


INSERT INTO game_maps (id, name, description, unlocked_by_default) VALUES
(1, 'Farm',    'Ladang tempat bertani',            TRUE),
(2, 'Village', 'Desa dengan toko dan penduduk',    TRUE),
(3, 'Forest',  'Whispering Forest, hutan berbisik', FALSE);

INSERT INTO items (id, name, item_type, buy_price, sell_price) VALUES
(1, 'Benih Padi',   'SEED',     10, 5),
(2, 'Benih Jagung', 'SEED',     15, 7),
(3, 'Benih Tomat',  'SEED',     20, 10),
(4, 'Padi',         'CROP',      0, 25),
(5, 'Jagung',       'CROP',      0, 35),
(6, 'Tomat',        'CROP',      0, 50),
(7, 'Kayu',         'RESOURCE',  0, 15),
(8, 'Bunga',        'RESOURCE',  0, 20);
