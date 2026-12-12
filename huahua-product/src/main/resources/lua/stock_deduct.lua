-- KEYS[1] 库存键
-- ARGV[1] 扣减数量
-- 返回值：剩余库存；-1 库存不足；-2 未预热
local stock = redis.call('get', KEYS[1])
if not stock then
    return -2
end
local current = tonumber(stock)
local quantity = tonumber(ARGV[1])
if current < quantity then
    return -1
end
return redis.call('decrby', KEYS[1], quantity)
