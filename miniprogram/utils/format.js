/**
 * 全局时间格式化函数 - 统一处理所有时间格式
 */
function formatTime(date, format) {
  if (!date) return ''
  if (typeof date === 'number') date = new Date(date)
  else if (typeof date === 'string') date = new Date(date)
  if (isNaN(date.getTime())) return ''

  format = format || 'YYYY-MM-DD HH:mm:ss'
  const pad = n => n < 10 ? '0' + n : n
  return format
    .replace('YYYY', date.getFullYear())
    .replace('MM', pad(date.getMonth() + 1))
    .replace('DD', pad(date.getDate()))
    .replace('HH', pad(date.getHours()))
    .replace('mm', pad(date.getMinutes()))
    .replace('ss', pad(date.getSeconds()))
}

module.exports = { formatTime }
