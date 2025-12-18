CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    steam_id VARCHAR(255) UNIQUE NOT NULL,
    username VARCHAR(255),
    avatar_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMP
);

CREATE INDEX idx_users_steam_id ON users(steam_id);

CREATE TABLE skins (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(500) UNIQUE NOT NULL,
    item_type VARCHAR(50) NOT NULL,
    weapon_type VARCHAR(100),
    skin_name VARCHAR(255),
    rarity VARCHAR(50),
    exterior VARCHAR(50),
    image_url VARCHAR(500),
    market_hash_name VARCHAR(500),
    has_float BOOLEAN DEFAULT FALSE,
    has_pattern BOOLEAN DEFAULT FALSE,
    has_wear BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_skins_name ON skins(name);
CREATE INDEX idx_skins_item_type ON skins(item_type);
CREATE INDEX idx_skins_market_hash_name ON skins(market_hash_name);

CREATE TABLE portfolio_items (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    skin_id BIGINT NOT NULL REFERENCES skins(id) ON DELETE CASCADE,
    quantity INTEGER NOT NULL DEFAULT 1 CHECK (quantity > 0),
    custom_price DECIMAL(10,2),
    market_price DECIMAL(10,2),
    use_market_price BOOLEAN DEFAULT TRUE,
    float_value DECIMAL(10,8) CHECK (float_value >= 0.0 AND float_value <= 1.0),
    pattern_index INTEGER,
    paint_seed INTEGER,
    stattrak_kills INTEGER,
    souvenir BOOLEAN DEFAULT FALSE,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_portfolio_items_user_id ON portfolio_items(user_id);
CREATE INDEX idx_portfolio_items_skin_id ON portfolio_items(skin_id);
CREATE UNIQUE INDEX idx_portfolio_items_user_skin ON portfolio_items(user_id, skin_id);

CREATE TABLE applied_stickers (
    id BIGSERIAL PRIMARY KEY,
    portfolio_item_id BIGINT NOT NULL REFERENCES portfolio_items(id) ON DELETE CASCADE,
    sticker_name VARCHAR(255) NOT NULL,
    position INTEGER NOT NULL CHECK (position >= 0 AND position <= 4),
    wear DECIMAL(10,8) NOT NULL DEFAULT 0.0 CHECK (wear >= 0.0 AND wear <= 1.0),
    sticker_value DECIMAL(10,2),
    image_url VARCHAR(500),
    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_applied_stickers_portfolio_item ON applied_stickers(portfolio_item_id);
CREATE UNIQUE INDEX idx_applied_stickers_position ON applied_stickers(portfolio_item_id, position);

CREATE TABLE applied_patches (
    id BIGSERIAL PRIMARY KEY,
    portfolio_item_id BIGINT NOT NULL REFERENCES portfolio_items(id) ON DELETE CASCADE,
    patch_name VARCHAR(255) NOT NULL,
    position INTEGER NOT NULL CHECK (position >= 0 AND position <= 4),
    patch_value DECIMAL(10,2),
    image_url VARCHAR(500),
    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_applied_patches_portfolio_item ON applied_patches(portfolio_item_id);
CREATE UNIQUE INDEX idx_applied_patches_position ON applied_patches(portfolio_item_id, position);

CREATE TABLE price_history (
    id BIGSERIAL PRIMARY KEY,
    skin_id BIGINT NOT NULL REFERENCES skins(id) ON DELETE CASCADE,
    price DECIMAL(10,2) NOT NULL,
    source VARCHAR(50) NOT NULL,
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_price_history_skin_id ON price_history(skin_id);
CREATE INDEX idx_price_history_recorded_at ON price_history(recorded_at);

CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_portfolio_items_updated_at 
    BEFORE UPDATE ON portfolio_items 
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();