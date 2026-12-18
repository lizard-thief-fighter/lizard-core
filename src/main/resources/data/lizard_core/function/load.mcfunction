# Runs on every load; applies default gamerules only the first time a world loads.
execute unless data storage lizard_core:state {gamerules_applied:1b} run function lizard_core:set_gamerules
