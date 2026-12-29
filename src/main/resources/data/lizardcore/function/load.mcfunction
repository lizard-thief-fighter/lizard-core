# Runs on every load; applies default gamerules only the first time a world loads.
execute unless data storage lizardcore:state {gamerules_applied:1b} run function lizardcore:set_gamerules
