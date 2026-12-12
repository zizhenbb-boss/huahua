-- KEYS[1] 库存键
-- ARGV[1] 归还数量
-- 返回值：剩余库存；-2 未预热
if redis.call('exists', KEYS[1]) == 0 then
    return -2
end
return redis.call('incrby', KEYS[1], tonumber(ARGV[1]))
