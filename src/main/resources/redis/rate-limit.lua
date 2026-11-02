-- KEYS[1] 是当前用户在本窗口的计数键；ARGV[1] 是额度上限，ARGV[2] 是键的有效秒数。
local current = redis.call('INCR', KEYS[1])
if current == 1 then redis.call('EXPIRE', KEYS[1], ARGV[2]) end
local ttl = redis.call('TTL', KEYS[1])
local remaining = tonumber(ARGV[1]) - current
if remaining < 0 then remaining = 0 end
if current > tonumber(ARGV[1]) then return {0, remaining, ttl} end
return {1, remaining, ttl}
