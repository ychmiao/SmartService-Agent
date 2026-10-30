local current = redis.call('INCR', KEYS[1])
if current == 1 then redis.call('EXPIRE', KEYS[1], ARGV[2]) end
local ttl = redis.call('TTL', KEYS[1])
local remaining = tonumber(ARGV[1]) - current
if remaining < 0 then remaining = 0 end
if current > tonumber(ARGV[1]) then return {0, remaining, ttl} end
return {1, remaining, ttl}
