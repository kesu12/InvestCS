CREATE INDEX idx_portfolio_items_user_price_calc ON portfolio_items(user_id, use_market_price, market_price, custom_price, quantity);

CREATE INDEX idx_portfolio_items_custom_price ON portfolio_items(user_id) WHERE custom_price IS NOT NULL;

CREATE INDEX idx_portfolio_items_market_price ON portfolio_items(user_id) WHERE use_market_price = true;

CREATE INDEX idx_portfolio_items_float ON portfolio_items(user_id) WHERE float_value IS NOT NULL;

CREATE INDEX idx_portfolio_items_stattrak ON portfolio_items(user_id) WHERE stattrak_kills IS NOT NULL;

CREATE INDEX idx_portfolio_items_souvenir ON portfolio_items(user_id) WHERE souvenir = true;

CREATE INDEX idx_portfolio_items_added_at ON portfolio_items(user_id, added_at DESC);

CREATE INDEX idx_portfolio_items_updated_at ON portfolio_items(user_id, updated_at DESC);

CREATE INDEX idx_skins_search_name ON skins USING gin(to_tsvector('english', name));
CREATE INDEX idx_skins_search_skin_name ON skins USING gin(to_tsvector('english', skin_name)) WHERE skin_name IS NOT NULL;
CREATE INDEX idx_skins_search_weapon_type ON skins USING gin(to_tsvector('english', weapon_type)) WHERE weapon_type IS NOT NULL;

CREATE INDEX idx_skins_name_lower ON skins(LOWER(name));
CREATE INDEX idx_skins_skin_name_lower ON skins(LOWER(skin_name)) WHERE skin_name IS NOT NULL;
CREATE INDEX idx_skins_weapon_type_lower ON skins(LOWER(weapon_type)) WHERE weapon_type IS NOT NULL;

CREATE INDEX idx_skins_type_name ON skins(item_type, LOWER(name));
CREATE INDEX idx_skins_type_skin_name ON skins(item_type, LOWER(skin_name)) WHERE skin_name IS NOT NULL;

CREATE INDEX idx_skins_weapon_type_ci ON skins(LOWER(weapon_type)) WHERE weapon_type IS NOT NULL;

CREATE INDEX idx_skins_rarity_ci ON skins(LOWER(rarity)) WHERE rarity IS NOT NULL;

CREATE INDEX idx_skins_has_float ON skins(item_type) WHERE has_float = true;
CREATE INDEX idx_skins_has_pattern ON skins(item_type) WHERE has_pattern = true;
CREATE INDEX idx_skins_has_wear ON skins(item_type) WHERE has_wear = true;


CREATE INDEX idx_price_history_skin_source ON price_history(skin_id, source, recorded_at DESC);

CREATE INDEX idx_price_history_skin_source_latest ON price_history(skin_id, source, recorded_at DESC);

CREATE INDEX idx_price_history_skin_price ON price_history(skin_id, price);

CREATE INDEX idx_price_history_skin_date_range ON price_history(skin_id, recorded_at DESC);

CREATE INDEX idx_price_history_source_date ON price_history(source, recorded_at DESC);

CREATE INDEX idx_price_history_cleanup ON price_history(recorded_at);


CREATE INDEX idx_applied_stickers_item_wear ON applied_stickers(portfolio_item_id, wear);

CREATE INDEX idx_applied_stickers_name ON applied_stickers(LOWER(sticker_name));

CREATE INDEX idx_applied_stickers_value ON applied_stickers(portfolio_item_id, sticker_value) WHERE sticker_value IS NOT NULL;

CREATE INDEX idx_applied_patches_item_value ON applied_patches(portfolio_item_id, patch_value) WHERE patch_value IS NOT NULL;

CREATE INDEX idx_applied_patches_name ON applied_patches(LOWER(patch_name));


CREATE INDEX idx_users_last_login ON users(last_login_at DESC) WHERE last_login_at IS NOT NULL;

CREATE INDEX idx_users_created_at ON users(created_at DESC);

CREATE INDEX idx_portfolio_comprehensive ON portfolio_items(user_id, skin_id, quantity, use_market_price, market_price, custom_price);

CREATE INDEX idx_skins_comprehensive_search ON skins(item_type, LOWER(name), LOWER(skin_name), LOWER(weapon_type)) WHERE skin_name IS NOT NULL AND weapon_type IS NOT NULL;

CREATE INDEX idx_price_history_trending ON price_history(skin_id, source, recorded_at DESC, price);

CREATE OR REPLACE VIEW portfolio_stats AS
SELECT 
    u.id as user_id,
    u.steam_id,
    COUNT(pi.id) as total_items,
    COALESCE(SUM(
        CASE WHEN pi.use_market_price = true AND pi.market_price IS NOT NULL 
             THEN pi.market_price * pi.quantity 
             WHEN pi.custom_price IS NOT NULL 
             THEN pi.custom_price * pi.quantity 
             ELSE 0 END
    ), 0) as total_value,
    COUNT(CASE WHEN pi.custom_price IS NOT NULL THEN 1 END) as custom_price_items,
    COUNT(CASE WHEN pi.use_market_price = true THEN 1 END) as market_price_items,
    COUNT(CASE WHEN pi.float_value IS NOT NULL THEN 1 END) as items_with_float,
    COUNT(CASE WHEN pi.stattrak_kills IS NOT NULL THEN 1 END) as stattrak_items,
    COUNT(CASE WHEN pi.souvenir = true THEN 1 END) as souvenir_items,
    MAX(pi.updated_at) as last_updated
FROM users u
LEFT JOIN portfolio_items pi ON u.id = pi.user_id
GROUP BY u.id, u.steam_id;

CREATE OR REPLACE VIEW skin_popularity AS
SELECT 
    s.id as skin_id,
    s.name,
    s.item_type,
    s.weapon_type,
    s.skin_name,
    COUNT(pi.id) as portfolio_count,
    COALESCE(SUM(pi.quantity), 0) as total_quantity,
    COALESCE(AVG(
        CASE WHEN pi.use_market_price = true AND pi.market_price IS NOT NULL 
             THEN pi.market_price 
             WHEN pi.custom_price IS NOT NULL 
             THEN pi.custom_price 
             ELSE NULL END
    ), 0) as avg_price,
    MAX(pi.updated_at) as last_portfolio_update
FROM skins s
LEFT JOIN portfolio_items pi ON s.id = pi.skin_id
GROUP BY s.id, s.name, s.item_type, s.weapon_type, s.skin_name;

COMMENT ON INDEX idx_portfolio_items_user_price_calc IS 'Optimizes portfolio value calculations';
COMMENT ON INDEX idx_skins_search_name IS 'Full-text search optimization for skin names';
COMMENT ON INDEX idx_price_history_skin_source_latest IS 'Optimizes latest price queries by source';
COMMENT ON VIEW portfolio_stats IS 'Precomputed portfolio statistics for performance';
COMMENT ON VIEW skin_popularity IS 'Precomputed skin popularity metrics';