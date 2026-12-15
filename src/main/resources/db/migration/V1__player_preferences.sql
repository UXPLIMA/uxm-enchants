-- What the database holds, and the whole of it.
--
-- The item is the truth, so no table here ever holds an enchantment. What outlives a restart is
-- per player: the description toggle, and any cooldown the operator has asked to persist.
--
-- descriptions  1 when the player reads descriptions, 0 when they have turned them off. A player
--               who has never used the toggle has no row, and reads the default from config.conf.
CREATE TABLE IF NOT EXISTS {prefix}player (
    player_id    VARCHAR(36) NOT NULL,
    descriptions INT         NOT NULL,
    PRIMARY KEY (player_id)
);

-- One row per cooldown that has to survive a restart. A cooldown that does not is never written
-- here: it lives in memory and is gone with the process, which is what an operator expects of a
-- five second cooldown on a sword.
--
-- until_ms  when the cooldown ends, as milliseconds since the epoch.
CREATE TABLE IF NOT EXISTS {prefix}cooldown (
    player_id   VARCHAR(36) NOT NULL,
    enchantment VARCHAR(64) NOT NULL,
    until_ms    BIGINT      NOT NULL,
    PRIMARY KEY (player_id, enchantment)
);
